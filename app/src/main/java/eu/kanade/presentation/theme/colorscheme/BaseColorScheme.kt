package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

internal abstract class BaseColorScheme {

    abstract val darkScheme: ColorScheme
    abstract val lightScheme: ColorScheme

    fun getColorScheme(
        isDark: Boolean,
        isAmoled: Boolean,
        @Suppress("UNUSED_PARAMETER") overrideDarkSurfaceContainers: Boolean,
    ): ColorScheme {
        val baseScheme = if (isDark) darkScheme else lightScheme
        return baseScheme.toAppleNeutralSurface(isDark = isDark, isAmoled = isAmoled)
    }
}

/**
 * Recasts background, surface, outline, and surfaceContainer* slots onto Apple's neutral
 * grouped surface palette while preserving each theme's accent hues and semantic colors.
 */
internal fun ColorScheme.toAppleNeutralSurface(
    isDark: Boolean,
    isAmoled: Boolean,
): ColorScheme {
    if (!isDark) {
        return copy(
            background = Color(0xFFF2F2F7),
            onBackground = Color(0xFF000000),
            surface = Color(0xFFF2F2F7),
            onSurface = Color(0xFF000000),
            surfaceVariant = Color(0xFFE5E5EA),
            onSurfaceVariant = Color(0xFF636366),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFFFFF),
            surfaceContainer = Color(0xFFF9F9FB),
            surfaceContainerHigh = Color(0xFFFFFFFF),
            surfaceContainerHighest = Color(0xFFE5E5EA),
            outline = Color(0xFFC6C6C8),
            outlineVariant = Color(0xFFD1D1D6),
        )
    }

    val rootCanvas = if (isAmoled) Color(0xFF000000) else Color(0xFF0D0D0F)
    val cardSurface = Color(0xFF1C1C1E)
    val elevatedSurface = Color(0xFF2C2C2E)

    return copy(
        background = rootCanvas,
        onBackground = Color(0xFFFFFFFF),
        surface = rootCanvas,
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = elevatedSurface,
        onSurfaceVariant = Color(0xFFAEAEB2),
        surfaceContainerLowest = rootCanvas,
        surfaceContainerLow = Color(0xFF161618),
        surfaceContainer = cardSurface,
        surfaceContainerHigh = cardSurface,
        surfaceContainerHighest = elevatedSurface,
        outline = Color(0xFF48484A),
        outlineVariant = Color(0xFF38383A),
    )
}
