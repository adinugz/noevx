package com.music.noevx.data.podcast

import android.content.Context
import android.content.SharedPreferences
import com.music.noevx.data.model.PodcastEpisode
import com.music.noevx.data.model.PodcastShelf
import com.music.noevx.data.model.PodcastShow
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.ZoneId

/** One episode's resume point, with enough of the episode to redraw it. */
@Serializable
data class PodcastResume(
    val episode: PodcastEpisode,
    val show: PodcastShow?,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAtMs: Long,
)

/**
 * Podcast cache and resume points, following the [com.music.noevx.data.stats.HomeFeedCache]
 * pattern: SharedPreferences plus JSON, and a failed fetch never overwrites
 * the last good page with nothing.
 */
object PodcastStore {

    private const val FILE_NAME = "noevx_podcasts"
    private const val KEY_YOUTUBE_SHELVES = "youtube_shelves"
    private const val KEY_YOUTUBE_SAVED_AT = "youtube_saved_at"
    private const val KEY_RSS_SHOWS = "rss_shows"
    private const val KEY_RSS_SAVED_AT = "rss_saved_at"
    private const val KEY_RESUMES = "resumes"
    private const val KEY_WORKER_SHELVES = "worker_shelves"
    private const val KEY_WORKER_SAVED_AT = "worker_saved_at"
    /**
     * Daily rhythm (Nhoe, 2026-12-17): worker shelves are fresh for one
     * Asia/Jakarta calendar day, matching the worker's own daily
     * catalogue. A new day fetches again; pull-refresh always forces.
     */
    private val JAKARTA: ZoneId = ZoneId.of("Asia/Jakarta")
    private const val KEY_BACKUP_SHELVES = "backup_shelves"
    private const val KEY_BACKUP_SAVED_AT = "backup_saved_at"
    const val BACKUP_MAX_AGE_MS = 24L * 60 * 60 * 1000
    private const val MAX_RESUMES = 50
    private const val MAX_SHELF_ITEMS = 24
    private const val MAX_RSS_SHOWS = 50

