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

package eu.kanade.tachiyomi.ui.player.controls

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.player.components.PlayerDarkOverlayTheme
import eu.kanade.tachiyomi.ui.player.Panels
import eu.kanade.tachiyomi.ui.player.controls.components.panels.AudioDelayPanel
import eu.kanade.tachiyomi.ui.player.controls.components.panels.SubtitleDelayPanel
import eu.kanade.tachiyomi.ui.player.controls.components.panels.SubtitleSettingsPanel
import eu.kanade.tachiyomi.ui.player.controls.components.panels.VideoFiltersPanel
import `is`.xyz.mpv.MPV
import mihon.app.di.appGraph
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.util.collectAsState

@Composable
fun PlayerPanels(
    mpv: MPV,
    panelShown: Panels,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion

    PlayerDarkOverlayTheme {
        AnimatedContent(
            targetState = panelShown,
            label = "panels",
            contentAlignment = Alignment.CenterEnd,
            contentKey = { it.name },
            transitionSpec = {
                if (reduceMotion) {
                    val fadeSpec = tween<Float>(durationMillis = AppleMotion.ReducedMotionFadeDurationMs)
                    fadeIn(fadeSpec) togetherWith fadeOut(fadeSpec)
                } else {
                    val offsetSpec = appleSpring(
                        response = 0.34f,
                        damping = 0.92f,
                        visibilityThreshold = IntOffset.VisibilityThreshold,
                    )
                    val fadeSpec = appleSpring<Float>(response = 0.34f, damping = 0.92f)
                    (fadeIn(fadeSpec) + slideInHorizontally(offsetSpec) { it }) togetherWith
                        (fadeOut(fadeSpec) + slideOutHorizontally(offsetSpec) { it })
                }
            },
            modifier = modifier,
        ) { currentPanel ->
            when (currentPanel) {
                Panels.None -> {
                    Box(Modifier.fillMaxHeight())
                }

                Panels.SubtitleSettings -> {
                    SubtitleSettingsPanel(mpv, onDismissRequest)
                }

                Panels.SubtitleDelay -> {
                    SubtitleDelayPanel(mpv, onDismissRequest)
                }

                Panels.AudioDelay -> {
                    AudioDelayPanel(mpv, onDismissRequest)
                }

                Panels.VideoFilters -> {
                    VideoFiltersPanel(mpv, onDismissRequest)
                }
            }
        }
    }
}

val CARDS_MAX_WIDTH = 420.dp

fun Modifier.playerPanelGlass(
    shape: Shape = AppleShapes.Large,
): Modifier = composed {
    val context = LocalContext.current
    val playerPreferences = remember(context) { context.appGraph.playerPreferences }
    val opacity by playerPreferences.panelOpacity().collectAsState()
    val alpha = (opacity / 100f).coerceIn(0.35f, 0.96f)
    appleSmokedGlass(shape = shape, alpha = alpha)
}

val panelCardsColors: @Composable () -> CardColors = {
    CardDefaults.cardColors(
        containerColor = Color.Transparent,
        contentColor = Color.White,
        disabledContainerColor = Color.Transparent,
        disabledContentColor = Color.White.copy(alpha = 0.38f),
    )
}
