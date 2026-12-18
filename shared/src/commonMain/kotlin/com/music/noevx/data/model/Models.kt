package com.music.noevx.data.model

import kotlinx.serialization.Serializable

/** Tier of an item in the playback queue. */
enum class QueueTier {
    /** Explicitly queued by user ("Play Next", "Add to Queue", or preserved user queue). */
    USER_QUEUE,
    /** Part of the active Album, Playlist, or Artist collection context. */
    CONTEXT,
    /** Dynamically generated radio recommendations appended when context/user queue ends. */
    AUTOPLAY,
}

/**
 * One credited artist, as YouTube Music itself states them.
 *
 * @property browseId The artist's own channel, so their page is the one that
 * opens. Null for the rare run that names an artist without linking one.
 */
data class ArtistRef(
    val name: String,
    val browseId: String? = null,
)

/** A playable YouTube Music track. */
data class Song(
    val videoId: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String?,
    val durationText: String? = null,
    /** Browse ids lifted from the row, used by the long-press actions. */
    val artistId: String? = null,
    /**
     * Every credited artist, each with their own channel, where the row said so.
     *
     * [artistId] is the lead's and nothing else, which is why a collaboration
     * could only ever be opened at its first name. A track's byline carries one
     * navigation endpoint per artist, so the rest of them are here rather than
     * left in the response — and because a name is not an identity, this is the
     * only thing that can open the right page for the second and third credit.
     *
     * Empty on rows that state no per-artist links, which is most home cards
     * and anything read before its watch-queue entry has been looked up.
     */
    val artists: List<ArtistRef> = emptyList(),
    val albumId: String? = null,
    /** Names the album page header, which [albumId] alone can't. */
    val albumName: String? = null,
    /** A music-video upload rather than the catalogue track. */
    val isVideo: Boolean = false,
    /**
     * True for a video upload and for its manually selected catalogue match.
     * The latter remains video-origin so playback policies such as AutoMix do
     * not mistake a converted video for a normal music track.
     */
    val isVideoOrigin: Boolean = isVideo,
    /**
     * This track's identity *within one playlist*, which is not its [videoId]:
     * the same song added twice is two entries with two set-video-ids, and
     * removing one of them is only expressible in those terms. Present only on
     * rows parsed from a playlist page, which is the only place a removal can
     * be asked for from.
     */
    val setVideoId: String? = null,
    /** Which queue tier this track belongs to in the playback timeline. */
    val queueTier: QueueTier = QueueTier.CONTEXT,
    /**
     * Unique, strictly immutable queue-entry identity assigned when this track
     * enters the player's queue in QueueCoordinator. Preserved across all stream transformations
     * and persistence.
     */
    val queueEntryId: String? = null,
    /**
     * The seed title of an explicitly started radio queue. Every item in that
     * queue carries the same value, so the player can keep naming the station
     * across skips and queue edits without holding UI-only session state.
     */
    val radioName: String? = null,
    /**
     * Explicit content or file URI for local device tracks or downloaded audio.
     */
    val localUri: String? = null,
    /** A premium rendition marker recorded by Noevx for its Downloads list. */
    val downloadFormat: String? = null,
    /**
     * Real filesystem path backing [localUri], when MediaStore exposes one.
     * Lets playback swap a content:// row for a raw file:// path on formats
     * that need it — see [com.music.noevx.playback.toMediaItem].
     */
    val localPath: String? = null,
    /** MediaStore timestamps used only to sort device and downloaded libraries. */
    val localDateAddedSeconds: Long? = null,
    val localDateModifiedSeconds: Long? = null,
    /**
     * Track number within its album, from the file's own tags (`TRACK` in
     * MediaStore, `CD_TRACK_NUMBER` via retriever). Null when the tags don't
     * say — remote catalogue rows never carry one.
     *
     * Lets a local album list in release order instead of whatever the library
     * sort left standing, and lets its rows show the release's own numbers
     * rather than their position in that list.
     */
    val trackNumber: Int? = null,
    /**
     * What a non-YouTube source says it can serve this recording at, as one of
     * `LOSSLESS`, `HIGH` or `LOW` — null for every row that didn't come from
     * one.
     *
     * Carried on the row rather than discovered at stream time because it is
     * the only thing that distinguishes two catalogues holding the same track,
     * and the choice between them has to be made *before* either is asked for
     * a URL. Without it the picker was blind: a Deezer row and a 16-bit FLAC
     * row looked identical, the FLAC lost a tie-break on artist spelling, and
     * the track played as a 128kbps MP3.
     */
    val sourceQuality: String? = null,
    /**
     * Whether a `LOSSLESS` [sourceQuality] row said it was the hi-res tier
     * (`HI_RES_LOSSLESS`, `hires-96`, `24-bit`). Display only — the resolver
     * ranks on [sourceQuality], where 16-bit and 24-bit are one tier.
     */
    val sourceHiRes: Boolean = false,
    /** Explicit-content state from the catalogue; null when that source does not say. */
    val isExplicit: Boolean? = null,
    /**
     * The page, collection, or feed section that put this track in the queue.
     *
     * This is deliberately separate from [albumName]: a song can belong to an
     * album while it was actually played from Search, History, a playlist, or
     * a recommendation shelf. Kept on every queue item so Now Playing can name
     * that origin after skips and after the playback service restores a queue.
     */
    val playbackSource: String? = null,
    /** Where tapping [playbackSource] should return in the app. */
    val playbackSourceType: PlaybackSourceType? = null,
    /** Browse id for an album, playlist, or other source page. */
    val playbackSourceId: String? = null,
) {
    /** Legacy derived property: true if and only if [queueTier] is [QueueTier.AUTOPLAY]. */
    val fromAutoplay: Boolean get() = queueTier == QueueTier.AUTOPLAY

    /** Backward-compatibility constructor for callers passing legacy [fromAutoplay]. */
    constructor(
        videoId: String,
        title: String,
        artist: String,
        thumbnailUrl: String?,
        durationText: String? = null,
        artistId: String? = null,
        artists: List<ArtistRef> = emptyList(),
        albumId: String? = null,
        albumName: String? = null,
        isVideo: Boolean = false,
        isVideoOrigin: Boolean = isVideo,
        setVideoId: String? = null,
        fromAutoplay: Boolean,
        radioName: String? = null,
        localUri: String? = null,
        downloadFormat: String? = null,
        localPath: String? = null,
        localDateAddedSeconds: Long? = null,
        localDateModifiedSeconds: Long? = null,
        trackNumber: Int? = null,
        sourceQuality: String? = null,
        isExplicit: Boolean? = null,
        playbackSource: String? = null,
        playbackSourceType: PlaybackSourceType? = null,
        playbackSourceId: String? = null,
    ) : this(
        videoId = videoId,
        title = title,
        artist = artist,
        thumbnailUrl = thumbnailUrl,
        durationText = durationText,
        artistId = artistId,
        artists = artists,
        albumId = albumId,
        albumName = albumName,
        isVideo = isVideo,
        isVideoOrigin = isVideoOrigin,
        setVideoId = setVideoId,
        queueTier = if (fromAutoplay) QueueTier.AUTOPLAY else QueueTier.CONTEXT,
        queueEntryId = null,
        radioName = radioName,
        localUri = localUri,
        downloadFormat = downloadFormat,
        localPath = localPath,
        localDateAddedSeconds = localDateAddedSeconds,
        localDateModifiedSeconds = localDateModifiedSeconds,
        trackNumber = trackNumber,
        sourceQuality = sourceQuality,
        isExplicit = isExplicit,
        playbackSource = playbackSource,
        playbackSourceType = playbackSourceType,
        playbackSourceId = playbackSourceId,
    )
}

