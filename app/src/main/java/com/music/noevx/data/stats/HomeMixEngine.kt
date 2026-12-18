package com.music.noevx.data.stats

import com.music.noevx.data.model.HomeMixes
import com.music.noevx.data.model.Song
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * The two mixes at the head of Home, scored on-device from [ListeningStats].
 *
 * The recipe is PixelMusic's (its `DailyMixManager`): every song in the pool
 * is ranked by a weighted score — how much its artist is listened to, how
 * often and how long the song itself has been played, how long since it was
 * last heard, how new it is to the listener, and whether it is a favourite —
 * and the two mixes are different readings of that one ranking. Daily Mix
 * draws from the ranking's head, which leans familiar; Your Mix is cut in
 * sections (favourites, then the core ranking, then a discovery tail scored
 * on *low* familiarity and novelty), so it is not just the same list again.
 *
 * Two adaptations for a streaming catalogue. There is no genre metadata on a
 * streamed track, so the genre term is dropped and its weight redistributed
 * onto artist affinity — which is the split PixelMusic itself uses for songs
 * whose genre is unknown. And "date added" becomes "first played": the day
 * the track first appears in the listening history is the day it entered
 * this listener's library, which is what the novelty score is after.
 *
 * The ranking alone does not make the mix, though: a ranking of a stable
 * history is itself stable, so reading the top off it day after day showed
 * the same songs every morning. Instead each roll is a weighted lottery
 * over the ranking — candidates draw a key `u^(1/w)` from their score
 * (Efraimidis–Spirakis), so favourites are favoured but never guaranteed,
 * and the set itself turns over between rolls. Songs the previous roll
 * dealt are cooled down before the draw, which keeps a roll from simply
 * re-dealing the last one. The roll is seeded by the caller (the day for
 * the automatic roll, fresh randomness for a manual one) and persisted by
 * the caller, so a day shows one roll, not a new one per visit.
 */
object HomeMixEngine {

    /** Below this many distinct songs there is nothing worth calling a mix. */
    const val MIN_POOL = 10

    private const val DAILY_LIMIT = 30
    private const val YOUR_LIMIT = 24

    /** Daily Mix draws from this many of the ranking's head. */
    private const val DAILY_CANDIDATES = 70

    /** How hard the previous roll's songs are cooled before the next draw. */
    private const val DAILY_COOLDOWN = 0.6
    private const val YOUR_COOLDOWN = 0.75

    /**
     * A lottery weight's floor. Scores run 0..~1.1, and a weight of exactly
     * zero would strike a song from the draw entirely; the floor keeps even
     * the ranking's tail a small, real chance.
     */
    private const val MIN_WEIGHT = 0.05

    /**
     * Builds both mixes from [pool], or null while the pool is under
     * [MIN_POOL] — the caller renders Home exactly as it does today then.
     *
     * [pool] is every playable song the mixes may draw on (listening history,
     * liked songs, the loaded home feed), [engagement] the per-song totals
     * for the ones that have been played, [favoriteIds] the liked video ids.
     * [rollSeed] seeds this roll's lottery, and the [previousDailyIds] /
     * [previousYoursIds] are the songs the last roll of each mix dealt —
     * they enter this draw cooled down, so the new roll turns over instead
     * of repeating.
     */
    fun build(
        pool: List<Song>,
        engagement: List<SongEngagement>,
        favoriteIds: Set<String>,
        rollSeed: Long,
        previousDailyIds: Set<String> = emptySet(),
        previousYoursIds: Set<String> = emptySet(),
    ): HomeMixes? {
        val songs = pool.filter { it.videoId.isNotBlank() }.distinctBy { it.videoId }
        if (songs.size < MIN_POOL) return null
        val statsById = engagement.associateBy { it.song.videoId }
        val random = java.util.Random(rollSeed)

        val dailyRanked = rank(songs, statsById, favoriteIds)
        val daily = weightedPick(
            candidates = dailyRanked.take(DAILY_CANDIDATES),
            weightOf = { ranked ->
                ranked.finalScore *
                    if (ranked.song.videoId in previousDailyIds) DAILY_COOLDOWN else 1.0
            },
            favoriteIds = favoriteIds,
            limit = DAILY_LIMIT,
            random = random,
        )
        val dailyIds = daily.mapTo(HashSet()) { it.videoId }

        // Your Mix is drawn from what Daily Mix left: the two cards sit one
        // above the other, and a song in both is a wasted slot in each.
        val yourPool = songs.filterNot { it.videoId in dailyIds }
        val yourRanked = rank(yourPool, statsById, favoriteIds)
        val yours = buildYourMix(yourRanked, favoriteIds, previousYoursIds, YOUR_LIMIT, random)

        if (daily.isEmpty() || yours.isEmpty()) return null
        return HomeMixes(daily = daily, yours = yours)
    }

