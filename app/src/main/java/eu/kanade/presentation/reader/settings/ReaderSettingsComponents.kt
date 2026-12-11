package eu.kanade.presentation.reader.settings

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
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.toggle
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleSwitch
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.BaseSliderItem
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

@Composable
internal fun ReaderSettingsSection(
    titleRes: StringResource? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (titleRes != null) {
            Text(
                text = stringResource(titleRes),
                style = AppleTypography.footnote.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }
        AppleGroupedCard(
            modifier = Modifier.fillMaxWidth(),
            content = content,
        )
    }
}

@Composable
internal fun ReaderSwitchItem(
    label: String,
    pref: Preference<Boolean>,
) {
    val checked by pref.collectAsState()
    ReaderSwitchItem(
        label = label,
        checked = checked,
        onToggle = { pref.toggle() },
    )
}

@Composable
internal fun ReaderSwitchItem(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .toggleable(
                value = checked,
                onValueChange = {
                    if (it) haptics.toggleOn() else haptics.toggleOff()
                    onToggle()
                },
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = AppleTypography.subheadline,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        )
        AppleSwitch(
            checked = checked,
            onCheckedChange = null,
        )
    }
}

@Composable
internal fun ReaderChipGroup(
    labelRes: StringResource,
    content: @Composable FlowRowScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(labelRes),
            style = AppleTypography.footnote.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

@Composable
internal fun ReaderFilterChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val reduceMotion = accessibility.reduceMotion
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            appleColors.accent
        } else {
            appleColors.tertiaryGroupedBackground
        },
        animationSpec = if (reduceMotion) {
            tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs)
        } else {
            appleSpring(response = 0.25f, damping = 1.0f)
        },
        label = "readerChipContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(durationMillis = 150),
        label = "readerChipContent",
    )

    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 36.dp)
            .applePressable(
                pressedScale = 0.95f,
                interactionSource = interactionSource,
            )
            .clip(AppleShapes.Capsule)
            .background(color = containerColor, shape = AppleShapes.Capsule)
            .then(
                if (accessibility.increaseContrast && !selected) {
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
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = contentColor,
            style = AppleTypography.footnote.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun ReaderSliderItem(
    value: Int,
    valueRange: IntProgression,
    label: String,
    onChange: (Int) -> Unit,
    steps: Int = with(valueRange) { (last - first) - 1 },
    valueText: String = value.toString(),
) {
    val appleColors = LocalAppleColors.current
    BaseSliderItem(
        value = value,
        valueRange = valueRange,
        steps = steps,
        label = label,
        valueText = valueText,
        onChange = onChange,
        labelStyle = AppleTypography.subheadline,
        pillColor = appleColors.tertiaryGroupedBackground,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    )
}