/**
 * Artwork at a given pixel size.
 *
 * YouTube serves every size from one URL via a `w<n>-h<n>` hint, so the size
 * an image is fetched at is the caller's to choose, and worth choosing in both
 * directions. Up: the size YouTube advertises is far short of what a
 * full-screen player draws, and the source images run to about 1400px, so
 * asking for more is free and sharper. Down: a row thumbnail left at the
 * advertised size costs an order of magnitude more bytes than the square it
 * fills — 84kB against 7.8kB, measured on the same cover.
 *
 * Video thumbnails carry no hint and are returned unchanged.
 */
fun Song.artworkAt(px: Int): String? = thumbnailUrl.artworkAt(px)

/**
 * Whether a row is the track the player is on, for the now-playing highlight.
 *
 * Title and credit, matched exactly, and nothing else. Every id a row could be
 * matched on instead is scoped to where the row came from and so lies when
 * asked across that boundary: a set-video-id names a slot in one playlist, and
 * two playlists hand the same one to unrelated tracks, which is what used to
 * light up a stranger's row while something else played. A video id is no
 * better across catalogues — the same recording arrives with a different id
 * from a local file, a download and a module source, and the highlight would
 * simply go missing.
 *
 * The cost is that name and credit are not unique: an album track and its
 * appearance on a compilation are one and the same to this, and both light up.
 * That is the trade the highlight is meant to make — it says "this is the song
 * you are hearing", not "this is the queue entry you are hearing".
 *
 * The one place that must not use this is the player's own queue, where the
 * entry, not the song, is what the row stands for — that list matches on
 * position. Any other list asks [playingRowMatcher], which tries identity
 * before this.
 */
fun Song.isSameTrackAs(other: Song?): Boolean {
    other ?: return false
    return title == other.title && artist == other.artist
}

/**
 * Which rows of one list get the now-playing highlight: the row that was
 * played, not every row that shares its name.
 *
 * [isSameTrackAs] alone lit up both a song and its music video in a search,
 * and both an addon's stereo and Atmos rows, whichever was tapped. So
 * identity is tried first, list-wide: when any row *is* the playing track —
 * same id, and the same playlist slot when the player knows it — only that
 * row lights. Only when none is does the name rule apply, for the
 * cross-catalogue case it exists for (a local file playing over a YouTube
 * album page), and then only the first row it matches.
 */
fun playingRowMatcher(rows: List<Song>, current: Song?): (Song) -> Boolean {
    current ?: return { false }
    val sameId = rows.filter { it.videoId == current.videoId }
    if (sameId.isNotEmpty()) {
        // A playlist holding the song twice: its slot says which one.
        val slot = current.setVideoId
        if (slot != null && sameId.any { it.setVideoId == slot }) {
            return { it.videoId == current.videoId && it.setVideoId == slot }
        }
        return { it.videoId == current.videoId }
    }
    val byName = rows.firstOrNull { it.isSameTrackAs(current) } ?: return { false }
    return { it == byName }
}

