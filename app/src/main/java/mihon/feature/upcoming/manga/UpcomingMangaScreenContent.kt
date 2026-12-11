package mihon.feature.upcoming.manga

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.relativeDateText
import eu.kanade.tachiyomi.core.common.Constants
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import mihon.core.navigation.LocalNavigator
import mihon.feature.upcoming.components.calendar.Calendar
import mihon.feature.upcoming.manga.components.UpcomingItem
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.Help
import mihon.icons.materialsymbols.rounded.FilterList
import mihon.presentation.core.util.isTabletUi
import tachiyomi.domain.entries.manga.model.Manga
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGlassIconButton
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.components.FastScrollLazyColumn
import tachiyomi.presentation.core.components.TwoPanelBox
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.plus

@Composable
fun UpcomingMangaScreenContent(
    state: UpcomingMangaViewModel.State,
    setSelectedYearMonth: (YearMonth) -> Unit,
    onClickUpcoming: (manga: Manga) -> Unit,
    onClickFilter: () -> Unit,
    hasActiveFilters: Boolean,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    val onClickDay: (LocalDate, Int) -> Unit = { date, offset ->
        selectedDate = date
        state.headerIndexes[date]?.let {
            scope.launch {
                listState.animateScrollToItem(it + offset)
            }
        }
    }
    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = {
            UpcomingToolbar(
                hasFilters = hasActiveFilters,
                onClickFilter = onClickFilter,
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        if (isTabletUi()) {
            UpcomingMangaScreenLargeImpl(
                listState = listState,
                items = state.items,
                events = state.events,
                paddingValues = paddingValues,
                selectedYearMonth = state.selectedYearMonth,
                selectedDate = selectedDate,
                setSelectedYearMonth = setSelectedYearMonth,
                onClickDay = { onClickDay(it, 0) },
                onClickUpcoming = onClickUpcoming,
            )
        } else {
            UpcomingMangaScreenSmallImpl(
                listState = listState,
                items = state.items,
                events = state.events,
                paddingValues = paddingValues,
                selectedYearMonth = state.selectedYearMonth,
                selectedDate = selectedDate,
                setSelectedYearMonth = setSelectedYearMonth,
                onClickDay = { onClickDay(it, 1) },
                onClickUpcoming = onClickUpcoming,
            )
        }
    }
}

@Composable
private fun UpcomingToolbar(
    hasFilters: Boolean,
    onClickFilter: () -> Unit,
) {
    val navigator = LocalNavigator.current
    val uriHandler = LocalUriHandler.current
    val appleColors = LocalAppleColors.current
    val filterTitle = stringResource(MR.strings.action_filter)
    val guideTitle = stringResource(MR.strings.upcoming_guide)

    AppBar(
        title = stringResource(MR.strings.label_upcoming),
        navigateUp = navigator::pop,
        actions = {
            AppBarActions(
                listOf(
                    AppBar.ActionCompose(title = filterTitle) {
                        TooltipBox(
                            positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
                            tooltip = { PlainTooltip { Text(filterTitle) } },
                            state = rememberTooltipState(),
                            focusable = false,
                        ) {
                            AppleGlassIconButton(
                                onClick = onClickFilter,
                                size = 38.dp,
                            ) {
                                Box {
                                    Icon(
                                        imageVector = MaterialSymbols.Rounded.FilterList,
                                        contentDescription = filterTitle,
                                        tint = if (hasFilters) appleColors.accent else LocalContentColor.current,
                                        modifier = Modifier.size(20.dp),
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
                        }
                    },
                    AppBar.ActionCompose(title = guideTitle) {
                        TooltipBox(
                            positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
                            tooltip = { PlainTooltip { Text(guideTitle) } },
                            state = rememberTooltipState(),
                            focusable = false,
                        ) {
                            AppleGlassIconButton(
                                onClick = { uriHandler.openUri(Constants.URL_HELP_UPCOMING) },
                                size = 38.dp,
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.AutoMirroredRounded.Help,
                                    contentDescription = guideTitle,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    },
                ),
            )
        },
    )
}

@Composable
private fun DateHeading(
    date: LocalDate,
    mangaCount: Int,
) {
    val appleColors = LocalAppleColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text(
            text = relativeDateText(date),
            color = MaterialTheme.colorScheme.onSurface,
            style = AppleTypography.title3,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Box(
            modifier = Modifier
                .clip(AppleShapes.Capsule)
                .background(
                    color = appleColors.accent.copy(alpha = if (appleColors.isDark) 0.22f else 0.14f),
                    shape = AppleShapes.Capsule,
                )
                .padding(horizontal = 8.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$mangaCount",
                style = AppleTypography.caption1.tabular(),
                color = appleColors.accent,
            )
        }
    }
}

private fun upcomingGroupedShape(
    isFirst: Boolean,
    isLast: Boolean,
): Shape = when {
    isFirst && isLast -> AppleShapes.Medium
    isFirst -> RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
    isLast -> RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp)
    else -> RectangleShape
}

@Composable
private fun UpcomingMangaScreenSmallImpl(
    listState: LazyListState,
    items: List<UpcomingMangaUIModel>,
    events: Map<LocalDate, Int>,
    paddingValues: PaddingValues,
    selectedYearMonth: YearMonth,
    selectedDate: LocalDate?,
    setSelectedYearMonth: (YearMonth) -> Unit,
    onClickDay: (LocalDate) -> Unit,
    onClickUpcoming: (manga: Manga) -> Unit,
) {
    FastScrollLazyColumn(
        contentPadding = paddingValues + PaddingValues(bottom = 16.dp),
        state = listState,
    ) {
        item(key = "upcoming-calendar") {
            Calendar(
                selectedYearMonth = selectedYearMonth,
                events = events,
                selectedDate = selectedDate,
                setSelectedYearMonth = setSelectedYearMonth,
                onClickDay = onClickDay,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        itemsIndexed(
            items = items,
            key = { index, item ->
                when (item) {
                    is UpcomingMangaUIModel.Header -> "upcoming-header-${item.date}"
                    is UpcomingMangaUIModel.Item -> "upcoming-item-${item.manga.id}-$index"
                }
            },
            contentType = { _, item ->
                when (item) {
                    is UpcomingMangaUIModel.Header -> "header"
                    is UpcomingMangaUIModel.Item -> "item"
                }
            },
        ) { index, item ->
            when (item) {
                is UpcomingMangaUIModel.Item -> {
                    val prev = items.getOrNull(index - 1)
                    val next = items.getOrNull(index + 1)
                    val isFirst = prev == null || prev is UpcomingMangaUIModel.Header
                    val isLast = next == null || next is UpcomingMangaUIModel.Header

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .then(if (isLast) Modifier.padding(bottom = 12.dp) else Modifier),
                    ) {
                        AppleGroupedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = upcomingGroupedShape(isFirst = isFirst, isLast = isLast),
                        ) {
                            UpcomingItem(
                                upcoming = item.manga,
                                onClick = { onClickUpcoming(item.manga) },
                            )
                            if (!isLast) {
                                AppleInsetDivider(startIndent = 72.dp)
                            }
                        }
                    }
                }

                is UpcomingMangaUIModel.Header -> {
                    DateHeading(
                        date = item.date,
                        mangaCount = item.mangaCount,
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingMangaScreenLargeImpl(
    listState: LazyListState,
    items: List<UpcomingMangaUIModel>,
    events: Map<LocalDate, Int>,
    paddingValues: PaddingValues,
    selectedYearMonth: YearMonth,
    selectedDate: LocalDate?,
    setSelectedYearMonth: (YearMonth) -> Unit,
    onClickDay: (LocalDate) -> Unit,
    onClickUpcoming: (manga: Manga) -> Unit,
) {
    TwoPanelBox(
        modifier = Modifier.padding(paddingValues),
        startContent = {
            Calendar(
                selectedYearMonth = selectedYearMonth,
                events = events,
                selectedDate = selectedDate,
                setSelectedYearMonth = setSelectedYearMonth,
                onClickDay = onClickDay,
                modifier = Modifier.padding(16.dp),
            )
        },
        endContent = {
            FastScrollLazyColumn(
                state = listState,
                contentPadding = PaddingValues(vertical = 12.dp),
            ) {
                itemsIndexed(
                    items = items,
                    key = { index, item ->
                        when (item) {
                            is UpcomingMangaUIModel.Header -> "upcoming-header-${item.date}"
                            is UpcomingMangaUIModel.Item -> "upcoming-item-${item.manga.id}-$index"
                        }
                    },
                    contentType = { _, item ->
                        when (item) {
                            is UpcomingMangaUIModel.Header -> "header"
                            is UpcomingMangaUIModel.Item -> "item"
                        }
                    },
                ) { index, item ->
                    when (item) {
                        is UpcomingMangaUIModel.Item -> {
                            val prev = items.getOrNull(index - 1)
                            val next = items.getOrNull(index + 1)
                            val isFirst = prev == null || prev is UpcomingMangaUIModel.Header
                            val isLast = next == null || next is UpcomingMangaUIModel.Header

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .then(if (isLast) Modifier.padding(bottom = 12.dp) else Modifier),
                            ) {
                                AppleGroupedCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = upcomingGroupedShape(isFirst = isFirst, isLast = isLast),
                                ) {
                                    UpcomingItem(
                                        upcoming = item.manga,
                                        onClick = { onClickUpcoming(item.manga) },
                                    )
                                    if (!isLast) {
                                        AppleInsetDivider(startIndent = 72.dp)
                                    }
                                }
                            }
                        }

                        is UpcomingMangaUIModel.Header -> {
                            DateHeading(
                                date = item.date,
                                mangaCount = item.mangaCount,
                            )
                        }
                    }
                }
            }
        },
    )
}
