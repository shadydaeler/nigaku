package eu.kanade.presentation.entries.anime

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AdaptiveSheet
import eu.kanade.presentation.components.TabbedDialogPaddings
import eu.kanade.presentation.more.settings.widget.TextPreferenceWidget
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Add
import mihon.icons.materialsymbols.rounded.SwapCalls
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun DuplicateAnimeDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    onOpenAnime: () -> Unit,
    onMigrate: () -> Unit,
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
                    horizontal = 16.dp,
                )
                .fillMaxWidth(),
        ) {
            Text(
                modifier = Modifier.padding(TitlePadding),
                text = stringResource(MR.strings.are_you_sure),
                style = AppleTypography.title2,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = stringResource(MR.strings.confirm_add_duplicate_manga),
                style = AppleTypography.subheadline,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            Spacer(Modifier.height(PaddingSize))

            AppleGroupedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = AppleShapes.Medium,
                containerColor = appleColors.tertiaryGroupedBackground,
            ) {
                TextPreferenceWidget(
                    title = stringResource(MR.strings.action_show_manga),
                    icon = Icons.Outlined.Book,
                    onPreferenceClick = {
                        haptics.lightImpact()
                        onDismissRequest()
                        onOpenAnime()
                    },
                )

                AppleInsetDivider(startIndent = 52.dp)

                TextPreferenceWidget(
                    title = stringResource(MR.strings.action_migrate_duplicate),
                    icon = MaterialSymbols.Rounded.SwapCalls,
                    onPreferenceClick = {
                        haptics.lightImpact()
                        onDismissRequest()
                        onMigrate()
                    },
                )

                AppleInsetDivider(startIndent = 52.dp)

                TextPreferenceWidget(
                    title = stringResource(MR.strings.action_add_anyway),
                    icon = MaterialSymbols.Rounded.Add,
                    onPreferenceClick = {
                        haptics.confirm()
                        onDismissRequest()
                        onConfirm()
                    },
                )
            }

            Row(
                modifier = Modifier
                    .padding(ButtonPadding)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                ApplePillButton(
                    onClick = onDismissRequest,
                    containerColor = appleColors.tertiaryGroupedBackground,
                    contentColor = appleColors.accent,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(MR.strings.action_cancel),
                        style = AppleTypography.headline.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
        }
    }
}

private val PaddingSize = 16.dp

private val ButtonPadding = PaddingValues(top = 16.dp, bottom = 12.dp)
private val TitlePadding = PaddingValues(start = 4.dp, end = 4.dp, bottom = 10.dp, top = 8.dp)
