package eu.kanade.presentation.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.KeyboardArrowRight
import mihon.icons.materialsymbols.rounded.Search
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleEdge
import tachiyomi.presentation.core.apple.AppleGlassIconButton
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleHazeState
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.LocalAppleHazeState
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleScrollEdgeFeather
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource

/**
 * Floating transparent/glass top area with "Home" title, Search / Updates Bell / Settings orbs,
 * and horizontal floating glass capsule filter chips.
 */
@Composable
fun HomeFloatingTopHeader(
    selectedMediaType: MediaType,
    onMediaTypeSelected: (MediaType) -> Unit,
    onSearchClick: () -> Unit,
    onUpdatesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    isScrolled: Boolean,
    hasHero: Boolean,
    hazeState: AppleHazeState? = LocalAppleHazeState.current,
    modifier: Modifier = Modifier,
) {
    val showGlassBackdrop = isScrolled || !hasHero
    val backdropModifier = if (showGlassBackdrop) {
        Modifier.appleGlass(
            tier = AppleGlassTier.Bar,
            shape = RectangleShape,
            hazeState = hazeState,
            progressiveEdge = AppleEdge.Top,
            borderEnabled = false,
        )
    } else {
        Modifier.appleScrollEdgeFeather(
            edge = AppleEdge.Top,
            hazeState = hazeState,
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(backdropModifier)
            .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(MR.strings.label_home),
                style = if (isScrolled) AppleTypography.title2 else AppleTypography.largeTitle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AppleGlassIconButton(
                    onClick = onSearchClick,
                    size = 40.dp,
                    smoked = true,
                ) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.Search,
                        contentDescription = stringResource(MR.strings.action_search),
                        modifier = Modifier.size(20.dp),
                    )
                }

                AppleGlassIconButton(
                    onClick = onUpdatesClick,
                    size = 40.dp,
                    smoked = true,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = stringResource(MR.strings.label_notifications),
                        modifier = Modifier.size(20.dp),
                    )
                }

                AppleGlassIconButton(
                    onClick = onSettingsClick,
                    size = 40.dp,
                    smoked = true,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = stringResource(MR.strings.customize_home_feed),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        MediaFormatFilterChips(
            selectedMediaType = selectedMediaType,
            onMediaTypeSelected = onMediaTypeSelected,
        )

        if (showGlassBackdrop) {
            AppleInsetDivider(startIndent = 0.dp)
        }
    }
}

/**
 * Editorial shelf header with AppleTypography.title2 and subtle chevron.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    val rowModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .applePressable(pressedScale = 0.98f, interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptics.lightImpact()
                    onClick()
                },
            )
            .padding(horizontal = 16.dp, vertical = 6.dp)
    } else {
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    }

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            style = AppleTypography.title2,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        Icon(
            imageVector = MaterialSymbols.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(22.dp),
        )
    }
}

/**
 * Horizontal floating glass capsule filter chips (All, Movies, Series, Anime, Manga).
 */
@Composable
fun MediaFormatFilterChips(
    selectedMediaType: MediaType,
    onMediaTypeSelected: (MediaType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val reduceMotion = accessibility.reduceMotion
    val haptics = currentAppleHaptics()

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(MediaType.entries) { mediaType ->
            val isSelected = selectedMediaType == mediaType
            val label = mediaType.getLabel()
            val interactionSource = remember { MutableInteractionSource() }

            val contentColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                animationSpec = if (reduceMotion) {
                    tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs)
                } else {
                    appleSpring(response = 0.25f, damping = 1.0f)
                },
                label = "mediaChipTextColor",
            )

            val chipSurfaceModifier = if (isSelected) {
                Modifier
                    .clip(AppleShapes.Capsule)
                    .background(color = appleColors.accent, shape = AppleShapes.Capsule)
                    .then(
                        if (accessibility.increaseContrast) {
                            Modifier.border(1.dp, appleColors.separator, AppleShapes.Capsule)
                        } else {
                            Modifier
                        },
                    )
            } else {
                // Translucent fill only: the header behind this row already blurs the feed.
                Modifier
                    .clip(AppleShapes.Capsule)
                    .background(
                        color = appleColors.tertiaryGroupedBackground.copy(
                            alpha = if (accessibility.reduceTransparency) 0.94f else 0.78f,
                        ),
                        shape = AppleShapes.Capsule,
                    )
                    .border(
                        width = if (accessibility.increaseContrast) 1.dp else 0.5.dp,
                        color = if (accessibility.increaseContrast) {
                            appleColors.separator.copy(alpha = 0.85f)
                        } else {
                            appleColors.glassBorderTop
                        },
                        shape = AppleShapes.Capsule,
                    )
            }

            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 36.dp)
                    .applePressable(
                        pressedScale = 0.95f,
                        interactionSource = interactionSource,
                    )
                    .then(chipSurfaceModifier)
                    .selectable(
                        selected = isSelected,
                        onClick = {
                            if (!isSelected) {
                                haptics.segmentTick()
                                onMediaTypeSelected(mediaType)
                            }
                        },
                        role = Role.Tab,
                        interactionSource = interactionSource,
                        indication = null,
                    )
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = mediaType.icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = if (isSelected) contentColor else mediaType.color,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    color = contentColor,
                    style = AppleTypography.subheadline.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Reusable editorial shelf for the Home feed with media-type filtering and item limit.
 */
@Composable
fun HomeFeedSection(
    title: String,
    items: List<HomeItemData>,
    selectedMediaType: MediaType,
    itemsPerSection: Int = 12,
    shouldFilterByType: Boolean = true,
    onItemClick: (HomeItemData) -> Unit,
    modifier: Modifier = Modifier,
    onHeaderClick: (() -> Unit)? = null,
) {
    if (items.isEmpty()) return

    val filteredItems = remember(items, selectedMediaType, itemsPerSection, shouldFilterByType) {
        if (!shouldFilterByType || selectedMediaType == MediaType.ALL) {
            items
        } else {
            items.filter { it.mediaType == selectedMediaType }
        }.take(itemsPerSection)
    }

    if (filteredItems.isNotEmpty()) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SectionHeader(
                title = title,
                onClick = onHeaderClick,
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                itemsIndexed(
                    items = filteredItems,
                    key = { index, item -> "${index}_${item.mediaType.name}_${item.id}" },
                ) { _, item ->
                    MediaPosterCard(
                        item = item,
                        onClick = { onItemClick(item) },
                    )
                }
            }
        }
    }
}
