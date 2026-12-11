package tachiyomi.presentation.core.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors

@Composable
fun Pill(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    style: TextStyle = LocalTextStyle.current,
) {
    val appleColors = LocalAppleColors.current
    val increaseContrast = LocalAppleAccessibility.current.increaseContrast
    val border = if (increaseContrast) {
        BorderStroke(1.dp, appleColors.separator)
    } else {
        null
    }

    Surface(
        modifier = modifier
            .padding(start = 4.dp),
        shape = AppleShapes.Capsule,
        color = color,
        contentColor = contentColor,
        border = border,
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 7.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                maxLines = 1,
                style = style.tabular(),
            )
        }
    }
}

@Composable
fun Pill(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    fontSize: TextUnit = LocalTextStyle.current.fontSize,
) {
    val resolvedStyle = if (fontSize.isSpecified) {
        AppleTypography.caption1.tabular().copy(fontSize = fontSize)
    } else {
        AppleTypography.caption1.tabular()
    }
    Pill(
        text = text,
        modifier = modifier,
        color = color,
        contentColor = contentColor,
        style = resolvedStyle,
    )
}
