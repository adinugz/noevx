package com.music.noevx.ui.replay

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// ADAPT (noevx) imports: capture + share wiring, Montserrat, real artwork,
// and the app's data layer. The slide code above this line is untouched.
import android.content.Context
import android.graphics.Bitmap as AndroidBitmap
import android.graphics.Canvas as AndroidCanvas
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.TextStyle
import coil3.compose.AsyncImage
import com.music.noevx.data.stats.ReplaySummary
import com.music.noevx.ui.theme.MontserratFest
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale

// ============================================================================
// 1. COLOR PALETTE (Exact Editorial Grunge Festival Reference)
// ============================================================================
object NoevxFestColors {
    val ElectricBlue = Color(0xFF2A00FF)
    val HotMagenta = Color(0xFFFF00B8)
    val LightPink = Color(0xFFFF99E6)
    val AcidYellow = Color(0xFFEAFF00)
    val NeonGreen = Color(0xFF00FF2E)
    val StarkBlack = Color(0xFF0A0A0A)
    val CrispWhite = Color(0xFFFFFFFF)
    val DeepPurple = Color(0xFF4A25E8)
}

// ============================================================================
// 1b. URBAN STICKERBOMB PALETTE + HELPERS (matches the main Wrapped poster:
// white page, checkerboard strips, black-bordered cards, hard shadows,
// tilted coloured labels, doodles)
// ============================================================================
object Urb {
    val Pink = Color(0xFFFF2E88)
    val PinkLight = Color(0xFFFF7AD9)
    val Yellow = Color(0xFFEAFF00)
    val Blue = Color(0xFF4FC3F7)
    val Green = Color(0xFF00FF2E)
    val Black = Color(0xFF161616)
    val White = Color(0xFFFFFFFF)
    val Grey = Color(0xFF666666)
}

/** Checkerboard strips: 4 rows of squares at the top and bottom of a slide. */
@Composable
fun UrbanCheckerboard(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sq = size.width / 54f
        val rows = 4
        for (i in 0 until 54) {
            for (j in 0 until rows) {
                if ((i + j) % 2 == 0) {
                    drawRect(Color.Black, Offset(i * sq, j * sq), Size(sq, sq))
                    val by = size.height - rows * sq + j * sq
                    drawRect(Color.Black, Offset(i * sq, by), Size(sq, sq))
                }
            }
        }
    }
}

/** White card with a 3px black border and a hard black offset shadow. */
@Composable
fun UrbanCard(
    modifier: Modifier = Modifier,
    rotationDeg: Float = 0f,
    bgColor: Color = Urb.White,
    shadowColor: Color = Urb.Black,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.rotate(rotationDeg)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp)
                .background(shadowColor)
        )
        Box(
            modifier = Modifier
                .background(bgColor)
                .border(3.dp, Urb.Black)
        ) { content() }
    }
}

/** Tilted coloured pill with a black border and a hard black shadow. */
@Composable
fun UrbanLabel(
    text: String,
    bgColor: Color,
    textColor: Color = Urb.Black,
    rotationDeg: Float = -2f,
    fontSize: androidx.compose.ui.unit.TextUnit = 10.sp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.rotate(rotationDeg)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 2.dp, y = 2.dp)
                .background(Urb.Black)
        )
        Box(
            modifier = Modifier
                .background(bgColor)
                .border(2.dp, Urb.Black)
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = text,
                color = textColor,
                fontSize = fontSize,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp
            )
        }
    }
}

/** Lightning-bolt doodle (yellow fill, black outline). */
@Composable
fun UrbanBolt(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.55f, 0f)
            lineTo(w * 0.25f, h * 0.55f)
            lineTo(w * 0.45f, h * 0.55f)
            lineTo(w * 0.35f, h)
            lineTo(w * 0.80f, h * 0.40f)
            lineTo(w * 0.55f, h * 0.40f)
            close()
        }
        drawPath(path, color = color)
        drawPath(path, color = Color.Black, style = Stroke(width = 2.dp.toPx()))
    }
}

/** Five-point star doodle (fill + black outline). */
@Composable
fun UrbanStar(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outer = size.minDimension / 2f
        val inner = outer * 0.45f
        val path = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outer else inner
            val angle = -PI.toFloat() / 2f + i * PI.toFloat() / 5f
            val x = cx + r * cos(angle)
            val y = cy + r * sin(angle)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color = color)
        drawPath(path, color = Color.Black, style = Stroke(width = 2.dp.toPx()))
    }
}

