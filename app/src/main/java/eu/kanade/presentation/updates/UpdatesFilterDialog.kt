package eu.kanade.presentation.updates

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import eu.kanade.presentation.category.visualName
import eu.kanade.presentation.components.TabbedDialog
import eu.kanade.tachiyomi.ui.updates.UpdatesSettingsViewModel
import tachiyomi.core.common.preference.TriState
import tachiyomi.core.common.preference.getAndSet
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleSwitch
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.TriStateItem
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.collectAsState

@Composable
fun UpdatesFilterDialog(
    onDismissRequest: () -> Unit,
    viewModel: UpdatesSettingsViewModel,
) {
    TabbedDialog(
        onDismissRequest = onDismissRequest,
        tabTitles = listOf(
            stringResource(MR.strings.action_filter),
            stringResource(MR.strings.categories),
        ),
    ) { page ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (page) {
                0 -> FilterSheet(viewModel = viewModel)
                1 -> CategoryFilterSheet(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun sheetGroupedCardColor(): Color {
    val appleColors = LocalAppleColors.current
    return if (appleColors.isDark) {
        appleColors.tertiaryGroupedBackground
    } else {
        appleColors.secondaryGroupedBackground
    }
}

@Composable
private fun ColumnScope.FilterSheet(
    viewModel: UpdatesSettingsViewModel,
) {
    val haptics = currentAppleHaptics()
    val cardColor = sheetGroupedCardColor()

    val filterDownloaded by viewModel.updatesPreferences.filterDownloaded.collectAsState()
    val filterUnread by viewModel.updatesPreferences.filterUnread.collectAsState()
    val filterStarted by viewModel.updatesPreferences.filterStarted.collectAsState()
    val filterBookmarked by viewModel.updatesPreferences.filterBookmarked.collectAsState()

    AppleGroupedCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = cardColor,
    ) {
        TriStateItem(
            label = stringResource(MR.strings.label_downloaded),
            state = filterDownloaded,
            onClick = { viewModel.toggleFilter { it.filterDownloaded } },
        )
        AppleInsetDivider(startIndent = 52.dp)
        TriStateItem(
            label = stringResource(MR.strings.action_filter_unread),
            state = filterUnread,
            onClick = { viewModel.toggleFilter { it.filterUnread } },
        )
        AppleInsetDivider(startIndent = 52.dp)
        TriStateItem(
            label = stringResource(MR.strings.label_started),
            state = filterStarted,
            onClick = { viewModel.toggleFilter { it.filterStarted } },
        )
        AppleInsetDivider(startIndent = 52.dp)
        TriStateItem(
            label = stringResource(MR.strings.action_filter_bookmarked),
            state = filterBookmarked,
            onClick = { viewModel.toggleFilter { it.filterBookmarked } },
        )
    }

    val filterExcludedScanlators by viewModel.updatesPreferences.filterExcludedScanlators.collectAsState()
    val interactionSource = remember { MutableInteractionSource() }

    fun toggleScanlatorFilter(newValue: Boolean) {
        if (newValue) haptics.toggleOn() else haptics.toggleOff()
        viewModel.updatesPreferences.filterExcludedScanlators.getAndSet { newValue }
    }

    AppleGroupedCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = cardColor,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .toggleable(
                    value = filterExcludedScanlators,
                    onValueChange = { toggleScanlatorFilter(it) },
                    role = Role.Switch,
                    interactionSource = interactionSource,
                    indication = null,
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(MR.strings.action_filter_excluded_scanlators),
                color = MaterialTheme.colorScheme.onSurface,
                style = AppleTypography.subheadline,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
            )

            AppleSwitch(
                checked = filterExcludedScanlators,
                onCheckedChange = null,
            )
        }
    }
}

@Composable
private fun ColumnScope.CategoryFilterSheet(
    viewModel: UpdatesSettingsViewModel,
) {
    Text(
        text = stringResource(MR.strings.pref_filter_update_categories_details),
        style = AppleTypography.footnote,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
    )

    val allCategories by viewModel.getCategories.subscribe().collectAsState(initial = emptyList())

    if (allCategories.isEmpty()) {
        // since it includes the system category, this should only happen when loading is required
        LoadingScreen(modifier = Modifier.padding(16.dp))
        return
    }

    val excluded by viewModel.updatesPreferences.filterExcludedCategories.collectAsState()
    val included by viewModel.updatesPreferences.filterIncludedCategories.collectAsState()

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
        containerColor = sheetGroupedCardColor(),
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