/**
 * [Song.durationText] in milliseconds, or 0 when the row didn't state one.
 *
 * A row's duration is a display string — YouTube sends `"3:45"`, not a
 * number — and anything that has to *reason* about the length rather than draw
 * it needs it back as a quantity. Lyrics matching is the case that forced this
 * out into the open: LRCLIB keys its exact lookup on the track's length, and
 * falls back to whichever fuzzy hit is closest to it, so a duration of zero
 * doesn't miss — it silently matches the shortest edit of the song in the
 * database and hands back timings for a different recording.
 *
 * Zero is the answer for anything that isn't a duration, including null, so a
 * caller has one thing to check rather than a nullable *and* a range.
 */
fun Song.durationMillis(): Long = durationText.durationMillis()

/** The reverse of [String.durationMillis]: milliseconds as `M:SS` (or `H:MM:SS`). */
fun formatDurationMs(ms: Long): String {
    val totalSeconds = (ms / 1_000).coerceAtLeast(0L)
    val hours = totalSeconds / 3_600
    val minutes = (totalSeconds % 3_600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds)
    else "%d:%02d".format(minutes, seconds)
}

/** As [Song.durationMillis], for a `M:SS` or `H:MM:SS` string on its own. */
fun String?.durationMillis(): Long {
    val parts = this?.trim()?.takeIf { it.isNotEmpty() }?.split(":") ?: return 0L
    val numbers = parts.map { it.trim().toLongOrNull() ?: return 0L }
    val seconds = when (numbers.size) {
        2 -> numbers[0] * 60 + numbers[1]
        3 -> numbers[0] * 3_600 + numbers[1] * 60 + numbers[2]
        else -> return 0L
    }
    return (seconds * 1_000).coerceAtLeast(0L)
}

/** As [Song.artworkAt], for artwork that isn't a track's. */
fun String?.artworkAt(px: Int): String? {
    if (this == null) return null
    val sized = this.replace(SIZE_HINT, "w$px-h$px")
    return if (isGoogleImageHost(this)) {
        sized.replace(PARAM_SIZE_HINT, "=s$px")
    } else {
        sized
    }
}

private fun isGoogleImageHost(url: String): Boolean {
    val host = url.substringAfter("://", "")
        .ifEmpty { url.substringAfter("//", "") }
        .substringBefore('/')
        .substringBefore(':')
        .substringBefore('?')
        .lowercase()
    return host == "ggpht.com" || host.endsWith(".ggpht.com") ||
        host == "googleusercontent.com" || host.endsWith(".googleusercontent.com")
}

private val SIZE_HINT = Regex("""w\d+-h\d+""")
private val PARAM_SIZE_HINT = Regex("""=s\d+""")

/**
 * Artwork for a list row — 52dp at most, so about 140px on a 3x screen.
 * Rounded up, and one value for every row in the app rather than one per
 * row height, so they share a cache entry instead of each fetching its own.
 */
const val ROW_ART_PX = 160

/** Artwork for a shelf card: 166dp wide, so a little under 450px at 3x. */
const val CARD_ART_PX = 480

/** Artwork for a page header, drawn near enough full width. */
const val HEADER_ART_PX = 720

/**
 * Artwork handed to the media session — the lock screen, the notification,
 * Android Auto. Generous because those surfaces draw it large and take one
 * copy: unlike a list row, nothing goes back for a better one later.
 */
const val NOTIFICATION_ART_PX = 544

/**
 * Artwork for the full player — the sleeve and the full-bleed banner both, and
 * the largest rung on the ladder.
 *
 * Named here rather than left as a private constant in the player because the
 * home-screen widget picks its own size off this ladder, and a size only one
 * surface asks for is a cache entry only that surface fills. A large widget and
 * an open player were fetching the same cover twice at two sizes, and either
 * fetch could fail on its own — so the two could disagree about whether the
 * track had artwork at all.
 */
const val PLAYER_ART_PX = 1200

enum class BrowseType { ALBUM, ARTIST, PLAYLIST, PODCAST, OTHER }

/** A queue-level origin shown above Now Playing, in the style of Spotify. */
enum class PlaybackSourceType {
    HOME,
    SEARCH,
    HISTORY,
    REPLAY,
    EXPLORE,
    BROWSE,
    SHARED_LINK,
    QUEUE,
}

/** A non-track search result: album, artist or playlist. */
data class BrowseItem(
    val browseId: String,
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String?,
    val type: BrowseType,
)

/** Search rows are heterogeneous once filters other than "Songs" are used. */
sealed interface SearchResult {
    /** The promoted card returned only at the head of an unfiltered search. */
    data class TopTrack(val song: Song) : SearchResult
    data class Track(val song: Song) : SearchResult
    data class Browse(val item: BrowseItem) : SearchResult
}