/** Smiley-face doodle. */
@Composable
fun UrbanSmiley(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f
        drawCircle(color = color, radius = r, center = Offset(cx, cy))
        drawCircle(color = Color.Black, radius = r, center = Offset(cx, cy), style = Stroke(width = 2.dp.toPx()))
        val eyeR = r * 0.12f
        drawCircle(color = Color.Black, radius = eyeR, center = Offset(cx - r * 0.35f, cy - r * 0.25f))
        drawCircle(color = Color.Black, radius = eyeR, center = Offset(cx + r * 0.35f, cy - r * 0.25f))
        drawArc(
            color = Color.Black,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.55f, cy - r * 0.45f),
            size = Size(r * 1.1f, r * 1.1f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

/** Four-petal flower doodle. */
@Composable
fun UrbanFlower(petalColor: Color, centerColor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f
        val petalR = r * 0.42f
        val dist = r * 0.55f
        listOf(
            Offset(cx, cy - dist),
            Offset(cx + dist, cy),
            Offset(cx, cy + dist),
            Offset(cx - dist, cy)
        ).forEach { drawCircle(color = petalColor, radius = petalR, center = it) }
        drawCircle(color = centerColor, radius = r * 0.35f, center = Offset(cx, cy))
        drawCircle(color = Color.Black, radius = r * 0.35f, center = Offset(cx, cy), style = Stroke(width = 1.5.dp.toPx()))
    }
}

// ============================================================================
// 2. DATA MODELS (With exact URLs from HTML preview + ready for Room/ViewModel)
// ============================================================================
data class WrappedSongItem(
    val rank: Int,
    val title: String,
    val artist: String,
    val durationText: String,
    val playsText: String = "",
    val coverUrl: String? = null,
    val fallbackColor: Color = NoevxFestColors.HotMagenta
)

data class WrappedArtistItem(
    val rank: Int,
    val name: String,
    val durationText: String,
    val playsText: String = "",
    val avatarUrl: String? = null,
    val fallbackColor: Color = NoevxFestColors.ElectricBlue
)

data class WrappedAlbumItem(
    val rank: Int,
    val title: String,
    val artist: String,
    val durationText: String,
    val playsText: String = "",
    val coverUrl: String? = null,
    val fallbackColor: Color = NoevxFestColors.NeonGreen
)

data class WrappedGenreItem(
    val rank: Int,
    val name: String,
    val durationText: String
)

data class NoevxWrappedUiState(
    val userName: String = "NHOE",
    val memberSince: String = "MEMBER SINCE 10/26",
    val dateRangeBadge: String = "25/10 - 26/10",
    val totalMinutes: String = "1,430",
    val totalHoursNote: String = "≈ 23.8 Jam Non-stop",
    val totalPlays: Int = 365,
    val totalSongsExplored: Int = 394,
    val totalArtistsExplored: Int = 202,
    val totalAlbumsExplored: Int = 311,
    val biggestDayDate: String = "27 Oktober",
    val biggestDayDuration: String = "5h 42m",
    val peakHour: String = "10 PM",
    val topSongs: List<WrappedSongItem> = defaultTopSongs(),
    val topArtists: List<WrappedArtistItem> = defaultTopArtists(),
    val topAlbums: List<WrappedAlbumItem> = defaultTopAlbums(),
    val topGenres: List<WrappedGenreItem> = defaultTopGenres(),
    val slideTrackLabels: List<String> = listOf(
        "♪ Noevx Intro — Wrapped 26",
        "♪ Strange Trails — Lord Huron",
        "♪ Siggerr — Empty (Top Artist)",
        "♪ AURORA — Runaway (12 min • 3 Plays)",
        "♪ My Chemical Romance — The Black Parade",
        "♪ Oasis & Reality Club — Rock / Indie Mix",
        "♪ NewDad — MADRA (Late Night 10 PM)",
        "♪ Hindia & Perunggu — 2026 Rewind",
        "♪ Noevx Wrapped 26 — Finale Anthem"
    )
)

fun defaultTopSongs() = listOf(
    WrappedSongItem(
        rank = 1,
        title = "Runaway",
        artist = "AURORA",
        durationText = "12 min",
        playsText = "3 Plays",
        coverUrl = "https://images.unsplash.com/photo-1516450360452-9312f5e86fc7?auto=format&fit=crop&w=700&q=80",
        fallbackColor = Color(0xFF9333EA)
    ),
    WrappedSongItem(
        rank = 2,
        title = "Pamit Rabi",
        artist = "Silvy Kumalasari",
        durationText = "11 min",
        coverUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=600&q=80",
        fallbackColor = Color(0xFFEAB308)
    ),
    WrappedSongItem(
        rank = 3,
        title = "The Night We Met",
        artist = "Lord Huron",
        durationText = "9 min",
        coverUrl = "https://images.unsplash.com/photo-1448375240586-882707db888b?auto=format&fit=crop&w=600&q=80",
        fallbackColor = Color(0xFF16A34A)
    ),
    WrappedSongItem(
        rank = 4,
        title = "Menepi",
        artist = "Regita Echa",
        durationText = "9 min",
        coverUrl = "https://images.unsplash.com/photo-1492562080023-ab3db95bfbce?auto=format&fit=crop&w=600&q=80",
        fallbackColor = Color(0xFFEC4899)
    ),
    WrappedSongItem(
        rank = 5,
        title = "Pamit Rabi (feat. Ajeng Febria)",
        artist = "Lavora",
        durationText = "9 min",
        coverUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&w=600&q=80",
        fallbackColor = Color(0xFF2563EB)
    )
)

fun defaultTopArtists() = listOf(
    WrappedArtistItem(
        rank = 1,
        name = "Siggerr",
        durationText = "1h 35m",
        playsText = "26 Plays",
        avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=700&q=80",
        fallbackColor = Color(0xFF22C55E)
    ),
    WrappedArtistItem(
        rank = 2,
        name = "Oasis",
        durationText = "55 min",
        avatarUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&w=600&q=80",
        fallbackColor = Color(0xFF52525B)
    ),
    WrappedArtistItem(
        rank = 3,
        name = "Reality Club",
        durationText = "43 min",
        avatarUrl = "https://images.unsplash.com/photo-1524368535928-5b5e00ddc76b?auto=format&fit=crop&w=600&q=80",
        fallbackColor = Color(0xFFF59E0B)
    ),
    WrappedArtistItem(
        rank = 4,
        name = "Hindia",
        durationText = "36 min",
        avatarUrl = "https://images.unsplash.com/photo-1492562080023-ab3db95bfbce?auto=format&fit=crop&w=600&q=80",
        fallbackColor = Color(0xFF3B82F6)
    ),
    WrappedArtistItem(
        rank = 5,
        name = "NewDad",
        durationText = "35 min",
        avatarUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=600&q=80",
        fallbackColor = Color(0xFF8B5CF6)
    )
)

fun defaultTopAlbums() = listOf(
    WrappedAlbumItem(
        rank = 1,
        title = "The Black Parade",
        artist = "My Chemical Romance",
        durationText = "23 min",
        playsText = "6 Plays",
        coverUrl = "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&w=700&q=80",
        fallbackColor = Color(0xFF3F3F46)
    ),
    WrappedAlbumItem(
        rank = 2,
        title = "Memorandum",
        artist = "Perunggu",
        durationText = "19 min",
        coverUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&w=600&q=80",
        fallbackColor = Color(0xFFB45309)
    ),
    WrappedAlbumItem(
        rank = 3,
        title = "Empty",
        artist = "siggerr",
        durationText = "17 min",
        coverUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=600&q=80",
        fallbackColor = Color(0xFF0284C7)
    ),
    WrappedAlbumItem(
        rank = 4,
        title = "MADRA",
        artist = "NewDad",
        durationText = "15 min",
        fallbackColor = Color(0xFF2563EB)
    ),
    WrappedAlbumItem(
        rank = 5,
        title = "What Do You Really Know?",
        artist = "Reality Club",
        durationText = "14 min",
        fallbackColor = Color(0xFF16A34A)
    )
)

fun defaultTopGenres() = listOf(
    WrappedGenreItem(1, "Rock", "6h 5m"),
    WrappedGenreItem(2, "Indie", "3h 49m"),
    WrappedGenreItem(3, "Dream Pop", "2h 54m"),
    WrappedGenreItem(4, "Pop", "2h 40m"),
    WrappedGenreItem(5, "Indie Pop", "1h 36m")
)

// ============================================================================
// 3. MAIN SCREEN COMPOSABLE (1:1 Match with HTML including 3D Tilt & Ripples)
// ============================================================================
data class TouchRippleEffect(
    val id: Long,
    val position: Offset,
    val color: Color
)

@Composable
fun NoevxWrappedScreen(
    state: NoevxWrappedUiState = remember { NoevxWrappedUiState() },
    isBlackAndWhite: Boolean = true,
    onClose: () -> Unit = {},
    /** Slide index to open on (0..8); the MainActivity mount maps the entry page here. */
    startSlide: Int = 0,
    /**
     * Shares the card that was on screen when the button was pressed.
     * The bitmap, when non-null, is a capture of that very slide; null means
     * the capture failed and the caller falls back to the Canvas poster.
     */
    onShare: (Int, AndroidBitmap?) -> Unit = { _, _ -> },
    /** Holds the auto-advance clock while something is up in front of the story. */
    paused: Boolean = false,
    imageContent: @Composable (
        imageUrl: String?,
        fallbackTitle: String,
        fallbackColor: Color,
        isBw: Boolean,
        modifier: Modifier
    ) -> Unit = { _, title, color, bw, mod ->
        DefaultFestivalArtworkPlaceholder(
            title = title,
            accentColor = color,
            isBlackAndWhite = bw,
            modifier = mod
        )
    }
) {
    val totalSlides = 9 // 8 Story + 1 Main Wrapped Card
    var currentSlide by remember { mutableIntStateOf(startSlide.coerceIn(0, totalSlides - 1)) }
    var slideProgress by remember { mutableFloatStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var bwMode by remember { mutableStateOf(isBlackAndWhite) }

    // ADAPT (noevx): capture + share, mirroring the old story viewer. The
    // capture records only the slide (see the capture Box below), never the
    // chrome; a failed capture yields null and the sheet falls back to the
    // Canvas poster — it must never crash (QA4 crashfix lesson: every step
    // after toImageBitmap is guarded too).
    val captureLayer = rememberGraphicsLayer()
    var capturing by remember { mutableStateOf(false) }
    val shareScope = rememberCoroutineScope()

    fun requestShare(index: Int) {
        shareScope.launch {
            capturing = true
            // Wait for the capture draw to land: the capturing flag needs a
            // recomposition + draw before toImageBitmap reads anything.
            // 2 frames was not enough on device (capture returned null and
            // the sheet fell back to the old Canvas poster).
            withFrameNanos {}
            withFrameNanos {}
            withFrameNanos {}
            withFrameNanos {}
            val raw = runCatching { captureLayer.toImageBitmap().asAndroidBitmap() }.getOrNull()
            capturing = false
            val bitmap = raw?.let { src ->
                runCatching {
                    val software = if (src.config == AndroidBitmap.Config.HARDWARE) {
                        AndroidBitmap.createBitmap(src.width, src.height, AndroidBitmap.Config.ARGB_8888)
                            .also { dst -> AndroidCanvas(dst).drawBitmap(src, 0f, 0f, null) }
                    } else {
                        src
                    }
                    // The frame is 9:16 by construction, so scaling to the
                    // share size 1080x1920 keeps every proportion.
                    if (software.width != 1080 || software.height != 1920) {
                        AndroidBitmap.createScaledBitmap(software, 1080, 1920, true)
                    } else {
                        software
                    }
                }.getOrNull()
            }
            onShare(index, bitmap)
        }
    }

    // 3D Poster Parallax Tilt angles (matches `perspective(900px) rotateY rotateX` in HTML)
    var tiltPitchX by remember { mutableFloatStateOf(0f) }
    var tiltRollY by remember { mutableFloatStateOf(0f) }
    val animatedTiltX by animateFloatAsState(tiltPitchX, tween(160), label = "tiltX")
    val animatedTiltY by animateFloatAsState(tiltRollY, tween(160), label = "tiltY")

    // Touch paint-splatter ripples
    val ripples = remember { mutableStateListOf<TouchRippleEffect>() }
    val ripplePalette = listOf(
        Urb.Yellow,
        Urb.Pink,
        Urb.Green,
        Urb.White
    )

    // Auto-advance timer (pauses while finger is holding the screen, while
    // the share sheet is up, and at the last slide: the story stops at the
    // end instead of looping back to the start.
    LaunchedEffect(currentSlide, isHolding, paused) {
        val stepMs = 40L
        val durationMs = 5500f
        while (!isHolding && !paused) {
            delay(stepMs)
            slideProgress += (stepMs / durationMs)
            if (slideProgress >= 1f) {
                if (currentSlide >= totalSlides - 1) {
                    slideProgress = 1f
                    break
                }
                slideProgress = 0f
                currentSlide++
            }
        }
    }

    val chromeAlpha by animateFloatAsState(
        targetValue = if (isHolding) 0f else 1f,
        animationSpec = tween(200),
        label = "chromeAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF141417)),
        contentAlignment = Alignment.Center
    ) {
        // 9:16 Story Poster Container with 3D Tilt & Combined Tap/Hold/Swipe Gesture.
        // ADAPT (noevx): everything the story draws sits under MontserratFest,
        // so Texts without an explicit fontFamily render in Montserrat.
        CompositionLocalProvider(LocalTextStyle provides TextStyle(fontFamily = MontserratFest)) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(9f / 16f, matchHeightConstraintsFirst = false)
                .graphicsLayer {
                    rotationX = animatedTiltX
                    rotationY = animatedTiltY
                    cameraDistance = 14f * density
                }
                .pointerInput(currentSlide) {
                    awaitEachGesture {
                        // ADAPT (noevx): only unconsumed downs start a gesture,
                        // so taps on chrome buttons (share, close, progress bars)
                        // do not also advance the slide.
                        val down = awaitFirstDown()
                        val downTime = System.currentTimeMillis()
                        val startPos = down.position
                        var lastPos = startPos

                        isHolding = true
                        // Spawn paint-splatter ripple at exact touch coordinates
                        ripples.add(
                            TouchRippleEffect(
                                id = downTime,
                                position = startPos,
                                color = ripplePalette[currentSlide % ripplePalette.size]
                            )
                        )

                        // Update 3D tilt while finger moves/holds
                        val updateTilt: (Offset) -> Unit = { pos ->
                            val nx = ((pos.x / size.width) - 0.5f) * 2f
                            val ny = ((pos.y / size.height) - 0.5f) * 2f
                            tiltRollY = (nx * 4.5f).coerceIn(-6f, 6f)
                            tiltPitchX = (-ny * 4.5f).coerceIn(-6f, 6f)
                        }
                        updateTilt(startPos)

                        do {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull()
                            if (change != null) {
                                lastPos = change.position
                                updateTilt(lastPos)
                            }
                        } while (event.changes.any { it.pressed })

                        // Finger released
                        isHolding = false
                        tiltPitchX = 0f
                        tiltRollY = 0f

                        val elapsed = System.currentTimeMillis() - downTime
                        val deltaX = lastPos.x - startPos.x

                        if (abs(deltaX) > 48.dp.toPx()) {
                            // Swipe Left / Right — stops at the ends, no looping.
                            if (deltaX < 0) {
                                if (currentSlide < totalSlides - 1) {
                                    slideProgress = 0f
                                    currentSlide++
                                }
                            } else {
                                if (currentSlide > 0) {
                                    slideProgress = 0f
                                    currentSlide--
                                }
                            }
                        } else if (elapsed < 235L) {
                            // Quick Tap Left (1/3) or Right (2/3) — stops at the ends.
                            if (startPos.x < size.width * 0.34f) {
                                if (currentSlide > 0) {
                                    slideProgress = 0f
                                    currentSlide--
                                }
                            } else {
                                if (currentSlide < totalSlides - 1) {
                                    slideProgress = 0f
                                    currentSlide++
                                }
                            }
                        }
                    }
                }
        ) {
            // ADAPT (noevx): the capture records ONLY the slide + grain, never
            // the chrome (progress bars, header, footer) or touch ripples.
            val captureModifier = Modifier.drawWithContent {
                if (capturing) {
                    captureLayer.record { this@drawWithContent.drawContent() }
                    drawLayer(captureLayer)
                } else {
                    drawContent()
                }
            }
            Box(Modifier.fillMaxSize().then(captureModifier)) {
            // Animated Slide Content
            AnimatedContent(
                targetState = currentSlide,
                transitionSpec = {
                    (fadeIn(tween(320)) + scaleIn(initialScale = 0.985f, animationSpec = tween(320)))
                        .togetherWith(fadeOut(tween(220)))
                },
                label = "WrappedSlideTransition"
            ) { slideIndex ->
                when (slideIndex) {
                    0 -> Slide1WrappedReady(state, bwMode, imageContent)
                    1 -> Slide2MinutesListened(state, bwMode, imageContent)
                    2 -> Slide3TopArtist(state, bwMode, imageContent)
                    3 -> Slide4TopSong(state, bwMode, imageContent)
                    4 -> Slide5TopAlbum(state, bwMode, imageContent)
                    5 -> Slide6TopGenres(state)
                    6 -> Slide7ExplorationStats(state, bwMode, imageContent)
                    7 -> Slide8Summary2026(state)
                    8 -> Slide9MainWrappedPoster(state, bwMode, imageContent)
                }
            }

            // Screen-Print Halftone Grain & Vignette Overlay ("Sentuhan Kertas Poster")
            ScreenPrintGrainOverlay(modifier = Modifier.fillMaxSize())
            }

            // Active Touch Paint-Splatter Ripples
            ripples.forEach { ripple ->
                TouchSplatterRippleView(
                    ripple = ripple,
                    onFinished = { ripples.remove(ripple) }
                )
            }

            // TOP STORY PROGRESS BARS, NOW PLAYING PILL & NOEVX HEADER
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .alpha(chromeAlpha)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.70f),
                                Color.Black.copy(alpha = 0.25f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                // 9 Clickable Progress Bars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 0 until totalSlides) {
                        val barFill = when {
                            i < currentSlide -> 1f
                            i > currentSlide -> 0f
                            else -> slideProgress.coerceIn(0f, 1f)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.30f))
                                .clickable {
                                    slideProgress = 0f
                                    currentSlide = i
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(barFill)
                                    .background(Color.White)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Noevx Brand Watermark Row + Dynamic Now Playing Pill (Exact match to HTML)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Wrapped 26",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${state.userName} • ${state.memberSince}",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.9.sp
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Dynamic Track Pill (`#nowPlayingPill` in HTML)
                        val trackText = state.slideTrackLabels.getOrElse(currentSlide) {
                            "♪ AURORA — Runaway"
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.48f))
                                .clickable { bwMode = !bwMode }
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = trackText,
                                color = NoevxFestColors.AcidYellow,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        // ADAPT (noevx): share + close. Hidden while capturing
                        // so the captured card is the slide itself, never the
                        // chrome; the B&W toggle is the track pill above.
                        if (!capturing) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.48f))
                                    .clickable { requestShare(currentSlide) }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "SHARE",
                                    color = NoevxFestColors.AcidYellow,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.48f))
                                    .clickable { onClose() }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "✕",
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Noevx Infinity Wave Logo + Name
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NoevxWaveLogo(modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Noevx",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // BOTTOM ATTRIBUTION FOOTER
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .alpha(chromeAlpha)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Counted on this device with noevx",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "0${currentSlide + 1} / 09",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        }
    }
}

