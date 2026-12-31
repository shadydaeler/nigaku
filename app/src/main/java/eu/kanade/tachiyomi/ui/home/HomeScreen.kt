package eu.kanade.tachiyomi.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastFilter
import androidx.compose.ui.util.fastForEach
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.result.LocalResultEventBus
import androidx.navigation3.runtime.result.ResultEffect
import eu.kanade.tachiyomi.ui.browse.BrowseShowExtensionsEvent
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.history.HistoriesTab
import eu.kanade.tachiyomi.ui.library.SecretCategoryLock
import eu.kanade.tachiyomi.ui.library.anime.AnimeLibrarySearchEvent
import eu.kanade.tachiyomi.ui.library.anime.AnimeLibraryTab
import eu.kanade.tachiyomi.ui.library.manga.MangaLibrarySearchEvent
import eu.kanade.tachiyomi.ui.library.manga.MangaLibraryTab
import eu.kanade.tachiyomi.ui.more.MoreTab
import eu.kanade.tachiyomi.ui.player.CastManager
import eu.kanade.tachiyomi.ui.player.cast.CastBackend
import eu.kanade.tachiyomi.ui.player.cast.CastControls
import eu.kanade.tachiyomi.ui.player.cast.CastMiniController
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.serialization.Serializable
import mihon.app.di.appGraph
import mihon.core.navigation.AnimeRoute
import mihon.core.navigation.DownloadQueueRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import mihon.core.navigation.Navigator
import mihon.core.navigation.NavigatorDisplay
import mihon.core.navigation.rememberNavigator
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.automirrored.CaretLeft
import mihon.icons.phosphor.automirrored.CaretRight
import mihon.icons.phosphor.fill.Books
import mihon.icons.phosphor.fill.ClockCounterClockwise
import mihon.icons.phosphor.fill.Compass
import mihon.icons.phosphor.fill.DotsThree
import mihon.icons.phosphor.fill.FilmStrip
import mihon.icons.phosphor.fill.House
import mihon.icons.phosphor.fill.Seal
import mihon.icons.phosphor.regular.Books
import mihon.icons.phosphor.regular.ClockCounterClockwise
import mihon.icons.phosphor.regular.Compass
import mihon.icons.phosphor.regular.DotsThree
import mihon.icons.phosphor.regular.FilmStrip
import mihon.icons.phosphor.regular.House
import mihon.icons.phosphor.regular.Seal
import mihon.presentation.core.util.isTabletUi
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGlassIconButton
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTransitions
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.LocalAppleHazeState
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.appleHazeSource
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.apple.rememberAppleHazeState
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import kotlin.math.roundToInt

val LocalFloatingBottomBarHeight = compositionLocalOf { 0.dp }

@Serializable
sealed interface TopLevelRoute : NavKey {

    val reselectEventKey: String
        get() = "TabReselectEvent:$this"

    @Composable
    fun isEnabled(): Boolean = true

    @Composable
    fun options(useFilledIcon: Boolean): TabOptions

    @Serializable
    data object Home : TopLevelRoute {
        @Composable
        override fun isEnabled(): Boolean {
            val context = LocalContext.current
            val uiPreferences = remember { context.appGraph.uiPreferences }
            val showHomeTab by uiPreferences.showHomeTab.collectAsState()
            return showHomeTab
        }

        @Composable
        override fun options(useFilledIcon: Boolean): TabOptions {
            return TabOptions(
                title = stringResource(MR.strings.label_home),
                icon = rememberVectorPainter(
                    if (useFilledIcon) Phosphor.Fill.House else Phosphor.Regular.House,
                ),
            )
        }
    }

    @Serializable
    data object AnimeLibrary : TopLevelRoute {
        @Composable
        override fun options(useFilledIcon: Boolean): TabOptions {
            return TabOptions(
                title = stringResource(AYMR.strings.label_anime_library),
                icon = rememberVectorPainter(
                    if (useFilledIcon) Phosphor.Fill.FilmStrip else Phosphor.Regular.FilmStrip,
                ),
            )
        }
    }

    @Serializable
    data object MangaLibrary : TopLevelRoute {
        @Composable
        override fun options(useFilledIcon: Boolean): TabOptions {
            return TabOptions(
                title = stringResource(AYMR.strings.label_manga_library),
                icon = rememberVectorPainter(
                    if (useFilledIcon) Phosphor.Fill.Books else Phosphor.Regular.Books,
                ),
            )
        }
    }

