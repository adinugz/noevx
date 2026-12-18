package com.music.noevx.data.model

import kotlinx.serialization.Serializable

/** Where a podcast show or episode came from. */
@Serializable
enum class PodcastSource { YOUTUBE, RSS }

/**
 * One podcast show, from either source.
 *
 * [id] is stable across sessions: a YouTube `MPSP…` browse id, or
 * `rss:<feedUrl>` for an RSS show. It is the identity the resume store and
 * the detail screen key on, so it must never be a display string.
 */
@Serializable
data class PodcastShow(
    val id: String,
    val title: String,
    val artist: String,
    val artworkUrl: String?,
    val source: PodcastSource,
    val browseId: String? = null,
    val feedUrl: String? = null,
    val genre: String? = null,
    val episodeCount: Int? = null,
    /** Epoch millis of the newest episode, when the source states it. */
    val lastEpisodeAtMs: Long? = null,
    val description: String? = null,
) {
    /**
     * An RSS show whose feed has been silent for over a year. Such shows
     * moved exclusive elsewhere (the feed froze in 2020 for the big
     * Indonesian ones) and must be labelled, never presented as active.
     * YouTube shows carry no feed date here, so they are never "sleeping".
     */
    fun isSleeping(nowMs: Long): Boolean =
        source == PodcastSource.RSS && lastEpisodeAtMs != null &&
            nowMs - lastEpisodeAtMs > SLEEPING_AFTER_MS

    companion object {
        const val SLEEPING_AFTER_MS: Long = 365L * 24 * 60 * 60 * 1000
    }
}

/**
 * One podcast episode, from either source.
 *
 * [id] is the queue identity: `pod:yt:<videoId>` for YouTube,
 * `pod:rss:<guid-or-enclosure-hash>` for RSS. The `pod:` prefix is the
 * explicit episode marker every playback guard keys on — see
 * [Song.isPodcastEpisode].
 */
@Serializable
data class PodcastEpisode(
    val id: String,
    val title: String,
    val showId: String,
    val showTitle: String,
    val source: PodcastSource,
    val artworkUrl: String?,
    val videoId: String? = null,
    val audioUrl: String? = null,
    val publishedText: String? = null,
    val publishedAtMs: Long? = null,
    val durationText: String? = null,
    val viewsText: String? = null,
    val description: String? = null,
) {
    /** This episode as a queue row for the existing player. */
    fun toSong(): Song = Song(
        videoId = id,
        title = title,
        artist = showTitle,
        thumbnailUrl = artworkUrl,
        durationText = durationText,
        albumName = showTitle,
        // A YouTube episode is a video upload: marking it so keeps the
        // lossless/addon quality race (which skips videos) off it, exactly
        // as BitChord plays it. RSS audio is not a video.
        isVideo = source == PodcastSource.YOUTUBE,
        // RSS enclosures stream directly; YouTube episodes resolve through
        // the ordinary watch path (unwrapped in Song.toMediaItem).
        localUri = audioUrl,
        playbackSource = showTitle,
        playbackSourceType = PlaybackSourceType.BROWSE,
        playbackSourceId = showId,
    )
}

/** A titled row of shows or episodes on the Podcast tab. */
@Serializable
data class PodcastShelf(
    val title: String,
    val shows: List<PodcastShow> = emptyList(),
    val episodes: List<PodcastEpisode> = emptyList(),
)

/** A show detail page: the show plus one page of its episodes. */
data class PodcastShowPage(
    val show: PodcastShow,
    val episodes: List<PodcastEpisode>,
    val continuation: String? = null,
    val totalEpisodes: Int? = null,
)

/**
 * Whether this queue row is a podcast episode rather than a song.
 *
 * The marker rides in [Song.videoId] itself (`pod:` prefix) because the id
 * is the one field every reconstruction surface carries — MediaItem mediaId,
 * queue snapshots, party sync, stats keys. A Boolean field would be dropped
 * silently by at least one of those, and the episode would quietly become a
 * song again downstream.
 */
val Song.isPodcastEpisode: Boolean
    get() = videoId.startsWith(PODCAST_ID_PREFIX)

const val PODCAST_ID_PREFIX = "pod:"
const val PODCAST_YT_PREFIX = "pod:yt:"
const val PODCAST_RSS_PREFIX = "pod:rss:"

/** The real YouTube video id inside a `pod:yt:` episode id, or null. */
val Song.podcastYouTubeVideoId: String?
    get() = videoId.removePrefix(PODCAST_YT_PREFIX).takeIf { videoId.startsWith(PODCAST_YT_PREFIX) }

/** One catalogue stage's outcome, for the tappable failure note. No
 * credentials: stage name, duration, HTTP status or exception class and
 * a short message only. */
data class PodcastStageDiagnostic(
    val stage: String,
    val ok: Boolean,
    val durationMs: Long,
    val detail: String,
    val rawShelfCount: Int? = null,
)

/** Shelves from one catalogue stage plus how that stage went. */
data class PodcastCatalogResult(
    val shelves: List<PodcastShelf>,
    val diagnostics: List<PodcastStageDiagnostic>,
)
