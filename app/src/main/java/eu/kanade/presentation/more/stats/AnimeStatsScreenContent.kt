package eu.kanade.presentation.more.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.more.stats.components.StatsBarSegment
import eu.kanade.presentation.more.stats.components.StatsBreakdownBar
import eu.kanade.presentation.more.stats.components.StatsItem
import eu.kanade.presentation.more.stats.components.StatsOverviewItem
import eu.kanade.presentation.more.stats.components.StatsSectionCard
import eu.kanade.presentation.more.stats.data.StatsData
import eu.kanade.presentation.util.toDurationString
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleIconBadge
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.plus
import java.util.Locale
import kotlin.time.DurationUnit
import kotlin.time.toDuration

private val StatsBlue = Color(0xFF007AFF)
private val StatsGreen = Color(0xFF34C759)
private val StatsOrange = Color(0xFFFF9500)
private val StatsTeal = Color(0xFF30B0C7)
private val StatsIndigo = Color(0xFF5856D6)
private val StatsPurple = Color(0xFFAF52DE)

@Composable
fun AnimeStatsScreenContent(
    state: StatsScreenState.SuccessAnime,
    paddingValues: PaddingValues,
) {
    val appleColors = LocalAppleColors.current
    val statListState = rememberLazyListState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(appleColors.groupedBackground),
        state = statListState,
        contentPadding = paddingValues + PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            OverviewSection(state.overview)
        }
        item {
            TitlesStats(state.titles, state.overview.libraryAnimeCount)
        }
        item {
            EpisodeStats(state.episodes)
        }
        item {
            TrackerStats(state.trackers, state.overview.libraryAnimeCount)
        }
    }
}

@Composable
private fun LazyItemScope.OverviewSection(
    data: StatsData.AnimeOverview,
) {
    val none = stringResource(MR.strings.none)
    val context = LocalContext.current
    val readDurationString = remember(data.totalSeenDuration) {
        data.totalSeenDuration
            .toDuration(DurationUnit.MILLISECONDS)
            .toDurationString(context, fallback = none)
    }
    StatsSectionCard(stringResource(MR.strings.label_overview_section)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppleIconBadge(
                icon = Icons.Outlined.Schedule,
                containerColor = StatsBlue,
                size = 36.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(AYMR.strings.label_watched_duration),
                    style = AppleTypography.footnote,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = readDurationString,
                    style = AppleTypography.title1.tabular(),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        AppleInsetDivider(startIndent = 0.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            StatsOverviewItem(
                title = data.libraryAnimeCount.toString(),
                subtitle = stringResource(MR.strings.in_library),
                icon = Icons.Outlined.CollectionsBookmark,
                badgeColor = StatsIndigo,
            )
            StatsOverviewItem(
                title = data.completedAnimeCount.toString(),
                subtitle = stringResource(MR.strings.label_completed_titles),
                icon = Icons.Outlined.LocalLibrary,
                badgeColor = StatsGreen,
            )
        }

        if (data.libraryAnimeCount > 0) {
            StatsBreakdownBar(
                total = data.libraryAnimeCount,
                segments = listOf(
                    StatsBarSegment(
                        label = stringResource(MR.strings.label_completed_titles),
                        count = data.completedAnimeCount,
                        color = StatsGreen,
                    ),
                ),
            )
        }
    }
}

@Composable
private fun LazyItemScope.TitlesStats(
    data: StatsData.AnimeTitles,
    libraryCount: Int,
) {
    StatsSectionCard(stringResource(MR.strings.label_titles_section)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            StatsItem(
                title = data.globalUpdateItemCount.toString(),
                subtitle = stringResource(MR.strings.label_titles_in_global_update),
                accentColor = StatsBlue,
            )
            StatsItem(
                title = data.startedAnimeCount.toString(),
                subtitle = stringResource(MR.strings.label_started),
                accentColor = StatsOrange,
            )
            StatsItem(
                title = data.localAnimeCount.toString(),
                subtitle = stringResource(MR.strings.label_local),
                accentColor = StatsPurple,
            )
        }

        if (libraryCount > 0) {
            StatsBreakdownBar(
                total = libraryCount,
                segments = listOf(
                    StatsBarSegment(
                        label = stringResource(MR.strings.label_started),
                        count = data.startedAnimeCount,
                        color = StatsOrange,
                    ),
                    StatsBarSegment(
                        label = stringResource(MR.strings.label_local),
                        count = data.localAnimeCount,
                        color = StatsPurple,
                    ),
                ),
            )
        }
    }
}

@Composable
private fun LazyItemScope.EpisodeStats(
    data: StatsData.Episodes,
) {
    StatsSectionCard(stringResource(AYMR.strings.episodes)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            StatsItem(
                title = data.totalEpisodeCount.toString(),
                subtitle = stringResource(MR.strings.label_total_chapters),
            )
            StatsItem(
                title = data.readEpisodeCount.toString(),
                subtitle = stringResource(AYMR.strings.label_watched_episodes),
                accentColor = StatsGreen,
            )
            StatsItem(
                title = data.downloadCount.toString(),
                subtitle = stringResource(MR.strings.label_downloaded),
                accentColor = StatsTeal,
            )
        }

        if (data.totalEpisodeCount > 0) {
            StatsBreakdownBar(
                total = data.totalEpisodeCount,
                segments = listOf(
                    StatsBarSegment(
                        label = stringResource(AYMR.strings.label_watched_episodes),
                        count = data.readEpisodeCount,
                        color = StatsGreen,
                    ),
                    StatsBarSegment(
                        label = stringResource(MR.strings.label_downloaded),
                        count = data.downloadCount,
                        color = StatsTeal,
                    ),
                ),
            )
        }
    }
}

@Composable
private fun LazyItemScope.TrackerStats(
    data: StatsData.Trackers,
    libraryCount: Int,
) {
    val notApplicable = stringResource(MR.strings.not_applicable)
    val meanScoreStr = remember(data.trackedTitleCount, data.meanScore) {
        if (data.trackedTitleCount > 0 && !data.meanScore.isNaN()) {
            // All other numbers are localized in English
            "%.2f ★".format(Locale.ENGLISH, data.meanScore)
        } else {
            notApplicable
        }
    }
    StatsSectionCard(stringResource(MR.strings.label_tracker_section)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            StatsItem(
                title = data.trackedTitleCount.toString(),
                subtitle = stringResource(MR.strings.label_tracked_titles),
                accentColor = StatsIndigo,
            )
            StatsItem(
                title = meanScoreStr,
                subtitle = stringResource(MR.strings.label_mean_score),
                accentColor = StatsOrange,
            )
            StatsItem(
                title = data.trackerCount.toString(),
                subtitle = stringResource(MR.strings.label_used),
            )
        }

        if (libraryCount > 0) {
            StatsBreakdownBar(
                total = libraryCount,
                segments = listOf(
                    StatsBarSegment(
                        label = stringResource(MR.strings.label_tracked_titles),
                        count = data.trackedTitleCount,
                        color = StatsIndigo,
                    ),
                ),
            )
        }
    }
}
