package com.music.noevx.ui.screens

import com.music.noevx.ui.icons.SfIcons

import com.music.noevx.R

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.music.noevx.data.model.Song
import com.music.noevx.data.model.durationMillis
import java.util.Locale
import com.music.noevx.data.model.playingRowMatcher
import com.music.noevx.ui.components.PAGE_GUTTER
import com.music.noevx.ui.components.PlayingAccent
import com.music.noevx.ui.components.ROW_DIVIDER_INSET
import com.music.noevx.ui.components.SongRow

/**
 * The Daily Mix, whole: the same songs the Home card previews, as a list
 * that plays from where it is tapped. (Your Mix has no page of its own —
 * it lives on Home as a collage section.)
 *
 * The header is PixelMusic's Daily Mix page read in this app's materials:
 * the first two covers large and overlapping — a circle and a tilted
 * card — the name under them with the mix's count and total length, and
 * wide Play/Shuffle pills, because a mix is a playlist in everything but
 * persistence, and a playlist page that can't be played whole is a list
 * of suggestions rather than the thing itself. The list below is
 * [HistoryScreen]'s shape on purpose: rows the listener already knows how
 * to read, with the mix behind the tapped one as its queue.
 */
@Composable
fun MixScreen(
    title: String,
    songs: List<Song>,
    listState: LazyListState,
    onSongClick: (List<Song>, Int) -> Unit,
    onSongLongPress: (Song) -> Unit,
    onSongSwipe: (Song) -> Unit,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    contentPadding: PaddingValues,
    currentSong: Song? = null,
    isPlaying: Boolean = false,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        item(key = "mix:header") {
            Column(Modifier.padding(horizontal = PAGE_GUTTER)) {
                if (songs.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    DailyMixArtwork(
                        first = songs[0],
                        second = songs.getOrNull(1),
                        onCoverClick = { index -> onSongClick(songs, index) },
                    )
                    Spacer(Modifier.height(22.dp))
                } else {
                    Spacer(Modifier.height(8.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    // The mix's length is summed here from the songs
                    // themselves — each carries its duration as text, and
                    // [durationMillis] is the one parser for that shape.
                    text = stringResource(
                        R.string.mix_songs_duration_info,
                        songs.size,
                        formatMixDuration(songs.sumOf { it.durationMillis() }),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    MixPillButton(
                        filled = true,
                        icon = SfIcons.Play,
                        label = stringResource(R.string.play),
                        onClick = onPlay,
                        modifier = Modifier.weight(1f),
                    )
                    MixPillButton(
                        filled = false,
                        icon = SfIcons.Shuffle,
                        label = stringResource(R.string.shuffle),
                        onClick = onShuffle,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
        }
        val isCurrentRow = playingRowMatcher(songs, currentSong)
        items(
            count = songs.size,
            key = { index -> "${songs[index].videoId}:$index" },
        ) { index ->
            val song = songs[index]
            SongRow(
                song = song,
                onClick = { onSongClick(songs, index) },
                onLongPress = { onSongLongPress(song) },
                onSwipeToQueue = { onSongSwipe(song) },
                isCurrent = isCurrentRow(song),
                isPlaying = isCurrentRow(song) && isPlaying,
                searchPlayingStyle = true,
                activeTint = PlayingAccent,
            )
            if (index < songs.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = ROW_DIVIDER_INSET),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )
            }
        }
    }
}

/**
 * The header's artwork: the mix's first cover as a large circle left of
 * centre, the second as a large rounded card tilted over its right edge —
 * PixelMusic's Daily Mix composition, two shapes and no more. A tap on a
 * cover is a tap on its row below: the mix starts from that song.
 */
@Composable
private fun DailyMixArtwork(
    first: Song,
    second: Song?,
    onCoverClick: (Int) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 18.dp)
                .size(180.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { onCoverClick(0) },
        ) {
            AsyncImage(
                model = first.thumbnailUrl,
                contentDescription = first.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (second != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = (-10).dp)
                    .rotate(9f)
                    .size(172.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onCoverClick(1) },
            ) {
                AsyncImage(
                    model = second.thumbnailUrl,
                    contentDescription = second.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

/** One of the header's wide pills: the filled Play, the tonal Shuffle. */
@Composable
private fun MixPillButton(
    filled: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val content = if (filled) Color(0xFF1A2B28) else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (filled) PlayingAccent else MaterialTheme.colorScheme.surfaceContainerHigh,
            )
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = content,
        )
    }
}

/**
 * A mix's total length, shaped like a track's own duration — `M:SS`
 * under an hour, `H:MM` past it: at mix length the seconds stop being
 * information anyone reads.
 */
private fun formatMixDuration(totalMs: Long): String {
    val totalSeconds = totalMs / 1000
    val hours = totalSeconds / 3600
    return if (hours > 0) {
        "%d:%02d".format(Locale.ROOT, hours, (totalSeconds % 3600) / 60)
    } else {
        "%d:%02d".format(Locale.ROOT, totalSeconds / 60, totalSeconds % 60)
    }
}
