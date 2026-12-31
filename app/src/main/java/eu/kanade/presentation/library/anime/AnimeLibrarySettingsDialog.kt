package eu.kanade.presentation.library.anime

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.snap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import eu.kanade.presentation.components.AdaptiveSheet
import eu.kanade.tachiyomi.ui.library.anime.AnimeLibrarySettingsViewModel
import eu.kanade.tachiyomi.util.system.isReleaseBuildType
import kotlinx.coroutines.launch
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.regular.ArrowClockwise
import mihon.icons.phosphor.regular.ArrowsClockwise
import mihon.icons.phosphor.regular.Check
import mihon.icons.phosphor.regular.ClockCountdown
import mihon.icons.phosphor.regular.Compass
import mihon.icons.phosphor.regular.SquaresFour
import mihon.icons.phosphor.regular.Tag
import mihon.icons.phosphor.regular.TagChevron
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.TriState
import tachiyomi.core.common.preference.toggle
import tachiyomi.domain.category.model.Category
import tachiyomi.domain.library.anime.model.AnimeLibraryGroup
import tachiyomi.domain.library.anime.model.AnimeLibrarySort
import tachiyomi.domain.library.anime.model.sort
import tachiyomi.domain.library.model.LibraryDisplayMode
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleSegmentedControl
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleSwitch
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.BaseSortItem
import tachiyomi.presentation.core.components.SliderItem
import tachiyomi.presentation.core.components.SortItem
import tachiyomi.presentation.core.components.TriStateItem
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

@Composable
@Suppress("MagicNumber")
fun AnimeLibrarySettingsDialog(
    onDismissRequest: () -> Unit,
    screenModel: AnimeLibrarySettingsViewModel,
    category: Category?,
    // SY -->
    hasCategories: Boolean,
    // SY <--
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val scope = rememberCoroutineScope()
    val tabTitles = listOf(
        stringResource(MR.strings.action_filter),
        stringResource(MR.strings.action_sort),
        stringResource(MR.strings.action_display),
        // SY -->
        stringResource(TLMR.strings.group),
        // SY <--
    )
    val pagerState = rememberPagerState { tabTitles.size }

    AdaptiveSheet(
        onDismissRequest = onDismissRequest,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AppleSegmentedControl(
                items = tabTitles,
                selectedIndex = pagerState.currentPage.coerceIn(0, tabTitles.lastIndex),
                onSelect = { index ->
                    scope.launch { pagerState.animateScrollToPage(index) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )
            AppleInsetDivider(startIndent = 0.dp)

            HorizontalPager(
                modifier = Modifier.animateContentSize(
                    animationSpec = if (reduceMotion) {
                        snap()
                    } else {
                        appleSpring(response = 0.30f, damping = 1.0f)
                    },
                ),
                state = pagerState,
                verticalAlignment = Alignment.Top,
            ) { page ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    when (page) {
                        0 -> FilterPage(
                            screenModel = screenModel,
                        )

                        1 -> SortPage(
                            category = category,
                            screenModel = screenModel,
                        )

                        2 -> DisplayPage(
                            screenModel = screenModel,
                        )

                        // SY -->
                        3 -> GroupPage(
                            screenModel = screenModel,
                            hasCategories = hasCategories,
                        )
                        // SY <--
                    }
                }
            }
        }
    }
}

@Composable
private fun sheetGroupedCardColor(): Color {
    val appleColors = LocalAppleColors.current
    return if (appleColors.isDark) {
        appleColors.tertiaryGroupedBackground
    } else {
        appleColors.groupedBackground
    }
}

@Composable
private fun SheetSectionHeader(text: String) {
    Text(
        text = text,
        style = AppleTypography.footnote.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun SheetSwitchRow(
    label: String,
    pref: Preference<Boolean>,
) {
    val checked by pref.collectAsState()
    val haptics = currentAppleHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = { newValue ->
                    if (newValue) haptics.toggleOn() else haptics.toggleOff()
                    pref.toggle()
                },
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = AppleTypography.subheadline,
            modifier = Modifier.weight(1f),
        )
        AppleSwitch(
            checked = checked,
            onCheckedChange = null,
        )
    }
}

