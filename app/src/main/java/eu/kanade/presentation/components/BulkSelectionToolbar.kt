package eu.kanade.presentation.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.fill.Heart
import mihon.icons.phosphor.regular.SelectionAll
import mihon.icons.phosphor.regular.SelectionBackground
import tachiyomi.i18n.MR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleActivitySpinner
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.components.Pill
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun BulkSelectionToolbar(
    selectedCount: Int,
    isRunning: Boolean,
    onClickClearSelection: () -> Unit,
    onChangeCategoryClick: () -> Unit,
    onSelectAll: (() -> Unit)? = null,
    onReverseSelection: (() -> Unit)? = null,
) {
    val appleColors = LocalAppleColors.current
    val accent = if (appleColors.isDark == isSystemInDarkTheme()) {
        appleColors.accent
    } else {
        MaterialTheme.colorScheme.primary
    }

    AppBar(
        titleContent = {
            Pill(
                text = "$selectedCount",
                color = accent.copy(alpha = 0.16f),
                contentColor = accent,
                style = AppleTypography.headline.tabular(),
            )
        },
        actions = {
            AppBarActions(
                actions = persistentListOf<AppBar.AppBarAction>()
                    .builder()
                    .apply {
                        /*
                        if (onSelectAll != null) {
                            add(
                                AppBar.Action(
                                    title = stringResource(MR.strings.action_select_all),
                                    icon = Phosphor.Regular.SelectionAll,
                                    onClick = onSelectAll,
                                ),
                            )
                        }
                        if (onReverseSelection != null) {
                            add(
                                AppBar.Action(
                                    title = stringResource(MR.strings.action_select_inverse),
                                    icon = Phosphor.Regular.SelectionBackground,
                                    onClick = onReverseSelection,
                                ),
                            )
                        }
                         */
                        if (isRunning) {
                            add(
                                AppBar.ActionCompose(
                                    title = stringResource(TLMR.strings.action_bulk_select),
                                ) {
                                    AppleActivitySpinner(
                                        modifier = Modifier
                                            .padding(horizontal = 12.dp)
                                            .size(20.dp),
                                        color = LocalContentColor.current,
                                    )
                                },
                            )
                        } else {
                            add(
                                AppBar.Action(
                                    title = stringResource(MR.strings.add_to_library),
                                    icon = Phosphor.Fill.Heart,
                                    onClick = {
                                        if (selectedCount > 0) {
                                            onChangeCategoryClick()
                                        }
                                    },
                                ),
                            )
                        }
                    }.build(),
            )
        },
        isActionMode = true,
        onCancelActionMode = onClickClearSelection,
    )
}

@Preview
@Composable
private fun SelectionToolbarPreview() {
    Column {
        BulkSelectionToolbar(
            selectedCount = 9,
            isRunning = false,
            onClickClearSelection = {},
            onChangeCategoryClick = {},
        )
        BulkSelectionToolbar(
            selectedCount = 9,
            isRunning = true,
            onClickClearSelection = {},
            onChangeCategoryClick = {},
        )
    }
}
