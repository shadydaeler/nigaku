package eu.kanade.presentation.entries.anime

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import eu.kanade.domain.entries.anime.model.downloadedFilter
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
import tachiyomi.presentation.core.components.CheckboxItem
import tachiyomi.presentation.core.components.LabeledCheckbox
import tachiyomi.presentation.core.components.RadioItem
import tachiyomi.presentation.core.components.SortItem
import tachiyomi.presentation.core.components.TriStateItem
import tachiyomi.presentation.core.components.material.AlertDialogContent
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun EpisodeSettingsDialog(
    onDismissRequest: () -> Unit,
    anime: Anime? = null,
    onDownloadFilterChanged: (TriState) -> Unit,
    onUnseenFilterChanged: (TriState) -> Unit,
    onBookmarkedFilterChanged: (TriState) -> Unit,
    onFillermarkedFilterChanged: (TriState) -> Unit,
    onSortModeChanged: (Long) -> Unit,
    onDisplayModeChanged: (Long) -> Unit,
    onShowPreviewsEnabled: (Long) -> Unit,
    onShowSummariesEnabled: (Long) -> Unit,
    onSetAsDefault: (applyToExistingAnime: Boolean) -> Unit,
    onResetToDefault: (() -> Unit)? = null,
) {
    var showSetAsDefaultDialog by rememberSaveable { mutableStateOf(false) }
    if (showSetAsDefaultDialog) {
        SetAsDefaultDialog(
            onDismissRequest = { showSetAsDefaultDialog = false },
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
            if (onResetToDefault != null) {
                val resetInteractionSource = remember { MutableInteractionSource() }
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(MR.strings.action_reset),
                            style = AppleTypography.callout,
                        )
                    },
                    onClick = {
                        haptics.lightImpact()
                        onResetToDefault()
                        closeMenu()
                    },
                    interactionSource = resetInteractionSource,
                    modifier = Modifier.applePressable(
                        pressedScale = 0.97f,
                        interactionSource = resetInteractionSource,
                    ),
                )
            }
        },
    ) { page ->
        Column(
            modifier = Modifier
                .padding(vertical = TabbedDialogPaddings.Vertical)
                .verticalScroll(rememberScrollState()),
        ) {
            when (page) {
                0 -> {
                    FilterPage(
                        downloadFilter = anime?.downloadedFilter(downloadedOnly) ?: TriState.DISABLED,
                        onDownloadFilterChanged = onDownloadFilterChanged
                            .takeUnless { downloadedOnly },
                        unseenFilter = anime?.unseenFilter ?: TriState.DISABLED,
                        onUnseenFilterChanged = onUnseenFilterChanged,
                        bookmarkedFilter = anime?.bookmarkedFilter ?: TriState.DISABLED,
                        onBookmarkedFilterChanged = onBookmarkedFilterChanged,
                        fillermarkedFilter = anime?.fillermarkedFilter ?: TriState.DISABLED,
                        onFillermarkedFilterChanged = onFillermarkedFilterChanged,
                    )
                }

                1 -> {
                    SortPage(
                        sortingMode = anime?.sorting ?: 0,
                        sortDescending = anime?.sortDescending() ?: false,
                        onItemSelected = onSortModeChanged,
                    )
                }

                2 -> {
                    DisplayPage(
                        displayMode = anime?.displayMode ?: 0,
                        onDisplayModeChanged = onDisplayModeChanged,
                        showPreviews = anime?.showPreviews() ?: true,
                        onShowPreviewsEnabled = onShowPreviewsEnabled,
                        showSummaries = anime?.showSummaries() ?: true,
                        onShowSummariesEnabled = onShowSummariesEnabled,
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.FilterPage(
    downloadFilter: TriState,
    onDownloadFilterChanged: ((TriState) -> Unit)?,
    unseenFilter: TriState,
    onUnseenFilterChanged: (TriState) -> Unit,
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
private fun ColumnScope.SortPage(
    sortingMode: Long,
    sortDescending: Boolean,
    onItemSelected: (Long) -> Unit,
) {
    val sortOptions = listOf(
        MR.strings.sort_by_source to Anime.EPISODE_SORTING_SOURCE,
        AYMR.strings.sort_by_episode_number to Anime.EPISODE_SORTING_NUMBER,
        MR.strings.sort_by_upload_date to Anime.EPISODE_SORTING_UPLOAD_DATE,
        MR.strings.action_sort_alpha to Anime.EPISODE_SORTING_ALPHABET,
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

@Composable
private fun ColumnScope.DisplayPage(
    displayMode: Long,
    onDisplayModeChanged: (Long) -> Unit,
    showPreviews: Boolean,
    onShowPreviewsEnabled: (Long) -> Unit,
    showSummaries: Boolean,
    onShowSummariesEnabled: (Long) -> Unit,
) {
    val displayOptions = listOf(
        MR.strings.show_title to Anime.EPISODE_DISPLAY_NAME,
        AYMR.strings.show_episode_number to Anime.EPISODE_DISPLAY_NUMBER,
    )
    AppleGroupedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = AppleShapes.Medium,
        containerColor = LocalAppleColors.current.tertiaryGroupedBackground,
    ) {
        displayOptions.forEachIndexed { index, (titleRes, mode) ->
            if (index > 0) {
                AppleInsetDivider(startIndent = 16.dp)
            }
            RadioItem(
                label = stringResource(titleRes),
                selected = displayMode == mode,
                onClick = { onDisplayModeChanged(mode) },
            )
        }
    }

    AppleGroupedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = AppleShapes.Medium,
        containerColor = LocalAppleColors.current.tertiaryGroupedBackground,
    ) {
        val showPreviewsFlag = if (showPreviews) Anime.EPISODE_SHOW_NOT_PREVIEWS else Anime.EPISODE_SHOW_PREVIEWS
        CheckboxItem(
            label = stringResource(AYMR.strings.show_episode_previews),
            checked = showPreviews,
            onClick = { onShowPreviewsEnabled(showPreviewsFlag) },
        )
        AppleInsetDivider(startIndent = 16.dp)
        val showSummariesFlag = if (showSummaries) Anime.EPISODE_SHOW_NOT_SUMMARIES else Anime.EPISODE_SHOW_SUMMARIES
        CheckboxItem(
            label = stringResource(AYMR.strings.show_episode_summaries),
            checked = showSummaries,
            onClick = { onShowSummariesEnabled(showSummariesFlag) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SetAsDefaultDialog(
    onDismissRequest: () -> Unit,
    isEpisode: Boolean = true,
    onConfirmed: (optionalChecked: Boolean) -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    var optionalChecked by rememberSaveable { mutableStateOf(false) }

    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
    ) {
        AlertDialogContent(
            title = {
                Text(
                    text = if (isEpisode) {
                        stringResource(AYMR.strings.episode_settings)
                    } else {
                        stringResource(AYMR.strings.season_settings)
                    },
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(MR.strings.confirm_set_chapter_settings),
                        style = AppleTypography.footnote,
                    )

                    LabeledCheckbox(
                        label = stringResource(AYMR.strings.also_set_episode_settings_for_library),
                        checked = optionalChecked,
                        onCheckedChange = { optionalChecked = it },
                    )
                }
            },
            buttons = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextButton(
                        onClick = {
                            haptics.reject()
                            onDismissRequest()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                    ) {
                        Text(text = stringResource(MR.strings.action_cancel))
                    }
                    TextButton(
                        onClick = {
                            haptics.confirm()
                            onConfirmed(optionalChecked)
                            onDismissRequest()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                    ) {
                        Text(
                            text = stringResource(MR.strings.action_ok),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
        )
    }
}
