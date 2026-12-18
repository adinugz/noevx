package com.music.noevx.data.stats

import com.music.noevx.data.YtMusicRepository
import com.music.noevx.data.innertube.InnertubeParser
import com.music.noevx.data.model.ArtistPage
import com.music.noevx.data.model.HomeShelf
import com.music.noevx.data.model.MoodGenre
import com.music.noevx.data.model.MoodGenreSection
import com.music.noevx.data.model.ShelfItem
import com.music.noevx.data.model.Song
import com.music.noevx.data.model.applyContentFilters
import com.music.noevx.data.model.toShelfItem
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.exp
import kotlin.math.ln
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

/**
 * The home recommender, full engine.
 *
 * Adapted from Mochy Music's HomeRecommender
 * (github.com/realidkroo/mochy-music, GPL-3.0) — the ideas are the ones
 * Apple Music and Spotify are known for: shelves grown from a song, from
 * an artist, from a genre, and new releases from who you play. All of
 * them lean on what you play now over what you played months ago, skip
 * anything you skipped, keep songs you've heard to a few per row, and
 * spread a row across artists.
 *
 * What is Noevx's own here, and why it is not a copy:
 * - There is no Room behind Home. The profile is built from
 *   [ListeningStats] month buckets (per-day plays per track and per
 *   artist) instead of an event log — the day buckets are what make a
 *   90-day decayed score possible without one.
 * - Genres come from [ArtistFacts], which already resolves them through
 *   Last.fm with an iTunes fallback (Mochy's ArtistGenres.itunesGenre,
 *   same endpoint) while music plays. Nothing here calls iTunes itself.
 * - The network side is innertubex ([YtMusicRepository]), not Mochy's
 *   innertube: there is no related-page endpoint in this codebase, so
 *   BecauseYouLike grows from the autoplay queue ([YtMusicRepository.radio],
 *   which Autoplay already treats as "related"), and MoreLikeArtist
 *   grows from the radio of the artist's own top song, because
 *   [ArtistPage] carries no radio endpoint.
 * - Rows are [HomeShelf]s, titled so [HomeShelf.kind] reads them as
 *   RECOMMENDED, and they slot into the tail through the `recommended`
 *   parameter HomeScreen already takes.
 *
 * Every row is optional: a builder that finds nothing returns nothing,
 * and [arrange] drops anything left with fewer than four cards. A
 * fresh install, an offline load, or an artist with no genre simply
 * shows fewer rows rather than a broken one.
 */
object HomeRecommender {

    /** Content filters, read off AppSettings by the caller and passed in. */
    data class Filters(
        val explicit: Boolean = false,
        val video: Boolean = false,
        val shorts: Boolean = false,
        val ai: Boolean = false,
    )

    /**
     * Row titles, resolved by the caller from the app strings so they
     * follow the app language: [becauseLike] and [moreLike] are formats
     * with one %1$s slot for the seed song or artist; [tryNew] and
     * [becauseListen] are the plain labels of the genre rows, whose
     * title is the genre name itself; [newReleases] is a plain title.
     * Home reads the kind back off [HomeShelf.recommenderKind], never
     * by parsing the title.
     */
    data class Titles(
        val becauseLike: String,
        val moreLikeLabel: String,
        val tryNew: String,
        val becauseListen: String,
        val newReleases: String,
    )

    /** What you've been listening to, read once per load and shared by every row. */
    data class TasteProfile(
        /** Songs played in the last three months. */
        val heard: Set<String>,
        /** Songs you skipped lately; they never come back as a recommendation. */
        val avoidSongs: Set<String>,
        /** Artists you keep skipping, lowercased. */
        val avoidArtists: Set<String>,
        /** Songs to grow rows from, strongest first, one per artist. */
        val songSeeds: List<Song>,
        /** Your top artists by listening time this month. */
        val topArtists: List<TopArtist>,
        /** Each top artist's strongest song, by lowercase artist name. */
        val topSongByArtist: Map<String, Song>,
    )

