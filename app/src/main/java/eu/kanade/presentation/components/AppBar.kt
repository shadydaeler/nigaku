package eu.kanade.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.drop
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.automirrored.ArrowLeft
import mihon.icons.phosphor.regular.DotsThreeVertical
import mihon.icons.phosphor.regular.MagnifyingGlass
import mihon.icons.phosphor.regular.X
import mihon.icons.phosphor.regular.XCircle
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.Pill
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.clearFocusOnSoftKeyboardHide
import tachiyomi.presentation.core.util.runOnEnterKeyPressed
import tachiyomi.presentation.core.util.secondaryItemAlpha
import tachiyomi.presentation.core.util.showSoftKeyboard
import kotlin.math.roundToInt

@Composable
fun AppBar(
    title: String?,

    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    // Text
    subtitle: String? = null,
    // Up button
    navigateUp: (() -> Unit)? = null,
    navigationIcon: ImageVector? = null,
    // Menu
    actions: @Composable RowScope.() -> Unit = {},
    // Action mode
    actionModeCounter: Int = 0,
    onCancelActionMode: () -> Unit = {},
    actionModeActions: @Composable RowScope.() -> Unit = {},

    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    val isActionMode by remember(actionModeCounter) {
        derivedStateOf { actionModeCounter > 0 }
    }

    AppBar(
        modifier = modifier,
        backgroundColor = backgroundColor,
        titleContent = {
            if (isActionMode) {
                AppBarTitle(actionModeCounter.toString())
            } else {
                AppBarTitle(title, subtitle = subtitle)
            }
        },
        navigateUp = navigateUp,
        navigationIcon = navigationIcon,
        actions = {
            if (isActionMode) {
                actionModeActions()
            } else {
                actions()
            }
        },
        isActionMode = isActionMode,
        onCancelActionMode = onCancelActionMode,
        scrollBehavior = scrollBehavior,
    )
}

@Composable
fun AppBar(
    // Title
    titleContent: @Composable () -> Unit,

    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    // Up button
    navigateUp: (() -> Unit)? = null,
    navigationIcon: ImageVector? = null,
    // Menu
    actions: @Composable RowScope.() -> Unit = {},
    // Action mode
    isActionMode: Boolean = false,
    onCancelActionMode: () -> Unit = {},

    scrollBehavior: TopAppBarScrollBehavior? = null,
    borderEnabled: Boolean = false,
) {
    val haptics = currentAppleHaptics()
    val useGlass = backgroundColor == null
    val resolvedContainerColor = backgroundColor ?: Color.Transparent
    val barModifier = if (useGlass) {
        modifier.appleGlass(
            tier = AppleGlassTier.Bar,
            shape = RectangleShape,
            borderEnabled = borderEnabled,
        )
    } else {
        modifier
    }

    Column(
        modifier = barModifier,
    ) {
        TopAppBar(
            navigationIcon = {
                if (isActionMode) {
                    val interactionSource = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = {
                            haptics.lightImpact()
                            onCancelActionMode()
                        },
                        interactionSource = interactionSource,
                        modifier = Modifier
                            .clip(AppleShapes.Capsule)
                            .applePressable(pressedScale = 0.90f, interactionSource = interactionSource),
                    ) {
                        Icon(
                            imageVector = Phosphor.Regular.X,
                            contentDescription = stringResource(MR.strings.action_cancel),
                        )
                    }
                } else {
                    navigateUp?.let { onUp ->
                        val interactionSource = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = {
                                haptics.lightImpact()
                                onUp()
                            },
                            interactionSource = interactionSource,
                            modifier = Modifier
                                .clip(AppleShapes.Capsule)
                                .applePressable(pressedScale = 0.90f, interactionSource = interactionSource),
                        ) {
                            UpIcon(navigationIcon = navigationIcon)
                        }
                    }
                }
            },
            title = {
                ProvideTextStyle(value = AppleTypography.headline) {
                    titleContent()
                }
            },
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = resolvedContainerColor,
                scrolledContainerColor = resolvedContainerColor,
            ),
            scrollBehavior = scrollBehavior,
        )
    }
}

