package eu.kanade.tachiyomi.ui.player.cast

import eu.kanade.tachiyomi.animesource.model.Hoster
import eu.kanade.tachiyomi.animesource.model.Video
import eu.kanade.tachiyomi.ui.player.controls.components.sheets.HosterState
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CastEpisodeQualitiesTest {

    private fun video(url: String, title: String) = Video(videoUrl = url, videoTitle = title)

    @Test
    fun `single hoster uses plain video titles without hoster prefix`() {
        val hosters = listOf(
            HosterState.Ready(
                name = "Server A",
                videoList = listOf(
                    video("https://example.com/1080.mp4", "1080p"),
                    video("https://example.com/720.mp4", "720p"),
                ),
                videoState = listOf(Video.State.QUEUE, Video.State.QUEUE),
            ),
        )

        val options = buildCastQualityOptions(hosters)

        assertEquals(listOf("1080p", "720p"), options.map { it.label })
    }

    @Test
    fun `multiple hosters include hoster name prefix except NO_HOSTER_LIST`() {
        val hosters = listOf(
            HosterState.Ready(
                name = "Server A",
                videoList = listOf(video("https://a.example/1080.mp4", "1080p")),
                videoState = listOf(Video.State.QUEUE),
            ),
            HosterState.Ready(
                name = "Server B",
                videoList = listOf(video("https://b.example/720.mp4", "720p")),
                videoState = listOf(Video.State.QUEUE),
            ),
            HosterState.Ready(
                name = Hoster.NO_HOSTER_LIST,
                videoList = listOf(video("https://c.example/480.mp4", "480p")),
                videoState = listOf(Video.State.QUEUE),
            ),
        )

        val options = buildCastQualityOptions(hosters)

        assertEquals(
            listOf("Server A - 1080p", "Server B - 720p", "480p"),
            options.map { it.label },
        )
    }

    @Test
    fun `selection matches original videoUrl even when cast contentId is proxied`() {
        val option = CastQualityOption(
            label = "1080p",
            hosterName = "Server A",
            video = video("https://cdn.example/video-1080.m3u8", "1080p"),
        )

        assertTrue(
            isSelectedCastQuality(
                option = option,
                currentVideoUrl = "https://cdn.example/video-1080.m3u8",
                currentContentId = "http://192.168.1.5:8080/proxy?id=123",
            ),
        )
        assertFalse(
            isSelectedCastQuality(
                option = option,
                currentVideoUrl = "https://cdn.example/video-720.m3u8",
                currentContentId = "http://192.168.1.5:8080/proxy?id=123",
            ),
        )
    }

    @Test
    fun `selection falls back to contentId when customData videoUrl is absent`() {
        val option = CastQualityOption(
            label = "720p",
            hosterName = "Server A",
            video = video("https://cdn.example/video-720.mp4", "720p"),
        )

        assertTrue(
            isSelectedCastQuality(
                option = option,
                currentVideoUrl = null,
                currentContentId = "https://cdn.example/video-720.mp4",
            ),
        )
        assertFalse(
            isSelectedCastQuality(
                option = CastQualityOption("Empty", "Server A", video("", "Empty")),
                currentVideoUrl = "",
                currentContentId = "",
            ),
        )
    }

    @Test
    fun `CastProgressSync reads videoUrl from direct cast customData`() {
        val data = buildJsonObject {
            put("episodeId", 42L)
            put("videoUrl", "https://cdn.example/ep42-1080.mp4")
        }
        assertEquals("https://cdn.example/ep42-1080.mp4", CastProgressSync.videoUrl(data))

        val blankData = buildJsonObject {
            put("episodeId", 42L)
            put("videoUrl", "   ")
        }
        assertNull(CastProgressSync.videoUrl(blankData))
        assertNull(CastProgressSync.videoUrl(null as kotlinx.serialization.json.JsonObject?))
    }
}
