package eu.kanade.presentation.track.manga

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import eu.kanade.tachiyomi.data.track.model.MangaTrackSearch
import eu.kanade.tachiyomi.util.system.openInBrowser
import kotlinx.coroutines.launch
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ArrowBack
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.Search
import mihon.icons.materialsymbols.rounded.VisibilityOff
import mihon.icons.materialsymbols.roundedfilled.CheckCircle
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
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

@Composable
fun MangaTrackerSearch(
    state: TextFieldState,
    onDispatchQuery: () -> Unit,
    queryResult: Result<List<MangaTrackSearch>>?,
    selected: MangaTrackSearch?,
    onSelectedChange: (MangaTrackSearch) -> Unit,
    onConfirmSelection: (private: Boolean) -> Unit,
    onDismissRequest: () -> Unit,
    supportsPrivateTracking: Boolean,
) {
    val appleColors = LocalAppleColors.current
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val haptics = currentAppleHaptics()
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val dispatchQueryAndClearFocus: () -> Unit = {
        onDispatchQuery()
        focusManager.clearFocus()
    }
    val searchFieldBg = if (appleColors.isDark) {
        appleColors.tertiaryGroupedBackground
    } else {
        appleColors.groupedBackground
    }

    Scaffold(
        containerColor = appleColors.secondaryGroupedBackground,
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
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
                            contentDescription = stringResource(MR.strings.action_close),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                            .clip(AppleShapes.Capsule)
                            .background(searchFieldBg, AppleShapes.Capsule)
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
                            textStyle = AppleTypography.body.copy(color = MaterialTheme.colorScheme.onSurface),
                            lineLimits = TextFieldLineLimits.SingleLine,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            onKeyboardAction = { dispatchQueryAndClearFocus() },
                            cursorBrush = SolidColor(appleColors.accent),
                            decorator = { innerTextField ->
                                if (state.text.isEmpty()) {
                                    Text(
                                        text = stringResource(MR.strings.action_search_hint),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = AppleTypography.body,
                                    )
                                }
                                innerTextField()
                            },
                        )
                        if (state.text.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    haptics.lightImpact()
                                    state.clearText()
                                    focusRequester.requestFocus()
                                },
                                modifier = Modifier.size(24.dp),
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Close,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
                AppleInsetDivider(startIndent = 0.dp)
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = selected != null,
                enter = if (reduceMotion) {
                    fadeIn(tween(AppleMotion.ReducedMotionFadeDurationMs))
                } else {
                    fadeIn(appleSpring(0.30f, 1.0f)) +
                        slideInVertically(appleSpring<IntOffset>(0.30f, 0.85f)) { it / 2 }
                },
                exit = if (reduceMotion) {
                    fadeOut(tween(AppleMotion.ReducedMotionFadeDurationMs))
                } else {
                    slideOutVertically(appleSpring<IntOffset>(0.25f, 1.0f)) { it / 2 } +
                        fadeOut(tween(150))
                },
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ApplePillButton(
                        onClick = {
                            haptics.confirm()
                            onConfirmSelection(false)
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = stringResource(MR.strings.action_track),
                            style = AppleTypography.headline,
                        )
                    }
                    if (supportsPrivateTracking) {
                        ApplePillButton(
                            onClick = {
                                haptics.confirm()
                                onConfirmSelection(true)
                            },
                            containerColor = searchFieldBg,
                            contentColor = appleColors.accent,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.VisibilityOff,
                                contentDescription = stringResource(MR.strings.action_toggle_private_on),
                                modifier = Modifier.size(20.dp),
                            )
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
    trackSearch: MangaTrackSearch,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard: Clipboard = LocalClipboard.current
    val focusManager = LocalFocusManager.current
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    val type = trackSearch.publishing_type.toLowerCase(Locale.current).capitalize(Locale.current)
    val status = trackSearch.publishing_status.toLowerCase(Locale.current).capitalize(Locale.current)
    val description = trackSearch.summary.trim()
    val cardColor = if (appleColors.isDark) {
        appleColors.tertiaryGroupedBackground
    } else {
        appleColors.groupedBackground
    }
    val borderColor = if (selected) appleColors.accent else appleColors.separator.copy(alpha = 0.5f)
    val borderWidth = if (selected) 2.dp else 0.5.dp
    var dropDownMenuExpanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AppleGroupedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .applePressable(
                pressedScale = 0.98f,
                interactionSource = interactionSource,
            )
            .border(
                width = borderWidth,
                color = borderColor,
                shape = AppleShapes.Medium,
            )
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
            ),
        shape = AppleShapes.Medium,
        containerColor = cardColor,
    ) {
        Box(modifier = Modifier.padding(12.dp)) {
            if (selected) {
                Icon(
                    imageVector = MaterialSymbols.RoundedFilled.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp),
                    tint = appleColors.accent,
                )
            }
            Column {
                Row {
                    ItemCover.Book(
                        data = trackSearch.cover_url,
                        shape = AppleShapes.Small,
                        modifier = Modifier.height(96.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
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
                            .paddingFromBaseline(top = 20.dp)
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
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onCollapseMenu,
    ) {
        DropdownMenuItem(
            text = { Text(stringResource(MR.strings.action_copy_to_clipboard)) },
            onClick = {
                onCopyName()
                onCollapseMenu()
            },
        )
        DropdownMenuItem(
            text = { Text(stringResource(MR.strings.action_open_in_browser)) },
            onClick = {
                onOpenInBrowser()
            },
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
            style = AppleTypography.caption1.tabular(),
        )
    }
}

@PreviewLightDark
@Composable
private fun TrackerSearchPreviews(
    @PreviewParameter(MangaTrackerSearchPreviewProvider::class)
    content: @Composable () -> Unit,
) {
    TachiyomiPreviewTheme {
        Surface {
            content()
        }
    }
}
