package eu.kanade.presentation.history.anime

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.components.relativeDateText
import eu.kanade.presentation.history.HistoryDateSection
import eu.kanade.presentation.history.HistoryStickyDateHeader
import eu.kanade.presentation.history.anime.components.AnimeHistoryItem
import eu.kanade.presentation.history.historyGroupedShape
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import eu.kanade.presentation.util.rememberIs24HourSystem
import eu.kanade.tachiyomi.ui.history.anime.AnimeHistoryViewModel
import kotlinx.datetime.LocalDate
import mihon.app.di.appGraph
import mihon.presentation.core.util.isTabletUi
import tachiyomi.domain.history.anime.model.AnimeHistoryWithRelations
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.components.FastScrollLazyColumn
import tachiyomi.presentation.core.components.Scroller.STICKY_HEADER_KEY_PREFIX
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.collectAsState
import tachiyomi.presentation.core.util.plus

@Composable
fun AnimeHistoryScreen(
    state: AnimeHistoryViewModel.State,
    snackbarHostState: SnackbarHostState,
    onClickCover: (animeId: Long) -> Unit,
    onClickResume: (animeId: Long, episodeId: Long) -> Unit,
    onClickFavorite: (animeId: Long) -> Unit,
    onDialogChange: (AnimeHistoryViewModel.Dialog?) -> Unit,
    searchQuery: String? = null,
) {
    val appleColors = LocalAppleColors.current

    Scaffold(
        containerColor = appleColors.groupedBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { contentPadding ->
        state.list.let {
            if (it == null) {
                LoadingScreen(Modifier.padding(contentPadding))
            } else if (it.isEmpty()) {
                val msg = if (!searchQuery.isNullOrEmpty()) {
                    MR.strings.no_results_found
                } else {
                    AYMR.strings.information_no_recent_anime
                }
                EmptyScreen(
                    stringRes = msg,
                    modifier = Modifier.padding(contentPadding),
                )
            } else {
                AnimeHistoryScreenContent(
                    history = it,
                    contentPadding = contentPadding,
                    onClickCover = { history -> onClickCover(history.animeId) },
                    onClickResume = { history -> onClickResume(history.animeId, history.episodeId) },
                    onClickDelete = { item -> onDialogChange(AnimeHistoryViewModel.Dialog.Delete(item)) },
                    onClickFavorite = { history -> onClickFavorite(history.animeId) },
                )
            }
        }
    }
}

private fun groupAnimeHistoryByDate(
    history: List<AnimeHistoryUiModel>,
): List<HistoryDateSection<AnimeHistoryWithRelations>> {
    val sections = mutableListOf<HistoryDateSection<AnimeHistoryWithRelations>>()
    var currentDate: LocalDate? = null
    var currentItems = mutableListOf<AnimeHistoryWithRelations>()

    for (model in history) {
        when (model) {
            is AnimeHistoryUiModel.Header -> {
                if (currentItems.isNotEmpty()) {
                    sections.add(HistoryDateSection(currentDate, currentItems))
                    currentItems = mutableListOf()
                }
                currentDate = model.date
            }

            is AnimeHistoryUiModel.Item -> {
                currentItems.add(model.item)
            }
        }
    }
    if (currentItems.isNotEmpty()) {
        sections.add(HistoryDateSection(currentDate, currentItems))
    }
    return sections
}

@Composable
private fun AnimeHistoryScreenContent(
    history: List<AnimeHistoryUiModel>,
    contentPadding: PaddingValues,
    onClickCover: (AnimeHistoryWithRelations) -> Unit,
    onClickResume: (AnimeHistoryWithRelations) -> Unit,
    onClickDelete: (AnimeHistoryWithRelations) -> Unit,
    onClickFavorite: (AnimeHistoryWithRelations) -> Unit,
) {
    val context = LocalContext.current
    val locale = LocalLocale.current
    val is24HourSystem = rememberIs24HourSystem()
    val timeFormat by remember { context.appGraph.uiPreferences.timeFormat }.collectAsState()
    val timeFormatter = remember(timeFormat, locale, is24HourSystem) {
        UiPreferences.timeFormat(timeFormat, locale.platformLocale, is24HourSystem)
    }
    val sections = remember(history) { groupAnimeHistoryByDate(history) }
    val extraBottomPadding = if (isTabletUi()) 24.dp else 96.dp

    FastScrollLazyColumn(
        contentPadding = contentPadding + PaddingValues(bottom = extraBottomPadding),
    ) {
        sections.forEach { section ->
            if (section.date != null) {
                stickyHeader(key = "${STICKY_HEADER_KEY_PREFIX}animeHistoryHeader-${section.date}") {
                    HistoryStickyDateHeader(
                        modifier = Modifier.animateItem(),
                        text = relativeDateText(section.date),
                    )
                }
            }

            itemsIndexed(
                items = section.items,
                key = { _, item -> "animeHistory-${item.id}-${item.episodeId}" },
                contentType = { _, _ -> "item" },
            ) { index, value ->
                val isFirst = index == 0
                val isLast = index == section.items.lastIndex
                val cardShape = historyGroupedShape(isFirst = isFirst, isLast = isLast)

                Column(
                    modifier = Modifier
                        .animateItem()
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .then(if (isLast) Modifier.padding(bottom = 12.dp) else Modifier),
                ) {
                    AppleGroupedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = cardShape,
                    ) {
                        AnimeHistoryItem(
                            history = value,
                            timeFormatter = timeFormatter,
                            onClickCover = { onClickCover(value) },
                            onClickResume = { onClickResume(value) },
                            onClickDelete = { onClickDelete(value) },
                            onClickFavorite = { onClickFavorite(value) },
                        )
                        if (!isLast) {
                            AppleInsetDivider(startIndent = 72.dp)
                        }
                    }
                }
            }
        }
    }
}

sealed interface AnimeHistoryUiModel {
    data class Header(val date: LocalDate) : AnimeHistoryUiModel
    data class Item(val item: AnimeHistoryWithRelations) : AnimeHistoryUiModel
}

@PreviewLightDark
@Composable
internal fun HistoryScreenPreviews(
    @PreviewParameter(AnimeHistoryViewModelStateProvider::class)
    historyState: AnimeHistoryViewModel.State,
) {
    TachiyomiPreviewTheme {
        AnimeHistoryScreen(
            state = historyState,
            snackbarHostState = SnackbarHostState(),
            searchQuery = null,
            onClickCover = {},
            onClickResume = { _, _ -> run {} },
            onDialogChange = {},
            onClickFavorite = {},
        )
    }
}