    @Serializable
    data object Updates : TopLevelRoute {
        @Composable
        override fun isEnabled(): Boolean {
            val context = LocalContext.current
            val showNavUpdates by remember { context.appGraph.uiPreferences.showNavUpdates }.collectAsState()
            return showNavUpdates
        }

        @Composable
        override fun options(useFilledIcon: Boolean): TabOptions {
            return TabOptions(
                title = stringResource(MR.strings.label_recent_updates),
                icon = rememberVectorPainter(
                    if (useFilledIcon) Phosphor.Fill.Seal else Phosphor.Regular.Seal,
                ),
            )
        }
    }

    @Serializable
    data object History : TopLevelRoute {
        @Composable
        override fun isEnabled(): Boolean {
            val context = LocalContext.current
            val showNavHistory by remember { context.appGraph.uiPreferences.showNavHistory }.collectAsState()
            return showNavHistory
        }

        @Composable
        override fun options(useFilledIcon: Boolean): TabOptions {
            return TabOptions(
                title = stringResource(MR.strings.history),
                icon = rememberVectorPainter(
                    if (useFilledIcon) Phosphor.Fill.ClockCounterClockwise else Phosphor.Regular.ClockCounterClockwise,
                ),
            )
        }
    }

    @Serializable
    data object Browse : TopLevelRoute {
        @Composable
        override fun options(useFilledIcon: Boolean): TabOptions {
            return TabOptions(
                title = stringResource(MR.strings.browse),
                icon = rememberVectorPainter(
                    if (useFilledIcon) Phosphor.Fill.Compass else Phosphor.Regular.Compass,
                ),
            )
        }
    }

