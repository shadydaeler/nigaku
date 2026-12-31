package tachiyomi.presentation.core.apple

import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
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

@OptIn(ExperimentalSharedTransitionApi::class)
val appleCoverBoundsTransform: BoundsTransform = BoundsTransform { _, _ ->
    // Stop when every edge is within a pixel so subpixel settling does not hold both screens.
    appleSpring(response = 0.29f, damping = 1f, visibilityThreshold = Rect(1f, 1f, 1f, 1f))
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
): Modifier = this.then(
    ApplePressableElement(
        pressedScale = pressedScale,
        enabled = enabled,
        interactionSource = interactionSource,
    ),
)

private data class ApplePressableElement(
    val pressedScale: Float,
    val enabled: Boolean,
    val interactionSource: MutableInteractionSource?,
) : ModifierNodeElement<ApplePressableNode>() {
    override fun create(): ApplePressableNode = ApplePressableNode(
        pressedScale = pressedScale,
        enabled = enabled,
        interactionSource = interactionSource,
    )

    override fun update(node: ApplePressableNode) {
        node.update(
            pressedScale = pressedScale,
            enabled = enabled,
            interactionSource = interactionSource,
        )
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "applePressable"
        properties["pressedScale"] = pressedScale
        properties["enabled"] = enabled
        properties["interactionSource"] = interactionSource
    }
}

