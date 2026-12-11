package eu.kanade.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AdaptiveSheet
import eu.kanade.tachiyomi.ui.home.HeroSource
import eu.kanade.tachiyomi.ui.home.HomeFeedScreenModel
import eu.kanade.tachiyomi.ui.home.HomeMediaFilter
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Check
import mihon.icons.materialsymbols.rounded.Close
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGlassIconButton
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleSegmentedControl
import tachiyomi.presentation.core.apple.AppleSwitch
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.SliderItem
import tachiyomi.presentation.core.i18n.stringResource

/**
 * Apple-style grouped modal bottom sheet (AdaptiveSheet) for customizing the Home Feed.
 */
@Composable
fun HomeFeedSettingsDialog(
    state: HomeFeedScreenModel.State,
    onToggleSection: (String) -> Unit,
    onSetMediaFilter: (HomeMediaFilter) -> Unit,
    onToggleAutoScrollHero: () -> Unit,
    onSetHeroSource: (HeroSource) -> Unit,
    onSetItemsPerSection: (Int) -> Unit,
    onToggleHideCompleted: () -> Unit,
    onToggleEnableTmdb: () -> Unit,
    onToggleEnableAnilist: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val appleColors = LocalAppleColors.current

    AdaptiveSheet(
        onDismissRequest = onDismissRequest,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 660.dp),
        ) {
            // Sheet header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(MR.strings.customize_home_feed),
                    style = AppleTypography.title3,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                AppleGlassIconButton(
                    onClick = onDismissRequest,
                    size = 34.dp,
                ) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.Close,
                        contentDescription = stringResource(MR.strings.action_close),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            AppleInsetDivider(startIndent = 0.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(appleColors.groupedBackground)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // 1. Content Filter & Items per Section
                SettingsSectionBlock(title = stringResource(MR.strings.content_filter_title)) {
                    val mediaOptions = listOf(
                        HomeMediaFilter.ALL to stringResource(MR.strings.home_media_filter_all),
                        HomeMediaFilter.VIDEO_ONLY to stringResource(MR.strings.home_media_filter_video),
                        HomeMediaFilter.MANGA_ONLY to stringResource(MR.strings.home_media_filter_manga),
                    )
                    val selectedFilterIdx = mediaOptions
                        .indexOfFirst { it.first == state.mediaFilter }
                        .coerceAtLeast(0)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        AppleSegmentedControl(
                            items = mediaOptions.map { it.second },
                            selectedIndex = selectedFilterIdx,
                            onSelect = { idx -> onSetMediaFilter(mediaOptions[idx].first) },
                        )
                    }

                    AppleInsetDivider()

                    SliderItem(
                        value = state.itemsPerSection.coerceIn(6, 24),
                        valueRange = 6..24,
                        label = stringResource(MR.strings.items_per_section),
                        valueText = stringResource(MR.strings.items_count_format, state.itemsPerSection),
                        onChange = onSetItemsPerSection,
                        pillColor = appleColors.tertiaryGroupedBackground,
                    )

                    AppleInsetDivider()

                    SheetSwitchRow(
                        label = stringResource(MR.strings.hide_completed_recommended),
                        checked = state.hideCompletedInRecommended,
                        onToggle = onToggleHideCompleted,
                    )

                    AppleInsetDivider()

                    SheetSwitchRow(
                        label = stringResource(MR.strings.home_enable_tmdb),
                        checked = state.enableTmdb,
                        onToggle = onToggleEnableTmdb,
                    )

                    AppleInsetDivider()

                    SheetSwitchRow(
                        label = stringResource(MR.strings.home_enable_anilist),
                        checked = state.enableAnilist,
                        onToggle = onToggleEnableAnilist,
                    )
                }

                // 2. Featured Carousel & Hero Source
                SettingsSectionBlock(title = stringResource(MR.strings.show_featured)) {
                    SheetSwitchRow(
                        label = stringResource(MR.strings.auto_scroll_hero),
                        checked = state.autoScrollHero,
                        onToggle = onToggleAutoScrollHero,
                    )

                    AppleInsetDivider()

                    val heroSources = listOf(
                        HeroSource.BOTH to stringResource(MR.strings.hero_source_both),
                        HeroSource.LIBRARY_ONLY to stringResource(MR.strings.hero_source_library),
                        HeroSource.TRACKERS_ONLY to stringResource(MR.strings.hero_source_trackers),
                    )
                    Column(modifier = Modifier.selectableGroup()) {
                        heroSources.forEachIndexed { index, (source, label) ->
                            if (index > 0) {
                                AppleInsetDivider()
                            }
                            SheetPickerRow(
                                label = label,
                                selected = state.heroSource == source,
                                onClick = { onSetHeroSource(source) },
                            )
                        }
                    }
                }

                // 3. Visible Sections
                SettingsSectionBlock(title = stringResource(MR.strings.visible_sections_title)) {
                    val sections = listOf(
                        Triple("featured", stringResource(MR.strings.show_featured), state.showFeatured),
                        Triple("continue", stringResource(MR.strings.show_continue), state.showContinue),
                        Triple(
                            "because_you_watched",
                            stringResource(MR.strings.show_because_you_watched),
                            state.showBecauseYouWatched,
                        ),
                        Triple("recommended", stringResource(MR.strings.show_recommended), state.showRecommended),
                        Triple(
                            "popular_movies",
                            stringResource(MR.strings.label_popular_movies),
                            state.showPopularMovies,
                        ),
                        Triple(
                            "popular_series",
                            stringResource(MR.strings.label_popular_series),
                            state.showPopularSeries,
                        ),
                        Triple("popular_anime", stringResource(MR.strings.show_popular_anime), state.showPopularAnime),
                        Triple("popular_manga", stringResource(MR.strings.show_popular_manga), state.showPopularManga),
                    )

                    sections.forEachIndexed { index, (key, label, checked) ->
                        if (index > 0) {
                            AppleInsetDivider()
                        }
                        SheetSwitchRow(
                            label = label,
                            checked = checked,
                            onToggle = { onToggleSection(key) },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SettingsSectionBlock(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title.uppercase(),
            style = AppleTypography.caption1.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        AppleGroupedCard(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SheetSwitchRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .toggleable(
                value = checked,
                onValueChange = { newValue ->
                    if (newValue) haptics.toggleOn() else haptics.toggleOff()
                    onToggle()
                },
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = AppleTypography.subheadline,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        AppleSwitch(
            checked = checked,
            onCheckedChange = null,
        )
    }
}

@Composable
private fun SheetPickerRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .selectable(
                selected = selected,
                onClick = {
                    if (!selected) {
                        haptics.segmentTick()
                        onClick()
                    }
                },
                role = Role.RadioButton,
                interactionSource = interactionSource,
                indication = null,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = AppleTypography.subheadline.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (selected) appleColors.accent else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                imageVector = MaterialSymbols.Rounded.Check,
                contentDescription = null,
                tint = appleColors.accent,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
