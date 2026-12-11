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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CatchingPokemon
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.ui.player.controls.LocalPlayerButtonsClickEvent
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.DISABLED_ALPHA
import tachiyomi.presentation.core.components.material.padding

@Composable
fun ControlsButton(
    icon: ImageVector,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    title: String? = null,
    color: Color = Color.White,
    horizontalSpacing: Dp = MaterialTheme.padding.medium,
    iconSize: Dp = 20.dp,
    enabled: Boolean = true,
    smoked: Boolean = false,
    smokedSize: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val clickEvent = LocalPlayerButtonsClickEvent.current
    val haptics = currentAppleHaptics()
    val iconColor = if (enabled) color else color.copy(alpha = DISABLED_ALPHA)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .applePressable(
                pressedScale = 0.88f,
                enabled = enabled,
                interactionSource = interactionSource,
            )
            .then(
                if (smoked) {
                    Modifier
                        .size(smokedSize)
                        .appleSmokedGlass(shape = AppleShapes.Capsule, alpha = 0.70f)
                } else {
                    Modifier
                        .clip(AppleShapes.Capsule)
                        .padding(
                            vertical = MaterialTheme.padding.small,
                            horizontal = horizontalSpacing,
                        )
                },
            )
            .combinedClickable(
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    haptics.lightImpact()
                    clickEvent()
                    onClick()
                },
                onLongClick = {
                    haptics.contextClick()
                    clickEvent()
                    onLongClick()
                },
                interactionSource = interactionSource,
                indication = null,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            title,
            tint = iconColor,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun ControlsButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: () -> Unit = {},
    color: Color = Color.White,
    smoked: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val haptics = currentAppleHaptics()
    val clickEvent = LocalPlayerButtonsClickEvent.current

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .applePressable(
                pressedScale = 0.88f,
                interactionSource = interactionSource,
            )
            .then(
                if (smoked) {
                    Modifier.appleSmokedGlass(shape = AppleShapes.Capsule, alpha = 0.70f)
                } else {
                    Modifier.clip(AppleShapes.Capsule)
                },
            )
            .combinedClickable(
                role = Role.Button,
                onClick = {
                    haptics.lightImpact()
                    clickEvent()
                    onClick()
                },
                onLongClick = {
                    haptics.contextClick()
                    clickEvent()
                    onLongClick()
                },
                interactionSource = interactionSource,
                indication = null,
            )
            .padding(horizontal = MaterialTheme.padding.medium, vertical = MaterialTheme.padding.small),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = color,
            style = AppleTypography.subheadline.tabular().copy(fontWeight = FontWeight.SemiBold),
        )
    }
}

@Composable
fun FilledControlsButton(
    text: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCountingDown: Boolean = false,
    countdownSeconds: Int = 5,
    showSkipIcon: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val clickEvent = LocalPlayerButtonsClickEvent.current
    val haptics = currentAppleHaptics()
    val accent = LocalAppleColors.current.accent
    val countdownProgress = remember { Animatable(1f) }

    LaunchedEffect(isCountingDown, text, countdownSeconds) {
        if (isCountingDown) {
            countdownProgress.snapTo(1f)
            countdownProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = countdownSeconds.coerceAtLeast(1) * 1000,
                    easing = LinearEasing,
                ),
            )
        } else {
            countdownProgress.snapTo(1f)
        }
    }

    Box(
        modifier = modifier
            .padding(end = MaterialTheme.padding.small)
            .defaultMinSize(minHeight = 40.dp)
            .applePressable(
                pressedScale = 0.92f,
                interactionSource = interactionSource,
            )
            .appleSmokedGlass(shape = AppleShapes.Capsule, alpha = 0.78f)
            .combinedClickable(
                role = Role.Button,
                onClick = {
                    haptics.lightImpact()
                    clickEvent()
                    onClick()
                },
                onLongClick = {
                    haptics.contextClick()
                    clickEvent()
                    onLongClick()
                },
                interactionSource = interactionSource,
                indication = null,
            )
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isCountingDown) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    val strokeWidth = 2.dp.toPx()
                    drawArc(
                        color = Color.White.copy(alpha = 0.25f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = accent,
                        startAngle = -90f,
                        sweepAngle = 360f * countdownProgress.value,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
            } else if (showSkipIcon) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = text,
                color = Color.White,
                style = AppleTypography.subheadline.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
            )
        }
    }
}

@Preview
@Composable
private fun PreviewControlsButton() {
    ControlsButton(
        Icons.Default.CatchingPokemon,
        onClick = {},
    )
}
