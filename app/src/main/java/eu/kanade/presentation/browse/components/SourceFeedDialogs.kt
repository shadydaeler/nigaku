package eu.kanade.presentation.browse.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AdaptiveSheet
import eu.kanade.presentation.components.TabbedDialogPaddings
import eu.kanade.presentation.more.settings.widget.TextPreferenceWidget
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.ArrowDownward
import mihon.icons.materialsymbols.rounded.ArrowUpward
import mihon.icons.materialsymbols.rounded.Delete
import tachiyomi.domain.source.anime.model.FeedSavedSearch
import tachiyomi.i18n.MR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.AlertDialogContent
import tachiyomi.presentation.core.i18n.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceFeedAddDialog(
    onDismissRequest: () -> Unit,
    name: String,
    addFeed: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        AlertDialogContent(
            title = {
                Text(text = stringResource(TLMR.strings.feed))
            },
            text = {
                Text(text = stringResource(TLMR.strings.feed_add, name))
            },
            buttons = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                            addFeed()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                    ) {
                        Text(
                            text = stringResource(MR.strings.action_add),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceFeedDeleteDialog(
    onDismissRequest: () -> Unit,
    deleteFeed: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        AlertDialogContent(
            title = {
                Text(text = stringResource(TLMR.strings.feed))
            },
            text = {
                Text(text = stringResource(TLMR.strings.feed_delete))
            },
            buttons = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                            deleteFeed()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.destructive),
                    ) {
                        Text(
                            text = stringResource(MR.strings.action_delete),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
        )
    }
}

// KMK -->
private val TitlePadding = PaddingValues(bottom = 12.dp, top = 8.dp)

@Composable
fun FeedActionsDialog(
    feed: FeedSavedSearch,
    title: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onDismissRequest: () -> Unit,
    onClickDelete: (FeedSavedSearch) -> Unit,
    onMoveUp: (FeedSavedSearch) -> Unit,
    onMoveDown: (FeedSavedSearch) -> Unit,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    AdaptiveSheet(
        modifier = modifier,
        onDismissRequest = onDismissRequest,
    ) {
        Column(
            modifier = Modifier
                .padding(
                    vertical = TabbedDialogPaddings.Vertical,
                    horizontal = TabbedDialogPaddings.Horizontal,
                )
                .fillMaxWidth(),
        ) {
            Text(
                modifier = Modifier.padding(TitlePadding),
                text = title,
                style = AppleTypography.title3,
            )

            AppleGroupedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = AppleShapes.Medium,
                containerColor = appleColors.tertiaryGroupedBackground,
            ) {
                if (canMoveUp) {
                    TextPreferenceWidget(
                        title = stringResource(TLMR.strings.action_move_up),
                        icon = MaterialSymbols.Rounded.ArrowUpward,
                        onPreferenceClick = {
                            haptics.contextClick()
                            onDismissRequest()
                            onMoveUp(feed)
                        },
                    )
                    AppleInsetDivider(startIndent = 52.dp)
                }

                if (canMoveDown) {
                    TextPreferenceWidget(
                        title = stringResource(TLMR.strings.action_move_down),
                        icon = MaterialSymbols.Rounded.ArrowDownward,
                        onPreferenceClick = {
                            haptics.contextClick()
                            onDismissRequest()
                            onMoveDown(feed)
                        },
                    )
                    AppleInsetDivider(startIndent = 52.dp)
                }

                TextPreferenceWidget(
                    title = stringResource(MR.strings.action_delete),
                    icon = MaterialSymbols.Rounded.Delete,
                    iconTint = appleColors.destructive,
                    onPreferenceClick = {
                        haptics.lightImpact()
                        onDismissRequest()
                        onClickDelete(feed)
                    },
                )
            }

            Spacer(Modifier.height(16.dp))

            ApplePillButton(
                onClick = onDismissRequest,
                containerColor = appleColors.tertiaryGroupedBackground,
                contentColor = appleColors.accent,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        }
    }
}

@Preview
@Composable
private fun FeedActionsDialogPreview() {
    FeedActionsDialog(
        feed = FeedSavedSearch(
            id = 1,
            source = 1,
            savedSearch = null,
            global = false,
            feedOrder = 0,
        ),
        title = "Feed 1",
        canMoveUp = true,
        canMoveDown = true,
        onDismissRequest = { },
        onClickDelete = { },
        onMoveUp = { },
        onMoveDown = { },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedSortAlphabeticallyDialog(
    onDismissRequest: () -> Unit,
    onSort: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        AlertDialogContent(
            title = {
                Text(text = stringResource(TLMR.strings.action_sort_feed))
            },
            text = {
                Text(text = stringResource(TLMR.strings.sort_feed_confirmation))
            },
            buttons = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                            onSort()
                            onDismissRequest()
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
}
// KMK <--