// ============================================================================
// 4. THE 8 STORY SLIDES + 1 WRAPPED CARD (Urban Stickerbomb restyle —
// matches the main Wrapped poster: white page, checkerboard strips,
// black-bordered cards, hard shadows, tilted labels, doodles)
// ============================================================================

/**
 * SLIDE 1: "Your Wrapped is ready."
 * 1:1 with HTML Slide 1:
 * - Organic dry-brush Yellow top wash & Magenta bottom-left wash
 * - Top-left black slashes, top-right pink streaks, bottom-right yellow circle + black spiral
 * - `NOEVX REWIND // 26` tilted tag + `+` registration mark + thin top border on `Headliners Lineup`
 * - 3 Tilted B&W Polaroids (center scaled 1.05x with Crown emblem, right with white-backed Oasis tag)
 * - Pulsing yellow dot next to "Sentuh layar untuk mulai ->"
 */
@Composable
private fun Slide1WrappedReady(
    state: NoevxWrappedUiState,
    isBw: Boolean,
    imageContent: @Composable (String?, String, Color, Boolean, Modifier) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoevxFestColors.CrispWhite)
    ) {
        UrbanCheckerboard(modifier = Modifier.fillMaxSize())
        UrbanStar(
            color = Urb.Pink,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-14).dp, y = 108.dp)
                .size(26.dp)
        )
        UrbanBolt(
            color = Urb.Yellow,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 12.dp, y = (-96).dp)
                .size(30.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 64.dp, bottom = 32.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Editorial Header with `+` registration mark & top border line
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .rotate(-1f)
                            .background(Urb.Black)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "NOEVX REWIND // 26",
                            color = Urb.Yellow,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.8.sp
                        )
                    }
                    RegistrationCrosshair(color = Urb.Black)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Your Wrapped\nis ready.",
                    color = Urb.Black,
                    fontSize = 29.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(Urb.Black)
                )
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Headliners Lineup",
                        color = Urb.Black,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = state.dateRangeBadge,
                        color = Urb.Black,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            // Center 3 Tilted Clean-White-Edge B&W Photos (Exact match to HTML)
            val song1 = state.topSongs.getOrNull(0)
            val song2 = state.topSongs.getOrNull(1)
            val artist1 = state.topArtists.getOrNull(0)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Tilted Photo: Pamit Rabi
                TiltedPolaroidCard(
                    rotationDeg = -6f,
                    padding = 4.dp,
                    modifier = Modifier
                        .weight(1f)
                        .zIndex(1f)
                ) {
                    Box(modifier = Modifier.aspectRatio(3f / 4.3f)) {
                        imageContent(
                            song2?.coverUrl,
                            song2?.title ?: "Pamit Rabi",
                            song2?.fallbackColor ?: NoevxFestColors.AcidYellow,
                            isBw,
                            Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                    )
                                )
                        )
                        Text(
                            text = (song2?.title ?: "PAMIT RABI").uppercase(),
                            color = Urb.Yellow,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(6.dp)
                        )
                    }
                }

                // Center Tilted Photo: Runaway / AURORA (Scaled 1.05x & zIndex 2f like HTML)
                TiltedPolaroidCard(
                    rotationDeg = 2f,
                    padding = 4.dp,
                    modifier = Modifier
                        .weight(1.06f)
                        .offset(y = 14.dp)
                        .zIndex(2f)
                ) {
                    Box(modifier = Modifier.aspectRatio(3f / 4.3f)) {
                        imageContent(
                            song1?.coverUrl,
                            song1?.artist ?: "AURORA",
                            song1?.fallbackColor ?: NoevxFestColors.HotMagenta,
                            isBw,
                            Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Black.copy(alpha = 0.35f),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.75f)
                                        )
                                    )
                                )
                        )
                        CrownEmblem(modifier = Modifier.align(Alignment.Center))
                        Text(
                            text = song1?.artist ?: "AURORA",
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                        )
                        Text(
                            text = song1?.title ?: "Runaway",
                            color = Urb.Green,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(6.dp)
                        )
                    }
                }

                // Right Tilted Photo: Siggerr & Oasis
                TiltedPolaroidCard(
                    rotationDeg = -3f,
                    padding = 4.dp,
                    modifier = Modifier
                        .weight(1f)
                        .offset(y = (-10).dp)
                        .zIndex(1f)
                ) {
                    Box(modifier = Modifier.aspectRatio(3f / 4.3f)) {
                        imageContent(
                            artist1?.avatarUrl,
                            artist1?.name ?: "Siggerr",
                            artist1?.fallbackColor ?: NoevxFestColors.NeonGreen,
                            isBw,
                            Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                    )
                                )
                        )
                        Text(
                            text = artist1?.name ?: "Siggerr",
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(6.dp)
                                .background(Color.White)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = state.topArtists.getOrNull(1)?.name ?: "Oasis",
                                color = Urb.Pink,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Bottom Tactile Prompt with Pulsing Yellow Dot
            val pulseTransition = rememberInfiniteTransition(label = "pulseDot")
            val dotScale by pulseTransition.animateFloat(
                initialValue = 0.85f,
                targetValue = 1.45f,
                animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
                label = "dotScale"
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .graphicsLayer {
                            scaleX = dotScale
                            scaleY = dotScale
                        }
                        .clip(CircleShape)
                        .background(Urb.Yellow)
                )
                Text(
                    text = "Sentuh layar untuk mulai →",
                    color = Urb.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

/**
 * SLIDE 2: "You spent 1,430 minutes with music."
 * 1:1 with HTML Slide 2:
 * - Organic dry-brush Giant Neon Green Circle (`#00FF2E`)
 * - Overlapping `-space-x-2` tilted mini polaroids at the bottom
 */
@Composable
private fun Slide2MinutesListened(
    state: NoevxWrappedUiState,
    isBw: Boolean,
    imageContent: @Composable (String?, String, Color, Boolean, Modifier) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoevxFestColors.CrispWhite)
    ) {
        UrbanCheckerboard(modifier = Modifier.fillMaxSize())
        UrbanBolt(
            color = Urb.Yellow,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-18).dp, y = 96.dp)
                .size(30.dp)
        )
        UrbanSmiley(
            color = Urb.Yellow,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 16.dp, y = (-88).dp)
                .size(40.dp)
        )
        UrbanStar(
            color = Urb.Pink,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-20).dp, y = (-120).dp)
                .size(26.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "You spent",
                color = Urb.Black,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                textAlign = TextAlign.End
            )
            Text(
                text = state.totalMinutes,
                color = Urb.Pink,
                fontSize = 58.sp,
                lineHeight = 52.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "MINUTES\nWITH MUSIC.",
                color = Urb.Black,
                fontSize = 30.sp,
                lineHeight = 29.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(start = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(Urb.Black)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = state.dateRangeBadge,
                        color = Urb.Yellow,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Text(
                    text = state.totalHoursNote,
                    color = Urb.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Overlapping Tilted Mini Polaroids (`-space-x-2` in HTML)
            val rotations = listOf(-6f, 3f, -3f)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 4.dp)
            ) {
                Box(modifier = Modifier.width(104.dp)) {
                    state.topSongs.take(3).forEachIndexed { idx, song ->
                        TiltedPolaroidCard(
                            rotationDeg = rotations[idx % rotations.size],
                            padding = 2.dp,
                            modifier = Modifier
                                .offset(x = (idx * 28).dp)
                                .size(40.dp)
                                .zIndex(idx.toFloat())
                        ) {
                            imageContent(
                                song.coverUrl,
                                song.title,
                                song.fallbackColor,
                                isBw,
                                Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .rotate(-1f)
                        .background(Urb.Yellow)
                        .border(2.dp, Urb.Black)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${state.totalPlays} total plays",
                        color = Urb.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

/**
 * SLIDE 3: "All month, One artist kept coming back." (Siggerr #1)
 * 1:1 with HTML Slide 3: includes subtle bottom divider line (`border-white/15`) on each artist row.
 */
@Composable
private fun Slide3TopArtist(
    state: NoevxWrappedUiState,
    isBw: Boolean,
    imageContent: @Composable (String?, String, Color, Boolean, Modifier) -> Unit
) {
    val top1 = state.topArtists.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Urb.White)
    ) {
        UrbanCheckerboard(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 56.dp, bottom = 28.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header, right aligned.
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "All month, one artist",
                    color = Urb.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "kept coming back.",
                    color = Urb.Pink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Hero: top artist photo in a black Urban card with doodles.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 4.dp, y = 4.dp)
                        .background(Urb.Pink)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Urb.Black)
                        .border(3.dp, Urb.Black)
                ) {
                    imageContent(
                        top1?.avatarUrl,
                        top1?.name ?: "Siggerr",
                        top1?.fallbackColor ?: Urb.Green,
                        isBw,
                        Modifier
                            .fillMaxSize()
                            .alpha(0.9f)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.75f)
                                    )
                                )
                            )
                    )
                    UrbanBolt(
                        color = Urb.Yellow,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = 10.dp, y = 10.dp)
                            .size(28.dp)
                    )
                    UrbanStar(
                        color = Urb.Pink,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-10).dp, y = 12.dp)
                            .size(30.dp)
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        UrbanLabel(
                            text = "#1 TOP ARTIST",
                            bgColor = Urb.Yellow,
                            textColor = Urb.Black,
                            rotationDeg = -1f
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = top1?.name ?: "Siggerr",
                            color = Color.White,
                            fontSize = 36.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${top1?.durationText ?: "1h 35m"} • ${top1?.playsText ?: "26 Plays"}",
                            color = Urb.Yellow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Ranks #2–#5 as white Urban cards.
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.topArtists.drop(1).take(4).forEach { artist ->
                    UrbanCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "${artist.rank}",
                                    color = if (artist.rank == 2) Urb.Pink else Urb.Black,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.width(14.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, Urb.Black, CircleShape)
                                ) {
                                    imageContent(
                                        artist.avatarUrl,
                                        artist.name,
                                        artist.fallbackColor,
                                        isBw,
                                        Modifier.fillMaxSize()
                                    )
                                }
                                Text(
                                    text = artist.name,
                                    color = Urb.Black,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = artist.durationText,
                                color = Urb.Pink,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * SLIDE 4: "In total, 365 songs filled your month." (Runaway - AURORA)
 * 1:1 with HTML Slide 4:
 * - Includes the hand-drawn brush arrow (`BrushHandArrow`) next to `12 min • 3 Plays`
 * - Includes both top-right and bottom-right black dab grids + neon green vertical strip
 */
@Composable
private fun Slide4TopSong(
    state: NoevxWrappedUiState,
    isBw: Boolean,
    imageContent: @Composable (String?, String, Color, Boolean, Modifier) -> Unit
) {
    val topSong = state.topSongs.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoevxFestColors.CrispWhite)
    ) {
        UrbanCheckerboard(modifier = Modifier.fillMaxSize())
        UrbanBolt(
            color = Urb.Yellow,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-16).dp, y = 44.dp)
                .size(30.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 56.dp, bottom = 32.dp, start = 18.dp, end = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top-Left Clean Typography + Hand-Drawn Arrow
            Column {
                Text(
                    text = "IN TOTAL, ${state.totalSongsExplored} SONGS",
                    color = Color(0xFF71717A),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = topSong?.title ?: "Runaway",
                    color = NoevxFestColors.StarkBlack,
                    fontSize = 28.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = topSong?.artist ?: "AURORA",
                    color = Urb.Pink,
                    fontSize = 28.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(NoevxFestColors.StarkBlack)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${topSong?.durationText ?: "12 min"} • ${topSong?.playsText ?: "3 Plays"}",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    UrbanStar(
                        color = Urb.Pink,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // Center-Right Cutout Frame with Hot Pink Paint Contour + Yellow Scribble
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                UrbanSmiley(
                    color = Urb.Yellow,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-8).dp, y = 6.dp)
                        .size(44.dp)
                        .zIndex(3f)
                )

                Box(
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(158.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(x = 6.dp, y = (-5).dp)
                            .rotate(3f)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 80.dp,
                                    topEnd = 80.dp,
                                    bottomStart = 22.dp,
                                    bottomEnd = 22.dp
                                )
                            )
                            .background(Urb.Pink)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(
                                RoundedCornerShape(
                                    topStart = 80.dp,
                                    topEnd = 80.dp,
                                    bottomStart = 18.dp,
                                    bottomEnd = 18.dp
                                )
                            )
                    ) {
                        imageContent(
                            topSong?.coverUrl,
                            topSong?.title ?: "Runaway",
                            topSong?.fallbackColor ?: NoevxFestColors.HotMagenta,
                            isBw,
                            Modifier.fillMaxSize()
                        )
                    }
                    CrownEmblem(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = (-6).dp, y = (-6).dp)
                    )
                }
            }

            // Bottom black Urban card (pink hard shadow) + Tracklist (#2 - #5)
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 4.dp, y = 4.dp)
                        .background(Urb.Pink)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Urb.Black)
                        .border(3.dp, Urb.Black)
                ) {
                DjDeckStrip()
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    state.topSongs.drop(1).take(4).forEachIndexed { idx, song ->
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${song.rank}",
                                        color = Urb.Pink,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.width(12.dp)
                                    )
                                    Box(modifier = Modifier.size(20.dp)) {
                                        imageContent(
                                            song.coverUrl,
                                            song.title,
                                            song.fallbackColor,
                                            isBw,
                                            Modifier.fillMaxSize()
                                        )
                                    }
                                    Text(
                                        text = song.title,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = song.durationText,
                                    color = Urb.Yellow,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            if (idx < 3) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color.White.copy(alpha = 0.10f))
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

/**
 * SLIDE 5: "This time, One album held your attention." (The Black Parade - MCR)
 * 1:1 with HTML Slide 5: `#1 Top Album` magenta badge sits pinned at the top-right edge of the polaroid.
 */
@Composable
private fun Slide5TopAlbum(
    state: NoevxWrappedUiState,
    isBw: Boolean,
    imageContent: @Composable (String?, String, Color, Boolean, Modifier) -> Unit
) {
    val topAlbum = state.topAlbums.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Urb.White)
    ) {
        UrbanCheckerboard(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 56.dp, bottom = 28.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "This time, one album",
                    color = Urb.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "held your attention.",
                    color = Urb.Pink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Hero: album cover in a black Urban card, info overlaid.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 4.dp, y = 4.dp)
                        .background(Urb.Pink)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Urb.Black)
                        .border(3.dp, Urb.Black)
                ) {
                    imageContent(
                        topAlbum?.coverUrl,
                        topAlbum?.title ?: "The Black Parade",
                        topAlbum?.fallbackColor ?: Urb.Black,
                        isBw,
                        Modifier
                            .fillMaxSize()
                            .alpha(0.9f)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.8f)
                                    )
                                )
                            )
                    )
                    UrbanStar(
                        color = Urb.Yellow,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-10).dp, y = 10.dp)
                            .size(28.dp)
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        UrbanLabel(
                            text = "#1 TOP ALBUM",
                            bgColor = Urb.Pink,
                            textColor = Color.White,
                            rotationDeg = -1f
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = topAlbum?.title ?: "The Black Parade",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${topAlbum?.artist ?: "My Chemical Romance"} • ${topAlbum?.durationText ?: "23 min"}",
                            color = Urb.Yellow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Ranks #2–#5 as white Urban cards.
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.topAlbums.drop(1).take(4).forEach { alb ->
                    UrbanCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "${alb.rank}",
                                    color = if (alb.rank == 2) Urb.Pink else Urb.Black,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.width(14.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .border(2.dp, Urb.Black)
                                ) {
                                    imageContent(
                                        alb.coverUrl,
                                        alb.title,
                                        alb.fallbackColor,
                                        isBw,
                                        Modifier.fillMaxSize()
                                    )
                                }
                                Text(
                                    text = alb.title,
                                    color = Urb.Black,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = alb.durationText,
                                color = Urb.Pink,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            DjDeckStrip(modifier = Modifier.alpha(0.9f))
        }
    }
}