@Composable
private fun ColumnScope.FilterPage(
    screenModel: AnimeLibrarySettingsViewModel,
) {
    val filterDownloaded by screenModel.libraryPreferences.filterDownloadedAnime.collectAsState()
    val downloadedOnly by screenModel.preferences.downloadedOnly.collectAsState()
    val autoUpdateAnimeRestrictions by screenModel.libraryPreferences.autoUpdateMangaRestrictions.collectAsState()
    val filterUnseen by screenModel.libraryPreferences.filterUnseen.collectAsState()
    val filterStarted by screenModel.libraryPreferences.filterStartedAnime.collectAsState()
    val filterBookmarked by screenModel.libraryPreferences.filterBookmarkedAnime.collectAsState()
    val filterCompleted by screenModel.libraryPreferences.filterCompletedAnime.collectAsState()
    val showCustomInterval = (!isReleaseBuildType) &&
        LibraryPreferences.ENTRY_OUTSIDE_RELEASE_PERIOD in autoUpdateAnimeRestrictions
    val cardColor = sheetGroupedCardColor()

    AppleGroupedCard(containerColor = cardColor) {
        TriStateItem(
            label = stringResource(MR.strings.label_downloaded),
            state = if (downloadedOnly) {
                TriState.ENABLED_IS
            } else {
                filterDownloaded
            },
            enabled = !downloadedOnly,
            onClick = { screenModel.toggleFilter(LibraryPreferences::filterDownloadedAnime) },
        )
        AppleInsetDivider(startIndent = 16.dp)
        TriStateItem(
            label = stringResource(AYMR.strings.action_filter_unseen),
            state = filterUnseen,
            onClick = { screenModel.toggleFilter(LibraryPreferences::filterUnseen) },
        )
        AppleInsetDivider(startIndent = 16.dp)
        TriStateItem(
            label = stringResource(MR.strings.label_started),
            state = filterStarted,
            onClick = { screenModel.toggleFilter(LibraryPreferences::filterStartedAnime) },
        )
        AppleInsetDivider(startIndent = 16.dp)
        TriStateItem(
            label = stringResource(MR.strings.action_filter_bookmarked),
            state = filterBookmarked,
            onClick = { screenModel.toggleFilter(LibraryPreferences::filterBookmarkedAnime) },
        )
        AppleInsetDivider(startIndent = 16.dp)
        TriStateItem(
            label = stringResource(MR.strings.completed),
            state = filterCompleted,
            onClick = { screenModel.toggleFilter(LibraryPreferences::filterCompletedAnime) },
        )
        // TODO: re-enable when custom intervals are ready for stable
        if (showCustomInterval) {
            AppleInsetDivider(startIndent = 16.dp)
            val filterIntervalCustom by screenModel.libraryPreferences.filterIntervalCustom.collectAsState()
            TriStateItem(
                label = stringResource(MR.strings.action_filter_interval_custom),
                state = filterIntervalCustom,
                onClick = { screenModel.toggleFilter { it.filterIntervalCustom } },
            )
        }
    }

    val trackers by screenModel.trackersFlow.collectAsState()
    when (trackers.size) {
        0 -> {
            // No trackers
        }

        1 -> {
            val service = trackers[0]
            val filterTracker by screenModel.libraryPreferences.filterTrackedAnime(
                service.id.toInt(),
            ).collectAsState()
            AppleGroupedCard(containerColor = cardColor) {
                TriStateItem(
                    label = stringResource(MR.strings.action_filter_tracked),
                    state = filterTracker,
                    onClick = { screenModel.toggleTracker(service.id.toInt()) },
                )
            }
        }

        else -> {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SheetSectionHeader(stringResource(MR.strings.action_filter_tracked))
                AppleGroupedCard(containerColor = cardColor) {
                    trackers.fastForEachIndexed { index, service ->
                        if (index > 0) {
                            AppleInsetDivider(startIndent = 16.dp)
                        }
                        val filterTracker by screenModel.libraryPreferences.filterTrackedAnime(
                            service.id.toInt(),
                        ).collectAsState()
                        TriStateItem(
                            label = service.name,
                            state = filterTracker,
                            onClick = { screenModel.toggleTracker(service.id.toInt()) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.SortPage(
    category: Category?,
    screenModel: AnimeLibrarySettingsViewModel,
) {
    val trackers by screenModel.trackersFlow.collectAsState()
    // SY -->
    val globalSortMode by screenModel.libraryPreferences.animeSortingMode.collectAsState()
    val sortingMode = if (screenModel.grouping == AnimeLibraryGroup.BY_DEFAULT) {
        category.sort.type
    } else {
        globalSortMode.type
    }
    val sortDescending = if (screenModel.grouping == AnimeLibraryGroup.BY_DEFAULT) {
        category.sort.isAscending
    } else {
        globalSortMode.isAscending
    }.not()
    // SY <--

    val options = remember(trackers.isEmpty()) {
        val trackerMeanPair = if (trackers.isNotEmpty()) {
            MR.strings.action_sort_tracker_score to AnimeLibrarySort.Type.TrackerMean
        } else {
            null
        }
        listOfNotNull(
            MR.strings.action_sort_alpha to AnimeLibrarySort.Type.Alphabetical,
            AYMR.strings.action_sort_total_episodes to AnimeLibrarySort.Type.TotalEpisodes,
            AYMR.strings.action_sort_last_seen to AnimeLibrarySort.Type.LastSeen,
            AYMR.strings.action_sort_last_anime_update to AnimeLibrarySort.Type.LastUpdate,
            AYMR.strings.action_sort_unseen_count to AnimeLibrarySort.Type.UnseenCount,
            AYMR.strings.action_sort_latest_episode to AnimeLibrarySort.Type.LatestEpisode,
            AYMR.strings.action_sort_episode_fetch_date to AnimeLibrarySort.Type.EpisodeFetchDate,
            MR.strings.action_sort_date_added to AnimeLibrarySort.Type.DateAdded,
            trackerMeanPair,
            AYMR.strings.action_sort_airing_time to AnimeLibrarySort.Type.AiringTime,
            MR.strings.action_sort_random to AnimeLibrarySort.Type.Random,
        )
    }

    AppleGroupedCard(containerColor = sheetGroupedCardColor()) {
        options.fastForEachIndexed { index, (titleRes, mode) ->
            if (index > 0) {
                AppleInsetDivider(startIndent = 16.dp)
            }
            if (mode == AnimeLibrarySort.Type.Random) {
                BaseSortItem(
                    label = stringResource(titleRes),
                    icon = Phosphor.Regular.ArrowClockwise
                        .takeIf { sortingMode == AnimeLibrarySort.Type.Random },
                    onClick = {
                        screenModel.setSort(category, mode, AnimeLibrarySort.Direction.Ascending)
                    },
                )
            } else {
                SortItem(
                    label = stringResource(titleRes),
                    sortDescending = sortDescending.takeIf { sortingMode == mode },
                    onClick = {
                        val isTogglingDirection = sortingMode == mode
                        val direction = when {
                            isTogglingDirection -> if (sortDescending) {
                                AnimeLibrarySort.Direction.Ascending
                            } else {
                                AnimeLibrarySort.Direction.Descending
                            }

                            else -> if (sortDescending) {
                                AnimeLibrarySort.Direction.Descending
                            } else {
                                AnimeLibrarySort.Direction.Ascending
                            }
                        }
                        screenModel.setSort(category, mode, direction)
                    },
                )
            }
        }
    }
}

private val displayModes = listOf(
    MR.strings.action_display_grid to LibraryDisplayMode.CompactGrid,
    MR.strings.action_display_comfortable_grid to LibraryDisplayMode.ComfortableGrid,
    MR.strings.action_display_cover_only_grid to LibraryDisplayMode.CoverOnlyGrid,
    MR.strings.action_display_list to LibraryDisplayMode.List,
)

@Composable
private fun ColumnScope.DisplayPage(
    screenModel: AnimeLibrarySettingsViewModel,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val cardColor = sheetGroupedCardColor()
    val pillColor = if (appleColors.isDark) appleColors.secondaryGroupedBackground else Color.White
    val displayMode by screenModel.libraryPreferences.displayMode.collectAsState()

    val configuration = LocalConfiguration.current
    val columnPreference = remember(configuration.orientation) {
        if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            screenModel.libraryPreferences.animeLandscapeColumns
        } else {
            screenModel.libraryPreferences.animePortraitColumns
        }
    }
    val columns by columnPreference.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SheetSectionHeader(stringResource(MR.strings.action_display_mode))
        AppleGroupedCard(containerColor = cardColor) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                displayModes.forEach { (titleRes, mode) ->
                    FilterChip(
                        selected = displayMode == mode,
                        onClick = {
                            haptics.segmentTick()
                            screenModel.setDisplayMode(mode)
                        },
                        shape = AppleShapes.Capsule,
                        label = {
                            Text(
                                text = stringResource(titleRes),
                                style = AppleTypography.footnote,
                            )
                        },
                    )
                }
            }
            AppleInsetDivider(startIndent = 16.dp)
            if (displayMode == LibraryDisplayMode.List) {
                SliderItem(
                    value = columns,
                    valueRange = 0..10,
                    label = stringResource(AYMR.strings.pref_library_rows),
                    valueText = if (columns > 0) {
                        columns.toString()
                    } else {
                        stringResource(MR.strings.label_auto)
                    },
                    onChange = columnPreference::set,
                    pillColor = pillColor,
                )
            } else {
                SliderItem(
                    value = columns,
                    valueRange = 0..10,
                    label = stringResource(MR.strings.pref_library_columns),
                    valueText = if (columns > 0) {
                        columns.toString()
                    } else {
                        stringResource(MR.strings.label_auto)
                    },
                    onChange = columnPreference::set,
                    pillColor = pillColor,
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SheetSectionHeader(stringResource(MR.strings.overlay_header))
        AppleGroupedCard(containerColor = cardColor) {
            SheetSwitchRow(
                label = stringResource(AYMR.strings.action_display_download_badge_anime),
                pref = screenModel.libraryPreferences.downloadBadge,
            )
            AppleInsetDivider(startIndent = 16.dp)
            SheetSwitchRow(
                label = stringResource(AYMR.strings.action_display_unseen_badge),
                pref = screenModel.libraryPreferences.unreadBadge,
            )
            AppleInsetDivider(startIndent = 16.dp)
            SheetSwitchRow(
                label = stringResource(MR.strings.action_display_local_badge),
                pref = screenModel.libraryPreferences.localBadge,
            )
            AppleInsetDivider(startIndent = 16.dp)
            SheetSwitchRow(
                label = stringResource(MR.strings.action_display_language_badge),
                pref = screenModel.libraryPreferences.languageBadge,
            )
            AppleInsetDivider(startIndent = 16.dp)
            SheetSwitchRow(
                label = stringResource(AYMR.strings.action_display_show_continue_reading_button),
                pref = screenModel.libraryPreferences.showContinueReadingButton,
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SheetSectionHeader(stringResource(MR.strings.tabs_header))
        AppleGroupedCard(containerColor = cardColor) {
            SheetSwitchRow(
                label = stringResource(MR.strings.action_display_show_tabs),
                pref = screenModel.libraryPreferences.categoryTabs,
            )
            AppleInsetDivider(startIndent = 16.dp)
            SheetSwitchRow(
                label = stringResource(MR.strings.action_display_show_number_of_items),
                pref = screenModel.libraryPreferences.categoryNumberOfItems,
            )
        }
    }
}

data class GroupMode(
    val int: Int,
    val nameRes: Int,
    val icon: ImageVector,
)

private fun groupTypeIcon(type: Int): ImageVector {
    return when (type) {
        AnimeLibraryGroup.BY_STATUS -> Phosphor.Regular.ClockCountdown
        AnimeLibraryGroup.BY_TRACK_STATUS -> Phosphor.Regular.ArrowsClockwise
        AnimeLibraryGroup.BY_SOURCE -> Phosphor.Regular.Compass
        AnimeLibraryGroup.BY_TAG -> Phosphor.Regular.Tag
        AnimeLibraryGroup.UNGROUPED -> Phosphor.Regular.SquaresFour
        else -> Phosphor.Regular.TagChevron
    }
}

@Composable
private fun ColumnScope.GroupPage(
    screenModel: AnimeLibrarySettingsViewModel,
    hasCategories: Boolean,
) {
    val trackers by screenModel.trackersFlow.collectAsState()
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    val groups = remember(hasCategories, trackers) {
        buildList {
            add(AnimeLibraryGroup.BY_DEFAULT)
            add(AnimeLibraryGroup.BY_SOURCE)
            add(AnimeLibraryGroup.BY_TAG)
            add(AnimeLibraryGroup.BY_STATUS)
            if (trackers.isNotEmpty()) {
                add(AnimeLibraryGroup.BY_TRACK_STATUS)
            }
            if (hasCategories) {
                add(AnimeLibraryGroup.UNGROUPED)
            }
        }.map {
            GroupMode(
                it,
                AnimeLibraryGroup.groupTypeStringRes(it, hasCategories),
                groupTypeIcon(it),
            )
        }
    }

    AppleGroupedCard(containerColor = sheetGroupedCardColor()) {
        groups.fastForEachIndexed { index, groupMode ->
            if (index > 0) {
                AppleInsetDivider(startIndent = 16.dp)
            }
            val selected = groupMode.int == screenModel.grouping
            val label = stringResource(groupMode.nameRes)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable {
                        haptics.segmentTick()
                        screenModel.setGrouping(groupMode.int)
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Icon(
                    imageVector = groupMode.icon,
                    contentDescription = label,
                    tint = if (selected) appleColors.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = label,
                    style = AppleTypography.subheadline,
                    modifier = Modifier.weight(1f),
                )
                if (selected) {
                    Icon(
                        imageVector = Phosphor.Regular.Check,
                        contentDescription = null,
                        tint = appleColors.accent,
                    )
                }
            }
        }
    }
}
