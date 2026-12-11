package eu.kanade.presentation.more.settings.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.VideoSettings
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.navigation3.runtime.NavKey
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.more.settings.screen.about.getVersionName
import eu.kanade.presentation.more.settings.screen.player.PlayerSettingsMainScreen
import eu.kanade.presentation.more.settings.screen.player.openPlayerSettings
import eu.kanade.presentation.more.settings.widget.TextPreferenceWidget
import kotlinx.serialization.Serializable
import mihon.core.navigation.AboutRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.Navigator
import mihon.core.navigation.SettingsSearchRoute
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ChromeReaderMode
import mihon.icons.materialsymbols.rounded.Code
import mihon.icons.materialsymbols.rounded.CollectionsBookmark
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.Explore
import mihon.icons.materialsymbols.rounded.Info
import mihon.icons.materialsymbols.rounded.Palette
import mihon.icons.materialsymbols.rounded.Search
import mihon.icons.materialsymbols.rounded.Security
import mihon.icons.materialsymbols.rounded.Storage
import mihon.icons.materialsymbols.rounded.Sync
import mihon.presentation.core.util.isTabletUi
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.plus

@Serializable
data object SettingsMainScreen : NavKey {

    @Composable
    private fun getPalerSurface(): Color {
        val grouped = LocalAppleColors.current.groupedBackground
        val dark = isSystemInDarkTheme()
        return remember(grouped, dark) {
            val arr = FloatArray(3)
            ColorUtils.colorToHSL(grouped.toArgb(), arr)
            arr[2] = if (dark) {
                arr[2]
            } else {
                (arr[2] + 0.01f).coerceIn(0f, 1f)
            }
            Color.hsl(arr[0], arr[1], arr[2])
        }
    }

