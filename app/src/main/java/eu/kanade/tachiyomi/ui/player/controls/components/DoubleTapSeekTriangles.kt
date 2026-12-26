package eu.kanade.tachiyomi.ui.player.controls.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.R
import tachiyomi.presentation.core.apple.LocalAppleAccessibility

@Composable
fun DoubleTapSeekTriangles(isForward: Boolean) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val animationDuration = 750L

    val alpha1 = remember { Animatable(if (reduceMotion) 0.9f else 0f) }
    val alpha2 = remember { Animatable(if (reduceMotion) 0.9f else 0f) }
    val alpha3 = remember { Animatable(if (reduceMotion) 0.9f else 0f) }

    LaunchedEffect(animationDuration, reduceMotion) {
        if (reduceMotion) {
            alpha1.snapTo(0.9f)
            alpha2.snapTo(0.9f)
            alpha3.snapTo(0.9f)
            return@LaunchedEffect
        }
        while (true) {
            alpha1.animateTo(1f, animationSpec = tween((animationDuration / 5).toInt()))
            alpha2.animateTo(1f, animationSpec = tween((animationDuration / 5).toInt()))
            alpha3.animateTo(1f, animationSpec = tween((animationDuration / 5).toInt()))
            alpha1.animateTo(0f, animationSpec = tween((animationDuration / 5).toInt()))
            alpha2.animateTo(0f, animationSpec = tween((animationDuration / 5).toInt()))
            alpha3.animateTo(0f, animationSpec = tween((animationDuration / 5).toInt()))
        }
    }

    val rotation = if (isForward) 0f else 180f
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.rotate(rotation),
    ) {
        DoubleTapArrow { alpha1.value }
        DoubleTapArrow { alpha2.value }
        DoubleTapArrow { alpha3.value }
    }
}

@Composable
private fun DoubleTapArrow(
    alphaProvider: () -> Float,
) {
    Icon(
        painter = painterResource(R.drawable.ic_play_seek_triangle),
        contentDescription = null,
        modifier = Modifier
            .size(width = 16.dp, height = 20.dp)
            .graphicsLayer { alpha = alphaProvider() },
        tint = Color.White,
    )
}
