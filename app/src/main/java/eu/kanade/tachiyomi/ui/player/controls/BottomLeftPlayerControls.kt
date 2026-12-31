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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.vivvvek.seeker.Segment
import eu.kanade.tachiyomi.ui.player.Sheets
import eu.kanade.tachiyomi.ui.player.controls.components.ControlsButton
import eu.kanade.tachiyomi.ui.player.controls.components.CurrentChapter
import eu.kanade.tachiyomi.ui.player.controls.components.PlaybackSpeedDropdown
import mihon.app.di.appGraph
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.regular.DeviceRotate
import mihon.icons.phosphor.regular.LockOpen
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun BottomLeftPlayerControls(
    playbackSpeed: Float,
    currentChapter: Segment?,
    onLockControls: () -> Unit,
    onCycleRotation: () -> Unit,
    onPlaybackSpeedChange: (Float) -> Unit,
    onOpenSheet: (Sheets) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val playerPreferences = remember { context.appGraph.playerPreferences }
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .appleSmokedGlass(shape = AppleShapes.Capsule, alpha = 0.68f)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ControlsButton(
                icon = Phosphor.Regular.LockOpen,
                title = stringResource(TLMR.strings.lock_player_controls),
                onClick = onLockControls,
                horizontalSpacing = 10.dp,
            )
            ControlsButton(
                icon = Phosphor.Regular.DeviceRotate,
                title = stringResource(TLMR.strings.cycle_player_rotation),
                onClick = onCycleRotation,
                horizontalSpacing = 10.dp,
            )
            var speedMenuExpanded by remember { mutableStateOf(false) }
            Box {
                ControlsButton(
                    text = stringResource(AYMR.strings.player_speed, playbackSpeed),
                    onClick = { speedMenuExpanded = true },
                    onLongClick = { onOpenSheet(Sheets.PlaybackSpeed) },
                )
                PlaybackSpeedDropdown(
                    expanded = speedMenuExpanded,
                    speed = playbackSpeed,
                    onSpeedChange = {
                        onPlaybackSpeedChange(it)
                        playerPreferences.playerSpeed().set(it)
                    },
                    onDismissRequest = { speedMenuExpanded = false },
                )
            }
        }
        AnimatedVisibility(
            currentChapter != null && playerPreferences.showCurrentChapter().get(),
            enter = fadeIn(
                if (reduceMotion) {
                    tween(AppleMotion.ReducedMotionFadeDurationMs)
                } else {
                    appleSpring(0.32f, 0.90f)
                },
            ),
            exit = fadeOut(
                if (reduceMotion) {
                    tween(AppleMotion.ReducedMotionFadeDurationMs)
                } else {
                    appleSpring(0.32f, 0.90f)
                },
            ),
        ) {
            CurrentChapter(
                chapter = currentChapter!!,
                onClick = { onOpenSheet(Sheets.Chapters) },
            )
        }
    }
}
