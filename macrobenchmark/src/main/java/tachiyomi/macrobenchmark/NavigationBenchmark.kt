package tachiyomi.macrobenchmark

import android.os.SystemClock
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test

internal const val TARGET_PACKAGE = "com.dark.animetailv2.benchmark"

class NavigationBenchmark {
    @get:Rule
    val rule = MacrobenchmarkRule()

    @Test
    fun switchTabs() = measure {
        for (tab in listOf("Manga", "Updates", "Browse", "More", "Anime")) {
            openTab(tab)
        }
    }

    @Test
    fun animeGrid() = scroll("Anime")

    @Test
    fun mangaGrid() = scroll("Manga")

    @Test
    fun updates() = scroll("Updates")

    @Test
    fun browseExtensions() = scroll("Browse")

    private fun scroll(tab: String) = measure(
        prepare = {
            if (tab != "Anime") openTab(tab)
            if (tab == "Browse") {
                val sources = checkNotNull(device.wait(Until.findObject(By.text("Anime Sources")), 5_000))
                val y = sources.visibleCenter.y
                device.swipe(device.displayWidth * 4 / 5, y, device.displayWidth / 4, y, 60)
                device.waitForIdle()
                checkNotNull(device.wait(Until.findObject(By.text("Anime Extensions")), 5_000)).click()
                device.waitForIdle()
                checkNotNull(
                    device.wait(Until.findObject(By.text("Installed")), 10_000),
                ) { "Anime Extensions did not load" }
                device.waitForIdle()
            }
            waitForPopulatedScrollable(tab)
        },
    ) {
        val x = device.displayWidth / 2
        val top = device.displayHeight / 3
        val bottom = device.displayHeight * 3 / 4
        for (steps in listOf(160, 25)) {
            device.swipe(x, bottom, x, top, steps)
            device.waitForIdle()
            device.swipe(x, top, x, bottom, steps)
            device.waitForIdle()
        }
    }

    private fun MacrobenchmarkScope.waitForPopulatedScrollable(tab: String) {
        val deadline = SystemClock.uptimeMillis() + 10_000
        while (SystemClock.uptimeMillis() < deadline) {
            val populated = try {
                device.findObjects(By.scrollable(true).pkg(TARGET_PACKAGE)).any {
                    it.visibleBounds.height() > device.displayHeight / 2 && it.childCount > 1
                }
            } catch (_: StaleObjectException) {
                false
            }
            if (populated) return
            SystemClock.sleep(200)
        }
        error("Populate $tab before benchmarking")
    }

    private fun MacrobenchmarkScope.openTab(label: String) {
        val button = device.wait(Until.findObjects(By.text(label).pkg(TARGET_PACKAGE)), 5_000)
            ?.maxByOrNull { it.visibleCenter.y }
        checkNotNull(button) { "Missing $label tab. Use the default English navigation layout." }.click()
        device.waitForIdle()
    }

    private fun measure(
        prepare: MacrobenchmarkScope.() -> Unit = {},
        interaction: MacrobenchmarkScope.() -> Unit,
    ) = rule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = CompilationMode.Full(),
        iterations = 3,
        setupBlock = {
            killProcess()
            startActivityAndWait()
            device.waitForIdle()
            prepare()
        },
        measureBlock = interaction,
    )
}
