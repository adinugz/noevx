package com.music.noevx.ui.screens

import com.music.noevx.ui.icons.SfIcons

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect // <--- INI YANG BENER
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.music.noevx.data.innertube.InnertubeParser
import com.music.noevx.data.model.HEADER_ART_PX
import com.music.noevx.data.model.HomeHeroCard
import com.music.noevx.data.model.HomeHeroKind
import com.music.noevx.data.model.ShelfItem
import com.music.noevx.data.model.Song
import com.music.noevx.data.model.artworkAt
import com.music.noevx.sharedui.resources.*
import com.music.noevx.ui.components.SearchPlayingBars
import com.music.noevx.ui.components.ShimmerBox
import com.music.noevx.ui.graphics.ColorUtils
import com.music.noevx.ui.player.CanvasArtworkPlayer
import com.music.noevx.ui.player.MeshGradientBackground
import com.music.noevx.ui.player.MeshPalette
import com.music.noevx.ui.player.rememberArtworkColors
import com.music.noevx.ui.player.rememberCanvasArtwork
import com.music.noevx.ui.player.renderEffectBlurSupported
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

// Mochy: 0.6 tinggi layar, 0.86 di landscape, tanpa batas atas —
// hero di HP tinggi memang lebih tinggi dari 560dp.
private const val HERO_HEIGHT_FRACTION = 0.6f
private const val HERO_HEIGHT_FRACTION_LANDSCAPE = 0.86f
private const val HERO_ADVANCE_MILLIS = 5_500L
private const val HERO_DIM = 0.36f
private fun heroScrimBlack(gradient: Float): Color =
    Color.Black.copy(alpha = 1f - (1f - HERO_DIM) * (1f - gradient))

// C. Blur radius diturunin ke 14dp
private val HERO_BLUR_RADIUS = 14.dp

private const val SCROLL_FOLLOW = 0.2f       // Mochy: hero tertinggal dari list
private const val SCROLL_SOFT_FROM = 0.08f    // Blur mulai di HeroStillFrom, ala Mochy
private val SCROLL_BLUR_MAX = 30.dp           // Mochy CoverSoftRadius
private const val SCROLL_SCALE_MAX = 0.22f    // Mochy CoverZoom
private const val SCROLL_FADE_FROM = 0.2f     // Mochy CoverFadeFrom
private const val SCROLL_FADE_TO = 0.85f      // Mochy CoverFadeTo
private const val SCROLL_DIM = 0.22f          // Mochy CoverDim

// 7. Canvas: hero dianggap diam kalau scroll-away di bawah 0.08, sama seperti
// Mochy (HeroStillFrom). Begitu hero mulai bergeser, video berhenti dan blur
// scroll-away kerja dari frame diam.
private const val HERO_CANVAS_STILL_FROM = 0.08f

private val LABEL_COVER_SIZE = 18.dp
private val LABEL_COVER_SHAPE = RoundedCornerShape(5.dp)

// 9. Peek tablet (ala Mochy): tablet tegak, tiap kartu 0.8 lebar hero, kartu
// berikutnya mengintip di kanan setelah jarak 14dp. Batas wide 600dp, sama
// seperti Mochy: HP tegak tidak pernah selebar itu, tablet selalu.
private const val PeekPageShare = 0.8f
private val PeekPageGap = 14.dp
private const val WideMinWidthDp = 600

@Composable
@androidx.compose.runtime.ReadOnlyComposable
private fun isWideLayout(): Boolean =
    LocalConfiguration.current.screenWidthDp >= WideMinWidthDp

@Composable
@androidx.compose.runtime.ReadOnlyComposable
private fun isLandscapeWindow(): Boolean {
    val config = LocalConfiguration.current
    return config.screenWidthDp > config.screenHeightDp
}

// Lebar satu halaman peek: lebar hero dikurangi jarak, dikali 0.8.
private object PeekPageSize : PageSize {
    override fun Density.calculateMainAxisPageSize(availableSpace: Int, pageSpacing: Int): Int =
        ((availableSpace - pageSpacing) * PeekPageShare).roundToInt()
}

// 8. Gacha reel (ala Mochy, tanpa shader mesh dan tanpa suara): sepuluh
// kandidat diputar seperti drum mesin slot, melambat di akhir, lalu lagu
// yang mendarat langsung diputar. Geometri ikut Figma Mochy di tinggi hero
// 527pt, diskalakan ke tinggi hero noevx yang sebenarnya.
private const val GachaDesignHeight = 527f
private const val GachaItemSize = 187f
private const val GachaFocusSize = 221f
private const val GachaPitch = 207f
private const val GachaMinRollMillis = 3500
private const val GachaMaxRollMillis = 9000

// Geometri drum ikut Figma Mochy di tinggi hero 527pt.
private const val GachaFocusGap = 17f
private const val GachaCenterY = 230.5f
private const val GachaOverhang = 28f
private const val GachaCornerRadius = 25f
private const val GachaPointerX = 120f
private const val GachaPointerY = 236f
private const val GachaPointerWidth = 68f
private const val GachaPointerHeight = 75f
private const val IdleStepSeconds = 1f / 30f
private const val IdleWakeMillis = 28L
private const val TopShadeEnd = 0.44f
private const val BottomShadeStart = 0.56f

// Cepat di awal, lalu melambat panjang supaya cover terakhir merangkak
// melewati pointer — kurva yang sama dengan Mochy.
private val GachaRollEasing = CubicBezierEasing(0.15f, 0.45f, 0.2f, 1f)

private val GachaPointerColor = Color(0xFFF0908D)

private enum class GachaPhase { Idle, Rolling, Landed }

@Stable
private class GachaState {
    var candidates by mutableStateOf<List<ShelfItem>>(emptyList())
    /** Cover cadangan di luar sepuluh drum, untuk refreshHiddenCandidates. */
    var spares by mutableStateOf<List<ShelfItem>>(emptyList())
    var phase by mutableStateOf(GachaPhase.Idle)
    var result by mutableStateOf<ShelfItem?>(null)

    /** Posisi reel dalam cover: cover di round(reel) mod count ada di pointer. */
    val reel = Animatable(0f)
    val pointerKick = Animatable(0f)
    val landPop = Animatable(1f)
    /** Cincin kemenangan: 0 saat mendarat, 1 saat menghilang (1100 ms). */
    val burst = Animatable(0f)

    /**
     * Mochy's refreshHiddenCandidates: tiap roll, slot drum yang tidak
     * kelihatan ditukar dengan cover segar dari cadangan, supaya roll
     * berulang tetap menampilkan wajah baru, bukan sepuluh yang sama.
     * Slot [keep] — sekitar pointer — tidak disentuh, atau roll-nya
     * curang. Cover yang ditukar kembali ke ujung cadangan, jadi pool
     * tidak pernah habis berapa pun roll-nya.
     */
    fun refreshHiddenCandidates(keep: Set<Int>) {
        if (spares.isEmpty() || candidates.size < 2) return
        val pool = spares.shuffled().toMutableList()
        val next = candidates.mapIndexed { index, cover ->
            if (index in keep || pool.isEmpty()) cover
            else {
                val fresh = pool.removeAt(0)
                pool.add(cover)
                fresh
            }
        }
        spares = pool
        candidates = next
    }
}

/** The two colours the card takes from a cover: a lit one for the glow and a deep one for the wash (Mochy). */
@Immutable
private class GachaTint(val light: Color, val deep: Color)

// The Figma pink and lavender, until the covers' own colours are known (Mochy).
private val GachaDefaultTint = GachaTint(light = Color(0xFFDEA0AC), deep = Color(0xFF7C82B4))

private val GachaPipColor = Color(0xFF3C3C3C)

/** Mochy's settle: lerp, snapping to the target when close enough. */
private fun settle(from: Color, to: Color, fraction: Float): Color {
    val next = lerp(from, to, fraction)
    return if (abs(next.red - to.red) < 0.002f && abs(next.green - to.green) < 0.002f &&
        abs(next.blue - to.blue) < 0.002f && abs(next.alpha - to.alpha) < 0.002f
    ) to else next
}

