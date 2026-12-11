package eu.kanade.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import eu.kanade.presentation.entries.components.ItemCover
import eu.kanade.presentation.util.rememberResourceBitmapPainter
import eu.kanade.tachiyomi.R
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.roundedfilled.PlayArrow
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.LocalAppleHazeState
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource

/**
 * Compact frosted glass pill identifying the media format (used on Hero metadata).
 */
@Composable
fun MediaFormatBadge(
    mediaType: MediaType,
    modifier: Modifier = Modifier,
    extraText: String? = null,
    smoked: Boolean = true,
) {
    val badgeLabel = extraText ?: mediaType.getLabel()
    val glassModifier = if (smoked) {
        Modifier.appleSmokedGlass(shape = AppleShapes.Capsule)
    } else {
        Modifier.appleGlass(
            tier = AppleGlassTier.Capsule,
            shape = AppleShapes.Capsule,
            hazeState = LocalAppleHazeState.current,
        )
    }
    val contentColor = if (smoked) Color.White else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = modifier
            .then(glassModifier)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = mediaType.icon,
            contentDescription = null,
            modifier = Modifier.size(13.dp),
            tint = mediaType.color,
        )
        Text(
            text = badgeLabel,
            color = contentColor,
            style = AppleTypography.caption1.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
        )
    }
}

/**
 * Clean minimal rating star pill.
 */
@Composable
fun RatingBadge(
    rating: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .appleSmokedGlass(shape = AppleShapes.Capsule)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = Color(0xFFFFC107),
            modifier = Modifier.size(11.dp),
        )
        Text(
            text = rating,
            color = Color.White,
            style = AppleTypography.caption2.tabular(),
            maxLines = 1,
        )
    }
}

/**
 * Editorial 2:3 poster card with 14.dp continuous corners, subtle drop shadow, and minimal rating pill.
 */
@Composable
fun MediaPosterCard(
    item: HomeItemData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = currentAppleHaptics()
    val appleColors = LocalAppleColors.current
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .width(120.dp)
            .applePressable(
                pressedScale = 0.96f,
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
            )
            .padding(bottom = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .shadow(
                    elevation = 6.dp,
                    shape = AppleShapes.Medium,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.16f),
                    spotColor = Color.Black.copy(alpha = 0.22f),
                )
                .clip(AppleShapes.Medium)
                .border(
                    width = 0.5.dp,
                    color = appleColors.separator.copy(alpha = 0.35f),
                    shape = AppleShapes.Medium,
                ),
        ) {
            ItemCover.Book(
                data = item.coverData ?: item.coverUrl,
                contentDescription = item.title,
                shape = AppleShapes.Medium,
                modifier = Modifier.fillMaxSize(),
            )

            if (item.rating.isNotBlank() && item.rating != "0" && item.rating != "0.0") {
                RatingBadge(
                    rating = item.rating,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = item.title,
            style = AppleTypography.subheadline.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        if (item.subtitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.subtitle,
                style = AppleTypography.caption1,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Continue Watching / Reading card: 16:9 wide cards for Anime/Movies/Series, 2:3 cards for Manga,
 * 14.dp continuous corners, frosted bottom overlay with tabular numerals & 3.dp iOS progress bar.
 */
@Composable
fun ContinueWatchingReadingCard(
    title: String,
    subtitle: String,
    coverUrl: String? = null,
    coverData: Any? = null,
    mediaType: MediaType,
    progress: Float,
    remainingInfo: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = currentAppleHaptics()
    val appleColors = LocalAppleColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isManga = mediaType == MediaType.MANGA
    val cardWidth = if (isManga) 128.dp else 232.dp
    val cardRatio = if (isManga) 2f / 3f else 16f / 9f
    val clampedProgress = progress.coerceIn(0f, 1f)
    val progressPercent = (clampedProgress * 100).toInt()
    val progressDetails = buildString {
        val label = remainingInfo.ifBlank { subtitle }
        if (label.isNotBlank()) {
            append(label)
        }
        if (progressPercent > 0) {
            if (isNotEmpty()) append(" • ")
            append("$progressPercent%")
        }
    }

    Box(
        modifier = modifier
            .width(cardWidth)
            .aspectRatio(cardRatio)
            .applePressable(
                pressedScale = 0.97f,
                interactionSource = interactionSource,
            )
            .shadow(
                elevation = 8.dp,
                shape = AppleShapes.Medium,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.18f),
                spotColor = Color.Black.copy(alpha = 0.24f),
            )
            .clip(AppleShapes.Medium)
            .border(
                width = 0.5.dp,
                color = Color.White.copy(alpha = 0.14f),
                shape = AppleShapes.Medium,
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
    ) {
        AsyncImage(
            model = coverData ?: coverUrl,
            contentDescription = title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            placeholder = ColorPainter(Color(0x1F888888)),
            error = rememberResourceBitmapPainter(id = R.drawable.cover_error),
        )

        // Subtle vignette for top-right resume badge contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.18f),
                        0.45f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.65f),
                    ),
                ),
        )

        // Compact smoked glass resume cue
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(28.dp)
                .appleSmokedGlass(shape = AppleShapes.Capsule),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isManga) {
                    Icons.Rounded.Book
                } else {
                    MaterialSymbols.RoundedFilled.PlayArrow
                },
                contentDescription = stringResource(MR.strings.action_resume),
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
        }

        // Frosted bottom overlay with episode/chapter, tabular progress, and 3.dp iOS progress bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .appleSmokedGlass(
                    shape = RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp),
                    alpha = 0.74f,
                    borderEnabled = false,
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Text(
                text = title,
                style = AppleTypography.footnote.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (progressDetails.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = progressDetails,
                    style = AppleTypography.caption1.tabular(),
                    color = Color.White.copy(alpha = 0.86f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(AppleShapes.Capsule)
                    .background(Color.White.copy(alpha = 0.25f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(clampedProgress.coerceAtLeast(0.04f))
                        .fillMaxHeight()
                        .clip(AppleShapes.Capsule)
                        .background(appleColors.accent),
                )
            }
        }
    }
}