    @Composable
    fun Content() {
        val navigator = LocalNavigator.current
        val twoPane = isTabletUi()
        val appleColors = LocalAppleColors.current
        val containerColor = if (twoPane) getPalerSurface() else appleColors.groupedBackground
        val topBarState = rememberTopAppBarState()

        Scaffold(
            topBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(topBarState),
            topBar = { scrollBehavior ->
                AppBar(
                    title = stringResource(MR.strings.label_settings),
                    navigateUp = {
                        navigator.popTo { it == SettingsMainScreen }
                        navigator.pop()
                    },
                    actions = {
                        AppBarActions(
                            listOf(
                                AppBar.Action(
                                    title = stringResource(MR.strings.action_search),
                                    icon = MaterialSymbols.Rounded.Search,
                                    onClick = { navigator.navigate(SettingsSearchRoute(), twoPane) },
                                ),
                            ),
                        )
                    },
                    scrollBehavior = scrollBehavior,
                )
            },
            containerColor = containerColor,
            content = { contentPadding ->
                val state = rememberLazyListState()
                val detailRoute = if (twoPane) {
                    navigator.routes.takeLastWhile { it != SettingsMainScreen }.firstOrNull()
                } else {
                    null
                }
                val selectedGroupIndex = if (detailRoute != null) {
                    itemGroups.indexOfFirst { group -> group.any { it.screen == detailRoute } }
                        .takeIf { it > -1 }
                        ?.also {
                            LaunchedEffect(Unit) {
                                state.animateScrollToItem(it)
                                if (it > 0) {
                                    // Lift scroll
                                    topBarState.contentOffset = topBarState.heightOffsetLimit
                                }
                            }
                        }
                } else {
                    null
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = state,
                    contentPadding = contentPadding + PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    itemsIndexed(
                        items = itemGroups,
                        key = { index, _ -> index },
                    ) { _, group ->
                        AppleGroupedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppleShapes.Medium,
                        ) {
                            group.forEachIndexed { itemIndex, item ->
                                if (itemIndex > 0) {
                                    AppleInsetDivider(startIndent = 56.dp)
                                }
                                val selected = twoPane && item.screen == detailRoute
                                val rowModifier = if (selected) {
                                    Modifier.background(appleColors.accent.copy(alpha = 0.14f))
                                } else {
                                    Modifier
                                }
                                val contentColor = if (selected) {
                                    appleColors.accent
                                } else {
                                    LocalContentColor.current
                                }
                                CompositionLocalProvider(LocalContentColor provides contentColor) {
                                    TextPreferenceWidget(
                                        modifier = rowModifier,
                                        title = stringResource(item.titleRes),
                                        subtitle = item.formatSubtitle(),
                                        icon = item.icon,
                                        iconContainerColor = item.badgeColor,
                                        onPreferenceClick = { navigator.navigate(item.screen, twoPane) },
                                    )
                                }
                            }
                        }
                    }
                }
            },
        )
    }

    private fun Navigator.navigate(screen: NavKey, twoPane: Boolean) {
        if (screen is PlayerSettingsMainScreen) {
            openPlayerSettings(screen.mainSettings, twoPane = twoPane)
            return
        }
        if (twoPane) popTo { it == SettingsMainScreen }
        push(screen)
    }

    private data class Item(
        val titleRes: StringResource,
        val subtitleRes: StringResource? = null,
        val formatSubtitle: @Composable () -> String? = { subtitleRes?.let { stringResource(it) } },
        val icon: ImageVector,
        val badgeColor: Color,
        val screen: NavKey,
    )

    private val itemGroups: List<List<Item>> = listOf(
        listOf(
            Item(
                titleRes = MR.strings.pref_category_appearance,
                subtitleRes = MR.strings.pref_appearance_summary,
                icon = MaterialSymbols.Rounded.Palette,
                badgeColor = Color(0xFF007AFF),
                screen = SettingsAppearanceScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_library,
                subtitleRes = AYMR.strings.pref_library_summary,
                icon = MaterialSymbols.Rounded.CollectionsBookmark,
                badgeColor = Color(0xFFFF3B30),
                screen = SettingsLibraryScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_reader,
                subtitleRes = MR.strings.pref_reader_summary,
                icon = MaterialSymbols.AutoMirroredRounded.ChromeReaderMode,
                badgeColor = Color(0xFF5856D6),
                screen = SettingsReaderScreen,
            ),
            Item(
                titleRes = AYMR.strings.label_player,
                subtitleRes = AYMR.strings.pref_player_settings_summary,
                icon = Icons.Outlined.VideoSettings,
                badgeColor = Color(0xFFAF52DE),
                screen = PlayerSettingsMainScreen(mainSettings = true),
            ),
        ),
        listOf(
            Item(
                titleRes = MR.strings.pref_category_downloads,
                subtitleRes = MR.strings.pref_downloads_summary,
                icon = MaterialSymbols.Rounded.Download,
                badgeColor = Color(0xFF34C759),
                screen = SettingsDownloadScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_tracking,
                subtitleRes = MR.strings.pref_tracking_summary,
                icon = MaterialSymbols.Rounded.Sync,
                badgeColor = Color(0xFFFF9500),
                screen = SettingsTrackingScreen,
            ),
            // AM (CONNECTIONS) -->
            Item(
                titleRes = TLMR.strings.pref_category_connections,
                subtitleRes = TLMR.strings.pref_connections_summary,
                icon = Icons.Outlined.Link,
                badgeColor = Color(0xFF5AC8FA),
                screen = SettingsConnectionsScreen,
            ),
            // <-- AM (CONNECTIONS)
            Item(
                titleRes = MR.strings.browse,
                subtitleRes = MR.strings.pref_browse_summary,
                icon = MaterialSymbols.Rounded.Explore,
                badgeColor = Color(0xFF32ADE6),
                screen = SettingsBrowseScreen,
            ),
        ),
        listOf(
            Item(
                titleRes = MR.strings.label_data_storage,
                subtitleRes = MR.strings.pref_backup_summary,
                icon = MaterialSymbols.Rounded.Storage,
                badgeColor = Color(0xFF8E8E93),
                screen = SettingsDataScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_security,
                subtitleRes = MR.strings.pref_security_summary,
                icon = MaterialSymbols.Rounded.Security,
                badgeColor = Color(0xFF30B0C7),
                screen = SettingsSecurityScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_advanced,
                subtitleRes = MR.strings.pref_advanced_summary,
                icon = MaterialSymbols.Rounded.Code,
                badgeColor = Color(0xFF636366),
                screen = SettingsAdvancedScreen,
            ),
        ),
        listOf(
            Item(
                titleRes = MR.strings.pref_category_about,
                formatSubtitle = {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    "${stringResource(MR.strings.app_name)} ${getVersionName(
                        context = context,
                        withBuildDate = false,
                    )}"
                },
                icon = MaterialSymbols.Rounded.Info,
                badgeColor = Color(0xFF007AFF),
                screen = AboutRoute,
            ),
        ),
    )
}

/**
 * Opens settings at [screen], or at the main screen if null. In two panes, reuses open settings as the list pane and
 * shows Appearance when no [screen] is given.
 */
fun Navigator.openSettings(screen: NavKey? = null, twoPane: Boolean) {
    if (!twoPane) {
        push(screen ?: SettingsMainScreen)
        return
    }
    if (!popTo { it == SettingsMainScreen }) push(SettingsMainScreen)
    push(screen ?: SettingsAppearanceScreen)
}
