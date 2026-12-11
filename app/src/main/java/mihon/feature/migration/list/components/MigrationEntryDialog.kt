package mihon.feature.migration.list.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.AlertDialogContent
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MigrationEntryDialog(
    onDismissRequest: () -> Unit,
    copy: Boolean,
    totalCount: Int,
    skippedCount: Int,
    onMigrate: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        AlertDialogContent(
            title = {
                Text(
                    text = pluralStringResource(
                        resource = if (copy) {
                            MR.plurals.migrationListScreen_migrateDialog_copyTitle
                        } else {
                            MR.plurals.migrationListScreen_migrateDialog_migrateTitle
                        },
                        count = totalCount,
                        totalCount,
                    ),
                )
            },
            text = if (skippedCount > 0) {
                {
                    Text(
                        text = pluralStringResource(
                            resource = MR.plurals.migrationListScreen_migrateDialog_skipText,
                            count = skippedCount,
                            skippedCount,
                        ),
                    )
                }
            } else {
                {}
            },
            buttons = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(
                        onClick = {
                            haptics.lightImpact()
                            onDismissRequest()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                    ) {
                        Text(text = stringResource(MR.strings.migrationListScreen_migrateDialog_cancelLabel))
                    }
                    TextButton(
                        onClick = {
                            haptics.confirm()
                            onMigrate()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                    ) {
                        Text(
                            text = stringResource(
                                resource = if (copy) {
                                    MR.strings.migrationListScreen_migrateDialog_copyLabel
                                } else {
                                    MR.strings.migrationListScreen_migrateDialog_migrateLabel
                                },
                            ),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
        )
    }
}
