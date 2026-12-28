package com.music.noevx.data

import com.music.noevx.data.DebugLog as Log
import com.music.noevx.data.innertube.Innertube
import com.music.noevx.data.innertube.InnertubeParser
import com.music.noevx.data.model.Account
import com.music.noevx.data.model.AccountChannel
import com.music.noevx.data.model.isExactArtistMatch
import com.music.noevx.data.model.normalizedArtistName
import com.music.noevx.data.model.ArtistPage
import com.music.noevx.data.model.BrowseType
import com.music.noevx.data.model.HomeFeed
import com.music.noevx.data.model.HomeShelf
import com.music.noevx.data.model.HistoryDay
import com.music.noevx.data.model.LibraryPage
import com.music.noevx.data.model.LibraryState
import com.music.noevx.data.model.LikeStatus
import com.music.noevx.data.model.MoodGenreSection
import com.music.noevx.data.model.playlistMoves
import com.music.noevx.data.model.PlaylistPrivacy
import com.music.noevx.data.model.BrowseItem
import com.music.noevx.data.model.PODCAST_YT_PREFIX
import com.music.noevx.data.model.PodcastCatalogResult
import com.music.noevx.data.model.PodcastEpisode
import com.music.noevx.data.model.PodcastSource
import com.music.noevx.data.model.PodcastShelf
import com.music.noevx.data.model.PodcastStageDiagnostic
import com.music.noevx.data.model.PodcastShow
import com.music.noevx.data.model.PodcastShowPage
import com.music.noevx.data.model.SearchFilter
import com.music.noevx.data.model.SearchResult
import com.music.noevx.data.model.ShelfItem
import com.music.noevx.data.model.Song
import com.music.noevx.data.model.toShelfItem
import com.music.noevx.data.model.SongMenu
import com.music.noevx.data.model.UserPlaylist
import com.music.noevx.data.sources.TrackMatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import io.ktor.client.plugins.ResponseException
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import com.music.noevx.data.podcast.RssPodcastRepository
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Request
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/** Suspend API over Innertube. Every call returns a Result so the UI can show a real error. */
object YtMusicRepository {

    private const val TAG = "Noevx"
    private val moodGenreShelfCache = ConcurrentHashMap<String, List<HomeShelf>>()
    // Includes unchanged video fallbacks as well as successful matches. The
    // queue prefetcher asks before a track becomes current; remembering its
    // answer makes the eventual player switch use the exact rendition whose
    // bytes were warmed, without repeating a 10–30 second catalogue search.
    private val audioVersionCache = ConcurrentHashMap<String, Song>()
    // Cache for video version lookups from audio tracks (null means no video found).
    private val videoVersionCache = ConcurrentHashMap<String, Song?>()

    fun cachedAudioVersion(videoId: String): Song? = audioVersionCache[videoId]
    fun cachedVideoVersion(videoId: String): Song? = videoVersionCache[videoId]

    /**
     * The core personalised feed. It stays deliberately independent from the
     * optional shelves below: callers can paint this response immediately,
     * rather than making the Play page wait for every supplementary endpoint.
     *
     * FEmusic_home's own continuation token comes back, for [moreHome] —
     * signed in, it keeps paging into mood mixes and more personalised
     * shelves the same way the official app does as you scroll; signed out
     * it's empty and there's nothing more to fetch.
     */
    suspend fun home(): Result<HomeFeed> = call("home") {
        val home = Innertube.browse("FEmusic_home")
        HomeFeed(InnertubeParser.parseHome(home), InnertubeParser.continuationToken(home))
    }

    /** Recently played is rendered independently, at the top of the Play page. */
    suspend fun homeRecentlyPlayed(): Result<HomeShelf?> = call("home:recent") { recentlyPlayed() }

    /** Extra Play shelves are independently fetchable so each can appear as soon as it arrives. */
    suspend fun homeSupplement(browseId: String): Result<List<HomeShelf>> = call("home:$browseId") {
        shelvesOf(browseId)
    }

    val HOME_SUPPLEMENT_BROWSE_IDS = listOf(
        "FEmusic_new_releases",
        "FEmusic_explore",
    )

    /**
     * More Home shelves past [home]'s first page, following FEmusic_home's
     * own continuation — the lever the official app pulls as you scroll
     * rather than a fixed one-shot page. "Recently played" and
     * FEmusic_new_releases are one-shot and don't participate.
     */
    suspend fun moreHome(token: String): Result<HomeFeed> = call("home:more") {
        val response = Innertube.browseContinuation(token)
        HomeFeed(
            shelves = InnertubeParser.parseHomeContinuation(response),
            continuation = InnertubeParser.continuationToken(response),
        )
    }

    /**
     * Podcast catalogue, anonymously and in the listener's own region.
     *
     * The signed-in browse 404s on device while a guest request answers
     * with the full catalogue, so these surfaces never carry the session.
     * Region comes from [Innertube.podcastRegion] (Indonesia -> ID): the
     * app-wide US guess poisons the light shelf below.
     *
     * Two stages race: [podcastQuickShelf] is ~15 KB on the wire and
     * paints popular shows first; [podcastLanding] is the full ~2 MB
     * landing that enriches it with popular episodes and categories.
     * Each stage is bounded at [PODCAST_CATALOG_TIMEOUT_MS] with no
     * transport retry and no session-refresh retry — repeating a 2 MB
     * landing behind a 30 s timeout is exactly the alot this replaces.
     */
    suspend fun podcastQuickShelf(): PodcastCatalogResult {
        var rawCount: Int? = null
        return podcastStage("quick", PODCAST_QUICK_TIMEOUT_MS, { rawCount }) {
            val shelves = InnertubeParser.parsePodcastLanding(
                Innertube.browse(
                    "FEmusic_home",
                    params = "ggMGSgQIDBAD",
                    anonymous = true,
                    regionOverride = Innertube.podcastRegion,
                    retry = false,
                    podcastClient = true,
                ),
            )
            rawCount = shelves.size
            // The quick shelf rotates: some answers carry only category
            // shelves (Buku, Sejarah, ...). Those paint under their own
            // honest titles instead of failing the stage; a popular
            // shelf, when present, leads alone.
            filterQuickPodcastShelves(shelves)
                .also { check(it.isNotEmpty()) { "quick shelf empty" } }
        }
    }

    suspend fun podcastLanding(): PodcastCatalogResult =
        podcastStage("landing", PODCAST_LANDING_TIMEOUT_MS) {
            InnertubeParser.parsePodcastLanding(
                Innertube.browse(
                    "FEmusic_non_music_audio",
                    anonymous = true,
                    regionOverride = Innertube.podcastRegion,
                    retry = false,
                    podcastClient = true,
                ),
            ).map { shelf -> trimPodcastShelf(shelf) }
                .filter { it.shows.isNotEmpty() || it.episodes.isNotEmpty() }
                .also { check(it.isNotEmpty()) { "podcast landing empty" } }
        }

    /**
     * Primary catalogue: the shared Cloudflare worker.
     *
     * Browse from the phone itself proved dead on device (quick and
     * landing both fail while search and detail answer), while the same
     * anonymous landing from a server answers with the real popular
     * shelves — PWK, OM MAMAT, Raditya Dika, Malam Mencekam on top. The
     * worker fetches and trims that landing once, caches it shared for
     * every install, and the phone receives ~58 KB of finished shelves.
     * The catalogue is public and identical for everyone: no cookie,
     * token or account ever rides this request, logged in or not.
     * Detail pages and episodes still resolve on the phone itself.
     */
    suspend fun podcastWorkerCatalogue(): PodcastCatalogResult =
        podcastStage("worker", PODCAST_WORKER_TIMEOUT_MS) {
            val region = Innertube.podcastRegion
            val request = Request.Builder()
                .url("$PODCAST_CATALOG_WORKER_URL/catalog?region=$region")
                .header("Accept", "application/json")
                .build()
            val body = Http.client.newCall(request).execute().use { response ->
                check(response.isSuccessful) {
                    "HTTP ${response.code} from catalogue worker"
                }
                response.body?.string().orEmpty()
            }
            parsePodcastWorkerCatalogue(body)
                .also { check(it.isNotEmpty()) { "worker catalogue empty" } }
        }

