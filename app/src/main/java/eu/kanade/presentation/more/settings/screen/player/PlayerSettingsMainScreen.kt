package eu.kanade.presentation.more.settings.screen.player

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.LocalContentColor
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
import eu.kanade.presentation.more.settings.widget.TextPreferenceWidget
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.Serializable
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.Navigator
import mihon.core.navigation.PlayerSettingsCustomButtonRoute
import mihon.core.navigation.PlayerSettingsEditorRoute
import mihon.core.navigation.SettingsSearchRoute
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Search
import mihon.presentation.core.util.isTabletUi
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.icons.CustomIcons
import tachiyomi.presentation.core.icons.Magnet
import tachiyomi.presentation.core.util.plus

@Serializable
data class PlayerSettingsMainScreen(val mainSettings: Boolean) : NavKey {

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
                    title = stringResource(
                        if (mainSettings) {
                            AYMR.strings.label_player
                        } else {
                            AYMR.strings.label_player_settings
                        },
                    ),
                    navigateUp = {
                        navigator.popTo { it == this }
                        navigator.pop()
                    },
                    actions = {
                        AppBarActions(
                            persistentListOf(
                                AppBar.Action(
                                    title = stringResource(MR.strings.action_search),
                                    icon = MaterialSymbols.Rounded.Search,
                                    onClick = { navigator.navigate(SettingsSearchRoute(isPlayer = true), twoPane) },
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
                    navigator.routes.takeLastWhile { it != this }.firstOrNull()
                } else {
                    null
                }
                if (detailRoute != null) {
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
        if (twoPane) popTo { it == this@PlayerSettingsMainScreen }
        push(screen)
    }

    private companion object {
        data class Item(
            val titleRes: StringResource,
            val subtitleRes: StringResource? = null,
            val formatSubtitle: @Composable () -> String? = { subtitleRes?.let { stringResource(it) } },
            val icon: ImageVector,
            val badgeColor: Color,
            val screen: NavKey,
        )

        val itemGroups = listOf(
            listOf(
                Item(
                    titleRes = AYMR.strings.pref_player_internal,
                    subtitleRes = AYMR.strings.pref_player_internal_summary,
                    icon = Icons.Outlined.PlayCircleOutline,
                    badgeColor = Color(0xFF007AFF),
                    screen = PlayerSettingsPlayerScreen,
                ),
                Item(
                    titleRes = AYMR.strings.pref_player_gestures,
                    subtitleRes = AYMR.strings.pref_player_gestures_summary,
                    icon = Icons.Outlined.Gesture,
                    badgeColor = Color(0xFFFF9500),
                    screen = PlayerSettingsGesturesScreen,
                ),
                Item(
                    titleRes = AYMR.strings.pref_player_decoder,
                    subtitleRes = AYMR.strings.pref_player_decoder_summary,
                    icon = Icons.Outlined.Memory,
                    badgeColor = Color(0xFF5856D6),
                    screen = PlayerSettingsDecoderScreen,
                ),
                Item(
                    titleRes = AYMR.strings.pref_player_subtitle,
                    subtitleRes = AYMR.strings.pref_player_subtitle_summary,
                    icon = Icons.Outlined.Subtitles,
                    badgeColor = Color(0xFF34C759),
                    screen = PlayerSettingsSubtitleScreen,
                ),
                Item(
                    titleRes = AYMR.strings.pref_player_audio,
                    subtitleRes = AYMR.strings.pref_player_audio_summary,
                    icon = Icons.Outlined.Audiotrack,
                    badgeColor = Color(0xFFFF2D55),
                    screen = PlayerSettingsAudioScreen,
                ),
            ),
            listOf(
                Item(
                    titleRes = AYMR.strings.pref_player_custom_button,
                    subtitleRes = AYMR.strings.pref_player_custom_button_summary,
                    icon = Icons.Outlined.Terminal,
                    badgeColor = Color(0xFFAF52DE),
                    screen = PlayerSettingsCustomButtonRoute,
                ),
                Item(
                    titleRes = AYMR.strings.pref_player_editor,
                    subtitleRes = AYMR.strings.pref_player_editor_summary,
                    icon = Icons.Outlined.EditNote,
                    badgeColor = Color(0xFF32ADE6),
                    screen = PlayerSettingsEditorRoute,
                ),
            ),
            listOf(
                Item(
                    titleRes = AYMR.strings.pref_player_torrents,
                    subtitleRes = AYMR.strings.pref_player_torrents_summary,
                    icon = CustomIcons.Magnet,
                    badgeColor = Color(0xFFFF3B30),
                    screen = PlayerSettingsTorrentScreen,
                ),
                Item(
                    titleRes = AYMR.strings.pref_player_advanced,
                    subtitleRes = AYMR.strings.pref_player_advanced_summary,
                    icon = Icons.Outlined.Code,
                    badgeColor = Color(0xFF8E8E93),
                    screen = PlayerSettingsAdvancedScreen,
                ),
            ),
        )
    }
}

/**
 * Opens player settings at [screen], or at the main player settings screen if null. In two panes, reuses open
 * player settings as the list pane and shows internal player settings when no [screen] is given.
 */
fun Navigator.openPlayerSettings(mainSettings: Boolean, screen: NavKey? = null, twoPane: Boolean) {
    if (!twoPane) {
        push(screen ?: PlayerSettingsMainScreen(mainSettings))
        return
    }
    val target = PlayerSettingsMainScreen(mainSettings)
    if (!popTo { it == target }) push(target)
    push(screen ?: PlayerSettingsPlayerScreen)
}
