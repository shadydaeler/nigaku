package eu.kanade.presentation.category.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Delete
import mihon.icons.materialsymbols.rounded.DragHandle
import mihon.icons.materialsymbols.rounded.Edit
import mihon.icons.materialsymbols.rounded.Visibility
import mihon.icons.materialsymbols.rounded.VisibilityOff
import sh.calvin.reorderable.ReorderableCollectionItemScope
import tachiyomi.domain.category.model.Category
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun ReorderableCollectionItemScope.CategoryListItem(
    category: Category,
    onRename: () -> Unit,
    onHide: () -> Unit,
    onToggleSecret: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    isDragging: Boolean = false,
) {
    val appleColors = LocalAppleColors.current
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val haptics = currentAppleHaptics()

    val dragScale by animateFloatAsState(
        targetValue = if (isDragging && !reduceMotion) 1.02f else 1f,
        animationSpec = appleSpring(response = 0.25f, damping = 1.0f),
        label = "categoryDragScale",
    )
    val shadowDp by animateDpAsState(
        targetValue = if (isDragging) 8.dp else 0.dp,
        label = "categoryDragShadow",
    )

    AppleGroupedCard(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = dragScale
                scaleY = dragScale
            }
            .then(
                if (shadowDp > 0.dp) {
                    Modifier.shadow(shadowDp, AppleShapes.Medium, clip = false)
                } else {
                    Modifier
                },
            ),
        shape = AppleShapes.Medium,
        containerColor = if (isDragging) {
            appleColors.tertiaryGroupedBackground
        } else {
            appleColors.secondaryGroupedBackground
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    haptics.lightImpact()
                    onRename()
                }
                .padding(vertical = 8.dp)
                .padding(start = 6.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = MaterialSymbols.Rounded.DragHandle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(12.dp)
                    .draggableHandle(
                        onDragStarted = { haptics.gestureThreshold() },
                        onDragStopped = { haptics.lightImpact() },
                    ),
            )
            Text(
                text = category.name,
                style = AppleTypography.body.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = {
                    haptics.lightImpact()
                    onRename()
                },
            ) {
                Icon(
                    imageVector = MaterialSymbols.Rounded.Edit,
                    contentDescription = stringResource(MR.strings.action_rename_category),
                )
            }
            IconButton(
                onClick = {
                    haptics.lightImpact()
                    onHide()
                },
                content = {
                    Icon(
                        imageVector = if (category.hidden) {
                            MaterialSymbols.Rounded.Visibility
                        } else {
                            MaterialSymbols.Rounded.VisibilityOff
                        },
                        contentDescription = stringResource(AYMR.strings.action_hide),
                    )
                },
            )
            IconButton(
                onClick = {
                    haptics.lightImpact()
                    onToggleSecret()
                },
            ) {
                Icon(
                    imageVector = if (category.secret) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                    contentDescription = stringResource(
                        if (category.secret) {
                            TLMR.strings.action_make_category_not_secret
                        } else {
                            TLMR.strings.action_make_category_secret
                        },
                    ),
                    tint = if (category.secret) appleColors.accent else MaterialTheme.colorScheme.onSurface,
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
                )
            }
        }
    }
}
