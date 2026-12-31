package eu.kanade.presentation.updates

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import tachiyomi.presentation.core.apple.AppleGlassIconButton
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import kotlin.time.Instant

@Immutable
internal data class UpdatesBarAction(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

@Immutable
internal data class UpdatesDateSection<T>(
    val date: LocalDate,
    val items: List<T>,
)

// The updates query already orders rows by fetch time. Preserve that order within each day.
internal inline fun <T> groupUpdatesByDate(items: List<T>, dateFetch: (T) -> Long): List<UpdatesDateSection<T>> {
    if (items.isEmpty()) return emptyList()
    val zone = TimeZone.currentSystemDefault()
    return items.groupBy { Instant.fromEpochMilliseconds(dateFetch(it)).toLocalDateTime(zone).date }
        .map { (date, rows) -> UpdatesDateSection(date, rows) }
}

internal fun updatesGroupedShape(
    isFirst: Boolean,
    isLast: Boolean,
): Shape = when {
    isFirst && isLast -> AppleShapes.Medium
    isFirst -> RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
    isLast -> RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp)
    else -> RectangleShape
}

@Composable
internal fun UpdatesStickyDateHeader(
    text: String,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val headerAlpha = if (accessibility.reduceTransparency || accessibility.increaseContrast) 0.98f else 0.90f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(appleColors.groupedBackground.copy(alpha = headerAlpha))
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text(
            text = text,
            style = AppleTypography.title3,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun UpdatesGlassActionOrb(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color? = null,
    showActiveDot: Boolean = false,
) {
    val appleColors = LocalAppleColors.current
    TooltipBox(
        positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
        tooltip = {
            PlainTooltip {
                Text(title)
            }
        },
        state = rememberTooltipState(),
        focusable = false,
        modifier = modifier,
    ) {
        AppleGlassIconButton(
            onClick = onClick,
            size = 38.dp,
        ) {
            Box {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint ?: LocalContentColor.current,
                    modifier = Modifier.size(20.dp),
                )
                if (showActiveDot) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 2.dp, y = (-2).dp)
                            .size(6.dp)
                            .background(color = appleColors.accent, shape = CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
internal fun UpdatesFloatingActionBar(
    visible: Boolean,
    actions: List<UpdatesBarAction>,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val haptics = currentAppleHaptics()

    val enter = if (reduceMotion) {
        fadeIn(tween(AppleMotion.ReducedMotionFadeDurationMs))
    } else {
        slideInVertically(appleSpring(response = 0.32f, damping = 0.88f)) { it } +
            scaleIn(
                initialScale = 0.94f,
                animationSpec = appleSpring(response = 0.32f, damping = 0.90f),
            ) +
            fadeIn(tween(150))
    }
    val exit = if (reduceMotion) {
        fadeOut(tween(AppleMotion.ReducedMotionFadeDurationMs))
    } else {
        slideOutVertically(appleSpring(response = 0.28f, damping = 1.0f)) { it } +
            scaleOut(
                targetScale = 0.94f,
                animationSpec = appleSpring(response = 0.28f, damping = 1.0f),
            ) +
            fadeOut(tween(120))
    }

    AnimatedVisibility(
        visible = visible && actions.isNotEmpty(),
        enter = enter,
        exit = exit,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .appleGlass(
                        tier = AppleGlassTier.Bar,
                        shape = AppleShapes.Capsule,
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                actions.forEach { action ->
                    val interactionSource = remember { MutableInteractionSource() }
                    TooltipBox(
                        positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                        tooltip = {
                            PlainTooltip {
                                Text(action.title)
                            }
                        },
                        state = rememberTooltipState(),
                        focusable = false,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(AppleShapes.Capsule)
                                .applePressable(
                                    pressedScale = 0.90f,
                                    interactionSource = interactionSource,
                                )
                                .clickable(
                                    role = Role.Button,
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = {
                                        haptics.lightImpact()
                                        action.onClick()
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = action.icon,
                                contentDescription = action.title,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