/**
 * SLIDE 6: "Together, Your genres shaped your sound." (Rock 6h 5m)
 * 1:1 with HTML Slide 6: Rough dry-brush yellow circle + tilted poster cutout strips.
 */
@Composable
private fun Slide6TopGenres(state: NoevxWrappedUiState) {
    val topGenre = state.topGenres.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoevxFestColors.CrispWhite)
    ) {
        UrbanCheckerboard(modifier = Modifier.fillMaxSize())
        UrbanFlower(
            petalColor = Urb.Yellow,
            centerColor = Urb.Pink,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-16).dp, y = 92.dp)
                .size(36.dp)
        )
        UrbanBolt(
            color = Urb.Pink,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-18).dp, y = (-110).dp)
                .size(30.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 64.dp, bottom = 36.dp, start = 14.dp, end = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.padding(start = 6.dp)) {
                Text(
                    text = "Together, your genres",
                    color = Urb.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "shaped your sound.",
                    color = Urb.Pink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Music",
                    color = Urb.Black,
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.verticalUpText()
                )

                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .rotate(-1f)
                            .background(Urb.Black)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "#1 TOP GENRE",
                            color = Urb.Yellow,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                    Text(
                        text = topGenre?.name ?: "Rock",
                        color = NoevxFestColors.StarkBlack,
                        fontSize = 52.sp,
                        lineHeight = 48.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "${topGenre?.durationText ?: "6h 5m"} LISTENED",
                        color = Urb.Pink,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Tilted White Poster Strips for #2 - #5 Genres (Exact rotations from HTML)
                    val stripRotations = listOf(-1f, 1f, -1f, 0f)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.topGenres.drop(1).take(4).forEachIndexed { idx, genre ->
                            TiltedPolaroidCard(
                                rotationDeg = stripRotations[idx % stripRotations.size],
                                padding = 8.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "${genre.rank}",
                                            color = Urb.Pink,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            text = genre.name,
                                            color = NoevxFestColors.StarkBlack,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text(
                                        text = genre.durationText,
                                        color = Urb.Blue,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/**
 * SLIDE 7: "You explored 394 songs from 202 artists." (311 albums, 27 Oktober, 10 PM)
 * 1:1 with HTML Slide 7: Includes BOTH top-left and bottom-left black brush slashes!
 */
@Composable
private fun Slide7ExplorationStats(
    state: NoevxWrappedUiState,
    isBw: Boolean,
    imageContent: @Composable (String?, String, Color, Boolean, Modifier) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoevxFestColors.CrispWhite)
    ) {
        UrbanCheckerboard(modifier = Modifier.fillMaxSize())
        UrbanStar(
            color = Urb.Pink,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 14.dp, y = 100.dp)
                .size(26.dp)
        )

        // Numbers inside Top-Right Yellow Circle
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 82.dp, end = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${state.totalSongsExplored}",
                color = NoevxFestColors.StarkBlack,
                fontSize = 29.sp,
                lineHeight = 29.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "SONGS",
                color = NoevxFestColors.StarkBlack,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${state.totalArtistsExplored}",
                color = Urb.Pink,
                fontSize = 23.sp,
                lineHeight = 23.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "ARTISTS",
                color = NoevxFestColors.StarkBlack,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 64.dp, bottom = 32.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .background(Urb.Black)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "NOEVX DISCOVERY",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp
                )
            }

            // Upper-Left Tilted Polaroid (311 Albums)
            TiltedPolaroidCard(
                rotationDeg = -6f,
                padding = 6.dp,
                modifier = Modifier.size(154.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    imageContent(
                        state.topSongs.firstOrNull()?.coverUrl,
                        "311 Albums",
                        NoevxFestColors.ElectricBlue,
                        isBw,
                        Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "${state.totalAlbumsExplored}",
                            color = NoevxFestColors.AcidYellow,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Different albums",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Lower Section: Peak Day & Peak Hour on Blue Block + Right Polaroid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = 6.dp, end = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(x = 4.dp, y = 4.dp)
                            .background(Urb.Pink)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Urb.Black)
                            .border(3.dp, Urb.Black)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "PEAK LISTENING",
                            color = Urb.Yellow,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = state.biggestDayDate,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Biggest day: ${state.biggestDayDuration}",
                            color = Color.White.copy(alpha = 0.95f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = state.peakHour,
                            color = Urb.Green,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "When you listen most",
                            color = Color.White.copy(alpha = 0.95f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                TiltedPolaroidCard(
                    rotationDeg = 2f,
                    padding = 6.dp,
                    modifier = Modifier.size(width = 122.dp, height = 154.dp)
                ) {
                    imageContent(
                        state.topArtists.firstOrNull()?.avatarUrl,
                        state.topArtists.firstOrNull()?.name ?: "Siggerr",
                        NoevxFestColors.NeonGreen,
                        isBw,
                        Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

/**
 * SLIDE 8: "Your 2026 in music."
 * 1:1 with HTML Slide 8: Includes the Light Pink Ink Spiral (`#FF99E6`) at bottom-left!
 */
@Composable
private fun Slide8Summary2026(state: NoevxWrappedUiState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Urb.White)
    ) {
        UrbanCheckerboard(modifier = Modifier.fillMaxSize())
        UrbanSmiley(
            color = Urb.Yellow,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-18).dp, y = 100.dp)
                .size(44.dp)
        )
        UrbanBolt(
            color = Urb.Pink,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 16.dp, y = (-120).dp)
                .size(30.dp)
        )
        UrbanStar(
            color = Urb.Yellow,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-16).dp, y = (-60).dp)
                .size(28.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 78.dp, bottom = 44.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Your ",
                        color = Urb.Black,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "2026",
                        color = Urb.Pink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(
                    text = "IN MUSIC\nWRAPPED.",
                    color = NoevxFestColors.StarkBlack,
                    fontSize = 34.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .background(Urb.Black)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = state.dateRangeBadge,
                        color = Urb.Yellow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            val rows = listOf(
                "MINUTES" to state.totalMinutes,
                "TOP SONG" to (state.topSongs.firstOrNull()?.title ?: "Runaway"),
                "TOP ARTIST" to (state.topArtists.firstOrNull()?.name ?: "Siggerr"),
                "TOP ALBUM" to (state.topAlbums.firstOrNull()?.title ?: "The Black Parade"),
                "TOP GENRE" to (state.topGenres.firstOrNull()?.name ?: "Rock")
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { (label, value) ->
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = label,
                                color = Urb.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = value,
                                color = NoevxFestColors.StarkBlack,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(Urb.Black)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

/**
 * SLIDE 9 (THE 1 WRAPPED CARD):
 * 1:1 with HTML Slide 9:
 * - Includes the `#1` yellow badge on Siggerr's avatar
 * - Includes the thin horizontal divider lines (`border-t border-zinc-200`) between sections
 * - Vertical "Music" slightly overlaps the left edge of the tilted white polaroid (`-mr-1.5 z-20`)
 * - Crisp white bottom border strip (`h-3 bg-white`) + Magenta zig-zag scribble slashing over bottom-right corner
 */
@Composable
private fun Slide9MainWrappedPoster(
    state: NoevxWrappedUiState,
    isBw: Boolean,
    imageContent: @Composable (String?, String, Color, Boolean, Modifier) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Urb.White)
    ) {
        UrbanCheckerboard(modifier = Modifier.fillMaxSize())
        UrbanStar(
            color = Urb.Pink,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-16).dp, y = 92.dp)
                .size(26.dp)
        )

        // Main Foreground Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 56.dp, bottom = 26.dp, start = 12.dp, end = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Minutes Hero Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = state.totalMinutes,
                        color = Urb.Black,
                        fontSize = 36.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "MINUTES LISTENED",
                        color = Urb.Pink,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        text = "${state.totalPlays} Plays • ${state.totalSongsExplored} songs • ${state.totalArtistsExplored} artists",
                        color = Urb.Grey,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .rotate(2f)
                        .background(Urb.Black)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "2026 REWIND",
                        color = Urb.Yellow,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Center Composition: Giant Vertical "Music" slightly overlapping (`-mr-1.5 z-20`) the Tilted White Frame
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Music",
                    color = NoevxFestColors.StarkBlack,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier
                        .offset(x = 6.dp)
                        .zIndex(2f)
                        .verticalUpText()
                )

                TiltedPolaroidCard(
                    rotationDeg = -1.2f,
                    padding = 10.dp,
                    modifier = Modifier
                        .weight(1f)
                        .zIndex(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        // Dark B&W Header Collage inside the white frame
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(94.dp)
                                .background(NoevxFestColors.StarkBlack)
                        ) {
                            imageContent(
                                state.topSongs.firstOrNull()?.coverUrl,
                                state.topSongs.firstOrNull()?.title ?: "Runaway",
                                NoevxFestColors.HotMagenta,
                                isBw,
                                Modifier
                                    .fillMaxSize()
                                    .alpha(0.88f)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Black.copy(alpha = 0.75f),
                                                Color.Black.copy(alpha = 0.20f),
                                                Color.Black.copy(alpha = 0.75f)
                                            )
                                        )
                                    )
                            )

                            // Vertical White "Wrapped" on left edge inside photo
                            Text(
                                text = "Wrapped",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 4.dp, bottom = 14.dp)
                                    .verticalUpText()
                            )

                            // Vertical Date on right edge inside photo
                            Text(
                                text = "25/10-26/10",
                                color = Urb.Yellow,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 4.dp, bottom = 14.dp)
                                    .verticalUpText()
                            )

                            // #1 Artist Avatar with `#1` yellow badge + Song title
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 30.dp, bottom = 24.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(modifier = Modifier.size(32.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .border(1.5.dp, Color.White, CircleShape)
                                    ) {
                                        imageContent(
                                            state.topArtists.firstOrNull()?.avatarUrl,
                                            state.topArtists.firstOrNull()?.name ?: "Siggerr",
                                            NoevxFestColors.NeonGreen,
                                            isBw,
                                            Modifier.fillMaxSize()
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .offset(x = 2.dp, y = 2.dp)
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(Urb.Yellow),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "#1",
                                            color = Urb.Black,
                                            fontSize = 6.5.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "TOP ARTIST • SONG",
                                        color = Urb.Yellow,
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${state.topArtists.firstOrNull()?.name ?: "Siggerr"} • ${state.topSongs.firstOrNull()?.title ?: "Runaway"}",
                                        color = Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                                DjDeckStrip()
                            }
                        }

                        // Two Columns: TOP SONGS & TOP ARTISTS
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.5.dp)
                            ) {
                                Text(
                                    text = "TOP SONGS",
                                    color = Urb.Blue,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black
                                )
                                state.topSongs.take(5).forEach { s ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "${s.rank}",
                                            color = if (s.rank == 1) Urb.Pink else Color(0xFFA1A1AA),
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.width(9.dp)
                                        )
                                        Box(modifier = Modifier.size(15.dp)) {
                                            imageContent(s.coverUrl, s.title, s.fallbackColor, isBw, Modifier.fillMaxSize())
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = s.title,
                                                color = NoevxFestColors.StarkBlack,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${s.artist} • ${s.durationText}",
                                                color = Color(0xFF71717A),
                                                fontSize = 6.8.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.5.dp)
                            ) {
                                Text(
                                    text = "TOP ARTISTS",
                                    color = Urb.Pink,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black
                                )
                                state.topArtists.take(5).forEach { a ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "${a.rank}",
                                            color = if (a.rank == 1) Urb.Pink else Color(0xFFA1A1AA),
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.width(9.dp)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(15.dp)
                                                .clip(CircleShape)
                                        ) {
                                            imageContent(a.avatarUrl, a.name, a.fallbackColor, isBw, Modifier.fillMaxSize())
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = a.name,
                                                color = NoevxFestColors.StarkBlack,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = a.durationText,
                                                color = Color(0xFF71717A),
                                                fontSize = 6.8.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Thick black divider (Urban)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(Urb.Black)
                        )

                        // Top Albums Row
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "TOP ALBUMS",
                                color = Urb.Black,
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Black
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                state.topAlbums.take(3).forEach { alb ->
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(modifier = Modifier.size(18.dp)) {
                                            imageContent(alb.coverUrl, alb.title, alb.fallbackColor, isBw, Modifier.fillMaxSize())
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = alb.title,
                                                color = NoevxFestColors.StarkBlack,
                                                fontSize = 7.8.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = alb.artist,
                                                color = Color(0xFF71717A),
                                                fontSize = 6.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Thick black divider (Urban)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(Urb.Black)
                        )

                        // Top Genres Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TOP GENRES",
                                color = Urb.Black,
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Black
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                val badgeColors = listOf(
                                    Urb.Yellow to Urb.Black,
                                    Urb.Pink to Color.White,
                                    Urb.Blue to Color.White,
                                    Urb.Green to Urb.Black
                                )
                                state.topGenres.take(4).forEachIndexed { i, g ->
                                    val (bg, fg) = badgeColors[i % badgeColors.size]
                                    Box(
                                        modifier = Modifier
                                            .background(bg)
                                            .border(1.5.dp, Urb.Black)
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = g.name,
                                            color = fg,
                                            fontSize = 7.5.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }

    }
}

// ============================================================================
// 5. PROCEDURAL DRY-BRUSH ENGINE & GRAPHIC ORNAMENTS (Replicates SVG Filters)
// ============================================================================

/**
 * Draws a circle with organic dry-brush bristle roughness around the perimeter
 * (Replicates `filter="url(#dry-brush)"` in HTML SVG).
 */
fun DrawScope.drawDryBrushCircle(
    color: Color,
    center: Offset,
    radius: Float,
    seed: Int = 14
) {
    val path = Path()
    val steps = 96
    for (i in 0..steps) {
        val angle = (i.toFloat() / steps) * 2f * PI.toFloat()
        val jitter = (sin(angle * 13f + seed) * 0.022f + cos(angle * 29f - seed) * 0.015f) * radius
        val r = radius + jitter
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

/**
 * Draws a rounded paint wash blob with organic dry-brush edge displacement.
 */
fun DrawScope.drawDryBrushRoundedBlob(
    color: Color,
    topLeft: Offset,
    blobSize: Size,
    seed: Int = 7
) {
    val cx = topLeft.x + blobSize.width * 0.5f
    val cy = topLeft.y + blobSize.height * 0.5f
    val rx = blobSize.width * 0.5f
    val ry = blobSize.height * 0.5f
    val path = Path()
    val steps = 90
    for (i in 0..steps) {
        val angle = (i.toFloat() / steps) * 2f * PI.toFloat()
        val jitterX = sin(angle * 11f + seed) * rx * 0.028f
        val jitterY = cos(angle * 17f - seed) * ry * 0.028f
        val x = cx + (rx + jitterX) * cos(angle)
        val y = cy + (ry + jitterY) * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

/**
 * Hand-Drawn Brush Arrow (Matches `BRUSH.handArrow` in HTML Slide 4)
 */
@Composable
fun BrushHandArrow(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val shaft = Path().apply {
            moveTo(w * 0.80f, h * 0.20f)
            cubicTo(w * 0.60f, h * 0.44f, w * 0.40f, h * 0.64f, w * 0.20f, h * 0.80f)
        }
        val head = Path().apply {
            moveTo(w * 0.48f, h * 0.80f)
            lineTo(w * 0.18f, h * 0.82f)
            lineTo(w * 0.22f, h * 0.52f)
        }
        drawPath(
            path = shaft,
            color = color,
            style = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
        )
        drawPath(
            path = head,
            color = color,
            style = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Editorial Registration Crosshair (`+` mark in HTML Slide 1)
 */
@Composable
fun RegistrationCrosshair(color: Color = NoevxFestColors.StarkBlack) {
    Text(
        text = "+",
        color = color.copy(alpha = 0.45f),
        fontFamily = FontFamily.Monospace,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold
    )
}

/**
 * Tilted White-Framed Polaroid Container with soft realistic studio drop shadow
 */
@Composable
fun TiltedPolaroidCard(
    rotationDeg: Float,
    modifier: Modifier = Modifier,
    padding: Dp = 4.dp,
    content: @Composable () -> Unit
) {
    // Urban: white card, 3px black border, hard black offset shadow.
    Box(modifier = modifier.rotate(rotationDeg)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp)
                .background(Urb.Black)
        )
        Box(
            modifier = Modifier
                .background(Urb.White)
                .border(3.dp, Urb.Black)
                .padding(padding)
        ) {
            content()
        }
    }
}

/**
 * Vertical Upward Text Modifier (-90deg rotated layout with swapped width/height constraints)
 */
fun Modifier.verticalUpText(): Modifier = this.then(
    object : LayoutModifier {
        override fun MeasureScope.measure(
            measurable: Measurable,
            constraints: Constraints
        ): MeasureResult {
            val placeable = measurable.measure(
                Constraints(
                    minWidth = constraints.minHeight,
                    maxWidth = constraints.maxHeight,
                    minHeight = constraints.minWidth,
                    maxHeight = constraints.maxWidth
                )
            )
            return layout(placeable.height, placeable.width) {
                placeable.placeWithLayer(
                    x = (placeable.height - placeable.width) / 2,
                    y = (placeable.width - placeable.height) / 2,
                    layerBlock = { rotationZ = -90f }
                )
            }
        }
    }
)

/**
 * High-contrast B&W ColorFilter for Coil `AsyncImage` or custom Bitmaps
 */
fun rememberHighContrastBwColorFilter(enabled: Boolean = true): ColorFilter? {
    if (!enabled) return null
    val bwMatrix = ColorMatrix().apply { setToSaturation(0f) }
    val contrast = 1.32f
    val translate = (-0.5f * contrast + 0.5f) * 255f
    val contrastMatrix = ColorMatrix(
        floatArrayOf(
            contrast, 0f, 0f, 0f, translate,
            0f, contrast, 0f, 0f, translate,
            0f, 0f, contrast, 0f, translate,
            0f, 0f, 0f, 1f, 0f
        )
    )
    bwMatrix.timesAssign(contrastMatrix)
    return ColorFilter.colorMatrix(bwMatrix)
}

/**
 * Multi-Bristle Diagonal Zig-Zag Brush Scribble with ink droplets
 */
@Composable
fun BrushZigZagScribble(color: Color, modifier: Modifier = Modifier) {
    val drawAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        drawAnim.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
    }
    Canvas(modifier = modifier.alpha(drawAnim.value)) {
        val w = size.width
        val h = size.height
        val mainPath = Path().apply {
            moveTo(w * 0.16f, h * 0.60f)
            lineTo(w * 0.52f, h * 0.10f)
            lineTo(w * 0.20f, h * 0.84f)
            lineTo(w * 0.70f, h * 0.16f)
            lineTo(w * 0.36f, h * 0.92f)
            lineTo(w * 0.86f, h * 0.30f)
            lineTo(w * 0.56f, h * 0.95f)
            lineTo(w * 0.94f, h * 0.56f)
        }
        drawPath(
            path = mainPath,
            color = color,
            style = Stroke(width = w * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        rotate(-1.8f) {
            drawPath(
                path = mainPath,
                color = color.copy(alpha = 0.72f),
                style = Stroke(
                    width = w * 0.014f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(28f, 10f), 0f)
                )
            )
        }
        drawCircle(color = color, radius = w * 0.013f, center = Offset(w * 0.11f, h * 0.68f))
        drawCircle(color = color, radius = w * 0.010f, center = Offset(w * 0.75f, h * 0.11f))
    }
}

/**
 * Top-Left Grid of Short Diagonal Dry-Brush Dabs + Ink Splatter Droplets
 */
@Composable
fun BrushDabGrid(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cols = 4
        val rows = 4
        val stepX = size.width / (cols + 0.5f)
        val stepY = size.height / (rows + 0.5f)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (r == 3 && c == 3) continue
                val x = (c + 0.4f) * stepX
                val y = (r + 0.6f) * stepY
                drawLine(
                    color = color,
                    start = Offset(x, y + stepY * 0.28f),
                    end = Offset(x + stepX * 0.32f, y - stepY * 0.25f),
                    strokeWidth = size.width * 0.045f,
                    cap = StrokeCap.Round
                )
            }
        }
        // Tiny paint spatter droplets matching HTML `BRUSH.dabGrid`
        drawCircle(color = color.copy(alpha = 0.8f), radius = size.width * 0.015f, center = Offset(size.width * 0.85f, size.height * 0.13f))
        drawCircle(color = color.copy(alpha = 0.7f), radius = size.width * 0.018f, center = Offset(size.width * 0.68f, size.height * 0.76f))
        drawCircle(color = color.copy(alpha = 0.75f), radius = size.width * 0.012f, center = Offset(size.width * 0.22f, size.height * 0.86f))
    }
}

/**
 * Organic Dry-Brush Painted Neon Circle with Sketchy Black Charcoal Rim Swirls
 */
@Composable
fun BrushCircleWithRimSwirl(
    circleColor: Color,
    strokeColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val r = size.minDimension * 0.42f
        drawDryBrushCircle(color = circleColor, center = center, radius = r, seed = 31)
        drawArc(
            color = strokeColor,
            startAngle = -65f,
            sweepAngle = 215f,
            useCenter = false,
            topLeft = Offset(center.x - r * 0.94f, center.y - r * 0.94f),
            size = Size(r * 1.88f, r * 1.88f),
            style = Stroke(width = size.minDimension * 0.022f, cap = StrokeCap.Round)
        )
        drawArc(
            color = strokeColor,
            startAngle = -45f,
            sweepAngle = 165f,
            useCenter = false,
            topLeft = Offset(center.x - r * 1.03f, center.y - r * 1.03f),
            size = Size(r * 2.06f, r * 1.98f),
            style = Stroke(width = size.minDimension * 0.012f, cap = StrokeCap.Round)
        )
    }
}

/**
 * Heavy Charcoal Ink Spiral with Secondary Bristle Hair
 */
@Composable
fun BrushInkSpiral(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.52f
        val cy = size.height * 0.52f
        val maxR = size.minDimension * 0.44f
        val path = Path()
        val secondaryPath = Path()
        val turns = 2.75f
        val steps = 80
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val angle = t * turns * 2f * PI.toFloat()
            val jitter = sin(angle * 9f) * maxR * 0.018f
            val radius = maxR * t + jitter
            val x = cx + radius * cos(angle)
            val y = cy + radius * sin(angle)
            val sx = cx + (radius * 0.94f) * cos(angle + 0.12f)
            val sy = cy + (radius * 0.94f) * sin(angle + 0.12f)
            if (i == 0) {
                path.moveTo(x, y)
                secondaryPath.moveTo(sx, sy)
            } else {
                path.lineTo(x, y)
                secondaryPath.lineTo(sx, sy)
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = size.minDimension * 0.048f, cap = StrokeCap.Round)
        )
        drawPath(
            path = secondaryPath,
            color = color.copy(alpha = 0.72f),
            style = Stroke(width = size.minDimension * 0.018f, cap = StrokeCap.Round)
        )
    }
}

