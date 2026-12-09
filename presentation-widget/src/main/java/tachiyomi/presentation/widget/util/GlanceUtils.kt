package tachiyomi.presentation.widget.util

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.cornerRadius
import tachiyomi.presentation.widget.R

val WidgetOuterRadius = 24.dp
val WidgetInnerPadding = 14.dp
val WidgetInnerRadius = 10.dp

fun GlanceModifier.appWidgetBackgroundRadius(): GlanceModifier {
    return this.cornerRadius(R.dimen.appwidget_background_radius)
}
fun GlanceModifier.appWidgetInnerRadius(): GlanceModifier {
    return this.cornerRadius(R.dimen.appwidget_inner_radius)
}

/**
 * Calculates row-column count.
 *
 * Row
 * Numerator: Container height - container vertical padding
 * Denominator: Cover height + cover vertical padding
 *
 * Column
 * Numerator: Container width - container horizontal padding
 * Denominator: Cover width + cover horizontal padding
 *
 * @return pair of row and column count
 */
fun DpSize.calculateRowAndColumnCount(
    topPadding: Dp,
    bottomPadding: Dp,
    horizontalPadding: Dp = WidgetInnerPadding,
): Pair<Int, Int> {
    // Hack: Size provided by Glance manager is not reliable so take at least 1 row and 1 column
    // Set max to 10 children each direction because of Glance limitation
    val height = (this.height - topPadding - bottomPadding).coerceAtLeast(0.dp)
    val availableWidth = (this.width - horizontalPadding * 2).coerceAtLeast(0.dp)
    val rowCount = (height.value / 93).toInt().coerceIn(1, 10)
    val columnCount = (availableWidth.value / 64).toInt().coerceIn(1, 10)
    return Pair(rowCount, columnCount)
}
