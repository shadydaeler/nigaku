package eu.kanade.tachiyomi.ui.player.cast.components
import android.R
import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import eu.kanade.presentation.theme.TachiyomiTheme
import eu.kanade.tachiyomi.ui.player.CastManager
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.AlertDialogContent
import tachiyomi.presentation.core.components.material.TextButton
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun CastPlayerDialog(
    castManager: CastManager,
    onDismiss: () -> Unit,
) {
    val mediaInfo = castManager.currentMedia.collectAsState()
    val isPlaying by castManager.isPlaying.collectAsState()
    val volume = castManager.volume.collectAsState()
    val position by castManager.positionSeconds.collectAsState()
    val duration by castManager.durationSeconds.collectAsState()
    var seekTarget by remember { mutableStateOf<Float?>(null) }
    val orientation = LocalConfiguration.current.orientation
    val haptics = currentAppleHaptics()

    TachiyomiTheme {
        BasicAlertDialog(onDismissRequest = onDismiss) {
            AlertDialogContent(
                title = { Text(mediaInfo.value?.title ?: "") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (orientation == Configuration.ORIENTATION_PORTRAIT) {
                            if (!mediaInfo.value?.thumbnail.isNullOrEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .clip(AppleShapes.Large),
                                ) {
                                    AsyncImage(
                                        model = mediaInfo.value?.thumbnail,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                        }

                        if (!mediaInfo.value?.subtitle.isNullOrEmpty()) {
                            Text(
                                text = mediaInfo.value?.subtitle ?: "",
                                style = AppleTypography.subheadline,
                            )
                        }

                        if (duration > 0) {
                            Column {
                                Slider(
                                    value = seekTarget ?: position.toFloat().coerceIn(0f, duration.toFloat()),
                                    onValueChange = { seekTarget = it },
                                    onValueChangeFinished = {
                                        seekTarget?.let { castManager.seekTo(it.toDouble()) }
                                        seekTarget = null
                                    },
                                    valueRange = 0f..duration.toFloat(),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Text(
                                    text = "${formatCastTime(
                                        seekTarget?.toDouble() ?: position,
                                    )} / ${formatCastTime(duration)}",
                                    style = AppleTypography.caption1.tabular(),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            IconButton(
                                onClick = {
                                    haptics.lightImpact()
                                    castManager.previousVideo()
                                },
                                modifier = Modifier.applePressable(0.88f),
                            ) {
                                Icon(Icons.Default.SkipPrevious, stringResource(TLMR.strings.cast_previous_video))
                            }
                            IconButton(
                                onClick = {
                                    haptics.lightImpact()
                                    castManager.seekRelative(-30)
                                },
                                modifier = Modifier.applePressable(0.88f),
                            ) {
                                Icon(Icons.Default.FastRewind, stringResource(TLMR.strings.cast_rewind_30s))
                            }
                            IconButton(
                                onClick = {
                                    haptics.lightImpact()
                                    castManager.togglePlayPause()
                                },
                                modifier = Modifier.applePressable(0.88f),
                            ) {
                                Icon(
                                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    stringResource(if (isPlaying) TLMR.strings.cast_pause else TLMR.strings.cast_play),
                                )
                            }
                            IconButton(
                                onClick = {
                                    haptics.lightImpact()
                                    castManager.seekRelative(30)
                                },
                                modifier = Modifier.applePressable(0.88f),
                            ) {
                                Icon(Icons.Default.FastForward, stringResource(TLMR.strings.cast_forward_30s))
                            }
                            IconButton(
                                onClick = {
                                    haptics.lightImpact()
                                    castManager.nextVideo()
                                },
                                modifier = Modifier.applePressable(0.88f),
                            ) {
                                Icon(Icons.Default.SkipNext, stringResource(TLMR.strings.cast_next_video))
                            }
                        }

                        Column {
                            Text(
                                text = "${stringResource(TLMR.strings.cast_volume)}: ${(volume.value * 100).toInt()}%",
                                style = AppleTypography.caption1.tabular(),
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                            Slider(
                                value = volume.value,
                                onValueChange = { castManager.setVolume(it) },
                                valueRange = 0f..1f,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                },
                buttons = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = {
                                haptics.lightImpact()
                                castManager.endSession()
                                onDismiss()
                            },
                            modifier = Modifier.applePressable(0.95f),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = stringResource(TLMR.strings.cast_end_session),
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                                Text(text = stringResource(TLMR.strings.cast_end_session))
                            }
                        }
                        TextButton(
                            onClick = {
                                haptics.lightImpact()
                                onDismiss()
                            },
                            modifier = Modifier.applePressable(0.95f),
                        ) {
                            Text(text = LocalContext.current.getString(R.string.ok))
                        }
                    }
                },
            )
        }
    }
}

internal fun formatCastTime(seconds: Double): String {
    val total = seconds.toLong().coerceAtLeast(0)
    val hours = total / 3600
    val minutes = total / 60 % 60
    val secs = total % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, secs) else "%d:%02d".format(minutes, secs)
}
