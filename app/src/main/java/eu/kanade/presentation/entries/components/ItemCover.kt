package eu.kanade.presentation.entries.components

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import coil3.compose.AsyncImage
import eu.kanade.presentation.util.rememberResourceBitmapPainter
import eu.kanade.tachiyomi.R
import mihon.core.navigation.LocalAnimatedVisibilityScope
import mihon.core.navigation.LocalSharedTransitionScope
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.appleCoverBoundsTransform
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics

enum class ItemCover(val ratio: Float) {
    Square(1f / 1f),
    Book(2f / 3f),
    Thumb(16f / 9f),
    ;

    @Composable
    operator fun invoke(
        data: Any?,
        modifier: Modifier = Modifier,
        contentDescription: String = "",
        shape: Shape? = if (this == Square) AppleShapes.Small else AppleShapes.Medium,
        onClick: (() -> Unit)? = null,
        sharedElementKey: String? = null,
    ) {
        val interactiveModifier = if (onClick != null) {
            val haptics = currentAppleHaptics()
            val interactionSource = remember { MutableInteractionSource() }
            Modifier
                .applePressable(
                    pressedScale = 0.96f,
                    interactionSource = interactionSource,
                )
                .clickable(
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        haptics.lightImpact()
                        onClick()
                    },
                )
        } else {
            Modifier
        }

        AsyncImage(
            model = data,
            placeholder = ColorPainter(CoverPlaceholderColor),
            error = rememberResourceBitmapPainter(id = R.drawable.cover_error),
            contentDescription = contentDescription,
            modifier = modifier
                .appleSharedCover(sharedElementKey, shape)
                .aspectRatio(ratio)
                .then(interactiveModifier),
            contentScale = ContentScale.Crop,
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.appleSharedCover(
    key: String?,
    shape: Shape? = null,
    gridShape: RoundedCornerShape? = null,
    coverModifier: Modifier = Modifier,
): Modifier {
    val coverShape = gridShape ?: shape
    val restingClip = if (coverShape == null) Modifier else Modifier.clip(coverShape)
    if (key == null) return then(coverModifier).then(restingClip)
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current
    if (reduceMotion || sharedTransitionScope == null || animatedVisibilityScope == null) {
        return then(coverModifier).then(restingClip)
    }

    val corners = LocalSharedCoverCorners.current
    val morph = if (gridShape != null && corners != null) {
        val gridMorph = remember(key, gridShape) { CoverCornerMorph(gridShape) }
        DisposableEffect(corners, key, gridMorph) {
            corners.gridSources[key] = gridMorph
            onDispose { corners.gridSources.remove(key, gridMorph) }
        }
        gridMorph
    } else if (shape == AppleShapes.Medium) {
        // Keep the same morph until the detail is disposed, even if the source grid leaves first.
        val detailMorph = remember(corners, key) { corners?.gridSources?.get(key) }
        if (detailMorph != null) {
            DisposableEffect(detailMorph) {
                onDispose { detailMorph.clearEndpoints() }
            }
        }
        detailMorph
    } else {
        null
    }

    return with(sharedTransitionScope) {
        val sharedState = rememberSharedContentState(key = key)
        if (morph == null || coverShape == null) {
            // Keep the outgoing poster under the incoming image while Coil resolves it.
            this@appleSharedCover.sharedBounds(
                sharedState,
                animatedVisibilityScope = animatedVisibilityScope,
                enter = EnterTransition.None,
                exit = ExitTransition.None,
                boundsTransform = appleCoverBoundsTransform,
            ).then(coverModifier).then(restingClip)
        } else {
            this@appleSharedCover.sharedBounds(
                sharedState,
                animatedVisibilityScope = animatedVisibilityScope,
                enter = EnterTransition.None,
                exit = ExitTransition.None,
                boundsTransform = if (gridShape == null) morph.boundsTransform else appleCoverBoundsTransform,
                clipInOverlayDuringTransition = morph,
            ).then(coverModifier).graphicsLayer {
                this.shape = coverShape
                // The overlay applies one radius in screen pixels after the cover is scaled.
                clip = !(sharedTransitionScope.isTransitionActive && sharedState.isMatchFound && morph.hasEndpoints)
            }
        }
    }
}

private val CoverPlaceholderColor = Color(0x1F888888)
