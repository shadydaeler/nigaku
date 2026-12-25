package eu.kanade.presentation.entries.anime.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.ArrowModifier
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.presentation.components.IndicatorModifier
import eu.kanade.presentation.components.IndicatorPadding
import eu.kanade.presentation.components.IndicatorSize
import eu.kanade.presentation.components.IndicatorStrokeWidth
import eu.kanade.presentation.components.TRACK_ALPHA
import eu.kanade.presentation.components.commonClickable
import eu.kanade.tachiyomi.data.download.anime.model.AnimeDownload
import eu.kanade.tachiyomi.data.download.anime.model.EpisodeDownloadProgress
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.ArrowDownward
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.Error
import mihon.icons.materialsymbols.roundedfilled.CheckCircle
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleActivitySpinner
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.IconButtonTokens
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.secondaryItemAlpha
import java.math.BigDecimal
import java.math.RoundingMode

enum class EpisodeDownloadAction {
    START,
    START_NOW,
    CANCEL,
    DELETE,
    SHOW_QUALITIES,
}

@Composable
fun EpisodeDownloadIndicator(
    enabled: Boolean,
    downloadStateProvider: () -> AnimeDownload.State,
    downloadProgressProvider: () -> EpisodeDownloadProgress,
    onClick: (EpisodeDownloadAction) -> Unit,
    // AM (FILE_SIZE) -->
    fileSize: Long?,
    // <-- AM (FILE_SIZE)
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val state = downloadStateProvider()

    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // AM (FILE_SIZE) -->
        if (state == AnimeDownload.State.DOWNLOADED && fileSize != null) {
            Text(
                text = formatFileSize(fileSize),
                maxLines = 1,
                style = AppleTypography.caption1.tabular(),
                color = LocalAppleColors.current.accent,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }
        // <-- AM (FILE_SIZE)

        AnimatedContent(
            targetState = state,
            transitionSpec = {
                if (reduceMotion) {
                    val spec = tween<Float>(durationMillis = AppleMotion.ReducedMotionFadeDurationMs)
                    fadeIn(spec) togetherWith fadeOut(spec)
                } else {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.80f, animationSpec = appleSpring(0.28f, 0.85f)))
                        .togetherWith(fadeOut(tween(140)) + scaleOut(targetScale = 0.80f))
                }
            },
            label = "episodeDownloadIndicatorState",
        ) { targetState ->
            when (targetState) {
                AnimeDownload.State.NOT_DOWNLOADED -> NotDownloadedIndicator(
                    enabled = enabled,
                    modifier = modifier,
                    onClick = onClick,
                )

                AnimeDownload.State.QUEUE, AnimeDownload.State.DOWNLOADING -> DownloadingIndicator(
                    enabled = enabled,
                    modifier = modifier,
                    downloadState = targetState,
                    downloadProgressProvider = downloadProgressProvider,
                    onClick = onClick,
                )

                AnimeDownload.State.DOWNLOADED -> DownloadedIndicator(
                    enabled = enabled,
                    modifier = modifier,
                    onClick = onClick,
                )

                AnimeDownload.State.ERROR -> ErrorIndicator(
                    enabled = enabled,
                    modifier = modifier,
                    onClick = onClick,
                )
            }
        }
    }
}

/** Says that the episode is being converted, which the ring of [EpisodeDownloadIndicator] alone doesn't tell. */
@Composable
fun EpisodeConversionText(downloadProgressProvider: () -> EpisodeDownloadProgress, modifier: Modifier = Modifier) {
    val appleColors = LocalAppleColors.current
    val downloadProgress = downloadProgressProvider()
    if (!downloadProgress.isConverting) return
    Text(
        text = stringResource(TLMR.strings.download_converting_progress, downloadProgress.percent),
        maxLines = 1,
        style = AppleTypography.caption1.tabular(),
        color = appleColors.accent,
        modifier = modifier.padding(start = 10.dp),
    )
}

