package com.music.noevx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.music.noevx.R
import com.music.noevx.data.model.PodcastEpisode
import com.music.noevx.data.model.PodcastShow
import com.music.noevx.data.model.PodcastSource
import com.music.noevx.data.model.Song
import com.music.noevx.data.model.isPodcastEpisode
import com.music.noevx.data.model.podcastYouTubeVideoId
import com.music.noevx.data.podcast.PodcastResume
import com.music.noevx.data.podcast.PodcastStore
import com.music.noevx.data.settings.AppSettings
import com.music.noevx.ui.components.DETAIL_PAGE_INSET
import com.music.noevx.ui.components.LIBRARY_GRID_SPACING
import com.music.noevx.ui.components.MessageState
import com.music.noevx.ui.components.PAGE_GUTTER
import com.music.noevx.ui.components.PullToRefresh
import com.music.noevx.ui.components.ROW_DIVIDER_INSET
import com.music.noevx.ui.components.SongRow
import com.music.noevx.ui.components.SongRowSkeleton
import com.music.noevx.ui.components.libraryGrid
import com.music.noevx.ui.components.thumbnailBorder
import com.music.noevx.ui.icons.NoevxIcons
import com.music.noevx.ui.icons.SfIcons
import com.music.noevx.playback.PlaybackPosition
import com.music.noevx.ui.podcast.PodcastViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The Podcast tab: its own screen, two sources, one player.
 *
 * Discovery only — searching lives in the Search tab, where Podcast and
 * Episode are filters beside Songs and Albums. YouTube shelves come
 * first, RSS picks after, and either source failing leaves the other
 * (or its cache) standing with a plain-language note.
 */
