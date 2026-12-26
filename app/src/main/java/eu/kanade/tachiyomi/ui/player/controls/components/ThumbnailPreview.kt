package eu.kanade.tachiyomi.ui.player.controls.components

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.vivvvek.seeker.Segment
import `is`.xyz.mpv.Utils
import kotlinx.collections.immutable.ImmutableList
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.apple.appleSpring

// From https://github.com/MakD/AFinity/blob/master/app/src/main/java/com/makd/afinity/ui/player/components/TrickplayPreview.kt
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun ThumbnailPreview(
    visible: Boolean,
    image: ImageBitmap?,
    positionS: Long,
    durationS: Long,
    chapters: ImmutableList<Segment>,
    modifier: Modifier = Modifier,
) {
    val layoutDirection = LocalLayoutDirection.current
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val (previewWidth, previewHeight) =
        remember(image) {
            if (image != null) {
                val width = image.width.toFloat()
                val height = image.height.toFloat()
                val aspectRatio = width / height

                if (aspectRatio < 16f / 9f) {
                    124.dp * aspectRatio to 124.dp
                } else {
                    220.dp to 124.dp
                }
            } else {
                220.dp to 124.dp
            }
        }

    val seekingChapter = chapters.lastOrNull { it.start <= positionS }

    val safeDrawingPadding = WindowInsets.safeDrawing.asPaddingValues()
    val startInset = safeDrawingPadding.calculateStartPadding(layoutDirection)
    val endInset = safeDrawingPadding.calculateEndPadding(layoutDirection)

    AnimatedVisibility(
        visible = visible && image != null,
        enter = if (reduceMotion) {
            fadeIn(tween(AppleMotion.ReducedMotionFadeDurationMs))
        } else {
            scaleIn(
                initialScale = 0.92f,
                animationSpec = appleSpring(response = 0.28f, damping = 0.90f),
            ) + fadeIn(appleSpring(response = 0.25f, damping = 1.0f))
        },
        exit = if (reduceMotion) {
            fadeOut(tween(AppleMotion.ReducedMotionFadeDurationMs))
        } else {
            scaleOut(
                targetScale = 0.94f,
                animationSpec = appleSpring(response = 0.24f, damping = 1.0f),
            ) + fadeOut(appleSpring(response = 0.24f, damping = 1.0f))
        },
        modifier = modifier,
    ) {
        if (image != null) {
            BoxWithConstraints {
                val screenWidth = maxWidth
                val timerWidth = 80.dp
                val seekbarWidth = (screenWidth - timerWidth - timerWidth).coerceAtLeast(1.dp)

                val progress = if (durationS > 0f) {
                    (positionS.toFloat() / durationS.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }

                val targetX = startInset + timerWidth + (seekbarWidth * progress)

                val minX = startInset + 8.dp
                val maxX = (screenWidth - previewWidth - endInset - 8.dp).coerceAtLeast(minX)

                val constrainedX = (targetX - previewWidth / 2).coerceIn(minX, maxX)

                Box(
                    modifier = Modifier
                        .offset { IntOffset(constrainedX.roundToPx(), 0) }
                        .size(previewWidth, previewHeight)
                        .appleSmokedGlass(shape = AppleShapes.Medium, alpha = 0.80f)
                        .padding(3.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(11.dp)),
                    ) {
                        Image(
                            bitmap = image,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .appleSmokedGlass(shape = AppleShapes.Capsule, alpha = 0.78f)
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = Utils.prettyTime(positionS.toInt()),
                                    color = Color.White,
                                    style = AppleTypography.caption1.tabular().copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                )
                            }

                            AnimatedContent(
                                targetState = seekingChapter,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(180)) togetherWith
                                        fadeOut(animationSpec = tween(180)) using
                                        SizeTransform(clip = false)
                                },
                                contentAlignment = Alignment.CenterStart,
                                label = "ChapterNameAnimation",
                            ) { chapterName ->
                                if (chapterName?.name?.isNotEmpty() == true) {
                                    Box(
                                        modifier = Modifier
                                            .appleSmokedGlass(shape = AppleShapes.Capsule, alpha = 0.78f)
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                    ) {
                                        Text(
                                            text = chapterName.name,
                                            color = Color.White.copy(alpha = 0.92f),
                                            style = AppleTypography.caption2,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
