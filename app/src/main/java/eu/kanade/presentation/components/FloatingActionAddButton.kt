package eu.kanade.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Add
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.shouldExpandFAB

@Composable
fun FloatingActionAddButton(
    lazyListState: LazyListState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val reduceMotion = accessibility.reduceMotion
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val expanded = lazyListState.shouldExpandFAB()

    val containerColor = if (appleColors.isDark == isSystemInDarkTheme()) {
        appleColors.accent
    } else {
        MaterialTheme.colorScheme.primary
    }
    val contentColor = MaterialTheme.colorScheme.onPrimary

    val enter = if (reduceMotion) {
        fadeIn(animationSpec = tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs))
    } else {
        expandHorizontally(animationSpec = appleSpring(response = 0.28f, damping = 1.0f)) +
            fadeIn(animationSpec = tween(durationMillis = 150))
    }
    val exit = if (reduceMotion) {
        fadeOut(animationSpec = tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs))
    } else {
        shrinkHorizontally(animationSpec = appleSpring(response = 0.25f, damping = 1.0f)) +
            fadeOut(animationSpec = tween(durationMillis = 120))
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 52.dp, minHeight = 52.dp)
            .applePressable(
                pressedScale = 0.95f,
                interactionSource = interactionSource,
            )
            .shadow(elevation = 8.dp, shape = AppleShapes.Capsule, clip = false)
            .clip(AppleShapes.Capsule)
            .background(color = containerColor, shape = AppleShapes.Capsule)
            .border(
                width = if (accessibility.increaseContrast) 1.dp else 0.5.dp,
                color = if (accessibility.increaseContrast) {
                    appleColors.separator
                } else {
                    Color.White.copy(alpha = 0.24f)
                },
                shape = AppleShapes.Capsule,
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
            .padding(horizontal = if (expanded) 18.dp else 14.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = MaterialSymbols.Rounded.Add,
                contentDescription = if (expanded) null else stringResource(MR.strings.action_add),
                tint = contentColor,
                modifier = Modifier.size(22.dp),
            )
            AnimatedVisibility(
                visible = expanded,
                enter = enter,
                exit = exit,
            ) {
                Text(
                    text = stringResource(MR.strings.action_add),
                    color = contentColor,
                    style = AppleTypography.headline,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}
