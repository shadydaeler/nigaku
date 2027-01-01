package eu.kanade.tachiyomi.ui.player.cast

import android.content.Context
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.framework.media.RemoteMediaClient
import com.google.android.gms.common.api.PendingResult
import eu.kanade.tachiyomi.animesource.AnimeSource
import eu.kanade.tachiyomi.animesource.model.Hoster
import eu.kanade.tachiyomi.animesource.model.Video
import eu.kanade.tachiyomi.ui.player.controls.components.sheets.HosterState
import eu.kanade.tachiyomi.ui.player.loader.EpisodeLoader
import eu.kanade.tachiyomi.ui.player.loader.HosterLoader
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine
import logcat.LogPriority
import mihon.app.di.appGraph
import tachiyomi.core.common.util.lang.withIOContext
import tachiyomi.core.common.util.lang.withUIContext
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.entries.anime.model.Anime
import tachiyomi.domain.items.episode.model.Episode
import tachiyomi.i18n.tail.TLMR
import kotlin.coroutines.resume

data class CastQualityOption(
    val label: String,
    val hosterName: String,
    val video: Video,
)

data class CastEpisodeQualities(
    val anime: Anime,
    val episode: Episode,
    val source: AnimeSource,
    val options: List<CastQualityOption>,
)

internal fun buildCastQualityOptions(readyHosters: List<HosterState.Ready>): List<CastQualityOption> {
    val showHosterPrefix = readyHosters.size > 1
    return readyHosters.flatMap { hoster ->
        hoster.videoList.map { video ->
            val label = if (showHosterPrefix && hoster.name != Hoster.NO_HOSTER_LIST) {
                "${hoster.name} - ${video.videoTitle}"
            } else {
                video.videoTitle
            }
            CastQualityOption(
                label = label,
                hosterName = hoster.name,
                video = video,
            )
        }
    }
}

internal fun isSelectedCastQuality(
    option: CastQualityOption,
    currentVideoUrl: String?,
    currentContentId: String?,
): Boolean {
    val url = option.video.videoUrl
    if (url.isBlank()) return false
    return (!currentVideoUrl.isNullOrBlank() && url == currentVideoUrl) ||
        (!currentContentId.isNullOrBlank() && url == currentContentId)
}

/**
 * Resolves available video qualities for the currently cast episode and switches quality
 * on either Google Cast or Direct Cast while preserving the current playback position.
 */
class CastQualitySwitcher(private val context: Context) {

    private val appContext = context.applicationContext
    private val graph get() = appContext.appGraph
    private val codecProbe by lazy { CastCodecProbe(graph.networkHelper.client) }

    suspend fun loadQualities(episodeId: Long): CastEpisodeQualities? = withIOContext {
        val episode = graph.getEpisode.await(episodeId) ?: return@withIOContext null
        val anime = graph.getAnime.await(episode.animeId) ?: return@withIOContext null
        val source = graph.animeSourceManager.get(anime.source) ?: return@withIOContext null

        val hosters = try {
            EpisodeLoader.getHosters(appContext, episode, anime, source)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logcat(LogPriority.ERROR, e) { "Cast quality: couldn't load hosters for episode $episodeId" }
            return@withIOContext null
        }

        if (hosters.isEmpty()) {
            return@withIOContext CastEpisodeQualities(anime, episode, source, emptyList())
        }

        var readyHosters = loadHosterList(source, hosters, forceAll = false)
        if (readyHosters.isEmpty() && hosters.any { it.lazy }) {
            readyHosters = loadHosterList(source, hosters, forceAll = true)
        }

        CastEpisodeQualities(
            anime = anime,
            episode = episode,
            source = source,
            options = buildCastQualityOptions(readyHosters),
        )
    }