enum class SearchFilter(val label: String, val params: String?) {
    /** YouTube Music's mixed search page: songs, artists, albums and playlists. */
    ALL("All", null),
    /** Podcast shows: YouTube `MPSP…` rows merged with RSS shows. The
     * podcast pair sits as its own group right after All, ahead of the
     * music group (Songs/Albums/Artists/Playlists), so both pills are
     * visible without scrolling and neither group is split. */
    PODCASTS("Podcasts", "EgWKAQJQAWoKEAkQChAFEAMQBA=="),
    /** Podcast episodes, YouTube only. */
    EPISODES("Episodes", "EgWKAQJIAWoKEAkQChAFEAMQBA=="),
    SONGS("Songs", "EgWKAQIIAWoKEAkQChAFEAMQBA=="),
    ALBUMS("Albums", "EgWKAQIYAWoKEAkQChAFEAMQBA=="),
    ARTISTS("Artists", "EgWKAQIgAWoKEAkQChAFEAMQBA=="),
    PLAYLISTS("Playlists", "EgWKAQIoAWoKEAkQChAFEAMQBA=="),
    VIDEOS("Videos", "EgWKAQIQAWoKEAkQChAFEAMQBA=="),
}

/** A card in a home-feed carousel: either a track (videoId) or an album/playlist (browseId). */
@Serializable
data class ShelfItem(
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String?,
    val videoId: String?,
    val browseId: String?,
    /**
     * Content-filter flags, read off the Innertube renderer that built this
     * card (or off the [Song] it was converted from). All default false so
     * shelves cached before this existed still decode, and so a card whose
     * source never states a flag is treated as ordinary content.
     *
     * [isExplicit] comes from the MUSIC_EXPLICIT_BADGE; [isVideo] marks a
     * playable track that is a video upload rather than the catalogue track;
     * [isShort] marks a Shorts clip; [isAiGenerated] is a title/name
     * heuristic, not a platform verdict — see [isAiGeneratedText].
     */
    val isExplicit: Boolean = false,
    val isVideo: Boolean = false,
    val isShort: Boolean = false,
    val isAiGenerated: Boolean = false,
    /**
     * The lead artist's channel id, carried over from the [Song] this
     * card was converted from — the identity the artist list groups by.
     * Null on cards whose source never stated one (most feed cards);
     * a name is not an identity, so grouping must never lean on the
     * subtitle alone when this is present.
     */
    val artistId: String? = null,
    /**
     * The row's stated runtime ("4:40"), carried over from the [Song]
     * this card was converted from. Null where the source never stated
     * one — the detail pages show a duration only when it is present,
     * and the stats line counts a total only when every row has one.
     */
    val durationText: String? = null,
)

/**
 * A [Song] as a feed card, carrying its filter flags with it. The subtitle
 * is the artist line, the way the feed's own conversions build it; the
 * browse id stays the caller's (null for a plain track card).
 */
fun Song.toShelfItem(browseId: String? = null): ShelfItem = ShelfItem(
    title = title,
    subtitle = artist,
    thumbnailUrl = thumbnailUrl,
    videoId = videoId,
    browseId = browseId,
    isExplicit = isExplicit == true,
    isVideo = isVideo,
    // A Song carries no music-video-type, so the duration branch of the
    // Shorts heuristic (UGC + ≤90s) cannot be checked here — only the
    // #shorts tag counts. See the parser for the full check.
    isShort = isVideo && isShortsTag(title),
    isAiGenerated = isAiGeneratedText(title)
        || isAiGeneratedText(artist)
        || isAiGeneratedText(albumName),
    artistId = this.artistId,
    durationText = durationText,
)

/**
 * One day of account history, as the history feed groups it.
 *
 * [label] is the feed's own date heading ("Today", "Yesterday", a date) in
 * the account's language, shown as-is — the feed already localised it, and
 * re-parsing it into a date would only lose that. Null when the feed came
 * back ungrouped, in which case the songs render with no heading at all.
 */
data class HistoryDay(
    val label: String?,
    val songs: List<Song>,
)

/** `#shorts` / `#short` in a title, the one Shorts signal that needs no metadata. */
private val SHORTS_HASHTAG = Regex("(?i)#shorts?\\b")

/** Whether a title carries the `#shorts` tag. */
fun isShortsTag(title: String?): Boolean =
    title != null && SHORTS_HASHTAG.containsMatchIn(title)

/** A Shorts clip is a fan upload barely a minute long — Mochy's bound. */
const val SHORT_MAX_SECONDS = 90

/**
 * Words that give away music made with AI; "suno" alone is Hindi for
 * "listen", so only "suno ai" counts. Heuristic adapted from Mochy's
 * `YTItem.kt` (github.com/realidkroo/mochy-music, GPL-3.0) — a title or a
 * name match, not a platform verdict, so a track literally titled "AI"
 * can trip it.
 */
private val AI_GENERATED_PATTERN = Regex(
    "(?i)\\b(ai[\\s-]*(covers?|generated|music|remix|version|voice|vocals?)|suno\\s*ai|udio|(made|created|generated|produced)\\s*(with|by|using)\\s*ai)\\b|[(\\[]\\s*ai\\s*[)\\]]",
)

/** Whether a title or a name says it was made with AI. */
fun isAiGeneratedText(text: String?): Boolean =
    text != null && AI_GENERATED_PATTERN.containsMatchIn(text)

/**
 * The home feed with the user's content filters applied: every item a
 * switched-on filter matches is dropped, and a shelf left with nothing is
 * dropped with it, so Home never renders a heading over an empty row.
 * All filters off returns the list untouched. Pure — the caller reads the
 * settings and passes them in.
 */
