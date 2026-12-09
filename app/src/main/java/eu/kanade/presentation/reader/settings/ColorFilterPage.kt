package eu.kanade.presentation.reader.settings

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.core.graphics.alpha
import androidx.core.graphics.blue
import androidx.core.graphics.green
import androidx.core.graphics.red
import eu.kanade.tachiyomi.ui.reader.setting.ReaderPreferences.Companion.ColorFilterMode
import eu.kanade.tachiyomi.ui.reader.setting.ReaderSettingsViewModel
import tachiyomi.core.common.preference.getAndSet
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

@Composable
internal fun ColumnScope.ColorFilterPage(viewModel: ReaderSettingsViewModel) {
    ReaderSettingsSection {
        val customBrightness by viewModel.preferences.customBrightness.collectAsState()
        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_custom_brightness),
            pref = viewModel.preferences.customBrightness,
        )

        // Sets the brightness of the screen. Range is [-75, 100].
        // From -75 to -1 a semi-transparent black view is shown at the top with the minimum brightness.
        // From 1 to 100 it sets that value as brightness.
        // 0 sets system brightness and hides the overlay.
        if (customBrightness) {
            val customBrightnessValue by viewModel.preferences.customBrightnessValue.collectAsState()
            AppleInsetDivider()
            ReaderSliderItem(
                value = customBrightnessValue,
                valueRange = -75..100,
                steps = 0,
                label = stringResource(MR.strings.pref_custom_brightness),
                onChange = { viewModel.preferences.customBrightnessValue.set(it) },
            )
        }
    }

    ReaderSettingsSection {
        val colorFilter by viewModel.preferences.colorFilter.collectAsState()
        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_custom_color_filter),
            pref = viewModel.preferences.colorFilter,
        )
        if (colorFilter) {
            val colorFilterValue by viewModel.preferences.colorFilterValue.collectAsState()
            AppleInsetDivider()
            ReaderSliderItem(
                value = colorFilterValue.red,
                valueRange = 0..255,
                steps = 0,
                label = stringResource(MR.strings.color_filter_r_value),
                onChange = { newRValue ->
                    viewModel.preferences.colorFilterValue.getAndSet {
                        getColorValue(it, newRValue, RED_MASK, 16)
                    }
                },
            )
            AppleInsetDivider()
            ReaderSliderItem(
                value = colorFilterValue.green,
                valueRange = 0..255,
                steps = 0,
                label = stringResource(MR.strings.color_filter_g_value),
                onChange = { newGValue ->
                    viewModel.preferences.colorFilterValue.getAndSet {
                        getColorValue(it, newGValue, GREEN_MASK, 8)
                    }
                },
            )
            AppleInsetDivider()
            ReaderSliderItem(
                value = colorFilterValue.blue,
                valueRange = 0..255,
                steps = 0,
                label = stringResource(MR.strings.color_filter_b_value),
                onChange = { newBValue ->
                    viewModel.preferences.colorFilterValue.getAndSet {
                        getColorValue(it, newBValue, BLUE_MASK, 0)
                    }
                },
            )
            AppleInsetDivider()
            ReaderSliderItem(
                value = colorFilterValue.alpha,
                valueRange = 0..255,
                steps = 0,
                label = stringResource(MR.strings.color_filter_a_value),
                onChange = { newAValue ->
                    viewModel.preferences.colorFilterValue.getAndSet {
                        getColorValue(it, newAValue, ALPHA_MASK, 24)
                    }
                },
            )

            AppleInsetDivider()

            val colorFilterMode by viewModel.preferences.colorFilterMode.collectAsState()
            ReaderChipGroup(MR.strings.pref_color_filter_mode) {
                ColorFilterMode.forEachIndexed { index, it ->
                    ReaderFilterChip(
                        selected = colorFilterMode == index,
                        label = stringResource(it.first),
                        onClick = { viewModel.preferences.colorFilterMode.set(index) },
                    )
                }
            }
        }
    }

    ReaderSettingsSection {
        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_grayscale),
            pref = viewModel.preferences.grayscale,
        )
        AppleInsetDivider()
        ReaderSwitchItem(
            label = stringResource(MR.strings.pref_inverted_colors),
            pref = viewModel.preferences.invertedColors,
        )
    }
}

private fun getColorValue(currentColor: Int, color: Int, mask: Long, bitShift: Int): Int {
    return (color shl bitShift) or (currentColor and mask.inv().toInt())
}

private const val ALPHA_MASK: Long = 0xFF000000
private const val RED_MASK: Long = 0x00FF0000
private const val GREEN_MASK: Long = 0x0000FF00
private const val BLUE_MASK: Long = 0x000000FF