    /** One top artist: the name, the page that opens them, and the time behind the rank. */
    data class TopArtist(
        val name: String,
        val browseId: String?,
        val ms: Long,
        val art: String?,
    )

    private enum class Kind {
        BecauseYouLike,
        MoreLikeArtist,
        YourGenre,
        NewGenre,
        NewFromArtists,
    }

    /** How far back the profile reaches. */
    private const val PROFILE_DAYS = 90.0

    /** A play today counts 1, two weeks ago about a third, three months ago next to nothing. */
    private const val HALF_LIFE_DAYS = 14.0

    /** A like says more than a play; the newest likes count. */
    private const val LIKE_BONUS = 1.5

    /** Most recent likes that add to the score. */
    private const val MAX_LIKES = 50

    /** Songs to grow rows from. */
    private const val SEED_COUNT = 8

    /** Strongest songs considered for seeds, before the weighted draw. */
    private const val SEED_CANDIDATES = 14

    /** Your top artists by listening time this month. */
    private const val TOP_ARTISTS = 14

    /** Artists considered for genre matching. */
    private const val GENRE_ARTISTS = 12

    /** Artists considered for new releases. */
    private const val NEW_RELEASE_ARTISTS = 8

    /** Artists considered for MoreLike rows. */
    private const val MORE_LIKE_ARTISTS = 8

    /** Most genre rows on one load: your genres, then new ones. */
    private const val MAX_GENRE_ROWS = 5

    /** Most of your own genres among the genre rows. */
    private const val MAX_YOUR_GENRES = 3

    /** A row thinner than this is dropped rather than shown half-empty. */
    private const val MIN_ROW_SIZE = 4

    /** Skips that put an artist on the avoid list. */
    private const val SKIP_ARTIST_THRESHOLD = 3

    /** Parallel network requests; Mochy's bound. */
    private val gate = Semaphore(4)

    /**
     * The full pipeline: profile, one network round per row kind, then
     * [arrange]. Loads the listening buckets itself (IO), so the caller
     * only passes what it already holds — the liked songs and the filter
     * switches. An empty list means no signal or no network, never a
     * crash; the caller keeps the previous rows in that case.
     */
    suspend fun recommend(
        likedSongs: List<Song>,
        filters: Filters,
        titles: Titles,
    ): List<HomeShelf> {
        val buckets = withContext(Dispatchers.IO) { ListeningStats.exportAll() }
        val profile = profile(buckets, likedSongs)
        // No early return on an empty profile: the genre rows do not need
        // one — "Coba sesuatu yang baru" is five fresh genres off the
        // mood grid, and a fresh install's only rows. The other kinds
        // map over empty seeds and come back empty on their own.
        return coroutineScope {
            val pages = ArtistPages(this)
            val because = async(Dispatchers.IO) { becauseYouLike(profile, filters, titles) }
            val more = async(Dispatchers.IO) { moreLike(profile, pages, filters, titles) }
            val genres = async(Dispatchers.IO) { genreRows(profile, filters, titles) }
            val fresh = async(Dispatchers.IO) { newFromArtists(profile, pages, titles) }
            val (yours, newGenres) = genres.await()
            val parts = mapOf(
                Kind.BecauseYouLike to because.await(),
                Kind.MoreLikeArtist to more.await(),
                Kind.YourGenre to yours,
                Kind.NewGenre to newGenres,
                Kind.NewFromArtists to listOfNotNull(fresh.await()),
            )
            arrange(parts)
                .applyContentFilters(filters.explicit, filters.video, filters.shorts, filters.ai)
                .filter { it.items.size >= MIN_ROW_SIZE }
        }
    }

