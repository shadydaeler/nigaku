package eu.kanade.presentation.browse.anime

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.domain.source.interactor.SetMigrateSorting
import eu.kanade.presentation.browse.BrowseGroupedRowContainer
import eu.kanade.presentation.browse.anime.components.AnimeSourceIcon
import eu.kanade.presentation.browse.anime.components.BaseAnimeSourceItem
import eu.kanade.presentation.browse.rememberBrowseTabBottomPadding
import eu.kanade.tachiyomi.ui.browse.anime.migration.sources.MigrateAnimeSourceViewModel
import eu.kanade.tachiyomi.util.system.copyToClipboard
import kotlinx.collections.immutable.ImmutableList
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.ArrowDownward
import mihon.icons.materialsymbols.rounded.ArrowUpward
import mihon.icons.materialsymbols.rounded.Numbers
import mihon.icons.materialsymbols.rounded.SortByAlpha
import tachiyomi.domain.source.anime.model.AnimeSource
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.Pill
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.Scroller.STICKY_HEADER_KEY_PREFIX
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.plus
import tachiyomi.presentation.core.util.secondaryItemAlpha

@Composable
fun MigrateAnimeSourceScreen(
    state: MigrateAnimeSourceViewModel.State,
    contentPadding: PaddingValues,
    onClickItem: (AnimeSource) -> Unit,
    onToggleSortingDirection: () -> Unit,
    onToggleSortingMode: () -> Unit,
) {
    val context = LocalContext.current
    val appleColors = LocalAppleColors.current
    val bottomBarPadding = rememberBrowseTabBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(appleColors.groupedBackground),
    ) {
        when {
            state.isLoading -> LoadingScreen(Modifier.padding(contentPadding))

            state.isEmpty -> EmptyScreen(
                stringRes = MR.strings.information_empty_library,
                modifier = Modifier.padding(contentPadding),
            )

            else ->
                MigrateAnimeSourceList(
                    list = state.items,
                    contentPadding = contentPadding + PaddingValues(bottom = bottomBarPadding),
                    onClickItem = onClickItem,
                    onLongClickItem = { source ->
                        val sourceId = source.id.toString()
                        context.copyToClipboard(sourceId, sourceId)
                    },
                    sortingMode = state.sortingMode,
                    onToggleSortingMode = onToggleSortingMode,
                    sortingDirection = state.sortingDirection,
                    onToggleSortingDirection = onToggleSortingDirection,
                )
        }
    }
}

@Composable
private fun MigrateAnimeSourceList(
    list: ImmutableList<Pair<AnimeSource, Long>>,
    contentPadding: PaddingValues,
    onClickItem: (AnimeSource) -> Unit,
    onLongClickItem: (AnimeSource) -> Unit,
    sortingMode: SetMigrateSorting.Mode,
    onToggleSortingMode: () -> Unit,
    sortingDirection: SetMigrateSorting.Direction,
    onToggleSortingDirection: () -> Unit,
) {
    val haptics = currentAppleHaptics()

    ScrollbarLazyColumn(
        contentPadding = contentPadding + PaddingValues(top = 6.dp),
    ) {
        stickyHeader(key = STICKY_HEADER_KEY_PREFIX) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .appleGlass(
                        tier = AppleGlassTier.Bar,
                        shape = RectangleShape,
                        borderEnabled = false,
                    ),
            ) {
                Row(
                    modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(MR.strings.migration_selection_prompt),
                        modifier = Modifier.weight(1f),
                        style = AppleTypography.title3,
                    )

                    IconButton(
                        onClick = {
                            haptics.lightImpact()
                            onToggleSortingMode()
                        },
                    ) {
                        when (sortingMode) {
                            SetMigrateSorting.Mode.ALPHABETICAL -> Icon(
                                MaterialSymbols.Rounded.SortByAlpha,
                                contentDescription = stringResource(MR.strings.action_sort_alpha),
                            )

                            SetMigrateSorting.Mode.TOTAL -> Icon(
                                MaterialSymbols.Rounded.Numbers,
                                contentDescription = stringResource(MR.strings.action_sort_count),
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            haptics.lightImpact()
                            onToggleSortingDirection()
                        },
                    ) {
                        when (sortingDirection) {
                            SetMigrateSorting.Direction.ASCENDING -> Icon(
                                MaterialSymbols.Rounded.ArrowUpward,
                                contentDescription = stringResource(MR.strings.action_asc),
                            )

                            SetMigrateSorting.Direction.DESCENDING -> Icon(
                                MaterialSymbols.Rounded.ArrowDownward,
                                contentDescription = stringResource(MR.strings.action_desc),
                            )
                        }
                    }
                }
                AppleInsetDivider(startIndent = 0.dp)
            }
        }

        itemsIndexed(
            items = list,
            key = { _, (source, _) -> "migrate-${source.id}" },
        ) { index, (source, count) ->
            BrowseGroupedRowContainer(
                modifier = Modifier
                    .animateItem()
                    .padding(top = if (index == 0) 10.dp else 0.dp),
                isFirst = index == 0,
                isLast = index == list.lastIndex,
                dividerStartIndent = 64.dp,
            ) {
                MigrateAnimeSourceItem(
                    source = source,
                    count = count,
                    onClickItem = { onClickItem(source) },
                    onLongClickItem = { onLongClickItem(source) },
                )
            }
        }
    }
}

@Composable
private fun MigrateAnimeSourceItem(
    source: AnimeSource,
    count: Long,
    onClickItem: () -> Unit,
    onLongClickItem: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current

    BaseAnimeSourceItem(
        modifier = modifier,
        source = source,
        showLanguageInContent = source.lang != "",
        onClickItem = onClickItem,
        onLongClickItem = onLongClickItem,
        icon = { AnimeSourceIcon(source = source, modifier = Modifier.size(40.dp)) },
        action = {
            Pill(
                text = "$count",
                color = appleColors.separator.copy(alpha = 0.16f),
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                style = AppleTypography.caption1.tabular(),
            )
        },
        content = { _, sourceLangString ->
            Column(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .weight(1f),
            ) {
                Text(
                    text = source.name.ifBlank { source.id.toString() },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = AppleTypography.callout,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (sourceLangString != null) {
                        Text(
                            modifier = Modifier.secondaryItemAlpha(),
                            text = sourceLangString,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = AppleTypography.footnote,
                        )
                    }
                    if (source.isStub) {
                        Text(
                            modifier = Modifier.secondaryItemAlpha(),
                            text = stringResource(MR.strings.not_installed),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = AppleTypography.footnote,
                            color = appleColors.destructive,
                        )
                    }
                }
            }
        },
    )
}