    private suspend fun loadHosterList(
        source: AnimeSource,
        hosters: List<Hoster>,
        forceAll: Boolean,
    ): List<HosterState.Ready> = coroutineScope {
        hosters.map { hoster ->
            async {
                val shouldForce = forceAll ||
                    hoster.videoList != null ||
                    EpisodeLoader.hasCachedVideos(appContext, hoster, source)
                EpisodeLoader.loadHosterVideos(
                    context = appContext,
                    source = source,
                    hoster = hoster,
                    force = shouldForce,
                )
            }
        }.awaitAll()
            .filterIsInstance<HosterState.Ready>()
            .filter { it.videoList.isNotEmpty() }
    }

    suspend fun switchQuality(
        qualities: CastEpisodeQualities,
        option: CastQualityOption,
        client: RemoteMediaClient?,
        directCast: Boolean,
    ): Boolean {
        val resolvedVideo = withIOContext {
            HosterLoader.getResolvedVideo(qualities.source, option.video)
        } ?: option.video

        if (resolvedVideo.videoUrl.isBlank()) {
            withUIContext { appContext.toast(TLMR.strings.cast_error_loading) }
            return false
        }

        if (graph.playerPreferences.castSkipAv1Videos().get() && withIOContext { codecProbe.isAv1(resolvedVideo) }) {
            withUIContext { appContext.toast(TLMR.strings.cast_av1_warning) }
        }

        val (startMs, durationMs) = if (directCast) {
            val state = graph.directCastController.state.value
            val pos = state?.estimatedPositionSeconds(System.currentTimeMillis())
                ?.let { (it * 1000).toLong() }
                ?.coerceAtLeast(0L)
                ?: 0L
            val dur = state?.media?.durationSeconds
                ?.let { (it * 1000).toLong() }
                ?.coerceAtLeast(0L)
                ?: 0L
            pos to dur
        } else {
            withUIContext {
                val pos = client?.approximateStreamPosition?.coerceAtLeast(0L) ?: 0L
                val dur = client?.mediaInfo?.streamDuration?.coerceAtLeast(0L) ?: 0L
                pos to dur
            }
        }

        val mediaInfo = try {
            CastMediaBuilder(appContext).buildMediaInfo(
                resolvedVideo,
                CastEpisodeInfo(
                    episodeId = qualities.episode.id,
                    source = qualities.source,
                    animeTitle = qualities.anime.title,
                    episodeName = qualities.episode.name,
                    thumbnailUrl = qualities.anime.thumbnailUrl,
                    durationMs = durationMs,
                ),
            )
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            logcat(LogPriority.ERROR, e) { "Cast quality: couldn't build media info" }
            withUIContext { appContext.toast(TLMR.strings.cast_error_loading) }
            return false
        }

        val loadRequest = MediaLoadRequestData.Builder()
            .setMediaInfo(mediaInfo)
            .setAutoplay(true)
            .setCurrentTime(startMs)
            .setPlaybackRate(graph.playerPreferences.castPlaybackSpeed().get().toDouble())
            .build()

        return if (directCast) {
            val session = graph.directCastController.session.value
            if (session == null) {
                withUIContext { appContext.toast(TLMR.strings.cast_not_connected) }
                return false
            }
            try {
                session.load(loadRequest.toJson().toString())
                true
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                logcat(LogPriority.ERROR, e) { "Direct cast: couldn't switch quality" }
                withUIContext { appContext.toast(TLMR.strings.cast_error_loading) }
                false
            }
        } else {
            if (client == null) {
                withUIContext { appContext.toast(TLMR.strings.cast_not_connected) }
                return false
            }
            withUIContext {
                val result = client.load(loadRequest).awaitResult()
                if (!result.status.isSuccess) {
                    logcat(LogPriority.ERROR) { "Cast device couldn't switch quality: ${result.status}" }
                    appContext.toast(TLMR.strings.cast_error_loading)
                }
                result.status.isSuccess
            }
        }
    }

    private suspend fun PendingResult<RemoteMediaClient.MediaChannelResult>.awaitResult() =
        suspendCancellableCoroutine { continuation ->
            setResultCallback { result ->
                if (continuation.isActive) continuation.resume(result)
            }
        }
}
