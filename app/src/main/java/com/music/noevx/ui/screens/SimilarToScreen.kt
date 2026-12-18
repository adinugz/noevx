package com.music.noevx.ui.screens

import com.music.noevx.ui.icons.SfIcons

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.noevx.R
import com.music.noevx.data.model.ShelfItem
import com.music.noevx.data.model.Song
import com.music.noevx.ui.SimilarGroups
import com.music.noevx.ui.components.SongRowSkeleton

/**
 * The "similar to <artist>" page, Mochy-style: a blurred band with the
 * artist's photo and name, a START OF THE LINE divider, then the similar
 * artists, the featured playlists, the featured songs and the newest
 * records. A Daftar Artis card opens here; the artist page itself is one
 * tap away from any similar artist on it.
 *
 * The top bar (title + back) is the shared [FrostedTopBar] above this
 * page, the same as on a detail page — this screen only draws the band
 * and the sections.
 */
@Composable
fun SimilarToScreen(
    artistName: String,
    bannerUrl: String?,
    groups: SimilarGroups?,
    deepLoading: Boolean,
    currentSong: Song?,
    isPlaying: Boolean,
    onArtistClick: (ShelfItem) -> Unit,
    onPlaylistClick: (ShelfItem) -> Unit,
    onAlbumClick: (ShelfItem) -> Unit,
    onSongClick: (Song) -> Unit,
    onSongLongPress: ((Song) -> Unit)? = null,
    listState: LazyListState,
    contentPadding: PaddingValues = PaddingValues(),
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        contentPadding = contentPadding,
        modifier = modifier.fillMaxSize(),
    ) {
        // Band: the artist's photo under the top bar, "similar to" small
        // over the big name, Mochy's 42%-of-screen height.
        item {
            val bandHeight = LocalConfiguration.current.screenHeightDp.dp * 0.42f
            Box(Modifier.fillMaxWidth().height(bandHeight)) {
                AsyncImage(
                    model = bannerUrl,
                    contentDescription = artistName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, MaterialTheme.colorScheme.background),
                            ),
                        ),
                )
                Column(
                    Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.similar_to_small),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            shadow = Shadow(Color.Black.copy(alpha = 0.45f), blurRadius = 8f),
                        ),
                        color = Color.White,
                    )
                    Text(
                        text = artistName,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 44.sp,
                            letterSpacing = (-0.07).em,
                            shadow = Shadow(Color.Black.copy(alpha = 0.45f), blurRadius = 8f),
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        // The receipt divider: START OF THE LINE.
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
            ) {
                Box(Modifier.weight(1f).height(1.dp).background(Color.White.copy(alpha = 0.38f)))
                Text(
                    text = stringResource(R.string.similar_start_of_line),
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 0.35.em,
                    ),
                    color = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
                Box(Modifier.weight(1f).height(1.dp).background(Color.White.copy(alpha = 0.38f)))
            }
        }
        if (groups == null) {
            // The picks seed the groups at once, so this is only the one
            // browse call for the artist's own page.
            items(6) { SongRowSkeleton(index = it) }
            return@LazyColumn
        }
        if (groups.artists.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.similar_artists),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                ) {
                    items(groups.artists, key = { it.browseId ?: it.title }) { artist ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(104.dp)
                                .clickable { onArtistClick(artist) },
                        ) {
                            AsyncImage(
                                model = artist.thumbnailUrl,
                                contentDescription = artist.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(96.dp).clip(CircleShape),
                            )
                            Text(
                                text = artist.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
        }
        if (groups.playlists.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.similar_featured_playlist),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                ) {
                    items(groups.playlists, key = { it.browseId ?: it.title }) { playlist ->
                        Box(
                            Modifier
                                .size(width = 200.dp, height = 245.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onPlaylistClick(playlist) },
                        ) {
                            AsyncImage(
                                model = playlist.thumbnailUrl,
                                contentDescription = playlist.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color.Black.copy(alpha = 0.75f),
                                            ),
                                            startY = 120f,
                                        ),
                                    ),
                            )
                            Column(
                                Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(12.dp),
                            ) {
                                Text(
                                    text = playlist.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = playlist.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = SfIcons.ChevronRight,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.78f),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        if (groups.songs.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.similar_featured_songs),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                )
            }
            item {
                BoxWithConstraints(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    val columnWidth = if (maxWidth * 0.475f >= 320.dp) maxWidth * 0.475f else maxWidth * 0.76f
                    val gridState = rememberLazyGridState()
                    LazyHorizontalGrid(
                        rows = GridCells.Fixed(3),
                        state = gridState,
                        flingBehavior = rememberSnapFlingBehavior(gridState),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(homeRowHeight() * 3 + 12.dp),
                    ) {
                        items(groups.songs, key = { it.videoId }) { song ->
                            HomeTrackRow(
                                thumbnailUrl = song.thumbnailUrl,
                                title = song.title,
                                subtitle = song.artist,
                                isActive = song.videoId == currentSong?.videoId,
                                isPlaying = { song.videoId == currentSong?.videoId && isPlaying },
                                onClick = { onSongClick(song) },
                                onLongClick = { onSongLongPress?.invoke(song) },
                                onMoreClick = null,
                                modifier = Modifier.width(columnWidth),
                            )
                        }
                    }
                }
            }
        }
        if (groups.albums.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.similar_new_releases),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                ) {
                    items(groups.albums, key = { it.browseId ?: it.title }) { album ->
                        Column(
                            modifier = Modifier
                                .width(160.dp)
                                .clickable { onAlbumClick(album) },
                        ) {
                            AsyncImage(
                                model = album.thumbnailUrl,
                                contentDescription = album.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                            Text(
                                text = album.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                            Text(
                                text = album.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
        if (groups.artists.isEmpty() && groups.playlists.isEmpty() &&
            groups.songs.isEmpty() && groups.albums.isEmpty() && !deepLoading
        ) {
            item {
                Text(
                    text = stringResource(R.string.similar_nothing_here),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                )
            }
        }
        if (deepLoading) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}
