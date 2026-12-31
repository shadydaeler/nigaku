package mihon.core.navigation

import androidx.compose.animation.EnterExitState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.contains
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import tachiyomi.presentation.core.apple.appleDetailExitCard

/**
 * Drops pointer input on entries animating out, so a repeated tap can't act on a screen that already left.
 */
@Composable
internal fun <T : Any> rememberLeavingEntryInputNavEntryDecorator(entries: List<NavEntry<T>>): NavEntryDecorator<T> {
    val latestEntries = rememberUpdatedState(entries)
    return remember {
        NavEntryDecorator { entry ->
            val transition = LocalNavAnimatedContentScope.current.transition
            val leaving = transition.targetState == EnterExitState.PostExit
            val detailModifier = if (entry.metadata.contains(EntryDetailMarker.Key)) {
                val stack = latestEntries.value
                val stackIndex = stack.indexOfFirst { it.contentKey == entry.contentKey }
                // A detail can leave the composition on a forward push too. Only animate a
                // popped detail or the top detail being previewed by predictive Back.
                Modifier.appleDetailExitCard(
                    transition = transition,
                    sharedScope = LocalSharedTransitionScope.current,
                    canPop = stackIndex == -1 || stackIndex == stack.lastIndex,
                )
            } else {
                Modifier
            }
            Box(
                modifier = detailModifier.pointerInput(leaving) {
                    if (!leaving) return@pointerInput
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                        }
                    }
                },
                propagateMinConstraints = true,
            ) {
                entry.Content()
            }
        }
    }
}
