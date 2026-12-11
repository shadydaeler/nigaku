package eu.kanade.presentation.library.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.presentation.entries.components.ItemCover
import mihon.core.navigation.LocalAnimatedVisibilityScope
import mihon.core.navigation.LocalSharedTransitionScope
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Check
import mihon.icons.materialsymbols.roundedfilled.PlayArrow
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.selectedBackground
import tachiyomi.domain.entries.EntryCover as EntryCoverModel

object CommonEntryItemDefaults {
    val GridHorizontalSpacer = 4.dp
    val GridVerticalSpacer = 4.dp

    @Suppress("ConstPropertyName")
    const val BrowseFavoriteCoverAlpha = 0.34f
}

private val ContinueViewingButtonSizeSmall = 28.dp
private val ContinueViewingButtonSizeLarge = 32.dp

private val ContinueViewingButtonIconSizeSmall = 16.dp
private val ContinueViewingButtonIconSizeLarge = 20.dp

private val ContinueViewingButtonGridPadding = 6.dp
private val ContinueViewingButtonListSpacing = 8.dp

private const val GRID_SELECTED_COVER_ALPHA = 0.84f

/**
 * Layout of grid list item with title overlaying the cover.
 * Accepts null [title] for a cover-only view.
 */
@Composable
fun EntryCompactGridItem(
    coverData: EntryCoverModel,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    isSelected: Boolean = false,
    title: String? = null,
    onClickContinueViewing: (() -> Unit)? = null,
    coverAlpha: Float = 1f,
    coverBadgeStart: @Composable (RowScope.() -> Unit)? = null,
    coverBadgeEnd: @Composable (RowScope.() -> Unit)? = null,
    sharedElementKey: String? = null,
) {
    GridItemSelectable(
        isSelected = isSelected,
        onClick = onClick,
        onLongClick = onLongClick,
    ) {
        EntryGridCover(
            isSelected = isSelected,
            coverAlpha = coverAlpha,
            cover = {
                ItemCover.Book(
                    modifier = Modifier
                        .fillMaxWidth()
                        .entrySharedCover(sharedElementKey)
                        .alpha(if (isSelected) GRID_SELECTED_COVER_ALPHA else coverAlpha),
                    data = coverData,
                    shape = AppleShapes.Medium,
                )
            },
            badgesStart = coverBadgeStart,
            badgesEnd = coverBadgeEnd,
            content = {
                if (title != null) {
                    CoverTextOverlay(
                        title = title,
                        onClickContinueViewing = onClickContinueViewing,
                    )
                } else if (onClickContinueViewing != null) {
                    ContinueViewingButton(
                        size = ContinueViewingButtonSizeLarge,
                        iconSize = ContinueViewingButtonIconSizeLarge,
                        onClick = onClickContinueViewing,
                        modifier = Modifier
                            .padding(ContinueViewingButtonGridPadding)
                            .align(Alignment.BottomEnd),
                    )
                }
            },
        )
    }
}

/**
 * Title overlay for [EntryCompactGridItem]
 */
@Composable
private fun BoxScope.CoverTextOverlay(
    title: String,
    onClickContinueViewing: (() -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp))
            .background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    1f to Color(0xBB000000),
                ),
            )
            .fillMaxHeight(0.35f)
            .fillMaxWidth()
            .align(Alignment.BottomCenter),
    )
    Row(
        modifier = Modifier.align(Alignment.BottomStart),
        verticalAlignment = Alignment.Bottom,
    ) {
        GridItemTitle(
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            title = title,
            style = MaterialTheme.typography.titleSmall.copy(
                color = Color.White,
                shadow = Shadow(
                    color = Color.Black,
                    blurRadius = 4f,
                ),
            ),
            minLines = 1,
        )
        if (onClickContinueViewing != null) {
            ContinueViewingButton(
                size = ContinueViewingButtonSizeSmall,
                iconSize = ContinueViewingButtonIconSizeSmall,
                onClick = onClickContinueViewing,
                modifier = Modifier.padding(
                    end = ContinueViewingButtonGridPadding,
                    bottom = ContinueViewingButtonGridPadding,
                ),
            )
        }
    }
}

/**
 * Layout of grid list item with title below the cover.
 */
