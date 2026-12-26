package eu.kanade.presentation.more

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.VideoSettings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.domain.ui.model.NavStyle
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.core.common.Constants
import eu.kanade.tachiyomi.ui.home.LocalFloatingBottomBarHeight
import eu.kanade.tachiyomi.ui.more.DownloadQueueState
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.Help
import mihon.icons.materialsymbols.automirroredrounded.Label
import mihon.icons.materialsymbols.rounded.CloudOff
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.Info
import mihon.icons.materialsymbols.rounded.KeyboardArrowRight
import mihon.icons.materialsymbols.rounded.QueryStats
import mihon.icons.materialsymbols.rounded.Settings
import mihon.icons.materialsymbols.rounded.Storage
import mihon.icons.materialsymbols.rounded.VolunteerActivism
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleIconBadge
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleSwitch
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.plus

private val AppleBlue = Color(0xFF007AFF)
private val AppleIndigo = Color(0xFF5856D6)
private val AppleTeal = Color(0xFF30B0C7)
private val AppleOrange = Color(0xFFFF9500)
private val AppleGreen = Color(0xFF34C759)
private val ApplePurple = Color(0xFFAF52DE)
private val AppleGray = Color(0xFF8E8E93)
private val ApplePink = Color(0xFFFF2D55)

@Composable
fun MoreScreen(
    downloadQueueStateProvider: () -> DownloadQueueState,
    downloadedOnly: Boolean,
    onDownloadedOnlyChange: (Boolean) -> Unit,
    incognitoMode: Boolean,
    onIncognitoModeChange: (Boolean) -> Unit,
    // SY -->
    showNavUpdates: Boolean,
    showNavHistory: Boolean,
    // SY <--
    navStyle: NavStyle,
    onClickAlt: () -> Unit,
    onClickDownloadQueue: () -> Unit,
    onClickCategories: () -> Unit,
    onClickStats: () -> Unit,
    onClickNetworkStream: () -> Unit,
    onClickStorage: () -> Unit,
    onClickDataAndStorage: () -> Unit,
    onClickPlayerSettings: () -> Unit,
    onClickSettings: () -> Unit,
    onClickSupport: () -> Unit,
    onClickAbout: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val appleColors = LocalAppleColors.current
    val floatingBottomBarHeight = LocalFloatingBottomBarHeight.current

    Scaffold(
        containerColor = appleColors.groupedBackground,
    ) { contentPadding ->
        ScrollbarLazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding + PaddingValues(
                top = 12.dp,
                bottom = 12.dp + floatingBottomBarHeight,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                LogoHeader(
                    iconPadding = PaddingValues(vertical = 16.dp),
                )
            }

            item {
                AppleGroupedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    MoreSwitchRow(
                        title = stringResource(MR.strings.label_downloaded_only),
                        subtitle = stringResource(MR.strings.downloaded_only_summary),
                        icon = MaterialSymbols.Rounded.CloudOff,
                        badgeColor = AppleTeal,
                        checked = downloadedOnly,
                        onCheckedChange = onDownloadedOnlyChange,
                    )
                    AppleInsetDivider(startIndent = 56.dp)
                    MoreSwitchRow(
                        title = stringResource(MR.strings.pref_incognito_mode),
                        subtitle = stringResource(AYMR.strings.pref_incognito_mode_summary),
                        icon = ImageVector.vectorResource(R.drawable.ic_glasses_24dp),
                        badgeColor = ApplePurple,
                        checked = incognitoMode,
                        onCheckedChange = onIncognitoModeChange,
                    )
                }
            }

            item {
                val downloadQueueState = downloadQueueStateProvider()
                AppleGroupedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    MoreNavigationRow(
                        title = navStyle.moreTab.options(isSelected = false).title,
                        icon = navStyle.moreIcon,
                        badgeColor = AppleBlue,
                        onClick = onClickAlt,
                    )
                    AppleInsetDivider(startIndent = 56.dp)
                    MoreNavigationRow(
                        title = stringResource(MR.strings.label_download_queue),
                        icon = MaterialSymbols.Rounded.Download,
                        badgeColor = AppleGreen,
                        trailingContent = {
                            DownloadQueueStatusPill(state = downloadQueueState)
                        },
                        onClick = onClickDownloadQueue,
                    )
                    AppleInsetDivider(startIndent = 56.dp)
                    MoreNavigationRow(
                        title = stringResource(AYMR.strings.general_categories),
                        icon = MaterialSymbols.AutoMirroredRounded.Label,
                        badgeColor = AppleOrange,
                        onClick = onClickCategories,
                    )
                    AppleInsetDivider(startIndent = 56.dp)
                    MoreNavigationRow(
                        title = stringResource(MR.strings.label_stats),
                        icon = MaterialSymbols.Rounded.QueryStats,
                        badgeColor = AppleIndigo,
                        onClick = onClickStats,
                    )
                    AppleInsetDivider(startIndent = 56.dp)
                    MoreNavigationRow(
                        title = stringResource(TLMR.strings.network_stream),
                        subtitle = stringResource(TLMR.strings.network_stream_summary),
                        icon = Icons.Outlined.Link,
                        badgeColor = AppleTeal,
                        onClick = onClickNetworkStream,
                    )
                    AppleInsetDivider(startIndent = 56.dp)
                    MoreNavigationRow(
                        title = stringResource(MR.strings.label_data_storage),
                        icon = MaterialSymbols.Rounded.Storage,
                        badgeColor = AppleBlue,
                        onClick = onClickDataAndStorage,
                    )
                }
            }

            item {
                AppleGroupedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    MoreNavigationRow(
                        title = stringResource(MR.strings.label_settings),
                        icon = MaterialSymbols.Rounded.Settings,
                        badgeColor = AppleGray,
                        onClick = onClickSettings,
                    )
                    AppleInsetDivider(startIndent = 56.dp)
                    MoreNavigationRow(
                        title = stringResource(AYMR.strings.label_player_settings),
                        icon = Icons.Outlined.VideoSettings,
                        badgeColor = AppleIndigo,
                        onClick = onClickPlayerSettings,
                    )
                    AppleInsetDivider(startIndent = 56.dp)
                    MoreNavigationRow(
                        title = stringResource(MR.strings.label_support_us),
                        icon = MaterialSymbols.Rounded.VolunteerActivism,
                        badgeColor = ApplePink,
                        onClick = onClickSupport,
                    )
                    AppleInsetDivider(startIndent = 56.dp)
                    MoreNavigationRow(
                        title = stringResource(MR.strings.pref_category_about),
                        icon = MaterialSymbols.Rounded.Info,
                        badgeColor = AppleGray,
                        onClick = onClickAbout,
                    )
                    AppleInsetDivider(startIndent = 56.dp)
                    MoreNavigationRow(
                        title = stringResource(MR.strings.label_help),
                        icon = MaterialSymbols.AutoMirroredRounded.Help,
                        badgeColor = AppleBlue,
                        onClick = { uriHandler.openUri(Constants.URL_HELP) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreSwitchRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeColor: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .toggleable(
                value = checked,
                onValueChange = { newValue ->
                    if (newValue) haptics.toggleOn() else haptics.toggleOff()
                    onCheckedChange(newValue)
                },
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppleIconBadge(
            icon = icon,
            containerColor = badgeColor,
            size = 28.dp,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = AppleTypography.body,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = AppleTypography.footnote,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        AppleSwitch(
            checked = checked,
            onCheckedChange = null,
        )
    }
}

@Composable
private fun MoreNavigationRow(
    title: String,
    icon: ImageVector,
    badgeColor: Color,
    onClick: () -> Unit,
    subtitle: String? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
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
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppleIconBadge(
            icon = icon,
            containerColor = badgeColor,
            size = 28.dp,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = AppleTypography.body,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = AppleTypography.footnote,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (trailingContent != null) {
            trailingContent()
        }
        Icon(
            imageVector = MaterialSymbols.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun DownloadQueueStatusPill(state: DownloadQueueState) {
    val appleColors = LocalAppleColors.current
    val (label, bgColor, textColor) = when (state) {
        DownloadQueueState.Stopped -> return

        is DownloadQueueState.Paused -> {
            val pending = state.pending
            val text = if (pending == 0) {
                stringResource(MR.strings.paused)
            } else {
                "${stringResource(MR.strings.paused)} • ${
                    pluralStringResource(
                        MR.plurals.download_queue_summary,
                        count = pending,
                        pending,
                    )
                }"
            }
            Triple(
                text,
                AppleOrange.copy(alpha = 0.14f),
                AppleOrange,
            )
        }

        is DownloadQueueState.Downloading -> {
            val pending = state.pending
            Triple(
                pluralStringResource(
                    MR.plurals.download_queue_summary,
                    count = pending,
                    pending,
                ),
                appleColors.accent.copy(alpha = 0.14f),
                appleColors.accent,
            )
        }
    }

    Box(
        modifier = Modifier
            .clip(AppleShapes.Capsule)
            .background(color = bgColor, shape = AppleShapes.Capsule)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = AppleTypography.caption1.tabular(),
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
