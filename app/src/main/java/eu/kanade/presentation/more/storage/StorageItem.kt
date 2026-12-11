package eu.kanade.presentation.more.storage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.entries.components.ItemCover
import eu.kanade.tachiyomi.util.toSize
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Delete
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource

data class StorageItem(
    val id: Long,
    val title: String,
    val size: Long,
    val thumbnail: String?,
    val entriesCount: Int,
    val color: Color,
)

@Composable
fun StorageItem(
    item: StorageItem,
    isManga: Boolean,
    modifier: Modifier = Modifier,
    onDelete: (Long) -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val pluralCount = if (isManga) MR.plurals.manga_num_chapters else AYMR.plurals.anime_num_episodes
    var showDeleteDialog by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ItemCover.Square(
            modifier = Modifier.height(48.dp),
            data = item.thumbnail,
            contentDescription = item.title,
            shape = AppleShapes.Small,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = item.title,
                style = AppleTypography.body.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .background(item.color, CircleShape)
                        .size(8.dp),
                )
                Text(
                    text = item.size.toSize(),
                    style = AppleTypography.footnote.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Text(
                    text = "•",
                    style = AppleTypography.footnote,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
                Text(
                    text = pluralStringResource(
                        pluralCount,
                        count = item.entriesCount,
                        item.entriesCount,
                    ),
                    style = AppleTypography.footnote.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(
            onClick = {
                haptics.lightImpact()
                showDeleteDialog = true
            },
        ) {
            Icon(
                imageVector = MaterialSymbols.Rounded.Delete,
                contentDescription = stringResource(MR.strings.action_delete),
                tint = appleColors.destructive,
            )
        }
    }

    if (showDeleteDialog) {
        ItemDeleteDialog(
            title = item.title,
            isManga = isManga,
            onDismissRequest = { showDeleteDialog = false },
            onDelete = {
                haptics.confirm()
                onDelete(item.id)
            },
        )
    }
}

@Composable
private fun ItemDeleteDialog(
    title: String,
    isManga: Boolean,
    onDismissRequest: () -> Unit,
    onDelete: () -> Unit,
) {
    val appleColors = LocalAppleColors.current

    AlertDialog(
        onDismissRequest = onDismissRequest,
        shape = AppleShapes.Dialog,
        confirmButton = {
            TextButton(
                onClick = {
                    onDelete()
                    onDismissRequest()
                },
            ) {
                Text(
                    text = stringResource(MR.strings.action_ok),
                    color = appleColors.destructive,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        },
        title = {
            Text(
                text = stringResource(
                    if (isManga) MR.strings.delete_downloads_for_manga else AYMR.strings.delete_downloads_for_anime,
                ),
            )
        },
        text = {
            Text(
                text = stringResource(AYMR.strings.delete_confirmation, title),
            )
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun StorageItemPreview() {
    AppleGroupedCard(shape = AppleShapes.Medium) {
        StorageItem(
            item = StorageItem(
                id = 0L,
                title = "Manga Title",
                size = 123456789L,
                thumbnail = null,
                entriesCount = 123,
                color = Color.Red,
            ),
            isManga = true,
            onDelete = {},
        )
    }
}
