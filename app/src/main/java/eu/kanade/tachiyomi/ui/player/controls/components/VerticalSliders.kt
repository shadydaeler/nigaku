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

package eu.kanade.tachiyomi.ui.player.controls.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.ModeNight
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.apple.rubberband
import tachiyomi.presentation.core.i18n.stringResource
import java.text.NumberFormat
import kotlin.math.roundToInt

private fun percentage(value: Float, range: ClosedFloatingPointRange<Float>): Float {
    return ((value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
}

private fun percentage(value: Int, range: ClosedRange<Int>): Float {
    return ((value - range.start).toFloat() / (range.endInclusive - range.start)).coerceIn(0f, 1f)
}

@Composable
fun VerticalSlider(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    overflowValue: Float? = null,
    overflowRange: ClosedFloatingPointRange<Float>? = null,
) {
    require(range.contains(value)) { "Value must be within the provided range" }
    VerticalSliderInternal(
        percentage = percentage(value, range),
        overflowPercentage = overflowValue?.let { ov -> overflowRange?.let { or -> percentage(ov, or) } },
        modifier = modifier,
    )
}

@Composable
fun VerticalSlider(
    value: Int,
    range: ClosedRange<Int>,
    modifier: Modifier = Modifier,
    overflowValue: Int? = null,
    overflowRange: ClosedRange<Int>? = null,
) {
    require(range.contains(value)) { "Value must be within the provided range" }
    VerticalSliderInternal(
        percentage = percentage(value, range),
        overflowPercentage = overflowValue?.let { ov -> overflowRange?.let { or -> percentage(ov, or) } },
        modifier = modifier,
    )
}

@Composable
private fun VerticalSliderInternal(
    percentage: Float,
    modifier: Modifier = Modifier,
    overflowPercentage: Float? = null,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    val targetHeightState = animateFloatAsState(
        targetValue = percentage,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.22f, damping = 1.0f),
        label = "vsliderheight",
    )
    val overflowHeightState = animateFloatAsState(
        targetValue = overflowPercentage ?: 0f,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.22f, damping = 1.0f),
        label = "vslideroverflowheight",
    )

    val stretch = remember { Animatable(1f) }
    var wasAtBoundary by remember { mutableStateOf(false) }

    val effectiveOverflow = overflowPercentage ?: 0f
    val atMin = percentage <= 0f && effectiveOverflow <= 0f
    val atMax = percentage >= 1f && (overflowPercentage == null || effectiveOverflow >= 1f)

    LaunchedEffect(atMin, atMax) {
        val atBoundary = atMin || atMax
        if (atBoundary && !wasAtBoundary) {
            wasAtBoundary = true
            haptics.gestureThreshold()
            if (!reduceMotion) {
                val rb = rubberband(overshoot = 18f, dimension = 140f, constant = 0.55f) / 140f
                stretch.animateTo(1f + rb * 0.65f, appleSpring(response = 0.18f, damping = 0.75f))
                stretch.animateTo(1f, appleSpring(response = 0.30f, damping = 0.80f))
            }
        } else if (!atBoundary) {
            wasAtBoundary = false
        }
    }

    Box(
        modifier = modifier
            .width(44.dp)
            .height(148.dp)
            .graphicsLayer {
                scaleY = stretch.value
                scaleX = 1f - (stretch.value - 1f) * 0.35f
                transformOrigin = if (atMin) TransformOrigin(0.5f, 1f) else TransformOrigin(0.5f, 0f)
            }
            .appleSmokedGlass(shape = AppleShapes.Capsule, alpha = 0.74f)
            .drawBehind {
                val targetHeight = targetHeightState.value.coerceIn(0f, 1f)
                if (targetHeight > 0f) {
                    drawRect(
                        color = Color.White.copy(alpha = 0.90f),
                        topLeft = Offset(0f, size.height * (1f - targetHeight)),
                        size = Size(size.width, size.height * targetHeight),
                    )
                }
                if (overflowPercentage != null) {
                    val overflowHeight = overflowHeightState.value.coerceIn(0f, 1f)
                    if (overflowHeight > 0f) {
                        drawRect(
                            color = appleColors.destructive.copy(alpha = 0.85f),
                            topLeft = Offset(0f, size.height * (1f - overflowHeight)),
                            size = Size(size.width, size.height * overflowHeight),
                        )
                    }
                }
            },
    )
}

