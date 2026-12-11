package eu.kanade.presentation.more.onboarding

import android.content.ActivityNotFoundException
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.more.settings.screen.SettingsDataScreen
import eu.kanade.tachiyomi.util.system.isTvBox
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.coroutines.flow.collectLatest
import mihon.app.di.appGraph
import tachiyomi.core.common.storage.AndroidStorageFolderProvider
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.i18n.stringResource

internal class StorageStep : OnboardingStep {

    private var _isComplete by mutableStateOf(false)

    override val isComplete: Boolean
        get() = _isComplete

    @Composable
    override fun Content() {
        val context = LocalContext.current
        val handler = LocalUriHandler.current
        val appleColors = LocalAppleColors.current

        val isTvBox = isTvBox(context)
        val storagePref = remember { context.appGraph.storagePreferences.baseStorageDirectory }
        val folderProvider = remember { AndroidStorageFolderProvider(context) }
        val pickStorageLocation = SettingsDataScreen.storageLocationPicker(storagePref)

        if (!storagePref.isSet()) {
            folderProvider.directory().mkdirs()
            storagePref.set(folderProvider.path())
            storagePref.changes()
        }

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(
                    MR.strings.onboarding_storage_info,
                    stringResource(MR.strings.app_name),
                    SettingsDataScreen.storageLocationText(storagePref),
                ),
                style = AppleTypography.subheadline,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (isTvBox) {
                if (!storagePref.isSet()) {
                    ApplePillButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val storage = folderProvider.directory()
                            if (!storage.exists()) {
                                storage.mkdirs()
                            }
                            storagePref.set(folderProvider.path())
                        },
                    ) {
                        Text(
                            text = stringResource(AYMR.strings.onboarding_storage_action_create_folder),
                            style = AppleTypography.headline,
                        )
                    }
                }
            } else {
                ApplePillButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        try {
                            pickStorageLocation.launch(null)
                        } catch (e: ActivityNotFoundException) {
                            context.toast(MR.strings.file_picker_error)
                        }
                    },
                ) {
                    Text(
                        text = stringResource(MR.strings.onboarding_storage_action_select),
                        style = AppleTypography.headline,
                    )
                }
            }

            AppleInsetDivider(
                startIndent = 0.dp,
                modifier = Modifier.padding(vertical = 4.dp),
            )

            Text(
                text = stringResource(MR.strings.onboarding_storage_help_info, stringResource(MR.strings.app_name)),
                style = AppleTypography.subheadline,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ApplePillButton(
                modifier = Modifier.fillMaxWidth(),
                containerColor = appleColors.tertiaryGroupedBackground,
                contentColor = MaterialTheme.colorScheme.onSurface,
                onClick = { handler.openUri(SettingsDataScreen.HELP_URL) },
            ) {
                Text(
                    text = stringResource(MR.strings.onboarding_storage_help_action),
                    style = AppleTypography.headline,
                )
            }
        }

        LaunchedEffect(Unit) {
            storagePref.changes()
                .collectLatest { _isComplete = storagePref.isSet() }
        }
    }
}
