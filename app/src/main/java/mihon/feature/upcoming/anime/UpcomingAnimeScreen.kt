package mihon.feature.upcoming.anime

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.category.visualName
import eu.kanade.presentation.components.TabbedDialog
import mihon.core.navigation.AnimeRoute
import mihon.core.navigation.LocalNavigator
import tachiyomi.core.common.preference.TriState
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.components.TriStateItem
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.collectAsState

@Composable
fun UpcomingAnimeScreen() {
    val navigator = LocalNavigator.current

    val viewModel = metroViewModel<UpcomingAnimeViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (state.dialog) {
        is UpcomingAnimeViewModel.Dialog.FilterSheet -> {
            UpcomingFilterDialog(
                viewModel = viewModel,
            )
        }

        null -> {}
    }

    UpcomingAnimeScreenContent(
        state = state,
        setSelectedYearMonth = viewModel::setSelectedYearMonth,
        onClickUpcoming = { navigator.push(AnimeRoute(it.id)) },
        hasActiveFilters = state.hasActiveFilters,
        onClickFilter = viewModel::showFilterDialog,
    )
}

@Composable
private fun ColumnScope.CategoryFilterSheet(
    viewModel: UpcomingAnimeViewModel,
) {
    val appleColors = LocalAppleColors.current
    val cardColor = if (appleColors.isDark) {
        appleColors.tertiaryGroupedBackground
    } else {
        appleColors.secondaryGroupedBackground
    }

    Text(
        text = stringResource(MR.strings.pref_filter_upcoming_categories_details),
        style = AppleTypography.footnote,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
    )

    val allCategories by viewModel.getCategories.subscribe().collectAsState(initial = emptyList())

    if (allCategories.isEmpty()) {
        LoadingScreen(modifier = Modifier.padding(16.dp))
        return
    }

    val excluded by viewModel.upcomingPreferences.animeFilterExcludedCategories.collectAsState()
    val included by viewModel.upcomingPreferences.animeFilterIncludedCategories.collectAsState()

    val selected = remember(allCategories, included, excluded) {
        allCategories.map { category ->
            when (category.id) {
                in included -> TriState.ENABLED_IS
                in excluded -> TriState.ENABLED_NOT
                else -> TriState.DISABLED
            }
        }.toMutableStateList()
    }

    AppleGroupedCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = cardColor,
    ) {
        allCategories.fastForEachIndexed { idx, category ->
            val state = selected[idx]
            TriStateItem(
                label = category.visualName,
                state = state,
                onClick = {
                    selected[idx] = state.next()
                    viewModel.cycleCategory(category)
                },
            )
            if (idx < allCategories.lastIndex) {
                AppleInsetDivider(startIndent = 52.dp)
            }
        }
    }
}

@Composable
fun UpcomingFilterDialog(
    viewModel: UpcomingAnimeViewModel,
) {
    TabbedDialog(
        onDismissRequest = viewModel::resetDialog,
        tabTitles = listOf(
            stringResource(MR.strings.categories),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CategoryFilterSheet(viewModel = viewModel)
        }
    }
}
