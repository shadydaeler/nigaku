package eu.kanade.presentation.more.settings.screen.data

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.lifecycle.ViewModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.domain.sync.SyncPreferences
import eu.kanade.presentation.components.AppBar
import eu.kanade.tachiyomi.data.sync.models.SyncTriggerOptions
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import mihon.core.navigation.LocalNavigator
import tachiyomi.i18n.MR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleSwitch
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.DISABLED_ALPHA
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun SyncTriggerOptionsScreen() {
    val navigator = LocalNavigator.current
    val model = metroViewModel<SyncOptionsScreenModel>()
    val state by model.state.collectAsState()
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = {
            AppBar(
                title = stringResource(TLMR.strings.pref_sync_options),
                navigateUp = navigator::pop,
                scrollBehavior = it,
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(top = 6.dp, bottom = 20.dp),
            ) {
                item {
                    val options = SyncTriggerOptions.mainOptions
                    val activeCount = options.count { it.enabled(state.options) && it.getter(state.options) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 32.dp, end = 32.dp, top = 18.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(TLMR.strings.label_triggers).uppercase(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = AppleTypography.footnote.copy(
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.04.em,
                            ),
                        )
                        Text(
                            text = "$activeCount/${options.size}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = AppleTypography.caption1.tabular(),
                        )
                    }

                    OptionsCard(options, state, model)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(appleColors.groupedBackground),
            ) {
                AppleInsetDivider(startIndent = 0.dp)
                ApplePillButton(
                    onClick = {
                        haptics.confirm()
                        navigator.pop()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(text = stringResource(MR.strings.action_save))
                }
            }
        }
    }
}

@Composable
private fun OptionsCard(
    options: ImmutableList<SyncTriggerOptions.Entry>,
    state: SyncOptionsScreenModel.State,
    model: SyncOptionsScreenModel,
) {
    AppleGroupedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = AppleShapes.Medium,
    ) {
        options.forEachIndexed { index, option ->
            if (index > 0) {
                AppleInsetDivider(startIndent = 16.dp)
            }
            val checked = option.getter(state.options)
            val enabled = option.enabled(state.options)
            val haptics = currentAppleHaptics()
            val interactionSource = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 50.dp)
                    .toggleable(
                        value = checked,
                        enabled = enabled,
                        role = Role.Switch,
                        interactionSource = interactionSource,
                        indication = null,
                        onValueChange = { newValue ->
                            if (newValue) haptics.toggleOn() else haptics.toggleOff()
                            model.toggle(option.setter, newValue)
                        },
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(option.label),
                    style = AppleTypography.body,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .alpha(if (enabled) 1f else DISABLED_ALPHA),
                )
                AppleSwitch(
                    checked = checked,
                    onCheckedChange = null,
                    enabled = enabled,
                )
            }
        }
    }
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class SyncOptionsScreenModel(
    val syncPreferences: SyncPreferences,
) : ViewModel() {
    private val mutableState = MutableStateFlow(
        State(
            syncPreferences.getSyncTriggerOptions(),
        ),
    )
    val state: StateFlow<State> = mutableState.asStateFlow()

    fun toggle(setter: (SyncTriggerOptions, Boolean) -> SyncTriggerOptions, enabled: Boolean) {
        mutableState.update {
            val updatedTriggerOptions = setter(it.options, enabled)
            syncPreferences.setSyncTriggerOptions(updatedTriggerOptions)
            it.copy(
                options = updatedTriggerOptions,
            )
        }
    }

    @Immutable
    data class State(
        val options: SyncTriggerOptions = SyncTriggerOptions(),
    )
}