    /**
     * Scores ninety days of plays with exponential decay, adds the newest
     * likes, and reads the skips. Pure computation off the buckets, so it
     * runs on Default rather than on the caller's thread.
     */
    suspend fun profile(buckets: List<StoredBucket>, likedSongs: List<Song>): TasteProfile =
        withContext(Dispatchers.Default) {
            val nowMs = System.currentTimeMillis()
            val scores = HashMap<String, Double>()
            val songs = HashMap<String, Song>()
            fun addScore(id: String, song: Song, ageDays: Double, weight: Double) {
                if (ageDays < -1.0 || ageDays > PROFILE_DAYS) return
                scores.merge(id, weight * exp(-ageDays / HALF_LIFE_DAYS), Double::plus)
                songs.putIfAbsent(id, song)
            }
            buckets.forEach { bucket ->
                bucket.tracks.forEach { track ->
                    val song = track.toSong()
                    if (track.days.isNotEmpty()) {
                        track.days.forEach { (dateStr, day) ->
                            val dayMs = runCatching {
                                LocalDate.parse(dateStr).atStartOfDay(ZoneId.systemDefault())
                                    .toInstant().toEpochMilli()
                            }.getOrNull() ?: return@forEach
                            val ageDays = (nowMs - dayMs) / 86_400_000.0
                            if (day.plays > 0) addScore(track.id, song, ageDays, day.plays.toDouble())
                        }
                    } else if (track.last > 0) {
                        // Filed before day buckets existed: the last play
                        // is all the recency there is, so the whole total
                        // is scored at that age rather than spread by day.
                        val ageDays = (nowMs - track.last) / 86_400_000.0
                        addScore(track.id, song, ageDays, track.plays.toDouble())
                    }
                }
            }
            // A like says more than a play. The Liked Music playlist is
            // served newest first, so the first fifty are the newest fifty.
            likedSongs.take(MAX_LIKES).forEach { song ->
                scores.merge(song.videoId, LIKE_BONUS, Double::plus)
                songs.putIfAbsent(song.videoId, song)
            }

            val songById: Map<String, Song> = songs +
                likedSongs.associateBy { it.videoId }
            val recentSkips = ListeningSignals.recentSkips()
            val avoidSongs = recentSkips.mapTo(HashSet()) { it.songId }
            val artistSkipCounts = HashMap<String, Int>()
            recentSkips.forEach { skip ->
                songById[skip.songId]?.let { song ->
                    primaryName(song)?.lowercase()?.let { name ->
                        artistSkipCounts.merge(name, 1, Int::plus)
                    }
                }
            }
            val avoidArtists = artistSkipCounts
                .filterValues { it >= SKIP_ARTIST_THRESHOLD }
                .keys

            val ranked = scores.entries
                .sortedByDescending { it.value }
                .mapNotNull { (id, score) -> songs[id]?.let { it to score } }
            val seedCandidates = ranked
                .filter { (song, _) ->
                    song.localUri == null && song.videoId !in avoidSongs &&
                        artistNames(song).none { it.lowercase() in avoidArtists }
                }
                .distinctBy { (song, _) -> primaryName(song)?.lowercase() ?: song.videoId }
                .take(SEED_CANDIDATES)
            val songSeeds = weightedSample(seedCandidates, SEED_COUNT)

            val topSongByArtist = LinkedHashMap<String, Song>()
            ranked.forEach { (song, _) ->
                primaryName(song)?.lowercase()?.let { name ->
                    topSongByArtist.putIfAbsent(name, song)
                }
            }

            val artistMs = HashMap<String, ArtistAcc>()
            buckets.forEach { bucket ->
                bucket.artists.forEach { entry ->
                    val key = entry.name.lowercase()
                    val ms30 = if (entry.days.isNotEmpty()) {
                        entry.days.entries.sumOf { (dateStr, day) ->
                            val dayMs = runCatching {
                                LocalDate.parse(dateStr).atStartOfDay(ZoneId.systemDefault())
                                    .toInstant().toEpochMilli()
                            }.getOrNull() ?: return@sumOf 0L
                            val ageDays = (nowMs - dayMs) / 86_400_000.0
                            if (ageDays in -1.0..30.0) day.ms else 0L
                        }
                    } else {
                        // No day split on old entries: the all-time total
                        // is all there is, so it stands in unwidowed.
                        entry.ms
                    }
                    if (ms30 > 0) {
                        val acc = artistMs.getOrPut(key) { ArtistAcc(entry.name) }
                        acc.ms += ms30
                        if (acc.id == null) acc.id = entry.id
                        if (acc.art == null) acc.art = entry.art
                    }
                }
            }
            val topArtists = artistMs.values
                .sortedByDescending { it.ms }
                .filter { it.name.lowercase() !in avoidArtists }
                .take(TOP_ARTISTS)
                .map { acc ->
                    TopArtist(
                        name = acc.name,
                        browseId = acc.id ?: ArtistFacts.browseIdFor(acc.name),
                        ms = acc.ms,
                        art = ArtistFacts.imageFor(acc.name) ?: acc.art,
                    )
                }

            TasteProfile(
                heard = scores.keys,
                avoidSongs = avoidSongs,
                avoidArtists = avoidArtists,
                songSeeds = songSeeds,
                topArtists = topArtists,
                topSongByArtist = topSongByArtist,
            )
        }

