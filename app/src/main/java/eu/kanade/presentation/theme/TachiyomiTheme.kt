package eu.kanade.presentation.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.materialkolor.PaletteStyle
import eu.kanade.domain.ui.model.AppTheme
import eu.kanade.presentation.theme.colorscheme.BaseColorScheme
import eu.kanade.presentation.theme.colorscheme.CloudflareColorScheme
import eu.kanade.presentation.theme.colorscheme.CottoncandyColorScheme
import eu.kanade.presentation.theme.colorscheme.CustomColorScheme
import eu.kanade.presentation.theme.colorscheme.DoomColorScheme
import eu.kanade.presentation.theme.colorscheme.GreenAppleColorScheme
import eu.kanade.presentation.theme.colorscheme.LavenderColorScheme
import eu.kanade.presentation.theme.colorscheme.MatrixColorScheme
import eu.kanade.presentation.theme.colorscheme.MidnightDuskColorScheme
import eu.kanade.presentation.theme.colorscheme.MochaColorScheme
import eu.kanade.presentation.theme.colorscheme.MonetColorScheme
import eu.kanade.presentation.theme.colorscheme.MonochromeColorScheme
import eu.kanade.presentation.theme.colorscheme.NordColorScheme
import eu.kanade.presentation.theme.colorscheme.SapphireColorScheme
import eu.kanade.presentation.theme.colorscheme.StrawberryColorScheme
import eu.kanade.presentation.theme.colorscheme.TachiyomiColorScheme
import eu.kanade.presentation.theme.colorscheme.TakoColorScheme
import eu.kanade.presentation.theme.colorscheme.TealTurqoiseColorScheme
import eu.kanade.presentation.theme.colorscheme.TidalWaveColorScheme
import eu.kanade.presentation.theme.colorscheme.TokyoNightColorScheme
import eu.kanade.presentation.theme.colorscheme.YinYangColorScheme
import eu.kanade.presentation.theme.colorscheme.YotsubaColorScheme
import eu.kanade.presentation.theme.colorscheme.toAppleNeutralSurface
import eu.kanade.presentation.util.LocalResourceBitmaps
import mihon.app.di.appGraph
import tachiyomi.presentation.core.apple.AppleAccessibilityState
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.LocalAppleHaptics
import tachiyomi.presentation.core.apple.appleColorsFromScheme
import tachiyomi.presentation.core.apple.rememberAppleHaptics
import tachiyomi.presentation.core.apple.rememberSystemReduceMotion
import tachiyomi.presentation.core.util.collectAsState

@Composable
fun TachiyomiTheme(
    appTheme: AppTheme? = null,
    amoled: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val uiPreferences = remember(context) { context.appGraph.uiPreferences }
    val playerPreferences = remember(context) { context.appGraph.playerPreferences }

    val prefAppTheme by uiPreferences.appTheme.collectAsState()
    val prefAmoled by uiPreferences.themeDarkAmoled.collectAsState()
    val uiReduceMotion by uiPreferences.reduceMotion.collectAsState()
    val liveBlur by uiPreferences.liveBlur.collectAsState()
    val reduceTransparency by uiPreferences.reduceTransparency.collectAsState()
    val increaseContrast by uiPreferences.increaseContrast.collectAsState()
    val colorTheme by uiPreferences.colorTheme.collectAsState()
    val customThemeStyle by uiPreferences.customThemeStyle.collectAsState()
    val playerReduceMotion by playerPreferences.reduceMotion().collectAsState()
    val systemReduceMotion = rememberSystemReduceMotion()

    val accessibilityState = remember(
        uiReduceMotion,
        playerReduceMotion,
        systemReduceMotion,
        liveBlur,
        reduceTransparency,
        increaseContrast,
    ) {
        AppleAccessibilityState(
            reduceMotion = uiReduceMotion || playerReduceMotion || systemReduceMotion,
            liveBlur = liveBlur,
            reduceTransparency = reduceTransparency,
            increaseContrast = increaseContrast,
        )
    }

    BaseTachiyomiTheme(
        appTheme = appTheme ?: prefAppTheme,
        isAmoled = amoled ?: prefAmoled,
        accessibilityState = accessibilityState,
        colorTheme = colorTheme,
        customThemeStyle = customThemeStyle,
        content = content,
    )
}

@Composable
fun TachiyomiPreviewTheme(
    appTheme: AppTheme = AppTheme.DEFAULT,
    isAmoled: Boolean = false,
    content: @Composable () -> Unit,
) {
    val systemReduceMotion = rememberSystemReduceMotion()
    val accessibilityState = remember(systemReduceMotion) {
        AppleAccessibilityState(reduceMotion = systemReduceMotion)
    }
    BaseTachiyomiTheme(
        appTheme = appTheme,
        isAmoled = isAmoled,
        accessibilityState = accessibilityState,
        content = content,
    )
}

