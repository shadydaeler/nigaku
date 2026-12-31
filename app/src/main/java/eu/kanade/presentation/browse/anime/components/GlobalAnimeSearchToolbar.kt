package eu.kanade.presentation.browse.anime.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.browse.BrowseFilterPill
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.SearchToolbar
import eu.kanade.tachiyomi.ui.browse.anime.source.globalsearch.AnimeSourceFilter
import kotlinx.collections.immutable.persistentListOf
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.regular.ArrowClockwise
import mihon.icons.phosphor.regular.Checks
import mihon.icons.phosphor.regular.Funnel
import mihon.icons.phosphor.regular.PushPin
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun GlobalAnimeSearchToolbar(
    searchQuery: String?,
    progress: Int,
    total: Int,
    navigateUp: () -> Unit,
    onChangeSearchQuery: (String?) -> Unit,
    onSearch: (String) -> Unit,
    sourceFilter: AnimeSourceFilter,
    onChangeSearchFilter: (AnimeSourceFilter) -> Unit,
    onlyShowHasResults: Boolean,
    onToggleResults: () -> Unit,
    onRefresh: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    val appleColors = LocalAppleColors.current

    Column {
        Box {
            SearchToolbar(
                searchQuery = searchQuery,
                onChangeSearchQuery = onChangeSearchQuery,
                onSearch = onSearch,
                onClickCloseSearch = navigateUp,
                navigateUp = navigateUp,
                actions = {
                    if (total > 0) {
                        AppBarActions(
                            persistentListOf(
                                AppBar.Action(
                                    title = stringResource(MR.strings.action_webview_refresh),
                                    icon = Phosphor.Regular.ArrowClockwise,
                                    onClick = onRefresh,
                                ),
                            ),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
            if (progress in 1..<total) {
                LinearProgressIndicator(
                    progress = { progress / total.toFloat() },
                    color = appleColors.accent,
                    trackColor = appleColors.separator.copy(alpha = 0.25f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(2.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .appleGlass(
                    tier = AppleGlassTier.Bar,
                    shape = RectangleShape,
                    borderEnabled = false,
                )
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // TODO: make this UX better; it only applies when triggering a new search
            BrowseFilterPill(
                label = stringResource(MR.strings.pinned_sources),
                selected = sourceFilter == AnimeSourceFilter.PinnedOnly,
                onClick = { onChangeSearchFilter(AnimeSourceFilter.PinnedOnly) },
                icon = Phosphor.Regular.PushPin,
            )
            BrowseFilterPill(
                label = stringResource(MR.strings.all),
                selected = sourceFilter == AnimeSourceFilter.All,
                onClick = { onChangeSearchFilter(AnimeSourceFilter.All) },
                icon = Phosphor.Regular.Checks,
            )

            VerticalDivider(
                modifier = Modifier.height(22.dp),
                color = appleColors.separator,
            )

            BrowseFilterPill(
                label = stringResource(MR.strings.has_results),
                selected = onlyShowHasResults,
                onClick = { onToggleResults() },
                icon = Phosphor.Regular.Funnel,
            )
        }

        AppleInsetDivider(startIndent = 0.dp)
    }
}
