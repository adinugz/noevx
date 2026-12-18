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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.music.noevx.data.model.ShelfItem
import com.music.noevx.data.model.Song
import com.music.noevx.data.model.durationMillis
import com.music.noevx.data.model.formatDurationMs
import com.music.noevx.ui.components.DETAIL_PAGE_INSET
import com.music.noevx.ui.components.PlayingAccent
import kotlinx.coroutines.launch

/** One artist on a detail page's Featured row: a name and its first cover. */
data class FeaturedArtist(
    val name: String,
    val thumbnailUrl: String?,
    /** The artist's page id when the row that listed them carried one. */
    val artistId: String? = null,
)

/**
 * One home section, whole: the title, the creator, the stats, a Play pill
 * with round Shuffle and Search buttons, a search field, and the full list
 * — no new fetch, everything here is the home data the title was tapped
 * from. Mochy's SectionDetailScreen read in this app's materials: the
 * chevron on a home title opens this page, and a title without a chevron
 * has no page to open. History is the one exception — its title opens the
 * account's full [HistoryScreen] instead.
 *
 * A row plays or opens exactly what the same card on Home does, because
 * the tap is the caller's [onItemClick] with the section's title. Play and
 * Shuffle act on the playable songs only — a section of playlists has
 * none, so the buttons stay hidden there rather than doing nothing.
 * Rows carry "Artist • duration" where the row states a runtime, and a
 * ⋮ that opens the same menu as holding the row. The page ends on an
 * END OF LINE receipt and, where the page has songs, a Featured Artist
 * row — the ten most frequent artists, most frequent first.
 */
@Composable
fun SectionDetailScreen(
    title: String,
    items: List<ShelfItem>,
    playableSongs: List<Song>,
    stats: String,
    listState: LazyListState,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)?,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    contentPadding: PaddingValues,
    currentSong: Song? = null,
    isPlaying: Boolean = false,
    /** The account the section belongs to; null hides the creator row. */
    creatorName: String? = null,
    featuredArtists: List<FeaturedArtist> = emptyList(),
    onFeaturedArtistClick: ((FeaturedArtist) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val visible = remember(items, query) {
        val q = query.trim()
        if (q.isEmpty()) items else items.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.subtitle.contains(q, ignoreCase = true)
        }
    }
    // [playingItemMatcher] is internal to :sharedUi, so the match is
    // inlined here: a row is the current song when it carries its video id.
    val isCurrentItem: (ShelfItem) -> Boolean = { item ->
        item.videoId != null && item.videoId == currentSong?.videoId
    }
    // The footer's total is only honest when every playable song states a
    // runtime — one silent row would understate the whole page.
    val totalDurationText = remember(playableSongs) {
        if (playableSongs.isNotEmpty() && playableSongs.all { it.durationMillis() > 0 }) {
            formatDurationMs(playableSongs.sumOf { it.durationMillis() })
        } else null
    }
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        item(key = "section:header") {
            Column(Modifier.padding(horizontal = DETAIL_PAGE_INSET)) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!creatorName.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 10.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        ) {
                            Text(
                                text = creatorName.first().uppercase(),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = creatorName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (stats.isNotBlank()) {
                    Text(
                        text = stats,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                Spacer(Modifier.height(18.dp))
                if (playableSongs.isNotEmpty()) {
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
                        Text(text = stringResource(R.string.search_in_section, title))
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
        if (visible.isEmpty() && query.isNotBlank()) {
            item(key = "section:no_results") {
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
        itemsIndexed(
            items = visible,
            key = { index, item -> "${item.videoId ?: item.browseId ?: item.title}:$index" },
        ) { index, item ->
            HomeTrackRow(
                thumbnailUrl = item.thumbnailUrl,
                title = item.title,
                subtitle = item.detailSubtitle(),
                isActive = isCurrentItem(item),
                isPlaying = isCurrentItem(item) && isPlaying,
                onClick = { onItemClick(item) },
                onLongClick = onItemLongPress?.let { { it(item) } },
                onMoreClick = onItemLongPress?.let { { it(item) } },
                modifier = Modifier.padding(horizontal = DETAIL_PAGE_INSET, vertical = 4.dp),
            )
        }
        if (query.isBlank() && featuredArtists.isNotEmpty()) {
            item(key = "section:featured") {
                Column(Modifier.padding(top = 18.dp)) {
                    Text(
                        text = stringResource(R.string.section_featured_artist),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = DETAIL_PAGE_INSET),
                    )
                    Spacer(Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = DETAIL_PAGE_INSET),
                        horizontalArrangement = Arrangement.spacedBy(15.dp),
                    ) {
                        items(items = featuredArtists, key = { it.name }) { artist ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(95.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onFeaturedArtistClick?.invoke(artist) },
                            ) {
                                AsyncImage(
                                    model = artist.thumbnailUrl,
                                    contentDescription = artist.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(95.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = artist.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }
        if (query.isBlank() && visible.isNotEmpty()) {
            item(key = "section:end_of_line") {
                DetailEndOfLine(
                    songCount = visible.size,
                    totalDurationText = totalDurationText,
                    modifier = Modifier.padding(top = 18.dp, bottom = 24.dp),
                )
            }
        }
    }
}

/** "Artist • duration" where the row states a runtime, the artist alone otherwise. */
private fun ShelfItem.detailSubtitle(): String {
    val duration = durationText?.takeIf { videoId != null }
    return if (duration != null && subtitle.isNotBlank()) "$subtitle • $duration" else subtitle
}

/** One of the header's wide pills: the filled Play, the tonal Shuffle. */
@Composable
fun SectionPillButton(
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

/** One of the header's round buttons: Shuffle, Search — Mochy's CircleAction. */
@Composable
fun SectionRoundButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp),
        )
    }
}

/**
 * The receipt footer at the bottom of a detail page: how many songs, the
 * END OF LINE mark, and the total runtime where every row states one.
 * The count is the rows actually shown, so a search narrows it — except
 * the footer itself only renders with an empty query.
 */
@Composable
fun DetailEndOfLine(
    songCount: Int,
    totalDurationText: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DETAIL_PAGE_INSET),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
        ) {
            Text(
                text = stringResource(R.string.songs_count, songCount).uppercase(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.section_end_of_line),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
            Text(
                text = totalDurationText?.uppercase().orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