    private val json = Json { ignoreUnknownKeys = true }
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext
                .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        }
    }

    fun loadYouTubeShelves(): List<PodcastShelf>? = read(KEY_YOUTUBE_SHELVES)
    fun youTubeSavedAtMs(): Long = prefs?.getLong(KEY_YOUTUBE_SAVED_AT, 0L) ?: 0L

    fun saveYouTubeShelves(shelves: List<PodcastShelf>) {
        if (shelves.isEmpty()) return
        // Trim before it lands on disk: the tab paints at most a grid and
        // a short episode list per shelf, so the cache holds that much
        // and no more. Reading it back stays instant on a kentang phone.
        val trimmed = shelves.map { shelf ->
            shelf.copy(
                shows = shelf.shows.distinctBy { it.id }.take(MAX_SHELF_ITEMS),
                episodes = shelf.episodes.distinctBy { it.id }.take(MAX_SHELF_ITEMS),
            )
        }.filter { it.shows.isNotEmpty() || it.episodes.isNotEmpty() }
        if (trimmed.isEmpty()) return
        write(KEY_YOUTUBE_SHELVES, trimmed)
        prefs?.edit()?.putLong(KEY_YOUTUBE_SAVED_AT, System.currentTimeMillis())?.apply()
    }

    /**
     * Worker catalogue cache, kept apart from the browse cache: the two
     * sources fail independently and neither may overwrite the other's
     * last good page. Any age paints (stale beats melompong); the
     * timestamp only tells the tab whether a refetch is due.
     */
    fun loadWorkerShelves(): List<PodcastShelf>? =
        read<List<PodcastShelf>>(KEY_WORKER_SHELVES)
            ?.takeIf { it.isNotEmpty() }

    fun workerSavedAtMs(): Long =
        prefs?.getLong(KEY_WORKER_SAVED_AT, 0L) ?: 0L

    fun workerCacheFresh(nowMs: Long = System.currentTimeMillis()): Boolean =
        isSameJakartaDay(workerSavedAtMs(), nowMs)

    /** Same Asia/Jakarta calendar day, however many hours apart. */
    fun isSameJakartaDay(firstMs: Long, secondMs: Long): Boolean {
        if (firstMs == 0L || secondMs == 0L) return false
        val first = Instant.ofEpochMilli(firstMs).atZone(JAKARTA).toLocalDate()
        val second = Instant.ofEpochMilli(secondMs).atZone(JAKARTA).toLocalDate()
        return first == second
    }

    fun saveWorkerShelves(shelves: List<PodcastShelf>) {
        if (shelves.isEmpty()) return
        val trimmed = shelves.map { shelf ->
            shelf.copy(
                shows = shelf.shows.distinctBy { it.id }.take(MAX_SHELF_ITEMS),
                episodes = shelf.episodes.distinctBy { it.id }.take(MAX_SHELF_ITEMS),
            )
        }.filter { it.shows.isNotEmpty() || it.episodes.isNotEmpty() }
        if (trimmed.isEmpty()) return
        write(KEY_WORKER_SHELVES, trimmed)
        prefs?.edit()?.putLong(KEY_WORKER_SAVED_AT, System.currentTimeMillis())?.apply()
    }

    /** Backup catalogue (Apple-seeded), fresh for [BACKUP_MAX_AGE_MS]. */
    fun loadBackupShelves(): List<PodcastShelf>? {
        val savedAt = prefs?.getLong(KEY_BACKUP_SAVED_AT, 0L) ?: 0L
        if (savedAt == 0L ||
            System.currentTimeMillis() - savedAt > BACKUP_MAX_AGE_MS
        ) return null
        return read<List<PodcastShelf>>(KEY_BACKUP_SHELVES)
            ?.takeIf { it.isNotEmpty() }
    }

    fun saveBackupShelves(shelves: List<PodcastShelf>) {
        if (shelves.isEmpty()) return
        write(KEY_BACKUP_SHELVES, shelves)
        prefs?.edit()?.putLong(KEY_BACKUP_SAVED_AT, System.currentTimeMillis())?.apply()
    }

    fun loadRssShows(): List<PodcastShow>? = read(KEY_RSS_SHOWS)
    fun rssSavedAtMs(): Long = prefs?.getLong(KEY_RSS_SAVED_AT, 0L) ?: 0L

    fun saveRssShows(shows: List<PodcastShow>) {
        if (shows.isEmpty()) return
        write(KEY_RSS_SHOWS, shows.distinctBy { it.id }.take(MAX_RSS_SHOWS))
        prefs?.edit()?.putLong(KEY_RSS_SAVED_AT, System.currentTimeMillis())?.apply()
    }

    /** Resume points, most recently listened first. */
    fun loadResumes(): List<PodcastResume> =
        read<List<PodcastResume>>(KEY_RESUMES).orEmpty()
            .sortedByDescending { it.updatedAtMs }

    fun resumeFor(episodeId: String): PodcastResume? =
        loadResumes().firstOrNull { it.episode.id == episodeId }

    /**
     * Records where an episode was left. A position in the first seconds
     * or past 95% is not a resume point — it is a fresh start or a finish —
     * so those clear the entry instead of storing it.
     */
    fun saveResume(
        episode: PodcastEpisode,
        show: PodcastShow?,
        positionMs: Long,
        durationMs: Long,
    ) {
        val current = loadResumes().filter { it.episode.id != episode.id }
        val finished = durationMs > 0 && positionMs >= durationMs * 95 / 100
        val next = if (positionMs < 10_000L || finished) {
            current
        } else {
            listOf(
                PodcastResume(
                    episode = episode,
                    show = show,
                    positionMs = positionMs,
                    durationMs = durationMs,
                    updatedAtMs = System.currentTimeMillis(),
                ),
            ) + current
        }
        write(KEY_RESUMES, next.take(MAX_RESUMES))
    }

    fun clearResume(episodeId: String) {
        write(KEY_RESUMES, loadResumes().filter { it.episode.id != episodeId })
    }

    private inline fun <reified T> read(key: String): T? {
        val raw = prefs?.getString(key, null) ?: return null
        return runCatching { json.decodeFromString<T>(raw) }.getOrNull()
    }

    private inline fun <reified T> write(key: String, value: T) {
        val store = prefs ?: return
        runCatching {
            store.edit().putString(key, json.encodeToString(value)).apply()
        }
    }
}
