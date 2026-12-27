package com.music.noevx.data.lyrics

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.withTimeoutOrNull

/**
 * One shared lyrics lookup per track, however many callers ask at once.
 *
 * The player UI and the playback service both want the playing track's
 * lyrics, and before this each ran the whole provider race on its own —
 * every provider asked twice for the same song, competing with the audio
 * stream for bandwidth. Callers now join the lookup already in flight, and
 * its answer is kept: a hit for [positiveTtlMs], a miss only briefly, and
 * a miss that failed on the network for less time than one where every
 * provider simply had nothing, so a bad connection is retried soon while a
 * track with no lyrics anywhere is not re-asked on every replay.
 *
 * The shared fetch runs in [scope], never in a caller's, so a caller
 * giving up — the track changed, the UI deadline passed — does not cancel
 * the lookup out from under the callers still waiting, and a result that
 * lands after the UI stopped waiting is still cached for the next ask.
 */
class LyricsLookupCache<T>(
    private val scope: CoroutineScope,
    private val clock: () -> Long = System::currentTimeMillis,
    private val positiveTtlMs: Long = POSITIVE_TTL_MS,
    private val networkMissTtlMs: Long = NETWORK_MISS_TTL_MS,
    private val notFoundMissTtlMs: Long = NOT_FOUND_MISS_TTL_MS,
    private val maxEntries: Int = MAX_ENTRIES,
) {
    enum class MissKind { NETWORK, NOT_FOUND }

    /** A lookup's answer: the value, or why there is none. */
    data class Outcome<T>(val value: T?, val missKind: MissKind = MissKind.NOT_FOUND)

    private sealed interface Entry<T>
    private class InFlight<T>(val deferred: Deferred<Outcome<T>>) : Entry<T>
    private class Cached<T>(val outcome: Outcome<T>, val expiresAtMs: Long) : Entry<T>

    private val lock = Any()

    // Access-ordered so the bound below drops what nobody has asked for
    // longest; guarded by [lock] rather than concurrent, because joining
    // a lookup and starting one have to be the same atomic step.
    private val entries = LinkedHashMap<String, Entry<T>>(16, 0.75f, true)

    /**
     * The answer for [key], joining the lookup already running for it or
     * starting [fetch] as the one shared lookup. [deadlineMs] bounds only
     * how long *this caller* waits — on expiry it gets null while the
     * shared lookup carries on into the cache. [forceRefresh] bypasses a
     * cached answer (a manual reload) but still joins a lookup in flight,
     * which is the same fresh answer the reload is asking for.
     */
    suspend fun get(
        key: String,
        deadlineMs: Long? = null,
        forceRefresh: Boolean = false,
        fetch: suspend () -> Outcome<T>,
    ): T? {
        val deferred = synchronized(lock) {
            when (val entry = entries[key]) {
                is InFlight -> entry.deferred
                is Cached -> {
                    if (!forceRefresh && clock() < entry.expiresAtMs) {
                        return entry.outcome.value
                    }
                    startLocked(key, fetch)
                }
                null -> startLocked(key, fetch)
            }
        }
        val outcome = if (deadlineMs == null) {
            deferred.await()
        } else {
            withTimeoutOrNull(deadlineMs) { deferred.await() } ?: return null
        }
        return outcome.value
    }

    /** Caller holds [lock]. */
    private fun startLocked(key: String, fetch: suspend () -> Outcome<T>): Deferred<Outcome<T>> {
        lateinit var deferred: Deferred<Outcome<T>>
        deferred = scope.async {
            val outcome: Outcome<T> = try {
                fetch()
            } catch (cancelled: CancellationException) {
                // The shared scope itself was cancelled, not a caller:
                // keep nothing, so the next ask starts clean.
                synchronized(lock) {
                    if ((entries[key] as? InFlight)?.deferred === deferred) entries.remove(key)
                }
                throw cancelled
            } catch (_: Exception) {
                Outcome(null, MissKind.NETWORK)
            }
            synchronized(lock) {
                // Only the lookup still registered for the key may store
                // its answer; a superseded one must not overwrite newer.
                if ((entries[key] as? InFlight)?.deferred === deferred) {
                    entries[key] = Cached(outcome, clock() + ttlFor(outcome))
                    pruneLocked()
                }
            }
            outcome
        }
        entries[key] = InFlight(deferred)
        pruneLocked()
        return deferred
    }

    private fun ttlFor(outcome: Outcome<T>): Long = when {
        outcome.value != null -> positiveTtlMs
        outcome.missKind == MissKind.NETWORK -> networkMissTtlMs
        else -> notFoundMissTtlMs
    }

    /** Caller holds [lock]. In-flight lookups are never dropped. */
    private fun pruneLocked() {
        if (entries.size <= maxEntries) return
        val iterator = entries.entries.iterator()
        while (entries.size > maxEntries && iterator.hasNext()) {
            if (iterator.next().value is Cached) iterator.remove()
        }
    }

    companion object {
        /** Lyrics for a recording do not change; a week, in memory only. */
        const val POSITIVE_TTL_MS = 7L * 24 * 60 * 60 * 1000

        /** A network miss is worth retrying soon. */
        const val NETWORK_MISS_TTL_MS = 2L * 60 * 1000

        /** Every provider had nothing; do not re-ask on each replay. */
        const val NOT_FOUND_MISS_TTL_MS = 10L * 60 * 1000

        const val MAX_ENTRIES = 100
    }
}

/**
 * Whether a lyrics result that arrived for [generation] may still be shown
 * when the player has moved on to [currentGeneration]. A shared lookup
 * outlives the caller that started it, so its answer can land after the
 * track changed; rendering it then would put the previous song's words
 * over the new one.
 */
fun lyricsResultIsCurrent(generation: Long, currentGeneration: Long): Boolean =
    generation == currentGeneration
