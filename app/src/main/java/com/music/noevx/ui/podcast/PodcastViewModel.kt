package com.music.noevx.ui.podcast

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.music.noevx.data.YtMusicRepository
import com.music.noevx.data.model.PodcastEpisode
import com.music.noevx.data.model.PodcastShelf
import com.music.noevx.data.model.PodcastStageDiagnostic
import com.music.noevx.data.model.PodcastShow
import com.music.noevx.data.model.PodcastSource
import com.music.noevx.data.podcast.PodcastResume
import com.music.noevx.data.podcast.PodcastStore
import com.music.noevx.data.podcast.RssPodcastRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The Podcast tab's own view model, kept apart from MainViewModel.
 *
 * Two sources, each allowed to fail alone: YouTube shelves (anonymous)
 * and RSS top shows. The last good page of each is cached, so a dead
 * source shows its cache with a plain-language note instead of an empty
 * tab. Detail pages page episodes 30 at a time for RSS and by
 * continuation for YouTube.
 */
class PodcastViewModel : ViewModel() {

    data class HomeState(
        val loading: Boolean = true,
        val refreshing: Boolean = false,
        val youTubeShelves: List<PodcastShelf> = emptyList(),
        val rssShows: List<PodcastShow> = emptyList(),
        val resumes: List<PodcastResume> = emptyList(),
        /** True when YouTube failed and [youTubeShelves] is the cache. */
        val youTubeStale: Boolean = false,
        val youTubeFailed: Boolean = false,
        /** Catalogue fetch in flight with nothing YouTube to paint yet. */
        val youTubeLoading: Boolean = false,
        val rssStale: Boolean = false,
        /** Per-stage catalogue outcomes behind the failure note. */
        val diagnostics: List<PodcastStageDiagnostic> = emptyList(),
        /** Both sources failed with nothing cached to show. */
        val failed: Boolean = false,
    )

    data class DetailState(
        val show: PodcastShow,
        val loading: Boolean = true,
        val episodes: List<PodcastEpisode> = emptyList(),
        val totalEpisodes: Int? = null,
        val loadingMore: Boolean = false,
        val failed: Boolean = false,
    )

    private val _home = MutableStateFlow(HomeState())
    val home: StateFlow<HomeState> = _home.asStateFlow()

    private val _detail = MutableStateFlow<DetailState?>(null)
    val detail: StateFlow<DetailState?> = _detail.asStateFlow()

    private var asked = false
    private var loadJob: Job? = null
    private var detailContinuation: String? = null

    fun init(context: Context) {
        PodcastStore.init(context)
        if (_home.value.resumes.isEmpty()) {
            _home.value = _home.value.copy(resumes = PodcastStore.loadResumes())
        }
    }

    /** First open of the tab: paint cache, then fetch both sources. */
    fun open() {
        refreshResumes()
        if (asked) return
        asked = true
        // Worker shelves are the catalogue now; the old browse cache
        // only paints when no worker page has ever landed.
        val cachedShelves = PodcastStore.loadWorkerShelves()
            ?: PodcastStore.loadYouTubeShelves().orEmpty()
        val cachedRss = PodcastStore.loadRssShows().orEmpty()
        if (cachedShelves.isNotEmpty() || cachedRss.isNotEmpty()) {
            _home.value = _home.value.copy(
                loading = false,
                youTubeShelves = cachedShelves,
                rssShows = cachedRss,
            )
        }
        load()
    }

    /** Pull-refresh always forces a fresh catalogue fetch. */
    fun refresh() {
        if (_home.value.refreshing) return
        _home.value = _home.value.copy(refreshing = true)
        load(force = true)
    }

    fun retry() {
        _home.value = _home.value.copy(loading = true, failed = false)
        load(force = true)
    }