fun List<HomeShelf>.applyContentFilters(
    filterExplicit: Boolean,
    hideVideo: Boolean,
    hideShorts: Boolean,
    filterAi: Boolean,
): List<HomeShelf> {
    if (!filterExplicit && !hideVideo && !hideShorts && !filterAi) return this
    return mapNotNull { shelf ->
        val kept = shelf.items.filterNot { item ->
            (filterExplicit && item.isExplicit)
                || (hideVideo && item.isVideo)
                || (hideShorts && item.isShort)
                || (filterAi && item.isAiGenerated)
        }
        if (kept.isEmpty()) null else shelf.copy(items = kept)
    }
}

/** The signed-in Google account, as YouTube Music reports it. */
data class Account(
    val name: String,
    val email: String,
    val thumbnailUrl: String?,
)

/**
 * One identity the signed-in session can act as: the Google account's own
 * channel, plus any brand channel it owns.
 *
 * A brand channel is a separate YouTube identity attached to the same login,
 * and YouTube Music treats it as a separate listener — its own library, likes,
 * history and recommendations. Nothing in the cookie says which one is meant,
 * so a client that never asks gets whichever one the web player happens to
 * default to, which is why a listener whose music lives on a brand channel
 * signs in and is shown a stranger's account.
 *
 * @param pageId `X-Goog-PageId`. Null for the account's own channel, which is
 *   not a delegated page and must not be given one.
 * @param dataSyncId `context.user.onBehalfOfUser`, taken from the switcher's
 *   `datasyncIdToken` — never guessed, since Google answers one it cannot tie
 *   to the session with 401.
 */
data class AccountChannel(
    val name: String,
    val subtitle: String,
    val thumbnailUrl: String?,
    val pageId: String?,
    val dataSyncId: String?,
    /** Whether YouTube's own switcher marks this as the session's active one. */
    val activeOnWeb: Boolean,
) {
    /** Identity of the selection, stable across refetches of the list. */
    val key: String get() = pageId ?: dataSyncId ?: name
}

@Serializable
data class HomeShelf(
    val title: String,
    val items: List<ShelfItem>,
    /** YouTube's "strapline" — the grey line Apple Music runs under a heading. */
    val subtitle: String = "",
    val moreBrowseId: String? = null,
    val moreParams: String? = null,
    /**
     * Which recommendation row this is, when the shelf came from the
     * recommender — "because_like", "more_like", "your_genre",
     * "new_genre" or "new_releases". Null for feed shelves. The home
     * section order (tahap 6) spends the rows by kind, so the kind has
     * to travel with the shelf instead of being re-guessed from the
     * title in a language the guesser may not know.
     */
    val recommenderKind: String? = null,
    /**
     * The seed this recommender row grew from — the song title for a
     * "because you like" row, the artist name for a "more like" row.
     * Null for feed shelves. The hero's Because You Listen cards read
     * it to show the seed's cover; the title alone cannot be parsed
     * back into a seed across locales.
     */
    val reasonSeed: String? = null,
    /**
     * YouTube's own speed dial shelf ("Speed dial", or a three-row
     * grid of covers under your avatar when the title is translated).
     * Mochy pulls it out of the feed so it can live behind the hero:
     * its items fill the speed dial sheet, and it never renders as a
     * feed row. Default false, so cached shelves decode unchanged.
     */
    val isSpeedDial: Boolean = false,
)

/**
 * One "From the community" card: a playlist other listeners made, plus the
 * covers of its first songs for the collage. Adapted from Mochy's
 * CommunityPlaylistItem (GPL-3.0, github.com/realidkroo/mochy-music) — the
 * playlist card itself is a [ShelfItem] here, and the songs are reduced to
 * their cover urls, which is all the collage needs.
 */
@Serializable
data class CommunityPlaylist(
    val playlist: ShelfItem,
    /** Cover urls of the playlist's first songs, up to 5, for the collage. */
    val coverUrls: List<String> = emptyList(),
)

/**
 * One video on Home's banner rows ("Live Shows", "Music Videos"): the
 * video's card plus its title tidied up for the card. Adapted from Mochy's
 * HomeVideo (GPL-3.0, github.com/realidkroo/mochy-music) — the item is a
 * [ShelfItem] here rather than Mochy's SongItem.
 */
@Serializable
data class HomeVideo(
    val item: ShelfItem,
    val title: String,
    val subtitle: String,
)

/**
 * One "Artist List" card: an artist with a few of their songs. Derived
 * on-device from the recommendation rows (grouped by artist), so it is
 * not cached — it is rebuilt whenever the rows land. Adapted from Mochy's
 * ArtistGroup (GPL-3.0, github.com/realidkroo/mochy-music).
 */
@Serializable
data class ArtistGroup(
    val artistName: String,
    val artistId: String?,
    val artistThumbnailUrl: String?,
    val items: List<ShelfItem> = emptyList(),
)

/**
 * These shelves minus any that mostly repeat one already on the page, or one earlier in this
 * batch. YouTube serves the same new releases from FEmusic_new_releases ("Albums & singles") and
 * FEmusic_explore ("New albums & singles"), lightly reordered under a different heading, so a
 * title check alone lets both through.
 *
 * Only browsable items (albums, playlists, artists) are compared. Song shelves overlap on
 * purpose: Recents and YouTube's own "Listen again" share tracks but rank them differently.
 */
