package eu.kanade.presentation.track.anime

import android.content.ClipData
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.toLowerCase
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.presentation.entries.components.ItemCover
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import eu.kanade.tachiyomi.data.track.model.AnimeTrackSearch
import eu.kanade.tachiyomi.util.system.openInBrowser
import kotlinx.coroutines.launch
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ArrowBack
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.Search
import mihon.icons.materialsymbols.rounded.VisibilityOff
import mihon.icons.materialsymbols.roundedfilled.CheckCircle
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.plus
import tachiyomi.presentation.core.util.runOnEnterKeyPressed
import tachiyomi.presentation.core.util.secondaryItemAlpha

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimeTrackerSearch(
    state: TextFieldState,
    onDispatchQuery: () -> Unit,
    queryResult: Result<List<AnimeTrackSearch>>?,
    selected: AnimeTrackSearch?,
    onSelectedChange: (AnimeTrackSearch) -> Unit,
    onConfirmSelection: (private: Boolean) -> Unit,
    onDismissRequest: () -> Unit,
    supportsPrivateTracking: Boolean,
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val appleColors = LocalAppleColors.current
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val haptics = currentAppleHaptics()

    val dispatchQueryAndClearFocus: () -> Unit = {
        onDispatchQuery()
        focusManager.clearFocus()
    }

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = {
            Column(
                modifier = Modifier.appleGlass(
                    tier = AppleGlassTier.Bar,
                    shape = RectangleShape,
                ),
            ) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    ),
                    navigationIcon = {
                        val backInteraction = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = {
                                haptics.lightImpact()
                                onDismissRequest()
                            },
                            interactionSource = backInteraction,
                            modifier = Modifier
                                .clip(AppleShapes.Capsule)
                                .applePressable(pressedScale = 0.90f, interactionSource = backInteraction),
                        ) {
                            Icon(
                                imageVector = MaterialSymbols.AutoMirroredRounded.ArrowBack,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    },
                    title = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 38.dp)
                                .clip(AppleShapes.Capsule)
                                .background(appleColors.tertiaryGroupedBackground, AppleShapes.Capsule)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            BasicTextField(
                                state = state,
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(focusRequester)
                                    .runOnEnterKeyPressed(action = dispatchQueryAndClearFocus),
                                textStyle = AppleTypography.callout
                                    .copy(color = MaterialTheme.colorScheme.onSurface),
                                lineLimits = TextFieldLineLimits.SingleLine,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                onKeyboardAction = { dispatchQueryAndClearFocus() },
                                cursorBrush = SolidColor(appleColors.accent),
                                decorator = {
                                    if (state.text.isEmpty()) {
                                        Text(
                                            text = stringResource(MR.strings.action_search_hint),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = AppleTypography.callout,
                                        )
                                    }
                                    it()
                                },
                            )
                        }
                    },
                    actions = {
                        if (state.text.isNotEmpty()) {
                            val clearInteraction = remember { MutableInteractionSource() }
                            IconButton(
                                onClick = {
                                    haptics.lightImpact()
                                    state.clearText()
                                    focusRequester.requestFocus()
                                },
                                interactionSource = clearInteraction,
                                modifier = Modifier
                                    .clip(AppleShapes.Capsule)
                                    .applePressable(pressedScale = 0.90f, interactionSource = clearInteraction),
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Close,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    },
                )
                AppleInsetDivider(startIndent = 0.dp)
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = selected != null,
                enter = if (reduceMotion) {
                    fadeIn(tween(AppleMotion.ReducedMotionFadeDurationMs))
                } else {
                    fadeIn(tween(150)) + slideInVertically(
                        animationSpec = appleSpring<IntOffset>(response = 0.30f, damping = 0.85f),
                        initialOffsetY = { it / 2 },
                    )
                },
                exit = if (reduceMotion) {
                    fadeOut(tween(AppleMotion.ReducedMotionFadeDurationMs))
                } else {
                    slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(tween(120))
                },
            ) {
                Box(
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .appleGlass(
                                tier = AppleGlassTier.Bar,
                                shape = AppleShapes.Large,
                            )
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ApplePillButton(
                            onClick = { onConfirmSelection(false) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(text = stringResource(MR.strings.action_track))
                        }
                        if (supportsPrivateTracking) {
                            ApplePillButton(
                                onClick = { onConfirmSelection(true) },
                                containerColor = appleColors.tertiaryGroupedBackground,
                                contentColor = appleColors.accent,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.VisibilityOff,
                                    contentDescription = stringResource(MR.strings.action_toggle_private_on),
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        if (queryResult == null) {
            LoadingScreen(modifier = Modifier.padding(innerPadding))
        } else {
            val availableTracks = queryResult.getOrNull()
            if (availableTracks != null) {
                if (availableTracks.isEmpty()) {
                    EmptyScreen(
                        modifier = Modifier.padding(innerPadding),
                        stringRes = MR.strings.no_results_found,
                    )
                } else {
                    ScrollbarLazyColumn(
                        contentPadding = innerPadding + PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(
                            items = availableTracks,
                            key = { it.hashCode() },
                        ) {
                            SearchResultItem(
                                trackSearch = it,
                                selected = it == selected,
                                onClick = { onSelectedChange(it) },
                            )
                        }
                    }
                }
            } else {
                EmptyScreen(
                    modifier = Modifier.padding(innerPadding),
                    message = queryResult.exceptionOrNull()?.message
                        ?: stringResource(MR.strings.unknown_error),
                )
            }
        }
    }
}

@Composable
private fun SearchResultItem(
    trackSearch: AnimeTrackSearch,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard: Clipboard = LocalClipboard.current
    val focusManager = LocalFocusManager.current
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    val type = trackSearch.publishing_type.toLowerCase(Locale.current).capitalize(Locale.current)
    val status = trackSearch.publishing_status.toLowerCase(Locale.current).capitalize(Locale.current)
    val description = trackSearch.summary.trim()
    val borderColor = if (selected) appleColors.accent else Color.Transparent
    var dropDownMenuExpanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val interactionSource = remember { MutableInteractionSource() }

    AppleGroupedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .applePressable(pressedScale = 0.98f, interactionSource = interactionSource)
            .border(
                width = 2.dp,
                color = borderColor,
                shape = AppleShapes.Medium,
            ),
        shape = AppleShapes.Medium,
        containerColor = appleColors.secondaryGroupedBackground,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onLongClick = {
                        haptics.contextClick()
                        dropDownMenuExpanded = true
                    },
                    onClick = {
                        haptics.segmentTick()
                        focusManager.clearFocus()
                        onClick()
                    },
                )
                .padding(12.dp),
        ) {
            if (selected) {
                Icon(
                    imageVector = MaterialSymbols.RoundedFilled.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.TopEnd),
                    tint = appleColors.accent,
                )
            }
            Column {
                Row {
                    ItemCover.Book(
                        data = trackSearch.cover_url,
                        modifier = Modifier.height(96.dp),
                        shape = AppleShapes.Small,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = trackSearch.title,
                            modifier = Modifier.padding(end = 28.dp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            style = AppleTypography.headline,
                        )
                        SearchResultItemDropDownMenu(
                            expanded = dropDownMenuExpanded,
                            onCollapseMenu = { dropDownMenuExpanded = false },
                            onCopyName = {
                                scope.launch {
                                    val clipEntry = ClipData.newPlainText(
                                        trackSearch.title,
                                        trackSearch.title,
                                    ).toClipEntry()
                                    clipboard.setClipEntry(clipEntry)
                                }
                            },
                            onOpenInBrowser = {
                                val url = trackSearch.tracking_url
                                if (url.isNotBlank()) {
                                    context.openInBrowser(url)
                                }
                            },
                        )
                        if (trackSearch.authors.isNotEmpty() || trackSearch.artists.isNotEmpty()) {
                            Text(
                                text = (trackSearch.authors + trackSearch.artists).distinct().joinToString(),
                                modifier = Modifier.secondaryItemAlpha(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = AppleTypography.footnote,
                            )
                        }
                        if (type.isNotBlank()) {
                            SearchResultItemDetails(
                                title = stringResource(MR.strings.track_type),
                                text = type,
                            )
                        }
                        if (trackSearch.start_date.isNotBlank()) {
                            SearchResultItemDetails(
                                title = stringResource(MR.strings.label_started),
                                text = trackSearch.start_date,
                            )
                        }
                        if (status.isNotBlank()) {
                            SearchResultItemDetails(
                                title = stringResource(MR.strings.track_status),
                                text = status,
                            )
                        }
                        if (trackSearch.score != -1.0) {
                            SearchResultItemDetails(
                                title = stringResource(MR.strings.score),
                                text = trackSearch.score.toString(),
                            )
                        }
                    }
                }
                if (description.isNotBlank()) {
                    Text(
                        text = description,
                        modifier = Modifier
                            .paddingFromBaseline(top = 22.dp)
                            .secondaryItemAlpha(),
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        style = AppleTypography.footnote,
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultItemDropDownMenu(
    expanded: Boolean,
    onCollapseMenu: () -> Unit,
    onCopyName: () -> Unit,
    onOpenInBrowser: () -> Unit,
) {
    val haptics = currentAppleHaptics()
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onCollapseMenu,
    ) {
        val copyInteraction = remember { MutableInteractionSource() }
        DropdownMenuItem(
            text = {
                Text(
                    text = stringResource(MR.strings.action_copy_to_clipboard),
                    style = AppleTypography.callout,
                )
            },
            onClick = {
                haptics.lightImpact()
                onCopyName()
                onCollapseMenu()
            },
            interactionSource = copyInteraction,
            modifier = Modifier.applePressable(pressedScale = 0.97f, interactionSource = copyInteraction),
        )
        val browserInteraction = remember { MutableInteractionSource() }
        DropdownMenuItem(
            text = {
                Text(
                    text = stringResource(MR.strings.action_open_in_browser),
                    style = AppleTypography.callout,
                )
            },
            onClick = {
                haptics.lightImpact()
                onOpenInBrowser()
                onCollapseMenu()
            },
            interactionSource = browserInteraction,
            modifier = Modifier.applePressable(pressedScale = 0.97f, interactionSource = browserInteraction),
        )
    }
}

@Composable
private fun SearchResultItemDetails(
    title: String,
    text: String,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.extraSmall)) {
        Text(
            text = title,
            maxLines = 1,
            style = AppleTypography.caption1.copy(fontWeight = FontWeight.SemiBold),
        )
        Text(
            text = text,
            modifier = Modifier
                .weight(1f)
                .secondaryItemAlpha(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = AppleTypography.footnote.tabular(),
        )
    }
}

@PreviewLightDark
@Composable
private fun TrackerSearchPreviews(
    @PreviewParameter(AnimeTrackerSearchPreviewProvider::class)
    content: @Composable () -> Unit,
) {
    TachiyomiPreviewTheme {
        Surface {
            content()
        }
    }
}
