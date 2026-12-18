package com.music.noevx.data.stats

import android.content.Context
import android.content.SharedPreferences
import com.music.noevx.data.model.CommunityPlaylist
import com.music.noevx.data.model.HomeFeed
import com.music.noevx.data.model.HomeShelf
import com.music.noevx.data.model.HomeVideo
import com.music.noevx.data.model.ShelfItem
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * The home feed's last good page, kept on disk so Home can paint
 * immediately from the previous visit while the network catches up —
 * the cache-first half of the Mochy-style foundation.
 *
 * This is a separate store from [HomeMixStore]: that one keeps only the
 * day's mix roll (song ids), this one keeps the feed shelves themselves
 * (full [HomeShelf] JSON) plus the continuation token, the supplement
 * shelves, and the dedicated Recently Played shelf.
 *
 * The one rule that matters: a failed fetch must never overwrite the
 * cache with nothing. Every save below refuses an empty payload, so a
 * dead connection leaves the last good page exactly where it was.
 */
object HomeFeedCache {

    private const val FILE_NAME = "noevx_home_feed"
    private const val KEY_FEED_SHELVES = "feed_shelves"
    private const val KEY_FEED_CONTINUATION = "feed_continuation"
    private const val KEY_FEED_SAVED_AT = "feed_saved_at"
    private const val KEY_SUPPLEMENT_PREFIX = "supplement_"
    private const val KEY_RECENTLY_PLAYED = "recently_played"
    private const val KEY_COMMUNITY_PLAYLISTS = "community_playlists"
    private const val KEY_LIVE_SHOWS = "live_shows"
    private const val KEY_MUSIC_VIDEOS = "music_videos"
    private const val KEY_ALL_TIME_HITS = "all_time_hits"

    private val json = Json { ignoreUnknownKeys = true }

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext
                .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        }
    }

    /** The cached first page, or null when nothing good has been saved yet. */
    fun loadFeed(): HomeFeed? {
        val store = prefs ?: return null
        val shelves = readShelves(store, KEY_FEED_SHELVES) ?: return null
        if (shelves.isEmpty()) return null
        return HomeFeed(
            shelves = shelves,
            continuation = store.getString(KEY_FEED_CONTINUATION, null),
        )
    }

    /**
     * Saves a fetched first page. Refuses an empty shelf list, so a failed
     * or empty fetch never wipes the last good page.
     */
    fun saveFeed(feed: HomeFeed) {
        val store = prefs ?: return
        if (feed.shelves.isEmpty()) return
        store.edit()
            .putString(KEY_FEED_SHELVES, json.encodeToString(feed.shelves))
            .putString(KEY_FEED_CONTINUATION, feed.continuation)
            .putLong(KEY_FEED_SAVED_AT, System.currentTimeMillis())
            .apply()
    }

    /** The cached shelves for one supplement browse id, or null. */
    fun loadSupplement(browseId: String): List<HomeShelf>? {
        val store = prefs ?: return null
        return readShelves(store, supplementKey(browseId))?.takeIf { it.isNotEmpty() }
    }

    /** Saves one supplement's shelves. Refuses an empty list. */
    fun saveSupplement(browseId: String, shelves: List<HomeShelf>) {
        val store = prefs ?: return
        if (shelves.isEmpty()) return
        store.edit()
            .putString(supplementKey(browseId), json.encodeToString(shelves))
            .putLong(KEY_FEED_SAVED_AT, System.currentTimeMillis())
            .apply()
    }

    /** The cached dedicated Recently Played shelf, or null. */
    fun loadRecentlyPlayed(): HomeShelf? {
        val store = prefs ?: return null
        val raw = store.getString(KEY_RECENTLY_PLAYED, null) ?: return null
        return runCatching { json.decodeFromString<HomeShelf>(raw) }
            .getOrNull()?.takeIf { it.items.isNotEmpty() }
    }

    /** Saves the dedicated Recently Played shelf. Refuses an empty one. */
    fun saveRecentlyPlayed(shelf: HomeShelf) {
        val store = prefs ?: return
        if (shelf.items.isEmpty()) return
        store.edit()
            .putString(KEY_RECENTLY_PLAYED, json.encodeToString(shelf))
            .putLong(KEY_FEED_SAVED_AT, System.currentTimeMillis())
            .apply()
    }

    /**
     * The remaining home sections, each cached the same way as the feed:
     * a failed or empty fetch never overwrites the last good value. The
     * artist list is derived from the recommendation rows instead, so it
     * has no cache entry of its own.
     */
    fun loadCommunityPlaylists(): List<CommunityPlaylist>? =
        readList<CommunityPlaylist>(KEY_COMMUNITY_PLAYLISTS)?.takeIf { it.isNotEmpty() }

    fun saveCommunityPlaylists(value: List<CommunityPlaylist>) {
        if (value.isEmpty()) return
        saveList(KEY_COMMUNITY_PLAYLISTS, value)
    }

    fun loadLiveShows(): List<HomeVideo>? =
        readList<HomeVideo>(KEY_LIVE_SHOWS)?.takeIf { it.isNotEmpty() }

    fun saveLiveShows(value: List<HomeVideo>) {
        if (value.isEmpty()) return
        saveList(KEY_LIVE_SHOWS, value)
    }

    fun loadMusicVideos(): List<HomeVideo>? =
        readList<HomeVideo>(KEY_MUSIC_VIDEOS)?.takeIf { it.isNotEmpty() }

    fun saveMusicVideos(value: List<HomeVideo>) {
        if (value.isEmpty()) return
        saveList(KEY_MUSIC_VIDEOS, value)
    }

    fun loadAllTimeHits(): List<ShelfItem>? =
        readList<ShelfItem>(KEY_ALL_TIME_HITS)?.takeIf { it.isNotEmpty() }

    fun saveAllTimeHits(value: List<ShelfItem>) {
        if (value.isEmpty()) return
        saveList(KEY_ALL_TIME_HITS, value)
    }

    /** When the cache was last written, epoch millis, or 0 when never. */
    fun savedAt(): Long = prefs?.getLong(KEY_FEED_SAVED_AT, 0L) ?: 0L

    /** Drops the whole cached page (account switch / sign-out). */
    fun clear() {
        prefs?.edit()?.clear()?.apply()
    }

    private fun supplementKey(browseId: String) = KEY_SUPPLEMENT_PREFIX + browseId

    private fun readShelves(store: SharedPreferences, key: String): List<HomeShelf>? {
        val raw = store.getString(key, null) ?: return null
        return runCatching { json.decodeFromString<List<HomeShelf>>(raw) }.getOrNull()
    }

    private inline fun <reified T> readList(key: String): List<T>? {
        val store = prefs ?: return null
        val raw = store.getString(key, null) ?: return null
        return runCatching { json.decodeFromString<List<T>>(raw) }.getOrNull()
    }

    private inline fun <reified T> saveList(key: String, value: List<T>) {
        val store = prefs ?: return
        store.edit()
            .putString(key, json.encodeToString(value))
            .putLong(KEY_FEED_SAVED_AT, System.currentTimeMillis())
            .apply()
    }
}
