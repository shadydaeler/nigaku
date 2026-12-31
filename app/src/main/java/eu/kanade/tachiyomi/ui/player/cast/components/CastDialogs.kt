package eu.kanade.tachiyomi.ui.player.cast.components

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.MediaQueueItem
import com.google.android.gms.cast.framework.media.RemoteMediaClient
import eu.kanade.presentation.theme.TachiyomiTheme
import eu.kanade.tachiyomi.ui.player.CastManager
import eu.kanade.tachiyomi.ui.player.PlayerViewModel
import eu.kanade.tachiyomi.ui.player.cast.CastEpisodeQualities
import eu.kanade.tachiyomi.ui.player.cast.CastQualitySwitcher
import eu.kanade.tachiyomi.ui.player.cast.isSelectedCastQuality
import eu.kanade.tachiyomi.ui.player.controls.components.sheets.HosterState
import kotlinx.coroutines.launch
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.regular.CaretDown
import mihon.icons.phosphor.regular.CaretUp
import mihon.icons.phosphor.regular.Check
import mihon.icons.phosphor.regular.X
import tachiyomi.i18n.MR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleActivitySpinner
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.AlertDialogContent
import tachiyomi.presentation.core.i18n.stringResource

@SuppressLint("StateFlowValueCalledInComposition")
@Composable
fun CastQualityDialog(
    viewModel: PlayerViewModel,
    castManager: CastManager,
    onDismiss: () -> Unit,
) {
    val haptics = currentAppleHaptics()
    TachiyomiTheme {
        BasicAlertDialog(onDismissRequest = onDismiss) {
            AlertDialogContent(
                title = { Text(stringResource(TLMR.strings.title_cast_quality)) },
                text = {
                    // Every loaded server is offered, the cast device may play one the phone didn't pick.
                    val hosters = viewModel.hosterState.value.filterIsInstance<HosterState.Ready>()
                    val castVideos = hosters.flatMap { hoster -> hoster.videoList.map { hoster.name to it } }
                    val currentUrl = viewModel.currentVideo.value?.videoUrl
                    LazyColumn {
                        items(castVideos.size) { index ->
                            val (hosterName, video) = castVideos[index]
                            Column {
                                QualityListItem(
                                    quality = if (hosters.size >
                                        1
                                    ) {
                                        "$hosterName - ${video.videoTitle}"
                                    } else {
                                        video.videoTitle
                                    },
                                    isSelected = video.videoUrl == currentUrl,
                                    onClick = {
                                        haptics.segmentTick()
                                        castManager.loadRemoteMedia(video)
                                        onDismiss()
                                    },
                                )
                                if (index < castVideos.lastIndex) {
                                    AppleInsetDivider(startIndent = 16.dp)
                                }
                            }
                        }
                    }
                },
                buttons = {
                    TextButton(
                        onClick = {
                            haptics.lightImpact()
                            onDismiss()
                        },
                        modifier = Modifier.applePressable(0.95f),
                    ) {
                        Text(text = LocalContext.current.getString(android.R.string.cancel))
                    }
                },
            )
        }
    }
}

