package eu.kanade.presentation.browse.manga

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.DisplayMetrics
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import eu.kanade.domain.extension.manga.interactor.MangaExtensionSourceItem
import eu.kanade.presentation.browse.BrowseGroupedRowContainer
import eu.kanade.presentation.browse.components.ExtensionPill
import eu.kanade.presentation.browse.components.label
import eu.kanade.presentation.browse.manga.components.MangaExtensionIcon
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.WarningBanner
import eu.kanade.presentation.more.settings.widget.TextPreferenceWidget
import eu.kanade.presentation.more.settings.widget.TrailingWidgetBuffer
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.extension.manga.model.MangaExtension
import eu.kanade.tachiyomi.source.ConfigurableSource
import eu.kanade.tachiyomi.ui.browse.manga.extension.details.MangaExtensionDetailsViewModel
import eu.kanade.tachiyomi.util.system.LocaleHelper
import eu.kanade.tachiyomi.util.system.copyToClipboard
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Settings
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleSwitch
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.material.AlertDialogContent
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.plus

@Composable
fun MangaExtensionDetailsScreen(
    navigateUp: () -> Unit,
    state: MangaExtensionDetailsViewModel.State.Success,
    onClickSourcePreferences: (sourceId: Long) -> Unit,
    onClickEnableAll: () -> Unit,
    onClickDisableAll: () -> Unit,
    onClickClearCookies: () -> Unit,
    onClickUninstall: () -> Unit,
    onClickSource: (sourceId: Long) -> Unit,
    onClickIncognito: (Boolean) -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val appleColors = LocalAppleColors.current

    @Suppress("UNUSED_VARIABLE")
    val url = remember(state.extension) {
        val regex = """https://raw.githubusercontent.com/(.+?)/(.+?)/.+""".toRegex()
        regex.find(state.extension.store?.indexUrl.orEmpty())
            ?.let {
                val (user, repo) = it.destructured
                "https://github.com/$user/$repo"
            }
            ?: state.extension.store?.indexUrl
    }

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.label_extension_info),
                navigateUp = navigateUp,
                actions = {
                    AppBarActions(
                        actions = listOf(
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.action_enable_all),
                                onClick = onClickEnableAll,
                            ),
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.action_disable_all),
                                onClick = onClickDisableAll,
                            ),
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.pref_clear_cookies),
                                onClick = onClickClearCookies,
                            ),
                        ),
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
        ExtensionDetails(
            contentPadding = paddingValues,
            extension = state.extension,
            onClickStore = state.extension.store
                ?.contact
                ?.website
                ?.takeIf { it.isNotBlank() }
                ?.let { website -> { uriHandler.openUri(website) } },
            sources = state.sources,
            incognitoMode = state.isIncognito,
            onClickSourcePreferences = onClickSourcePreferences,
            onClickUninstall = onClickUninstall,
            onClickSource = onClickSource,
            onClickIncognito = onClickIncognito,
        )
    }
}

@Composable
private fun ExtensionDetails(
    contentPadding: PaddingValues,
    extension: MangaExtension.Loaded,
    onClickStore: (() -> Unit)?,
    sources: List<MangaExtensionSourceItem>,
    incognitoMode: Boolean,
    onClickSourcePreferences: (sourceId: Long) -> Unit,
    onClickUninstall: () -> Unit,
    onClickSource: (sourceId: Long) -> Unit,
    onClickIncognito: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    var showContentWarning by remember { mutableStateOf(false) }
    val contentWarning = extension.contentWarning.label

    ScrollbarLazyColumn(
        contentPadding = contentPadding + PaddingValues(bottom = 24.dp),
    ) {
        if (extension.isObsolete) {
            item {
                WarningBanner(MR.strings.obsolete_extension_message)
            }
        }

        item {
            DetailsHeader(
                extension = extension,
                extIncognitoMode = incognitoMode,
                onClickStore = onClickStore,
                onClickUninstall = onClickUninstall,
                onClickAppInfo = {
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", extension.pkgName, null)
                        context.startActivity(this)
                    }
                    Unit
                }.takeIf { extension.isShared },
                onClickContentWarning = {
                    showContentWarning = true
                },
                onExtIncognitoChange = onClickIncognito,
            )
        }

        if (sources.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        itemsIndexed(
            items = sources,
            key = { _, it -> it.source.id },
        ) { index, source ->
            BrowseGroupedRowContainer(
                isFirst = index == 0,
                isLast = index == sources.lastIndex,
                dividerStartIndent = 16.dp,
                modifier = Modifier.animateItem(),
            ) {
                SourceSwitchPreference(
                    source = source,
                    onClickSourcePreferences = onClickSourcePreferences,
                    onClickSource = onClickSource,
                )
            }
        }
    }
    if (showContentWarning && contentWarning != null) {
        ContentWarningDialog(
            label = contentWarning.title,
            description = contentWarning.description,
            onClickConfirm = {
                showContentWarning = false
            },
        )
    }
}