    /** "Because you like <song>": the song's autoplay queue, mostly new to you. */
    private suspend fun becauseYouLike(
        profile: TasteProfile,
        filters: Filters,
        titles: Titles,
    ): List<HomeShelf> =
        coroutineScope {
            profile.songSeeds.map { seed ->
                async(Dispatchers.IO) {
                    gate.withPermit {
                        val queue = YtMusicRepository.radio(seed.videoId).getOrNull()
                            ?: return@withPermit null
                        val songs = pick(
                            queue.filter { it.videoId != seed.videoId },
                            profile, filters.explicit, limit = 10, perArtist = 2,
                        )
                        if (songs.isEmpty()) return@withPermit null
                        HomeShelf(
                            title = titles.becauseLike.format(seed.title),
                            items = songs.map { it.toShelfItem() },
                            recommenderKind = "because_like",
                            reasonSeed = seed.title,
                        )
                    }
                }
            }.awaitAll().filterNotNull()
        }

    /**
     * "More like <artist>": the radio of the artist's own strongest song,
     * minus the artist, one song per artist — plus the playlists the
     * artist's page files them under, when the page carries any.
     */
    private suspend fun moreLike(
        profile: TasteProfile,
        pages: ArtistPages,
        filters: Filters,
        titles: Titles,
    ): List<HomeShelf> =
        coroutineScope {
            profile.topArtists.take(MORE_LIKE_ARTISTS).map { artist ->
                async(Dispatchers.IO) {
                    val topSong = profile.topSongByArtist[artist.name.lowercase()]
                        ?: return@async null
                    val queue = gate.withPermit {
                        YtMusicRepository.radio(topSong.videoId).getOrNull()
                    }.orEmpty()
                    val others = queue.filter { song ->
                        song.videoId != topSong.videoId &&
                            song.artistId != artist.browseId &&
                            song.artists.none { it.browseId == artist.browseId } &&
                            artistNames(song).none { it.equals(artist.name, ignoreCase = true) }
                    }
                    val songs = pick(others, profile, filters.explicit, limit = 12, perArtist = 1)
                    if (songs.isEmpty()) return@async null
                    val browseId = pages.idFor(artist)
                    val playlists = browseId?.let { pages.page(it) }
                        ?.sections
                        ?.firstOrNull { section ->
                            section.items.isNotEmpty() &&
                                section.items.all { it.isPlaylist }
                        }
                        ?.items.orEmpty()
                        .take(2)
                    HomeShelf(
                        // Mochy: the row is titled with the artist name
                        // alone, and the label above it says what the row
                        // is — "Lainnya seperti". The old one-line
                        // "Lebih banyak seperti <artis>" hid the row from
                        // anyone looking for Mochy's wording.
                        title = artist.name,
                        subtitle = titles.moreLikeLabel,
                        items = mix(songs.map { it.toShelfItem() }, playlists),
                        moreBrowseId = browseId,
                        recommenderKind = "more_like",
                        reasonSeed = artist.name,
                    )
                }
            }.awaitAll().filterNotNull()
        }

