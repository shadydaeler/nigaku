package eu.kanade.presentation.browse.manga

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.browse.BaseBrowseItem
import eu.kanade.presentation.browse.BrowseGroupedRowContainer
import eu.kanade.presentation.browse.BrowseTintedCapsuleButton
import eu.kanade.presentation.browse.components.ExtensionPill
import eu.kanade.presentation.browse.components.label
import eu.kanade.presentation.browse.manga.components.MangaExtensionIcon
import eu.kanade.presentation.browse.rememberBrowseTabBottomPadding
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.presentation.components.WarningBanner
import eu.kanade.presentation.util.rememberRequestPackageInstallsPermissionState
import eu.kanade.tachiyomi.extension.InstallStep
import eu.kanade.tachiyomi.extension.manga.model.MangaExtension
import eu.kanade.tachiyomi.ui.browse.manga.extension.MangaExtensionUiModel
import eu.kanade.tachiyomi.ui.browse.manga.extension.MangaExtensionsViewModel
import eu.kanade.tachiyomi.util.system.LocaleHelper
import eu.kanade.tachiyomi.util.system.copyToClipboard
import eu.kanade.tachiyomi.util.system.launchRequestPackageInstallsPermission
import mihon.core.navigation.ExtensionStoresRoute
import mihon.core.navigation.LocalNavigator
import mihon.domain.extension.model.ExtensionStore
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.regular.ArrowClockwise
import mihon.icons.phosphor.regular.DotsThreeVertical
import mihon.icons.phosphor.regular.DownloadSimple
import mihon.icons.phosphor.regular.Gear
import mihon.icons.phosphor.regular.Info
import mihon.icons.phosphor.regular.X
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleActivitySpinner
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.FastScrollLazyColumn
import tachiyomi.presentation.core.components.material.AlertDialogContent
import tachiyomi.presentation.core.components.material.PullRefresh
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.components.material.topSmallPaddingValues
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.EmptyScreenAction
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.plus

