package com.music.noevx.data.podcast

import com.music.noevx.data.Http
import com.music.noevx.data.model.PODCAST_RSS_PREFIX
import com.music.noevx.data.model.PodcastEpisode
import com.music.noevx.data.model.PodcastShow
import com.music.noevx.data.model.PodcastShowPage
import com.music.noevx.data.model.PodcastSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Request
import org.w3c.dom.Element
import java.io.StringReader
import java.net.URLEncoder
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.xml.sax.InputSource

/**
 * The RSS half of the podcast hybrid: Apple discovery plus open feeds.
 *
 * Discovery is layered because each Apple surface fails on its own some
 * days: Marketing Tools Top Shows first, then the legacy iTunes chart
 * JSON with a batch lookup for feed URLs, then iTunes search over a few
 * Indonesian terms. Every layer returns shows that carry a real RSS
 * [PodcastShow.feedUrl]; a show without one cannot be played here and is
 * dropped rather than shown as a dead card.
 *
 * Episodes stream straight from the feed enclosure — the probe proved
 * Range/206 on the live feeds, so the existing player seeks natively.
 */
object RssPodcastRepository {

    private val json = Json { ignoreUnknownKeys = true }

    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36"

    /** Top shows for Indonesia, best layer that answers. */
    suspend fun topShows(limit: Int = 25): Result<List<PodcastShow>> = call {
        marketingToolsTop(limit).takeIf { it.isNotEmpty() }
            ?: legacyTop(limit).takeIf { it.isNotEmpty() }
            ?: curatedSearch()
    }

    /**
     * Apple Top Shows Indonesia names in chart order, for seeding the
     * YouTube backup catalogue. Names only: the chart JSON is one small
     * request, and a seed needs no feed URL. Falls back to the layered
     * [topShows] titles when the chart surface is down.
     */
    suspend fun topShowNames(limit: Int = 25): List<String> = call {
        val chart = runCatching {
            val body = get(
                "https://rss.marketingtools.apple.com/api/v2/id/podcasts/top/$limit/podcasts.json",
            )
            json.parseToJsonElement(body).jsonObject["feed"]?.jsonObject
                ?.get("results")?.jsonArray.orEmpty()
                .mapNotNull {
                    it.jsonObject["name"]?.jsonPrimitive?.contentOrNull
                        ?.takeIf { name -> name.isNotBlank() }
                }
        }.getOrDefault(emptyList())
        chart.ifEmpty { topShows(limit).getOrNull().orEmpty().map { it.title } }
            .distinctBy { it.lowercase(Locale.ROOT) }
            .take(limit)
    }.getOrDefault(emptyList())

    /** Shows matching [term] on iTunes (Indonesia), feed-carrying only. */
    suspend fun searchShows(term: String, limit: Int = 25): Result<List<PodcastShow>> = call {
        itunesSearch(term, limit)
    }

    /**
     * One page of a show's episodes, newest first as the feed states them.
     *
     * Feeds run to megabytes and thousands of items, so the whole feed is
     * parsed once and only [limit] rows from [offset] are handed out; the
     * caller pages with a growing offset. The show copy returned carries
     * the feed's real last-episode date and count, which is what the
     * sleeping label reads.
     */
    suspend fun showPage(
        show: PodcastShow,
        offset: Int = 0,
        limit: Int = 30,
    ): Result<PodcastShowPage> = call {
        val feedUrl = requireNotNull(show.feedUrl) { "RSS show without a feed" }
        val parsed = parseFeed(get(feedUrl), show)
        val page = parsed.episodes.drop(offset).take(limit)
        PodcastShowPage(
            show = parsed.show,
            episodes = page,
            continuation = if (offset + page.size < parsed.episodes.size) {
                (offset + page.size).toString()
            } else null,
            totalEpisodes = parsed.episodes.size,
        )
    }

    // ---- Discovery layers ---------------------------------------------------

