package eu.kanade.tachiyomi.ui.player.cast

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.ui.player.CastManager
import eu.kanade.tachiyomi.ui.player.cast.components.CastPlayerDialog
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics

@Composable
fun CastMiniController(
    castManager: CastManager,
    modifier: Modifier = Modifier,
    onControllerClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val haptics = currentAppleHaptics()

    val currentMedia by castManager.currentMedia.collectAsState()
    val isPlaying by castManager.isPlaying.collectAsState()

    val currentPosition by castManager.positionSeconds.collectAsState()
    val duration by castManager.durationSeconds.collectAsState()
    var showDirectControls by remember { mutableStateOf(false) }

    val animatedProgress by animateFloatAsState(
        targetValue = (currentPosition / duration.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f),
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.25f, damping = 1.0f),
        label = "progress",
    )

    if (showDirectControls) {
        CastPlayerDialog(castManager = castManager, onDismiss = { showDirectControls = false })
    }

    val openExpandedControls = {
        // The expanded controls are the Google Cast SDK's; the direct backend has its dialog.
        if (castManager.backend != CastBackend.GOOGLE_CAST) {
            showDirectControls = true
        } else {
            context.startActivity(
                Intent(context, ExpandedControlsActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            (context as? ComponentActivity)?.let { activity ->
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    activity.overrideActivityTransition(
                        android.app.Activity.OVERRIDE_TRANSITION_OPEN,
                        R.anim.fade_in,
                        R.anim.slide_out_up,
                    )
                } else {
                    @Suppress("DEPRECATION")
                    activity.overridePendingTransition(
                        R.anim.fade_in,
                        R.anim.slide_out_up,
                    )
                }
            }
        }
    }

    val cardInteractionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .applePressable(
                pressedScale = 0.98f,
                interactionSource = cardInteractionSource,
            )
            .appleGlass(
                tier = AppleGlassTier.Bar,
                shape = AppleShapes.Large,
            )
            .clickable(
                interactionSource = cardInteractionSource,
                indication = null,
                onClick = {
                    haptics.lightImpact()
                    if (onControllerClick != null) {
                        onControllerClick()
                    } else {
                        openExpandedControls()
                    }
                },
            ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!currentMedia?.thumbnail.isNullOrEmpty()) {
                    AsyncImage(
                        model = currentMedia?.thumbnail,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(AppleShapes.Small),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = currentMedia?.title.orEmpty(),
                        style = AppleTypography.subheadline.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!currentMedia?.subtitle.isNullOrEmpty()) {
                        Text(
                            text = currentMedia?.subtitle.orEmpty(),
                            style = AppleTypography.caption1,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Control buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CastTransportButton(
                        icon = Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        buttonSize = 34.dp,
                        iconSize = 19.dp,
                        alpha = 0.78f,
                        onClick = { castManager.previousVideo() },
                    )
                    CastTransportButton(
                        icon = Icons.Default.Replay10,
                        contentDescription = "Rewind 10s",
                        buttonSize = 34.dp,
                        iconSize = 19.dp,
                        alpha = 0.78f,
                        onClick = { castManager.seekRelative(-10) },
                    )
                    CastTransportButton(
                        icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        buttonSize = 38.dp,
                        iconSize = 24.dp,
                        alpha = 1f,
                        onClick = { castManager.togglePlayPause() },
                    )
                    CastTransportButton(
                        icon = Icons.Default.Forward10,
                        contentDescription = "Forward 10s",
                        buttonSize = 34.dp,
                        iconSize = 19.dp,
                        alpha = 0.78f,
                        onClick = { castManager.seekRelative(10) },
                    )
                    CastTransportButton(
                        icon = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        buttonSize = 34.dp,
                        iconSize = 19.dp,
                        alpha = 0.78f,
                        onClick = { castManager.nextVideo() },
                    )
                }
            }

            if (duration > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(2.dp)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
        }
    }
}

@Composable
private fun CastTransportButton(
    icon: ImageVector,
    contentDescription: String,
    buttonSize: Dp,
    iconSize: Dp,
    alpha: Float,
    onClick: () -> Unit,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .size(buttonSize)
            .clip(AppleShapes.Capsule)
            .applePressable(
                pressedScale = 0.90f,
                interactionSource = interactionSource,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptics.lightImpact()
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(iconSize)
                .alpha(alpha),
        )
    }
}