@Composable
fun MangaExtensionScreen(
    state: MangaExtensionsViewModel.State,
    contentPadding: PaddingValues,
    searchQuery: String?,
    onLongClickItem: (MangaExtension) -> Unit,
    onClickItemCancel: (MangaExtension) -> Unit,
    onOpenWebView: (MangaExtension.Available) -> Unit,
    onInstallExtension: (MangaExtension.Available) -> Unit,
    onUninstallExtension: (MangaExtension.Installed) -> Unit,
    onUpdateExtension: (MangaExtension.Installed) -> Unit,
    onTrustExtension: (MangaExtension.NotLoaded) -> Unit,
    onOpenExtension: (MangaExtension.Loaded) -> Unit,
    onClickUpdateAll: () -> Unit,
    onRefresh: () -> Unit,
) {
    val navigator = LocalNavigator.current
    val appleColors = LocalAppleColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(appleColors.groupedBackground),
    ) {
        PullRefresh(
            refreshing = state.isRefreshing,
            onRefresh = onRefresh,
            enabled = !state.isLoading,
            indicatorPadding = contentPadding,
        ) {
            when {
                state.isLoading -> LoadingScreen(Modifier.padding(contentPadding))

                state.isEmpty -> {
                    val msg = if (!searchQuery.isNullOrEmpty()) {
                        MR.strings.no_results_found
                    } else {
                        MR.strings.empty_screen
                    }
                    EmptyScreen(
                        stringRes = msg,
                        modifier = Modifier.padding(contentPadding),
                        actions = listOf(
                            EmptyScreenAction(
                                stringRes = MR.strings.extensionStores,
                                icon = Phosphor.Regular.Gear,
                                onClick = { navigator.push(ExtensionStoresRoute(isManga = true)) },
                            ),
                        ),
                    )
                }

                else -> {
                    ExtensionContent(
                        state = state,
                        contentPadding = contentPadding,
                        onLongClickItem = onLongClickItem,
                        onClickItemCancel = onClickItemCancel,
                        onOpenWebView = onOpenWebView,
                        onInstallExtension = onInstallExtension,
                        onUninstallExtension = onUninstallExtension,
                        onUpdateExtension = onUpdateExtension,
                        onTrustExtension = onTrustExtension,
                        onOpenExtension = onOpenExtension,
                        onClickUpdateAll = onClickUpdateAll,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExtensionContent(
    state: MangaExtensionsViewModel.State,
    contentPadding: PaddingValues,
    onLongClickItem: (MangaExtension) -> Unit,
    onOpenWebView: (MangaExtension.Available) -> Unit,
    onClickItemCancel: (MangaExtension) -> Unit,
    onInstallExtension: (MangaExtension.Available) -> Unit,
    onUninstallExtension: (MangaExtension.Installed) -> Unit,
    onUpdateExtension: (MangaExtension.Installed) -> Unit,
    onTrustExtension: (MangaExtension.NotLoaded) -> Unit,
    onOpenExtension: (MangaExtension.Loaded) -> Unit,
    onClickUpdateAll: () -> Unit,
) {
    val context = LocalContext.current
    var notLoadedState by remember { mutableStateOf<MangaExtension.NotLoaded?>(null) }
    var installErrorState by remember { mutableStateOf<InstallStep.Error?>(null) }
    val installGranted = rememberRequestPackageInstallsPermissionState(initialValue = true)
    val extraBottomPadding = rememberBrowseTabBottomPadding()

    FastScrollLazyColumn(
        contentPadding = contentPadding +
            topSmallPaddingValues +
            PaddingValues(bottom = extraBottomPadding),
    ) {
        if (!installGranted && state.installer?.requiresSystemPermission == true) {
            item(key = "extension-permissions-warning") {
                WarningBanner(
                    textRes = MR.strings.ext_permission_install_apps_warning,
                    modifier = Modifier.clickable {
                        context.launchRequestPackageInstallsPermission()
                    },
                )
            }
        }

        state.items.forEach { (header, items) ->
            item(
                contentType = "header",
                key = "extensionHeader-${header.hashCode()}",
            ) {
                when (header) {
                    is MangaExtensionUiModel.Header.Resource -> {
                        val action: @Composable RowScope.() -> Unit =
                            if (header.textRes == MR.strings.ext_updates_pending) {
                                {
                                    ApplePillButton(
                                        onClick = { onClickUpdateAll() },
                                        modifier = Modifier.defaultMinSize(minHeight = 32.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    ) {
                                        Text(
                                            text = stringResource(MR.strings.ext_update_all),
                                            style = AppleTypography.footnote.copy(fontWeight = FontWeight.SemiBold),
                                        )
                                    }
                                }
                            } else {
                                {}
                            }
                        ExtensionHeader(
                            textRes = header.textRes,
                            modifier = Modifier.animateItem(),
                            action = action,
                        )
                    }

                    is MangaExtensionUiModel.Header.Text -> {
                        ExtensionHeader(
                            text = header.text,
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }

            itemsIndexed(
                items = items,
                contentType = { _, _ -> "item" },
                key = { _, item ->
                    val ext = item.extension
                    val headerKey = header.hashCode()
                    when (ext) {
                        is MangaExtension.NotLoaded ->
                            "extension-not-loaded-$headerKey-${ext.pkgName}-" +
                                "${ext.store?.indexUrl.orEmpty()}-${ext.versionCode}"

                        is MangaExtension.Loaded ->
                            "extension-loaded-$headerKey-${ext.pkgName}-" +
                                "${ext.store?.indexUrl.orEmpty()}-${ext.versionCode}-${ext.lang}"

                        is MangaExtension.Available ->
                            "extension-available-$headerKey-${ext.pkgName}-" +
                                "${ext.store.indexUrl}-${ext.versionCode}-${ext.lang}"
                    }
                },
            ) { index, item ->
                BrowseGroupedRowContainer(
                    isFirst = index == 0,
                    isLast = index == items.lastIndex,
                    dividerStartIndent = 64.dp,
                    modifier = Modifier.animateItem(),
                ) {
                    ExtensionItem(
                        item = item,
                        onClickItem = {
                            when (it) {
                                is MangaExtension.Available -> onInstallExtension(it)

                                is MangaExtension.Loaded -> onOpenExtension(it)

                                is MangaExtension.NotLoaded -> {
                                    notLoadedState = it
                                }
                            }
                        },
                        onLongClickItem = onLongClickItem,
                        onClickItemSecondaryAction = {
                            when (it) {
                                is MangaExtension.Available -> onOpenWebView(it)

                                is MangaExtension.Loaded -> onOpenExtension(it)

                                is MangaExtension.NotLoaded -> {
                                    notLoadedState = it
                                }
                            }
                        },
                        onClickItemCancel = onClickItemCancel,
                        onClickItemError = { installErrorState = it },
                        onClickItemAction = {
                            when (it) {
                                is MangaExtension.Available -> onInstallExtension(it)

                                is MangaExtension.Loaded -> {
                                    if (it.hasUpdate) {
                                        onUpdateExtension(it)
                                    } else {
                                        onOpenExtension(it)
                                    }
                                }

                                is MangaExtension.NotLoaded -> {
                                    if (it.hasUpdate) {
                                        onUpdateExtension(it)
                                    } else {
                                        notLoadedState = it
                                    }
                                }
                            }
                        },
                    )
                }
            }
        }
    }
    notLoadedState?.let { extension ->
        val dismiss = { notLoadedState = null }
        if (extension.reason is MangaExtension.NotLoaded.Reason.Untrusted) {
            ExtensionTrustDialog(
                onClickConfirm = {
                    onTrustExtension(extension)
                    dismiss()
                },
                onClickDismiss = {
                    onUninstallExtension(extension)
                    dismiss()
                },
                onDismissRequest = dismiss,
            )
        } else {
            ExtensionNotLoadedDialog(
                reason = extension.reason,
                onClickUninstall = {
                    onUninstallExtension(extension)
                    dismiss()
                },
                onDismissRequest = dismiss,
            )
        }
    }
    installErrorState?.let { error ->
        ExtensionInstallErrorDialog(
            error = error,
            onDismissRequest = { installErrorState = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtensionInstallErrorDialog(
    error: InstallStep.Error,
    onDismissRequest: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        AlertDialogContent(
            title = {
                Text(text = stringResource(MR.strings.ext_install_error))
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small)) {
                    Text(
                        text = error.message,
                        style = AppleTypography.footnote,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    error.stackTrace?.let { stackTrace ->
                        val context = LocalContext.current
                        TextButton(
                            onClick = {
                                haptics.lightImpact()
                                context.copyToClipboard(
                                    label = context.stringResource(MR.strings.ext_copy_stacktrace),
                                    content = stackTrace,
                                )
                            },
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Text(text = stringResource(MR.strings.ext_copy_stacktrace))
                        }
                    }
                }
            },
            buttons = {
                TextButton(
                    onClick = onDismissRequest,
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

@Composable
private fun ExtensionItem(
    item: MangaExtensionUiModel.Item,
    onClickItem: (MangaExtension) -> Unit,
    onLongClickItem: (MangaExtension) -> Unit,
    onClickItemCancel: (MangaExtension) -> Unit,
    onClickItemError: (InstallStep.Error) -> Unit,
    onClickItemAction: (MangaExtension) -> Unit,
    onClickItemSecondaryAction: (MangaExtension) -> Unit,
    modifier: Modifier = Modifier,
) {
    val (extension, installStep) = item
    val store = when (extension) {
        is MangaExtension.Available -> extension.store
        is MangaExtension.Installed -> extension.store
    }

    BaseBrowseItem(
        modifier = modifier,
        onClickItem = { onClickItem(extension) },
        onLongClickItem = { onLongClickItem(extension) },
        icon = {
            ExtensionItemIcon(extension = extension, installStep = installStep)
        },
        action = {
            ExtensionItemActions(
                extension = extension,
                installStep = installStep,
                onClickItemCancel = onClickItemCancel,
                onClickItemError = onClickItemError,
                onClickItemAction = onClickItemAction,
                onClickItemSecondaryAction = onClickItemSecondaryAction,
            )
        },
    ) {
        ExtensionItemContent(
            extension = extension,
            installStep = installStep,
            store = store,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ExtensionItemContent(
    extension: MangaExtension,
    installStep: InstallStep,
    store: ExtensionStore?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = extension.name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = AppleTypography.callout.copy(fontWeight = FontWeight.SemiBold),
        )

        if (store != null) {
            Text(
                text = store.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = AppleTypography.footnote,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        ExtensionItemMetadata(extension = extension, installStep = installStep)
    }
}

@Composable
private fun ExtensionItemIcon(
    extension: MangaExtension,
    installStep: InstallStep,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    Box(
        modifier = modifier.size(40.dp),
        contentAlignment = Alignment.Center,
    ) {
        val idle = installStep.isCompleted()
        if (!idle) {
            ExtensionProgressRing(modifier = Modifier.size(40.dp))
        }

        val padding by animateDpAsState(
            targetValue = if (idle) 0.dp else 7.dp,
            animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.25f, damping = 1.0f),
            label = "iconPadding",
        )
        MangaExtensionIcon(
            extension = extension,
            modifier = Modifier
                .matchParentSize()
                .padding(padding),
        )
    }
}

@Composable
internal fun ExtensionProgressRing(modifier: Modifier = Modifier) {
    val appleColors = LocalAppleColors.current
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    if (reduceMotion) {
        AppleActivitySpinner(
            modifier = modifier.padding(8.dp),
            color = appleColors.accent,
        )
        return
    }

    val infiniteTransition = rememberInfiniteTransition(label = "extensionProgressRing")
    val startAngle by infiniteTransition.animateFloat(
        initialValue = -90f,
        targetValue = 270f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "extensionProgressSweep",
    )

    Canvas(modifier = modifier) {
        val strokeWidth = 2.5.dp.toPx()
        drawArc(
            color = appleColors.separator.copy(alpha = 0.24f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
        drawArc(
            color = appleColors.accent,
            startAngle = startAngle,
            sweepAngle = 240f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
    }
}

/**
 * Plain text for what an extension simply is, pills for the few things worth noticing about it.
 * Won't look good when it wraps, but it's not like overflowing content can be ellipsized.
 */
@Composable
private fun ExtensionItemMetadata(
    extension: MangaExtension,
    installStep: InstallStep,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        val facts = listOfNotNull(
            (extension as? MangaExtension.Loaded)
                ?.lang
                ?.takeIf { it.isNotEmpty() }
                ?.let { LocaleHelper.getSourceDisplayName(it, LocalContext.current) },
            extension.versionName.takeIf { it.isNotEmpty() },
        )
        if (facts.isNotEmpty()) {
            Text(
                text = facts.joinToString(" \u2022 "),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = AppleTypography.footnote,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        val notable = listOfNotNull(
            when (installStep) {
                InstallStep.Pending -> MR.strings.ext_pending
                InstallStep.Downloading -> MR.strings.ext_downloading
                InstallStep.Installing -> MR.strings.ext_installing
                else -> null
            }?.let { it to appleColors.accent },
            when {
                extension is MangaExtension.NotLoaded ->
                    extension.reason.labelRes?.let { it to appleColors.destructive }

                extension is MangaExtension.Loaded && extension.isObsolete ->
                    MR.strings.ext_obsolete to appleColors.destructive

                else -> null
            },
            extension.contentWarning.label?.let { it.title to it.color },
            (extension as? MangaExtension.Loaded)
                ?.takeIf { !it.isShared }
                ?.let { MR.strings.ext_installer_private to MaterialTheme.colorScheme.onSurfaceVariant },
        )
        notable.forEach { (label, color) ->
            ExtensionPill(text = stringResource(label), color = color)
        }
    }
}

@Composable
private fun ExtensionItemActions(
    extension: MangaExtension,
    installStep: InstallStep,
    modifier: Modifier = Modifier,
    onClickItemCancel: (MangaExtension) -> Unit = {},
    onClickItemError: (InstallStep.Error) -> Unit = {},
    onClickItemAction: (MangaExtension) -> Unit = {},
    onClickItemSecondaryAction: (MangaExtension) -> Unit = {},
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val isUntrusted = (extension as? MangaExtension.NotLoaded)?.reason is MangaExtension.NotLoaded.Reason.Untrusted
    val secondaryAction = when (extension) {
        is MangaExtension.Available -> extension.sources.takeIf { it.isNotEmpty() }
            ?.let { stringResource(MR.strings.action_open_in_web_view) }

        is MangaExtension.Loaded -> stringResource(MR.strings.action_settings)

        is MangaExtension.NotLoaded -> if (isUntrusted) {
            stringResource(MR.strings.ext_trust)
        } else {
            stringResource(MR.strings.ext_not_loaded_details)
        }
    }
        ?.let { it to { onClickItemSecondaryAction(extension) } }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            !installStep.isCompleted() -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    AppleActivitySpinner(
                        modifier = Modifier.size(18.dp),
                        color = appleColors.accent,
                    )
                    IconButton(
                        onClick = {
                            haptics.lightImpact()
                            onClickItemCancel(extension)
                        },
                    ) {
                        Icon(
                            imageVector = Phosphor.Regular.X,
                            contentDescription = stringResource(MR.strings.action_cancel),
                        )
                    }
                }
            }

            installStep is InstallStep.Error -> {
                ExtensionSplitButton(
                    icon = Phosphor.Regular.ArrowClockwise,
                    contentDescription = stringResource(MR.strings.action_retry),
                    onClick = { onClickItemAction(extension) },
                    menuItems = listOfNotNull(
                        stringResource(MR.strings.ext_install_error_details) to { onClickItemError(installStep) },
                        secondaryAction,
                    ),
                    label = stringResource(MR.strings.action_retry),
                )
            }

            extension is MangaExtension.Available -> {
                ExtensionSplitButton(
                    icon = Phosphor.Regular.DownloadSimple,
                    contentDescription = stringResource(MR.strings.ext_install),
                    onClick = { onClickItemAction(extension) },
                    menuItems = listOfNotNull(secondaryAction),
                    label = stringResource(MR.strings.ext_install),
                )
            }

            extension is MangaExtension.Installed && extension.hasUpdate -> {
                ExtensionSplitButton(
                    icon = Phosphor.Regular.DownloadSimple,
                    contentDescription = stringResource(MR.strings.ext_update),
                    onClick = { onClickItemAction(extension) },
                    menuItems = listOfNotNull(secondaryAction),
                    label = stringResource(MR.strings.ext_update),
                )
            }

            extension is MangaExtension.Loaded -> {
                val interactionSource = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .applePressable(pressedScale = 0.92f, interactionSource = interactionSource)
                        .clip(AppleShapes.Capsule)
                        .background(appleColors.tertiaryGroupedBackground, AppleShapes.Capsule)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = {
                                haptics.lightImpact()
                                onClickItemSecondaryAction(extension)
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Phosphor.Regular.Gear,
                        contentDescription = stringResource(MR.strings.action_settings),
                        tint = appleColors.accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            extension is MangaExtension.NotLoaded -> {
                if (isUntrusted) {
                    BrowseTintedCapsuleButton(
                        text = stringResource(MR.strings.ext_trust),
                        onClick = { onClickItemSecondaryAction(extension) },
                        contentColor = appleColors.destructive,
                    )
                } else {
                    IconButton(
                        onClick = {
                            haptics.lightImpact()
                            onClickItemSecondaryAction(extension)
                        },
                    ) {
                        Icon(
                            imageVector = Phosphor.Regular.Info,
                            contentDescription = secondaryAction?.first,
                            tint = appleColors.destructive,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExtensionSplitButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    menuItems: List<Pair<String, () -> Unit>>,
    label: String? = null,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        BrowseTintedCapsuleButton(
            text = label ?: contentDescription,
            onClick = onClick,
            containerColor = appleColors.accent.copy(alpha = 0.14f),
            contentColor = appleColors.accent,
        )

        if (menuItems.isNotEmpty()) {
            // Defer menu and scroll state until first use, then keep the exit animation.
            var expanded by remember { mutableStateOf<Boolean?>(null) }
            val overflowInteraction = remember { MutableInteractionSource() }
            Box {
                IconButton(
                    onClick = {
                        haptics.lightImpact()
                        expanded = true
                    },
                    interactionSource = overflowInteraction,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(AppleShapes.Capsule)
                        .applePressable(pressedScale = 0.90f, interactionSource = overflowInteraction),
                ) {
                    Icon(
                        imageVector = Phosphor.Regular.DotsThreeVertical,
                        contentDescription = stringResource(MR.strings.action_menu),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (expanded != null) {
                    DropdownMenu(
                        expanded = expanded == true,
                        onDismissRequest = { expanded = false },
                        offset = DpOffset.Zero,
                    ) {
                        menuItems.forEach { (text, action) ->
                            DropdownMenuItem(
                                text = { Text(text = text, style = AppleTypography.callout) },
                                onClick = {
                                    haptics.lightImpact()
                                    expanded = false
                                    action()
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExtensionHeader(
    textRes: StringResource,
    modifier: Modifier = Modifier,
    action: @Composable RowScope.() -> Unit = {},
) {
    ExtensionHeader(
        text = stringResource(textRes),
        modifier = modifier,
        action = action,
    )
}

@Composable
fun ExtensionHeader(
    text: String,
    modifier: Modifier = Modifier,
    action: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = AppleTypography.title3,
            color = MaterialTheme.colorScheme.onSurface,
        )
        action()
    }
}

/**
 * Only the reasons the user can act on are worth naming in the row; the rest all mean "broken" to
 * them and are spelled out in [ExtensionNotLoadedDialog] instead.
 */
private val MangaExtension.NotLoaded.Reason.labelRes: StringResource?
    get() = when (this) {
        is MangaExtension.NotLoaded.Reason.Untrusted -> MR.strings.ext_untrusted

        MangaExtension.NotLoaded.Reason.Filtered -> MR.strings.ext_filtered

        // The section header already says these aren't loaded; the dialog says why
        MangaExtension.NotLoaded.Reason.Unsigned,
        MangaExtension.NotLoaded.Reason.UnsupportedLibVersion,
        MangaExtension.NotLoaded.Reason.Malformed,
        is MangaExtension.NotLoaded.Reason.Failed,
        -> null
    }

private val MangaExtension.NotLoaded.Reason.descriptionRes: StringResource
    get() = when (this) {
        is MangaExtension.NotLoaded.Reason.Untrusted -> MR.strings.untrusted_extension_message
        MangaExtension.NotLoaded.Reason.Filtered -> MR.strings.ext_filtered_message
        MangaExtension.NotLoaded.Reason.Unsigned -> MR.strings.ext_unsigned_message
        MangaExtension.NotLoaded.Reason.UnsupportedLibVersion -> MR.strings.ext_unsupported_message
        MangaExtension.NotLoaded.Reason.Malformed -> MR.strings.ext_malformed_message
        is MangaExtension.NotLoaded.Reason.Failed -> MR.strings.ext_load_failed_message
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExtensionNotLoadedDialog(
    reason: MangaExtension.NotLoaded.Reason,
    onClickUninstall: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        AlertDialogContent(
            title = {
                Text(text = stringResource(MR.strings.ext_not_loaded_dialog))
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small)) {
                    Text(
                        text = stringResource(reason.descriptionRes),
                        style = AppleTypography.footnote,
                    )

                    if (reason is MangaExtension.NotLoaded.Reason.Failed) {
                        Text(
                            text = reason.message,
                            style = AppleTypography.caption1,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        val context = LocalContext.current
                        TextButton(
                            onClick = {
                                haptics.lightImpact()
                                context.copyToClipboard(
                                    label = context.stringResource(MR.strings.ext_copy_stacktrace),
                                    content = reason.stackTrace,
                                )
                            },
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Text(text = stringResource(MR.strings.ext_copy_stacktrace))
                        }
                    }
                }
            },
            buttons = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            haptics.lightImpact()
                            onClickUninstall()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.destructive),
                    ) {
                        Text(text = stringResource(MR.strings.ext_uninstall))
                    }
                    TextButton(
                        onClick = onDismissRequest,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtensionTrustDialog(
    onClickConfirm: () -> Unit,
    onClickDismiss: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        AlertDialogContent(
            title = {
                Text(text = stringResource(MR.strings.untrusted_extension))
            },
            text = {
                Text(text = stringResource(MR.strings.untrusted_extension_message))
            },
            buttons = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            haptics.reject()
                            onClickDismiss()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.destructive),
                    ) {
                        Text(text = stringResource(MR.strings.ext_uninstall))
                    }
                    TextButton(
                        onClick = {
                            haptics.confirm()
                            onClickConfirm()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                    ) {
                        Text(
                            text = stringResource(MR.strings.ext_trust),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
        )
    }
}

/**
 * Confirms uninstalling a privately installed extension, laid out like the system package installer's prompt.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivateMangaExtensionUninstallDialog(
    extension: MangaExtension,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        AlertDialogContent(
            title = {
                Text(text = stringResource(MR.strings.ext_confirm_uninstall))
            },
            text = {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MangaExtensionIcon(
                        extension = extension,
                        modifier = Modifier.size(40.dp),
                    )
                    Text(
                        text = extension.name,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = AppleTypography.callout.copy(fontWeight = FontWeight.Medium),
                    )
                }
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
                            onConfirm()
                            onDismissRequest()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.destructive),
                    ) {
                        Text(
                            text = stringResource(MR.strings.ext_uninstall),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
        )
    }
}
