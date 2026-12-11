package eu.kanade.tachiyomi.ui.player.controls.components.dialogs

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import eu.kanade.presentation.player.components.PlayerDarkOverlayTheme
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.TextButton
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun PlayerDialog(
    title: String,
    modifier: Modifier = Modifier,
    onConfirmRequest: (() -> Unit)? = null,
    onDismissRequest: () -> Unit,
    content: @Composable (() -> Unit)? = null,
) {
    val haptics = currentAppleHaptics()
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        appeared = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = if (reduceMotion) {
            tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs)
        } else {
            AppleMotion.SnappySpring
        },
        label = "playerDialogAlpha",
    )
    val scale by animateFloatAsState(
        targetValue = if (reduceMotion || appeared) 1f else 0.94f,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            appleSpring(response = 0.30f, damping = 0.85f)
        },
        label = "playerDialogScale",
    )

    val onConfirm = {
        haptics.confirm()
        onConfirmRequest?.invoke()
        onDismissRequest()
    }

    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        PlayerDarkOverlayTheme {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        this.alpha = alpha
                        this.scaleX = scale
                        this.scaleY = scale
                    }
                    .appleSmokedGlass(shape = AppleShapes.Dialog, alpha = 0.88f),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = title,
                        style = AppleTypography.title3,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )

                    content?.invoke()

                    if (onConfirmRequest != null) {
                        AppleInsetDivider(
                            startIndent = 0.dp,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            TextButton(
                                onClick = {
                                    haptics.lightImpact()
                                    onDismissRequest()
                                },
                                modifier = Modifier.applePressable(0.95f),
                            ) {
                                Text(stringResource(MR.strings.action_cancel))
                            }

                            TextButton(
                                onClick = onConfirm,
                                modifier = Modifier.applePressable(0.95f),
                            ) {
                                Text(stringResource(MR.strings.action_ok))
                            }
                        }
                    }
                }
            }
        }
    }
}
