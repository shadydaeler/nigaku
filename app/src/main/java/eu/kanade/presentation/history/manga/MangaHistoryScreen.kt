package eu.kanade.presentation.history.manga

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
import eu.kanade.presentation.history.historyGroupedShape
import eu.kanade.presentation.history.manga.components.MangaHistoryItem
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import eu.kanade.presentation.util.rememberIs24HourSystem
import eu.kanade.tachiyomi.ui.history.manga.MangaHistoryViewModel
import kotlinx.datetime.LocalDate
import mihon.app.di.appGraph
import mihon.presentation.core.util.isTabletUi
import tachiyomi.domain.history.manga.model.MangaHistoryWithRelations
import tachiyomi.i18n.MR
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
fun MangaHistoryScreen(
    state: MangaHistoryViewModel.State,
    snackbarHostState: SnackbarHostState,
    onClickCover: (mangaId: Long) -> Unit,
    onClickResume: (mangaId: Long, chapterId: Long) -> Unit,
    onClickFavorite: (mangaId: Long) -> Unit,
    onDialogChange: (MangaHistoryViewModel.Dialog?) -> Unit,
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
                    MR.strings.information_no_recent_manga
                }
                EmptyScreen(
                    stringRes = msg,
                    modifier = Modifier.padding(contentPadding),
                )
            } else {
                MangaHistoryScreenContent(
                    history = it,
                    contentPadding = contentPadding,
                    onClickCover = { history -> onClickCover(history.mangaId) },
                    onClickResume = { history -> onClickResume(history.mangaId, history.chapterId) },
                    onClickDelete = { item -> onDialogChange(MangaHistoryViewModel.Dialog.Delete(item)) },
                    onClickFavorite = { history -> onClickFavorite(history.mangaId) },
                )
            }
        }
    }
}

private fun groupMangaHistoryByDate(
    history: List<MangaHistoryUiModel>,
): List<HistoryDateSection<MangaHistoryWithRelations>> {
    val sections = mutableListOf<HistoryDateSection<MangaHistoryWithRelations>>()
    var currentDate: LocalDate? = null
    var currentItems = mutableListOf<MangaHistoryWithRelations>()

    for (model in history) {
        when (model) {
            is MangaHistoryUiModel.Header -> {
                if (currentItems.isNotEmpty()) {
                    sections.add(HistoryDateSection(currentDate, currentItems))
                    currentItems = mutableListOf()
                }
                currentDate = model.date
            }

            is MangaHistoryUiModel.Item -> {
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
private fun MangaHistoryScreenContent(
    history: List<MangaHistoryUiModel>,
    contentPadding: PaddingValues,
    onClickCover: (MangaHistoryWithRelations) -> Unit,
    onClickResume: (MangaHistoryWithRelations) -> Unit,
    onClickDelete: (MangaHistoryWithRelations) -> Unit,
    onClickFavorite: (MangaHistoryWithRelations) -> Unit,
) {
    val context = LocalContext.current
    val locale = LocalLocale.current
    val is24HourSystem = rememberIs24HourSystem()
    val timeFormat by remember { context.appGraph.uiPreferences.timeFormat }.collectAsState()
    val timeFormatter = remember(timeFormat, locale, is24HourSystem) {
        UiPreferences.timeFormat(timeFormat, locale.platformLocale, is24HourSystem)
    }
    val sections = remember(history) { groupMangaHistoryByDate(history) }
    val extraBottomPadding = if (isTabletUi()) 24.dp else 96.dp

    FastScrollLazyColumn(
        contentPadding = contentPadding + PaddingValues(bottom = extraBottomPadding),
    ) {
        sections.forEach { section ->
            if (section.date != null) {
                stickyHeader(key = "${STICKY_HEADER_KEY_PREFIX}mangaHistoryHeader-${section.date}") {
                    HistoryStickyDateHeader(
                        modifier = Modifier.animateItem(),
                        text = relativeDateText(section.date),
                    )
                }
            }

            itemsIndexed(
                items = section.items,
                key = { _, item -> "mangaHistory-${item.id}-${item.chapterId}" },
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
                        MangaHistoryItem(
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

sealed interface MangaHistoryUiModel {
    data class Header(val date: LocalDate) : MangaHistoryUiModel
    data class Item(val item: MangaHistoryWithRelations) : MangaHistoryUiModel
}

@PreviewLightDark
@Composable
internal fun HistoryScreenPreviews(
    @PreviewParameter(MangaHistoryScreenModelStateProvider::class)
    historyState: MangaHistoryViewModel.State,
) {
    TachiyomiPreviewTheme {
        MangaHistoryScreen(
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
