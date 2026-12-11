package eu.kanade.presentation.reader.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.domain.entries.manga.model.readerOrientation
import eu.kanade.domain.entries.manga.model.readingMode
import eu.kanade.tachiyomi.ui.reader.setting.ReaderOrientation
import eu.kanade.tachiyomi.ui.reader.setting.ReaderPreferences
import eu.kanade.tachiyomi.ui.reader.setting.ReaderSettingsViewModel
import eu.kanade.tachiyomi.ui.reader.setting.ReadingMode
import eu.kanade.tachiyomi.ui.reader.viewer.webgpu.WebGpuViewerSettings
import tachiyomi.i18n.MR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import java.text.NumberFormat

@Composable
internal fun ColumnScope.ReadingModePage(viewModel: ReaderSettingsViewModel) {
    val isWebGpu by viewModel.isWebGpu.collectAsState()
    if (isWebGpu) {
        AppleGroupedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                WebGpuViewerSettings(viewModel)
            }
        }
        return
    }

    val manga by viewModel.mangaFlow.collectAsState()
    val readingMode = remember(manga) { ReadingMode.fromPreference(manga?.readingMode?.toInt()) }
    val orientation = remember(manga) { ReaderOrientation.fromPreference(manga?.readerOrientation?.toInt()) }

    ReaderSettingsSection(titleRes = MR.strings.pref_category_for_this_series) {
        ReaderChipGroup(MR.strings.pref_category_reading_mode) {
            ReadingMode.entries.forEach {
                ReaderFilterChip(
                    selected = it == readingMode,
                    label = stringResource(it.stringRes),
                    onClick = { viewModel.setReadingMode(it) },
                )
            }
        }

        AppleInsetDivider()

        ReaderChipGroup(MR.strings.rotation_type) {
            ReaderOrientation.entries.forEach {
                ReaderFilterChip(
                    selected = it == orientation,
                    label = stringResource(it.stringRes),
                    onClick = { viewModel.setOrientation(it) },
                )
            }
        }
    }

    val resolvedReadingMode by viewModel.readingMode.collectAsState()
    if (resolvedReadingMode.type is ReadingMode.ViewerType.Webtoon) {
        WebtoonViewerSettings(viewModel)
    } else {
        PagerViewerSettings(viewModel)
    }
}

@Composable
private fun PagerViewerSettings(viewModel: ReaderSettingsViewModel) {
    ReaderSettingsSection(titleRes = MR.strings.pager_viewer) {
        val navigationModePager by viewModel.preferences.navigationModePager.collectAsState()
        val pagerNavInverted by viewModel.preferences.pagerNavInverted.collectAsState()
        TapZonesItems(
            selected = navigationModePager,
            onSelect = viewModel.preferences.navigationModePager::set,
            invertMode = pagerNavInverted,
            onSelectInvertMode = viewModel.preferences.pagerNavInverted::set,
        )

        AppleInsetDivider()

        val imageScaleType by viewModel.preferences.imageScaleType.collectAsState()
        ReaderChipGroup(MR.strings.pref_image_scale_type) {
            ReaderPreferences.ImageScaleType.forEachIndexed { index, it ->
                ReaderFilterChip(
                    selected = imageScaleType == index + 1,
                    label = stringResource(it),
                    onClick = { viewModel.preferences.imageScaleType.set(index + 1) },
                )
            }
        }

        AppleInsetDivider()

        val zoomStart by viewModel.preferences.zoomStart.collectAsState()
        ReaderChipGroup(MR.strings.pref_zoom_start) {
            ReaderPreferences.ZoomStart.forEachIndexed { index, it ->
                ReaderFilterChip(
                    selected = zoomStart == index + 1,
                    label = stringResource(it),
                    onClick = { viewModel.preferences.zoomStart.set(index + 1) },
                )
            }
        }

        AppleInsetDivider()

        // SY -->
        val pageLayout by viewModel.preferences.pageLayout.collectAsState()
        ReaderChipGroup(TLMR.strings.page_layout) {
            ReaderPreferences.PageLayouts.forEachIndexed { index, text ->
                ReaderFilterChip(
                    selected = pageLayout == index,
                    label = stringResource(text),
                    onClick = { viewModel.preferences.pageLayout.set(index) },
                )
            }
        }

        AppleInsetDivider()
        // SY <--

        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_crop_borders),
            pref = viewModel.preferences.cropBorders,
        )

        AppleInsetDivider()

        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_landscape_zoom),
            pref = viewModel.preferences.landscapeZoom,
        )

        AppleInsetDivider()

        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_navigate_pan),
            pref = viewModel.preferences.navigateToPan,
        )

        AppleInsetDivider()

        val dualPageSplitPaged by viewModel.preferences.dualPageSplitPaged.collectAsState()
        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_dual_page_split),
            pref = viewModel.preferences.dualPageSplitPaged,
        )

        if (dualPageSplitPaged) {
            AppleInsetDivider()
            ReaderSwitchItem(
                label = stringResource(MR.strings.pref_dual_page_invert),
                pref = viewModel.preferences.dualPageInvertPaged,
            )
        }

        AppleInsetDivider()

        val dualPageRotateToFit by viewModel.preferences.dualPageRotateToFit.collectAsState()
        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_page_rotate),
            pref = viewModel.preferences.dualPageRotateToFit,
        )

        if (dualPageRotateToFit) {
            AppleInsetDivider()
            ReaderSwitchItem(
                label = stringResource(MR.strings.pref_page_rotate_invert),
                pref = viewModel.preferences.dualPageRotateToFitInvert,
            )
        }

        AppleInsetDivider()

        // SY -->
        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_page_transitions),
            pref = viewModel.preferences.pageTransitionsPager,
        )

        AppleInsetDivider()

        ReaderSwitchItem(
            label = stringResource(TLMR.strings.invert_double_pages),
            pref = viewModel.preferences.invertDoublePages,
        )

        AppleInsetDivider()

        val centerMarginType by viewModel.preferences.centerMarginType.collectAsState()
        ReaderChipGroup(TLMR.strings.pref_center_margin) {
            ReaderPreferences.CenterMarginTypes.forEachIndexed { index, text ->
                ReaderFilterChip(
                    selected = centerMarginType == index,
                    label = stringResource(text),
                    onClick = { viewModel.preferences.centerMarginType.set(index) },
                )
            }
        }
        // SY <--
    }
}

