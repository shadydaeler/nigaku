package eu.kanade.presentation.more.storage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.util.toSize
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.i18n.stringResource

private data class StorageSegment(
    val label: String,
    val size: Long,
    val color: Color,
)

private const val MAX_LEGEND_SEGMENTS = 5
private val OtherBucketColor = Color(0xFF8E8E93)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CumulativeStorage(
    items: List<StorageItem>,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") borderWidth: Float = 15f,
) {
    val appleColors = LocalAppleColors.current
    val otherLabel = stringResource(MR.strings.other_source)

    val totalSize = remember(items) {
        items.sumOf { it.size.coerceAtLeast(0L) }
    }
    val totalSizeString = remember(totalSize) {
        totalSize.toSize()
    }
    val segments = remember(items, otherLabel) {
        val nonZero = items
            .filter { it.size > 0L }
            .sortedByDescending { it.size }
        if (nonZero.size <= MAX_LEGEND_SEGMENTS) {
            nonZero.map { StorageSegment(label = it.title, size = it.size, color = it.color) }
        } else {
            val top = nonZero.take(MAX_LEGEND_SEGMENTS).map {
                StorageSegment(label = it.title, size = it.size, color = it.color)
            }
            val otherSize = nonZero.drop(MAX_LEGEND_SEGMENTS).sumOf { it.size }
            if (otherSize > 0L) {
                top + StorageSegment(label = otherLabel, size = otherSize, color = OtherBucketColor)
            } else {
                top
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = stringResource(AYMR.strings.label_storage),
                style = AppleTypography.headline,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = totalSizeString,
                style = AppleTypography.title2.tabular(),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        if (totalSize <= 0L || segments.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(AppleShapes.Capsule)
                    .background(appleColors.tertiaryGroupedBackground),
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(AppleShapes.Capsule),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                segments.forEachIndexed { index, segment ->
                    val fraction = (segment.size.toFloat() / totalSize.toFloat()).coerceAtLeast(0.015f)
                    val segmentShape = when {
                        segments.size == 1 -> AppleShapes.Capsule

                        index == 0 -> RoundedCornerShape(
                            topStart = 7.dp,
                            bottomStart = 7.dp,
                            topEnd = 2.dp,
                            bottomEnd = 2.dp,
                        )

                        index == segments.lastIndex -> RoundedCornerShape(
                            topStart = 2.dp,
                            bottomStart = 2.dp,
                            topEnd = 7.dp,
                            bottomEnd = 7.dp,
                        )

                        else -> RoundedCornerShape(2.dp)
                    }
                    Box(
                        modifier = Modifier
                            .weight(fraction)
                            .fillMaxHeight()
                            .clip(segmentShape)
                            .background(segment.color, segmentShape),
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                segments.forEach { segment ->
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
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 140.dp),
                        )
                        Text(
                            text = segment.size.toSize(),
                            style = AppleTypography.caption1.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
