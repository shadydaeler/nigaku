package eu.kanade.presentation.entries.components

import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.appleCoverBoundsTransform

// Match the grid and detail clips within the same navigation host.
internal val LocalSharedCoverCorners = staticCompositionLocalOf<SharedCoverCorners?> { null }

internal class SharedCoverCorners {
    val gridSources = mutableMapOf<String, CoverCornerMorph>()
}

@OptIn(ExperimentalSharedTransitionApi::class)
internal class CoverCornerMorph(private val gridShape: RoundedCornerShape) : SharedTransitionScope.OverlayClip {
    private val path = Path()
    private var endpoints by mutableStateOf<Pair<Rect, Rect>?>(null)

    val hasEndpoints: Boolean get() = endpoints != null

    val boundsTransform = BoundsTransform { initial, target ->
        endpoints = initial to target
        appleCoverBoundsTransform.createAnimationSpec(initial, target)
    }

    fun clearEndpoints() {
        endpoints = null
    }

    override fun getClipPath(
        sharedContentState: SharedTransitionScope.SharedContentState,
        bounds: Rect,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Path? {
        val (initialBounds, targetBounds) = endpoints
            ?: return sharedContentState.parentSharedContentState?.clipPathInOverlay
        val gridRadius = gridShape.topStart.toPx(initialBounds.size, density)
        val detailRadius = AppleShapes.Medium.topStart.toPx(targetBounds.size, density)
        val radius = lerp(gridRadius, detailRadius, progress(bounds, initialBounds, targetBounds))
            .coerceAtMost(bounds.size.minDimension / 2f)

        path.rewind()
        path.addRoundRect(RoundRect(bounds, CornerRadius(radius)))
        return path
    }

    private fun progress(bounds: Rect, initialBounds: Rect, targetBounds: Rect): Float {
        // Project the current bounds onto the spring's path. Position still tracks progress when
        // the thumbnail and detail cover have the same size.
        val left = targetBounds.left - initialBounds.left
        val top = targetBounds.top - initialBounds.top
        val right = targetBounds.right - initialBounds.right
        val bottom = targetBounds.bottom - initialBounds.bottom
        val distanceSquared = left * left + top * top + right * right + bottom * bottom
        if (distanceSquared == 0f) return 1f

        val traveled = (bounds.left - initialBounds.left) * left +
            (bounds.top - initialBounds.top) * top +
            (bounds.right - initialBounds.right) * right +
            (bounds.bottom - initialBounds.bottom) * bottom
        return (traveled / distanceSquared).coerceIn(0f, 1f)
    }
}