@Composable
private fun BaseTachiyomiTheme(
    appTheme: AppTheme,
    isAmoled: Boolean,
    accessibilityState: AppleAccessibilityState = AppleAccessibilityState(),
    colorTheme: Int = 0,
    customThemeStyle: PaletteStyle = PaletteStyle.Fidelity,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val colorScheme = remember(appTheme, isDark, isAmoled, colorTheme, customThemeStyle) {
        getThemeColorScheme(
            context = context,
            appTheme = appTheme,
            isDark = isDark,
            isAmoled = isAmoled,
        )
    }
    val appleColors = remember(colorScheme, isDark, isAmoled) {
        appleColorsFromScheme(
            scheme = colorScheme,
            isDark = isDark,
            isAmoled = isAmoled,
        )
    }
    val appleHaptics = rememberAppleHaptics()

    val resourceBitmaps = remember(context, LocalConfiguration.current) { mutableMapOf<Int, ImageBitmap>() }
    CompositionLocalProvider(
        LocalResourceBitmaps provides resourceBitmaps,
        LocalAppleAccessibility provides accessibilityState,
        LocalAppleColors provides appleColors,
        LocalAppleHaptics provides appleHaptics,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            shapes = AppleShapes.MaterialShapes,
            typography = AppleTypography.MaterialTypography,
            content = content,
        )
    }
}

private fun getThemeColorScheme(
    context: Context,
    appTheme: AppTheme,
    isDark: Boolean,
    isAmoled: Boolean,
): ColorScheme {
    val uiPreferences = context.appGraph.uiPreferences
    val colorScheme = if (appTheme == AppTheme.MONET) {
        MonetColorScheme(context)
    } else if (appTheme == AppTheme.CUSTOM) {
        CustomColorScheme(uiPreferences)
    } else {
        colorSchemes.getOrDefault(appTheme, TachiyomiColorScheme)
    }
    return colorScheme.getColorScheme(
        isDark = isDark,
        isAmoled = isAmoled,
        overrideDarkSurfaceContainers = appTheme != AppTheme.MONET,
    ).toAppleNeutralSurface(isDark = isDark, isAmoled = isAmoled)
}

private const val RIPPLE_DRAGGED_ALPHA = .1f
private const val RIPPLE_FOCUSED_ALPHA = .1f
private const val RIPPLE_HOVERED_ALPHA = .1f
private const val RIPPLE_PRESSED_ALPHA = .1f

@Suppress("DEPRECATION")
val playerRippleConfiguration
    @Composable get() = RippleConfiguration(
        color = if (isSystemInDarkTheme()) Color.White else Color.Black,
        rippleAlpha = RippleAlpha(
            draggedAlpha = RIPPLE_DRAGGED_ALPHA,
            focusedAlpha = RIPPLE_FOCUSED_ALPHA,
            hoveredAlpha = RIPPLE_HOVERED_ALPHA,
            pressedAlpha = RIPPLE_PRESSED_ALPHA,
        ),
    )

private val colorSchemes: Map<AppTheme, BaseColorScheme> = mapOf(
    AppTheme.DEFAULT to TachiyomiColorScheme,
    AppTheme.CLOUDFLARE to CloudflareColorScheme,
    AppTheme.COTTONCANDY to CottoncandyColorScheme,
    AppTheme.DOOM to DoomColorScheme,
    AppTheme.TOKYONIGHT to TokyoNightColorScheme,
    AppTheme.GREEN_APPLE to GreenAppleColorScheme,
    AppTheme.LAVENDER to LavenderColorScheme,
    AppTheme.MATRIX to MatrixColorScheme,
    AppTheme.MIDNIGHT_DUSK to MidnightDuskColorScheme,
    AppTheme.MONOCHROME to MonochromeColorScheme,
    AppTheme.MOCHA to MochaColorScheme,
    AppTheme.SAPPHIRE to SapphireColorScheme,
    AppTheme.NORD to NordColorScheme,
    AppTheme.STRAWBERRY_DAIQUIRI to StrawberryColorScheme,
    AppTheme.TAKO to TakoColorScheme,
    AppTheme.TEALTURQUOISE to TealTurqoiseColorScheme,
    AppTheme.TIDAL_WAVE to TidalWaveColorScheme,
    AppTheme.YINYANG to YinYangColorScheme,
    AppTheme.YOTSUBA to YotsubaColorScheme,
)