    /**
     * Worker contract shelves -> the tab's own models. Show ids are the
     * `MPSP…` browse ids the detail page already opens; episode ids are
     * the `pod:yt:<videoId>` queue identity the player already guards.
     * Pure and network-free so the contract is unit-tested as written.
     */
    fun parsePodcastWorkerCatalogue(body: String): List<PodcastShelf> {
        val root = Json.parseToJsonElement(body).jsonObject
        val shelves = root["shelves"]?.jsonArray ?: return emptyList()
        return shelves.mapNotNull { element ->
            val shelf = element.jsonObject
            val title = shelf["title"]?.jsonPrimitive?.contentOrNull
                ?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val shows = shelf["shows"]?.jsonArray.orEmpty().mapNotNull { item ->
                val show = item.jsonObject
                val id = show["id"]?.jsonPrimitive?.contentOrNull
                    ?.takeIf { it.startsWith("MPSP") } ?: return@mapNotNull null
                val showTitle = show["title"]?.jsonPrimitive?.contentOrNull
                    ?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                PodcastShow(
                    id = id,
                    title = showTitle,
                    artist = show["channel"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                    artworkUrl = show["artworkUrl"]?.jsonPrimitive?.contentOrNull,
                    source = PodcastSource.YOUTUBE,
                    browseId = id,
                )
            }
            val episodes = shelf["episodes"]?.jsonArray.orEmpty().mapNotNull { item ->
                val episode = item.jsonObject
                val videoId = episode["videoId"]?.jsonPrimitive?.contentOrNull
                    ?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val episodeTitle = episode["title"]?.jsonPrimitive?.contentOrNull
                    ?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                PodcastEpisode(
                    id = PODCAST_YT_PREFIX + videoId,
                    title = episodeTitle,
                    // The worker shelf carries no show browse id; the
                    // landing parser leaves this empty the same way and
                    // the queue keys on the episode id itself.
                    showId = "",
                    showTitle = episode["showTitle"]?.jsonPrimitive
                        ?.contentOrNull.orEmpty(),
                    source = PodcastSource.YOUTUBE,
                    artworkUrl = episode["artworkUrl"]?.jsonPrimitive
                        ?.contentOrNull,
                    videoId = videoId,
                    viewsText = episode["subtitle"]?.jsonPrimitive
                        ?.contentOrNull,
                    durationText = episode["durationText"]?.jsonPrimitive
                        ?.contentOrNull,
                )
            }
            PodcastShelf(title = title, shows = shows, episodes = episodes)
                .let { trimPodcastShelf(it) }
                .takeIf { it.shows.isNotEmpty() || it.episodes.isNotEmpty() }
        }
    }

    /**
     * Backup catalogue for when both browse stages fail on device while
     * search answers fast. Generic queries proved worthless as a ranking
     * (probe + device, 2026-12-16: "podcast indonesia" and friends return
     * literal-match filler, none of the popular shows), so the seed is
     * Apple's Top Shows Indonesia chart: each chart name is resolved on
     * YouTube and only a strong name match is accepted, in chart order,
     * under the honest "Top Shows Indonesia" label. One failed resolve
     * does not kill the rest. The plain "podcast" query is the last
     * resort when the chart or every resolve fails.
     */
    suspend fun podcastSearchCatalogue(): PodcastCatalogResult {
        val started = System.currentTimeMillis()
        val diagnostics = mutableListOf<PodcastStageDiagnostic>()
        var shows: List<PodcastShow> = emptyList()
        if (Innertube.podcastRegion == "ID") {
            val seedStarted = System.currentTimeMillis()
            val names = runCatching {
                withTimeout(PODCAST_SEARCH_TIMEOUT_MS) {
                    RssPodcastRepository.topShowNames(25)
                }
            }.getOrDefault(emptyList())
            diagnostics += PodcastStageDiagnostic(
                stage = "apple-seed",
                ok = names.isNotEmpty(),
                durationMs = System.currentTimeMillis() - seedStarted,
                detail = "${names.size} chart names",
            )
            if (names.isNotEmpty()) {
                val gate = Semaphore(5)
                val resolved = coroutineScope {
                    names.map { name ->
                        async {
                            gate.withPermit {
                                val result = podcastStage("search", PODCAST_SEARCH_TIMEOUT_MS) {
                                    val found = InnertubeParser.parsePodcastSearchShows(
                                        Innertube.search(
                                            name,
                                            SearchFilter.PODCASTS.params,
                                            anonymous = true,
                                            regionOverride = Innertube.podcastRegion,
                                            podcastClient = true,
                                            retry = false,
                                        ),
                                    )
                                    val match = found.firstOrNull {
                                        isStrongPodcastNameMatch(name, it.title)
                                    }
                                    if (match == null) emptyList()
                                    else listOf(PodcastShelf(title = name, shows = listOf(match)))
                                }
                                diagnostics += result.diagnostics
                                result.shelves.flatMap { it.shows }.firstOrNull()
                            }
                        }
                    }.awaitAll()
                }
                shows = resolved.filterNotNull()
                    .distinctBy { it.browseId ?: it.id }
                    .take(PODCAST_SHELF_MAX_ITEMS)
            }
        }
        var title = if (Innertube.currentLanguage in setOf("id", "in")) {
            "Top Shows Indonesia"
        } else {
            "Indonesia Top Shows"
        }
        if (shows.isEmpty()) {
            val result = podcastStage("search", PODCAST_SEARCH_TIMEOUT_MS) {
                val found = InnertubeParser.parsePodcastSearchShows(
                    Innertube.search(
                        "podcast",
                        SearchFilter.PODCASTS.params,
                        anonymous = true,
                        regionOverride = Innertube.podcastRegion,
                        podcastClient = true,
                        retry = false,
                    ),
                )
                if (found.isEmpty()) emptyList()
                else listOf(PodcastShelf(title = "podcast", shows = found))
            }
            diagnostics += result.diagnostics
            shows = result.shelves.flatMap { it.shows }
                .distinctBy { it.browseId ?: it.id }
                .take(PODCAST_SHELF_MAX_ITEMS)
            title = if (Innertube.currentLanguage in setOf("id", "in")) {
                "Katalog cadangan"
            } else {
                "Backup catalogue"
            }
        }
        val shelves = if (shows.isEmpty()) emptyList()
            else listOf(PodcastShelf(title = title, shows = shows))
        diagnostics += PodcastStageDiagnostic(
            stage = "search-merge",
            ok = shelves.isNotEmpty(),
            durationMs = System.currentTimeMillis() - started,
            detail = "${shows.size} shows",
        )
        return PodcastCatalogResult(shelves, diagnostics)
    }

    /**
     * A chart name resolves only to a show that is plainly the same show:
     * normalized names equal, one containing the other at comparable
     * length, or every chart token present in the show title. The first
     * search hit is never accepted on rank alone.
     */
    fun isStrongPodcastNameMatch(chartName: String, showTitle: String): Boolean {
        fun norm(value: String) = value.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9 ]"), " ")
            .split(Regex("\\s+")).filter { it.isNotBlank() }
        val chart = norm(chartName)
        val show = norm(showTitle)
        if (chart.isEmpty() || show.isEmpty()) return false
        if (chart == show) return true
        val chartJoined = chart.joinToString(" ")
        val showJoined = show.joinToString(" ")
        if (showJoined.contains(chartJoined) &&
            chartJoined.length * 2 >= showJoined.length
        ) return true
        if (chartJoined.contains(showJoined) &&
            showJoined.length * 2 >= chartJoined.length
        ) return true
        return chart.size >= 2 && show.size <= chart.size + 2 &&
            chart.all { it in show }
    }

    /** One YouTube show page (`MPSP…`), anonymously like the catalogue. */
    suspend fun podcastShow(show: PodcastShow): Result<PodcastShowPage> =
        call("podcasts:show") {
            val browseId = requireNotNull(show.browseId) { "YouTube show without a browse id" }
            InnertubeParser.parsePodcastShowPage(
                Innertube.browse(
                    browseId,
                    anonymous = true,
                    regionOverride = Innertube.podcastRegion,
                    podcastClient = true,
                ),
                show,
            )
        }