    /**
     * Worker first, everything else behind it.
     *
     * The shared catalogue worker paints the real popular shelves in
     * one small request; RSS runs beside it on its own clock. Browse
     * from the phone (quick/landing) proved dead on device while the
     * worker answers, so it no longer races in parallel — heavy,
     * failing requests contending with the one that works is the alot
     * this replaces. It stays as fallback, in order, only when the
     * worker fails: quick, landing, then the Apple-seeded backup.
     * Cache paints before any of it, so the tab is never melompong
     * while a stage runs, and every stage leaves a diagnostic behind
     * the failure note.
     */
    private fun load(force: Boolean = false) {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _home.value = _home.value.copy(
                failed = false,
                youTubeFailed = false,
                youTubeLoading = _home.value.youTubeShelves.isEmpty(),
                diagnostics = emptyList(),
                resumes = PodcastStore.loadResumes(),
            )
            val diagnostics = mutableListOf<PodcastStageDiagnostic>()
            var freshPainted = false
            var rssDone = false
            var catalogueDone = false

            fun record(list: List<PodcastStageDiagnostic>) {
                diagnostics += list
                _home.value = _home.value.copy(diagnostics = diagnostics.toList())
            }
            fun finishIfDone() {
                if (!catalogueDone || !rssDone) return
                val state = _home.value
                val totalFailure = state.youTubeShelves.isEmpty() &&
                    state.rssShows.isEmpty()
                if (totalFailure) asked = false
                _home.value = state.copy(
                    loading = false,
                    refreshing = false,
                    youTubeLoading = false,
                    youTubeFailed = state.youTubeShelves.isEmpty(),
                    youTubeStale = !freshPainted &&
                        state.youTubeShelves.isNotEmpty(),
                    failed = totalFailure,
                    resumes = PodcastStore.loadResumes(),
                )
            }
            fun paint(shelves: List<PodcastShelf>) {
                if (shelves.isEmpty()) return
                freshPainted = true
                _home.value = _home.value.copy(
                    loading = false,
                    youTubeShelves = shelves,
                    youTubeLoading = false,
                    youTubeStale = false,
                    youTubeFailed = false,
                )
            }

            launch {
                val result = RssPodcastRepository.topShows()
                result.getOrNull()?.takeIf { it.isNotEmpty() }?.let { shows ->
                    PodcastStore.saveRssShows(shows)
                    _home.value = _home.value.copy(
                        loading = false,
                        rssShows = shows,
                        rssStale = false,
                    )
                } ?: run {
                    _home.value = _home.value.copy(
                        rssStale = _home.value.rssShows.isNotEmpty(),
                    )
                }
                rssDone = true
                finishIfDone()
            }
            launch {
                // Daily catalogue: today's worker shelves already on
                // disk are the catalogue; only a new Asia/Jakarta day
                // (or pull-refresh) fetches the worker again.
                val cachedWorker = PodcastStore.loadWorkerShelves()
                if (!force && cachedWorker != null &&
                    PodcastStore.workerCacheFresh()
                ) {
                    paint(cachedWorker)
                    catalogueDone = true
                    finishIfDone()
                    return@launch
                }
                val worker = YtMusicRepository.podcastWorkerCatalogue()
                record(worker.diagnostics)
                if (worker.shelves.isNotEmpty()) {
                    PodcastStore.saveWorkerShelves(worker.shelves)
                    paint(worker.shelves)
                } else {
                    // Fallback chain, only behind a dead worker: the
                    // phone's own browse, then the Apple-seeded backup.
                    val quick = YtMusicRepository.podcastQuickShelf()
                    record(quick.diagnostics)
                    if (quick.shelves.isNotEmpty()) {
                        paint(quick.shelves)
                    } else {
                        val landing = YtMusicRepository.podcastLanding()
                        record(landing.diagnostics)
                        if (landing.shelves.isNotEmpty()) {
                            PodcastStore.saveYouTubeShelves(landing.shelves)
                            paint(landing.shelves)
                        } else {
                            val cachedBackup = PodcastStore.loadBackupShelves()
                            if (cachedBackup != null) {
                                paint(cachedBackup)
                            } else {
                                val backup =
                                    YtMusicRepository.podcastSearchCatalogue()
                                record(backup.diagnostics)
                                PodcastStore.saveBackupShelves(backup.shelves)
                                paint(backup.shelves)
                            }
                        }
                    }
                }
                catalogueDone = true
                finishIfDone()
            }
        }
    }

    fun refreshResumes() {
        _home.value = _home.value.copy(resumes = PodcastStore.loadResumes())
    }

    fun openShow(show: PodcastShow) {
        detailContinuation = null
        _detail.value = DetailState(show = show)
        viewModelScope.launch {
            val result = when (show.source) {
                PodcastSource.YOUTUBE -> YtMusicRepository.podcastShow(show)
                PodcastSource.RSS -> RssPodcastRepository.showPage(show)
            }
            val current = _detail.value ?: return@launch
            if (current.show.id != show.id) return@launch
            result.fold(
                onSuccess = { page ->
                    detailContinuation = page.continuation
                    _detail.value = current.copy(
                        show = page.show,
                        loading = false,
                        episodes = page.episodes,
                        totalEpisodes = page.totalEpisodes,
                        failed = page.episodes.isEmpty(),
                    )
                },
                onFailure = {
                    _detail.value = current.copy(loading = false, failed = true)
                },
            )
        }
    }

    fun loadMoreEpisodes() {
        val current = _detail.value ?: return
        val token = detailContinuation ?: return
        if (current.loadingMore || current.loading) return
        _detail.value = current.copy(loadingMore = true)
        viewModelScope.launch {
            val result = when (current.show.source) {
                PodcastSource.YOUTUBE ->
                    YtMusicRepository.morePodcastShow(current.show, token)
                PodcastSource.RSS -> RssPodcastRepository.showPage(
                    current.show,
                    offset = token.toIntOrNull() ?: current.episodes.size,
                )
            }
            val latest = _detail.value ?: return@launch
            if (latest.show.id != current.show.id) return@launch
            result.fold(
                onSuccess = { page ->
                    detailContinuation = page.continuation
                    _detail.value = latest.copy(
                        loadingMore = false,
                        episodes = (latest.episodes + page.episodes)
                            .distinctBy { it.id },
                        totalEpisodes = page.totalEpisodes ?: latest.totalEpisodes,
                    )
                },
                onFailure = {
                    detailContinuation = null
                    _detail.value = latest.copy(loadingMore = false)
                },
            )
        }
    }

    fun closeShow() {
        detailContinuation = null
        _detail.value = null
        refreshResumes()
    }

    /** The show behind an episode, when the detail page is that show. */
    fun showFor(episode: PodcastEpisode): PodcastShow? =
        _detail.value?.show?.takeIf { it.id == episode.showId }
}
