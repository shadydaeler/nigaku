package eu.kanade.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.icerock.moko.resources.StringResource
import eu.kanade.tachiyomi.ui.browse.feed.FeedScreenModel
import eu.kanade.tachiyomi.ui.home.LocalFloatingBottomBarHeight
import kotlinx.coroutines.launch
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleScrollablePillTabs
import tachiyomi.presentation.core.apple.AppleSegmentedControl
import tachiyomi.presentation.core.apple.LocalAppleHazeState
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.rememberAppleHazeState
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun TabbedScreen(
    titleRes: StringResource?,
    tabs: List<TabContent>,
    modifier: Modifier = Modifier,
    state: PagerState = rememberPagerState { tabs.size },
    mangaSearchQuery: String? = null,
    onChangeMangaSearchQuery: (String?) -> Unit = {},
    animeSearchQuery: String? = null,
    scrollable: Boolean = false,
    useTopLevelToolbar: Boolean = false,
    onChangeAnimeSearchQuery: (String?) -> Unit = {},
    animeExtensionsTabIndex: Int = -1,
    mangaExtensionsTabIndex: Int = -1,
    // KMK -->
    feedScreenModel: FeedScreenModel,
    // KMK <--

) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val hazeState = LocalAppleHazeState.current ?: rememberAppleHazeState()
    val floatingBottomBarHeight = LocalFloatingBottomBarHeight.current

    // KMK -->
    @Suppress("UNUSED_VARIABLE")
    val feedState by feedScreenModel.state.collectAsState()
    // KMK <--

    CompositionLocalProvider(LocalAppleHazeState provides hazeState) {
        Scaffold(
            modifier = modifier,
            topBar = { scrollBehavior ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (titleRes != null && tabs.isNotEmpty()) {
                        val currentPage = state.currentPage.coerceIn(0, tabs.lastIndex)
                        val tab = tabs[currentPage]
                        val searchEnabled = tab.searchEnabled

                        val actualQuery = when (currentPage) {
                            mangaExtensionsTabIndex -> mangaSearchQuery
                            animeExtensionsTabIndex -> animeSearchQuery
                            else -> null
                        }

                        val actualOnChange: (String?) -> Unit = when (currentPage) {
                            mangaExtensionsTabIndex -> onChangeMangaSearchQuery
                            animeExtensionsTabIndex -> onChangeAnimeSearchQuery
                            else -> ({})
                        }

                        val query = if (searchEnabled) actualQuery else null
                        if (useTopLevelToolbar && query == null) {
                            TopLevelTitleRow(
                                title = stringResource(titleRes),
                                count = tab.numberTitle.takeIf { it > 0 },
                                navigateUp = tab.navigateUp,
                                onSearch = if (searchEnabled) ({ actualOnChange("") }) else null,
                                modifier = Modifier.topLevelToolbar(scrollBehavior),
                            ) {
                                AppBarActions(tab.actions)
                            }
                        } else {
                            SearchToolbar(
                                titleContent = {
                                    AppBarTitle(
                                        stringResource(titleRes),
                                        count = tab.numberTitle,
                                    )
                                },
                                searchEnabled = searchEnabled,
                                searchQuery = query,
                                onChangeSearchQuery = actualOnChange,
                                actions = { AppBarActions(tab.actions) },
                                navigateUp = tab.navigateUp,
                            )
                        }
                    }

                    if (tabs.isNotEmpty()) {
                        FlexibleTabRow(
                            tabs = tabs,
                            scrollable = scrollable,
                            useTopLevelToolbar = useTopLevelToolbar,
                            selectedTabIndex = state.currentPage.coerceIn(0, tabs.lastIndex),
                            onSelectTab = { index ->
                                scope.launch { state.animateScrollToPage(index) }
                            },
                            modifier = if (titleRes == null) {
                                Modifier.windowInsetsPadding(WindowInsets.statusBars)
                            } else {
                                Modifier
                            },
                        )
                    }
                }
            },
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = floatingBottomBarHeight),
                )
            },
        ) { contentPadding ->
            Column(
                modifier = Modifier.padding(
                    top = contentPadding.calculateTopPadding(),
                    start = contentPadding.calculateStartPadding(LocalLayoutDirection.current),
                    end = contentPadding.calculateEndPadding(LocalLayoutDirection.current),
                ),
            ) {
                HorizontalPager(
                    modifier = Modifier.fillMaxSize(),
                    state = state,
                    verticalAlignment = Alignment.Top,
                ) { page ->
                    tabs[page].content(
                        PaddingValues(bottom = contentPadding.calculateBottomPadding()),
                        snackbarHostState,
                    )
                }
            }
        }
    }
}

data class TabContent(
    val titleRes: StringResource,
    val badgeNumber: Int? = null,
    val searchEnabled: Boolean = false,
    val actions: List<AppBar.AppBarAction> = listOf(),
    val content: @Composable (contentPadding: PaddingValues, snackbarHostState: SnackbarHostState) -> Unit,
    val numberTitle: Int = 0,
    val cancelAction: () -> Unit = {},
    val navigateUp: (() -> Unit)? = null,
)

@Composable
private fun FlexibleTabRow(
    tabs: List<TabContent>,
    scrollable: Boolean,
    useTopLevelToolbar: Boolean,
    selectedTabIndex: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabTitles = tabs.map { stringResource(it.titleRes) }
    val badgeCounts = tabs.map { it.badgeNumber }

    val rowModifier = modifier.fillMaxWidth().zIndex(1f)
    Box(
        modifier = if (useTopLevelToolbar) {
            rowModifier.background(MaterialTheme.colorScheme.background)
        } else {
            rowModifier.appleGlass(
                tier = AppleGlassTier.Bar,
                shape = RectangleShape,
                borderEnabled = false,
            )
        },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (tabs.size <= 3 && !scrollable) {
                AppleSegmentedControl(
                    items = tabTitles,
                    selectedIndex = selectedTabIndex,
                    onSelect = onSelectTab,
                    badgeCounts = badgeCounts,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )
            } else {
                AppleScrollablePillTabs(
                    items = tabTitles,
                    selectedIndex = selectedTabIndex,
                    onSelect = onSelectTab,
                    badgeCounts = badgeCounts,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            AppleInsetDivider(startIndent = 0.dp)
        }
    }
}
