package eu.kanade.presentation.theme

import android.graphics.Bitmap
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.toBitmap
import eu.kanade.presentation.theme.colorscheme.CustomCompatColorScheme
import eu.kanade.presentation.theme.colorscheme.toAppleNeutralSurface
import mihon.app.di.appGraph
import tachiyomi.domain.entries.anime.model.Anime
import tachiyomi.domain.entries.manga.model.Manga
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleColorsFromScheme
import tachiyomi.presentation.core.util.collectAsState

val LocalCoverAmbientColor = compositionLocalOf<Color?> { null }

@Composable
fun CoverBasedTheme(
    anime: Anime,
    content: @Composable () -> Unit,
) {
    CoverBasedThemeImpl(coverData = anime, thumbnailUrl = anime.thumbnailUrl, content = content)
}

@Composable
fun CoverBasedTheme(
    manga: Manga,
    content: @Composable () -> Unit,
) {
    CoverBasedThemeImpl(coverData = manga, thumbnailUrl = manga.thumbnailUrl, content = content)
}

@Composable
private fun CoverBasedThemeImpl(
    coverData: Any,
    thumbnailUrl: String?,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val uiPreferences = remember(context) { context.appGraph.uiPreferences }
    val enabled by uiPreferences.themeCoverBased.collectAsState()

    if (!enabled) {
        content()
        return
    }

    val isDark = isSystemInDarkTheme()
    val isAmoled by uiPreferences.themeDarkAmoled.collectAsState()
    val style by uiPreferences.themeCoverBasedStyle.collectAsState()

    var coverColorScheme by remember { mutableStateOf<ColorScheme?>(null) }
    var ambientColor by remember { mutableStateOf<Color?>(null) }

    LaunchedEffect(coverData, thumbnailUrl, style, isDark, isAmoled) {
        thumbnailUrl ?: return@LaunchedEffect
        try {
            val request = ImageRequest.Builder(context)
                .data(coverData)
                .build()
            val result = context.imageLoader.execute(request)
            if (result is SuccessResult) {
                val bitmap = result.image.toBitmap().copy(Bitmap.Config.ARGB_8888, false)
                val palette = Palette.from(bitmap).generate()
                val dominantColor = palette.getDominantColor(
                    palette.getVibrantColor(
                        palette.getMutedColor(0xFF6200EE.toInt()),
                    ),
                )
                val extractedColor = Color(dominantColor)
                coverColorScheme = CustomCompatColorScheme.generateColorSchemeFromSeed(
                    seed = extractedColor,
                    dark = isDark,
                    style = style,
                ).toAppleNeutralSurface(isDark = isDark, isAmoled = isAmoled)
                ambientColor = extractedColor
            }
        } catch (_: Exception) {
            // Fallback: use current theme
        }
    }

    val colorScheme = coverColorScheme
    val resolvedAmbientColor = ambientColor
    if (colorScheme != null) {
        val appleColors = remember(colorScheme, isDark, isAmoled, resolvedAmbientColor) {
            appleColorsFromScheme(
                scheme = colorScheme,
                isDark = isDark,
                isAmoled = isAmoled,
                ambientGlow = resolvedAmbientColor,
            )
        }
        CompositionLocalProvider(
            LocalCoverAmbientColor provides resolvedAmbientColor,
            LocalAppleColors provides appleColors,
        ) {
            MaterialExpressiveTheme(
                colorScheme = colorScheme,
                shapes = AppleShapes.MaterialShapes,
                typography = AppleTypography.MaterialTypography,
                content = content,
            )
        }
    } else {
        content()
    }
}