private class ApplePressableNode(
    private var pressedScale: Float,
    private var enabled: Boolean,
    private var interactionSource: MutableInteractionSource?,
) : Modifier.Node(),
    DrawModifierNode,
    PointerInputModifierNode,
    CompositionLocalConsumerModifierNode {

    private var isPressed = false
    private var currentScale = 1f
    private var interactionJob: Job? = null
    private var animationJob: Job? = null
    private var animatable: Animatable<Float, *>? = null

    override fun onAttach() {
        startCollectingInteractions()
    }

    override fun onDetach() {
        interactionJob?.cancel()
        interactionJob = null
        animationJob?.cancel()
        animationJob = null
        isPressed = false
        currentScale = 1f
    }

    fun update(
        pressedScale: Float,
        enabled: Boolean,
        interactionSource: MutableInteractionSource?,
    ) {
        val sourceChanged = this.interactionSource != interactionSource
        val enabledChanged = this.enabled != enabled
        this.pressedScale = pressedScale
        this.enabled = enabled
        this.interactionSource = interactionSource

        if (!enabled && isPressed) {
            setPressed(false)
        }
        if (sourceChanged || enabledChanged) {
            startCollectingInteractions()
        }
    }

    private fun startCollectingInteractions() {
        interactionJob?.cancel()
        interactionJob = null
        val source = interactionSource
        if (!isAttached || !enabled || source == null) return
        interactionJob = coroutineScope.launch {
            source.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> setPressed(true)
                    is PressInteraction.Release, is PressInteraction.Cancel -> setPressed(false)
                }
            }
        }
    }

    private fun setPressed(pressed: Boolean) {
        val effective = pressed && enabled
        if (isPressed == effective) return
        isPressed = effective
        if (!isAttached) return

        val reduceMotion = currentValueOf(LocalAppleAccessibility).reduceMotion
        val targetScale = if (!reduceMotion && effective) pressedScale else 1f
        val spec = if (effective) {
            tween<Float>(durationMillis = 100)
        } else {
            appleSpring(response = 0.32f, damping = 1.0f)
        }

        val anim = animatable ?: Animatable(currentScale).also { animatable = it }
        animationJob?.cancel()
        animationJob = coroutineScope.launch {
            anim.animateTo(targetScale, animationSpec = spec) {
                currentScale = value
                invalidateDraw()
            }
        }
    }

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize,
    ) {
        if (interactionSource != null || !enabled || pass != PointerEventPass.Main) return
        when (pointerEvent.type) {
            PointerEventType.Press -> setPressed(true)
            PointerEventType.Release, PointerEventType.Exit -> setPressed(false)
        }
    }

    override fun onCancelPointerInput() {
        if (interactionSource == null) {
            setPressed(false)
        }
    }

    override fun ContentDrawScope.draw() {
        if (currentScale == 1f) {
            drawContent()
        } else {
            scale(scaleX = currentScale, scaleY = currentScale) {
                this@draw.drawContent()
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.appleDetailExitCard(
    transition: Transition<EnterExitState>,
    sharedScope: SharedTransitionScope?,
    canPop: Boolean,
): Modifier {
    if (sharedScope == null || LocalAppleAccessibility.current.reduceMotion) return this

    // The child animation keeps the outgoing entry alive and lets predictive Back seek it.
    val progress = transition.animateFloat(
        transitionSpec = { DetailExitSpec },
        label = "detailExitCard",
    ) { state ->
        if (canPop && state == EnterExitState.PostExit) 1f else 0f
    }
    val hasProgress = remember(progress) { derivedStateOf { progress.value > 0f } }
    val leaving = canPop && transition.targetState == EnterExitState.PostExit
    if (!leaving && !hasProgress.value) return this

    // Keep the returning screen first in hit testing while drawing the card above it.
    return with(sharedScope) { renderInSharedTransitionScopeOverlay(renderInOverlay = { true }) }
        .graphicsLayer {
            val fraction = progress.value.coerceIn(0f, 1f)
            val scale = 1f - 0.24f * fraction
            scaleX = scale
            scaleY = scale
            translationY = size.height * 0.11f * fraction
            alpha = 1f - fraction * fraction
            shape = RoundedCornerShape(28.dp * fraction)
            clip = fraction > 0f
        }
        .background(MaterialTheme.colorScheme.background)
}

private val DetailExitSpec = tween<Float>(durationMillis = 260, easing = CubicBezierEasing(0.22f, 0.65f, 0.32f, 1f))

object AppleTransitions {
    fun detailPush(reduceMotion: Boolean): ContentTransform {
        if (reduceMotion) return reducedMotionCrossFade()
        return ContentTransform(
            targetContentEnter = fadeIn(animationSpec = tween(durationMillis = 260)),
            initialContentExit = fadeOut(animationSpec = tween(durationMillis = 240)),
            targetContentZIndex = 1f,
        )
    }

    fun detailPop(reduceMotion: Boolean): ContentTransform {
        if (reduceMotion) {
            val fade = tween<Float>(AppleMotion.ReducedMotionFadeDurationMs, easing = LinearEasing)
            return ContentTransform(fadeIn(fade), fadeOut(fade), targetContentZIndex = 1f, sizeTransform = null)
        }
        // The outgoing detail card is drawn in the shared transition overlay.
        return ContentTransform(
            targetContentEnter = EnterTransition.None,
            initialContentExit = ExitTransition.None,
            targetContentZIndex = 1f,
            sizeTransform = null,
        )
    }

    private fun reducedMotionCrossFade(): ContentTransform {
        val fadeSpec = tween<Float>(durationMillis = AppleMotion.ReducedMotionFadeDurationMs)
        return fadeIn(animationSpec = fadeSpec) togetherWith fadeOut(animationSpec = fadeSpec)
    }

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

    fun predictiveParallaxPop(reduceMotion: Boolean): ContentTransform {
        if (reduceMotion) {
            val fadeSpec = tween<Float>(durationMillis = AppleMotion.ReducedMotionFadeDurationMs)
            return fadeIn(animationSpec = fadeSpec) togetherWith fadeOut(animationSpec = fadeSpec)
        }
        val linearSlideSpec = tween<IntOffset>(durationMillis = 300, easing = LinearEasing)
        val linearFadeSpec = tween<Float>(durationMillis = 300, easing = LinearEasing)
        return ContentTransform(
            targetContentEnter = slideInHorizontally(animationSpec = linearSlideSpec) { fullWidth ->
                -(fullWidth * 0.28f).roundToInt()
            } + fadeIn(
                animationSpec = linearFadeSpec,
                initialAlpha = 0.85f,
            ),
            initialContentExit = slideOutHorizontally(animationSpec = linearSlideSpec) { fullWidth -> fullWidth },
            targetContentZIndex = -1f,
        )
    }

    fun tabCrossFade(reduceMotion: Boolean = false): ContentTransform {
        val duration = if (reduceMotion) AppleMotion.ReducedMotionFadeDurationMs else 150
        val spec = tween<Float>(durationMillis = duration)
        return fadeIn(animationSpec = spec) togetherWith fadeOut(animationSpec = spec)
    }
}