    /** The next episode page of a show, following its continuation. */
    suspend fun morePodcastShow(
        show: PodcastShow,
        token: String,
    ): Result<PodcastShowPage> = call("podcasts:show:more") {
        InnertubeParser.parsePodcastShowPage(
            Innertube.browseContinuation(
                token,
                anonymous = true,
                regionOverride = Innertube.podcastRegion,
                podcastClient = true,
            ),
            show,
        )
    }

    /**
     * The lead shelf: the account's listening history, newest first.
     *
     * YouTube's home already carries a "Listen again", but it ranks by how
     * *often* something has been played rather than how recently — so it keeps
     * leading with last month's favourites for days after a change of mood,
     * which reads as the feed being broken. The history feed reflects a play
     * the moment it's registered, so it's what the top of the page is built
     * from. YouTube's own shelf stays below, where its ranking is a feature.
     *
     * Signed-in only; there is no history to read as a guest.
     */
    private suspend fun recentlyPlayed(): HomeShelf? {
        val ytSongs = if (Innertube.cookie != null) {
            runCatching { fetchHistory() }.getOrDefault(emptyList())
        } else {
            emptyList()
        }

        val allSongs = ytSongs.distinctBy { it.videoId }.take(RECENT_LIMIT)
        if (allSongs.isEmpty()) return null
        return HomeShelf(
            title = RECENT_TITLE,
            items = allSongs.map { it.toShelfItem() },
        )
    }

    /**
     * The raw fetch behind both [recentlyPlayed] and [history]: the account's
     * listening history, newest first, one row per play collapsed to one row
     * per track.
     *
     * A track played three times today is three rows in the feed — what that
     * dedupe costs is the times, which is fine for "what you have been
     * listening to" but would matter for a log. YouTube's own page groups them
     * under Today and Yesterday headings that the shelf parser doesn't carry
     * through either.
     */
    private suspend fun fetchHistory(): List<Song> =
        InnertubeParser.collectSongsDeep(Innertube.browse(HISTORY)).distinctBy { it.videoId }

    /**
     * The account's listening history, in the order YouTube Music keeps it.
     *
     * The same feed [recentlyPlayed] reads, without the truncation: that one is
     * a shelf on the home page and stops at [RECENT_LIMIT] so it stays a shelf,
     * whereas this is the page you open when twenty is not enough.
     */
    suspend fun history(): Result<List<Song>> = call("history") { fetchHistory() }

    /** The account's history grouped by day, for the History page. */
    suspend fun historyGroups(): Result<List<HistoryDay>> = call("historyGroups") {
        val groups = InnertubeParser.parseHistoryGroups(Innertube.browse(HISTORY))
        if (groups.isNotEmpty()) return@call groups
        // The grouped read found nothing — the feed's shape moved, or the
        // first response came back empty. Fall back to the flat fetch,
        // the read that worked on this account before grouping existed,
        // as one unlabelled day rather than an empty page.
        fetchHistory().takeIf { it.isNotEmpty() }?.let { listOf(HistoryDay(null, it)) }.orEmpty()
    }

    /** Account listening history for the Recents feed. */
    suspend fun recents(): Result<List<Song>> = call("recents") {
        if (Innertube.cookie != null) {
            val history = runCatching { fetchHistory() }.getOrDefault(emptyList())
            if (history.isNotEmpty()) return@call history
        }
        emptyList()
    }

    /**
     * Recommended discovery tracks for Quick Picks, strictly excluding listening history and recents.
     */
    suspend fun quickPicks(excludeSongIds: Set<String> = emptySet()): Result<List<Song>> = call("quickPicks") {
        val homeRaw = runCatching { Innertube.browse("FEmusic_home") }.getOrNull()
        val shelves = if (homeRaw != null) InnertubeParser.parseHome(homeRaw) else emptyList()

        // 1. Direct "Quick picks" or "Mix" or "Recommendations" shelf
        val qpShelf = shelves.firstOrNull {
            it.title.contains("quick", ignoreCase = true) ||
                it.title.contains("pick", ignoreCase = true) ||
                it.title.contains("mix", ignoreCase = true) ||
                it.title.contains("recommend", ignoreCase = true)
        }
        val qpSongs = qpShelf?.items?.mapNotNull { item ->
            item.videoId?.takeUnless { it in excludeSongIds }?.let { vid ->
                Song(
                    videoId = vid,
                    title = item.title,
                    artist = InnertubeParser.artistFromSubtitle(item.subtitle),
                    thumbnailUrl = item.thumbnailUrl,
                )
            }
        }.orEmpty()
        if (qpSongs.isNotEmpty()) return@call qpSongs

        // 2. All shelves on Home (excluding shelves mentioning recent/history, and skipping top shelf if multiple exist)
        val candidateShelves = if (shelves.size > 1) {
            shelves.drop(1).filterNot {
                it.title.contains("recent", ignoreCase = true) ||
                    it.title.contains("history", ignoreCase = true) ||
                    it.title.contains("listen again", ignoreCase = true)
            }
        } else shelves

        val homeShelfSongs = candidateShelves.flatMap { shelf ->
            shelf.items.mapNotNull { item ->
                item.videoId?.takeUnless { it in excludeSongIds }?.let { vid ->
                    Song(
                        videoId = vid,
                        title = item.title,
                        artist = InnertubeParser.artistFromSubtitle(item.subtitle),
                        thumbnailUrl = item.thumbnailUrl,
                    )
                }
            }
        }.distinctBy { it.videoId }

        if (homeShelfSongs.isNotEmpty()) return@call homeShelfSongs

        // 3. Any shelf items on Home that have videoId
        val allHomeTrackSongs = shelves.flatMap { shelf ->
            shelf.items.mapNotNull { item ->
                item.videoId?.let { vid ->
                    Song(
                        videoId = vid,
                        title = item.title,
                        artist = InnertubeParser.artistFromSubtitle(item.subtitle),
                        thumbnailUrl = item.thumbnailUrl,
                    )
                }
            }
        }.distinctBy { it.videoId }

        val uniqueAllHome = allHomeTrackSongs.filterNot { it.videoId in excludeSongIds }
        if (uniqueAllHome.isNotEmpty()) return@call uniqueAllHome

        // 4. Explore / New releases
        val explore = runCatching { shelvesOf("FEmusic_new_releases") }.getOrDefault(emptyList())
        val exploreSongs = explore.flatMap { shelf ->
            shelf.items.mapNotNull { item ->
                item.videoId?.takeUnless { it in excludeSongIds }?.let { vid ->
                    Song(
                        videoId = vid,
                        title = item.title,
                        artist = InnertubeParser.artistFromSubtitle(item.subtitle),
                        thumbnailUrl = item.thumbnailUrl,
                    )
                }
            }
        }.distinctBy { it.videoId }

        if (exploreSongs.isNotEmpty()) return@call exploreSongs

        // 5. Fallback if everything was filtered out
        allHomeTrackSongs.ifEmpty { exploreSongs }
    }

    private const val HISTORY = "FEmusic_history"
    private const val RECENT_TITLE = "Recents"

    /** Enough to scroll through, short of turning the shelf into the history page. */
    private const val RECENT_LIMIT = 20

    private suspend fun shelvesOf(browseId: String): List<HomeShelf> =
        InnertubeParser.parseHome(Innertube.browse(browseId))

    /** The server-defined mood and genre categories used by Explore. */
    suspend fun moodAndGenres(): Result<List<MoodGenreSection>> = call("moods-and-genres") {
        InnertubeParser.parseMoodAndGenres(Innertube.browse("FEmusic_moods_and_genres"))
    }

    /**
     * The playlist shelves behind one mood/genre category. This result also
     * supplies its tile artwork, so caching it avoids a second request when a
     * user taps a category whose cover has already appeared.
     */
    suspend fun moodGenreShelves(browseId: String, params: String?): Result<List<HomeShelf>> {
        val key = "$browseId:${params.orEmpty()}"
        moodGenreShelfCache[key]?.let { return Result.success(it) }
        return call("mood-genre:$browseId") {
            InnertubeParser.parseHome(Innertube.browse(browseId, params))
        }.also { result -> result.getOrNull()?.let { moodGenreShelfCache.putIfAbsent(key, it) } }
    }

