package eu.kanade.presentation.more.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.i18n.stringResource

internal class GuidesStep(
    private val onRestoreBackup: () -> Unit,
) : OnboardingStep {

    override val isComplete: Boolean = true

    @Composable
    override fun Content() {
        val handler = LocalUriHandler.current
        val appleColors = LocalAppleColors.current

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(MR.strings.onboarding_guides_new_user, stringResource(MR.strings.app_name)),
                style = AppleTypography.subheadline,
                color = MaterialTheme.colorScheme.onSurface,
            )
            ApplePillButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { handler.openUri(GETTING_STARTED_URL) },
            ) {
                Text(
                    text = stringResource(MR.strings.getting_started_guide),
                    style = AppleTypography.headline,
                )
            }

            AppleInsetDivider(
                startIndent = 0.dp,
                modifier = Modifier.padding(vertical = 4.dp),
            )

            Text(
                text = stringResource(MR.strings.onboarding_guides_returning_user, stringResource(MR.strings.app_name)),
                style = AppleTypography.subheadline,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ApplePillButton(
                modifier = Modifier.fillMaxWidth(),
                containerColor = appleColors.tertiaryGroupedBackground,
                contentColor = MaterialTheme.colorScheme.onSurface,
                onClick = onRestoreBackup,
            ) {
                Text(
                    text = stringResource(MR.strings.pref_restore_backup),
                    style = AppleTypography.headline,
                )
            }
        }
    }
}

const val GETTING_STARTED_URL = "https://aniyomi.org/docs/guides/getting-started"

@PreviewLightDark
@Composable
private fun GuidesStepPreview() {
    TachiyomiPreviewTheme {
        GuidesStep(
            onRestoreBackup = {},
        ).Content()
    }
}