    @Serializable
    data object More : TopLevelRoute {
        @Composable
        override fun options(useFilledIcon: Boolean): TabOptions {
            return TabOptions(
                title = stringResource(MR.strings.label_more),
                icon = rememberVectorPainter(
                    if (useFilledIcon) Phosphor.Fill.DotsThree else Phosphor.Regular.DotsThree,
                ),
            )
        }
    }
}

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val appGraph = remember(context) { context.appGraph }
    val uiPreferences = appGraph.uiPreferences
    val navStyle by uiPreferences.navStyle.collectAsState()
    val navigator = LocalNavigator.current
    val resultEventBus = LocalResultEventBus.current
    val alwaysShowLabel by uiPreferences.bottomBarLabels.collectAsState()
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion

    val activity = context as? ComponentActivity
    val preferences = appGraph.preferenceStore
    val castManager = remember { CastManager(activity!!, preferences) }

    LaunchedEffect(Unit) {
        // The direct backend only scans while the cast sheet is open.
        if (castManager.backend == CastBackend.GOOGLE_CAST) castManager.startDeviceDiscovery()
        castManager.reconnect()
    }

    val showHomeTab by uiPreferences.showHomeTab.collectAsState()
    val startScreenPref by uiPreferences.startScreen.collectAsState()

    val effectiveStartTab = remember(showHomeTab, startScreenPref, navStyle) {
        val configuredTab = startScreenPref.tab
        val resolved = if (configuredTab == TopLevelRoute.Home && !showHomeTab) {
            TopLevelRoute.AnimeLibrary
        } else {
            configuredTab
        }
        if (resolved == navStyle.moreTab) {
            if (showHomeTab) TopLevelRoute.Home else TopLevelRoute.AnimeLibrary
        } else {
            resolved
        }
    }

    val tabNavigator = rememberNavigator(effectiveStartTab)
    var bottomNavVisible by remember { mutableStateOf(true) }

    ResultEffect<ShowBottomNavEvent> {
        bottomNavVisible = it.visible
    }

    val enabledTabs = navStyle.tabs.fastFilter { it.isEnabled() }
    val tabletUi = isTabletUi()
    val hazeState = rememberAppleHazeState()
    var sidebarExpanded by rememberSaveable { mutableStateOf(true) }

    val isConnected = castManager.castState.collectAsState().value == CastManager.CastState.CONNECTED
    val castControls by remember { appGraph.playerPreferences.castControls() }.collectAsState()
    val isCastMiniPlayerVisible = isConnected && castControls == CastControls.MINI_PLAYER
    val isTabBarVisible = bottomNavVisible && tabNavigator.current != navStyle.moreTab
    val density = LocalDensity.current
    var floatingBottomBarHeightPx by remember { mutableIntStateOf(0) }
    val floatingBottomBarHeight = if (tabletUi || (!isCastMiniPlayerVisible && !isTabBarVisible)) {
        0.dp
    } else {
        with(density) { floatingBottomBarHeightPx.toDp() }
    }

    CompositionLocalProvider(
        LocalAppleHazeState provides hazeState,
        LocalFloatingBottomBarHeight provides floatingBottomBarHeight,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                // Same-state threshold above tab content sources (default 0f); covers the floating
                // bottom bar and tab top bars without adding a second full-screen source.
                .appleHazeSource(hazeState, zIndex = 1f),
        ) {
            if (tabletUi) {
                TabletGlassSidebar(
                    tabs = enabledTabs,
                    tabNavigator = tabNavigator,
                    alwaysShowLabel = alwaysShowLabel,
                    expanded = sidebarExpanded,
                    onToggleExpanded = { sidebarExpanded = !sidebarExpanded },
                )
            }
            Scaffold(
                bottomBar = {
                    if (!tabletUi) {
                        val bottomBarModifier = if (isCastMiniPlayerVisible || isTabBarVisible) {
                            Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(bottom = 12.dp)
                        } else {
                            Modifier.fillMaxWidth()
                        }
                        Column(
                            modifier = bottomBarModifier.onSizeChanged {
                                floatingBottomBarHeightPx = it.height
                            },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            AnimatedVisibility(
                                visible = isCastMiniPlayerVisible,
                                enter = if (reduceMotion) {
                                    fadeIn(tween(AppleMotion.ReducedMotionFadeDurationMs))
                                } else {
                                    expandVertically(appleSpring(0.32f, 1.0f)) + fadeIn()
                                },
                                exit = if (reduceMotion) {
                                    fadeOut(tween(AppleMotion.ReducedMotionFadeDurationMs))
                                } else {
                                    shrinkVertically(appleSpring(0.32f, 1.0f)) + fadeOut()
                                },
                            ) {
                                CastMiniController(
                                    castManager = castManager,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                )
                            }

                            AnimatedVisibility(
                                visible = isTabBarVisible,
                                enter = if (reduceMotion) {
                                    fadeIn(tween(AppleMotion.ReducedMotionFadeDurationMs))
                                } else {
                                    expandVertically(appleSpring(0.32f, 1.0f)) + fadeIn()
                                },
                                exit = if (reduceMotion) {
                                    fadeOut(tween(AppleMotion.ReducedMotionFadeDurationMs))
                                } else {
                                    shrinkVertically(appleSpring(0.32f, 1.0f)) + fadeOut()
                                },
                            ) {
                                FloatingGlassTabBar(
                                    tabs = enabledTabs,
                                    tabNavigator = tabNavigator,
                                    alwaysShowLabel = alwaysShowLabel,
                                )
                            }
                        }
                    }
                },
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0),
                registerHazeSource = false,
            ) { _ ->
                // Full-bleed container so tab content scrolls visibly underneath the floating glass bar.
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                ) {
                    val tabStateHolder = rememberSaveableStateHolder()
                    NavigatorDisplay(
                        navigator = tabNavigator,
                        entryDecorators = listOf(
                            remember(tabStateHolder) {
                                NavEntryDecorator { entry ->
                                    tabStateHolder.SaveableStateProvider(entry.contentKey) { entry.Content() }
                                }
                            },
                        ),
                        transitionSpec = { AppleTransitions.tabCrossFade(reduceMotion) },
                        popTransitionSpec = { AppleTransitions.tabCrossFade(reduceMotion) },
                        predictivePopTransitionSpec = { AppleTransitions.tabCrossFade(reduceMotion) },
                        entryProvider = entryProvider {
                            entry<TopLevelRoute.Home> {
                                HomeTab()
                            }
                            entry<TopLevelRoute.AnimeLibrary> {
                                AnimeLibraryTab()
                            }
                            entry<TopLevelRoute.MangaLibrary> {
                                MangaLibraryTab()
                            }
                            entry<TopLevelRoute.Updates> {
                                UpdatesTab()
                            }
                            entry<TopLevelRoute.History> {
                                HistoriesTab()
                            }
                            entry<TopLevelRoute.Browse> {
                                BrowseTab()
                            }
                            entry<TopLevelRoute.More> {
                                MoreTab()
                            }
                        },
                    )
                }
            }
        }
    }

    // Leaving the library for another tab locks its secret categories again
    LaunchedEffect(tabNavigator.current) {
        SecretCategoryLock.onHomeTabShown(tabNavigator.current)
    }

    ResultEffect<TabEvent> {
        val route = when (it) {
            is TabEvent.Home -> if (showHomeTab) TopLevelRoute.Home else TopLevelRoute.AnimeLibrary

            is TabEvent.AnimeLibrary -> {
                if (it.query != null) resultEventBus.sendResult(AnimeLibrarySearchEvent(it.query))
                TopLevelRoute.AnimeLibrary
            }

            is TabEvent.MangaLibrary -> {
                if (it.query != null) resultEventBus.sendResult(MangaLibrarySearchEvent(it.query))
                TopLevelRoute.MangaLibrary
            }

            TabEvent.Updates -> TopLevelRoute.Updates

            TabEvent.History -> TopLevelRoute.History

            is TabEvent.Browse -> {
                if (it.toExtensions) resultEventBus.sendResult(BrowseShowExtensionsEvent(isAnime = it.anime))
                TopLevelRoute.Browse
            }

            is TabEvent.More -> TopLevelRoute.More
        }
        tabNavigator.replaceAll(route)

        if (it is TabEvent.AnimeLibrary && it.animeIdToOpen != null) {
            navigator.push(AnimeRoute(it.animeIdToOpen))
        }
        if (it is TabEvent.MangaLibrary && it.mangaIdToOpen != null) {
            navigator.push(MangaRoute(it.mangaIdToOpen))
        }
        if (it is TabEvent.More && it.toDownloads) {
            navigator.push(DownloadQueueRoute)
        }
    }
}