@Composable
private fun WebtoonViewerSettings(viewModel: ReaderSettingsViewModel) {
    val numberFormat = remember { NumberFormat.getPercentInstance() }

    ReaderSettingsSection(titleRes = MR.strings.webtoon_viewer) {
        val navigationModeWebtoon by viewModel.preferences.navigationModeWebtoon.collectAsState()
        val webtoonNavInverted by viewModel.preferences.webtoonNavInverted.collectAsState()
        TapZonesItems(
            selected = navigationModeWebtoon,
            onSelect = viewModel.preferences.navigationModeWebtoon::set,
            invertMode = webtoonNavInverted,
            onSelectInvertMode = viewModel.preferences.webtoonNavInverted::set,
        )

        AppleInsetDivider()

        val webtoonSidePadding by viewModel.preferences.webtoonSidePadding.collectAsState()
        ReaderSliderItem(
            value = webtoonSidePadding,
            valueRange = ReaderPreferences.let { it.WEBTOON_PADDING_MIN..it.WEBTOON_PADDING_MAX },
            label = stringResource(MR.strings.pref_webtoon_side_padding),
            valueText = numberFormat.format(webtoonSidePadding / 100f),
            onChange = { viewModel.preferences.webtoonSidePadding.set(it) },
        )

        AppleInsetDivider()

        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_crop_borders),
            pref = viewModel.preferences.cropBordersWebtoon,
        )

        AppleInsetDivider()

        val dualPageSplitWebtoon by viewModel.preferences.dualPageSplitWebtoon.collectAsState()
        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_dual_page_split),
            pref = viewModel.preferences.dualPageSplitWebtoon,
        )

        if (dualPageSplitWebtoon) {
            AppleInsetDivider()
            ReaderSwitchItem(
                label = stringResource(MR.strings.pref_dual_page_invert),
                pref = viewModel.preferences.dualPageInvertWebtoon,
            )
        }

        AppleInsetDivider()

        val dualPageRotateToFitWebtoon by viewModel.preferences.dualPageRotateToFitWebtoon.collectAsState()
        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_page_rotate),
            pref = viewModel.preferences.dualPageRotateToFitWebtoon,
        )

        if (dualPageRotateToFitWebtoon) {
            AppleInsetDivider()
            ReaderSwitchItem(
                label = stringResource(MR.strings.pref_page_rotate_invert),
                pref = viewModel.preferences.dualPageRotateToFitInvertWebtoon,
            )
        }

        AppleInsetDivider()

        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_double_tap_zoom),
            pref = viewModel.preferences.webtoonDoubleTapZoomEnabled,
        )

        AppleInsetDivider()

        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_webtoon_disable_zoom_out),
            pref = viewModel.preferences.webtoonDisableZoomOut,
        )
    }
}

@Composable
internal fun TapZonesItems(
    selected: Int,
    onSelect: (Int) -> Unit,
    invertMode: ReaderPreferences.TappingInvertMode,
    onSelectInvertMode: (ReaderPreferences.TappingInvertMode) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        ReaderChipGroup(MR.strings.pref_viewer_nav) {
            ReaderPreferences.TapZones.forEachIndexed { index, it ->
                ReaderFilterChip(
                    selected = selected == index,
                    label = stringResource(it),
                    onClick = { onSelect(index) },
                )
            }
        }

        if (selected != 5) {
            AppleInsetDivider()
            ReaderChipGroup(MR.strings.pref_read_with_tapping_inverted) {
                ReaderPreferences.TappingInvertMode.entries.forEach {
                    ReaderFilterChip(
                        selected = it == invertMode,
                        label = stringResource(it.titleRes),
                        onClick = { onSelectInvertMode(it) },
                    )
                }
            }
        }
    }
}
