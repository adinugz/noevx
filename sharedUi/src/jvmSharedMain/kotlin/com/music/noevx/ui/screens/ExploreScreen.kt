package com.music.noevx.ui.screens

import com.music.noevx.sharedui.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.noevx.data.model.CARD_ART_PX
import com.music.noevx.data.model.CommunityPlaylist
import com.music.noevx.data.model.HEADER_ART_PX
import com.music.noevx.data.model.HomeShelf
import com.music.noevx.data.model.artworkAt
import com.music.noevx.data.model.MoodGenre
import com.music.noevx.data.model.MoodGenreSection
import com.music.noevx.data.model.ShelfItem
import com.music.noevx.data.model.UiState
import com.music.noevx.ui.components.MessageState
import com.music.noevx.ui.components.PAGE_GUTTER
import com.music.noevx.ui.components.PlayingAccent
import com.music.noevx.ui.components.PullToRefresh
import com.music.noevx.ui.components.ShimmerBox
import com.music.noevx.ui.components.feedSkeleton
import com.music.noevx.ui.components.thumbnailBorder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    state: UiState<List<MoodGenreSection>>,
    listState: LazyListState,
    onCategoryClick: (MoodGenre) -> Unit,
    onRetry: () -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    pullState: PullToRefreshState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    /** The big "Explore" heading; the desktop's pages carry none. */
    showTitle: Boolean = true,
) {
    PullToRefresh(
        refreshing = refreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = modifier,
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val columns = moodColumns(maxWidth)
            LazyColumn(
                state = listState,
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize(),
            ) {
                if (showTitle) {
                    item {
                        Text(
                            text = stringResource(Res.string.explore),
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            // 14dp under the title, the same gap Library leaves
                            // above its first card (8dp title + 6dp Replay row).
                            modifier = Modifier.padding(
                                start = PAGE_GUTTER,
                                end = PAGE_GUTTER,
                                top = 8.dp,
                                bottom = 14.dp,
                            ),
                        )
                    }
                }
                exploreGridItems(
                    state = state,
                    columns = columns,
                    onCategoryClick = onCategoryClick,
                    onRetry = onRetry,
                )
            }
        }
    }
}

/**
 * The mood and genre grid as list items, shared by the Explore page and the
 * Search tab's EXPLORE section: the server's sections kept grouped under
 * their own headers, two columns on a phone, tap opening the category's
 * playlists.
 */