@Composable
private fun FloatingGlassTabBar(
    tabs: List<TopLevelRoute>,
    tabNavigator: Navigator,
    alwaysShowLabel: Boolean,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val density = LocalDensity.current
    val appleColors = LocalAppleColors.current
    val selectedIndex = tabs.indexOf(tabNavigator.current)
    var trackWidthPx by remember { mutableIntStateOf(0) }
    val tabWidthPx = if (trackWidthPx > 0 && tabs.isNotEmpty()) {
        trackWidthPx.toFloat() / tabs.size
    } else {
        0f
    }

    val activePillOffsetPx by animateFloatAsState(
        targetValue = selectedIndex.coerceAtLeast(0) * tabWidthPx,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            appleSpring(response = 0.28f, damping = 0.88f)
        },
        label = "floatingTabPillOffset",
    )

    val activePillColor = appleColors.accent.copy(
        alpha = if (appleColors.isDark) 0.22f else 0.14f,
    )

    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .width(328.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .appleGlass(
                    tier = AppleGlassTier.Bar,
                    shape = AppleShapes.Capsule,
                )
                .padding(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .onSizeChanged { trackWidthPx = it.width },
            ) {
                if (trackWidthPx > 0 && selectedIndex >= 0) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(activePillOffsetPx.roundToInt(), 0) }
                            .width(with(density) { tabWidthPx.toDp() })
                            .fillMaxHeight()
                            .clip(AppleShapes.Capsule)
                            .background(color = activePillColor, shape = AppleShapes.Capsule),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.fastForEach { tab ->
                        FloatingGlassTabItem(
                            tab = tab,
                            tabNavigator = tabNavigator,
                            alwaysShowLabel = alwaysShowLabel,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RowScope.FloatingGlassTabItem(
    tab: TopLevelRoute,
    tabNavigator: Navigator,
    alwaysShowLabel: Boolean,
) {
    val resultEventBus = LocalResultEventBus.current
    val haptics = currentAppleHaptics()
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val selected = tabNavigator.current == tab
    val options = tab.options(useFilledIcon = true)
    val badge = rememberTabBadgeInfo(tab)
    val interactionSource = remember { MutableInteractionSource() }

    val iconScale by animateFloatAsState(
        targetValue = if (selected && !reduceMotion) 1.08f else 1f,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.28f, damping = 0.72f),
        label = "floatingTabIconScale",
    )

    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 150),
        label = "floatingTabColor",
    )

    val onClick = {
        haptics.lightImpact()
        if (!selected) {
            tabNavigator.replaceAll(tab)
        } else {
            resultEventBus.sendResult(
                resultKey = tab.reselectEventKey,
                result = Unit,
            )
        }
    }

    Column(
        modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .clip(AppleShapes.Capsule)
            .applePressable(
                pressedScale = 0.90f,
                interactionSource = interactionSource,
            )
            .semantics { this.selected = selected }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
                onLongClick = {
                    haptics.contextClick()
                    if (!selected) {
                        tabNavigator.replaceAll(tab)
                    }
                    resultEventBus.sendResult(
                        resultKey = tab.reselectEventKey,
                        result = Unit,
                    )
                },
            )
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        TabIconWithBadge(
            options = options,
            badge = badge,
            tint = contentColor,
            iconScale = iconScale,
            iconSize = 28.dp,
        )

        if (alwaysShowLabel || selected) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = options.title,
                color = contentColor,
                style = AppleTypography.caption2.tabular().copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TabletGlassSidebar(
    tabs: List<TopLevelRoute>,
    tabNavigator: Navigator,
    alwaysShowLabel: Boolean,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val increaseContrast = LocalAppleAccessibility.current.increaseContrast
    val appleColors = LocalAppleColors.current

    val sidebarWidth by animateDpAsState(
        targetValue = if (expanded) 220.dp else 76.dp,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.34f, damping = 1.0f),
        label = "tabletSidebarWidth",
    )
    val dividerWidth = if (increaseContrast) 1.dp else 0.5.dp
    val dividerColor = appleColors.separator

    Row(modifier = Modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(sidebarWidth)
                .fillMaxHeight()
                .appleGlass(
                    tier = AppleGlassTier.Bar,
                    shape = RectangleShape,
                    borderEnabled = false,
                )
                .windowInsetsPadding(
                    WindowInsets.systemBars.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start),
                )
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = if (expanded) Alignment.Start else Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                contentAlignment = if (expanded) Alignment.CenterEnd else Alignment.Center,
            ) {
                AppleGlassIconButton(
                    onClick = onToggleExpanded,
                    size = 36.dp,
                ) {
                    Icon(
                        imageVector = if (expanded) {
                            Phosphor.AutoMirrored.CaretLeft
                        } else {
                            Phosphor.AutoMirrored.CaretRight
                        },
                        contentDescription = stringResource(
                            if (expanded) TLMR.strings.collapse_sidebar else TLMR.strings.expand_sidebar,
                        ),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = if (expanded) Alignment.Start else Alignment.CenterHorizontally,
            ) {
                tabs.fastForEach { tab ->
                    TabletSidebarItem(
                        tab = tab,
                        tabNavigator = tabNavigator,
                        expanded = expanded,
                        alwaysShowLabel = alwaysShowLabel,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .width(dividerWidth)
                .fillMaxHeight()
                .background(dividerColor),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TabletSidebarItem(
    tab: TopLevelRoute,
    tabNavigator: Navigator,
    expanded: Boolean,
    alwaysShowLabel: Boolean,
) {
    val resultEventBus = LocalResultEventBus.current
    val haptics = currentAppleHaptics()
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val appleColors = LocalAppleColors.current
    val selected = tabNavigator.current == tab
    val options = tab.options(useFilledIcon = selected)
    val badge = rememberTabBadgeInfo(tab)
    val interactionSource = remember { MutableInteractionSource() }

    val rowBackground by animateColorAsState(
        targetValue = if (selected) {
            appleColors.accent.copy(alpha = if (appleColors.isDark) 0.22f else 0.14f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = 150),
        label = "sidebarItemBackground",
    )

    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 150),
        label = "sidebarItemColor",
    )

    val iconScale by animateFloatAsState(
        targetValue = if (selected && !reduceMotion) 1.06f else 1f,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.28f, damping = 0.8f),
        label = "sidebarIconScale",
    )

    val onClick = {
        haptics.lightImpact()
        if (!selected) {
            tabNavigator.replaceAll(tab)
        } else {
            resultEventBus.sendResult(
                resultKey = tab.reselectEventKey,
                result = Unit,
            )
        }
    }

    val itemModifier = Modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = 44.dp)
        .clip(AppleShapes.Medium)
        .applePressable(
            pressedScale = 0.96f,
            interactionSource = interactionSource,
        )
        .background(color = rowBackground, shape = AppleShapes.Medium)
        .semantics { this.selected = selected }
        .combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            role = Role.Tab,
            onClick = onClick,
            onLongClick = {
                haptics.contextClick()
                if (!selected) {
                    tabNavigator.replaceAll(tab)
                }
                resultEventBus.sendResult(
                    resultKey = tab.reselectEventKey,
                    result = Unit,
                )
            },
        )

    if (expanded) {
        Row(
            modifier = itemModifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                painter = options.icon,
                contentDescription = options.title,
                tint = contentColor,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
            )

            Text(
                text = options.title,
                color = contentColor,
                style = AppleTypography.subheadline.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            AnimatedVisibility(
                visible = badge != null,
                enter = fadeIn() + expandHorizontally(),
                exit = fadeOut() + shrinkHorizontally(),
            ) {
                if (badge != null) {
                    Box(
                        modifier = Modifier
                            .clip(AppleShapes.Capsule)
                            .background(MaterialTheme.colorScheme.error, AppleShapes.Capsule)
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = badge.count.toString(),
                            style = AppleTypography.caption2.tabular(),
                            color = MaterialTheme.colorScheme.onError,
                            modifier = Modifier.semantics { contentDescription = badge.description },
                        )
                    }
                }
            }
        }
    } else {
        Column(
            modifier = itemModifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            TabIconWithBadge(
                options = options,
                badge = badge,
                tint = contentColor,
                iconScale = iconScale,
            )

            if (alwaysShowLabel || selected) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = options.title,
                    color = contentColor,
                    style = AppleTypography.caption2.tabular().copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    options: TabOptions,
    badge: TabBadgeInfo?,
    tint: Color,
    iconScale: Float,
    iconSize: Dp = 22.dp,
) {
    Box(contentAlignment = Alignment.Center) {
        Icon(
            painter = options.icon,
            contentDescription = options.title,
            tint = tint,
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
        )

        if (badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp, y = (-4).dp)
                    .clip(AppleShapes.Capsule)
                    .background(MaterialTheme.colorScheme.error, AppleShapes.Capsule)
                    .padding(horizontal = 4.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = badge.count.toString(),
                    style = AppleTypography.caption2.tabular().copy(fontSize = 10.sp, lineHeight = 11.sp),
                    color = MaterialTheme.colorScheme.onError,
                    maxLines = 1,
                    modifier = Modifier.semantics { contentDescription = badge.description },
                )
            }
        }
    }
}

