package eu.kanade.presentation.more.settings.screen.player.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.more.settings.screen.player.editor.EditorListType
import kotlinx.collections.immutable.ImmutableList
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.ExpandLess
import mihon.icons.materialsymbols.rounded.ExpandMore
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun EditorTypeDropDown(
    type: EditorListType,
    values: ImmutableList<EditorListType>,
    onSelect: (EditorListType) -> Unit,
) {
    val isDropDownExpanded = remember { mutableStateOf(false) }
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Box {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .applePressable(
                    pressedScale = 0.96f,
                    interactionSource = interactionSource,
                )
                .clip(AppleShapes.Capsule)
                .background(appleColors.tertiaryGroupedBackground, AppleShapes.Capsule)
                .clickable(
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        haptics.lightImpact()
                        isDropDownExpanded.value = !isDropDownExpanded.value
                    },
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                text = stringResource(type.stringRes),
                style = AppleTypography.headline,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Icon(
                imageVector = if (isDropDownExpanded.value) {
                    MaterialSymbols.Rounded.ExpandLess
                } else {
                    MaterialSymbols.Rounded.ExpandMore
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }

        DropdownMenu(
            expanded = isDropDownExpanded.value,
            onDismissRequest = {
                isDropDownExpanded.value = false
            },
        ) {
            values.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(item.stringRes),
                            style = AppleTypography.body,
                        )
                    },
                    onClick = {
                        haptics.segmentTick()
                        isDropDownExpanded.value = false
                        onSelect(item)
                    },
                )
            }
        }
    }
}
