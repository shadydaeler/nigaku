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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.vivvvek.seeker.Segment
import `is`.xyz.mpv.Utils
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.padding

@Composable
fun CurrentChapter(
    chapter: Segment,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val haptics = currentAppleHaptics()
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val accent = LocalAppleColors.current.accent
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .applePressable(
                pressedScale = 0.96f,
                interactionSource = interactionSource,
            )
            .appleSmokedGlass(shape = AppleShapes.Capsule, alpha = 0.68f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptics.lightImpact()
                    onClick()
                },
            )
            .padding(horizontal = 14.dp, vertical = MaterialTheme.padding.small),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = chapter,
            transitionSpec = {
                if (reduceMotion) {
                    val fade = tween<Float>(AppleMotion.ReducedMotionFadeDurationMs)
                    fadeIn(fade) togetherWith fadeOut(fade)
                } else {
                    val slideSpec = appleSpring<androidx.compose.ui.unit.IntOffset>(response = 0.30f, damping = 0.90f)
                    if (targetState.start > initialState.start) {
                        (slideInVertically(slideSpec) { height -> height } + fadeIn())
                            .togetherWith(slideOutVertically(slideSpec) { height -> -height } + fadeOut())
                    } else {
                        (slideInVertically(slideSpec) { height -> -height } + fadeIn())
                            .togetherWith(slideOutVertically(slideSpec) { height -> height } + fadeOut())
                    }.using(
                        SizeTransform(clip = false),
                    )
                }
            },
            label = "Chapter",
        ) { currentChapter ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Bookmarks,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = Color.White.copy(alpha = 0.85f),
                )
                Text(
                    text = Utils.prettyTime(currentChapter.start.toInt()),
                    style = AppleTypography.caption1.tabular().copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    color = accent,
                )
                currentChapter.name.let {
                    Text(
                        text = Typography.bullet.toString(),
                        textAlign = TextAlign.Center,
                        style = AppleTypography.caption1,
                        maxLines = 1,
                        color = Color.White.copy(alpha = 0.60f),
                        overflow = TextOverflow.Clip,
                    )
                    Text(
                        text = it,
                        textAlign = TextAlign.Center,
                        style = AppleTypography.footnote.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White,
                    )
                }
            }
        }
    }
}