/**
 * Top-Left Bold Diagonal Black Brush Slashes
 */
@Composable
fun BrushCornerSlashes(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(0f, h * 0.30f)
            lineTo(w * 0.45f, 0f)
            moveTo(0f, h * 0.62f)
            lineTo(w * 0.72f, h * 0.06f)
            lineTo(w * 0.16f, h * 0.82f)
            lineTo(w * 0.82f, h * 0.38f)
            lineTo(w * 0.38f, h * 0.95f)
            lineTo(w * 0.78f, h * 0.72f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = w * 0.072f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Top-Right Paint Brush Streaks
 */
@Composable
fun BrushTopStreaks(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.25f, 0f); lineTo(w * 0.14f, h * 0.48f)
            moveTo(w * 0.52f, 0f); lineTo(w * 0.38f, h * 0.58f); lineTo(w * 0.64f, h * 0.18f); lineTo(w * 0.52f, h * 0.68f)
            moveTo(w * 0.86f, 0f); lineTo(w * 0.72f, h * 0.64f); lineTo(w * 0.94f, h * 0.26f); lineTo(w * 0.82f, h * 0.78f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = w * 0.048f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Authentic DJ Turntable / Mixer Deck Strip at the bottom of photo frames
 */
@Composable
fun DjDeckStrip(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp)
            .background(Color(0xFF09090B))
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape))
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape))
            Box(modifier = Modifier.size(width = 3.dp, height = 8.dp).background(Urb.Yellow))
            Box(modifier = Modifier.size(width = 3.dp, height = 8.dp).background(Urb.Pink))
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(width = 14.dp, height = 2.dp).background(Color.White.copy(alpha = 0.4f)))
            Box(modifier = Modifier.size(width = 6.dp, height = 6.dp).background(Urb.Green))
            Box(modifier = Modifier.size(width = 14.dp, height = 2.dp).background(Color.White.copy(alpha = 0.4f)))
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape))
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape))
        }
    }
}

