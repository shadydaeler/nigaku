package eu.kanade.tachiyomi.ui.history

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.result.ResultEffect
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.domain.ui.model.NavStyle
import eu.kanade.domain.ui.model.currentNavigationStyle
import eu.kanade.presentation.components.TabbedScreen
import eu.kanade.tachiyomi.ui.browse.feed.FeedScreenModel
import eu.kanade.tachiyomi.ui.history.anime.AnimeHistoryViewModel
import eu.kanade.tachiyomi.ui.history.anime.animeHistoryTab
import eu.kanade.tachiyomi.ui.history.anime.resumeLastEpisodeSeenEvent
import eu.kanade.tachiyomi.ui.history.manga.MangaHistoryViewModel
import eu.kanade.tachiyomi.ui.history.manga.mangaHistoryTab
import eu.kanade.tachiyomi.ui.history.manga.resumeLastChapterReadEvent
import eu.kanade.tachiyomi.ui.home.TopLevelRoute
import eu.kanade.tachiyomi.ui.main.MainActivity
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import tachiyomi.i18n.MR

@Composable
fun HistoriesTab() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fromMore = currentNavigationStyle() == NavStyle.MOVE_HISTORY_TO_MORE
    // Hoisted for history tab's search bar
    val mangaHistoryViewModel = metroViewModel<MangaHistoryViewModel>()
    val mangaHistoryState by mangaHistoryViewModel.state.collectAsStateWithLifecycle()
    val mangaSearchQuery = mangaHistoryState.searchQuery
    // KMK -->
    val feedScreenModel = metroViewModel<FeedScreenModel>()
    // KMK <--
    val animeHistoryViewModel = metroViewModel<AnimeHistoryViewModel>()
    val animeHistoryState by animeHistoryViewModel.state.collectAsStateWithLifecycle()
    val animeSearchQuery = animeHistoryState.searchQuery

    val pagerState = rememberPagerState { 2 }
    val activeSearchQuery = if (pagerState.currentPage == TAB_ANIME) animeSearchQuery else mangaSearchQuery

    BackHandler(enabled = activeSearchQuery != null) {
        if (pagerState.currentPage == TAB_ANIME) {
            animeHistoryViewModel.search(null)
        } else {
            mangaHistoryViewModel.updateSearchQuery(null)
        }
    }

    TabbedScreen(
        useTopLevelToolbar = true,
        titleRes = MR.strings.label_recent_manga,
        tabs = persistentListOf(
            animeHistoryTab(context, fromMore),
            mangaHistoryTab(context, fromMore),
        ),
        state = pagerState,
        mangaSearchQuery = mangaSearchQuery,
        onChangeMangaSearchQuery = mangaHistoryViewModel::updateSearchQuery,
        animeSearchQuery = animeSearchQuery,
        onChangeAnimeSearchQuery = animeHistoryViewModel::search,
        animeExtensionsTabIndex = TAB_ANIME,
        mangaExtensionsTabIndex = TAB_MANGA,
        // KMK -->
        feedScreenModel = feedScreenModel,
        // KMK <--
    )

    ResultEffect<Unit>(resultKey = TopLevelRoute.History.reselectEventKey) {
        scope.launch {
            if (pagerState.currentPage == TAB_ANIME) {
                resumeLastEpisodeSeenEvent.send(Unit)
            } else {
                resumeLastChapterReadEvent.send(Unit)
            }
        }
    }

    LaunchedEffect(Unit) {
        (context as? MainActivity)?.ready = true
    }
}

private const val TAB_ANIME = 0
private const val TAB_MANGA = 1
