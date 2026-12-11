package eu.kanade.presentation.more.settings.widget

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AdaptiveSheet
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.CheckBoxOutlineBlank
import mihon.icons.materialsymbols.roundedfilled.CheckBox
import mihon.icons.materialsymbols.roundedfilled.DisabledByDefault
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.TextButton
import tachiyomi.presentation.core.i18n.stringResource

private enum class State {
    CHECKED,
    INVERSED,
    UNCHECKED,
}

@SuppressLint("ComposeParameterOrder")
@Composable
@Suppress("LongMethod", "CyclomaticComplexMethod")
fun <T> TriStateListDialog(
    title: String,
    message: String? = null,
    items: List<T>,
    initialChecked: List<T>,
    initialInversed: List<T>,
    itemLabel: @Composable (T) -> String,
    onDismissRequest: () -> Unit,
    onValueChanged: (newIncluded: List<T>, newExcluded: List<T>) -> Unit,
    // AM (DISCORD)>
    onlyChecked: Boolean = false,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val selected = remember {
        items
            .map {
                when (it) {
                    in initialChecked -> State.CHECKED
                    in initialInversed -> State.INVERSED
                    else -> State.UNCHECKED
                }
            }
            .toMutableStateList()
    }
    AdaptiveSheet(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
        ) {
            Text(
                text = title,
                style = AppleTypography.headline,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            )
            if (message != null) {
                Text(
                    text = message,
                    style = AppleTypography.footnote,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
            }

            AppleGroupedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = AppleShapes.Medium,
                containerColor = appleColors.tertiaryGroupedBackground,
            ) {
                val listState = rememberLazyListState()
                LazyColumn(
                    state = listState,
                    modifier = Modifier.heightIn(max = 380.dp),
                ) {
                    itemsIndexed(items = items) { index, item ->
                        if (index > 0) {
                            AppleInsetDivider(startIndent = 16.dp)
                        }
                        val state = selected[index]
                        val interactionSource = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .applePressable(pressedScale = 0.985f, interactionSource = interactionSource)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                ) {
                                    haptics.segmentTick()
                                    selected[index] = when (state) {
                                        State.UNCHECKED -> State.CHECKED

                                        // AM (DISCORD)>
                                        State.CHECKED -> if (onlyChecked) State.UNCHECKED else State.INVERSED

                                        State.INVERSED -> State.UNCHECKED
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                modifier = Modifier.padding(end = 14.dp),
                                imageVector = when (state) {
                                    State.UNCHECKED -> MaterialSymbols.Rounded.CheckBoxOutlineBlank
                                    State.CHECKED -> MaterialSymbols.RoundedFilled.CheckBox
                                    State.INVERSED -> MaterialSymbols.RoundedFilled.DisabledByDefault
                                },
                                tint = when (state) {
                                    State.UNCHECKED -> MaterialTheme.colorScheme.onSurfaceVariant
                                    State.CHECKED -> appleColors.accent
                                    State.INVERSED -> appleColors.destructive
                                },
                                contentDescription = stringResource(
                                    when (state) {
                                        State.UNCHECKED -> MR.strings.disabled
                                        State.CHECKED -> MR.strings.disabled
                                        State.INVERSED -> MR.strings.disabled
                                    },
                                ),
                            )
                            Text(
                                text = itemLabel(item),
                                style = AppleTypography.body,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = {
                        haptics.lightImpact()
                        onDismissRequest()
                    },
                ) {
                    Text(
                        text = stringResource(MR.strings.action_cancel),
                        color = appleColors.accent,
                    )
                }
                ApplePillButton(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    onClick = {
                        haptics.confirm()
                        val included = items.mapIndexedNotNull { index, category ->
                            if (selected[index] == State.CHECKED) category else null
                        }
                        val excluded = items.mapIndexedNotNull { index, category ->
                            if (selected[index] == State.INVERSED) category else null
                        }
                        onValueChanged(included, excluded)
                    },
                ) {
                    Text(text = stringResource(MR.strings.action_ok))
                }
            }
        }
    }
}
