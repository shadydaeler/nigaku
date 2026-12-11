package mihon.feature.support

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AppBar
import eu.kanade.tachiyomi.core.common.Constants
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.OpenInNew
import mihon.icons.simpleicons.Discord
import mihon.icons.simpleicons.OpenCollective
import mihon.icons.simpleicons.Patreon
import mihon.icons.simpleicons.SimpleIcons
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleIconBadge
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.plus

private val PatreonCoral = Color(0xFFFF424D)
private val OpenCollectiveBlue = Color(0xFF007AFF)
private val DiscordIndigo = Color(0xFF5865F2)

@Composable
fun SupportUsScreen() {
    val navigator = LocalNavigator.current
    val uriHandler = LocalUriHandler.current
    val appleColors = LocalAppleColors.current

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.label_support_us),
                navigateUp = navigator::pop,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(paddingValues + PaddingValues(horizontal = 16.dp, vertical = 16.dp)),
        ) {
            Text(
                text = stringResource(MR.strings.supportUsScreen_perks),
                style = AppleTypography.subheadline,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            AppleGroupedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = AppleShapes.Medium,
            ) {
                SupportRow(
                    icon = SimpleIcons.Patreon,
                    badgeColor = PatreonCoral,
                    title = stringResource(MR.strings.supportUsScreen_donationPlatform_patreon),
                    onClick = { uriHandler.openUri(Constants.URL_DONATE_PATREON) },
                )
                AppleInsetDivider(startIndent = 56.dp)
                SupportRow(
                    icon = SimpleIcons.OpenCollective,
                    badgeColor = OpenCollectiveBlue,
                    title = stringResource(MR.strings.supportUsScreen_donationPlatform_opencollective),
                    onClick = { uriHandler.openUri(Constants.URL_DONATE_OPENCOLLECTIVE) },
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 4.dp),
            ) {
                Text(
                    text = stringResource(MR.strings.supportUsScreen_currentlySupportedBy, 200),
                    style = AppleTypography.footnote,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(MR.strings.supportUsScreen_contactForDetailsMessage),
                    style = AppleTypography.footnote,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AppleGroupedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = AppleShapes.Medium,
            ) {
                SupportRow(
                    icon = SimpleIcons.Discord,
                    badgeColor = DiscordIndigo,
                    title = stringResource(MR.strings.supportUsScreen_contactPlatform),
                    onClick = { uriHandler.openUri(Constants.URL_DISCORD) },
                )
            }
        }
    }
}

@Composable
private fun SupportRow(
    icon: ImageVector,
    badgeColor: Color,
    title: String,
    onClick: () -> Unit,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .applePressable(
                pressedScale = 0.985f,
                interactionSource = interactionSource,
            )
            .clickable(
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptics.lightImpact()
                    onClick()
                },
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppleIconBadge(
            icon = icon,
            containerColor = badgeColor,
            size = 28.dp,
        )
        Text(
            text = title,
            style = AppleTypography.body,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = MaterialSymbols.AutoMirroredRounded.OpenInNew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}
