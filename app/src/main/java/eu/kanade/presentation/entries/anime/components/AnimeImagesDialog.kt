package eu.kanade.presentation.entries.anime.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.size.Size
import eu.kanade.presentation.entries.EditCoverAction
import eu.kanade.tachiyomi.data.coil.useBackground
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.Delete
import mihon.icons.materialsymbols.rounded.Edit
import mihon.icons.materialsymbols.rounded.KeyboardArrowLeft
import mihon.icons.materialsymbols.rounded.KeyboardArrowRight
import mihon.icons.materialsymbols.rounded.Save
import mihon.icons.materialsymbols.rounded.Share
import tachiyomi.core.common.util.lang.launchUI
import tachiyomi.domain.entries.anime.model.Anime
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleActivitySpinner
import tachiyomi.presentation.core.apple.AppleGlassIconButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.apple.project
import tachiyomi.presentation.core.apple.rubberband
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun AnimeImagesDialog(
    anime: Anime,
    isCustomCover: Boolean,
    isCustomBackground: Boolean,
    snackbarHostState: SnackbarHostState,
    pagerState: PagerState,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    onEditClick: ((EditCoverAction) -> Unit)?,
    onDismissRequest: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val appleColors = LocalAppleColors.current
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val haptics = currentAppleHaptics()

    val isCover = pagerState.currentPage != 1
    val hasCustomForCurrentPage = if (isCover) isCustomCover else isCustomBackground
    val arrowIcon = if (isCover) {
        MaterialSymbols.Rounded.KeyboardArrowRight
    } else {
        MaterialSymbols.Rounded.KeyboardArrowLeft
    }
    val (editImageStringResource, alternateImageStringResource) = if (isCover) {
        MR.strings.action_edit_cover to AYMR.strings.action_edit_background
    } else {
        AYMR.strings.action_edit_background to MR.strings.action_edit_cover
    }

    val onImageSwitchClicked: () -> Unit = {
        haptics.segmentTick()
        scope.launchUI {
            pagerState.animateScrollToPage(1 - pagerState.currentPage)
        }
    }

    var isZoomed by remember { mutableStateOf(false) }
    var showChrome by remember { mutableStateOf(true) }
    var containerHeightPx by remember { mutableFloatStateOf(0f) }
    val dismissOffsetY = remember { Animatable(0f) }
    val dismissThresholdPx = with(density) { 140.dp.toPx() }
    val dismissSpring = remember { appleSpring<Float>(response = 0.30f, damping = 0.85f) }
    val isDraggingToDismiss by remember { derivedStateOf { abs(dismissOffsetY.value) >= 24f } }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = Color.Transparent,
            topBar = {
                AnimatedVisibility(
                    visible = showChrome && !isDraggingToDismiss,
                    enter = fadeIn(tween(150)),
                    exit = fadeOut(tween(120)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppleGlassIconButton(
                            onClick = onDismissRequest,
                            smoked = true,
                        ) {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.Close,
                                contentDescription = stringResource(MR.strings.action_close),
                            )
                        }

                        Row(
                            modifier = Modifier
                                .appleSmokedGlass(shape = AppleShapes.Capsule)
                                .applePressable(pressedScale = 0.95f)
                                .clickable(
                                    role = Role.Button,
                                    onClick = onImageSwitchClicked,
                                )
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "${pagerState.currentPage + 1} / 2",
                                style = AppleTypography.caption1.tabular(),
                                color = Color.White,
                            )
                            Icon(
                                imageVector = arrowIcon,
                                contentDescription = stringResource(alternateImageStringResource),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            },
            bottomBar = {
                AnimatedVisibility(
                    visible = showChrome && !isDraggingToDismiss,
                    enter = fadeIn(tween(150)),
                    exit = fadeOut(tween(120)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            modifier = Modifier
                                .appleSmokedGlass(shape = AppleShapes.Large)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            LightboxActionButton(
                                icon = MaterialSymbols.Rounded.Save,
                                label = stringResource(MR.strings.action_save),
                                onClick = onSaveClick,
                            )
                            LightboxActionButton(
                                icon = MaterialSymbols.Rounded.Share,
                                label = stringResource(MR.strings.action_share),
                                onClick = onShareClick,
                            )
                            if (onEditClick != null) {
                                LightboxActionButton(
                                    icon = MaterialSymbols.Rounded.Edit,
                                    label = stringResource(editImageStringResource),
                                    onClick = { onEditClick(EditCoverAction.EDIT) },
                                )
                                if (hasCustomForCurrentPage) {
                                    LightboxActionButton(
                                        icon = MaterialSymbols.Rounded.Delete,
                                        label = stringResource(MR.strings.action_delete),
                                        tint = appleColors.destructive,
                                        onClick = { onEditClick(EditCoverAction.DELETE) },
                                    )
                                }
                            }
                        }
                    }
                }
            },
        ) { _ ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val backdropAlpha =
                            (1f - (abs(dismissOffsetY.value) / (dismissThresholdPx * 2.4f)).coerceIn(0f, 0.72f))
                        drawRect(Color.Black.copy(alpha = backdropAlpha))
                    }
                    .onSizeChanged { containerHeightPx = it.height.toFloat() },
            ) {
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = !isZoomed,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    // A new page per edit: the previous image must not outlive the file it was loaded from
                    key(if (page == 1) anime.backgroundLastModified else anime.coverLastModified) {
                        ZoomableDismissibleLightboxPage(
                            anime = anime,
                            useBackground = page == 1,
                            containerHeightPx = containerHeightPx,
                            dismissThresholdPx = dismissThresholdPx,
                            reduceMotion = reduceMotion,
                            onZoomChanged = { zoomed ->
                                if (page == pagerState.currentPage) {
                                    isZoomed = zoomed
                                }
                            },
                            onTap = { showChrome = !showChrome },
                            onVerticalDragOffset = { deltaY ->
                                val rawNext = dismissOffsetY.value + deltaY
                                val nextOffset = if (rawNext < 0f) {
                                    rubberband(
                                        overshoot = rawNext,
                                        dimension = (containerHeightPx * 0.45f).coerceAtLeast(1f),
                                    )
                                } else {
                                    rawNext
                                }
                                scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                    dismissOffsetY.snapTo(nextOffset)
                                }
                            },
                            onVerticalDragEnd = { velocityY ->
                                val currentY = dismissOffsetY.value
                                val projectedY = currentY + project(velocityY, decelRate = 0.998f)
                                if (currentY > 0f && projectedY >= dismissThresholdPx) {
                                    haptics.lightImpact()
                                    scope.launch {
                                        if (reduceMotion) {
                                            onDismissRequest()
                                        } else {
                                            dismissOffsetY.animateTo(
                                                targetValue = containerHeightPx.coerceAtLeast(dismissThresholdPx * 3f),
                                                initialVelocity = velocityY,
                                                animationSpec = dismissSpring,
                                            )
                                            onDismissRequest()
                                        }
                                    }
                                } else {
                                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                        if (reduceMotion) {
                                            dismissOffsetY.snapTo(0f)
                                        } else {
                                            dismissOffsetY.animateTo(
                                                targetValue = 0f,
                                                initialVelocity = velocityY,
                                                animationSpec = dismissSpring,
                                            )
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .offset { IntOffset(0, dismissOffsetY.value.roundToInt()) }
                                .graphicsLayer {
                                    val progress =
                                        dismissOffsetY.value.coerceAtLeast(0f) / (dismissThresholdPx * 6f)
                                    val dragScale = 1f - progress.coerceIn(0f, 0.12f)
                                    scaleX = dragScale
                                    scaleY = dragScale
                                },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoomableDismissibleLightboxPage(
    anime: Anime,
    useBackground: Boolean,
    containerHeightPx: Float,
    dismissThresholdPx: Float,
    reduceMotion: Boolean,
    onZoomChanged: (Boolean) -> Unit,
    onTap: () -> Unit,
    onVerticalDragOffset: (Float) -> Unit,
    onVerticalDragEnd: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var boxWidthPx by remember { mutableFloatStateOf(0f) }
    var boxHeightPx by remember { mutableFloatStateOf(0f) }

    val isZoomed by remember { derivedStateOf { scale.value > 1.01f } }
    LaunchedEffect(isZoomed) {
        onZoomChanged(isZoomed)
    }

    fun clampPan(offset: Offset, currentScale: Float): Offset {
        if (currentScale <= 1f) return Offset.Zero
        val maxX = ((boxWidthPx * (currentScale - 1f)) / 2f).coerceAtLeast(0f)
        val maxY = ((boxHeightPx * (currentScale - 1f)) / 2f).coerceAtLeast(0f)
        return Offset(
            x = offset.x.coerceIn(-maxX, maxX),
            y = offset.y.coerceIn(-maxY, maxY),
        )
    }

    val tapGestureModifier = Modifier.pointerInput(Unit) {
        detectTapGestures(
            onTap = { onTap() },
            onDoubleTap = {
                scope.launch(start = CoroutineStart.UNDISPATCHED) {
                    val targetScale = if (scale.value > 1.05f) 1f else 2.5f
                    if (targetScale == 1f) {
                        panOffset = Offset.Zero
                    }
                    if (reduceMotion) {
                        scale.snapTo(targetScale)
                    } else {
                        scale.animateTo(
                            targetValue = targetScale,
                            animationSpec = appleSpring(response = 0.32f, damping = 0.85f),
                        )
                    }
                }
            },
        )
    }

    val gestureModifier = Modifier.pointerInput(containerHeightPx, dismissThresholdPx) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val velocityTracker = VelocityTracker()
            var totalDelta = Offset.Zero
            var draggingVertically = false
            var zooming = false
            val touchSlop = viewConfiguration.touchSlop

            while (true) {
                val event = awaitPointerEvent()
                val pressedCount = event.changes.count { it.pressed }
                if (pressedCount == 0) break

                if (pressedCount >= 2 || zooming) {
                    zooming = true
                    if (pressedCount >= 2) {
                        val zoomChange = event.calculateZoom()
                        val panChange = event.calculatePan()
                        val nextScale = (scale.value * zoomChange).coerceIn(1f, 4f)
                        if (zoomChange != 1f) {
                            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                                scale.snapTo(nextScale)
                            }
                        }
                        panOffset = clampPan(panOffset + panChange, nextScale)
                    }
                    event.changes.forEach { it.consume() }
                    continue
                }

                val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.first()
                val delta = change.positionChange()

                if (scale.value > 1.01f) {
                    totalDelta += delta
                    if (totalDelta.getDistance() > touchSlop) {
                        panOffset = clampPan(panOffset + delta, scale.value)
                        change.consume()
                    }
                    continue
                }

                totalDelta += delta

                if (!draggingVertically) {
                    val absX = abs(totalDelta.x)
                    val absY = abs(totalDelta.y)
                    if (absY > touchSlop && absY > absX * 1.2f) {
                        draggingVertically = true
                    } else if (absX > touchSlop && absX > absY) {
                        // Yield to HorizontalPager
                        break
                    }
                }

                if (draggingVertically) {
                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                    onVerticalDragOffset(delta.y)
                    change.consume()
                }
            }

            if (draggingVertically) {
                val velocityY = velocityTracker.calculateVelocity().y
                onVerticalDragEnd(velocityY)
            }
        }
    }

    val context = LocalContext.current
    val imageLastModified = if (useBackground) anime.backgroundLastModified else anime.coverLastModified
    val imageUrl = if (useBackground) anime.backgroundUrl else anime.thumbnailUrl
    val imageRequest = remember(context, anime.id, imageUrl, imageLastModified, useBackground) {
        ImageRequest.Builder(context)
            .data(anime)
            .useBackground(useBackground)
            .size(Size.ORIGINAL)
            .crossfade(true)
            .build()
    }

    Box(
        modifier = modifier
            .onSizeChanged {
                boxWidthPx = it.width.toFloat()
                boxHeightPx = it.height.toFloat()
            }
            .then(tapGestureModifier)
            .then(gestureModifier),
        contentAlignment = Alignment.Center,
    ) {
        SubcomposeAsyncImage(
            model = imageRequest,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            loading = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    AppleActivitySpinner(color = Color.White)
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    translationX = panOffset.x
                    translationY = panOffset.y
                },
        )
    }
}

@Composable
private fun LightboxActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: Color = Color.White,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .clip(AppleShapes.Medium)
            .applePressable(
                pressedScale = 0.92f,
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
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = AppleTypography.caption2.copy(fontWeight = FontWeight.Medium),
            color = tint,
            maxLines = 1,
        )
    }
}
