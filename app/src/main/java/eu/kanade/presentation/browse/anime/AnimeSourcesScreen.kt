package eu.kanade.presentation.browse.anime

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.browse.BrowseGroupedRowContainer
import eu.kanade.presentation.browse.BrowseSpotlightSearchPill
import eu.kanade.presentation.browse.BrowseTintedCapsuleButton
import eu.kanade.presentation.browse.anime.components.BaseAnimeSourceItem
import eu.kanade.presentation.browse.rememberBrowseTabBottomPadding
import eu.kanade.tachiyomi.ui.browse.anime.source.AnimeSourcesViewModel
import eu.kanade.tachiyomi.ui.browse.anime.source.browse.BrowseAnimeSourceViewModel.Listing
import eu.kanade.tachiyomi.util.system.LocaleHelper
import kotlinx.collections.immutable.ImmutableList
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.PushPin
import mihon.icons.materialsymbols.roundedfilled.PushPin
import tachiyomi.domain.source.anime.model.AnimeSource
import tachiyomi.domain.source.anime.model.Pin
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.LabeledCheckbox
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.material.AlertDialogContent
import tachiyomi.presentation.core.components.material.SECONDARY_ALPHA
import tachiyomi.presentation.core.components.material.topSmallPaddingValues
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.plus
import tachiyomi.source.local.entries.anime.LocalAnimeSource

