package eu.kanade.presentation.entries.manga

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AdaptiveSheet
import eu.kanade.presentation.more.settings.widget.TextPreferenceWidget
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun DuplicateMangaDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    onOpenManga: () -> Unit,
    onMigrate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val cardColor = if (appleColors.isDark) {
        appleColors.tertiaryGroupedBackground
    } else {
        appleColors.groupedBackground
    }

    AdaptiveSheet(
        modifier = modifier,
        onDismissRequest = onDismissRequest,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth(),
        ) {
            Text(
                modifier = Modifier.padding(horizontal = 4.dp),
                text = stringResource(MR.strings.are_you_sure),
                style = AppleTypography.title2,
            )

            Spacer(Modifier.height(6.dp))

            Text(
                modifier = Modifier.padding(horizontal = 4.dp),
                text = stringResource(MR.strings.confirm_add_duplicate_manga),
                style = AppleTypography.subheadline,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(16.dp))

            AppleGroupedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = AppleShapes.Medium,
                containerColor = cardColor,
            ) {
                TextPreferenceWidget(
                    title = stringResource(MR.strings.action_show_manga),
                    icon = Icons.Outlined.Book,
                    iconContainerColor = appleColors.accent,
                    onPreferenceClick = {
                        onDismissRequest()
                        onOpenManga()
                    },
                )

                AppleInsetDivider(startIndent = 56.dp)

                TextPreferenceWidget(
                    title = stringResource(MR.strings.action_migrate_duplicate),
                    icon = Icons.Outlined.SwapVert,
                    iconContainerColor = appleColors.accent,
                    onPreferenceClick = {
                        onDismissRequest()
                        onMigrate()
                    },
                )

                AppleInsetDivider(startIndent = 56.dp)

                TextPreferenceWidget(
                    title = stringResource(MR.strings.action_add_anyway),
                    icon = Icons.Outlined.Add,
                    iconContainerColor = appleColors.accent,
                    onPreferenceClick = {
                        onDismissRequest()
                        onConfirm()
                    },
                )
            }

            Spacer(Modifier.height(16.dp))

            ApplePillButton(
                onClick = onDismissRequest,
                containerColor = cardColor,
                contentColor = appleColors.accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            ) {
                Text(
                    text = stringResource(MR.strings.action_cancel),
                    style = AppleTypography.headline.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }
    }
}
