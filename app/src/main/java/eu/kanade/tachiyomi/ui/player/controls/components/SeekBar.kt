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

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.vivvvek.seeker.Segment
import eu.kanade.tachiyomi.animesource.model.ChapterType
import eu.kanade.tachiyomi.ui.player.controls.LocalPlayerButtonsClickEvent
import `is`.xyz.mpv.Utils
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics

@Immutable
data class IndexedSegment(
    val name: String,
    val start: Float,
    val color: Color = Color.Unspecified,
    val index: Int = 0,
    val chapterType: ChapterType = ChapterType.Other,
) {
    companion object {
        val Unspecified = IndexedSegment(name = "", start = 0f)
    }

    fun toSegment(): Segment = Segment(name, start, color)
}

@Composable
fun SeekbarWithTimers(
    playerPosition: Float,
    seekPosition: Float,
    isGestureSeeking: Boolean,
    isSeeking: Boolean,
    duration: Float,
    readAheadValue: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (Float) -> Unit,
    timersInverted: Pair<Boolean, Boolean>,
    positionTimerOnClick: () -> Unit,
    durationTimerOnCLick: () -> Unit,
    chapters: ImmutableList<Segment>,
    modifier: Modifier = Modifier,
) {
    var internalSeekPosition by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    val position = if (isGestureSeeking) {
        seekPosition
    } else if (isSeeking || isDragging) {
        internalSeekPosition
    } else {
        playerPosition
    }

    val safeDuration = duration.coerceAtLeast(0f)
    val clampedPosition = position.coerceIn(0f, safeDuration)
    val clickEvent = LocalPlayerButtonsClickEvent.current
    val haptics = currentAppleHaptics()

    Row(
        modifier = modifier
            .height(48.dp)
            .appleSmokedGlass(shape = AppleShapes.Capsule, alpha = 0.68f)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        VideoTimer(
            value = clampedPosition,
            isInverted = timersInverted.first,
            onClick = {
                haptics.lightImpact()
                clickEvent()
                positionTimerOnClick()
            },
            modifier = Modifier.width(72.dp),
        )
        AppleExpandingScrubber(
            value = clampedPosition,
            duration = safeDuration,
            readAheadValue = readAheadValue.coerceIn(0f, safeDuration),
            isSeeking = isSeeking || isDragging,
            chapters = chapters,
            onValueChange = { newPos ->
                isDragging = true
                internalSeekPosition = newPos
                onValueChange(newPos)
            },
            onValueChangeFinished = { finalPos ->
                isDragging = false
                internalSeekPosition = finalPos
                onValueChangeFinished(finalPos)
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
        VideoTimer(
            value = if (timersInverted.second) clampedPosition - safeDuration else safeDuration,
            isInverted = timersInverted.second,
            onClick = {
                haptics.lightImpact()
                clickEvent()
                durationTimerOnCLick()
            },
            modifier = Modifier.width(72.dp),
        )
    }
}

@Composable
private fun AppleExpandingScrubber(
    value: Float,
    duration: Float,
    readAheadValue: Float,
    isSeeking: Boolean,
    chapters: ImmutableList<Segment>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val accent = LocalAppleColors.current.accent
    val haptics = currentAppleHaptics()

    val latestDuration by rememberUpdatedState(duration)
    val latestChapters by rememberUpdatedState(chapters)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)

    val trackHeight by animateDpAsState(
        targetValue = if (isSeeking) 8.dp else 4.dp,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.28f, damping = 0.85f),
        label = "scrubberTrackHeight",
    )
    val thumbRadius by animateDpAsState(
        targetValue = if (isSeeking) 9.dp else 6.dp,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.28f, damping = 0.85f),
        label = "scrubberThumbRadius",
    )

    var trackWidthPx by remember { mutableIntStateOf(0) }
    var lastChapterIndex by remember { mutableIntStateOf(-1) }
    var hitBoundary by remember { mutableStateOf(false) }

    val chapterBoundaries = remember(chapters, duration) {
        if (duration <= 0f) emptyList() else chapters.filter { it.start > 0f && it.start < duration }
    }

    Box(
        modifier = modifier
            .onSizeChanged { trackWidthPx = it.width }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val totalDuration = latestDuration
                    if (totalDuration <= 0f || size.width <= 0) return@awaitEachGesture

                    fun xToPos(x: Float): Float {
                        val fraction = (x / size.width.toFloat()).coerceIn(0f, 1f)
                        return fraction * totalDuration
                    }

                    var currentPos = xToPos(down.position.x)
                    lastChapterIndex = latestChapters.indexOfLast { it.start <= currentPos }
                    hitBoundary = currentPos <= 0f || currentPos >= totalDuration
                    latestOnValueChange(currentPos)
                    down.consume()

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                        if (change == null || !change.pressed) {
                            latestOnValueChangeFinished(currentPos)
                            break
                        }
                        if (change.positionChanged()) {
                            change.consume()
                            currentPos = xToPos(change.position.x)
                            val newChapterIndex = latestChapters.indexOfLast { it.start <= currentPos }
                            if (newChapterIndex != lastChapterIndex) {
                                lastChapterIndex = newChapterIndex
                                haptics.segmentTick()
                            }
                            val atBoundary = currentPos <= 0f || currentPos >= totalDuration
                            if (atBoundary && !hitBoundary) {
                                hitBoundary = true
                                haptics.gestureThreshold()
                            } else if (!atBoundary) {
                                hitBoundary = false
                            }
                            latestOnValueChange(currentPos)
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f) return@Canvas

            val barH = trackHeight.toPx()
            val barTop = (h - barH) / 2f
            val corner = CornerRadius(barH / 2f, barH / 2f)

            // Base track
            drawRoundRect(
                color = Color.White.copy(alpha = 0.24f),
                topLeft = Offset(0f, barTop),
                size = Size(w, barH),
                cornerRadius = corner,
            )

            val progressFraction = if (duration > 0f) (value / duration).coerceIn(0f, 1f) else 0f
            val bufferFraction = if (duration > 0f) (readAheadValue / duration).coerceIn(0f, 1f) else 0f

            // Read-ahead buffer track
            if (bufferFraction > 0f) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.42f),
                    topLeft = Offset(0f, barTop),
                    size = Size(w * bufferFraction, barH),
                    cornerRadius = corner,
                )
            }

            // Active progress track
            if (progressFraction > 0f) {
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(0f, barTop),
                    size = Size(w * progressFraction, barH),
                    cornerRadius = corner,
                )
            }

            // Crisp chapter notch markers
            val notchWidth = 2.dp.toPx()
            chapterBoundaries.forEach { segment ->
                val x = (segment.start / duration).coerceIn(0f, 1f) * w
                drawRect(
                    color = Color.Black.copy(alpha = 0.65f),
                    topLeft = Offset(x - notchWidth / 2f, barTop),
                    size = Size(notchWidth, barH),
                )
            }

            // Scrubber thumb
            val thumbCenter = Offset(w * progressFraction, h / 2f)
            val radius = thumbRadius.toPx()
            drawCircle(
                color = Color.Black.copy(alpha = 0.30f),
                radius = radius + 1.5.dp.toPx(),
                center = thumbCenter,
            )
            drawCircle(
                color = Color.White,
                radius = radius,
                center = thumbCenter,
            )
        }
    }
}

@Composable
fun VideoTimer(
    value: Float,
    isInverted: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val interactionSource = remember { MutableInteractionSource() }
    Text(
        modifier = modifier
            .fillMaxHeight()
            .clip(AppleShapes.Capsule)
            .applePressable(
                pressedScale = 0.92f,
                interactionSource = interactionSource,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .wrapContentHeight(Alignment.CenterVertically),
        text = Utils.prettyTime(value.toInt(), isInverted),
        color = Color.White,
        style = AppleTypography.caption1.tabular().copy(fontWeight = FontWeight.SemiBold),
        textAlign = TextAlign.Center,
        maxLines = 1,
    )
}

@Preview
@Composable
private fun PreviewSeekBar() {
    SeekbarWithTimers(
        5f,
        5f,
        false,
        false,
        20f,
        4f,
        {},
        {},
        Pair(false, true),
        {},
        {},
        persistentListOf(),
    )
}
