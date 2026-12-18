package com.music.noevx.ui.screens

import com.music.noevx.ui.icons.SfIcons

import com.music.noevx.R

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.music.noevx.data.model.HistoryDay
import com.music.noevx.data.model.Song
import com.music.noevx.data.model.UiState
import com.music.noevx.data.model.durationMillis
import com.music.noevx.data.model.formatDurationMs
import com.music.noevx.data.model.playingRowMatcher
import com.music.noevx.ui.components.DETAIL_PAGE_INSET
import com.music.noevx.ui.components.MessageState
import com.music.noevx.ui.components.PlayingAccent
import com.music.noevx.ui.components.SongRow
import com.music.noevx.ui.components.songListSkeleton
import kotlinx.coroutines.launch

/**
 * What the account has been listening to, most recent first, grouped by
 * day under the feed's own date headings — Mochy's HistoryScreen, read in
 * this app's materials.
 *
 * The dates come from the history feed's shelves, not from a clock: each
 * shelf is titled with its day in the account's language, and a track
 * played on two days stays under both. A feed that comes back ungrouped
 * renders as one unlabelled day rather than failing.
 *
 * A Mochy-style detail page now, not a bare list: the title, the stats,
 * a Play pill with round Shuffle and Search buttons, and a search field
 * above the rows — the same header [SectionDetailScreen] has, minus the
 * creator row (this page is the account's own history) and the Featured
 * Artist row (Mochy excludes it for history too).
 *
 * Tapping a row plays it with the rest of the visible history behind it,
 * so the list doubles as a queue that has already been approved once.
 * That is the useful reading of a history: not a receipt, but everything
 * worth playing again.
 */
@Composable
fun HistoryScreen(
    groupsState: UiState<List<HistoryDay>>,
    listState: LazyListState,
    onSongClick: (List<Song>, Int) -> Unit,
    onSongLongPress: (Song) -> Unit,
    onSongSwipe: (Song) -> Unit,
    onRetry: () -> Unit,
    contentPadding: PaddingValues,
    currentSong: Song? = null,
    isPlaying: Boolean = false,
    /** "N lagu • total durasi" (kosong = tanpa stats). */
    stats: String = "",
    onPlay: () -> Unit = {},
    onShuffle: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val groups = (groupsState as? UiState.Success)?.data.orEmpty()
    // The whole history in the order it's shown, which is what a tap plays from.
    val allSongs = remember(groups) { groups.flatMap { it.songs } }
    val visibleGroups = remember(groups, query) {
        val q = query.trim()
        if (q.isEmpty()) groups else groups.mapNotNull { day ->
            val filtered = day.songs.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.artist.contains(q, ignoreCase = true)
            }
            if (filtered.isEmpty()) null else HistoryDay(day.label, filtered)
        }
    }
    val visibleFlat = remember(visibleGroups) { visibleGroups.flatMap { it.songs } }
    // The footer's total is only honest when every row states a runtime.
    val totalDurationText = remember(allSongs) {
        if (allSongs.isNotEmpty() && allSongs.all { it.durationMillis() > 0 }) {
            formatDurationMs(allSongs.sumOf { it.durationMillis() })
        } else null
    }
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        when (groupsState) {
            is UiState.Loading -> songListSkeleton(count = 10, keyPrefix = "skeleton:history")

            is UiState.Error -> item(key = "history:message") {
                MessageState(
                    message = groupsState.message,
                    actionLabel = stringResource(R.string.try_again),
                    onAction = onRetry,
                )
            }

            is UiState.Success -> {
                val isCurrentRow = playingRowMatcher(visibleFlat, currentSong)
                item(key = "history:header") {
                    Column(Modifier.padding(horizontal = DETAIL_PAGE_INSET)) {
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.history),
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                        )
                        if (stats.isNotBlank()) {
                            Text(
                                text = stats,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        if (visibleFlat.isNotEmpty()) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                SectionPillButton(
                                    filled = true,
                                    icon = SfIcons.Play,
                                    label = stringResource(R.string.play),
                                    onClick = onPlay,
                                    modifier = Modifier.weight(1f),
                                )
                                SectionRoundButton(
                                    icon = SfIcons.Shuffle,
                                    description = stringResource(R.string.shuffle),
                                    onClick = onShuffle,
                                )
                                SectionRoundButton(
                                    icon = SfIcons.Search,
                                    description = stringResource(R.string.search),
                                    onClick = {
                                        scope.launch {
                                            listState.scrollToItem(0)
                                            focusRequester.requestFocus()
                                        }
                                    },
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                        }
                        TextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = {
                                Text(
                                    text = stringResource(
                                        R.string.search_in_section,
                                        stringResource(R.string.history),
                                    ),
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = SfIcons.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
                if (visibleFlat.isEmpty() && query.isNotBlank()) {
                    item(key = "history:no_results") {
                        Text(
                            text = stringResource(R.string.no_results),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = DETAIL_PAGE_INSET, vertical = 24.dp),
                        )
                    }
                }
                // A tap plays from the visible list, so the index is into
                // the flattened groups — the running offset is the group's
                // start inside that list.
                var offset = 0
                visibleGroups.forEach { day ->
                    val groupLabel = day.label
                    if (groupLabel != null) {
                        item(key = "history:header:$groupLabel") {
                            Text(
                                text = groupLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = DETAIL_PAGE_INSET,
                                        vertical = 8.dp,
                                    ),
                            )
                        }
                    }
                    val groupOffset = offset
                    offset += day.songs.size
                    day.songs.forEachIndexed { indexInGroup, song ->
                        val flatIndex = groupOffset + indexInGroup
                        item(key = "history:${song.videoId}:$flatIndex") {
                            SongRow(
                                song = song,
                                onClick = { onSongClick(visibleFlat, flatIndex) },
                                onLongPress = { onSongLongPress(song) },
                                onMore = { onSongLongPress(song) },
                                onSwipeToQueue = { onSongSwipe(song) },
                                isCurrent = isCurrentRow(song),
                                isPlaying = isCurrentRow(song) && isPlaying,
                                searchPlayingStyle = true,
                                showDuration = true,
                                // Same row treatment as the other detail
                                // pages: the gap fix, and the playing row
                                // marked by the teal title alone, no tinted
                                // background.
                                showActiveBackground = false,
                                activeTint = PlayingAccent,
                                modifier = Modifier.padding(horizontal = DETAIL_PAGE_INSET),
                            )
                        }
                    }
                }
                if (query.isBlank() && visibleFlat.isNotEmpty()) {
                    item(key = "history:end_of_line") {
                        DetailEndOfLine(
                            songCount = visibleFlat.size,
                            totalDurationText = totalDurationText,
                            modifier = Modifier.padding(top = 18.dp, bottom = 24.dp),
                        )
                    }
                }
            }
        }
    }
}
