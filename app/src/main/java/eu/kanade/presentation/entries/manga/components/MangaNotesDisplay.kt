package eu.kanade.presentation.entries.manga.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.material3.RichText
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleSpring

private val FADE_TIME = tween<Float>(300)

@Composable
fun MangaNotesDisplay(
    content: String,
    modifier: Modifier,
) {
    val alpha = remember { Animatable(1f) }
    var contentUpdatedOnce by remember { mutableStateOf(false) }
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion

    val richTextState = rememberRichTextState()
    val accentColor = LocalAppleColors.current.accent
    LaunchedEffect(content) {
        richTextState.setMarkdown(content)

        if (!contentUpdatedOnce) {
            contentUpdatedOnce = true
            return@LaunchedEffect
        }

        alpha.snapTo(targetValue = 0f)
        alpha.animateTo(targetValue = 1f, animationSpec = FADE_TIME)
    }
    LaunchedEffect(Unit) {
        richTextState.config.unorderedListIndent = 4
        richTextState.config.orderedListIndent = 20
    }
    LaunchedEffect(accentColor) {
        richTextState.config.linkColor = accentColor
    }

    SelectionContainer {
        RichText(
            modifier = modifier
                .then(
                    if (contentUpdatedOnce) {
                        Modifier.animateContentSize(
                            animationSpec = if (reduceMotion) snap() else appleSpring(0.35f, 1.0f),
                        )
                    } else {
                        Modifier
                    },
                )
                .alpha(alpha.value),
            style = AppleTypography.callout.copy(color = MaterialTheme.colorScheme.onSurface),
            state = richTextState,
        )
    }
}