    /**
     * Genre rows: up to three your top artists are filed under
     * ([ArtistFacts] knows an artist's genre; YouTube doesn't), weighted
     * by listening time, and the rest ones you don't play yet. A genre
     * with no matching tile, or an artist with no genre yet, simply votes
     * for nothing — the row is optional either way.
     */
    private suspend fun genreRows(
        profile: TasteProfile,
        filters: Filters,
        titles: Titles,
    ): Pair<List<HomeShelf>, List<HomeShelf>> {
        val sections = YtMusicRepository.moodAndGenres().getOrNull().orEmpty()
        val genreSection = pickGenreSection(sections) ?: return emptyList<HomeShelf>() to emptyList()
        val tiles = genreSection.items
        if (tiles.isEmpty()) return emptyList<HomeShelf>() to emptyList()

        val weights = HashMap<MoodGenre, Long>()
        profile.topArtists.take(GENRE_ARTISTS).forEach { artist ->
            ArtistFacts.genresFor(artist.name).forEach { genre ->
                val tile = matchGenreTile(genre, tiles) ?: return@forEach
                weights[tile] = (weights[tile] ?: 0L) + artist.ms.coerceAtLeast(1)
            }
        }
        val yours = weights.entries.sortedByDescending { it.value }
            .take(MAX_YOUR_GENRES).map { it.key }
        val fresh = tiles.filter { it !in yours }.shuffled()
            .take((MAX_GENRE_ROWS - yours.size).coerceAtLeast(0))

        return coroutineScope {
            val yoursRows = yours.map { tile ->
                async(Dispatchers.IO) { genreRow(tile, profile, filters, titles, "your_genre") }
            }.awaitAll().filterNotNull()
            val freshRows = fresh.map { tile ->
                async(Dispatchers.IO) { genreRow(tile, profile, filters, titles, "new_genre") }
            }.awaitAll().filterNotNull()
            yoursRows to freshRows
        }
    }

    private suspend fun genreRow(
        tile: MoodGenre,
        profile: TasteProfile,
        filters: Filters,
        titles: Titles,
        kind: String,
    ): HomeShelf? {
        val shelves = gate.withPermit {
            YtMusicRepository.moodGenreShelves(tile.browseId, tile.params).getOrNull()
        }.orEmpty()
        val songs = pick(
            shelves.flatMap { it.items }.mapNotNull { it.toSongOrNull() }
                .take(40).shuffled(),
            profile, filters.explicit, limit = 9, perArtist = 2,
        )
        if (songs.isEmpty()) return null
        val playlists = shelves
            .firstOrNull { shelf -> shelf.items.isNotEmpty() && shelf.items.all { it.isPlaylist } }
            ?.items.orEmpty().shuffled().take(3)
        return HomeShelf(
            // Mochy: the row is titled with the genre name alone, and
            // the label above it says what the row is — "Try something
            // new" for fresh genres, "Because you listen to" for genres
            // the listener already plays. The old "Rekomendasi untuk
            // kamu: [Genre]" format hid the label entirely.
            title = tile.title,
            subtitle = if (kind == "new_genre") titles.tryNew else titles.becauseListen,
            items = mix(songs.map { it.toShelfItem() }, playlists),
            moreBrowseId = tile.browseId,
            moreParams = tile.params,
            recommenderKind = kind,
        )
    }

