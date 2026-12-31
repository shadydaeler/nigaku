package eu.kanade.tachiyomi.ui.player.controls

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.ui.player.controls.components.ControlsButton
import `is`.xyz.mpv.Utils
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.fill.Play
import mihon.icons.phosphor.regular.Pause
import mihon.icons.phosphor.regular.SkipBack
import mihon.icons.phosphor.regular.SkipForward
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleActivitySpinner
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import kotlin.math.abs

@Composable
fun MiddlePlayerControls(
    // previous
    hasPrevious: Boolean,
    onSkipPrevious: () -> Unit,

    // middle
    isLoading: Boolean,
    isLoadingEpisode: Boolean,
    controlsShown: Boolean,
    areControlsLocked: Boolean,
    showLoadingCircle: Boolean,
    paused: Boolean,
    reduceMotion: Boolean,
    gestureSeekAmount: Pair<Int, Int>?,
    onPlayPauseClick: () -> Unit,

    // next
    hasNext: Boolean,
    onSkipNext: () -> Unit,

    enter: EnterTransition,
    exit: ExitTransition,
    modifier: Modifier = Modifier,
) {
    val haptics = currentAppleHaptics()
    val clickEvent = LocalPlayerButtonsClickEvent.current

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.large),
    ) {
        AnimatedVisibility(
            visible = controlsShown && !areControlsLocked && gestureSeekAmount == null,
            enter = enter,
            exit = exit,
        ) {
            ControlsButton(
                icon = Phosphor.Regular.SkipBack,
                title = stringResource(AYMR.strings.action_previous_episode),
                onClick = onSkipPrevious,
                iconSize = 28.dp,
                enabled = hasPrevious,
                smoked = true,
                smokedSize = 52.dp,
            )
        }

        val interaction = remember { MutableInteractionSource() }
        when {
            gestureSeekAmount != null -> {
                Box(
                    modifier = Modifier
                        .appleSmokedGlass(shape = AppleShapes.Capsule, alpha = 0.76f)
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(
                            AYMR.strings.player_gesture_seek_indicator,
                            if (gestureSeekAmount.second >= 0) '+' else '-',
                            Utils.prettyTime(abs(gestureSeekAmount.second)),
                            Utils.prettyTime(gestureSeekAmount.first + gestureSeekAmount.second),
                        ),
                        style = AppleTypography.title3.tabular().copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            (isLoading || isLoadingEpisode) && showLoadingCircle -> {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .appleSmokedGlass(shape = AppleShapes.Capsule, alpha = 0.72f),
                    contentAlignment = Alignment.Center,
                ) {
                    AppleActivitySpinner(
                        color = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            else -> {
                AnimatedVisibility(
                    visible = controlsShown && !areControlsLocked,
                    enter = enter,
                    exit = exit,
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .applePressable(
                                pressedScale = 0.88f,
                                interactionSource = interaction,
                            )
                            .appleSmokedGlass(shape = AppleShapes.Capsule, alpha = 0.74f)
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                role = Role.Button,
                                onClick = {
                                    haptics.lightImpact()
                                    clickEvent()
                                    onPlayPauseClick()
                                },
                            )
                            .padding(18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Crossfade(
                            targetState = paused,
                            animationSpec = playerControlsEnterAnimationSpec(reduceMotion),
                            label = "playPause",
                        ) { showPlay ->
                            Icon(
                                imageVector = if (showPlay) Phosphor.Fill.Play else Phosphor.Regular.Pause,
                                contentDescription = stringResource(
                                    if (showPlay) AYMR.strings.action_play else MR.strings.action_pause,
                                ),
                                tint = Color.White,
                                modifier = Modifier.size(40.dp),
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = controlsShown && !areControlsLocked && gestureSeekAmount == null,
            enter = enter,
            exit = exit,
        ) {
            ControlsButton(
                icon = Phosphor.Regular.SkipForward,
                title = stringResource(AYMR.strings.action_next_episode),
                onClick = onSkipNext,
                iconSize = 28.dp,
                enabled = hasNext,
                smoked = true,
                smokedSize = 52.dp,
            )
        }
    }
}
