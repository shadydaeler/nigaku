package eu.kanade.presentation.browse.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.ArrowDownward
import mihon.icons.materialsymbols.rounded.ArrowUpward
import mihon.icons.materialsymbols.rounded.Delete
import mihon.icons.materialsymbols.rounded.DragHandle
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun FeedOrderListItem(
    title: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    isDragging: Boolean = false,
    dragHandleModifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val haptics = currentAppleHaptics()
    val dragScale by animateFloatAsState(
        targetValue = if (isDragging && !reduceMotion) 1.02f else 1f,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.25f, damping = 0.85f),
        label = "feedOrderDragScale",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = dragScale
                scaleY = dragScale
            }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = MaterialSymbols.Rounded.DragHandle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = dragHandleModifier
                .padding(8.dp)
                .size(20.dp),
        )
        Text(
            text = title,
            style = AppleTypography.headline,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
        )
        IconButton(
            onClick = {
                haptics.contextClick()
                onMoveUp()
            },
            enabled = canMoveUp,
        ) {
            Icon(
                imageVector = MaterialSymbols.Rounded.ArrowUpward,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
        IconButton(
            onClick = {
                haptics.contextClick()
                onMoveDown()
            },
            enabled = canMoveDown,
        ) {
            Icon(
                imageVector = MaterialSymbols.Rounded.ArrowDownward,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
        IconButton(
            onClick = {
                haptics.lightImpact()
                onDelete()
            },
        ) {
            Icon(
                imageVector = MaterialSymbols.Rounded.Delete,
                contentDescription = stringResource(MR.strings.action_delete),
                tint = appleColors.destructive,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Preview
@Composable
private fun FeedOrderListItemPreview() {
    FeedOrderListItem(
        title = "Feed 1",
        canMoveUp = true,
        canMoveDown = true,
        onMoveUp = {},
        onMoveDown = {},
        onDelete = {},
    )
}
