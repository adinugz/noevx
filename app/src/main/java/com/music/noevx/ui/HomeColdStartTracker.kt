package com.music.noevx.ui

import com.music.noevx.data.model.HomeShelf
import com.music.noevx.data.model.withoutRepeatsOf
import java.util.Locale

/**
 * The cold-start decision for Home, kept beside [MainViewModel] so the
 * settle/fallback logic can be exercised on its own: a fresh install has
 * no listening history on the device and its feed carries none of the
 * shelf kinds Home has slots for, so the split sends everything to
 * Explore and — before this existed — Home's state never settled, the
 * feed skeleton standing in for a page that was never coming.
 *
 * While a first-page load is in flight the tracker buffers every
 * unslotted shelf the split moves away, in arrival order. When the load
 * settles, the decision is:
 *
 *  - Home already settled itself (a slotted shelf landed, or the load
 *    failed): do nothing — [Decision.NONE].
 *  - The device has no listening history and the buffer is not empty:
 *    publish the buffer to Home in feed order —
 *    [Decision.PUBLISH_FALLBACK] — and the tracker stays [active], so
 *    refreshes and further pages keep feeding Home instead of Explore
 *    until a slotted shelf turns up and ends the fallback.
 *  - Anything else still loading: settle to an empty page —
 *    [Decision.SETTLE_EMPTY] — rather than leaving the skeleton up.
 */
internal class HomeColdStartTracker {

    enum class Decision { NONE, PUBLISH_FALLBACK, SETTLE_EMPTY }

    /** True once fallback shelves have been published to Home. */
    var active: Boolean = false
        private set

    /** Unslotted shelves from the in-flight first-page load, arrival order. */
    private val buffer = mutableListOf<HomeShelf>()

    /** Lower-cased titles of the fallback shelves currently published to Home. */
    private val publishedTitles = mutableSetOf<String>()

    /** A new first-page load disowns everything the previous one decided. */
    fun reset() {
        active = false
        buffer.clear()
        publishedTitles.clear()
    }

    /** Buffers one batch's unslotted shelves, in the order they arrived. */
    fun recordMoved(moved: List<HomeShelf>) {
        if (active) return
        buffer.addAll(moved)
    }

    /**
     * The buffered shelves as Home would publish them: repeats of a shelf —
     * the same new releases served by two supplement pages under different
     * headings — and same-title collisions removed, feed order kept.
     */
    fun fallbackShelves(): List<HomeShelf> {
        val seen = mutableSetOf<String>()
        return buffer.withoutRepeatsOf(emptyList())
            .filter { seen.add(it.title.lowercase(Locale.ROOT)) }
    }

    /** What settling the first-page load should do to Home. */
    fun decision(homeStillLoading: Boolean, statsEmpty: Boolean): Decision = when {
        !homeStillLoading -> Decision.NONE
        statsEmpty && fallbackShelves().isNotEmpty() -> Decision.PUBLISH_FALLBACK
        else -> Decision.SETTLE_EMPTY
    }

    /** Marks [shelves] as Home's published fallback (first page or a refresh). */
    fun activateWith(shelves: List<HomeShelf>) {
        active = true
        buffer.clear()
        publishedTitles.clear()
        publishedTitles.addAll(shelves.map { it.title.lowercase(Locale.ROOT) })
    }

    /** More fallback shelves paged onto Home while [active]. */
    fun noteAppended(shelves: List<HomeShelf>) {
        publishedTitles.addAll(shelves.map { it.title.lowercase(Locale.ROOT) })
    }

    /** Lower-cased titles of everything Home currently holds as fallback. */
    fun fallbackTitles(): Set<String> = publishedTitles

    /** A slotted shelf arrived: cold start is over. */
    fun deactivate() {
        active = false
        buffer.clear()
        publishedTitles.clear()
    }
}
