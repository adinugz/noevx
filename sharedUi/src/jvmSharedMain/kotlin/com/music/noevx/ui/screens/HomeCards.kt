// HomeCards.kt — Home's cards, rows, section titles, bones and top glow,
// adapted from Mochy Music (GPL-3.0, github.com/realidkroo/mochy-music):
// ui/component/HomeCards.kt, HomeTopGlow.kt and ui/screens/HomeScreen.kt,
// re-read in Noevx's own materials (theme colours, AsyncImage,
// SearchPlayingBars, the sharedUi palette path) and sized to the Figma home
// frames Mochy measures from.
//
// What is deliberately Noevx's own: the 12dp card corner (Mochy's is a 25dp
// user setting), the theme-aware text colours (Mochy hardcodes white), and
// the bones, which reuse Noevx's ShimmerBox sweep instead of Mochy's static
// Bone + wave host. The cover size is fixed at 137dp — Noevx has no
// small-grid setting for Mochy's 104dp compact size to read.

package com.music.noevx.ui.screens

import com.music.noevx.ui.icons.SfIcons

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.music.noevx.data.model.ArtistGroup
import com.music.noevx.data.model.CARD_ART_PX
import com.music.noevx.data.model.CommunityPlaylist
import com.music.noevx.data.model.HomeShelf
import com.music.noevx.data.model.HomeVideo
import com.music.noevx.data.model.ROW_ART_PX
import com.music.noevx.data.model.ShelfItem
import com.music.noevx.data.model.Song
import com.music.noevx.data.model.artworkAt
import com.music.noevx.ui.components.PlayingAccent
import com.music.noevx.ui.components.RowMoreButton
import com.music.noevx.ui.components.SearchPlayingBars
import com.music.noevx.ui.components.ShelfRow
import com.music.noevx.ui.components.ShimmerBox
import com.music.noevx.ui.components.contextClick
import com.music.noevx.ui.components.longPressMenuClickable
import com.music.noevx.ui.components.thumbnailBorder
import com.music.noevx.ui.graphics.ColorUtils
import com.music.noevx.ui.graphics.forPixelAccess
import com.music.noevx.ui.graphics.paletteSwatches
import com.music.noevx.ui.graphics.toImageBitmap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min

// Spacing and type straight from the Figma home frames (13:11 / 14:212).
val HomeContentInset = 36.dp
val HomeCardSpacing = 15.dp
val HomeCardCornerRadius = 12.dp

private val HomeTracking = (-0.06).em

val HomeCardTitleStyle = TextStyle(
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
    lineHeight = 17.sp,
    letterSpacing = (-0.03).em,
)

val HomeCardSubtitleStyle = TextStyle(
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 15.sp,
    letterSpacing = (-0.02).em,
)

val HomeSectionLabelStyle = TextStyle(
    fontWeight = FontWeight.Bold,
    fontSize = 16.sp,
    lineHeight = 19.sp,
    letterSpacing = HomeTracking,
)

private val HomeRankStyle = TextStyle(
    fontWeight = FontWeight.Bold,
    fontSize = 22.sp,
    letterSpacing = HomeTracking,
)

private val HomeRowTitleStyle = HomeCardTitleStyle.copy(fontSize = 15.sp)
private val HomeRowTitleLineHeight = 17.sp

private val HomeVideoTitleStyle = TextStyle(
    fontWeight = FontWeight.SemiBold,
    fontSize = 15.sp,
    lineHeight = 18.sp,
    letterSpacing = (-0.03).em,
)

private val HomeVideoSubtitleStyle = TextStyle(
    fontWeight = FontWeight.Medium,
    fontSize = 13.sp,
    lineHeight = 16.sp,
    letterSpacing = (-0.02).em,
)

val HomeRowHeight = 54.dp

/**
 * A song row's height: [HomeRowHeight], or taller when a big system font size
 * makes the title and artist lines need more room.
 */
@Composable
fun homeRowHeight(): Dp {
    val linesHeight = with(LocalDensity.current) {
        (HomeRowTitleLineHeight.value + HomeCardSubtitleStyle.lineHeight.value).sp.toDp()
    }
    return maxOf(HomeRowHeight, linesHeight + 14.dp)
}

/** Square cover size on Home: the Figma 137dp card. */
fun homeCardSize(): Dp = 137.dp

/**
 * A track-grid column: 76% of the row, or 47.5% once that clears 320dp on a
 * wide screen — so the next column peeks in from the edge either way.
 */
fun homeTrackColumnWidth(available: Dp): Dp =
    if (available * 0.475f >= 320.dp) available * 0.475f else available * 0.76f

/** A video banner: 78% of the row, capped, so the next one peeks in. */
fun homeVideoCardWidth(available: Dp): Dp = minOf(available * 0.78f, 340.dp)

// The Figma "Concert" card (20:195) is 314 x 247 on a 402 wide frame.
const val HomeVideoCardAspect = 314f / 247f

/** The playing bars, read through [isPlaying] so a play/pause only recomposes this. */
@Composable
internal fun HomePlayingIndicator(
    isActive: Boolean,
    isPlaying: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    if (isActive && isPlaying()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            SearchPlayingBars()
        }
    }
}

