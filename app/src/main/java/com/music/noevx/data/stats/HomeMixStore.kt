package com.music.noevx.data.stats

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

/**
 * The home mixes' current roll, kept on disk so a day shows one roll.
 *
 * [HomeMixEngine] deals a mix from a seeded lottery; without this store
 * every rebuild — relaunch, pull-to-refresh, the library landing — would
 * re-deal, and "the Daily Mix" would change under the listener between
 * visits on the same day. What is saved is only song ids (the caller maps
 * them back to the pool's own song objects, so artwork and titles never
 * go stale here), the day the roll belongs to, the seed that dealt it,
 * and the roll it replaced: those replaced ids are the next draw's
 * cooldown set, so a new roll turns over instead of re-dealing the last.
 */
object HomeMixStore {

    /** One persisted roll of both mixes. */
    data class SavedRoll(
        /** The day the roll was dealt, `LocalDate.toString()` form. */
        val date: String,
        /** The seed the lottery was dealt with. */
        val seed: Long,
        val dailyIds: List<String>,
        val yoursIds: List<String>,
        /** The Daily Mix roll this one replaced — the next draw's cooldown. */
        val previousDailyIds: List<String>,
        /** The Your Mix roll this one replaced. */
        val previousYoursIds: List<String>,
    )

    private const val FILE_NAME = "noevx_home_mixes"
    private const val KEY_DATE = "date"
    private const val KEY_SEED = "seed"
    private const val KEY_DAILY = "daily_ids"
    private const val KEY_YOURS = "yours_ids"
    private const val KEY_PREVIOUS_DAILY = "previous_daily_ids"
    private const val KEY_PREVIOUS_YOURS = "previous_yours_ids"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext
                .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        }
    }

    /** The saved roll, or null before the first one has been dealt. */
    fun load(): SavedRoll? {
        val store = prefs ?: return null
        val date = store.getString(KEY_DATE, null) ?: return null
        return SavedRoll(
            date = date,
            seed = store.getLong(KEY_SEED, 0L),
            dailyIds = readIds(store, KEY_DAILY),
            yoursIds = readIds(store, KEY_YOURS),
            previousDailyIds = readIds(store, KEY_PREVIOUS_DAILY),
            previousYoursIds = readIds(store, KEY_PREVIOUS_YOURS),
        )
    }

    fun save(roll: SavedRoll) {
        val store = prefs ?: return
        store.edit()
            .putString(KEY_DATE, roll.date)
            .putLong(KEY_SEED, roll.seed)
            .putString(KEY_DAILY, writeIds(roll.dailyIds))
            .putString(KEY_YOURS, writeIds(roll.yoursIds))
            .putString(KEY_PREVIOUS_DAILY, writeIds(roll.previousDailyIds))
            .putString(KEY_PREVIOUS_YOURS, writeIds(roll.previousYoursIds))
            .apply()
    }

    private fun readIds(store: SharedPreferences, key: String): List<String> {
        val raw = store.getString(key, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { index -> array.optString(index) }
                .filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    private fun writeIds(ids: List<String>): String {
        val array = JSONArray()
        ids.forEach { array.put(it) }
        return array.toString()
    }
}
