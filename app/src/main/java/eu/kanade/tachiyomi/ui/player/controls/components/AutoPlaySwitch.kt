package eu.kanade.tachiyomi.ui.player.controls.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.ui.player.controls.LocalPlayerButtonsClickEvent
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import kotlin.math.roundToInt

@Composable
fun AutoPlaySwitch(
    isChecked: Boolean,
    onToggleAutoPlay: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 24.dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val clickEvent = LocalPlayerButtonsClickEvent.current
    val haptics = currentAppleHaptics()
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val accent = LocalAppleColors.current.accent

    var isPressed by remember { mutableStateOf(false) }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> isPressed = true
                is PressInteraction.Release, is PressInteraction.Cancel -> isPressed = false
            }
        }
    }

    val trackWidth = 44.dp
    val trackHeight = 26.dp
    val thumbHeight = 22.dp
    val targetThumbWidth = if (isPressed && !reduceMotion) 26.dp else 22.dp
    val thumbWidth = animateDpAsState(
        targetValue = targetThumbWidth,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.22f, damping = 1.0f),
        label = "autoPlayThumbWidth",
    )
    val thumbOffsetX = animateDpAsState(
        targetValue = if (isChecked) trackWidth - 2.dp - targetThumbWidth else 2.dp,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.25f, damping = 0.85f),
        label = "autoPlayThumbOffset",
    )
    val trackColor = animateColorAsState(
        targetValue = if (isChecked) accent else Color.White.copy(alpha = 0.24f),
        animationSpec = tween(durationMillis = 150),
        label = "autoPlayTrackColor",
    )
    val resolvedIconSize = (iconSize * 0.58f).coerceAtMost(14.dp)
    val iconHalfPx = with(LocalDensity.current) { resolvedIconSize.toPx() / 2f }

    Box(
        modifier = modifier
            .applePressable(
                pressedScale = 0.92f,
                interactionSource = interactionSource,
            )
            .toggleable(
                value = isChecked,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = { newValue ->
                    if (newValue) haptics.toggleOn() else haptics.toggleOff()
                    clickEvent()
                    onToggleAutoPlay(newValue)
                },
            )
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = trackWidth, height = trackHeight)
                .clip(AppleShapes.Capsule)
                .drawBehind {
                    drawRect(color = trackColor.value)
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val widthPx = thumbWidth.value.toPx()
                        val heightPx = thumbHeight.toPx()
                        val xPx = thumbOffsetX.value.toPx()
                        val yPx = (size.height - heightPx) / 2f
                        val radius = CornerRadius(heightPx / 2f, heightPx / 2f)
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.14f),
                            topLeft = Offset(x = xPx, y = yPx + 1.5.dp.toPx()),
                            size = Size(width = widthPx, height = heightPx),
                            cornerRadius = radius,
                        )
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(x = xPx, y = yPx),
                            size = Size(width = widthPx, height = heightPx),
                            cornerRadius = radius,
                        )
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                Icon(
                    imageVector = if (isChecked) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    contentDescription = null,
                    tint = if (isChecked) accent else Color(0xFF1C1C1E),
                    modifier = Modifier
                        .offset {
                            val iconCenterX = thumbOffsetX.value.toPx() + thumbWidth.value.toPx() / 2f
                            IntOffset(
                                x = (iconCenterX - iconHalfPx).roundToInt(),
                                y = 0,
                            )
                        }
                        .size(resolvedIconSize),
                )
            }
        }
    }
}