@Composable
private fun DetailsHeader(
    extension: MangaExtension.Installed,
    extIncognitoMode: Boolean,
    onClickStore: (() -> Unit)?,
    onClickContentWarning: () -> Unit,
    onClickUninstall: () -> Unit,
    onClickAppInfo: (() -> Unit)?,
    onExtIncognitoChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val contentWarning = extension.contentWarning.label

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.padding.medium)
                .padding(top = MaterialTheme.padding.medium)
                .clickable {
                    haptics.lightImpact()
                    val extDebugInfo = buildString {
                        append(
                            """
                            Extension name: ${extension.name} (lang: ${extension.lang}; package: ${extension.pkgName})
                            Extension version: ${extension.versionName} (lib: ${extension.libVersion}; version code: ${extension.versionCode})
                            Content warning: ${extension.contentWarning}
                            """.trimIndent(),
                        )

                        if (extension is MangaExtension.Loaded) {
                            append("\n\n")
                            appendLine(
                                """
                                Update available: ${extension.hasUpdate}
                                Orphaned: ${extension.isObsolete}
                                Shared: ${extension.isShared}
                                """.trimIndent(),
                            )
                            val store = extension.store
                            if (store != null) {
                                append("Repository: ${store.indexUrl}")
                            }
                        }
                    }
                    context.copyToClipboard("Extension Debug information", extDebugInfo)
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MangaExtensionIcon(
                modifier = Modifier
                    .size(96.dp)
                    .clip(AppleShapes.Large),
                extension = extension,
                density = DisplayMetrics.DENSITY_XXXHIGH,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = extension.name,
                style = AppleTypography.title2,
                textAlign = TextAlign.Center,
            )

            Text(
                text = extension.pkgName,
                textAlign = TextAlign.Center,
                style = AppleTypography.footnote,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            extension.store?.let { store ->
                Text(
                    text = store.name,
                    modifier = Modifier
                        .clip(AppleShapes.Small)
                        .clickable(enabled = onClickStore != null) { onClickStore?.invoke() }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    textAlign = TextAlign.Center,
                    style = AppleTypography.subheadline.copy(fontWeight = FontWeight.SemiBold),
                    color = appleColors.accent,
                )
            }

            if ((extension as? MangaExtension.Loaded)?.isShared == false) {
                ExtensionPill(
                    text = stringResource(MR.strings.ext_installer_private),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        AppleGroupedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = AppleShapes.Medium,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InfoText(
                    modifier = Modifier.weight(1f),
                    primaryText = extension.versionName,
                    secondaryText = stringResource(MR.strings.ext_info_version),
                )

                InfoDivider()

                InfoText(
                    modifier = Modifier.weight(1f),
                    primaryText = LocaleHelper.getSourceDisplayName(extension.lang, context),
                    secondaryText = stringResource(MR.strings.ext_info_language),
                )

                if (contentWarning != null) {
                    InfoDivider()

                    InfoText(
                        modifier = Modifier.weight(1f),
                        primaryText = stringResource(contentWarning.title),
                        primaryTextColor = contentWarning.color,
                        secondaryText = stringResource(MR.strings.ext_info_warning),
                        onClick = onClickContentWarning,
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ApplePillButton(
                modifier = Modifier.weight(1f),
                onClick = onClickUninstall,
                containerColor = appleColors.destructive.copy(alpha = 0.14f),
                contentColor = appleColors.destructive,
            ) {
                Text(stringResource(MR.strings.ext_uninstall))
            }

            if (onClickAppInfo != null) {
                ApplePillButton(
                    modifier = Modifier.weight(1f),
                    onClick = onClickAppInfo,
                    containerColor = appleColors.accent.copy(alpha = 0.14f),
                    contentColor = appleColors.accent,
                ) {
                    Text(stringResource(MR.strings.ext_app_info))
                }
            }
        }

        AppleGroupedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = AppleShapes.Medium,
        ) {
            TextPreferenceWidget(
                title = stringResource(MR.strings.pref_incognito_mode),
                subtitle = stringResource(MR.strings.pref_incognito_mode_extension_summary),
                icon = ImageVector.vectorResource(R.drawable.ic_glasses_24dp),
                widget = {
                    AppleSwitch(
                        checked = extIncognitoMode,
                        onCheckedChange = onExtIncognitoChange,
                        modifier = Modifier.padding(start = TrailingWidgetBuffer),
                    )
                },
                hapticOnClick = false,
                onPreferenceClick = {
                    val next = !extIncognitoMode
                    if (next) haptics.toggleOn() else haptics.toggleOff()
                    onExtIncognitoChange(next)
                },
            )
        }
    }
}

@Composable
private fun InfoText(
    primaryText: String,
    secondaryText: String,
    modifier: Modifier = Modifier,
    primaryTextColor: Color = Color.Unspecified,
    onClick: (() -> Unit)? = null,
) {
    val haptics = currentAppleHaptics()
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(interactionSource = null, indication = null) {
            haptics.lightImpact()
            onClick()
        }
    } else {
        Modifier
    }

    Column(
        modifier = modifier.then(clickableModifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = primaryText,
            textAlign = TextAlign.Center,
            style = AppleTypography.headline,
            color = primaryTextColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            text = secondaryText + if (onClick != null) " ⓘ" else "",
            textAlign = TextAlign.Center,
            style = AppleTypography.caption1,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun InfoDivider() {
    VerticalDivider(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .height(26.dp),
        color = LocalAppleColors.current.separator,
    )
}

@Composable
private fun SourceSwitchPreference(
    source: MangaExtensionSourceItem,
    onClickSourcePreferences: (sourceId: Long) -> Unit,
    onClickSource: (sourceId: Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    TextPreferenceWidget(
        modifier = modifier,
        title = if (source.labelAsName) {
            source.source.toString()
        } else {
            LocaleHelper.getSourceDisplayName(source.source.lang, context)
        },
        widget = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (source.source is ConfigurableSource) {
                    val settingsInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .applePressable(pressedScale = 0.92f, interactionSource = settingsInteraction)
                            .clip(AppleShapes.Capsule)
                            .background(appleColors.tertiaryGroupedBackground, AppleShapes.Capsule)
                            .clickable(
                                interactionSource = settingsInteraction,
                                indication = null,
                                onClick = {
                                    haptics.lightImpact()
                                    onClickSourcePreferences(source.source.id)
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.Settings,
                            contentDescription = stringResource(MR.strings.label_settings),
                            tint = appleColors.accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                AppleSwitch(
                    checked = source.enabled,
                    onCheckedChange = null,
                )
            }
        },
        hapticOnClick = false,
        onPreferenceClick = {
            if (!source.enabled) haptics.toggleOn() else haptics.toggleOff()
            onClickSource(source.source.id)
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentWarningDialog(
    label: StringResource,
    description: StringResource,
    onClickConfirm: () -> Unit,
) {
    val appleColors = LocalAppleColors.current

    BasicAlertDialog(onDismissRequest = onClickConfirm) {
        AlertDialogContent(
            title = {
                Text(text = stringResource(label))
            },
            text = {
                Text(text = stringResource(description))
            },
            buttons = {
                TextButton(
                    onClick = onClickConfirm,
                    colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                ) {
                    Text(
                        text = stringResource(MR.strings.action_ok),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
        )
    }
}