    /** The newest singles and albums of the artists you play most, this year and last. */
    private suspend fun newFromArtists(
        profile: TasteProfile,
        pages: ArtistPages,
        titles: Titles,
    ): HomeShelf? {
        val artistPages = coroutineScope {
            profile.topArtists.take(NEW_RELEASE_ARTISTS).map { artist ->
                async(Dispatchers.IO) { pages.idFor(artist)?.let { pages.page(it) } }
            }.awaitAll()
        }.filterNotNull()
        val since = LocalDate.now().year - 1
        val releases = artistPages.flatMap { page ->
            // "Albums" and "Singles & EPs" list the newest first; an item
            // is an album when its browse id wears the MPRE prefix.
            page.sections
                .filter { section ->
                    section.items.isNotEmpty() &&
                        section.items.all { it.browseId?.startsWith("MPRE") == true }
                }
                .flatMap { it.items.take(2) }
        }
            .filter { item ->
                val year = item.yearFromSubtitle()
                year == null || year >= since
            }
            .distinctBy { it.browseId }
            .sortedByDescending { it.yearFromSubtitle() ?: 0 }
            .take(12)
        if (releases.size < 3) return null
        return HomeShelf(
            title = titles.newReleases,
            items = releases,
            recommenderKind = "new_releases",
        )
    }

    /**
     * Mostly songs you haven't heard, plus a few you have so the row still
     * feels like you. Nothing you skipped, no videos (these are song
     * rows), and only [perArtist] songs from any one artist.
     */
    private fun pick(
        songs: List<Song>,
        profile: TasteProfile,
        hideExplicit: Boolean,
        limit: Int,
        perArtist: Int,
    ): List<Song> {
        val usable = songs
            .filter { song ->
                !song.isVideo && song.videoId !in profile.avoidSongs &&
                    !(hideExplicit && song.isExplicit == true) &&
                    artistNames(song).none { it.lowercase() in profile.avoidArtists }
            }
            .distinctBy { it.videoId }
        val (heard, unheard) = usable.partition { it.videoId in profile.heard }
        val familiar = (limit / 4).coerceAtLeast(1)
        val chosen = unheard.take(limit * 2).shuffled()
            .take(limit - minOf(familiar, heard.size)) +
            heard.shuffled().take(familiar)
        val perArtistCount = HashMap<String, Int>()
        return chosen.shuffled().filter { song ->
            val artist = primaryName(song)?.lowercase() ?: return@filter true
            val count = perArtistCount.merge(artist, 1, Int::plus) ?: 1
            count <= perArtist
        }
    }

    /**
     * Puts the rows in the order Home shows them: an artist row and a
     * genre row in turn, new releases after the first round, the new
     * genres last, and the song rows after that. A song only shows up in
     * the first row that has it, and a row left with fewer than four
     * cards is dropped.
     */
    private fun arrange(parts: Map<Kind, List<HomeShelf>>): List<HomeShelf> {
        val rounds = listOf(
            Kind.MoreLikeArtist,
            Kind.YourGenre,
        ).map { ArrayDeque(parts[it].orEmpty()) }
        val ordered = buildList {
            var first = true
            while (rounds.any { it.isNotEmpty() }) {
                rounds.forEach { queue -> queue.removeFirstOrNull()?.let(::add) }
                if (first) addAll(parts[Kind.NewFromArtists].orEmpty())
                first = false
            }
            if (first) addAll(parts[Kind.NewFromArtists].orEmpty())
            addAll(parts[Kind.NewGenre].orEmpty())
            addAll(parts[Kind.BecauseYouLike].orEmpty())
        }
        val seen = HashSet<String>()
        return ordered.mapNotNull { shelf ->
            val items = shelf.items.filter { seen.add(it.key) }
            if (items.size >= MIN_ROW_SIZE) shelf.copy(items = items) else null
        }
    }

