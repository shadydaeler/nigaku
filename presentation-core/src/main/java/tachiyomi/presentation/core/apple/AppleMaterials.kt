package tachiyomi.presentation.core.apple

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Stable
class AppleHazeState internal constructor(
    internal val hazeState: HazeState,
)

@Composable
fun rememberAppleHazeState(): AppleHazeState? {
    // Skip capturing the source layer as well as the blur effect in fallback mode.
    val accessibility = LocalAppleAccessibility.current
    if (!accessibility.liveBlur || accessibility.reduceTransparency || accessibility.increaseContrast ||
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S
    ) {
        return null
    }
    val context = LocalContext.current
    if (remember(context) { isLowRamDevice(context) }) return null

    val hazeState = rememberHazeState()
    return remember(hazeState) { AppleHazeState(hazeState) }
}

val LocalAppleHazeState = compositionLocalOf<AppleHazeState?> { null }

enum class AppleGlassTier(
    val blurRadius: Dp,
    val lightTintAlpha: Float,
    val darkTintAlpha: Float,
) {
    Capsule(blurRadius = 16.dp, lightTintAlpha = 0.72f, darkTintAlpha = 0.68f),
    Bar(blurRadius = 24.dp, lightTintAlpha = 0.76f, darkTintAlpha = 0.90f),
    Sheet(blurRadius = 32.dp, lightTintAlpha = 0.84f, darkTintAlpha = 0.82f),
}

enum class AppleEdge {
    Top,
    Bottom,
}

fun Modifier.appleHazeSource(
    state: AppleHazeState? = null,
    zIndex: Float = 0f,
): Modifier = composed {
    val resolvedState = state ?: LocalAppleHazeState.current
    if (resolvedState != null) {
        hazeSource(state = resolvedState.hazeState, zIndex = zIndex)
    } else {
        this
    }
}

fun Modifier.appleGlass(
    tier: AppleGlassTier = AppleGlassTier.Bar,
    shape: Shape = AppleShapes.Large,
    hazeState: AppleHazeState? = null,
    tintOverride: Color? = null,
    progressiveEdge: AppleEdge? = null,
    borderEnabled: Boolean = true,
): Modifier = composed {
    val accessibility = LocalAppleAccessibility.current
    val appleColors = LocalAppleColors.current
    val resolvedState = hazeState ?: LocalAppleHazeState.current

    val baseSurface = appleColors.glassSurface
    val tierAlpha = if (appleColors.isDark) tier.darkTintAlpha else tier.lightTintAlpha
    // In dark themes tint bars with the app background so glass reads as black, not grey.
    val tintBase = tintOverride ?: if (appleColors.isDark) appleColors.groupedBackground else baseSurface
    val tintColor = if (tintOverride != null && tintOverride.alpha < 1f) {
        tintOverride
    } else {
        tintBase.copy(alpha = tierAlpha)
    }

    val borderWidth = if (accessibility.increaseContrast) 1.dp else 0.5.dp
    val borderBrush = remember(
        accessibility.increaseContrast,
        appleColors.separator,
        appleColors.glassBorderTop,
        appleColors.glassBorderBottom,
    ) {
        if (accessibility.increaseContrast) {
            val contrastColor = appleColors.separator.copy(alpha = 0.85f)
            Brush.verticalGradient(listOf(contrastColor, contrastColor))
        } else {
            Brush.verticalGradient(
                listOf(
                    appleColors.glassBorderTop,
                    appleColors.glassBorderBottom,
                ),
            )
        }
    }

    val useSolidFallback =
        accessibility.reduceTransparency ||
            accessibility.increaseContrast ||
            resolvedState == null

    if (useSolidFallback) {
        val fallbackAlpha = when {
            accessibility.increaseContrast -> 0.98f
            accessibility.reduceTransparency -> 0.94f
            else -> 0.90f
        }
        val fallbackColor = (tintOverride ?: baseSurface).copy(alpha = fallbackAlpha)
        this
            .clip(shape)
            .background(color = fallbackColor, shape = shape)
            .then(
                if (borderEnabled) {
                    Modifier.border(width = borderWidth, brush = borderBrush, shape = shape)
                } else {
                    Modifier
                },
            )
    } else {
        val fallbackTint = (tintOverride ?: baseSurface).copy(alpha = 0.90f)
        val style = remember(
            tier,
            baseSurface,
            tintColor,
            fallbackTint,
            progressiveEdge,
        ) {
            val progressive = when (progressiveEdge) {
                AppleEdge.Top -> HazeProgressive.verticalGradient(
                    startIntensity = 1f,
                    endIntensity = 0.25f,
                )

                AppleEdge.Bottom -> HazeProgressive.verticalGradient(
                    startIntensity = 0.25f,
                    endIntensity = 1f,
                )

                null -> null
            }
            HazeBlurStyle {
                blurEnabled(true)
                blurRadius(tier.blurRadius)
                noiseFactor(0f)
                backgroundColor(baseSurface)
                colorEffects(listOf(HazeColorEffect.tint(tintColor)))
                fallbackColorEffect(HazeColorEffect.tint(fallbackTint))
                progressive(progressive)
            }
        }
        this
            .clip(shape)
            .hazeBlur(
                input = HazeInput.Sources(resolvedState.hazeState),
                style = style,
            )
            .then(
                if (borderEnabled) {
                    Modifier.border(width = borderWidth, brush = borderBrush, shape = shape)
                } else {
                    Modifier
                },
            )
    }
}

