package eu.kanade.presentation.browse

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Search
import mihon.presentation.core.util.isTabletUi
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics

@Composable
internal fun rememberBrowseTabBottomPadding(): Dp {
    return if (isTabletUi()) 24.dp else 96.dp
}

internal fun browseGroupedCardShape(
    isFirst: Boolean,
    isLast: Boolean,
): Shape = when {
    isFirst && isLast -> AppleShapes.Medium
    isFirst -> RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
    isLast -> RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp)
    else -> RectangleShape
}

@Composable
internal fun BrowseGroupedRowContainer(
    isFirst: Boolean,
    isLast: Boolean,
    modifier: Modifier = Modifier,
    dividerStartIndent: Dp = 64.dp,
    horizontalPadding: Dp = 16.dp,
    containerColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val increaseContrast = LocalAppleAccessibility.current.increaseContrast
    val shape = browseGroupedCardShape(isFirst = isFirst, isLast = isLast)
    val resolvedContainer = containerColor ?: appleColors.secondaryGroupedBackground

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .clip(shape)
            .background(color = resolvedContainer, shape = shape)
            .then(
                if (increaseContrast) {
                    Modifier.border(
                        width = 1.dp,
                        color = appleColors.separator.copy(alpha = 0.85f),
                        shape = shape,
                    )
                } else {
                    Modifier
                },
            ),
    ) {
        content()
        if (!isLast) {
            AppleInsetDivider(startIndent = dividerStartIndent)
        }
    }
}

@Composable
internal fun BrowseSpotlightSearchPill(
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val increaseContrast = LocalAppleAccessibility.current.increaseContrast
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val borderWidth = if (increaseContrast) 1.dp else 0.5.dp
    val borderColor = appleColors.separator.copy(alpha = if (increaseContrast) 0.85f else 0.35f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .defaultMinSize(minHeight = 42.dp)
            .applePressable(pressedScale = 0.98f, interactionSource = interactionSource)
            .clip(AppleShapes.Capsule)
            .background(color = appleColors.secondaryGroupedBackground, shape = AppleShapes.Capsule)
            .border(width = borderWidth, color = borderColor, shape = AppleShapes.Capsule)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptics.lightImpact()
                    onClick()
                },
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = MaterialSymbols.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = placeholder,
            style = AppleTypography.callout,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun BrowseFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
) {
    val appleColors = LocalAppleColors.current
    val increaseContrast = LocalAppleAccessibility.current.increaseContrast
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    val inactiveBackground = if (appleColors.isDark) {
        appleColors.tertiaryGroupedBackground
    } else {
        Color(0xFF767680).copy(alpha = 0.12f)
    }

    val backgroundColor by animateColorAsState(
        targetValue = if (selected) appleColors.accent else inactiveBackground,
        animationSpec = tween(durationMillis = 150),
        label = "browseFilterPillBackground",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(durationMillis = 150),
        label = "browseFilterPillContent",
    )

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 34.dp)
            .applePressable(pressedScale = 0.95f, interactionSource = interactionSource)
            .clip(AppleShapes.Capsule)
            .background(color = backgroundColor, shape = AppleShapes.Capsule)
            .then(
                if (increaseContrast && !selected) {
                    Modifier.border(1.dp, appleColors.separator, AppleShapes.Capsule)
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = {
                    haptics.segmentTick()
                    onClick()
                },
            )
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = label,
            color = contentColor,
            style = AppleTypography.subheadline.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun BrowseTintedCapsuleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    contentColor: Color? = null,
) {
    val appleColors = LocalAppleColors.current
    val increaseContrast = LocalAppleAccessibility.current.increaseContrast
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val resolvedContent = contentColor ?: appleColors.accent
    val resolvedContainer = containerColor ?: resolvedContent.copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 32.dp)
            .applePressable(pressedScale = 0.95f, interactionSource = interactionSource)
            .clip(AppleShapes.Capsule)
            .background(color = resolvedContainer, shape = AppleShapes.Capsule)
            .then(
                if (increaseContrast) {
                    Modifier.border(1.dp, appleColors.separator, AppleShapes.Capsule)
                } else {
                    Modifier
                },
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
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = resolvedContent,
            style = AppleTypography.footnote.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