/** 0 up to [from], 1 from [to] on, an s-curve in between (Mochy). */
private fun smoothstep(from: Float, to: Float, x: Float): Float {
    val t = ((x - from) / (to - from)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

/**
 * RGB -> HSV (h 0..360, s/v 0..1). Common-code replacement for
 * android.graphics.Color, which sharedUi cannot use.
 */
private fun colorToHsv(color: Color): FloatArray {
    val r = color.red
    val g = color.green
    val b = color.blue
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    val h = when {
        delta == 0f -> 0f
        max == r -> (60f * ((g - b) / delta) + 360f) % 360f
        max == g -> 60f * ((b - r) / delta) + 120f
        else -> 60f * ((r - g) / delta) + 240f
    }
    val s = if (max == 0f) 0f else delta / max
    return floatArrayOf(h, s, max)
}

/** HSV -> Color (h 0..360, s/v 0..1). */
private fun colorFromHsv(h: Float, s: Float, v: Float, alpha: Float = 1f): Color {
    val c = v * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = v - c
    val (r, g, b) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(r + m, g + m, b + m, alpha)
}

/** Mochy's shiftHue: rotate hue, scale saturation and value. */
private fun shiftHue(color: Color, degrees: Float, saturation: Float, value: Float): Color {
    val hsv = colorToHsv(color)
    hsv[0] = (hsv[0] + degrees).mod(360f)
    hsv[1] = (hsv[1] * saturation).coerceIn(0f, 0.9f)
    hsv[2] = (hsv[2] * value).coerceIn(0f, 1f)
    return colorFromHsv(hsv[0], hsv[1], hsv[2], color.alpha)
}

/** Mochy's shiftBrightness: clamp saturation, clamp value into a band. */
private fun shiftBrightness(color: Color, minValue: Float, maxValue: Float, maxSaturation: Float): Color {
    val hsv = colorToHsv(color)
    hsv[1] = hsv[1].coerceAtMost(maxSaturation)
    hsv[2] = hsv[2].coerceIn(minValue, maxValue)
    return colorFromHsv(hsv[0], hsv[1], hsv[2], color.alpha)
}

/**
 * The lit and deep colours of a cover, from Noevx's 4-colour artwork
 * palette: the brightest colour pushed bright, the darkest pushed dark
 * — the same bands Mochy pushes its Palette swatches into (lit V
 * 0.78..1, S <= 0.8; deep V 0.28..0.5, S <= 0.85).
 */
private fun gachaTintFromPalette(palette: MeshPalette): GachaTint {
    val colors = palette.colors
    if (colors.isEmpty()) return GachaDefaultTint
    val lit = colors.maxByOrNull { ColorUtils.calculateLuminance(it.toArgb()) } ?: return GachaDefaultTint
    val deep = colors.minByOrNull { ColorUtils.calculateLuminance(it.toArgb()) } ?: lit
    return GachaTint(
        light = shiftBrightness(lit, minValue = 0.78f, maxValue = 1f, maxSaturation = 0.8f),
        deep = shiftBrightness(deep, minValue = 0.28f, maxValue = 0.5f, maxSaturation = 0.85f),
    )
}

/** Jarak cover [index] ke pointer, dalam slot: 0 di bawah pointer, +1 di bawahnya. */
private fun reelDistance(index: Int, reel: Float, count: Int): Float {
    var d = (reel - index) % count
    if (d < -count / 2f) d += count
    if (d >= count / 2f) d -= count
    return d
}

@Composable
@androidx.compose.runtime.ReadOnlyComposable
fun heroHeightDp(): Dp {
    val config = LocalConfiguration.current
    val fraction = if (config.screenWidthDp > config.screenHeightDp) {
        HERO_HEIGHT_FRACTION_LANDSCAPE
    } else {
        HERO_HEIGHT_FRACTION
    }
    return config.screenHeightDp.dp * fraction
}

@Composable
fun HomeHeroCarousel(
    cards: List<HomeHeroCard>,
    currentSong: Song?,
    isPlaying: Boolean,
    visible: Boolean,
    onItemClick: (ShelfItem, String) -> Unit,
    onTogglePlayPause: () -> Unit = {},
    onSummonSpeedDial: () -> Unit = {},
    modifier: Modifier = Modifier,
    heroScrollProgress: () -> Float = { 0f },
    /**
     * True while the first home load is still out: the slot shows its
     * skeleton, not the empty state — Mochy's RevealWhenLoaded bones.
     */
    isLoading: Boolean = false,
) {
    val heroHeight = heroHeightDp()
    if (cards.isEmpty()) {
        // Mochy: the hero slot is always there — bones while loading,
        // QuietHero once the load settles with nothing to show. It never
        // vanishes, so a fresh install still has a hero to look at.
        ScrollAwayCover(progress = heroScrollProgress, modifier = modifier.height(heroHeight)) {
            if (isLoading) {
                ShimmerBox(Modifier.fillMaxSize())
            } else {
                QuietHero()
            }
        }
        return
    }

    // 7. Turunan boolean, bukan progress mentah: komposisi cuma jalan ulang
    // saat hero melewati ambang diam, bukan tiap frame scroll.
    val heroAtRest by remember { derivedStateOf { heroScrollProgress() < HERO_CANVAS_STILL_FROM } }

    // 8. Gacha hidup di sini, bukan di halamannya, supaya roll yang sedang
    // jalan selamat saat halamannya ke-swipe keluar komposisi lalu balik.
    val gachaState = remember { GachaState() }
    val gachaScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    // Kartu membawa seluruh pool (sampai 30, tahap 6): drum menampilkan
    // sepuluh pertama, sisanya cadangan untuk refreshHiddenCandidates.
    // Cuma diambil lagi saat idle kalau isinya berubah, jadi cover tidak
    // pernah keacak di depan mata.
    val gachaCandidates = cards.firstOrNull { it.kind == HomeHeroKind.GACHA }
        ?.gachaCandidates.orEmpty()
    LaunchedEffect(gachaCandidates) {
        if (gachaState.phase != GachaPhase.Idle || gachaCandidates.isEmpty()) return@LaunchedEffect
        val drum = gachaCandidates.take(10)
        val currentIds = gachaState.candidates.map { it.videoId ?: it.title }
        if (currentIds != drum.map { it.videoId ?: it.title }) {
            gachaState.candidates = drum
            gachaState.spares = gachaCandidates.drop(10)
        }
    }

    // Tiap cover yang lewat pointer mengetuk: pointer terpental sedikit dan
    // haptic berdetak, seperti buka case. Suara tidak ada — noevx tidak punya
    // file bunyi gacha, jadi roll ini diam.
    LaunchedEffect(gachaState) {
        snapshotFlow { gachaState.reel.value.roundToInt() }
            .drop(1)
            .collect {
                if (gachaState.phase != GachaPhase.Rolling) return@collect
                haptic.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                launch {
                    gachaState.pointerKick.snapTo(1f)
                    gachaState.pointerKick.animateTo(0f, spring(dampingRatio = 0.4f, stiffness = 900f))
                }
            }
    }

    fun roll(card: HomeHeroCard) {
        val state = gachaState
        if (state.phase == GachaPhase.Rolling || state.candidates.size < 2) return
        gachaScope.launch {
            state.phase = GachaPhase.Rolling
            try {
                // Wajah segar sebelum putaran: sekitar pointer dipertahankan,
                // sisanya ditukar cadangan — Mochy's refreshHiddenCandidates.
                val focus = state.reel.value.roundToInt().mod(state.candidates.size)
                state.refreshHiddenCandidates(
                    keep = setOf(focus - 1, focus, focus + 1)
                        .map { it.mod(state.candidates.size) }.toSet(),
                )
                val candidates = state.candidates
                val count = candidates.size
                val winner = Random.nextInt(count)
                val duration = Random.nextInt(GachaMinRollMillis, GachaMaxRollMillis + 1)
                val start = state.reel.value.roundToInt()
                state.reel.snapTo(start.toFloat())
                // Putaran penuh dulu (makin panjang makin banyak), baru ke pemenang.
                val spins = count * (2 + duration / 2500)
                val landing = start + spins + (winner - (start + spins)).mod(count)
                state.reel.animateTo(landing.toFloat(), tween(duration, easing = GachaRollEasing))
                state.result = candidates[winner]
                state.phase = GachaPhase.Landed
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                launch {
                    state.landPop.snapTo(1f)
                    state.landPop.animateTo(1.1f, tween(120))
                    state.landPop.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = 320f))
                }
                // Mochy's victory burst: a ring out of the winner's cover,
                // widening and fading over 1100 ms (no AGSL flare here —
                // sharedUi has no shader mesh, so the ring is the burst).
                launch {
                    state.burst.snapTo(0f)
                    state.burst.animateTo(1f, tween(1100))
                }
                onItemClick(candidates[winner], card.shelfTitle)
                // Back to idle once the win has been seen, so the hero
                // auto-advances again — one roll used to silence it
                // forever, because phase never left Landed. A fresh roll
                // sets Rolling first, so this only fires when nothing
                // re-rolled in the meantime.
                delay(1500)
                if (state.phase == GachaPhase.Landed) state.phase = GachaPhase.Idle
            } finally {
                if (state.phase == GachaPhase.Rolling) state.phase = GachaPhase.Idle
            }
        }
    }

    if (cards.size == 1) {
        ScrollAwayCover(progress = heroScrollProgress, modifier = modifier.height(heroHeight)) {
            when (cards[0].kind) {
                HomeHeroKind.GACHA -> GachaPage(
                    state = gachaState,
                    onRoll = { roll(cards[0]) },
                    pageOffset = { 0f },
                    wipeCurve = { 0f },
                    isResultPlaying = isPlaying && gachaState.result != null &&
                        currentSong?.videoId == gachaState.result?.videoId,
                    held = { !visible },
                    modifier = Modifier.fillMaxSize(),
                )
                HomeHeroKind.SPEED_DIAL -> SpeedDialPage(
                    card = cards[0],
                    onSummon = onSummonSpeedDial,
                    pageOffset = { 0f },
                    wipeCurve = { 0f },
                    modifier = Modifier.fillMaxSize(),
                )
                else -> HomeHeroPage(
                    card = cards[0],
                    currentSong = currentSong,
                    isPlaying = isPlaying,
                    onItemClick = onItemClick,
                    onTogglePlayPause = onTogglePlayPause,
                    pageOffset = { 0f },
                    wipeCurve = { 0f },
                    visible = visible,
                    isSettledPage = true,
                    canvasPlaying = visible && heroAtRest,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        return
    }

    val pageCount = Int.MAX_VALUE
    val startPage = pageCount / 2 - (pageCount / 2) % cards.size
    val pagerState = rememberPagerState(initialPage = startPage) { pageCount }

    var userSwipe by remember { mutableStateOf(false) }
    val dragging by pagerState.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(dragging) { if (dragging) userSwipe = true }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.isScrollInProgress }
            .collect { if (!it) userSwipe = false }
    }

    // A. Kurva Mochy untuk Auto-Advance
    LaunchedEffect(cards.size, visible, gachaState.phase) {
        while (true) {
            val onGacha = cards[pagerState.currentPage % cards.size].kind == HomeHeroKind.GACHA
            // 8. Kartu gacha nunggu: dua kali lebih lama saat idle, dan sekali
            // sudah di-roll dia diam sampai di-swipe.
            if (onGacha && gachaState.phase != GachaPhase.Idle) return@LaunchedEffect
            delay(if (onGacha) HERO_ADVANCE_MILLIS * 2 else HERO_ADVANCE_MILLIS)
            if (visible &&
                heroScrollProgress() < SCROLL_SOFT_FROM &&
                !pagerState.isScrollInProgress &&
                !dragging
            ) {
                pagerState.animateScrollToPage(
                    page = pagerState.currentPage + 1,
                    animationSpec = tween(
                        durationMillis = 1150,
                        easing = CubicBezierEasing(0.32f, 0f, 0.15f, 1f)
                    )
                )
            }
        }
    }

    // Cover kartu berikutnya di-prefetch selagi kartu ini tampil, supaya
    // swipe tidak pernah mendarat di frame kosong — Mochy prefetch 4 kartu.
    val platformContext = LocalPlatformContext.current
    LaunchedEffect(pagerState.settledPage, cards.size) {
        val next = cards.getOrNull((pagerState.settledPage + 1) % cards.size)
            ?: return@LaunchedEffect
        val url = next.item.thumbnailUrl ?: return@LaunchedEffect
        runCatching {
            SingletonImageLoader.get(platformContext).enqueue(
                ImageRequest.Builder(platformContext)
                    .data(url.artworkAt(HEADER_ART_PX)).build(),
            )
        }
    }

    val wipeCurve by animateFloatAsState(
        targetValue = if (userSwipe) 1f else 0f,
        animationSpec = tween(260),
        label = "heroWipeCurve",
    )

    // 9. Peek tablet: kartu berdampingan, kartu berikutnya mengintip di kanan.
    // Di landscape kartu kembali full dan wipe seperti HP. Satu kartu tidak
    // ada yang diintip, jadi tetap selebar penuh.
    val peek = isWideLayout() && !isLandscapeWindow() && cards.size > 1

    ScrollAwayCover(progress = heroScrollProgress, modifier = modifier.height(heroHeight)) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            pageSize = if (peek) PeekPageSize else PageSize.Fill,
            pageSpacing = if (peek) PeekPageGap else 0.dp,
            // 8. Swipe dikunci selama reel berputar.
            userScrollEnabled = gachaState.phase != GachaPhase.Rolling,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            // 7. Cuma kartu depan yang decode video (di peek: cuma settledPage).
            // Kartu tetangga tetap cover diam, jadi tidak ada ExoPlayer ganda.
            val isSettledPage = pagerState.settledPage == page
            val card = cards[page % cards.size]
            when (card.kind) {
                HomeHeroKind.GACHA -> GachaPage(
                    state = gachaState,
                    onRoll = { roll(card) },
                    pageOffset = { pagerState.offsetOf(page) },
                    wipeCurve = { wipeCurve },
                    isResultPlaying = isPlaying && gachaState.result != null &&
                        currentSong?.videoId == gachaState.result?.videoId,
                    held = { !visible },
                    peek = peek,
                    modifier = Modifier.fillMaxSize(),
                )
                HomeHeroKind.SPEED_DIAL -> SpeedDialPage(
                    card = card,
                    onSummon = onSummonSpeedDial,
                    pageOffset = { pagerState.offsetOf(page) },
                    wipeCurve = { wipeCurve },
                    peek = peek,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> HomeHeroPage(
                    card = card,
                    currentSong = currentSong,
                    isPlaying = isPlaying,
                    onItemClick = onItemClick,
                    onTogglePlayPause = onTogglePlayPause,
                    pageOffset = { pagerState.offsetOf(page) },
                    wipeCurve = { wipeCurve },
                    visible = visible,
                    isSettledPage = isSettledPage,
                    canvasPlaying = visible && isSettledPage && heroAtRest &&
                        !pagerState.isScrollInProgress,
                    peek = peek,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

/**
 * Mochy's quiet hero: the empty state a fresh install shows — "Nothing
 * here yet / Play something and it shows up here" — on a white 6%
 * gradient, the text sitting where the hero text sits (36dp in, 64dp up,
 * 46dp in landscape).
 */
@Composable
private fun QuietHero(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.06f),
                    1f to Color.Transparent,
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .padding(
                    start = 36.dp,
                    end = 30.dp,
                    bottom = if (isLandscapeWindow()) 46.dp else 64.dp,
                ),
        ) {
            Text(
                text = stringResource(Res.string.hero_nothing_yet),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.69f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(Res.string.hero_play_something),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

private fun PagerState.offsetOf(page: Int): Float =
    (page - currentPage) - currentPageOffsetFraction

@Composable
private fun ScrollAwayCover(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val p by remember { derivedStateOf { progress().coerceIn(0f, 1f) } }
    Box(
        modifier = modifier
            .graphicsLayer {
                // Mochy: the hero rides away slower than the list
                // (follow 0.2), zooming, fading and dimming as it goes.
                translationY = p * SCROLL_FOLLOW * size.height
                val s = 1f + p * SCROLL_SCALE_MAX
                scaleX = s
                scaleY = s
                transformOrigin = TransformOrigin(0.5f, 0.35f)
                alpha = 1f - smoothstep(SCROLL_FADE_FROM, SCROLL_FADE_TO, p)
                // The bottom dissolve cuts into its own buffer.
                compositingStrategy = if (p > 0f) CompositingStrategy.Offscreen else CompositingStrategy.Auto
                if (p > SCROLL_SOFT_FROM && renderEffectBlurSupported) {
                    val amt = ((p - SCROLL_SOFT_FROM) / (1f - SCROLL_SOFT_FROM)) *
                        SCROLL_BLUR_MAX.toPx()
                    renderEffect = BlurEffect(amt, amt, TileMode.Clamp)
                }
            }
            .drawWithContent {
                drawContent()
                if (p > 0f) {
                    drawRect(Color.Black.copy(alpha = SCROLL_DIM * p))
                    // The dissolve only changes its bottom band: above it
                    // the gradient is solid, and DstIn with solid is
                    // nothing, so only the band is drawn.
                    val clear = 0.1f + 0.45f * smoothstep(0f, 0.8f, p)
                    val top = size.height * (1f - clear)
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.Black,
                            1f to Color.Transparent,
                            startY = top,
                            endY = size.height,
                        ),
                        topLeft = Offset(0f, top),
                        blendMode = BlendMode.DstIn,
                    )
                }
            },
        content = content,
    )
}

@Composable
private fun HomeHeroPage(
    card: HomeHeroCard,
    currentSong: Song?,
    isPlaying: Boolean,
    onItemClick: (ShelfItem, String) -> Unit,
    onTogglePlayPause: () -> Unit = {},
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
    modifier: Modifier = Modifier,
    peek: Boolean = false,
    visible: Boolean = true,
    // 7. Cuma kartu depan yang mount player-nya; canvasPlaying yang
    // menghentikan decode-nya saat pager bergerak atau hero di-scroll.
    isSettledPage: Boolean = true,
    canvasPlaying: Boolean = false,
) {
    val item = card.item
    val isCurrent = currentSong != null && item.videoId != null &&
        item.videoId == currentSong.videoId
    val isSong = item.videoId != null
    val artModel = item.thumbnailUrl.artworkAt(HEADER_ART_PX)
    // Lapisan blur di bawah menggambar cover yang sama lalu memblur 14dp;
    // separuh resolusi tidak terlihat bedanya sesudah blur, decode-nya
    // seperempat piksel.
    val blurArtModel = item.thumbnailUrl.artworkAt(HEADER_ART_PX / 2)

    // 7. Canvas: klip looping buat kartu ini lewat jalur player
    // (rememberCanvasArtwork: guard animatedCanvas + metered + cache repo 64,
    // Apple → Tidal → Community → Spotify). Cover diam tetap di bawah, jadi
    // tanpa canvas pun kartu tampil seperti sekarang. Cuma dicari saat kartu
    // ini tampil (visible): tetangga tidak fetch dan tidak decode.
    // Kartu non-lagu (album/rak) tidak dicari — jalurnya cuma ada buat lagu.
    val heroSong = if (isSong) {
        Song(
            videoId = item.videoId!!,
            title = item.title,
            artist = InnertubeParser.artistFromSubtitle(item.subtitle),
            thumbnailUrl = item.thumbnailUrl,
        )
    } else {
        null
    }
    // Perf: lookup hanya kartu settled. Tetangga yang ikut terkomposisi
    // (beyondViewportPageCount = 1) cukup cover diam — sebelumnya mereka
    // ikut mencari canvas padahal player-nya tidak pernah di-mount.
    val canvas = if (visible && isSettledPage && heroSong != null) {
        rememberCanvasArtwork(heroSong)
    } else {
        null
    }
    // B. Hanya kartu yang tampil yang boleh di-tap (offset < 0.5).
    // 9. Kecuali di peek: kartu berdampingan, tidak menumpuk, jadi kartu yang
    // mengintip pun boleh di-tap langsung untuk memutar lagunya sendiri.
    val canClick = if (peek) true else abs(pageOffset()) < 0.5f

    PageWipe(
        pageOffset = pageOffset,
        curve = wipeCurve,
        blur = renderEffectBlurSupported,
        modifier = modifier,
        peek = peek,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                                                // B. Hanya kartu yang tampil yang punya clickable SAMA
                // SEKALI: halaman tetangga yang tak terlihat (PageWipe,
                // alpha 0) tidak punya node tap, jadi tap tembus ke kartu
                // tampil. clickable(enabled = false) TIDAK cukup — node-nya
                // tetap menelan tap (itu kenapa morph2 masih stuck).
                .then(
                    if (canClick) {
                        Modifier.clickable {
                            if (isCurrent) onTogglePlayPause()
                            else onItemClick(item, card.shelfTitle)
                        }
                    } else {
                        Modifier
                    },
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pageMediaDrift(pageOffset, peek),
            ) {
                AsyncImage(
                    model = artModel,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                // 7. Video canvas di atas cover diam, di bawah scrim dan teks.
                // Player-nya fade-in dari frame pertama, jadi klip yang lambat
                // atau gagal tidak pernah menutup cover dengan kotak hitam.
                // Cuma di-mount di kartu depan: tetangga tidak bikin ExoPlayer.
                if (isSettledPage) {
                    canvas?.let { art ->
                        CanvasArtworkPlayer(
                            canvas = art,
                            isPlaying = canvasPlaying,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                if (renderEffectBlurSupported) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                // C. Area tajam diperlebar
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        0f to Color.Transparent,
                                        0.10f to Color.Transparent,
                                        0.25f to Color.Black,
                                        0.75f to Color.Black,
                                        0.90f to Color.Transparent,
                                        1f to Color.Transparent,
                                    ),
                                    blendMode = BlendMode.DstOut,
                                )
                            }
                            .blur(HERO_BLUR_RADIUS),
                    ) {
                        AsyncImage(
                            model = blurArtModel,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            HeroScrim()
            HeroBottomEdgeFade()

            if (isCurrent && isPlaying) SearchPlayingBars(Modifier.align(Alignment.Center))

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .pageTextDrift(pageOffset, peek),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        // Mochy: teks duduk 64dp dari bawah (46dp di
                        // landscape) — 20dp yang lama menempel ke tepi.
                        .padding(
                            start = 36.dp,
                            end = 30.dp,
                            bottom = if (isLandscapeWindow()) 46.dp else 64.dp,
                        ),
                ) {
                    HeroLabelLine(card, isNowPlaying = isCurrent && isPlaying)
                    // D. Baris "Sedang diputar" kedua ini hanya untuk kartu
                    // selain Continue — untuk Continue labelnya sendiri
                    // sudah berubah jadi "Sedang diputar", jadi baris kedua
                    // akan menduplikasi.
                    if (isCurrent && isPlaying && card.kind != HomeHeroKind.CONTINUE) {
                        Text(
                            text = stringResource(Res.string.now_playing),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    // Mochy: "Judul - Artis" dalam satu baris AnimatedContent,
                    // bukan judul dan subjudul di dua Text terpisah.
                    val titleLine = if (item.subtitle.isNotBlank()) {
                        "${item.title} - ${item.subtitle}"
                    } else {
                        item.title
                    }
                    AnimatedContent(
                        targetState = titleLine,
                        transitionSpec = {
                            (slideInVertically(spring(dampingRatio = 0.8f, stiffness = 420f)) { it / 3 } + fadeIn(tween(220)))
                                .togetherWith(slideOutVertically(tween(160)) { -it / 3 } + fadeOut(tween(140)))
                                .using(SizeTransform(clip = false))
                        },
                        label = "heroTitle",
                    ) { text ->
                        Text(
                            text = text,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    HeroPill(
                        state = when {
                            isCurrent && isPlaying -> PillState.Pause
                            isSong -> PillState.Play
                            else -> PillState.View
                        },
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            }
        }
    }
}

/** Scrim vertikal hero: gelap di atas dan bawah, bening di tengah. */
@Composable
private fun HeroScrim() {
    // Mode terang: tepi bawah hero harus menyatu ke latar seksi di
    // bawahnya (putih), bukan hitam pekat — kalau tidak, ada garis hitam
    // kasar antara hero dan seksi putih. Mode gelap tetap hitam seperti
    // sekarang, karena sudah menyatu dengan latar gelap.
    //
    // A. Dulu scrim bawah mentok hitam 1.0 lalu edgeFade putih 36dp
    // 2-stop linear — pita hitam→putih yang kaku di mode terang.
    // Sekarang (mode terang saja): hitam memuncak 0.62 di 0.85 lalu
    // jatuh ke 0 di tepi, supaya cover yang blur (feather) ikut
    // melebur; edgeFade eased 84dp yang menyelesaikan ke putih.
    val pageBackground = MaterialTheme.colorScheme.background
    val isLight = ColorUtils.calculateLuminance(pageBackground.toArgb()) > 0.5
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val topEnd = 0.463f
                val bottomStart = 0.533f
                val bottomEnd = 0.989f
                val scrim = if (isLight) {
                    Brush.verticalGradient(
                        0f to heroScrimBlack(0.86f),
                        0.475f * topEnd to heroScrimBlack(0.59f),
                        topEnd to heroScrimBlack(0f),
                        bottomStart to heroScrimBlack(0f),
                        bottomStart + 0.457f * (bottomEnd - bottomStart) to heroScrimBlack(0.59f),
                        0.85f to heroScrimBlack(0.62f),
                        0.95f to heroScrimBlack(0.25f),
                        1f to heroScrimBlack(0f),
                        startY = 0f,
                        endY = size.height,
                    )
                } else {
                    Brush.verticalGradient(
                        0f to heroScrimBlack(0.86f),
                        0.475f * topEnd to heroScrimBlack(0.59f),
                        topEnd to heroScrimBlack(0f),
                        bottomStart to heroScrimBlack(0f),
                        bottomStart + 0.457f * (bottomEnd - bottomStart) to heroScrimBlack(0.59f),
                        bottomEnd to heroScrimBlack(1f),
                        1f to heroScrimBlack(1f),
                        startY = 0f,
                        endY = size.height,
                    )
                }
                onDrawBehind {
                    drawRect(scrim)
                }
            },
    )
}

// A + B. Pudar bawah hero ke warna latar halaman — dipakai SEMUA jenis
// kartu hero (lagu, Speed Dial, Gacha). Mode terang saja; mode gelap
// sudah menyatu hitam-ke-hitam. 84dp, stop mengikuti kurva ease
// (mulai pelan, cepat di tengah, pelan di ujung): tidak ada lagi pita
// keras tempat hero ketemu feed. Zona teks/pill (64dp dari bawah)
// hampir tidak kena — di situ alphanya masih ~0.07.
@Composable
private fun HeroBottomEdgeFade() {
    val pageBackground = MaterialTheme.colorScheme.background
    val isLight = ColorUtils.calculateLuminance(pageBackground.toArgb()) > 0.5
    if (!isLight) return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val fadePx = 84.dp.toPx()
                val edgeFade = Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.35f to pageBackground.copy(alpha = 0.10f),
                    0.6f to pageBackground.copy(alpha = 0.30f),
                    0.8f to pageBackground.copy(alpha = 0.60f),
                    1f to pageBackground,
                    startY = size.height - fadePx,
                    endY = size.height,
                )
                onDrawBehind {
                    drawRect(edgeFade)
                }
            },
    )
}

/**
 * 8. Kartu Gacha: kolom cover di tepi kanan dengan pointer coral di tengah.
 * Tap untuk roll, reel berputar seperti drum mesin slot, melambat di akhir,
 * lalu lagu yang mendarat langsung diputar. Latarnya medan warna dari cover
 * yang sedang fokus (MeshGradientBackground sharedUi — padanan Skia dari
 * shader mesh Mochy, bukan AGSL), dan tiap roll menukar cover yang tidak
 * kelihatan dengan cadangan (refreshHiddenCandidates). Tanpa suara — noevx
 * tidak punya file bunyi gacha, jadi roll ini diam.
 */
/**
 * Mochy's GachaPage, ported directly: the reel is a column of covers
 * anchored at the top-right, fading out towards the ends instead of
 * being clipped by a box; the colour field is drawn per frame from the
 * covers around the pointer (wash + wander + glow + blooms + win ring);
 * the pointer sits at unit * (120, 236) and gets knocked back by every
 * cover that ticks past it; the text is Mochy's label/title/pill.
 * Adaptations for Noevx's sharedUi module: the AGSL mesh shader and the
 * android.graphics fallback paints are replaced by Compose Brush
 * gradients with the same colours, stops and geometry; the Palette
 * tints come from Noevx's rememberArtworkColors; the tick/win sounds
 * are not ported — Noevx has no gacha sound files, the roll stays
 * silent with haptic ticks only. The big cover and the pill roll; the
 * page itself is not a button, like Mochy.
 */
@Composable
private fun GachaPage(
    state: GachaState,
    onRoll: () -> Unit,
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
    isResultPlaying: Boolean,
    held: () -> Boolean = { false },
    peek: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val candidates = state.candidates
    val count = candidates.size
    val rolling = state.phase == GachaPhase.Rolling
    val result = state.result

    // Every cover's colours, from Noevx's artwork palette (Mochy loads a
    // 64px copy and runs Palette on it; same idea, same push-bright /
    // push-dark bands).
    val palettes = candidates.map { cover ->
        key(cover.videoId ?: cover.title) { rememberArtworkColors(cover.thumbnailUrl) }
    }
    val tints = palettes.map(::gachaTintFromPalette)
    val tintsState = rememberUpdatedState(tints)

    // Read only while drawing, so a new frame redraws the card without
    // recomposing it.
    val light = remember { mutableStateOf(GachaDefaultTint.light) }
    val deep = remember { mutableStateOf(GachaDefaultTint.deep) }
    val above = remember { mutableStateOf(GachaDefaultTint.light) }
    val below = remember { mutableStateOf(GachaDefaultTint.deep) }
    val clock = remember { mutableFloatStateOf(0f) }
    val speed = remember { mutableFloatStateOf(0f) }

    val currentHeld by rememberUpdatedState(held)
    LaunchedEffect(state) {
        var lastNanos = 0L
        var lastReel = state.reel.value
        var idleTime = 0f
        var wasBusy = false
        while (isActive) {
            // The pager keeps its neighbours composed; a card off to the
            // side doesn't need frames.
            if (abs(pageOffset()) >= 0.999f || currentHeld()) {
                lastNanos = 0L
                snapshotFlow { abs(pageOffset()) < 0.999f && !currentHeld() }.first { it }
                continue
            }
            withFrameNanos { now ->
                val dt = if (lastNanos == 0L) 1f / 60f else ((now - lastNanos) / 1e9f).coerceIn(0f, 0.1f)
                lastNanos = now
                val reel = state.reel.value
                val countNow = state.candidates.size
                // Covers per second, smoothed so the stretch and flare
                // ease in and out with the spin.
                val instant = abs(reel - lastReel) / dt.coerceAtLeast(1e-3f)
                speed.floatValue += (instant - speed.floatValue) * (1f - exp(-dt / 0.12f))
                lastReel = reel

                // The colours under the pointer, blended between the two
                // covers either side of it. The background trails them a
                // little, so a fast spin washes rather than flashes.
                var aboveTarget = GachaDefaultTint.light
                var belowTarget = GachaDefaultTint.deep
                val target = if (countNow == 0) {
                    GachaDefaultTint
                } else {
                    val base = floor(reel).toInt()
                    val between = reel - base
                    val tintsNow = tintsState.value
                    fun tintAt(offset: Int) =
                        tintsNow.getOrNull((base + offset).mod(countNow))
                    val from = tintAt(0) ?: GachaDefaultTint
                    val to = tintAt(1) ?: from
                    aboveTarget = lerp((tintAt(-1) ?: from).light, from.light, between)
                    belowTarget = lerp(to.deep, (tintAt(2) ?: to).deep, between)
                    GachaTint(lerp(from.light, to.light, between), lerp(from.deep, to.deep, between))
                }
                val busy = speed.floatValue > 0.05f || state.burst.value > 0f
                // At rest the slow sway and breathing only need ~30 steps
                // a second: a step is under 2px of a soft gradient, too
                // small to see, at a quarter of 120 Hz's redraws.
                idleTime += dt
                if (busy || idleTime >= IdleStepSeconds) {
                    val step = if (busy) dt else idleTime
                    idleTime = 0f
                    val follow = 1f - exp(-step / 0.22f)
                    light.value = settle(light.value, target.light, follow)
                    deep.value = settle(deep.value, target.deep, follow)
                    above.value = settle(above.value, aboveTarget, follow)
                    below.value = settle(below.value, belowTarget, follow)
                    clock.floatValue += step
                }
                wasBusy = busy
            }
            // Idle, there's no need to wake on every vsync just to wait
            // out the step.
            if (!wasBusy) delay(IdleWakeMillis)
        }
    }

    PageWipe(
        pageOffset = pageOffset,
        curve = wipeCurve,
        blur = renderEffectBlurSupported,
        modifier = modifier,
        peek = peek,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pageMediaDrift(pageOffset, peek),
        ) {
            val unit = maxHeight / GachaDesignHeight
            val focus = unit * GachaFocusSize
            val coverShape = RoundedCornerShape(unit * GachaCornerRadius)
            val density = LocalDensity.current

            // The wash, the glows and the win ring. Its own layer, so its
            // per-frame redraw doesn't re-record the reel or the shading.
            // Mochy's AGSL mesh (Android 13+) and its android.graphics
            // fallback are replaced here by Compose Brush gradients with
            // the same colours, stops and geometry — sharedUi cannot use
            // android.graphics.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer()
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val focusPx = focus.toPx()
                        val overhangPx = (unit * GachaOverhang).toPx()
                        val glowX = w + overhangPx - focusPx / 2f
                        val glowY = (unit * GachaCenterY).toPx()
                        onDrawBehind {
                            val lit = light.value
                            val dark = deep.value
                            val t = clock.floatValue
                            val rush = (speed.floatValue / 30f).coerceIn(0f, 1f)
                            val win = state.burst.value
                            // The deep colour fills the card and lightens
                            // towards the top right, the light swaying
                            // slowly so the card never sits still.
                            val sway = sin(t * 0.35f) * w * 0.12f
                            val x0 = w * 0.85f + sway
                            val dx = (w * 0.15f - sway) - x0
                            val dy = h
                            drawRect(
                                brush = Brush.linearGradient(
                                    colorStops = arrayOf(
                                        0f to lerp(dark, lit, 0.55f),
                                        0.5f to lerp(dark, lit, 0.22f),
                                        1f to dark,
                                    ),
                                    start = Offset(x0, 0f),
                                    end = Offset(x0 + dx, dy),
                                ),
                            )
                            // A second light wandering on the left, under
                            // the text.
                            val wanderX = w * (0.18f + 0.08f * sin(t * 0.23f))
                            val wanderY = h * (0.55f + 0.1f * sin(t * 0.31f + 1.3f))
                            val wanderR = w * 0.7f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0f to lit.copy(alpha = 0.32f),
                                        0.5f to lit.copy(alpha = 0.1f),
                                        1f to Color.Transparent,
                                    ),
                                    center = Offset(wanderX, wanderY),
                                    radius = wanderR,
                                ),
                                radius = wanderR,
                                center = Offset(wanderX, wanderY),
                            )
                            // The glow behind the big cover: breathing at
                            // rest, swelling with the spin, flaring on a win.
                            val breathe = 0.05f * sin(t * 1.4f)
                            val flare = if (win > 0f) sin(win * PI.toFloat()) * 0.55f else 0f
                            val glowR = focusPx * (1.05f + breathe + rush * 0.35f + flare)
                            val glowY2 = glowY + sin(t * 0.8f) * focusPx * 0.04f
                            val glowCore = (0.75f + rush * 0.2f).coerceAtMost(1f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0f to lit.copy(alpha = glowCore),
                                        0.45f to lit.copy(alpha = 0.32f),
                                        1f to Color.Transparent,
                                    ),
                                    center = Offset(glowX, glowY2),
                                    radius = glowR,
                                ),
                                radius = glowR,
                                center = Offset(glowX, glowY2),
                            )
                            // The blooms keep to the middle band of the
                            // card: the neighbouring covers' colours,
                            // turned a little round the wheel, so there's
                            // always a second and third colour in the field.
                            // (Mochy's AGSL shader blends these in one
                            // pass; here each bloom is a soft radial
                            // gradient at the same position and radius.)
                            val accentA = shiftHue(above.value, 26f, 1.05f, 0.95f)
                            val accentB = shiftHue(below.value, -22f, 1.1f, 1.45f)
                            val accentC = shiftHue(lit, 48f, 1f, 0.85f)
                            listOf(
                                Triple(
                                    Offset(
                                        w * (0.3f + 0.16f * sin(t * 0.17f + 0.7f)),
                                        h * (0.4f + 0.08f * cos(t * 0.23f)),
                                    ),
                                    w * 0.68f, accentA,
                                ),
                                Triple(
                                    Offset(
                                        w * (0.72f + 0.12f * sin(t * 0.13f + 2.1f)),
                                        h * (0.64f + 0.07f * sin(t * 0.29f + 0.4f)),
                                    ),
                                    w * 0.72f, accentB,
                                ),
                                Triple(
                                    Offset(
                                        w * (0.55f + 0.2f * sin(t * 0.11f + 4.2f)),
                                        h * (0.24f + 0.06f * cos(t * 0.19f + 1.1f)),
                                    ),
                                    w * 0.6f, accentC,
                                ),
                            ).forEach { (center, radius, accent) ->
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colorStops = arrayOf(
                                            0f to accent.copy(alpha = 0.5f),
                                            1f to Color.Transparent,
                                        ),
                                        center = center,
                                        radius = radius,
                                    ),
                                    radius = radius,
                                    center = center,
                                )
                            }
                            // The win: a ring that leaves the winner and
                            // fades as it grows.
                            if (win > 0f && win < 1f) {
                                drawCircle(
                                    color = lerp(lit, Color.White, 0.5f)
                                        .copy(alpha = (1f - win) * 0.9f),
                                    radius = focusPx * (0.55f + win * 1.1f),
                                    center = Offset(glowX, glowY),
                                    style = Stroke(
                                        width = (1f - win) * 10.dp.toPx() + 1.dp.toPx(),
                                    ),
                                )
                            }
                        }
                    },
            )

            // White until a cover loads, as a painter rather than a
            // background behind it: one draw per cover means a fading
            // cover can simply draw at lower alpha, instead of being
            // rendered offscreen and composited every frame.
            val blankCover = remember { ColorPainter(Color.White) }
            candidates.forEachIndexed { index, song ->
                key(song.videoId ?: song.title) {
                    AsyncImage(
                        model = song.thumbnailUrl.artworkAt(544),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        placeholder = blankCover,
                        error = blankCover,
                        fallback = blankCover,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = unit * GachaOverhang, y = unit * GachaCenterY - focus / 2)
                            .size(focus)
                            .graphicsLayer {
                                val d = reelDistance(index, state.reel.value, count)
                                val near = (1f - abs(d)).coerceIn(0f, 1f)
                                val landed = if (near > 0.5f) state.landPop.value else 1f
                                val scale = (GachaItemSize + (GachaFocusSize - GachaItemSize) * near) / GachaFocusSize * landed
                                // A fast reel stretches its covers a touch
                                // along the spin.
                                val stretch = 1f + (speed.floatValue / 120f).coerceAtMost(0.1f)
                                scaleX = scale
                                scaleY = scale * stretch
                                // Anchored on the right edge, like the
                                // Figma, so the covers grow leftwards.
                                transformOrigin = TransformOrigin(1f, 0.5f)
                                val slots = d * GachaPitch + GachaFocusGap * d.coerceIn(-1f, 1f)
                                translationY = slots * unit.toPx()
                                // A drum: covers tip away as they leave
                                // the middle.
                                rotationX = (-d * 18f).coerceIn(-50f, 50f)
                                cameraDistance = 14f * density.density
                                // Fade out towards the ends instead of
                                // popping out of sight.
                                alpha = (2.7f - abs(d)).coerceIn(0f, 1f)
                                compositingStrategy = CompositingStrategy.ModulateAlpha
                                shape = coverShape
                                clip = true
                            },
                    )
                }
            }

            // The hero's own top and bottom shading, over the reel.
            // Never changes, so it's recorded once in its own layer.
            // Each shade is clear beyond 44% of the height, so it's only
            // drawn over its own part.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer()
                    .drawWithCache {
                        val h = size.height
                        val shadeStops = 13
                        val topColors = (0..shadeStops).map { i ->
                            val y = i.toFloat() / shadeStops * TopShadeEnd
                            val a = 0.85f * (1f - smoothstep(0f, TopShadeEnd, y)).let { it * it }
                            Color.Black.copy(alpha = a)
                        }
                        val topBrush = Brush.verticalGradient(
                            colorStops = (0..shadeStops).map { i ->
                                i.toFloat() / shadeStops to topColors[i]
                            }.toTypedArray(),
                            startY = 0f,
                            endY = h * TopShadeEnd,
                        )
                        val bottomColors = (0..shadeStops).map { i ->
                            val y = BottomShadeStart + i.toFloat() / shadeStops * (1f - BottomShadeStart)
                            Color.Black.copy(alpha = smoothstep(BottomShadeStart, 1f, y))
                        }
                        val bottomBrush = Brush.verticalGradient(
                            colorStops = (0..shadeStops).map { i ->
                                i.toFloat() / shadeStops to bottomColors[i]
                            }.toTypedArray(),
                            startY = h * BottomShadeStart,
                            endY = h,
                        )
                        onDrawBehind {
                            drawRect(
                                topBrush,
                                topLeft = Offset.Zero,
                                size = Size(size.width, h * TopShadeEnd),
                            )
                            drawRect(
                                bottomBrush,
                                topLeft = Offset(0f, h * BottomShadeStart),
                                size = Size(size.width, h * (1f - BottomShadeStart)),
                            )
                        }
                    },
            )
            // B. Pudar bawah yang sama dengan kartu hero lain — shade
            // bawah kartu ini mentok hitam 1.0 tanpa edgeFade, jadi
            // ujungnya ketemu feed putih dengan garis keras.
            HeroBottomEdgeFade()

            // The pointer, knocked back a little by every cover that
            // ticks past it.
            if (count > 0) {
                Canvas(
                    modifier = Modifier
                        .offset(
                            x = unit * (GachaPointerX - GachaPointerWidth / 2f),
                            y = unit * (GachaPointerY - GachaPointerHeight / 2f),
                        )
                        .size(width = unit * GachaPointerWidth, height = unit * GachaPointerHeight)
                        .graphicsLayer {
                            val kick = state.pointerKick.value
                            translationX = -kick * 7.dp.toPx()
                            rotationZ = -kick * 9f
                            // A little pulse when it lands.
                            val win = state.burst.value
                            val pop = if (win > 0f) 1f + 0.18f * sin(win * PI.toFloat()) else 1f
                            scaleX = pop
                            scaleY = pop
                        },
                ) {
                    val path = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width, size.height / 2f)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(path, GachaPointerColor)
                }
            }

            // The big cover is a roll button too.
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = unit * GachaOverhang, y = unit * GachaCenterY - focus / 2)
                    .size(focus)
                    .clickable(enabled = !rolling) { onRoll() },
            )
        }

        // The text: Mochy's label (Gacha here! / Now playing / You got),
        // "Random plays" while idle or rolling, the winning song once it
        // lands, and the roll pill with the tumbling die.
        Box(
            modifier = Modifier
                .matchParentSize()
                .pageTextDrift(pageOffset, peek),
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(
                        start = 36.dp,
                        end = 36.dp,
                        bottom = if (isLandscapeWindow()) 46.dp else 64.dp,
                    ),
            ) {
                val label = when {
                    result == null || rolling -> stringResource(Res.string.hero_gacha_here)
                    isResultPlaying -> stringResource(Res.string.hero_now_playing)
                    else -> stringResource(Res.string.hero_you_got)
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.69f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val title = if (result == null || rolling) {
                    stringResource(Res.string.hero_random_plays)
                } else {
                    val artists = result.subtitle
                    if (artists.isNotBlank()) "${result.title} - $artists" else result.title
                }
                AnimatedContent(
                    targetState = title,
                    transitionSpec = {
                        (slideInVertically(spring(dampingRatio = 0.8f, stiffness = 420f)) { it / 3 } + fadeIn(tween(220)))
                            .togetherWith(slideOutVertically(tween(160)) { -it / 3 } + fadeOut(tween(140)))
                            .using(SizeTransform(clip = false))
                    },
                    label = "gachaTitle",
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                GachaPill(
                    phase = state.phase,
                    onClick = onRoll,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
    }
}

/**
 * Mochy's Summon Speed Dial card: a tilted 4x4 grid of the covers the
 * listener reaches for, over a wash of the anchor cover's colours,
 * "Summon speed dial" in 36sp and a Summon pill. The whole card summons
 * — the sheet it opens lives in MainActivity, which owns the recents the
 * sheet lists. Geometri ikut Figma Mochy: tile 44% lebar hero, jarak 5%,
 * miring -17°, pusat grid di 0.56/0.36 hero.
 */
@Composable
private fun SpeedDialPage(
    card: HomeHeroCard,
    onSummon: () -> Unit,
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
    peek: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val covers = card.speedDialCovers
    val palette = rememberArtworkColors(card.item.thumbnailUrl)

    PageWipe(
        pageOffset = pageOffset,
        curve = wipeCurve,
        blur = renderEffectBlurSupported,
        modifier = modifier,
        peek = peek,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                // Mochy: the whole card summons, no offset gate — a tap
                // anywhere on it opens the sheet. The pager lays pages
                // side by side, so a neighbour off-screen cannot steal
                // the tap; the old canClick gate only swallowed taps
                // while the pager was still settling.
                .clickable { onSummon() },
        ) {
            // Wash dari warna cover jangkar.
            MeshGradientBackground(
                palette = palette,
                trackKey = card.item.videoId ?: card.item.title,
                continuous = false,
                blurRadius = 48.dp,
                modifier = Modifier
                    .fillMaxSize()
                    .pageMediaDrift(pageOffset, peek),
            )
            // Grid miring di belakang teks.
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .pageMediaDrift(pageOffset, peek),
            ) {
                val tile = maxWidth * 0.44f
                val gap = maxWidth * 0.05f
                val grid = tile * 4 + gap * 3
                Box(
                    modifier = Modifier
                        .size(grid)
                        .offset(
                            x = maxWidth * 0.56f - grid / 2,
                            y = maxHeight * 0.36f - grid / 2,
                        )
                        .rotate(-17f),
                ) {
                    for (row in 0 until 4) {
                        for (col in 0 until 4) {
                            val cover = covers.getOrNull(
                                (row * 4 + col) % covers.size.coerceAtLeast(1),
                            )
                            Box(
                                modifier = Modifier
                                    .offset(x = (tile + gap) * col, y = (tile + gap) * row)
                                    .size(tile)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.08f)),
                            ) {
                                cover?.let {
                                    AsyncImage(
                                        model = it.artworkAt(400),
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
            // Scrim bawah supaya judul terbaca di atas grid.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.5f to Color.Black.copy(alpha = 0.35f),
                            1f to Color.Black.copy(alpha = 0.7f),
                        ),
                    ),
            )
            // B. Pudar bawah yang sama dengan kartu hero lain — kartu ini
            // sebelumnya tidak punya edgeFade sama sekali, jadi ujung
            // hitamnya ketemu feed putih dengan garis keras.
            HeroBottomEdgeFade()
            // Judul + pill, duduk sama seperti teks hero lain.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .pageTextDrift(pageOffset, peek),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(
                            start = 36.dp,
                            end = 30.dp,
                            bottom = if (isLandscapeWindow()) 46.dp else 64.dp,
                        ),
                ) {
                    Text(
                        text = stringResource(Res.string.hero_speed_dial),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    // Pill "Summon" 33dp putih 64%, glyph gelap.
                    // Mochy: the pill itself summons too (onPillClick).
                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .height(33.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.64f))
                            .clickable { onSummon() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.hero_summon),
                                style = MaterialTheme.typography.labelLarge,
                                color = PillGlyph,
                            )
                            Icon(
                                SfIcons.ChevronRight,
                                contentDescription = null,
                                tint = PillGlyph,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                // Mochy: chevron ganda di kanan bawah, di atas judul.
                SummonChevrons(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 92.dp)
                        .offset(x = 18.dp),
                )
            }
        }
    }
}

