package eu.kanade.presentation.browse.anime

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.browse.BrowseGroupedRowContainer
import eu.kanade.presentation.browse.components.FeedOrderListItem
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.AppBarTitle
import eu.kanade.tachiyomi.ui.browse.anime.source.feed.SourceFeedState
import kotlinx.collections.immutable.persistentListOf
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.SortByAlpha
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import tachiyomi.domain.source.anime.model.FeedSavedSearch
import tachiyomi.i18n.MR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.topSmallPaddingValues
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.plus

@Composable
fun SourceFeedOrderScreen(
    state: SourceFeedState,
    onClickDelete: (FeedSavedSearch) -> Unit,
    onClickMoveUp: (FeedSavedSearch) -> Unit,
    onClickMoveDown: (FeedSavedSearch) -> Unit,
    onClickSortAlphabetically: () -> Unit,
    navigateUp: (() -> Unit)? = null,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = { scrollBehavior ->
            AppBar(
                titleContent = {
                    AppBarTitle(stringResource(TLMR.strings.action_sort_feed))
                },
                navigateUp = navigateUp,
                actions = {
                    AppBarActions(
                        persistentListOf(
                            AppBar.Action(
                                title = stringResource(MR.strings.action_sort),
                                icon = MaterialSymbols.Rounded.SortByAlpha,
                                onClick = onClickSortAlphabetically,
                            ),
                        ),
                    )
                },
                isActionMode = false,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
        val savedFeeds = state.items.filterIsInstance<SourceFeedUI.SourceSavedSearch>()
        when {
            state.isLoading -> LoadingScreen(Modifier.padding(paddingValues))

            savedFeeds.isEmpty() -> EmptyScreen(
                stringRes = MR.strings.empty_screen,
                modifier = Modifier.padding(paddingValues),
            )

            else -> {
                val lazyListState = rememberLazyListState()
                var orderedFeeds by remember(savedFeeds) { mutableStateOf(savedFeeds) }
                LaunchedEffect(savedFeeds) {
                    orderedFeeds = savedFeeds
                }

                val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
                    val current = orderedFeeds.toMutableList()
                    val moved = current.removeAt(from.index)
                    current.add(to.index, moved)
                    orderedFeeds = current
                    haptics.contextClick()
                    if (to.index > from.index) {
                        onClickMoveDown(moved.feed)
                    } else if (to.index < from.index) {
                        onClickMoveUp(moved.feed)
                    }
                }

                LazyColumn(
                    state = lazyListState,
                    contentPadding = paddingValues + topSmallPaddingValues + PaddingValues(bottom = 16.dp),
                ) {
                    itemsIndexed(
                        items = orderedFeeds,
                        key = { _, feed -> "feed-${feed.feed.id}" },
                    ) { index, feed ->
                        ReorderableItem(reorderableState, key = "feed-${feed.feed.id}") { isDragging ->
                            BrowseGroupedRowContainer(
                                isFirst = index == 0,
                                isLast = index == orderedFeeds.lastIndex,
                                dividerStartIndent = 52.dp,
                            ) {
                                FeedOrderListItem(
                                    title = feed.title,
                                    canMoveUp = index != 0,
                                    canMoveDown = index != orderedFeeds.lastIndex,
                                    onMoveUp = { onClickMoveUp(feed.feed) },
                                    onMoveDown = { onClickMoveDown(feed.feed) },
                                    onDelete = { onClickDelete(feed.feed) },
                                    isDragging = isDragging,
                                    dragHandleModifier = Modifier.draggableHandle(
                                        onDragStarted = { haptics.contextClick() },
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
