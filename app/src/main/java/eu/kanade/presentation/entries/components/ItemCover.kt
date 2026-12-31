package eu.kanade.presentation.entries.components

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
        shape: Shape = if (this == Square) AppleShapes.Small else AppleShapes.Medium,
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
                .appleSharedCover(sharedElementKey)
                .aspectRatio(ratio)
                .clip(shape)
                .then(interactiveModifier),
            contentScale = ContentScale.Crop,
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
fun Modifier.appleSharedCover(key: String?): Modifier = if (key == null) this else composed {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current
    if (reduceMotion || sharedTransitionScope == null || animatedVisibilityScope == null) {
        this
    } else {
        with(sharedTransitionScope) {
            // Keep the outgoing poster under the incoming image while Coil resolves it.
            this@composed.sharedBounds(
                rememberSharedContentState(key = key),
                animatedVisibilityScope = animatedVisibilityScope,
                enter = EnterTransition.None,
                exit = fadeOut(tween(durationMillis = 100, delayMillis = 240)),
                boundsTransform = appleCoverBoundsTransform,
            )
        }
    }
}

private val CoverPlaceholderColor = Color(0x1F888888)
