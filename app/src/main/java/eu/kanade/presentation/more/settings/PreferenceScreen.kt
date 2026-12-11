package eu.kanade.presentation.more.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import eu.kanade.presentation.more.settings.screen.SearchableSettings
import eu.kanade.presentation.more.settings.widget.PreferenceGroupHeader
import eu.kanade.presentation.more.settings.widget.PrefsHorizontalPadding
import kotlinx.coroutines.delay
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.util.plus
import kotlin.time.Duration.Companion.seconds

/**
 * Preference Screen composable which contains a list of [Preference] items
 * @param items [Preference] items which should be displayed on the preference screen. An item can be a single [PreferenceItem] or a group ([Preference.PreferenceGroup])
 * @param modifier [Modifier] to be applied to the preferenceScreen layout
 */
@Composable
fun PreferenceScreen(
    items: List<Preference>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val state = rememberLazyListState()
    val appleColors = LocalAppleColors.current
    val sections = items.toRenderedSections()
    val highlightKey = SearchableSettings.highlightKey
    if (highlightKey != null) {
        LaunchedEffect(Unit) {
            val i = sections.findHighlightedIndex(highlightKey)
            if (i >= 0) {
                delay(0.5.seconds)
                state.animateScrollToItem(i)
            }
            SearchableSettings.highlightKey = null
        }
    }

    ScrollbarLazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(appleColors.groupedBackground),
        state = state,
        contentPadding = contentPadding + PaddingValues(top = 6.dp, bottom = 24.dp),
    ) {
        itemsIndexed(sections) { index, section ->
            when (section) {
                is RenderedSection.Group -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        PreferenceGroupHeader(title = section.title)
                        GroupedPreferenceCard(
                            items = section.items,
                            highlightKey = highlightKey,
                        )
                        if (index < sections.lastIndex) {
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }

                is RenderedSection.StandaloneCard -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        GroupedPreferenceCard(
                            items = section.items,
                            highlightKey = highlightKey,
                        )
                        if (index < sections.lastIndex) {
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }

                is RenderedSection.InfoFooter -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = PrefsHorizontalPadding),
                    ) {
                        PreferenceItem(
                            item = section.item,
                            highlightKey = highlightKey,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupedPreferenceCard(
    items: List<Preference.PreferenceItem<*>>,
    highlightKey: String?,
) {
    AppleGroupedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PrefsHorizontalPadding),
        shape = AppleShapes.Medium,
    ) {
        items.fastForEachIndexed { itemIndex, item ->
            if (itemIndex > 0) {
                val prev = items[itemIndex - 1]
                val startIndent = if (item.icon != null || prev.icon != null) 56.dp else 16.dp
                AppleInsetDivider(startIndent = startIndent)
            }
            PreferenceItem(
                item = item,
                highlightKey = highlightKey,
            )
        }
    }
}

private sealed interface RenderedSection {
    data class Group(
        val title: String,
        val items: List<Preference.PreferenceItem<*>>,
    ) : RenderedSection

    data class StandaloneCard(
        val items: List<Preference.PreferenceItem<*>>,
    ) : RenderedSection

    data class InfoFooter(
        val item: Preference.PreferenceItem.InfoPreference,
    ) : RenderedSection
}

private fun List<Preference>.toRenderedSections(): List<RenderedSection> = buildList {
    val standaloneBuffer = mutableListOf<Preference.PreferenceItem<*>>()
    fun flushStandalone() {
        if (standaloneBuffer.isNotEmpty()) {
            add(RenderedSection.StandaloneCard(standaloneBuffer.toList()))
            standaloneBuffer.clear()
        }
    }

    for (preference in this@toRenderedSections) {
        when (preference) {
            is Preference.PreferenceGroup -> {
                flushStandalone()
                if (!preference.enabled) continue
                val visibleItems = preference.preferenceItems.filter { it.enabled }
                if (visibleItems.isEmpty()) continue
                add(RenderedSection.Group(title = preference.title, items = visibleItems))
            }

            is Preference.PreferenceItem.InfoPreference -> {
                flushStandalone()
                if (preference.enabled) {
                    add(RenderedSection.InfoFooter(preference))
                }
            }

            is Preference.PreferenceItem<*> -> {
                if (preference.enabled) {
                    standaloneBuffer.add(preference)
                }
            }
        }
    }
    flushStandalone()
}

private fun List<RenderedSection>.findHighlightedIndex(highlightKey: String): Int {
    return indexOfFirst { section ->
        when (section) {
            is RenderedSection.Group -> section.items.any { it.title == highlightKey }
            is RenderedSection.StandaloneCard -> section.items.any { it.title == highlightKey }
            is RenderedSection.InfoFooter -> section.item.title == highlightKey
        }
    }
}
