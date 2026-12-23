package com.music.noevx.ui.screens

import com.music.noevx.ui.icons.SfIcons

import com.music.noevx.ui.components.contextClick
import com.music.noevx.ui.AppUi
import com.music.noevx.sharedui.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.DrawableResource
import androidx.compose.foundation.Image
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import com.music.noevx.ui.components.longPressMenuClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.LazyListState
import com.music.noevx.ui.components.ShelfRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.hazeSource
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Cached
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Storage
import com.music.noevx.ui.icons.NoevxIcons
import coil3.compose.AsyncImage
import com.music.noevx.data.model.ArtistGroup
import com.music.noevx.data.model.CARD_ART_PX
import com.music.noevx.data.model.CommunityPlaylist
import com.music.noevx.data.model.HEADER_ART_PX
import com.music.noevx.data.model.HOME_SHELF_KINDS
import com.music.noevx.data.model.HomeHeroCard
import com.music.noevx.data.model.HomeShelf
import com.music.noevx.data.model.HomeShelfKind
import com.music.noevx.data.model.HomeVideo
import com.music.noevx.data.model.kind
import com.music.noevx.data.model.ROW_ART_PX
import com.music.noevx.data.model.ShelfItem
import com.music.noevx.data.model.Song
import com.music.noevx.data.model.UiState
import java.text.NumberFormat
import java.util.Locale
import com.music.noevx.data.model.artworkAt
import com.music.noevx.data.settings.LibraryViewType
import com.music.noevx.ui.components.HERO_CARD_RATIO
import com.music.noevx.ui.components.MessageState
import com.music.noevx.ui.components.PAGE_GUTTER
import com.music.noevx.ui.components.RevealSeenState
import com.music.noevx.ui.components.RowMoreButton
import com.music.noevx.ui.components.PlayingAccent
import com.music.noevx.ui.components.PullToRefresh
import com.music.noevx.ui.components.SHELF_CARD_WIDTH
import com.music.noevx.ui.components.SearchPlayingBars
import com.music.noevx.ui.components.SignInBanner
import com.music.noevx.ui.components.heroCardWidth
import com.music.noevx.ui.components.rememberRevealSeenState
import com.music.noevx.ui.components.revealCascadeDelay
import com.music.noevx.ui.components.revealOnAppear
import com.music.noevx.ui.components.thumbnailBorder
import com.music.noevx.ui.player.MeshGradientBackground
import com.music.noevx.ui.player.MeshPalette

/** How far the Listen now heading and feed sit above the shared top inset. */
private val HOME_TITLE_LIFT = 28.dp


/**
 * Stable lazy keys for a shelf row: the item's own identity, with an
 * occurrence suffix so a shelf that legitimately repeats a track does
 * not hand Compose two identical keys. Without keys a refresh that
 * reorders the shelf rebinds every card by position instead of reusing
 * the card that already shows that cover.
 */
private fun shelfItemKeys(items: List<ShelfItem>): List<String> {
    val seen = HashMap<String, Int>()
    return items.map { item ->
        val base = item.videoId ?: item.browseId ?: "${item.title}|${item.subtitle}"
        val occurrence = seen.getOrDefault(base, 0)
        seen[base] = occurrence + 1
        if (occurrence == 0) base else "$base#$occurrence"
    }
}

internal fun List<ShelfItem>.playingItemMatcher(song: Song?): (ShelfItem) -> Boolean {
    song ?: return { false }
    // The card that was played, when the shelf holds it, and only that one —
    // see [com.music.noevx.data.model.playingRowMatcher], which rows use.
    if (any { it.videoId == song.videoId }) return { it.videoId == song.videoId }
    val byName = firstOrNull { it.videoId != null && it.title == song.title && it.subtitle == song.artist }
        ?: return { false }
    return { it == byName }
}

/**
 * One row of Home's fixed order (tahap 6): what it is and the data it
 * renders. Built fresh each composition from the flows Home already
 * collects — a section with no data is simply never added.
 */
private sealed interface HomeSection {
    /** A recommender row or a feed shelf, rendered as a plain shelf row. */
    data class Shelf(val shelf: HomeShelf) : HomeSection
    /** Most-played this month, as Mochy's numbered track grid. */
    data class MostPlayed(val items: List<ShelfItem>) : HomeSection
    /** The history list, as a shelf row. */
    data class History(val songs: List<Song>) : HomeSection
    data class LiveShows(val videos: List<HomeVideo>) : HomeSection
    data class ArtistList(val groups: List<ArtistGroup>) : HomeSection
    data class AccountPlaylists(val items: List<ShelfItem>) : HomeSection
    data class MusicVideos(val videos: List<HomeVideo>) : HomeSection
    data class DontForget(val items: List<ShelfItem>) : HomeSection
    /** A feed shelf at the bottom of the page. */
    data class FeedShelf(val shelf: HomeShelf, val firstIsHero: Boolean = false) : HomeSection
    data class AllTimeHits(val items: List<ShelfItem>) : HomeSection
}

/**
 * "Paling sering diputar", Mochy's way: a numbered track grid, three rows
 * that snap — not cover cards. The rank is the month's play order.
 */
