package com.music.noevx.data.lyrics

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl

/** Line-synced community LRC scraped from Megalobiz. */
object Megalobiz {
    private const val BASE = "https://www.megalobiz.com"

    suspend fun lyrics(title: String, artist: String): List<LyricLine>? = withContext(Dispatchers.IO) {
        val search = "$BASE/searchall".toHttpUrl().newBuilder()
            .addQueryParameter("qry", "$artist $title".trim()).build()
        val results = lyricsGet(search.toString()) ?: return@withContext null
        val path = verifiedLrcPath(results, title, artist) ?: return@withContext null
        val page = lyricsGet(BASE + path.replace("&amp;", "&")) ?: return@withContext null
        val raw = LRC_BODY.find(page)?.groupValues?.get(1) ?: return@withContext null
        val lrc = raw.replace(Regex("""(?i)<br\s*/?>"""), "\n")
            .replace(Regex("""<[^>]+>"""), "")
            .let(EnhancedLrc::decodeEntities)
        LrcLib.parseLrc(lrc).takeIf { lines -> lines.any { it.text.isNotBlank() } }
    }


    /**
     * The first download link on the search page is not necessarily this
     * song — Megalobiz ranks by its own relevance and neighbours by the same
     * artist come first often enough. A link is only taken when the text
     * around it (its slug, its anchor, and the result snippet) carries the
     * title and, when known, the artist. No verified link, no lyrics:
     * another song's LRC is worse than none.
     */
    fun verifiedLrcPath(html: String, title: String, artist: String): String? {
        val titleTokens = significantTokens(title)
        if (titleTokens.isEmpty()) return null
        val artistTokens = significantTokens(artist)
        var previousEnd = 0
        for (match in LRC_LINK.findAll(html)) {
            // Only the text leading up to this link belongs to its result;
            // a symmetric window would borrow the next result's title and
            // verify the wrong song.
            val from = maxOf(previousEnd, match.range.first - SNIPPET_CHARS)
            val anchor = ANCHOR_TEXT.find(html, match.range.last)?.groupValues?.get(1).orEmpty()
            val context = normalize(
                html.substring(from, match.range.last + 1) + " " + match.groupValues[1] + " " + anchor,
            )
            val words = context.split(' ').toSet()
            if (titleTokens.all { it in words } &&
                (artistTokens.isEmpty() || artistTokens.any { it in words })
            ) {
                return match.groupValues[1]
            }
            previousEnd = match.range.last + 1
        }
        return null
    }

    private fun significantTokens(value: String): Set<String> =
        normalize(value).split(' ').filter { it.length > 2 }.toSet()
            .ifEmpty { normalize(value).split(' ').filter { it.isNotBlank() }.toSet() }

    private fun normalize(value: String): String = value.lowercase()
        .replace(Regex("""&[a-z]+;"""), " ")
        .replace(Regex("""[^\p{L}\p{N}]+"""), " ")
        .trim()

    private const val SNIPPET_CHARS = 400
    private val ANCHOR_TEXT = Regex(""">([^<]{0,200})</a>""", RegexOption.IGNORE_CASE)

    private val LRC_LINK = Regex("""href=[\"'](/lrc/maker/download/[^\"']+)[\"']""", RegexOption.IGNORE_CASE)
    private val LRC_BODY = Regex(
        """id=[\"']lrc_[^\"']*_details[\"'][^>]*>(.*?)</span>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
    )
}