    /** Your Mix's three sections, in PixelMusic's proportions. */
    private fun buildYourMix(
        ranked: List<Ranked>,
        favoriteIds: Set<String>,
        previousIds: Set<String>,
        limit: Int,
        random: java.util.Random,
    ): List<Song> {
        if (ranked.isEmpty()) return emptyList()
        val favoriteSize = (limit * 0.3).toInt().coerceAtLeast(5).coerceAtMost(limit)
        val coreSize = (limit * 0.45).toInt().coerceAtLeast(10).coerceAtMost(limit)
        val discoverySize = (limit - favoriteSize - coreSize).coerceAtLeast(0)

        val counts = HashMap<String, Int>()
        val picked = LinkedHashMap<String, Song>()
        fun take(candidates: List<Ranked>, size: Int) {
            pickWithDiversity(candidates, favoriteIds, size, counts)
                .forEach { picked[it.videoId] = it }
        }
        fun draw(candidates: List<Ranked>, size: Int, weightOf: (Ranked) -> Double) {
            weightedPick(candidates, weightOf, favoriteIds, size, random, counts)
                .forEach { picked[it.videoId] = it }
        }
        fun cooled(ranked: Ranked, base: Double): Double =
            base * if (ranked.song.videoId in previousIds) YOUR_COOLDOWN else 1.0
        // The favourites head is read straight off the ranking — it is the
        // stable part of the mix, the part that says whose mix this is.
        // Core and discovery are drawn, cooled against the last roll.
        take(ranked.filter { it.song.videoId in favoriteIds }, favoriteSize)
        draw(ranked.filterNot { it.song.videoId in picked }, coreSize) {
            cooled(it, it.finalScore)
        }
        draw(
            ranked.filterNot { it.song.videoId in picked }
                .sortedByDescending { it.discoveryScore },
            discoverySize,
        ) { cooled(it, it.discoveryScore) }
        // Short sections (a pool with three favourites) are filled from the
        // ranking rather than leaving the card thin.
        if (picked.size < limit) {
            take(ranked.filterNot { it.song.videoId in picked }, limit - picked.size)
        }
        return picked.values.take(limit)
    }

    private fun rank(
        songs: List<Song>,
        statsById: Map<String, SongEngagement>,
        favoriteIds: Set<String>,
    ): List<Ranked> {
        if (songs.isEmpty()) return emptyList()
        val now = System.currentTimeMillis()

        val artistAffinity = HashMap<String, Double>()
        val favoriteArtistWeights = HashMap<String, Int>()
        var maxPlays = 1
        var maxMs = 1L
        songs.forEach { song ->
            val stats = statsById[song.videoId]
            if (stats != null) {
                if (stats.plays > maxPlays) maxPlays = stats.plays
                if (stats.ms > maxMs) maxMs = stats.ms
                val weight = stats.plays.toDouble() + stats.ms / 60_000.0
                if (weight > 0) artistAffinity.merge(artistKey(song), weight, Double::plus)
            }
            if (song.videoId in favoriteIds) {
                favoriteArtistWeights.merge(artistKey(song), 1, Int::plus)
            }
        }
        val maxArtistAffinity = artistAffinity.values.maxOrNull()?.takeIf { it > 0 } ?: 1.0
        val maxFavoriteArtist = favoriteArtistWeights.values.maxOrNull()?.takeIf { it > 0 } ?: 1

        return songs.map { song ->
            val stats = statsById[song.videoId]
            val playScore = (stats?.plays?.toDouble() ?: 0.0) / maxPlays
            val durationScore = (stats?.ms?.toDouble() ?: 0.0) / maxMs
            val affinity = (playScore * 0.7 + durationScore * 0.3).coerceIn(0.0, 1.0)
            val artistPreference = (artistAffinity[artistKey(song)] ?: 0.0) / maxArtistAffinity
            val favoriteArtistPreference =
                (favoriteArtistWeights[artistKey(song)]?.toDouble() ?: 0.0) / maxFavoriteArtist
            // PixelMusic's split for a song with no genre: the genre term's
            // weight lands on the artist instead.
            val preference = artistPreference * 0.6 + favoriteArtistPreference * 0.4
            val recency = recencyScore(stats?.lastPlayedMs, now)
            val novelty = noveltyScore(stats?.firstPlayedMs ?: 0L, now)
            val favorite = if (song.videoId in favoriteIds) 1.0 else 0.0
            val baseline = if (stats == null) 0.1 else 0.0
            val final = preference * 0.45 + affinity * 0.25 + recency * 0.15 +
                favorite * 0.1 + novelty * 0.05 + baseline
            val discovery = (1.0 - affinity).coerceIn(0.0, 1.0) * 0.6 +
                novelty * 0.25 + preference * 0.15
            Ranked(
                song = song,
                finalScore = if (final.isNaN() || final.isInfinite()) 0.0 else final,
                discoveryScore = if (discovery.isNaN() || discovery.isInfinite()) 0.0 else discovery,
            )
        }.sortedWith(compareByDescending<Ranked> { it.finalScore }.thenBy { it.song.videoId })
    }