/** Mochy's double chevron on the Speed Dial card: two chevrons fading down. */
@Composable
private fun SummonChevrons(modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .size(width = 96.dp, height = 60.dp)
            .drawWithCache {
                val stroke = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val brush = Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.42f),
                    1f to Color.White.copy(alpha = 0.08f),
                )
                val arm = size.height / 2f - stroke.width
                val reach = arm * 0.8f
                val chevrons = Path().apply {
                    listOf(size.width * 0.3f, size.width * 0.72f).forEach { tipX ->
                        moveTo(tipX - reach, size.height / 2f - arm)
                        lineTo(tipX, size.height / 2f)
                        lineTo(tipX - reach, size.height / 2f + arm)
                    }
                }
                onDrawBehind { drawPath(chevrons, brush, style = stroke) }
            },
    )
}

/** The die on the roll pill: a white rounded square showing five. It tumbles while the reel spins (Mochy). */
@Composable
private fun GachaDie(spinning: Boolean) {
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(spinning) {
        if (spinning) {
            while (true) {
                rotation.animateTo(rotation.value + 360f, tween(620, easing = LinearEasing))
            }
        } else {
            // Settle on the nearest face, with a little wobble.
            val rest = (rotation.value / 90f).roundToInt() * 90f
            rotation.animateTo(rest, spring(dampingRatio = 0.45f, stiffness = 300f))
        }
    }
    Canvas(
        modifier = Modifier
            .size(21.dp)
            .graphicsLayer { rotationZ = rotation.value },
    ) {
        drawRoundRect(color = Color.White, cornerRadius = CornerRadius(4.5.dp.toPx()))
        val pip = 2.1.dp.toPx()
        val near = size.width * 0.28f
        val far = size.width * 0.72f
        val mid = size.width / 2f
        listOf(
            Offset(near, near), Offset(far, near),
            Offset(mid, mid),
            Offset(near, far), Offset(far, far),
        ).forEach { drawCircle(color = GachaPipColor, radius = pip, center = it) }
    }
}