/**
 * Crown Emblem from the user's original Noevx Wrapped 26 center cover
 */
@Composable
fun CrownEmblem(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(28.dp)
            .rotate(45f)
            .shadow(4.dp)
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(15.dp)
                .rotate(-45f)
        ) {
            val w = size.width
            val h = size.height
            val crownPath = Path().apply {
                moveTo(w * 0.1f, h * 0.78f)
                lineTo(w * 0.22f, h * 0.25f)
                lineTo(w * 0.40f, h * 0.52f)
                lineTo(w * 0.50f, h * 0.15f)
                lineTo(w * 0.60f, h * 0.52f)
                lineTo(w * 0.78f, h * 0.25f)
                lineTo(w * 0.90f, h * 0.78f)
                close()
            }
            drawPath(crownPath, color = Urb.Black)
        }
    }
}

/**
 * Noevx Infinity Wave Brand Icon
 */
@Composable
fun NoevxWaveLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.12f, h * 0.5f)
            cubicTo(w * 0.12f, h * 0.1f, w * 0.4f, h * 0.1f, w * 0.5f, h * 0.5f)
            cubicTo(w * 0.6f, h * 0.9f, w * 0.88f, h * 0.9f, w * 0.88f, h * 0.5f)
            cubicTo(w * 0.88f, h * 0.1f, w * 0.6f, h * 0.1f, w * 0.5f, h * 0.5f)
            cubicTo(w * 0.4f, h * 0.9f, w * 0.12f, h * 0.9f, w * 0.12f, h * 0.5f)
        }
        drawPath(
            path = path,
            color = Color.White,
            style = Stroke(width = w * 0.11f, cap = StrokeCap.Round)
        )
    }
}

