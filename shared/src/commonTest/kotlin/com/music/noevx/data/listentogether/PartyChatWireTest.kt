package com.music.noevx.data.listentogether

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/**
 * The chat wire shapes, exactly as the party room sends them.
 *
 * Chat is a server extension the original protocol never had, so these are
 * the contract the client is coded against: a live `chat` frame (decoded
 * whole, `type` and all), the `chat` history array inside a `welcome`, a
 * system entry, and the per-member reactions map a message carries.
 */
class PartyChatWireTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun aLiveChatFrameDecodesWithItsTypeUnread() {
        val frame = """
            {"type":"chat","id":3,"memberId":"m1","displayName":"Alice",
             "text":"Halo 🎵","serverMs":1792685606090}
        """.trimIndent()
        val message = json.decodeFromString(PartyChatMessage.serializer(), frame)
        assertEquals(3L, message.id)
        assertEquals("Alice", message.displayName)
        assertEquals("Halo 🎵", message.text)
        assertEquals(false, message.system)
        assertEquals(1792685606090L, message.serverMs)
    }

    @Test
    fun welcomeHistoryDecodesMessagesSystemEntriesAndReactions() {
        val history = """
            [
              {"id":1,"system":true,"kind":"join","memberId":"m1","displayName":"Alice","serverMs":1000},
              {"id":2,"memberId":"m1","displayName":"Alice","text":"hi","serverMs":2000,
               "reactions":{"m2":"🔥"}},
              {"id":3,"system":true,"kind":"track","memberId":"m2","displayName":"Bob",
               "title":"Lagu","artist":"Artis","serverMs":3000}
            ]
        """.trimIndent()
        val messages = json.decodeFromString(ListSerializer(PartyChatMessage.serializer()), history)
        assertEquals(3, messages.size)
        assertTrue(messages[0].system)
        assertEquals("join", messages[0].kind)
        assertEquals("", messages[0].text)
        assertEquals(mapOf("m2" to "🔥"), messages[1].reactions)
        assertEquals("track", messages[2].kind)
        assertEquals("Lagu", messages[2].title)
        assertEquals("Artis", messages[2].artist)
        assertNull(messages[1].kind)
    }
}