    /** A category card borrows the first real cover from the playlists it opens. */
    suspend fun moodGenreArtwork(browseId: String, params: String?): Result<String?> =
        moodGenreShelves(browseId, params).map { shelves ->
            shelves.asSequence().flatMap { it.items.asSequence() }
                .mapNotNull(ShelfItem::thumbnailUrl)
                .firstOrNull()
        }

    /** One page of a search response, with the token for its next page if present. */
    data class SearchPage(
        val rows: List<SearchResult>,
        val continuation: String?,
    )

    /**
     * Fetches only the first search page. Publishing it immediately keeps the
     * search responsive; the UI asks [searchContinuation] for later pages as
     * the listener reaches the end of the list.
     */
    suspend fun searchPage(query: String, filter: SearchFilter, anonymous: Boolean = true): Result<SearchPage> =
        call("search:${filter.name}") {
            val podcastFilter = filter == SearchFilter.PODCASTS ||
                filter == SearchFilter.EPISODES
            val response = Innertube.search(
                query,
                filter.params,
                anonymous,
                regionOverride = if (podcastFilter) Innertube.podcastRegion else null,
                podcastClient = podcastFilter,
            )
            when (filter) {
                SearchFilter.PODCASTS -> SearchPage(
                    InnertubeParser.parsePodcastSearchShows(response).map { show ->
                        SearchResult.Browse(
                            BrowseItem(
                                browseId = show.id,
                                title = show.title,
                                subtitle = show.artist,
                                thumbnailUrl = show.artworkUrl,
                                type = BrowseType.PODCAST,
                            ),
                        )
                    },
                    InnertubeParser.continuationToken(response),
                )
                SearchFilter.EPISODES -> SearchPage(
                    InnertubeParser.parsePodcastSearchEpisodes(response)
                        .map { SearchResult.Track(it.toSong()) },
                    InnertubeParser.continuationToken(response),
                )
                else -> InnertubeParser.parseSearchPage(
                    response,
                    includeVideos = filter == SearchFilter.VIDEOS,
                ).let { page ->
                    SearchPage(page.rows.distinctBy { it.identityKey() }, page.continuation)
                }
            }
        }

    /** Fetches the next page of a search only when the result list needs it. */
    suspend fun searchContinuation(token: String, filter: SearchFilter): Result<SearchPage> = call("search:continuation") {
        val podcast = filter == SearchFilter.PODCASTS || filter == SearchFilter.EPISODES
        val response = Innertube.searchContinuation(
            token,
            anonymous = podcast,
            regionOverride = if (podcast) Innertube.podcastRegion else null,
            podcastClient = podcast,
        )
        when (filter) {
            SearchFilter.PODCASTS -> SearchPage(
                InnertubeParser.parsePodcastSearchShows(response).map { show ->
                    SearchResult.Browse(
                        BrowseItem(show.id, show.title, show.artist, show.artworkUrl, BrowseType.PODCAST),
                    )
                },
                InnertubeParser.continuationToken(response),
            )
            SearchFilter.EPISODES -> SearchPage(
                InnertubeParser.parsePodcastSearchEpisodes(response)
                    .map { SearchResult.Track(it.toSong()) },
                InnertubeParser.continuationToken(response),
            )
            else -> InnertubeParser.parseSearchPage(
                response,
                includeVideos = filter == SearchFilter.VIDEOS,
            ).let { page ->
                SearchPage(page.rows.distinctBy { it.identityKey() }, page.continuation)
            }
        }
    }

    /**
     * Compatibility helper for callers that need candidates but not a scrolling
     * result screen. Those callers need the first, most relevant page only.
     */
    suspend fun search(query: String, filter: SearchFilter): Result<List<SearchResult>> =
        searchPage(query, filter).map { it.rows }

    private fun SearchResult.identityKey(): String = when (this) {
        is SearchResult.TopTrack -> "v:${song.videoId}"
        is SearchResult.Track -> "v:${song.videoId}"
        is SearchResult.Browse -> "b:${item.browseId}"
    }

    /**
     * What YouTube Music would suggest completing [input] to, for the search
     * field's typeahead. Unfiltered on purpose: a suggestion is a query, and
     * which tab it is then run against is the user's to pick afterwards.
     */
    suspend fun searchSuggestions(input: String): Result<List<String>> =
        call("suggest") {
            InnertubeParser.parseSearchSuggestions(Innertube.searchSuggestions(input))
        }

    /**
     * Live media results for the typeahead phase — a lightweight search that
     * returns tracks, artists, and albums so the dropdown can show playable
     * cards alongside text completions. Uses the ALL filter to get mixed
     * results quickly; callers may want to limit how many they display.
     *
     * Deliberately unauthenticated: [Innertube.searchTypeahead] strips the
     * session cookie so YouTube Music does not log each debounced keystroke
     * to the account's server-side search history. Confirmed searches (Enter /
     * IME Search / tapping a suggestion) still use the normal authenticated
     * [searchPage] path and are recorded properly.
     */
    suspend fun searchTypeahead(input: String): Result<SearchPage> =
        call("typeahead:$input") {
            InnertubeParser.parseSearchPage(
                Innertube.searchTypeahead(input),
                includeVideos = false,
            ).let { page ->
                SearchPage(page.rows.distinctBy { it.identityKey() }, page.continuation)
            }
        }

    /**
     * The catalogue (audio-only) release of a music-video upload, found the
     * same way the "Switch to audio" toggle in the real app would land on
     * it: searching the title and artist and taking the closest song match.
     * Called before a video-tagged [Song] ever reaches the queue, so
     * playback, the mini player/notification, and YouTube's own history all
     * see the audio track — never the video upload's title, art or id.
     *
     * Matched through [TrackMatcher] rather than a bare title compare, for
     * the same reason [SourceResolver][com.music.noevx.data.sources.SourceResolver]
     * does: a query for a niche title can come back with nothing that is
     * really the recording, and taking the first row regardless was landing
     * on a same-language, wrong-song hit — a Telugu folk video resolving to
     * an unrelated devotional track was reported from exactly this path.
     * [TrackMatcher.best] returning null is a normal answer, not a failure to
     * work around.
     *
     * Returns [song] unchanged when it isn't a video, or when nothing better
     * turns up — playing the video's own audio track beats guessing at a
     * substitute. This is deliberately an explicit action from the player,
     * never part of normal queueing or playback.
     *
     * [search] already drops video rows from its results (see
     * [InnertubeParser.parseSearch]), so every candidate here is audio-only
     * without a second check.
     */
    suspend fun resolveAudio(song: Song): Song {
        if (!song.isVideo) return song
        audioVersionCache[song.videoId]?.let { return it }
        val target = TrackMatcher.targetOf(song)
        for (query in TrackMatcher.queries(target)) {
            val candidates = search(query, SearchFilter.SONGS)
                .getOrNull()
                ?.filterIsInstance<SearchResult.Track>()
                ?.map { it.song }
                .orEmpty()
            TrackMatcher.best(candidates, target)?.let { match ->
                Log.d(TAG, "audio switch: '${song.title}' -> '${match.title}' ($query)")
                audioVersionCache[song.videoId] = match
                return match
            }
            // Music-video timing is visual timing, not the audio release's
            // timing. The manual switch may therefore use the exact official
            // song/artist match even when the video has a long intro or outro.
            TrackMatcher.bestOfficialAudioForVideo(candidates, target)?.let { match ->
                Log.d(TAG, "audio switch: accepted video/runtime drift '${song.title}' -> '${match.title}' ($query)")
                audioVersionCache[song.videoId] = match
                return match
            }
        }
        Log.w(TAG, "audio switch: no official song match for '${song.title}' by '${song.artist}'")
        audioVersionCache[song.videoId] = song
        return song
    }

    /**
     * The inverse of [resolveAudio]: finds the video/music-video version of an
     * audio-only track, used when switching back from audio to video.
     * Resolves an audio-only track to its video version.
     *
     * This is the inverse of [resolveAudio] - it finds the music video
     * for a catalogue track. Returns null when no video version is found.
     */
    suspend fun resolveVideo(song: Song): Song? {
        if (song.isVideo) return null
        videoVersionCache[song.videoId]?.let { return it }
        val target = TrackMatcher.targetOf(song)
        for (query in TrackMatcher.queries(target)) {
            val candidates = search(query, SearchFilter.VIDEOS)
                .getOrNull()
                ?.filterIsInstance<SearchResult.Track>()
                ?.map { it.song }
                .orEmpty()
            TrackMatcher.best(candidates, target)?.let { match ->
                Log.d(TAG, "video switch: '${song.title}' -> '${match.title}' ($query)")
                videoVersionCache[song.videoId] = match
                return match
            }
        }
        Log.w(TAG, "video switch: no video match for '${song.title}' by '${song.artist}'")
        videoVersionCache[song.videoId] = null
        return null
    }