/**
 * Subtle Screen-Print Halftone Dot Grain Overlay ("Sentuhan Poster Cetak")
 */
@Composable
fun ScreenPrintGrainOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val step = 16.dp.toPx()
        val cols = (size.width / step).toInt()
        val rows = (size.height / step).toInt()
        for (r in 0..rows) {
            for (c in 0..cols) {
                val x = c * step + if (r % 2 == 0) 0f else step * 0.5f
                val y = r * step
                drawCircle(
                    color = Color.Black.copy(alpha = 0.04f),
                    radius = 1.2f,
                    center = Offset(x, y)
                )
            }
        }
    }
}

/**
 * Interactive Paint-Splatter Touch Ripple when user taps anywhere on the story
 */
@Composable
fun TouchSplatterRippleView(
    ripple: TouchRippleEffect,
    onFinished: () -> Unit
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(ripple.id) {
        progress.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        onFinished()
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val p = progress.value
        val radius = 16.dp.toPx() + (38.dp.toPx() * p)
        val alpha = (1f - p).coerceIn(0f, 1f)
        drawCircle(
            color = ripple.color.copy(alpha = alpha),
            radius = radius,
            center = ripple.position,
            style = Stroke(
                width = 4.dp.toPx() * (1f - p * 0.5f),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 12f), p * 30f)
            )
        )
        for (i in 0 until 5) {
            val angle = (i * 72f + p * 25f) * (PI / 180f).toFloat()
            val dist = radius * 1.18f
            drawCircle(
                color = ripple.color.copy(alpha = alpha),
                radius = 3.2.dp.toPx() * (1f - p),
                center = Offset(
                    ripple.position.x + cos(angle) * dist,
                    ripple.position.y + sin(angle) * dist
                )
            )
        }
    }
}

