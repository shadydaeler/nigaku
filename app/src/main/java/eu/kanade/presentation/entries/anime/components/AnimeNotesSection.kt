package eu.kanade.presentation.entries.anime.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.EditNote
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.Button
import tachiyomi.presentation.core.components.material.ButtonDefaults
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun AnimeNotesSection(
    content: String,
    expanded: Boolean,
    onEditNotes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (content.isBlank()) return

    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    AppleGroupedCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = if (expanded) 12.dp else 8.dp),
        shape = AppleShapes.Medium,
        containerColor = appleColors.secondaryGroupedBackground,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            AnimeNotesDisplay(
                content = content,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            )
            if (expanded) {
                AppleInsetDivider(startIndent = 14.dp)
                Button(
                    onClick = {
                        haptics.lightImpact()
                        onEditNotes()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = appleColors.accent,
                    ),
                    shape = AppleShapes.Small,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    interactionSource = interactionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .applePressable(
                            pressedScale = 0.98f,
                            interactionSource = interactionSource,
                        ),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.EditNote,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(MR.strings.action_edit_notes),
                            style = AppleTypography.subheadline.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun AnimeNotesSectionPreview() {
    AnimeNotesSection(
        onEditNotes = {},
        expanded = true,
        content = "# Hello world\ntest1234 hi there!",
    )
}