    /** Signed-in profile for the settings header. Null when signed out. */
    suspend fun account(): Result<Account> = call("account") {
        InnertubeParser.parseAccount(Innertube.accountMenu())
            ?: error("No account details")
    }

    /**
     * The channels this login can act as — its own, plus any brand channels.
     *
     * Two endpoints are asked in turn because either can come back with an
     * envelope holding no `accountItem` at all, and the two do not fail
     * together: `accounts_list` is the first-party route and the switcher is
     * what youtube.com's own avatar menu uses. An empty list from the first is
     * not an answer, it is a shape this parser didn't recognise, so it is
     * treated the same as a failure and the other route is tried.
     */
    suspend fun accountChannels(): Result<List<AccountChannel>> = call("channels") {
        val viaInnertube = runCatching {
            InnertubeParser.parseAccountChannels(Innertube.accountsList())
        }.onFailure { Log.w(TAG, "accounts_list unavailable: ${it.message}") }
            .getOrNull()
            .orEmpty()
        if (viaInnertube.isNotEmpty()) return@call viaInnertube
        InnertubeParser.parseAccountChannels(Innertube.accountSwitcher())
    }

    /**
     * The whole library in one shot — requires a signed-in session.
     *
     * YouTube Music has no single "my library" feed: Liked Music is the `LM`
     * auto-playlist, the songs added to the library are a separate feed, and
     * every saved collection has its own browse id. They're fetched in
     * parallel and a feed that fails or is simply empty (a fresh account has
     * no saved albums) is dropped rather than failing the whole page.
     */
    suspend fun library(): Result<LibraryPage> = call("library") {
        coroutineScope {
            // Liked Music is read one page at a time. The first page is what
            // the Library tab needs to fill and is published straight away;
            // the rest of the collection is synced into LikeState in the
            // background, so a liked track past the first page still reads as
            // liked without holding this page open behind the whole list —
            // see [syncLikedMusic] and MainViewModel's fetchLibrary.
            val liked = async { browseSongs(LIKED_MUSIC).getOrNull() }
            val added = async { runCatching { songsPaged(LIBRARY_SONGS) }.getOrDefault(emptyList()) }
            val shelves = LIBRARY_FEEDS
                .map { (title, browseId) ->
                    async {
                        HomeShelf(title, runCatching { libraryItemsPaged(browseId) }.getOrDefault(emptyList()))
                    }
                }
                .awaitAll()
                .filter { it.items.isNotEmpty() }

            val likedPage = liked.await()
            val likedSongs = likedPage?.songs.orEmpty()
            val likedIds = likedSongs.mapTo(HashSet()) { it.videoId }
            LikeState.seedLiked(likedIds)
            LibraryPage(
                likedSongs = likedSongs,
                // Thumbs-up'd tracks are also in the library feed; only what
                // the "Liked Music" list doesn't already cover is worth a
                // second section.
                librarySongs = added.await().filterNot { it.videoId in likedIds },
                shelves = shelves,
                likedContinuation = likedPage?.continuation,
            )
        }
    }

    /**
     * Finishes syncing the liked collection into [LikeState], following
     * [firstToken] page by page until the feed runs dry.
     *
     * Unlike [songsPaged]'s [MAX_PAGES], this is deliberately unbounded: it
     * seeds only video ids (not the full [Song]s), so syncing a long Liked
     * Music library stays cheap, and stopping at a page cap would leave every
     * liked track past that page reading as "not liked" — the very symptom
     * #219 reported.
     *
     * [loadNext] is injectable so the pagination loop is unit-testable; the
     * default reads through [moreSongs] and stops on a failed page rather
     * than surfacing an error for a background sync. Cancellation is
     * cooperative and the caller (a ViewModel scope in the app) decides when
     * this outlives its usefulness.
     *
     * Guards only against a token repeating — a page pointing back at one
     * already read, which would otherwise spin forever — rather than a page
     * count, since a genuinely large library is exactly what this exists to
     * keep reading.
     */
    suspend fun syncLikedMusic(
        firstToken: String?,
        loadNext: suspend (String) -> SongPage? = { moreSongs(it).getOrNull() },
    ) {
        if (firstToken == null) return
        val seen = HashSet<String>()
        var next: String? = firstToken
        while (next != null && seen.add(next)) {
            val page = loadNext(next) ?: return
            LikeState.seedLiked(page.songs.mapTo(HashSet()) { it.videoId })
            next = page.continuation
        }
    }

    /**
     * What YouTube Music would play on after [videoId]. Feeds AutoPlay; the
     * seed track itself comes back first, so callers filter what they have.
     */
    suspend fun radio(videoId: String): Result<List<Song>> = call("radio:$videoId") {
        InnertubeParser.parseWatchQueue(Innertube.next(videoId))
    }

    /**
     * The page of the artist called exactly [name], or null when there is none.
     *
     * YouTube does not link every credited artist. On a real two-artist track
     * the byline and even the album header linked only the first name, so
     * there is no channel behind the second name anywhere in the response. A
     * name is all that is left, and the first search hit for one is not it: ask
     * for `2115` and the results are White 2115, Bedoes 2115, Blacha 2115 and
     * Kuqe 2115, four different people.
     *
     * So a hit is accepted only when its own title is the name asked for. That
     * one rule is the whole of the safety here: `Monday Waxie` finds its page,
     * and `2115` finds nothing and opens nothing rather than somebody else.
     * Asking for `Mate` can land on either of two artists of that name, which
     * is the honest answer to an ambiguous question rather than a wrong one.
     */
    suspend fun findArtistPageId(name: String): Result<String?> = call("artistByName:$name") {
        if (normalizedArtistName(name).isEmpty()) return@call null
        val filter = SearchFilter.ARTISTS
        InnertubeParser.parseSearchPage(Innertube.search(name, filter.params)).rows
            .filterIsInstance<SearchResult.Browse>()
            .map { it.item }
            .firstOrNull { it.type == BrowseType.ARTIST && isExactArtistMatch(it.title, name) }
            ?.browseId
    }

    /**
     * The artist and album pages a track links out to.
     *
     * Search rows carry them, but home cards and anything already sitting in a
     * queue often don't — and the credits in the player have to lead somewhere
     * either way. A track's own watch queue entry always names both.
     */
    suspend fun trackLinks(videoId: String): Result<Song> = call("links:$videoId") {
        InnertubeParser.parseWatchQueue(Innertube.next(videoId))
            .firstOrNull { it.videoId == videoId }
            ?: error("no watch entry for $videoId")
    }

    /**
     * One page of a browse feed's tracks, and the token for the page after
     * it — null once there is nothing more. [suggested] is only ever
     * non-empty for a playlist page — see [InnertubeParser.parsePlaylistShelf].
     */
    data class SongPage(
        val songs: List<Song>,
        val continuation: String?,
        val suggested: List<Song> = emptyList(),
        /**
         * Whether the release this page describes is in the library. Only the
         * first page can answer — a continuation carries rows and nothing else
         * — so it is null from [moreSongs] and must not overwrite what
         * [browseSongs] already established.
         */
        val library: LibraryState? = null,
        /**
         * Whether this page's playlist is one the account made rather than one
         * it saved — see [InnertubeParser.parsePlaylistOwned]. Null for an
         * album, a continuation, or a page that doesn't say.
         */
        val owned: Boolean? = null,
        /**
         * What the page calls itself — only needed by callers that opened it
         * with nothing but a browse id, i.e. a tapped link. Null on a
         * continuation, which carries rows and no header.
         */
        val header: InnertubeParser.BrowseHeader? = null,
        /**
         * The editorial blurb YouTube Music writes for the release, when it
         * has one — see [InnertubeParser.parseDescription]. Null from a
         * continuation, same as [header].
         */
        val description: String? = null,
    )

