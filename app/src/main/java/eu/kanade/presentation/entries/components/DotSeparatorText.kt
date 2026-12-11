package eu.kanade.presentation.entries.components

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

@Composable
fun DotSeparatorText(
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current.copy(alpha = 0.65f),
    style: TextStyle = LocalTextStyle.current,
) {
    Text(
        text = " • ",
        modifier = modifier,
        color = color,
        style = style,
    )
}
