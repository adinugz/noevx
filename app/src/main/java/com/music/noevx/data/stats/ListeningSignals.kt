package com.music.noevx.data.stats

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Listening behaviour as a refresh signal, and as the recommender's memory
 * of what to keep out of its rows — the Mochy `ListeningSignals` idea in
 * Noevx's shape.
 *
 * A **skip** is a track left within its first thirty seconds AND
 * before half its duration — the listener moved on before it had a
 * chance. The half-duration half matters for short tracks: leaving a
 * 40-second song at second 25 is most of the song, not a skip. A
 * **finished** play is a track that ran to its end after at least
 * thirty seconds of listening.
 *
 * [PlaybackTracker] records the events; [MainViewModel] reads the
 * counts and decides when they are worth a refresh. Counts reset when
 * a refresh consumes them, so the same two skips cannot keep
 * re-triggering one.
 *
 * The skips themselves are a different lifetime from the counts: the
 * newest 200 are kept across launches (SharedPreferences, fourteen
 * days), so a song skipped last week stays out of recommendations and
 * an artist skipped three times sits out too — Mochy's rule, with
 * Noevx's own skip definition. Only the video id is kept; the artist
 * is resolved from the listening history when the recommender reads
 * them, because [PlaybackTracker] only ever knows the outgoing track's
 * id. [reset] touches the counters only, never this list.
 */
object ListeningSignals {

    /** A track left within this many seconds counts as a skip. */
    const val SKIP_WITHIN_SECONDS = 30L

    /** A track that ran at least this long before ending counts as finished. */
    const val FINISHED_AFTER_SECONDS = 30L

    /**
     * Whether leaving at [positionSeconds] of a [durationSeconds] track
     * counts as a skip: inside the first thirty seconds and before the
     * halfway mark. An unknown duration (0) keeps the old thirty-second
     * rule on its own.
     */
    fun isSkip(positionSeconds: Long, durationSeconds: Long): Boolean =
        positionSeconds < SKIP_WITHIN_SECONDS &&
            (durationSeconds <= 0 || positionSeconds * 2 < durationSeconds)

    /** One skipped track, as the recommender remembers it. */
    @Serializable
    data class Skip(val songId: String, val at: Long)

    private const val PREFS = "listening_signals"
    private const val KEY_SKIPS = "skips"

    /** Newest skips kept, so a skipped song stays out of recommendations. */
    private const val MAX_SKIPS = 200

    private val json = Json { ignoreUnknownKeys = true }

    private var prefs: SharedPreferences? = null

    /** Skips in the order they happened; persisted the same way. */
    private val skipLog: ArrayDeque<Skip> = ArrayDeque()

    private val _skips = MutableStateFlow(0)
    val skips: StateFlow<Int> = _skips.asStateFlow()

    private val _finished = MutableStateFlow(0)
    val finished: StateFlow<Int> = _finished.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val saved = runCatching {
            json.decodeFromString<List<Skip>>(prefs?.getString(KEY_SKIPS, null) ?: "[]")
        }.getOrDefault(emptyList())
        synchronized(skipLog) {
            skipLog.clear()
            skipLog.addAll(saved.takeLast(MAX_SKIPS))
        }
    }

    fun recordSkip(videoId: String) {
        _skips.value++
        if (videoId.isBlank()) return
        synchronized(skipLog) {
            skipLog.addLast(Skip(videoId, System.currentTimeMillis()))
            while (skipLog.size > MAX_SKIPS) skipLog.removeFirst()
            prefs?.edit()?.putString(KEY_SKIPS, json.encodeToString(skipLog.toList()))?.apply()
        }
    }

    /** Skips from the last [days] days, oldest first. */
    fun recentSkips(days: Int = 14): List<Skip> {
        val since = System.currentTimeMillis() - 86_400_000L * days
        return synchronized(skipLog) { skipLog.filter { it.at >= since } }
    }

    fun recordFinished() {
        _finished.value++
    }

    fun reset() {
        _skips.value = 0
        _finished.value = 0
    }
}
