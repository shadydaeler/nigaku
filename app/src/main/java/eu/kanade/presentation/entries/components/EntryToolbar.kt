package eu.kanade.presentation.entries.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.CastConnected
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarTitle
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.presentation.components.EntryDownloadDropdownMenu
import eu.kanade.presentation.components.UpIcon
import eu.kanade.presentation.entries.DownloadAction
import mihon.app.di.appGraph
import mihon.core.navigation.AnimeRoute
import mihon.core.navigation.BrowseAnimeSourceRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.SourceFeedRoute
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.FilterList
import mihon.icons.materialsymbols.rounded.FlipToBack
import mihon.icons.materialsymbols.rounded.MoreVert
import mihon.icons.materialsymbols.rounded.SelectAll
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.Pill
import tachiyomi.presentation.core.i18n.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryToolbar(
    title: String,
    hasFilters: Boolean,
    navigateUp: () -> Unit,
    onClickFilter: () -> Unit,
    onClickShare: (() -> Unit)?,
    onClickDownload: ((DownloadAction) -> Unit)?,
    onClickEditCategory: (() -> Unit)?,
    onClickRefresh: () -> Unit,
    onClickMigrate: (() -> Unit)?,
    onClickEditNotes: () -> Unit,
    onClickSettings: (() -> Unit)?,
    // Anime only
    changeAnimeSkipIntro: (() -> Unit)?,
    changeAnimeAudioLanguage: (() -> Unit)?,
    changeAnimeAutoDownload: (() -> Unit)?,
    onClickDetectOpeningsEndings: (() -> Unit)?,
    // SY -->
    onClickEditInfo: (() -> Unit)?,
    // KMK -->
    onClickRelatedAnimes: (() -> Unit)?,
    // KMK <--
    // SY <--
    // For action mode
    actionModeCounter: Int,
    onCancelActionMode: () -> Unit,
    onSelectAll: () -> Unit,
    onInvertSelection: () -> Unit,
    titleAlphaProvider: () -> Float,
    backgroundAlphaProvider: () -> Float,
    isManga: Boolean,
    modifier: Modifier = Modifier,
    castConnected: Boolean = false,
    onClickCast: (() -> Unit)? = null,
) {
    val navigator = LocalNavigator.current
    fun onHomeClicked() = navigator.popTo { route ->
        route is SourceFeedRoute || route is BrowseAnimeSourceRoute
    }
    val context = LocalContext.current
    val isHomeEnabled = remember(context) { context.appGraph.uiPreferences.showHomeOnRelatedAnimes.get() }
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    val isActionMode = actionModeCounter > 0
    val currentBackgroundAlphaProvider by rememberUpdatedState(backgroundAlphaProvider)
    val showGlassBackdrop by remember(isActionMode) {
        derivedStateOf {
            isActionMode || currentBackgroundAlphaProvider().coerceIn(0f, 1f) > 0.01f
        }
    }
    val showOrbs by remember(isActionMode) {
        derivedStateOf {
            !isActionMode && (1f - currentBackgroundAlphaProvider().coerceIn(0f, 1f)) > 0.01f
        }
    }
    val orbAlphaProvider: () -> Float = remember(isActionMode) {
        {
            if (isActionMode) {
                0f
            } else {
                (1f - currentBackgroundAlphaProvider().coerceIn(0f, 1f)).coerceIn(0f, 1f)
            }
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        if (showGlassBackdrop) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        alpha = if (isActionMode) 1f else currentBackgroundAlphaProvider().coerceIn(0f, 1f)
                    }
                    .appleGlass(
                        tier = AppleGlassTier.Bar,
                        shape = RectangleShape,
                    ),
            )
            AppleInsetDivider(
                startIndent = 0.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .graphicsLayer {
                        alpha = if (isActionMode) 1f else currentBackgroundAlphaProvider().coerceIn(0f, 1f)
                    },
            )
        }

        TopAppBar(
            navigationIcon = {
                if (isActionMode) {
                    val cancelInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = {
                            haptics.lightImpact()
                            onCancelActionMode()
                        },
                        interactionSource = cancelInteraction,
                        modifier = Modifier
                            .clip(AppleShapes.Capsule)
                            .applePressable(pressedScale = 0.90f, interactionSource = cancelInteraction),
                    ) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.Close,
                            contentDescription = stringResource(MR.strings.action_cancel),
                        )
                    }
                } else {
                    EntryGlassOrbButton(
                        orbAlphaProvider = orbAlphaProvider,
                        showOrbBackdrop = showOrbs,
                        onClick = {
                            navigateUp()
                            if (isHomeEnabled) {
                                val routes = navigator.routes
                                if ((routes.size >= 2 && routes[routes.size - 2] is AnimeRoute) ||
                                    routes.size >= 5
                                ) {
                                    onHomeClicked()
                                }
                            }
                        },
                    ) {
                        UpIcon()
                    }
                }
            },
            title = {
                ProvideTextStyle(value = AppleTypography.headline) {
                    if (isActionMode) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Pill(
                                text = actionModeCounter.toString(),
                                color = appleColors.accent.copy(alpha = 0.16f),
                                contentColor = appleColors.accent,
                                style = AppleTypography.subheadline.tabular().copy(fontWeight = FontWeight.SemiBold),
                            )
                            Text(
                                text = stringResource(MR.strings.selected),
                                style = AppleTypography.headline,
                                maxLines = 1,
                            )
                        }
                    } else {
                        AppBarTitle(
                            title = title,
                            modifier = Modifier.graphicsLayer { alpha = titleAlphaProvider() },
                        )
                    }
                }
            },
            actions = {
                if (isActionMode) {
                    val selectAllInteraction = remember { MutableInteractionSource() }
                    TooltipBox(
                        positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                        tooltip = { PlainTooltip { Text(stringResource(MR.strings.action_select_all)) } },
                        state = rememberTooltipState(),
                        focusable = false,
                    ) {
                        IconButton(
                            onClick = {
                                haptics.lightImpact()
                                onSelectAll()
                            },
                            interactionSource = selectAllInteraction,
                            modifier = Modifier
                                .clip(AppleShapes.Capsule)
                                .applePressable(pressedScale = 0.90f, interactionSource = selectAllInteraction),
                        ) {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.SelectAll,
                                contentDescription = stringResource(MR.strings.action_select_all),
                            )
                        }
                    }

                    val invertInteraction = remember { MutableInteractionSource() }
                    TooltipBox(
                        positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                        tooltip = { PlainTooltip { Text(stringResource(MR.strings.action_select_inverse)) } },
                        state = rememberTooltipState(),
                        focusable = false,
                    ) {
                        IconButton(
                            onClick = {
                                haptics.lightImpact()
                                onInvertSelection()
                            },
                            interactionSource = invertInteraction,
                            modifier = Modifier
                                .clip(AppleShapes.Capsule)
                                .applePressable(pressedScale = 0.90f, interactionSource = invertInteraction),
                        ) {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.FlipToBack,
                                contentDescription = stringResource(MR.strings.action_select_inverse),
                            )
                        }
                    }
                    return@TopAppBar
                }

                if (onClickCast != null) {
                    EntryGlassOrbButton(
                        orbAlphaProvider = orbAlphaProvider,
                        showOrbBackdrop = showOrbs,
                        tooltip = stringResource(TLMR.strings.action_cast),
                        onClick = onClickCast,
                    ) {
                        Icon(
                            imageVector = if (castConnected) Icons.Outlined.CastConnected else Icons.Outlined.Cast,
                            contentDescription = stringResource(TLMR.strings.action_cast),
                        )
                    }
                }

                var downloadExpanded by remember { mutableStateOf(false) }
                if (onClickDownload != null) {
                    Box {
                        EntryGlassOrbButton(
                            orbAlphaProvider = orbAlphaProvider,
                            showOrbBackdrop = showOrbs,
                            tooltip = stringResource(MR.strings.manga_download),
                            onClick = { downloadExpanded = !downloadExpanded },
                        ) {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.Download,
                                contentDescription = stringResource(MR.strings.manga_download),
                            )
                        }
                        EntryDownloadDropdownMenu(
                            expanded = downloadExpanded,
                            onDismissRequest = { downloadExpanded = false },
                            onDownloadClicked = onClickDownload,
                            isManga = isManga,
                        )
                    }
                }

                EntryGlassOrbButton(
                    orbAlphaProvider = orbAlphaProvider,
                    showOrbBackdrop = showOrbs,
                    tooltip = stringResource(MR.strings.action_filter),
                    onClick = onClickFilter,
                ) {
                    Box {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.FilterList,
                            contentDescription = stringResource(MR.strings.action_filter),
                            tint = if (hasFilters) appleColors.accent else LocalContentColor.current,
                        )
                        if (hasFilters) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 2.dp, y = (-2).dp)
                                    .size(6.dp)
                                    .background(color = appleColors.accent, shape = CircleShape),
                            )
                        }
                    }
                }

                val overflowActions = buildList {
                    // SY -->
                    if (onClickEditInfo != null) {
                        add(
                            AppBar.OverflowAction(
                                title = stringResource(TLMR.strings.action_edit_info),
                                onClick = onClickEditInfo,
                            ),
                        )
                    }
                    // SY <--
                    if (changeAnimeSkipIntro != null) {
                        add(
                            AppBar.OverflowAction(
                                title = stringResource(AYMR.strings.action_change_intro_length),
                                onClick = changeAnimeSkipIntro,
                            ),
                        )
                    }
                    if (changeAnimeAudioLanguage != null) {
                        add(
                            AppBar.OverflowAction(
                                title = stringResource(TLMR.strings.action_audio_language),
                                onClick = changeAnimeAudioLanguage,
                            ),
                        )
                    }
                    if (changeAnimeAutoDownload != null) {
                        add(
                            AppBar.OverflowAction(
                                title = stringResource(TLMR.strings.action_auto_download_new_episodes),
                                onClick = changeAnimeAutoDownload,
                            ),
                        )
                    }
                    if (onClickDetectOpeningsEndings != null) {
                        add(
                            AppBar.OverflowAction(
                                title = stringResource(TLMR.strings.action_detect_op_ed),
                                onClick = onClickDetectOpeningsEndings,
                            ),
                        )
                    }
                    add(
                        AppBar.OverflowAction(
                            title = stringResource(MR.strings.action_webview_refresh),
                            onClick = onClickRefresh,
                        ),
                    )
                    if (onClickEditCategory != null) {
                        add(
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.action_edit_categories),
                                onClick = onClickEditCategory,
                            ),
                        )
                    }
                    if (onClickMigrate != null) {
                        add(
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.action_migrate),
                                onClick = onClickMigrate,
                            ),
                        )
                    }
                    if (onClickShare != null) {
                        add(
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.action_share),
                                onClick = onClickShare,
                            ),
                        )
                    }
                    add(
                        AppBar.OverflowAction(
                            title = stringResource(MR.strings.action_notes),
                            onClick = onClickEditNotes,
                        ),
                    )
                    // KMK -->
                    if (onClickRelatedAnimes != null) {
                        add(
                            AppBar.OverflowAction(
                                title = stringResource(TLMR.strings.pref_source_related_mangas),
                                onClick = onClickRelatedAnimes,
                            ),
                        )
                    }
                    // KMK <--
                    if (onClickSettings != null) {
                        add(
                            AppBar.OverflowAction(
                                title = stringResource(AYMR.strings.settings),
                                onClick = onClickSettings,
                            ),
                        )
                    }
                }

                if (overflowActions.isNotEmpty()) {
                    var showMenu by remember { mutableStateOf(false) }
                    Box {
                        EntryGlassOrbButton(
                            orbAlphaProvider = orbAlphaProvider,
                            showOrbBackdrop = showOrbs,
                            tooltip = stringResource(MR.strings.action_menu_overflow_description),
                            onClick = { showMenu = !showMenu },
                        ) {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.MoreVert,
                                contentDescription = stringResource(MR.strings.action_menu_overflow_description),
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                        ) {
                            overflowActions.forEach { overflow ->
                                val itemInteraction = remember { MutableInteractionSource() }
                                DropdownMenuItem(
                                    onClick = {
                                        haptics.lightImpact()
                                        overflow.onClick()
                                        showMenu = false
                                    },
                                    text = {
                                        Text(
                                            text = overflow.title,
                                            style = AppleTypography.callout,
                                        )
                                    },
                                    interactionSource = itemInteraction,
                                    modifier = Modifier.applePressable(
                                        pressedScale = 0.97f,
                                        interactionSource = itemInteraction,
                                    ),
                                )
                            }
                        }
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent,
            ),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntryGlassOrbButton(
    orbAlphaProvider: () -> Float,
    showOrbBackdrop: Boolean,
    onClick: () -> Unit,
    tooltip: String? = null,
    content: @Composable () -> Unit,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    val buttonContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable(
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        haptics.lightImpact()
                        onClick()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .applePressable(
                        pressedScale = 0.90f,
                        interactionSource = interactionSource,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (showOrbBackdrop) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer { alpha = orbAlphaProvider() }
                            .appleGlass(
                                tier = AppleGlassTier.Capsule,
                                shape = AppleShapes.Capsule,
                            ),
                    )
                }
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                    content()
                }
            }
        }
    }

    if (tooltip != null) {
        TooltipBox(
            positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
            tooltip = { PlainTooltip { Text(tooltip) } },
            state = rememberTooltipState(),
            focusable = false,
        ) {
            buttonContent()
        }
    } else {
        buttonContent()
    }
}
