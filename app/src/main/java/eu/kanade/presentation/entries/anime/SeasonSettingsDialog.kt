package eu.kanade.presentation.entries.anime

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import aniyomi.domain.anime.SeasonDisplayMode
import eu.kanade.domain.entries.anime.model.seasonDownloadedFilter
import eu.kanade.presentation.components.TabbedDialog
import eu.kanade.presentation.components.TabbedDialogPaddings
import kotlinx.collections.immutable.persistentListOf
import mihon.app.di.appGraph
import tachiyomi.core.common.preference.TriState
import tachiyomi.domain.entries.anime.model.Anime
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.HeadingItem
import tachiyomi.presentation.core.components.LabeledCheckbox
import tachiyomi.presentation.core.components.RadioItem
import tachiyomi.presentation.core.components.SettingsChipRow
import tachiyomi.presentation.core.components.SettingsItemsPaddings
import tachiyomi.presentation.core.components.SliderItem
import tachiyomi.presentation.core.components.SortItem
import tachiyomi.presentation.core.components.TriStateItem
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun SeasonSettingsDialog(
    onDismissRequest: () -> Unit,
    anime: Anime? = null,

    // Filter page
    onDownloadFilterChanged: (TriState) -> Unit,
    onUnseenFilterChanged: (TriState) -> Unit,
    onStartedFilterChanged: (TriState) -> Unit,
    onCompletedFilterChanged: (TriState) -> Unit,
    onBookmarkedFilterChanged: (TriState) -> Unit,
    onFillermarkedFilterChanged: (TriState) -> Unit,

    // Sort page
    onSortModeChanged: (Long) -> Unit,

    // Display page
    onDisplayGridModeChanged: (SeasonDisplayMode) -> Unit,
    onDisplayGridSizeChanged: (Int) -> Unit,
    onOverlayDownloadedChanged: (Boolean) -> Unit,
    onOverlayUnseenChanged: (Boolean) -> Unit,
    onOverlayLocalChanged: (Boolean) -> Unit,
    onOverlayLangChanged: (Boolean) -> Unit,
    onOverlayContinueChanged: (Boolean) -> Unit,
    onDisplayModeChanged: (Long) -> Unit,

    // Overflow action
    onSetAsDefault: (applyToExistingAnime: Boolean) -> Unit,
) {
    var showSetAsDefaultDialog by rememberSaveable { mutableStateOf(false) }
    if (showSetAsDefaultDialog) {
        SetAsDefaultDialog(
            onDismissRequest = { showSetAsDefaultDialog = false },
            isEpisode = false,
            onConfirmed = onSetAsDefault,
        )
    }

    val context = LocalContext.current
    val downloadedOnly = remember { context.appGraph.basePreferences.downloadedOnly.get() }
    val haptics = currentAppleHaptics()

    TabbedDialog(
        onDismissRequest = onDismissRequest,
        tabTitles = persistentListOf(
            stringResource(MR.strings.action_filter),
            stringResource(MR.strings.action_sort),
            stringResource(MR.strings.action_display),
        ),
        tabOverflowMenuContent = { closeMenu ->
            val interactionSource = remember { MutableInteractionSource() }
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(MR.strings.set_chapter_settings_as_default),
                        style = AppleTypography.callout,
                    )
                },
                onClick = {
                    haptics.lightImpact()
                    showSetAsDefaultDialog = true
                    closeMenu()
                },
                interactionSource = interactionSource,
                modifier = Modifier.applePressable(pressedScale = 0.97f, interactionSource = interactionSource),
            )
        },
    ) { page ->
        Column(
            modifier = Modifier
                .padding(vertical = TabbedDialogPaddings.Vertical)
                .verticalScroll(rememberScrollState()),
        ) {
            when (page) {
                0 -> {
                    SeasonFilterPage(
                        downloadFilter = anime?.seasonDownloadedFilter(downloadedOnly) ?: TriState.DISABLED,
                        onDownloadFilterChanged = onDownloadFilterChanged
                            .takeUnless { downloadedOnly },
                        unseenFilter = anime?.seasonUnseenFilter ?: TriState.DISABLED,
                        onUnseenFilterChanged = onUnseenFilterChanged,
                        startedFilter = anime?.seasonStartedFilter ?: TriState.DISABLED,
                        onStartedFilterChanged = onStartedFilterChanged,
                        completedFilter = anime?.seasonCompletedFilter ?: TriState.DISABLED,
                        onCompletedFilterChanged = onCompletedFilterChanged,
                        bookmarkedFilter = anime?.seasonBookmarkedFilter ?: TriState.DISABLED,
                        onBookmarkedFilterChanged = onBookmarkedFilterChanged,
                        fillermarkedFilter = anime?.seasonFillermarkedFilter ?: TriState.DISABLED,
                        onFillermarkedFilterChanged = onFillermarkedFilterChanged,
                    )
                }

                1 -> {
                    SeasonSortPage(
                        sortingMode = anime?.seasonSorting ?: 0,
                        sortDescending = anime?.seasonSortDescending() ?: false,
                        onItemSelected = onSortModeChanged,
                    )
                }

                2 -> {
                    SeasonDisplayPage(
                        displayGridMode = anime?.seasonDisplayGridMode ?: SeasonDisplayMode.CompactGrid,
                        displayGridModeChange = onDisplayGridModeChanged,
                        displayGridModeSize = anime?.seasonDisplayGridSize ?: 0,
                        displayGridModeSizeChange = onDisplayGridSizeChanged,
                        overlayDownloaded = anime?.seasonDownloadedOverlay ?: false,
                        overlayDownloadedChange = onOverlayDownloadedChanged,
                        overlayUnseen = anime?.seasonUnseenOverlay ?: true,
                        overlayUnseenChange = onOverlayUnseenChanged,
                        overlayLocal = anime?.seasonLocalOverlay ?: true,
                        overlayLocalChange = onOverlayLocalChanged,
                        overlayLang = anime?.seasonLangOverlay ?: false,
                        overlayLangChange = onOverlayLangChanged,
                        overlayContinue = anime?.seasonContinueOverlay ?: true,
                        overlayContinueChange = onOverlayContinueChanged,
                        displayMode = anime?.seasonDisplayMode ?: 0L,
                        displayModeChange = onDisplayModeChanged,
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.SeasonFilterPage(
    downloadFilter: TriState,
    onDownloadFilterChanged: ((TriState) -> Unit)?,
    unseenFilter: TriState,
    onUnseenFilterChanged: (TriState) -> Unit,
    startedFilter: TriState,
    onStartedFilterChanged: (TriState) -> Unit,
    completedFilter: TriState,
    onCompletedFilterChanged: (TriState) -> Unit,
    bookmarkedFilter: TriState,
    onBookmarkedFilterChanged: (TriState) -> Unit,
    fillermarkedFilter: TriState,
    onFillermarkedFilterChanged: (TriState) -> Unit,
) {
    AppleGroupedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = AppleShapes.Medium,
        containerColor = LocalAppleColors.current.tertiaryGroupedBackground,
    ) {
        TriStateItem(
            label = stringResource(MR.strings.label_downloaded),
            state = downloadFilter,
            onClick = onDownloadFilterChanged,
        )
        AppleInsetDivider(startIndent = 16.dp)
        TriStateItem(
            label = stringResource(AYMR.strings.action_filter_unseen),
            state = unseenFilter,
            onClick = onUnseenFilterChanged,
        )
        AppleInsetDivider(startIndent = 16.dp)
        TriStateItem(
            label = stringResource(MR.strings.label_started),
            state = startedFilter,
            onClick = onStartedFilterChanged,
        )
        AppleInsetDivider(startIndent = 16.dp)
        TriStateItem(
            label = stringResource(MR.strings.completed),
            state = completedFilter,
            onClick = onCompletedFilterChanged,
        )
        AppleInsetDivider(startIndent = 16.dp)
        TriStateItem(
            label = stringResource(MR.strings.action_filter_bookmarked),
            state = bookmarkedFilter,
            onClick = onBookmarkedFilterChanged,
        )
        AppleInsetDivider(startIndent = 16.dp)
        TriStateItem(
            label = stringResource(AYMR.strings.action_filter_fillermarked),
            state = fillermarkedFilter,
            onClick = onFillermarkedFilterChanged,
        )
    }
}

@Composable
private fun ColumnScope.SeasonSortPage(
    sortingMode: Long,
    sortDescending: Boolean,
    onItemSelected: (Long) -> Unit,
) {
    val sortOptions = listOf(
        MR.strings.sort_by_source to Anime.SEASON_SORT_SOURCE,
        AYMR.strings.sort_by_season_number to Anime.SEASON_SORT_SEASON,
        MR.strings.sort_by_upload_date to Anime.SEASON_SORT_UPLOAD,
        MR.strings.action_sort_alpha to Anime.SEASON_SORT_ALPHABET,
        AYMR.strings.action_sort_unseen_count to Anime.SEASON_SORT_COUNT,
        AYMR.strings.action_sort_last_seen to Anime.SEASON_SORT_LAST_SEEN,
        AYMR.strings.action_sort_episode_fetch_date to Anime.SEASON_SORT_FETCHED,
    )
    AppleGroupedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = AppleShapes.Medium,
        containerColor = LocalAppleColors.current.tertiaryGroupedBackground,
    ) {
        sortOptions.forEachIndexed { index, (titleRes, mode) ->
            if (index > 0) {
                AppleInsetDivider(startIndent = 16.dp)
            }
            SortItem(
                label = stringResource(titleRes),
                sortDescending = sortDescending.takeIf { sortingMode == mode },
                onClick = { onItemSelected(mode) },
            )
        }
    }
}

private val displayModes = listOf(
    MR.strings.action_display_grid to SeasonDisplayMode.CompactGrid,
    MR.strings.action_display_comfortable_grid to SeasonDisplayMode.ComfortableGrid,
    MR.strings.action_display_cover_only_grid to SeasonDisplayMode.CoverOnlyGrid,
    MR.strings.action_display_list to SeasonDisplayMode.List,
)

@Composable
private fun ColumnScope.SeasonDisplayPage(
    displayGridMode: SeasonDisplayMode,
    displayGridModeChange: (SeasonDisplayMode) -> Unit,
    displayGridModeSize: Int,
    displayGridModeSizeChange: (Int) -> Unit,
    overlayDownloaded: Boolean,
    overlayDownloadedChange: (Boolean) -> Unit,
    overlayUnseen: Boolean,
    overlayUnseenChange: (Boolean) -> Unit,
    overlayLocal: Boolean,
    overlayLocalChange: (Boolean) -> Unit,
    overlayLang: Boolean,
    overlayLangChange: (Boolean) -> Unit,
    overlayContinue: Boolean,
    overlayContinueChange: (Boolean) -> Unit,
    displayMode: Long,
    displayModeChange: (Long) -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    SettingsChipRow(MR.strings.action_display_mode) {
        displayModes.map { (titleRes, mode) ->
            val selected = displayGridMode == mode
            val interactionSource = remember { MutableInteractionSource() }
            FilterChip(
                selected = selected,
                onClick = {
                    haptics.segmentTick()
                    displayGridModeChange(mode)
                },
                shape = AppleShapes.Capsule,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = appleColors.accent.copy(alpha = 0.18f),
                    selectedLabelColor = appleColors.accent,
                ),
                interactionSource = interactionSource,
                modifier = Modifier.applePressable(pressedScale = 0.96f, interactionSource = interactionSource),
                label = {
                    Text(
                        text = stringResource(titleRes),
                        style = AppleTypography.caption1,
                    )
                },
            )
        }
    }

    if (displayGridMode == SeasonDisplayMode.List) {
        SliderItem(
            value = displayGridModeSize,
            valueRange = 0..10,
            label = stringResource(AYMR.strings.pref_library_rows),
            valueText = if (displayGridModeSize > 0) {
                displayGridModeSize.toString()
            } else {
                stringResource(MR.strings.label_auto)
            },
            onChange = { displayGridModeSizeChange(it) },
            pillColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        )
    } else {
        SliderItem(
            value = displayGridModeSize,
            valueRange = 0..10,
            label = stringResource(MR.strings.pref_library_columns),
            valueText = if (displayGridModeSize > 0) {
                displayGridModeSize.toString()
            } else {
                stringResource(MR.strings.label_auto)
            },
            onChange = { displayGridModeSizeChange(it) },
            pillColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        )
    }

    HeadingItem(MR.strings.overlay_header)
    AppleGroupedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = AppleShapes.Medium,
        containerColor = appleColors.tertiaryGroupedBackground,
    ) {
        LabeledCheckbox(
            label = stringResource(AYMR.strings.action_display_download_badge_anime),
            checked = overlayDownloaded,
            onCheckedChange = overlayDownloadedChange,
            modifier = Modifier.padding(horizontal = SettingsItemsPaddings.Horizontal),
        )
        AppleInsetDivider(startIndent = 16.dp)
        LabeledCheckbox(
            label = stringResource(AYMR.strings.action_display_unseen_badge),
            checked = overlayUnseen,
            onCheckedChange = overlayUnseenChange,
            modifier = Modifier.padding(horizontal = SettingsItemsPaddings.Horizontal),
        )
        AppleInsetDivider(startIndent = 16.dp)
        LabeledCheckbox(
            label = stringResource(MR.strings.action_display_local_badge),
            checked = overlayLocal,
            onCheckedChange = overlayLocalChange,
            modifier = Modifier.padding(horizontal = SettingsItemsPaddings.Horizontal),
        )
        AppleInsetDivider(startIndent = 16.dp)
        LabeledCheckbox(
            label = stringResource(MR.strings.action_display_language_badge),
            checked = overlayLang,
            onCheckedChange = overlayLangChange,
            modifier = Modifier.padding(horizontal = SettingsItemsPaddings.Horizontal),
        )
        AppleInsetDivider(startIndent = 16.dp)
        LabeledCheckbox(
            label = stringResource(AYMR.strings.action_display_show_continue_watching_button),
            checked = overlayContinue,
            onCheckedChange = overlayContinueChange,
            modifier = Modifier.padding(horizontal = SettingsItemsPaddings.Horizontal),
        )
    }

    HeadingItem(AYMR.strings.action_display_grid_mode)
    val seasonDisplayModes = listOf(
        MR.strings.show_title to Anime.SEASON_DISPLAY_MODE_SOURCE,
        AYMR.strings.show_season_number to Anime.SEASON_DISPLAY_MODE_NUMBER,
    )
    AppleGroupedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = AppleShapes.Medium,
        containerColor = appleColors.tertiaryGroupedBackground,
    ) {
        seasonDisplayModes.forEachIndexed { index, (titleRes, mode) ->
            if (index > 0) {
                AppleInsetDivider(startIndent = 16.dp)
            }
            RadioItem(
                label = stringResource(titleRes),
                selected = displayMode == mode,
                onClick = { displayModeChange(mode) },
            )
        }
    }
}