    /**
     * The first page of an album/playlist's tracks, and nothing more.
     *
     * Deliberately not the whole list. Following every continuation before
     * returning meant a long playlist spent up to ten round trips showing a
     * spinner, when every row needed to fill the first screenful was in the
     * first response. The rest arrives behind a page that is by then already
     * being read — see [moreSongs].
     */
    suspend fun browseSongs(browseId: String): Result<SongPage> = call("browse:$browseId") {
        val response = Innertube.browse(browseId)
        val page = if (browseId.startsWith("MPREb")) {
            albumPageOf(response)
        } else {
            pageOf(response)
        }
        // Only a playlist has an owner in the sense that matters — see
        // parsePlaylistOwned — and only its own first response can be asked.
        if (!browseId.startsWith("VL")) page
        else page.copy(owned = InnertubeParser.parsePlaylistOwned(response))
    }

    /**
     * Joins an album's metadata page to its authoritative track listing.
     *
     * Catalogue album pages sometimes carry only a handful of preview rows.
     * Their header play action names a backing playlist containing every track,
     * so read songs and pagination from there while retaining the richer album
     * header and controls from the original response.
     *
     * Only when that playlist is actually the better listing — see
     * [albumPlaylistOf]. Otherwise the album's own rows stand.
     */
    private suspend fun albumPageOf(albumResponse: JsonObject): SongPage {
        val metadata = pageOf(albumResponse)
        val playlist = albumPlaylistOf(albumResponse, metadata.songs.size) ?: return metadata
        return pageOf(playlist).copy(
            library = metadata.library,
            header = metadata.header,
            description = metadata.description,
        )
    }

