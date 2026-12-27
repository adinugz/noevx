package com.music.noevx.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.music.noevx.R
import com.music.noevx.auth.AuthStore
import com.music.noevx.auth.SignedIn
import com.music.noevx.auth.GoogleAccountSession
import com.music.noevx.auth.YouTubeProfile
import com.music.noevx.auth.profileId
import com.music.noevx.auth.sessionId
import com.music.noevx.auth.adjacentProfile
import com.music.noevx.data.AppUpdateChecker
import com.music.noevx.data.LocalMediaRepository
import com.music.noevx.data.LikeState
import com.music.noevx.data.YtMusicRepository
import com.music.noevx.data.model.SPOTIFY_MISSING_PREFIX
import com.music.noevx.data.model.SPOTIFY_PENDING_PREFIX
import com.music.noevx.data.spotify.SPOTIFY_PAGE_PREFIX
import com.music.noevx.data.spotify.SpotifyImporter
import com.music.noevx.data.spotify.SpotifyLibrary
import com.music.noevx.data.spotify.SpotifyTrack
import com.music.noevx.data.lyrics.EmbeddedLyrics
import com.music.noevx.data.lyrics.LyricLine
import com.music.noevx.data.lyrics.LyricsRepository
import com.music.noevx.data.lyrics.LyricsSource
import com.music.noevx.data.lyrics.lyricsResultIsCurrent
import com.music.noevx.data.settings.AppSettings
import com.music.noevx.data.innertube.Innertube
import com.music.noevx.data.innertube.InnertubeParser
import com.music.noevx.data.innertube.PlaybackTracker
import com.music.noevx.data.stats.ArtistFacts
import com.music.noevx.data.stats.HomeFeedCache
import com.music.noevx.data.stats.HomeMixEngine
import com.music.noevx.data.stats.HomeMixStore
import com.music.noevx.data.stats.HomeRecommender
import com.music.noevx.data.stats.ListeningSignals
import com.music.noevx.data.stats.ListeningStats
import com.music.noevx.data.stats.ReplayPeriod
import com.music.noevx.data.stats.SongEngagement
import com.music.noevx.data.innertube.StreamResolver
import com.music.noevx.auth.CapturedSession
import com.music.noevx.auth.WebSessionMode
import com.music.noevx.data.model.Account
import com.music.noevx.data.model.AccountChannel
import com.music.noevx.data.model.ArtistGroup
import com.music.noevx.data.model.ArtistPage
import com.music.noevx.data.model.BrowseType
import com.music.noevx.data.model.CommunityPlaylist
import com.music.noevx.data.model.DetailPage
import com.music.noevx.data.model.HistoryDay
import com.music.noevx.data.model.HomeHeroCard
import com.music.noevx.data.model.HomeHeroKind
import com.music.noevx.data.model.HomeMixes
import com.music.noevx.data.model.HomeVideo
import com.music.noevx.data.model.HomeShelf
import com.music.noevx.data.model.HomeShelfKind
import com.music.noevx.data.model.HomeWeekStats
import com.music.noevx.data.model.applyContentFilters
import com.music.noevx.data.model.kind
import com.music.noevx.data.model.toShelfItem
import com.music.noevx.data.model.withoutRepeatsOf
import com.music.noevx.data.model.LibraryPage
import com.music.noevx.data.model.LibraryState
import com.music.noevx.data.model.LikeStatus
import com.music.noevx.data.model.MoodGenre
import com.music.noevx.data.model.MoodGenreSection
import com.music.noevx.data.model.PlaylistPrivacy
import com.music.noevx.data.model.SearchFilter
import com.music.noevx.data.model.SearchResult
import com.music.noevx.data.model.ShelfItem
import com.music.noevx.data.model.Song
import com.music.noevx.data.model.SongMenu
import com.music.noevx.data.model.SubscriptionState
import com.music.noevx.data.model.UiState
import com.music.noevx.data.model.UserPlaylist
import com.music.noevx.data.model.SearchHistoryEntity
import com.music.noevx.data.model.EntityType
import com.music.noevx.data.settings.SearchHistory
import com.music.noevx.download.Downloads
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import com.music.noevx.data.sources.AddonSource
import com.music.noevx.data.sources.SourceKind
import com.music.noevx.data.sources.SourceRegistry
import com.music.noevx.data.sources.SourceResolver
import com.music.noevx.data.sources.TrackMatcher
import com.music.noevx.playback.AudioCache
import com.music.noevx.playback.QueueBuilder
import com.music.noevx.playback.BoundedContextRequests
import com.music.noevx.playback.contextEntryKey
import com.music.noevx.playback.StreamChoice
import com.music.noevx.ui.screens.CACHE_FOLDER_BROWSE_ID
import com.music.noevx.data.LocalGroup
import com.music.noevx.data.LocalGroups
import com.music.noevx.data.matchesSearch
import java.time.LocalDate
import kotlin.random.Random
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/** What the Search tab searches: YouTube Music, or the Local Music folder on this device. */
enum class SearchSource { YOUTUBE, LIBRARY, ADDONS }

/**
 * Listening-driven home refresh (Mochy's listening-break rules): this many
 * skips, or this many finished tracks, mark Home stale. The refresh itself
 * waits for the tab to reopen and runs at most once a minute; over thirty
 * minutes since the last full load it reloads fully instead of in place.
 */
private const val LISTENING_REFRESH_SKIPS = 2
private const val LISTENING_REFRESH_FINISHED = 4
private const val LISTENING_REFRESH_MIN_INTERVAL_MS = 60_000L
private const val LISTENING_FULL_RELOAD_AFTER_MS = 30 * 60 * 1000L

/**
 * The world around one artist, grouped by kind, for the "similar to"
 * page — Mochy's [SimilarGroups] on noevx types.
 */