/**
 * Default High-Contrast B&W Artist/Cover Silhouette Placeholder
 */
@Composable
fun DefaultFestivalArtworkPlaceholder(
    title: String,
    accentColor: Color,
    isBlackAndWhite: Boolean,
    modifier: Modifier = Modifier
) {
    val bgTop = if (isBlackAndWhite) Color(0xFF52525B) else accentColor
    val bgBottom = if (isBlackAndWhite) Color(0xFF09090B) else NoevxFestColors.StarkBlack

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(listOf(bgTop, bgBottom))
        ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.16f),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.5f, size.height * 0.42f)
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.65f),
                radius = size.minDimension * 0.17f,
                center = Offset(size.width * 0.5f, size.height * 0.36f)
            )
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.75f),
                topLeft = Offset(size.width * 0.22f, size.height * 0.54f),
                size = Size(size.width * 0.56f, size.height * 0.46f),
                cornerRadius = CornerRadius(40f, 40f)
            )
        }
    }
}
// ============================================================================
// 6. NOEVX ADAPTATION — real data, real artwork, share wiring
// ============================================================================
// Everything below is the noevx side of this port. The slide code above is the
// refined HTML translation, kept as-is except for the marked ADAPT edits; this
// section is what plugs it into the app: real listening data, real artwork,
// and the slide-index mapping the share sheet needs.

/**
 * Real artwork for one slot, with the file's own B&W filter and placeholder.
 *
 * The URL always comes from a [ReplaySummary] row — never from the file's
 * filler defaults, whose Unsplash stock photos show random people, not the
 * user's artists. A null URL or a failed load falls back to the placeholder.
 */
@Composable
fun WrappedStoryV2Artwork(
    imageUrl: String?,
    fallbackTitle: String,
    fallbackColor: Color,
    isBw: Boolean,
    modifier: Modifier = Modifier,
) {
    var failed by remember(imageUrl) { mutableStateOf(false) }
    if (imageUrl == null || failed) {
        DefaultFestivalArtworkPlaceholder(
            title = fallbackTitle,
            accentColor = fallbackColor,
            isBlackAndWhite = isBw,
            modifier = modifier,
        )
    } else {
        AsyncImage(
            model = imageUrl,
            contentDescription = fallbackTitle,
            modifier = modifier,
            contentScale = ContentScale.Crop,
            colorFilter = rememberHighContrastBwColorFilter(isBw),
            onError = { failed = true },
        )
    }
}

/** Slide index (0..8) to the share sheet's page; 8 (the main poster) is null. */
fun wrappedSlideToPage(index: Int): ReplayStoryPage? = when (index) {
    0 -> ReplayStoryPage.INTRO
    1 -> ReplayStoryPage.MINUTES
    2 -> ReplayStoryPage.ARTISTS
    3 -> ReplayStoryPage.SONGS
    4 -> ReplayStoryPage.ALBUMS
    5 -> ReplayStoryPage.GENRES
    6 -> ReplayStoryPage.HABITS
    7 -> ReplayStoryPage.SUMMARY
    else -> null
}

/** Entry page to the slide index the screen opens on. */
fun wrappedPageToSlide(page: ReplayStoryPage): Int = when (page) {
    ReplayStoryPage.INTRO -> 0
    ReplayStoryPage.MINUTES -> 1
    ReplayStoryPage.ARTISTS -> 2
    ReplayStoryPage.SONGS -> 3
    ReplayStoryPage.ALBUMS -> 4
    ReplayStoryPage.GENRES -> 5
    ReplayStoryPage.HABITS -> 6
    ReplayStoryPage.SUMMARY -> 7
}

/**
 * Real listening data as the screen's state. The app ALWAYS passes this in;
 * the file's filler defaults (1,430 minutes, Unsplash photos) are never shown.
 */
fun replaySummaryToWrappedUiState(
    summary: ReplaySummary,
    context: Context,
    holderName: String,
    memberSince: String?,
): NoevxWrappedUiState {
    val songColors = listOf(
        Color(0xFF9333EA), Color(0xFFEAB308), Color(0xFF16A34A),
        Color(0xFFEC4899), Color(0xFF2563EB),
    )
    val artistColors = listOf(
        Color(0xFF22C55E), Color(0xFF52525B), Color(0xFFF59E0B),
        Color(0xFF3B82F6), Color(0xFF8B5CF6),
    )
    val albumColors = listOf(
        Color(0xFF3F3F46), Color(0xFFB45309), Color(0xFF0284C7),
        Color(0xFF2563EB), Color(0xFF16A34A),
    )
    val songs = summary.songRows(5).mapIndexed { i, r ->
        WrappedSongItem(
            rank = r.rank,
            title = r.title,
            artist = r.subtitle ?: "",
            durationText = formatListening(context, r.ms),
            playsText = "${r.plays} Plays",
            coverUrl = r.artworkUrl,
            fallbackColor = songColors[i % songColors.size],
        )
    }
    val artists = summary.artistRows(5).mapIndexed { i, r ->
        WrappedArtistItem(
            rank = r.rank,
            name = r.title,
            durationText = formatListening(context, r.ms),
            playsText = "${r.plays} Plays",
            avatarUrl = r.artworkUrl,
            fallbackColor = artistColors[i % artistColors.size],
        )
    }
    val albums = summary.albumRows(5).mapIndexed { i, r ->
        WrappedAlbumItem(
            rank = r.rank,
            title = r.title,
            artist = r.subtitle ?: "",
            durationText = formatListening(context, r.ms),
            playsText = "${r.plays} Plays",
            coverUrl = r.artworkUrl,
            fallbackColor = albumColors[i % albumColors.size],
        )
    }
    val genres = summary.genreRows(5).map { r ->
        WrappedGenreItem(
            rank = r.rank,
            name = r.title,
            durationText = formatListening(context, r.ms),
        )
    }
    // The prototype's "25/10 - 26/10": months as YY/MM. A history that starts
    // this month has no range to show, so it reads as that one month.
    val dateRangeBadge = run {
        val since = summary.since
        if (since == null || since.length < 7) {
            summary.localizedLabel(context)
        } else {
            val first = "${since.substring(2, 4)}/${since.substring(5, 7)}"
            val now = LocalDate.now()
            val second = "%02d/%02d".format(Locale.US, now.year % 100, now.monthValue)
            if (first == second) first else "$first - $second"
        }
    }
    val memberLabel = memberSince?.let { "MEMBER SINCE $it" }
        ?: summary.since?.takeIf { it.length >= 7 }?.let {
            "MEMBER SINCE ${it.substring(5, 7)}/${it.substring(2, 4)}"
        } ?: "MEMBER SINCE"
    val hoursNote = run {
        val hours = summary.totalMs / 3_600_000f
        if (hours >= 1f) "≈ %.1f Jam Non-stop".format(Locale.US, hours) else "${formatMinutes(summary.totalMs)} menit non-stop"
    }
    val topSong = songs.firstOrNull()
    val topArtist = artists.firstOrNull()
    val topAlbum = albums.firstOrNull()
    val peakHourLabel = summary.peakHour?.let { formatHour(context, it) } ?: ""
    val trackLabels = listOf(
        "♪ Noevx Intro — Wrapped 26",
        "♪ ${topSong?.title ?: "Noevx"} — ${topSong?.artist ?: "Wrapped 26"}",
        "♪ ${topArtist?.name ?: "Noevx"} (Top Artist)",
        "♪ ${topSong?.artist ?: "Noevx"} — ${topSong?.title ?: "Wrapped 26"}",
        "♪ ${topAlbum?.artist ?: "Noevx"} — ${topAlbum?.title ?: "Wrapped 26"}",
        "♪ ${genres.firstOrNull()?.name ?: "Noevx"} Mix",
        "♪ ${artists.getOrNull(1)?.name ?: topArtist?.name ?: "Noevx"} — Late Night $peakHourLabel",
        "♪ ${artists.getOrNull(3)?.name ?: "Noevx"} & ${artists.getOrNull(1)?.name ?: "Noevx"} — 2026 Rewind",
        "♪ Noevx Wrapped 26 — Finale Anthem",
    )
    return NoevxWrappedUiState(
        userName = holderName,
        memberSince = memberLabel,
        dateRangeBadge = dateRangeBadge,
        totalMinutes = formatMinutes(summary.totalMs),
        totalHoursNote = hoursNote,
        totalPlays = summary.totalPlays,
        totalSongsExplored = summary.distinctSongs,
        totalArtistsExplored = summary.distinctArtists,
        totalAlbumsExplored = summary.distinctAlbums,
        biggestDayDate = summary.busiestDay?.let { formatDay(context, it) } ?: "—",
        biggestDayDuration = formatListening(context, summary.busiestDayMs),
        peakHour = summary.peakHour?.let { formatHour(context, it) } ?: "—",
        topSongs = songs,
        topArtists = artists,
        topAlbums = albums,
        topGenres = genres,
        slideTrackLabels = trackLabels,
    )
}
