package mihon.core.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.contains
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.OverlayScene
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.appleSpring

data class OverlaySheetScene<T : Any>(
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>,
    private val entry: NavEntry<T>,
) : OverlayScene<T> {

    override val entries = listOf(entry)
    override val overlaidEntries = previousEntries
    override val content: @Composable () -> Unit = {
        val reduceMotion = LocalAppleAccessibility.current.reduceMotion
        var entered by remember(key) { mutableStateOf(false) }
        LaunchedEffect(key) {
            entered = true
        }

        val progressState = animateFloatAsState(
            targetValue = if (entered) 1f else 0f,
            animationSpec = if (reduceMotion) {
                tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs)
            } else {
                appleSpring(response = 0.32f, damping = 0.90f)
            },
            label = "overlaySheetProgress",
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val p = progressState.value.coerceIn(0f, 1f)
                    drawRect(Color.Black.copy(alpha = 0.32f * p))
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val progress = progressState.value
                        if (reduceMotion) {
                            alpha = progress.coerceIn(0f, 1f)
                        } else {
                            translationY = size.height * (1f - progress)
                        }
                    },
                propagateMinConstraints = true,
            ) {
                entry.Content()
            }
        }
    }

    companion object {
        fun overlaySheet() = metadata {
            put(OverlaySheetKey, true)
        }
    }

    object OverlaySheetKey : NavMetadataKey<Boolean>
}

@Composable
fun <T : Any> rememberOverlaySheetSceneStrategy(): OverlaySheetSceneStrategy<T> {
    return remember { OverlaySheetSceneStrategy() }
}

class OverlaySheetSceneStrategy<T : Any> : SceneStrategy<T> {

    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val lastEntry = entries.lastOrNull()
            ?.takeIf { it.metadata.contains(OverlaySheetScene.OverlaySheetKey) }
            ?: return null

        return OverlaySheetScene(
            key = lastEntry.contentKey,
            previousEntries = entries.dropLast(1),
            entry = lastEntry,
        )
    }
}
