package eu.kanade.presentation.more.stats.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleIconBadge
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors

@Composable
fun RowScope.StatsOverviewItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeColor: Color = LocalAppleColors.current.accent,
) {
    BaseStatsItem(
        title = title,
        titleStyle = AppleTypography.title1.tabular(),
        subtitle = subtitle,
        subtitleStyle = AppleTypography.footnote,
        icon = icon,
        badgeColor = badgeColor,
    )
}

@Composable
fun RowScope.StatsItem(
    title: String,
    subtitle: String,
    accentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    BaseStatsItem(
        title = title,
        titleStyle = AppleTypography.title2.tabular(),
        subtitle = subtitle,
        subtitleStyle = AppleTypography.caption1,
        titleColor = accentColor,
    )
}

@Composable
private fun RowScope.BaseStatsItem(
    title: String,
    titleStyle: TextStyle,
    subtitle: String,
    subtitleStyle: TextStyle,
    icon: ImageVector? = null,
    badgeColor: Color = LocalAppleColors.current.accent,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (icon != null) {
            AppleIconBadge(
                icon = icon,
                containerColor = badgeColor,
                size = 28.dp,
            )
        }
        Text(
            text = title,
            style = titleStyle.copy(fontWeight = FontWeight.Bold),
            color = titleColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            style = subtitleStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun StatsSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = title.uppercase(),
            style = AppleTypography.caption1.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        AppleGroupedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = AppleShapes.Medium,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                content()
            }
        }
    }
}

internal data class StatsBarSegment(
    val label: String,
    val count: Int,
    val color: Color,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StatsBreakdownBar(
    total: Int,
    segments: List<StatsBarSegment>,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val safeTotal = total.coerceAtLeast(0)
    val activeSegments = segments.filter { it.count > 0 }
    val usedSum = activeSegments.sumOf { it.count }
    val effectiveTotal = maxOf(safeTotal, usedSum)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(AppleShapes.Capsule)
                .background(appleColors.tertiaryGroupedBackground),
        ) {
            if (effectiveTotal > 0 && activeSegments.isNotEmpty()) {
                val remaining = (effectiveTotal - usedSum).coerceAtLeast(0)
                Row(
                    modifier = Modifier.fillMaxSizeCompat(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    activeSegments.forEachIndexed { index, segment ->
                        val weight = (segment.count.toFloat() / effectiveTotal.toFloat()).coerceAtLeast(0.02f)
                        val shape = if (index == 0 && remaining == 0 && activeSegments.size == 1) {
                            AppleShapes.Capsule
                        } else {
                            RoundedCornerShape(2.dp)
                        }
                        Box(
                            modifier = Modifier
                                .weight(weight)
                                .fillMaxHeight()
                                .clip(shape)
                                .background(segment.color, shape),
                        )
                    }
                    if (remaining > 0) {
                        Spacer(modifier = Modifier.weight(remaining.toFloat() / effectiveTotal.toFloat()))
                    }
                }
            }
        }

        if (activeSegments.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                activeSegments.forEach { segment ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(segment.color, CircleShape),
                        )
                        Text(
                            text = segment.label,
                            style = AppleTypography.caption1,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = segment.count.toString(),
                            style = AppleTypography.caption1.tabular(),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

private fun Modifier.fillMaxSizeCompat(): Modifier = fillMaxWidth().fillMaxHeight()