@Composable
private fun GachaPill(
    phase: GachaPhase,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val text = when (phase) {
        GachaPhase.Idle -> stringResource(Res.string.hero_roll)
        GachaPhase.Rolling -> stringResource(Res.string.hero_rolling)
        GachaPhase.Landed -> stringResource(Res.string.hero_roll_again)
    }
    Box(
        modifier = modifier
            .height(33.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.64f))
            .clickable(enabled = phase != GachaPhase.Rolling) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            GachaDie(spinning = phase == GachaPhase.Rolling)
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = PillGlyph,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}

@Composable
private fun HeroLabelLine(card: HomeHeroCard, isNowPlaying: Boolean = false) {
    val label = when (card.kind) {
        HomeHeroKind.SIMILAR_TO -> card.label
        // D. Bila lagu Continue sedang diputar (sama dengan yang di
        // mini player), labelnya "Sedang diputar", bukan "Lanjutkan".
        // "Lanjutkan" hanya bila lagu itu belum diputar.
        HomeHeroKind.CONTINUE -> if (isNowPlaying) stringResource(Res.string.hero_now_playing)
        else stringResource(Res.string.hero_continue)
        HomeHeroKind.ON_REPEAT -> stringResource(Res.string.hero_on_repeat)
        HomeHeroKind.KEEP_LISTENING -> stringResource(Res.string.hero_recently_played)
        HomeHeroKind.GACHA -> stringResource(Res.string.hero_gacha_here)
        HomeHeroKind.SPEED_DIAL -> stringResource(Res.string.hero_speed_dial)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.69f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        card.reasonCoverUrl?.let { url ->
            Spacer(Modifier.width(6.dp))
            AsyncImage(
                model = url.artworkAt(120),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(LABEL_COVER_SIZE)
                    .clip(if (card.roundReasonCover) CircleShape else LABEL_COVER_SHAPE)
                    .background(Color.White.copy(alpha = 0.15f)),
            )
        }
        card.reasonSubject?.let { subject ->
            Spacer(Modifier.width(6.dp))
            Text(
                text = subject,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

@Composable
private fun HeroPill(
    state: PillState,
    modifier: Modifier = Modifier,
) {
    // Mochy: putih 64%, tinggi 33dp, glyph gelap 0xFF2F2F2F — bukan putih
    // solid dengan hitam pekat.
    val targetState = state
    Box(
        modifier = modifier
            .height(33.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.64f)),
    ) {
        AnimatedContent(
            targetState = targetState,
            transitionSpec = {
                (scaleIn(initialScale = 0.6f, animationSpec = spring(dampingRatio = 0.55f, stiffness = 650f)) + fadeIn(tween(130)))
                    .togetherWith(scaleOut(targetScale = 0.6f, animationSpec = tween(110)) + fadeOut(tween(90)))
                    .using(SizeTransform(clip = false) { _, _ -> spring(dampingRatio = 0.75f, stiffness = 520f) })
            },
            label = "heroPill",
        ) { state ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxHeight(),
            ) {
                when (state) {
                    PillState.Play -> {
                        Icon(SfIcons.Play, contentDescription = null, tint = PillGlyph, modifier = Modifier.size(18.dp))
                        Text(text = stringResource(Res.string.play), style = MaterialTheme.typography.labelLarge, color = PillGlyph, modifier = Modifier.padding(start = 4.dp))
                    }
                    PillState.Pause -> {
                        Icon(SfIcons.Pause, contentDescription = null, tint = PillGlyph, modifier = Modifier.size(18.dp))
                        Text(text = stringResource(Res.string.pause), style = MaterialTheme.typography.labelLarge, color = PillGlyph, modifier = Modifier.padding(start = 4.dp))
                    }
                    PillState.View -> {
                        Text(text = stringResource(Res.string.hero_view), style = MaterialTheme.typography.labelLarge, color = PillGlyph)
                    }
                }
            }
        }
    }
}

private val PillGlyph = Color(0xFF2F2F2F)

private enum class PillState { Play, Pause, View }