/** One podcast shelf opened as a full grid page, like a Library shelf. */
data class PodcastShelfGrid(val title: String, val shows: List<PodcastShow>)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PodcastScreen(
    state: PodcastViewModel.HomeState,
    currentSongId: String?,
    isPlaying: Boolean,
    topPadding: androidx.compose.ui.unit.Dp,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onOpenShow: (PodcastShow) -> Unit,
    onPlayEpisodes: (List<PodcastEpisode>, Int, PodcastShow?) -> Unit,
    onPlayResume: (PodcastResume) -> Unit,
    onShowAllShelf: (PodcastShelfGrid) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier,
) {
    val pullState = rememberPullToRefreshState()
    PullToRefresh(
        refreshing = state.refreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = modifier,
    ) {
        when {
            state.loading -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = topPadding + 4.dp, bottom = bottomPadding),
            ) {
                item(key = "podcast:header") { PodcastHeader() }
                item(key = "podcast:loading-grid") { ShowGridSkeleton() }
                item(key = "podcast:loading-episodes") {
                    SectionHeader(stringResource(R.string.podcast_episodes))
                }
                items(4) { SongRowSkeleton(it) }
            }
            state.failed -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = topPadding + 4.dp, bottom = bottomPadding),
            ) {
                item(key = "podcast:header") { PodcastHeader() }
                item {
                    MessageState(
                        message = stringResource(R.string.podcast_load_failed),
                        actionLabel = stringResource(R.string.podcast_retry),
                        onAction = onRetry,
                    )
                }
            }
            else -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = topPadding + 4.dp, bottom = bottomPadding),
            ) {
                item(key = "podcast:header") { PodcastHeader() }
                if (state.resumes.isNotEmpty()) {
                    item(key = "podcast:continue-title") {
                        SectionHeader(
                            stringResource(R.string.podcast_continue_listening),
                        )
                    }
                    itemsIndexed(
                        state.resumes,
                        key = { _, resume -> "podcast:resume:${resume.episode.id}" },
                    ) { index, resume ->
                        ResumeRow(resume) { onPlayResume(resume) }
                        Spacer(
                            Modifier.height(
                                if (index == state.resumes.lastIndex) 26.dp else 10.dp,
                            ),
                        )
                    }
                }
                if (state.youTubeStale) {
                    item(key = "podcast:yt-stale") {
                        StaleNote(stringResource(R.string.podcast_youtube_stale))
                    }
                }
                if (state.youTubeFailed) {
                    item(key = "podcast:yt-failed") {
                        FailureNote(state.diagnostics)
                    }
                }
                if (state.youTubeLoading && state.youTubeShelves.isEmpty()) {
                    item(key = "podcast:yt-loading") {
                        StaleNote(stringResource(R.string.podcast_youtube_loading))
                    }
                    item(key = "podcast:yt-loading-grid") { ShowGridSkeleton() }
                }
                state.youTubeShelves.forEach { shelf ->
                    if (shelf.shows.isNotEmpty()) {
                        val key = "shelf:${shelf.title}"
                        item(key = "podcast:$key") {
                            Column(Modifier.padding(bottom = 26.dp)) {
                                SectionHeader(
                                    title = shelf.title,
                                    onShowAll = if (shelf.shows.size > 6) {
                                        {
                                            onShowAllShelf(
                                                PodcastShelfGrid(shelf.title, shelf.shows),
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                )
                                ShowGrid(
                                    shows = shelf.shows.take(6),
                                    onOpenShow = onOpenShow,
                                )
                            }
                        }
                    }
                    if (shelf.episodes.isNotEmpty()) {
                        item(key = "podcast:epshelf:${shelf.title}") {
                            SectionHeader(shelf.title)
                        }
                        itemsIndexed(
                            shelf.episodes.take(5),
                            key = { _, episode -> "podcast:ep:${episode.id}" },
                        ) { index, episode ->
                            EpisodeRow(
                                episode = episode,
                                isCurrent = episode.id == currentSongId,
                                isPlaying = isPlaying && episode.id == currentSongId,
                                onClick = {
                                    onPlayEpisodes(shelf.episodes, index, null)
                                },
                            )
                        }
                        item(key = "podcast:epshelf-end:${shelf.title}") {
                            Spacer(Modifier.height(26.dp))
                        }
                    }
                }
                if (state.rssShows.isNotEmpty()) {
                    item(key = "podcast:rss") {
                        val rssTitle = stringResource(R.string.podcast_rss_picks)
                        Column(Modifier.padding(bottom = 26.dp)) {
                            SectionHeader(
                                title = rssTitle,
                                onShowAll = if (state.rssShows.size > 6) {
                                    {
                                        onShowAllShelf(
                                            PodcastShelfGrid(rssTitle, state.rssShows),
                                        )
                                    }
                                } else {
                                    null
                                },
                            )
                            if (state.rssStale) {
                                StaleNote(stringResource(R.string.podcast_rss_stale))
                            }
                            ShowGrid(
                                shows = state.rssShows.take(6),
                                onOpenShow = onOpenShow,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PodcastHeader() {
    Column(
        modifier = Modifier.padding(
            start = PAGE_GUTTER,
            end = PAGE_GUTTER,
            top = 8.dp,
            bottom = 8.dp,
        ),
    ) {
        Text(
            text = stringResource(R.string.podcasts),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.podcast_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Show preview grid at the shared [libraryGrid] width — three columns on a
 * phone, more on a wide screen — the same spec the Library grid page uses.
 * The caller decides how many shows are shown; "Lihat semua" opens the
 * whole shelf as [PodcastGridPage] instead of expanding in place.
 */
@Composable
private fun ShowGrid(shows: List<PodcastShow>, onOpenShow: (PodcastShow) -> Unit) {
    BoxWithConstraints(
        modifier = Modifier.padding(horizontal = PAGE_GUTTER),
    ) {
        val columns = libraryGrid(maxWidth).columns
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            shows.chunked(columns).forEach { rowShows ->
                Row(horizontalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING)) {
                    rowShows.forEach { show ->
                        ShowGridCard(
                            show = show,
                            modifier = Modifier.weight(1f),
                        ) { onOpenShow(show) }
                    }
                    repeat(columns - rowShows.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/**
 * Everything a podcast shelf's "Lihat semua" opens onto — the same cards at
 * the same [libraryGrid] width as [LibraryGridPage], run down the screen.
 * Back is the caller's, exactly as the Library grid's is.
 */
@Composable
fun PodcastGridPage(
    shelf: PodcastShelfGrid,
    gridState: LazyGridState,
    topPadding: androidx.compose.ui.unit.Dp,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onOpenShow: (PodcastShow) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val grid = libraryGrid(maxWidth - PAGE_GUTTER * 2)
        LazyVerticalGrid(
            columns = GridCells.Fixed(grid.columns),
            state = gridState,
            contentPadding = PaddingValues(top = topPadding, bottom = bottomPadding),
            horizontalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(horizontal = PAGE_GUTTER),
        ) {
            gridItems(shelf.shows, key = { it.id }) { show ->
                ShowGridCard(show = show, modifier = Modifier.fillMaxWidth()) {
                    onOpenShow(show)
                }
            }
        }
    }
}

/** Loading placeholder in the show grid's own shape, not song rows. */
@Composable
private fun ShowGridSkeleton() {
    BoxWithConstraints(
        modifier = Modifier.padding(horizontal = PAGE_GUTTER),
    ) {
        val columns = libraryGrid(maxWidth).columns
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            repeat(2) {
                Row(horizontalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING)) {
                    repeat(columns) {
                        Column(Modifier.weight(1f)) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                            )
                            Spacer(Modifier.height(10.dp))
                            Box(
                                Modifier
                                    .fillMaxWidth(0.85f)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                            )
                            Spacer(Modifier.height(6.dp))
                            Box(
                                Modifier
                                    .fillMaxWidth(0.55f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

/**
 * One show: big cover, source mark, play latest, episodes newest first.
 * A sleeping RSS feed says so honestly, with its last episode's date.
 */
@Composable
fun PodcastDetailScreen(
    state: PodcastViewModel.DetailState,
    currentSongId: String?,
    isPlaying: Boolean,
    topPadding: androidx.compose.ui.unit.Dp,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onPlayEpisodes: (List<PodcastEpisode>, Int, PodcastShow?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val show = state.show
    val listState = rememberLazyListState()
    LaunchedEffect(listState, state.episodes.size) {
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= info.totalItemsCount - 6
        }.collect { nearEnd -> if (nearEnd) onLoadMore() }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = topPadding, bottom = bottomPadding),
        ) {
            item(key = "podcast:detail:header") {
                Column(
                    modifier = Modifier.padding(horizontal = DETAIL_PAGE_INSET),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AsyncImage(
                        model = show.artworkUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = show.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (show.artist.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = show.artist,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    SourceChip(show.source)
                    val total = state.totalEpisodes ?: show.episodeCount
                    if (total != null && total > 0) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.podcast_episode_count, total),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (show.isSleeping(System.currentTimeMillis())) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = stringResource(
                                R.string.podcast_sleeping,
                                formatDate(show.lastEpisodeAtMs),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (state.episodes.isNotEmpty()) {
                                onPlayEpisodes(state.episodes, 0, show)
                            }
                        },
                        enabled = state.episodes.isNotEmpty(),
                    ) {
                        Icon(
                            imageVector = NoevxIcons.Play,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.podcast_play_latest))
                    }
                    Spacer(Modifier.height(16.dp))
                    SpeedSelector()
                    Spacer(Modifier.height(8.dp))
                }
            }
            when {
                state.loading -> items(6) { SongRowSkeleton(it) }
                state.failed -> item(key = "podcast:detail:failed") {
                    MessageState(
                        message = stringResource(R.string.podcast_show_failed),
                        actionLabel = stringResource(R.string.podcast_retry),
                        onAction = onRetry,
                    )
                }
                else -> {
                    item(key = "podcast:detail:episodes-title") {
                        SectionHeader(stringResource(R.string.podcast_episodes))
                    }
                    itemsIndexed(
                        state.episodes,
                        key = { _, episode -> "podcast:detail:ep:${episode.id}" },
                    ) { index, episode ->
                        EpisodeRow(
                            episode = episode,
                            isCurrent = episode.id == currentSongId,
                            isPlaying = isPlaying && episode.id == currentSongId,
                            onClick = { onPlayEpisodes(state.episodes, index, show) },
                        )
                        if (index < state.episodes.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = ROW_DIVIDER_INSET),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outline,
                            )
                        }
                    }
                    if (state.loadingMore) {
                        items(3) { SongRowSkeleton(it) }
                    }
                }
            }
        }
    }
}

/** Playback speed, shared with the player through [AppSettings]. */
@Composable
fun PodcastSpeedSelector(modifier: Modifier = Modifier) = SpeedSelector(modifier)

@Composable
private fun SpeedSelector(modifier: Modifier = Modifier) {
    val speed by AppSettings.playbackSpeed.collectAsState()
    val options = listOf(1.0f, 1.25f, 1.5f, 1.75f, 2.0f)
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.podcast_speed),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        SegmentedControl(
            options = options.map { value ->
                if (value == 1.0f) "1×" else "${value}×".replace(".0", "")
            },
            selectedIndex = options.indexOfFirst { kotlin.math.abs(it - speed) < 0.01f }
                .coerceAtLeast(0),
            onSelect = { AppSettings.setPlaybackSpeed(options[it]) },
        )
    }
}

/**
 * Writes the current episode's position to the resume store as it plays,
 * so Lanjut dengar and a later tap on the same episode pick up where the
 * listener left off — across queue changes, not just app restarts.
 */
@Composable
fun PodcastResumeTracker(
    song: Song?,
    position: PlaybackPosition,
    durationMs: Long,
    show: PodcastShow?,
) {
    // Read here, low in the tree, so the ticking playhead invalidates
    // only this tracker — see PlaybackPosition.
    val positionMs = position.positionMs
    var lastSavedBucket by remember { mutableLongStateOf(-1L) }
    val episodeId = song?.videoId
    LaunchedEffect(episodeId, positionMs / 5_000L) {
        val current = song ?: return@LaunchedEffect
        if (!current.isPodcastEpisode) return@LaunchedEffect
        val bucket = positionMs / 5_000L
        if (bucket == lastSavedBucket) return@LaunchedEffect
        lastSavedBucket = bucket
        val episode = PodcastEpisode(
            id = current.videoId,
            title = current.title,
            showId = current.playbackSourceId.orEmpty(),
            showTitle = current.artist,
            source = if (current.localUri != null) PodcastSource.RSS else PodcastSource.YOUTUBE,
            artworkUrl = current.thumbnailUrl,
            videoId = current.podcastYouTubeVideoId,
            audioUrl = current.localUri,
            durationText = current.durationText,
        )
        PodcastStore.saveResume(episode, show, positionMs, durationMs)
    }
}

@Composable
private fun FailureNote(
    diagnostics: List<com.music.noevx.data.model.PodcastStageDiagnostic>,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .padding(horizontal = PAGE_GUTTER, vertical = 4.dp)
            .clickable { expanded = !expanded },
    ) {
        Text(
            text = stringResource(R.string.podcast_youtube_failed) +
                " " + stringResource(R.string.podcast_diagnostics_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (expanded) {
            diagnostics.forEach { d ->
                Text(
                    text = buildString {
                        append(d.stage)
                        append(if (d.ok) " ok " else " gagal ")
                        append(d.durationMs)
                        append("ms ")
                        d.rawShelfCount?.let { append("rak mentah $it ") }
                        append(d.detail)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StaleNote(message: String) {
    Text(
        text = message,
        modifier = Modifier.padding(horizontal = PAGE_GUTTER, vertical = 4.dp),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ShowGridCard(
    show: PodcastShow,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(modifier = modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .thumbnailBorder(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            AsyncImage(
                model = show.artworkUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = show.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (show.artist.isNotBlank()) {
            Text(
                text = show.artist,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (show.isSleeping(System.currentTimeMillis())) {
            Text(
                text = stringResource(
                    R.string.podcast_last_episode,
                    formatDate(show.lastEpisodeAtMs),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** One resume as a compact full-width row, not a poster card. */
@Composable
private fun ResumeRow(resume: PodcastResume, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = resume.episode.artworkUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = resume.episode.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val minutesLeft = if (resume.durationMs > resume.positionMs) {
                ((resume.durationMs - resume.positionMs) / 60_000L)
                    .toInt().coerceAtLeast(1)
            } else {
                null
            }
            Text(
                text = listOfNotNull(
                    resume.episode.showTitle.takeIf { it.isNotBlank() },
                    minutesLeft?.let {
                        stringResource(R.string.podcast_minutes_left, it)
                    },
                ).joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (resume.durationMs > 0) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = {
                        (resume.positionMs.toFloat() / resume.durationMs)
                            .coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(50)),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = NoevxIcons.Play,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun EpisodeRow(
    episode: PodcastEpisode,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = PAGE_GUTTER, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(128.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            AsyncImage(
                model = episode.artworkUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            episode.durationText?.takeIf { it.isNotBlank() }?.let { duration ->
                Text(
                    text = duration,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.82f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
            if (isCurrent) {
                Icon(
                    imageVector = if (isPlaying) SfIcons.GraphicEq else SfIcons.Play,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(28.dp),
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = episode.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            (episode.publishedText ?: episode.viewsText)?.takeIf { it.isNotBlank() }?.let { published ->
                Text(
                    text = published,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SourceChip(source: PodcastSource) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = stringResource(
                when (source) {
                    PodcastSource.YOUTUBE -> R.string.podcast_source_youtube
                    PodcastSource.RSS -> R.string.podcast_source_rss
                },
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun formatDate(epochMs: Long?): String {
    if (epochMs == null || epochMs <= 0L) return ""
    return SimpleDateFormat("d MMM yyyy", Locale("id", "ID")).format(Date(epochMs))
}