fun List<HomeShelf>.withoutRepeatsOf(existing: List<HomeShelf>): List<HomeShelf> {
    val shown = existing.toMutableList()
    return filter { shelf ->
        val keys = shelf.browseKeys()
        val repeat = keys.isNotEmpty() && shown.any { other ->
            val shared = other.browseKeys().count { it in keys }
            shared > 0 && shared >= REPEAT_SHELF_SHARE * minOf(shelf.items.size, other.items.size)
        }
        if (!repeat) shown += shelf
        !repeat
    }
}

/** Share of the smaller shelf's items both must hold for one to count as a repeat of the other. */
private const val REPEAT_SHELF_SHARE = 0.6

private fun HomeShelf.browseKeys(): Set<String> = items.mapNotNullTo(HashSet()) { it.browseId }

/** A page of the Home feed, plus the token for the next one — null once exhausted. */
@Serializable
data class HomeFeed(
    val shelves: List<HomeShelf>,
    val continuation: String?,
)

/**
 * The two personal mixes at the head of Home, built on-device from the
 * listening history rather than served: [daily] leans on what is played most,
 * [yours] blends favourites, the same core and a discovery tail. Both are
 * plain song lists so a tap can play straight from either — see the mix
 * engine in the app module.
 */
data class HomeMixes(
    val daily: List<Song>,
    val yours: List<Song>,
)

/** Which kind of hero card this is — the label comes from the kind, except
 *  [SIMILAR_TO], whose label is the shelf title itself. */
enum class HomeHeroKind { CONTINUE, ON_REPEAT, SIMILAR_TO, GACHA, SPEED_DIAL, KEEP_LISTENING }

/**
 * One card of the Home hero carousel: the item to play or open, the source
 * name handed to [onItemClick] as the queue origin, and the kind that
 * decides the label. Built by the ViewModel from data Home already loads —
 * history, the feed's similar shelves, engagement, and the mix pool — so the
 * carousel costs no new network fetch.
 */
data class HomeHeroCard(
    val kind: HomeHeroKind,
    /** The label to show; empty when the kind carries its own label. */
    val label: String,
    val item: ShelfItem,
    val shelfTitle: String,
    /** Cover mini di label line, saat label-nya menyebut lagu/artis acuan. */
    val reasonCoverUrl: String? = null,
    /** Nama acuan: "Ghost", "Mary On A Cross". */
    val reasonSubject: String? = null,
    /** Subjeknya artis → cover bulat. */
    val roundReasonCover: Boolean = false,
    /** Reel Gacha: sepuluh kandidat dari pool, diisi ViewModel. */
    val gachaCandidates: List<ShelfItem> = emptyList(),
    /**
     * Speed Dial: the covers of the tilted 4x4 tile grid, up to 16,
     * drawn from the recents shelf, on-repeat and most-played. Only
     * set on a SPEED_DIAL card; empty on every other kind.
     */
    val speedDialCovers: List<String> = emptyList(),
)

/** The compact "this week" figures on Home's stats card. */
data class HomeWeekStats(
    val totalMs: Long,
    val totalPlays: Int,
    /** The week's most-played track, or null when nothing was played. */
    val topSong: Song?,
    val topSongPlays: Int,
)

/**
 * Which page slot a feed shelf belongs to, judged from its title (and, for
 * the community shelf, its strapline) in the languages the feed is known to
 * arrive in — the same variants [com.music.noevx.ui.screens] localises from,
 * plus Indonesian. Home renders a fixed sequence of slots and Explore takes
 * everything else, so the judgement is deliberately by exact membership:
 * a shelf whose kind is not recognised is [OTHER] and lands on Explore,
 * never in a Home slot it doesn't belong to — and never nowhere.
 */
enum class HomeShelfKind {
    RECENTS,
    LISTEN_AGAIN,
    DAILY_RECOMMENDATIONS,
    /** A row built on-device by the home recommender (full engine). */
    RECOMMENDED,
    SIMILAR_TO,
    FROM_COMMUNITY,
    ALBUMS_FOR_YOU,
    NEW_DISCOVERIES,
    QUICK_PICKS,
    OTHER,
}

/** The kinds Home has slots for, in the order the slots sit on the page. */
val HOME_SHELF_KINDS: List<HomeShelfKind> = listOf(
    HomeShelfKind.RECENTS,
    HomeShelfKind.LISTEN_AGAIN,
    HomeShelfKind.DAILY_RECOMMENDATIONS,
    HomeShelfKind.RECOMMENDED,
    HomeShelfKind.SIMILAR_TO,
    HomeShelfKind.FROM_COMMUNITY,
    HomeShelfKind.ALBUMS_FOR_YOU,
    HomeShelfKind.NEW_DISCOVERIES,
)