internal fun LazyListScope.exploreGridItems(
    state: UiState<List<MoodGenreSection>>,
    columns: Int,
    onCategoryClick: (MoodGenre) -> Unit,
    onRetry: () -> Unit,
) {
    when (state) {
        UiState.Loading -> item { ExploreSkeletonRows(columns) }
        is UiState.Error -> item {
            MessageState(state.message, actionLabel = stringResource(Res.string.retry), onAction = onRetry)
        }
        is UiState.Success -> {
            state.data.forEach { section ->
                item(key = "section:${section.title}") {
                    SectionHeader(title = section.title)
                }
                val tiles = section.items.distinctBy { it.browseId to it.params }
                items(
                    tiles.chunked(columns),
                    key = { row ->
                        "row:${section.title}:" +
                            row.joinToString(separator = "|") { it.browseId + "|" + it.params }
                    },
                ) { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(MOOD_SPACING),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = PAGE_GUTTER,
                                end = PAGE_GUTTER,
                                bottom = MOOD_SPACING,
                            ),
                    ) {
                        row.forEach { tile ->
                            MoodGenreCard(
                                item = tile,
                                onClick = { onCategoryClick(tile) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        // A short last row keeps its cards the same
                        // width as a full row's.
                        repeat(columns - row.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
                item(key = "gap:${section.title}") {
                    Spacer(Modifier.height(22.dp))
                }
            }
        }
    }
}

@Composable
private fun MoodGenreCard(
    item: MoodGenre,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MoodGenreSleeve(
        item = item,
        modifier = modifier
            .aspectRatio(MOOD_CARD_ASPECT)
            .clip(MOOD_CARD_SHAPE)
            .clickable(onClick = onClick),
    )
}

/**
 * A Spotify-style browse card: the category's colour as a solid ground,
 * its playlist cover tilted out of the bottom-right corner, and the title
 * in bold white at the top left. The cover is clipped to the card by the
 * caller's shape, so its corner is cut by the card's edge.
 *
 * Only the artwork: the caller sizes, clips and makes it clickable, which is
 * how the TV app wraps the same sleeve in its own focus treatment.
 */
@Composable
fun MoodGenreSleeve(
    item: MoodGenre,
    modifier: Modifier = Modifier,
    titleStyle: TextStyle = MaterialTheme.typography.titleMedium,
) {
    val ground = remember(item.stripeColor, item.title) { moodGround(item) }
    Box(modifier = modifier.background(ground)) {
        item.thumbnailUrl?.let { artwork ->
            AsyncImage(
                model = artwork,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .fillMaxHeight(.92f)
                    .aspectRatio(1f)
                    .offset(x = 26.dp, y = 14.dp)
                    .graphicsLayer { rotationZ = 20f }
                    .clip(RoundedCornerShape(10.dp)),
            )
        }
        // Pale grounds (Energize's cream, Feel good's mint) would swallow
        // white type; a soft shade under the title keeps it legible.
        Box(
            Modifier
                .matchParentSize()
                .background(Brush.verticalGradient(0f to Color.Black.copy(alpha = .28f), .55f to Color.Transparent)),
        )
        Text(
            text = item.title,
            style = titleStyle.copy(
                shadow = Shadow(Color.Black.copy(alpha = .35f), offset = Offset(0f, 1f), blurRadius = 6f),
            ),
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        )
    }
}

/**
 * The card's solid ground: the server's stripe colour, darkened a touch
 * so the white title reads on it — YouTube's palette runs pastel, and
 * undarkened it glows against the black page.
 */
private fun moodGround(item: MoodGenre): Color {
    val base = item.stripeColor?.let { Color(it.toInt()) } ?: fallbackMoodColor(item.title)
    return lerp(base, Color.Black, .25f)
}


/** For a button that came without YouTube's colour: muted, never neon. */
private fun fallbackMoodColor(title: String): Color = when ((title.hashCode() and Int.MAX_VALUE) % 8) {
    0 -> Color(0xFFCC6A55)
    1 -> Color(0xFFC07A92)
    2 -> Color(0xFF9C8AC0)
    3 -> Color(0xFF8090C8)
    4 -> Color(0xFFD0A060)
    5 -> Color(0xFF6A88B0)
    6 -> Color(0xFF7AAED0)
    else -> Color(0xFF86B890)
}

/** Gap between mood cards, in both directions. */
private val MOOD_SPACING = 12.dp

private val MOOD_CARD_SHAPE = RoundedCornerShape(18.dp)

/** Width over height; a two-column phone row lands at about 100dp tall. */
const val MOOD_CARD_ASPECT = 1.72f

/**
 * The narrowest a mood card is let get before the row drops a column.
 *
 * Pitched so every phone still gets its two (the widest, 448dp, has room for
 * 1.8 of these), while a tablet or a window lays out as many as fit rather
 * than two cards each half a screen wide.
 */
private val MOOD_MIN_CARD_WIDTH = 220.dp

private const val MOOD_MAX_COLUMNS = 6

internal fun moodColumns(available: Dp): Int {
    val row = available - PAGE_GUTTER * 2
    return ((row + MOOD_SPACING) / (MOOD_MIN_CARD_WIDTH + MOOD_SPACING)).toInt().coerceIn(2, MOOD_MAX_COLUMNS)
}

@Composable
private fun ExploreSkeletonRows(columns: Int) {
    Column(Modifier.padding(horizontal = PAGE_GUTTER)) {
        repeat(6) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MOOD_SPACING),
                modifier = Modifier.padding(bottom = MOOD_SPACING),
            ) {
                repeat(columns) {
                    ShimmerBox(Modifier.weight(1f).aspectRatio(MOOD_CARD_ASPECT), MOOD_CARD_SHAPE)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodGenrePlaylistsScreen(
    title: String,
    state: UiState<List<HomeShelf>>,
    listState: LazyListState,
    onItemClick: (ShelfItem) -> Unit,
    onRetry: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    /**
     * One horizontal scroll state per shelf, keyed by shelf title — the
     * caller's map, so a shelf keeps its position across detail
     * round-trips. Null (desktop) keeps the old per-row remembered state.
     */
    shelfStateFor: ((String) -> LazyListState)? = null,
    /** "From the community" cards, or null while they are still loading. */
    community: List<CommunityPlaylist>? = null,
    onCommunityClick: (CommunityPlaylist) -> Unit = {},
    onBack: () -> Unit = {},
) {
    val density = LocalDensity.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    // The header collapses over its own height minus the top bar: the
    // same latch Mochy uses, so the bar doesn't flicker at the edge.
    val enterPx = with(density) { (GenreHeaderHeight - statusBarTop - 96.dp).toPx().coerceAtLeast(1f) }
    val latch = remember(listState) { booleanArrayOf(false) }
    val collapsed by remember(listState, enterPx) {
        derivedStateOf {
            val offset = listState.firstVisibleItemScrollOffset.toFloat()
            val next = when {
                listState.firstVisibleItemIndex > 0 -> true
                offset > enterPx -> true
                offset < enterPx * 0.55f -> false
                else -> latch[0]
            }
            latch[0] = next
            next
        }
    }
    val collapse by animateFloatAsState(
        targetValue = if (collapsed) 1f else 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "genreCollapse",
    )
    val shelves = (state as? UiState.Success)?.data
    val headerArt = remember(shelves) {
        shelves?.asSequence()
            ?.flatMap { it.items.asSequence() }
            ?.mapNotNull { it.thumbnailUrl }
            ?.firstOrNull()
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            // The header goes full-bleed under the status bar, like a
            // detail page's: only the bottom padding survives.
            contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding()),
            modifier = Modifier.fillMaxSize(),
        ) {
            when (state) {
                UiState.Loading -> feedSkeleton()
                is UiState.Error -> item {
                    MessageState(state.message, actionLabel = stringResource(Res.string.retry), onAction = onRetry)
                }
                is UiState.Success -> {
                    item(key = "genre:header") {
                        GenreHeader(title = title, artworkUrl = headerArt, progress = collapse)
                    }
                    state.data.forEachIndexed { index, shelf ->
                        item(key = "shelf:${shelf.title}") {
                            Shelf(shelf = shelf, onItemClick = onItemClick, shelfStateFor = shelfStateFor)
                        }
                        if (index == 0 && !community.isNullOrEmpty()) {
                            item(key = "community:header") {
                                SectionHeader(title = stringResource(Res.string.genre_from_community))
                            }
                            item(key = "community:row") {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    items(community, key = { it.playlist.browseId ?: it.playlist.title }) { card ->
                                        GenreCommunityCard(item = card, onClick = { onCommunityClick(card) })
                                    }
                                }
                            }
                            item(key = "community:gap") {
                                Spacer(Modifier.height(26.dp))
                            }
                        }
                    }
                }
            }
        }
        GenreTopBar(progress = collapse, title = title, onBack = onBack)
    }
}

private val GenreHeaderHeight = 300.dp

/**
 * Mochy's genre header: the page's first cover blurred behind a scrim,
 * the title big at the bottom, the description under it. The artwork
 * parallaxes and fades as the page scrolls under the top bar.
 */
@Composable
private fun GenreHeader(title: String, artworkUrl: String?, progress: Float) {
    val pageColor = MaterialTheme.colorScheme.background
    val density = LocalDensity.current
    val parallaxPx = with(density) { 90.dp.toPx() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(GenreHeaderHeight)
            .clipToBounds(),
    ) {
        if (artworkUrl != null) {
            AsyncImage(
                model = artworkUrl.artworkAt(HEADER_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = progress * parallaxPx
                        renderEffect = BlurEffect(60f, 60f, TileMode.Clamp)
                        alpha = 1f - progress * 0.5f
                    },
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF3A3A44), Color(0xFF1A1A1F), pageColor),
                        ),
                    ),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val brush = Brush.verticalGradient(
                        0f to pageColor.copy(alpha = 0.55f),
                        0.35f to pageColor.copy(alpha = 0.25f),
                        0.72f to pageColor.copy(alpha = 0.85f),
                        1f to pageColor,
                    )
                    onDrawBehind { drawRect(brush = brush) }
                },
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = PAGE_GUTTER, end = PAGE_GUTTER, bottom = 28.dp)
                .graphicsLayer {
                    val p = progress
                    alpha = (1f - p * 1.8f).coerceIn(0f, 1f)
                    val scale = 1f - p * 0.12f
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(0f, 1f)
                },
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (title.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = genreDescription(title),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * The bar that rides over the genre header: a back button in a circle
 * from the start, the title fading in once the header has collapsed.
 * A gradient scrim (no blur layer — the page behind is already dark)
 * carries the bar once it appears.
 */
@Composable
private fun GenreTopBar(progress: Float, title: String, onBack: () -> Unit) {
    val pageColor = MaterialTheme.colorScheme.background
    val density = LocalDensity.current
    val risePx = with(density) { 18.dp.toPx() }
    Box(modifier = Modifier.fillMaxWidth()) {
        if (progress > 0.01f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = progress.coerceIn(0f, 1f) }
                    .drawWithCache {
                        onDrawBehind {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    0f to pageColor.copy(alpha = 0.95f),
                                    0.6f to pageColor.copy(alpha = 0.6f),
                                    1f to Color.Transparent,
                                ),
                            )
                        }
                    },
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 8.dp)
                .height(56.dp)
                .padding(horizontal = PAGE_GUTTER),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.graphicsLayer {
                    val p = progress
                    alpha = ((p - 0.55f) / 0.45f).coerceIn(0f, 1f)
                    translationY = (1f - alpha) * risePx
                },
            )
        }
    }
}

