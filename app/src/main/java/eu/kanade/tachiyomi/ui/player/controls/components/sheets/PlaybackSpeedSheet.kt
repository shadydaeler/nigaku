/*
 * Copyright 2024 Abdallah Mehiz
 * https://github.com/abdallahmehiz/mpvKt
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package eu.kanade.tachiyomi.ui.player.controls.components.sheets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import eu.kanade.presentation.player.components.PlayerSheet
import eu.kanade.presentation.player.components.SliderItem
import eu.kanade.presentation.player.components.SwitchPreference
import `is`.xyz.mpv.MPV
import mihon.app.di.appGraph
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.regular.ArrowCounterClockwise
import mihon.icons.phosphor.regular.Plus
import mihon.icons.phosphor.regular.X
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import kotlin.math.pow
import kotlin.math.roundToInt

@Composable
fun PlaybackSpeedSheet(
    mpv: MPV,
    speed: Float,
    onSpeedChange: (Float) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val appGraph = remember(context) { context.appGraph }
    val preferences = remember { appGraph.playerPreferences }
    val audioPreferences = remember { appGraph.audioPreferences }
    val haptics = currentAppleHaptics()

    PlayerSheet(onDismissRequest = onDismissRequest) {
        Column(
            modifier
                .verticalScroll(rememberScrollState())
                .padding(vertical = MaterialTheme.padding.medium),
        ) {
            SliderItem(
                label = stringResource(AYMR.strings.player_sheets_speed_slider_label),
                value = speed,
                valueText = stringResource(AYMR.strings.player_speed, speed),
                onChange = onSpeedChange,
                max = 6f,
                min = 0.01f,
            )
            val playbackSpeedPresets by preferences.speedPresets().collectAsState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.padding.medium),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.medium),
            ) {
                FilledTonalIconButton(
                    onClick = {
                        haptics.lightImpact()
                        preferences.speedPresets().delete()
                    },
                    modifier = Modifier.applePressable(0.90f),
                ) {
                    Icon(Phosphor.Regular.ArrowCounterClockwise, null)
                }
                LazyRow(
                    modifier = Modifier
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.extraSmall),
                ) {
                    items(
                        playbackSpeedPresets.map { it.toFloat() }.sorted(),
                        key = { it },
                    ) {
                        InputChip(
                            selected = speed == it,
                            onClick = {
                                haptics.segmentTick()
                                onSpeedChange(it)
                            },
                            label = {
                                Text(
                                    text = stringResource(AYMR.strings.player_speed, it),
                                    style = AppleTypography.caption1.tabular(),
                                )
                            },
                            modifier = Modifier
                                .animateItem()
                                .applePressable(0.94f),
                            trailingIcon = {
                                Icon(
                                    Phosphor.Regular.X,
                                    contentDescription = stringResource(MR.strings.action_remove),
                                    modifier = Modifier
                                        .clickable {
                                            haptics.lightImpact()
                                            preferences.speedPresets().set(
                                                playbackSpeedPresets.minus(it.toFixed(2).toString()),
                                            )
                                        },
                                )
                            },
                        )
                    }
                }
                FilledTonalIconButton(
                    onClick = {
                        haptics.lightImpact()
                        preferences.speedPresets().set(playbackSpeedPresets.plus(speed.toFixed(2).toString()))
                    },
                    modifier = Modifier.applePressable(0.90f),
                ) {
                    Icon(Phosphor.Regular.Plus, null)
                }
            }
            AppleInsetDivider(
                startIndent = MaterialTheme.padding.medium,
                modifier = Modifier.padding(vertical = MaterialTheme.padding.small),
            )
            val pitchCorrection by audioPreferences.enablePitchCorrection().collectAsState()
            SwitchPreference(
                value = pitchCorrection,
                onValueChange = {
                    audioPreferences.enablePitchCorrection().set(it)
                    mpv.setPropertyBoolean("audio-pitch-correction", it)
                },
                content = {
                    Column(
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = stringResource(AYMR.strings.pref_audio_pitch_correction_title),
                            style = AppleTypography.subheadline,
                        )
                        Text(
                            text = stringResource(AYMR.strings.pref_audio_pitch_correction_summary),
                            style = AppleTypography.footnote,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
            Row(
                modifier = Modifier
                    .padding(horizontal = MaterialTheme.padding.medium),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ApplePillButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptics.confirm()
                        preferences.playerSpeed().set(speed)
                    },
                ) {
                    Text(text = stringResource(AYMR.strings.player_sheets_speed_make_default))
                }
                FilledIconButton(
                    onClick = {
                        haptics.lightImpact()
                        preferences.playerSpeed().delete()
                        onSpeedChange(1f)
                    },
                    modifier = Modifier.applePressable(0.90f),
                ) {
                    Icon(imageVector = Phosphor.Regular.ArrowCounterClockwise, contentDescription = null)
                }
            }
        }
    }
}

fun Float.toFixed(precision: Int = 1): Float {
    val factor = 10.0f.pow(precision)
    return (this * factor).roundToInt() / factor
}
