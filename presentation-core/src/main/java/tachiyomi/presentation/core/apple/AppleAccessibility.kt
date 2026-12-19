package tachiyomi.presentation.core.apple

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

@Immutable
data class AppleAccessibilityState(
    val reduceMotion: Boolean = false,
    val reduceTransparency: Boolean = false,
    val increaseContrast: Boolean = false,
    val liveBlur: Boolean = false,
)

val LocalAppleAccessibility = compositionLocalOf { AppleAccessibilityState() }

@Composable
fun rememberSystemReduceMotion(): Boolean {
    val context = LocalContext.current
    fun readSystemSetting(): Boolean = try {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    } catch (_: Throwable) {
        false
    }

    var reduceMotion by remember(context) { mutableStateOf(readSystemSetting()) }

    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduceMotion = readSystemSetting()
            }
        }
        try {
            val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
            if (uri != null) {
                resolver.registerContentObserver(uri, false, observer)
            }
        } catch (_: Throwable) {
            // Ignore in restricted environments such as previews or tests.
        }
        onDispose {
            try {
                resolver.unregisterContentObserver(observer)
            } catch (_: Throwable) {
                // Ignore if registration did not succeed.
            }
        }
    }

    return reduceMotion
}