@Composable
fun EntryComfortableGridItem(
    isSelected: Boolean = false,
    title: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    titleMaxLines: Int = 2,
    coverData: EntryCoverModel,
    coverAlpha: Float = 1f,
    coverBadgeStart: (@Composable RowScope.() -> Unit)? = null,
    coverBadgeEnd: (@Composable RowScope.() -> Unit)? = null,
    onClickContinueViewing: (() -> Unit)? = null,
    sharedElementKey: String? = null,
) {
    GridItemSelectable(
        isSelected = isSelected,
        onClick = onClick,
        onLongClick = onLongClick,
    ) {
        Column {
            EntryGridCover(
                isSelected = isSelected,
                coverAlpha = coverAlpha,
                cover = {
                    ItemCover.Book(
                        modifier = Modifier
                            .fillMaxWidth()
                            .entrySharedCover(sharedElementKey)
                            .alpha(if (isSelected) GRID_SELECTED_COVER_ALPHA else coverAlpha),
                        data = coverData,
                        shape = AppleShapes.Medium,
                    )
                },
                badgesStart = coverBadgeStart,
                badgesEnd = coverBadgeEnd,
                content = {
                    if (onClickContinueViewing != null) {
                        ContinueViewingButton(
                            size = ContinueViewingButtonSizeLarge,
                            iconSize = ContinueViewingButtonIconSizeLarge,
                            onClick = onClickContinueViewing,
                            modifier = Modifier
                                .padding(ContinueViewingButtonGridPadding)
                                .align(Alignment.BottomEnd),
                        )
                    }
                },
            )
            GridItemTitle(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                title = title,
                style = MaterialTheme.typography.titleSmall,
                minLines = 2,
                maxLines = titleMaxLines,
            )
        }
    }
}

/**
 * Common cover layout to add contents to be drawn on top of the cover.
 */
@Composable
private fun EntryGridCover(
    isSelected: Boolean,
    coverAlpha: Float,
    modifier: Modifier = Modifier,
    cover: @Composable BoxScope.() -> Unit = {},
    badgesStart: (@Composable RowScope.() -> Unit)? = null,
    badgesEnd: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable (BoxScope.() -> Unit)? = null,
) {
    val appleColors = LocalAppleColors.current
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val shadowModifier = if (coverAlpha >= 0.99f) {
        Modifier.shadow(
            elevation = 3.dp,
            shape = AppleShapes.Medium,
            clip = false,
            ambientColor = Color.Black.copy(alpha = 0.22f),
            spotColor = Color.Black.copy(alpha = 0.28f),
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(ItemCover.Book.ratio)
            .then(shadowModifier),
    ) {
        cover()
        content?.invoke(this)

        if (badgesStart != null) {
            Row(
                modifier = Modifier
                    .padding(6.dp)
                    .align(Alignment.TopStart),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = badgesStart,
            )
        }

        if (badgesEnd != null) {
            Row(
                modifier = Modifier
                    .padding(6.dp)
                    .align(Alignment.TopEnd),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = badgesEnd,
            )
        }

        if (isSelected) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(AppleShapes.Medium)
                    .background(appleColors.accent.copy(alpha = 0.14f))
                    .border(
                        width = 2.5.dp,
                        color = appleColors.accent,
                        shape = AppleShapes.Medium,
                    ),
            )
        }

        AnimatedVisibility(
            visible = isSelected,
            modifier = Modifier
                .padding(6.dp)
                .align(Alignment.TopEnd),
            enter = if (reduceMotion) {
                fadeIn(tween(AppleMotion.ReducedMotionFadeDurationMs))
            } else {
                scaleIn(appleSpring(response = 0.25f, damping = 0.85f)) + fadeIn()
            },
            exit = if (reduceMotion) {
                fadeOut(tween(AppleMotion.ReducedMotionFadeDurationMs))
            } else {
                scaleOut(appleSpring(response = 0.22f, damping = 1.0f)) + fadeOut()
            },
        ) {
            EntrySelectedCheckmarkRing()
        }
    }
}

@Composable
private fun EntrySelectedCheckmarkRing(modifier: Modifier = Modifier) {
    val appleColors = LocalAppleColors.current
    Box(
        modifier = modifier
            .size(22.dp)
            .shadow(elevation = 2.dp, shape = CircleShape, clip = false)
            .background(color = appleColors.accent, shape = CircleShape)
            .border(width = 1.5.dp, color = Color.White, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = MaterialSymbols.Rounded.Check,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
private fun GridItemTitle(
    title: String,
    style: TextStyle,
    minLines: Int,
    modifier: Modifier = Modifier,
    maxLines: Int = 2,
) {
    Text(
        modifier = modifier,
        text = title,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        minLines = minLines,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        style = style,
    )
}

/**
 * Wrapper for grid items to handle selection state, click and long click.
 */
@Composable
private fun GridItemSelectable(
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val haptics = currentAppleHaptics()
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val interactionSource = remember { MutableInteractionSource() }
    val selectedScale by animateFloatAsState(
        targetValue = if (isSelected && !reduceMotion) 1.03f else 1f,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.28f, damping = 0.85f),
        label = "entryGridSelectedScale",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = selectedScale
                scaleY = selectedScale
            }
            .applePressable(
                pressedScale = 0.97f,
                interactionSource = interactionSource,
            )
            .clip(AppleShapes.Medium)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = {
                    haptics.contextClick()
                    onLongClick()
                },
            )
            .padding(4.dp),
    ) {
        content()
    }
}

