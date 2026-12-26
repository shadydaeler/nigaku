package eu.kanade.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.materialkolor.PaletteStyle
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class CoverBasedThemeCacheTest {
    private val result = CoverThemeResult(
        colorScheme = mockk<ColorScheme>(),
        ambientColor = Color(0xFF123456.toInt()),
    )

    private fun key(
        mediaType: String = "manga",
        entryId: Long = 1L,
        thumbnailUrl: String? = "https://example.com/cover",
        coverLastModified: Long = 10L,
        style: PaletteStyle = PaletteStyle.Fidelity,
        isDark: Boolean = false,
        isAmoled: Boolean = false,
    ) = CoverThemeCacheKey(
        mediaType = mediaType,
        entryId = entryId,
        thumbnailUrl = thumbnailUrl,
        coverLastModified = coverLastModified,
        style = style,
        isDark = isDark,
        isAmoled = isAmoled,
    )

    @Test
    fun cacheHitReturnsStoredResult() {
        val cache = CoverThemeCache()
        val key = key()

        cache.put(key, result)

        assertSame(result, cache.get(key.copy()))
    }

    @Test
    fun distinctKeysDoNotShareResults() {
        val cache = CoverThemeCache()
        val baseKey = key()
        cache.put(baseKey, result)

        assertNull(cache.get(key(coverLastModified = 11L)))
        assertNull(cache.get(key(isDark = true)))
        assertNull(cache.get(key(isAmoled = true)))
        assertNull(cache.get(key(style = PaletteStyle.Vibrant)))
    }

    @Test
    fun evictsLeastRecentlyUsedAtMaxCapacity() {
        val cache = CoverThemeCache()
        val keys = (1L..32L).map { key(entryId = it) }
        keys.forEach { cache.put(it, result) }

        assertEquals(result, cache.get(keys.first()))
        cache.put(key(entryId = 33L), result)

        assertEquals(result, cache.get(keys.first()))
        assertNull(cache.get(keys[1]))
        assertEquals(result, cache.get(key(entryId = 33L)))
    }
}