@Composable
fun BrightnessSlider(
    brightness: Float,
    positiveRange: ClosedFloatingPointRange<Float>,
    negativeRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .appleSmokedGlass(shape = AppleShapes.Large, alpha = 0.70f)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "${(brightness * 100).roundToInt()}%",
            color = Color.White,
            style = AppleTypography.caption1.tabular().copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
        )
        VerticalSlider(
            value = brightness.coerceIn(0f, 1f),
            range = positiveRange,
            overflowRange = negativeRange,
            overflowValue = (-brightness).coerceIn(0f..0.75f),
        )
        Icon(
            imageVector = when (percentage(brightness, positiveRange)) {
                in -1f..0f -> Icons.Default.ModeNight
                in 0f..0.3f -> Icons.Default.BrightnessLow
                in 0.3f..0.6f -> Icons.Default.BrightnessMedium
                in 0.6f..1f -> Icons.Default.BrightnessHigh
                else -> Icons.Default.BrightnessMedium
            },
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun VolumeSlider(
    volume: Int,
    mpvVolume: Int,
    range: ClosedRange<Int>,
    boostRange: ClosedRange<Int>?,
    modifier: Modifier = Modifier,
    displayAsPercentage: Boolean = false,
) {
    val percentage = (percentage(volume, range) * 100).roundToInt()
    Column(
        modifier = modifier
            .appleSmokedGlass(shape = AppleShapes.Large, alpha = 0.70f)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val boostVolume = mpvVolume - 100
        val (deviceVolumeString, boostVolumeString) = getVolumeSliderText(
            volume,
            boostVolume,
            percentage,
            displayAsPercentage,
        )
        Text(
            text = deviceVolumeString,
            color = Color.White,
            style = AppleTypography.caption1.tabular().copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
        )
        Box(contentAlignment = Alignment.TopCenter) {
            VerticalSlider(
                value = if (displayAsPercentage) percentage else volume,
                range = if (displayAsPercentage) 0..100 else range,
                overflowValue = boostVolume,
                overflowRange = boostRange,
            )

            if (boostVolumeString.isNotEmpty()) {
                Text(
                    text = boostVolumeString,
                    color = Color.White,
                    style = AppleTypography.caption2.tabular(),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .appleSmokedGlass(shape = AppleShapes.Capsule, alpha = 0.80f)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
        Icon(
            imageVector = when (percentage) {
                0 -> Icons.AutoMirrored.Default.VolumeOff
                in 0..30 -> Icons.AutoMirrored.Default.VolumeMute
                in 30..60 -> Icons.AutoMirrored.Default.VolumeDown
                in 60..100 -> Icons.AutoMirrored.Default.VolumeUp
                else -> Icons.AutoMirrored.Default.VolumeOff
            },
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun SpeedSlider(
    speed: Float,
    range: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .appleSmokedGlass(shape = AppleShapes.Large, alpha = 0.74f)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(AYMR.strings.player_speed, speed),
            color = Color.White,
            style = AppleTypography.headline.tabular().copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
        )
        VerticalSlider(
            value = speed.coerceIn(range),
            range = range,
        )
        Icon(
            imageVector = Icons.Default.Speed,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
        )
    }
}

val getVolumeSliderText: @Composable (Int, Int, Int, Boolean) -> Pair<String, String> =
    { volume, boostVolume, percentageInt, displayAsPercentage ->
        val percentFormat = remember { NumberFormat.getPercentInstance() }
        val integerFormat = remember { NumberFormat.getIntegerInstance() }
        val percentage = percentageInt / 100f

        val deviceVolumeString = if (displayAsPercentage) {
            percentFormat.format(percentage)
        } else {
            integerFormat.format(volume)
        }

        val boostVolumeString = when (boostVolume) {
            0 -> ""
            in 0..1000 -> "+${integerFormat.format(boostVolume)}"
            in -100..-1 -> "-${integerFormat.format(-boostVolume)}"
            else -> integerFormat.format(boostVolume)
        }

        Pair(deviceVolumeString, boostVolumeString)
    }
