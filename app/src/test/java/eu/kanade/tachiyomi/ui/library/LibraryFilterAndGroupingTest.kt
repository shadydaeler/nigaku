package eu.kanade.tachiyomi.ui.library

import eu.kanade.tachiyomi.ui.library.anime.buildTagOrder
import eu.kanade.tachiyomi.ui.library.anime.groupItemsByTag
import eu.kanade.tachiyomi.ui.library.anime.tracksMatchFilter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class LibraryFilterAndGroupingTest {
    private data class Track(val trackerId: Long)
    private data class Entry(val id: String, val tags: List<String>?)

    @Test
    fun trackingFilterWithNoIncludeOrExcludeMatches() {
        val tracks = listOf(Track(1L), Track(2L))

        assertTrue(
            tracksMatchFilter(
                tracks = tracks,
                trackerId = { it.trackerId },
                includedTracks = emptySet(),
                excludedTracks = emptySet(),
            ),
        )
    }

    @Test
    fun trackingFilterExcludesMatchingTracker() {
        val tracks = listOf(Track(1L), Track(2L))

        assertFalse(
            tracksMatchFilter(
                tracks = tracks,
                trackerId = { it.trackerId },
                includedTracks = emptySet(),
                excludedTracks = setOf(2L),
            ),
        )
        assertTrue(
            tracksMatchFilter(
                tracks = listOf(Track(1L)),
                trackerId = { it.trackerId },
                includedTracks = emptySet(),
                excludedTracks = setOf(2L),
            ),
        )
    }

    @Test
    fun trackingFilterRequiresIncludedTrackerUnlessExcluded() {
        val tracks = listOf(Track(1L))

        assertTrue(
            tracksMatchFilter(
                tracks = tracks,
                trackerId = { it.trackerId },
                includedTracks = setOf(1L),
                excludedTracks = emptySet(),
            ),
        )
        assertFalse(
            tracksMatchFilter(
                tracks = tracks,
                trackerId = { it.trackerId },
                includedTracks = setOf(2L),
                excludedTracks = emptySet(),
            ),
        )
        assertFalse(
            tracksMatchFilter(
                tracks = tracks,
                trackerId = { it.trackerId },
                includedTracks = setOf(1L),
                excludedTracks = setOf(1L),
            ),
        )
    }

    @Test
    fun trackingFilterRejectsItemWithoutTracksWhenIncluded() {
        assertFalse(
            tracksMatchFilter(
                tracks = emptyList<Track>(),
                trackerId = { it.trackerId },
                includedTracks = setOf(1L),
                excludedTracks = emptySet(),
            ),
        )
    }

    @Test
    fun tagGroupingDeduplicatesTagsPerItemAndSkipsMissingTags() {
        val entries = listOf(
            Entry("a", listOf("Action", "Action", "Comedy")),
            Entry("b", listOf("Action")),
            Entry("c", null),
        )

        val grouped = groupItemsByTag(entries) { it.tags }

        assertEquals(listOf("a", "b"), grouped["Action"]?.map { it.id })
        assertEquals(listOf("a"), grouped["Comedy"]?.map { it.id })
        assertEquals(setOf("Action", "Comedy"), grouped.keys)
    }

    @Test
    fun tagOrderReflectsFirstSeenOrder() {
        val order = buildTagOrder(listOf("Action", "Comedy", "Drama"))

        assertEquals(0L, order["Action"])
        assertEquals(1L, order["Comedy"])
        assertEquals(2L, order["Drama"])
        assertEquals(null, order["Missing"])
    }
}