private data class TabBadgeInfo(
    val count: Int,
    val description: String,
)

@Composable
private fun rememberTabBadgeInfo(tab: TopLevelRoute): TabBadgeInfo? {
    val context = LocalContext.current
    return when (tab) {
        TopLevelRoute.Updates -> {
            val count by produceState(initialValue = 0) {
                val pref = context.appGraph.libraryPreferences
                combine(
                    pref.newAnimeUpdatesCount.changes(),
                    pref.newMangaUpdatesCount.changes(),
                ) { countAnime, countManga -> countAnime + countManga }
                    .collectLatest { value = if (pref.newShowUpdatesCount.get()) it else 0 }
            }
            if (count > 0) {
                TabBadgeInfo(
                    count = count,
                    description = pluralStringResource(
                        MR.plurals.notification_chapters_generic,
                        count = count,
                        count,
                    ),
                )
            } else {
                null
            }
        }

        TopLevelRoute.Browse -> {
            val count by produceState(initialValue = 0) {
                val pref = context.appGraph.sourcePreferences
                combine(
                    pref.extensionUpdatesCount.changes(),
                    pref.animeExtensionUpdatesCount.changes(),
                ) { extCount, animeExtCount -> extCount + animeExtCount }
                    .collectLatest { value = it }
            }
            if (count > 0) {
                TabBadgeInfo(
                    count = count,
                    description = pluralStringResource(
                        MR.plurals.update_check_notification_ext_updates,
                        count = count,
                        count,
                    ),
                )
            } else {
                null
            }
        }

        else -> null
    }
}

sealed interface TabEvent {
    data object Home : TabEvent
    data class AnimeLibrary(val animeIdToOpen: Long? = null, val query: String? = null) : TabEvent
    data class MangaLibrary(val mangaIdToOpen: Long? = null, val query: String? = null) : TabEvent
    data object Updates : TabEvent
    data object History : TabEvent
    data class Browse(val toExtensions: Boolean = false, val anime: Boolean = false) : TabEvent
    data class More(val toDownloads: Boolean) : TabEvent
}

data class ShowBottomNavEvent(val visible: Boolean)

data class TabOptions(
    val title: String,
    val icon: Painter,
)
