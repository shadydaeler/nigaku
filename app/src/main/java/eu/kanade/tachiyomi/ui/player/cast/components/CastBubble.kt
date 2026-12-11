package eu.kanade.tachiyomi.ui.player.cast.components

import android.content.Context
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CastConnected
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.SessionManagerListener
import eu.kanade.tachiyomi.ui.player.CastManager
import eu.kanade.tachiyomi.ui.player.cast.ExpandedControlsActivity
import eu.kanade.tachiyomi.ui.player.cast.direct.DirectCastState
import kotlinx.coroutines.launch
import mihon.app.di.appGraph
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.apple.project
import tachiyomi.presentation.core.apple.rubberband
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import kotlin.math.roundToInt

/**
 * Small button docked to a side of the screen anywhere in the app while a cast device is
 * connected, whether or not it plays something, that opens the cast controls. It can be dragged
 * along the edge or to the other side, where it docks again, so it never stays over a button.
 */
@Composable
fun CastBubble(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val preferences = remember { context.appGraph.playerPreferences }
    val castEnabled by preferences.enableCast().collectAsState()
    val bubbleEnabled by preferences.showCastBubble().collectAsState()
    if (!castEnabled || !bubbleEnabled) return

    val googleCastConnected = rememberCastConnected(context)
    val directState by remember { context.appGraph.directCastController.state }.collectAsState()
    val directConnected = directState?.phase == DirectCastState.Phase.CONNECTED
    val connected = googleCastConnected || directConnected
    // The Google Cast controls screen needs the Cast SDK; the direct backend has its own dialog.
    var showDirectControls by remember { mutableStateOf(false) }
    // Created on first use and kept, so opening the dialog again does not start another observer.
    val directCastManager = remember(context) {
        lazy { (context as? ComponentActivity)?.let { CastManager(it, context.appGraph.preferenceStore) } }
    }
    if (showDirectControls && directConnected) {
        directCastManager.value?.let { castManager ->
            CastPlayerDialog(castManager = castManager, onDismiss = { showDirectControls = false })
        }
    }
    val scope = rememberCoroutineScope()
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val haptics = currentAppleHaptics()
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    var parentSize by remember { mutableStateOf(IntSize.Zero) }
    var bubbleSize by remember { mutableStateOf(IntSize.Zero) }
    val margin = with(LocalDensity.current) { 2 * EDGE_MARGIN.roundToPx() }
    // Docked at the vertical center of the end edge by default, so offsets are relative to it.
    val startEdge = -(parentSize.width - bubbleSize.width - margin).toFloat().coerceAtLeast(0f)
    val verticalRoom = ((parentSize.height - bubbleSize.height) / 2 - margin).toFloat().coerceAtLeast(0f)

    // Restored as a side and a relative height, so it stays on screen after a rotation.
    LaunchedEffect(startEdge, verticalRoom) {
        if (bubbleSize == IntSize.Zero) return@LaunchedEffect
        offsetX.snapTo(if (preferences.castBubbleAtStart().get()) startEdge else 0f)
        offsetY.snapTo(preferences.castBubbleVerticalBias().get().coerceIn(-1f, 1f) * verticalRoom)
    }

    val settleBubble: (Float, Float) -> Unit = { vx, vy ->
        val projectedX = offsetX.value + project(vx, decelRate = 0.998f)
        val atStart = projectedX < startEdge / 2f
        val targetX = if (atStart) startEdge else 0f
        val targetY = (offsetY.value + project(vy, decelRate = 0.985f))
            .coerceIn(-verticalRoom, verticalRoom)

        preferences.castBubbleAtStart().set(atStart)
        if (verticalRoom > 0f) {
            preferences.castBubbleVerticalBias().set(targetY / verticalRoom)
        }
        haptics.lightImpact()

        scope.launch {
            if (reduceMotion) {
                offsetX.snapTo(targetX)
                offsetY.snapTo(targetY)
            } else {
                launch {
                    offsetX.animateTo(
                        targetValue = targetX,
                        animationSpec = appleSpring(response = 0.40f, damping = 1.0f),
                        initialVelocity = vx,
                    )
                }
                launch {
                    offsetY.animateTo(
                        targetValue = targetY,
                        animationSpec = appleSpring(response = 0.40f, damping = 1.0f),
                        initialVelocity = vy,
                    )
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { parentSize = it },
    ) {
        AnimatedVisibility(
            visible = connected,
            enter = if (reduceMotion) {
                fadeIn(animationSpec = tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs))
            } else {
                scaleIn(animationSpec = appleSpring(response = 0.30f, damping = 0.85f)) + fadeIn()
            },
            exit = if (reduceMotion) {
                fadeOut(animationSpec = tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs))
            } else {
                scaleOut(animationSpec = appleSpring(response = 0.25f, damping = 1.0f)) + fadeOut()
            },
            modifier = modifier
                .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                .onSizeChanged { bubbleSize = it }
                .pointerInput(startEdge, verticalRoom, reduceMotion) {
                    val velocityTracker = VelocityTracker()
                    var rawX = 0f
                    var rawY = 0f
                    detectDragGestures(
                        onDragStart = {
                            rawX = offsetX.value
                            rawY = offsetY.value
                            velocityTracker.resetTracking()
                            scope.launch {
                                offsetX.stop()
                                offsetY.stop()
                            }
                        },
                        onDrag = { change, amount ->
                            change.consume()
                            rawX += amount.x
                            rawY += amount.y
                            velocityTracker.addPosition(change.uptimeMillis, Offset(rawX, rawY))

                            val horizDim = bubbleSize.width.toFloat().coerceAtLeast(100f)
                            val vertDim = bubbleSize.height.toFloat().coerceAtLeast(100f)
                            val boundedX = when {
                                rawX < startEdge -> startEdge + rubberband(rawX - startEdge, horizDim)
                                rawX > 0f -> rubberband(rawX, horizDim)
                                else -> rawX
                            }
                            val boundedY = when {
                                rawY < -verticalRoom -> -verticalRoom + rubberband(rawY + verticalRoom, vertDim)
                                rawY > verticalRoom -> verticalRoom + rubberband(rawY - verticalRoom, vertDim)
                                else -> rawY
                            }
                            scope.launch {
                                offsetX.snapTo(boundedX)
                                offsetY.snapTo(boundedY)
                            }
                        },
                        onDragEnd = {
                            val velocity = velocityTracker.calculateVelocity()
                            settleBubble(velocity.x, velocity.y)
                        },
                        onDragCancel = {
                            settleBubble(0f, 0f)
                        },
                    )
                },
        ) {
            val interactionSource = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .applePressable(
                        pressedScale = 0.92f,
                        interactionSource = interactionSource,
                    )
                    .appleGlass(
                        tier = AppleGlassTier.Capsule,
                        shape = AppleShapes.Capsule,
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = {
                            haptics.lightImpact()
                            if (directConnected) {
                                showDirectControls = true
                            } else {
                                context.startActivity(Intent(context, ExpandedControlsActivity::class.java))
                            }
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.CastConnected,
                    contentDescription = stringResource(TLMR.strings.pref_show_cast_bubble),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

private val EDGE_MARGIN = 8.dp

@Composable
private fun rememberCastConnected(context: Context): Boolean {
    // Cast needs Google Play services, which some devices lack.
    val sessionManager = remember { runCatching { CastContext.getSharedInstance(context).sessionManager }.getOrNull() }
        ?: return false
    var connected by remember { mutableStateOf(sessionManager.currentCastSession?.isConnected == true) }

    DisposableEffect(sessionManager) {
        val listener = object : SessionManagerListener<CastSession> {
            override fun onSessionStarted(session: CastSession, sessionId: String) {
                connected = true
            }
            override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) {
                connected = true
            }
            override fun onSessionEnded(session: CastSession, error: Int) {
                connected = false
            }
            override fun onSessionSuspended(session: CastSession, reason: Int) {
                connected = false
            }
            override fun onSessionStarting(session: CastSession) = Unit
            override fun onSessionStartFailed(session: CastSession, error: Int) = Unit
            override fun onSessionEnding(session: CastSession) = Unit
            override fun onSessionResuming(session: CastSession, sessionId: String) = Unit
            override fun onSessionResumeFailed(session: CastSession, error: Int) = Unit
        }
        sessionManager.addSessionManagerListener(listener, CastSession::class.java)
        connected = sessionManager.currentCastSession?.isConnected == true
        onDispose { sessionManager.removeSessionManagerListener(listener, CastSession::class.java) }
    }
    return connected
}
