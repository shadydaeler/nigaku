package eu.kanade.presentation.entries.anime.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import eu.kanade.tachiyomi.animesource.model.Credit
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Person
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CastRow(
    cast: List<Credit>,
    modifier: Modifier = Modifier,
    onClick: (Credit) -> Unit = {},
) {
    if (cast.isEmpty()) return

    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val borderWidth = if (LocalAppleAccessibility.current.increaseContrast) 1.dp else 0.5.dp

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier,
    ) {
        items(cast.size, key = { it }) { idx ->
            val credit = cast[idx]
            val interactionSource = remember { MutableInteractionSource() }

            AppleGroupedCard(
                shape = AppleShapes.Medium,
                containerColor = appleColors.secondaryGroupedBackground,
                modifier = Modifier
                    .width(104.dp)
                    .animateItem()
                    .applePressable(
                        pressedScale = 0.95f,
                        interactionSource = interactionSource,
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = {
                            haptics.lightImpact()
                            onClick(credit)
                        },
                    ),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                ) {
                    val avatarModifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(appleColors.tertiaryGroupedBackground, CircleShape)
                        .border(
                            width = borderWidth,
                            color = appleColors.separator,
                            shape = CircleShape,
                        )

                    val ctx = LocalContext.current
                    if (!credit.image_url.isNullOrBlank()) {
                        val request = ImageRequest.Builder(ctx)
                            .data(credit.image_url)
                            .crossfade(true)
                            .build()

                        SubcomposeAsyncImage(
                            model = request,
                            contentDescription = credit.name,
                            contentScale = ContentScale.Crop,
                            modifier = avatarModifier,
                            loading = {
                                ShimmerPlaceholder(modifier = Modifier.fillMaxSize())
                            },
                            error = {
                                CastPlaceholderAvatar()
                            },
                        )
                    } else {
                        Box(
                            modifier = avatarModifier,
                            contentAlignment = Alignment.Center,
                        ) {
                            CastPlaceholderAvatar()
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = credit.name,
                        style = AppleTypography.caption1.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        minLines = 2,
                    )

                    val subtitle = credit.role?.takeIf { it.isNotBlank() }
                        ?: credit.character?.takeIf { it.isNotBlank() }
                    if (subtitle != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = AppleTypography.caption2,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CastPlaceholderAvatar() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = MaterialSymbols.Rounded.Person,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(32.dp),
        )
    }
}

@Composable
private fun ShimmerPlaceholder(modifier: Modifier = Modifier) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    if (reduceMotion) {
        Box(
            modifier = modifier.background(LocalAppleColors.current.tertiaryGroupedBackground),
        )
        return
    }
    val transition = rememberInfiniteTransition(label = "castShimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "castShimmerTranslate",
    )

    val base = LocalAppleColors.current.tertiaryGroupedBackground
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            base.copy(alpha = 0.7f),
            base.copy(alpha = 0.3f),
            base.copy(alpha = 0.7f),
        ),
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim),
        tileMode = TileMode.Mirror,
    )

    Box(
        modifier = modifier.background(shimmerBrush),
    )
}
