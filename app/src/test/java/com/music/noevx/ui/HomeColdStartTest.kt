package com.music.noevx.ui

import com.music.noevx.data.model.HOME_SHELF_KINDS
import com.music.noevx.data.model.HomeShelf
import com.music.noevx.data.model.HomeShelfKind
import com.music.noevx.data.model.ShelfItem
import com.music.noevx.data.model.kind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The cold-start settle/fallback decision at the seam [MainViewModel]
 * uses it: batches are split with the same partition the view model
 * performs (`kind() in HOME_SHELF_KINDS`), the unslotted half is
 * buffered in [HomeColdStartTracker], and the settle reads its decision.
 *
 * The view model itself cannot be driven end to end here, which was
 * verified empirically: it constructs fine under Robolectric, but its
 * init fires the real repository — a hard singleton with a fixed
 * endpoint, so no controlled guest batch can be injected — and the load
 * fans out onto IO dispatchers outside the test's scheduler, leaving the
 * state unsettled for the test's purposes. What is covered instead is
 * the whole decision: given a guest batch and a settled first page, does
 * Home leave Loading, and with what.
 */
class HomeColdStartTest {

    private fun shelf(title: String, vararg browseIds: String) = HomeShelf(
        title = title,
        items = browseIds.map { id ->
            ShelfItem(
                title = id,
                subtitle = "",
                thumbnailUrl = null,
                videoId = null,
                browseId = id,
            )
        },
    )

    /** MainViewModel.splitShelves, verbatim. */
    private fun split(shelves: List<HomeShelf>) =
        shelves.partition { it.kind() in HOME_SHELF_KINDS }

    @Test
    fun guestFeedClassifiesEntirelyUnslotted() {
        val quickPicks = shelf("Quick picks", "qp-1", "qp-2")
        val newReleases = shelf("New releases", "nr-1")
        assertEquals(HomeShelfKind.QUICK_PICKS, quickPicks.kind())
        assertEquals(HomeShelfKind.OTHER, newReleases.kind())
        val (stay, moved) = split(listOf(quickPicks, newReleases))
        assertTrue(stay.isEmpty())
        assertEquals(listOf(quickPicks, newReleases), moved)
    }

    @Test
    fun freshUserSettlesIntoFallbackInFeedOrder() {
        val tracker = HomeColdStartTracker()
        // Core feed: Quick picks leads, then a generic shelf.
        val core = listOf(
            shelf("Quick picks", "qp-1", "qp-2", "qp-3"),
            shelf("New releases", "nr-1", "nr-2", "nr-3", "nr-4"),
        )
        // A supplement page: the same new releases under another heading,
        // plus one more generic shelf.
        val supplement = listOf(
            shelf("Albums & singles", "nr-1", "nr-2", "nr-3", "nr-4"),
            shelf("Top charts", "tc-1"),
        )
        for (batch in listOf(core, supplement)) {
            val (stay, moved) = split(batch)
            assertTrue("a guest batch must not stay", stay.isEmpty())
            tracker.recordMoved(moved)
        }
        // The first page has settled, Home never left Loading, and the
        // device has no listening history: publish the fallback.
        assertEquals(
            HomeColdStartTracker.Decision.PUBLISH_FALLBACK,
            tracker.decision(homeStillLoading = true, statsEmpty = true),
        )
        val fallback = tracker.fallbackShelves()
        // Feed order kept; the repeated supplement shelf is gone.
        assertEquals(
            listOf("Quick picks", "New releases", "Top charts"),
            fallback.map { it.title },
        )
        assertEquals(HomeShelfKind.QUICK_PICKS, fallback.first().kind())
        tracker.activateWith(fallback)
        assertTrue(tracker.active)
        assertEquals(
            setOf("quick picks", "new releases", "top charts"),
            tracker.fallbackTitles(),
        )
    }

    @Test
    fun homeKindShelfKeepsTheSlottedFlow() {
        val tracker = HomeColdStartTracker()
        val batch = listOf(
            shelf("Quick picks", "qp-1"),
            shelf("Listen again", "la-1"),
        )
        val (stay, moved) = split(batch)
        assertEquals(listOf("Listen again"), stay.map { it.title })
        tracker.recordMoved(moved)
        // The slotted shelf settled Home to Success by itself, so the
        // settle has nothing to decide — even with a non-empty buffer and
        // an empty device history, the fallback must not engage.
        assertEquals(
            HomeColdStartTracker.Decision.NONE,
            tracker.decision(homeStillLoading = false, statsEmpty = true),
        )
        assertFalse(tracker.active)
    }

    @Test
    fun returningUserWithGenericFeedSettlesEmptyNotFallback() {
        val tracker = HomeColdStartTracker()
        val (_, moved) = split(listOf(shelf("Quick picks", "qp-1")))
        tracker.recordMoved(moved)
        assertEquals(
            HomeColdStartTracker.Decision.SETTLE_EMPTY,
            tracker.decision(homeStillLoading = true, statsEmpty = false),
        )
    }

    @Test
    fun emptyFeedStillSettles() {
        val tracker = HomeColdStartTracker()
        assertEquals(
            HomeColdStartTracker.Decision.SETTLE_EMPTY,
            tracker.decision(homeStillLoading = true, statsEmpty = true),
        )
    }

    @Test
    fun failedLoadIsLeftAlone() {
        val tracker = HomeColdStartTracker()
        val (_, moved) = split(listOf(shelf("Quick picks", "qp-1")))
        tracker.recordMoved(moved)
        // The load failed: Home settled to Error, which is not Loading.
        assertEquals(
            HomeColdStartTracker.Decision.NONE,
            tracker.decision(homeStillLoading = false, statsEmpty = false),
        )
    }

    @Test
    fun resetDisownsThePreviousLoad() {
        val tracker = HomeColdStartTracker()
        val (_, moved) = split(listOf(shelf("Quick picks", "qp-1")))
        tracker.recordMoved(moved)
        tracker.activateWith(tracker.fallbackShelves())
        assertTrue(tracker.active)
        tracker.reset()
        assertFalse(tracker.active)
        assertTrue(tracker.fallbackShelves().isEmpty())
        assertEquals(
            HomeColdStartTracker.Decision.SETTLE_EMPTY,
            tracker.decision(homeStillLoading = true, statsEmpty = true),
        )
    }

    @Test
    fun appendedFallbackShelvesJoinThePublishedTitles() {
        val tracker = HomeColdStartTracker()
        tracker.activateWith(listOf(shelf("Quick picks", "qp-1")))
        tracker.noteAppended(listOf(shelf("Top charts", "tc-1")))
        assertEquals(
            setOf("quick picks", "top charts"),
            tracker.fallbackTitles(),
        )
        tracker.deactivate()
        assertFalse(tracker.active)
        assertTrue(tracker.fallbackTitles().isEmpty())
    }
}