    /** A playlist after every three songs, the rest of the playlists at the end. */
    private fun mix(songs: List<ShelfItem>, playlists: List<ShelfItem>): List<ShelfItem> =
        buildList {
            var next = 0
            songs.forEachIndexed { index, song ->
                add(song)
                if (index % 3 == 2 && next < playlists.size) add(playlists[next++])
            }
            addAll(playlists.drop(next))
        }

    /**
     * [count] picks where a stronger score is likelier to win but never
     * certain to, so a refresh doesn't grow every row from the same few
     * songs (Efraimidis-Spirakis weighted sampling).
     */
    private fun <T> weightedSample(candidates: List<Pair<T, Double>>, count: Int): List<T> =
        candidates
            .map { (item, weight) -> item to ln(Random.nextDouble(1e-9, 1.0)) / weight.coerceAtLeast(1e-6) }
            .sortedByDescending { it.second }
            .take(count)
            .map { it.first }

    /**
     * One artist's page per load, shared by every row that needs it.
     * A failed fetch is evicted, so the next row that asks retries it
     * instead of caching the failure.
     */
    private class ArtistPages(private val scope: CoroutineScope) {
        private val cache = ConcurrentHashMap<String, Deferred<ArtistPage?>>()
        private val idCache = ConcurrentHashMap<String, String>()

        suspend fun page(browseId: String): ArtistPage? {
            // One page per artist visit, but never evicted: bound it to 50.
            // Only finished fetches are evicted; in-flight ones are left alone.
            if (cache.size > 50) {
                val it = cache.entries.iterator()
                while (it.hasNext()) {
                    if (it.next().value.isCompleted) it.remove()
                }
            }
            val deferred = cache.getOrPut(browseId) {
                scope.async(Dispatchers.IO) {
                    YtMusicRepository.artistPage(browseId).getOrNull()
                }
            }
            val page = runCatching { deferred.await() }.getOrNull()
            if (page == null) cache.remove(browseId, deferred)
            return page
        }

        /** The page id for an artist: stored, then ArtistFacts, then search. */
        suspend fun idFor(artist: TopArtist): String? {
            artist.browseId?.let { return it }
            ArtistFacts.browseIdFor(artist.name)?.let { return it }
            val key = artist.name.lowercase()
            idCache[key]?.let { return it }
            val found = YtMusicRepository.findArtistPageId(artist.name).getOrNull()
            if (found != null) {
                if (idCache.size >= 100) {
                    val drop = idCache.keys.iterator()
                    var removed = 0
                    while (drop.hasNext() && removed < 20) {
                        drop.next()
                        drop.remove()
                        removed++
                    }
                }
                idCache[key] = found
            }
            return found
        }
    }

    private class ArtistAcc(val name: String) {
        var ms: Long = 0L
        var id: String? = null
        var art: String? = null
    }

    private fun TrackEntry.toSong(): Song = Song(
        videoId = id,
        title = title,
        artist = artist,
        thumbnailUrl = art,
        artistId = artistId,
        albumId = albumId,
        albumName = album,
    )

    /** A shelf card back as a song, when it is one — playlist and album cards have no video id. */
    private fun ShelfItem.toSongOrNull(): Song? {
        val id = videoId ?: return null
        return Song(
            videoId = id,
            title = title,
            artist = InnertubeParser.artistFromSubtitle(subtitle),
            thumbnailUrl = thumbnailUrl,
            isExplicit = isExplicit,
            isVideo = isVideo,
        )
    }

    /** Every name a song can be filed under: its byline plus its credits. */
    private fun artistNames(song: Song): List<String> {
        val credited = song.artists.map { it.name }
        return if (song.artist.isNotBlank()) {
            listOf(song.artist) + credited.filter { it != song.artist }
        } else {
            credited
        }
    }

    /** The lead artist: the first credit, else the first name on the byline. */
    private fun primaryName(song: Song): String? =
        song.artists.firstOrNull()?.name?.takeIf { it.isNotBlank() }
            ?: ListeningStats.primaryArtist(song.artist)