    private suspend fun marketingToolsTop(limit: Int): List<PodcastShow> = runCatching {
        val body = get(
            "https://rss.marketingtools.apple.com/api/v2/id/podcasts/top/$limit/podcasts.json",
        )
        val results = json.parseToJsonElement(body).jsonObject["feed"]?.jsonObject
            ?.get("results")?.jsonArray.orEmpty()
        val ids = results.mapNotNull { it.jsonObject["id"]?.jsonPrimitive?.contentOrNull }
        if (ids.isEmpty()) return emptyList()
        // The chart names shows but carries no feed URL; one batch lookup
        // fills feed, artwork and genre for all of them.
        val lookedUp = lookup(ids).associateBy { it.browseId }
        results.mapNotNull { entry ->
            val obj = entry.jsonObject
            val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            lookedUp[id] ?: return@mapNotNull null
        }
    }.getOrDefault(emptyList())

    private suspend fun legacyTop(limit: Int): List<PodcastShow> = runCatching {
        val body = get("https://itunes.apple.com/id/rss/toppodcasts/limit=$limit/json")
        val entries = json.parseToJsonElement(body).jsonObject["feed"]?.jsonObject
            ?.get("entry")?.jsonArray.orEmpty()
        val ids = entries.mapNotNull { entry ->
            entry.jsonObject["id"]?.jsonObject?.get("attributes")?.jsonObject
                ?.get("im:id")?.jsonPrimitive?.contentOrNull
        }
        if (ids.isEmpty()) return emptyList()
        val lookedUp = lookup(ids).associateBy { it.browseId }
        ids.mapNotNull { lookedUp[it] }
    }.getOrDefault(emptyList())

    private suspend fun curatedSearch(): List<PodcastShow> {
        val seen = LinkedHashMap<String, PodcastShow>()
        for (term in listOf("podcast indonesia", "podcast horor", "podcast komedi")) {
            itunesSearch(term, 15).forEach { seen.putIfAbsent(it.id, it) }
            if (seen.size >= 25) break
        }
        return seen.values.take(25)
    }

    private suspend fun lookup(ids: List<String>): List<PodcastShow> {
        val joined = ids.joinToString(",")
        val body = get(
            "https://itunes.apple.com/lookup?id=$joined&entity=podcast&country=ID",
        )
        return parseItunesResults(body)
    }

    private suspend fun itunesSearch(term: String, limit: Int): List<PodcastShow> {
        val query = URLEncoder.encode(term, "UTF-8")
        val body = get(
            "https://itunes.apple.com/search?term=$query&media=podcast" +
                "&entity=podcast&country=ID&limit=$limit",
        )
        return parseItunesResults(body)
    }

