package eu.kanade.presentation.browse.manga

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.browse.BrowseGroupedRowContainer
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.entries.components.ItemCover
import eu.kanade.presentation.entries.manga.components.BaseMangaListItem
import eu.kanade.tachiyomi.ui.browse.manga.migration.manga.MigrateMangaViewModel
import kotlinx.collections.immutable.persistentListOf
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ArrowForward
import mihon.icons.materialsymbols.rounded.Deselect
import mihon.icons.materialsymbols.rounded.SelectAll
import tachiyomi.domain.entries.manga.model.Manga
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.FastScrollLazyColumn
import tachiyomi.presentation.core.components.material.ExtendedFloatingActionButton
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.util.plus

@Composable
fun MigrateMangaScreen(
    navigateUp: () -> Unit,
    title: String?,
    state: MigrateMangaViewModel.State,
    onClickItem: (Manga) -> Unit,
    onClickCover: (Manga) -> Unit,
    onLongClickItem: (Manga) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onClickMigrate: () -> Unit,
) {
    val isSelectionMode = state.selectedMangaIds.isNotEmpty()
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = { scrollBehavior ->
            AppBar(
                title = if (isSelectionMode) "${state.selectedMangaIds.size}" else title,
                navigateUp = navigateUp,
                actions = {
                    if (isSelectionMode) {
                        AppBarActions(
                            persistentListOf(
                                AppBar.Action(
                                    title = stringResource(MR.strings.action_select_all),
                                    icon = MaterialSymbols.Rounded.SelectAll,
                                    onClick = {
                                        haptics.lightImpact()
                                        onSelectAll()
                                    },
                                ),
                                AppBar.Action(
                                    title = stringResource(MR.strings.migrationConfigScreen_selectNoneLabel),
                                    icon = MaterialSymbols.Rounded.Deselect,
                                    onClick = {
                                        haptics.lightImpact()
                                        onClearSelection()
                                    },
                                ),
                            ),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            if (isSelectionMode) {
                ExtendedFloatingActionButton(
                    text = { Text(text = stringResource(MR.strings.migrationConfigScreen_continueButtonText)) },
                    icon = {
                        Icon(
                            imageVector = MaterialSymbols.AutoMirroredRounded.ArrowForward,
                            contentDescription = null,
                        )
                    },
                    onClick = {
                        haptics.lightImpact()
                        onClickMigrate()
                    },
                )
            }
        },
    ) { contentPadding ->
        if (state.isEmpty) {
            EmptyScreen(
                stringRes = MR.strings.empty_screen,
                modifier = Modifier.padding(contentPadding),
            )
            return@Scaffold
        }

        MigrateMangaContent(
            contentPadding = contentPadding,
            state = state,
            onClickItem = onClickItem,
            onClickCover = onClickCover,
            onLongClickItem = onLongClickItem,
        )
    }
}

@Composable
private fun MigrateMangaContent(
    contentPadding: PaddingValues,
    state: MigrateMangaViewModel.State,
    onClickItem: (Manga) -> Unit,
    onClickCover: (Manga) -> Unit,
    onLongClickItem: (Manga) -> Unit,
) {
    val selectionMode = state.selectedMangaIds.isNotEmpty()
    FastScrollLazyColumn(
        contentPadding = contentPadding + PaddingValues(
            top = 8.dp,
            bottom = if (selectionMode) 88.dp else 16.dp,
        ),
    ) {
        itemsIndexed(
            items = state.titles,
            key = { _, manga -> manga.id },
        ) { index, manga ->
            BrowseGroupedRowContainer(
                modifier = Modifier.animateItem(),
                isFirst = index == 0,
                isLast = index == state.titles.lastIndex,
                dividerStartIndent = 16.dp,
            ) {
                MigrateMangaItem(
                    manga = manga,
                    onClickItem = onClickItem,
                    onClickCover = onClickCover,
                    onLongClickItem = onLongClickItem,
                    isSelected = manga.id in state.selectedMangaIds,
                    selectionMode = selectionMode,
                )
            }
        }
    }
}

@Composable
private fun MigrateMangaItem(
    manga: Manga,
    onClickItem: (Manga) -> Unit,
    onClickCover: (Manga) -> Unit,
    onLongClickItem: (Manga) -> Unit,
    isSelected: Boolean,
    selectionMode: Boolean,
    modifier: Modifier = Modifier,
) {
    BaseMangaListItem(
        modifier = modifier,
        manga = manga,
        onClickItem = { onClickItem(manga) },
        onClickCover = { onClickCover(manga) },
        onLongClickItem = { onLongClickItem(manga) },
        cover = {
            if (selectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = null,
                )
                Spacer(modifier = Modifier.width(MaterialTheme.padding.medium))
            }
            ItemCover.Book(
                modifier = Modifier.fillMaxHeight(),
                data = manga,
                onClick = { onClickCover(manga) },
            )
        },
    )
}
