package eu.kanade.presentation.home

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import eu.kanade.presentation.util.rememberResourceBitmapPainter
import eu.kanade.tachiyomi.R
import kotlinx.coroutines.delay
import mihon.core.navigation.LocalAnimatedVisibilityScope
import mihon.core.navigation.LocalSharedTransitionScope
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.fill.Play
import mihon.icons.phosphor.fill.Star
import mihon.icons.phosphor.regular.Book
import mihon.icons.phosphor.regular.Check
import mihon.icons.phosphor.regular.Plus
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGlassIconButton
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.LocalAppleHazeState
import tachiyomi.presentation.core.apple.appleCoverBoundsTransform
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.i18n.stringResource

/**
 * Edge-to-edge cinematic Hero Carousel with momentum-friendly paging, reduced-motion support,
 * progressive scrim into groupedBackground, and safe shared-element cover transition.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun HeroMediaCarousel(
    heroList: List<HomeItemData>,
    onItemClick: (HomeItemData) -> Unit,
    modifier: Modifier = Modifier,
    autoScrollHero: Boolean = true,
    onLibraryClick: (HomeItemData) -> Unit = onItemClick,
    topClearance: Dp = 0.dp,
) {
    if (heroList.isEmpty()) return

    val displayList = remember(heroList) { heroList.take(7) }
    val pagerState = rememberPagerState(pageCount = { displayList.size })
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val appleColors = LocalAppleColors.current
    val hazeState = LocalAppleHazeState.current
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current

    LaunchedEffect(displayList.size) {
        if (displayList.isNotEmpty() && pagerState.currentPage >= displayList.size) {
            pagerState.scrollToPage(0)
        }
    }

    // Auto-advance every 4.5s when enabled and reduced motion is off
    LaunchedEffect(pagerState, displayList, autoScrollHero, reduceMotion) {
        if (autoScrollHero && !reduceMotion && displayList.size > 1) {
            while (true) {
                delay(4500L)
                if (!pagerState.isScrollInProgress) {
                    val nextPage = (pagerState.currentPage + 1) % displayList.size
                    pagerState.animateScrollToPage(
                        page = nextPage,
                        animationSpec = appleSpring(response = 0.42f, damping = 1.0f),
                    )
                }
            }
        }
    }

    val heroHeight = (topClearance + 320.dp).coerceAtLeast(450.dp)

    Box(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            flingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                pagerSnapDistance = PagerSnapDistance.atMost(1),
                snapAnimationSpec = if (reduceMotion) {
                    snap()
                } else {
                    appleSpring(response = 0.35f, damping = 0.88f)
                },
                snapPositionalThreshold = 0.35f,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            val item = displayList[page]
            val sharedCoverModifier = if (
                item.inLibrary &&
                page == pagerState.currentPage &&
                !reduceMotion &&
                sharedTransitionScope != null &&
                animatedVisibilityScope != null
            ) {
                with(sharedTransitionScope) {
                    Modifier.sharedElement(
                        rememberSharedContentState(
                            key = if (item.isAnime) "anime_cover_${item.id}" else "manga_cover_${item.id}",
                        ),
                        animatedVisibilityScope = animatedVisibilityScope,
                        boundsTransform = appleCoverBoundsTransform,
                    )
                }
            } else {
                Modifier
            }

            HeroMediaBanner(
                title = item.title,
                genres = item.genres.ifBlank { item.subtitle },
                synopsis = item.synopsis,
                rating = item.rating,
                coverUrl = item.coverUrl,
                coverData = item.coverData,
                mediaType = item.mediaType,
                inLibrary = item.inLibrary,
                heroHeight = heroHeight,
                hasMultiplePages = displayList.size > 1,
                coverSharedModifier = sharedCoverModifier,
                onPrimaryAction = { onItemClick(item) },
                onLibraryAction = { onLibraryClick(item) },
            )
        }

        // Crisp capsule pagination indicators with spring-elongated active pill
        if (displayList.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
                    .appleGlass(
                        tier = AppleGlassTier.Capsule,
                        shape = AppleShapes.Capsule,
                        hazeState = hazeState,
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(displayList.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    val indicatorWidth by animateDpAsState(
                        targetValue = if (isSelected) 20.dp else 6.dp,
                        animationSpec = if (reduceMotion) {
                            snap()
                        } else {
                            appleSpring(response = 0.28f, damping = 0.85f)
                        },
                        label = "heroIndicatorWidth",
                    )
                    Box(
                        modifier = Modifier
                            .size(width = indicatorWidth, height = 6.dp)
                            .clip(AppleShapes.Capsule)
                            .background(
                                if (isSelected) {
                                    appleColors.accent
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                                },
                            ),
                    )
                }
            }
        }
    }
}

/**
 * Full-bleed edge-to-edge hero banner extending under the transparent status bar.
 */
