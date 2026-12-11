package eu.kanade.presentation.more.settings.screen.debug

import android.os.Build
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.profileinstaller.ProfileVerifier
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.more.settings.screen.about.getFormattedBuildTime
import eu.kanade.presentation.more.settings.screen.about.getVersionName
import eu.kanade.presentation.util.rememberIs24HourSystem
import eu.kanade.tachiyomi.util.system.DeviceUtil
import eu.kanade.tachiyomi.util.system.WebViewUtil
import eu.kanade.tachiyomi.util.system.copyToClipboard
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch
import mihon.app.di.appGraph
import mihon.core.common.FeatureFlags
import mihon.core.navigation.BackupSchemaRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.WorkerInfoRoute
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Autorenew
import mihon.icons.materialsymbols.rounded.Code
import mihon.icons.materialsymbols.rounded.KeyboardArrowRight
import mihon.icons.materialsymbols.rounded.Schedule
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleIconBadge
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import tachiyomi.presentation.core.util.plus

@Composable
fun DebugInfoScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val is24HourSystem = rememberIs24HourSystem()

    val installationIdPref = remember { context.appGraph.basePreferences.installationId }
    val installationId by installationIdPref.collectAsState()
    val profileStatus = rememberProfileVerifierStatus()
    val webViewVersion = getWebViewVersion()
    val deviceInfoRows = remember { buildDeviceInfoRows() }

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = {
            AppBar(
                title = stringResource(MR.strings.pref_debug_info),
                navigateUp = navigator::pop,
                scrollBehavior = it,
            )
        },
    ) { contentPadding ->
        ScrollbarLazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding + PaddingValues(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item(key = "debug_tools") {
                AppleGroupedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = AppleShapes.Medium,
                ) {
                    DebugNavigationRow(
                        title = WorkerInfoRoute.TITLE,
                        icon = MaterialSymbols.Rounded.Schedule,
                        badgeColor = appleColors.accent,
                        onClick = { navigator.push(WorkerInfoRoute) },
                    )
                    AppleInsetDivider(startIndent = 56.dp)
                    DebugNavigationRow(
                        title = BackupSchemaRoute.TITLE,
                        icon = MaterialSymbols.Rounded.Code,
                        badgeColor = Color(0xFF5856D6),
                        onClick = { navigator.push(BackupSchemaRoute) },
                    )
                }
            }

            item(key = "app_info") {
                DebugSectionHeader(title = "App info")
                AppleGroupedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = AppleShapes.Medium,
                ) {
                    DebugStatRow(
                        title = "Version",
                        value = getVersionName(context, false),
                    )
                    AppleInsetDivider(startIndent = 16.dp)
                    DebugStatRow(
                        title = "Build time",
                        // Keyed on the system 12/24h setting, which can change while the app is backgrounded.
                        // Date/time prefs only change in Appearance, which recreates this screen on return.
                        value = remember(is24HourSystem) { getFormattedBuildTime(context) },
                    )
                    AppleInsetDivider(startIndent = 16.dp)
                    DebugStatRow(
                        title = "Installation ID",
                        value = installationId,
                        onClick = {
                            haptics.contextClick()
                            context.copyToClipboard(installationId, installationId)
                        },
                        trailingContent = {
                            IconButton(
                                onClick = {
                                    haptics.contextClick()
                                    scope.launch {
                                        installationIdPref.set(FeatureFlags.newInstallationId())
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Autorenew,
                                    tint = appleColors.accent,
                                    contentDescription = "Regenerate installation ID",
                                )
                            }
                        },
                    )
                    AppleInsetDivider(startIndent = 16.dp)
                    DebugStatRow(
                        title = "Profile compilation status",
                        value = profileStatus,
                    )
                    AppleInsetDivider(startIndent = 16.dp)
                    DebugStatRow(
                        title = "WebView version",
                        value = webViewVersion,
                    )
                }
            }

            item(key = "device_info") {
                DebugSectionHeader(title = "Device info")
                AppleGroupedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = AppleShapes.Medium,
                ) {
                    deviceInfoRows.forEachIndexed { index, (title, value) ->
                        if (index > 0) {
                            AppleInsetDivider(startIndent = 16.dp)
                        }
                        DebugStatRow(
                            title = title,
                            value = value,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DebugSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = AppleTypography.footnote.copy(
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.04.em,
        ),
        modifier = Modifier.padding(start = 32.dp, end = 32.dp, top = 16.dp, bottom = 6.dp),
    )
}

@Composable
private fun DebugNavigationRow(
    title: String,
    icon: ImageVector,
    badgeColor: Color,
    onClick: () -> Unit,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 50.dp)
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
        Text(
            text = title,
            style = AppleTypography.body,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = MaterialSymbols.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun DebugStatRow(
    title: String,
    value: String,
    onClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val rowModifier = if (onClick != null) {
        Modifier
            .applePressable(
                pressedScale = 0.985f,
                interactionSource = interactionSource,
            )
            .clickable(
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .then(rowModifier)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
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
                text = value,
                style = AppleTypography.footnote.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        trailingContent?.invoke()
    }
}

@Composable
@ReadOnlyComposable
private fun getWebViewVersion(): String {
    return WebViewUtil.getVersion(LocalContext.current)
}

@Composable
private fun rememberProfileVerifierStatus(): String {
    val status by produceState(initialValue = "-") {
        val result = ProfileVerifier.getCompilationStatusAsync().await().profileInstallResultCode
        value = when (result) {
            ProfileVerifier.CompilationStatus
                .RESULT_CODE_NO_PROFILE_INSTALLED,
            -> "No profile installed"

            ProfileVerifier.CompilationStatus
                .RESULT_CODE_COMPILED_WITH_PROFILE,
            -> "Compiled"

            ProfileVerifier.CompilationStatus
                .RESULT_CODE_COMPILED_WITH_PROFILE_NON_MATCHING,
            -> "Compiled non-matching"

            ProfileVerifier.CompilationStatus
                .RESULT_CODE_ERROR_CACHE_FILE_EXISTS_BUT_CANNOT_BE_READ,
            ProfileVerifier.CompilationStatus
                .RESULT_CODE_ERROR_CANT_WRITE_PROFILE_VERIFICATION_RESULT_CACHE_FILE,
            ProfileVerifier.CompilationStatus
                .RESULT_CODE_ERROR_PACKAGE_NAME_DOES_NOT_EXIST,
            -> "Error $result"

            ProfileVerifier.CompilationStatus
                .RESULT_CODE_ERROR_UNSUPPORTED_API_VERSION,
            -> "Not supported"

            ProfileVerifier.CompilationStatus
                .RESULT_CODE_PROFILE_ENQUEUED_FOR_COMPILATION,
            -> "Pending compilation"

            ProfileVerifier.CompilationStatus.RESULT_CODE_ERROR_NO_PROFILE_EMBEDDED -> "No profile embedded"

            else -> "Unknown code $result"
        }
    }
    return status
}

private fun buildDeviceInfoRows(): List<Pair<String, String>> = buildList {
    add("Model" to "${Build.MANUFACTURER} ${Build.MODEL} (${Build.DEVICE})")

    if (DeviceUtil.oneUiVersion != null) {
        add("OneUI version" to "${DeviceUtil.oneUiVersion}")
    } else if (DeviceUtil.miuiMajorVersion != null) {
        add("MIUI version" to "${DeviceUtil.miuiMajorVersion}")
    }

    val androidVersion = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Build.VERSION.RELEASE_OR_PREVIEW_DISPLAY
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Build.VERSION.RELEASE_OR_CODENAME
    } else {
        Build.VERSION.RELEASE
    }
    add("Android version" to "$androidVersion (${Build.DISPLAY})")
}