@Composable
private fun NotDownloadedIndicator(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: (EpisodeDownloadAction) -> Unit,
) {
    Box(
        modifier = modifier
            .size(IconButtonTokens.StateLayerSize)
            .commonClickable(
                enabled = enabled,
                hapticFeedback = LocalHapticFeedback.current,
                onLongClick = { onClick(EpisodeDownloadAction.SHOW_QUALITIES) },
                onClick = { onClick(EpisodeDownloadAction.START) },
            )
            .secondaryItemAlpha(),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = MaterialSymbols.Rounded.Download,
            contentDescription = stringResource(MR.strings.manga_download),
            modifier = Modifier.size(IndicatorSize),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DownloadingIndicator(
    enabled: Boolean,
    downloadState: AnimeDownload.State,
    downloadProgressProvider: () -> EpisodeDownloadProgress,
    onClick: (EpisodeDownloadAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isMenuExpanded by remember { mutableStateOf(false) }
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val resolvedAccent = if (appleColors.isDark == isSystemInDarkTheme()) {
        appleColors.accent
    } else {
        MaterialTheme.colorScheme.primary
    }
    val downloadProgress = downloadProgressProvider()
    Box(
        modifier = modifier
            .size(IconButtonTokens.StateLayerSize)
            .commonClickable(
                enabled = enabled,
                hapticFeedback = LocalHapticFeedback.current,
                onLongClick = { onClick(EpisodeDownloadAction.CANCEL) },
                onClick = { isMenuExpanded = true },
            ),
        contentAlignment = Alignment.Center,
    ) {
        val tint = MaterialTheme.colorScheme.onSurfaceVariant
        val trackColor = tint.copy(alpha = TRACK_ALPHA)
        val indeterminate = downloadState == AnimeDownload.State.QUEUE ||
            (downloadState == AnimeDownload.State.DOWNLOADING && downloadProgress.percent == 0)
        if (indeterminate) {
            AppleActivitySpinner(
                modifier = IndicatorModifier,
                color = tint,
            )
        } else {
            val clampedProgress = (downloadProgress.percent / 100f).coerceIn(0f, 1f)
            val animatedProgress by animateFloatAsState(
                targetValue = clampedProgress,
                animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.30f, damping = 1.0f),
                label = "episodeDownloadProgress",
            )
            Box(
                modifier = IndicatorModifier,
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(IndicatorSize - IndicatorPadding * 2)) {
                    val strokePx = IndicatorStrokeWidth.toPx()
                    val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke,
                    )
                    drawArc(
                        color = resolvedAccent,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = stroke,
                    )
                }
                Icon(
                    imageVector = MaterialSymbols.Rounded.ArrowDownward,
                    contentDescription = null,
                    modifier = ArrowModifier,
                    tint = resolvedAccent,
                )
            }
        }
        DropdownMenu(expanded = isMenuExpanded, onDismissRequest = { isMenuExpanded = false }) {
            val startNowInteraction = remember { MutableInteractionSource() }
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(MR.strings.action_start_downloading_now),
                        style = AppleTypography.callout,
                    )
                },
                onClick = {
                    haptics.lightImpact()
                    onClick(EpisodeDownloadAction.START_NOW)
                    isMenuExpanded = false
                },
                interactionSource = startNowInteraction,
                modifier = Modifier.applePressable(pressedScale = 0.97f, interactionSource = startNowInteraction),
            )
            val cancelInteraction = remember { MutableInteractionSource() }
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(MR.strings.action_cancel),
                        style = AppleTypography.callout,
                        color = appleColors.destructive,
                    )
                },
                onClick = {
                    haptics.lightImpact()
                    onClick(EpisodeDownloadAction.CANCEL)
                    isMenuExpanded = false
                },
                interactionSource = cancelInteraction,
                modifier = Modifier.applePressable(pressedScale = 0.97f, interactionSource = cancelInteraction),
            )
        }
    }
}

@Composable
private fun DownloadedIndicator(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: (EpisodeDownloadAction) -> Unit,
) {
    var isMenuExpanded by remember { mutableStateOf(false) }
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    Box(
        modifier = modifier
            .size(IconButtonTokens.StateLayerSize)
            .commonClickable(
                enabled = enabled,
                hapticFeedback = LocalHapticFeedback.current,
                onLongClick = { isMenuExpanded = true },
                onClick = { isMenuExpanded = true },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = MaterialSymbols.RoundedFilled.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(IndicatorSize),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        DropdownMenu(expanded = isMenuExpanded, onDismissRequest = { isMenuExpanded = false }) {
            val deleteInteraction = remember { MutableInteractionSource() }
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(MR.strings.action_delete),
                        style = AppleTypography.callout,
                        color = appleColors.destructive,
                    )
                },
                onClick = {
                    haptics.lightImpact()
                    onClick(EpisodeDownloadAction.DELETE)
                    isMenuExpanded = false
                },
                interactionSource = deleteInteraction,
                modifier = Modifier.applePressable(pressedScale = 0.97f, interactionSource = deleteInteraction),
            )
        }
    }
}

// AM (FILE_SIZE) -->
private fun formatFileSize(fileSize: Long): String {
    val megaByteSize = fileSize / 1000.0 / 1000.0
    return if (megaByteSize > 900) {
        val gigaByteSize = megaByteSize / 1000.0
        "${BigDecimal(gigaByteSize).setScale(2, RoundingMode.HALF_EVEN)} GB"
    } else {
        "${BigDecimal(megaByteSize).setScale(0, RoundingMode.HALF_EVEN)} MB"
    }
}
// <-- AM (FILE_SIZE)

@Composable
private fun ErrorIndicator(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: (EpisodeDownloadAction) -> Unit,
) {
    Box(
        modifier = modifier
            .size(IconButtonTokens.StateLayerSize)
            .commonClickable(
                enabled = enabled,
                hapticFeedback = LocalHapticFeedback.current,
                onLongClick = { onClick(EpisodeDownloadAction.START) },
                onClick = { onClick(EpisodeDownloadAction.START) },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = MaterialSymbols.Rounded.Error,
            contentDescription = stringResource(AYMR.strings.download_error),
            modifier = Modifier.size(IndicatorSize),
            tint = LocalAppleColors.current.destructive,
        )
    }
}
