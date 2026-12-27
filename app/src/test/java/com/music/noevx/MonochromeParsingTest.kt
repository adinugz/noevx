package com.music.noevx

import com.music.noevx.data.monochrome.MonochromeService
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Parsing smoke tests against the official Monochrome API shape
 * (`GET /search/tracks` → `{tracks[]}`, captured live 2026-10-19, inlined so
 * the test needs no network).
 */
class MonochromeParsingTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    // Two real rows, trimmed to the fields the parser reads.
    private val sample = """
        {
          "tracks": [
            {
              "id": "154049681742106624",
              "trackId": "154049681742106624",
              "title": "Creep",
              "artistIds": ["152523067401179136"],
              "artistNames": ["Radiohead"],
              "releaseId": "154041929472937984",
              "artwork": "https://tracks.monochrome.st/proxy/mi/154041929472937984-1A01.jpg",
              "explicit": true,
              "playable": true,
              "duration": 238640,
              "isrc": "GBAYE9200070"
            },
            {
              "id": "229213173650337792",
              "title": "Creep (Radio Version)",
              "artistNames": ["Done Again"],
              "artwork": "https://tracks.monochrome.st/proxy/mi/182317252306337792-1A01.jpg",
              "explicit": false,
              "playable": true,
              "duration": 234565,
              "isrc": "USK4W0713922"
            },
            {
              "id": "999",
              "title": "Unplayable",
              "artistNames": ["Nobody"],
              "explicit": false,
              "playable": false,
              "duration": 200000
            }
          ]
        }
    """.trimIndent()

    private fun items() =
        json.parseToJsonElement(sample).jsonObject["tracks"]!!
            .jsonArray

    @Test
    fun `search rows parse to tracks, unplayable skipped`() {
        val tracks = items().mapNotNull {
            MonochromeService.parseTrack(it.jsonObject)
        }

        assertEquals(2, tracks.size)
        val radiohead = tracks[0]
        assertEquals("154049681742106624", radiohead.id)
        assertEquals("Creep", radiohead.title)
        assertEquals("Radiohead", radiohead.artist)
        assertEquals(
            "https://tracks.monochrome.st/proxy/mi/154041929472937984-1A01.jpg",
            radiohead.artwork,
        )
        assertEquals(238, radiohead.durationSec)
        assertTrue(radiohead.isExplicit)

        val doneAgain = tracks[1]
        assertEquals("229213173650337792", doneAgain.id)
        assertEquals("Done Again", doneAgain.artist)
        assertEquals(234, doneAgain.durationSec)
    }

    @Test
    fun `malformed rows are dropped, not crashed on`() {
        val bad = json.parseToJsonElement("""{"title": 42, "artistNames": {}}""").jsonObject
        assertNull(MonochromeService.parseTrack(bad))
        val noId = json.parseToJsonElement("""{"title": "x"}""").jsonObject
        assertNull(MonochromeService.parseTrack(noId))
        val noTitle = json.parseToJsonElement("""{"id": "1"}""").jsonObject
        assertNull(MonochromeService.parseTrack(noTitle))
    }

    @Test
    fun `stream url is the track endpoint`() {
        assertEquals(
            "https://apiv2.monochrome.st/default/track/154049681742106624?s=session",
            MonochromeService.streamUrl("154049681742106624", "session"),
        )
    }
}
