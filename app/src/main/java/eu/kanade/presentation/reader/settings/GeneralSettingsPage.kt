package eu.kanade.presentation.reader.settings

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import eu.kanade.tachiyomi.ui.reader.setting.ReaderPreferences
import eu.kanade.tachiyomi.ui.reader.setting.ReaderSettingsViewModel
import eu.kanade.tachiyomi.ui.reader.setting.ReadingMode
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

private val themes = listOf(
    MR.strings.black_background to 1,
    MR.strings.gray_background to 2,
    MR.strings.white_background to 0,
    MR.strings.automatic_background to 3,
)

private val flashColors = listOf(
    MR.strings.pref_flash_style_black to ReaderPreferences.FlashColor.BLACK,
    MR.strings.pref_flash_style_white to ReaderPreferences.FlashColor.WHITE,
    MR.strings.pref_flash_style_white_black to ReaderPreferences.FlashColor.WHITE_BLACK,
)

@Composable
internal fun ColumnScope.GeneralPage(viewModel: ReaderSettingsViewModel) {
    val readerTheme by viewModel.preferences.readerTheme.collectAsState()
    val flashPageState by viewModel.preferences.flashOnPageChange.collectAsState()
    val flashMillisPref = viewModel.preferences.flashDurationMillis
    val flashMillis by flashMillisPref.collectAsState()
    val flashIntervalPref = viewModel.preferences.flashPageInterval
    val flashInterval by flashIntervalPref.collectAsState()
    val flashColorPref = viewModel.preferences.flashColor
    val flashColor by flashColorPref.collectAsState()
    val verticalNavigatorModes by viewModel.preferences.verticalNavigator.collectAsState()

    ReaderSettingsSection {
        ReaderChipGroup(MR.strings.pref_reader_theme) {
            themes.forEach { (labelRes, value) ->
                ReaderFilterChip(
                    selected = readerTheme == value,
                    label = stringResource(labelRes),
                    onClick = { viewModel.preferences.readerTheme.set(value) },
                )
            }
        }

        AppleInsetDivider()

        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_show_page_number),
            pref = viewModel.preferences.showPageNumber,
        )

        AppleInsetDivider()

        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_fullscreen),
            pref = viewModel.preferences.fullscreen,
        )

        if (viewModel.hasDisplayCutout && viewModel.preferences.fullscreen.get()) {
            AppleInsetDivider()
            ReaderSwitchItem(
                label = stringResource(MR.strings.pref_cutout_short),
                pref = viewModel.preferences.drawUnderCutout,
            )
        }

        AppleInsetDivider()

        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_keep_screen_on),
            pref = viewModel.preferences.keepScreenOn,
        )
    }

    ReaderSettingsSection {
        ReaderChipGroup(MR.strings.pref_vertical_navigator) {
            ReadingMode.entries.filter { it != ReadingMode.DEFAULT }.forEach { mode ->
                ReaderFilterChip(
                    selected = verticalNavigatorModes.contains(mode),
                    label = stringResource(mode.stringRes),
                    onClick = {
                        val newModes = if (verticalNavigatorModes.contains(mode)) {
                            verticalNavigatorModes - mode
                        } else {
                            verticalNavigatorModes + mode
                        }
                        viewModel.preferences.verticalNavigator.set(newModes)
                    },
                )
            }
        }

        if (verticalNavigatorModes.isNotEmpty()) {
            val verticalNavigatorHeightPref = viewModel.preferences.verticalNavigatorHeight
            val verticalNavigatorHeight by verticalNavigatorHeightPref.collectAsState()

            AppleInsetDivider()

            ReaderSwitchItem(
                label = stringResource(MR.strings.pref_webtoon_vertical_navigator_on_left),
                pref = viewModel.preferences.verticalNavigatorOnLeft,
            )

            AppleInsetDivider()

            ReaderSliderItem(
                label = stringResource(MR.strings.pref_vertical_navigator_height),
                value = verticalNavigatorHeight,
                valueRange = 65..100,
                steps = 6,
                onChange = { verticalNavigatorHeightPref.set(it) },
            )
        }

        AppleInsetDivider()

        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_read_with_long_tap),
            pref = viewModel.preferences.readWithLongTap,
        )

        AppleInsetDivider()

        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_always_show_chapter_transition),
            pref = viewModel.preferences.alwaysShowChapterTransition,
        )
    }

    ReaderSettingsSection {
        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_flash_page),
            pref = viewModel.preferences.flashOnPageChange,
        )

        if (flashPageState) {
            AppleInsetDivider()

            ReaderSliderItem(
                value = flashMillis / ReaderPreferences.MILLI_CONVERSION,
                valueRange = 1..15,
                label = stringResource(MR.strings.pref_flash_duration),
                valueText = stringResource(MR.strings.pref_flash_duration_summary, flashMillis),
                onChange = { flashMillisPref.set(it * ReaderPreferences.MILLI_CONVERSION) },
            )

            AppleInsetDivider()

            ReaderSliderItem(
                value = flashInterval,
                valueRange = 1..10,
                label = stringResource(MR.strings.pref_flash_page_interval),
                valueText = pluralStringResource(MR.plurals.pref_pages, flashInterval, flashInterval),
                onChange = { flashIntervalPref.set(it) },
            )

            AppleInsetDivider()

            ReaderChipGroup(MR.strings.pref_flash_with) {
                flashColors.forEach { (labelRes, value) ->
                    ReaderFilterChip(
                        selected = flashColor == value,
                        label = stringResource(labelRes),
                        onClick = { flashColorPref.set(value) },
                    )
                }
            }
        }
    }
}
