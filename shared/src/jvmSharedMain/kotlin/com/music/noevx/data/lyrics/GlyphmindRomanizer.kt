package com.music.noevx.data.lyrics

import com.music.noevx.data.Http
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import meow.nyx.glyphmind.DictionaryPack
import meow.nyx.glyphmind.DictionaryPacks
import meow.nyx.glyphmind.LanguageDetector
import meow.nyx.glyphmind.LyricsRomanizer as GlyphmindEngine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Request
import okhttp3.Response

/**
 * Hybrid romanization, local engine (2026-11-18).
 *
 * Glyphmind romanizes on-device: Korean, kana, Cyrillic and the other bundled
 * scripts need no download, while kanji and Mandarin need a dictionary pack
 * fetched once from the pinned GitHub release (Japanese ~14.5 MB, Mandarin
 * ~264 KB) and kept under the lyrics cache directory. It replaces the Google
 * Translate endpoint as the first attempt in [LyricsTranslation.romanize];
 * Google stays the fallback for scripts Glyphmind does not cover and for
 * packs that could not be downloaded.
 *
 * Lines the engine cannot convert come back unchanged. The caller treats an
 * all-unchanged answer as a miss, exactly like the Google path does, so a
 * missing pack degrades to the fallback instead of showing the original
 * script as if it were a romanization.
 */
object GlyphmindRomanizer {

    /** Language names exactly as Glyphmind expects them. */
    val SUPPORTED_LANGUAGES: Set<String> = setOf(
        "Japanese", "Chinese", "Korean", "Arabic", "Hindi", "Punjabi", "Thai",
        "Russian", "Ukrainian", "Serbian", "Bulgarian", "Belarusian", "Kyrgyz", "Macedonian",
    )

    // Dictionary downloads are large (Japanese ~14.5 MB) and slow; the lyrics
    // client's 12 s call timeout is too short for them.
    private val downloadClient by lazy {
        Http.client.newBuilder()
            .callTimeout(60, TimeUnit.SECONDS)
            .connectTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    @Volatile
    private var engine: GlyphmindEngine? = null

    @Volatile
    private var engineDirectory: String? = null

    private fun engine(): GlyphmindEngine? {
        val root = LyricsTranslation.cacheDir ?: return null
        val directory = File(root, "glyphmind").absolutePath
        val cached = engine
        if (cached != null && engineDirectory == directory) return cached
        return GlyphmindEngine(DictionaryPacks(directory, ::fetchPack)).also {
            engine = it
            engineDirectory = directory
        }
    }

    /**
     * Romanizes every line with the local engine. Returns the romanized lines
     * with the detected source language, or null when there is no cache
     * directory yet or the engine itself throws. A failed dictionary download
     * is not fatal here: kana and the bundled scripts still convert, and
     * kanji/Mandarin without their pack come back unchanged for the caller
     * to catch.
     */
    suspend fun romanizeLines(fullText: String, lines: List<String>): Pair<List<String>, String>? =
        // The dictionary step runs on the caller's thread: preparing it
        // downloads, reads and parses the Japanese pack (~14.5 MB) inline,
        // which froze the UI into an ANR the first time a Japanese song was
        // romanized (2026-11-19, round 4). The per-line romanize call already
        // switches to Default itself; this moves the whole preparation,
        // including the parse and the language detection, off the main thread
        // with it. The UI stays on its Loading state while this runs.
        withContext(Dispatchers.Default) {
            val engine = engine() ?: return@withContext null
            try {
                runCatching { engine.prepareDictionariesIfNeeded(fullText, SUPPORTED_LANGUAGES) }
                val romanized = lines.map { line ->
                    engine.romanize(fullText, line, SUPPORTED_LANGUAGES, cyrillicByLine = false) ?: line
                }
                val language = LanguageDetector.detect(fullText).language
                    .takeIf { it != "unknown" }.orEmpty()
                romanized to language
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        }

    private suspend fun fetchPack(pack: DictionaryPack): ByteArray =
        suspendCancellableCoroutine { continuation ->
            val request = Request.Builder()
                .url(pack.url)
                .header("User-Agent", "Noevx/1.7.1")
                .build()
            val call = downloadClient.newCall(request)
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, error: IOException) {
                    if (continuation.isActive) continuation.resumeWithException(error)
                }

                override fun onResponse(call: Call, response: Response) {
                    response.use {
                        if (!continuation.isActive) return
                        runCatching {
                            check(it.isSuccessful) { "Dictionary download HTTP ${it.code}" }
                            val body = checkNotNull(it.body) { "Dictionary download empty body" }
                            val bytes = body.bytes()
                            check(bytes.size.toLong() <= pack.size) { "Dictionary exceeds pinned size" }
                            bytes
                        }.onSuccess { bytes ->
                            continuation.resume(bytes)
                        }.onFailure { error ->
                            continuation.resumeWithException(error)
                        }
                    }
                }
            })
        }
}
