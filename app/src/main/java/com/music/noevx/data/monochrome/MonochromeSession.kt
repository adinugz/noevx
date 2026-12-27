package com.music.noevx.data.monochrome

import android.content.Context
import android.content.SharedPreferences
import com.music.noevx.auth.EncryptedPrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * The playback session Monochrome's backends now require.
 *
 * One Turnstile check on Monochrome's own challenge page is exchanged for a
 * session that lasts about twelve hours; stream URLs carry it as `?s=`, the
 * way Monochrome's web player does. The session is a bearer secret, so it
 * lives in the same encrypted store as the source configs and is never
 * logged.
 *
 * A rejected session also opens a circuit breaker: until the user runs the
 * browser check again (or the breaker lapses), the source answers as a miss
 * instead of winning the resolver race with a URL the backend will refuse.
 */
object MonochromeSession {

    /** Renew this long before the stated expiry, as the web player does. */
    private const val RENEW_MARGIN_SECS = 30 * 60L

    /** How long a rejected session keeps the source out of the walk. */
    private const val BREAKER_SECS = 30 * 60L

    private const val KEY_SESSION = "session"
    private const val KEY_EXPIRES = "expires"
    private const val KEY_BREAKER_UNTIL = "breaker_until"

    private var prefs: SharedPreferences? = null

    /** Bumped whenever the stored session changes, so the UI can re-probe. */
    private val _revision = MutableStateFlow(0)
    val revision: StateFlow<Int> = _revision

    fun init(context: Context) {
        prefs = EncryptedPrefs.open(context, "noevx_monochrome", "noevx_monochrome_plain")
    }

    private fun nowSecs(): Long = System.currentTimeMillis() / 1000

    /** The stored session while it is comfortably inside its lifetime. */
    fun freshSession(): String? {
        val p = prefs ?: return null
        val session = p.getString(KEY_SESSION, null)?.takeIf { it.isNotBlank() } ?: return null
        val expires = p.getLong(KEY_EXPIRES, 0)
        return session.takeIf { expires - RENEW_MARGIN_SECS > nowSecs() }
    }

    fun hasFreshSession(): Boolean = freshSession() != null

    /** True while a rejected session is keeping the source paused. */
    fun breakerOpen(): Boolean =
        (prefs?.getLong(KEY_BREAKER_UNTIL, 0) ?: 0) > nowSecs()

    /** Stores a session from the exchange and closes the breaker. */
    fun save(session: String, expires: Long) {
        prefs?.edit()
            ?.putString(KEY_SESSION, session)
            ?.putLong(KEY_EXPIRES, expires)
            ?.remove(KEY_BREAKER_UNTIL)
            ?.apply()
        _revision.value++
    }

    /**
     * Drops the session after the backend refused it and opens the breaker,
     * so the next tracks do not each pay for the same refusal.
     */
    fun reject() {
        prefs?.edit()
            ?.remove(KEY_SESSION)
            ?.remove(KEY_EXPIRES)
            ?.putLong(KEY_BREAKER_UNTIL, nowSecs() + BREAKER_SECS)
            ?.apply()
        _revision.value++
    }
}