fun HomeShelf.kind(): HomeShelfKind {
    val title = title.trim().lowercase()
    val strapline = subtitle.trim().lowercase()
    return when {
        title in RECENTS_SHELF_TITLES -> HomeShelfKind.RECENTS
        title in QUICK_PICKS_SHELF_TITLES -> HomeShelfKind.QUICK_PICKS
        title in LISTEN_AGAIN_SHELF_TITLES -> HomeShelfKind.LISTEN_AGAIN
        title in DAILY_RECOMMENDATIONS_SHELF_TITLES -> HomeShelfKind.DAILY_RECOMMENDATIONS
        RECOMMENDED_SHELF_PREFIXES.any { title.startsWith(it) } -> HomeShelfKind.RECOMMENDED
        SIMILAR_TO_SHELF_PREFIXES.any { title.startsWith(it) } -> HomeShelfKind.SIMILAR_TO
        title in COMMUNITY_SHELF_TITLES ||
            (strapline in COMMUNITY_SHELF_TITLES && !title.startsWith("trending")) ->
            HomeShelfKind.FROM_COMMUNITY
        title in ALBUMS_FOR_YOU_SHELF_TITLES -> HomeShelfKind.ALBUMS_FOR_YOU
        title in NEW_DISCOVERIES_SHELF_TITLES -> HomeShelfKind.NEW_DISCOVERIES
        else -> HomeShelfKind.OTHER
    }
}

/**
 * The reference name a "Similar to X" shelf is similar to — "Ghost" from
 * "Similar to Ghost" / "Mirip dengan Ghost" — or null when the shelf is
 * not a similar-to shelf or names no reference. The name is the label's
 * own wording, so the hero's reason line shows it exactly as the feed did.
 */
fun HomeShelf.similarToSeed(): String? = similarToSeedFromTitle(title)

/**
 * The reference named by a "similar to" shelf title — the part after its
 * prefix — or null when the title is not a similar-to shelf. Title-based
 * so a tap handler that only has the title can use it too.
 */
fun similarToSeedFromTitle(title: String): String? {
    val lower = title.trim().lowercase()
    val prefix = SIMILAR_TO_SHELF_PREFIXES.firstOrNull { lower.startsWith(it) } ?: return null
    return title.trim().substring(prefix.length).trim().takeIf { it.isNotEmpty() }
}

private val RECENTS_SHELF_TITLES = setOf(
    "recents", "recently played", "baru saja diputar", "terbaru", "gần đây", "最近",
)

private val QUICK_PICKS_SHELF_TITLES = setOf(
    "quick picks", "pilihan cepat", "lựa chọn nhanh", "chọn nhanh đài phát", "クイック ミックス",
)

private val LISTEN_AGAIN_SHELF_TITLES = setOf(
    "listen again", "dengarkan lagi", "nghe lại", "もう一度聴く",
)

private val DAILY_RECOMMENDATIONS_SHELF_TITLES = setOf(
    "rekomendasi harian anda", "rekomendasi harian untuk anda",
    "your daily recommendations", "daily recommendations",
)

private val RECOMMENDED_SHELF_PREFIXES = listOf(
    "because you like", "karena kamu suka",
    "recommended for you", "direkomendasikan untuk anda",
    "rekomendasi untuk anda", "rekomendasi untuk kamu",
    "lebih banyak seperti", "more like",
    "rilisan baru dari", "new releases from",
)

private val SIMILAR_TO_SHELF_PREFIXES = listOf(
    "similar to", "mirip dengan", "tương tự như",
    "serupa dengan", "karena kamu mendengarkan", "because you listen to",
)

private val COMMUNITY_SHELF_TITLES = setOf(
    "from the community", "dari komunitas", "từ cộng đồng", "コミュニティより",
)

private val ALBUMS_FOR_YOU_SHELF_TITLES = setOf(
    "albums for you", "album untuk kamu", "album untuk anda",
)

private val NEW_DISCOVERIES_SHELF_TITLES = setOf(
    "temuan baru, favorit lama", "new discoveries, old favorites", "new discoveries & old favorites",
)

/**
 * Explore's featured artist: the listener's top artist of the month, from
 * the same ListeningStats summary Wrapped draws. Published only once the
 * artist resolves to a page — a card whose buttons go nowhere is worse
 * than no card.
 */
data class ArtistSpotlight(
    val name: String,
    val imageUrl: String?,
    val browseId: String,
    /** The artist's most-played track in the period: the radio's seed. */
    val seedSong: Song?,
)

/** One server-defined group of the buttons shown on Explore. */
data class MoodGenreSection(
    val title: String,
    val items: List<MoodGenre>,
)

/** A mood or genre button and the exact browse request that it represents. */
data class MoodGenre(
    val title: String,
    val browseId: String,
    val params: String?,
    /** First real cover from the category's playlist shelves, loaded in the background. */
    val thumbnailUrl: String? = null,
    /** YouTube Music's own stripe colour for the button, as ARGB; null when the button carries none. */
    val stripeColor: Long? = null,
)

/**
 * The signed-in library, as YouTube Music splits it: the auto-generated Liked
 * Music playlist, the tracks explicitly added to the library, and a shelf per
 * saved collection (playlists, albums, artists, subscriptions, podcasts).
 */
data class LibraryPage(
    val likedSongs: List<Song>,
    val librarySongs: List<Song>,
    val shelves: List<HomeShelf>,
    /**
     * The continuation token behind [likedSongs]' first page, when Liked Music
     * has more tracks than that one page held. Consumed by whoever owns the
     * library's lifecycle to finish syncing the liked collection into
     * [com.music.noevx.data.LikeState]; never stored as page state.
     */
    val likedContinuation: String? = null,
) {
    val isEmpty: Boolean
        get() = likedSongs.isEmpty() && librarySongs.isEmpty() && shelves.isEmpty()
}