@Composable
fun Modifier.appleSmokedGlass(
    shape: Shape = AppleShapes.Capsule,
    alpha: Float = 0.72f,
    borderEnabled: Boolean = true,
): Modifier {
    val accessibility = LocalAppleAccessibility.current
    val resolvedAlpha = when {
        accessibility.increaseContrast -> alpha.coerceAtLeast(0.92f)
        accessibility.reduceTransparency -> alpha.coerceAtLeast(0.90f)
        else -> alpha
    }
    val fillColor = Color(0xFF141416).copy(alpha = resolvedAlpha)
    val borderWidth = if (accessibility.increaseContrast) 1.dp else 0.5.dp
    val borderBrush = if (accessibility.increaseContrast) {
        SmokedGlassContrastBorderBrush
    } else {
        SmokedGlassBorderBrush
    }

    return this
        .clip(shape)
        .background(color = fillColor, shape = shape)
        .then(
            if (borderEnabled) {
                Modifier.border(width = borderWidth, brush = borderBrush, shape = shape)
            } else {
                Modifier
            },
        )
}

private val SmokedGlassContrastBorderBrush = Brush.verticalGradient(
    listOf(
        Color.White.copy(alpha = 0.45f),
        Color.White.copy(alpha = 0.45f),
    ),
)

private val SmokedGlassBorderBrush = Brush.verticalGradient(
    listOf(
        Color.White.copy(alpha = 0.24f),
        Color.White.copy(alpha = 0.06f),
    ),
)

fun Modifier.appleScrollEdgeFeather(
    edge: AppleEdge,
    hazeState: AppleHazeState? = null,
): Modifier = composed {
    val accessibility = LocalAppleAccessibility.current
    val appleColors = LocalAppleColors.current
    val resolvedState = hazeState ?: LocalAppleHazeState.current

    val edgeBase = appleColors.groupedBackground
    val scrimAlpha = if (accessibility.increaseContrast) 0.96f else 0.82f
    val scrimBrush = remember(edge, edgeBase, scrimAlpha) {
        when (edge) {
            AppleEdge.Top -> Brush.verticalGradient(
                listOf(edgeBase.copy(alpha = scrimAlpha), Color.Transparent),
            )

            AppleEdge.Bottom -> Brush.verticalGradient(
                listOf(Color.Transparent, edgeBase.copy(alpha = scrimAlpha)),
            )
        }
    }

    val useBlur =
        !accessibility.reduceTransparency &&
            !accessibility.increaseContrast &&
            resolvedState != null

    if (!useBlur) {
        this.background(brush = scrimBrush)
    } else {
        val style = remember(edge, edgeBase) {
            val progressive = when (edge) {
                AppleEdge.Top -> HazeProgressive.verticalGradient(
                    startIntensity = 1f,
                    endIntensity = 0f,
                )

                AppleEdge.Bottom -> HazeProgressive.verticalGradient(
                    startIntensity = 0f,
                    endIntensity = 1f,
                )
            }
            HazeBlurStyle {
                blurEnabled(true)
                blurRadius(16.dp)
                noiseFactor(0.02f)
                backgroundColor(edgeBase)
                colorEffects(listOf(HazeColorEffect.tint(edgeBase.copy(alpha = 0.45f))))
                fallbackColorEffect(HazeColorEffect.tint(edgeBase.copy(alpha = 0.80f)))
                progressive(progressive)
            }
        }
        this
            .clip(RectangleShape)
            .hazeBlur(
                input = HazeInput.Sources(resolvedState.hazeState),
                style = style,
            )
            .background(brush = scrimBrush)
    }
}

private fun isLowRamDevice(context: Context): Boolean = try {
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    activityManager?.isLowRamDevice == true
} catch (_: Throwable) {
    false
}