@Composable
fun AnimeSourcesScreen(
    state: AnimeSourcesViewModel.State,
    contentPadding: PaddingValues,
    onClickItem: (AnimeSource, Listing) -> Unit,
    onClickPin: (AnimeSource) -> Unit,
    onLongClickItem: (AnimeSource) -> Unit,
    onClickGlobalSearch: (() -> Unit)? = null,
) {
    val appleColors = LocalAppleColors.current
    val extraBottomPadding = rememberBrowseTabBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(appleColors.groupedBackground),
    ) {
        when {
            state.isLoading -> LoadingScreen(Modifier.padding(contentPadding))

            state.isEmpty -> EmptyScreen(
                stringRes = MR.strings.source_empty_screen,
                modifier = Modifier.padding(contentPadding),
            )

            else -> {
                ScrollbarLazyColumn(
                    contentPadding = contentPadding +
                        topSmallPaddingValues +
                        PaddingValues(bottom = extraBottomPadding),
                ) {
                    if (onClickGlobalSearch != null) {
                        item(key = "anime-sources-spotlight-search", contentType = "search") {
                            BrowseSpotlightSearchPill(
                                placeholder = stringResource(MR.strings.action_global_search),
                                onClick = onClickGlobalSearch,
                            )
                        }
                    }

                    itemsIndexed(
                        items = state.items,
                        contentType = { _, it ->
                            when (it) {
                                is AnimeSourceUiModel.Header -> "header"
                                is AnimeSourceUiModel.Item -> "item"
                            }
                        },
                        key = { _, it ->
                            when (it) {
                                is AnimeSourceUiModel.Header -> "header-${it.hashCode()}"
                                is AnimeSourceUiModel.Item -> "source-${it.source.key()}"
                            }
                        },
                    ) { index, model ->
                        when (model) {
                            is AnimeSourceUiModel.Header -> {
                                AnimeSourceHeader(
                                    modifier = Modifier.animateItem(),
                                    language = model.language,
                                    // SY -->
                                    isCategory = model.isCategory,
                                    // SY <--
                                )
                            }

                            is AnimeSourceUiModel.Item -> {
                                val prevIsItem = index > 0 && state.items[index - 1] is AnimeSourceUiModel.Item
                                val nextIsItem = index < state.items.lastIndex &&
                                    state.items[index + 1] is AnimeSourceUiModel.Item
                                BrowseGroupedRowContainer(
                                    isFirst = !prevIsItem,
                                    isLast = !nextIsItem,
                                    dividerStartIndent = 64.dp,
                                    modifier = Modifier.animateItem(),
                                ) {
                                    AnimeSourceItem(
                                        source = model.source,
                                        // SY -->
                                        showLatest = state.showLatest,
                                        showPin = state.showPin,
                                        // SY <--
                                        onClickItem = onClickItem,
                                        onLongClickItem = onLongClickItem,
                                        onClickPin = onClickPin,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimeSourceHeader(
    language: String,
    // SY -->
    isCategory: Boolean,
    // SY <--
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Text(
        // SY -->
        text = if (!isCategory) {
            LocaleHelper.getSourceDisplayName(language, context)
        } else {
            language
        },
        // SY <--
        modifier = modifier
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 14.dp,
                bottom = 8.dp,
            ),
        style = AppleTypography.title3,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun AnimeSourceItem(
    source: AnimeSource,
    // SY -->
    showLatest: Boolean,
    showPin: Boolean,
    // SY <--
    onClickItem: (AnimeSource, Listing) -> Unit,
    onLongClickItem: (AnimeSource) -> Unit,
    onClickPin: (AnimeSource) -> Unit,
    modifier: Modifier = Modifier,
) {
    BaseAnimeSourceItem(
        modifier = modifier,
        source = source,
        onClickItem = { onClickItem(source, Listing.Popular) },
        onLongClickItem = { onLongClickItem(source) },
        action = {
            if (source.supportsLatest && showLatest) {
                BrowseTintedCapsuleButton(
                    text = stringResource(MR.strings.latest),
                    onClick = { onClickItem(source, Listing.Latest) },
                )
            }
            // SY -->
            if (showPin) {
                AnimeSourcePinButton(
                    isPinned = Pin.Pinned in source.pin,
                    onClick = { onClickPin(source) },
                )
            }
            // SY <--
        },
    )
}

@Composable
private fun AnimeSourcePinButton(
    isPinned: Boolean,
    onClick: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val icon = if (isPinned) MaterialSymbols.RoundedFilled.PushPin else MaterialSymbols.Rounded.PushPin
    val tint = if (isPinned) {
        appleColors.accent
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = SECONDARY_ALPHA)
    }
    val description = if (isPinned) MR.strings.action_unpin else MR.strings.action_pin
    IconButton(
        onClick = {
            haptics.lightImpact()
            onClick()
        },
        interactionSource = interactionSource,
        modifier = Modifier
            .clip(AppleShapes.Capsule)
            .applePressable(pressedScale = 0.88f, interactionSource = interactionSource),
    ) {
        Icon(
            imageVector = icon,
            tint = tint,
            contentDescription = stringResource(description),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimeSourceOptionsDialog(
    source: AnimeSource,
    onClickPin: () -> Unit,
    onClickDisable: () -> Unit,
    onDismiss: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    BasicAlertDialog(onDismissRequest = onDismiss) {
        AlertDialogContent(
            title = {
                Text(text = source.visualName)
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    val textId = if (Pin.Pinned in source.pin) MR.strings.action_unpin else MR.strings.action_pin
                    Text(
                        text = stringResource(textId),
                        style = AppleTypography.callout,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(AppleShapes.Small)
                            .clickable {
                                haptics.lightImpact()
                                onClickPin()
                            }
                            .padding(vertical = 14.dp, horizontal = 4.dp),
                    )
                    if (source.id != LocalAnimeSource.ID) {
                        AppleInsetDivider(startIndent = 4.dp)
                        Text(
                            text = stringResource(MR.strings.action_disable),
                            style = AppleTypography.callout,
                            color = appleColors.destructive,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(AppleShapes.Small)
                                .clickable {
                                    haptics.lightImpact()
                                    onClickDisable()
                                }
                                .padding(vertical = 14.dp, horizontal = 4.dp),
                        )
                    }
                }
            },
            buttons = {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                ) {
                    Text(text = stringResource(MR.strings.action_cancel))
                }
            },
        )
    }
}

sealed interface AnimeSourceUiModel {
    data class Item(val source: AnimeSource) : AnimeSourceUiModel
    data class Header(val language: String, val isCategory: Boolean) : AnimeSourceUiModel
}

// SY -->
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceCategoriesDialog(
    source: AnimeSource,
    categories: ImmutableList<String>,
    onClickCategories: (List<String>) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val newCategories = remember(source) {
        mutableStateListOf<String>().also { it += source.categories }
    }
    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        AlertDialogContent(
            title = {
                Text(text = source.visualName)
            },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    categories.forEach { category ->
                        LabeledCheckbox(
                            label = category,
                            checked = category in newCategories,
                            onCheckedChange = {
                                if (it) {
                                    newCategories += category
                                } else {
                                    newCategories -= category
                                }
                            },
                        )
                    }
                }
            },
            buttons = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            haptics.reject()
                            onDismissRequest()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                    ) {
                        Text(text = stringResource(MR.strings.action_cancel))
                    }
                    TextButton(
                        onClick = {
                            haptics.confirm()
                            onClickCategories(newCategories.toList())
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                    ) {
                        Text(
                            text = stringResource(MR.strings.action_ok),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
        )
    }
}
// SY <--
