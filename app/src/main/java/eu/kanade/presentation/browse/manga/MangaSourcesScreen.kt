package eu.kanade.presentation.browse.manga

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.browse.BrowseGroupedRowContainer
import eu.kanade.presentation.browse.BrowseSpotlightSearchPill
import eu.kanade.presentation.browse.BrowseTintedCapsuleButton
import eu.kanade.presentation.browse.manga.components.BaseMangaSourceItem
import eu.kanade.presentation.browse.rememberBrowseTabBottomPadding
import eu.kanade.tachiyomi.ui.browse.manga.source.MangaSourcesViewModel
import eu.kanade.tachiyomi.ui.browse.manga.source.browse.BrowseMangaSourceViewModel.Listing
import eu.kanade.tachiyomi.util.system.LocaleHelper
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.PushPin
import mihon.icons.materialsymbols.roundedfilled.PushPin
import tachiyomi.domain.source.manga.model.Pin
import tachiyomi.domain.source.manga.model.Source
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.material.AlertDialogContent
import tachiyomi.presentation.core.components.material.SECONDARY_ALPHA
import tachiyomi.presentation.core.components.material.topSmallPaddingValues
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.plus
import tachiyomi.source.local.entries.manga.LocalMangaSource

@Composable
fun MangaSourcesScreen(
    state: MangaSourcesViewModel.State,
    contentPadding: PaddingValues,
    onClickItem: (Source, Listing) -> Unit,
    onClickPin: (Source) -> Unit,
    onLongClickItem: (Source) -> Unit,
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
                        item(key = "manga-sources-spotlight-search", contentType = "search") {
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
                                is MangaSourceUiModel.Header -> "header"
                                is MangaSourceUiModel.Item -> "item"
                            }
                        },
                        key = { _, it ->
                            when (it) {
                                is MangaSourceUiModel.Header -> it.hashCode()
                                is MangaSourceUiModel.Item -> "source-${it.source.key()}"
                            }
                        },
                    ) { index, model ->
                        when (model) {
                            is MangaSourceUiModel.Header -> {
                                SourceHeader(
                                    modifier = Modifier.animateItem(),
                                    language = model.language,
                                )
                            }

                            is MangaSourceUiModel.Item -> {
                                val prevIsItem = index > 0 && state.items[index - 1] is MangaSourceUiModel.Item
                                val nextIsItem = index < state.items.lastIndex &&
                                    state.items[index + 1] is MangaSourceUiModel.Item
                                BrowseGroupedRowContainer(
                                    isFirst = !prevIsItem,
                                    isLast = !nextIsItem,
                                    dividerStartIndent = 64.dp,
                                    modifier = Modifier.animateItem(),
                                ) {
                                    SourceItem(
                                        source = model.source,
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
private fun SourceHeader(
    language: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Text(
        text = LocaleHelper.getSourceDisplayName(language, context),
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
private fun SourceItem(
    source: Source,
    onClickItem: (Source, Listing) -> Unit,
    onLongClickItem: (Source) -> Unit,
    onClickPin: (Source) -> Unit,
    modifier: Modifier = Modifier,
) {
    BaseMangaSourceItem(
        modifier = modifier,
        source = source,
        onClickItem = { onClickItem(source, Listing.Popular) },
        onLongClickItem = { onLongClickItem(source) },
        action = {
            if (source.supportsLatest) {
                BrowseTintedCapsuleButton(
                    text = stringResource(MR.strings.latest),
                    onClick = { onClickItem(source, Listing.Latest) },
                )
            }
            SourcePinButton(
                isPinned = Pin.Pinned in source.pin,
                onClick = { onClickPin(source) },
            )
        },
    )
}

@Composable
private fun SourcePinButton(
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
fun MangaSourceOptionsDialog(
    source: Source,
    onClickPin: () -> Unit,
    onClickDisable: () -> Unit,
    // SY -->
    onClickToggleDataSaver: (() -> Unit)?,
    // SY <--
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
                    if (source.id != LocalMangaSource.ID) {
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
                    // SY -->
                    if (onClickToggleDataSaver != null) {
                        AppleInsetDivider(startIndent = 4.dp)
                        Text(
                            text = if (source.isExcludedFromDataSaver) {
                                stringResource(AYMR.strings.data_saver_stop_exclude)
                            } else {
                                stringResource(AYMR.strings.data_saver_exclude)
                            },
                            style = AppleTypography.callout,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(AppleShapes.Small)
                                .clickable {
                                    haptics.lightImpact()
                                    onClickToggleDataSaver()
                                }
                                .padding(vertical = 14.dp, horizontal = 4.dp),
                        )
                    }
                    // SY <--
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

sealed interface MangaSourceUiModel {
    data class Item(val source: Source) : MangaSourceUiModel
    data class Header(val language: String) : MangaSourceUiModel
}