/**
 * One "From the community" card: the playlist's first track covers
 * fanned out tilted behind a scrim, the title big at the bottom.
 * Mochy's GenreCommunityCard, same sizes.
 */
@Composable
private fun GenreCommunityCard(item: CommunityPlaylist, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(268.dp)
            .height(320.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF151519))
            .thumbnailBorder(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
    ) {
        val density = LocalDensity.current
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(196.dp)
                .graphicsLayer {
                    rotationZ = 35f
                    scaleX = 1.3f
                    scaleY = 1.3f
                    translationX = with(density) { 40.dp.toPx() }
                    translationY = with(density) { (-26).dp.toPx() }
                },
            contentAlignment = Alignment.Center,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.coverUrls.take(3).forEach { thumb ->
                        AsyncImage(
                            model = thumb.artworkAt(CARD_ART_PX),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(82.dp).clip(RoundedCornerShape(12.dp)),
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.coverUrls.drop(3).take(2).forEach { thumb ->
                        AsyncImage(
                            model = thumb.artworkAt(CARD_ART_PX),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(82.dp).clip(RoundedCornerShape(12.dp)),
                        )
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
                        0.75f to Color.Black.copy(alpha = 0.72f),
                        1f to Color.Black.copy(alpha = 0.92f),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, end = 16.dp, bottom = 22.dp),
        ) {
            Text(
                text = item.playlist.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.playlist.subtitle.isNotBlank()) {
                Text(
                    text = item.playlist.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = Color.White.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private val GenreDescriptions: Map<String, String> = mapOf(

    "chill" to "Tempo pelan, tekanan rendah — electronica downtempo, indie lembut, soul yang tenang, dan lo-fi beats. Berawal dari ruang chill-out di klub 90-an, tempat DJ menyiapkan ruangan kedua yang lebih pelan di samping dancefloor, dan sejak itu jadi sebutan untuk musik yang santai.",
    "commute" to "Musik buat perjalanan: tempo stabil, hook kuat, dan lagu yang tetap enak didengar di tengah macet pakai earbud murah. Banyak pop, hip-hop, dan katalog lama yang familiar, bukan yang butuh perhatian penuh.",
    "energize" to "Tempo cepat dan penuh dorongan buat saat butuh diangkat — dance, pop-punk, electronic big-room, dan hip-hop up-tempo. Dipilih karena momentumnya: tempo cepat, produksi cerah, dan chorus yang cepat datang.",
    "feel good" to "Hangat, mayor, dan bahagia tanpa dibuat-buat — dari soul, funk, disco, sampai pop cerah lintas dekade. Bukan soal genre, tapi jaminan: tidak ada yang bakal bikin mood turun.",
    "focus" to "Musik yang dirancang untuk tetap di latar belakang: ambient, klasik modern, hip-hop instrumental, dan electronica minimal. Sebagian besar tanpa lirik, sengaja — lirik bersaing dengan membaca dan menulis di bagian otak yang sama.",
    "gaming" to "Buat sesi main yang panjang — electronic, synthwave, metal, phonk, dan skor orkestra game. Dibangun untuk tahan berjam-jam tanpa kehilangan intensitas atau menuntut diikuti.",
    "party" to "Musik dancefloor: house, hip-hop, Latin, Afrobeats, dan pop yang semua orang sudah hafal liriknya. Disusun buat ruangan, bukan headphone — familiar, keras, dan tanpa henti.",
    "romance" to "Lagu-lagu pelan tentang menginginkan seseorang, dari soul klasik dan quiet storm sampai R&B kontemporer dan balada singer-songwriter. Garis keturunannya dari doo-wop 50-an dan Motown sampai bedroom pop modern.",
    "sad" to "Musik buat meresapi, bukan mengusir — balada, lagu patah hati, slowcore, torch song, dan indie melankolis. Kunci minor, tempo pelan, dan lirik yang tidak selesai.",
    "sleep" to "Tenang, pelan, dan sebagian besar tanpa beat: drone ambient, piano, string lembut, dan tekstur yang dekat dengan alam. Turunan dari Music for Airports (1978) karya Brian Eno, dan gagasan bahwa musik bisa diabaikan sekaligus menarik.",
    "workout" to "Buat latihan, digerakkan tempo — biasanya 120–150 BPM, tempat sebagian besar cadence lari berada. Hip-hop, EDM, hard rock, dan drill, dipilih karena denyutnya stabil dan dorongannya konstan.",

    "african" to "Musik satu benua, bukan satu bunyi: Afrobeats dari Lagos dan Accra, amapiano dari Afrika Selatan, highlife, soukous, dan Afrobeat itu sendiri — gaya horn-driven yang politis, dibangun Fela Kuti di Nigeria 70-an.",
    "arabic" to "Dari tarab orkestra Umm Kulthum dan Abdel Halim Hafez sampai pop Khaleeji modern dan mahraganat Mesir. Dibangun di atas maqam — sistem modal dengan interval lebih kecil dari semitone Barat, makanya bisa terdengar sulit ditempatkan di awal.",
    "blues" to "Lahir di Mississippi Delta sekitar 1900 dari lagu kerja, field holler, dan spiritual. Bentuk twelve-bar, blue note, dan call-and-response-nya adalah fondasi langsung jazz, R&B, rock and roll, dan hampir semua yang datang sesudahnya.",
    "bollywood & indian" to "Musik film sebagai arus utama: playback singer, aransemen besar, dan lagu yang ditulis untuk layar, di samping tradisi klasik Hindustani dan Carnatic, bhangra, dan pop independen India.",
    "country" to "Musik vernakular Amerika dari pedesaan Selatan, berakar di string band 1920-an dan sesi Bristol 1927 yang merekam Jimmie Rodgers dan Carter Family. Lirik naratif, bahasa sederhana, dan garis lurus dari honky-tonk sampai country stadion hari ini.",
    "dance & electronic" to "Musik yang dibuat dari mesin untuk ruangan penuh orang — house Chicago dan techno Detroit di era 80-an, lalu rave, trance, garage, dubstep, dan semua yang dihasilkan sirkuit festival sejak itu.",
    "decades" to "Katalog per era. Tiap dekade mengumpulkan yang benar-benar naik chart dan yang bertahan — berguna sebagai nostalgia sekaligus cara mendengar seberapa cepat arus utama bergerak.",
    "family" to "Musik buat didengar bareng anak-anak di ruangan: soundtrack, sing-along, dan pop yang dipilih karena benar-benar semua umur, bukan sekadar tidak menyinggung.",
    "folk & acoustic" to "Lagu yang dibawa suara dan instrumen tanpa amplifier, dari balada tradisional lewat revival 60-an — Dylan, Baez, Nick Drake — sampai singer-songwriter kontemporer. Kata dulu, aransemen kemudian.",
    "hip hop" to "Dari block party di Bronx 1970-an, tempat DJ Kool Herc me-loop break dari rekaman funk, menjadi musik populer yang dominan di bumi. Empat elemen — MCing, DJing, breaking, dan graffiti — yang dua pertamanya menjadi industri rekaman.",
    "indie & alternative" to "Yang dulu di luar major, lalu menjadi arus utama sendiri: post-punk, college rock, alternative 90-an, dan gelombang indie 2000-an. Awalnya ditentukan oleh siapa yang merilisnya, lalu oleh bunyinya.",
    "j-pop" to "Musik populer Jepang sebagai ekosistem yang berdiri sendiri — grup idol, tie-in anime dan drama, kebangkitan city pop 80-an, dan pasar domestik yang cukup besar sehingga tidak pernah perlu terdengar seperti tempat lain.",
    "jazz" to "New Orleans, awal 1900-an: blues dan ragtime bertemu instrumen brass band. Improvisasi adalah intinya, dan tradisinya mengalir lewat swing, bebop, modal, free, dan fusion tanpa pernah menetap.",
    "k-pop" to "Pop Korea Selatan yang dibangun di atas sistem pelatihan dan A&R yang intensif, memadukan pop Barat, hip-hop, dan R&B dengan koreografi dan produksi visual yang berat. Industri ekspor global sejak sekitar 2010.",
    "latin" to "Reggaeton, salsa, bachata, cumbia, regional Mexican, dan pop Latin — tradisi Karibia, Amerika Selatan, dan Meksiko yang kini menetap permanen di chart global.",
    "metal" to "Lebih berat, lebih keras, dan lebih cepat dari blues rock asalnya: Black Sabbath di 1970 yang menurunkan tuning menjadi sesuatu yang benar-benar mengancam, lalu pecah menjadi thrash, death, black, doom, dan metalcore.",
    "pop" to "Apa pun yang sedang jadi arus utama. Ditentukan oleh niat, bukan instrumen — ditulis untuk jangkauan maksimal, dibangun di atas hook, dan terus menyerap apa pun yang sedang berhasil di genre lain.",
    "r&b & soul" to "Rhythm and blues dari era 1940-an, lalu soul sebagai teknik gospel yang diterapkan ke lagu sekuler — Motown, Stax, Philadelphia. R&B kontemporer menjaga tradisi vokal di atas produksi yang lebih pelan dan elektronik.",
    "reggae" to "Jamaika, akhir 1960-an: ska dan rocksteady diperlambat, penekanan pindah ke offbeat, bass didorong ke depan. Juga tempat lahir dub, dan melaluinya, budaya remix.",
    "rock" to "Gitar elektrik sebagai pusat musik populer, dari rock and roll 50-an lewat British Invasion, hard rock, punk, dan alternative. Cukup luas untuk hampir tak bermakna, cukup spesifik untuk tak salah dikenali.",
    "soundtracks & musicals" to "Musik yang ditulis untuk melayani hal lain — skor film, musikal panggung, dan soundtrack game. Digubah mengikuti gambar dan plot, makanya terasa berbeda saat berdiri sendiri.",
)

/**
 * Judul YTM berbahasa Indonesia (hl=id, terverifikasi dari endpoint
 * FEmusic_moods_and_genres) ke kunci Inggris di [GenreDescriptions]:
 * "Santai" -> "chill", "Indie & alternatif" -> "indie & alternative".
 * Judul yang tidak ada di sini — Brazilian, Kristian, Musik Klasik,
 * Christmas, Hanukkah, OPM — jatuh ke template di [genreDescription].
 */
private val GenreDescriptionAliases: Map<String, String> = mapOf(
    "santai" to "chill",
    "bepergian" to "commute",
    "semangat!" to "energize",
    "merasa senang" to "feel good",
    "fokus" to "focus",
    "olah raga" to "workout",
    "parti" to "party",
    "romantis" to "romance",
    "sedih" to "sad",
    "tidur" to "sleep",
    "afrika" to "african",
    "arab" to "arabic",
    "bollywood & india" to "bollywood & indian",
    "dance & elektronik" to "dance & electronic",
    "folk & akustik" to "folk & acoustic",
    "indie & alternatif" to "indie & alternative",
    "keluarga" to "family",
    "soundtrack & musikal" to "soundtracks & musicals",
)

/** Normalisasi yang sama untuk judul dan kunci: huruf kecil, "&amp;" dan
 * tanda hubung diratakan, spasi ganda diciutkan. Tanpa ini, kunci
 * bertanda hubung ("j-pop") tidak pernah kena karena judul
 * dinormalisasi jadi "j pop". */
private fun normalizeGenreKey(raw: String): String =
    raw.lowercase()
        .replace("&amp;", "&")
        .replace("-", " ")
        .replace(Regex("\\s+"), " ")
        .trim()

private fun genreDescription(title: String): String {
    if (title.isBlank()) return ""
    val key = normalizeGenreKey(title)
    val canonical = GenreDescriptionAliases[key] ?: key

    GenreDescriptions.entries
        .firstOrNull { (candidate, _) -> normalizeGenreKey(candidate) == canonical }
        ?.let { return it.value }

    GenreDescriptions.entries
        .firstOrNull { (candidate, _) ->
            val c = normalizeGenreKey(candidate)
            canonical.startsWith(c) || c.startsWith(canonical)
        }
        ?.let { return it.value }

    return "Playlist, album, dan artis unggulan di $title."
}
