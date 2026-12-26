package eu.kanade.presentation.entries.manga.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.size.Size
import eu.kanade.presentation.entries.EditCoverAction
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.Delete
import mihon.icons.materialsymbols.rounded.Edit
import mihon.icons.materialsymbols.rounded.Save
import mihon.icons.materialsymbols.rounded.Share
import tachiyomi.domain.entries.manga.model.Manga
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGlassIconButton
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.apple.project
import tachiyomi.presentation.core.apple.rubberband
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import kotlin.math.abs

@Composable
fun MangaCoverDialog(
    manga: Manga,
    isCustomCover: Boolean,
    snackbarHostState: SnackbarHostState,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    onEditClick: ((EditCoverAction) -> Unit)?,
    onDismissRequest: () -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val appleColors = LocalAppleColors.current
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val haptics = currentAppleHaptics()

    val coverRequest = remember(context, manga.id, manga.thumbnailUrl, manga.coverLastModified) {
        ImageRequest.Builder(context)
            .data(manga)
            .size(Size.ORIGINAL)
            .memoryCachePolicy(CachePolicy.DISABLED)
            .build()
    }

    val dismissSpring = remember { appleSpring<Float>(response = 0.30f, damping = 0.85f) }
    val zoomSpring = remember { appleSpring<Float>(response = 0.30f, damping = 0.85f) }
    val panSpring = remember { appleSpring<Offset>(response = 0.30f, damping = 0.85f) }

    val entryAlpha = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    val panOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val dragOffsetY = remember { Animatable(0f) }

    var containerWidthPx by remember { mutableFloatStateOf(0f) }
    var containerHeightPx by remember { mutableFloatStateOf(0f) }
    var isDismissing by remember { mutableStateOf(false) }
    var showChrome by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (reduceMotion) {
            entryAlpha.animateTo(1f, tween(AppleMotion.ReducedMotionFadeDurationMs))
        } else {
            entryAlpha.animateTo(1f, appleSpring(response = 0.30f, damping = 1.0f))
        }
    }

    val commitDismiss: (Float) -> Unit = { velocityY ->
        if (!isDismissing) {
            isDismissing = true
            haptics.lightImpact()
            scope.launch {
                if (reduceMotion) {
                    entryAlpha.animateTo(0f, tween(AppleMotion.ReducedMotionFadeDurationMs))
                } else {
                    val targetY = containerHeightPx.coerceAtLeast(1000f)
                    launch {
                        entryAlpha.animateTo(0f, tween(durationMillis = 220))
                    }
                    dragOffsetY.animateTo(
                        targetValue = targetY,
                        initialVelocity = velocityY,
                        animationSpec = dismissSpring,
                    )
                }
                onDismissRequest()
            }
        }
    }

    Dialog(
        onDismissRequest = { commitDismiss(0f) },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val dragProgress = if (containerHeightPx > 0f) {
                        (abs(dragOffsetY.value) / (containerHeightPx * 0.45f)).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    val backdropAlpha = (1f - dragProgress * 0.75f) * 0.94f * entryAlpha.value
                    drawRect(Color.Black.copy(alpha = backdropAlpha))
                }
                .onSizeChanged { size ->
                    containerWidthPx = size.width.toFloat()
                    containerHeightPx = size.height.toFloat()
                },
        ) {
            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                containerColor = Color.Transparent,
                bottomBar = {
                    AnimatedVisibility(
                        visible = showChrome && !isDismissing,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(150)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .navigationBarsPadding(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AppleGlassIconButton(
                                onClick = { commitDismiss(0f) },
                                smoked = true,
                                size = 44.dp,
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Close,
                                    contentDescription = stringResource(MR.strings.action_close),
                                    modifier = Modifier.size(22.dp),
                                )
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            Row(
                                modifier = Modifier
                                    .appleSmokedGlass(shape = AppleShapes.Capsule)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AppleGlassIconButton(
                                    onClick = onShareClick,
                                    smoked = true,
                                    size = 40.dp,
                                ) {
                                    Icon(
                                        imageVector = MaterialSymbols.Rounded.Share,
                                        contentDescription = stringResource(MR.strings.action_share),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                AppleGlassIconButton(
                                    onClick = onSaveClick,
                                    smoked = true,
                                    size = 40.dp,
                                ) {
                                    Icon(
                                        imageVector = MaterialSymbols.Rounded.Save,
                                        contentDescription = stringResource(MR.strings.action_save),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                if (onEditClick != null) {
                                    AppleGlassIconButton(
                                        onClick = { onEditClick(EditCoverAction.EDIT) },
                                        smoked = true,
                                        size = 40.dp,
                                    ) {
                                        Icon(
                                            imageVector = MaterialSymbols.Rounded.Edit,
                                            contentDescription = stringResource(MR.strings.action_edit_cover),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    if (isCustomCover) {
                                        AppleGlassIconButton(
                                            onClick = { onEditClick(EditCoverAction.DELETE) },
                                            smoked = true,
                                            size = 40.dp,
                                        ) {
                                            Icon(
                                                imageVector = MaterialSymbols.Rounded.Delete,
                                                contentDescription = stringResource(MR.strings.action_delete),
                                                tint = appleColors.destructive,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
            ) { contentPadding ->
                val touchSlopPx = with(density) { 8.dp.toPx() }
                val dismissThresholdPx = with(density) { 140.dp.toPx() }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding)
                        .pointerInput(containerWidthPx, containerHeightPx) {
                            detectTapGestures(
                                onTap = {
                                    if (scale.value <= 1.02f) {
                                        commitDismiss(0f)
                                    } else {
                                        showChrome = !showChrome
                                    }
                                },
                                onDoubleTap = { tapOffset ->
                                    scope.launch {
                                        if (scale.value > 1.05f) {
                                            launch {
                                                if (reduceMotion) {
                                                    scale.snapTo(1f)
                                                } else {
                                                    scale.animateTo(1f, zoomSpring)
                                                }
                                            }
                                            launch {
                                                if (reduceMotion) {
                                                    panOffset.snapTo(Offset.Zero)
                                                } else {
                                                    panOffset.animateTo(Offset.Zero, panSpring)
                                                }
                                            }
                                        } else {
                                            val targetScale = 2.5f
                                            val center = Offset(containerWidthPx / 2f, containerHeightPx / 2f)
                                            val delta = (center - tapOffset) * (targetScale - 1f)
                                            val maxPanX = (containerWidthPx * (targetScale - 1f)) / 2f
                                            val maxPanY = (containerHeightPx * (targetScale - 1f)) / 2f
                                            val clampedPan = Offset(
                                                x = delta.x.coerceIn(-maxPanX, maxPanX),
                                                y = delta.y.coerceIn(-maxPanY, maxPanY),
                                            )
                                            launch {
                                                if (reduceMotion) {
                                                    scale.snapTo(targetScale)
                                                } else {
                                                    scale.animateTo(targetScale, zoomSpring)
                                                }
                                            }
                                            launch {
                                                if (reduceMotion) {
                                                    panOffset.snapTo(clampedPan)
                                                } else {
                                                    panOffset.animateTo(clampedPan, panSpring)
                                                }
                                            }
                                        }
                                    }
                                },
                            )
                        }
                        .pointerInput(containerWidthPx, containerHeightPx) {
                            val velocityTracker = VelocityTracker()
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                var isDraggingDismiss = false
                                var isPinching = false
                                var totalDragDelta = Offset.Zero
                                var rawDragY = dragOffsetY.value
                                velocityTracker.resetTracking()

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val pressedCount = event.changes.count { it.pressed }
                                    if (pressedCount == 0) break

                                    if (pressedCount >= 2) {
                                        isPinching = true
                                        isDraggingDismiss = false
                                        val zoomChange = event.calculateZoom()
                                        val panChange = event.calculatePan()
                                        val centroid = event.calculateCentroid(useCurrent = false)
                                        val prevScale = scale.value
                                        val nextScale = (prevScale * zoomChange).coerceIn(0.85f, 5f)
                                        val scaleRatio = if (prevScale > 0f) nextScale / prevScale else 1f
                                        val center = Offset(containerWidthPx / 2f, containerHeightPx / 2f)
                                        val centroidOffset = centroid - center
                                        val nextPan = (panOffset.value - centroidOffset) * scaleRatio +
                                            centroidOffset + panChange
                                        val boundScale = nextScale.coerceAtLeast(1f)
                                        val maxPanX = (containerWidthPx * (boundScale - 1f)) / 2f
                                        val maxPanY = (containerHeightPx * (boundScale - 1f)) / 2f
                                        val clampedPan = Offset(
                                            x = nextPan.x.coerceIn(-maxPanX, maxPanX),
                                            y = nextPan.y.coerceIn(-maxPanY, maxPanY),
                                        )
                                        scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                            scale.snapTo(nextScale)
                                            panOffset.snapTo(clampedPan)
                                            if (dragOffsetY.value != 0f) dragOffsetY.snapTo(0f)
                                        }
                                        event.changes.forEach { it.consume() }
                                    } else if (!isPinching) {
                                        val change = event.changes.first()
                                        val delta = change.positionChange()
                                        if (scale.value > 1.02f) {
                                            totalDragDelta += delta
                                            if (totalDragDelta.getDistance() > touchSlopPx) {
                                                val maxPanX = (containerWidthPx * (scale.value - 1f)) / 2f
                                                val maxPanY = (containerHeightPx * (scale.value - 1f)) / 2f
                                                val nextPan = Offset(
                                                    x = (panOffset.value.x + delta.x).coerceIn(-maxPanX, maxPanX),
                                                    y = (panOffset.value.y + delta.y).coerceIn(-maxPanY, maxPanY),
                                                )
                                                scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                                    panOffset.snapTo(nextPan)
                                                }
                                                change.consume()
                                            }
                                        } else {
                                            totalDragDelta += delta
                                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                                            if (!isDraggingDismiss &&
                                                abs(totalDragDelta.y) > touchSlopPx &&
                                                abs(totalDragDelta.y) > abs(totalDragDelta.x)
                                            ) {
                                                isDraggingDismiss = true
                                            }
                                            if (isDraggingDismiss) {
                                                rawDragY += delta.y
                                                val visualY = if (rawDragY < 0f) {
                                                    rubberband(
                                                        overshoot = rawDragY,
                                                        dimension = containerHeightPx.coerceAtLeast(300f),
                                                        constant = 0.45f,
                                                    )
                                                } else {
                                                    rawDragY
                                                }
                                                scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                                    dragOffsetY.snapTo(visualY)
                                                }
                                                change.consume()
                                            }
                                        }
                                    }
                                }

                                if (isPinching || scale.value < 1f) {
                                    val targetScale = scale.value.coerceIn(1f, 5f)
                                    val maxPanX = (containerWidthPx * (targetScale - 1f)) / 2f
                                    val maxPanY = (containerHeightPx * (targetScale - 1f)) / 2f
                                    val targetPan = Offset(
                                        x = panOffset.value.x.coerceIn(-maxPanX, maxPanX),
                                        y = panOffset.value.y.coerceIn(-maxPanY, maxPanY),
                                    )
                                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                        if (reduceMotion) {
                                            scale.snapTo(targetScale)
                                            panOffset.snapTo(targetPan)
                                        } else {
                                            launch { scale.animateTo(targetScale, zoomSpring) }
                                            launch { panOffset.animateTo(targetPan, panSpring) }
                                        }
                                    }
                                } else if (isDraggingDismiss) {
                                    val vy = velocityTracker.calculateVelocity().y
                                    val currentY = dragOffsetY.value
                                    val projectedY = currentY + project(velocityPxPerSec = vy, decelRate = 0.998f)
                                    val effectiveThreshold = dismissThresholdPx
                                        .coerceAtMost(containerHeightPx * 0.25f)
                                        .coerceAtLeast(1f)
                                    if (projectedY > effectiveThreshold || currentY > containerHeightPx * 0.28f) {
                                        commitDismiss(vy)
                                    } else {
                                        scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                            if (reduceMotion) {
                                                dragOffsetY.snapTo(0f)
                                            } else {
                                                dragOffsetY.animateTo(
                                                    targetValue = 0f,
                                                    initialVelocity = vy,
                                                    animationSpec = dismissSpring,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    // A new image per edit: the previous image must not outlive the file it was loaded from
                    key(manga.coverLastModified) {
                        AsyncImage(
                            model = coverRequest,
                            contentDescription = stringResource(MR.strings.manga_cover),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val dragProgress = if (containerHeightPx > 0f) {
                                        (abs(dragOffsetY.value) / (containerHeightPx * 0.45f)).coerceIn(0f, 1f)
                                    } else {
                                        0f
                                    }
                                    val coverScale = scale.value * (1f - dragProgress * 0.08f)
                                    alpha = entryAlpha.value
                                    scaleX = coverScale
                                    scaleY = coverScale
                                    translationX = panOffset.value.x
                                    translationY = panOffset.value.y + dragOffsetY.value
                                },
                        )
                    }
                }
            }
        }
    }
}