@Composable
internal fun Modifier.topLevelToolbar(
    scrollBehavior: TopAppBarScrollBehavior?,
    isSearchActive: Boolean = false,
): Modifier {
    val hasScrolled by remember(scrollBehavior) {
        derivedStateOf { (scrollBehavior?.state?.contentOffset ?: 0f) < -4f }
    }
    val bar = if (isSearchActive || hasScrolled) {
        appleGlass(
            tier = AppleGlassTier.Bar,
            shape = RectangleShape,
            borderEnabled = false,
        )
    } else {
        this
    }
    return bar.fillMaxWidth().windowInsetsPadding(TopAppBarDefaults.windowInsets)
}

@Composable
internal fun TopLevelTitleRow(
    title: String,
    navigateUp: (() -> Unit)?,
    onSearch: (() -> Unit)?,
    modifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
    count: Int? = null,
    actions: @Composable RowScope.() -> Unit,
) {
    val haptics = currentAppleHaptics()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(start = if (navigateUp != null) 4.dp else 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (navigateUp != null) {
            val upInteraction = remember { MutableInteractionSource() }
            IconButton(
                onClick = {
                    haptics.lightImpact()
                    navigateUp()
                },
                interactionSource = upInteraction,
                modifier = Modifier
                    .clip(AppleShapes.Capsule)
                    .applePressable(pressedScale = 0.90f, interactionSource = upInteraction),
            ) {
                UpIcon()
            }
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .then(titleModifier),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = AppleTypography.title2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (count != null) {
                CountPill(
                    count = count,
                    style = AppleTypography.caption1,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onSearch != null) {
                AppBarActions(
                    listOf(
                        AppBar.Action(
                            title = stringResource(MR.strings.action_search),
                            icon = Phosphor.Regular.MagnifyingGlass,
                            onClick = onSearch,
                        ),
                    ),
                )
            }
            actions()
        }
    }
}

@Composable
fun AppBarTitle(
    title: String?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    count: Int = 0,
) {
    if (count > 0) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title.orEmpty(),
                style = AppleTypography.headline,
                maxLines = 1,
                modifier = Modifier.weight(1f, false),
                overflow = TextOverflow.Ellipsis,
            )
            CountPill(
                count = count,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
    } else {
        Column(modifier = modifier) {
            title?.let {
                Text(
                    text = it,
                    style = AppleTypography.headline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            subtitle?.let {
                Text(
                    text = it,
                    style = AppleTypography.footnote,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.basicMarquee(
                        repeatDelayMillis = 2_000,
                    ),
                )
            }
        }
    }
}

@Composable
fun AppBarActions(
    actions: List<AppBar.AppBarAction>,
) {
    var showMenu by remember { mutableStateOf(false) }
    val haptics = currentAppleHaptics()

    actions.forEach { action ->
        when (action) {
            is AppBar.Action -> {
                val interactionSource = remember { MutableInteractionSource() }
                TooltipBox(
                    positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                    tooltip = {
                        PlainTooltip {
                            Text(action.title)
                        }
                    },
                    state = rememberTooltipState(),
                    focusable = false,
                ) {
                    IconButton(
                        onClick = {
                            haptics.lightImpact()
                            action.onClick()
                        },
                        enabled = action.enabled,
                        interactionSource = interactionSource,
                        modifier = Modifier
                            .clip(AppleShapes.Capsule)
                            .applePressable(
                                pressedScale = 0.90f,
                                enabled = action.enabled,
                                interactionSource = interactionSource,
                            ),
                    ) {
                        Icon(
                            imageVector = action.icon,
                            tint = action.iconTint ?: LocalContentColor.current,
                            contentDescription = action.title,
                        )
                    }
                }
            }

            is AppBar.ActionCompose -> {
                action.content()
            }

            is AppBar.OverflowAction -> Unit
        }
    }

    val overflowActions = actions.filterIsInstance<AppBar.OverflowAction>()
    if (overflowActions.isNotEmpty()) {
        val overflowInteractionSource = remember { MutableInteractionSource() }
        TooltipBox(
            positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
            tooltip = {
                PlainTooltip {
                    Text(stringResource(MR.strings.action_menu_overflow_description))
                }
            },
            state = rememberTooltipState(),
            focusable = false,
        ) {
            IconButton(
                onClick = {
                    haptics.lightImpact()
                    showMenu = !showMenu
                },
                interactionSource = overflowInteractionSource,
                modifier = Modifier
                    .clip(AppleShapes.Capsule)
                    .applePressable(
                        pressedScale = 0.90f,
                        interactionSource = overflowInteractionSource,
                    ),
            ) {
                Icon(
                    Phosphor.Regular.DotsThreeVertical,
                    contentDescription = stringResource(
                        MR.strings.action_menu_overflow_description,
                    ),
                )
            }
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

/**
 * @param searchEnabled Set to false if you don't want to show search action.
 * @param searchQuery If null, use normal toolbar.
 * @param placeholderText If null, [MR.strings.action_search_hint] is used.
 */
@Composable
fun SearchToolbar(
    searchQuery: String?,
    onChangeSearchQuery: (String?) -> Unit,
    modifier: Modifier = Modifier,
    titleContent: @Composable () -> Unit = {},
    navigateUp: (() -> Unit)? = null,
    searchEnabled: Boolean = true,
    placeholderText: String? = null,
    onSearch: (String) -> Unit = {},
    onClickCloseSearch: () -> Unit = { onChangeSearchQuery(null) },
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    borderEnabled: Boolean = false,
) {
    val focusRequester = remember { FocusRequester() }
    val searchFieldState = rememberTextFieldState(searchQuery.orEmpty())
    val currentOnChangeSearchQuery by rememberUpdatedState(onChangeSearchQuery)
    val searchOpen by rememberUpdatedState(searchQuery != null)
    val haptics = currentAppleHaptics()

    LaunchedEffect(searchFieldState) {
        snapshotFlow { searchFieldState.text.toString() }
            .drop(1)
            .collect { if (searchOpen) currentOnChangeSearchQuery(it) }
    }
    LaunchedEffect(searchQuery) {
        when {
            searchQuery == null -> searchFieldState.clearText()

            searchQuery != searchFieldState.text.toString() -> {
                searchFieldState.setTextAndPlaceCursorAtEnd(searchQuery)
            }
        }
    }

    AppBar(
        modifier = modifier,
        titleContent = {
            if (searchQuery == null) {
                titleContent()
            } else {
                ApplePillSearchField(
                    searchQuery = searchQuery,
                    searchFieldState = searchFieldState,
                    focusRequester = focusRequester,
                    placeholderText = placeholderText,
                    onSearch = onSearch,
                    onClear = {
                        searchFieldState.clearText()
                        onChangeSearchQuery("")
                        focusRequester.requestFocus()
                    },
                    interactionSource = interactionSource,
                )
            }
        },
        navigateUp = if (searchQuery == null) navigateUp else onClickCloseSearch,
        actions = {
            key("search") {
                val onClick = {
                    haptics.lightImpact()
                    onChangeSearchQuery("")
                }

                if (searchEnabled && searchQuery == null) {
                    val searchInteraction = remember { MutableInteractionSource() }
                    TooltipBox(
                        positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                        tooltip = {
                            PlainTooltip {
                                Text(stringResource(MR.strings.action_search))
                            }
                        },
                        state = rememberTooltipState(),
                        focusable = false,
                    ) {
                        IconButton(
                            onClick = onClick,
                            interactionSource = searchInteraction,
                            modifier = Modifier
                                .clip(AppleShapes.Capsule)
                                .applePressable(
                                    pressedScale = 0.90f,
                                    interactionSource = searchInteraction,
                                ),
                        ) {
                            Icon(
                                Phosphor.Regular.MagnifyingGlass,
                                contentDescription = stringResource(MR.strings.action_search),
                            )
                        }
                    }
                }
            }

            key("actions") { actions() }
        },
        isActionMode = false,
        scrollBehavior = scrollBehavior,
        borderEnabled = borderEnabled,
    )
}

/**
 * Collapsible Apple-style large title top bar with centered compact glass title on scroll,
 * optional tabular count badge, silent title tap hook (no ripple for hidden gestures),
 * and integrated pill search toggle.
 */
@Composable
fun AppleLargeTopBar(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    subtitle: String? = null,
    onTitleClick: (() -> Unit)? = null,
    navigateUp: (() -> Unit)? = null,
    navigationIcon: ImageVector? = null,
    actions: @Composable RowScope.() -> Unit = {},
    searchQuery: String? = null,
    onChangeSearchQuery: ((String?) -> Unit)? = null,
    placeholderText: String? = null,
    onSearch: (String) -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
    collapsedFraction: Float? = null,
) {
    val accessibility = LocalAppleAccessibility.current
    val reduceMotion = accessibility.reduceMotion
    val haptics = currentAppleHaptics()
    val density = LocalDensity.current

    val largeSectionHeight = if (subtitle != null) 72.dp else 54.dp
    val largeSectionHeightPx = with(density) { largeSectionHeight.toPx() }
    if (scrollBehavior != null && !scrollBehavior.isPinned && collapsedFraction == null) {
        SideEffect {
            if (scrollBehavior.state.heightOffsetLimit != -largeSectionHeightPx) {
                scrollBehavior.state.heightOffsetLimit = -largeSectionHeightPx
            }
        }
    }

    val isSearchActive = searchQuery != null && onChangeSearchQuery != null
    val currentCollapsedFraction by rememberUpdatedState(collapsedFraction)
    val currentScrollBehavior by rememberUpdatedState(scrollBehavior)
    val searchTransitionFraction = animateFloatAsState(
        targetValue = if (isSearchActive) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.30f, damping = 1.0f),
        label = "appleLargeTopBarSearchFraction",
    )
    val readEffectiveFraction: () -> Float = remember {
        {
            val raw = (currentCollapsedFraction ?: currentScrollBehavior?.state?.collapsedFraction ?: 0f)
                .coerceIn(0f, 1f)
            maxOf(raw, searchTransitionFraction.value).coerceIn(0f, 1f)
        }
    }
    val showGlassBar by remember(isSearchActive) {
        derivedStateOf {
            isSearchActive || readEffectiveFraction() > 0.05f
        }
    }
    val showLargeTitle by remember(isSearchActive) {
        derivedStateOf {
            !isSearchActive && (1f - readEffectiveFraction()) > 0.01f
        }
    }

    val focusRequester = remember { FocusRequester() }
    val searchFieldState = rememberTextFieldState(searchQuery.orEmpty())
    val currentOnChangeSearchQuery by rememberUpdatedState(onChangeSearchQuery)
    val searchOpen by rememberUpdatedState(isSearchActive)
    val searchInteractionSource = remember { MutableInteractionSource() }

    LaunchedEffect(searchFieldState) {
        snapshotFlow { searchFieldState.text.toString() }
            .drop(1)
            .collect { if (searchOpen) currentOnChangeSearchQuery?.invoke(it) }
    }
    LaunchedEffect(searchQuery) {
        when {
            searchQuery == null -> searchFieldState.clearText()

            searchQuery != searchFieldState.text.toString() -> {
                searchFieldState.setTextAndPlaceCursorAtEnd(searchQuery)
            }
        }
    }

    val barModifier = if (showGlassBar) {
        modifier.appleGlass(
            tier = AppleGlassTier.Bar,
            shape = RectangleShape,
            borderEnabled = false,
        )
    } else {
        modifier
    }

    Column(
        modifier = barModifier
            .fillMaxWidth()
            .windowInsetsPadding(TopAppBarDefaults.windowInsets),
    ) {
        if (isSearchActive) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ApplePillSearchField(
                    searchQuery = searchQuery,
                    searchFieldState = searchFieldState,
                    focusRequester = focusRequester,
                    placeholderText = placeholderText,
                    onSearch = onSearch,
                    onClear = {
                        searchFieldState.clearText()
                        onChangeSearchQuery.invoke("")
                        focusRequester.requestFocus()
                    },
                    interactionSource = searchInteractionSource,
                    modifier = Modifier.weight(1f),
                )
                val cancelInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .clip(AppleShapes.Capsule)
                        .applePressable(pressedScale = 0.94f, interactionSource = cancelInteraction)
                        .clickable(
                            interactionSource = cancelInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = {
                                haptics.lightImpact()
                                onChangeSearchQuery.invoke(null)
                            },
                        )
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(MR.strings.action_cancel),
                        style = AppleTypography.callout.copy(fontWeight = FontWeight.Medium),
                        color = LocalAppleColors.current.accent,
                        maxLines = 1,
                    )
                }
            }
        } else {
            CenteredCompactBarRow(
                leading = {
                    if (navigateUp != null) {
                        val upInteraction = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = {
                                haptics.lightImpact()
                                navigateUp()
                            },
                            interactionSource = upInteraction,
                            modifier = Modifier
                                .clip(AppleShapes.Capsule)
                                .applePressable(pressedScale = 0.90f, interactionSource = upInteraction),
                        ) {
                            UpIcon(navigationIcon = navigationIcon)
                        }
                    }
                },
                center = {
                    Row(
                        modifier = Modifier.graphicsLayer {
                            alpha = ((readEffectiveFraction() - 0.55f) / 0.45f).coerceIn(0f, 1f)
                        },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = title,
                            style = AppleTypography.headline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (count != null && count > 0) {
                            CountPill(
                                count = count,
                                modifier = Modifier.padding(start = 6.dp),
                            )
                        }
                    }
                },
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onChangeSearchQuery != null) {
                            val searchBtnInteraction = remember { MutableInteractionSource() }
                            IconButton(
                                onClick = {
                                    haptics.lightImpact()
                                    onChangeSearchQuery("")
                                },
                                interactionSource = searchBtnInteraction,
                                modifier = Modifier
                                    .clip(AppleShapes.Capsule)
                                    .applePressable(pressedScale = 0.90f, interactionSource = searchBtnInteraction),
                            ) {
                                Icon(
                                    imageVector = Phosphor.Regular.MagnifyingGlass,
                                    contentDescription = stringResource(MR.strings.action_search),
                                )
                            }
                        }
                        actions()
                    }
                },
            )
        }

        if (showLargeTitle) {
            val titleClickModifier = if (onTitleClick != null) {
                Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onTitleClick,
                )
            } else {
                Modifier
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .layout { measurable, constraints ->
                        val progress = (1f - readEffectiveFraction()).coerceIn(0f, 1f)
                        val targetHeight = (largeSectionHeightPx * progress).roundToInt().coerceAtLeast(0)
                        val placeable = measurable.measure(constraints.copy(minHeight = 0))
                        layout(placeable.width, targetHeight) {
                            placeable.placeRelative(0, targetHeight - placeable.height)
                        }
                    }
                    .clipToBounds()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.BottomStart,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .graphicsLayer {
                            val largeTitleProgress = (1f - readEffectiveFraction()).coerceIn(0f, 1f)
                            alpha = largeTitleProgress
                            translationY = (1f - largeTitleProgress) * -12.dp.toPx()
                        },
                ) {
                    Row(
                        modifier = titleClickModifier,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = title,
                            style = AppleTypography.largeTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (count != null && count > 0) {
                            CountPill(
                                count = count,
                                style = AppleTypography.subheadline,
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                    }
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = AppleTypography.footnote,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CenteredCompactBarRow(
    leading: @Composable () -> Unit,
    center: @Composable () -> Unit,
    trailing: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(horizontal = 4.dp),
        content = {
            Box(contentAlignment = Alignment.CenterStart) { leading() }
            Box(contentAlignment = Alignment.Center) { center() }
            Box(contentAlignment = Alignment.CenterEnd) { trailing() }
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val leadingPlaceable = measurables[0].measure(loose)
        val trailingPlaceable = measurables[2].measure(loose)
        val availableCenterWidth = (constraints.maxWidth - leadingPlaceable.width - trailingPlaceable.width - 16)
            .coerceAtLeast(0)
        val centerPlaceable = measurables[1].measure(
            Constraints(
                minWidth = 0,
                maxWidth = availableCenterWidth,
                minHeight = 0,
                maxHeight = loose.maxHeight,
            ),
        )
        val height = maxOf(
            52.dp.roundToPx(),
            leadingPlaceable.height,
            centerPlaceable.height,
            trailingPlaceable.height,
        )
        val totalWidth = constraints.maxWidth
        val idealCenterX = (totalWidth - centerPlaceable.width) / 2
        val minCenterX = leadingPlaceable.width + 8
        val maxCenterX = (totalWidth - trailingPlaceable.width - centerPlaceable.width - 8).coerceAtLeast(minCenterX)
        val centerX = idealCenterX.coerceIn(minCenterX, maxCenterX)

        layout(totalWidth, height) {
            leadingPlaceable.placeRelative(0, (height - leadingPlaceable.height) / 2)
            centerPlaceable.placeRelative(centerX, (height - centerPlaceable.height) / 2)
            trailingPlaceable.placeRelative(
                totalWidth - trailingPlaceable.width,
                (height - trailingPlaceable.height) / 2,
            )
        }
    }
}

@Composable
private fun ApplePillSearchField(
    searchQuery: String,
    searchFieldState: TextFieldState,
    focusRequester: FocusRequester,
    placeholderText: String?,
    onSearch: (String) -> Unit,
    onClear: () -> Unit,
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val haptics = currentAppleHaptics()
    val isDark = isSystemInDarkTheme()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val containerColor = if (appleColors.isDark == isDark) {
        appleColors.tertiaryGroupedBackground.copy(alpha = 0.88f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)
    }
    val borderWidth = if (accessibility.increaseContrast) 1.dp else 0.5.dp
    val borderColor = appleColors.separator.copy(
        alpha = if (accessibility.increaseContrast) 0.85f else 0.35f,
    )

    val searchAndClearFocus: () -> Unit = f@{
        val query = searchFieldState.text.toString()
        if (query.isBlank()) return@f
        onSearch(query)
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 38.dp)
            .clip(AppleShapes.Capsule)
            .background(color = containerColor, shape = AppleShapes.Capsule)
            .border(width = borderWidth, color = borderColor, shape = AppleShapes.Capsule)
            .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Phosphor.Regular.MagnifyingGlass,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        BasicTextField(
            state = searchFieldState,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .runOnEnterKeyPressed(action = searchAndClearFocus)
                .showSoftKeyboard(remember { searchQuery.isEmpty() })
                .clearFocusOnSoftKeyboardHide(),
            textStyle = AppleTypography.callout.copy(
                color = MaterialTheme.colorScheme.onSurface,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = { searchAndClearFocus() },
            lineLimits = TextFieldLineLimits.SingleLine,
            cursorBrush = SolidColor(appleColors.accent),
            interactionSource = interactionSource,
            decorator = TextFieldDefaults.decorator(
                state = searchFieldState,
                enabled = true,
                lineLimits = TextFieldLineLimits.SingleLine,
                outputTransformation = null,
                interactionSource = interactionSource,
                placeholder = {
                    Text(
                        modifier = Modifier.secondaryItemAlpha(),
                        text = placeholderText ?: stringResource(MR.strings.action_search_hint),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = AppleTypography.callout,
                    )
                },
                contentPadding = PaddingValues(vertical = 2.dp),
                container = {},
            ),
        )
        AnimatedVisibility(
            visible = searchQuery.isNotEmpty(),
            enter = fadeIn(animationSpec = tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs)),
            exit = fadeOut(animationSpec = tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs)),
        ) {
            val clearInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(28.dp)
                    .clip(AppleShapes.Capsule)
                    .applePressable(pressedScale = 0.88f, interactionSource = clearInteraction)
                    .clickable(
                        interactionSource = clearInteraction,
                        indication = null,
                        role = Role.Button,
                        onClick = {
                            haptics.lightImpact()
                            onClear()
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Phosphor.Regular.XCircle,
                    contentDescription = stringResource(MR.strings.action_reset),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun CountPill(
    count: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = AppleTypography.footnote,
) {
    val appleColors = LocalAppleColors.current
    val isDark = isSystemInDarkTheme()
    val pillColor = if (isDark) {
        Color.White.copy(alpha = 0.14f)
    } else {
        appleColors.separator.copy(alpha = 0.16f)
    }
    Pill(
        text = "$count",
        modifier = modifier,
        color = pillColor,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        style = style.tabular(),
    )
}

@Composable
fun UpIcon(
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector? = null,
) {
    val icon = navigationIcon
        ?: Phosphor.AutoMirrored.ArrowLeft
    Icon(
        imageVector = icon,
        contentDescription = stringResource(MR.strings.action_bar_up_description),
        modifier = modifier,
    )
}

sealed interface AppBar {
    sealed interface AppBarAction

    data class Action(
        val title: String,
        val icon: ImageVector,
        val iconTint: Color? = null,
        val onClick: () -> Unit,
        val enabled: Boolean = true,
    ) : AppBarAction

    // KMK -->
    data class ActionCompose(
        val title: String,
        val content: @Composable () -> Unit,
    ) : AppBarAction
    // KMK <--

    data class OverflowAction(
        val title: String,
        val onClick: () -> Unit,
    ) : AppBarAction
}
