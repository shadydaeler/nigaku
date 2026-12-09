package eu.kanade.presentation.more.settings.screen.player.editor.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.presentation.components.FloatingActionAddButton
import eu.kanade.presentation.more.settings.screen.player.editor.EditorListItem
import eu.kanade.presentation.more.settings.screen.player.editor.EditorListType
import eu.kanade.presentation.more.settings.screen.player.editor.EditorScreenState
import kotlinx.collections.immutable.toPersistentList
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Code
import mihon.icons.materialsymbols.rounded.Settings
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleIconBadge
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.plus

@Composable
fun EditorScreen(
    state: EditorScreenState,
    selectedType: EditorListType,
    onSelectType: (EditorListType) -> Unit,
    onClickItem: (EditorListItem) -> Unit,
    onRenameItem: (EditorListItem) -> Unit,
    onDeleteItem: (EditorListItem) -> Unit,
    onClickAdd: () -> Unit,
    navigateUp: () -> Unit,
) {
    val lazyListState = rememberLazyListState()
    val appleColors = LocalAppleColors.current

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = { scrollBehavior ->
            AppBar(
                navigateUp = navigateUp,
                titleContent = {
                    EditorTypeDropDown(
                        type = selectedType,
                        values = EditorListType.entries.toPersistentList(),
                        onSelect = onSelectType,
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            FloatingActionAddButton(
                lazyListState = lazyListState,
                onClick = onClickAdd,
            )
        },
    ) { paddingValues ->
        when (state) {
            EditorScreenState.Loading -> {
                LoadingScreen(modifier = Modifier.padding(paddingValues))
            }

            is EditorScreenState.Success -> {
                if (state.isEmpty) {
                    EmptyScreen(
                        stringRes = AYMR.strings.pref_player_no_items,
                        modifier = Modifier.padding(paddingValues),
                    )
                    return@Scaffold
                }

                EditorListContent(
                    items = state.editorListItems,
                    lazyListState = lazyListState,
                    paddingValues = paddingValues,
                    onClickItem = onClickItem,
                    onRenameItem = onRenameItem,
                    onDeleteItem = onDeleteItem,
                )
            }
        }
    }
}

@Composable
private fun EditorListContent(
    items: List<EditorListItem>,
    lazyListState: LazyListState,
    paddingValues: PaddingValues,
    onClickItem: (EditorListItem) -> Unit,
    onRenameItem: (EditorListItem) -> Unit,
    onDeleteItem: (EditorListItem) -> Unit,
) {
    var expandedIndex by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = lazyListState,
        contentPadding = paddingValues + PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        item(key = "editor_files_card") {
            AppleGroupedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = AppleShapes.Medium,
            ) {
                items.forEachIndexed { index, item ->
                    if (index > 0) {
                        AppleInsetDivider(startIndent = 56.dp)
                    }
                    FileListItem(
                        item = item,
                        expanded = index == expandedIndex,
                        onClick = { onClickItem(item) },
                        onExpand = { expanded ->
                            expandedIndex = index.takeIf { expanded }
                        },
                        onRename = { onRenameItem(item) },
                        onDelete = { onDeleteItem(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FileListItem(
    item: EditorListItem,
    expanded: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onExpand: (Boolean) -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val (icon, badgeColor) = when (item.name.substringAfterLast(".")) {
        "lua" -> MaterialSymbols.Rounded.Code to Color(0xFF5856D6)
        "conf" -> MaterialSymbols.Rounded.Settings to Color(0xFF30B0C7)
        else -> Icons.Outlined.Description to Color(0xFF8E8E93)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp)
            .applePressable(
                pressedScale = 0.985f,
                interactionSource = interactionSource,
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
            .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppleIconBadge(
            icon = icon,
            containerColor = badgeColor,
            size = 28.dp,
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = item.name,
                style = AppleTypography.body,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val metadata = listOfNotNull(item.size, item.lastModified).joinToString(" • ")
            if (metadata.isNotEmpty()) {
                Text(
                    text = metadata,
                    style = AppleTypography.footnote.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Box {
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpand(false) },
            ) {
                DropdownMenuItem(
                    text = { Text(text = stringResource(AYMR.strings.editor_action_rename)) },
                    onClick = {
                        haptics.contextClick()
                        onRename()
                        onExpand(false)
                    },
                )

                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(AYMR.strings.editor_action_delete),
                            color = appleColors.destructive,
                        )
                    },
                    onClick = {
                        haptics.contextClick()
                        onDelete()
                        onExpand(false)
                    },
                )
            }

            IconButton(
                onClick = {
                    haptics.contextClick()
                    onExpand(true)
                },
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreHoriz,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
