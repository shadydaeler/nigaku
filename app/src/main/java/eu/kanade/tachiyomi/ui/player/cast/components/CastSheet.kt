package eu.kanade.tachiyomi.ui.player.cast.components

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.CastConnected
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.player.components.PlayerSheet
import eu.kanade.tachiyomi.ui.player.CastManager
import eu.kanade.tachiyomi.ui.player.PlayerViewModel
import eu.kanade.tachiyomi.ui.player.cast.CastBackend
import eu.kanade.tachiyomi.ui.player.controls.components.dialogs.PlayerDialog
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleActivitySpinner
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource

@SuppressLint("StateFlowValueCalledInComposition")
@Composable
fun CastSheet(
    castManager: CastManager,
    viewModel: PlayerViewModel,
    onDismissRequest: () -> Unit,
) {
    val devices by castManager.availableDevices.collectAsState()
    val castState by castManager.castState.collectAsState()
    var showQualityDialog by remember { mutableStateOf(false) }
    var showPlayerDialog by remember { mutableStateOf(false) }
    val haptics = currentAppleHaptics()

    LaunchedEffect(Unit) {
        castManager.startDeviceDiscovery()
    }

    LaunchedEffect(castState) {
        if (castState == CastManager.CastState.CONNECTING) {
            delay(2000)
            if (castState != CastManager.CastState.CONNECTED) {
                castManager.startDeviceDiscovery()
            }
        }
    }

    PlayerSheet(
        onDismissRequest = onDismissRequest,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(TLMR.strings.cast_available_devices),
                style = AppleTypography.title3,
            )
            if (castManager.backend == CastBackend.DIRECT) {
                DirectDiscoveryStatus(castManager = castManager, hasDevices = devices.isNotEmpty())
            }
            if (devices.isNotEmpty()) {
                AppleGroupedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppleShapes.Large,
                ) {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 180.dp),
                    ) {
                        itemsIndexed(devices) { index, device ->
                            val rowInteraction = remember { MutableInteractionSource() }
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .applePressable(
                                            pressedScale = 0.98f,
                                            interactionSource = rowInteraction,
                                        )
                                        .clickable(
                                            interactionSource = rowInteraction,
                                            indication = null,
                                            onClick = {
                                                haptics.segmentTick()
                                                if (device.isConnected) {
                                                    showPlayerDialog = true
                                                } else {
                                                    castManager.connectToDevice(device.id)
                                                }
                                            },
                                        )
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Icon(
                                        imageVector = if (device.isConnected) {
                                            Icons.Default.CastConnected
                                        } else {
                                            Icons.Default.Cast
                                        },
                                        contentDescription = null,
                                        tint = if (device.isConnected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                    )
                                    Text(
                                        text = device.name,
                                        style = AppleTypography.subheadline.copy(
                                            fontWeight = if (device.isConnected) {
                                                FontWeight.SemiBold
                                            } else {
                                                FontWeight.Normal
                                            },
                                        ),
                                        color = if (device.isConnected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (device.isConnected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                                if (index < devices.lastIndex) {
                                    AppleInsetDivider(startIndent = 48.dp)
                                }
                            }
                        }
                    }
                }
            }

            if (castState == CastManager.CastState.CONNECTED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        onClick = {
                            haptics.lightImpact()
                            showQualityDialog = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .applePressable(0.96f),
                        contentPadding = PaddingValues(vertical = 10.dp),
                    ) {
                        Text(stringResource(TLMR.strings.title_cast_quality))
                    }
                    FilledTonalButton(
                        onClick = {
                            haptics.lightImpact()
                            showPlayerDialog = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .applePressable(0.96f),
                        contentPadding = PaddingValues(vertical = 10.dp),
                    ) {
                        Text(stringResource(TLMR.strings.cast_media_info))
                    }
                }
                ApplePillButton(
                    onClick = { castManager.loadRemoteMedia() },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 10.dp),
                ) {
                    Text(stringResource(TLMR.strings.cast_send_again))
                }

                val queueItems by castManager.queueItems.collectAsState()
                if (queueItems.isNotEmpty()) {
                    Text(
                        text = stringResource(TLMR.strings.queue),
                        style = AppleTypography.headline,
                    )
                    LazyColumn(
                        modifier = Modifier.height(120.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(queueItems) { item ->
                            QueueItemRow(item = item, castManager = castManager)
                        }
                    }
                }
            }
        }
    }

    if (castState == CastManager.CastState.CONNECTED) {
        if (showQualityDialog) {
            CastQualityDialog(
                viewModel = viewModel,
                castManager = castManager,
                onDismiss = { showQualityDialog = false },
            )
        }
        if (showPlayerDialog) {
            CastPlayerDialog(
                castManager = castManager,
                onDismiss = { showPlayerDialog = false },
            )
        }
    }
}

/** Scan progress, an empty-result hint and manual entry for networks where discovery finds nothing. */
@Composable
private fun DirectDiscoveryStatus(castManager: CastManager, hasDevices: Boolean) {
    val isScanning by castManager.isScanning.collectAsState()
    var showIpDialog by remember { mutableStateOf(false) }
    val haptics = currentAppleHaptics()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        when {
            isScanning -> {
                AppleActivitySpinner(modifier = Modifier.size(16.dp))
                Text(
                    text = stringResource(TLMR.strings.cast_searching_devices),
                    style = AppleTypography.footnote,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }

            !hasDevices -> Text(
                text = stringResource(TLMR.strings.cast_no_devices_found),
                style = AppleTypography.footnote,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )

            else -> Spacer(modifier = Modifier.weight(1f))
        }
        TextButton(
            onClick = {
                haptics.lightImpact()
                showIpDialog = true
            },
            modifier = Modifier.applePressable(0.95f),
        ) {
            Text(stringResource(TLMR.strings.cast_add_device_by_ip))
        }
    }
    if (showIpDialog) {
        AddCastDeviceDialog(castManager = castManager, onDismiss = { showIpDialog = false })
    }
}

@Composable
private fun AddCastDeviceDialog(castManager: CastManager, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var host by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    val haptics = currentAppleHaptics()
    PlayerDialog(
        title = stringResource(TLMR.strings.cast_add_device_by_ip),
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .padding(16.dp),
        onConfirmRequest = if (host.isNotBlank() && !checking) {
            {
                checking = true
                scope.launch {
                    val found = castManager.addDeviceByIp(host)
                    checking = false
                    if (found) {
                        haptics.confirm()
                        onDismiss()
                    } else {
                        haptics.reject()
                        context.toast(context.stringResource(TLMR.strings.cast_device_not_found, host))
                    }
                }
            }
        } else {
            null
        },
        onDismissRequest = onDismiss,
    ) {
        OutlinedTextField(
            value = host,
            onValueChange = { host = it.trim() },
            singleLine = true,
            shape = AppleShapes.Medium,
            placeholder = { Text(stringResource(TLMR.strings.cast_device_ip_hint)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
