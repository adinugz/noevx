package com.music.noevx.ui.player

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import androidx.core.graphics.ColorUtils
import androidx.palette.graphics.Palette
import com.music.noevx.ui.replay.Fonts
import com.music.noevx.ui.replay.drawArtwork
import com.music.noevx.ui.replay.drawLogo
import com.music.noevx.ui.replay.ellipsised
import com.music.noevx.ui.replay.loadBitmap
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Which of the cover's own colours the card is set against, and how the
 * cover itself is used as the picture behind the words.
 *
 * Every option here comes from the sleeve of the song being shared — never
 * from a fixed house colour. That is the whole point of the customisation:
 * the card for a brown folk sleeve is brown, the card for a blue one is
 * blue, and no song ever lands on a colour that has nothing to do with it.
 */
enum class LyricsShareBackground {
    /** One flat colour off the sleeve. */
    SOLID,
    /** The sleeve, blurred out until it is only colour and light. */
    BLUR,
    /** The sleeve itself, edge to edge, under a dark scrim. */
    FULL,
    /** Two sleeve colours, shading into each other corner to corner. */
    GRADIENT,
    /** Plain black, for when the sleeve is doing nothing useful. */
    BLACK,
}

/**
 * The four faces the words can be set in. All of them use type the app
 * already ships — Montserrat Black / ExtraBold / Medium — so no new font
 * is bundled for this: the styles differ in weight, tracking and slant,
 * not in family. Alignment and capitals are separate choices, not part
 * of a face: a slanted line is only slanted, and any face can be ranged
 * left, centred or right, in normal case or all capitals.
 */
enum class LyricsShareTextStyle {
    /** As before: Montserrat Black, tight tracking. */
    CLASSIC,
    /** The same face, thickened with a faux-bold stroke. */
    BOLD,
    /** A lighter weight with tighter tracking, so the lines run narrower. */
    NARROW,
    /** Slanted, and nothing else — no centre, no capitals. */
    SLANTED,
}

/** Where the words sit in the card, independent of the face. */
enum class LyricsShareTextAlign {
    LEFT,
    CENTER,
    RIGHT,
}

/**
 * The sleeve's palette, as four colours for the sheet to offer.
 *
 * The same treatment the Replay gives its own palette — saturated a little
 * and held to a mid lightness, so any artwork yields colours rich enough
 * to set white type on rather than a muddy or blown-out one — restated
 * here because this card no longer borrows anything from the Replay's
 * backdrop: it owns its palette, and the Replay cannot change it again
 * by changing its own.
 */
internal fun lyricsPaletteOf(bitmap: Bitmap?): List<Int> {
    val fallback = listOf(0xFF3A1C71.toInt(), 0xFFD76D77.toInt(), 0xFF2B5876.toInt(), 0xFFFFAF7B.toInt())
    val source = bitmap ?: return fallback
    val swatches = runCatching {
        Palette.from(source).maximumColorCount(24).generate().swatches
            .sortedByDescending { it.population }
            .map { it.rgb }
    }.getOrNull().orEmpty()
    if (swatches.isEmpty()) return fallback
    return (swatches + fallback).take(4).map { color ->
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(color, hsl)
        hsl[1] = (hsl[1] * 1.35f).coerceAtMost(1f)
        hsl[2] = hsl[2].coerceIn(0.28f, 0.58f)
        ColorUtils.HSLToColor(hsl)
    }
}

/** The palette for [artworkUrl], for the sheet's colour row to offer. */
internal suspend fun loadLyricsSharePalette(context: Context, artworkUrl: String?): List<Int> =
    lyricsPaletteOf(artworkUrl?.let { loadBitmap(context, it) })

/** White type on a dark ground, dark type on a light one. */
private fun inkFor(background: Int): Int =
    if (ColorUtils.calculateLuminance(background) > 0.45) 0xFF141414.toInt() else Color.WHITE

private fun withAlpha(color: Int, alpha: Int): Int = (alpha shl 24) or (color and 0x00FFFFFF)

/**
 * A real blur for a downscaled bitmap: three box passes, which read as one
 * soft Gaussian once the result is stretched over the card. Pure Kotlin,
 * no RenderScript, so it draws identically from API 26 up — and it runs
 * on the thumbnail (96px wide), so it costs almost nothing.
 *
 * Takes ownership of [src]: the source is recycled, the blurred copy is
 * returned. The window is edge-clamped, so the blur never darkens the rim.
 */
