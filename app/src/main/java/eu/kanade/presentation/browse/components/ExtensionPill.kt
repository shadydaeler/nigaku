package eu.kanade.presentation.browse.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility

@Composable
internal fun ExtensionPill(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val increaseContrast = LocalAppleAccessibility.current.increaseContrast

    Text(
        text = text,
        modifier = modifier
            .clip(AppleShapes.Capsule)
            .background(color = color.copy(alpha = PILL_BACKGROUND_ALPHA), shape = AppleShapes.Capsule)
            .then(
                if (increaseContrast) {
                    Modifier.border(1.dp, color.copy(alpha = 0.55f), AppleShapes.Capsule)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 8.dp, vertical = 2.dp),
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = AppleTypography.caption2.copy(fontWeight = FontWeight.SemiBold),
    )
}

private const val PILL_BACKGROUND_ALPHA = 0.14f
