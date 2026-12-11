package tachiyomi.presentation.core.apple

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt

fun <T> appleSpring(
    response: Float = 0.35f,
    damping: Float = 1.0f,
    visibilityThreshold: T? = null,
): SpringSpec<T> {
    val safeResponse = response.coerceAtLeast(0.001f)
    val safeDamping = damping.coerceAtLeast(0.05f)
    val stiffness = ((2.0 * PI) / safeResponse).pow(2).toFloat()
    return spring(
        dampingRatio = safeDamping,
        stiffness = stiffness,
        visibilityThreshold = visibilityThreshold,
    )
}

object AppleMotion {
    val DefaultSpring = appleSpring<Float>(response = 0.35f, damping = 1.0f)
    val MoveSpring = appleSpring<Float>(response = 0.40f, damping = 1.0f)
    val SheetSpring = appleSpring<Float>(response = 0.30f, damping = 0.80f)
    val RotationSpring = appleSpring<Float>(response = 0.40f, damping = 0.80f)
    val SnappySpring = appleSpring<Float>(response = 0.25f, damping = 1.0f)

    @Suppress("ktlint:standard:property-naming")
    const val ReducedMotionFadeDurationMs = 180
}

fun project(
    velocityPxPerSec: Float,
    decelRate: Float = 0.998f,
): Float = (velocityPxPerSec / 1000f) * decelRate / (1f - decelRate)

fun rubberband(
    overshoot: Float,
    dimension: Float,
    constant: Float = 0.55f,
): Float {
    if (dimension <= 0f) return 0f
    return (overshoot * dimension * constant) / (dimension + constant * abs(overshoot))
}

fun Modifier.applePressable(
    pressedScale: Float = 0.96f,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
): Modifier = composed {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    var isPressed by remember { mutableStateOf(false) }

    if (!enabled && isPressed) {
        isPressed = false
    }

    if (interactionSource != null) {
        LaunchedEffect(interactionSource, enabled) {
            if (!enabled) {
                isPressed = false
                return@LaunchedEffect
            }
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> isPressed = true
                    is PressInteraction.Release, is PressInteraction.Cancel -> isPressed = false
                }
            }
        }
    }

    val activePressed = isPressed && enabled
    val scale by animateFloatAsState(
        targetValue = if (!reduceMotion && activePressed) pressedScale else 1f,
        animationSpec = if (activePressed) {
            tween(durationMillis = 100)
        } else {
            appleSpring(response = 0.32f, damping = 1.0f)
        },
        label = "applePressableScale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (reduceMotion && activePressed) 0.7f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "applePressableAlpha",
    )

    val pointerModifier = if (interactionSource == null && enabled) {
        Modifier.pointerInput(enabled) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                isPressed = true
                try {
                    waitForUpOrCancellation()
                } finally {
                    isPressed = false
                }
            }
        }
    } else {
        Modifier
    }

    this
        .then(pointerModifier)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            this.alpha = alpha
        }
}

object AppleTransitions {
    fun parallaxPush(reduceMotion: Boolean): ContentTransform {
        if (reduceMotion) {
            val fadeSpec = tween<Float>(durationMillis = AppleMotion.ReducedMotionFadeDurationMs)
            return fadeIn(animationSpec = fadeSpec) togetherWith fadeOut(animationSpec = fadeSpec)
        }
        val slideSpec = appleSpring(
            response = 0.38f,
            damping = 1.0f,
            visibilityThreshold = IntOffset.VisibilityThreshold,
        )
        return ContentTransform(
            targetContentEnter = slideInHorizontally(animationSpec = slideSpec) { fullWidth -> fullWidth },
            initialContentExit = slideOutHorizontally(animationSpec = slideSpec) { fullWidth ->
                -(fullWidth * 0.28f).roundToInt()
            } + fadeOut(
                animationSpec = tween(durationMillis = 320),
                targetAlpha = 0.85f,
            ),
            targetContentZIndex = 1f,
        )
    }

    fun parallaxPop(reduceMotion: Boolean): ContentTransform {
        if (reduceMotion) {
            val fadeSpec = tween<Float>(durationMillis = AppleMotion.ReducedMotionFadeDurationMs)
            return fadeIn(animationSpec = fadeSpec) togetherWith fadeOut(animationSpec = fadeSpec)
        }
        val slideSpec = appleSpring(
            response = 0.38f,
            damping = 1.0f,
            visibilityThreshold = IntOffset.VisibilityThreshold,
        )
        return ContentTransform(
            targetContentEnter = slideInHorizontally(animationSpec = slideSpec) { fullWidth ->
                -(fullWidth * 0.28f).roundToInt()
            } + fadeIn(
                animationSpec = tween(durationMillis = 320),
                initialAlpha = 0.85f,
            ),
            initialContentExit = slideOutHorizontally(animationSpec = slideSpec) { fullWidth -> fullWidth },
            targetContentZIndex = -1f,
        )
    }

    fun tabCrossFade(reduceMotion: Boolean = false): ContentTransform {
        val duration = if (reduceMotion) AppleMotion.ReducedMotionFadeDurationMs else 150
        val spec = tween<Float>(durationMillis = duration)
        return fadeIn(animationSpec = spec) togetherWith fadeOut(animationSpec = spec)
    }
}