private fun blurBitmap(src: Bitmap, radius: Int = 8, passes: Int = 3): Bitmap {
    var current = src
    repeat(passes) {
        val next = boxBlur(current, radius)
        current.recycle()
        current = next
    }
    return current
}

private fun boxBlur(src: Bitmap, radius: Int): Bitmap {
    val w = src.width
    val h = src.height
    val pixels = IntArray(w * h)
    src.getPixels(pixels, 0, w, 0, 0, w, h)
    val div = radius * 2 + 1
    val tmp = IntArray(w * h)
    // Horizontal pass, sliding window over each row.
    for (y in 0 until h) {
        val row = y * w
        var r = 0
        var g = 0
        var b = 0
        for (x in -radius..radius) {
            val px = pixels[row + x.coerceIn(0, w - 1)]
            r += px shr 16 and 0xFF
            g += px shr 8 and 0xFF
            b += px and 0xFF
        }
        for (x in 0 until w) {
            tmp[row + x] = 0xFF000000.toInt() or (r / div shl 16) or (g / div shl 8) or (b / div)
            val out = pixels[row + (x - radius).coerceIn(0, w - 1)]
            r -= out shr 16 and 0xFF
            g -= out shr 8 and 0xFF
            b -= out and 0xFF
            val pxIn = pixels[row + (x + radius + 1).coerceIn(0, w - 1)]
            r += pxIn shr 16 and 0xFF
            g += pxIn shr 8 and 0xFF
            b += pxIn and 0xFF
        }
    }
    // Vertical pass, same window down each column.
    val out = IntArray(w * h)
    for (x in 0 until w) {
        var r = 0
        var g = 0
        var b = 0
        for (y in -radius..radius) {
            val px = tmp[y.coerceIn(0, h - 1) * w + x]
            r += px shr 16 and 0xFF
            g += px shr 8 and 0xFF
            b += px and 0xFF
        }
        for (y in 0 until h) {
            out[y * w + x] = 0xFF000000.toInt() or (r / div shl 16) or (g / div shl 8) or (b / div)
            val pxOut = tmp[(y - radius).coerceIn(0, h - 1) * w + x]
            r -= pxOut shr 16 and 0xFF
            g -= pxOut shr 8 and 0xFF
            b -= pxOut and 0xFF
            val pxIn = tmp[(y + radius + 1).coerceIn(0, h - 1) * w + x]
            r += pxIn shr 16 and 0xFF
            g += pxIn shr 8 and 0xFF
            b += pxIn and 0xFF
        }
    }
    return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
        it.setPixels(out, 0, w, 0, 0, w, h)
    }
}

/**
 * This card's own backdrop — drawn here, from the sleeve, and nowhere else.
 *
 * It deliberately does NOT call the Replay's `drawBackdrop`: that function
 * belongs to the Wrapped poster, and when it was restyled for the TEGESS
 * direction (a magenta page with a black frame) this card inherited the
 * magenta frame without anyone touching lyrics share at all — the frame
 * that shipped in 1.10.3. Sharing a backdrop function between two cards
 * that are supposed to look different is how that happened; this one is
 * local, has no magenta in it, and the Replay can be restyled again
 * without this card noticing.
 */
