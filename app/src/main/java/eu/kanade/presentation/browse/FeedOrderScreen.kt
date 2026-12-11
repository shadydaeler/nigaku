package eu.kanade.presentation.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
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
import eu.kanade.presentation.browse.components.FeedOrderListItem
import eu.kanade.tachiyomi.ui.browse.feed.FeedScreenState
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import tachiyomi.domain.source.anime.model.FeedSavedSearch
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.topSmallPaddingValues
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.plus

@Composable
fun FeedOrderScreen(
    state: FeedScreenState,
    onClickDelete: (FeedSavedSearch) -> Unit,
    onClickMoveUp: (FeedSavedSearch) -> Unit,
    onClickMoveDown: (FeedSavedSearch) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val extraBottomPadding = rememberBrowseTabBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(appleColors.groupedBackground),
    ) {
        when {
            state.isLoading -> LoadingScreen(Modifier.padding(contentPadding))

            state.isEmpty -> EmptyScreen(
                stringRes = MR.strings.empty_screen,
                modifier = Modifier.padding(contentPadding),
            )

            else -> {
                val lazyListState = rememberLazyListState()
                val feeds = state.items.orEmpty()
                var orderedFeeds by remember(feeds) { mutableStateOf(feeds) }
                LaunchedEffect(feeds) {
                    orderedFeeds = feeds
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
                    contentPadding = contentPadding +
                        topSmallPaddingValues +
                        PaddingValues(bottom = extraBottomPadding),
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