@Composable
fun HeroMediaBanner(
    title: String,
    genres: String,
    synopsis: String,
    rating: String,
    coverUrl: String? = null,
    coverData: Any? = null,
    mediaType: MediaType,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier,
    inLibrary: Boolean = false,
    heroHeight: Dp = 450.dp,
    hasMultiplePages: Boolean = false,
    coverSharedModifier: Modifier = Modifier,
    onLibraryAction: () -> Unit = onPrimaryAction,
) {
    val appleColors = LocalAppleColors.current
    val groupedBackground = appleColors.groupedBackground
    val hazeState = LocalAppleHazeState.current
    val bannerInteractionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heroHeight)
            .clickable(
                interactionSource = bannerInteractionSource,
                indication = null,
                role = Role.Button,
                onClick = onLibraryAction,
            ),
    ) {
        AsyncImage(
            model = coverData ?: coverUrl,
            contentDescription = title,
            modifier = Modifier
                .fillMaxSize()
                .then(coverSharedModifier),
            contentScale = ContentScale.Crop,
            placeholder = ColorPainter(Color(0x1F888888)),
            error = rememberResourceBitmapPainter(id = R.drawable.cover_error),
        )

        // Top soft gradient so floating header text & glass orbs remain legible over bright artwork
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            groupedBackground.copy(alpha = 0.72f),
                            groupedBackground.copy(alpha = 0.30f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        // Progressive bottom scrim blending seamlessly into groupedBackground
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.36f to Color.Transparent,
                        0.55f to groupedBackground.copy(alpha = 0.44f),
                        0.74f to groupedBackground.copy(alpha = 0.88f),
                        0.90f to groupedBackground.copy(alpha = 0.98f),
                        1.0f to groupedBackground,
                    ),
                ),
        )

        // Hero metadata & primary actions
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = if (hasMultiplePages) 42.dp else 20.dp,
                ),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MediaFormatBadge(
                    mediaType = mediaType,
                    smoked = true,
                )

                // Compact frosted Featured pill
                Text(
                    text = stringResource(MR.strings.label_featured),
                    color = Color.White,
                    style = AppleTypography.caption2.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier
                        .appleSmokedGlass(shape = AppleShapes.Capsule)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    maxLines = 1,
                )

                if (rating.isNotBlank() && rating != "0" && rating != "0.0") {
                    Row(
                        modifier = Modifier
                            .appleSmokedGlass(shape = AppleShapes.Capsule)
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Phosphor.Fill.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = rating,
                            color = Color.White,
                            style = AppleTypography.caption1.tabular(),
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                style = AppleTypography.title1,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            if (genres.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = genres,
                    style = AppleTypography.footnote.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (synopsis.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = synopsis,
                    style = AppleTypography.footnote,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ApplePillButton(
                    onClick = onPrimaryAction,
                    containerColor = appleColors.accent.copy(alpha = 0.94f),
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = if (mediaType == MediaType.MANGA) {
                            Phosphor.Regular.Book
                        } else {
                            Phosphor.Fill.Play
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (mediaType == MediaType.MANGA) {
                            stringResource(MR.strings.action_read_now)
                        } else {
                            stringResource(MR.strings.action_watch_now)
                        },
                        style = AppleTypography.headline,
                    )
                }

                AppleGlassIconButton(
                    onClick = onLibraryAction,
                    size = 44.dp,
                    hazeState = hazeState,
                    smoked = false,
                ) {
                    Icon(
                        imageVector = if (inLibrary) {
                            Phosphor.Regular.Check
                        } else {
                            Phosphor.Regular.Plus
                        },
                        contentDescription = if (inLibrary) {
                            stringResource(MR.strings.in_library)
                        } else {
                            stringResource(MR.strings.add_to_library)
                        },
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