    /**
     * The first response of the playlist backing an album, or null when the
     * album page's own rows are the better listing.
     *
     * Not every backing playlist can be browsed. Drake's "Views"
     * (`MPREb_g9nBVaaauTA`) names `OLAK5uy_mmdeq…` in its play button, and
     * browsing that answers 200 with no `contents` at all — only a `noindex`
     * microformat — while the album page itself lists all twenty tracks.
     * Swapping the playlist in unconditionally showed such an album empty.
     *
     * Row counts alone can't decide it, though: an album page stops at 200
     * rows with no continuation, while its playlist pages 100 at a time —
     * `MPREb_pCTElvzIlpy` is 200 rows on the album, 100 + a token on the
     * playlist, and 233 once that is followed. So the album's rows win only
     * when the playlist has fewer *and* nothing more to page.
     */
    private suspend fun albumPlaylistOf(albumResponse: JsonObject, albumRows: Int): JsonObject? {
        val playlistId = InnertubeParser.parseAlbumPlaylistId(albumResponse) ?: return null
        val response = try {
            Innertube.browse("VL${playlistId.removePrefix("VL")}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "album playlist $playlistId failed, keeping album rows: ${e.message}")
            return null
        }
        val shelf = InnertubeParser.parsePlaylistShelf(response)
        val rows = (shelf?.songs ?: InnertubeParser.collectSongsDeep(response)).size
        val more = (shelf?.continuation ?: InnertubeParser.continuationToken(response)) != null
        if (rows < albumRows && !more) {
            Log.w(TAG, "album playlist $playlistId has $rows rows vs album's $albumRows, keeping album rows")
            return null
        }
        return response
    }

    /** The page [SongPage.continuation] points at. */
    suspend fun moreSongs(token: String): Result<SongPage> = call("browse:more") {
        pageOf(Innertube.browseContinuation(token))
    }

    /**
     * Whether [browseId] is a playlist the account made — see
     * [InnertubeParser.parsePlaylistOwned].
     *
     * The same question [browseSongs] answers on the way past, asked on its own
     * by whatever needs it without a page open: holding a playlist card offers
     * Rename and Delete, and the card itself cannot say whether either applies.
     * The rows it fetches are thrown away, which is the price of one request for
     * a menu that would otherwise have to guess.
     */
    suspend fun playlistOwned(browseId: String): Result<Boolean?> = call("owner:$browseId") {
        InnertubeParser.parsePlaylistOwned(Innertube.browse(browseId))
    }

    private fun pageOf(response: JsonObject): SongPage {
        val library = InnertubeParser.parseLibraryState(response)
        val header = InnertubeParser.parseBrowseHeader(response)
        // A playlist page is scoped to its own shelf so its "Suggested
        // tracks" never read as songs the user added — see
        // parsePlaylistShelf. Anything else (album, library, history) has no
        // such shelf, and falls back to the layout-agnostic walk.
        InnertubeParser.parsePlaylistShelf(response)?.let { shelf ->
            return SongPage(shelf.songs, shelf.continuation, shelf.suggested, library, header = header)
        }
        return SongPage(
            // One response can name the same track twice — an album page that
            // also carries a "you might also like" shelf, say. Collecting into a
            // map used to take care of that; paging by hand means saying so.
            songs = InnertubeParser.collectSongsDeep(response).distinctBy { it.videoId },
            continuation = InnertubeParser.continuationToken(response),
            library = library,
            header = header,
            description = InnertubeParser.parseDescription(response),
        )
    }

    /**
     * The complete track listing behind an album or playlist browse id.
     *
     * The whole list rather than [browseSongs]' first page, because the callers
     * are the ones that act on all of it at once — "Add to queue" on a card
     * whose page was never opened. Queueing the first hundred rows of a
     * three-hundred-track playlist and calling it the playlist would be a
     * quieter kind of wrong than failing outright.
     *
     * Takes as long as the list is long — see [songsPaged].
     */
    suspend fun allSongs(browseId: String): Result<List<Song>> = call("all:$browseId") {
        songsPaged(browseId).ifEmpty { error("No tracks here") }
    }

    /**
     * Every track behind a browse id, following continuations.
     *
     * A playlist page returns its first ~100 rows and a token for the rest, so
     * a long list otherwise arrives silently truncated. Capped at
     * [MAX_PAGES] so a runaway feed can't hold the UI open forever, and a
     * failed page keeps whatever was already collected.
     *
     * Holds its caller until the last page lands, so it belongs behind things
     * nobody is watching — the library sync, an artist's back catalogue. For
     * anything a screen is waiting on, use [browseSongs] and [moreSongs].
     */
    private suspend fun songsPaged(browseId: String): List<Song> {
        val out = LinkedHashMap<String, Song>()
        var response = Innertube.browse(browseId)
        if (browseId.startsWith("MPREb")) {
            val albumRows = InnertubeParser.collectSongsDeep(response).size
            albumPlaylistOf(response, albumRows)?.let { response = it }
        }
        var page = 1
        while (true) {
            // Same shelf-scoping as pageOf: a playlist (Liked Music and the
            // Library Songs auto-playlist included) is read from its own
            // shelf so a trailing "Suggested tracks" shelf never joins in.
            val shelf = InnertubeParser.parsePlaylistShelf(response)
            (shelf?.songs ?: InnertubeParser.collectSongsDeep(response)).forEach { out[it.videoId] = it }
            val token = shelf?.continuation ?: InnertubeParser.continuationToken(response)
            if (token == null || page++ >= MAX_PAGES) break
            response = runCatching { Innertube.browseContinuation(token) }.getOrNull() ?: break
        }
        return out.values.toList()
    }

    /**
     * Every saved library card behind a feed browse id, following continuations.
     *
     * The library shelves are capped by YouTube's first page just like search:
     * playlists, albums and artists often stop at about twenty-five rows unless
     * their feed continuation is followed. These are background library loads,
     * so collecting the full bounded set before publishing is preferable to a
     * shelf that looks complete and silently is not.
     */
    private suspend fun itemsPaged(browseId: String, params: String? = null): List<ShelfItem> {
        val out = LinkedHashMap<String, ShelfItem>()
        var response = Innertube.browse(browseId, params)
        var page = 1
        while (true) {
            val parsed = InnertubeParser.parseLibraryItemPage(response)
            parsed.items.forEach { item ->
                val key = item.browseId ?: item.videoId ?: "${item.title}\n${item.subtitle}"
                out.putIfAbsent(key, item)
            }
            val token = parsed.continuation ?: break
            if (page++ >= MAX_PAGES) break
            response = runCatching { Innertube.browseContinuation(token) }.getOrNull() ?: break
        }
        return out.values.toList()
    }

    private suspend fun libraryItemsPaged(browseId: String): List<ShelfItem> = itemsPaged(browseId, null)

    const val MAX_PAGES = 10

    /**
     * Liked Music: the `LM` auto-playlist, addressed as a playlist browse id.
     * Public because it is also the page a track has to disappear from the
     * moment it stops being liked — see MainViewModel's `dropFromLikedLists`.
     */
    const val LIKED_MUSIC = "VLLM"

    /** Songs explicitly added to the library — distinct from Liked Music. */
    private const val LIBRARY_SONGS = "FEmusic_liked_videos"

    /** Saved and own playlists; also what the "add to playlist" picker lists. */
    private const val LIBRARY_PLAYLISTS = "FEmusic_liked_playlists"

    /**
     * What the playlists shelf is called in a [LibraryPage].
     *
     * Coined here, and named here rather than spelt out at each use, because it
     * is the only shelf in the library anything else looks for by name: it is
     * the one the create tile leads (see LibraryScreen) and the one a rename or
     * a delete has to reach into (see MainViewModel's `editPlaylistShelf`).
     * Three copies of a bare "Playlists" is three places a retitling silently
     * turns those features off.
     */
    const val PLAYLISTS_SHELF = "Playlists"

    private val LIBRARY_FEEDS = listOf(
        PLAYLISTS_SHELF to LIBRARY_PLAYLISTS,
        "Albums" to "FEmusic_liked_albums",
        "Artists" to "FEmusic_library_corpus_track_artists",
        "Subscriptions" to "FEmusic_library_corpus_artists",
        "Podcasts" to "FEmusic_library_non_music_audio_list",
    )

    // ---- Writes -------------------------------------------------------------

    /**
     * The account's own state for one track — rating and library membership.
     *
     * Deliberately a lookup rather than something cached with the [Song]: a
     * track reaching the player through the queue has been round-tripped
     * through a MediaItem, which carries an id and little else, and the
     * feedback tokens are per-row anyway. Fetched when a menu is opened, which
     * is the only moment the answer is looked at.
     */
    suspend fun songMenu(videoId: String): Result<SongMenu> = call("menu:$videoId") {
        InnertubeParser.parseSongMenu(Innertube.next(videoId), videoId)
            ?: error("no menu for $videoId")
    }

    suspend fun rate(videoId: String, status: LikeStatus): Result<Unit> =
        call("rate:$videoId") { Innertube.rate(videoId, status) }

    /** Adds or removes a track from the library; [token] says which. */
    suspend fun setLibraryStatus(token: String): Result<Unit> =
        call("library:feedback") { Innertube.sendFeedback(token) }

    /**
     * Saves an album or playlist to the library, or removes it. [playlistId] is
     * the one the page named — see [LibraryState].
     */
    /**
     * Whether the release at [browseId] is in the library, and the playlist that
     * saving it acts on — read off the release's own page, since a card that
     * only knows the browse id has neither. Null where the page offers no save
     * button (a signed-out response, or a release YouTube marks unsaveable).
     */
    suspend fun releaseLibraryState(browseId: String): Result<LibraryState?> =
        call("library-state:$browseId") { InnertubeParser.parseLibraryState(Innertube.browse(browseId)) }

    suspend fun setSaved(playlistId: String, saved: Boolean): Result<Unit> =
        call("library:$playlistId") { Innertube.ratePlaylist(playlistId, saved) }

    /**
     * Subscribes to an artist's channel, or unsubscribes. [channelId] is the one
     * the page's own subscribe button named — see
     * [com.music.noevx.data.model.SubscriptionState].
     */
    suspend fun setSubscribed(channelId: String, subscribed: Boolean): Result<Unit> =
        call("subscription:$channelId") { Innertube.setSubscribed(channelId, subscribed) }

    /**
     * The playlists a track can be added to. Paged because accounts with long
     * playlist collections otherwise lose everything past YouTube's first
     * library-feed response.
     */
    suspend fun userPlaylists(): Result<List<UserPlaylist>> = call("playlists") {
        InnertubeParser.parseUserPlaylists(libraryItemsPaged(LIBRARY_PLAYLISTS))
    }

    /**
     * All playlists in user library (including Liked Music and saved playlists).
     */
    suspend fun libraryPlaylists(): Result<List<ShelfItem>> = call("libraryPlaylists") {
        InnertubeParser.parseLibraryItems(Innertube.browse(LIBRARY_PLAYLISTS))
    }

    /** Creates a playlist, optionally seeded with [videoIds]; returns its id. */
    suspend fun createPlaylist(
        title: String,
        privacy: PlaylistPrivacy,
        videoIds: List<String> = emptyList(),
    ): Result<String> = call("playlist:create") {
        Innertube.createPlaylist(title, privacy, videoIds = videoIds)
    }

    /**
     * Adds tracks to a playlist. Succeeds with the per-entry ids YouTube minted
     * for them — see [Innertube.addToPlaylist]. A caller with nothing on screen
     * to update can ignore the map; one splicing the row into a playlist it is
     * looking at needs it for the row's "remove".
     */
    suspend fun addToPlaylist(
        playlistId: String,
        videoIds: List<String>,
    ): Result<Map<String, String>> =
        call("playlist:add") { Innertube.addToPlaylist(playlistId, videoIds) }

    /** [entries] are (setVideoId, videoId) pairs — see [Song.setVideoId]. */
    suspend fun removeFromPlaylist(
        playlistId: String,
        entries: List<Pair<String, String>>,
    ): Result<Unit> = call("playlist:remove") {
        Innertube.removeFromPlaylist(playlistId, entries)
    }

    /**
     * A playlist's entries in their current order, every page of them, for
     * rearranging.
     *
     * Fetched fresh rather than read off the open page, because a reorder is
     * sent as moves relative to neighbours (see [playlistMoves]) and a list
     * that stops short of the end — the open page while it is still filling
     * in — would send the last row it has "to the end" past rows it never saw.
     * Fails when an entry comes back without the set-video-id a move has to
     * name, rather than offering to reorder something it can't.
     */
    suspend fun playlistEntries(browseId: String): Result<List<Song>> = call("entries:$browseId") {
        val out = LinkedHashMap<String, Song>()
        var response = Innertube.browse(browseId)
        var page = 1
        while (true) {
            val shelf = InnertubeParser.parsePlaylistShelf(response) ?: break
            shelf.songs.forEach { song ->
                val setVideoId = song.setVideoId ?: error("playlist entry without an id")
                out.putIfAbsent(setVideoId, song)
            }
            val token = shelf.continuation ?: break
            // Same cap as [songsPaged] — a playlist past it can't be listed
            // whole, and a partial list can't be reordered safely.
            if (page++ >= MAX_PAGES) error("playlist too long to reorder")
            response = Innertube.browseContinuation(token)
        }
        out.values.toList()
    }

    /**
     * Rearranges a playlist from [current] to [target], both its entries'
     * set-video-ids — see [playlistMoves]. Sent in batches so a large
     * rearrangement doesn't become one oversized request.
     */
    suspend fun reorderPlaylist(
        playlistId: String,
        current: List<String>,
        target: List<String>,
    ): Result<Unit> = call("playlist:reorder") {
        playlistMoves(current, target).chunked(MOVE_BATCH).forEach { batch ->
            Innertube.movePlaylistItems(playlistId, batch)
        }
    }

    private const val MOVE_BATCH = 50

    suspend fun renamePlaylist(playlistId: String, title: String): Result<Unit> =
        call("playlist:rename") { Innertube.renamePlaylist(playlistId, title) }

    suspend fun deletePlaylist(playlistId: String): Result<Unit> =
        call("playlist:delete") { Innertube.deletePlaylist(playlistId) }

    /**
     * Artist page. The landing page only lists ~5 songs, so the linked
     * "Top songs" playlist is fetched to fill the list out, and any linked
     * full release shelves (Albums, Singles & EPs) are fetched to populate
     * their complete discography.
     */
    suspend fun artistPage(browseId: String): Result<ArtistPage> = call("artist:$browseId") {
        val page = InnertubeParser.parseArtistPage(Innertube.browse(browseId))
        coroutineScope {
            val fullSongsDeferred = async {
                page.moreSongsBrowseId?.let { playlistId ->
                    runCatching { songsPaged(playlistId) }.getOrNull()
                }
            }
            val shelvesDeferred = page.sections.map { shelf ->
                async {
                    val moreBrowseId = shelf.moreBrowseId
                    if (moreBrowseId != null) {
                        val fullItems = runCatching {
                            itemsPaged(moreBrowseId, shelf.moreParams)
                        }.getOrNull()
                        if (!fullItems.isNullOrEmpty()) {
                            shelf.copy(items = fullItems)
                        } else {
                            shelf
                        }
                    } else {
                        shelf
                    }
                }
            }
            val fullSongs = fullSongsDeferred.await()
            val fullShelves = shelvesDeferred.awaitAll()
            val resolvedSongs = if (!fullSongs.isNullOrEmpty()) fullSongs else page.songs
            page.copy(songs = resolvedSongs, sections = fullShelves)
        }
    }

    /**
     * An artist page's carousel shelves, one browse, no expansion — the
     * community loader only needs the playlist cards in the sections.
     * Unlike [artistPage], this does not fetch full songs or expand
     * shelves: the first page is all a playlist hunt reads.
     */
    suspend fun artistPageSections(browseId: String): Result<List<HomeShelf>> =
        call("artistSections:$browseId") {
            InnertubeParser.parseArtistPage(Innertube.browse(browseId)).sections
        }

    /**
     * An artist page's carousel shelves with videos kept, for Home's
     * dedicated video sections only. The parser drop that keeps the feed
     * video-free is switched off on this path alone — see
     * [InnertubeParser.parseArtistVideoShelves].
     */
    suspend fun artistVideoShelves(browseId: String): Result<List<HomeShelf>> =
        call("artistVideos:$browseId") {
            InnertubeParser.parseArtistVideoShelves(Innertube.browse(browseId))
        }

    /**
     * The charts page's top songs ("All Time Hits"): the first shelf
     * whose title reads as a Top chart and holds playable tracks, else
     * the first shelf with tracks at all. The charts browse params are
     * the ones Mochy requests (GPL-3.0, github.com/realidkroo/mochy-music).
     * A failed or empty fetch returns an empty list — the section simply
     * stays hidden.
     */
    suspend fun chartsTopSongs(): Result<List<ShelfItem>> = call("charts") {
        val shelves = InnertubeParser.parseHome(
            Innertube.browse("FEmusic_charts", "ggMGCgQIgAQ%3D"),
        )
        val withTracks = shelves.filter { shelf -> shelf.items.any { it.videoId != null } }
        val top = withTracks.firstOrNull { it.title.contains("top", ignoreCase = true) }
            ?: withTracks.firstOrNull()
        top?.items?.distinctBy { it.videoId }?.take(20).orEmpty()
    }

    /**
     * Cover urls of a playlist's first songs, for the community card's
     * collage. One browse, first page only — the whole playlist is never
     * walked for five covers.
     */
    suspend fun playlistCoverUrls(browseId: String, limit: Int = 5): Result<List<String>> =
        call("playlistCovers:$browseId") {
            InnertubeParser.parsePlaylistShelf(Innertube.browse(browseId))
                ?.songs?.mapNotNull { it.thumbnailUrl }?.distinct()?.take(limit).orEmpty()
        }

    /** Per-stage catalogue bounds; player/global timeouts stay put.
     * Quick is light and short; landing is heavy and longer, but the
     * search backup starts as soon as quick fails, so paint never waits
     * out the full landing bound. */
    private const val PODCAST_CATALOG_WORKER_URL =
        "https://noevx-podcast-catalog.alexandrosastro.workers.dev"
    private const val PODCAST_WORKER_TIMEOUT_MS = 8_000L
    private const val PODCAST_QUICK_TIMEOUT_MS = 6_000L
    private const val PODCAST_LANDING_TIMEOUT_MS = 12_000L
    private const val PODCAST_SEARCH_TIMEOUT_MS = 6_000L
    private const val PODCAST_SHELF_MAX_ITEMS = 24

    /**
     * One catalogue stage, bounded, with no session-refresh retry: these
     * requests carry no session to refresh, and a 403 repeat only doubles
     * the wait. Failure returns empty shelves plus a diagnostic the tab
     * can show; only caller cancellation propagates.
     */
    private suspend fun podcastStage(
        stage: String,
        timeoutMs: Long,
        rawShelfCount: () -> Int? = { null },
        block: suspend () -> List<PodcastShelf>,
    ): PodcastCatalogResult = withContext(Dispatchers.IO) {
        val started = System.currentTimeMillis()
        try {
            val shelves = withTimeout(timeoutMs) { block() }
            Log.d(TAG, "podcasts:$stage ok")
            PodcastCatalogResult(
                shelves,
                listOf(
                    PodcastStageDiagnostic(
                        stage = stage,
                        ok = true,
                        durationMs = System.currentTimeMillis() - started,
                        detail = "${shelves.size} shelves",
                        rawShelfCount = rawShelfCount(),
                    ),
                ),
            )
        } catch (e: CancellationException) {
            if (e !is TimeoutCancellationException) throw e
            failureResult(stage, started, e, rawShelfCount())
        } catch (e: Exception) {
            failureResult(stage, started, e, rawShelfCount())
        }
    }

    private fun failureResult(
        stage: String,
        started: Long,
        e: Exception,
        rawShelfCount: Int?,
    ): PodcastCatalogResult {
        val status = (e as? ResponseException)?.response?.status?.value
        val message = (e.message ?: "")
            .replace(Regex("https?://\\S+"), "<url>")
            .take(120)
        val detail = buildString {
            if (status != null) append("HTTP $status ")
            append(e.javaClass.simpleName)
            if (message.isNotBlank()) append(": $message")
        }
        Log.w(TAG, "podcasts:$stage failed: $detail")
        return PodcastCatalogResult(
            emptyList(),
            listOf(
                PodcastStageDiagnostic(
                    stage = stage,
                    ok = false,
                    durationMs = System.currentTimeMillis() - started,
                    detail = detail,
                    rawShelfCount = rawShelfCount,
                ),
            ),
        )
    }

    /** Keep a shelf to what the tab can paint and the cache should hold. */
    fun trimPodcastShelf(shelf: PodcastShelf): PodcastShelf = shelf.copy(
        shows = shelf.shows.distinctBy { it.id }.take(PODCAST_SHELF_MAX_ITEMS),
        episodes = shelf.episodes.distinctBy { it.id }.take(PODCAST_SHELF_MAX_ITEMS),
    )

    /**
     * Quick paint: a popular-shows shelf leads alone when present.
     * Rotating category shelves paint under their own titles rather
     * than failing the stage — honest labels, never dressed as popular.
     */
    fun filterQuickPodcastShelves(
        shelves: List<PodcastShelf>,
    ): List<PodcastShelf> {
        val withShows = shelves.filter { it.shows.isNotEmpty() }
        val popular = withShows.filter { isPopularPodcastShelfTitle(it.title) }
        return (popular.ifEmpty { withShows }).map { trimPodcastShelf(it) }
    }

    fun isPopularPodcastShelfTitle(title: String): Boolean {
        val t = title.lowercase(Locale.ROOT)
        return "populer" in t || "popular" in t || "trending" in t ||
            "top shows" in t || "top podcasts" in t
    }

    private suspend fun <T> call(label: String, block: suspend () -> T): Result<T> =
        withContext(Dispatchers.IO) {
            runCatching { block() }.recoverCatching { failure ->
                // Context cookies can rotate while a process is alive. Refresh
                // once and retry; never loop or silently sign the listener out.
                val rejected = failure.message?.contains("401") == true ||
                    failure.message?.contains("403") == true ||
                    failure.message?.contains("rejected", true) == true
                if (!rejected || Innertube.cookie == null) throw failure
                Log.w(TAG, "$label rejected; refreshing active session context once")
                Innertube.refreshSessionScope()
                block()
            }
                // runCatching catches Throwable, cancellation included, which
                // would turn "the user typed another letter" into a failed
                // Result and put the abandoned request's error on screen.
                // Cancellation isn't this call's to answer for.
                .onFailure { if (it is CancellationException) throw it }
                .onSuccess { Log.d(TAG, "$label ok") }
                .onFailure { Log.w(TAG, "$label failed: ${it.message}") }
        }
}
