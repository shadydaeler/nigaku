package eu.kanade.presentation.browse

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.CollectionsBookmark
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.components.Badge

@Composable
fun InLibraryBadge(enabled: Boolean) {
    if (enabled) {
        Badge(
            imageVector = MaterialSymbols.Rounded.CollectionsBookmark,
            color = LocalAppleColors.current.accent,
            iconColor = MaterialTheme.colorScheme.onPrimary,
            shape = AppleShapes.Small,
        )
    }
}