private fun drawLyricsBackdrop(
    canvas: Canvas,
    cover: Bitmap?,
    palette: List<Int>,
    background: LyricsShareBackground,
    colorIndex: Int,
    width: Float,
    height: Float,
) {
    val color = palette.getOrElse(colorIndex.coerceIn(palette.indices)) { palette.first() }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    when (background) {
        LyricsShareBackground.SOLID -> {
            canvas.drawColor(color)
        }
        LyricsShareBackground.BLACK -> {
            canvas.drawColor(0xFF0A0A0A.toInt())
        }
        LyricsShareBackground.GRADIENT -> {
            val second = palette.getOrElse((colorIndex + 1) % palette.size) { color }
            paint.shader = LinearGradient(
                0f, 0f, width, height, color, second, Shader.TileMode.CLAMP,
            )
            canvas.drawRect(0f, 0f, width, height, paint)
            paint.shader = null
        }
        LyricsShareBackground.BLUR -> {
            if (cover != null) {
                // A real blur, not a stretch: the sleeve is shrunk to a
                // thumbnail and then actually blurred, the way the player's
                // own backdrop is — a 32px stretch only ever read as big
                // soft squares ("pixel burik"). Three box passes on the
                // small image read as one wide Gaussian once stretched.
                val smallW = 96
                val smallH = (smallW * cover.height / cover.width).coerceAtLeast(1)
                val small = Bitmap.createScaledBitmap(cover, smallW, smallH, true)
                val blurred = blurBitmap(small)
                canvas.drawBitmap(
                    blurred, null, RectF(0f, 0f, width, height),
                    Paint(Paint.FILTER_BITMAP_FLAG),
                )
                blurred.recycle()
            } else {
                canvas.drawColor(0xFF1A1A1A.toInt())
            }
        }
        LyricsShareBackground.FULL -> {
            if (cover != null) {
                val scale = maxOf(width / cover.width, height / cover.height)
                val matrix = Matrix().apply {
                    setScale(scale, scale)
                    postTranslate(
                        (width - cover.width * scale) / 2f,
                        (height - cover.height * scale) / 2f,
                    )
                }
                canvas.drawBitmap(cover, matrix, Paint(Paint.FILTER_BITMAP_FLAG))
                // A uniform veil over the photo, on top of the gradient
                // scrim below: a busy sleeve still fights white type in
                // the middle of the card, where the gradient is thinnest.
                canvas.drawColor(0x4D000000)
            } else {
                canvas.drawColor(0xFF1A1A1A.toInt())
            }
        }
    }
    // Ink, weighted to the foot where the smaller type is — but only where
    // the type is white. A light solid or gradient already carries dark
    // type, and a dark scrim over it would muddy the colour that was chosen.
    val darkScrim = when (background) {
        LyricsShareBackground.BLUR, LyricsShareBackground.FULL -> true
        LyricsShareBackground.SOLID, LyricsShareBackground.GRADIENT ->
            inkFor(color) == Color.WHITE
        LyricsShareBackground.BLACK -> false
    }
    if (darkScrim) {
        if (background == LyricsShareBackground.SOLID) {
            // A flat colour only needs its foot darkened, for the footer.
            paint.shader = LinearGradient(
                0f, height * 0.6f, 0f, height,
                intArrayOf(0x00000000, 0x55000000),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP,
            )
        } else {
            paint.shader = LinearGradient(
                0f, 0f, 0f, height,
                intArrayOf(0x8C000000.toInt(), 0x59000000, 0xCC000000.toInt()),
                floatArrayOf(0f, 0.42f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, width, height, paint)
        paint.shader = null
    }
}

/**
 * The picked lines as one picture, drawn to a bitmap you can send.
 *
 * ## Why this is drawn rather than screenshotted
 *
 * The same reason the Replay is. A screenshot of the lyrics panel carries the
 * scrubber, the glow falloff, whichever lines happened to be on screen and the
 * status bar of that particular phone, so two people sharing the same verse
 * would send two different-looking pictures. A card laid out here is the verse,
 * the sleeve and this app's mark, and nothing else — and it is only as tall as
 * that verse needs, which holds it inside 1080×1920 (9:16): the shape a story
 * or a chat head expects. Keeping it there is the player's job, by refusing
 * more words at the pick rather than by shrinking them here.
 *
 * ## Why it isn't Compose
 *
 * `Bitmap` + `android.graphics.Canvas`, exactly as
 * [com.music.noevx.ui.replay.ReplayPoster] does it, and for the same
 * reasons written up there: Compose offscreen on minSdk 26 is a cascade of
 * hardware bitmaps and layers that fails differently per device, while a
 * software canvas draws identically from API 26 up. The logo, the fonts
 * and the sleeve are shared with the Replay by importing them rather than
 * by copying — but the backdrop is NOT shared: this card draws its own
 * (see [drawLyricsBackdrop]), so a restyle of the Wrapped poster can
 * never leak into a lyrics card again.
 *
 * ## Fitting the type
 *
 * A passage can be one line or twenty, so both the size and the height are
 * chosen rather than fixed: the layout is retried down a fixed ladder of sizes
 * until the rows stop overflowing, and the card is then grown to exactly the
 * room those rows take. The bottom rung of that ladder is a floor rather than a
 * last resort — no card ever sets type smaller than it to squeeze a passage
 * in, so a passage too long for the frame lengthens the card instead of being
 * cut, or made small enough to hold a phone at arm's length to read.
 */
internal suspend fun renderLyricsShareCard(
    context: Context,
    card: LyricsShareRequest,
    /** The 9:16 story frame: the sticker, centred, on the sleeve's gradient. */
    story: Boolean = false,
    /** Which cover-derived backdrop to draw behind the words. */
    background: LyricsShareBackground = LyricsShareBackground.BLUR,
    /** Which of the four cover palette colours is the card's colour. */
    colorIndex: Int = 0,
    /** Which of the four faces the words are set in. */
    style: LyricsShareTextStyle = LyricsShareTextStyle.CLASSIC,
    /** Where the words sit in the card. */
    align: LyricsShareTextAlign = LyricsShareTextAlign.LEFT,
    /** Set the words in all capitals. */
    allCaps: Boolean = false,
): Bitmap = withContext(Dispatchers.Default) {
    val type = Fonts(context)
    val cover = card.artworkUrl?.let { loadBitmap(context, it) }
    val palette = lyricsPaletteOf(cover)
    val color = palette.getOrElse(colorIndex.coerceIn(palette.indices)) { palette.first() }
    // The ink follows the ground: white on the photo and dark grounds,
    // dark on a light solid or gradient, so the words stay readable
    // whichever colour the sleeve handed the card.
    val ink = when (background) {
        LyricsShareBackground.SOLID, LyricsShareBackground.GRADIENT -> inkFor(color)
        else -> Color.WHITE
    }

    if (story) {
        // The story frame is the sticker, centred, on the sleeve's own
        // gradient — the picture Instagram opens with, so the preview is
        // the picture and not a promise of one. The frame is a gradient
        // whatever the backdrop, because it is Instagram's background
        // and its user can change it there; the backdrop choice lives
        // inside the sticker.
        val sticker = renderLyricsShareSticker(
            context, type, cover, palette, card, background, colorIndex, style, align, allCaps, ink,
        )
        val second = palette.getOrElse((colorIndex + 1) % palette.size) { color }
        val frame = Bitmap.createBitmap(CARD_W, MAX_CARD_H.roundToInt(), Bitmap.Config.ARGB_8888)
        val frameCanvas = Canvas(frame)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, MAX_CARD_H, color, second, Shader.TileMode.CLAMP,
            )
        }
        frameCanvas.drawRect(0f, 0f, CARD_W.toFloat(), MAX_CARD_H, paint)
        frameCanvas.drawBitmap(
            sticker,
            (CARD_W - sticker.width) / 2f,
            (MAX_CARD_H - sticker.height) / 2f,
            null,
        )
        sticker.recycle()
        return@withContext frame
    }

    // ── Sizing ──────────────────────────────────────────────────────────────
    // No room is reserved for the words to sit in: they get their own height,
    // and the card is built down from that number. A chorus comes out a strip
    // barely taller than its own text instead of a 9:16 sheet with a paragraph
    // floating in the middle of it, and the size comes down only as far as the
    // ladder goes — past that the frame gives rather than the type does.
    val layoutW = CARD_W.toFloat()
    val geometry = measureLyricsCard(type, card, style, align, allCaps, ink, layoutW)

    val bitmap = Bitmap.createBitmap(CARD_W, geometry.cardH.roundToInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawLyricsCardFace(
        canvas, context, type, card, cover, palette, background, colorIndex,
        layoutW, geometry, ink,
    )
    bitmap
}

/** The rows at [layoutW] and the height they need. */
private class CardGeometry(val plan: Plan, val bodyTop: Float, val cardH: Float)

private fun measureLyricsCard(
    type: Fonts,
    card: LyricsShareRequest,
    style: LyricsShareTextStyle,
    align: LyricsShareTextAlign,
    allCaps: Boolean,
    ink: Int,
    layoutW: Float,
): CardGeometry {
    val contentW = layoutW - CARD_MARGIN * 2
    val headTop = HEADER_BOTTOM + GAP_ABOVE_BODY
    val frameRoom = MAX_CARD_H - FOOTER_THUMB - FOOTER_PAD - GAP_BELOW_BODY - headTop
    val plan = fittestPlan(type, card.lines, frameRoom, style, align, allCaps, ink, contentW)
    // The card is only as tall as its words: the passage ends where its own
    // rows end, and everything under it — the gap, the sleeve credit, the
    // foot — hangs off that. Because the card is measured from the same sum
    // the rows are drawn from, no line can ever land past the bottom by a
    // rounding error and be replaced by a mark saying something was left out.
    val bodyTop = headTop
    val bodyBottom = bodyTop + plan.content
    val cardH = bodyBottom + GAP_BELOW_BODY + FOOTER_THUMB + FOOTER_PAD
    return CardGeometry(plan, bodyTop, cardH)
}

/**
 * The card's face on [canvas]: backdrop, mark, passage, foot — the same
 * face whether the card ends up a strip, a sticker, or the story frame.
 */
private fun drawLyricsCardFace(
    canvas: Canvas,
    context: Context,
    type: Fonts,
    card: LyricsShareRequest,
    cover: Bitmap?,
    palette: List<Int>,
    background: LyricsShareBackground,
    colorIndex: Int,
    layoutW: Float,
    geometry: CardGeometry,
    ink: Int,
) {
    drawLyricsBackdrop(canvas, cover, palette, background, colorIndex, layoutW, geometry.cardH)

    // ── Header ──────────────────────────────────────────────────────────────
    // The mark alone, at the top right — the same one the Replay carries, so
    // two of these cards still read as one family. Nothing else goes above
    // the passage: the picture is the verse, not a caption for it.
    val brand = type.heading(46f, withAlpha(ink, 0xE6)).apply {
        textAlign = Paint.Align.RIGHT
    }
    canvas.drawText(BRAND, layoutW - CARD_MARGIN, HEADER_BASELINE, brand)
    drawLogo(
        canvas,
        context,
        layoutW - CARD_MARGIN - brand.measureText(BRAND) - LOGO_GAP,
        HEADER_BASELINE,
        brand,
        tint = withAlpha(ink, 0xE6),
    )

    // ── The passage ─────────────────────────────────────────────────────────
    // Every row that exists is drawn: the frame below is measured from
    // wherever these rows end, so there is never room to be short of and
    // nothing that has to be cut to make it.
    var y = geometry.bodyTop
    for (row in geometry.plan.rows) {
        val baseline = y + row.gapBefore - row.paint.ascent() +
            if (row.isGap) row.paint.textSize * GAP_MARKER_OFFSET else 0f
        val x = when (row.align) {
            LyricsShareTextAlign.LEFT -> CARD_MARGIN
            LyricsShareTextAlign.CENTER -> layoutW / 2f
            LyricsShareTextAlign.RIGHT -> layoutW - CARD_MARGIN
        }
        canvas.drawText(row.text, x, baseline, row.paint)
        y += row.gapBefore + row.height
    }

    // ── Footer ──────────────────────────────────────────────────────────────
    // Which song this is — which only the backdrop had been saying until now.
    val thumbY = geometry.cardH - FOOTER_PAD - FOOTER_THUMB
    drawArtwork(canvas, cover, card.song.title, CARD_MARGIN, thumbY, FOOTER_THUMB, false)
    val textX = CARD_MARGIN + FOOTER_THUMB + 34f
    val room = layoutW - CARD_MARGIN - textX
    val title = type.body(50f, ink, bold = true)
    canvas.drawText(ellipsised(card.song.title, title, room), textX, thumbY + 74f, title)
    val artist = type.body(42f, withAlpha(ink, 0x99))
    canvas.drawText(ellipsised(card.song.artist, artist, room), textX, thumbY + 132f, artist)
}

/**
 * The card as a sticker: the strip, scaled to [STICKER_W] and clipped to a
 * rounded rect, transparent outside it. Instagram places a sticker in the
 * middle of the story, where it can be moved and resized, and supplies the
 * background itself — which is the whole point: the background is
 * Instagram's, changeable in its editor, and the card is a thing on it
 * rather than the whole picture. The strip is drawn at full width and
 * scaled down, so the sticker is the same design at a smaller size rather
 * than a second layout.
 */
internal suspend fun renderLyricsShareSticker(
    context: Context,
    card: LyricsShareRequest,
    /** Which cover-derived backdrop to draw behind the words. */
    background: LyricsShareBackground = LyricsShareBackground.BLUR,
    /** Which of the four cover palette colours is the card's colour. */
    colorIndex: Int = 0,
    /** Which of the four faces the words are set in. */
    style: LyricsShareTextStyle = LyricsShareTextStyle.CLASSIC,
    /** Where the words sit in the card. */
    align: LyricsShareTextAlign = LyricsShareTextAlign.LEFT,
    /** Set the words in all capitals. */
    allCaps: Boolean = false,
): Bitmap = withContext(Dispatchers.Default) {
    val type = Fonts(context)
    val cover = card.artworkUrl?.let { loadBitmap(context, it) }
    val palette = lyricsPaletteOf(cover)
    val color = palette.getOrElse(colorIndex.coerceIn(palette.indices)) { palette.first() }
    val ink = when (background) {
        LyricsShareBackground.SOLID, LyricsShareBackground.GRADIENT -> inkFor(color)
        else -> Color.WHITE
    }
    renderLyricsShareSticker(
        context, type, cover, palette, card, background, colorIndex, style, align, allCaps, ink,
    )
}

/** The sticker from pieces already loaded, so the story frame does not load the sleeve twice. */
private fun renderLyricsShareSticker(
    context: Context,
    type: Fonts,
    cover: Bitmap?,
    palette: List<Int>,
    card: LyricsShareRequest,
    background: LyricsShareBackground,
    colorIndex: Int,
    style: LyricsShareTextStyle,
    align: LyricsShareTextAlign,
    allCaps: Boolean,
    ink: Int,
): Bitmap {
    val layoutW = CARD_W.toFloat()
    val geometry = measureLyricsCard(type, card, style, align, allCaps, ink, layoutW)
    val strip = Bitmap.createBitmap(CARD_W, geometry.cardH.roundToInt(), Bitmap.Config.ARGB_8888)
    drawLyricsCardFace(
        Canvas(strip), context, type, card, cover, palette, background, colorIndex,
        layoutW, geometry, ink,
    )
    val scale = STICKER_W / CARD_W.toFloat()
    val width = STICKER_W.roundToInt()
    val height = (geometry.cardH * scale).roundToInt().coerceAtLeast(1)
    val sticker = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(sticker)
    val clip = Path().apply {
        addRoundRect(
            RectF(0f, 0f, width.toFloat(), height.toFloat()),
            STICKER_RADIUS, STICKER_RADIUS, Path.Direction.CW,
        )
    }
    canvas.clipPath(clip)
    canvas.drawBitmap(
        strip, null, Rect(0, 0, width, height), Paint(Paint.FILTER_BITMAP_FLAG),
    )
    strip.recycle()
    return sticker
}

// ── Fitting ────────────────────────────────────────────────────────────────

private class Row(
    val text: String,
    val paint: Paint,
    val height: Float,
    val gapBefore: Float,
    /** Where the row sits — left, centred, or right. */
    val align: LyricsShareTextAlign = LyricsShareTextAlign.LEFT,
    val isGap: Boolean = false,
)

/** The rows at one size, with everything needed to place them. */
private class Plan(val rows: List<Row>, val ascent: Float) {
    /** Distance from the top of the first line to the bottom of the last. */
    val content: Float
        get() = ascent + rows.fold(0f) { total, row -> total + row.gapBefore + row.height }
}

/**
 * The largest size on [FIT_LADDER] whose rows still fit in [room], or the
 * bottom rung when none of them do.
 *
 * The bottom rung is a floor rather than a last resort: under it the type stops
 * being worth sharing, so the frame grows to hold the words instead of the
 * words shrinking to hold the frame. That the player budgets characters at the
 * pick is what keeps this branch from ever being reached in practice.
 */
private fun fittestPlan(
    type: Fonts,
    lines: List<LyricsShareLine>,
    room: Float,
    style: LyricsShareTextStyle = LyricsShareTextStyle.CLASSIC,
    align: LyricsShareTextAlign = LyricsShareTextAlign.LEFT,
    allCaps: Boolean = false,
    ink: Int = Color.WHITE,
    contentW: Float = CARD_CONTENT_W,
): Plan {
    for (size in FIT_LADDER) {
        val plan = planAt(type, lines, size, style, align, allCaps, ink, contentW)
        if (plan.content <= room) return plan
    }
    return planAt(type, lines, FIT_LADDER.last(), style, align, allCaps, ink, contentW)
}

/**
 * The rows at one [size], set in the face the lyrics panel draws with.
 *
 * SF Pro Display Heavy with the panel's tight tracking and its line advance,
 * carried over as the same ratios the panel's 34sp headline uses — so the card
 * reads as a still of that panel rather than as a different app quoting it.
 * Compose's tracking is absolute and `Paint`'s is a fraction of the size, hence
 * the divisions: -0.7 over 34 for the words, -0.7 over 20 for the smaller line
 * the panel hangs underneath them.
 *
 * The style bends that face without changing the family: [LyricsShareTextStyle.BOLD]
 * thickens it with a faux-bold stroke, [LyricsShareTextStyle.NARROW] drops a
 * weight and tightens it, and [LyricsShareTextStyle.SLANTED] only slants it.
 * Alignment and capitals are separate choices, passed in rather than baked
 * into a face.
 */
private fun planAt(
    type: Fonts,
    lines: List<LyricsShareLine>,
    size: Float,
    style: LyricsShareTextStyle = LyricsShareTextStyle.CLASSIC,
    align: LyricsShareTextAlign = LyricsShareTextAlign.LEFT,
    allCaps: Boolean = false,
    ink: Int = Color.WHITE,
    contentW: Float = CARD_CONTENT_W,
): Plan {
    val paintAlign = when (align) {
        LyricsShareTextAlign.LEFT -> Paint.Align.LEFT
        LyricsShareTextAlign.CENTER -> Paint.Align.CENTER
        LyricsShareTextAlign.RIGHT -> Paint.Align.RIGHT
    }
    val primary = when (style) {
        LyricsShareTextStyle.CLASSIC ->
            type.heading(size, ink).apply { letterSpacing = TRACKING }
        LyricsShareTextStyle.BOLD ->
            type.heading(size, ink).apply {
                letterSpacing = TRACKING
                isFakeBoldText = true
            }
        LyricsShareTextStyle.NARROW ->
            type.body(size, ink, bold = true).apply { letterSpacing = NARROW_TRACKING }
        LyricsShareTextStyle.SLANTED ->
            type.heading(size, ink).apply {
                letterSpacing = TRACKING
                textSkewX = SLANT_SKEW
            }
    }
    val subSize = (size * SUB_RATIO).coerceAtLeast(SUB_FLOOR)
    val secondary = when (style) {
        LyricsShareTextStyle.NARROW ->
            type.body(subSize, withAlpha(ink, 0xD9), bold = true)
                .apply { letterSpacing = NARROW_TRACKING }
        LyricsShareTextStyle.BOLD ->
            type.heading(subSize, withAlpha(ink, 0xD9)).apply {
                letterSpacing = SUB_TRACKING
                isFakeBoldText = true
            }
        LyricsShareTextStyle.SLANTED ->
            type.heading(subSize, withAlpha(ink, 0xD9)).apply {
                letterSpacing = SUB_TRACKING
                textSkewX = SLANT_SKEW
            }
        else ->
            type.heading(subSize, withAlpha(ink, 0xD9)).apply { letterSpacing = SUB_TRACKING }
    }
    val styled: (String) -> String = { text ->
        if (allCaps) text.uppercase(Locale.ROOT) else text
    }
    // A centred or right-ranged row is drawn from its anchor, so the paint
    // itself has to be aligned the same way — otherwise the words start at
    // the anchor and run off the edge.
    primary.textAlign = paintAlign
    secondary.textAlign = paintAlign

    val rows = mutableListOf<Row>()
    lines.forEachIndexed { index, line ->
        if (line.isGap) {
            // The skipped lines, as "(...)" — the conventional editorial mark
            // for an omission. Hung off the left edge with the words, smaller
            // and a dim grey. Keep its row compact so the marker follows the
            // preceding lyric closely; the regular gap on the next lyric line
            // provides the separation below it.
            val marker = type.body(size * 0.65f, withAlpha(ink, 0x66)).apply {
                textAlign = Paint.Align.CENTER
            }
            val markerHeight = marker.descent() - marker.ascent()
            rows += Row("(…)", marker, markerHeight, 0f, align = LyricsShareTextAlign.CENTER, isGap = true)
            return@forEachIndexed
        }
        var firstOfLine = true
        fun add(text: String, paint: Paint, height: Float) {
            // One verse line is one paragraph: its first row carries the space
            // above it and its wraps sit tight underneath, so a phrase reads as
            // a block rather than as a list of separate sentences.
            val gap = when {
                rows.isEmpty() -> 0f
                firstOfLine && index > 0 -> size * 0.55f
                else -> 0f
            }
            rows += Row(text, paint, height, gap, align = align)
            firstOfLine = false
        }
        wrap(styled(line.text), primary, contentW).forEach { add(it, primary, size * LEAD) }
        val sub = line.subText
        if (!sub.isNullOrBlank() && sub != line.text) {
            wrap(styled(sub), secondary, contentW).forEach { add(it, secondary, subSize * SUB_LEAD) }
        }
    }
    return Plan(rows, -primary.ascent())
}

// ── Text ───────────────────────────────────────────────────────────────────

/**
 * Greedy wrap at [width], breaking wherever the line has to.
 *
 * Not a plain word-wrap: Japanese, Chinese and Korean lyrics carry no spaces at
 * all, and a wrapper that only split on spaces would hand the whole verse to
 * `drawText` and let it run off the card. `breakText` finds the character that
 * fits, and only then is the break walked back to a space — so scripts that keep
 * their words apart lose nothing, and scripts that don't still get several lines.
 */
private fun wrap(text: String, paint: Paint, width: Float): List<String> {
    val source = text.trim()
    if (source.isEmpty()) return listOf("")

    val out = mutableListOf<String>()
    var rest = source
    while (rest.isNotEmpty()) {
        val fit = paint.breakText(rest, true, width, null)
        if (fit <= 0) {
            out += rest
            break
        }
        // Walk back to the last space inside the fit, but only when something
        // still has to follow it — otherwise the fit is the whole string and
        // cutting at the space would drop the final word.
        val space = rest.lastIndexOf(' ', fit - 1)
        val take = if (space > 0 && fit < rest.length) space else fit
        if (take <= 0) {
            out += rest
            break
        }
        out += rest.substring(0, take).trimEnd()
        rest = rest.substring(take).trimStart()
    }
    return out.filter { it.isNotEmpty() }.ifEmpty { listOf("") }
}

// ── Card geometry ──────────────────────────────────────────────────────────

private const val CARD_W = 1080

/**
 * 9:16 — a ceiling on the height, not the height itself. The card is grown to
 * its passage and only ever comes out this tall when the passage demands it.
 */
private const val MAX_CARD_H = 1920f

private const val CARD_MARGIN = 72f
private const val CARD_CONTENT_W = CARD_W - CARD_MARGIN * 2

/** The sticker's width on the story frame, and its corner radius. */
private const val STICKER_W = 640f
private const val STICKER_RADIUS = 40f

// Matches the Replay poster's lockup gap: this header is the same wordmark at
// the same size carrying the same mark, and the two cards should read as one
// family when they land in the same chat.
private const val LOGO_GAP = 26f
private const val BRAND = "Noevx"

/** Baseline of the mark at the top right, and just under it where the gap starts. */
private const val HEADER_BASELINE = 132f
private const val HEADER_BOTTOM = 170f

/** Air kept between the fixed furniture and the passage, both ends alike. */
private const val GAP_ABOVE_BODY = 20f
private const val GAP_BELOW_BODY = 20f

/** The sleeve square in the footer, and the air kept under it. */
private const val FOOTER_THUMB = 160f
private const val FOOTER_PAD = 96f

/** Smallest the translation line is allowed to get before it stops being legible. */
private const val SUB_FLOOR = 24f

/** Small visual correction so the omission marker sits below the line above. */
private const val GAP_MARKER_OFFSET = 0.18f

/**
 * The sizes tried, largest first.
 *
 * A ladder rather than a search: a dozen candidates is nothing to lay out, and
 * stepping by a visible amount keeps two cards with adjacent line counts from
 * coming out nearly the same size and reading as a mistake.
 *
 * The last rung doubles as the floor — see [fittestPlan] for why the frame is
 * what gives way under it rather than the type.
 */
private val FIT_LADDER = floatArrayOf(96f, 88f, 80f, 72f, 64f, 56f, 50f, 44f, 38f, 32f)

// ── The panel's type, as ratios ────────────────────────────────────────────
// Every number here is one the lyrics panel uses, divided by the size it uses
// it at so it holds at whatever size the ladder lands on.

/** Tracking of the panel's headline: -0.7sp against its 34sp. */
private const val TRACKING = -0.7f / 34f

/** The same -0.7sp, against the 20sp it sets the line underneath in. */
private const val SUB_TRACKING = -0.7f / 20f

/** Line advance: 41sp over 34sp for the words, 25sp over 20sp for the sub. */
private const val LEAD = 41f / 34f
private const val SUB_LEAD = 25f / 20f

/** The sub-line against the words above it. */
private const val SUB_RATIO = 20f / 34f

/** How far NARROW pulls the tracking in. */
private const val NARROW_TRACKING = -0.03f

/** The slant of the SLANTED face: Paint's skew, negative leans right. */
private const val SLANT_SKEW = -0.22f
