package mihon.feature.upcoming.components.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.DISABLED_ALPHA
import kotlin.time.Clock

private const val MAX_EVENTS = 3

@Composable
fun CalendarDay(
    date: LocalDate,
    events: Int,
    onDayClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }
    val isToday = today == date

    val containerColor = when {
        isSelected -> appleColors.accent.copy(alpha = if (appleColors.isDark) 0.22f else 0.14f)
        isToday -> appleColors.accent.copy(alpha = if (appleColors.isDark) 0.12f else 0.08f)
        else -> Color.Transparent
    }
    val borderModifier = when {
        isSelected -> Modifier.border(
            border = BorderStroke(width = 2.dp, color = appleColors.accent),
            shape = CircleShape,
        )

        isToday -> Modifier.border(
            border = BorderStroke(width = 1.dp, color = appleColors.accent.copy(alpha = 0.55f)),
            shape = CircleShape,
        )

        else -> Modifier
    }
    val dayTextColor = when {
        isSelected || isToday -> appleColors.accent
        date < today -> MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_ALPHA)
        else -> MaterialTheme.colorScheme.onSurface
    }
    val dayFontWeight = when {
        isSelected || isToday -> FontWeight.Bold
        events > 0 -> FontWeight.SemiBold
        else -> FontWeight.Normal
    }

    Box(
        modifier = modifier
            .padding(2.dp)
            .defaultMinSize(minWidth = 42.dp, minHeight = 42.dp)
            .applePressable(
                pressedScale = 0.90f,
                interactionSource = interactionSource,
            )
            .then(borderModifier)
            .clip(shape = CircleShape)
            .background(color = containerColor, shape = CircleShape)
            .semantics { selected = isSelected }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptics.segmentTick()
                    onDayClick()
                },
            )
            .circleLayout(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = date.day.toString(),
                textAlign = TextAlign.Center,
                style = AppleTypography.subheadline.tabular().copy(fontWeight = dayFontWeight),
                color = dayTextColor,
            )
            if (events > 0) {
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val size = events.coerceAtMost(MAX_EVENTS)
                    for (index in 0 until size) {
                        CalendarIndicator(
                            index = index,
                            size = 52.dp,
                            color = appleColors.accent,
                        )
                    }
                }
            }
        }
    }
}

private fun Modifier.circleLayout() = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)

    val currentHeight = placeable.height
    val currentWidth = placeable.width
    val newDiameter = maxOf(currentHeight, currentWidth)

    layout(newDiameter, newDiameter) {
        placeable.placeRelative(
            x = (newDiameter - currentWidth) / 2,
            y = (newDiameter - currentHeight) / 2,
        )
    }
}