/**
 * "Recently Played >" style header. The whole line is the tap target when
 * [onClick] is set; [trailing] carries Home's Recents list/grid toggle.
 */
@Composable
fun HomeSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            // The text still starts on the 36dp inset, inside the wider tap area.
            .padding(start = HomeContentInset, end = HomeContentInset, top = 4.dp, bottom = 10.dp),
    ) {
        Column(modifier = Modifier.weight(1f, fill = false)) {
            if (label != null) {
                Text(
                    text = label,
                    style = HomeCardSubtitleStyle,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = title,
                style = HomeSectionLabelStyle,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.69f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (onClick != null) {
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = SfIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(18.dp),
            )
        }
        trailing?.invoke()
    }
}

/** Square (or round, for artists) cover with two lines under it. No outline, on purpose. */
@Composable
fun HomeCoverCard(
    title: String,
    subtitle: String?,
    thumbnailUrl: String?,
    modifier: Modifier = Modifier,
    circular: Boolean = false,
    isActive: Boolean = false,
    isPlaying: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) = HomeCoverCard(
    title, subtitle, thumbnailUrl, modifier, circular, isActive, { isPlaying }, onClick, onLongClick,
)

// isPlaying is read only inside the cover's indicator, so a play or pause
// doesn't recompose every card.
@Composable
fun HomeCoverCard(
    title: String,
    subtitle: String?,
    thumbnailUrl: String?,
    modifier: Modifier = Modifier,
    circular: Boolean = false,
    isActive: Boolean = false,
    isPlaying: () -> Boolean,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val size = homeCardSize()
    val shape = if (circular) CircleShape else RoundedCornerShape(HomeCardCornerRadius)

    // The clickable wraps the whole card — cover, title and name — not
    // the cover alone: a hold lifts a picture of whatever carries
    // longPressMenuClickable (see HeldContextMenu), and BitChord's shelf
    // cards lift the card entire, title and all. On the cover alone the
    // lifted plate was the artwork by itself, saying nothing.
    Column(
        modifier = modifier
            .width(size)
            .then(
                if (onClick != null || onLongClick != null) {
                    Modifier.longPressMenuClickable(
                        onClick = onClick ?: {},
                        onLongClick = onLongClick,
                    )
                } else {
                    Modifier
                },
            )
            .contextClick(onLongClick),
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .thumbnailBorder(shape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = thumbnailUrl.artworkAt(CARD_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            HomePlayingIndicator(isActive = isActive, isPlaying = isPlaying, modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = HomeCardTitleStyle,
            color = if (isActive) PlayingAccent else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.92f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (circular) TextAlign.Center else TextAlign.Start,
            modifier = Modifier.fillMaxWidth(),
        )
        if (!subtitle.isNullOrEmpty()) {
            Text(
                text = localizeCardSubtitle(subtitle),
                style = HomeCardSubtitleStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// Dark at the top where the text sits, clear by the middle so the frame itself shows.
private val HomeVideoScrim = Brush.verticalGradient(
    0f to Color.Black.copy(alpha = 0.62f),
    0.24f to Color.Black.copy(alpha = 0.34f),
    0.52f to Color.Transparent,
)

@Composable
fun HomeVideoCard(
    title: String,
    subtitle: String?,
    videoId: String,
    fallbackThumbnailUrl: String?,
    width: Dp,
    isActive: Boolean,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) = HomeVideoCard(title, subtitle, videoId, fallbackThumbnailUrl, width, isActive, { isPlaying }, modifier)

// isPlaying is read only inside the indicator, same as the cover card.
@Composable
fun HomeVideoCard(
    title: String,
    subtitle: String?,
    videoId: String,
    fallbackThumbnailUrl: String?,
    width: Dp,
    isActive: Boolean,
    isPlaying: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(HomeCardCornerRadius)
    var useFallback by remember(videoId) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .width(width)
            .height(width / HomeVideoCardAspect)
            .clip(shape)
            .thumbnailBorder(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        AsyncImage(
            model = if (useFallback) fallbackThumbnailUrl else "https://i.ytimg.com/vi/$videoId/hq720.jpg",
            contentDescription = null,
            contentScale = ContentScale.Crop,
            onError = { if (!useFallback) useFallback = true },
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HomeVideoScrim),
        )
        HomePlayingIndicator(isActive = isActive, isPlaying = isPlaying, modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.padding(start = 18.dp, top = 16.dp, end = 18.dp)) {
            Text(
                text = title,
                style = HomeVideoTitleStyle,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrEmpty()) {
                Spacer(Modifier.height(5.dp))
                Text(
                    text = subtitle,
                    style = HomeVideoSubtitleStyle,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * The "list" and "Rank" rows: 54dp cover, two lines, a small more button.
 * [rank] adds the big number.
 */
@Composable
fun HomeTrackRow(
    thumbnailUrl: String?,
    title: String,
    subtitle: String?,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    onMoreClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    rank: Int? = null,
) = HomeTrackRow(
    thumbnailUrl, title, subtitle, isActive, { isPlaying }, onClick, onLongClick, onMoreClick,
    modifier, rank,
)

// isPlaying is read only inside the cover's indicator, so a play or pause
// doesn't recompose every row.
@Composable
fun HomeTrackRow(
    thumbnailUrl: String?,
    title: String,
    subtitle: String?,
    isActive: Boolean,
    isPlaying: () -> Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    onMoreClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    rank: Int? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(homeRowHeight())
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongClick)
            .contextClick(onLongClick),
    ) {
        if (rank != null) {
            Text(
                text = rank.toString(),
                style = HomeRankStyle,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                modifier = Modifier.width(37.dp),
            )
        }
        Box(
            modifier = Modifier
                .size(homeRowHeight())
                .clip(RoundedCornerShape(8.dp))
                .thumbnailBorder(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = thumbnailUrl.artworkAt(ROW_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            HomePlayingIndicator(isActive = isActive, isPlaying = isPlaying, modifier = Modifier.fillMaxSize())
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 13.dp),
        ) {
            Text(
                text = title,
                style = HomeRowTitleStyle,
                color = if (isActive) PlayingAccent else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrEmpty()) {
                Text(
                    text = subtitle,
                    style = HomeCardSubtitleStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (onMoreClick != null) {
            RowMoreButton(onClick = onMoreClick)
        }
    }
}

/** The paged "list" and "Rank" sections: columns of three song rows. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun <T> HomeTrackGrid(
    items: List<T>,
    state: LazyGridState,
    rowSpacing: Dp,
    columnWidth: Dp,
    key: (Int, T) -> Any,
    content: @Composable (index: Int, item: T) -> Unit,
) {
    if (items.isEmpty()) return
    val rows = min(3, items.size)
    val snapLayoutInfoProvider = remember(state) {
        SnapLayoutInfoProvider(lazyGridState = state)
    }
    LazyHorizontalGrid(
        state = state,
        rows = GridCells.Fixed(rows),
        flingBehavior = rememberSnapFlingBehavior(snapLayoutInfoProvider),
        contentPadding = PaddingValues(horizontal = HomeContentInset),
        horizontalArrangement = Arrangement.spacedBy(39.dp),
        verticalArrangement = Arrangement.spacedBy(rowSpacing),
        modifier = Modifier
            .fillMaxWidth()
            .height(homeRowHeight() * rows + rowSpacing * (rows - 1)),
    ) {
        itemsIndexed(
            items = items,
            key = key,
            contentType = { _, _ -> "home_track_grid" },
        ) { index, item ->
            Box(modifier = Modifier.width(columnWidth)) {
                content(index, item)
            }
        }
    }
}

/** The feed titles that mark a music-video shelf, in the locales Home already reads. */
private val VIDEO_SHELF_TITLES = setOf(
    "recommended music videos", "video âm nhạc đề xuất", "おすすめのミュージック ビデオ",
    "top music videos", "video âm nhạc hàng đầu", "人気のミュージック ビデオ",
)

private fun HomeShelf.isVideoShelf(): Boolean =
    title.trim().lowercase() in VIDEO_SHELF_TITLES

/**
 * Home's shelf: a [HomeSectionTitle] over a row of [HomeCoverCard]s, or of
 * [HomeVideoCard]s when the feed's shelf is a music-video shelf. The shared
 * [Shelf] keeps serving Explore and Library at their own metrics.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun HomeShelfSection(
    shelf: HomeShelf,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)? = null,
    currentSong: Song? = null,
    isPlaying: () -> Boolean = { false },
    /**
     * The title's destination, Mochy-style: a section with somewhere to go
     * shows the chevron and opens it; null keeps the plain title.
     */
    onTitleClick: (() -> Unit)? = null,
    /**
     * Judul kustom (misalnya header akun "Daftar putar Anda"): kalau diisi,
     * menggantikan [HomeSectionTitle] seutuhnya.
     */
    titleContent: (@Composable () -> Unit)? = null,
    /**
     * One horizontal scroll state per shelf, keyed by shelf title — the
     * caller's map, so a shelf keeps its position across detail
     * round-trips. Null (desktop) keeps the old per-row remembered state.
     */
    shelfStateFor: ((String) -> LazyListState)? = null,
) {
    Column(Modifier.padding(bottom = 26.dp)) {
        if (titleContent != null) {
            titleContent()
        } else {
            HomeSectionTitle(
                title = localizeShelfTitle(shelf.title),
                label = localizeShelfSubtitle(shelf.subtitle).takeIf { it.isNotBlank() },
                onClick = onTitleClick,
            )
        }
        val isCurrentItem = shelf.items.playingItemMatcher(currentSong)
        if (shelf.isVideoShelf()) {
            BoxWithConstraints {
                val cardWidth = homeVideoCardWidth(maxWidth)
                ShelfRow(
                    contentPadding = PaddingValues(horizontal = HomeContentInset),
                    horizontalArrangement = Arrangement.spacedBy(HomeCardSpacing),
                    state = shelfStateFor?.invoke(shelf.title) ?: rememberLazyListState(),
                ) {
                    items(shelf.items) { item ->
                        HomeVideoCard(
                            title = item.title,
                            subtitle = item.subtitle,
                            videoId = item.videoId ?: "",
                            fallbackThumbnailUrl = item.thumbnailUrl,
                            width = cardWidth,
                            isActive = isCurrentItem(item),
                            isPlaying = isPlaying,
                            modifier = Modifier
                                .longPressMenuClickable(
                                    onClick = { onItemClick(item) },
                                    onLongClick = onItemLongPress?.let { { it(item) } },
                                )
                                .contextClick(onItemLongPress?.let { { it(item) } }),
                        )
                    }
                }
            }
        } else {
            ShelfRow(
                contentPadding = PaddingValues(horizontal = HomeContentInset),
                horizontalArrangement = Arrangement.spacedBy(HomeCardSpacing),
                state = shelfStateFor?.invoke(shelf.title) ?: rememberLazyListState(),
            ) {
                items(shelf.items) { item ->
                    HomeCoverCard(
                        title = item.title,
                        subtitle = item.subtitle,
                        thumbnailUrl = item.thumbnailUrl,
                        // Artist channel ids start with UC; albums, playlists
                        // and mixes don't — so only artists draw round.
                        circular = item.browseId?.startsWith("UC") == true,
                        isActive = isCurrentItem(item),
                        isPlaying = isPlaying,
                        onClick = { onItemClick(item) },
                        onLongClick = onItemLongPress?.let { { it(item) } },
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Top glow
// ---------------------------------------------------------------------------

private const val GlowPeakAlpha = 0.9f
// How far each corner's glow reaches sideways, so the two meet and blend across the middle.
private const val GlowReachFraction = 0.95f
private const val GlowStopCount = 12
private val GlowStopPositions = FloatArray(GlowStopCount + 1) { it / GlowStopCount.toFloat() }

/**
 * The soft wash at the top of Home: the first cover tints the left corner,
 * the second the right. The colours are sampled on the sharedUi palette path
 * (Coil + [paletteSwatches], the same one the mesh backdrops use), so this
 * runs on Android and desktop alike with no app-module threading.
 *
 * The hero is full-bleed and opaque, so at rest the wash hides behind it; as
 * the hero scrolls away and fades, the wash shows through the top of the feed
 * and fades with [visibility] as the scroll continues.
 */
@Composable
fun HomeTopGlow(
    coverUrls: List<String>,
    depth: Dp,
    visibility: () -> Float,
    modifier: Modifier = Modifier,
) {
    val context = LocalPlatformContext.current
    // Seeded from the cache so coming back to Home shows the glow straight
    // away instead of fading it in again.
    val colors = remember { mutableStateOf(cachedGlowPair(coverUrls)) }
    LaunchedEffect(coverUrls) { colors.value = loadGlowPair(context, coverUrls) }

    // Starts from clear, so the wash fades in once the covers are sampled and
    // blends over when they change.
    val left by animateColorAsState(
        colors.value?.first ?: Color.Transparent, tween(700), label = "homeGlowLeft",
    )
    val right by animateColorAsState(
        colors.value?.second ?: Color.Transparent, tween(700), label = "homeGlowRight",
    )

    Spacer(
        modifier = modifier
            // The scroll fade only moves this layer's alpha, so scrolling never redraws the wash.
            .graphicsLayer {
                alpha = visibility().coerceIn(0f, 1f)
                compositingStrategy = CompositingStrategy.ModulateAlpha
            }
            .drawWithCache {
                val width = size.width
                val height = depth.toPx()
                if (width <= 0f || height <= 0f || (left.alpha == 0f && right.alpha == 0f)) {
                    return@drawWithCache onDrawBehind {}
                }
                val leftBrush = cornerGlowBrush(left, width * 0.08f, height)
                val rightBrush = cornerGlowBrush(right, width * 0.92f, height)
                val reach = width * GlowReachFraction / height
                onDrawBehind {
                    // Drawn as a circle stretched sideways, so the two corners
                    // meet and blend across the middle instead of leaving a gap.
                    scale(scaleX = reach, scaleY = 1f, pivot = Offset(width * 0.08f, 0f)) {
                        drawCircle(brush = leftBrush, radius = height, center = Offset(width * 0.08f, 0f))
                    }
                    scale(scaleX = reach, scaleY = 1f, pivot = Offset(width * 0.92f, 0f)) {
                        drawCircle(brush = rightBrush, radius = height, center = Offset(width * 0.92f, 0f))
                    }
                }
            },
    )
}

// An oval glow hanging from the top edge, eased out to nothing by the bottom
// so there's no line where it ends.
private fun cornerGlowBrush(color: Color, centerX: Float, height: Float): Brush {
    val rgb = color.copy(alpha = 1f)
    val colorStops = Array(GlowStopCount + 1) { i ->
        val remaining = 1f - GlowStopPositions[i]
        val falloff = remaining * remaining * (3f - 2f * remaining)
        GlowStopPositions[i] to rgb.copy(alpha = color.alpha * GlowPeakAlpha * falloff)
    }
    return Brush.radialGradient(
        *colorStops,
        center = Offset(centerX, 0f),
        radius = height,
    )
}

private fun glowPair(left: Color?, right: Color?): Pair<Color, Color>? = when {
    left != null -> left to (right ?: left)
    right != null -> right to right
    else -> null
}

private fun cachedGlowPair(urls: List<String>): Pair<Color, Color>? =
    glowPair(urls.getOrNull(0)?.let(HomeGlowColor::cached), urls.getOrNull(1)?.let(HomeGlowColor::cached))

private suspend fun loadGlowPair(context: PlatformContext, urls: List<String>): Pair<Color, Color>? =
    glowPair(
        urls.getOrNull(0)?.let { HomeGlowColor.load(context, it) },
        urls.getOrNull(1)?.let { HomeGlowColor.load(context, it) },
    )

// One dim colour per cover, sampled off the main thread from a tiny copy and
// kept so a cover is never sampled twice.
private object HomeGlowColor {
    private val cache = object : LinkedHashMap<String, Color>(0, 0.75f, true) {
        override fun removeEldestEntry(eldest: Map.Entry<String, Color>) = size > 48
    }

    fun cached(url: String): Color? = cache[url]

    suspend fun load(context: PlatformContext, url: String): Color? {
        cached(url)?.let { return it }
        return try {
            val request = ImageRequest.Builder(context)
                .data(url)
                .size(64)
                .forPixelAccess()
                .build()
            val bitmap = SingletonImageLoader.get(context).execute(request)
                .let { it as? SuccessResult }?.image?.toImageBitmap() ?: return null
            val color = withContext(Dispatchers.Default) { glowTone(bitmap) } ?: return null
            cache[url] = color
            color
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    // The biggest patch of real colour on the cover (its main grey if it has
    // none), kept dim so white text stays easy to read on it.
    private fun glowTone(bitmap: ImageBitmap): Color? {
        val swatches = paletteSwatches(bitmap, 12, clearFilters = false)
        if (swatches.isEmpty()) return null
        val dominant = swatches.maxByOrNull { it.population } ?: return null
        val hsl = FloatArray(3)
        val pick = swatches
            .filter { swatch ->
                ColorUtils.colorToHSL(swatch.rgb, hsl)
                hsl[1] >= 0.2f && hsl[2] in 0.08f..0.9f && swatch.population >= dominant.population / 6
            }
            .maxByOrNull { it.population }
            ?: dominant
        ColorUtils.colorToHSL(pick.rgb, hsl)
        hsl[1] = hsl[1].coerceAtMost(0.6f)
        hsl[2] = hsl[2].coerceIn(0.2f, 0.32f)
        return Color(ColorUtils.HSLToColor(hsl))
    }
}

// ---------------------------------------------------------------------------
// Bones — same positions as the real content, so the swap can't be seen.
// ---------------------------------------------------------------------------

/** A section that hasn't arrived yet: header bar plus a row of cards, all bones. */
@Composable
fun HomeSectionBones(modifier: Modifier = Modifier) {
    val size = homeCardSize()
    Column(modifier = modifier.fillMaxWidth().padding(bottom = 26.dp)) {
        ShimmerBox(
            Modifier.padding(start = HomeContentInset).size(128.dp, 15.dp),
        )
        Spacer(Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(HomeCardSpacing),
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.Start, unbounded = true)
                .padding(start = HomeContentInset),
        ) {
            repeat(3) {
                Column {
                    ShimmerBox(
                        Modifier.size(size),
                        RoundedCornerShape(HomeCardCornerRadius),
                    )
                    Spacer(Modifier.height(8.dp))
                    ShimmerBox(Modifier.size(size * 0.62f, 15.dp))
                    Spacer(Modifier.height(3.dp))
                    ShimmerBox(Modifier.size(size * 0.28f, 11.dp))
                }
            }
        }
    }
}

/** The hero carousel while its cards are still loading: one full-bleed bone the hero's own size. */
@Composable
fun HeroCarouselBones(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().padding(bottom = 26.dp)) {
        ShimmerBox(Modifier.fillMaxWidth().height(heroHeightDp()))
    }
}

/** The tighter row used inside the Recents bones, matching [HomeTrackRow] to the pixel. */
@Composable
private fun HomeTrackRowBone() {
    Row(
        modifier = Modifier.fillMaxWidth().height(homeRowHeight()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShimmerBox(
            Modifier.size(homeRowHeight()),
            RoundedCornerShape(8.dp),
        )
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            ShimmerBox(Modifier.fillMaxWidth(0.68f).height(14.dp))
            Spacer(Modifier.height(6.dp))
            ShimmerBox(Modifier.fillMaxWidth(0.38f).height(11.dp))
        }
    }
}

/** Reserved at the top of Home while Recents loads, matching its list layout. */
fun LazyListScope.homeRecentlyPlayedSkeleton() {
    item(key = "skeleton:recently-played") {
        Column(Modifier.padding(bottom = 26.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = HomeContentInset, end = HomeContentInset, top = 4.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShimmerBox(Modifier.weight(1f).height(15.dp))
                Spacer(Modifier.width(8.dp))
                ShimmerBox(Modifier.size(32.dp), CircleShape)
            }
            BoxWithConstraints {
                val columnWidth = homeTrackColumnWidth(maxWidth)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = HomeContentInset),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    userScrollEnabled = false,
                ) {
                    item {
                        Column(
                            Modifier.width(columnWidth),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            repeat(3) { HomeTrackRowBone() }
                        }
                    }
                }
            }
        }
    }
}

/** Home while the first page of shelves is still loading. */
fun LazyListScope.homeFeedSkeleton(shelves: Int = 3, firstIsHero: Boolean = true) {
    if (firstIsHero) {
        item(key = "skeleton:hero") { HeroCarouselBones() }
        items(shelves - 1, key = { "skeleton:section:$it" }) { HomeSectionBones() }
    } else {
        items(shelves, key = { "skeleton:section:$it" }) { HomeSectionBones() }
    }
}

/** Appended to Home while a further page of shelves is on its way. */
fun LazyListScope.homeFeedMoreSkeleton() {
    item(key = "skeleton:more") { HomeSectionBones() }
}

// ---------------------------------------------------------------------------
// Remaining sections (stage 5): community, artist list, video rows,
// All Time Hits — adapted from Mochy Music (GPL-3.0,
// github.com/realidkroo/mochy-music), re-read in Noevx's own materials:
// the 12dp card corner, theme-aware text where the card is light, and the
// brand dark (#191C26) behind the big cards instead of Mochy's
// cover-tinted wash, so the white titles stay readable in either theme.
// ---------------------------------------------------------------------------

/**
 * The 276x344 community card: the playlist's first covers in a collage,
 * tilted 35 degrees and enlarged, spilling off the top, under a dark
 * scrim, with the playlist title in 32sp bold at the bottom.
 */
@Composable
fun CommunityPlaylistCard(
    item: CommunityPlaylist,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(HomeCardCornerRadius)
    Box(
        modifier = modifier
            .width(276.dp)
            .height(344.dp)
            .clip(shape)
            .thumbnailBorder(shape)
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF2A2E3A),
                    1f to Color(0xFF191C26),
                ),
            )
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongClick)
            .contextClick(onLongClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationZ = 35f
                        scaleX = 1.3f
                        scaleY = 1.3f
                        translationX = 40.dp.toPx()
                        translationY = (-30).dp.toPx()
                    },
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .wrapContentSize(Alignment.Center),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item.coverUrls.take(3).forEach { url ->
                            AsyncImage(
                                model = url.artworkAt(CARD_ART_PX),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(HomeCardCornerRadius)),
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item.coverUrls.drop(3).take(2).forEach { url ->
                            AsyncImage(
                                model = url.artworkAt(CARD_ART_PX),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(HomeCardCornerRadius)),
                            )
                        }
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.45f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.72f),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 24.dp, bottom = 28.dp, end = 16.dp, top = 16.dp),
        ) {
            Text(
                text = item.playlist.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = playlistCountText(item.playlist.subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.75f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** "Playlist • Author • 120 songs" -> "120 songs"; anything else stays whole. */
private fun playlistCountText(subtitle: String): String {
    val parts = subtitle.split(" • ").map { it.trim() }.filter { it.isNotBlank() }
    return parts.lastOrNull { it.any(Char::isDigit) } ?: subtitle
}

/**
 * The 276x344 artist-list card: the artist's picture and name up top,
 * three of their songs below. Tapping a song plays it; tapping anywhere
 * else opens the artist.
 */
@Composable
fun ArtistListCard(
    group: ArtistGroup,
    onClick: () -> Unit,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(HomeCardCornerRadius)
    // Tinggi selalu 344dp (dua baris) apa pun isinya: grup 1-3 item
    // membiarkan baris keduanya kosong daripada memendek — semua
    // kartu sejajar tingginya.
    Box(
        modifier = modifier
            .width(276.dp)
            .height(344.dp)
            .clip(shape)
            .thumbnailBorder(shape)
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF2A2E3A),
                    1f to Color(0xFF191C26),
                ),
            )
            .longPressMenuClickable(onClick = onClick, onLongClick = null)
            .contextClick(null),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    if (group.artistThumbnailUrl != null) {
                        AsyncImage(
                            model = group.artistThumbnailUrl.artworkAt(CARD_ART_PX),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(52.dp).clip(CircleShape),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Mirip dengan",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 1,
                    )
                    Text(
                        text = group.artistName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        fontSize = 24.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .padding(start = 24.dp)
                    .wrapContentWidth(unbounded = true, align = Alignment.Start),
            ) {
                group.items.take(3).forEach { item ->
                    // Clickable wraps the whole tile — cover and title —
                    // like HomeCoverCard: a hold lifts a picture of
                    // whatever carries longPressMenuClickable, and on
                    // the cover alone the title stayed behind.
                    Column(
                        modifier = Modifier
                            .width(96.dp)
                            .longPressMenuClickable(
                                onClick = { onItemClick(item) },
                                onLongClick = onItemLongPress?.let { { it(item) } },
                            )
                            .contextClick(onItemLongPress?.let { { it(item) } }),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(HomeCardCornerRadius))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                        ) {
                            AsyncImage(
                                model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = item.title,
                            style = HomeCardTitleStyle,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            // Baris kedua ala Mochy: dua lingkaran 160dp dari item
            // ke-4 dan ke-5, mengisi penuh bagian bawah kartu yang
            // sebelumnya kosong sekitar 120dp. Grup membawa sampai
            // 5 item (lihat rebuildArtistList), jadi baris ini ada
            // isinya bila grupnya penuh. Bila grup hanya punya 1-3
            // item, baris ini tidak dirender sama sekali dan kartu
            // memendek ke 232dp (lihat tinggi di atas).
            if (group.items.size > 3) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier
                    .padding(start = 24.dp)
                    .offset(y = 20.dp)
                    .wrapContentWidth(unbounded = true, align = Alignment.Start),
            ) {
                group.items.drop(3).take(2).forEach { item ->
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .longPressMenuClickable(
                                onClick = { onItemClick(item) },
                                onLongClick = onItemLongPress?.let { { it(item) } },
                            )
                            .contextClick(onItemLongPress?.let { { it(item) } }),
                    ) {
                        AsyncImage(
                            model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
            }
        }
    }
}

/**
 * The 160dp All Time Hits card: the cover, a bottom scrim, and the
 * artist's name. The tap/long-press are the caller's, like Mochy's.
 */
@Composable
fun AllTimeHitsCard(
    item: ShelfItem,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    isActive: Boolean = false,
    isPlaying: () -> Boolean = { false },
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(HomeCardCornerRadius)
    Box(
        modifier = modifier
            .width(160.dp)
            .height(160.dp)
            .clip(shape)
            .thumbnailBorder(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongClick)
            .contextClick(onLongClick),
    ) {
        AsyncImage(
            model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.55f),
                    ),
                ),
        )
        HomePlayingIndicator(isActive = isActive, isPlaying = isPlaying, modifier = Modifier.fillMaxSize())
        Text(
            text = artistFirstSegment(item.subtitle),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
        )
    }
}

/**
 * "Artist • 3:45" -> "Artist"; a bare artist line stays whole. Chart
 * rows bill the artist line on their own, so the first segment is the
 * artist — a row that ever leads with a type word would show that word
 * instead, which is cosmetic only.
 */
private fun artistFirstSegment(subtitle: String): String =
    subtitle.split(" • ").firstOrNull { it.isNotBlank() }?.trim().orEmpty()

/** "Dari Komunitas": a horizontal row of community playlist cards. */
@Composable
fun HomeCommunitySection(
    community: List<CommunityPlaylist>,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)? = null,
    modifier: Modifier = Modifier,
    /** The title's destination — see [HomeShelfSection]. */
    onTitleClick: (() -> Unit)? = null,
) {
    Column(modifier.padding(bottom = 26.dp)) {
        HomeSectionTitle(title = "Dari Komunitas", onClick = onTitleClick)
        ShelfRow(
            contentPadding = PaddingValues(horizontal = HomeContentInset),
            horizontalArrangement = Arrangement.spacedBy(HomeCardSpacing),
            state = rememberLazyListState(),
        ) {
            items(community, key = { it.playlist.browseId ?: it.playlist.title }) { item ->
                CommunityPlaylistCard(
                    item = item,
                    onClick = { onItemClick(item.playlist) },
                    onLongClick = onItemLongPress?.let { { it(item.playlist) } },
                )
            }
        }
    }
}

/** "Daftar Artis": a horizontal row of artist-list cards. */
@Composable
fun HomeArtistListSection(
    artistList: List<ArtistGroup>,
    onArtistClick: (ArtistGroup) -> Unit,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)? = null,
    shelfStateFor: ((String) -> LazyListState)? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier.padding(bottom = 26.dp)) {
        HomeSectionTitle(title = "Daftar Artis")
        ShelfRow(
            contentPadding = PaddingValues(horizontal = HomeContentInset),
            horizontalArrangement = Arrangement.spacedBy(HomeCardSpacing),
            state = shelfStateFor?.invoke("Daftar Artis") ?: rememberLazyListState(),
        ) {
            items(artistList, key = { it.artistId ?: it.artistName }) { group ->
                ArtistListCard(
                    group = group,
                    onClick = { onArtistClick(group) },
                    onItemClick = onItemClick,
                    onItemLongPress = onItemLongPress,
                )
            }
        }
    }
}

/**
 * "Riwayat": tiga baris compact per halaman, geser ke kanan — ala Mochy.
 * Satu halaman = satu kolom berisi sampai tiga [HomeTrackRow]; fling
 * berhenti pas di awal kolom berikutnya (snap bawaan [ShelfRow]).
 */
@Composable
fun HomeHistorySection(
    title: String,
    items: List<ShelfItem>,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)? = null,
    currentSong: Song? = null,
    isPlaying: () -> Boolean = { false },
    onTitleClick: (() -> Unit)? = null,
    shelfStateFor: ((String) -> LazyListState)? = null,
    modifier: Modifier = Modifier,
) {
    val isCurrentItem = items.playingItemMatcher(currentSong)
    Column(modifier.padding(bottom = 26.dp)) {
        HomeSectionTitle(title = title, onClick = onTitleClick)
        val pages = remember(items) { items.chunked(3) }
        ShelfRow(
            contentPadding = PaddingValues(0.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            state = shelfStateFor?.invoke(title) ?: rememberLazyListState(),
        ) {
            items(pages) { page ->
                // Inset 36dp ada di tiap halaman, bukan di contentPadding
                // LazyRow-nya: halaman pas selebar layar, jadi ujung kanan
                // (tempat •••) tidak lewat dari tepi layar.
                Column(
                    Modifier.fillParentMaxWidth().padding(horizontal = HomeContentInset),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    page.forEach { item ->
                        HomeTrackRow(
                            thumbnailUrl = item.thumbnailUrl,
                            title = item.title,
                            subtitle = item.subtitle,
                            isActive = isCurrentItem(item),
                            isPlaying = { isCurrentItem(item) && isPlaying() },
                            onClick = { onItemClick(item) },
                            onLongClick = onItemLongPress?.let { { it(item) } },
                            onMoreClick = onItemLongPress?.let { { it(item) } },
                        )
                    }
                }
            }
        }
    }
}

/** "Daftar putar Anda": avatar + nama akun ala Mochy, ganti judul polos. */
@Composable
fun HomeAccountHeader(
    title: String,
    accountThumbnailUrl: String?,
    accountName: String?,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = HomeContentInset, end = HomeContentInset, top = 4.dp, bottom = 10.dp),
    ) {
        if (accountThumbnailUrl != null) {
            AsyncImage(
                model = accountThumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = SfIcons.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column {
            if (accountName != null) {
                Text(
                    text = title,
                    style = HomeCardSubtitleStyle,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = accountName ?: title,
                style = HomeSectionLabelStyle,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.69f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** One video banner row ("Pertunjukan Live" or "Video Musik"). */
@Composable
fun HomeVideoSection(
    title: String,
    videos: List<HomeVideo>,
    currentSong: Song? = null,
    isPlaying: () -> Boolean = { false },
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)? = null,
    modifier: Modifier = Modifier,
    /** The title's destination — see [HomeShelfSection]. */
    onTitleClick: (() -> Unit)? = null,
) {
    val isCurrentItem = videos.map { it.item }.playingItemMatcher(currentSong)
    Column(modifier.padding(bottom = 26.dp)) {
        HomeSectionTitle(title = title, onClick = onTitleClick)
        BoxWithConstraints {
            val cardWidth = homeVideoCardWidth(maxWidth)
            ShelfRow(
                contentPadding = PaddingValues(horizontal = HomeContentInset),
                horizontalArrangement = Arrangement.spacedBy(HomeCardSpacing),
                state = rememberLazyListState(),
            ) {
                items(videos, key = { it.item.videoId ?: it.item.title }) { video ->
                    HomeVideoCard(
                        title = video.title,
                        subtitle = video.subtitle,
                        videoId = video.item.videoId ?: "",
                        fallbackThumbnailUrl = video.item.thumbnailUrl,
                        width = cardWidth,
                        isActive = isCurrentItem(video.item),
                        isPlaying = isPlaying,
                        modifier = Modifier
                            .longPressMenuClickable(
                                onClick = { onItemClick(video.item) },
                                onLongClick = onItemLongPress?.let { { it(video.item) } },
                            )
                            .contextClick(onItemLongPress?.let { { it(video.item) } }),
                    )
                }
            }
        }
    }
}

/** "All Time Hits": a horizontal row of 160dp chart cards. */
@Composable
fun HomeAllTimeHitsSection(
    hits: List<ShelfItem>,
    currentSong: Song? = null,
    isPlaying: () -> Boolean = { false },
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)? = null,
    modifier: Modifier = Modifier,
    /** The title's destination — see [HomeShelfSection]. */
    onTitleClick: (() -> Unit)? = null,
) {
    val isCurrentItem = hits.playingItemMatcher(currentSong)
    Column(modifier.padding(bottom = 26.dp)) {
        HomeSectionTitle(title = "All Time Hits", onClick = onTitleClick)
        ShelfRow(
            contentPadding = PaddingValues(horizontal = HomeContentInset),
            horizontalArrangement = Arrangement.spacedBy(HomeCardSpacing),
            state = rememberLazyListState(),
        ) {
            items(hits, key = { it.videoId ?: it.browseId ?: it.title }) { item ->
                AllTimeHitsCard(
                    item = item,
                    onClick = { onItemClick(item) },
                    onLongClick = onItemLongPress?.let { { it(item) } },
                    isActive = isCurrentItem(item),
                    isPlaying = isPlaying,
                )
            }
        }
    }
}
