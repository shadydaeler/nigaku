package eu.kanade.presentation.track

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Check
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.WheelNumberPicker
import tachiyomi.presentation.core.components.WheelTextPicker
import tachiyomi.presentation.core.components.material.AlertDialogContent
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun TrackStatusSelector(
    selection: Long,
    onSelectionChange: (Long) -> Unit,
    selections: Map<Long, StringResource?>,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val entries = remember(selections) { selections.entries.toList() }

    BaseSelector(
        title = stringResource(MR.strings.status),
        content = {
            val state = rememberLazyListState()
            AppleGroupedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = AppleShapes.Medium,
                containerColor = appleColors.tertiaryGroupedBackground,
            ) {
                ScrollbarLazyColumn(
                    state = state,
                    modifier = Modifier.heightIn(max = 320.dp),
                ) {
                    itemsIndexed(entries) { index, (key, value) ->
                        if (index > 0) {
                            AppleInsetDivider(startIndent = 16.dp)
                        }
                        val isSelected = selection == key
                        val interactionSource = remember { MutableInteractionSource() }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .applePressable(pressedScale = 0.985f, interactionSource = interactionSource)
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = {
                                        haptics.segmentTick()
                                        onSelectionChange(key)
                                    },
                                )
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        ) {
                            Text(
                                text = value?.let { stringResource(it) } ?: "",
                                style = AppleTypography.body.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                ),
                                color = if (isSelected) appleColors.accent else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Check,
                                    contentDescription = stringResource(MR.strings.selected),
                                    tint = appleColors.accent,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
        onConfirm = onConfirm,
        onDismissRequest = onDismissRequest,
    )
}

@Composable
fun TrackItemSelector(
    selection: Int,
    onSelectionChange: (Int) -> Unit,
    range: Iterable<Int>,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    isManga: Boolean,
) {
    val titleText = if (isManga) MR.strings.chapters else AYMR.strings.episodes
    BaseSelector(
        title = stringResource(titleText),
        content = {
            WheelNumberPicker(
                items = range.toList(),
                modifier = Modifier.align(Alignment.Center),
                startIndex = selection,
                onSelectionChanged = { onSelectionChange(it) },
            )
        },
        onConfirm = onConfirm,
        onDismissRequest = onDismissRequest,
    )
}

@Composable
fun TrackScoreSelector(
    selection: String,
    onSelectionChange: (String) -> Unit,
    selections: List<String>,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val initialSelection = remember { selection }
    val (displayedSelections, startIndex) = remember(selections, initialSelection) {
        buildScoreSelections(selections, initialSelection)
    }

    BaseSelector(
        title = stringResource(MR.strings.score),
        content = {
            WheelTextPicker(
                items = displayedSelections,
                modifier = Modifier.align(Alignment.Center),
                startIndex = startIndex,
                onSelectionChanged = { onSelectionChange(displayedSelections[it]) },
            )
        },
        onConfirm = onConfirm,
        onDismissRequest = onDismissRequest,
    )
}

internal fun buildScoreSelections(
    selections: List<String>,
    initialSelection: String,
): Pair<List<String>, Int> {
    if (initialSelection.isEmpty() || initialSelection in selections) {
        val startIndex = selections.indexOf(initialSelection).takeIf { it > 0 } ?: (selections.size / 2)
        return selections to startIndex
    }

    val numeric = initialSelection.toDoubleOrNull()
    if (numeric != null) {
        val insertAt = selections.indexOfFirst {
            (it.toDoubleOrNull() ?: Double.NEGATIVE_INFINITY) > numeric
        }.let { if (it < 0) selections.size else it }
        val updated = selections.toMutableList().apply { add(insertAt, initialSelection) }
        return updated to insertAt
    }

    return (listOf(initialSelection) + selections) to 0
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackDateSelector(
    title: String,
    initialSelectedDateMillis: Long,
    selectableDates: SelectableDates,
    onConfirm: (Long) -> Unit,
    onRemove: (() -> Unit)?,
    onDismissRequest: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialSelectedDateMillis,
        selectableDates = selectableDates,
    )
    AlertDialogContent(
        modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars),
        title = {
            Text(
                text = title,
                style = AppleTypography.title3,
            )
        },
        content = {
            Column {
                DatePicker(
                    state = pickerState,
                    title = null,
                    headline = null,
                    showModeToggle = false,
                )
                AppleInsetDivider(startIndent = 0.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(
                        MaterialTheme.padding.small,
                        Alignment.End,
                    ),
                ) {
                    if (onRemove != null) {
                        TextButton(
                            onClick = {
                                haptics.lightImpact()
                                onRemove()
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = appleColors.destructive),
                        ) {
                            Text(text = stringResource(MR.strings.action_remove))
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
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
                            onConfirm(pickerState.selectedDateMillis!!)
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                    ) {
                        Text(
                            text = stringResource(MR.strings.action_ok),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        },
    )
}

@Composable
fun BaseSelector(
    title: String,
    content: @Composable BoxScope.() -> Unit,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    thirdButton: @Composable (RowScope.() -> Unit)? = null,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    AlertDialogContent(
        modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars),
        title = {
            Text(
                text = title,
                style = AppleTypography.title3,
            )
        },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                content = content,
            )
        },
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    MaterialTheme.padding.small,
                    Alignment.End,
                ),
            ) {
                if (thirdButton != null) {
                    thirdButton()
                    Spacer(modifier = Modifier.weight(1f))
                }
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
                        onConfirm()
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

@PreviewLightDark
@Composable
private fun TrackStatusSelectorPreviews() {
    TachiyomiPreviewTheme {
        Surface {
            TrackStatusSelector(
                selection = 1,
                onSelectionChange = {},
                selections = mapOf(
                    // Anilist values
                    1L to MR.strings.reading,
                    2L to MR.strings.plan_to_read,
                    3L to MR.strings.completed,
                    4L to MR.strings.on_hold,
                    5L to MR.strings.dropped,
                    6L to MR.strings.repeating,
                    7L to AYMR.strings.watching,
                    8L to AYMR.strings.plan_to_watch,
                ),
                onConfirm = {},
                onDismissRequest = {},
            )
        }
    }
}
