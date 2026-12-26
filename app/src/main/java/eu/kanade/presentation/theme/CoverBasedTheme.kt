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
import coil3.request.allowHardware
import coil3.toBitmap
import com.materialkolor.PaletteStyle
import eu.kanade.presentation.theme.colorscheme.CustomCompatColorScheme
import eu.kanade.presentation.theme.colorscheme.toAppleNeutralSurface
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mihon.app.di.appGraph
import tachiyomi.domain.entries.anime.model.Anime
import tachiyomi.domain.entries.manga.model.Manga
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleColorsFromScheme
import tachiyomi.presentation.core.util.collectAsState

val LocalCoverAmbientColor = compositionLocalOf<Color?> { null }

internal data class CoverThemeCacheKey(
    val mediaType: String,
    val entryId: Long,
    val thumbnailUrl: String?,
    val coverLastModified: Long,
    val style: PaletteStyle,
    val isDark: Boolean,
    val isAmoled: Boolean,
)

internal data class CoverThemeResult(
    val colorScheme: ColorScheme,
    val ambientColor: Color,
)

internal class CoverThemeCache(private val maxEntries: Int = 32) {
    private val entries = object : LinkedHashMap<CoverThemeCacheKey, CoverThemeResult>(16, 0.75f, true) {
        override fun removeEldestEntry(
            eldest: MutableMap.MutableEntry<CoverThemeCacheKey, CoverThemeResult>?,
        ): Boolean {
            return size > maxEntries
        }
    }

    @Synchronized
    fun get(key: CoverThemeCacheKey): CoverThemeResult? = entries[key]

    @Synchronized
    fun put(key: CoverThemeCacheKey, value: CoverThemeResult) {
        entries[key] = value
    }
}

private val coverThemeCache = CoverThemeCache()

@Composable
fun CoverBasedTheme(
    anime: Anime,
    content: @Composable () -> Unit,
) {
    CoverBasedThemeImpl(
        coverData = anime,
        mediaType = "anime",
        entryId = anime.id,
        thumbnailUrl = anime.thumbnailUrl,
        coverLastModified = anime.coverLastModified,
        content = content,
    )
}

@Composable
fun CoverBasedTheme(
    manga: Manga,
    content: @Composable () -> Unit,
) {
    CoverBasedThemeImpl(
        coverData = manga,
        mediaType = "manga",
        entryId = manga.id,
        thumbnailUrl = manga.thumbnailUrl,
        coverLastModified = manga.coverLastModified,
        content = content,
    )
}

@Composable
private fun CoverBasedThemeImpl(
    coverData: Any,
    mediaType: String,
    entryId: Long,
    thumbnailUrl: String?,
    coverLastModified: Long,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val uiPreferences = remember(context) { context.appGraph.uiPreferences }
    val enabled by uiPreferences.themeCoverBased.collectAsState()

    if (!enabled) {
        content()
        return
    }

    if (thumbnailUrl == null && coverLastModified == 0L) {
        content()
        return
    }

    val isDark = isSystemInDarkTheme()
    val isAmoled by uiPreferences.themeDarkAmoled.collectAsState()
    val style by uiPreferences.themeCoverBasedStyle.collectAsState()

    val cacheKey = CoverThemeCacheKey(
        mediaType = mediaType,
        entryId = entryId,
        thumbnailUrl = thumbnailUrl,
        coverLastModified = coverLastModified,
        style = style,
        isDark = isDark,
        isAmoled = isAmoled,
    )
    var result by remember(cacheKey) { mutableStateOf(coverThemeCache.get(cacheKey)) }

    LaunchedEffect(cacheKey) {
        if (result != null) return@LaunchedEffect
        try {
            val computed = withContext(Dispatchers.Default) {
                val request = ImageRequest.Builder(context)
                    .data(coverData)
                    .size(128, 128)
                    .allowHardware(false)
                    .build()
                val coilResult = context.imageLoader.execute(request)
                if (coilResult !is SuccessResult) return@withContext null
                val rawBitmap = coilResult.image.toBitmap()
                val paletteBitmap = if (rawBitmap.config == Bitmap.Config.ARGB_8888) {
                    rawBitmap
                } else {
                    rawBitmap.copy(Bitmap.Config.ARGB_8888, false)
                }
                val palette = if (paletteBitmap !== rawBitmap) {
                    try {
                        Palette.from(paletteBitmap).generate()
                    } finally {
                        paletteBitmap.recycle()
                    }
                } else {
                    Palette.from(paletteBitmap).generate()
                }
                val dominantColor = palette.getDominantColor(
                    palette.getVibrantColor(
                        palette.getMutedColor(0xFF6200EE.toInt()),
                    ),
                )
                val extractedColor = Color(dominantColor)
                CoverThemeResult(
                    colorScheme = CustomCompatColorScheme.generateColorSchemeFromSeed(
                        seed = extractedColor,
                        dark = isDark,
                        style = style,
                    ).toAppleNeutralSurface(isDark = isDark, isAmoled = isAmoled),
                    ambientColor = extractedColor,
                )
            }
            if (computed != null) {
                coverThemeCache.put(cacheKey, computed)
                result = computed
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Fallback: use current theme
        }
    }

    val colorScheme = result?.colorScheme
    val resolvedAmbientColor = result?.ambientColor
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