/** A browsed album / artist / playlist page. */
data class DetailPage(
    val browseId: String,
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String?,
    val songs: UiState<List<Song>>,
    val type: BrowseType = BrowseType.OTHER,
    /** Continuation behind the currently visible songs, if the listing can grow. */
    val continuation: String? = null,
    /** Albums / singles carousels, populated for artist pages. */
    val sections: List<HomeShelf> = emptyList(),
    /**
     * Tracks YouTube offers to round out a playlist but that were never
     * added — see [com.music.noevx.data.innertube.InnertubeParser.parsePlaylistShelf].
     * Shown as their own section with a button to actually add them, rather
     * than folded into [songs] where they'd read as the user's own picks.
     */
    val suggestedSongs: List<Song> = emptyList(),
    /**
     * Whether this release can be saved to the library and whether it already
     * is — null when the page doesn't offer it at all. Only ever set for an
     * album or playlist fetched with a session; see [LibraryState].
     */
    val library: LibraryState? = null,
    /**
     * The editorial blurb YouTube Music writes for a release or an artist —
     * absent for most playlists, which is also why the "About" section only
     * ever shows for an album or an artist page.
     */
    val description: String? = null,
    /** "1.2M subscribers" off an artist page's header — see [ArtistPage.subscriberCountText]. */
    val subscriberCountText: String? = null,
    /** "3.4M monthly listeners" off an artist page's header. */
    val monthlyListenerCount: String? = null,
    /**
     * Whether this artist's channel can be subscribed to and whether it already
     * is — null when the page doesn't offer it. Only ever set for an artist page
     * fetched with a session; see [SubscriptionState].
     */
    val subscription: SubscriptionState? = null,
)

/**
 * Whether an album or playlist is in the library, and the id that changes that.
 *
 * YouTube has no "save" verb for a release: a saved album is a *liked* one, and
 * what gets liked is the playlist behind the page rather than the browse id the
 * page was fetched with — an `MPREb…` album is backed by an `OLAK5uy_…`
 * playlist, and liking the browse id does nothing at all. So the id has to be
 * read off the page rather than derived from what was asked for.
 */
data class LibraryState(
    val playlistId: String,
    val saved: Boolean,
)

/**
 * Whether an artist's channel is subscribed to, and the channel that changes.
 *
 * An artist page is a channel page underneath, and subscribing is the YouTube
 * verb rather than a Music one: it takes the `UC…` channel id, which is also the
 * page's own browse id. Read off the header's subscribe button rather than
 * assumed from the browse id, because the button is also what says whether
 * YouTube offers the action here at all.
 */
data class SubscriptionState(
    val channelId: String,
    val subscribed: Boolean,
)

/** Parsed artist landing page. */
data class ArtistPage(
    val songs: List<Song>,
    /** Playlist holding the artist's full song list, when the page links one. */
    val moreSongsBrowseId: String?,
    val sections: List<HomeShelf>,
    /** The artist's own picture, off the page header. */
    val thumbnailUrl: String? = null,
    /** The single artist this page is for, as the header bills them. */
    val name: String? = null,
    /** The artist bio YouTube Music writes for the page, when it has one. */
    val description: String? = null,
    /** "1.2M subscribers" — the artist's YouTube channel, when subscribed counts are shown. */
    val subscriberCountText: String? = null,
    /** "3.4M monthly listeners", off the same header. */
    val monthlyListenerCount: String? = null,
    /** The header's subscribe button, when the page carries one. */
    val subscription: SubscriptionState? = null,
)

/**
 * A track's thumbs rating on the signed-in account.
 *
 * [INDIFFERENT] is YouTube's own word for "neither", and is a real state
 * rather than the absence of one — clearing a like is a request in its own
 * right (`like/removelike`), not the omission of one.
 */
enum class LikeStatus { LIKE, DISLIKE, INDIFFERENT }

/** Who can see a playlist. YouTube's own three values, sent verbatim. */
enum class PlaylistPrivacy(val label: String, val apiValue: String) {
    PRIVATE("Private", "PRIVATE"),
    UNLISTED("Unlisted", "UNLISTED"),
    PUBLIC("Public", "PUBLIC"),
}

/**
 * One of the account's own playlists, as the picker lists them.
 *
 * [playlistId] is the raw id (no `VL`), because that is what the edit endpoint
 * takes; [browseId] is the same playlist addressed as a page. Keeping both
 * spares every caller from remembering which prefix each side wants.
 */
data class UserPlaylist(
    val playlistId: String,
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String?,
) {
    val browseId: String get() = "VL$playlistId"
}

/**
 * The per-track state that only YouTube can answer: its rating, and whether it
 * is in the library.
 *
 * Library membership is not addressable by video id — it is toggled with an
 * opaque feedback token that YouTube mints per row and per direction, so the
 * tokens have to be fetched before the action can be offered at all. Both
 * arrive together on the watch queue's own menu, which is why this is one
 * lookup rather than two.
 */
data class SongMenu(
    /**
     * The rating YouTube states on this row, or null when the row states
     * none — which is common, and is *not* the same as INDIFFERENT. A watch
     * queue frequently renders without a like button at all, and reading that
     * silence as "not liked" is how a liked song ends up claiming it isn't.
     */
    val likeStatus: LikeStatus?,
    val inLibrary: Boolean,
    val addToLibraryToken: String?,
    val removeFromLibraryToken: String?,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