/**
 * Layout of list item.
 */
@Composable
fun EntryListItem(
    isSelected: Boolean = false,
    title: String,
    coverData: EntryCoverModel,
    coverAlpha: Float = 1f,
    onLongClick: () -> Unit,
    onClick: () -> Unit,
    badge: @Composable (RowScope.() -> Unit),
    onClickContinueViewing: (() -> Unit)? = null,
    entries: Int = 0,
    containerHeight: Int = 0,
    modifier: Modifier = Modifier,
    sharedElementKey: String? = null,
) {
    val haptics = currentAppleHaptics()
    val appleColors = LocalAppleColors.current
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val interactionSource = remember { MutableInteractionSource() }
    val coverScale by animateFloatAsState(
        targetValue = if (isSelected && !reduceMotion) 1.03f else 1f,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.28f, damping = 0.85f),
        label = "entryListSelectedScale",
    )

    Row(
        modifier = modifier
            .selectedBackground(isSelected)
            .applePressable(
                pressedScale = 0.97f,
                interactionSource = interactionSource,
            )
            .height(
                when (entries) {
                    0 -> 76.dp

                    else -> {
                        val density = LocalDensity.current
                        with(density) { (containerHeight / entries).toDp() } - (3 / entries).dp
                    }
                },
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = {
                    haptics.contextClick()
                    onLongClick()
                },
            )
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .graphicsLayer {
                    scaleX = coverScale
                    scaleY = coverScale
                }
                .shadow(
                    elevation = 2.dp,
                    shape = AppleShapes.Small,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.18f),
                    spotColor = Color.Black.copy(alpha = 0.22f),
                ),
        ) {
            ItemCover.Book(
                modifier = Modifier
                    .fillMaxHeight()
                    .entrySharedCover(sharedElementKey)
                    .alpha(coverAlpha),
                data = coverData,
                shape = AppleShapes.Small,
            )
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(AppleShapes.Small)
                        .border(width = 2.dp, color = appleColors.accent, shape = AppleShapes.Small),
                )
            }
        }
        Text(
            text = title,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .weight(1f),
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = badge,
        )
        if (onClickContinueViewing != null) {
            ContinueViewingButton(
                size = ContinueViewingButtonSizeSmall,
                iconSize = ContinueViewingButtonIconSizeSmall,
                onClick = onClickContinueViewing,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        AnimatedVisibility(
            visible = isSelected,
            modifier = Modifier.padding(start = 8.dp),
            enter = if (reduceMotion) {
                fadeIn(tween(AppleMotion.ReducedMotionFadeDurationMs))
            } else {
                scaleIn(appleSpring(response = 0.25f, damping = 0.85f)) + fadeIn()
            },
            exit = if (reduceMotion) {
                fadeOut(tween(AppleMotion.ReducedMotionFadeDurationMs))
            } else {
                scaleOut(appleSpring(response = 0.22f, damping = 1.0f)) + fadeOut()
            },
        ) {
            EntrySelectedCheckmarkRing()
        }
    }
}

@Composable
private fun ContinueViewingButton(
    size: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = 4.dp, shape = CircleShape, clip = false)
            .applePressable(
                pressedScale = 0.92f,
                interactionSource = interactionSource,
            )
            .appleGlass(
                tier = AppleGlassTier.Capsule,
                shape = CircleShape,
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
            imageVector = MaterialSymbols.RoundedFilled.PlayArrow,
            contentDescription = stringResource(MR.strings.action_resume),
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(iconSize),
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun Modifier.entrySharedCover(sharedElementKey: String?): Modifier {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current
    if (reduceMotion || sharedElementKey == null || sharedTransitionScope == null || animatedVisibilityScope == null) {
        return this
    }
    return with(sharedTransitionScope) {
        this@entrySharedCover.sharedElement(
            rememberSharedContentState(key = sharedElementKey),
            animatedVisibilityScope,
            boundsTransform = { _, _ -> appleSpring(response = 0.38f, damping = 0.85f) },
        )
    }
}