@Composable
fun CastEpisodeQualityDialog(
    episodeId: Long?,
    currentVideoUrl: String?,
    currentContentId: String?,
    client: RemoteMediaClient?,
    directCast: Boolean,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val switcher = remember(context) { CastQualitySwitcher(context) }
    val scope = rememberCoroutineScope()
    val haptics = currentAppleHaptics()

    var isLoading by remember { mutableStateOf(true) }
    var isSwitching by remember { mutableStateOf(false) }
    var qualities by remember { mutableStateOf<CastEpisodeQualities?>(null) }
    var loadFailed by remember { mutableStateOf(false) }
    var retryKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(episodeId, retryKey) {
        if (episodeId == null) {
            qualities = null
            loadFailed = false
            isLoading = false
            return@LaunchedEffect
        }
        isLoading = true
        loadFailed = false
        val loaded = switcher.loadQualities(episodeId)
        qualities = loaded
        loadFailed = loaded == null
        isLoading = false
    }

    TachiyomiTheme {
        BasicAlertDialog(onDismissRequest = onDismiss) {
            AlertDialogContent(
                title = { Text(stringResource(TLMR.strings.title_cast_quality)) },
                text = {
                    val options = qualities?.options.orEmpty()
                    when {
                        isLoading || isSwitching -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                AppleActivitySpinner()
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(TLMR.strings.cast_loading_video),
                                    style = AppleTypography.subheadline,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        options.isEmpty() -> {
                            Text(
                                text = stringResource(TLMR.strings.cast_episode_no_video),
                                style = AppleTypography.subheadline,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp),
                            )
                        }

                        else -> {
                            val loaded = qualities ?: return@AlertDialogContent
                            LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                                items(options.size) { index ->
                                    val option = options[index]
                                    Column {
                                        QualityListItem(
                                            quality = option.label,
                                            isSelected = isSelectedCastQuality(
                                                option = option,
                                                currentVideoUrl = currentVideoUrl,
                                                currentContentId = currentContentId,
                                            ),
                                            onClick = {
                                                if (isSwitching) return@QualityListItem
                                                haptics.segmentTick()
                                                scope.launch {
                                                    isSwitching = true
                                                    val switched = switcher.switchQuality(
                                                        qualities = loaded,
                                                        option = option,
                                                        client = client,
                                                        directCast = directCast,
                                                    )
                                                    isSwitching = false
                                                    if (switched) onDismiss()
                                                }
                                            },
                                        )
                                        if (index < options.lastIndex) {
                                            AppleInsetDivider(startIndent = 16.dp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                buttons = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (loadFailed && episodeId != null && !isLoading && !isSwitching) {
                            TextButton(
                                onClick = {
                                    haptics.lightImpact()
                                    retryKey++
                                },
                                modifier = Modifier.applePressable(0.95f),
                            ) {
                                Text(text = stringResource(MR.strings.action_retry))
                            }
                        }
                        TextButton(
                            onClick = {
                                haptics.lightImpact()
                                onDismiss()
                            },
                            modifier = Modifier.applePressable(0.95f),
                        ) {
                            Text(text = context.getString(android.R.string.cancel))
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun QualityListItem(
    quality: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .applePressable(
                pressedScale = 0.98f,
                interactionSource = interactionSource,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = quality,
            style = AppleTypography.subheadline.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
        if (isSelected) {
            Icon(
                imageVector = Phosphor.Regular.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
fun QueueItemRow(
    item: MediaQueueItem,
    castManager: CastManager,
) {
    val metadata = item.media?.metadata
    val haptics = currentAppleHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = metadata?.getString(MediaMetadata.KEY_TITLE) ?: "Unknown",
                style = AppleTypography.subheadline.copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
            )
            Text(
                text = metadata?.getString(MediaMetadata.KEY_SUBTITLE) ?: "",
                style = AppleTypography.caption1,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.padding(start = 8.dp),
        ) {
            IconButton(
                onClick = {
                    haptics.segmentTick()
                    castManager.moveQueueItem(item.itemId, 0)
                },
                modifier = Modifier.size(32.dp).applePressable(0.88f),
            ) {
                Icon(Phosphor.Regular.CaretUp, stringResource(TLMR.strings.move_to_top), Modifier.size(20.dp))
            }
            IconButton(
                onClick = {
                    haptics.segmentTick()
                    castManager.moveQueueItem(item.itemId, Int.MAX_VALUE)
                },
                modifier = Modifier.size(32.dp).applePressable(0.88f),
            ) {
                Icon(Phosphor.Regular.CaretDown, stringResource(TLMR.strings.move_to_bottom), Modifier.size(20.dp))
            }
            IconButton(
                onClick = {
                    haptics.lightImpact()
                    castManager.removeQueueItem(item.itemId)
                },
                modifier = Modifier.size(32.dp).applePressable(0.88f),
            ) {
                Icon(Phosphor.Regular.X, stringResource(TLMR.strings.cast_remove_from_queue), Modifier.size(20.dp))
            }
        }
    }
}