data class SimilarGroups(
    val artists: List<ShelfItem> = emptyList(),
    val playlists: List<ShelfItem> = emptyList(),
    val songs: List<Song> = emptyList(),
    val albums: List<ShelfItem> = emptyList(),
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val authStore = AuthStore(app)

    // Process-wide, so the playback service offers Like on the same tracks.
    private val _signedIn = SignedIn.state(app)
    val signedIn: StateFlow<Boolean> = _signedIn.asStateFlow()

    private val _home = MutableStateFlow<UiState<List<HomeShelf>>>(UiState.Loading)
    val home: StateFlow<UiState<List<HomeShelf>>> = _home.asStateFlow()

    /**
     * Token for the next page of Home shelves; null once there's nothing
     * more. Declared here rather than by [loadMoreHome] because [init] calls
     * [loadHome] synchronously up to its first suspension point — a property
     * declared after [init] would still be null when that runs.
     */
    private var homeContinuation: String? = null

    /** Titles already on screen, so a later page can't repeat a shelf. */
    private val homeSeenTitles = mutableSetOf<String>()

    /**
     * The home page as served, before content filters: every shelf the
     * feed delivered, merged the same way [_home] is. The cache keeps the
     * raw page on disk and this keeps it in memory, so flipping a filter
     * switch in Settings re-derives the visible page from here — no
     * network re-fetch, and turning a filter back off brings its items
     * back. [_home] is always the filtered view of this list.
     */
    private var homeRawShelves: List<HomeShelf> = emptyList()

    /** The current content-filter settings, applied to a raw shelf list. */
    private fun applyHomeFilters(shelves: List<HomeShelf>): List<HomeShelf> =
        shelves.applyContentFilters(
            filterExplicit = AppSettings.filterExplicit.value,
            hideVideo = AppSettings.hideVideo.value,
            hideShorts = AppSettings.hideShorts.value,
            filterAi = AppSettings.filterAiContent.value,
        )

    /**
     * Re-derives the visible home page from [homeRawShelves] under the
     * current filter settings. Called when a filter switch changes, so the
     * page updates without a network round-trip. A page that is still
     * Loading or Error has no raw shelves to re-derive from and is left
     * alone — its next load applies the filters on the way in.
     */
    private fun republishHomeFiltered() {
        if (_home.value !is UiState.Success) return
        _home.value = UiState.Success(applyHomeFilters(homeRawShelves))
    }

    private val _homeLoadingMore = MutableStateFlow(false)

    /**
     * Requests still filling out the first Play page. The core feed and each
     * supplement browse run in parallel and publish as they land, so the list
     * goes Success while several shelves are still on the wire — counted here
     * so the feed can say more is coming instead of just ending mid-load.
     */
    private val _homePendingShelves = MutableStateFlow(0)

    /** True whenever shelves are still due at the end of the feed, from either source. */
    val homeLoadingMore: StateFlow<Boolean> =
        combine(_homeLoadingMore, _homePendingShelves) { paging, pending -> paging || pending > 0 }
            .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _homeRecentlyPlayedLoading = MutableStateFlow(false)
    val homeRecentlyPlayedLoading: StateFlow<Boolean> = _homeRecentlyPlayedLoading.asStateFlow()
    private val homeLoadGeneration = AtomicLong(0L)

    /**
     * Recommendation rows for the home tail, built by the full
     * [HomeRecommender] engine from this device's listening (and, where
     * the network answers, from related, radio, artist and genre pages).
     * Published when the engine lands; a run that returns nothing
     * (offline, or no signal yet) keeps the previous rows.
     */
    private val _homeRecommended = MutableStateFlow<List<HomeShelf>>(emptyList())
    val homeRecommended: StateFlow<List<HomeShelf>> = _homeRecommended.asStateFlow()

    /**
     * The remaining home sections, Mochy-style: each loads on its own
     * and shows only when its data exists, so one section failing never
     * takes the others down. The artist list is derived from the
     * recommendation rows (see [rebuildArtistList]) rather than fetched.
     * A run that returns nothing keeps the previous rows — the cache
     * published in [loadHome] is what a first visit shows.
     */
    private val _homeCommunity = MutableStateFlow<List<CommunityPlaylist>>(emptyList())
    val homeCommunity: StateFlow<List<CommunityPlaylist>> = _homeCommunity.asStateFlow()

    private val _homeArtistList = MutableStateFlow<List<ArtistGroup>>(emptyList())
    val homeArtistList: StateFlow<List<ArtistGroup>> = _homeArtistList.asStateFlow()

    private val _homeLiveShows = MutableStateFlow<List<HomeVideo>>(emptyList())
    val homeLiveShows: StateFlow<List<HomeVideo>> = _homeLiveShows.asStateFlow()

    private val _homeMusicVideos = MutableStateFlow<List<HomeVideo>>(emptyList())
    val homeMusicVideos: StateFlow<List<HomeVideo>> = _homeMusicVideos.asStateFlow()

    private val _homeAllTimeHits = MutableStateFlow<List<ShelfItem>>(emptyList())
    val homeAllTimeHits: StateFlow<List<ShelfItem>> = _homeAllTimeHits.asStateFlow()

    /**
     * "Paling sering diputar" (this month, by plays) and "Favorit yang
     * terlupakan" (liked, unplayed for 30 days or never) — Mochy's
     * MostPlayed and DontForgetTheseSongs. Both read only data Home
     * already holds (ListeningStats buckets + the library's liked
     * songs), so they cost no network fetch.
     */
    private val _homeMostPlayed = MutableStateFlow<List<ShelfItem>>(emptyList())
    val homeMostPlayed: StateFlow<List<ShelfItem>> = _homeMostPlayed.asStateFlow()

    private val _homeDontForget = MutableStateFlow<List<ShelfItem>>(emptyList())
    val homeDontForget: StateFlow<List<ShelfItem>> = _homeDontForget.asStateFlow()

    /**
     * "Daftar putar Anda": the account's own playlists plus the local
     * playlists made on this device. Empty when signed out and no local
     * playlist exists — the section simply does not appear.
     */
    private val _homeAccountPlaylists = MutableStateFlow<List<ShelfItem>>(emptyList())
    val homeAccountPlaylists: StateFlow<List<ShelfItem>> = _homeAccountPlaylists.asStateFlow()

    /** The taste profile the section loaders share for one refresh. */
    private var homeTasteProfile: HomeRecommender.TasteProfile? = null

    /** The in-flight section refresh; cancelled when a newer one starts. */
    private var sectionsJob: Job? = null

    /**
     * When Home was last fully loaded / refreshed (epoch ms), for the
     * listening-break rules in [onHomeShown]: at most one listening-driven
     * refresh a minute, and a gap over thirty minutes reloads fully.
     */
    private var lastHomeLoadAtMs = 0L
    private var lastHomeRefreshAtMs = 0L

    /**
     * The cold-start fallback for listeners with nothing personal yet —
     * see [HomeColdStartTracker]. Buffers each load's unslotted shelves and
     * decides, when the first page settles, whether they go to Home after
     * all; while active, refreshes and paging keep them on Home.
     */
    private val homeColdStart = HomeColdStartTracker()

    private val _explore = MutableStateFlow<UiState<List<MoodGenreSection>>>(UiState.Loading)
    val explore: StateFlow<UiState<List<MoodGenreSection>>> = _explore.asStateFlow()

    /**
     * The personal mixes and the week card at the head of Home, built from
     * [ListeningStats] on this device — see [HomeMixEngine]. Null while there
     * is too little listening to mix, in which case Home is the feed alone,
     * exactly as it was before the mixes existed.
     */
    private val _homeMixes = MutableStateFlow<HomeMixes?>(null)
    val homeMixes: StateFlow<HomeMixes?> = _homeMixes.asStateFlow()
    private val _homeWeekStats = MutableStateFlow<HomeWeekStats?>(null)
    val homeWeekStats: StateFlow<HomeWeekStats?> = _homeWeekStats.asStateFlow()
    private var mixesJob: Job? = null

    private val _selectedMoodGenre = MutableStateFlow<MoodGenre?>(null)
    val selectedMoodGenre: StateFlow<MoodGenre?> = _selectedMoodGenre.asStateFlow()

    private val _moodGenreShelves = MutableStateFlow<UiState<List<HomeShelf>>>(UiState.Loading)
    val moodGenreShelves: StateFlow<UiState<List<HomeShelf>>> = _moodGenreShelves.asStateFlow()

    /** "From the community" cards for the open genre page, or null while they load. */
    private val _genreCommunity = MutableStateFlow<List<CommunityPlaylist>?>(null)
    val genreCommunity: StateFlow<List<CommunityPlaylist>?> = _genreCommunity.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _results = MutableStateFlow<UiState<List<SearchResult>>?>(null)
    val results: StateFlow<UiState<List<SearchResult>>?> = _results.asStateFlow()

    /** The mixed YouTube Music result page is the fast, useful default. */
    private val _filter = MutableStateFlow(SearchFilter.ALL)
    val filter: StateFlow<SearchFilter> = _filter.asStateFlow()

    private val _searchLoadingMore = MutableStateFlow(false)
    val searchLoadingMore: StateFlow<Boolean> = _searchLoadingMore.asStateFlow()

    /** Increments once per first-page request so the UI can reset its list. */
    private val _searchScrollReset = MutableStateFlow(0)
    val searchScrollReset: StateFlow<Int> = _searchScrollReset.asStateFlow()

    /** True while a committed search is in flight — gates suggestion/media callbacks. */
    private var searchSubmitted = false

    /**
     * What the search page offers while a query is being typed, led by the
     * query itself.
     *
     * Non-empty *is* the signal that the field is mid-edit, so the screen
     * needs no second flag: these rows are shown in place of the results
     * whenever there are any, and cleared the moment a search is actually run
     * — see [submitSearch], [searchFor].
     *
     * Element 0 is always the raw text as typed. It's put there by the
     * keystroke itself rather than taken from the response, so the row the
     * thumb is already heading for is correct before the network answers, and
     * stays correct if it never does — YouTube's list never contains the
     * half-typed text, only completions of it.
     */
    private val _suggestions = MutableStateFlow<List<String>>(emptyList())
    val suggestions: StateFlow<List<String>> = _suggestions.asStateFlow()

    /**
     * Live media results shown alongside typeahead suggestions. Populated by a
     * lightweight search that runs in parallel with text completions; the UI
     * renders these as playable track cards and browse items below the text
     * suggestion rows. Cleared when the user commits to a search or empties
     * the field.
     */
    private val _typeaheadResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val typeaheadResults: StateFlow<List<SearchResult>> = _typeaheadResults.asStateFlow()

    /** Where the Search tab looks — see [setSearchSource]. */
    private val _searchSource = MutableStateFlow(SearchSource.YOUTUBE)
    val searchSource: StateFlow<SearchSource> = _searchSource.asStateFlow()

    /**
     * The Addons source's answer for the submitted query: every enabled addon
     * searched at once and their rows interleaved. Null until something has
     * been submitted. These songs carry source track keys, so a tap plays the
     * addon's own stream with no YouTube lookup in between.
     */
    private val _addonResults = MutableStateFlow<UiState<List<Song>>?>(null)
    val addonResults: StateFlow<UiState<List<Song>>?> = _addonResults.asStateFlow()
    private var addonSearchJob: Job? = null

    /** The words typed into the Addons search before, newest first. */
    val addonSearchHistory: StateFlow<List<String>> = SearchHistory.addonRecent

    fun removeAddonSearch(query: String) = SearchHistory.removeAddonQuery(query)

    fun clearAddonSearchHistory() = SearchHistory.clearAddonQueries()

    /** Every track in the Local Music folder, read when the Library source is picked. */
    private val _librarySongs = MutableStateFlow<UiState<List<Song>>>(UiState.Loading)

    /**
     * The Library source's answer for the current query: the Local Music
     * folder narrowed by the same match its own filter box uses, so the two
     * places never disagree about what is on the device. Null while the field
     * is empty — there is nothing asked yet.
     */
    val libraryResults: StateFlow<UiState<List<Song>>?> = combine(_librarySongs, _query) { state, query ->
        val term = query.trim()
        when {
            term.isEmpty() -> null
            state is UiState.Success -> UiState.Success(state.data.filter { it.matchesSearch(term) })
            else -> state
        }
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // The search pipeline's own state. Declared here, above [init], because
    // that is where the collector is started from and a property declared
    // below it would still be null when it runs. See [startSearchPipeline].

    /**
     * Buffered so an emission is never lost to a collector that happens to be
     * mid-search, and [BufferOverflow.DROP_OLDEST] because when two arrive
     * together the later one is the one meant.
     */
    private val searchRequests = MutableSharedFlow<SearchRequest>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    /**
     * The same arrangement as [searchRequests], for the typeahead — where the
     * drop policy earns its keep rather than just being safe: this one really
     * does take a keystroke each, and a fast typist's backlog should collapse
     * to the prefix they ended on instead of being worked through a letter at
     * a time.
     */
    private val suggestRequests = MutableSharedFlow<String>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    private val newestRequestId = AtomicLong(0L)

    /**
     * Results of recent searches, so a query searched before is answered
     * without asking again. That covers the two ways a query is repeated most:
     * a filter tab, which re-runs the same text against a different tab and
     * then usually goes back, and a term tapped out of the recent searches.
     *
     * Its other half is [prefixMatch], which is what the typeahead makes worth
     * keeping: picking "coldplay yellow" off a list is normally preceded by
     * having searched "coldplay", and those results are close enough to leave
     * up for the moment the narrower one takes rather than blanking the page
     * to a spinner.
     */
    private data class SearchCacheEntry(
        val rows: List<SearchResult>,
        val continuation: String?,
    )

    private data class SearchSession(
        val key: String,
        val requestId: Long,
        val filter: SearchFilter,
        val continuation: String?,
    )

    private val searchCache = LruCache<String, SearchCacheEntry>(SEARCH_CACHE_ENTRIES)
    private var searchSession: SearchSession? = null

    /** Synced lyrics for whatever is playing; null while unknown or absent. */
    private val _lyrics = MutableStateFlow<List<LyricLine>?>(null)
    val lyrics: StateFlow<List<LyricLine>?> = _lyrics.asStateFlow()

    /** Which of the four databases [lyrics] came from, for the panel's credit. */
    private val _lyricsSource = MutableStateFlow<LyricsSource?>(null)
    val lyricsSource: StateFlow<LyricsSource?> = _lyricsSource.asStateFlow()

    /**
     * Whether the lookup for the current track has finished. [lyrics] alone
     * can't tell "still looking" apart from "looked, found nothing" — both
     * are null — and the player needs that distinction to show "Lyrics not
     * available" only once it actually means that.
     */
    private val _lyricsChecked = MutableStateFlow(false)
    val lyricsChecked: StateFlow<Boolean> = _lyricsChecked.asStateFlow()

    private var lyricsJob: Job? = null
    private val manualLyricsJobs = mutableMapOf<LyricsSource, Job>()

    private val _lyricsProviderStates = MutableStateFlow(
        LyricsSource.entries.associateWith { LyricsProviderState.NOT_FETCHED },
    )
    val lyricsProviderStates: StateFlow<Map<LyricsSource, LyricsProviderState>> =
        _lyricsProviderStates.asStateFlow()

    /** Completed hits are retained for the playing track so choosing one is instant. */
    private val lyricsProviderResults = ConcurrentHashMap<LyricsSource, LyricsRepository.Result>()

    private data class LyricsRequest(
        val videoId: String,
        val title: String,
        val artist: String,
        val durationMs: Long,
        val album: String?,
    )

    private var currentLyricsRequest: LyricsRequest? = null
    private var currentLyricsLocalUri: String? = null
    private var lyricsGeneration = 0L
    private var selectedLyricsSource: LyricsSource? = null

    /** Set by [reloadLyrics] so the next lookup bypasses the shared cache. */
    private var forceNextLyricsLookup = false

    /**
     * What the loaded lyrics are for. Both the track *and* the settings that
     * chose them, so switching a source on or off re-runs the lookup rather
     * than leaving the last answer sitting on a player that would now find a
     * different one.
     */
    private var lyricsFor: Pair<String, Set<LyricsSource>>? = null

    /**
     * Called as the playing track changes; cheap no-op when already loaded.
     *
     * [localUri] is the file this track plays from when it is on the device,
     * and it is tried before the network: a downloaded track had its lyrics
     * fetched once already and written into its own file (see `LyricsTag`), so
     * asking the same servers again is a round trip to arrive at a string that
     * is on disk — and one that fails outright with the connection off, which
     * is what made a downloaded song show nothing offline.
     */
    fun loadLyrics(
        videoId: String,
        title: String,
        artist: String,
        durationMs: Long,
        album: String? = null,
        localUri: String? = null,
    ) {
        // Episodes are speech; there are no lyrics to look up. Clear the
        // previous track's state too: returning alone left lyricsChecked
        // false, so the player sat on "checking the lyric sheet" forever.
        if (videoId.startsWith("pod:")) {
            // Invalidate the previous track's generation too: a shared
            // lookup outlives its caller, and its provider reports must
            // not land on the episode that replaced it.
            lyricsGeneration += 1
            lyricsJob?.cancel()
            manualLyricsJobs.values.forEach(Job::cancel)
            manualLyricsJobs.clear()
            lyricsProviderResults.clear()
            currentLyricsRequest = null
            currentLyricsLocalUri = null
            lyricsFor = null
            selectedLyricsSource = null
            _lyrics.value = null
            _lyricsSource.value = null
            _lyricsChecked.value = true
            return
        }
        val sources = if (AppSettings.syncedLyrics.value) {
            AppSettings.lyricsSources.value
        } else {
            emptySet()
        }
        val key = videoId to sources
        if (lyricsFor == key) return
        // The duration lands a beat after the track, and a database match needs
        // it. Turned away here rather than inside the job below: claiming the
        // lookup first and giving it up asynchronously means the very re-trigger
        // that carries the duration can arrive while the claim still stands, be
        // dropped as a duplicate, and leave the track marked as being looked up
        // by nobody — which is what left a paused track loading for ever, since
        // pausing is when the duration is most likely to arrive a frame late.
        if (localUri == null && durationMs <= 0L) return
        currentLyricsLocalUri = localUri
        lyricsFor = key
        lyricsGeneration += 1
        val generation = lyricsGeneration
        val forceRefresh = forceNextLyricsLookup
        forceNextLyricsLookup = false
        currentLyricsRequest = LyricsRequest(videoId, title, artist, durationMs, album)
        selectedLyricsSource = null
        manualLyricsJobs.values.forEach(Job::cancel)
        manualLyricsJobs.clear()
        lyricsProviderResults.clear()
        _lyricsProviderStates.value =
            LyricsSource.entries.associateWith { LyricsProviderState.NOT_FETCHED }
        _lyrics.value = null
        _lyricsSource.value = null
        lyricsJob?.cancel()
        if (sources.isEmpty()) {
            // Switched off, or every source unticked. Nothing to look up, and
            // nothing to say about it — the player drops the lyric strip
            // rather than reporting a track with no lyrics.
            _lyricsChecked.value = true
            return
        }
        _lyricsChecked.value = false
        lyricsJob = viewModelScope.launch {
            // The file first, and without the duration gate below: a length is
            // only needed to *match* a track against a stranger's database, and
            // nothing is being matched here — these lyrics were written into
            // this exact file, for this exact recording.
            if (localUri != null) {
                EmbeddedLyrics.forUri(getApplication(), localUri)?.let { embedded ->
                    if (!lyricsResultIsCurrent(generation, lyricsGeneration)) return@launch
                    _lyrics.value = embedded
                    // No source to name: what the file records is the lyrics,
                    // not which of the eight services they came from months ago.
                    _lyricsSource.value = null
                    _lyricsChecked.value = true
                    return@launch
                }
            }
            if (durationMs <= 0L) {
                // Duration arrives a beat after the track does; wait for it.
                lyricsFor = null
                return@launch
            }
            // The UI waits at most [LYRICS_UI_DEADLINE_MS]: past that the
            // panel settles as unavailable rather than spinning against
            // the audio stream for bandwidth, while the shared lookup
            // carries on and its answer is cached for the next ask.
            val found = LyricsRepository.lyrics(
                videoId, title, artist, durationMs, album, sources,
                AppSettings.lyricsSourceOrder.value, AppSettings.prioritizeSyllableSync.value,
                onSourceStarted = { source -> providerStarted(generation, source) },
                onSourceResult = { source, result ->
                    providerFinished(generation, source, result)
                },
                onSourceCancelled = { source -> providerCancelled(generation, source) },
                deadlineMs = LYRICS_UI_DEADLINE_MS,
                forceRefresh = forceRefresh,
            )
            // A shared lookup can land after the track changed; its
            // answer belongs to the previous song and must not render.
            if (!lyricsResultIsCurrent(generation, lyricsGeneration)) return@launch
            if (found != null) {
                // A lookup joined from the service, or answered from
                // cache, reports no per-provider states; record the
                // winner so the source drawer still names it.
                lyricsProviderResults[found.source] = found
                _lyricsProviderStates.update {
                    it + (found.source to LyricsProviderState.FOUND)
                }
            }
            val selected = selectedLyricsSource?.let(lyricsProviderResults::get) ?: found
            _lyrics.value = selected?.lines
            _lyricsSource.value = selected?.source
            _lyricsChecked.value = true
        }
    }

    /**
     * "Muat Ulang" for the lyrics panel: throw away everything the current
     * track's lookup produced — including a completed hit, which is exactly
     * what makes a wrong-version lyric stick — and run the lookup again from
     * scratch. [loadLyrics] would otherwise early-return on [lyricsFor], so
     * the claim is cleared first; the rest of the reset (generation bump,
     * provider states, cached hits, in-flight jobs) is [loadLyrics]'s own.
     * A manual provider choice is deliberately not kept: the reload is a
     * fresh automatic race, and the winner becomes the displayed lyrics.
     * The display re-anchors on its own: the lyric playhead is driven by
     * playback position, so new lines are highlighted from the position the
     * song is actually at, not from where the old lines left off.
     */
    fun reloadLyrics() {
        val request = currentLyricsRequest ?: return
        lyricsFor = null
        forceNextLyricsLookup = true
        loadLyrics(
            videoId = request.videoId,
            title = request.title,
            artist = request.artist,
            durationMs = request.durationMs,
            album = request.album,
            localUri = currentLyricsLocalUri,
        )
    }

    /**
     * Selects a provider from the player drawer. Completed hits are applied
     * from memory; misses are inert; only an untouched provider goes online.
     */
    fun selectLyricsProvider(source: LyricsSource) {
        val request = currentLyricsRequest ?: return
        when (_lyricsProviderStates.value[source]) {
            LyricsProviderState.FOUND -> {
                selectedLyricsSource = source
                lyricsProviderResults[source]?.let(::showLyricsResult)
            }
            LyricsProviderState.FETCHING -> {
                // Apply it as soon as the already-running automatic attempt completes.
                selectedLyricsSource = source
            }
            LyricsProviderState.NOT_FETCHED, null -> {
                selectedLyricsSource = source
                fetchLyricsProvider(request, lyricsGeneration, source)
            }
            LyricsProviderState.NOT_FOUND -> Unit
        }
    }

    private fun fetchLyricsProvider(
        request: LyricsRequest,
        generation: Long,
        source: LyricsSource,
    ) {
        if (manualLyricsJobs[source]?.isActive == true) return
        manualLyricsJobs[source] = viewModelScope.launch {
            // A tap is a deliberate ask: bypass any cached miss, and
            // apply the return value itself — a cache hit or a deadline
            // expiry reports nothing through the provider callbacks.
            val found = LyricsRepository.lyrics(
                videoId = request.videoId,
                title = request.title,
                artist = request.artist,
                durationMs = request.durationMs,
                album = request.album,
                sources = setOf(source),
                order = listOf(source),
                prioritizeSyllableSync = false,
                onSourceStarted = { provider -> providerStarted(generation, provider) },
                onSourceResult = { provider, result ->
                    providerFinished(generation, provider, result)
                },
                onSourceCancelled = { provider -> providerCancelled(generation, provider) },
                deadlineMs = LYRICS_UI_DEADLINE_MS,
                forceRefresh = true,
            )
            if (!lyricsResultIsCurrent(generation, lyricsGeneration)) return@launch
            if (found != null) {
                providerFinished(generation, source, found)
            } else if (_lyricsProviderStates.value[source] == LyricsProviderState.FETCHING) {
                // Deadline passed with the shared lookup still running;
                // if it lands, its provider report can still flip this
                // to found. Until then the row must not spin forever.
                providerFinished(generation, source, null)
            }
        }
    }

    private fun providerStarted(generation: Long, source: LyricsSource) {
        if (generation != lyricsGeneration) return
        _lyricsProviderStates.update { it + (source to LyricsProviderState.FETCHING) }
    }

    private fun providerFinished(
        generation: Long,
        source: LyricsSource,
        result: LyricsRepository.Result?,
    ) {
        if (generation != lyricsGeneration) return
        if (result == null) {
            _lyricsProviderStates.update { it + (source to LyricsProviderState.NOT_FOUND) }
            return
        }
        lyricsProviderResults[source] = result
        _lyricsProviderStates.update { it + (source to LyricsProviderState.FOUND) }
        if (selectedLyricsSource == source) showLyricsResult(result)
    }

    private fun providerCancelled(generation: Long, source: LyricsSource) {
        if (generation != lyricsGeneration) return
        _lyricsProviderStates.update { states ->
            if (states[source] == LyricsProviderState.FETCHING) {
                states + (source to LyricsProviderState.NOT_FETCHED)
            } else {
                states
            }
        }
        // A tap may have selected a provider while the priority race was still
        // using it. If that race then cancels the loser, honour the tap with a
        // dedicated request instead of leaving the row stuck at "Fetching".
        if (selectedLyricsSource == source) {
            currentLyricsRequest?.let { fetchLyricsProvider(it, generation, source) }
        }
    }

    private fun showLyricsResult(result: LyricsRepository.Result) {
        _lyrics.value = result.lines
        _lyricsSource.value = result.source
        _lyricsChecked.value = true
    }

    private val _account = MutableStateFlow<Account?>(null)
    val account: StateFlow<Account?> = _account.asStateFlow()

    /**
     * The channels this login can act as. Empty until the picker asks for
     * them — it is one more request per sign-in and nothing else on the
     * settings page needs the answer.
     */
    private val _channels = MutableStateFlow<List<AccountChannel>>(emptyList())
    val channels: StateFlow<List<AccountChannel>> = _channels.asStateFlow()

    private val _channelsLoading = MutableStateFlow(false)
    val channelsLoading: StateFlow<Boolean> = _channelsLoading.asStateFlow()

    /**
     * The chosen channel's [AccountChannel.key], or null while the app is
     * acting as whichever channel YouTube Music serves by default.
     */
    private val _selectedChannelKey = MutableStateFlow(
        authStore.activeSession?.activeProfileId ?: authStore.channelPageId ?: authStore.channelDataSyncId,
    )
    val selectedChannelKey: StateFlow<String?> = _selectedChannelKey.asStateFlow()

    private val _selectedChannelName = MutableStateFlow(
        authStore.activeSession?.profiles?.firstOrNull { it.profileId == authStore.activeProfileId }?.name
            ?: authStore.channelName,
    )
    val selectedChannelName: StateFlow<String?> = _selectedChannelName.asStateFlow()

    /** Source of truth for Google sessions and their YouTube identities. */
    private val _googleAccounts = MutableStateFlow(authStore.sessions)
    val googleAccounts: StateFlow<List<GoogleAccountSession>> = _googleAccounts.asStateFlow()
    private val _activeAccountId = MutableStateFlow(authStore.activeSession?.accountId)
    val activeAccountId: StateFlow<String?> = _activeAccountId.asStateFlow()
    private val _activeProfileId = MutableStateFlow(authStore.activeProfileId)
    val activeProfileId: StateFlow<String?> = _activeProfileId.asStateFlow()

    private val _history = MutableStateFlow<UiState<List<Song>>>(UiState.Loading)
    val history: StateFlow<UiState<List<Song>>> = _history.asStateFlow()

    /**
     * The same history grouped by day, for the History page's date
     * headings. Loaded by the same fetch as [history] — one call, two
     * shapes — so the flat list the speed dial and the queue read stays
     * exactly what it was.
     */
    private val _historyGroups = MutableStateFlow<UiState<List<HistoryDay>>>(UiState.Loading)
    val historyGroups: StateFlow<UiState<List<HistoryDay>>> = _historyGroups.asStateFlow()

    /**
     * On-repeat picks for the Home hero carousel: the first two are the
     * "Sering diputar" cards; the rest back the middle group when the feed
     * has no similar or recommendation shelves to draw from. Set alongside
     * the mixes in [refreshHomeMixes].
     */
    private val _heroOnRepeat = MutableStateFlow<List<Song>>(emptyList())

    /**
     * The mix pool for the hero's Gacha pick: everything playable this
     * device already knows about, refreshed with the mixes. The pick
     * itself is drawn live in [buildHomeHeroCards] so a pick that collides
     * with an earlier card is skipped instead of dropping the card.
     */
    private val _heroPool = MutableStateFlow<List<Song>>(emptyList())

    /**
     * The Home hero carousel, derived from data Home already loads — no new
     * fetch. Continue is the Recents shelf's first song (the history page's
     * list is only loaded when that page opens, so it is the fallback);
     * On repeat is engagement; Speed Dial is the recents/on-repeat/
     * most-played covers; Gacha is drawn from Mochy's pool formula
     * (most-played + forgotten favourites + recommender rows + history
     * + recents, covers only); the Because You Listen cards are one per
     * recommender seed, then on-repeat, playlist picks and keep
     * listening fill the rest. Rebuilt whenever any of those lands;
     * empty until the first of them does, so the carousel simply
     * doesn't render on a fresh install.
     */
    // Nine sources, so the array form — the typed combine overload
    // does not resolve at this arity in this build; the same form is
    // already used for the SMB fields below. The casts are safe: each
    // slot's flow type is fixed above.
    val homeHero: StateFlow<List<HomeHeroCard>> = combine(
        _home, _history, _heroOnRepeat, _homeMixes, _heroPool,
        _homeMostPlayed, _homeDontForget, _homeRecommended, _homeAccountPlaylists,
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        buildHomeHeroCards(
            args[0] as UiState<List<HomeShelf>>,
            args[1] as UiState<List<Song>>,
            args[2] as List<Song>,
            args[3] as HomeMixes?,
            args[4] as List<Song>,
            args[5] as List<ShelfItem>,
            args[6] as List<ShelfItem>,
            args[7] as List<HomeShelf>,
            args[8] as List<ShelfItem>,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _library = MutableStateFlow<UiState<LibraryPage>>(UiState.Loading)
    val library: StateFlow<UiState<LibraryPage>> = _library.asStateFlow()

    /** In-memory cache is partitioned by account and profile; it is never shared. */
    private data class ListenerSnapshot(
        val account: Account?, val library: UiState<LibraryPage>,
        val history: UiState<List<Song>>, val playlists: List<UserPlaylist>,
        val owned: Map<String, Boolean>,
    )
    private val listenerCache = mutableMapOf<String, ListenerSnapshot>()

    /**
     * Album / artist / playlist pages, as a stack — opening an artist from an
     * album page and pressing back returns to the album, not to search.
     */
    private val _detailStack = MutableStateFlow<List<DetailPage>>(emptyList())
    val detailStack: StateFlow<List<DetailPage>> = _detailStack.asStateFlow()

    /**
     * Playlists already containing the picker's target track, by playlist id.
     * Only positive answers are published — unknown and absent look the same
     * in the sheet, which is the honest rendering of a check that is still
     * running or was never made.
     */
    private val _playlistsContaining = MutableStateFlow<Set<String>>(emptySet())
    val playlistsContaining: StateFlow<Set<String>> = _playlistsContaining.asStateFlow()

    /** Membership answers already paid for, keyed playlistId to videoId. */
    private val membershipCache = mutableMapOf<Pair<String, String>, Boolean>()
    private var membershipJob: Job? = null

    /**
     * Fills [playlistsContaining] for [song] without ever blocking the
     * picker: open playlist pages and the cache answer immediately, the
     * rest are fetched one at a time, capped, with a pause between them —
     * a burst of parallel playlist reads is what YouTube rate-limits.
     * Playlists past the cap stay unmarked rather than guessed.
     */
    fun checkPlaylistMembership(song: Song, playlists: List<UserPlaylist>) {
        membershipJob?.cancel()
        val known = mutableSetOf<String>()
        val pending = mutableListOf<UserPlaylist>()
        for (playlist in playlists) {
            val openSongs = (_detailStack.value.firstOrNull { it.browseId == playlist.browseId }
                ?.songs as? UiState.Success)?.data
            val cached = membershipCache[playlist.playlistId to song.videoId]
            when {
                openSongs != null -> {
                    val inside = openSongs.any { it.videoId == song.videoId }
                    membershipCache[playlist.playlistId to song.videoId] = inside
                    if (inside) known += playlist.playlistId
                }
                cached == true -> known += playlist.playlistId
                cached == null -> pending += playlist
            }
        }
        _playlistsContaining.value = known
        if (pending.isEmpty()) return
        membershipJob = viewModelScope.launch {
            for (playlist in pending.take(MAX_MEMBERSHIP_CHECKS)) {
                val songs = YtMusicRepository.allSongs(playlist.browseId).getOrNull() ?: continue
                val inside = songs.any { it.videoId == song.videoId }
                membershipCache[playlist.playlistId to song.videoId] = inside
                if (inside) _playlistsContaining.value += playlist.playlistId
                delay(MEMBERSHIP_CHECK_PAUSE_MS)
            }
        }
    }

    /** UI-side continuation fetches that can be handed to the playback service. */
    private val fillInJobs = mutableMapOf<String, Job>()

    private val _releaseLibrary = MutableStateFlow<Map<String, LibraryState>>(emptyMap())

    /**
     * Library state of releases that are only a card on some page — the artist
     * page's top release — keyed by browse id. They have no page of their own on
     * the stack to carry it, so it is read off the release and kept here.
     */
    val releaseLibrary: StateFlow<Map<String, LibraryState>> = _releaseLibrary.asStateFlow()

    /** Reads whether the release [browseId] is saved, once; a no-op if already known. */
    fun loadReleaseLibrary(browseId: String) {
        if (browseId in _releaseLibrary.value) return
        viewModelScope.launch {
            YtMusicRepository.releaseLibraryState(browseId).getOrNull()?.let { state ->
                _releaseLibrary.value += (browseId to state)
            }
        }
    }

    /** Saves the release [browseId] to the library or takes it out, as [toggleLibrary] does for a page. */
    fun toggleReleaseLibrary(browseId: String) {
        if (!requireSignIn()) return
        viewModelScope.launch {
            val current = _releaseLibrary.value[browseId]
                ?: YtMusicRepository.releaseLibraryState(browseId).getOrNull()
                ?: return@launch
            val target = !current.saved
            _releaseLibrary.value += (browseId to current.copy(saved = target))
            if (YtMusicRepository.setSaved(current.playlistId, target).isSuccess) {
                libraryStale = true
            } else {
                _releaseLibrary.value += (browseId to current)
            }
        }
    }


    /** Set once per launch if GitHub has a release newer than this build. */
    val updateAvailable: StateFlow<AppUpdateChecker.UpdateInfo?> = AppUpdateChecker.available

    // ---- Ratings, library and playlists -------------------------------------

    /**
     * Ratings this session has set, which win over whatever the library feed
     * last said.
     *
     * Kept apart from the library rather than folded into it because the two
     * answer different questions: Liked Music is what YouTube knew when the
     * page was fetched, and this is what the user has done since. Layering
     * them ([likeStatuses]) means a tap shows immediately without the library
     * having to be re-fetched, and a later refresh can't undo it.
     */
    /** Every rating known for this account: the library's, then this session's. */
    val likeStatuses: StateFlow<Map<String, LikeStatus>> =
        combine(_library, LikeState.overrides) { library, overrides ->
            val liked = (library as? UiState.Success)?.data?.likedSongs
                ?.associate { it.videoId to LikeStatus.LIKE }
                .orEmpty()
            liked + overrides
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    fun likeStatusOf(videoId: String): LikeStatus =
        likeStatuses.value[videoId] ?: LikeStatus.INDIFFERENT

    /**
     * Sets (or clears) the thumbs rating on [videoId].
     *
     * Written to the screen first and rolled back if YouTube refuses. A rating
     * is a one-tap, low-stakes action taken while a song is playing; waiting
     * on a round trip before the heart fills reads as the tap not having
     * registered, and people tap again.
     */
    fun setLike(videoId: String, status: LikeStatus) {
        if (!requireSignIn()) return
        val previous = likeStatusOf(videoId)
        if (previous == status) return
        LikeState.set(videoId, status)
        viewModelScope.launch {
            YtMusicRepository.rate(videoId, status).fold(
                onSuccess = {
                    // Liked Music is now out of date either way.
                    libraryStale = true
                    if (status != LikeStatus.LIKE) dropFromLikedLists(videoId)
                    // Clearing the heart means forgetting the song, not
                    // demoting it — see [forgetFromLibrary].
                    val unliked = previous == LikeStatus.LIKE &&
                        status == LikeStatus.INDIFFERENT
                    if (unliked) forgetFromLibrary(videoId)
                },
                onFailure = {
                    LikeState.set(videoId, previous)
                },
            )
        }
    }

    /**
     * Takes an un-liked track out of the library as well, and reports whether
     * it did.
     *
     * Liking and saving are two independent flags on YouTube's side, and
     * clearing only the first leaves the song saved — still feeding the
     * Library tab's Artists shelf, still in the library feeds, with nowhere
     * left in this app to reach it and finish the job. Clearing the heart
     * reads as "forget this song", so it clears both.
     *
     * The token is fetched here rather than taken from [songMenu] because the
     * heart in the player never opens a menu, so there is often nothing
     * cached to take. One extra request, on an action nobody performs in bulk.
     * A song that was never saved has no removal token and this is a no-op.
     */
    private suspend fun forgetFromLibrary(videoId: String): Boolean {
        val menu = YtMusicRepository.songMenu(videoId).getOrNull() ?: return false
        val token = menu.removeFromLibraryToken?.takeIf { menu.inLibrary } ?: return false
        if (YtMusicRepository.setLibraryStatus(token).isFailure) return false
        // The menu may be the one on screen; don't leave it offering a
        // removal that has already happened.
        _songMenu.value = _songMenu.value?.copy(inLibrary = false)
        return true
    }

    /**
     * Takes an un-liked track out of the lists that exist *because* it was
     * liked — the Library tab's Liked Music section, and the Liked Music page
     * itself if it happens to be open.
     *
     * Marking the library stale isn't enough on its own: that only acts when
     * the tab is next opened, and un-liking is nearly always done from inside
     * one of these two lists, looking straight at the row. Leaving it there
     * reads as the tap not having worked — the menu says "Like" again while
     * the song sits in Liked Music.
     *
     * Only ever removes. A track liked from somewhere else doesn't get spliced
     * into a list that YouTube orders for itself; the next fetch places it.
     */
    private fun dropFromLikedLists(videoId: String) {
        val library = (_library.value as? UiState.Success)?.data
        if (library != null && library.likedSongs.any { it.videoId == videoId }) {
            _library.value = UiState.Success(
                library.copy(likedSongs = library.likedSongs.filterNot { it.videoId == videoId }),
            )
        }
        _detailStack.value = _detailStack.value.map { page ->
            val songs = (page.songs as? UiState.Success)?.data
            if (page.browseId != YtMusicRepository.LIKED_MUSIC || songs == null) {
                page
            } else {
                page.copy(songs = UiState.Success(songs.filterNot { it.videoId == videoId }))
            }
        }
    }

    /** The heart: liked becomes neutral, anything else becomes liked. */
    fun toggleLike(videoId: String) = setLike(
        videoId,
        if (likeStatusOf(videoId) == LikeStatus.LIKE) LikeStatus.INDIFFERENT else LikeStatus.LIKE,
    )

    /** As [toggleLike], for the thumb-down. */
    fun toggleDislike(videoId: String): LikeStatus? {
        if (!requireSignIn()) return null
        val previous = likeStatusOf(videoId)
        setLike(
            videoId,
            if (previous == LikeStatus.DISLIKE) {
                LikeStatus.INDIFFERENT
            } else {
                LikeStatus.DISLIKE
            },
        )
        return previous
    }

    /**
     * Saves the album or playlist [browseId] to the library, or takes it out.
     *
     * Written to the screen first and rolled back if YouTube refuses, for the
     * same reason [setLike] is: it is one tap on a page the user is looking at,
     * and a control that waits on a round trip before it changes reads as a tap
     * that missed.
     *
     * A page with no [DetailPage.library] is one YouTube never offered to save
     * — a local page, an auto-playlist, a generated mix — and the UI has no
     * control on it to have been tapped, so this is a no-op rather than a guess.
     */
    fun toggleLibrary(browseId: String) {
        if (!requireSignIn()) return
        val current = _detailStack.value.firstOrNull { it.browseId == browseId }?.library ?: return
        val target = !current.saved
        setSavedOnPage(browseId, target)
        viewModelScope.launch {
            if (YtMusicRepository.setSaved(current.playlistId, target).isSuccess) {
                // The Library tab's Albums/Playlists shelf is now out of date.
                libraryStale = true
            } else {
                setSavedOnPage(browseId, current.saved)
            }
        }
    }

    /**
     * Subscribes to the artist page [browseId]'s channel, or unsubscribes.
     *
     * The release equivalent is [toggleLibrary], and this behaves the same way:
     * optimistic, rolled back on refusal, and a no-op on a page whose header
     * never offered a subscribe button — a signed-out response among them.
     */
    fun toggleSubscription(browseId: String) {
        if (!requireSignIn()) return
        val current = _detailStack.value
            .firstOrNull { it.browseId == browseId }?.subscription ?: return
        val target = !current.subscribed
        setSubscribedOnPage(browseId, target)
        viewModelScope.launch {
            if (YtMusicRepository.setSubscribed(current.channelId, target).isSuccess) {
                // The Library tab's Subscriptions shelf is now out of date.
                libraryStale = true
            } else {
                setSubscribedOnPage(browseId, current.subscribed)
            }
        }
    }

    /** As [setSavedOnPage], for the artist header's subscribe button. */
    private fun setSubscribedOnPage(browseId: String, subscribed: Boolean) {
        _detailStack.value = _detailStack.value.map { page ->
            val subscription = page.subscription
            if (page.browseId != browseId || subscription == null) {
                page
            } else {
                page.copy(subscription = subscription.copy(subscribed = subscribed))
            }
        }
    }

    /**
     * Restates whether a page is saved. By id rather than by index: the user may
     * have pushed or popped pages while the write was in flight.
     */
    private fun setSavedOnPage(browseId: String, saved: Boolean) {
        _detailStack.value = _detailStack.value.map { page ->
            val library = page.library
            if (page.browseId != browseId || library == null) {
                page
            } else {
                page.copy(library = library.copy(saved = saved))
            }
        }
    }

    /**
     * The open track menu's account state, or null while it is still being
     * fetched. Only one menu can be open at a time, so one slot is enough.
     */
    private val _songMenu = MutableStateFlow<SongMenu?>(null)
    val songMenu: StateFlow<SongMenu?> = _songMenu.asStateFlow()

    private var songMenuJob: Job? = null

    /** In-flight liked-library continuation sync — see [syncLikedMusic]. */
    private var likedSyncJob: Job? = null

    /**
     * Loads the account state behind an opening track menu — the library
     * tokens, and any rating the response happens to state.
     *
     * The rating is only ever taken when it *adds* something: a LIKE or a
     * DISLIKE the library couldn't have told us, such as a disliked track or
     * one liked past the tenth page of Liked Music. An INDIFFERENT is
     * discarded.
     *
     * That asymmetry is not fussiness. This lookup reads a watch queue, and a
     * watch queue routinely renders a liked track with no rating on it at all;
     * believing that silence downgraded songs sitting in Liked Music to
     * "not liked" a beat after their menu opened — the label changing under
     * the user, with no request sent and nothing removed.
     */
    fun loadSongMenu(videoId: String?) {
        songMenuJob?.cancel()
        _songMenu.value = null
        if (videoId == null || !_signedIn.value) return
        songMenuJob = viewModelScope.launch {
            val menu = YtMusicRepository.songMenu(videoId).getOrNull() ?: return@launch
            _songMenu.value = menu
            LikeState.rememberStated(videoId, menu.likeStatus)
        }
    }

    /** The account's own playlists, for the picker and the library tab. */
    private val _playlists = MutableStateFlow<List<UserPlaylist>>(emptyList())
    val playlists: StateFlow<List<UserPlaylist>> = _playlists.asStateFlow()

    private val _playlistsLoading = MutableStateFlow(false)
    val playlistsLoading: StateFlow<Boolean> = _playlistsLoading.asStateFlow()

    /** Re-fetched rather than cached for the session: playlists are edited here. */
    fun loadPlaylists() {
        if (!_signedIn.value || _playlistsLoading.value) return
        val identity = listenerKey()
        _playlistsLoading.value = true
        viewModelScope.launch {
            YtMusicRepository.userPlaylists().onSuccess { if (identity == listenerKey()) _playlists.value = it }
            if (identity == listenerKey()) _playlistsLoading.value = false
        }
    }

    /**
     * The library feed's Playlists shelf, rewritten by [edit].
     *
     * Every playlist edit has to do this by hand, because the library tab reads
     * `_library` and nothing else — [playlists] is the picker's list, not the
     * tab's — so a rename that only updated that list left the card on screen
     * still bearing the old name.
     *
     * Re-fetching instead is what this replaces, and it did not work: YouTube's
     * `FEmusic_liked_playlists` is eventually consistent, and a fetch fired the
     * moment an edit returns reliably answers with the state from *before* it.
     * So the edit was applied, the feed denied it, and the denial is what
     * reached the screen — the bug this exists to fix. The re-fetch still
     * happens, via [libraryStale], once the tab is next opened and the feed has
     * caught up.
     *
     * A shelf that isn't there yet is created by [edit] returning rows for it
     * (a first playlist has no shelf to add to), and one left empty is dropped —
     * see [LibraryScreen], which draws the create tile with or without a shelf.
     */
    private fun editPlaylistShelf(edit: (List<ShelfItem>) -> List<ShelfItem>) {
        val page = (_library.value as? UiState.Success)?.data ?: return
        val existing = page.shelves.firstOrNull { it.title == YtMusicRepository.PLAYLISTS_SHELF }
        val items = edit(existing?.items.orEmpty())
        if (items == existing?.items) return
        val shelves = when {
            existing == null && items.isEmpty() -> return
            // No shelf yet: this is the account's first playlist, so the feed
            // has never had one to send. Leads the page, as the feed orders it.
            existing == null ->
                listOf(HomeShelf(YtMusicRepository.PLAYLISTS_SHELF, items)) + page.shelves
            // Emptied by deleting the last playlist. Dropped rather than left as
            // a heading over nothing; the create tile is drawn either way.
            items.isEmpty() -> page.shelves.filterNot { it === existing }
            else -> page.shelves.map { if (it === existing) existing.copy(items = items) else it }
        }
        _library.value = UiState.Success(page.copy(shelves = shelves))
    }

    /**
     * Restates a playlist's name everywhere it is currently drawn: its card in
     * the library, the picker's list, and its own open page — header and top
     * bar both, which read [DetailPage.title].
     */
    private fun setPlaylistTitle(playlist: UserPlaylist, title: String) {
        _playlists.value = _playlists.value.map {
            if (it.playlistId == playlist.playlistId) it.copy(title = title) else it
        }
        editPlaylistShelf { items ->
            items.map { if (it.browseId == playlist.browseId) it.copy(title = title) else it }
        }
        _detailStack.value = _detailStack.value.map {
            if (it.browseId == playlist.browseId) it.copy(title = title) else it
        }
    }

    /**
     * Adds [song] to every playlist in [playlists] — the picker's ticked rows —
     * and reports how each went, once, when they all have.
     *
     * Not optimistic, unlike a rating: the picker closes on the tap and there is
     * nothing left of it to update, and a playlist that shows a track it turned
     * out not to have taken is worse than one that shows it a moment late. The
     * playlist's own page is the exception — see [addOne].
     *
     * YouTube itself has no objection to a duplicate row, so whether the track
     * is already there is checked here, against the playlist's open page or a
     * fresh fetch of it, and a real duplicate is never sent.
     *
     * One at a time rather than all at once: each check reads the playlist it
     * is about, and a burst of parallel edits is exactly what YouTube answers
     * with a rate limit. The duplicate check is per playlist, so a track
     * already in one of them is skipped there and still added to the rest.
     */
    fun addToPlaylists(
        playlists: List<UserPlaylist>,
        song: Song,
        onResult: (added: Int, alreadyThere: Int, failed: Int) -> Unit = { _, _, _ -> },
    ) {
        if (!requireSignIn() || playlists.isEmpty()) return
        viewModelScope.launch {
            val outcomes = playlists.map { addOne(it, song) }
            onResult(
                outcomes.count { it == AddOutcome.ADDED },
                outcomes.count { it == AddOutcome.ALREADY_THERE },
                outcomes.count { it == AddOutcome.FAILED },
            )
        }
    }

    private enum class AddOutcome { ADDED, ALREADY_THERE, FAILED }

    private suspend fun addOne(playlist: UserPlaylist, song: Song): AddOutcome {
        val openSongs = (_detailStack.value.firstOrNull { it.browseId == playlist.browseId }
            ?.songs as? UiState.Success)?.data
        val known = openSongs
            ?: YtMusicRepository.allSongs(playlist.browseId).getOrNull()
        if (known?.any { it.videoId == song.videoId } == true) {
            membershipCache[playlist.playlistId to song.videoId] = true
            return AddOutcome.ALREADY_THERE
        }
        return YtMusicRepository.addToPlaylist(playlist.playlistId, listOf(song.videoId)).fold(
            onSuccess = { added ->
                libraryStale = true
                // The playlist's page may be open behind the picker — it is
                // reachable from a row's own menu on it — so the track goes
                // into it for the same reason [addSuggestedSong] does.
                appendToOpenPlaylist(playlist.browseId, song, added[song.videoId])
                membershipCache[playlist.playlistId to song.videoId] = true
                AddOutcome.ADDED
            },
            onFailure = { AddOutcome.FAILED },
        )
    }

    /**
     * Creates a playlist, seeded with [song] when the flow started from a
     * track's menu — one request, so it can't half-succeed into an empty
     * playlist the user has to add to again.
     */
    fun createPlaylist(title: String, privacy: PlaylistPrivacy, song: Song? = null) {
        if (!requireSignIn()) return
        val name = title.trim().ifBlank { text(R.string.new_playlist) }
        viewModelScope.launch {
            YtMusicRepository.createPlaylist(
                title = name,
                privacy = privacy,
                videoIds = listOfNotNull(song?.videoId),
            ).fold(
                onSuccess = { playlistId ->
                    // Nothing to look up for a playlist this account has just
                    // made: it is the owner by construction, so its card is
                    // editable the moment it appears rather than one request
                    // after someone holds it.
                    setPlaylistOwned("VL$playlistId", true)
                    libraryStale = true
                    val created = UserPlaylist(
                        playlistId = playlistId,
                        title = name,
                        // Only what this request itself establishes. Both
                        // surfaces that draw it leave a blank one out, so an
                        // unseeded playlist gets a card of just its name rather
                        // than a guess at what the feed will call it.
                        subtitle = if (song != null) "1 song" else "",
                        thumbnailUrl = song?.thumbnailUrl,
                    )
                    // Drawn from what was just sent rather than waited for: the
                    // library feed does not have this playlist yet, and the
                    // fetch that used to run here answered without it — see
                    // [editPlaylistShelf]. Leads the shelf because it is the
                    // newest, which is the order the feed itself comes in.
                    _playlists.value = listOf(created) +
                        _playlists.value.filterNot { it.playlistId == created.playlistId }
                    editPlaylistShelf { items ->
                        listOf(
                            ShelfItem(
                                title = created.title,
                                subtitle = created.subtitle,
                                thumbnailUrl = created.thumbnailUrl,
                                videoId = null,
                                browseId = created.browseId,
                            ),
                        ) + items.filterNot { it.browseId == created.browseId }
                    }
                },
                onFailure = {},
            )
        }
    }

    fun createPlaylistWithVideoIds(
        title: String,
        privacy: PlaylistPrivacy,
        videoIds: List<String>,
        songs: List<Song> = emptyList(),
        /** [savedLocally] is true when the playlist went to this device, not YouTube Music. */
        onResult: ((browseId: String?, title: String, savedLocally: Boolean) -> Unit)? = null,
    ) {
        val name = title.trim().ifBlank { text(R.string.new_playlist) }
        viewModelScope.launch {
            if (authStore.isSignedIn) {
                val initialBatch = videoIds.take(50)
                YtMusicRepository.createPlaylist(
                    title = name,
                    privacy = privacy,
                    videoIds = initialBatch,
                ).fold(
                    onSuccess = { playlistId ->
                        if (videoIds.size > 50) {
                            videoIds.drop(50).chunked(50).forEach { chunk ->
                                YtMusicRepository.addToPlaylist(playlistId, chunk)
                            }
                        }
                        setPlaylistOwned("VL$playlistId", true)
                        libraryStale = true
                        val created = UserPlaylist(
                            playlistId = playlistId,
                            title = name,
                            subtitle = "${videoIds.size} songs",
                            thumbnailUrl = null,
                        )
                        _playlists.value = listOf(created) +
                            _playlists.value.filterNot { it.playlistId == created.playlistId }
                        editPlaylistShelf { items ->
                            listOf(
                                ShelfItem(
                                    title = created.title,
                                    subtitle = created.subtitle,
                                    thumbnailUrl = created.thumbnailUrl,
                                    videoId = null,
                                    browseId = created.browseId,
                                ),
                            ) + items.filterNot { it.browseId == created.browseId }
                        }
                        onResult?.invoke(created.browseId, created.title, false)
                    },
                    onFailure = {
                        val local = com.music.noevx.data.spotify.LocalPlaylistStore.savePlaylist(name, songs)
                        onResult?.invoke(local.browseId, local.title, true)
                    },
                )
            } else {
                val local = com.music.noevx.data.spotify.LocalPlaylistStore.savePlaylist(name, songs)
                onResult?.invoke(local.browseId, local.title, true)
            }
        }
    }

    /**
     * Drops [song] from the playlist page it is being read on, and takes the
     * row out from under the reader rather than waiting for a re-fetch.
     */
    fun removeFromPlaylist(browseId: String, song: Song) {
        val setVideoId = song.setVideoId ?: return
        if (!requireSignIn()) return
        val playlistId = browseId.removePrefix("VL")
        viewModelScope.launch {
            YtMusicRepository.removeFromPlaylist(
                playlistId,
                listOf(setVideoId to song.videoId),
            ).fold(
                onSuccess = {
                    libraryStale = true
                    _detailStack.value = _detailStack.value.map { page ->
                        val songs = (page.songs as? UiState.Success)?.data
                        if (page.browseId != browseId || songs == null) {
                            page
                        } else {
                            page.copy(
                                songs = UiState.Success(
                                    songs.filterNot { it.setVideoId == setVideoId },
                                ),
                            )
                        }
                    }
                },
                onFailure = {},
            )
        }
    }

    /**
     * Adds one of [DetailPage.suggestedSongs] to the playlist it was suggested
     * for: out of that section, and into the track list above it.
     *
     * Both halves, because either alone is a worse answer than doing nothing.
     * Only removing it — which is what this used to do — reads as the track
     * having been discarded rather than added: it leaves the Suggested list and
     * turns up nowhere, and the playlist it was added to looks unchanged until
     * the page is closed and reopened. Only adding it would leave YouTube still
     * suggesting a track that is now in the playlist.
     *
     * The row goes in complete, per-entry id included, because
     * [YtMusicRepository.addToPlaylist] reports the one it was just filed
     * under — so "Remove from this playlist" works on it immediately rather
     * than after a re-fetch. A response that named no id still adds the row;
     * it just can't offer to take it back out yet.
     */
    fun addSuggestedSong(browseId: String, song: Song) {
        if (!requireSignIn()) return
        val playlistId = browseId.removePrefix("VL")
        viewModelScope.launch {
            YtMusicRepository.addToPlaylist(playlistId, listOf(song.videoId)).fold(
                onSuccess = { added ->
                    libraryStale = true
                    _detailStack.value = _detailStack.value.map { page ->
                        if (page.browseId != browseId) {
                            page
                        } else {
                            page.copy(
                                suggestedSongs = page.suggestedSongs
                                    .filterNot { it.videoId == song.videoId },
                            )
                        }
                    }
                    appendToOpenPlaylist(browseId, song, added[song.videoId])
                },
                onFailure = {},
            )
        }
    }

    /**
     * Puts [song] at the end of the playlist page at [browseId], if that page
     * is open — where YouTube itself puts it, so the order survives the next
     * fetch.
     *
     * An empty playlist counts as open: it renders as an empty-state message, and the
     * first track added to one has to replace that message rather than be
     * dropped for want of a list to join. Only that message, though — any other
     * error is a page that failed to load, whose real contents are unknown, and
     * answering it with a one-track listing would be a playlist invented out of
     * a network failure. A page still loading is left alone too: the fetch in
     * flight is newer than this and will land with the addition already in it.
     */
    private fun appendToOpenPlaylist(browseId: String, song: Song, setVideoId: String?) {
        val added = song.copy(setVideoId = setVideoId)
        _detailStack.value = _detailStack.value.map { page ->
            if (page.browseId != browseId) return@map page
            val songs = when (val state = page.songs) {
                is UiState.Success -> state.data
                is UiState.Error -> if (state.message == text(R.string.no_tracks_here)) emptyList() else return@map page
                UiState.Loading -> return@map page
            }
            // Already there — a track added twice is two real entries on
            // YouTube's side, but a duplicate row from a double tap is not
            // something the user asked for.
            if (songs.any { it.videoId == song.videoId }) return@map page
            page.copy(
                songs = UiState.Success(
                    songs + added.copy(
                        thumbnailUrl = added.thumbnailUrl ?: page.thumbnailUrl,
                    ),
                ),
            )
        }
    }

    /**
     * Renames a playlist, and says so everywhere it is named — see
     * [setPlaylistTitle]. Renaming is nearly always done from the playlist's
     * own page or its card, so there is always something on screen still
     * showing the old name.
     */
    fun renamePlaylist(playlist: UserPlaylist, title: String) {
        if (!requireSignIn()) return
        val name = title.trim()
        if (name.isBlank() || name == playlist.title) return
        viewModelScope.launch {
            YtMusicRepository.renamePlaylist(playlist.playlistId, name).fold(
                onSuccess = {
                    setPlaylistTitle(playlist, name)
                    libraryStale = true
                },
                onFailure = {},
            )
        }
    }

    /**
     * The playlist's entries as they stand on YouTube, for the reorder sheet —
     * see [YtMusicRepository.playlistEntries] for why not the open page's list.
     */
    fun loadPlaylistEntries(playlist: UserPlaylist, onResult: (Result<List<Song>>) -> Unit) {
        if (!requireSignIn()) return onResult(Result.failure(IllegalStateException("signed out")))
        viewModelScope.launch {
            onResult(YtMusicRepository.playlistEntries(playlist.browseId))
        }
    }

    /**
     * Saves a new running order for [playlist], sent as the fewest moves that
     * get from [original] to [reordered], and puts the open page — if this
     * playlist's is — into that order straight away rather than after a
     * re-fetch the feed may answer with the old order.
     */
    fun reorderPlaylist(
        playlist: UserPlaylist,
        original: List<Song>,
        reordered: List<Song>,
        onResult: (Boolean) -> Unit = {},
    ) {
        if (!requireSignIn()) return onResult(false)
        viewModelScope.launch {
            YtMusicRepository.reorderPlaylist(
                playlist.playlistId,
                current = original.mapNotNull { it.setVideoId },
                target = reordered.mapNotNull { it.setVideoId },
            ).fold(
                onSuccess = {
                    libraryStale = true
                    _detailStack.value = _detailStack.value.map { page ->
                        if (page.browseId != playlist.browseId || page.songs !is UiState.Success) {
                            page
                        } else {
                            page.copy(songs = UiState.Success(reordered.withArtwork(page.thumbnailUrl)))
                        }
                    }
                    onResult(true)
                },
                onFailure = { onResult(false) },
            )
        }
    }

    fun deletePlaylist(playlist: UserPlaylist) {
        if (!requireSignIn()) return
        viewModelScope.launch {
            YtMusicRepository.deletePlaylist(playlist.playlistId).fold(
                onSuccess = {
                    _playlists.value = _playlists.value
                        .filterNot { it.playlistId == playlist.playlistId }
                    // The card in the library tab, which is the surface the
                    // deletion was almost certainly ordered from — and which the
                    // re-fetch that used to stand in for this left in place; see
                    // [editPlaylistShelf].
                    editPlaylistShelf { items ->
                        items.filterNot { it.browseId == playlist.browseId }
                    }
                    // Its page may be the one open; a deleted playlist has
                    // nothing left to show.
                    _detailStack.value = _detailStack.value
                        .filterNot { it.browseId == playlist.browseId }
                    libraryStale = true
                },
                onFailure = {},
            )
        }
    }

    /**
     * Whether [browseId] is a playlist this account can be asked to edit.
     *
     * Only ever yes for a playlist [playlistOwned] has confirmed the account
     * made. "In this account's library" is not the same thing and cannot stand
     * in for it: `FEmusic_liked_playlists` lists a playlist saved from someone
     * else in exactly the shape it lists one this account created, so a lookup
     * in [playlists] alone called a stranger's playlist editable and the menus
     * offered Rename and Delete on it — neither of which YouTube would have
     * honoured.
     *
     * Strict rather than permissive-until-proven, so that every surface gives
     * the same answer for the same playlist. The permissive version was right on
     * a playlist's own page — where the page load supplies the answer — and
     * wrong on a card until that page had been opened once, which is a menu that
     * changes its mind about what a playlist is depending on where it is held.
     */
    fun editablePlaylist(browseId: String?): UserPlaylist? {
        if (browseId == null || _playlistOwned.value[browseId] != true) return null
        return _playlists.value.firstOrNull { it.browseId == browseId }
    }

    /**
     * Which playlists in this account's library the account actually made, by
     * browse id — see
     * [com.music.noevx.data.innertube.InnertubeParser.parsePlaylistOwned].
     * An id absent from the map is one nothing has asked about yet, which is not
     * the same as a no.
     *
     * Observable, because the answer routinely arrives after whatever wanted it
     * is already on screen: a card's menu opens with nothing fetched, and the
     * rows that depend on this appear as [resolvePlaylistOwnership] answers.
     */
    private val _playlistOwned = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val playlistOwned: StateFlow<Map<String, Boolean>> = _playlistOwned.asStateFlow()

    /**
     * Finds out who made the playlist at [browseId], if it isn't already known.
     *
     * Only the playlist's own page states this, so a surface that has no page —
     * a card in the library, a search result — has to ask for one. Which is why
     * this is on demand rather than swept up front: the alternative is a request
     * per playlist every time the library loads, for a question most of them
     * will never be asked.
     *
     * Silent about anything that isn't a playlist in this account's library.
     * Nothing else can be renamed or deleted whatever the answer, so asking
     * would be a request spent to rule out what was never on offer.
     */
    fun resolvePlaylistOwnership(browseId: String?) {
        if (!_signedIn.value || browseId == null) return
        if (browseId in _playlistOwned.value || browseId in ownershipInFlight) return
        if (_playlists.value.none { it.browseId == browseId }) return
        ownershipInFlight += browseId
        viewModelScope.launch {
            YtMusicRepository.playlistOwned(browseId).onSuccess { owned ->
                if (owned != null) setPlaylistOwned(browseId, owned)
            }
            // Released either way. A failed lookup that stayed marked would
            // never be retried, leaving Rename off the user's own playlist for
            // the rest of the session over one dropped request.
            ownershipInFlight -= browseId
        }
    }

    /** Guards against a second lookup while the first is still out. */
    private val ownershipInFlight = mutableSetOf<String>()

    private fun setPlaylistOwned(browseId: String, owned: Boolean) {
        _playlistOwned.value = _playlistOwned.value + (browseId to owned)
    }


    /**
     * Guards every account write. All of them are signed-in-only, and the UI
     * hides them for guests — this is the backstop for a session that expired
     * between the menu opening and the tap.
     */
    private fun requireSignIn(): Boolean = _signedIn.value

    /**
     * Whether the library needs re-fetching. Set by every write above and
     * acted on when the tab is next opened, for the same reason [homeStale]
     * exists: rearranging a page under whoever is reading it is worse than
     * showing it a moment out of date.
     */
    private var libraryStale = false

    /** Call when the library tab becomes visible. */
    fun onLibraryShown() {
        loadPlaylists()
        if (!libraryStale) return
        libraryStale = false
        if (_library.value is UiState.Success) refresh(Feed.LIBRARY)
    }

    init {
        startSearchPipeline()
        startSuggestPipeline()
        startTypeaheadMediaPipeline()
        loadHome()
        loadExplore()
        if (_signedIn.value) {
            loadLibrary()
            loadAccount()
            loadPlaylists()
            // Riwayat juga dimuat di awal, bukan saat halamannya dibuka:
            // beranda tahap 6 menaruhnya sebagai seksi dan gacha memakai
            // pool-nya, jadi menunggu halaman Riwayat dibuka sudah telat.
            loadHistory()
        }
        // The mixes are local, so a first version can be built before the
        // feed or the library land; it is rebuilt when they do.
        refreshHomeMixes()
        // The remaining sections start on the same beat — their own job,
        // so a slow artist page never holds the mixes up.
        refreshHomeSections()
        // Most-played / forgotten favourites are local too; rebuilt when
        // the library lands because that is when the liked songs arrive.
        viewModelScope.launch { refreshMostPlayedAndDontForget() }
        viewModelScope.launch {
            _library.collect { library ->
                if (library is UiState.Success) refreshMostPlayedAndDontForget()
            }
        }
        // The account playlists are the two playlist sources merged:
        // the account's own (needs sign-in) plus the local ones made on
        // this device. Either side landing rebuilds the merged list.
        viewModelScope.launch {
            combine(
                _playlists,
                com.music.noevx.data.spotify.LocalPlaylistStore.playlists,
                _library,
            ) { account, local, library ->
                val accountItems = account.map { playlist ->
                    ShelfItem(
                        playlist.title, playlist.subtitle, playlist.thumbnailUrl,
                        videoId = null, browseId = playlist.browseId,
                    )
                }
                val localItems = local.map { playlist ->
                    ShelfItem(
                        playlist.title,
                        getApplication<Application>().getString(
                            R.string.local_playlist_subtitle, playlist.songs.size,
                        ),
                        playlist.songs.firstOrNull()?.thumbnailUrl,
                        videoId = null, browseId = playlist.browseId,
                    )
                }
                // Kartu "Musik yang Disukai" di depan: playlist otomatis dari
                // lagu yang disukai, ala Mochy — biar barisnya tidak cuma
                // satu kartu. browseId "liked" ditangani MainActivity.
                val likedSongs = (library as? UiState.Success)?.data?.likedSongs.orEmpty()
                val likedItem = if (likedSongs.isEmpty()) null else ShelfItem(
                    getApplication<Application>().getString(R.string.liked_music_title),
                    getApplication<Application>().getString(
                        R.string.liked_music_subtitle, likedSongs.size,
                    ),
                    likedSongs.firstOrNull()?.thumbnailUrl,
                    videoId = null, browseId = "liked",
                )
                listOfNotNull(likedItem) + accountItems + localItems
            }.collect { _homeAccountPlaylists.value = it }
        }
        viewModelScope.launch {
            // The artist list is seeded from the taste profile and filled
            // from the recommendation rows plus the fill pools, so it is
            // rebuilt whenever the rows land — which is after the profile
            // above is ready, or before it, in which case the rebuild in
            // refreshHomeSections catches it.
            _homeRecommended.collect { rebuildArtistList() }
        }
        viewModelScope.launch {
            // The fill pools land on their own beat: most-played is built
            // after refreshHomeSections runs, history is still loading,
            // and the feed shelves arrive whenever the network does.
            // Without this, the list is built from whatever pools happen
            // to exist at that early moment — a card with one song and
            // the rest empty, like The 1975's "About You" alone — and
            // never refilled. Rebuilding whenever a pool lands fills the
            // cards as the data arrives; the rebuild only publishes when
            // it has groups, so a thin early run never blanks the row.
            combine(_homeMostPlayed, _history, _home) { _, _, _ -> }
                .collect { rebuildArtistList() }
        }
        viewModelScope.launch {
            // drop(1): the current value is just the count so far, not a play.
            PlaybackTracker.registeredPlays.drop(1).collect { homeStale = true }
        }
        viewModelScope.launch {
            // Listening behaviour, Mochy-style: a couple of skips or a few
            // finished tracks mean the feed's "because you listened" rows
            // are out of date. This only marks Home stale — the refresh
            // itself waits for the tab to reopen (onHomeShown), so nothing
            // rearranges underneath whoever is reading.
            combine(ListeningSignals.skips, ListeningSignals.finished) { skips, finished ->
                skips to finished
            }.collect { (skips, finished) ->
                if (skips >= LISTENING_REFRESH_SKIPS || finished >= LISTENING_REFRESH_FINISHED) {
                    homeStale = true
                    ListeningSignals.reset()
                }
            }
        }
        viewModelScope.launch {
            BoundedContextRequests.snapshot.collect { snapshot ->
                snapshot?.let(::applyBoundedContextSnapshot)
            }
        }
        viewModelScope.launch {
            AppSettings.filterNonMusicAudio.drop(1).collect {
                if (_detailStack.value.any { page -> page.browseId == "local:all" }) {
                    reloadLocalDetail("local:all")
                }
            }
        }
        viewModelScope.launch {
            // Content filters, Mochy-style: flipping a switch in Settings
            // re-derives the visible home page from the raw shelves kept
            // in memory — no network re-fetch, and switching back off
            // brings the hidden items back. drop(1): the initial values
            // are just the stored settings, not a change.
            combine(
                AppSettings.filterExplicit,
                AppSettings.hideVideo,
                AppSettings.hideShorts,
                AppSettings.filterAiContent,
            ) { _, _, _, _ -> Unit }
                .drop(1)
                .collect { republishHomeFiltered() }
        }
        viewModelScope.launch {
            // Emptied from Settings while the folder sits open underneath.
            AudioCache.contentsChanged.drop(1).collect {
                if (_detailStack.value.any { page -> page.browseId == CACHE_FOLDER_BROWSE_ID }) {
                    reloadLocalDetail(CACHE_FOLDER_BROWSE_ID)
                }
            }
        }
        viewModelScope.launch {
            AppSettings.webdavUrl.drop(1).collect {
                reloadRemoteDetail(com.music.noevx.data.webdav.WebDavConfig.BROWSE_ID)
            }
        }
        viewModelScope.launch {
            combine(
                AppSettings.smbHost,
                AppSettings.smbShare,
                AppSettings.smbBasePath,
                AppSettings.smbUsername,
                AppSettings.smbPassword,
            ) { fields -> fields.toList() }
                .drop(1)
                .debounce(300)
                .collect { reloadRemoteDetail(com.music.noevx.data.smb.SmbConfig.BROWSE_ID) }
        }
        viewModelScope.launch {
            // A leftover APK only means "Install Now" for the session that
            // downloaded it — see AppUpdateChecker.clearCache.
            AppUpdateChecker.clearCache(getApplication())
            AppUpdateChecker.check()
        }
    }

    /**
     * Whether a play has been registered since the home feed was last fetched.
     *
     * The feed leads with listening history, so it's out of date the moment a
     * track starts — but re-fetching there would rearrange the page under
     * whoever is reading it, and the tab is usually in the background anyway.
     * It's re-fetched when the tab is next opened instead.
     */
    private var homeStale = false

    /** Call when the home tab becomes visible. */
    fun onHomeShown() {
        if (!homeStale) return
        // At most one listening-driven refresh a minute — a burst of skips
        // must not re-fetch the feed on every tab open.
        val now = System.currentTimeMillis()
        if (now - lastHomeRefreshAtMs < LISTENING_REFRESH_MIN_INTERVAL_MS) return
        homeStale = false
        lastHomeRefreshAtMs = now
        // A first load already in flight will pick the new play up by itself.
        if (_home.value is UiState.Success) {
            // Over thirty minutes since the last full load: start over from
            // the cache + network (a full reload, which paints the cache
            // first). Anything sooner is the ordinary in-place refresh,
            // which keeps the page on screen.
            if (now - lastHomeLoadAtMs > LISTENING_FULL_RELOAD_AFTER_MS) {
                loadHome()
            } else {
                refresh(Feed.HOME)
            }
        }
    }

    private fun loadAccount() {
        val identity = listenerKey()
        viewModelScope.launch {
            val account = YtMusicRepository.account().getOrNull()
            if (identity != listenerKey()) return@launch
            _account.value = account
            // A channel picked in the in-app browser arrives as ids and nothing
            // else — the page's `ytcfg` never says what the channel is called.
            // The account menu, asked *as* that channel, answers with its name,
            // which is what the settings row needs to show.
            if (account != null && _selectedChannelKey.value != null) {
                _selectedChannelName.value = account.name
                val accountId = _activeAccountId.value
                val profileId = _activeProfileId.value
                val session = accountId?.let { id -> authStore.sessions.firstOrNull { it.accountId == id } }
                val updated = session?.let { saved -> saved.copy(
                    name = account.name, email = account.email,
                    profiles = saved.profiles.map { profile ->
                        if (profile.profileId == profileId) profile.copy(
                            name = account.name, handle = account.email, avatar = account.thumbnailUrl,
                        ) else profile
                    },
                ) }
                if (updated != null) {
                    authStore.upsertSession(updated, activate = false)
                    _googleAccounts.value = authStore.sessions
                }
            }
        }
    }

    /**
     * A feed that can be pulled down to refresh. Tracked per feed rather than
     * as one flag: a pull on Library while Home is still refreshing in the
     * background shouldn't leave the wrong tab showing a loader.
     */
    enum class Feed { HOME, EXPLORE, LIBRARY }

    private val _refreshing = MutableStateFlow(emptySet<Feed>())
    val refreshing: StateFlow<Set<Feed>> = _refreshing.asStateFlow()

    /**
     * Re-fetches [feed] in place. Unlike the `load*` entry points this leaves
     * the current content on screen rather than dropping back to the loading
     * state — a refresh that swapped the page for a spinner would be a worse
     * experience than the stale content it replaces.
     */
    fun refresh(feed: Feed) {
        if (feed in _refreshing.value) return
        if (feed == Feed.LIBRARY && !_signedIn.value) return
        val identity = listenerKey()
        _refreshing.value = _refreshing.value + feed
        viewModelScope.launch {
            when (feed) {
                Feed.HOME -> refreshHome(identity)
                Feed.EXPLORE -> fetchExplore()
                Feed.LIBRARY -> fetchLibrary(identity)
            }
            _refreshing.value = _refreshing.value - feed
        }
    }


    fun loadExplore() {
        _explore.value = UiState.Loading
        viewModelScope.launch { fetchExplore() }
    }

    private suspend fun fetchExplore() {
        val state = YtMusicRepository.moodAndGenres().fold(
            onSuccess = { sections ->
                if (sections.isEmpty()) {
                    UiState.Error(text(R.string.nothing_to_explore))
                } else {
                    UiState.Success(sections)
                }
            },
            onFailure = { UiState.Error(it.friendly()) },
        )
        _explore.value = state
        (state as? UiState.Success)?.data?.let(::loadMoodGenreArtwork)
    }

    /**
     * Category buttons do not carry thumbnails themselves. Resolve a small
     * number at a time from the shelves they open, so the grid gains real art
     * without saturating the browse client or delaying the category list.
     */
    private fun loadMoodGenreArtwork(sections: List<MoodGenreSection>) {
        viewModelScope.launch {
            val limiter = Semaphore(4)
            coroutineScope {
                sections.flatMap(MoodGenreSection::items).forEach { item ->
                    launch {
                        val artwork = limiter.withPermit {
                            YtMusicRepository.moodGenreArtwork(item.browseId, item.params).getOrNull()
                        } ?: return@launch
                        val current = (_explore.value as? UiState.Success)?.data ?: return@launch
                        _explore.value = UiState.Success(current.map { section ->
                            section.copy(items = section.items.map { currentItem ->
                                if (currentItem.browseId == item.browseId && currentItem.params == item.params) {
                                    currentItem.copy(thumbnailUrl = artwork)
                                } else {
                                    currentItem
                                }
                            })
                        })
                    }
                }
            }
        }
    }

    fun openMoodGenre(item: MoodGenre) {
        _selectedMoodGenre.value = item
        _moodGenreShelves.value = UiState.Loading
        _genreCommunity.value = null
        viewModelScope.launch {
            _moodGenreShelves.value = YtMusicRepository.moodGenreShelves(item.browseId, item.params).fold(
                onSuccess = { shelves ->
                    if (shelves.isEmpty()) {
                        UiState.Error(text(R.string.nothing_to_explore))
                    } else {
                        loadGenreCommunity(shelves)
                        UiState.Success(shelves)
                    }
                },
                onFailure = { UiState.Error(it.friendly()) },
            )
        }
    }

    /**
     * "From the community" for the genre page: at most three playlists
     * taken from the genre's own shelves, each resolved to its first five
     * track covers for the card collage. A playlist whose tracks never
     * arrive drops out silently — the section shows the ones that did.
     */
    private fun loadGenreCommunity(shelves: List<HomeShelf>) {
        _genreCommunity.value = null
        viewModelScope.launch {
            val candidates = shelves.asSequence()
                .flatMap { it.items.asSequence() }
                .filter { it.isPlaylistItem() }
                .distinctBy { it.browseId }
                .take(3)
                .toList()
            if (candidates.isEmpty()) {
                _genreCommunity.value = emptyList()
                return@launch
            }
            val cards = coroutineScope {
                candidates.map { item ->
                    async {
                        val covers = item.browseId?.let { id ->
                            YtMusicRepository.browseSongs(id).getOrNull()
                                ?.songs?.take(5)?.mapNotNull { it.thumbnailUrl }
                        }.orEmpty()
                        if (covers.isEmpty()) null
                        else CommunityPlaylist(playlist = item, coverUrls = covers)
                    }
                }.awaitAll().filterNotNull()
            }
            _genreCommunity.value = cards
        }
    }

    fun closeMoodGenre(): Boolean {
        if (_selectedMoodGenre.value == null) return false
        _selectedMoodGenre.value = null
        _genreCommunity.value = null
        return true
    }

    /** Pull-to-refresh on the Search tab: the mood and genre grid. */
    fun refreshDiscovery() {
        refresh(Feed.EXPLORE)
    }

    /** Tapping a tab should leave any pushed page behind. */
    fun clearDetail() {
        if (_detailStack.value.isNotEmpty()) _detailStack.value = emptyList()
    }

    fun loadHome() {
        val identity = listenerKey()
        val generation = homeLoadGeneration.incrementAndGet()
        val now = System.currentTimeMillis()
        lastHomeLoadAtMs = now
        lastHomeRefreshAtMs = now
        homeColdStart.reset()
        homeContinuation = null
        homeSeenTitles.clear()
        _homeLoadingMore.value = false
        _homeRecentlyPlayedLoading.value = _signedIn.value
        // The core feed plus one browse per supplement. Recently played is left
        // out: it has its own skeleton at the head of the page rather than the
        // one at the tail.
        _homePendingShelves.value = 1 + YtMusicRepository.HOME_SUPPLEMENT_BROWSE_IDS.size
        // Local phase (cache-first): publish the last good page immediately
        // so Home paints from disk while the network catches up. Only when
        // there is no cache does the page start from Loading. The cache is
        // never overwritten with an empty result — see HomeFeedCache.
        HomeFeedCache.init(getApplication())
        val cached = HomeFeedCache.loadFeed()
        if (cached != null) {
            homeContinuation = cached.continuation
            publishHomeShelves(cached.shelves)
            HomeFeedCache.loadRecentlyPlayed()?.let { publishHomeShelves(listOf(it), prepend = true) }
            YtMusicRepository.HOME_SUPPLEMENT_BROWSE_IDS.forEach { browseId ->
                HomeFeedCache.loadSupplement(browseId)?.let { publishHomeShelves(it) }
            }
        } else {
            _home.value = UiState.Loading
        }
        // The remaining sections paint from their own cache on the same
        // beat, so a returning visit shows them before the network does.
        HomeFeedCache.loadLiveShows()?.let { _homeLiveShows.value = it }
        HomeFeedCache.loadMusicVideos()?.let { _homeMusicVideos.value = it }
        HomeFeedCache.loadAllTimeHits()?.let { _homeAllTimeHits.value = it }
        // Network phase, in a supervisorScope so one request's uncaught
        // failure cannot cancel its siblings.
        viewModelScope.launch {
            supervisorScope {
                launch {
                    try {
                        YtMusicRepository.home()
                            .onSuccess { feed ->
                                if (!isCurrentHomeLoad(identity, generation)) return@onSuccess
                                homeContinuation = feed.continuation
                                HomeFeedCache.saveFeed(feed)
                                publishHomeShelves(feed.shelves)
                            }
                            .onFailure { failure ->
                                if (isCurrentHomeLoad(identity, generation) && _home.value !is UiState.Success) {
                                    _home.value = UiState.Error(failure.friendly())
                                }
                            }
                    } finally {
                        homeShelfRequestSettled(identity, generation)
                    }
                }
                if (_signedIn.value) {
                    launch {
                        YtMusicRepository.homeRecentlyPlayed()
                            .onSuccess { shelf ->
                                if (isCurrentHomeLoad(identity, generation)) {
                                    _homeRecentlyPlayedLoading.value = false
                                    shelf?.let {
                                        HomeFeedCache.saveRecentlyPlayed(it)
                                        publishHomeShelves(listOf(it), prepend = true)
                                    }
                                }
                            }
                            .onFailure {
                                if (isCurrentHomeLoad(identity, generation)) _homeRecentlyPlayedLoading.value = false
                            }
                    }
                }
                YtMusicRepository.HOME_SUPPLEMENT_BROWSE_IDS.forEach { browseId ->
                    launch {
                        try {
                            YtMusicRepository.homeSupplement(browseId).onSuccess { shelves ->
                                if (isCurrentHomeLoad(identity, generation)) {
                                    HomeFeedCache.saveSupplement(browseId, shelves)
                                    publishHomeShelves(shelves)
                                }
                            }
                        } finally {
                            homeShelfRequestSettled(identity, generation)
                        }
                    }
                }
            }
        }
    }

    /**
     * One of the parallel first-page requests has finished. Ignored once a newer
     * load has taken over, which has already reset the count for its own fan-out.
     */
    private fun homeShelfRequestSettled(identity: String?, generation: Long) {
        if (!isCurrentHomeLoad(identity, generation)) return
        _homePendingShelves.value = (_homePendingShelves.value - 1).coerceAtLeast(0)
        // The whole first page is in, feed songs included — the mixes can be
        // built against the fullest pool this load is going to offer.
        if (_homePendingShelves.value == 0) {
            settleHomeFirstPage(identity, generation)
            refreshHomeMixes()
            refreshHomeSections()
            viewModelScope.launch { publishLocalRecentsIfMissing(identity, generation) }
        }
    }

    /**
     * The first page has fully settled. If nothing in it classified into a
     * Home slot, [_home] is still [UiState.Loading] — the state a fresh
     * install used to keep forever, skeleton and all. Settle it here: a
     * listener with no history on this device gets the load's unslotted
     * shelves on Home in feed order (the cold-start fallback), and anyone
     * else gets an empty-but-settled page the mixes and the week card can
     * still sit on. A failed load has already settled to [UiState.Error]
     * and is left alone.
     */
    private fun settleHomeFirstPage(identity: String?, generation: Long) {
        if (_home.value !is UiState.Loading) return
        viewModelScope.launch {
            // Listening history is the other half of the cold-start test: a
            // returning listener whose feed is generic today is not a fresh
            // install, and gets the settled-empty page rather than a
            // borrowed feed. A stats read that fails proves nothing, so it
            // does not count as empty.
            val statsEmpty = runCatching { ListeningStats.songEngagement() }
                .getOrNull()?.isEmpty() ?: false
            if (!isCurrentHomeLoad(identity, generation)) return@launch
            when (homeColdStart.decision(_home.value is UiState.Loading, statsEmpty)) {
                HomeColdStartTracker.Decision.NONE -> Unit
                HomeColdStartTracker.Decision.SETTLE_EMPTY -> {
                    homeRawShelves = emptyList()
                    _home.value = UiState.Success(emptyList())
                }
                // Unreachable now that the split is gone: the decision
                // only returns this when the tracker's buffer is non-empty,
                // and nothing buffers into it any more. Kept so the `when`
                // stays exhaustive.
                HomeColdStartTracker.Decision.PUBLISH_FALLBACK -> Unit
            }
        }
    }

    /**
     * Ends cold-start fallback, if it is running. There is nothing to
     * move any more: every shelf publishes to Home now, so the fallback
     * shelves already live there and simply stay. Called when a shelf
     * lands after a fallback refresh.
     */
    private fun leaveHomeColdStart() {
        if (!homeColdStart.active) return
        homeColdStart.deactivate()
    }

    private fun isCurrentHomeLoad(identity: String?, generation: Long) =
        identity == listenerKey() && generation == homeLoadGeneration.get()

    private fun publishHomeShelves(
        shelves: List<HomeShelf>,
        prepend: Boolean = false,
    ) {
        // Home takes the whole feed now: every shelf publishes here, and
        // the kinds without a slot render in the tail, in feed order.
        // Nothing is dropped — a shelf whose kind isn't recognised lands
        // in the tail with the rest. The cold-start fallback this used to
        // feed is gone with the split: a fresh install's generic feed is
        // Home's page now, so there is nothing left to borrow back.
        //
        // Merging and dedup run on the RAW shelves ([homeRawShelves]) and
        // only the filtered view reaches [_home]: a shelf a filter hides
        // still counts as seen and still refreshes in place, so toggling
        // the filter back off restores it instead of losing it.
        if (shelves.isEmpty()) return
        leaveHomeColdStart()
        val existing = homeRawShelves
        if (prepend) {
            // YouTube's core home can also contain a stale "Recently played"
            // shelf. The dedicated history endpoint wins and replaces it.
            val replacing = shelves.map { it.title.lowercase(Locale.ROOT) }.toSet()
            homeSeenTitles.addAll(replacing)
            homeRawShelves = shelves + existing.filterNot {
                it.title.lowercase(Locale.ROOT) in replacing
            }
            _home.value = UiState.Success(applyHomeFilters(homeRawShelves))
            return
        }
        // A shelf whose title is already on screen is refreshed in place —
        // the network's fresh version of a cached shelf — and anything else
        // is appended, subject to the repeat guard. Without the in-place
        // refresh, a cached page would never update its items.
        val existingTitles = existing.map { it.title.lowercase(Locale.ROOT) }.toSet()
        val byTitle = shelves.associateBy { it.title.lowercase(Locale.ROOT) }
        var refreshedAny = false
        val refreshed = existing.map { old ->
            val fresh = byTitle[old.title.lowercase(Locale.ROOT)]
            if (fresh != null && fresh != old) { refreshedAny = true; fresh } else old
        }
        val added = shelves.filter { it.title.lowercase(Locale.ROOT) !in existingTitles }
            .withoutRepeatsOf(refreshed)
            .filter { homeSeenTitles.add(it.title.lowercase(Locale.ROOT)) }
        if (added.isNotEmpty() || refreshedAny) {
            homeRawShelves = refreshed + added
            _home.value = UiState.Success(applyHomeFilters(homeRawShelves))
        }
    }

    /**
     * Recently Played from the device's own listening record, Mochy's
     * way: the local database, not the feed. Only when signed out —
     * signed in, the account history endpoint owns the slot — and only
     * when no shelf on the page already classifies as RECENTS, so the
     * local row never duplicates the feed's "Baru saja diputar" or the
     * account shelf. A listener who played songs locally without
     * signing in gets the slot below the hero; a fresh install gets
     * nothing, because there is nothing played yet to list.
     */
    private suspend fun publishLocalRecentsIfMissing(
        identity: String? = null,
        generation: Long? = null,
    ) {
        if (_signedIn.value) return
        if (homeRawShelves.any { it.kind() == HomeShelfKind.RECENTS }) return
        val items = runCatching { ListeningStats.songEngagement() }.getOrNull()
            ?.sortedByDescending { it.lastPlayedMs }
            ?.take(15)
            ?.map { it.song.toShelfItem() }
            ?.filter { it.videoId != null }
            .orEmpty()
        if (items.isEmpty()) return
        if (generation != null && !isCurrentHomeLoad(identity, generation)) return
        if (homeRawShelves.any { it.kind() == HomeShelfKind.RECENTS }) return
        publishHomeShelves(
            listOf(HomeShelf(title = "Recents", items = items)),
            prepend = true,
        )
    }




    /**
     * Rebuilds the home mixes and the week card from [ListeningStats].
     *
     * The pool is everything playable this device already knows about: the
     * listening history itself, Liked Music (whose songs carry no local
     * engagement until they are played, but are favourites by definition),
     * and the songs on the loaded home feed. Rebuilt when
     * the first page settles, after a refresh, and when the library lands;
     * cheap enough at this size that no finer trigger is worth having. A
     * rebuild within the day republishes the day's saved roll rather than
     * re-dealing — see [resolveHomeMixes].
     */
    fun refreshHomeMixes() {
        mixesJob?.cancel()
        mixesJob = viewModelScope.launch {
            val engagement = runCatching { ListeningStats.songEngagement() }
                .getOrDefault(emptyList())
            val week = runCatching { ListeningStats.summary(ReplayPeriod.THIS_WEEK) }
                .getOrNull()
            _homeWeekStats.value = week?.takeIf { !it.isEmpty }?.let { summary ->
                HomeWeekStats(
                    totalMs = summary.totalMs,
                    totalPlays = summary.totalPlays,
                    topSong = summary.songs.firstOrNull()?.song,
                    topSongPlays = summary.songs.firstOrNull()?.plays ?: 0,
                )
            }
            val inputs = mixInputs(engagement)
            _homeMixes.value = resolveHomeMixes(inputs)
            _heroOnRepeat.value = engagement.sortedByDescending { it.plays }.take(4).map { it.song }
            _heroPool.value = inputs.pool.distinctBy { it.videoId }
            // The full recommender engine: network-bound, so it runs as a
            // child job and publishes when it lands — the local mixes and
            // hero above are not held up by it. A run that returns nothing
            // (offline, or no signal yet) keeps the previous rows rather
            // than blanking the tail. Cancelled with this job, so a refresh
            // never leaves two engines running.
            val likedSongs = (_library.value as? UiState.Success)?.data?.likedSongs.orEmpty()
            launch {
                val rows = runCatching {
                    HomeRecommender.recommend(
                        likedSongs = likedSongs,
                        filters = HomeRecommender.Filters(
                            explicit = AppSettings.filterExplicit.value,
                            video = AppSettings.hideVideo.value,
                            shorts = AppSettings.hideShorts.value,
                            ai = AppSettings.filterAiContent.value,
                        ),
                        // Row titles follow the app language; the kind
                        // travels on the shelf itself, never parsed back
                        // out of the title.
                        titles = HomeRecommender.Titles(
                            becauseLike = text(R.string.rec_because_like),
                            moreLikeLabel = text(R.string.rec_more_like),
                            tryNew = text(R.string.rec_try_new),
                            becauseListen = text(R.string.rec_because_listen),
                            newReleases = text(R.string.rec_new_releases),
                        ),
                    )
                }.getOrDefault(emptyList())
                if (rows.isNotEmpty()) _homeRecommended.value = rows
            }
        }
    }

    // ------------------------------------------------------------------
    // Home's remaining sections (stage 5 of the Mochy fork): community
    // playlists, the artist list, live shows, music videos and All Time
    // Hits. Each loads in its own launch inside one supervisorScope, so
    // one section failing never takes the others down, and each publishes
    // only when it has something — a run that returns nothing keeps the
    // previous rows (or the cache) rather than blanking the section.
    // ------------------------------------------------------------------

    /**
     * "Paling sering diputar" and "Favorit yang terlupakan", Mochy's
     * MostPlayed and DontForgetTheseSongs. Most-played is the last 30
     * days by plays, 20 songs — Mochy's window and cap — not the calendar
     * month capped at 15 it used to be; forgotten is the liked songs
     * whose last play is over 30 days ago — or never — least recently
     * played first, 15 songs. Both read only the local buckets and the
     * library, so no network fetch and no cache: an empty result
     * publishes empty, because "nothing forgotten" is a real answer here,
     * not a failed fetch.
     */
    private suspend fun refreshMostPlayedAndDontForget() {
        _homeMostPlayed.value = ListeningStats.mostPlayedLast30Days(20)
            .map { ranked ->
                ShelfItem(
                    ranked.song.title, ranked.song.artist, ranked.song.thumbnailUrl,
                    ranked.song.videoId, ranked.song.albumId,
                    durationText = ranked.song.durationText,
                )
            }
        val liked = (_library.value as? UiState.Success)?.data?.likedSongs.orEmpty()
        if (liked.isEmpty()) {
            _homeDontForget.value = emptyList()
            return
        }
        val cutoff = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
        val lastPlayed = ListeningStats.songEngagement().associate { engagement ->
            (engagement.song.videoId ?: engagement.song.title) to engagement.lastPlayedMs
        }
        _homeDontForget.value = liked
            .filter { song ->
                val last = lastPlayed[song.videoId ?: song.title]
                last == null || last < cutoff
            }
            .sortedBy { song -> lastPlayed[song.videoId ?: song.title] ?: Long.MIN_VALUE }
            .take(15)
            .map { song ->
                ShelfItem(
                    song.title, song.artist, song.thumbnailUrl, song.videoId, song.albumId,
                    durationText = song.durationText,
                )
            }
    }

    private fun refreshHomeSections() {
        sectionsJob?.cancel()
        sectionsJob = viewModelScope.launch {
            val likedSongs = (_library.value as? UiState.Success)?.data?.likedSongs.orEmpty()
            val profile = runCatching {
                HomeRecommender.profile(ListeningStats.exportAll(), likedSongs)
            }.getOrNull()
            homeTasteProfile = profile
            rebuildArtistList()
            supervisorScope {
                launch { runCatching { loadArtistVideos(profile) } }
                launch { runCatching { loadAllTimeHits() } }
            }
        }
    }

    /**
     * "From the community": playlists other listeners made, hunted on the
     * pages of the artists played most. Adapted from Mochy's
     * getCommunityPlaylists — same seeds (6 artists, shuffled), same
     * author/id exclusions, same "a failed fetch never wipes the section"
     * rule. Noevx has no related-page playlist endpoint, so song seeds
     * are not hunted; artist pages carry the playlists this needs.
     */
    private suspend fun loadCommunityPlaylists(profile: HomeRecommender.TasteProfile?) {
        val seeds = profile?.topArtists?.take(10)?.shuffled()?.take(6).orEmpty()
        if (seeds.isEmpty()) return
        val candidates = supervisorScope {
            seeds.map { seed ->
                async(Dispatchers.IO) {
                    val browseId = seed.browseId ?: return@async emptyList<ShelfItem>()
                    YtMusicRepository.artistPageSections(browseId).getOrNull().orEmpty()
                        .flatMap { it.items }
                        .filter { isCommunityPlaylistCandidate(it, seed.name) }
                }
            }.awaitAll().flatten()
        }
        val picked = candidates.distinctBy { it.browseId }.shuffled().take(5)
        if (picked.isEmpty()) return
        val playlists = supervisorScope {
            picked.map { item ->
                async(Dispatchers.IO) {
                    val browseId = item.browseId ?: return@async null
                    val covers = YtMusicRepository.playlistCoverUrls(browseId).getOrNull().orEmpty()
                        // A playlist whose page will not give up its covers
                        // still gets a card on its own thumbnail, instead of
                        // being dropped outright — the collage fetch failing
                        // used to thin the whole section down to one card.
                        .ifEmpty { listOfNotNull(item.thumbnailUrl) }
                    if (covers.isEmpty()) null else CommunityPlaylist(item, covers)
                }
            }.awaitAll().filterNotNull()
        }
        if (playlists.isEmpty()) return
        currentCoroutineContext().ensureActive()
        val fresh = playlists.shuffled()
        _homeCommunity.value = fresh
        HomeFeedCache.saveCommunityPlaylists(fresh)
    }

    /** Authors YouTube itself bills a playlist with, never a listener's. */
    private val communityExcludedAuthors = setOf("youtube music", "youtube", "playlist")

    private fun isCommunityPlaylistCandidate(item: ShelfItem, seedArtistName: String): Boolean {
        val browseId = item.browseId ?: return false
        val rawId = browseId.removePrefix("VL")
        if (rawId.startsWith("RD") || rawId.startsWith("OLAK")) return false
        val author = InnertubeParser.artistFromSubtitle(item.subtitle).lowercase()
        if (author in communityExcludedAuthors) return false
        if (author.equals(seedArtistName, ignoreCase = true)) return false
        return true
    }

    /**
     * "Live Shows" and "Music Videos": the Videos and Live performances
     * shelves off the pages of the artists played most, a few each, dealt
     * out one artist at a time. Adapted from Mochy's loadArtistVideos —
     * same seeds (6 artists), same shelf picking, same interleave. The
     * video sections stay hidden while the feed's hide-video switch is
     * on, the way Mochy hides them: the switch is the listener saying
     * they do not want videos at all.
     */
    private suspend fun loadArtistVideos(profile: HomeRecommender.TasteProfile?) {
        if (AppSettings.hideVideo.value) return
        val artists = profile?.topArtists
            ?.sortedByDescending { it.ms }
            ?.take(6)
            .orEmpty()
        if (artists.isEmpty()) return
        val hideExplicit = AppSettings.filterExplicit.value
        val perArtist = supervisorScope {
            artists.map { artist ->
                async(Dispatchers.IO) {
                    val browseId = artist.browseId ?: return@async null
                    val shelves = YtMusicRepository.artistVideoShelves(browseId).getOrNull().orEmpty()
                    val (live, videos) = pickVideoShelves(shelves)
                    fun pick(list: List<ShelfItem>): List<HomeVideo> = list
                        .filter { !hideExplicit || !it.isExplicit }
                        .take(6).shuffled().take(3)
                        .map { HomeVideo(it, cleanVideoTitle(it.title, artist.name), artist.name) }
                    pick(live) to pick(videos)
                }
            }.awaitAll().filterNotNull()
        }
        val live = interleave(perArtist.map { it.first }, limit = 12)
            .distinctBy { it.item.videoId }
        val liveIds = live.mapTo(HashSet()) { it.item.videoId }
        val official = interleave(
            perArtist.map { (_, videos) -> videos.filterNot { it.item.videoId in liveIds } },
            limit = 12,
        ).distinctBy { it.item.videoId }
        if (live.isEmpty() && official.isEmpty()) return
        currentCoroutineContext().ensureActive()
        if (live.isNotEmpty()) {
            _homeLiveShows.value = live
            HomeFeedCache.saveLiveShows(live)
        }
        if (official.isNotEmpty()) {
            _homeMusicVideos.value = official
            HomeFeedCache.saveMusicVideos(official)
        }
    }

    /**
     * The live and music-video shelves off one artist page, the way
     * Mochy's ArtistVideos.shelves picks them: a shelf counts as a video
     * shelf when at least three quarters of its cards are videos; the
     * live one is the shelf whose title reads "live", else the second
     * video shelf; the videos are the first video shelf that is not it.
     */
    private fun pickVideoShelves(sections: List<HomeShelf>): Pair<List<ShelfItem>, List<ShelfItem>> {
        val videoShelves = sections.filter { shelf ->
            val videos = shelf.items.count { it.isVideo && it.videoId != null }
            videos > 0 && videos * 4 >= shelf.items.size * 3
        }
        val live = videoShelves.firstOrNull { LIVE_SHELF_TITLE.containsMatchIn(it.title) }
            ?: videoShelves.getOrNull(1)
        val videos = videoShelves.firstOrNull { it !== live }
        val liveShows = live?.items.orEmpty()
            .filter { it.isVideo && it.videoId != null }
            .distinctBy { it.title.lowercase() }
        val liveIds = liveShows.mapTo(HashSet()) { it.videoId }
        val musicVideos = videos?.items.orEmpty()
            .filter {
                it.isVideo && it.videoId != null && it.videoId !in liveIds &&
                    !NOT_A_MUSIC_VIDEO.containsMatchIn(it.title)
            }
            .distinctBy { it.title.lowercase() }
        return liveShows to musicVideos
    }

    // The live shelf's title in the listener's language, and the "not a
    // music video" titles the Videos shelf mixes in — the same patterns
    // Mochy's ArtistVideos reads them with (GPL-3.0,
    // github.com/realidkroo/mochy-music).
    private val LIVE_SHELF_TITLE = Regex(
        "\\b(live|langsung|en vivo|ao vivo|en directo|en direct|dal vivo|konser|concerts?)\\b|라이브|ライブ|现场|現場",
        RegexOption.IGNORE_CASE,
    )
    private val NOT_A_MUSIC_VIDEO = Regex(
        "\\b(lyrics?|lirik|audio|visuali[sz]er|teaser|trailer|behind the scenes|making of|shorts|dance practice)\\b",
        RegexOption.IGNORE_CASE,
    )
    private val VIDEO_TAGS = Regex(
        "\\s*[(\\[][^)\\]]*\\b(official|mv|m/v|music video|video|4k|hd)\\b[^)\\]]*[)\\]]",
        RegexOption.IGNORE_CASE,
    )

    /** "NewJeans - Title" / "HINDIA | Title": the subtitle already names them. */
    private fun cleanVideoTitle(title: String, artist: String): String {
        val leadingArtist = Regex(
            "^\\s*${Regex.escape(artist)}(\\s*[(\\[][^)\\]]*[)\\]])?\\s*[-–—|:]\\s*",
            RegexOption.IGNORE_CASE,
        )
        val cleaned = title
            .replace(leadingArtist, "")
            .replace(VIDEO_TAGS, "")
            .replace(Regex("\\s{2,}"), " ")
            .trim(' ', '-', '–', '—', '|', ':')
        return cleaned.ifEmpty { title }
    }

    /** One from each artist in turn, so a single artist can't fill the row. */
    private fun <T> interleave(lists: List<List<T>>, limit: Int): List<T> = buildList {
        var round = 0
        while (size < limit && lists.any { round < it.size }) {
            lists.forEach { if (round < it.size && size < limit) add(it[round]) }
            round++
        }
    }

    /** "All Time Hits": the charts page's top songs, cached like the feed. */
    private suspend fun loadAllTimeHits() {
        val hits = YtMusicRepository.chartsTopSongs().getOrNull().orEmpty()
        if (hits.isEmpty()) return
        currentCoroutineContext().ensureActive()
        _homeAllTimeHits.value = hits
        HomeFeedCache.saveAllTimeHits(hits)
    }

    /**
     * The artist list, derived from the recommendation rows: every row's
     * songs grouped by their artist, up to 5 each, with the artist's own
     * picture and page off the taste profile where it has one. Rebuilt
     * whenever the rows land or the profile does — whichever is second —
     * so it never waits on a fetch of its own. Adapted from Mochy's
     * artist-list grouping (same 15-group cap, same shuffle).
     *
     * The group key is the artist's channel id wherever the row carries
     * one (Song.toShelfItem keeps it); the subtitle parse is only the
     * fallback for rows that never had one. A name is not an identity:
     * parsing "Album • 2024" as an artist filed albums as artists and
     * split one artist into several groups, and a name that missed the
     * profile left the card with no id to open — a dead tap. An id-keyed
     * group always carries its id, so its card always opens the page,
     * and its picture comes from the profile's artist object when it
     * has one rather than from a song cover.
     */
    /**
     * The lead artist of a byline: "Hindia, Baskara Putra" groups under
     * Hindia, the way Mochy groups by `artists.firstOrNull()`. A full
     * multi-artist byline as a group name never matches a single artist
     * anywhere else — not the top-artist table, not the top-up
     * candidates — so collaborations fragmented into one-song groups
     * that never filled, and the card stayed at two rows.
     */
    private fun leadArtistName(raw: String): String {
        val first = raw.split(",").firstOrNull()?.trim().orEmpty()
        return first.split(" feat. ", " ft. ", ignoreCase = true)
            .firstOrNull()?.trim().orEmpty()
            .ifBlank { raw.trim() }
    }

    private suspend fun rebuildArtistList() {
        val profile = homeTasteProfile ?: return
        // Seeded from the listener's own most-played artists (30 days,
        // by listening time) — the same source Mochy uses for its
        // artist list, and the same list the More-like-artist rows are
        // seeded from. The old version seeded from whatever songs the
        // home feed's recommendation rows happened to serve, so a
        // stranger like Elliot James Reay got a card while Samsons and
        // Hindia — the artists actually listened to most — could be
        // missing entirely. Order is the profile's own (most-played
        // first), not shuffled, so the row reads like the listener's
        // taste instead of a random draw.
        val topArtists = profile.topArtists.take(15)
        if (topArtists.isEmpty()) return
        // Fill pools, all already loaded, no new fetch: the
        // recommendation rows first, then the feed shelves, most-played
        // and history — a top artist's own songs, wherever they turn
        // up. Plus the whole 30-day play log (not just the top 15):
        // the log is the only pool that holds an artist's songs by
        // plays, so without it a group stalls at the 3 the feed
        // happened to serve and the card renders one short row.
        val pools: List<ShelfItem> =
            _homeRecommended.value.flatMap { it.items } +
                ((_home.value as? UiState.Success)?.data.orEmpty().flatMap { it.items }) +
                _homeMostPlayed.value +
                ListeningStats.mostPlayedLast30Days(200).map { ranked ->
                    ShelfItem(
                        ranked.song.title, ranked.song.artist, ranked.song.thumbnailUrl,
                        ranked.song.videoId, ranked.song.albumId,
                        durationText = ranked.song.durationText,
                    )
                } +
                ((_history.value as? UiState.Success)?.data.orEmpty().map { song ->
                    ShelfItem(song.title, song.artist, song.thumbnailUrl, song.videoId, song.albumId)
                })
        val groups = topArtists.mapNotNull { top ->
            val items = mutableListOf<ShelfItem>()
            for (candidate in pools) {
                if (items.size >= 5) break
                val candKey = candidate.videoId ?: candidate.browseId ?: candidate.title
                if (items.any { (it.videoId ?: it.browseId ?: it.title) == candKey }) continue
                val candName = leadArtistName(InnertubeParser.artistFromSubtitle(candidate.subtitle))
                val sameArtist = (candidate.artistId != null && candidate.artistId == top.browseId) ||
                    candName.equals(top.name, ignoreCase = true)
                if (sameArtist) items.add(candidate)
            }
            // Kartu butuh 3 lagu biar tidak kelihatan kosong (bentuk Mochy:
            // tiga cover di atas, dua lingkaran di bawah) — artis yang cuma
            // 1-2 lagu di pool tidak dapat kartu.
            if (items.size < 3) null else ArtistGroup(
                artistName = top.name,
                artistId = top.browseId,
                artistThumbnailUrl = top.art,
                items = items,
            )
        }
        if (groups.isNotEmpty()) _homeArtistList.value = groups
    }

    // -- "Similar to <artist>" page (Mochy-style) -------------------------
    //
    // The world around one artist, grouped by kind. Artists and playlists
    // come from the artist's own page shelves; songs and albums are
    // deep-loaded from the similar artists' pages and land a little later.

    private val _similarGroups = MutableStateFlow<SimilarGroups?>(null)
    val similarGroups: StateFlow<SimilarGroups?> = _similarGroups.asStateFlow()
    private val _similarDeepLoading = MutableStateFlow(false)
    val similarDeepLoading: StateFlow<Boolean> = _similarDeepLoading.asStateFlow()
    private val _similarBannerUrl = MutableStateFlow<String?>(null)
    val similarBannerUrl: StateFlow<String?> = _similarBannerUrl.asStateFlow()
    private var similarJob: Job? = null
    // Deep-load results, kept per artist for the session: reopening a
    // similar page serves the stored groups + banner at once instead of
    // fetching the artist page and the five similar pages again.
    // clearSimilar() clears only what is on screen, never this cache.
    private val similarCache = mutableMapOf<String, SimilarGroups>()
    private val similarBannerCache = mutableMapOf<String, String?>()

    /**
     * Loads the "similar to <artist>" page: the artist's own page for the
     * similar artists and the featured playlists, then the top songs and
     * the newest record of up to five of those artists — three songs
     * each, interleaved so no single artist fills the row. The tapped
     * card's own picks seed every group at once, so the page opens with
     * content instead of bones.
     */
    fun loadSimilar(artistId: String?, picks: ArtistGroup?) {
        similarJob?.cancel()
        similarJob = viewModelScope.launch {
            val pickedItems = picks?.items.orEmpty()
            val pickedArtists = pickedItems.filter { it.isArtistItem() }.distinctBy { it.browseId }
            val pickedPlaylists = pickedItems.filter { it.isPlaylistItem() }.distinctBy { it.browseId }
            val pickedSongs = pickedItems.mapNotNull { it.toSongOrNull() }.distinctBy { it.videoId }
            val pickedAlbums = pickedItems.filter { it.isAlbumItem() }.distinctBy { it.browseId }
            _similarGroups.value = SimilarGroups(
                artists = pickedArtists,
                playlists = pickedPlaylists,
                songs = pickedSongs,
                albums = pickedAlbums,
            )
            _similarBannerUrl.value = picks?.artistThumbnailUrl
            // Reopen: a deep load that already landed for this artist is
            // served from the cache at once — no id lookup, no page
            // fetch, no banner download. The picks above are already
            // on screen, so the page never waits on the network.
            val cacheKey = artistId ?: picks?.artistName
            val cachedGroups = cacheKey?.let { similarCache[it] }
            if (cachedGroups != null) {
                _similarGroups.value = cachedGroups
                _similarBannerUrl.value = similarBannerCache[cacheKey] ?: picks?.artistThumbnailUrl
                return@launch
            }
            _similarDeepLoading.value = true
            // A card without a channel id resolves it here, behind the
            // page the tap already opened — the picks seeded above are
            // on screen while the lookup runs, so the tap never waits.
            // A name that resolves to nothing keeps the picks on screen
            // instead of a dead tap: the page stays, the deep load stops.
            val id = artistId ?: picks?.artistName?.let {
                YtMusicRepository.findArtistPageId(it).getOrNull()
            }
            if (id == null) {
                _similarDeepLoading.value = false
                return@launch
            }
            val page = runCatching { YtMusicRepository.artistPage(id).getOrNull() }.getOrNull()
            if (page == null) {
                _similarDeepLoading.value = false
                return@launch
            }
            // Unduh dulu foto besarnya sebelum ganti banner: band tetap
            // menampilkan thumbnail kecil dari kartu sampai fotonya
            // benar-benar ada di cache, jadi atas halaman tidak sempat
            // hitam di antara dua foto itu. Kalau unduhannya gagal
            // atau kelamaan, thumbnail kecilnya yang bertahan.
            val bigBanner = page.thumbnailUrl
            if (bigBanner != null && bigBanner != picks?.artistThumbnailUrl) {
                val ready = withContext(Dispatchers.IO) {
                    runCatching {
                        withTimeoutOrNull(5_000) {
                            val loader = getApplication<Application>().imageLoader
                            loader.execute(
                                ImageRequest.Builder(getApplication()).data(bigBanner).build(),
                            ) is SuccessResult
                        } ?: false
                    }.getOrDefault(false)
                }
                if (ready) _similarBannerUrl.value = bigBanner
            } else {
                _similarBannerUrl.value = bigBanner ?: picks?.artistThumbnailUrl
            }
            val artists = (pickedArtists + page.sections
                .flatMap { it.items }.filter { it.isArtistItem() })
                .distinctBy { it.browseId }
            val playlists = (pickedPlaylists + page.sections
                .flatMap { it.items }.filter { it.isPlaylistItem() })
                .distinctBy { it.browseId }
            _similarGroups.value = SimilarGroups(
                artists = artists,
                playlists = playlists,
                songs = pickedSongs,
                albums = pickedAlbums,
            )
            // Deep load: a handful of the similar artists' pages at once,
            // each given a few seconds — the slow or failing ones are just
            // left out instead of holding the page. Streamed: each page
            // lands in the groups as soon as it returns, instead of the
            // whole "Lagu Pilihan" block waiting for the slowest of the
            // five — the first songs appear while the rest are still
            // loading. The interleave is recomputed from the pages that
            // have landed so the mix stays the same as the old version.
            val deferreds = withContext(Dispatchers.IO) {
                artists.take(5).map { artist ->
                    async {
                        artist.browseId?.let { id ->
                            withTimeoutOrNull(8_000) {
                                YtMusicRepository.artistPage(id).getOrNull()
                            }
                        }
                    }
                }
            }
            // Completion order, not creation order: a slow first page used
            // to hold back pages that had already returned. Each page now
            // lands in the groups the moment it arrives.
            val landed = mutableListOf<ArtistPage>()
            val landedMutex = Mutex()
            coroutineScope {
                deferreds.map { deferred ->
                    launch {
                        val similar = deferred.await() ?: return@launch
                        landedMutex.withLock {
                            landed.add(similar)
                            val current = _similarGroups.value ?: return@withLock
                            _similarGroups.value = current.copy(
                                songs = (pickedSongs + interleave(
                                    landed.map { page -> page.songs.take(3) },
                                    limit = 15,
                                )).distinctBy { it.videoId },
                                // The page lists an artist's records newest first, so
                                // the first album on each shelf is that artist's newest
                                // one — the shelf items carry no year to sort by,
                                // unlike Mochy's.
                                albums = (pickedAlbums + landed.mapNotNull { page ->
                                    page.sections.firstNotNullOfOrNull { shelf ->
                                        shelf.items.firstOrNull { it.isAlbumItem() }
                                    }
                                }).distinctBy { it.browseId },
                            )
                        }
                    }
                }.joinAll()
            }
            // Store the finished result for the next open, under the key
            // the tap used and under the resolved id, so either path hits.
            val finishedGroups = _similarGroups.value
            if (finishedGroups != null) {
                cacheKey?.let { similarCache[it] = finishedGroups }
                if (id != cacheKey) similarCache[id] = finishedGroups
                cacheKey?.let { similarBannerCache[it] = _similarBannerUrl.value }
                if (id != cacheKey) similarBannerCache[id] = _similarBannerUrl.value
            }
            _similarDeepLoading.value = false
        }
    }

    fun clearSimilar() {
        similarJob?.cancel()
        _similarGroups.value = null
        _similarBannerUrl.value = null
        _similarDeepLoading.value = false
    }

    /**
     * A shelf item's kind, read off the browse id — the same prefixes
     * [openDetail] infers a page type from. An album id (MPRE/OLAK,
     * including VLOLAK) is checked before playlists so the shared "VL"
     * prefix never claims it.
     */
    private fun ShelfItem.isArtistItem(): Boolean {
        val id = browseId ?: return false
        return videoId == null && id.startsWith("UC")
    }

    private fun ShelfItem.isAlbumItem(): Boolean {
        val id = browseId ?: return false
        return videoId == null &&
            (id.startsWith("MPRE") || id.startsWith("OLAK") || id.startsWith("VLOLAK"))
    }

    private fun ShelfItem.isPlaylistItem(): Boolean {
        val id = browseId ?: return false
        return videoId == null && !isAlbumItem() &&
            (id.startsWith("VL") || id.startsWith("PL") || id.startsWith("RD"))
    }

    /** A playable shelf item as a track, for the songs group. */
    private fun ShelfItem.toSongOrNull(): Song? {
        val id = videoId ?: return null
        return Song(
            videoId = id,
            title = title,
            artist = InnertubeParser.artistFromSubtitle(subtitle),
            thumbnailUrl = thumbnailUrl,
            artistId = artistId,
        )
    }

    private fun buildHomeHeroCards(
        home: UiState<List<HomeShelf>>,
        history: UiState<List<Song>>,
        onRepeat: List<Song>,
        mixes: HomeMixes?,
        pool: List<Song>,
        mostPlayed: List<ShelfItem>,
        forgotten: List<ShelfItem>,
        recommended: List<HomeShelf>,
        accountPlaylists: List<ShelfItem>,
    ): List<HomeHeroCard> {
        val shelves = (home as? UiState.Success)?.data.orEmpty()
        val recentsTitle = shelves.firstOrNull { it.kind() == HomeShelfKind.RECENTS }?.title
            ?: text(R.string.home)
        val seen = HashSet<String>()
        fun keyOf(item: ShelfItem): String = item.videoId ?: item.browseId ?: item.title
        // 4. Semua lagu yang Home sudah muat — riwayat, on-repeat, mix, pool,
        // dan semua rak feed — untuk mencari cover si acuan "Mirip dengan X".
        // Urutan itu prioritasnya: data si pendengar sendiri dulu, baru feed.
        // Tanpa fetch baru, jadi label yang acuannya tidak ketemu tetap tampil
        // polos seperti sekarang, bukan kosong atau salah.
        val seedSongs: List<Song> =
            (history as? UiState.Success)?.data.orEmpty() +
                onRepeat +
                mixes?.daily.orEmpty() + mixes?.yours.orEmpty() +
                pool +
                shelves.flatMap { shelf -> shelf.items.mapNotNull(::shelfItemSong) }
        // 4. Cover + nama si acuan: judul lagu yang sama → cover lagu (kotak);
        // kalau tidak ada, artis yang sama → cover artis (bulat). Null kalau
        // X tidak ketemu di data yang sudah dimuat.
        fun reasonFor(seed: String): Triple<String, String, Boolean>? {
            val byTitle = seedSongs.firstOrNull { it.title.equals(seed, ignoreCase = true) }
            val titleCover = byTitle?.thumbnailUrl
            if (byTitle != null && titleCover != null) {
                return Triple(titleCover, byTitle.title, false)
            }
            val byArtist = seedSongs.firstOrNull { it.artist.equals(seed, ignoreCase = true) }
            val artistCover = byArtist?.thumbnailUrl
            if (byArtist != null && artistCover != null) {
                return Triple(artistCover, byArtist.artist, true)
            }
            return null
        }
        fun songCard(kind: HomeHeroKind, song: Song): HomeHeroCard? {
            val item = ShelfItem(song.title, song.artist, song.thumbnailUrl, song.videoId, song.albumId)
            if (!seen.add(keyOf(item))) return null
            return HomeHeroCard(kind, "", item, recentsTitle)
        }
        val cards = ArrayList<HomeHeroCard>()
        // Kartu reguler (bukan Speed Dial / Gacha, yang khusus dan
        // tidak dihitung) dibatasi 5 seperti Mochy: Continue 1,
        // Because You Listen paling banyak, lalu On Repeat, playlist
        // picks, dan Keep Listening hanya mengisi sisa sampai 5.
        fun regularCount(): Int =
            cards.count { it.kind != HomeHeroKind.SPEED_DIAL && it.kind != HomeHeroKind.GACHA }
        // Continue — the last played song. The Recents shelf is Home's own
        // record of it and loads with the page; the history page's list is
        // only loaded when that page opens, so it is the fallback, not the
        // source. (The old code read history alone, which is still Loading
        // on Home — the card never appeared.)
        val continueSong = shelves.firstOrNull { it.kind() == HomeShelfKind.RECENTS }
            ?.items?.firstOrNull { it.videoId != null }?.let(::shelfItemSong)
            ?: (history as? UiState.Success)?.data?.firstOrNull()
        continueSong?.let { song ->
            songCard(HomeHeroKind.CONTINUE, song)?.let { cards += it }
        }
        // Speed Dial — Mochy's summon card: a tilted grid of the covers
        // the listener actually reaches for — recents, on-repeat,
        // most-played. It appears whenever there is a cover at all:
        // Mochy has no four-cover threshold, and the threshold is what
        // kept the card from ever being built when the feed had no
        // RECENTS shelf yet. The anchor is only a cover for the card,
        // so any item with a cover will do. Sources mirror Mochy's
        // speedDialItems (pins + speed dial shelf + top-up from keep
        // listening): Noevx has no pins, so the pool is YouTube's speed
        // dial shelf + the recents shelf + most-played + on-repeat + the
        // account/local history songs + the recents songs — every cover
        // the device already knows, so the card shows whenever any
        // history exists at all.
        val recentsSongs = shelves.firstOrNull { it.kind() == HomeShelfKind.RECENTS }
            ?.items?.mapNotNull(::shelfItemSong).orEmpty()
        val historySongs = (history as? UiState.Success)?.data.orEmpty()
        val speedDialSources = (
            shelves.firstOrNull { it.isSpeedDial }?.items.orEmpty() +
            shelves.firstOrNull { it.kind() == HomeShelfKind.RECENTS }?.items.orEmpty() +
                mostPlayed +
                onRepeat.map { song ->
                    ShelfItem(song.title, song.artist, song.thumbnailUrl, song.videoId, song.albumId)
                } +
                historySongs.map { song ->
                    ShelfItem(song.title, song.artist, song.thumbnailUrl, song.videoId, song.albumId)
                } +
                recentsSongs.map { song ->
                    ShelfItem(song.title, song.artist, song.thumbnailUrl, song.videoId, song.albumId)
                }
            )
        val speedDialCovers = speedDialSources
            .mapNotNull { it.thumbnailUrl }.distinct().take(16)
        if (speedDialCovers.isNotEmpty()) {
            val anchor = speedDialSources.firstOrNull { it.thumbnailUrl != null }
            anchor?.let { item ->
                seen.add(keyOf(item))
                cards += HomeHeroCard(
                    HomeHeroKind.SPEED_DIAL, "", item, recentsTitle,
                    speedDialCovers = speedDialCovers,
                )
            }
        }
        // (The old middle group — feed similar shelves, daily mix,
        // extra on-repeat — is gone: tahap 6 deals those slots from the
        // recommender rows, the playlist picks and keep listening, after
        // Gacha, the way Mochy's extraHeroPicks does.)
        // Gacha — Mochy's pool, not the mix pool: most-played +
        // forgotten favourites + history + on-repeat + keep listening
        // (recents), covers only. ONLY history-based sources: the
        // recommender's rows (the genre rows appear on a fresh install)
        // and any backfill from feed shelves used to fill the pool on a
        // fresh install, so the Gacha card hid QuietHero. Undian pakai
        // seed hari yang sama dengan sebelumnya, jadi susunannya stabil
        // tiap rebuild. Mochy does not filter the pool against the
        // cards already placed — the drum is its own surface — so the
        // base is not filtered by `seen`: filtering it is what starved
        // the drum down to two covers. And the card is only built when
        // the pool holds at least four (Mochy's GachaMinPool) AND there
        // is listening history at all: below that the drum is a stump,
        // so no card at all instead of a broken one — and on a fresh
        // install the hero stays empty so QuietHero shows.
        // No `seen` gate on the card either — a first candidate that
        // collided with an earlier card used to drop the whole card
        // silently; Mochy has no such gate.
        val daySeed = LocalDate.now().toEpochDay()
        // recentsSongs / historySongs are computed above, before the
        // SpeedDial block, and shared by the gacha pool.
        val hasHistory = mostPlayed.isNotEmpty() || forgotten.isNotEmpty() ||
            historySongs.isNotEmpty() || onRepeat.isNotEmpty()
        val gachaBase = (
            mostPlayed.mapNotNull(::shelfItemSong) +
                forgotten.mapNotNull(::shelfItemSong) +
                historySongs +
                onRepeat +
                recentsSongs
            )
            .filter { it.thumbnailUrl != null }
            .distinctBy { it.videoId ?: it.title }
            .shuffled(Random(daySeed))
        // Thirty, not ten: the reel shows the first ten and the rest are
        // spares the carousel swaps in on every roll (Mochy's
        // refreshHiddenCandidates), so repeated rolls keep showing fresh
        // covers instead of the same drum.
        val gachaCandidates = gachaBase
            .distinctBy { it.videoId ?: it.title }
            .take(30)
            .map { song ->
                ShelfItem(song.title, song.artist, song.thumbnailUrl, song.videoId, song.albumId)
            }
        if (hasHistory && gachaCandidates.size >= 4) {
            gachaCandidates.firstOrNull()?.let { item ->
                cards += HomeHeroCard(
                    HomeHeroKind.GACHA, "", item, recentsTitle,
                    gachaCandidates = gachaCandidates,
                )
            }
        }
        // Because You Listen — satu kartu per baris recommender, artis
        // dulu baru lagu, seperti Mochy: baris MoreLikeArtist ("More
        // like Hindia") adalah kartu berbasis artis, baris because_like
        // berbasis lagu. Label kartu artis mengikuti format Because
        // You Listen dengan nama artis ("Because you listen to Hindia" /
        // "Karena kamu mendengarkan Hindia"). Maks 4 kartu di kelompok
        // ini, dan tetap ikut batas 5 kartu reguler hero.
        // Genre rows ("Coba sesuatu yang baru") are NOT a hero source —
        // Mochy's hero never reads them, they only exist as sections
        // below the hero — so a fresh install, which has only genre
        // rows, builds no middle cards at all and QuietHero shows.
        // Each row tries its items in order until one is not already
        // shown: taking only the first item used to drop the whole row
        // when that one collided with the Continue or Speed Dial card.
        // Then Mochy's other two extras: one on-repeat and one
        // forgotten favourite ("Back in rotation").
        val becauseRows = (
            recommended.filter { it.recommenderKind == "more_like" } +
                recommended.filter { it.recommenderKind == "because_like" }
            ).take(4)
        for (row in becauseRows) {
            if (regularCount() >= 5) break
            val item = row.items.firstOrNull { it.thumbnailUrl != null && seen.add(keyOf(it)) }
                ?: row.items.firstOrNull { seen.add(keyOf(it)) }
                ?: continue
            val label = if (row.recommenderKind == "more_like") {
                val artist = row.reasonSeed.orEmpty()
                if (artist.isNotBlank()) "${text(R.string.rec_because_listen)} $artist" else row.title
            } else {
                row.title
            }
            val reason = row.reasonSeed?.let(::reasonFor)
            cards += HomeHeroCard(
                HomeHeroKind.SIMILAR_TO, label, item, label,
                reasonCoverUrl = reason?.first,
                reasonSubject = reason?.second,
                roundReasonCover = reason?.third ?: false,
            )
        }
        // On repeat — one card only, Mochy's single on-repeat extra
        // (the old take(2) here was a second on-repeat card). Hanya
        // bila masih ada sisa di batas 5 kartu reguler.
        if (regularCount() < 5) {
            onRepeat.firstOrNull()?.let { song ->
                songCard(HomeHeroKind.ON_REPEAT, song)?.let { cards += it }
            }
        }
        // Back in rotation — one forgotten favourite, Mochy's single
        // forgotten extra. Labelled "Back in rotation", not "On repeat".
        // First forgotten song not already shown as an earlier card.
        // Hanya bila masih ada sisa di batas 5 kartu reguler.
        if (regularCount() < 5) {
            val forgottenItem = forgotten.firstOrNull { seen.add(keyOf(it)) }
            forgottenItem?.let { item ->
                cards += HomeHeroCard(
                    HomeHeroKind.SIMILAR_TO, text(R.string.rec_back_in_rotation),
                    item, text(R.string.rec_back_in_rotation),
                )
            }
        }
        // Playlist picks — the account's and local playlists, Mochy's
        // two playlist picks. The card opens the playlist; its label is
        // the playlist title.
        for (playlist in accountPlaylists.take(2)) {
            if (regularCount() >= 5) break
            if (!seen.add(keyOf(playlist))) continue
            cards += HomeHeroCard(
                HomeHeroKind.SIMILAR_TO, playlist.title, playlist, playlist.title,
            )
        }
        // Keep listening — recents not already shown, hanya mengisi
        // sisa sampai total 5 kartu reguler (bukan 12 lagi). These are
        // KEEP_LISTENING cards ("Recently played"), NOT Continue cards:
        // Mochy has exactly one Continue card, the last played song;
        // the fill cards are labelled "Recently played".
        if (regularCount() < 5) {
            for (song in recentsSongs) {
                if (regularCount() >= 5) break
                val card = songCard(HomeHeroKind.KEEP_LISTENING, song)
                if (card != null) cards += card
            }
        }
        return cards
    }

    /** What a mix roll draws on: the pool, its engagement, the favourites. */
    private data class MixInputs(
        val pool: List<Song>,
        val engagement: List<SongEngagement>,
        val favoriteIds: Set<String>,
    )

    private fun mixInputs(engagement: List<SongEngagement>): MixInputs {
        val feedSongs = (_home.value as? UiState.Success)?.data.orEmpty()
            .flatMap { shelf -> shelf.items.mapNotNull(::shelfItemSong) }
        val likedSongs = (_library.value as? UiState.Success)?.data?.likedSongs.orEmpty()
        val favoriteIds = likeStatuses.value
            .filterValues { it == LikeStatus.LIKE }.keys
        return MixInputs(
            pool = engagement.map { it.song } + likedSongs + feedSongs,
            engagement = engagement,
            favoriteIds = favoriteIds,
        )
    }

    /**
     * The mixes to publish: today's saved roll when there is one — its ids
     * read back onto the pool's own songs, so a relaunch, a refresh and the
     * library landing all show the roll the day already dealt — and a fresh
     * roll when the day has turned or nothing is saved yet. A fresh roll is
     * dealt with the day's seed and cooled against the roll it follows, and
     * is saved before it is published.
     */
    private fun resolveHomeMixes(inputs: MixInputs): HomeMixes? {
        HomeMixStore.init(getApplication())
        val today = LocalDate.now()
        val saved = HomeMixStore.load()
        if (saved != null && saved.date == today.toString()) {
            val byId = inputs.pool.distinctBy { it.videoId }.associateBy { it.videoId }
            val daily = saved.dailyIds.mapNotNull { byId[it] }
            val yours = saved.yoursIds.mapNotNull { byId[it] }
            if (daily.isNotEmpty() && yours.isNotEmpty()) return HomeMixes(daily, yours)
            // The saved roll names songs this pool no longer holds — a
            // library that shrank under it. Fall through and deal again,
            // cooling against the roll before this one.
        }
        val previousDaily = when {
            saved == null -> emptyList()
            saved.date != today.toString() -> saved.dailyIds
            else -> saved.previousDailyIds
        }
        val previousYours = when {
            saved == null -> emptyList()
            saved.date != today.toString() -> saved.yoursIds
            else -> saved.previousYoursIds
        }
        val seed = (today.year * 1000 + today.dayOfYear).toLong()
        val roll = HomeMixEngine.build(
            pool = inputs.pool,
            engagement = inputs.engagement,
            favoriteIds = inputs.favoriteIds,
            rollSeed = seed,
            previousDailyIds = previousDaily.toSet(),
            previousYoursIds = previousYours.toSet(),
        ) ?: return null
        HomeMixStore.save(
            HomeMixStore.SavedRoll(
                date = today.toString(),
                seed = seed,
                dailyIds = roll.daily.map { it.videoId },
                yoursIds = roll.yours.map { it.videoId },
                previousDailyIds = previousDaily,
                previousYoursIds = previousYours,
            ),
        )
        return roll
    }

    /**
     * The Your Mix header's refresh button: both mixes re-rolled on the
     * spot with a fresh seed. The roll it replaces becomes the cooldown set
     * for the next draw, and the new roll is saved as today's, so a
     * relaunch keeps it instead of dealing a third set.
     */
    fun rerollHomeMixes() {
        mixesJob?.cancel()
        mixesJob = viewModelScope.launch {
            val engagement = runCatching { ListeningStats.songEngagement() }
                .getOrDefault(emptyList())
            val inputs = mixInputs(engagement)
            HomeMixStore.init(getApplication())
            val saved = HomeMixStore.load()
            val replacedDaily = _homeMixes.value?.daily?.map { it.videoId }
                ?: saved?.dailyIds.orEmpty()
            val replacedYours = _homeMixes.value?.yours?.map { it.videoId }
                ?: saved?.yoursIds.orEmpty()
            val seed = java.util.Random().nextLong()
            val roll = HomeMixEngine.build(
                pool = inputs.pool,
                engagement = inputs.engagement,
                favoriteIds = inputs.favoriteIds,
                rollSeed = seed,
                previousDailyIds = replacedDaily.toSet(),
                previousYoursIds = replacedYours.toSet(),
            ) ?: return@launch
            _homeMixes.value = roll
            HomeMixStore.save(
                HomeMixStore.SavedRoll(
                    date = LocalDate.now().toString(),
                    seed = seed,
                    dailyIds = roll.daily.map { it.videoId },
                    yoursIds = roll.yours.map { it.videoId },
                    previousDailyIds = replacedDaily,
                    previousYoursIds = replacedYours,
                ),
            )
        }
    }

    /** A feed card as a playable song — the same reading the Home tab's tap makes. */
    private fun shelfItemSong(item: ShelfItem): Song? = item.videoId?.let { videoId ->
        Song(
            videoId = videoId,
            title = item.title,
            artist = InnertubeParser.artistFromSubtitle(item.subtitle),
            thumbnailUrl = item.thumbnailUrl,
            durationText = item.durationText,
        )
    }

    /** Refreshes the core feed without blanking the current Play page first. */
    private suspend fun refreshHome(identity: String?) = supervisorScope {
        lastHomeRefreshAtMs = System.currentTimeMillis()
        val recent = if (_signedIn.value) async { YtMusicRepository.homeRecentlyPlayed() } else null
        YtMusicRepository.home().onSuccess { feed ->
            if (identity != listenerKey()) return@onSuccess
            homeContinuation = feed.continuation
            // Supplements are not re-fetched on refresh (kept as-is), but
            // the fresh core feed replaces the cached one.
            HomeFeedCache.init(getApplication())
            HomeFeedCache.saveFeed(feed)
            homeSeenTitles.clear()
            // The whole core feed publishes to Home now — Explore is the
            // mood grid alone, so there is no second page to replace from
            // a refresh.
            val shelves = feed.shelves.withoutRepeatsOf(emptyList())
                .filter { homeSeenTitles.add(it.title.lowercase(Locale.ROOT)) }
            if (shelves.isNotEmpty()) {
                // A slotted shelf in the refreshed feed ends any cold start.
                leaveHomeColdStart()
                homeRawShelves = shelves
                _home.value = UiState.Success(applyHomeFilters(shelves))
            } else if (homeColdStart.active || _home.value is UiState.Loading) {
                // No personal shelves in the refreshed feed either. A page
                // running on cold-start fallback refreshes that fallback
                // from the feed as served; a page somehow still Loading (a
                // pull raced the first load) settles the way the first page
                // would have — no completed load may leave Home Loading.
                // A settled page with history keeps its shelves and takes
                // the ordinary Explore replacement below, as before.
                val statsEmpty = homeColdStart.active ||
                    (runCatching { ListeningStats.songEngagement() }
                        .getOrNull()?.isEmpty() ?: false)
                if (!statsEmpty) {
                    homeRawShelves = emptyList()
                    _home.value = UiState.Success(emptyList())
                } else {
                    val seen = mutableSetOf<String>()
                    val fallback = feed.shelves.withoutRepeatsOf(emptyList())
                        .filter { seen.add(it.title.lowercase(Locale.ROOT)) }
                    homeColdStart.activateWith(fallback)
                    homeSeenTitles.addAll(homeColdStart.fallbackTitles())
                    homeRawShelves = fallback
                    _home.value = UiState.Success(applyHomeFilters(fallback))
                    return@onSuccess
                }
            }
        }
        recent?.await()?.onSuccess { shelf ->
            if (identity == listenerKey()) shelf?.let {
                HomeFeedCache.saveRecentlyPlayed(it)
                publishHomeShelves(listOf(it), prepend = true)
            }
        }
        if (identity == listenerKey()) {
            refreshHomeMixes()
            refreshHomeSections()
            publishLocalRecentsIfMissing(identity)
        }
    }

    /**
     * Called as the Home list nears its end. A no-op while a page is already
     * in flight, once the feed is exhausted, or before the first page has
     * loaded — [homeContinuation] covers all three by construction.
     */
    fun loadMoreHome() {
        val token = homeContinuation ?: return
        if (_homeLoadingMore.value) return
        val identity = listenerKey()
        _homeLoadingMore.value = true
        viewModelScope.launch {
            YtMusicRepository.moreHome(token).onSuccess { feed ->
                if (identity == listenerKey()) {
                    // The whole page publishes to Home now — there is no
                    // second page for a shelf to move to.
                    if (feed.shelves.isNotEmpty()) leaveHomeColdStart()
                    val existing = homeRawShelves
                    val added = feed.shelves.withoutRepeatsOf(existing)
                        .filter { homeSeenTitles.add(it.title.lowercase(Locale.ROOT)) }
                    // A page with nothing new signals the feed has looped back on
                    // itself rather than run dry with a token still attached —
                    // treat it the same as exhausted so scrolling can't spin here.
                    homeContinuation = feed.continuation.takeIf { added.isNotEmpty() }
                    if (added.isNotEmpty()) {
                        homeRawShelves = existing + added
                        _home.value = UiState.Success(applyHomeFilters(homeRawShelves))
                    }
                }
            }
            if (identity == listenerKey()) _homeLoadingMore.value = false
        }
    }

    fun loadLibrary() {
        if (!_signedIn.value) return
        val identity = listenerKey()
        _library.value = UiState.Loading
        viewModelScope.launch { fetchLibrary(identity) }
    }

    private suspend fun fetchLibrary(identity: String?) {
        val next = YtMusicRepository.library().fold(
            onSuccess = { page ->
                // Liked Music is published with just its first page on the tab;
                // the rest of the collection is synced into LikeState here, in
                // this ViewModel's scope, so it is cancelled with the screen and
                // a liked track past the first page still reads as liked.
                page.likedContinuation?.let { token -> syncLikedMusic(identity, token) }
                if (page.isEmpty) UiState.Error(text(R.string.library_empty))
                else UiState.Success(page.copy(likedContinuation = null))
            },
            onFailure = { UiState.Error(it.friendly()) },
        )
        if (identity == listenerKey()) {
            _library.value = next
            // Liked Music is part of the mix pool, and it only exists once
            // the library has landed.
            if (next is UiState.Success) refreshHomeMixes()
        }
    }

    /**
     * Follows Liked Music's continuation chain to exhaustion, seeding each
     * page's ids into [LikeState] so every liked track reads as liked.
     *
     * Scoped to [viewModelScope] — a re-fetch of the library cancels and
     * replaces it, and it dies with the screen. It only ever seeds ids, never
     * retaining the full songs for pages already behind the tab.
     *
     * [identity] is the listener this token belongs to, checked before every
     * page: [LikeState] is a single shared map, not scoped per account, so a
     * sync still in flight when the listener switches must stop rather than
     * go on seeding the old account's likes into the new one's session.
     */
    private fun syncLikedMusic(identity: String?, token: String) {
        likedSyncJob?.cancel()
        likedSyncJob = viewModelScope.launch {
            YtMusicRepository.syncLikedMusic(token) { next ->
                if (identity != listenerKey()) null else YtMusicRepository.moreSongs(next).getOrNull()
            }
        }
    }

    /**
     * The account's listening history.
     *
     * Loaded on each visit rather than cached: it is a page whose whole subject
     * is what happened most recently, and one that opened showing the state it
     * was in last time would be answering a different question. Guests get the
     * signed-out message straight away, since there is no account to have a
     * history on.
     */
    fun loadHistory() {
        if (!_signedIn.value) {
            _history.value = UiState.Error(text(R.string.history_sign_in_required))
            _historyGroups.value = UiState.Error(text(R.string.history_sign_in_required))
            return
        }
        val identity = listenerKey()
        _history.value = UiState.Loading
        _historyGroups.value = UiState.Loading
        viewModelScope.launch {
            val next = YtMusicRepository.historyGroups().fold(
                onSuccess = { groups ->
                    if (groups.isEmpty() || groups.all { it.songs.isEmpty() }) {
                        UiState.Error(text(R.string.history_empty))
                    } else UiState.Success(groups)
                },
                onFailure = { UiState.Error(it.friendly()) },
            )
            if (identity == listenerKey()) {
                _historyGroups.value = next
                // The flat list, deduplicated across days exactly as the
                // old fetch did — the speed dial and the queue read this,
                // and a song played on two days must still queue once.
                _history.value = when (next) {
                    is UiState.Success -> UiState.Success(
                        next.data.flatMap { it.songs }.distinctBy { it.videoId },
                    )
                    is UiState.Error -> UiState.Error(next.message)
                    is UiState.Loading -> UiState.Loading
                }
            }
        }
    }

    /** Recent searches, kept on device as rich entity records. */
    val searchHistory: StateFlow<List<SearchHistoryEntity>> = SearchHistory.recent

    /**
     * Records a full entity payload in the history — used when the user taps
     * a suggestion, result row, or typeahead card so the recents list shows
     * real artwork and metadata instead of raw text.
     */
    fun recordEntity(entity: SearchHistoryEntity) = SearchHistory.record(entity)

    /**
     * Records a track entity from a search hit.
     * Checks _typeaheadResults first (live media while typing), then _results
     * (committed search). Falls back to recording the raw query if no song data
     * is available.
     */
    fun recordSearch() {
        val q = _query.value.trim()
        if (q.isEmpty()) return
        // Prefer typeahead results — they are live and always available while typing.
        val fromTypeahead = _typeaheadResults.value.firstOrNull {
            it is SearchResult.TopTrack || it is SearchResult.Track
        }
        if (fromTypeahead is SearchResult.Track) {
            recordEntity(SearchHistoryEntity(
                id = fromTypeahead.song.videoId,
                title = fromTypeahead.song.title,
                subtitle = listOfNotNull(fromTypeahead.song.artist).joinToString(" · "),
                artworkUrl = fromTypeahead.song.thumbnailUrl,
                entityType = EntityType.TRACK,
            ))
            return
        }
        if (fromTypeahead is SearchResult.TopTrack) {
            recordEntity(SearchHistoryEntity(
                id = fromTypeahead.song.videoId,
                title = fromTypeahead.song.title,
                subtitle = listOfNotNull(fromTypeahead.song.artist).joinToString(" · "),
                artworkUrl = fromTypeahead.song.thumbnailUrl,
                entityType = EntityType.TRACK,
            ))
            return
        }
        // Fall back to committed search results.
        val topResult = (_results.value as? UiState.Success)?.data?.firstOrNull {
            it is SearchResult.TopTrack || it is SearchResult.Track
        }
        if (topResult is SearchResult.Track) {
            recordEntity(SearchHistoryEntity(
                id = topResult.song.videoId,
                title = topResult.song.title,
                subtitle = listOfNotNull(topResult.song.artist).joinToString(" · "),
                artworkUrl = topResult.song.thumbnailUrl,
                entityType = EntityType.TRACK,
            ))
        } else if (topResult is SearchResult.TopTrack) {
            recordEntity(SearchHistoryEntity(
                id = topResult.song.videoId,
                title = topResult.song.title,
                subtitle = listOfNotNull(topResult.song.artist).joinToString(" · "),
                artworkUrl = topResult.song.thumbnailUrl,
                entityType = EntityType.TRACK,
            ))
        } else {
            // Fallback: record as a raw-text entity for backwards compatibility
            recordEntity(SearchHistoryEntity(
                id = "q:$q",
                title = q,
                subtitle = "",
                artworkUrl = null,
                entityType = EntityType.TRACK,
            ))
        }
    }

    /**
     * Runs a term the user picked out of a list rather than typed — a recent
     * search, or one of [suggestions] — and floats it to the top of the
     * history. Picking is as deliberate as submitting, so it searches on the
     * spot.
     *
     * Recording happens downstream via [recordSearch] when the user actually
     * interacts with a result (taps a song, album, or artist card), which
     * ensures the saved entity carries real artwork and metadata instead of
     * a blank placeholder.
     */
    fun searchFor(term: String) {
        _query.value = term
        searchSubmitted = true
        _suggestions.value = emptyList()
        _typeaheadResults.value = emptyList()
        // Picking a suggestion or history item is deliberate, but it must NOT
        // pollute the user's YTMusic server-side search history — only an
        // explicit keyboard submission should do that.  Use the anonymous
        // endpoint so YouTube does not log this query against the account.
        runSearch(anonymous = true)
    }

    fun removeSearch(id: String) = SearchHistory.remove(id)

    fun clearSearchHistory() = SearchHistory.clear()

    fun onQueryChange(newValue: String) {
        _query.value = newValue
        if (newValue.isBlank()) {
            searchSubmitted = false
            _suggestions.value = emptyList()
            _typeaheadResults.value = emptyList()
            _results.value = null
            addonSearchJob?.cancel()
            _addonResults.value = null
            // The list is about to switch from search results to recent
            // searches (or the empty state) — without this it can keep
            // whatever scroll offset the results list was left at, landing
            // the new, much shorter list somewhere other than the top.
            _searchScrollReset.value += 1
            return
        }
        // Reset the submission gate so typeahead pipelines fire again.
        searchSubmitted = false
        // The Library source answers from the device on every keystroke (see
        // [libraryResults]); YouTube's completions have nothing to add to it.
        if (_searchSource.value != SearchSource.YOUTUBE) return
        // While typing, surface text completions — the pipeline already feeds
        // them through [suggestRequests] and publishes results via typeahead.
        suggestRequests.tryEmit(newValue)
    }

    /**
     * Commits the current query text: clears suggestions/typeahead, runs the
     * full search, and records the term in history for future recall.
     */
    fun submitSearch() {
        val q = _query.value.trim()
        if (q.isEmpty() || _searchSource.value == SearchSource.LIBRARY) return
        searchSubmitted = true
        _suggestions.value = emptyList()
        _typeaheadResults.value = emptyList()
        if (_searchSource.value == SearchSource.ADDONS) {
            runAddonSearch(q)
            return
        }
        runSearch(anonymous = false)
    }

    /**
     * Asks every enabled addon for [q] in parallel. A slow or failing addon
     * only costs its own rows; the list is the rest of them, round-robin so
     * no single catalogue buries the others.
     */
    private fun runAddonSearch(q: String) {
        SearchHistory.recordAddonQuery(q)
        addonSearchJob?.cancel()
        _searchScrollReset.value += 1
        val addons = SourceRegistry.active().filterIsInstance<AddonSource>()
        if (addons.isEmpty()) {
            _addonResults.value = UiState.Error(text(R.string.search_addons_none))
            return
        }
        _addonResults.value = UiState.Loading
        addonSearchJob = viewModelScope.launch {
            val perAddon = coroutineScope {
                addons.map { addon ->
                    async {
                        withTimeoutOrNull(ADDON_SEARCH_TIMEOUT_MS) {
                            runCatching { addon.search(q, limit = ADDON_SEARCH_LIMIT) }.getOrDefault(emptyList())
                        } ?: emptyList()
                    }
                }.map { it.await() }
            }
            val merged = buildList {
                val longest = perAddon.maxOfOrNull { it.size } ?: 0
                for (i in 0 until longest) perAddon.forEach { rows -> rows.getOrNull(i)?.let(::add) }
            }
            _addonResults.value = UiState.Success(merged)
        }
    }

    /**
     * Points the Search tab at YouTube Music or at the Local Music folder.
     *
     * The query carries over: whatever is in the field is answered again by
     * the source just picked, so flipping is a way to compare the two rather
     * than a reset.
     */
    fun setSearchSource(source: SearchSource) {
        if (_searchSource.value == source) return
        _searchSource.value = source
        _suggestions.value = emptyList()
        _typeaheadResults.value = emptyList()
        _searchScrollReset.value += 1
        when (source) {
            SearchSource.LIBRARY -> loadLibrarySongs()
            SearchSource.YOUTUBE -> submitSearch()
            SearchSource.ADDONS -> if (_query.value.isNotBlank()) submitSearch()
        }
    }

    /**
     * Reads the Local Music folder for the Library source. Re-read on every
     * switch to it, so files added since — or a permission granted since —
     * are in the next answer; the last list stays up meanwhile.
     */
    fun loadLibrarySongs() {
        viewModelScope.launch {
            val context = getApplication<Application>()
            _librarySongs.value = if (!LocalMediaRepository.hasStoragePermission(context)) {
                UiState.Error(text(R.string.storage_required_read))
            } else {
                runCatching { LocalMediaRepository.getLocalMusic(context) }.fold(
                    onSuccess = { songs ->
                        if (songs.isEmpty()) UiState.Error(text(R.string.no_local_audio_found))
                        else UiState.Success(songs)
                    },
                    onFailure = { UiState.Error(text(R.string.no_local_audio_found)) },
                )
            }
        }
    }

    fun onFilterChange(value: SearchFilter) {
        if (_filter.value == value) return
        _filter.value = value
        searchSubmitted = true
        runSearch()
    }

    /**
     * A search asked for, as a request the pipeline below decides what to do
     * with.
     *
     * [requestId] is what makes a late answer harmless: a response is only
     * written to the screen if its id is still the newest one asked for.
     */
    private data class SearchRequest(
        val query: String,
        val filter: SearchFilter,
        val requestId: Long,
        val anonymous: Boolean = true,
    )

    private fun cacheKey(query: String, filter: SearchFilter) = "${filter.name}:$query"

    /**
     * The results of the longest earlier query this one starts with — near
     * enough to leave up while the narrower search runs.
     */
    private fun prefixMatch(query: String, filter: SearchFilter): List<SearchResult>? {
        val prefix = "${filter.name}:"
        return searchCache.snapshot()
            .filterKeys { it.startsWith(prefix) && query.startsWith(it.removePrefix(prefix), true) }
            .maxByOrNull { it.key.length }
            ?.value
            ?.rows
    }

    private fun runSearch(anonymous: Boolean = true) {
        val query = _query.value
        if (query.isBlank()) {
            // Nothing in flight can still be waiting to overwrite this: the
            // id it would be checked against has already moved past it.
            newestRequestId.incrementAndGet()
            searchSession = null
            _searchLoadingMore.value = false
            _results.value = null
            return
        }
        val id = newestRequestId.incrementAndGet()
        _searchScrollReset.value += 1
        searchSession = null
        _searchLoadingMore.value = false
        searchRequests.tryEmit(SearchRequest(query, _filter.value, id, anonymous))
    }

    /**
     * The search pipeline, started once and left running for the lifetime of
     * the view model.
     *
     * The point of it being one long-lived collector is that a new search no
     * longer cancels the request before it out of a fresh coroutine.
     * Cancelling a call mid-flight tears down its socket, and on a pooled HTTP
     * client that is felt by whatever picks that connection up next — which is
     * how one search could end in "Software caused connection abort" for a
     * request that was never itself in any trouble.
     *
     * There is no debounce here any more, and nothing to absorb: a search is
     * only ever asked for by a deliberate act — the search button, a
     * suggestion or history row, a filter tab — so the request that arrives is
     * already the one the user meant, and making them wait out a timer for it
     * would be a delay with nothing behind it. Typing asks
     * [startSuggestPipeline] for completions instead and leaves the results
     * alone.
     */
    private fun startSearchPipeline() = viewModelScope.launch {
        searchRequests
            .collectLatest { request ->
                val key = cacheKey(request.query, request.filter)
                // Something to look at immediately: the exact answer if this
                // query has been run before, otherwise the closest earlier
                // one. Only fall back to a spinner with neither.
                val exact = searchCache.get(key)
                val cached = exact?.rows ?: prefixMatch(request.query, request.filter)
                _results.value = cached?.let { UiState.Success(it) } ?: UiState.Loading
                // An explicit submit still has to reach the server even when
                // an anonymous lookup cached the same query: that call is what
                // records it in the account's history.
                if (exact != null && request.anonymous) {
                    searchSession = SearchSession(key, request.requestId, request.filter, exact.continuation)
                    return@collectLatest
                }

                // Search is YouTube's alone. A module is a *substitution*
                // layer, not a catalogue to browse: it never has cover art,
                // radio, related tracks or an album page, so its rows arrived
                // in the results list looking like YouTube's and then behaved
                // nothing like them. Every track found here takes the ordinary
                // YouTube path and is handed to the module at playback time —
                // see [SourceResolver.substituteForYouTube] — which upgrades
                // the ones it holds without any of them having to be a
                // separate row to pick between.
                val result = if (request.filter == SearchFilter.PODCASTS) {
                    // Podcast shows come from both sources, grouped in the
                    // UI by their id prefix. Either source failing leaves
                    // the other standing.
                    val youtube = YtMusicRepository.searchPage(
                        request.query, request.filter, anonymous = true,
                    )
                    val rss = com.music.noevx.data.podcast.RssPodcastRepository
                        .searchShows(request.query).getOrNull().orEmpty()
                    val rssRows = rss.map { show ->
                        SearchResult.Browse(
                            com.music.noevx.data.model.BrowseItem(
                                browseId = show.id,
                                title = show.title,
                                subtitle = show.artist,
                                thumbnailUrl = show.artworkUrl,
                                type = com.music.noevx.data.model.BrowseType.PODCAST,
                            ),
                        )
                    }
                    youtube.map { page ->
                        page.copy(rows = page.rows + rssRows)
                    }.recoverCatching { failure ->
                        if (rssRows.isEmpty()) throw failure
                        YtMusicRepository.SearchPage(rssRows, null)
                    }
                } else {
                    YtMusicRepository.searchPage(request.query, request.filter, request.anonymous)
                }
                // A search that has been superseded shouldn't land on screen,
                // whether it succeeded or failed.
                if (request.requestId != newestRequestId.get()) return@collectLatest
                _results.value = result.fold(
                    onSuccess = { page -> published(page, key, request.requestId) },
                    onFailure = { failure -> UiState.Error(failure.friendly()) },
                )
            }
    }

    /**
     * Continues the visible search only when the list reaches its end. This is
     * deliberately separate from the first-page request: waiting for every
     * continuation was the reason a search sat on a spinner for seconds.
     */
    fun loadMoreSearchResults() {
        val session = searchSession ?: return
        val token = session.continuation ?: return
        if (_searchLoadingMore.value) return
        _searchLoadingMore.value = true
        viewModelScope.launch {
            val next = YtMusicRepository.searchContinuation(token, session.filter)
            val stillCurrent = searchSession == session && session.requestId == newestRequestId.get()
            if (stillCurrent) {
                next.onSuccess { page ->
                    val current = (_results.value as? UiState.Success)?.data.orEmpty()
                    val merged = (current + page.rows).distinctBy(::searchResultKey)
                    searchCache.put(session.key, SearchCacheEntry(merged, page.continuation))
                    searchSession = session.copy(continuation = page.continuation)
                    _results.value = UiState.Success(merged)
                }
                _searchLoadingMore.value = false
            }
        }
    }

    /**
     * The typeahead pipeline, alongside [startSearchPipeline] and for the same
     * structural reason — one long-lived collector rather than a coroutine per
     * keystroke, so a lookup the user has typed past doesn't take a pooled
     * socket down with it.
     *
     * This one *does* debounce, and that isn't the timer that was taken off the
     * search. It's two orders of magnitude shorter, and it's paid for by the
     * request behind it being a few hundred bytes rather than a full page of
     * results — a burst of keystrokes shouldn't each cost a round trip, but the
     * gap has to be short enough that the list is up before the next letter is
     * typed. Nothing is waiting on it either way: the row the user typed is
     * already on screen from the keystroke itself.
     *
     * A failure is left on the floor. There is no worthwhile way to report
     * "couldn't suggest anything" in a list of suggestions, and the typed text
     * is standing there as a working first row regardless.
     */
    @OptIn(FlowPreview::class)
    private fun startSuggestPipeline() = viewModelScope.launch {
        // Whether a list for [input] is still wanted. False once the field has
        // moved on: typed further, or searched — which empties [_suggestions],
        // and a late answer writing to it would reopen the suggestions over
        // the results the user is by then reading.
        fun stillWanted(input: String) = _query.value == input && !searchSubmitted

        suggestRequests
            .debounce(SUGGEST_DEBOUNCE_MS)
            .collectLatest { input ->
                if (!stillWanted(input)) return@collectLatest
                val fetched = YtMusicRepository.searchSuggestions(input).getOrNull()
                    ?: return@collectLatest
                // Asked again on the way back; the field is live throughout.
                if (!stillWanted(input)) return@collectLatest
                _suggestions.value = listOf(input) +
                    fetched.filterNot { it.equals(input, ignoreCase = true) }
            }
    }

    /**
     * Parallel pipeline that fetches live media results (tracks, artists,
     * albums) for the current query text. Runs alongside [startSuggestPipeline]
     * with its own debounce so a fast typist doesn't saturate the network.
     */
    @OptIn(FlowPreview::class)
    private fun startTypeaheadMediaPipeline() = viewModelScope.launch {
        suggestRequests
            .debounce(TYPEAHEAD_MEDIA_DEBOUNCE_MS)
            .collectLatest { input ->
                if (input.isBlank()) {
                    _typeaheadResults.value = emptyList()
                    return@collectLatest
                }
                // Only show media results while the user is still typing — not
                // reading committed search results. The query-text check on its
                // own isn't enough: a late suggestion callback can repopulate
                // _suggestions after submission, and we must not re-open the
                // typeahead dropdown under an already-committed search.
                if (searchSubmitted) {
                    _typeaheadResults.value = emptyList()
                    return@collectLatest
                }
                val result = YtMusicRepository.searchTypeahead(input).getOrNull()
                // If the field moved on, drop the result silently.
                if (_query.value != input) {
                    _typeaheadResults.value = emptyList()
                    return@collectLatest
                }
                // Cap results so the dropdown doesn't grow unbounded.
                _typeaheadResults.value = result?.rows.orEmpty().take(TYPEAHEAD_MAX_RESULTS)
            }
    }

    /** Caches and publishes the initial result page without waiting for later pages. */
    private fun published(
        page: YtMusicRepository.SearchPage,
        key: String,
        requestId: Long,
    ): UiState<List<SearchResult>> {
        val rows = page.rows
        if (rows.isEmpty()) return UiState.Error(text(R.string.no_results))
        searchCache.put(key, SearchCacheEntry(rows, page.continuation))
        searchSession = SearchSession(key, requestId, _filter.value, page.continuation)
        prefetchTopResult(rows)
        return UiState.Success(rows)
    }

    private fun searchResultKey(row: SearchResult): String = when (row) {
        is SearchResult.TopTrack -> "v:${row.song.videoId}"
        is SearchResult.Track -> "v:${row.song.videoId}"
        is SearchResult.Browse -> "b:${row.item.browseId}"
    }

    /**
     * The enabled non-YouTube sources, asked at the same time and returned
     * split at YouTube's own place in the order.
     *
     * The split is what makes the Sources screen's ordering visible where it
     * matters most. A library server ranked above YouTube puts its own copies
     * at the top of the results — which is the whole point of ranking it there —
     * and one ranked below appears under them instead.
     *
     * Only the Songs filter fans out: albums, artists and playlists are
     * browse-shaped, and [MusicSource] deliberately answers for tracks only.
     *
     * Asked of the playback list rather than every enabled source, so a result
     * offered here is one this connection's ceiling would actually let play —
     * a row that can only be tapped into a YouTube stream is a lie about where
     * the track is coming from.
     */
    private suspend fun sourceResults(
        query: String,
        filter: SearchFilter,
    ): Pair<List<SearchResult>, List<SearchResult>> = coroutineScope {
        if (filter != SearchFilter.SONGS) return@coroutineScope emptyList<SearchResult>() to emptyList()
        val active = SourceRegistry.activeForPlayback()
        val youtubeRank = active.indexOfFirst { it.kind == SourceKind.YOUTUBE }
            .let { if (it < 0) active.size else it }

        val answers = active
            .filter { it.kind != SourceKind.YOUTUBE }
            .map { source ->
                source to async {
                    // Per-source, so one slow or unreachable server delays the
                    // results by at most this much rather than for as long as
                    // its socket takes to give up.
                    runCatching {
                        withTimeout(SOURCE_SEARCH_TIMEOUT_MS) { source.search(query, SOURCE_SEARCH_LIMIT) }
                    }.getOrDefault(emptyList())
                }
            }

        val above = mutableListOf<SearchResult>()
        val below = mutableListOf<SearchResult>()
        answers.forEach { (source, job) ->
            val rows = job.await().map { SearchResult.Track(it) }
            val rank = active.indexOfFirst { it.configId == source.configId }
            if (rank in 0 until youtubeRank) above += rows else below += rows
        }
        above to below
    }

    /**
     * Warms the stream URL for the top song result the instant results land,
     * not when it's tapped. [AudioCache] gives a head start to whatever's
     * already queued; a fresh search has nothing queued yet, and the top
     * result is overwhelmingly what gets tapped — see [play][MainActivity.play].
     * The exact search result is warmed because video tracks now play their
     * own audio by default; catalogue matching is only requested manually.
     */
    private fun prefetchTopResult(rows: List<SearchResult>) {
        val song = rows.firstNotNullOfOrNull {
            when (it) {
                is SearchResult.TopTrack -> it.song
                is SearchResult.Track -> it.song
                is SearchResult.Browse -> null
            }
        } ?: return
        // Direct Source Stream fetches nothing before it is played. Warming
        // here would also pin JioSaavn's quick answer ahead of the addon.
        if (com.music.noevx.playback.DirectSourceGate.isActive()) return
        viewModelScope.launch {
            runCatching {
                val audio = song
                // A source-backed row resolves through its own source already
                // and never takes the YouTube path — warming either half of
                // this for one would be work nothing asks for.
                if (SourceRegistry.parseTrackKey(audio.videoId) != null) return@runCatching
                // JioSaavn first, on the same reasoning as the queue's
                // read-ahead: it is the copy that will actually be played if it
                // has the track, so warming YouTube's URL instead warms the one
                // that loses. Pinned through [StreamChoice] so playback opens
                // this very stream rather than racing for it again — see
                // [SourceResolver.prefetchSubstitute], which requires it.
                val warmed = SourceResolver.prefetchSubstitute(
                    TrackMatcher.Target(
                        title = audio.title,
                        artist = audio.artist,
                        durationSec = TrackMatcher.secondsOf(audio.durationText),
                        album = audio.albumName,
                        isExplicit = audio.isExplicit,
                        isVideo = audio.isVideo,
                    ),
                )
                if (warmed != null) {
                    StreamChoice.remember(audio.videoId, warmed, substituted = true)
                    return@runCatching
                }
                // Disabled, or hasn't got it: the tap path falls back to
                // YouTube, so that is what is worth having ready.
                StreamResolver.resolve(audio.videoId)
            }
        }
    }

    companion object {
        /** Per-addon budget for the Addons search tab; a slow addon is left out, not waited on. */
        /**
         * Longest the player waits for lyrics before settling as
         * unavailable; the shared lookup itself carries on into the
         * cache past this. Short enough that the panel does not spin
         * through the intro competing with the stream, long enough for
         * the ordinary providers to answer.
         */
        private const val LYRICS_UI_DEADLINE_MS = 8_000L

        private const val ADDON_SEARCH_TIMEOUT_MS = 12_000L
        private const val ADDON_SEARCH_LIMIT = 20

        /** How many Spotify tracks are looked up on YouTube Music at once. */
        private const val SPOTIFY_MATCH_PARALLELISM = 6

        /** Playlist membership checks per picker opening; the rest stay unmarked. */
        private const val MAX_MEMBERSHIP_CHECKS = 12
        private const val MEMBERSHIP_CHECK_PAUSE_MS = 200L

        /**
         * How long a keystroke waits before the typeahead is asked about it.
         *
         * Not the search's timer — searches aren't on a timer any more. This
         * one only stops a fast typist spending a round trip per letter, so it
         * wants to be as short as it can be while still collapsing a burst:
         * long enough that "cold" isn't four lookups, short enough that the
         * list is up by the time the thumb has left the key.
         */
        const val SUGGEST_DEBOUNCE_MS = 180L

        /**
         * Debounce for the parallel media-search pipeline. Slightly longer than
         * text suggestions so it doesn't fire on every single keystroke — a
         * full search is heavier than a suggestion request, and the UI only
         * needs a few results to fill the dropdown.
         */
        const val TYPEAHEAD_MEDIA_DEBOUNCE_MS = 350L

        /**
         * Maximum number of live media results shown in the typeahead dropdown.
         * Enough to give variety without making the list unscrollable.
         */
        const val TYPEAHEAD_MAX_RESULTS = 15

        const val SEARCH_CACHE_ENTRIES = 100

        /**
         * How long any one source gets to answer a search.
         *
         * Short on purpose: these run alongside the YouTube search, and their
         * only job is to be *there* when it lands. A home server reached over
         * a VPN that takes eight seconds has effectively not answered, and
         * holding the whole result list for it would make search feel worse
         * for the sake of results the user can still get by searching again.
         */
        const val SOURCE_SEARCH_TIMEOUT_MS = 4000L

        /** Enough to be worth scrolling, short enough not to bury YouTube's own rows. */
        const val SOURCE_SEARCH_LIMIT = 12

        /**
         * What a page with an empty listing says.
         *
         * Named because it is a state one can be got *out* of, not just a
         * message: an own playlist with nothing in it lands here, and adding the
         * first track to it has to be able to tell "this page is empty" apart
         * from "this page failed to load" — see [appendToOpenPlaylist].
         */

        /**
         * What a downloaded playlist's page says once the files under it are
         * gone.
         *
         * A record here outlives the folder it names — the user is expected to
         * manage Downloads with a file manager — so this is a state its page has
         * to be able to reach, not an error. Named because three places say it:
         * the page, its refresh, and the long-press menu that queues it without
         * opening it.
         */

        fun browseTypeOf(browseId: String, fallback: BrowseType = BrowseType.OTHER): BrowseType = when {
            // Built for playlists, but an album downloaded whole opens through
            // the same prefix, and its page should read as the album it is.
            browseId.startsWith(Downloads.PLAYLIST_PREFIX) ->
                Downloads.recordIdOf(browseId)
                    ?.let { Downloads.collections.value[it] }
                    ?.takeIf { !it.playlist }
                    ?.let { BrowseType.ALBUM }
                    ?: BrowseType.PLAYLIST
            browseId.startsWith(LocalGroups.PREFIX) -> LocalGroups.typeOf(browseId) ?: fallback
            browseId.startsWith("MPSP") || browseId.startsWith("rss:") -> BrowseType.PODCAST
            browseId.startsWith("UC") -> BrowseType.ARTIST
            browseId.startsWith("MPREb") || browseId.startsWith("VLOLAK") || browseId.startsWith("OLAK") -> BrowseType.ALBUM
            browseId.startsWith("VL") || browseId.startsWith("PL") -> BrowseType.PLAYLIST
            else -> fallback
        }
    }

    /**
     * A remote file library behind a `local:` page: how to list it and what
     * an empty listing says. One entry per library keeps the detail loader,
     * the refresher and the queue collector from each repeating the switch —
     * a third library adds one line here and nothing anywhere else.
     */
    private data class RemoteLibrary(
        val emptyRes: Int,
        val songs: suspend () -> List<Song>,
    )

    private fun remoteLibrary(browseId: String): RemoteLibrary? = when (browseId) {
        com.music.noevx.data.webdav.WebDavConfig.BROWSE_ID ->
            RemoteLibrary(
                R.string.webdav_empty,
                com.music.noevx.data.webdav.WebDavRepository::getSongs,
            )
        com.music.noevx.data.smb.SmbConfig.BROWSE_ID ->
            RemoteLibrary(
                R.string.smb_empty,
                com.music.noevx.data.smb.SmbRepository::getSongs,
            )
        else -> null
    }

    private suspend fun remoteSongsState(remote: RemoteLibrary): UiState<List<Song>> =
        com.music.noevx.data.remote.RemoteListing.state(runCatching { remote.songs() }, text(remote.emptyRes))

    /**
     * Re-reads an open remote-library page after its server settings change.
     * A no-op when the page isn't open — the next visit lists fresh anyway.
     */
    private fun reloadRemoteDetail(browseId: String) {
        if (_detailStack.value.any { page -> page.browseId == browseId }) {
            reloadLocalDetail(browseId)
        }
    }

    fun openDetail(
        browseId: String,
        title: String,
        subtitle: String = "",
        thumbnailUrl: String? = null,
        type: BrowseType = BrowseType.OTHER,
    ) {
        // A fast double tap used to push two identical loading pages and launch
        // two identical browse requests. Besides wasting the connection, both
        // completions then raced to update every matching browse id in the
        // stack. The page is pushed synchronously, so this closes that window
        // without suppressing a deliberate revisit after the first page loads.
        if (_detailStack.value.lastOrNull()?.let {
                it.browseId == browseId && it.songs is UiState.Loading
            } == true
        ) return
        if (browseId.startsWith(SPOTIFY_PAGE_PREFIX)) {
            openSpotifyPage(browseId, title, subtitle, thumbnailUrl)
            return
        }
        val resolved = browseTypeOf(browseId, type)
        _detailStack.value += DetailPage(
            browseId = browseId,
            title = title,
            subtitle = subtitle,
            thumbnailUrl = thumbnailUrl,
            songs = UiState.Loading,
            type = resolved,
        )
        viewModelScope.launch {
            var sections = emptyList<HomeShelf>()
            // Callers that open an artist from a track — the player, the
            // long-press menu — only have that track's cover art and its full
            // credit ("A, B & C") to hand, so the page swaps in the artist's
            // own picture and name once they arrive.
            var artwork: String? = null
            var name: String? = null
            /**
             * The credit line, when the page had to supply its own.
             *
             * Only a link tapped outside the app arrives with neither — see
             * [com.music.noevx.playback.MusicLink]. Every other caller was
             * looking at a card that already said this.
             */
            var credit: String? = null
            /** Set when the track list carries on past its first response. */
            var more: String? = null
            /** Tracks YouTube offers to round the playlist out — see [DetailPage.suggestedSongs]. */
            var suggested: List<Song> = emptyList()
            /** Whether this release is already saved — see [DetailPage.library]. */
            var library: LibraryState? = null
            /** YouTube's own "About" blurb — see [DetailPage.description]. */
            var description: String? = null
            /** Artist header stats — see [DetailPage.subscriberCountText]. */
            var subscriberCountText: String? = null
            var monthlyListenerCount: String? = null
            /** Whether this artist is subscribed to — see [DetailPage.subscription]. */
            var subscription: SubscriptionState? = null
            val localPlaylist = com.music.noevx.data.spotify.LocalPlaylistStore.getPlaylist(browseId)
            val remote = remoteLibrary(browseId)
            // A release downloaded whole and opened by its YouTube id — the
            // Playlists shelf, a search hit — used to wait on the network for
            // tracks already on the device, and showed an error with no
            // connection at all. Its downloaded copy goes up first; the
            // online listing replaces it if and when that arrives.
            val onDevice = if (localPlaylist == null && remote == null && !browseId.startsWith("local:")) {
                downloadedCopyOf(browseId)
            } else {
                emptyList()
            }
            if (onDevice.isNotEmpty()) {
                _detailStack.value = _detailStack.value.map {
                    if (it.browseId == browseId && it.songs is UiState.Loading) it.copy(songs = UiState.Success(onDevice)) else it
                }
            }
            if (localPlaylist != null) {
                name = localPlaylist.title
                credit = getApplication<Application>().getString(R.string.local_playlist_subtitle, localPlaylist.songs.size)
                artwork = localPlaylist.songs.firstOrNull { !it.thumbnailUrl.isNullOrBlank() }?.thumbnailUrl
            }
            val local = localPageState(browseId)
            val state = when {
                local != null -> local
                resolved == BrowseType.ARTIST -> {
                    YtMusicRepository.artistPage(browseId).fold(
                        onSuccess = { page ->
                            sections = page.sections
                            artwork = page.thumbnailUrl
                            name = page.name
                            description = page.description
                            subscriberCountText = page.subscriberCountText
                            monthlyListenerCount = page.monthlyListenerCount
                            subscription = page.subscription
                            if (page.songs.isEmpty()) {
                                UiState.Error(text(R.string.no_tracks_here))
                            } else {
                                UiState.Success(page.songs.withArtwork(thumbnailUrl ?: artwork))
                            }
                        },
                        onFailure = { UiState.Error(it.friendly()) },
                    )
                }
                else -> {
                    YtMusicRepository.browseSongs(browseId).fold(
                        onSuccess = { page ->
                            // Free here — the page that returned these rows is
                            // the one thing that states who made the playlist,
                            // so its own menu never has to go and ask. Recorded
                            // even when the listing came back empty.
                            page.owned?.let { setPlaylistOwned(browseId, it) }
                            // Only for the caller that had nothing: a card's own
                            // title is what the user just tapped, and must not
                            // be swapped for the header's wording underneath them.
                            page.header?.let { header ->
                                if (title.isBlank()) name = header.title
                                // Album cards often only carry the artist, while
                                // the page header also carries the release year.
                                // Prefer that richer line so the year appears
                                // directly below the artist on the album page.
                                if (resolved == BrowseType.ALBUM && header.subtitle.isNotBlank()) {
                                    credit = header.subtitle
                                } else if (subtitle.isBlank()) {
                                    credit = header.subtitle
                                }
                                if (thumbnailUrl == null) artwork = header.thumbnailUrl
                            }
                            description = page.description
                            if (page.songs.isEmpty()) {
                                UiState.Error(text(R.string.no_tracks_here))
                            } else {
                                more = page.continuation
                                suggested = page.suggested.withArtwork(thumbnailUrl ?: artwork)
                                library = page.library
                                UiState.Success(page.songs.withArtwork(thumbnailUrl ?: artwork))
                            }
                        },
                        onFailure = { UiState.Error(it.friendly()) },
                    )
                }
            }
            // Update by id — the user may have pushed another page meanwhile.
            // A page showing its downloaded copy takes only a real listing: a
            // failed or empty fetch leaves the downloaded tracks up.
            _detailStack.value = _detailStack.value.map {
                if (it.browseId == browseId &&
                    (it.songs is UiState.Loading || (onDevice.isNotEmpty() && state is UiState.Success))
                ) {
                    it.copy(
                        songs = state,
                        sections = sections,
                        thumbnailUrl = artwork ?: it.thumbnailUrl,
                        title = name ?: it.title,
                        subtitle = credit ?: it.subtitle,
                        suggestedSongs = suggested,
                        continuation = more,
                        library = library,
                        description = description,
                        subscriberCountText = subscriberCountText,
                        monthlyListenerCount = monthlyListenerCount,
                        subscription = subscription,
                    )
                } else {
                    it
                }
            }
            // Only once the first page is on screen: [fillIn] appends to it,
            // and has nothing to append to before this.
            more?.let { fillIn(browseId, it, thumbnailUrl ?: artwork) }
        }
    }

    /**
     * A Spotify playlist opened as an ordinary playlist page.
     *
     * Spotify's rows go up as soon as they are read, each marked as still
     * waiting on its YouTube Music version (see [isMatchPending]); the matches
     * then arrive in order and swap the rows in place, so the page is usable
     * before the last song has been found.
     */
    private fun openSpotifyPage(browseId: String, title: String, subtitle: String, thumbnailUrl: String?) {
        _detailStack.value += DetailPage(
            browseId = browseId,
            title = title,
            subtitle = subtitle,
            thumbnailUrl = thumbnailUrl,
            songs = UiState.Loading,
            type = BrowseType.PLAYLIST,
        )
        viewModelScope.launch {
            val playlistId = browseId.removePrefix(SPOTIFY_PAGE_PREFIX)
            fun open() = _detailStack.value.any { it.browseId == browseId }
            fun setSongs(songs: UiState<List<Song>>) {
                _detailStack.value = _detailStack.value.map {
                    if (it.browseId == browseId) it.copy(songs = songs) else it
                }
            }
            // The list only had a thumbnail; the full-size cover replaces it
            // once this page has asked for it.
            launch {
                val cover = runCatching { SpotifyLibrary.cover(playlistId) }.getOrNull() ?: return@launch
                _detailStack.value = _detailStack.value.map {
                    if (it.browseId == browseId) it.copy(thumbnailUrl = cover) else it
                }
            }
            val tracks = runCatching {
                SpotifyLibrary.tracks(playlistId) { soFar ->
                    setSongs(UiState.Success(soFar.map { it.asPendingSong() }))
                }
            }.getOrElse {
                setSongs(UiState.Error(it.message ?: text(R.string.failed)))
                return@launch
            }
            if (tracks.isEmpty()) {
                setSongs(UiState.Error(text(R.string.spotify_empty_tracks)))
                return@launch
            }
            val gate = Semaphore(SPOTIFY_MATCH_PARALLELISM)
            coroutineScope {
                tracks.forEachIndexed { index, track ->
                    launch {
                        gate.withPermit {
                            if (!open()) return@withPermit
                            val match = runCatching { SpotifyImporter.matchTrack(track) }.getOrNull()
                            val found = match?.copy(thumbnailUrl = match.thumbnailUrl ?: track.imageUrl)
                                ?: track.asPendingSong().let {
                                    it.copy(videoId = SPOTIFY_MISSING_PREFIX + track.id)
                                }
                            _detailStack.value = _detailStack.value.map { page ->
                                val list = (page.songs as? UiState.Success<List<Song>>)?.data
                                if (page.browseId == browseId && list != null && index < list.size) {
                                    page.copy(songs = UiState.Success(list.toMutableList().also { it[index] = found }))
                                } else page
                            }
                        }
                    }
                }
            }
        }
    }

    private fun SpotifyTrack.asPendingSong() = Song(
        videoId = SPOTIFY_PENDING_PREFIX + id,
        title = title,
        artist = artist,
        thumbnailUrl = imageUrl,
        durationText = durationMs.takeIf { it > 0 }?.let { ms ->
            "%d:%02d".format(ms / 60000, ms / 1000 % 60)
        },
        albumName = album,
    )

    /**
     * Pushes one album, playlist or artist out of a device folder as a page of
     * its own, with the rows the folder already had in hand — so it opens on
     * its tracks rather than on a skeleton while the folder is read again.
     * [reloadLocalDetail] keeps it current from there, like any `local:` page.
     */
    fun openLocalGroup(group: LocalGroup) {
        if (_detailStack.value.lastOrNull()?.browseId == group.browseId) return
        _detailStack.value += DetailPage(
            browseId = group.browseId,
            title = group.title,
            subtitle = group.subtitle,
            thumbnailUrl = group.thumbnailUrl,
            songs = if (group.songs.isEmpty()) UiState.Error(text(R.string.no_tracks_here)) else UiState.Success(group.songs),
            type = group.type,
        )
    }

    fun reloadLocalDetail(browseId: String) {
        viewModelScope.launch {
            val state = localPageState(browseId) ?: return@launch
            _detailStack.value = _detailStack.value.map {
                if (it.browseId == browseId) {
                    it.copy(songs = state)
                } else it
            }
        }
    }

    /**
     * The listing behind a page whose tracks come from this device or a file
     * server rather than YouTube — a device folder, a release downloaded whole,
     * a playlist in the app's own store, a remote library, or one album or
     * artist grouped out of a folder — or null for every other page.
     *
     * The one place each of those is read, so opening a page, refreshing it
     * and queueing it from a menu can't disagree about what is on it.
     */
    private suspend fun localPageState(browseId: String): UiState<List<Song>>? {
        val context = getApplication<Application>()
        fun nonEmpty(songs: List<Song>, empty: () -> String): UiState<List<Song>> =
            if (songs.isEmpty()) UiState.Error(empty()) else UiState.Success(songs)

        com.music.noevx.data.spotify.LocalPlaylistStore.getPlaylist(browseId)?.let { playlist ->
            return nonEmpty(playlist.songs) { text(R.string.spotify_import_empty_playlist) }
        }
        remoteLibrary(browseId)?.let { return remoteSongsState(it) }
        LocalGroups.folderOf(browseId)?.let { folderId ->
            // Read off a fresh listing of the folder it came from: a grouping
            // has nothing of its own to read, and whatever the folder says
            // when it can't be listed is what this page says too.
            return when (val folder = localPageState(folderId)) {
                is UiState.Success -> nonEmpty(LocalGroups.songsOf(browseId, folder.data)) { text(R.string.no_tracks_here) }
                null -> UiState.Error(text(R.string.no_tracks_here))
                else -> folder
            }
        }
        return when {
            Downloads.recordIdOf(browseId) != null ->
                nonEmpty(downloadedPlaylist(browseId)) { text(R.string.downloaded_playlist_empty) }
            browseId == "local:downloads" ->
                nonEmpty(Downloads.getDownloadedSongs(context)) { text(R.string.no_downloaded_tracks) }
            browseId == CACHE_FOLDER_BROWSE_ID -> cachedSongsState()
            browseId == "local:all" -> if (!LocalMediaRepository.hasStoragePermission(context)) {
                UiState.Error(text(R.string.storage_required_read))
            } else {
                nonEmpty(LocalMediaRepository.getLocalMusic(context)) { text(R.string.no_local_audio_found) }
            }
            else -> null
        }
    }

    /**
     * The tracks of the downloaded playlist [browseId] names that are still on
     * disk, in the order the playlist had.
     *
     * The download record already names those files, so opening this page must
     * not scan every unrelated download first. [Downloads.getCollectionSongs]
     * verifies only this collection and still collapses aliases that point to
     * the same saved file.
     *
     * Empty is the honest answer for a record whose files have all been deleted
     * from under it, and callers turn that into an empty-state message rather than
     * into a blank page.
     */
    private suspend fun downloadedPlaylist(browseId: String): List<Song> {
        val id = Downloads.recordIdOf(browseId) ?: return emptyList()
        return Downloads.getCollectionSongs(getApplication(), id)
    }

    /**
     * The downloaded copy of the release YouTube calls [browseId], if there
     * is one. A playlist is filed under whichever id it was downloaded from,
     * which may or may not carry the `VL` its page id does.
     */
    private suspend fun downloadedCopyOf(browseId: String): List<Song> {
        val bare = browseId.removePrefix("VL")
        val id = Downloads.collections.value.keys.firstOrNull { it.removePrefix("VL") == bare } ?: return emptyList()
        return Downloads.getCollectionSongs(getApplication(), id)
    }

    /**
     * The Cached songs folder: the YouTube and JioSaavn tracks the song cache
     * is holding, most recently played first. See [AudioCache.cachedSongs].
     */
    private suspend fun cachedSongsState(): UiState<List<Song>> {
        val songs = AudioCache.cachedSongs().map { it.song }
        return if (songs.isEmpty()) UiState.Error(text(R.string.cached_songs_empty)) else UiState.Success(songs)
    }

    /**
     * Follows a detail page's continuations in the background, appending each
     * page to what is already being read.
     *
     * A playlist of a few hundred tracks is several round trips, and taking
     * them before showing anything meant a spinner for all of them. Growing
     * the list underneath the reader is also what makes it safe to keep
     * following continuations however deep the playlist runs — nobody is
     * waiting on the last one — so a playlist past YouTube's ~1000-track,
     * ten-page shelf still loads to the end instead of stopping there.
     *
     * Stops the moment the page leaves the stack: there is no one to append
     * for. A page that adds nothing new (below) is the other exit, for a feed
     * that loops back on itself instead of running dry.
     */
    private fun fillIn(browseId: String, token: String, artworkFallback: String?) {
        fillInJobs[browseId]?.cancel()
        fillInJobs[browseId] = viewModelScope.launch {
            // Publish and draw the first response before spending the shared
            // connection on page two. On a long playlist the continuation can
            // otherwise start in the same main-loop turn as the state update,
            // making a ready first screen feel as if it were still loading.
            delay(150)
            var next: String? = token
            while (next != null) {
                val fetched = YtMusicRepository.moreSongs(next).getOrNull() ?: return@launch
                // Repository calls may finish after cancellation. Do not let
                // an in-flight UI page append after the playback service has
                // taken the continuation over.
                currentCoroutineContext().ensureActive()
                // The same page can be on the stack twice (opened again from
                // inside itself). One walk per browseId grows every copy; a
                // second walk replaces the first, so each copy merges by key
                // and only takes a token from a page that taught it something.
                val stack = _detailStack.value
                if (stack.none { it.browseId == browseId }) return@launch
                var progressed = false
                val updated = stack.map { current ->
                    if (current.browseId != browseId) return@map current
                    val existing = (current.songs as? UiState.Success)?.data ?: return@map current
                    val known = existing.mapTo(HashSet()) { it.contextEntryKey() }
                    val added = fetched.songs
                        .filter { known.add(it.contextEntryKey()) }
                        .withArtwork(artworkFallback)
                    val knownVideoIds = (existing + added).mapTo(HashSet()) { it.videoId }
                    // Suggestions can arrive on a later page than the real
                    // tracks, once the playlist's own continuation runs dry —
                    // see parsePlaylistShelf — so they're tracked separately
                    // rather than folded into [known].
                    val knownSuggested = current.suggestedSongs.mapTo(HashSet()) { it.videoId }
                    val addedSuggested = fetched.suggested
                        .filter { it.videoId !in knownVideoIds && knownSuggested.add(it.videoId) }
                        .withArtwork(artworkFallback)
                    if (added.isEmpty() && addedSuggested.isEmpty()) return@map current
                    progressed = true
                    current.copy(
                        songs = UiState.Success(existing + added),
                        suggestedSongs = current.suggestedSongs + addedSuggested,
                        continuation = fetched.continuation,
                    )
                }
                // A page with nothing new for any copy means the feed has looped
                // back rather than run dry with a token still attached.
                if (!progressed) return@launch
                _detailStack.value = updated
                next = fetched.continuation
            }
        }.also { job ->
            job.invokeOnCompletion {
                if (fillInJobs[browseId] === job) fillInJobs.remove(browseId)
            }
        }
    }

    /**
     * Applies the service-owned canonical context to its matching open page.
     *
     * The service only materialises a small queue window, while its registry
     * keeps the complete canonical list. Mirroring that registry here avoids a
     * page that appears to stop growing as soon as playback starts.
     */
    private fun applyBoundedContextSnapshot(snapshot: BoundedContextRequests.Snapshot) {
        val browseId = snapshot.request.source.id ?: return
        val stack = _detailStack.value
        val index = stack.indexOfLast { it.browseId == browseId }
        if (index < 0) return
        val page = stack[index]
        if (page.type != BrowseType.ALBUM && page.type != BrowseType.PLAYLIST) return
        // Exactly one loader walks the continuation. While the service owns
        // it the page's own fill-in stops; when the service gives up (or never
        // took it — a party, a Cast race) the page resumes from the newest token.
        if (snapshot.serviceOwned) {
            if (snapshot.continuationToken != null) fillInJobs.remove(browseId)?.cancel()
        } else if (snapshot.released && snapshot.continuationToken != null &&
            fillInJobs[browseId]?.isActive != true
        ) {
            fillIn(browseId, snapshot.continuationToken, page.thumbnailUrl)
        }
        val existing = (page.songs as? UiState.Success)?.data ?: return
        val known = existing.mapTo(HashSet()) { it.contextEntryKey() }
        val added = snapshot.songs
            .filter { known.add(it.contextEntryKey()) }
            .withArtwork(page.thumbnailUrl)
        // Never move the page's token backwards: a page whose own fill-in is
        // ahead of the service would otherwise hand a later tap a token for
        // songs it already has, which the registry rejects as a duplicate page.
        val continuation = if (snapshot.songs.size >= existing.size) snapshot.continuationToken else page.continuation
        if (added.isEmpty() && page.continuation == continuation) return
        _detailStack.value = stack.toMutableList().also {
            it[index] = page.copy(
                songs = UiState.Success(existing + added),
                continuation = continuation,
            )
        }
    }

    /**
     * Returns the newest page snapshot for a bounded playback handoff. The
     * page's own fill-in keeps running until the service reports that it has
     * taken the continuation over (see [applyBoundedContextSnapshot]); the
     * tap may yet go down another path, and cancelling here left the page
     * permanently cut short whenever it did.
     */
    fun takePlaybackContext(browseId: String): DetailPage? {
        val stack = _detailStack.value
        val index = stack.indexOfLast { it.browseId == browseId }
        if (index < 0) return null
        val mirrored = BoundedContextRequests.snapshot.value
            ?.takeIf { it.request.source.id == browseId }
        if (mirrored != null) {
            applyBoundedContextSnapshot(mirrored)
            return _detailStack.value.getOrNull(index)
        }
        return stack[index]
    }

    /**
     * An album's track listing doesn't repeat the cover on every row — the
     * page carries it once — so rows arrive with no artwork and stay blank
     * through to the queue and the notification. Fall back to the page's.
     */
    private fun List<Song>.withArtwork(fallback: String?): List<Song> {
        if (fallback == null) return this
        return map { if (it.thumbnailUrl == null) it.copy(thumbnailUrl = fallback) else it }
    }

    /**
     * Home and Explore cards don't say what they point at, and an artist
     * fetched as an album only yields the five songs on its landing page.
     * YouTube's browse ids are prefixed by kind, so use that.
     *
     * Public because the long-press menus ask the same question of a card
     * before offering to queue what is behind it — an artist is not a running
     * order, so it gets no queue actions.
     */
    fun browseTypeOf(browseId: String, fallback: BrowseType = BrowseType.OTHER): BrowseType =
        Companion.browseTypeOf(browseId, fallback)

    /**
     * Every track behind an album or playlist, handed to [onResult] once it is
     * all in.
     *
     * What a long-press on a card is acting on. A card has nothing but a browse
     * id — its page was never opened, so there is no track list anywhere to
     * read — and "add this album to the queue" means the whole album, so this
     * follows continuations to the end rather than taking the first page.
     *
     * Runs in [viewModelScope], not the caller's: the sheet the tap came from
     * closes immediately, and a three-hundred-track playlist must not be
     * abandoned halfway because of it.
     */
    fun collectSongs(
        browseId: String,
        artworkFallback: String? = null,
        onResult: (Result<List<Song>>) -> Unit,
    ) {
        viewModelScope.launch {
            val result = when (val local = localPageState(browseId)) {
                is UiState.Success -> Result.success(local.data)
                is UiState.Error -> Result.failure(IllegalStateException(local.message))
                UiState.Loading -> Result.failure(IllegalStateException(text(R.string.no_tracks_here)))
                null -> YtMusicRepository.allSongs(browseId)
            }
            onResult(result.map { it.withArtwork(artworkFallback) })
        }
    }

    /** Pops one page; returns false when there was nothing to pop. */
    fun closeDetail(): Boolean {
        val stack = _detailStack.value
        if (stack.isEmpty()) return false
        _detailStack.value = stack.dropLast(1)
        return true
    }

    /**
     * Loads the channel list, unless it is already in hand.
     *
     * @param force refetch even if it is — after a switch, since the list
     *   itself reports which channel is active.
     */
    fun loadChannels(force: Boolean = false) {
        if (!_signedIn.value) return
        if (_channelsLoading.value) return
        if (!force && _channels.value.isNotEmpty()) return
        viewModelScope.launch {
            _channelsLoading.value = true
            YtMusicRepository.accountChannels()
                .onSuccess {
                    _channels.value = it
                    persistDetectedProfiles(it)
                }
            _channelsLoading.value = false
        }
    }

    /**
     * Acts as [channel] from here on.
     *
     * Everything already on screen belongs to the channel being left — its
     * library, its hearts, its playlists — so the switch clears them and
     * refetches rather than letting the new identity's pages arrive one at a
     * time on top of the old one's.
     */
    fun selectChannel(channel: AccountChannel) {
        val accountId = _activeAccountId.value ?: return
        val profile = YouTubeProfile(
            profileId = profileId(channel.pageId, channel.dataSyncId, channel.name),
            name = channel.name, handle = channel.subtitle, avatar = channel.thumbnailUrl,
            pageId = channel.pageId, dataSyncId = channel.dataSyncId,
            isBrandAccount = channel.pageId != null,
        )
        selectProfile(accountId, profile.profileId, profile)
    }

    /**
     * A session lifted out of the in-app browser — a fresh sign-in, or the same
     * login now pointed at a different channel.
     *
     * One path for both because they differ in exactly one thing: whether the
     * cookie is new. What follows — adopt the identity the captured page
     * reported, remember it, and refetch everything that belongs to a listener
     * — is the same work either way.
     */
    fun onWebSession(
        session: CapturedSession,
        mode: WebSessionMode,
        onComplete: (Boolean) -> Unit = {},
    ) {
        if (!session.loggedIn) {
            onComplete(false)
            return
        }
        val oldAccountId = _activeAccountId.value
        val oldProfileId = _activeProfileId.value
        viewModelScope.launch {
            // Validate the exact cookie/profile pair before writing any of it.
            // The old implementation persisted first and unconditionally set
            // signedIn=true; a half-finished channel chooser therefore became
            // a durable broken "Personal" account.
            Innertube.cookie = session.cookie
            Innertube.adoptSessionScope(
                pageId = session.pageId,
                dataSyncId = session.dataSyncId,
                authUser = session.authUser,
                visitorData = session.visitorData,
                clientVersion = session.clientVersion,
                loggedIn = true,
            )
            Innertube.selectChannel(session.pageId, session.dataSyncId, session.authUser)

            val account = withTimeoutOrNull(20_000L) {
                var result = YtMusicRepository.account()
                if (result.isFailure) {
                    delay(750L)
                    result = YtMusicRepository.account()
                }
                result.getOrNull()
            }
            if (account == null) {
                restoreActiveSession(oldAccountId, oldProfileId)
                onComplete(false)
                return@launch
            }

            // A channel switch is another identity under the same Google
            // login, never a new Google account. For a fresh sign-in, matching
            // a non-empty email upgrades the existing entry instead of adding
            // a duplicate after cookies rotate.
            val accountId = when (mode) {
                WebSessionMode.SWITCH_CHANNEL -> oldAccountId
                WebSessionMode.SIGN_IN -> authStore.sessions.firstOrNull {
                    account.email.isNotBlank() && it.email.equals(account.email, ignoreCase = true)
                }?.accountId ?: sessionId(session.cookie, null)
            }
            if (accountId == null) {
                restoreActiveSession(oldAccountId, oldProfileId)
                onComplete(false)
                return@launch
            }
            val previous = authStore.sessions.firstOrNull { it.accountId == accountId }
            val selectedProfileId = profileId(session.pageId, session.dataSyncId, account.name)
            val profile = YouTubeProfile(
                profileId = selectedProfileId,
                name = account.name,
                handle = account.email,
                avatar = account.thumbnailUrl,
                pageId = session.pageId,
                dataSyncId = session.dataSyncId,
                authUser = session.authUser,
                isBrandAccount = session.pageId != null,
            )
            val hasRealIdentity = profile.pageId != null || profile.dataSyncId != null
            val profiles = previous?.profiles.orEmpty().filterNot { known ->
                known.profileId == profile.profileId ||
                    (hasRealIdentity && known.profileId.startsWith("profile:"))
            } + profile
            val stored = GoogleAccountSession(
                accountId = accountId,
                cookie = session.cookie,
                name = account.name,
                email = account.email,
                profiles = profiles,
                activeProfileId = profile.profileId,
            )

            val wasSignedIn = _signedIn.value
            if (wasSignedIn) cacheCurrentListener()
            authStore.upsertSession(stored)
            authStore.cookie = session.cookie // legacy compatibility only
            _googleAccounts.value = authStore.sessions
            _activeAccountId.value = accountId
            _activeProfileId.value = profile.profileId
            _selectedChannelKey.value = profile.profileId
            _selectedChannelName.value = account.name
            _account.value = account
            _channels.value = emptyList()
            _signedIn.value = true

            // Every resolver verdict and personalised page belongs to the
            // identity that was active before validation succeeded.
            StreamResolver.onSessionChanged()
            if (wasSignedIn) clearListenerState()
            reloadForAccount()
            loadChannels(force = true)
            onComplete(true)
        }
    }

    /** Put request signing back exactly as it was after a rejected candidate. */
    private fun restoreActiveSession(accountId: String?, selectedProfileId: String?) {
        val account = authStore.sessions.firstOrNull { it.accountId == accountId }
        val profile = account?.profiles?.firstOrNull { it.profileId == selectedProfileId }
        Innertube.cookie = account?.cookie
        Innertube.selectChannel(profile?.pageId, profile?.dataSyncId, profile?.authUser)
    }

    /** Selects an identity without ever allowing a response to replace it. */
    fun selectProfile(accountId: String, selectedProfileId: String, supplied: YouTubeProfile? = null) {
        val source = _googleAccounts.value.firstOrNull { it.accountId == accountId } ?: return
        val profile = supplied ?: source.profiles.firstOrNull { it.profileId == selectedProfileId } ?: return
        if (accountId == _activeAccountId.value && profile.profileId == _activeProfileId.value) return
        cacheCurrentListener()
        val index = source.profiles.indexOfFirst { it.profileId == profile.profileId }
        val updatedProfiles = if (index >= 0) {
            source.profiles.toMutableList().apply { set(index, profile) }
        } else {
            source.profiles + profile
        }
        val updated = source.copy(
            profiles = updatedProfiles,
            activeProfileId = profile.profileId,
        )
        authStore.upsertSession(updated)
        authStore.select(accountId, profile.profileId)
        _googleAccounts.value = authStore.sessions
        _activeAccountId.value = accountId
        _activeProfileId.value = profile.profileId
        authStore.cookie = updated.cookie
        Innertube.cookie = updated.cookie
        Innertube.selectChannel(profile.pageId, profile.dataSyncId, profile.authUser)
        _selectedChannelKey.value = profile.profileId
        _selectedChannelName.value = profile.name
        StreamResolver.onSessionChanged()
        clearListenerState(restoreCached = true)
        reloadForAccount()
    }

    /** Returns false at an edge, allowing the avatar to play its elastic cue. */
    fun stepProfile(forward: Boolean): Boolean {
        val target = adjacentProfile(_googleAccounts.value, _activeAccountId.value, _activeProfileId.value, forward)
            ?: return false
        selectProfile(target.first, target.second)
        return true
    }

    fun removeAccount(accountId: String) {
        val fallback = authStore.removeAccount(accountId)
        _googleAccounts.value = authStore.sessions
        if (fallback == null) { signOut(); return }
        selectProfile(fallback.accountId, fallback.activeProfileId ?: fallback.profiles.firstOrNull()?.profileId ?: return)
    }

    private fun persistDetectedProfiles(channels: List<AccountChannel>) {
        val accountId = _activeAccountId.value ?: return
        val current = authStore.sessions.firstOrNull { it.accountId == accountId } ?: return
        val detected = channels.map { channel -> YouTubeProfile(
            profileId(channel.pageId, channel.dataSyncId, channel.name), channel.name, channel.subtitle,
            channel.thumbnailUrl, channel.pageId, channel.dataSyncId,
            isBrandAccount = channel.pageId != null,
        ) }
        // A profile captured before its channel existed carries a provisional,
        // name-hash id (see profileId()) rather than the pageId/dataSyncId Google
        // reports here once the channel is live. Once Google actually reports a
        // channel, that placeholder is stale — it would have been listed here
        // too if it still lacked real ids — and it's dropped rather than kept
        // alongside the identity it was standing in for. An empty response
        // (channel not created yet, or a transient miss) must never drop it.
        val stalePlaceholder = if (detected.isEmpty()) emptySet() else current.profiles
            .filter { it.profileId.startsWith("profile:") }
            .map { it.profileId }
            .toSet()
        // Keep the captured active identity if Google's endpoint temporarily
        // omits it; an empty/partial response must never erase a selection.
        val profiles = (current.profiles.filter { known ->
            known.profileId !in stalePlaceholder && detected.none { it.profileId == known.profileId }
        } + detected)
        val selected = when {
            current.activeProfileId != null && current.activeProfileId !in stalePlaceholder -> current.activeProfileId
            current.activeProfileId in stalePlaceholder -> detected.singleOrNull()?.profileId
            else -> null
        } ?: profiles.firstOrNull()?.profileId
        authStore.upsertSession(current.copy(profiles = profiles, activeProfileId = selected), activate = false)
        _googleAccounts.value = authStore.sessions
    }

    /**
     * Drops everything on screen that belongs to the identity being left.
     *
     * The hearts, the playlists and the library are all answers to "who is
     * asking", so keeping them across a switch shows the new channel the old
     * one's music until each page happens to be refetched.
     */
    private fun cacheCurrentListener() {
        val key = listenerKey() ?: return
        listenerCache[key] = ListenerSnapshot(
            _account.value, _library.value, _history.value, _playlists.value, _playlistOwned.value,
        )
    }

    private fun listenerKey(): String? = _activeAccountId.value?.let { accountId ->
        _activeProfileId.value?.let { profileId -> "$accountId:$profileId" }
    }

    private fun clearListenerState(restoreCached: Boolean = false) {
        _account.value = null
        likedSyncJob?.cancel()
        LikeState.clear()
        _playlistsLoading.value = false
        _playlists.value = emptyList()
        _playlistOwned.value = emptyMap()
        ownershipInFlight.clear()
        _songMenu.value = null
        _library.value = UiState.Loading
        _history.value = UiState.Loading
        if (restoreCached) listenerCache[listenerKey()]?.let { cached ->
            _account.value = cached.account
            _library.value = cached.library
            _history.value = cached.history
            _playlists.value = cached.playlists
            _playlistOwned.value = cached.owned
        }
    }

    /**
     * Everything that is "the signed-in listener's", refetched.
     *
     * The scope comes first, and inside one coroutine rather than beside them:
     * which channel the session acts as decides what "the library" and "the
     * history" even refer to, so loading them first and scoping second shows
     * the listener the wrong account's music and then silently disagrees with
     * itself.
     */
    private fun reloadForAccount() {
        viewModelScope.launch {
            Innertube.ensureSessionScope()
            loadHome()
            loadLibrary()
            loadAccount()
            loadPlaylists()
        }
    }

    fun signOut() {
        // In a multi-account install, sign out removes only the current Google
        // session and restores another one. A legacy single-account install
        // retains the familiar full sign-out behaviour.
        val current = _activeAccountId.value
        if (current != null && authStore.sessions.size > 1) {
            removeAccount(current)
            return
        }
        authStore.signOut()
        Innertube.cookie = null
        // The mirror image: verdicts reached with a session in hand say nothing
        // about what an anonymous walk will be told, and the clients stood down
        // for refusing the session deserve a fresh hearing without it.
        StreamResolver.onSessionChanged()
        _signedIn.value = false
        _account.value = null
        Innertube.selectChannel(null, null)
        _channels.value = emptyList()
        _selectedChannelKey.value = null
        _selectedChannelName.value = null
        _googleAccounts.value = emptyList()
        _activeAccountId.value = null
        _activeProfileId.value = null
        _library.value = UiState.Loading
        // Ratings and playlists belong to the account that just left; keeping
        // them would show the next signed-in user someone else's hearts.
        likedSyncJob?.cancel()
        LikeState.clear()
        _playlists.value = emptyList()
        _playlistOwned.value = emptyMap()
        ownershipInFlight.clear()
        _songMenu.value = null
        loadHome()
    }

    // Never the raw exception: a 404 browse body is JSON, not a sentence
    // for the listener. Every failure lands on a human string.
    private fun Throwable.friendly(): String = when {
        message?.contains("resolve host", true) == true ||
            message?.contains("Unable to resolve", true) == true -> text(R.string.no_internet_connection)
        message?.contains("timeout", true) == true -> text(R.string.connection_timeout)
        message?.contains("401") == true || message?.contains("403") == true ->
            text(R.string.youtube_request_rejected)
        message?.contains("404") == true ||
            message?.contains("not found", true) == true ||
            message?.contains("NOT_FOUND") == true -> text(R.string.podcasts_unavailable)
        else -> text(R.string.something_went_wrong)
    }

    private fun text(id: Int): String = getApplication<Application>().getString(id)
}

