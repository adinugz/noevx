package com.music.noevx.data.listentogether

import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Relays a party-chat notification tap from MainActivity to Compose. */
object PartyChatLink {

    const val ACTION_OPEN = "com.music.noevx.OPEN_PARTY_CHAT"

    private const val EXTRA_CONSUMED = "noevx.partyChatConsumed"

    private val _pending = MutableStateFlow(false)
    val pending: StateFlow<Boolean> = _pending.asStateFlow()

    /** Reads a tap from a cold launch or a new intent on the existing task. */
    fun consume(intent: Intent?): Boolean {
        if (
            intent == null || intent.action != ACTION_OPEN ||
            intent.getBooleanExtra(EXTRA_CONSUMED, false)
        ) return false
        intent.putExtra(EXTRA_CONSUMED, true)
        _pending.value = true
        return true
    }

    fun handled() {
        _pending.value = false
    }
}