    /**
     * Draws up to [limit] songs from [candidates] by weighted sampling
     * without replacement (Efraimidis–Spirakis: each candidate's key is
     * `u^(1/w)` for a uniform `u`, and the highest keys win — the chance of
     * being dealt in runs with the weight, but nothing is guaranteed a
     * seat). The draw's order then goes through the same diversity caps as
     * a straight ranking read, so an artist still can't flood the mix.
     */
    private fun weightedPick(
        candidates: List<Ranked>,
        weightOf: (Ranked) -> Double,
        favoriteIds: Set<String>,
        limit: Int,
        random: java.util.Random,
        counts: MutableMap<String, Int> = HashMap(),
    ): List<Song> {
        if (limit <= 0 || candidates.isEmpty()) return emptyList()
        val keyed = candidates
            .map { ranked ->
                val weight = weightOf(ranked).coerceAtLeast(MIN_WEIGHT)
                val key = Math.pow(random.nextDouble().coerceIn(1e-9, 1.0), 1.0 / weight)
                ranked to key
            }
            .sortedByDescending { it.second }
            .map { it.first }
        return pickWithDiversity(keyed, favoriteIds, limit, counts)
    }

    /**
     * Takes up to [limit] songs off [ranked] holding each artist to a cap —
     * three for a favourite, two otherwise, as in PixelMusic — then, if the
     * caps starved the list, fills the remainder in ranking order without
     * them. [counts] carries an artist's tally across calls, so Your Mix's
     * sections share one budget.
     */
    private fun pickWithDiversity(
        ranked: List<Ranked>,
        favoriteIds: Set<String>,
        limit: Int,
        counts: MutableMap<String, Int> = HashMap(),
    ): List<Song> {
        if (limit <= 0 || ranked.isEmpty()) return emptyList()
        val picked = mutableListOf<Song>()
        for (candidate in ranked) {
            if (picked.size >= limit) break
            val key = artistKey(candidate.song)
            val cap = if (candidate.song.videoId in favoriteIds) 3 else 2
            val used = counts.getOrDefault(key, 0)
            if (used >= cap) continue
            counts[key] = used + 1
            picked += candidate.song
        }
        if (picked.size < limit) {
            val chosen = picked.mapTo(HashSet()) { it.videoId }
            for (candidate in ranked) {
                if (picked.size >= limit) break
                if (candidate.song.videoId in chosen) continue
                chosen += candidate.song.videoId
                picked += candidate.song
            }
        }
        return picked
    }

    /**
     * Who a track counts as, for affinity and the diversity caps: the lead
     * credit, the same reduction [ListeningStats] files a play under — a
     * collaboration is not a third artist who shares both names.
     */
    private fun artistKey(song: Song): String =
        ListeningStats.primaryArtist(song.artist)?.lowercase(Locale.ROOT)
            ?: song.artistId
            ?: song.artist.lowercase(Locale.ROOT)

    /**
     * PixelMusic's recency table. Counter-intuitive on purpose: a track
     * played today scores *lowest*, so the score is really "how due is this
     * for another play" — it keeps a daily mix from being yesterday's queue
     * read back. Never played at all sits in the middle.
     */
    private fun recencyScore(lastPlayedMs: Long?, now: Long): Double {
        if (lastPlayedMs == null || lastPlayedMs <= 0L) return 0.6
        val days = ((now - lastPlayedMs).coerceAtLeast(0L) / TimeUnit.DAYS.toMillis(1)).toDouble()
        return when {
            days < 1 -> 0.2
            days < 3 -> 0.5
            days < 7 -> 0.7
            days < 14 -> 0.85
            else -> 1.0
        }
    }

    /** New to the listener fades to nothing over sixty days. */
    private fun noveltyScore(firstPlayedMs: Long, now: Long): Double {
        if (firstPlayedMs <= 0L) return 0.0
        val days = ((now - firstPlayedMs).coerceAtLeast(0L) / TimeUnit.DAYS.toMillis(1)).toDouble()
        return (1.0 - days / 60.0).coerceIn(0.0, 1.0)
    }

    private data class Ranked(
        val song: Song,
        val finalScore: Double,
        val discoveryScore: Double,
    )
}
