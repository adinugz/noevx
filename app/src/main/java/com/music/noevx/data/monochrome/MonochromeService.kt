package com.music.noevx.data.monochrome

import com.music.noevx.data.TrackLog
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.longOrNull

private const val TAG = "Noevx"

/** A track from the official Monochrome API, with the fields playback needs. */
data class MonoTrack(
    /** Monochrome's own ID (e.g. "154049681742106624") — not a TIDAL id. */
    val id: String,
    val title: String,
    /** artistNames joined; "Unknown Artist" when the backend sends none. */
    val artist: String,
    /** Full artwork URL, or null. */
    val artwork: String?,
    /** duration ms / 1000; null when the backend omits it. */
    val durationSec: Int?,
    val isExplicit: Boolean,
)

/**
 * The official Monochrome API (https://tracks.monochrome.st). No auth.
 *
 * Search is `GET /search/tracks?q=…` → `{tracks[]}` with `id`, `title`,
 * `artistNames[]`, `duration` in ms, `explicit`, `playable`, `artwork` (full
 * URL) and `isrc`. Streaming is `GET /track/{id}`, which serves the 16-bit
 * FLAC file directly — the ID addresses the file, so there is no second
 * lookup and no auth header.
 *
 * 5xx/429/timeouts retry with 1s/2s/4s backoff; 4xx fails fast. Every
 * response is parsed defensively: a backend that changed shape is a miss,
 * never a crash.
 */
object MonochromeService {

    private const val BASE = "https://tracks.monochrome.st"

    /** A stated duration below this is a 30s preview, not the track. */
    const val MIN_REAL_DURATION_SEC = 45

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val client by lazy {
        HttpClient(OkHttp) {
            install(HttpTimeout) {
                requestTimeoutMillis = 15_000
                connectTimeoutMillis = 5_000
                socketTimeoutMillis = 12_000
            }
            expectSuccess = false
        }
    }

    /**
     * Tracks matching [query] from the official API.
     *
     * Entries with `playable == false` are skipped. An empty list is an
     * answer (or an exhausted retry budget), never an error.
     */
    suspend fun search(query: String, limit: Int): List<MonoTrack> {
        val resp = getWithRetry("$BASE/search/tracks", mapOf("q" to query)) ?: return emptyList()
        val root = resp.jsonObject() ?: return emptyList()
        val tracks = root["tracks"] as? JsonArray ?: return emptyList()
        return tracks
            .take(limit * 2) // parse a few extra; malformed rows are dropped below
            .mapNotNull { (it as? JsonObject)?.let(::parseTrack) }
            .take(limit)
    }

    /**
     * The FLAC file URL for [id]. No lookup, no auth — the track endpoint
     * serves the bytes directly.
     */
    fun streamUrl(id: String): String = "$BASE/track/$id"

    internal fun parseTrack(item: JsonObject): MonoTrack? {
        val id = item.stringAt("id") ?: return null
        if ((item["playable"] as? JsonPrimitive)?.booleanOrNull == false) return null
        val title = item.stringAt("title") ?: return null
        val artistNames = (item["artistNames"] as? JsonArray)
            ?.mapNotNull { (it as? JsonPrimitive)?.content?.takeIf { s -> s.isNotBlank() } }
        val artist = artistNames?.takeIf { it.isNotEmpty() }?.joinToString(", ")
            ?: "Unknown Artist"
        val durationMs = (item["duration"] as? JsonPrimitive)?.longOrNull
        return MonoTrack(
            id = id,
            title = title,
            artist = artist,
            artwork = item.stringAt("artwork"),
            durationSec = durationMs?.let { (it / 1000).toInt() },
            isExplicit = (item["explicit"] as? JsonPrimitive)?.booleanOrNull ?: false,
        )
    }

    /**
     * GET with 1s/2s/4s backoff on 5xx, 429 and timeouts/IO failures.
     * Returns null on 4xx (fail fast) or when the retry budget is spent.
     */
    private suspend fun getWithRetry(url: String, params: Map<String, String>): HttpResponse? {
        var backoffMs = 1000L
        for (attempt in 0..3) {
            val resp = runCatching {
                client.get(url) { params.forEach { (k, v) -> parameter(k, v) } }
            }.getOrNull()
            if (resp == null) {
                // Timeout / connect failure — retryable.
                if (attempt < 3) {
                    TrackLog.w(TAG, "  ✗ Monochrome $url timed out, retrying in ${backoffMs}ms")
                    delay(backoffMs)
                    backoffMs *= 2
                    continue
                }
                return null
            }
            if (resp.status.isSuccess()) return resp
            if (resp.status.value == 429 || resp.status.value >= 500) {
                if (attempt < 3) {
                    TrackLog.w(TAG, "  ✗ Monochrome $url -> ${resp.status}, retrying in ${backoffMs}ms")
                    delay(backoffMs)
                    backoffMs *= 2
                    continue
                }
                TrackLog.w(TAG, "  ✗ Monochrome $url -> ${resp.status} (retries spent)")
                return null
            }
            // 4xx — fail fast.
            TrackLog.w(TAG, "  ✗ Monochrome $url -> ${resp.status} (fail fast)")
            return null
        }
        return null
    }

    // ── Defensive JSON helpers ──────────────────────────────────────────

    private suspend fun HttpResponse.jsonObject(): JsonObject? =
        runCatching { json.parseToJsonElement(bodyAsText()) as? JsonObject }.getOrNull()

    /** The string at [key], or null when it is missing, blank or not a string. */
    private fun JsonObject.stringAt(key: String): String? =
        (get(key) as? JsonPrimitive)?.content?.takeIf { it.isNotBlank() }
}
