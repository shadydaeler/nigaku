package tachiyomi.presentation.core.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.ExpandMore
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics

@Composable
fun CollapsibleBox(
    heading: String,
    // SY -->
    startExpanded: Boolean = false,
    // SY <--
    content: @Composable () -> Unit,
) {
    var expanded by remember { mutableStateOf(startExpanded) }
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val haptics = currentAppleHaptics()

    val iconRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            appleSpring(response = 0.30f, damping = 0.85f)
        },
        label = "collapsibleIconRotation",
    )

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    haptics.lightImpact()
                    expanded = !expanded
                }
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = heading,
                style = AppleTypography.footnote.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                ),
            )

            Spacer(modifier = Modifier.weight(1f))

            Icon(
                imageVector = MaterialSymbols.Rounded.ExpandMore,
                contentDescription = null,
                modifier = Modifier.rotate(iconRotation),
            )
        }

        val enterTransition = if (reduceMotion) {
            fadeIn(animationSpec = tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs))
        } else {
            expandVertically(
                animationSpec = appleSpring(
                    response = 0.35f,
                    damping = 1.0f,
                    visibilityThreshold = IntSize.VisibilityThreshold,
                ),
            ) + fadeIn(animationSpec = tween(durationMillis = 180))
        }
        val exitTransition = if (reduceMotion) {
            fadeOut(animationSpec = tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs))
        } else {
            shrinkVertically(
                animationSpec = appleSpring(
                    response = 0.32f,
                    damping = 1.0f,
                    visibilityThreshold = IntSize.VisibilityThreshold,
                ),
            ) + fadeOut(animationSpec = tween(durationMillis = 150))
        }

        AnimatedVisibility(
            visible = expanded,
            enter = enterTransition,
            exit = exitTransition,
        ) {
            content()
        }
    }
}
