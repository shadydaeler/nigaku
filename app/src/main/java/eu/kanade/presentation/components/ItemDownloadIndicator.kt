package eu.kanade.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.fill.CheckCircle
import mihon.icons.phosphor.regular.ArrowDown
import mihon.icons.phosphor.regular.DownloadSimple
import mihon.icons.phosphor.regular.WarningCircle
import tachiyomi.presentation.core.apple.AppleActivitySpinner
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.components.material.IconButtonTokens
import kotlin.math.roundToInt

enum class ItemDownloadState {
    NotDownloaded,
    Queued,
    Downloading,
    Downloaded,
    Error,
}

@Composable
fun ItemDownloadIndicator(
    state: ItemDownloadState,
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    accentColor: Color? = null,
) {
    val appleColors = LocalAppleColors.current
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val hapticFeedback = LocalHapticFeedback.current
    val resolvedAccent = accentColor ?: if (appleColors.isDark == isSystemInDarkTheme()) {
        appleColors.accent
    } else {
        MaterialTheme.colorScheme.primary
    }
    val clampedProgress = progress.coerceIn(0f, 1f)
    val semanticsModifier = when (state) {
        ItemDownloadState.Downloading -> Modifier.semantics {
            val percent = (clampedProgress * 100f).roundToInt()
            progressBarRangeInfo = ProgressBarRangeInfo(current = clampedProgress, range = 0f..1f)
            stateDescription = "$percent%"
        }

        else -> Modifier
    }

    Box(
        modifier = modifier
            .size(IconButtonTokens.StateLayerSize)
            .commonClickable(
                enabled = enabled,
                hapticFeedback = hapticFeedback,
                onLongClick = { onLongClick?.invoke() },
                onClick = onClick,
            )
            .then(semanticsModifier),
        contentAlignment = Alignment.Center,
    ) {
        DownloadStateContent(state, idleState = ItemDownloadState.NotDownloaded) { targetState ->
            when (targetState) {
                ItemDownloadState.NotDownloaded -> {
                    Icon(
                        imageVector = Phosphor.Regular.DownloadSimple,
                        contentDescription = null,
                        modifier = Modifier.size(IndicatorSize),
                        tint = tint,
                    )
                }

                ItemDownloadState.Queued -> {
                    AppleActivitySpinner(
                        modifier = IndicatorModifier,
                        color = tint,
                    )
                }

                ItemDownloadState.Downloading -> {
                    val animatedProgress by animateFloatAsState(
                        targetValue = clampedProgress,
                        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.30f, damping = 1.0f),
                        label = "itemDownloadProgress",
                    )
                    Box(
                        modifier = IndicatorModifier,
                        contentAlignment = Alignment.Center,
                    ) {
                        val trackColor = tint.copy(alpha = TRACK_ALPHA)
                        Canvas(modifier = Modifier.size(IndicatorSize - IndicatorPadding * 2)) {
                            val strokePx = IndicatorStrokeWidth.toPx()
                            val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = stroke,
                            )
                            drawArc(
                                color = resolvedAccent,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                style = stroke,
                            )
                        }
                        Icon(
                            imageVector = Phosphor.Regular.ArrowDown,
                            contentDescription = null,
                            modifier = ArrowModifier,
                            tint = resolvedAccent,
                        )
                    }
                }

                ItemDownloadState.Downloaded -> {
                    Icon(
                        imageVector = Phosphor.Fill.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(IndicatorSize),
                        tint = tint,
                    )
                }

                ItemDownloadState.Error -> {
                    Icon(
                        imageVector = Phosphor.Regular.WarningCircle,
                        contentDescription = null,
                        modifier = Modifier.size(IndicatorSize),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

// Most visible rows never start a download. Build the transition only when there is a state change.
@Composable
internal fun <T> DownloadStateContent(state: T, idleState: T, content: @Composable (T) -> Unit) {
    val transitionState = remember { MutableTransitionState(state) }
    transitionState.targetState = state
    if (state == idleState && transitionState.isIdle) {
        content(state)
        return
    }

    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    rememberTransition(transitionState, label = "downloadState").AnimatedContent(
        transitionSpec = {
            if (reduceMotion) {
                val spec = tween<Float>(durationMillis = AppleMotion.ReducedMotionFadeDurationMs)
                fadeIn(spec) togetherWith fadeOut(spec)
            } else {
                (fadeIn(tween(180)) + scaleIn(initialScale = 0.80f, animationSpec = appleSpring(0.28f, 0.85f)))
                    .togetherWith(fadeOut(tween(140)) + scaleOut(targetScale = 0.80f))
            }
        },
    ) { content(it) }
}

@Composable
internal fun Modifier.commonClickable(
    enabled: Boolean,
    hapticFeedback: HapticFeedback,
    onLongClick: () -> Unit,
    onClick: () -> Unit,
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    return this
        .applePressable(
            pressedScale = 0.88f,
            enabled = enabled,
            interactionSource = interactionSource,
        )
        .combinedClickable(
            enabled = enabled,
            onLongClick = {
                onLongClick()
                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onClick = onClick,
            role = Role.Button,
            interactionSource = interactionSource,
            indication = null,
        )
}

internal val IndicatorSize = 26.dp
internal val IndicatorPadding = 1.dp
internal val IndicatorWavelength = 7.dp
internal const val INDICATOR_AMPLITUDE = 0f
internal const val TRACK_ALPHA = 0.25f

internal val IndicatorStrokeWidth = 2.dp

internal val IndicatorModifier = Modifier
    .size(IndicatorSize)
    .padding(IndicatorPadding)
internal val ArrowModifier = Modifier
    .size(IndicatorSize - 7.dp)