    private fun parseItunesResults(body: String): List<PodcastShow> {
        val results = json.parseToJsonElement(body).jsonObject["results"]
            ?.jsonArray.orEmpty()
        return results.mapNotNull { entry ->
            val obj = entry.jsonObject
            val feedUrl = obj["feedUrl"]?.jsonPrimitive?.contentOrNull
                ?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val title = obj["collectionName"]?.jsonPrimitive?.contentOrNull
                ?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            PodcastShow(
                id = "rss:$feedUrl",
                title = title,
                artist = obj["artistName"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                artworkUrl = obj["artworkUrl600"]?.jsonPrimitive?.contentOrNull
                    ?: obj["artworkUrl100"]?.jsonPrimitive?.contentOrNull,
                source = PodcastSource.RSS,
                // The iTunes collection id rides in browseId so chart
                // entries can be matched back to their lookup row.
                browseId = obj["collectionId"]?.jsonPrimitive?.contentOrNull,
                feedUrl = feedUrl,
                genre = obj["primaryGenreName"]?.jsonPrimitive?.contentOrNull,
                episodeCount = obj["trackCount"]?.jsonPrimitive?.contentOrNull?.toIntOrNull(),
                lastEpisodeAtMs = obj["releaseDate"]?.jsonPrimitive?.contentOrNull
                    ?.let(::parseIsoDate),
            )
        }.distinctBy { it.id }
    }

    // ---- Feed parsing ---------------------------------------------------------

    private data class ParsedFeed(val show: PodcastShow, val episodes: List<PodcastEpisode>)

    private fun parseFeed(xml: String, fallback: PodcastShow): ParsedFeed {
        val factory = DocumentBuilderFactory.newInstance().apply {
            // Feeds are third-party documents; refuse to resolve anything
            // they ask us to fetch. Each feature is attempted on its own —
            // Android's parser rejects some names outright.
            isNamespaceAware = false
            harden("http://apache.org/xml/features/disallow-doctype-decl")
            harden("http://xml.org/sax/features/external-general-entities", false)
            harden("http://xml.org/sax/features/external-parameter-entities", false)
            harden(XMLConstants.FEATURE_SECURE_PROCESSING)
            runCatching { isExpandEntityReferences = false }
        }
        val document = factory.newDocumentBuilder()
            .parse(InputSource(StringReader(xml)))
        val channel = document.getElementsByTagName("channel").item(0) as? Element
        val channelTitle = channel?.childText("title")?.takeIf { it.isNotBlank() }
        val channelArt = channel?.let { ch ->
            ch.childElement("itunes:image")?.getAttribute("href")?.takeIf { it.isNotBlank() }
                ?: ch.childElement("image")?.childText("url")?.takeIf { it.isNotBlank() }
        }
        val show = fallback.copy(
            title = channelTitle ?: fallback.title,
            artworkUrl = channelArt ?: fallback.artworkUrl,
            description = channel?.childText("description")?.takeIf { it.isNotBlank() }
                ?: fallback.description,
        )
        val items = document.getElementsByTagName("item")
        val episodes = ArrayList<PodcastEpisode>(items.length)
        for (i in 0 until items.length) {
            val item = items.item(i) as? Element ?: continue
            val title = item.childText("title")?.takeIf { it.isNotBlank() } ?: continue
            val enclosure = item.childElement("enclosure")
                ?.getAttribute("url")?.takeIf { it.isNotBlank() } ?: continue
            val guid = item.childText("guid")?.takeIf { it.isNotBlank() } ?: enclosure
            val publishedRaw = item.childText("pubDate")
            episodes += PodcastEpisode(
                id = PODCAST_RSS_PREFIX + stableHash(show.id + "|" + guid),
                title = title,
                showId = show.id,
                showTitle = show.title,
                source = PodcastSource.RSS,
                artworkUrl = item.childElement("itunes:image")
                    ?.getAttribute("href")?.takeIf { it.isNotBlank() }
                    ?: show.artworkUrl,
                audioUrl = enclosure,
                publishedText = publishedRaw,
                publishedAtMs = publishedRaw?.let(::parseRfc822Date),
                durationText = item.childText("itunes:duration")
                    ?.let(::normalizeDuration),
                description = item.childText("description")?.takeIf { it.isNotBlank() },
            )
        }
        val lastAt = episodes.mapNotNull { it.publishedAtMs }.maxOrNull()
        return ParsedFeed(
            show = show.copy(
                episodeCount = episodes.size,
                lastEpisodeAtMs = lastAt ?: show.lastEpisodeAtMs,
            ),
            episodes = episodes,
        )
    }

    private fun Element.childElement(tag: String): Element? {
        val children = childNodes
        for (i in 0 until children.length) {
            val node = children.item(i)
            if (node is Element && node.tagName == tag) return node
        }
        return null
    }

    private fun Element.childText(tag: String): String? =
        childElement(tag)?.textContent?.trim()?.takeIf { it.isNotEmpty() }

    private fun DocumentBuilderFactory.harden(feature: String, value: Boolean = true) {
        runCatching { setFeature(feature, value) }
    }

    /** iTunes durations arrive as seconds, `M:SS`, or `H:MM:SS`. */
    private fun normalizeDuration(raw: String): String? {
        val text = raw.trim()
        if (text.isEmpty()) return null
        val seconds = text.toLongOrNull() ?: return text
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
    }

    private fun parseRfc822Date(raw: String): Long? {
        val patterns = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss zzz",
            "EEE, dd MMM yyyy HH:mm Z",
        )
        for (pattern in patterns) {
            runCatching {
                return SimpleDateFormat(pattern, Locale.US).parse(raw.trim())?.time
            }
        }
        return null
    }

    private fun parseIsoDate(raw: String): Long? = runCatching {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
            .parse(raw.trim())?.time
    }.getOrNull()

    private fun stableHash(value: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(24)

    // ---- Transport ------------------------------------------------------------

    private suspend fun get(url: String): String = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json, application/rss+xml, application/xml, text/xml")
            .build()
        Http.client.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "HTTP ${response.code} for $url" }
            response.body?.string().orEmpty()
        }
    }

    private suspend fun <T> call(block: suspend () -> T): Result<T> =
        withContext(Dispatchers.IO) {
            try {
                Result.success(block())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                Result.failure(e)
            }
        }
}