@Composable
private fun MostPlayedSection(
    items: List<ShelfItem>,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)?,
    currentSong: Song?,
    isPlaying: () -> Boolean,
    /** The title's destination — see [HomeShelfSection]. */
    onTitleClick: (() -> Unit)? = null,
) {
    Column(Modifier.padding(bottom = 26.dp)) {
        HomeSectionTitle(title = stringResource(Res.string.home_most_played), onClick = onTitleClick)
        val isCurrentItem = items.playingItemMatcher(currentSong)
        BoxWithConstraints {
            val columnWidth = homeTrackColumnWidth(maxWidth)
            HomeTrackGrid(
                items = items,
                state = rememberLazyGridState(),
                rowSpacing = 6.dp,
                columnWidth = columnWidth,
                key = { index, item -> "most_played_${index}_${item.videoId ?: item.title}" },
            ) { index, item ->
                HomeTrackRow(
                    thumbnailUrl = item.thumbnailUrl,
                    title = item.title,
                    subtitle = item.subtitle,
                    isActive = isCurrentItem(item),
                    isPlaying = { isCurrentItem(item) && isPlaying() },
                    onClick = { onItemClick(item) },
                    onLongClick = onItemLongPress?.let { { it(item) } },
                    onMoreClick = null,
                    rank = index + 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: UiState<List<HomeShelf>>,
    listState: LazyListState,
    /** The tapped item and the recommendation shelf it came from. */
    onItemClick: (ShelfItem, String) -> Unit,
    onRetry: () -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    pullState: PullToRefreshState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues,
    /** The page's heading, or null for none — the desktop's pages carry no heading. */
    title: String?,
    /** Style for the heading; null keeps the big display style short titles
     *  want. A heading that is a sentence (Home's greeting) passes a smaller
     *  display style so it doesn't eat the feed. */
    titleStyle: TextStyle? = null,
    signedIn: Boolean = true,
    onSignIn: (() -> Unit)? = null,
    /** Foto akun buat pil akun di top bar (null = ikon orang). */
    accountThumbnailUrl: String? = null,
    /** Nama akun buat header "Daftar putar Anda" (null = tanpa nama). */
    accountName: String? = null,
    /** Tap pil akun: belum login -> Pengaturan, sudah login -> pilih akun. */
    onAccountClick: (() -> Unit)? = null,
    /** HazeState halaman (dari MainActivity) buat blur kaca di top bar; null = tanpa blur. */
    hazeState: HazeState? = null,
    /** User mematikan blur dinamis (dari MainActivity): top bar cuma pakai scrim. */
    reduceDynamicBlur: Boolean = false,
    /**
     * Holding a card rather than tapping it. Every card on the feed answers,
     * whichever kind it is: the caller reads the item the same way it does for
     * a tap, so a track card opens the track menu and a card that points at a
     * collection opens the album / playlist one.
     */
    onItemLongPress: ((ShelfItem) -> Unit)? = null,
    /**
     * A section title with somewhere to go, Mochy-style: the section's
     * stable id, its displayed title, and the items the page shows. A
     * section whose title has no destination gets no callback and keeps
     * the plain title — no chevron, no tap.
     */
    onSectionTitleClick: ((String, String, List<ShelfItem>) -> Unit)? = null,
    /**
     * A recommender / feed shelf title with somewhere to go: the shelf
     * itself, so the tap can open the artist page or the genre page from
     * the shelf's own data instead of guessing from its title. The Shelf
     * and FeedShelf branches prefer this and fall back to
     * [onSectionTitleClick] when it is not provided.
     */
    onShelfTitleClick: ((HomeShelf) -> Unit)? = null,
    /** The History title: it opens the account's full history page. */
    onHistoryTitleClick: (() -> Unit)? = null,
    // Explore doesn't page — only Home has a continuation worth following.
    onLoadMore: (() -> Unit)? = null,
    loadingMore: Boolean = false,
    recentlyPlayedLoading: Boolean = false,
    /**
     * Whether the feed's first shelf gets the big full-bleed cards. The phone
     * leads with them; on a window as wide as a desktop's they are posters, so
     * there every shelf is the ordinary row.
     */
    leadHero: Boolean = true,
    currentSong: Song? = null,
    isPlaying: Boolean = false,
    // Tahap 6: the mixes no longer render on Home — Nhoe's order has no
    // mix slots; the mix data still feeds the hero and the gacha pool
    // through the ViewModel, just not a section of its own.
    /** The hero carousel cards, or empty for none — the desktop passes none. */
    hero: List<HomeHeroCard> = emptyList(),
    /** Tap kartu hero yang sedang diputar: jeda / lanjutkan lagunya. */
    onTogglePlayPause: () -> Unit = {},
    /**
     * One horizontal scroll state per shelf, keyed by shelf title — the
     * caller's map, so a shelf keeps its position across detail
     * round-trips. Null (desktop) keeps the old per-row remembered state.
     */
    shelfStateFor: ((String) -> LazyListState)? = null,
    /**
     * Local recommendation rows ("Karena kamu suka …") built on-device by
     * the home recommender. They slot into the tail at RECOMMENDED, in
     * HOME_SHELF_KINDS order, ahead of the feed's own shelves of that kind.
     */
    recommended: List<HomeShelf> = emptyList(),
    /**
     * The remaining sections (stage 5): community playlists, the artist
     * list, live shows, music videos and All Time Hits. Each renders only
     * when its data exists, after the daily recommendations, in Mochy's
     * order — a section with no data simply never appears.
     */
    community: List<CommunityPlaylist> = emptyList(),
    artistList: List<ArtistGroup> = emptyList(),
    liveShows: List<HomeVideo> = emptyList(),
    musicVideos: List<HomeVideo> = emptyList(),
    allTimeHits: List<ShelfItem> = emptyList(),
    /**
     * Tahap 6: the new home sections, in Nhoe's fixed order — most-played
     * (this month), forgotten favourites, the account's playlists and the
     * history list. Each renders only when its data exists.
     */
    mostPlayed: List<ShelfItem> = emptyList(),
    dontForget: List<ShelfItem> = emptyList(),
    accountPlaylists: List<ShelfItem> = emptyList(),
    history: List<Song> = emptyList(),
    /** Tap kartu Summon Speed Dial di hero: buka sheet speed dial. */
    onSummonSpeedDial: () -> Unit = {},
    /**
     * Tap kartu "Daftar Artis": (artistId, artistName). A null id means
     * the group never carried a channel id — the caller resolves the
     * artist by name instead of dropping the tap. Null keeps the old
     * behaviour (the artist page opens only when the id exists).
     */
    onArtistClick: ((ArtistGroup) -> Unit)? = null,
    /**
     * Whether the hero slot renders at all. The phone's Home passes true:
     * the slot is always there (bones → QuietHero → cards). The desktop
     * passes none and keeps the old behaviour — no hero slot, the feed
     * skeleton carries its own hero bones instead.
     */
    showHeroSlot: Boolean = false,
) {
    val recentsViewType by AppUi.host.homeRecentsViewType.collectAsStateWithLifecycle()

    // Which rows already played their reveal animation, so coming back to
    // Home doesn't animate everything a second time.
    val revealSeen = rememberRevealSeenState()

    // The playing state as a lambda, read only inside the playing indicators
    // of the home cards and rows — a play/pause then recomposes just the
    // indicator, not every card on the page.
    val latestIsPlaying by rememberUpdatedState(isPlaying)
    val isPlayingFn: () -> Boolean = { latestIsPlaying }

    // The top glow's colours come from the hero's first covers, falling back
    // to the first shelf's covers when there is no hero yet.
    val glowCoverUrls = remember(hero, state) {
        val feedShelves = (state as? UiState.Success)?.data.orEmpty()
        (hero.map { it.item.thumbnailUrl } + feedShelves.flatMap { shelf -> shelf.items.map { it.thumbnailUrl } })
            .filterNotNull()
            .distinct()
            .take(2)
    }
    // Mochy: depth = status bar + 150dp.
    val glowDepth = contentPadding.calculateTopPadding() + 150.dp

    // Hero selalu di atas (index 0) bila slotnya ditampilkan.
    val heroIsFirst = showHeroSlot
    val heroIndex = 0
    val heroVisible by remember {
        derivedStateOf { listState.firstVisibleItemIndex <= heroIndex }
    }

    // Scroll progress: 0 while the hero fills the top, 1 once it has fully
    // scrolled past. Denominator is the same height the carousel laid out.
    val heroHeightPx = with(LocalDensity.current) { heroHeightDp().toPx() }
    val heroScrollProgress: () -> Float = remember(listState, heroIndex, heroHeightPx) {
        {
            when {
                listState.firstVisibleItemIndex < heroIndex -> 0f
                listState.firstVisibleItemIndex > heroIndex -> 1f
                else -> (listState.firstVisibleItemScrollOffset / heroHeightPx)
                    .coerceIn(0f, 1f)
            }
        }
    }

    // D. The top bar floats over the feed: the N logo at rest, morphing
    // into the dynamic greeting once the hero has scrolled away. The
    // account button stays MainActivity's own overlay on the right.
    Box(modifier = modifier.fillMaxSize()) {
        // The top glow sits behind the feed: hidden behind the full-bleed
        // hero at rest, showing through the top of the feed as the hero
        // scrolls away and fades, then fading with the scroll itself.
        HomeTopGlow(
            coverUrls = glowCoverUrls,
            depth = glowDepth,
            visibility = { 1f - heroScrollProgress() },
            modifier = Modifier.fillMaxWidth().height(glowDepth),
        )
        PullToRefresh(
            refreshing = refreshing,
            onRefresh = onRefresh,
            state = pullState,
            modifier = Modifier.fillMaxSize(),
        ) {
        // The top inset the caller measured for the frosted bar — it
        // already includes the status bar inset, so it must not be
        // stacked with an extra statusBarsPadding anywhere below.
        val topInset = (contentPadding.calculateTopPadding() - HOME_TITLE_LIFT).coerceAtLeast(0.dp)
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize()
                // C. Blur di atas greeting tidak sampai ke layar karena
                // hazeChild top bar selama ini cuma punya satu source:
                // AnimatedContent di MainActivity — source itu leluhur
                // top bar, bukan saudara kandungnya, dan di antaranya
                // ada layer AnimatedContent + layerBackdrop kaca cair.
                // Pola standar Haze: source = list ini sendiri, digambar
                // sebelum top bar, satu Box dengan top bar. Source
                // AnimatedContent tetap ada (buat blur tombol back di
                // halaman dalam). Gate sama dengan child-nya: tanpa
                // reader (reduceDynamicBlur), jangan rekam layer.
                .then(
                    if (hazeState != null && !reduceDynamicBlur) {
                        Modifier.hazeSource(hazeState)
                    } else {
                        Modifier
                    },
                ),
            // Bottom only: the top inset is carried by the first item
            // instead, so the hero — when it is first — can run full-bleed
            // to the top edge of the screen.
            contentPadding = PaddingValues(
                bottom = contentPadding.calculateBottomPadding(),
            ),
        ) {
            // The top inset as its own item, unless the hero is first and
            // takes the top edge. Keeps every other first item exactly
            // where the old contentPadding put it.
            if (!heroIsFirst) {
                item { Spacer(Modifier.height(topInset)) }
            }
            // The page is a fixed sequence of slots, not the feed's own
            // order: the caller publishes only the shelf kinds Home has
            // slots for, and each is bucketed here by kind — the first of a
            // kind takes its named slot, the rest of the slotted kinds keep
            // their feed order within theirs. Anything unslotted (a second
            // Listen again, say) still renders, after the named slots:
            // a shelf may sit lower than expected, but it never vanishes.
            val shelves = (state as? UiState.Success)?.data.orEmpty()
            val recentsShelf = shelves.firstOrNull { it.kind() == HomeShelfKind.RECENTS }
            val listenAgainShelf = shelves.firstOrNull {
                it !== recentsShelf && it.kind() == HomeShelfKind.LISTEN_AGAIN
            }
            val dailyRecsShelf = shelves.firstOrNull {
                it !== recentsShelf && it.kind() == HomeShelfKind.DAILY_RECOMMENDATIONS
            }
            val slottedKinds = setOf(
                HomeShelfKind.RECOMMENDED, HomeShelfKind.SIMILAR_TO,
                HomeShelfKind.FROM_COMMUNITY, HomeShelfKind.ALBUMS_FOR_YOU,
                HomeShelfKind.NEW_DISCOVERIES,
            )
            val leftoverShelves = shelves.filter { shelf ->
                shelf !== recentsShelf && shelf !== listenAgainShelf &&
                    shelf !== dailyRecsShelf && shelf.kind() !in slottedKinds &&
                    // YouTube's speed dial lives behind the hero (the
                    // sheet), never as a feed row — the way Mochy hides it.
                    !shelf.isSpeedDial
            }

            // Slot 0 — HERO (bersih, tanpa overlay greeting). Selalu ada
            // bila showHeroSlot: bones saat load pertama, QuietHero saat
            // kosong, kartu saat ada — tidak pernah hilang seperti dulu.
            if (showHeroSlot) {
                item(key = "home:hero") {
                    HomeHeroCarousel(
                        cards = hero,
                        currentSong = currentSong,
                        isPlaying = isPlaying,
                        visible = heroVisible,
                        onItemClick = onItemClick,
                        onTogglePlayPause = onTogglePlayPause,
                        onSummonSpeedDial = onSummonSpeedDial,
                        modifier = Modifier.padding(bottom = 26.dp)
                            .revealOnAppear(
                                key = "home:hero",
                                seenState = revealSeen,
                                delayMillis = revealCascadeDelay(0),
                            ),
                        heroScrollProgress = heroScrollProgress,
                        isLoading = state is UiState.Loading,
                    )
                }
            }
            // Slot 1 — Recents, or its skeleton while the history request
            // is still out.
            if (recentsShelf != null) {
                item(key = "home:recents") {
                    Box(
                        Modifier.fillMaxWidth()
                            .revealOnAppear(
                                key = "home:recents",
                                seenState = revealSeen,
                                delayMillis = revealCascadeDelay(1),
                            ),
                    ) {
                        // Hoisted out of the click lambda below:
                        // localizeShelfTitle is @Composable, so it can
                        // only run here, not on tap.
                        val recentsTitle = localizeShelfTitle(recentsShelf.title)
                        RecentShelf(
                            shelf = recentsShelf,
                            shelfStateFor = shelfStateFor,
                            onItemClick = { item -> onItemClick(item, recentsShelf.title) },
                            onItemLongPress = onItemLongPress,
                            currentSong = currentSong,
                            isPlaying = isPlayingFn,
                            viewType = recentsViewType,
                            onViewTypeToggle = {
                                AppUi.host.setHomeRecentsViewType(
                                    if (recentsViewType == LibraryViewType.LIST) {
                                        LibraryViewType.GRID
                                    } else {
                                        LibraryViewType.LIST
                                    },
                                )
                            },
                            onTitleClick = onSectionTitleClick?.let { show ->
                                {
                                    show(
                                        "recently_played",
                                        recentsTitle,
                                        recentsShelf.items,
                                    )
                                }
                            },
                        )
                    }
                }
            } else if (recentlyPlayedLoading) {
                homeRecentlyPlayedSkeleton()
            }
            // Tahap 6: no mix slots on Home any more — the mixes left
            // with the old slot layout (see the params note above).
            // The rest of Home, in Nhoe's fixed order (tahap 6). Loading
            // and failure still read here, where the feed's answer belongs;
            // on success the page is one computed list, not fixed slots:
            // a section with no data never appears, and a recommender row
            // is spent by kind into its category slots.
            when (state) {
                is UiState.Loading -> {
                    // Recents owns the leading layout while its request is
                    // pending, so the feed behind it starts with ordinary
                    // shelf placeholders rather than another hero card.
                    // (Bila slot hero tampil, bones-nya sudah ada di slot
                    // itu — skeleton feed tidak menggambar hero kedua.)
                    homeFeedSkeleton(firstIsHero = leadHero && !recentlyPlayedLoading && !showHeroSlot)
                }
                is UiState.Error -> item {
                    MessageState(state.message, actionLabel = stringResource(Res.string.retry), onAction = onRetry)
                }
                is UiState.Success -> {
                    // The recommender rows, in arrange() order — Mochy
                    // interleaves its categories in the arranged order, so
                    // each category slot below takes the next row in line
                    // rather than dealing one kind at a time.
                    val categoryQueue = ArrayDeque(recommended)
                    val spent = HashSet<HomeShelf>()
                    fun takeCategory(): HomeShelf? =
                        categoryQueue.removeFirstOrNull()?.also { spent.add(it) }

                    // The feed's own shelves, for the bottom of the page:
                    // the daily recommendations first, then the returning
                    // kinds in HOME_SHELF_KINDS order, then the unslotted.
                    // The similar shelves are not here — they have their
                    // own slot ("Mirip dengan") above the tail.
                    val tailKinds = HOME_SHELF_KINDS.filter { kind ->
                        kind != HomeShelfKind.RECENTS && kind != HomeShelfKind.LISTEN_AGAIN &&
                            kind != HomeShelfKind.DAILY_RECOMMENDATIONS &&
                            kind != HomeShelfKind.SIMILAR_TO &&
                            // From the community is out of Home entirely
                            // (Nhoe, 15:20) — the feed's own community
                            // shelf goes with it, not just the computed list.
                            kind != HomeShelfKind.FROM_COMMUNITY
                    }
                    val feedTail = listOfNotNull(dailyRecsShelf) +
                        tailKinds.flatMap { kind -> shelves.filter { it.kind() == kind } } +
                        leftoverShelves

                    // Nhoe's order, after the hero + recents above — Mochy
                    // (HomeScreen.kt): MostPlayed, a category, History,
                    // History, a category, LiveShows, a category, ArtistList,
                    // a category, AccountPlaylists, a category, DontForget, a
                    // category, MusicVideos, then every category left.
                    val sections = buildList<HomeSection> {
                        if (mostPlayed.isNotEmpty()) add(HomeSection.MostPlayed(mostPlayed))
                        takeCategory()?.let { add(HomeSection.Shelf(it)) }
                        if (history.isNotEmpty()) add(HomeSection.History(history))
                        takeCategory()?.let { add(HomeSection.Shelf(it)) }
                        if (liveShows.isNotEmpty()) add(HomeSection.LiveShows(liveShows))
                        takeCategory()?.let { add(HomeSection.Shelf(it)) }
                        if (artistList.isNotEmpty()) add(HomeSection.ArtistList(artistList))
                        takeCategory()?.let { add(HomeSection.Shelf(it)) }
                        if (accountPlaylists.isNotEmpty()) {
                            add(HomeSection.AccountPlaylists(accountPlaylists))
                        }
                        takeCategory()?.let { add(HomeSection.Shelf(it)) }
                        if (dontForget.isNotEmpty()) add(HomeSection.DontForget(dontForget))
                        takeCategory()?.let { add(HomeSection.Shelf(it)) }
                        if (musicVideos.isNotEmpty()) add(HomeSection.MusicVideos(musicVideos))
                        while (true) {
                            val next = takeCategory() ?: break
                            add(HomeSection.Shelf(next))
                        }
                        listenAgainShelf?.let { add(HomeSection.Shelf(it)) }
                        shelves.filter { it.kind() == HomeShelfKind.SIMILAR_TO }
                            .forEach { add(HomeSection.Shelf(it)) }
                        // The feed tail: first shelf, All Time Hits, the rest.
                        // A page with no slotted shelf at all is a cold-start
                        // page, so its first shelf still leads with the hero
                        // cards, as the feed's first shelf did before.
                        val coldStart = shelves.none { it.kind() in HOME_SHELF_KINDS }
                        feedTail.firstOrNull()?.let {
                            add(HomeSection.FeedShelf(it, firstIsHero = leadHero && coldStart))
                        }
                        if (allTimeHits.isNotEmpty()) add(HomeSection.AllTimeHits(allTimeHits))
                        feedTail.drop(1).forEach { add(HomeSection.FeedShelf(it)) }
                        // Any recommender row the categories never spent
                        // still renders, last — nothing vanishes.
                        recommended.filter { it !in spent }.forEach { add(HomeSection.Shelf(it)) }
                    }

                    sections.forEachIndexed { index, section ->
                        when (section) {
                            is HomeSection.Shelf -> item(key = "home:sec:$index:${section.shelf.title}") {
                                // Hoisted out of the click lambda below:
                                // localizeShelfTitle is @Composable, so it
                                // can only run here, not on tap.
                                val shelfTitle = localizeShelfTitle(section.shelf.title)
                                Box(
                                    Modifier.fillMaxWidth()
                                        .revealOnAppear(
                                            key = "home:sec:$index:${section.shelf.title}",
                                            seenState = revealSeen,
                                            delayMillis = revealCascadeDelay(index),
                                        ),
                                ) {
                                    HomeShelfSection(
                                        shelf = section.shelf,
                                        shelfStateFor = shelfStateFor,
                                        onItemClick = { item -> onItemClick(item, section.shelf.title) },
                                        onItemLongPress = onItemLongPress,
                                        currentSong = currentSong,
                                        isPlaying = isPlayingFn,
                                        // Chevron Mochy-style: a shelf with
                                        // somewhere to go shows the chevron —
                                        // a Similar-To shelf, or any shelf
                                        // carrying a browse id (artist and
                                        // genre rows). A shelf with neither
                                        // keeps the plain title.
                                        onTitleClick = if (section.shelf.kind() == HomeShelfKind.SIMILAR_TO ||
                                            section.shelf.moreBrowseId != null
                                        ) {
                                            onShelfTitleClick?.let { go ->
                                                { go(section.shelf) }
                                            } ?: onSectionTitleClick?.let { show ->
                                                {
                                                    show(
                                                        "shelf:${section.shelf.title}",
                                                        shelfTitle,
                                                        section.shelf.items,
                                                    )
                                                }
                                            }
                                        } else {
                                            null
                                        },
                                    )
                                }
                            }
                            is HomeSection.MostPlayed -> item(key = "home:sec:$index:most-played") {
                                val sectionTitle = stringResource(Res.string.home_most_played)
                                Box(
                                    Modifier.fillMaxWidth()
                                        .revealOnAppear(
                                            key = "home:sec:$index:most-played",
                                            seenState = revealSeen,
                                            delayMillis = revealCascadeDelay(index),
                                        ),
                                ) {
                                    MostPlayedSection(
                                        items = section.items,
                                        onItemClick = { item -> onItemClick(item, sectionTitle) },
                                        onItemLongPress = onItemLongPress,
                                        currentSong = currentSong,
                                        isPlaying = isPlayingFn,
                                        onTitleClick = onSectionTitleClick?.let { show ->
                                            { show("most_played", sectionTitle, section.items) }
                                        },
                                    )
                                }
                            }
                            is HomeSection.History -> item(key = "home:sec:$index:history") {
                                val sectionTitle = stringResource(Res.string.home_history)
                                Box(
                                    Modifier.fillMaxWidth()
                                        .revealOnAppear(
                                            key = "home:sec:$index:history",
                                            seenState = revealSeen,
                                            delayMillis = revealCascadeDelay(index),
                                        ),
                                ) {
                                    HomeHistorySection(
                                        title = sectionTitle,
                                        shelfStateFor = shelfStateFor,
                                        items = section.songs.map { song ->
                                            ShelfItem(
                                                song.title, song.artist, song.thumbnailUrl,
                                                song.videoId, song.albumId,
                                            )
                                        },
                                        onItemClick = { item -> onItemClick(item, sectionTitle) },
                                        onItemLongPress = onItemLongPress,
                                        currentSong = currentSong,
                                        isPlaying = isPlayingFn,
                                        onTitleClick = onHistoryTitleClick,
                                    )
                                }
                            }
                            is HomeSection.LiveShows -> item(key = "home:sec:$index:live") {
                                val sectionTitle = stringResource(Res.string.home_live_shows)
                                Box(
                                    Modifier.fillMaxWidth()
                                        .revealOnAppear(
                                            key = "home:sec:$index:live",
                                            seenState = revealSeen,
                                            delayMillis = revealCascadeDelay(index),
                                        ),
                                ) {
                                    HomeVideoSection(
                                        title = sectionTitle,
                                        videos = section.videos,
                                        currentSong = currentSong,
                                        isPlaying = isPlayingFn,
                                        onItemClick = { item -> onItemClick(item, sectionTitle) },
                                        onItemLongPress = onItemLongPress,
                                        onTitleClick = onSectionTitleClick?.let { show ->
                                            {
                                                show(
                                                    "live_shows",
                                                    sectionTitle,
                                                    section.videos.map { it.item },
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                            is HomeSection.ArtistList -> item(key = "home:sec:$index:artists") {
                                val sectionTitle = stringResource(Res.string.home_artist_list)
                                Box(
                                    Modifier.fillMaxWidth()
                                        .revealOnAppear(
                                            key = "home:sec:$index:artists",
                                            seenState = revealSeen,
                                            delayMillis = revealCascadeDelay(index),
                                        ),
                                ) {
                                    HomeArtistListSection(
                                        artistList = section.groups,
                                        shelfStateFor = shelfStateFor,
                                        onArtistClick = { group ->
                                            onArtistClick?.invoke(group)
                                                ?: group.artistId?.let { id ->
                                                    onItemClick(
                                                        ShelfItem(
                                                            title = group.artistName,
                                                            subtitle = "",
                                                            thumbnailUrl = group.artistThumbnailUrl,
                                                            videoId = null,
                                                            browseId = id,
                                                        ),
                                                        sectionTitle,
                                                    )
                                                }
                                        },
                                        onItemClick = { item -> onItemClick(item, sectionTitle) },
                                        onItemLongPress = onItemLongPress,
                                    )
                                }
                            }
                            is HomeSection.AccountPlaylists -> item(key = "home:sec:$index:playlists") {
                                val sectionTitle = stringResource(Res.string.home_account_playlists)
                                Box(
                                    Modifier.fillMaxWidth()
                                        .revealOnAppear(
                                            key = "home:sec:$index:playlists",
                                            seenState = revealSeen,
                                            delayMillis = revealCascadeDelay(index),
                                        ),
                                ) {
                                    HomeShelfSection(
                                        shelf = HomeShelf(
                                            title = sectionTitle,
                                            items = section.items,
                                        ),
                                        shelfStateFor = shelfStateFor,
                                        onItemClick = { item -> onItemClick(item, sectionTitle) },
                                        onItemLongPress = onItemLongPress,
                                        currentSong = currentSong,
                                        isPlaying = isPlayingFn,
                                        titleContent = {
                                            HomeAccountHeader(
                                                title = sectionTitle,
                                                accountThumbnailUrl = accountThumbnailUrl,
                                                accountName = accountName,
                                            )
                                        },
                                    )
                                }
                            }
                            is HomeSection.MusicVideos -> item(key = "home:sec:$index:videos") {
                                val sectionTitle = stringResource(Res.string.home_music_videos)
                                Box(
                                    Modifier.fillMaxWidth()
                                        .revealOnAppear(
                                            key = "home:sec:$index:videos",
                                            seenState = revealSeen,
                                            delayMillis = revealCascadeDelay(index),
                                        ),
                                ) {
                                    HomeVideoSection(
                                        title = sectionTitle,
                                        videos = section.videos,
                                        currentSong = currentSong,
                                        isPlaying = isPlayingFn,
                                        onItemClick = { item -> onItemClick(item, sectionTitle) },
                                        onItemLongPress = onItemLongPress,
                                        onTitleClick = onSectionTitleClick?.let { show ->
                                            {
                                                show(
                                                    "music_videos",
                                                    sectionTitle,
                                                    section.videos.map { it.item },
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                            is HomeSection.DontForget -> item(key = "home:sec:$index:dont-forget") {
                                val sectionTitle = stringResource(Res.string.home_dont_forget)
                                Box(
                                    Modifier.fillMaxWidth()
                                        .revealOnAppear(
                                            key = "home:sec:$index:dont-forget",
                                            seenState = revealSeen,
                                            delayMillis = revealCascadeDelay(index),
                                        ),
                                ) {
                                    HomeShelfSection(
                                        shelf = HomeShelf(
                                            title = sectionTitle,
                                            items = section.items,
                                        ),
                                        shelfStateFor = shelfStateFor,
                                        onItemClick = { item -> onItemClick(item, sectionTitle) },
                                        onItemLongPress = onItemLongPress,
                                        currentSong = currentSong,
                                        isPlaying = isPlayingFn,
                                        onTitleClick = onSectionTitleClick?.let { show ->
                                            { show("dont_forget", sectionTitle, section.items) }
                                        },
                                    )
                                }
                            }
                            is HomeSection.FeedShelf -> item(key = "home:sec:$index:feed:${section.shelf.title}") {
                                // Hoisted out of the click lambda below:
                                // localizeShelfTitle is @Composable, so it
                                // can only run here, not on tap.
                                val shelfTitle = localizeShelfTitle(section.shelf.title)
                                Box(
                                    Modifier.fillMaxWidth()
                                        .revealOnAppear(
                                            key = "home:sec:$index:feed:${section.shelf.title}",
                                            seenState = revealSeen,
                                            delayMillis = revealCascadeDelay(index),
                                        ),
                                ) {
                                    if (section.firstIsHero) {
                                        HeroShelf(
                                            shelf = section.shelf,
                                            shelfStateFor = shelfStateFor,
                                            onItemClick = { item -> onItemClick(item, section.shelf.title) },
                                            onItemLongPress = onItemLongPress,
                                            currentSong = currentSong,
                                            isPlaying = isPlayingFn,
                                        )
                                    } else {
                                        HomeShelfSection(
                                            shelf = section.shelf,
                                            shelfStateFor = shelfStateFor,
                                            onItemClick = { item -> onItemClick(item, section.shelf.title) },
                                            onItemLongPress = onItemLongPress,
                                            currentSong = currentSong,
                                            isPlaying = isPlayingFn,
                                            // Chevron: sama seperti Shelf di
                                            // atas — baris yang punya tujuan
                                            // (Similar-To atau browse id) yang
                                            // punya halaman detail.
                                            onTitleClick = if (section.shelf.kind() == HomeShelfKind.SIMILAR_TO ||
                                                section.shelf.moreBrowseId != null
                                            ) {
                                                onShelfTitleClick?.let { go ->
                                                    { go(section.shelf) }
                                                } ?: onSectionTitleClick?.let { show ->
                                                    {
                                                        show(
                                                            "feed:${section.shelf.title}",
                                                            shelfTitle,
                                                            section.shelf.items,
                                                        )
                                                    }
                                                }
                                            } else {
                                                null
                                            },
                                        )
                                    }
                                }
                            }
                            is HomeSection.AllTimeHits -> item(key = "home:sec:$index:hits") {
                                val sectionTitle = stringResource(Res.string.home_all_time_hits)
                                Box(
                                    Modifier.fillMaxWidth()
                                        .revealOnAppear(
                                            key = "home:sec:$index:hits",
                                            seenState = revealSeen,
                                            delayMillis = revealCascadeDelay(index),
                                        ),
                                ) {
                                    HomeAllTimeHitsSection(
                                        hits = section.items,
                                        currentSong = currentSong,
                                        isPlaying = isPlayingFn,
                                        onItemClick = { item -> onItemClick(item, sectionTitle) },
                                        onItemLongPress = onItemLongPress,
                                        onTitleClick = onSectionTitleClick?.let { show ->
                                            { show("all_time_hits", sectionTitle, section.items) }
                                        },
                                    )
                                }
                            }
                        }
                    }
                    if (loadingMore) homeFeedMoreSkeleton()
                }
            }
        }
    }
    // TOP BAR (Sticky & Morphing, spek Mochy: saklar biner, logo 34dp,
    // sapaan 32sp, satu pil akun 36dp yang selalu tampil)
    HomeTopBar(
        title = title,
        progress = heroScrollProgress,
        accountThumbnailUrl = accountThumbnailUrl,
        onAccountClick = onAccountClick,
        hazeState = hazeState,
        reduceDynamicBlur = reduceDynamicBlur,
    )
    }

    if (onLoadMore != null && state is UiState.Success) {
        val loadMore by rememberUpdatedState(onLoadMore)
        // Re-checked on every layout change, rather than on the rising edge of
        // "the tail is in view". A page that appends only a shelf or two leaves
        // the list still near its end, so an edge-triggered effect would never
        // fire a second time: the feed dead-ended at the bottom with no
        // skeleton and no request in flight to explain it. Restarting on
        // [loadingMore] re-checks the moment a page settles, so the next one is
        // asked for while the tail is still on screen to show it loading.
        LaunchedEffect(listState, loadingMore) {
            snapshotFlow {
                val layout = listState.layoutInfo
                (layout.visibleItemsInfo.lastOrNull()?.index ?: -1) to layout.totalItemsCount
            }.collect { (lastVisible, total) ->
                if (!loadingMore && total > 0 && lastVisible >= total - 3) loadMore()
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    title: String?,
    progress: () -> Float,
    accountThumbnailUrl: String?,
    onAccountClick: (() -> Unit)?,
    hazeState: HazeState?,
    reduceDynamicBlur: Boolean,
) {
    val p by remember { derivedStateOf { progress().coerceIn(0f, 1f) } }

    // Mochy: saklar biner di tengah scroll (p > 0.5), bukan fade kontinu —
    // transisi selalu selesai (tween 600ms), logo dan sapaan tidak pernah
    // berhenti setengah jalan.
    val isScrolled = p > 0.5f
    val topBarProgress by animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "homeTopBarProgress",
    )

    // Blur kaca ala Mochy (ProgressiveGlassBackground): radius ikut
    // progres scroll (0 saat hero di atas, 36dp saat sudah scroll —
    // dinaikkan dari 24dp atas izin Nhoe, supaya sapaan terbaca jelas
    // di atas gambar hero saat scroll).
    // Haze cuma jalan kalau halamannya ada di subtree hazeSource
    // (MainActivity) dan user tidak mematikan blur dinamis.
    //
    // Blur + scrim tidak berhenti di tepi bawah bar — keduanya memudar
    // sampai transparan di ekor 36dp di bawah bar, jadi tidak ada lagi
    // garis "kotak" tempat bar berakhir. Scrim ikut stop Mochy
    // (0.9 → 0.6 → 0.3 → transparan), bukan berhenti di 0.2.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (hazeState != null && !reduceDynamicBlur) {
                    Modifier.hazeChild(
                        state = hazeState,
                        style = HazeStyle(
                            backgroundColor = Color.Transparent,
                            tint = null,
                            blurRadius = 36.dp * p,
                            noiseFactor = 0f,
                        ),
                    ) {
                        // Blur progresif: penuh di atas, habis di ujung ekor.
                        progressive = HazeProgressive.verticalGradient(
                            startIntensity = 1f,
                            endIntensity = 0f,
                        )
                    }
                } else {
                    Modifier
                },
            )
            .background(
                Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.9f * p),
                    0.35f to Color.Black.copy(alpha = 0.6f * p),
                    0.7f to Color.Black.copy(alpha = 0.3f * p),
                    1f to Color.Black.copy(alpha = 0f),
                ),
            )
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(start = 36.dp, end = 30.dp, top = 14.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Logo N dan sapaan menumpuk di satu Box: logo memudar +
            // mengecil + nge-blur keluar, sapaan muncul + nge-blur masuk.
            // weight(1f, fill = false) memberi sapaan batas lebar sisa
            // (ikon akun tidak pernah ketabrak): sapaan panjang di-marquee
            // (jalan ke kiri) — "Selamat siang!" muat penuh di 24sp, jadi
            // tidak jalan; yang panjang jalan sampai habis lalu balik.
            Box(
                modifier = Modifier.weight(1f, fill = false),
                contentAlignment = Alignment.CenterStart,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_logo),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .height(30.dp)
                        .aspectRatio(7204f / 6284f)
                        .graphicsLayer {
                            alpha = 1f - topBarProgress
                            val s = 1f - topBarProgress * 0.25f
                            scaleX = s
                            scaleY = s
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            renderEffect = if (topBarProgress > 0f) {
                                BlurEffect(topBarProgress * 15f, topBarProgress * 15f)
                            } else {
                                null
                            }
                        },
                )
                if (title != null) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.06).em,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Visible,
                        modifier = Modifier.basicMarquee(velocity = 40.dp, repeatDelayMillis = 1000).graphicsLayer {
                            alpha = topBarProgress
                            renderEffect = if (topBarProgress < 1f) {
                                BlurEffect(
                                    (1f - topBarProgress) * 15f,
                                    (1f - topBarProgress) * 15f,
                                )
                            } else {
                                null
                            }
                        },
                    )
                }
            }

            // Avatar akun di header dihapus: pojok kanan atas milik
            // lonceng notifikasi dari bar atas, profil rumahnya di Anda.
            Spacer(Modifier.width(48.dp))
        }
        // Ekor fade: 36dp tanpa konten, tempat blur + scrim habis —
        // garis keras di ujung bar hilang.
        Spacer(Modifier.height(36.dp))
    }
}


/** Recents as Mochy's three-row track grid: columns of three song rows that snap into place. */
@Composable
private fun RecentShelf(
    shelf: HomeShelf,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)?,
    currentSong: Song?,
    isPlaying: () -> Boolean,
    viewType: LibraryViewType,
    onViewTypeToggle: () -> Unit,
    onTitleClick: (() -> Unit)? = null,
    /**
     * One horizontal scroll state per shelf, keyed by shelf title — the
     * caller's map, so a shelf keeps its position across detail
     * round-trips. Null (desktop) keeps the old per-row remembered state.
     * Only the grid view uses it now: the list view is a [HomeTrackGrid]
     * with its own grid state, so its position doesn't survive a
     * round-trip the way a row's does.
     */
    shelfStateFor: ((String) -> LazyListState)? = null,
) {
    Column(Modifier.padding(bottom = 26.dp)) {
        RecentSectionHeader(
            title = localizeShelfTitle(shelf.title),
            subtitle = shelf.subtitle,
            viewType = viewType,
            onViewTypeToggle = onViewTypeToggle,
            onTitleClick = onTitleClick,
        )
        val isCurrentItem = shelf.items.playingItemMatcher(currentSong)
        if (viewType == LibraryViewType.LIST) {
            BoxWithConstraints {
                val columnWidth = homeTrackColumnWidth(maxWidth)
                HomeTrackGrid(
                    items = shelf.items,
                    state = rememberLazyGridState(),
                    rowSpacing = 6.dp,
                    columnWidth = columnWidth,
                    key = { index, item -> "recents_${index}_${item.videoId ?: item.title}" },
                ) { _, item ->
                    RecentTrackRow(
                        item = item,
                        onClick = { onItemClick(item) },
                        onLongPress = onItemLongPress?.let { { it(item) } },
                        isCurrent = isCurrentItem(item),
                        isPlaying = { isCurrentItem(item) && isPlaying() },
                    )
                }
            }
        } else {
            BoxWithConstraints {
                val cardWidth = heroCardWidth(maxWidth)
                val itemKeys = remember(shelf.items) { shelfItemKeys(shelf.items) }
                ShelfRow(
                    contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    state = shelfStateFor?.invoke(shelf.title) ?: rememberLazyListState(),
                ) {
                    itemsIndexed(shelf.items, key = { index, _ -> itemKeys[index] }) { _, item ->
                        HeroCard(
                            item = item,
                            onClick = { onItemClick(item) },
                            onLongPress = onItemLongPress?.let { { it(item) } },
                            modifier = Modifier.width(cardWidth),
                            isCurrent = isCurrentItem(item),
                            isPlaying = { isCurrentItem(item) && isPlaying() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentSectionHeader(
    title: String,
    subtitle: String,
    viewType: LibraryViewType,
    onViewTypeToggle: () -> Unit,
    onTitleClick: (() -> Unit)? = null,
) {
    HomeSectionTitle(
        title = title,
        label = subtitle.takeIf { it.isNotBlank() },
        onClick = onTitleClick,
        trailing = {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onViewTypeToggle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (viewType == LibraryViewType.LIST) {
                        NoevxIcons.GridView
                    } else {
                        NoevxIcons.ListView
                    },
                    contentDescription = stringResource(
                        if (viewType == LibraryViewType.LIST) {
                            Res.string.switch_to_grid_view
                        } else {
                            Res.string.switch_to_list_view
                        },
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp),
                )
            }
        },
    )
}

@Composable
private fun RecentTrackRow(
    item: ShelfItem,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)?,
    isCurrent: Boolean,
    isPlaying: () -> Boolean,
) {
    HomeTrackRow(
        thumbnailUrl = item.thumbnailUrl,
        title = item.title,
        subtitle = item.subtitle,
        isActive = isCurrent,
        isPlaying = isPlaying,
        onClick = onClick,
        onLongClick = onLongPress,
        // The "..." button opens the same menu a long press does.
        onMoreClick = onLongPress,
    )
}

/**
 * One row of Recents' four-to-a-column pager. Public so the desktop artist page
 * can list its top songs the same way.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CompactTrackRow(
    title: String,
    subtitle: String,
    thumbnailUrl: String?,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)?,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
) = CompactTrackRow(
    title, subtitle, thumbnailUrl, onClick, onLongPress, isCurrent, { isPlaying },
)

// isPlaying is read only inside the indicator, so a play or pause doesn't
// recompose every row.
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CompactTrackRow(
    title: String,
    subtitle: String,
    thumbnailUrl: String?,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)?,
    isCurrent: Boolean = false,
    isPlaying: () -> Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .contextClick(onLongPress)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp)) {
            AsyncImage(
                model = thumbnailUrl.artworkAt(ROW_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .thumbnailBorder(RoundedCornerShape(7.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
            if (isCurrent) HomePlayingIndicator(isActive = true, isPlaying = isPlaying, modifier = Modifier.align(Alignment.Center))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isCurrent) PlayingAccent else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (onLongPress != null) {
            RowMoreButton(onClick = onLongPress)
        }
    }
}

/**
 * Listen now's large heading, with the wordmark stacked above it.
 *
 * Only the home tab carries it — the top bar no longer shows the logo, so this
 * is where the app's mark lives. Its height is taken from the heading's own
 * font size rather than a fixed dp, so the two keep their proportion under the
 * system font scale.
 */
@Composable
private fun HomeTitle(
    title: String,
    modifier: Modifier = Modifier,
    style: TextStyle? = null,
    overlay: Boolean = false,
    horizontalPadding: Dp = PAGE_GUTTER,
) {
    val resolvedStyle = style ?: MaterialTheme.typography.displayLarge
    val logoHeight = with(LocalDensity.current) { (resolvedStyle.fontSize * LOGO_TO_FONT).toDp() }
    // White in overlay so it reads on the hero's dark scrim in any theme.
    val color = if (overlay) Color.White else MaterialTheme.colorScheme.onBackground
    Column(modifier = modifier.padding(horizontal = horizontalPadding, vertical = 8.dp)) {
        Icon(
            painter = painterResource(Res.drawable.ic_logo),
            contentDescription = null,
            tint = color,
            modifier = Modifier
                .padding(bottom = 14.dp)
                .height(logoHeight)
                .aspectRatio(LOGO_ASPECT),
        )
        Text(
            text = title,
            style = resolvedStyle,
            color = color,
            maxLines = 3,
        )
    }
}

/** The wordmark's height against the heading's font size. */
private const val LOGO_TO_FONT = 0.9f

/** ic_logo's viewport, 7204 x 6284 — the glyph cropped to its own bounds. */
private const val LOGO_ASPECT = 7204f / 6284f

/**
 * Shared by the home feed, Explore and Library so headings line up across tabs.
 *
 * [onShowAll] is only ever set on Library, whose rows stop at five cards
 * rather than running the shelf's whole length — see [LibraryGridShelf].
 * Home and Explore never pass it, so their heading is unchanged.
 */
@Composable
fun SectionHeader(title: String, subtitle: String = "", onShowAll: (() -> Unit)? = null) {
    val displayTitle = localizeShelfTitle(title)
    val displaySubtitle = localizeShelfSubtitle(subtitle)
    Row(
        modifier = Modifier
            .padding(horizontal = PAGE_GUTTER, vertical = 10.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (displaySubtitle.isNotBlank()) {
                Text(
                    text = displaySubtitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (onShowAll != null) {
            Text(
                text = stringResource(Res.string.show_all),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clickable(onClick = onShowAll)
                    .padding(start = 12.dp, top = 4.dp, bottom = 4.dp),
            )
        }
    }
}
@Composable
internal fun localizeShelfTitle(title: String): String {
    val trimmed = title.trim()
    return when {
        trimmed.equals("Recents", ignoreCase = true) ||
            trimmed.equals("Recently played", ignoreCase = true) ||
            trimmed.equals("Gần đây", ignoreCase = true) ||
            trimmed.equals("最近", ignoreCase = true) ->
            stringResource(Res.string.shelf_recents)
        trimmed.equals("Playlists", ignoreCase = true) ||
            trimmed.equals("Danh sách phát", ignoreCase = true) ||
            trimmed.equals("再生リスト", ignoreCase = true) ->
            stringResource(Res.string.playlists)
        trimmed.equals("Albums", ignoreCase = true) ||
            trimmed.equals("Album", ignoreCase = true) ||
            trimmed.equals("アルバム", ignoreCase = true) ->
            stringResource(Res.string.albums)
        trimmed.equals("Artists", ignoreCase = true) ||
            trimmed.equals("Nghệ sĩ", ignoreCase = true) ||
            trimmed.equals("アーティスト", ignoreCase = true) ->
            stringResource(Res.string.artists)
        trimmed.equals("Subscriptions", ignoreCase = true) ||
            trimmed.equals("Đã đăng ký", ignoreCase = true) ||
            trimmed.equals("登録チャンネル", ignoreCase = true) ->
            stringResource(Res.string.subscriptions)
        trimmed.equals("Trending community playlists", ignoreCase = true) ||
            trimmed.equals("Danh sách phát cộng đồng thịnh hành", ignoreCase = true) ||
            trimmed.equals("Danh sách phát thịnh hành trong cộng đồng người dùng", ignoreCase = true) ||
            trimmed.equals("急上昇のコミュニティ再生リスト", ignoreCase = true) ->
            stringResource(Res.string.shelf_trending_community_playlists)
        trimmed.equals("Featured playlists for you", ignoreCase = true) ||
            trimmed.equals("Danh sách phát đề xuất cho bạn", ignoreCase = true) ||
            trimmed.equals("Danh sách phát nổi bật dành cho bạn", ignoreCase = true) ||
            trimmed.equals("おすすめの再生リスト", ignoreCase = true) ->
            stringResource(Res.string.shelf_featured_playlists_for_you)
        trimmed.equals("Quick picks", ignoreCase = true) ||
            trimmed.equals("Lựa chọn nhanh", ignoreCase = true) ||
            trimmed.equals("Chọn nhanh đài phát", ignoreCase = true) ||
            trimmed.equals("クイック ミックス", ignoreCase = true) ->
            stringResource(Res.string.shelf_quick_picks)
        trimmed.equals("Listen again", ignoreCase = true) ||
            trimmed.equals("Nghe lại", ignoreCase = true) ||
            trimmed.equals("もう一度聴く", ignoreCase = true) ->
            stringResource(Res.string.shelf_listen_again)
        trimmed.equals("Mixed for you", ignoreCase = true) ||
            trimmed.equals("Dành riêng cho bạn", ignoreCase = true) ||
            trimmed.equals("ミックス", ignoreCase = true) ->
            stringResource(Res.string.shelf_mixed_for_you)
        trimmed.startsWith("Similar to", ignoreCase = true) -> {
            val rest = trimmed.substring(10).trim()
            stringResource(Res.string.shelf_similar_to, rest)
        }
        trimmed.startsWith("Tương tự như", ignoreCase = true) -> {
            val rest = trimmed.substring(12).trim()
            stringResource(Res.string.shelf_similar_to, rest)
        }
        trimmed.equals("Forgotten favorites", ignoreCase = true) ||
            trimmed.equals("Giai điệu quen thuộc", ignoreCase = true) ||
            trimmed.equals("よく聴いたお気に入りの曲", ignoreCase = true) ->
            stringResource(Res.string.shelf_forgotten_favorites)
        trimmed.equals("Recommended music videos", ignoreCase = true) ||
            trimmed.equals("Video âm nhạc đề xuất", ignoreCase = true) ||
            trimmed.equals("おすすめのミュージック ビデオ", ignoreCase = true) ->
            stringResource(Res.string.shelf_recommended_music_videos)
        trimmed.equals("From your library", ignoreCase = true) ||
            trimmed.equals("Từ thư viện của bạn", ignoreCase = true) ||
            trimmed.equals("ライブラリから", ignoreCase = true) ->
            stringResource(Res.string.shelf_from_your_library)
        trimmed.equals("Charts", ignoreCase = true) ||
            trimmed.equals("Bảng xếp hạng", ignoreCase = true) ||
            trimmed.equals("チャート", ignoreCase = true) ->
            stringResource(Res.string.shelf_charts)
        trimmed.equals("New releases", ignoreCase = true) ||
            trimmed.equals("Bản phát hành mới", ignoreCase = true) ||
            trimmed.equals("最新リリース", ignoreCase = true) ->
            stringResource(Res.string.shelf_new_releases)
        trimmed.equals("Top music videos", ignoreCase = true) ||
            trimmed.equals("Video âm nhạc hàng đầu", ignoreCase = true) ||
            trimmed.equals("人気のミュージック ビデオ", ignoreCase = true) ->
            stringResource(Res.string.shelf_top_music_videos)
        trimmed.equals("For you", ignoreCase = true) ||
            trimmed.equals("Dành cho bạn", ignoreCase = true) ||
            trimmed.equals("あなたへのおすすめ", ignoreCase = true) ->
            stringResource(Res.string.shelf_for_you)
        trimmed.equals("Hits today", ignoreCase = true) ||
            trimmed.equals("Today's Hits", ignoreCase = true) ||
            trimmed.equals("Bản hit hôm nay", ignoreCase = true) ||
            trimmed.equals("今日のヒット曲", ignoreCase = true) ->
            stringResource(Res.string.shelf_hits_today)
        trimmed.equals("Artists on the rise", ignoreCase = true) ||
            trimmed.equals("Nghệ sĩ đang lên", ignoreCase = true) ->
            stringResource(Res.string.shelf_artists_on_the_rise)
        trimmed.equals("Concerts", ignoreCase = true) ||
            trimmed.equals("Buổi hòa nhạc", ignoreCase = true) ||
            trimmed.equals("コンサート", ignoreCase = true) ->
            stringResource(Res.string.shelf_concerts)
        trimmed.startsWith("Shorts", ignoreCase = true) ||
            trimmed.equals("Shorts nổi bật", ignoreCase = true) ||
            trimmed.equals("ショート", ignoreCase = true) ->
            stringResource(Res.string.shelf_shorts)
        trimmed.equals("Trending", ignoreCase = true) ||
            trimmed.equals("Thịnh hành", ignoreCase = true) ||
            trimmed.equals("急上昇", ignoreCase = true) ->
            stringResource(Res.string.shelf_trending)
        else -> title
    }
}
@Composable
internal fun localizeShelfSubtitle(subtitle: String): String {
    val trimmed = subtitle.trim()
    return when {
        trimmed.equals("TOP TUNES RIGHT NOW", ignoreCase = true) ||
            trimmed.equals("Top tunes right now", ignoreCase = true) ||
            trimmed.equals("Giai điệu hàng đầu hiện nay", ignoreCase = true) ||
            trimmed.equals("注目の曲", ignoreCase = true) ->
            stringResource(Res.string.shelf_top_tunes_right_now)
        trimmed.equals("From the community", ignoreCase = true) ||
            trimmed.equals("Từ cộng đồng", ignoreCase = true) ||
            trimmed.equals("コミュニティより", ignoreCase = true) ->
            stringResource(Res.string.shelf_from_the_community)
        trimmed.equals("YouTube Charts", ignoreCase = true) ||
            trimmed.equals("Bảng xếp hạng YouTube", ignoreCase = true) ||
            trimmed.equals("YouTube チャート", ignoreCase = true) ->
            stringResource(Res.string.shelf_youtube_charts)
        else -> subtitle
    }
}

@Composable
internal fun localizeCardSubtitle(subtitle: String): String {
    if (subtitle.isBlank()) return subtitle
    val delimiter = " • "
    val parts = subtitle.split(delimiter)
    val songLabel = stringResource(Res.string.shelf_song_item)
    val singleLabel = stringResource(Res.string.shelf_single)
    val chartLabel = stringResource(Res.string.shelf_chart)
    val playlistLabel = stringResource(Res.string.playlist)
    val localizedParts = parts.map { part ->
        val trimmed = part.trim()
        val lower = trimmed.lowercase(Locale.ROOT)
        when {
            trimmed.equals("Song", ignoreCase = true) || trimmed.equals("Titre", ignoreCase = true) ||
                trimmed.equals("Bài hát", ignoreCase = true) || trimmed.equals("曲", ignoreCase = true) -> songLabel
            trimmed.equals("Single", ignoreCase = true) || trimmed.equals("Đĩa đơn", ignoreCase = true) ||
                trimmed.equals("シングル", ignoreCase = true) -> singleLabel
            trimmed.equals("Chart", ignoreCase = true) || trimmed.equals("Bảng xếp hạng", ignoreCase = true) ||
                trimmed.equals("チャート", ignoreCase = true) -> chartLabel
            trimmed.equals("Playlist", ignoreCase = true) || trimmed.equals("Danh sách phát", ignoreCase = true) ||
                trimmed.equals("再生リスト", ignoreCase = true) -> playlistLabel
            lower.endsWith(" views") || lower.endsWith(" view") || lower.endsWith(" lượt xem") ||
                lower.endsWith(" 回視聴") || lower.endsWith("回視聴") -> {
                val count = trimmed.substringBeforeLast(' ', "").trim()
                if (count.any { it.isDigit() }) stringResource(Res.string.card_views_format, count) else part
            }
            lower.endsWith(" plays") || lower.endsWith(" play") || lower.endsWith(" lượt phát") ||
                lower.endsWith(" 回再生") || lower.endsWith("回再生") -> {
                val count = trimmed.substringBeforeLast(' ', "").trim()
                if (count.any { it.isDigit() }) stringResource(Res.string.card_plays_format, count) else part
            }
            lower.endsWith(" songs") || lower.endsWith(" song") || lower.endsWith(" bài hát") ||
                lower.endsWith(" 曲") || lower.endsWith("曲") -> {
                val count = trimmed.substringBeforeLast(' ', "").trim()
                if (count.any { it.isDigit() }) stringResource(Res.string.card_songs_format, count) else part
            }
            else -> part
        }
    }
    return localizedParts.joinToString(delimiter)
}

@Composable
private fun HeroShelf(
    shelf: HomeShelf,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)? = null,
    currentSong: Song? = null,
    isPlaying: () -> Boolean = { false },
    /**
     * One horizontal scroll state per shelf, keyed by shelf title — the
     * caller's map, so a shelf keeps its position across detail
     * round-trips. Null (desktop) keeps the old per-row remembered state.
     */
    shelfStateFor: ((String) -> LazyListState)? = null,
) {
    Column(Modifier.padding(bottom = 26.dp)) {
        HomeSectionTitle(
            title = localizeShelfTitle(shelf.title),
            label = localizeShelfSubtitle(shelf.subtitle).takeIf { it.isNotBlank() },
        )
        val isCurrentItem = shelf.items.playingItemMatcher(currentSong)
        // Measured rather than taken as a share of the parent, because the card
        // has a ceiling as well as a fraction — see [heroCardWidth]. A fixed
        // width is also the only one of the two the aspect ratio below can turn
        // into a height, so the card keeps its shape however it was arrived at.
        BoxWithConstraints {
            val cardWidth = heroCardWidth(maxWidth)
            val itemKeys = remember(shelf.items) { shelfItemKeys(shelf.items) }
            ShelfRow(
                state = shelfStateFor?.invoke(shelf.title) ?: rememberLazyListState(),
                contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                itemsIndexed(shelf.items, key = { index, _ -> itemKeys[index] }) { _, item ->
                    HeroCard(
                        item = item,
                        onClick = { onItemClick(item) },
                        onLongPress = onItemLongPress?.let { { it(item) } },
                        modifier = Modifier.width(cardWidth),
                        isCurrent = isCurrentItem(item),
                        isPlaying = { isCurrentItem(item) && isPlaying() },
                    )
                }
            }
        }
    }
}

/** Big card: artwork with the caption laid over a scrim, as on Listen Now. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HeroCard(
    item: ShelfItem,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    isCurrent: Boolean = false,
    isPlaying: () -> Boolean = { false },
) {
    Box(
        modifier = modifier
            .aspectRatio(HERO_CARD_RATIO)
            .clip(RoundedCornerShape(18.dp))
            .thumbnailBorder(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .contextClick(onLongPress),
    ) {
        AsyncImage(
            model = item.thumbnailUrl.artworkAt(HEADER_ART_PX),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (isCurrent) HomePlayingIndicator(isActive = true, isPlaying = isPlaying, modifier = Modifier.align(Alignment.Center))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)),
                    ),
                )
                .padding(start = 16.dp, end = 16.dp, top = 34.dp, bottom = 14.dp),
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleLarge,
                color = if (isCurrent) PlayingAccent else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.subtitle.isNotBlank()) {
                val displaySubtitle = localizeCardSubtitle(item.subtitle)
                Text(
                    text = displaySubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * [leadingCard] rides at the head of the row, ahead of the content — the
 * Library tab's "New playlist" tile, which belongs among the playlists rather
 * than in a bar somewhere above them. [onItemLongPress] opens the album /
 * playlist menu, and is null only where a card points at something with no
 * track list behind it to act on.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Shelf(
    shelf: HomeShelf,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)? = null,
    leadingCard: (@Composable () -> Unit)? = null,
    currentSong: Song? = null,
    isPlaying: Boolean = false,
    /**
     * One horizontal scroll state per shelf, keyed by shelf title — the
     * caller's map, so a shelf keeps its position across detail
     * round-trips. Null (desktop) keeps the old per-row remembered state.
     */
    shelfStateFor: ((String) -> LazyListState)? = null,
) {
    Column(Modifier.padding(bottom = 26.dp)) {
        SectionHeader(shelf.title, shelf.subtitle)
        val isCurrentItem = shelf.items.playingItemMatcher(currentSong)
        val itemKeys = remember(shelf.items) { shelfItemKeys(shelf.items) }
        ShelfRow(
            contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            state = shelfStateFor?.invoke(shelf.title) ?: rememberLazyListState(),
        ) {
            leadingCard?.let { card -> item(key = "leading") { card() } }
            itemsIndexed(shelf.items, key = { index, _ -> itemKeys[index] }) { _, item ->
                ShelfCard(
                    item = item,
                    onClick = { onItemClick(item) },
                    onLongPress = onItemLongPress?.let { { it(item) } },
                    isCurrent = isCurrentItem(item),
                    isPlaying = isCurrentItem(item) && isPlaying,
                )
            }
        }
    }
}

/**
 * A card that isn't a thing yet — the dashed "New playlist" tile at the head
 * of the Library's playlist row, sized to sit in line with the covers beside
 * it rather than as a button bolted above them.
 */
@Composable
internal fun NewShelfCard(
    icon: ImageVector,
    label: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.width(SHELF_CARD_WIDTH),
    /** A full-colour mark drawn in place of [icon], for a card that stands for a brand. */
    logo: DrawableResource? = null,
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (logo != null) {
                // The mark is a disc with the bars cut out, so tinting it
                // leaves the bars clear: white on dark, black on light.
                Icon(
                    painter = painterResource(logo),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(44.dp),
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * A device-folder card: mesh gradient in the folder's colours with its glyph
 * on top. One composable for local music, WebDAV and SMB rather than three
 * copies of the same box.
 */
@Composable
private fun ServiceCard(colors: List<Color>, trackKey: String, icon: ImageVector) {
    val palette = remember { MeshPalette(colors) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        MeshGradientBackground(
            palette = palette,
            trackKey = trackKey,
            continuous = true,
            blurRadius = 24.dp,
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(40.dp),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ShelfCard(
    item: ShelfItem,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null,
    modifier: Modifier = Modifier.width(SHELF_CARD_WIDTH),
    /** Set on a Library playlist card that's in [AppSettings.pinnedPlaylists][com.music.noevx.data.settings.AppSettings.pinnedPlaylists]. */
    isPinned: Boolean = false,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
) {
    Column(
        modifier = modifier
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .contextClick(onLongPress),
    ) {
        when (item.browseId) {
            "local:downloads" -> {
                val palette = remember { MeshPalette(listOf(Color(0xFF1E3C72), Color(0xFF2A5298))) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    MeshGradientBackground(
                        palette = palette,
                        trackKey = "local:downloads",
                        continuous = true,
                        blurRadius = 24.dp,
                    )
                    Icon(
                        imageVector = NoevxIcons.Download,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
            "local:all" -> ServiceCard(
                colors = listOf(Color(0xFF134E5E), Color(0xFF71B280)),
                trackKey = "local:all",
                icon = SfIcons.LibraryMusic,
            )
            "local:cache" -> ServiceCard(
                colors = listOf(Color(0xFF42275A), Color(0xFF734B6D)),
                trackKey = "local:cache",
                icon = SfIcons.Cached,
            )
            "local:webdav" -> ServiceCard(
                colors = listOf(Color(0xFF3A1C71), Color(0xFFD76D77)),
                trackKey = "local:webdav",
                icon = SfIcons.Folder,
            )
            "local:smb" -> ServiceCard(
                colors = listOf(Color(0xFF0F2027), Color(0xFF2C5364)),
                trackKey = "local:smb",
                icon = SfIcons.Storage,
            )
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .thumbnailBorder(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    AsyncImage(
                        model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (isCurrent && isPlaying) SearchPlayingBars(Modifier.align(Alignment.Center))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isPinned) {
                Icon(
                    imageVector = NoevxIcons.Pin,
                    contentDescription = stringResource(Res.string.pinned),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isCurrent) PlayingAccent else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
        val displaySubtitle = localizeCardSubtitle(item.subtitle)
        Text(
            text = displaySubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Your Mix as a section of the page itself, not a card on it — PixelMusic's
 * shape: the name big, one shuffle button at the top right, and the first
 * covers scattered loose under it. There is no preview list and no "show
 * all": the section is the whole interface. A cover plays the mix from
 * that song; the button plays it shuffled.
 */
@Composable
private fun YourMixSection(
    title: String,
    subtitle: String,
    songs: List<Song>,
    onSongClick: (Int) -> Unit,
    onShuffle: () -> Unit,
    onRefresh: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    // Each refresh tap turns the glyph once. The mixes themselves swap a
    // beat later, when the re-roll lands — the spin is the acknowledgement.
    var refreshTaps by remember { mutableIntStateOf(0) }
    val refreshSpin = remember { Animatable(0f) }
    LaunchedEffect(refreshTaps) {
        if (refreshTaps > 0) {
            refreshSpin.snapTo(0f)
            refreshSpin.animateTo(360f, animationSpec = tween(550, easing = FastOutSlowInEasing))
        }
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            // The section's controls: a tonal refresh disc — re-deal both
            // mixes — beside the dark teal shuffle disc, the reference's
            // own colours, carrying nothing but the shuffle glyph.
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (onRefresh != null) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .clickable {
                                refreshTaps++
                                onRefresh()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = SfIcons.Cached,
                            contentDescription = stringResource(Res.string.refresh_mixes),
                            tint = PlayingAccent,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(refreshSpin.value),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0D3B34))
                        .clickable(onClick = onShuffle),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = SfIcons.Shuffle,
                        contentDescription = stringResource(Res.string.shuffle),
                        tint = PlayingAccent,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
        if (songs.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            YourMixCollage(
                covers = songs.take(5),
                onCoverClick = onSongClick,
            )
        }
    }
}

/** Where one cover sits in the Your Mix collage, and the shape it's cut to. */
private class YourMixCollageSlot(
    val alignment: Alignment,
    val offsetX: Dp,
    val offsetY: Dp,
    val width: Dp,
    val height: Dp,
    val shape: Shape,
    val rotation: Float,
)

/**
 * The collage's five places, in draw order: a small circle high on the
 * left, a squircle high on the right, the capsule centrepiece the rest
 * arrange around, a rounded card low on the left, and a small circle
 * closing the bottom right. Covers beyond five don't join — the collage
 * is the mix's face, and a face with nine covers is a crowd.
 */
private val YOUR_MIX_COLLAGE_SLOTS = listOf(
    YourMixCollageSlot(Alignment.TopStart, 4.dp, 2.dp, 92.dp, 92.dp, CircleShape, -4f),
    YourMixCollageSlot(Alignment.TopEnd, (-2).dp, 30.dp, 106.dp, 106.dp, RoundedCornerShape(36.dp), 7f),
    YourMixCollageSlot(Alignment.Center, 0.dp, 10.dp, 172.dp, 244.dp, RoundedCornerShape(50), -8f),
    YourMixCollageSlot(Alignment.BottomStart, 16.dp, (-2).dp, 104.dp, 104.dp, RoundedCornerShape(20.dp), 6f),
    YourMixCollageSlot(Alignment.BottomEnd, (-14).dp, (-8).dp, 70.dp, 70.dp, CircleShape, 0f),
)

/**
 * The mix's first covers arranged loose — varied shapes at playful
 * angles around one large capsule, PixelMusic's Your Mix read in this
 * app's own covers. A tap on a cover starts the mix from that song.
 */
@Composable
private fun YourMixCollage(
    covers: List<Song>,
    onCoverClick: (Int) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
    ) {
        covers.forEachIndexed { index, song ->
            val slot = YOUR_MIX_COLLAGE_SLOTS[index % YOUR_MIX_COLLAGE_SLOTS.size]
            Box(
                modifier = Modifier
                    .align(slot.alignment)
                    .offset(x = slot.offsetX, y = slot.offsetY)
                    .rotate(slot.rotation)
                    .size(width = slot.width, height = slot.height)
                    .clip(slot.shape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onCoverClick(index) },
            ) {
                AsyncImage(
                    model = song.thumbnailUrl.artworkAt(CARD_ART_PX),
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

/**
 * One mix as a card: a pastel header carrying the name and the first covers
 * fanned over each other, a four-row preview, and a "show all" footer that
 * opens the whole list. The shape is PixelMusic's Daily Mix card read in this
 * app's own materials — a container surface, the feed's own track rows, and
 * the brand's pastel for the header rather than a photograph.
 *
 * The preview is four rows however long the mix runs: the card is a way in,
 * not the list itself, and a home page that unrolls thirty rows per mix has
 * stopped being a home page.
 */
@Composable
private fun MixCard(
    title: String,
    subtitle: String,
    songs: List<Song>,
    headerColors: List<Color>,
    currentSong: Song?,
    isPlaying: () -> Boolean,
    onSongClick: (Int) -> Unit,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ink = Color(0xFF1A2B28)
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(headerColors))
                    .clickable(onClick = onSeeAll)
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ink.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    // The first three covers, overlapped: enough to say what
                    // the mix is made of without a collage to maintain.
                    Box(Modifier.width(108.dp).height(48.dp)) {
                        songs.take(3).forEachIndexed { index, song ->
                            AsyncImage(
                                model = song.thumbnailUrl.artworkAt(ROW_ART_PX),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .align(Alignment.CenterStart)
                                    .offset(x = (index * 30).dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                            )
                        }
                    }
                }
            }
            Column(Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                songs.take(4).forEachIndexed { index, song ->
                    val isCurrent = currentSong?.videoId == song.videoId
                    CompactTrackRow(
                        title = song.title,
                        subtitle = song.artist,
                        thumbnailUrl = song.thumbnailUrl,
                        onClick = { onSongClick(index) },
                        onLongPress = null,
                        isCurrent = isCurrent,
                        isPlaying = { isCurrent && isPlaying() },
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onSeeAll)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.show_all),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = SfIcons.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * A count with its thousands grouped, in the reader's own locale
 * (1,234 / 1.234 / 1 234). The stats strings take the number pre-formatted
 * as a plain `%1$s`: the Compose-resources formatter has no grouping flag,
 * so a `%1$,d` in the string reached the screen verbatim.
 */
private fun groupedCount(value: Long): String =
    NumberFormat.getNumberInstance(Locale.getDefault()).format(value)

private fun groupedCount(value: Int): String = groupedCount(value.toLong())

