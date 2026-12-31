package eu.kanade.presentation.library.manga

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
import eu.kanade.tachiyomi.ui.library.manga.MangaLibrarySettingsViewModel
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
import tachiyomi.domain.library.manga.model.MangaLibraryGroup
import tachiyomi.domain.library.manga.model.MangaLibrarySort
import tachiyomi.domain.library.manga.model.sort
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
fun MangaLibrarySettingsDialog(
    onDismissRequest: () -> Unit,
    viewModel: MangaLibrarySettingsViewModel,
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
                            viewModel = viewModel,
                        )

                        1 -> SortPage(
                            category = category,
                            viewModel = viewModel,
                        )

                        2 -> DisplayPage(
                            viewModel = viewModel,
                        )

                        // SY -->
                        3 -> GroupPage(
                            viewModel = viewModel,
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
    viewModel: MangaLibrarySettingsViewModel,
) {
    val filterDownloaded by viewModel.libraryPreferences.filterDownloadedManga.collectAsState()
    val downloadedOnly by viewModel.preferences.downloadedOnly.collectAsState()
    val autoUpdateMangaRestrictions by viewModel.libraryPreferences.autoUpdateMangaRestrictions.collectAsState()
    val filterUnread by viewModel.libraryPreferences.filterUnread.collectAsState()
    val filterStarted by viewModel.libraryPreferences.filterStarted.collectAsState()
    val filterBookmarked by viewModel.libraryPreferences.filterBookmarked.collectAsState()
    val filterCompleted by viewModel.libraryPreferences.filterCompleted.collectAsState()
    val showCustomInterval = (!isReleaseBuildType) &&
        LibraryPreferences.ENTRY_OUTSIDE_RELEASE_PERIOD in autoUpdateMangaRestrictions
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
            onClick = { viewModel.toggleFilter(LibraryPreferences::filterDownloadedManga) },
        )
        AppleInsetDivider(startIndent = 16.dp)
        TriStateItem(
            label = stringResource(MR.strings.action_filter_unread),
            state = filterUnread,
            onClick = { viewModel.toggleFilter { it.filterUnread } },
        )
        AppleInsetDivider(startIndent = 16.dp)
        TriStateItem(
            label = stringResource(MR.strings.label_started),
            state = filterStarted,
            onClick = { viewModel.toggleFilter(LibraryPreferences::filterStarted) },
        )
        AppleInsetDivider(startIndent = 16.dp)
        TriStateItem(
            label = stringResource(MR.strings.action_filter_bookmarked),
            state = filterBookmarked,
            onClick = { viewModel.toggleFilter(LibraryPreferences::filterBookmarked) },
        )
        AppleInsetDivider(startIndent = 16.dp)
        TriStateItem(
            label = stringResource(MR.strings.completed),
            state = filterCompleted,
            onClick = { viewModel.toggleFilter(LibraryPreferences::filterCompleted) },
        )

        // TODO: re-enable when custom intervals are ready for stable
        if (showCustomInterval) {
            AppleInsetDivider(startIndent = 16.dp)
            val filterIntervalCustom by viewModel.libraryPreferences.filterIntervalCustom.collectAsState()
            TriStateItem(
                label = stringResource(MR.strings.action_filter_interval_custom),
                state = filterIntervalCustom,
                onClick = { viewModel.toggleFilter { it.filterIntervalCustom } },
            )
        }
    }

    val trackers by viewModel.trackersFlow.collectAsState()
    when (trackers.size) {
        0 -> {
            // No trackers
        }

        1 -> {
            val service = trackers[0]
            val filterTracker by viewModel.libraryPreferences.filterTrackedManga(
                service.id.toInt(),
            ).collectAsState()
            AppleGroupedCard(containerColor = cardColor) {
                TriStateItem(
                    label = stringResource(MR.strings.action_filter_tracked),
                    state = filterTracker,
                    onClick = { viewModel.toggleTracker(service.id.toInt()) },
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
                        val filterTracker by viewModel.libraryPreferences.filterTrackedManga(
                            service.id.toInt(),
                        ).collectAsState()
                        TriStateItem(
                            label = service.name,
                            state = filterTracker,
                            onClick = { viewModel.toggleTracker(service.id.toInt()) },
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
    viewModel: MangaLibrarySettingsViewModel,
) {
    val trackers by viewModel.trackersFlow.collectAsState()
    // SY -->
    val globalSortMode by viewModel.libraryPreferences.mangaSortingMode.collectAsState()
    val sortingMode = if (viewModel.grouping == MangaLibraryGroup.BY_DEFAULT) {
        category.sort.type
    } else {
        globalSortMode.type
    }
    val sortDescending = if (viewModel.grouping == MangaLibraryGroup.BY_DEFAULT) {
        category.sort.isAscending
    } else {
        globalSortMode.isAscending
    }.not()
    // SY <--

    val options = remember(trackers.isEmpty()) {
        val trackerMeanPair = if (trackers.isNotEmpty()) {
            MR.strings.action_sort_tracker_score to MangaLibrarySort.Type.TrackerMean
        } else {
            null
        }
        listOfNotNull(
            MR.strings.action_sort_alpha to MangaLibrarySort.Type.Alphabetical,
            MR.strings.action_sort_total to MangaLibrarySort.Type.TotalChapters,
            MR.strings.action_sort_last_read to MangaLibrarySort.Type.LastRead,
            AYMR.strings.action_sort_last_manga_update to MangaLibrarySort.Type.LastUpdate,
            MR.strings.action_sort_unread_count to MangaLibrarySort.Type.UnreadCount,
            MR.strings.action_sort_latest_chapter to MangaLibrarySort.Type.LatestChapter,
            MR.strings.action_sort_chapter_fetch_date to MangaLibrarySort.Type.ChapterFetchDate,
            MR.strings.action_sort_date_added to MangaLibrarySort.Type.DateAdded,
            trackerMeanPair,
            MR.strings.action_sort_random to MangaLibrarySort.Type.Random,
        )
    }

    AppleGroupedCard(containerColor = sheetGroupedCardColor()) {
        options.fastForEachIndexed { index, (titleRes, mode) ->
            if (index > 0) {
                AppleInsetDivider(startIndent = 16.dp)
            }
            if (mode == MangaLibrarySort.Type.Random) {
                BaseSortItem(
                    label = stringResource(titleRes),
                    icon = Phosphor.Regular.ArrowClockwise
                        .takeIf { sortingMode == MangaLibrarySort.Type.Random },
                    onClick = {
                        viewModel.setSort(category, mode, MangaLibrarySort.Direction.Ascending)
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
                                MangaLibrarySort.Direction.Ascending
                            } else {
                                MangaLibrarySort.Direction.Descending
                            }

                            else -> if (sortDescending) {
                                MangaLibrarySort.Direction.Descending
                            } else {
                                MangaLibrarySort.Direction.Ascending
                            }
                        }
                        viewModel.setSort(category, mode, direction)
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
    viewModel: MangaLibrarySettingsViewModel,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val cardColor = sheetGroupedCardColor()
    val pillColor = if (appleColors.isDark) appleColors.secondaryGroupedBackground else Color.White
    val displayMode by viewModel.libraryPreferences.displayMode.collectAsState()

    val configuration = LocalConfiguration.current
    val columnPreference = remember(configuration.orientation) {
        if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            viewModel.libraryPreferences.mangaLandscapeColumns
        } else {
            viewModel.libraryPreferences.mangaPortraitColumns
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
                            viewModel.setDisplayMode(mode)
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
                label = stringResource(MR.strings.action_display_download_badge),
                pref = viewModel.libraryPreferences.downloadBadge,
            )
            AppleInsetDivider(startIndent = 16.dp)
            SheetSwitchRow(
                label = stringResource(MR.strings.action_display_unread_badge),
                pref = viewModel.libraryPreferences.unreadBadge,
            )
            AppleInsetDivider(startIndent = 16.dp)
            SheetSwitchRow(
                label = stringResource(MR.strings.action_display_local_badge),
                pref = viewModel.libraryPreferences.localBadge,
            )
            AppleInsetDivider(startIndent = 16.dp)
            SheetSwitchRow(
                label = stringResource(MR.strings.action_display_language_badge),
                pref = viewModel.libraryPreferences.languageBadge,
            )
            AppleInsetDivider(startIndent = 16.dp)
            SheetSwitchRow(
                label = stringResource(AYMR.strings.action_display_show_continue_reading_button),
                pref = viewModel.libraryPreferences.showContinueReadingButton,
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SheetSectionHeader(stringResource(MR.strings.tabs_header))
        AppleGroupedCard(containerColor = cardColor) {
            SheetSwitchRow(
                label = stringResource(MR.strings.action_display_show_tabs),
                pref = viewModel.libraryPreferences.categoryTabs,
            )
            AppleInsetDivider(startIndent = 16.dp)
            SheetSwitchRow(
                label = stringResource(MR.strings.action_display_show_number_of_items),
                pref = viewModel.libraryPreferences.categoryNumberOfItems,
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
        MangaLibraryGroup.BY_STATUS -> Phosphor.Regular.ClockCountdown
        MangaLibraryGroup.BY_TRACK_STATUS -> Phosphor.Regular.ArrowsClockwise
        MangaLibraryGroup.BY_SOURCE -> Phosphor.Regular.Compass
        MangaLibraryGroup.BY_TAG -> Phosphor.Regular.Tag
        MangaLibraryGroup.UNGROUPED -> Phosphor.Regular.SquaresFour
        else -> Phosphor.Regular.TagChevron
    }
}

@Composable
private fun ColumnScope.GroupPage(
    viewModel: MangaLibrarySettingsViewModel,
    hasCategories: Boolean,
) {
    val trackers by viewModel.trackersFlow.collectAsState()
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    val groups = remember(hasCategories, trackers) {
        buildList {
            add(MangaLibraryGroup.BY_DEFAULT)
            add(MangaLibraryGroup.BY_SOURCE)
            add(MangaLibraryGroup.BY_TAG)
            add(MangaLibraryGroup.BY_STATUS)
            if (trackers.isNotEmpty()) {
                add(MangaLibraryGroup.BY_TRACK_STATUS)
            }
            if (hasCategories) {
                add(MangaLibraryGroup.UNGROUPED)
            }
        }.map {
            GroupMode(
                it,
                MangaLibraryGroup.groupTypeStringRes(it, hasCategories),
                groupTypeIcon(it),
            )
        }
    }

    AppleGroupedCard(containerColor = sheetGroupedCardColor()) {
        groups.fastForEachIndexed { index, groupMode ->
            if (index > 0) {
                AppleInsetDivider(startIndent = 16.dp)
            }
            val selected = groupMode.int == viewModel.grouping
            val label = stringResource(groupMode.nameRes)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable {
                        haptics.segmentTick()
                        viewModel.setGrouping(groupMode.int)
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
