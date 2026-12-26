package eu.kanade.presentation.entries.manga.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.entries.components.DotSeparatorText
import eu.kanade.tachiyomi.data.download.manga.model.MangaDownload
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.BookmarkAdd
import mihon.icons.materialsymbols.rounded.BookmarkRemove
import mihon.icons.materialsymbols.rounded.Delete
import mihon.icons.materialsymbols.rounded.Done
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.FileDownloadOff
import mihon.icons.materialsymbols.rounded.RemoveDone
import mihon.icons.materialsymbols.roundedfilled.Bookmark
import mihon.icons.materialsymbols.roundedfilled.Circle
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.apple.project
import tachiyomi.presentation.core.apple.rubberband
import tachiyomi.presentation.core.components.material.DISABLED_ALPHA
import tachiyomi.presentation.core.components.material.SECONDARY_ALPHA
import tachiyomi.presentation.core.i18n.stringResource
import kotlin.math.roundToInt

@Composable
fun MangaChapterListItem(
    title: String,
    date: String?,
    readProgress: String?,
    scanlator: String?,
    read: Boolean,
    bookmark: Boolean,
    selected: Boolean,
    isAnyChapterSelected: Boolean = false,
    downloadIndicatorEnabled: Boolean,
    downloadStateProvider: () -> MangaDownload.State,
    downloadProgressProvider: () -> Int,
    chapterSwipeStartAction: LibraryPreferences.ChapterSwipeAction,
    chapterSwipeEndAction: LibraryPreferences.ChapterSwipeAction,
    onLongClick: () -> Unit,
    onClick: () -> Unit,
    onDownloadClick: ((ChapterDownloadAction) -> Unit)?,
    onChapterSwipe: (LibraryPreferences.ChapterSwipeAction) -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    showBottomDivider: Boolean = false,
) {
    val appleColors = LocalAppleColors.current
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val haptics = currentAppleHaptics()
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val downloadState = downloadStateProvider()
    val startConfig = remember(chapterSwipeStartAction, read, bookmark, downloadState, appleColors) {
        getSwipeActionConfig(
            action = chapterSwipeStartAction,
            read = read,
            bookmark = bookmark,
            downloadState = downloadState,
            accentColor = appleColors.accent,
            destructiveColor = appleColors.destructive,
            onAccentColor = Color.White,
        )
    }
    val endConfig = remember(chapterSwipeEndAction, read, bookmark, downloadState, appleColors) {
        getSwipeActionConfig(
            action = chapterSwipeEndAction,
            read = read,
            bookmark = bookmark,
            downloadState = downloadState,
            accentColor = appleColors.accent,
            destructiveColor = appleColors.destructive,
            onAccentColor = Color.White,
        )
    }

    val rightDragConfig = if (isRtl) endConfig else startConfig
    val leftDragConfig = if (isRtl) startConfig else endConfig
    val swipeEnabled = !isAnyChapterSelected && (rightDragConfig != null || leftDragConfig != null)

    val offsetX = remember { Animatable(0f) }
    var rawDragX by remember { mutableFloatStateOf(0f) }
    var thresholdCrossed by remember { mutableStateOf(false) }

    val swipeThresholdPx = with(density) { SwipeActionThreshold.toPx() }
    val resistanceDimensionPx = with(density) { 120.dp.toPx() }

    val swipeDirection = remember {
        derivedStateOf {
            when {
                offsetX.value > 0.5f -> 1
                offsetX.value < -0.5f -> -1
                else -> 0
            }
        }
    }
    val activeSwipeConfig = when (swipeDirection.value) {
        1 -> rightDragConfig
        -1 -> leftDragConfig
        else -> null
    }
    val swipeBackgroundColor by animateColorAsState(
        targetValue = when {
            activeSwipeConfig == null -> appleColors.tertiaryGroupedBackground
            thresholdCrossed -> activeSwipeConfig.activeColor
            else -> appleColors.tertiaryGroupedBackground
        },
        animationSpec = tween(durationMillis = 120),
        label = "chapterSwipeBg",
    )
    val swipeIconScale by animateFloatAsState(
        targetValue = if (thresholdCrossed) 1.15f else 0.85f,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.25f, damping = 0.75f),
        label = "chapterSwipeIconScale",
    )

    val rowBackground = if (selected) {
        appleColors.accent.copy(alpha = if (appleColors.isDark) 0.22f else 0.14f)
    } else {
        appleColors.secondaryGroupedBackground
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(appleColors.secondaryGroupedBackground)
            .draggable(
                orientation = Orientation.Horizontal,
                enabled = swipeEnabled,
                state = rememberDraggableState { delta ->
                    rawDragX += delta
                    val visualX = when {
                        rawDragX > 0f && rightDragConfig != null -> {
                            if (rawDragX <= swipeThresholdPx) {
                                rawDragX
                            } else {
                                swipeThresholdPx + rubberband(
                                    overshoot = rawDragX - swipeThresholdPx,
                                    dimension = resistanceDimensionPx,
                                    constant = 0.55f,
                                )
                            }
                        }

                        rawDragX < 0f && leftDragConfig != null -> {
                            if (-rawDragX <= swipeThresholdPx) {
                                rawDragX
                            } else {
                                -swipeThresholdPx + rubberband(
                                    overshoot = rawDragX + swipeThresholdPx,
                                    dimension = resistanceDimensionPx,
                                    constant = 0.55f,
                                )
                            }
                        }

                        rawDragX > 0f -> rubberband(rawDragX, 64f, 0.15f)

                        rawDragX < 0f -> rubberband(rawDragX, 64f, 0.15f)

                        else -> 0f
                    }

                    val crossed = (visualX >= swipeThresholdPx && rightDragConfig != null) ||
                        (visualX <= -swipeThresholdPx && leftDragConfig != null)
                    if (crossed && !thresholdCrossed) {
                        thresholdCrossed = true
                        haptics.gestureThreshold()
                    } else if (!crossed && thresholdCrossed) {
                        thresholdCrossed = false
                        haptics.lightImpact()
                    }
                    scope.launch(start = CoroutineStart.UNDISPATCHED) { offsetX.snapTo(visualX) }
                },
                onDragStarted = {
                    rawDragX = offsetX.value
                    thresholdCrossed = false
                },
                onDragStopped = { velocityX ->
                    val currentX = offsetX.value
                    val projectedX = currentX + project(velocityPxPerSec = velocityX, decelRate = 0.99f)
                    val triggerRight = rightDragConfig != null && currentX > 0f && (
                        (projectedX >= swipeThresholdPx || currentX >= swipeThresholdPx)
                        )
                    val triggerLeft = leftDragConfig != null && currentX < 0f && (
                        (projectedX <= -swipeThresholdPx || currentX <= -swipeThresholdPx)
                        )
                    val triggered = when {
                        triggerRight -> rightDragConfig
                        triggerLeft -> leftDragConfig
                        else -> null
                    }
                    if (triggered != null) {
                        if (!thresholdCrossed) haptics.gestureThreshold()
                        onChapterSwipe(triggered.action)
                    }
                    thresholdCrossed = false
                    rawDragX = 0f
                    scope.launch {
                        if (reduceMotion) {
                            offsetX.snapTo(0f)
                        } else {
                            offsetX.animateTo(
                                targetValue = 0f,
                                initialVelocity = velocityX,
                                animationSpec = appleSpring(response = 0.32f, damping = 0.85f),
                            )
                        }
                    }
                },
            ),
    ) {
        val direction = swipeDirection.value
        if (direction != 0 && activeSwipeConfig != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(swipeBackgroundColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = if (direction > 0) {
                    if (isRtl) Alignment.CenterEnd else Alignment.CenterStart
                } else {
                    if (isRtl) Alignment.CenterStart else Alignment.CenterEnd
                },
            ) {
                Icon(
                    imageVector = activeSwipeConfig.icon,
                    contentDescription = null,
                    tint = if (thresholdCrossed) {
                        activeSwipeConfig.iconTint
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.graphicsLayer {
                        scaleX = swipeIconScale
                        scaleY = swipeIconScale
                    },
                )
            }
        }

        Column(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = offsetX.value.takeIf { it.isFinite() }?.roundToInt() ?: 0,
                        y = 0,
                    )
                }
                .fillMaxWidth()
                .background(rowBackground)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!read) {
                            Icon(
                                imageVector = MaterialSymbols.RoundedFilled.Circle,
                                contentDescription = stringResource(MR.strings.unread),
                                modifier = Modifier
                                    .size(7.dp),
                                tint = appleColors.accent,
                            )
                        }
                        if (bookmark) {
                            Icon(
                                imageVector = MaterialSymbols.RoundedFilled.Bookmark,
                                contentDescription = stringResource(MR.strings.action_filter_bookmarked),
                                modifier = Modifier
                                    .size(15.dp),
                                tint = appleColors.accent,
                            )
                        }
                        Text(
                            text = title,
                            style = AppleTypography.subheadline.tabular().copy(
                                fontWeight = if (!read) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = LocalContentColor.current.copy(alpha = if (read) DISABLED_ALPHA else 1f),
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val subtitleStyle = AppleTypography.footnote.tabular()
                            .merge(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                    .copy(alpha = if (read) DISABLED_ALPHA else SECONDARY_ALPHA),
                            )
                        ProvideTextStyle(value = subtitleStyle) {
                            if (date != null) {
                                Text(
                                    text = date,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (readProgress != null || scanlator != null) DotSeparatorText()
                            }
                            if (readProgress != null) {
                                Text(
                                    text = readProgress,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = LocalContentColor.current.copy(alpha = DISABLED_ALPHA),
                                )
                                if (scanlator != null) DotSeparatorText()
                            }
                            if (scanlator != null) {
                                Text(
                                    text = scanlator,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                ChapterDownloadIndicator(
                    enabled = downloadIndicatorEnabled,
                    modifier = Modifier.padding(start = 4.dp),
                    downloadStateProvider = downloadStateProvider,
                    downloadProgressProvider = downloadProgressProvider,
                    onClick = { onDownloadClick?.invoke(it) },
                )
            }

            if (showBottomDivider) {
                AppleInsetDivider(startIndent = 16.dp)
            }
        }
    }
}

private data class ChapterSwipeActionConfig(
    val action: LibraryPreferences.ChapterSwipeAction,
    val icon: ImageVector,
    val activeColor: Color,
    val iconTint: Color,
)

private fun getSwipeActionConfig(
    action: LibraryPreferences.ChapterSwipeAction,
    read: Boolean,
    bookmark: Boolean,
    downloadState: MangaDownload.State,
    accentColor: Color,
    destructiveColor: Color,
    onAccentColor: Color,
): ChapterSwipeActionConfig? {
    return when (action) {
        LibraryPreferences.ChapterSwipeAction.ToggleRead -> ChapterSwipeActionConfig(
            action = action,
            icon = if (!read) MaterialSymbols.Rounded.Done else MaterialSymbols.Rounded.RemoveDone,
            activeColor = accentColor,
            iconTint = onAccentColor,
        )

        LibraryPreferences.ChapterSwipeAction.ToggleBookmark -> ChapterSwipeActionConfig(
            action = action,
            icon = if (!bookmark) MaterialSymbols.Rounded.BookmarkAdd else MaterialSymbols.Rounded.BookmarkRemove,
            activeColor = accentColor,
            iconTint = onAccentColor,
        )

        LibraryPreferences.ChapterSwipeAction.Download -> ChapterSwipeActionConfig(
            action = action,
            icon = when (downloadState) {
                MangaDownload.State.NOT_DOWNLOADED, MangaDownload.State.ERROR -> MaterialSymbols.Rounded.Download
                MangaDownload.State.QUEUE, MangaDownload.State.DOWNLOADING -> MaterialSymbols.Rounded.FileDownloadOff
                MangaDownload.State.DOWNLOADED -> MaterialSymbols.Rounded.Delete
            },
            activeColor = if (downloadState == MangaDownload.State.DOWNLOADED) destructiveColor else accentColor,
            iconTint = onAccentColor,
        )

        LibraryPreferences.ChapterSwipeAction.Disabled -> null
    }
}

private val SwipeActionThreshold = 56.dp