    /** A card that opens a playlist rather than a track or an album. */
    private val ShelfItem.isPlaylist: Boolean
        get() {
            val id = browseId
            return videoId == null && id != null &&
                (id.startsWith("VL") || id.startsWith("PL"))
        }

    /** Identity for the dedupe in [arrange]: the track, the page, or the title. */
    private val ShelfItem.key: String
        get() = videoId ?: browseId ?: title

    /** The release year off an album card's subtitle ("Album • 2025"), when it states one. */
    private fun ShelfItem.yearFromSubtitle(): Int? =
        YEAR_IN_SUBTITLE.find(subtitle)?.value?.toIntOrNull()

    private val YEAR_IN_SUBTITLE = Regex("\\b(?:19|20)\\d{2}\\b")

    // ── Genre grid ──────────────────────────────────────────────────────────

    /**
     * The grid section that reads as genres rather than moods: the one
     * whose buttons are mostly genre names. Falls back to a section
     * titled like genres, then to the first section — the grid is
     * server-defined, so a strict title match would break on locale.
     */
    private fun pickGenreSection(sections: List<MoodGenreSection>): MoodGenreSection? {
        if (sections.isEmpty()) return null
        if (sections.size == 1) return sections[0]
        val best = sections.maxByOrNull { section ->
            section.items.count { normalizeGenre(it.title) in GENRE_WORDS }
        }
        if (best != null && best.items.count { normalizeGenre(it.title) in GENRE_WORDS } > 0) {
            return best
        }
        return sections.firstOrNull { it.title.contains("genre", ignoreCase = true) }
            ?: sections[0]
    }

    /** An artist's genre on the grid: exact first, then the longest tile it contains or sits in. */
    private fun matchGenreTile(genre: String, tiles: List<MoodGenre>): MoodGenre? {
        val want = normalizeGenre(genre)
        if (want.isBlank()) return null
        tiles.firstOrNull { normalizeGenre(it.title) == want }?.let { return it }
        return tiles
            .filter { tile ->
                val title = normalizeGenre(tile.title)
                title.isNotEmpty() && (want.contains(title) || title.contains(want))
            }
            .maxByOrNull { normalizeGenre(it.title).length }
    }

    /** Lowercase, punctuation stripped: "Hip-Hop" and "hip hop" are the same genre. */
    private fun normalizeGenre(title: String): String =
        title.lowercase().replace(Regex("[^a-z0-9]"), "")

    /**
     * Genre names, normalised the same way — "R&B" reads as "rb",
     * "Indo Pop" as "indopop". Only used to tell the genre grid from
     * the moods grid, so it is deliberately a broad net, not a taxonomy.
     */
    private val GENRE_WORDS = setOf(
        "pop", "indopop", "kpop", "jpop", "mandopop", "cantopop", "thaipop", "malaypop",
        "rock", "alternativerock", "indierock", "poprock", "hardrock", "punkrock",
        "psychedelicrock", "progressiverock", "metal", "heavymetal", "deathmetal",
        "blackmetal", "punk", "indie", "indiepop", "folk", "country", "americana",
        "jazz", "blues", "soul", "funk", "rb", "hiphop", "trap", "rap",
        "electronic", "edm", "dance", "house", "techno", "dubstep", "drumbass",
        "lofi", "ambient", "classical", "latin", "reggae", "dangdut", "koplo",
        "keroncong", "campursari", "gambus", "qasidah", "nasyid", "gospel",
        "christian", "worship", "acoustic", "alternative", "grunge", "emo", "ska",
        "soundtrack", "kids", "world", "african", "arabic", "indian", "sunda",
        "jawa", "comedy", "disco", "newwave", "synthpop", "dreampop", "shoegaze",
        "postpunk", "britpop", "hardcore", "bossanova", "samba", "tango",
        "flamenco", "celtic", "bluegrass", "motown",
    )
}
