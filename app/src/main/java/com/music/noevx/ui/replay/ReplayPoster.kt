package com.music.noevx.ui.replay

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import androidx.palette.graphics.Palette
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.music.noevx.R
import com.music.noevx.data.model.CARD_ART_PX
import com.music.noevx.data.model.HEADER_ART_PX
import com.music.noevx.data.model.ROW_ART_PX
import com.music.noevx.data.model.artworkAt
import com.music.noevx.data.stats.ReplayPeriod
import com.music.noevx.data.stats.ReplaySummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * The Replay as one picture, drawn to a bitmap you can send.
 *
 * ## Why this is drawn rather than screenshotted
 *
 * The obvious way to share a story card is to capture the one on screen. It is
 * also the wrong picture: a story card is one fact, and the thing people
 * actually want to send is the whole year — the minutes *and* the five songs
 * *and* the five artists. A screenshot would also carry the status bar, the
 * progress segments and whatever letterboxing that particular phone needed, so
 * the same Replay would come out looking different on every device.
 *
 * ## Why it isn't Compose
 *
 * Composing offscreen means laying out a composition that is not attached to a
 * window and then reading pixels back out of it, which on this app's minimum SDK
 * is a set of caveats about hardware bitmaps and layer support rather than an
 * API. A canvas is a canvas on every version, and the layout below is fixed —
 * nothing here reflows, so nothing here needs a layout system.
 *
 * The size is 1080 × 1920: exactly the 9:16 the story cards are held to (see
 * `StoryFrame`), so what gets shared is the shape of what was being looked at,
 * and it is the size every messaging app and story surface expects.
 */
suspend fun renderReplayPoster(
    context: Context,
    summary: ReplaySummary,
    holder: String,
    memberSince: String?,
    /**
     * Which story card to draw, or null for the whole Replay.
     *
     * A card's share button sends the card. That is not the same picture as the
     * summary and should not be: somebody taps share on the genre card because
     * the genre surprised them, and receiving a table of every chart instead is
     * a different message. The Replay page's own button is where "all of it"
     * lives.
     */
    page: ReplayStoryPage? = null,
): Bitmap = coroutineScope {
    // Everything below resolves its strings, fonts and the logo through the
    // context carrying the app language — see [withAppLocale]. The context
    // this is handed is not guaranteed to be that one.
    val localized = context.withAppLocale()
    // The artwork this needs is a dozen small fetches. They must be asked
    // for at the SAME size the story on screen already loaded — the lead at
    // HEADER_ART_PX, the rows at ROW_ART_PX — because artworkAt() rewrites
    // the URL per size, so a different size is a different cache entry.
    // Asking at CARD_ART_PX (the old code) missed the cache the screen had
    // just filled and needed the network for every sleeve; in airplane mode
    // that failed and the rows fell back to flat colours. Started together
    // rather than in a loop so a cold cache costs one round trip rather
    // than twelve.
    val songs = summary.songRows(POSTER_ROWS)
    val artists = summary.artistRows(POSTER_ROWS)
    val albums = summary.albumRows(POSTER_ALBUMS)
    val leadUrls = listOfNotNull(
        songs.firstOrNull()?.artworkUrl,
        artists.firstOrNull()?.artworkUrl,
        albums.firstOrNull()?.artworkUrl,
    ).toSet()
    val coverPx = (songs + artists + albums)
        .mapNotNull { it.artworkUrl }
        .distinct()
        .associateWith { url -> if (url in leadUrls) HEADER_ART_PX else ROW_ART_PX }
    val covers = coverPx
        .mapValues { (url, px) -> async(Dispatchers.IO) { loadBitmap(localized, url, px) } }
        .mapValues { it.value.await() }
        .mapValues { (url, bitmap) ->
            // A cover that missed the first round (cold cache, a transient
            // failure) gets one more attempt before the flat-colour fallback
            // — the screen already showed this sleeve, so it is in Coil's
            // cache and a second try usually lands it.
            bitmap ?: loadBitmap(localized, url, coverPx.getValue(url))
        }

    withContext(Dispatchers.Default) {
        val lit = page?.let { summary.storyArtwork(it) }
            ?: songs.firstOrNull()?.artworkUrl
        val bitmap = Bitmap.createBitmap(POSTER_W, POSTER_H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val type = Fonts(localized)

        // The same cover and the same turn of the colour wheel the card on
        // screen was drawn with, so the picture is recognisably that card.
        // Urban (light) for both: the main poster AND the per-page story
        // cards. Saves used to render on the dark TEGESS backdrop while the
        // story on screen is Urban — save must equal story.
        drawBackdrop(canvas, covers[lit], page?.let(::storyHue) ?: 0f, light = true, save = page != null)
        var y = if (page == null) {
            drawHeader(canvas, localized, type, summary, holder, memberSince)
        } else {
            drawSaveHeader(canvas, localized, type, summary)
        }
        if (page == null) {
            // Urban v8: albums are OFF the main poster (they still live on
            // the story ALBUMS page). Their slot goes to Genre Teratas as
            // 3 big sticker pills (44px, no minutes) with the #1/#2/#3
            // starburst badges drawn after all pills, so no badge is ever
            // covered by the next pill. Hero 560, list rows 100 with 26px
            // gaps. Header ends 328; the section ends at 1800, above the
            // bottom checkerboard. 2 gaps between 3 sections, hence / 2f.
            val genres = summary.genreRows(POSTER_GENRE_CARDS)
            val rowCount = maxOf(
                minOf(songs.size, POSTER_ROWS),
                minOf(artists.size, POSTER_ROWS),
            ).coerceAtLeast(1)
            val listsH = 50f + rowCount * (URB_ROW_H + URB_ROW_GAP) - URB_ROW_GAP
            val genreH = if (genres.isEmpty()) 0f else GENRE_PILLS_H
            val contentH = HERO_H + listsH + genreH
            // Bottom target 1800 (not 1856): the genre pills sit ~56px
            // above the bottom checkerboard instead of touching it.
            val gap = ((1800f - y - contentH) / 2f).coerceAtLeast(16f)
            y = drawTotals(canvas, localized, type, summary, y, songs, artists, covers)
            val gap1Center = y + gap / 2f
            y += gap
            y = drawColumns(canvas, localized, type, songs, artists, covers, y)
            val gap2Center = y + gap / 2f
            y += gap
            y = drawGenrePills(canvas, localized, type, genres, y)
            // Gap doodles on top, enlarged and protruding over the section
            // edges (the user's "menjorok" placement) — drawn here, after
            // the sections, so the cards don't bury them.
            drawStar(canvas, 90f, gap1Center, 56f, 0xFFFF7AD9.toInt(), 0f)
            drawBolt(canvas, 1000f, gap1Center, 72f, URB_PINK, -12f)
            drawStar(canvas, 990f, gap2Center, 56f, URB_BLUE, 0f)
            // Centred, not at the left edge: at x=60 it sat right above the
            // "GENRE TERATAS" label and read as crowding it.
            drawBolt(canvas, POSTER_W / 2f, gap2Center, 72f, URB_BLUE, 12f)
            drawStar(canvas, 60f, 1828f, 56f, URB_YELLOW, 0f)
        } else {
            // Save mirror (Urban v8): the slim chrome from the screen —
            // header pills, not the full poster header. The headline + card
            // are centred vertically between the header and the bottom
            // checkerboard, so no save is top-loaded with an empty bottom.
            // The privacy footer is NOT on saves (it belongs on the screen;
            // on a shareable picture it is the same sentence 8 times).
            // Doodles fill the margins above and below the centred block.
            val headline = summary.storyHeadline(localized, page)
            val scratch = Canvas(Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888))
            val headlineEndM = drawRuns(scratch, type, headline, MARGIN, 0f, CONTENT_W)
            val cardEndM = drawCard(scratch, localized, type, summary, page, covers, headlineEndM + 56f)
            val contentH = cardEndM
            val availTop = y
            val availBottom = POSTER_H - URB_CHECK_ROWS * URB_CHECK
            val startY = availTop + ((availBottom - availTop - contentH) / 2f).coerceAtLeast(0f)
            val headlineEnd = drawRuns(canvas, type, headline, MARGIN, startY, CONTENT_W)
            val cardEnd = drawCard(canvas, localized, type, summary, page, covers, headlineEnd + 56f)
            drawSaveDoodles(canvas, availTop, startY, cardEnd, availBottom)
        }
        bitmap
    }
}

/**
 * [context] re-wrapped in the app language.
 *
 * The hand that passes a context to [renderReplayPoster] is Compose, and the
 * share sheet is composed in the bottom sheet's own window: the context it
 * holds is not the AppCompatActivity context that AppCompat wraps with the
 * application locale — the same trap MainActivity documents for the strings
 * it reads off its own resources. Resolved through that unwrapped context,
 * the poster came out in the device language on a phone whose app runs in
 * Indonesian. So the renderer does not trust the handed-in configuration:
 * it applies [AppCompatDelegate]'s application locales — the same source the
 * app itself reads its language from — over whatever it was given.
 */
private fun Context.withAppLocale(): Context {
    val locale = AppCompatDelegate.getApplicationLocales()[0] ?: return this
    if (resources.configuration.locales[0] == locale) return this
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    return createConfigurationContext(config)
}

// ── One story card ──────────────────────────────────────────────────────────

/**
 * The body of [page], under its headline.
 *
 * Drawn to mirror the on-screen page: the same sentence, the same hero, the
 * same four runners-up, in the same order — and the same layout (big minutes
 * number, genre sticker pills, two-line hero titles). A card on screen fills
 * its height with weighted spacers and this cannot, since it has no measurement
 * pass to spend, so vertical positions are approximated. Somebody who sends a
 * card and somebody who saw it are looking at the same facts.
 */
private fun drawCard(
    canvas: Canvas,
    context: Context,
    type: Fonts,
    summary: ReplaySummary,
    page: ReplayStoryPage,
    covers: Map<String, Bitmap?>,
    top: Float,
): Float {
    return when (page) {
        ReplayStoryPage.INTRO ->
            drawCollage(canvas, summary, covers, top)
        ReplayStoryPage.MINUTES ->
            drawMinutes(canvas, context, type, summary, top)
        ReplayStoryPage.SONGS ->
            drawLeaderboard(canvas, context, type, summary.songRows(CARD_ROWS), covers, top, false, context.getString(R.string.top_songs).uppercase(context.resources.configuration.locales[0]))
        ReplayStoryPage.ARTISTS ->
            drawLeaderboard(canvas, context, type, summary.artistRows(CARD_ROWS), covers, top, true, context.getString(R.string.top_artists).uppercase(context.resources.configuration.locales[0]))
        ReplayStoryPage.ALBUMS ->
            drawLeaderboard(canvas, context, type, summary.albumRows(CARD_ROWS), covers, top, false, context.getString(R.string.top_albums).uppercase(context.resources.configuration.locales[0]))
        ReplayStoryPage.GENRES -> drawBigList(canvas, context, type, summary.genreRows(CARD_ROWS), top)
        ReplayStoryPage.HABITS -> drawHabits(canvas, context, type, summary, top)
        ReplayStoryPage.SUMMARY -> drawRecap(canvas, context, type, summary, top)
    }
}

/** The number one, large, with its runners-up under it. */
/** The number one, large, with its runners-up under it. Urban: hero in a
 * tilted white card, rank rows as tilted white cards (poster drawUrbanRow,
 * scaled up). Black text, pink rank #1. */

/** Pink sticker label for a saved story card (the screen's UrbLabel, in
 * canvas): pink, white text, -2 deg, overlapping the card's top edge. */
private fun drawSaveLabel(canvas: Canvas, type: Fonts, text: String, x: Float, top: Float): Float {
    // The screen's UrbLabel is 13sp text in a ~29dp pill — at the save's
    // scale that is a 30f font in a 68f pill, not the 40f pill this used
    // to draw. The font was already right; only the pill was small.
    val font = type.heading(30f, Color.WHITE).apply { letterSpacing = 0.06f }
    val w = font.measureText(text) + 56f
    val h = 68f
    canvas.save()
    canvas.rotate(-2f, x + w / 2f, top + h / 2f)
    canvas.drawRoundRect(RectF(x, top, x + w, top + h), 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = URB_PINK })
    canvas.drawRoundRect(RectF(x, top, x + w, top + h), 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 6f })
    canvas.drawText(text, x + 28f, top + 44f, font)
    canvas.restore()
    return top + h
}

/** Doodles in a saved card's empty margins (top + bottom), so the page is
 * not plain white around the centred headline + card. */
private fun drawSaveDoodles(canvas: Canvas, topMarginTop: Float, topMarginBottom: Float, bottomMarginTop: Float, bottomMarginBottom: Float) {
    val topH = topMarginBottom - topMarginTop
    val bottomH = bottomMarginBottom - bottomMarginTop
    if (topH > 60f) {
        val cy = (topMarginTop + topMarginBottom) / 2f
        val s = minOf(topH * 0.6f, 64f)
        drawStar(canvas, MARGIN + 40f, cy, s, URB_PINK, -12f)
        drawBolt(canvas, POSTER_W - MARGIN - 40f, cy, s * 1.2f, URB_BLUE, 10f)
    }
    if (bottomH > 60f) {
        val cy = (bottomMarginTop + bottomMarginBottom) / 2f
        val s = minOf(bottomH * 0.45f, 72f)
        drawBolt(canvas, MARGIN + 50f, cy, s * 1.2f, URB_YELLOW, -10f)
        drawStar(canvas, POSTER_W - MARGIN - 50f, cy, s, URB_BLUE, 14f)
        drawStar(canvas, POSTER_W / 2f, cy, s * 0.8f, URB_PINK, 8f)
    }
}

private fun drawLeaderboard(
    canvas: Canvas,
    context: Context,
    type: Fonts,
    rows: List<ReplayRow>,
    covers: Map<String, Bitmap?>,
    top: Float,
    circular: Boolean,
    label: String,
): Float {
    val lead = rows.firstOrNull() ?: return top
    // Hero: tilted white card, black border + hard shadow.
    val heroH = 400f
    val heroCell = RectF(MARGIN, top, POSTER_W - MARGIN, top + heroH)
    canvas.save()
    canvas.rotate(-1f, heroCell.centerX(), heroCell.centerY())
    val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
    canvas.drawRoundRect(RectF(heroCell.left + 11f, heroCell.top + 11f, heroCell.right + 11f, heroCell.bottom + 11f), 16f, 16f, shadow)
    canvas.drawRoundRect(heroCell, 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
    canvas.drawRoundRect(heroCell, 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 9f })
    val coverSize = 360f
    val coverX = heroCell.left + 24f
    val coverY = heroCell.top + (heroH - coverSize) / 2f
    drawArtwork(canvas, lead.artworkUrl?.let { covers[it] }, lead.title, coverX, coverY, coverSize, circular)
    val coverBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 9f }
    if (circular) {
        canvas.drawCircle(coverX + coverSize / 2f, coverY + coverSize / 2f, coverSize / 2f, coverBorder)
    } else {
        canvas.drawRect(RectF(coverX, coverY, coverX + coverSize, coverY + coverSize), coverBorder)
    }
    val textX = coverX + coverSize + 28f
    val textW = heroCell.right - 24f - textX
    // Hero title wraps to two lines (the screen wraps it too); a long title
    // like "A Little Piece of Heaven" no longer truncates to "A Little…".
    val title = type.heading(64f, Color.BLACK)
    var ty = heroCell.top + 104f
    wrapTwoLines(lead.title, title, textW).forEach { line ->
        canvas.drawText(line, textX, ty, title)
        ty += 78f
    }
    lead.subtitle?.let {
        val sub = type.body(38f, 0xFF666666.toInt())
        canvas.drawText(ellipsised(it, sub, textW), textX, ty + 10f, sub)
        ty += 58f
    }
    val stats = type.body(34f, 0xFF666666.toInt())
    canvas.drawText(
        "${formatListening(context, lead.ms)} · ${context.replayCount(lead.plays, R.plurals.replay_play_count)}",
        textX,
        ty + 10f,
        stats,
    )
    canvas.restore()
    // Section label on the hero's top-left corner, like the screen's
    // UrbLabel: pink, white text, -2 deg, overlapping the card edge.
    drawSaveLabel(canvas, type, label, heroCell.left + 20f, heroCell.top - 30f)

    // Rank rows 2-5 as tilted white cards.
    var rowY = top + heroH + 36f
    rows.drop(1).forEachIndexed { i, row ->
        val degrees = if (i % 2 == 0) -0.8f else 0.8f
        val rowH = 150f
        canvas.save()
        canvas.rotate(degrees, POSTER_W / 2f, rowY + rowH / 2f)
        val rShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
        canvas.drawRoundRect(RectF(MARGIN + 11f, rowY + 11f, POSTER_W - MARGIN + 11f, rowY + rowH + 11f), 16f, 16f, rShadow)
        canvas.drawRoundRect(RectF(MARGIN, rowY, POSTER_W - MARGIN, rowY + rowH), 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        canvas.drawRoundRect(RectF(MARGIN, rowY, POSTER_W - MARGIN, rowY + rowH), 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 9f })
        val rankPaint = type.heading(37f, if (row.rank == 1) URB_PINK else Color.BLACK)
        canvas.drawText(row.rank.toString(), MARGIN + 20f, rowY + 88f, rankPaint)
        val artSize = 120f
        val artX = MARGIN + 72f
        val artY = rowY + (rowH - artSize) / 2f
        drawArtwork(canvas, row.artworkUrl?.let { covers[it] }, row.title, artX, artY, artSize, circular)
        val artBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 6f }
        if (circular) {
            canvas.drawCircle(artX + artSize / 2f, artY + artSize / 2f, artSize / 2f, artBorder)
        } else {
            canvas.drawRect(RectF(artX, artY, artX + artSize, artY + artSize), artBorder)
        }
        val nameX = artX + artSize + 24f
        val stat = type.body(28f, 0xFF666666.toInt())
        val statWidth = stat.measureText(formatListening(context, row.ms))
        val name = type.body(42f, Color.BLACK, bold = true)
        canvas.drawText(ellipsised(row.title, name, POSTER_W - MARGIN - nameX - statWidth - 28f), nameX, rowY + 88f, name)
        stat.textAlign = Paint.Align.RIGHT
        canvas.drawText(formatListening(context, row.ms), POSTER_W - MARGIN - 16f, rowY + 88f, stat)
        canvas.restore()
        rowY += rowH + 16f
    }
    return rowY
}


/** The genre card: one word, big, then the rest as a ranked list. */
/** The genre card: one word, big, then the runners-up as scattered sticker
 * pills (name bold + time dim), like the screen's Genres page. Urban:
 * black lead word. */
private fun drawBigList(canvas: Canvas, context: Context, type: Fonts, rows: List<ReplayRow>, top: Float): Float {
    val lead = rows.firstOrNull() ?: return top
    // Section label above the lead word, like the screen's GENRES page.
    val labelBottom = drawSaveLabel(canvas, type, context.getString(R.string.top_genres).uppercase(context.resources.configuration.locales[0]), MARGIN, top)
    val contentTop = labelBottom + 24f
    val word = type.heading(140f, Color.BLACK)
    canvas.drawText(ellipsised(lead.title, word, CONTENT_W), MARGIN, contentTop + 120f, word)
    canvas.drawText(formatListening(context, lead.ms), MARGIN, contentTop + 186f, type.body(46f, 0xFF666666.toInt()))

    // Runners-up as scattered sticker pills, like the screen's Genres page:
    // name bold + time dim inside the pill, alternating left/right + tilt.
    val pillColors = listOf(URB_PINK to Color.WHITE, URB_YELLOW to Color.BLACK, URB_BLUE to Color.BLACK, Color.BLACK to Color.WHITE)
    val tilts = listOf(-2f, 2f, -1.5f, 2.5f)
    var y = contentTop + 300f
    rows.drop(1).forEachIndexed { i, row ->
        val (bg, fg) = pillColors[i % pillColors.size]
        val namePaint = type.body(44f, fg, bold = true)
        val dimFg = if (fg == Color.WHITE) 0xB3FFFFFF.toInt() else 0x99000000.toInt()
        val timePaint = type.body(44f, dimFg)
        val time = " · " + formatListening(context, row.ms)
        val width = namePaint.measureText(row.title) + timePaint.measureText(time) + 56f
        val h = 84f
        val x = if (i % 2 == 0) MARGIN else POSTER_W - MARGIN - width
        val degrees = tilts[i % tilts.size]
        canvas.save()
        canvas.rotate(degrees, x + width / 2f, y + h / 2f)
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
        canvas.drawRoundRect(RectF(x + 11f, y + 11f, x + width + 11f, y + h + 11f), 40f, 40f, shadow)
        canvas.drawRoundRect(RectF(x, y, x + width, y + h), 40f, 40f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg })
        canvas.drawRoundRect(RectF(x, y, x + width, y + h), 40f, 40f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 9f })
        canvas.drawText(row.title, x + 28f, y + 56f, namePaint)
        canvas.drawText(time, x + 28f + namePaint.measureText(row.title), y + 56f, timePaint)
        canvas.restore()
        y += h + 28f
    }
    return y
}


/** Habits: each stat in a tilted white card. Urban: black value, grey label. */
private fun drawHabits(canvas: Canvas, context: Context, type: Fonts, summary: ReplaySummary, top: Float): Float {
    var y = top + 40f
    var idx = 0
    fun stat(value: String, label: String) {
        val cardH = 190f
        val degrees = if (idx % 2 == 0) -1f else 1f
        idx++
        canvas.save()
        canvas.rotate(degrees, POSTER_W / 2f, y + cardH / 2f)
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
        canvas.drawRoundRect(RectF(MARGIN + 11f, y + 11f, POSTER_W - MARGIN + 11f, y + cardH + 11f), 16f, 16f, shadow)
        canvas.drawRoundRect(RectF(MARGIN, y, POSTER_W - MARGIN, y + cardH), 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        canvas.drawRoundRect(RectF(MARGIN, y, POSTER_W - MARGIN, y + cardH), 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 9f })
        canvas.drawText(value, MARGIN + 24f, y + 96f, type.heading(96f, Color.BLACK))
        canvas.drawText(label, MARGIN + 24f, y + 152f, type.body(40f, 0xFF666666.toInt()))
        canvas.restore()
        y += cardH + 20f
    }
    if (summary.distinctAlbums > 0) {
        stat(grouped(summary.distinctAlbums.toLong()), context.getString(R.string.different_albums))
    }
    summary.busiestDay?.let {
        stat(
            formatDay(context, it),
            context.getString(R.string.your_biggest_day, formatListening(context, summary.busiestDayMs)),
        )
    }
    summary.peakHour?.let {
        stat(formatHour(context, it), context.getString(R.string.when_you_listen_the_most))
    }
    return y
}


/** Summary: all lines in ONE tilted white card. Urban: black values, grey labels. */
private fun drawRecap(canvas: Canvas, context: Context, type: Fonts, summary: ReplaySummary, top: Float): Float {
    val lines = mutableListOf<Pair<String, String>>()
    lines += context.getString(R.string.minutes) to formatMinutes(summary.totalMs)
    summary.songs.firstOrNull()?.let { lines += context.getString(R.string.top_song) to it.song.title }
    summary.artists.firstOrNull()?.let { lines += context.getString(R.string.top_artist) to it.title }
    summary.albums.firstOrNull()?.let { lines += context.getString(R.string.top_album) to it.title }
    summary.genres.firstOrNull()?.let { lines += context.getString(R.string.top_genre) to it.title }
    val cardH = 40f + 84f + lines.size * 96f + 20f
    canvas.save()
    canvas.rotate(-0.7f, POSTER_W / 2f, top + 40f + cardH / 2f)
    val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
    canvas.drawRoundRect(RectF(MARGIN + 11f, top + 51f, POSTER_W - MARGIN + 11f, top + 40f + cardH + 11f), 16f, 16f, shadow)
    canvas.drawRoundRect(RectF(MARGIN, top + 40f, POSTER_W - MARGIN, top + 40f + cardH), 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
    canvas.drawRoundRect(RectF(MARGIN, top + 40f, POSTER_W - MARGIN, top + 40f + cardH), 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 9f })
    // "Wrapped 26" title row, like the screen's Recap card.
    val recapLabel = summary.localizedLabel(context)
    val recapTitle = if (recapLabel.length == 4 && recapLabel.all { it.isDigit() }) {
        "Wrapped ${recapLabel.takeLast(2)}"
    } else {
        "Wrapped · $recapLabel"
    }
    canvas.drawText(recapTitle, MARGIN + 24f, top + 40f + 68f, type.heading(56f, Color.BLACK))
    drawStar(canvas, POSTER_W - MARGIN - 44f, top + 40f + 44f, 50f, URB_PINK, 15f)
    var y = top + 40f + 84f + 78f
    lines.forEach { (label, value) ->
        canvas.drawText(label, MARGIN + 24f, y, type.body(42f, 0xFF666666.toInt()))
        val v = type.body(52f, Color.BLACK, bold = true)
        canvas.drawText(ellipsised(value, v, CONTENT_W - 320f), MARGIN + 320f, y, v)
        y += 96f
    }
    canvas.restore()
    return top + 40f + cardH
}


/** The scatter of covers the opening cards are built around. */
private fun drawCollage(
    canvas: Canvas,
    summary: ReplaySummary,
    covers: Map<String, Bitmap?>,
    top: Float,
): Float {
    val squares = summary.songs.mapNotNull { it.song.thumbnailUrl }.distinct().take(3)
    val faces = summary.artists.mapNotNull { it.artworkUrl }.distinct()
        .filterNot { it in squares }.take(3)
    // Fractions of the content box, so the pile keeps its shape at any size.
    // Positions + tilts mirror the screen's ArtworkCollage (squares -3/-9/+7,
    // circles -6/+5/-4); the save used to draw them straight, which read as
    // a grid, not a pile. Covers ~8% bigger than before.
    val squareAt = listOf(
        listOf(0.22f, 0.30f, 540f, -3f),
        listOf(0.02f, 0.06f, 280f, -9f),
        listOf(0.66f, 0.00f, 235f, 7f),
    )
    val faceAt = listOf(
        listOf(0.00f, 0.62f, 200f, -6f),
        listOf(0.72f, 0.32f, 240f, 5f),
        listOf(0.46f, 0.76f, 215f, -4f),
    )
    val height = 900f
    val border = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 9f }
    squares.forEachIndexed { index, url ->
        val (fx, fy, size, degrees) = squareAt[index]
        val x = MARGIN + CONTENT_W * fx
        val yy = top + height * fy
        canvas.save()
        canvas.rotate(degrees, x + size / 2f, yy + size / 2f)
        drawArtwork(canvas, covers[url], "", x, yy, size, false)
        canvas.drawRect(RectF(x, yy, x + size, yy + size), border)
        canvas.restore()
    }
    faces.forEachIndexed { index, url ->
        val (fx, fy, size, degrees) = faceAt[index]
        val x = MARGIN + CONTENT_W * fx
        val yy = top + height * fy
        canvas.save()
        canvas.rotate(degrees, x + size / 2f, yy + size / 2f)
        drawArtwork(canvas, covers[url], "", x, yy, size, true)
        canvas.drawCircle(x + size / 2f, yy + size / 2f, size / 2f, border)
        canvas.restore()
    }
    // The collage's own doodles, like the screen's (pink star top-right,
    // blue bolt bottom-left, yellow star bottom-right).
    drawStar(canvas, MARGIN + CONTENT_W * 0.88f, top + height * 0.05f, 56f, URB_PINK, -12f)
    drawBolt(canvas, MARGIN + CONTENT_W * 0.10f, top + height * 0.88f, 48f, URB_BLUE, 10f)
    drawStar(canvas, MARGIN + CONTENT_W * 0.86f, top + height * 0.82f, 48f, URB_YELLOW, 15f)
    return top + height
}

/** Minutes: the big number, like the screen — not the collage. The screen
 * page dropped its collage for the 96sp number; the save kept drawing the
 * collage, so screenshot and save told two different stories. */
private fun drawMinutes(canvas: Canvas, context: Context, type: Fonts, summary: ReplaySummary, top: Float): Float {
    // Big number with a pink hard shadow, like the screen's 96sp W900.
    val number = formatMinutes(summary.totalMs) + "'"
    val numY = top + 560f
    canvas.drawText(number, MARGIN + 7f, numY + 7f, type.heading(225f, URB_PINK))
    canvas.drawText(number, MARGIN, numY, type.heading(225f, Color.BLACK))
    val label = context.getString(R.string.minutes_listened).uppercase(context.resources.configuration.locales[0]) + "."
    canvas.drawText(label, MARGIN, top + 640f, type.body(38f, Color.BLACK, bold = true))
    val counts = buildString {
        append(context.resources.getQuantityString(R.plurals.replay_play_count, summary.totalPlays, grouped(summary.totalPlays.toLong())))
        append(" · ")
        append(context.resources.getQuantityString(R.plurals.replay_song_count, summary.distinctSongs, grouped(summary.distinctSongs.toLong())))
        append(" · ")
        append(context.resources.getQuantityString(R.plurals.replay_artist_count, summary.distinctArtists, grouped(summary.distinctArtists.toLong())))
    }
    canvas.drawText(counts, MARGIN, top + 710f, type.body(34f, 0xBF000000.toInt(), bold = true))
    // Bottom sentence, same construction as the screen's Minutes page.
    val sentence = buildString {
        if (summary.hours >= 1) {
            append(context.getString(R.string.replay_hours_across, grouped(summary.hours)))
            append(", ")
        } else {
            append(context.getString(R.string.replay_across))
            append(" ")
        }
        append(context.resources.getQuantityString(R.plurals.replay_play_count, summary.totalPlays, grouped(summary.totalPlays.toLong())))
        if (summary.peakHour != null) {
            append(context.getString(R.string.replay_mostly_around, formatHour(context, summary.peakHour!!)))
        } else {
            append(".")
        }
    }
    canvas.drawText(sentence, MARGIN, top + 1080f, type.body(36f, 0x9E000000.toInt()))
    return top + 1120f
}

// ── Background ──────────────────────────────────────────────────────────────

/**
 * The mesh, by hand.
 *
 * Four wide radial gradients off the leading sleeve's own colours, laid over a
 * dark base and then flattened under a vertical scrim — the same recipe the
 * player's backdrop uses, at a size where the radii can simply be written down
 * instead of derived from a layout.
 *
 * [height] is the canvas it is being drawn on: the poster passes the full
 * frame, a card that grows with its own contents passes whatever it turned out
 * to be. The anchors are fractions of it, so a short card gets the same
 * composition squeezed into its rows rather than the bottom half of a poster
 * left blank.
 */
/**
 * Bento background: deep purple + three fixed dopamine blobs (pink top-left,
 * blue right, green bottom). Fixed colours, not palette-derived — the bento
 * look is the same whatever the top artwork is. Per-page cards still call
 * this with a lead bitmap; the blobs are the same for them too, so a single
 * card stays recognisably part of the same poster.
 */
/**
 * TEGESS x Outlandish background: magenta page, black rounded frame.
 * The frame holds every cell; the page magenta shows as the border around it.
 * Per-page cards keep this backdrop too (same frame), so a single card stays
 * recognisably part of the same poster.
 */
/**
 * Backdrop. `light = true` (whole-Replay poster): white page + checkerboard
 * border, Urban Stickerbomb. `light = false` (per-page story cards): the
 * TEGESS magenta page + black frame they were drawn for — unchanged.
 */
internal fun drawBackdrop(
    canvas: Canvas,
    lead: Bitmap?,
    hue: Float,
    height: Float = POSTER_H.toFloat(),
    light: Boolean = false,
    save: Boolean = false,
) {
    if (light) {
        canvas.drawColor(Color.WHITE)
        // Checkerboard, 20px squares, 4 rows at the top and 4 at the bottom
        // only — no left/right border. Only the black squares are drawn;
        // the white ones are the page showing through.
        val check = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
        val cols = kotlin.math.ceil(POSTER_W / URB_CHECK).toInt()
        val rows = URB_CHECK_ROWS
        for (i in 0 until cols) {
            for (j in 0 until rows) {
                if ((i + j) % 2 == 0) {
                    // Top band.
                    canvas.drawRect(
                        i * URB_CHECK, j * URB_CHECK,
                        minOf((i + 1) * URB_CHECK, POSTER_W.toFloat()),
                        minOf((j + 1) * URB_CHECK, POSTER_H.toFloat()), check,
                    )
                    // Bottom band (same parity, so the pattern reads as one).
                    val by = POSTER_H - rows * URB_CHECK + j * URB_CHECK
                    canvas.drawRect(
                        i * URB_CHECK, by,
                        minOf((i + 1) * URB_CHECK, POSTER_W.toFloat()),
                        minOf(by + URB_CHECK, POSTER_H.toFloat()), check,
                    )
                }
            }
        }
        if (save) {
            // Save mirror: the screen's dots only — faint 5% black, 44px
            // step — and no grid lines. The poster's grid + #CCC dots read
            // much louder than the screen's dots.
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x0D000000.toInt() }
            var dx = 22f
            while (dx < POSTER_W) {
                var dy = 22f
                while (dy < POSTER_H - 64f) {
                    canvas.drawCircle(dx, dy, 2.8f, dotPaint)
                    dy += 44f
                }
                dx += 44f
            }
            return
        }
        // White texture so the page is not plain white: faint grid +
        // halftone dots, drawn behind the content (cards cover them).
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE0E0E0.toInt(); strokeWidth = 1f
        }
        var gx = 0f
        while (gx <= POSTER_W) {
            canvas.drawLine(gx, 0f, gx, POSTER_H.toFloat(), gridPaint)
            gx += 80f
        }
        var gy = 0f
        while (gy <= POSTER_H) {
            canvas.drawLine(0f, gy, POSTER_W.toFloat(), gy, gridPaint)
            gy += 80f
        }
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFCCCCCC.toInt() }
        var dx = 12f
        while (dx < POSTER_W) {
            var dy = 92f
            while (dy < POSTER_H - 64f) {
                canvas.drawCircle(dx, dy, 2.5f, dotPaint)
                dy += 24f
            }
            dx += 24f
        }
        // Gap doodles live in render now (drawn after the sections, on
        // top, at the v8 gap centres) — not here, where the cards bury them.
        return
    }
    canvas.drawColor(OUT_MAGENTA)
    val frame = RectF(FRAME_X, FRAME_X, POSTER_W - FRAME_X, height - FRAME_X)
    canvas.drawRoundRect(frame, FRAME_R, FRAME_R, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK })
}




/**
 * Four colours off the sleeve, saturated and held to a mid lightness so any
 * artwork yields a rich backdrop rather than a muddy or a blown-out one — the
 * same treatment `MeshGradient` gives its own palette, restated here because
 * this runs nowhere near a composition.
 */
internal fun paletteOf(bitmap: Bitmap?): List<Int> {
    val fallback = listOf(0xFF3A1C71.toInt(), 0xFFD76D77.toInt(), 0xFF2B5876.toInt(), 0xFFFFAF7B.toInt())
    val source = bitmap ?: return fallback
    val swatches = runCatching {
        Palette.from(source).maximumColorCount(24).generate().swatches
            .sortedByDescending { it.population }
            .map { it.rgb }
    }.getOrNull().orEmpty()
    if (swatches.isEmpty()) return fallback
    return (swatches + fallback).take(4).map(::tuned)
}

/** [color] turned [degrees] around the wheel, tone untouched — see [storyHue]. */
private fun rotated(color: Int, degrees: Float): Int {
    if (degrees == 0f) return color
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color, hsl)
    hsl[0] = (hsl[0] + degrees) % 360f
    return ColorUtils.HSLToColor(hsl)
}

private fun tuned(color: Int): Int {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color, hsl)
    hsl[1] = (hsl[1] * 1.35f).coerceAtMost(1f)
    hsl[2] = hsl[2].coerceIn(0.28f, 0.58f)
    return ColorUtils.HSLToColor(hsl)
}

private fun dimmed(color: Int): Int {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color, hsl)
    hsl[2] = 0.10f
    return ColorUtils.HSLToColor(hsl)
}

// ── Bands ───────────────────────────────────────────────────────────────────

/**
 * The slim header a saved story card carries: "Wrapped 26" (or
 * "Wrapped · <label>") on the left, the Noevx mark + word on the right —
 * the StoryChrome row from the screen, without the close button or the
 * progress segments. The full poster header (kicker + big title + pills)
 * does not belong on a single card.
 * Returns the y the headline starts at.
 */
private fun drawSaveHeader(
    canvas: Canvas,
    context: Context,
    type: Fonts,
    summary: ReplaySummary,
): Float {
    val label = summary.localizedLabel(context)
    val title = if (label.length == 4 && label.all { it.isDigit() }) {
        "Wrapped ${label.takeLast(2)}"
    } else {
        "Wrapped · $label"
    }
    // Header pills (user's call): "Wrapped · <label>" in a pink pill with
    // a black outline, logo + "Noevx" in a black pill — like the other
    // sticker pills, not plain text.
    val baseline = 140f
    val pillH = 56f
    val pillTop = baseline - 42f
    val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
    val titlePaint = type.body(38f, Color.WHITE, bold = true)
    val titleW = titlePaint.measureText(title)
    val pillW = titleW + 56f
    canvas.drawRoundRect(RectF(MARGIN + 4f, pillTop + 4f, MARGIN + pillW + 4f, pillTop + pillH + 4f), pillH / 2f, pillH / 2f, shadow)
    canvas.drawRoundRect(RectF(MARGIN, pillTop, MARGIN + pillW, pillTop + pillH), pillH / 2f, pillH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = URB_PINK })
    canvas.drawRoundRect(RectF(MARGIN, pillTop, MARGIN + pillW, pillTop + pillH), pillH / 2f, pillH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 6f })
    canvas.drawText(title, MARGIN + 28f, baseline, titlePaint)
    // Black pill: logo (white) + "Noevx" (white). The logo is the screen's
    // story-header size (18x16dp), not the poster's 62x54 — at poster size
    // it filled the pill and read as sitting low.
    val logoW = 42f
    val logoH = 37f
    val noevxPaint = type.body(38f, Color.WHITE, bold = true)
    val noevxW = noevxPaint.measureText("Noevx")
    val blackW = 28f + logoW + 12f + noevxW + 28f
    val blackX = POSTER_W - MARGIN - blackW
    canvas.drawRoundRect(RectF(blackX + 4f, pillTop + 4f, blackX + blackW + 4f, pillTop + pillH + 4f), pillH / 2f, pillH / 2f, shadow)
    canvas.drawRoundRect(RectF(blackX, pillTop, blackX + blackW, pillTop + pillH), pillH / 2f, pillH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK })
    drawLogo(canvas, context, blackX + 28f + logoW, baseline, noevxPaint, tint = Color.WHITE, logoW = logoW, logoH = logoH)
    canvas.drawText("Noevx", blackX + 28f + logoW + 12f, baseline, noevxPaint)
    return 184f
}

/**
 * Urban header: kicker line, "Wrapped 26" huge + tilted -1 deg ("26" pink
 * with a black outline), then three pills (holder / member-since / plays).
 * The title auto-fits (88->76->64->56) for long period labels, and the
 * kicker is the season line only for the yearly poster.
 * Returns the hero top (321f).
 */
private fun drawHeader(
    canvas: Canvas,
    context: Context,
    type: Fonts,
    summary: ReplaySummary,
    holder: String,
    memberSince: String?,
): Float {
    val label = summary.localizedLabel(context)
    val year2 = if (label.length == 4 && label.all { it.isDigit() }) label.takeLast(2) else label
    // Kicker: "SPRING / SUMMER 26" for the yearly poster; other periods
    // use their own label ("SEPANJANG WAKTU", "NOVEMBER 2026", ...).
    val kickText = if (summary.period == ReplayPeriod.THIS_YEAR) "SPRING / SUMMER $year2" else label.uppercase(Locale.ROOT)
    val kickPaint = type.label(22f, Color.BLACK, tracking = 0.18f)
    val noevxPaint = type.label(22f, Color.WHITE, tracking = 0.18f)
    // Logo glyph (white) inside the black NOEVX pill, left of the text.
    val logoSize = 26f
    val noevxW = logoSize + 8f + noevxPaint.measureText("NOEVX") + 28f
    val totalW = kickPaint.measureText(kickText) + 16f + noevxW
    var kx = (POSTER_W - totalW) / 2f
    canvas.drawText(kickText, kx, 134f, kickPaint)
    kx += kickPaint.measureText(kickText) + 16f
    val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
    canvas.drawRoundRect(RectF(kx, 134f - 30f, kx + noevxW, 134f + 8f), 8f, 8f, pillPaint)
    val logoDrawable = runCatching {
        ResourcesCompat.getDrawable(context.resources, R.drawable.ic_logo, null)
    }.getOrNull()
    if (logoDrawable != null) {
        logoDrawable.setTint(Color.WHITE)
        val logoTop = 134f - 30f + (38f - logoSize) / 2f
        logoDrawable.setBounds(
            (kx + 14f).toInt(), logoTop.toInt(),
            (kx + 14f + logoSize).toInt(), (logoTop + logoSize).toInt(),
        )
        logoDrawable.draw(canvas)
    }
    canvas.drawText("NOEVX", kx + 14f + logoSize + 8f, 134f, noevxPaint)

    // Title, tilted -1 deg around its centre. "Wrapped" black, year pink
    // with a black outline (stroke pass, then fill pass on top).
    val title = "Wrapped $year2"
    // Auto-fit: long labels ("Sepanjang waktu", "November 2026") overflow
    // at 88px, so step the size down until the whole title fits the
    // content width (same idea as the adaptive genre pills).
    val titleSize = listOf(88f, 76f, 64f, 56f).firstOrNull { size ->
        type.heading(size, Color.BLACK).apply { letterSpacing = -0.01f }.measureText(title) <= UW
    } ?: 56f
    val titlePaint = type.heading(titleSize, Color.BLACK).apply { letterSpacing = -0.01f }
    val prefix = "Wrapped "
    val prefixW = titlePaint.measureText(prefix)
    val titleW = titlePaint.measureText(title)
    val tx = (POSTER_W - titleW) / 2f
    canvas.save()
    canvas.rotate(-1f, POSTER_W / 2f, 240f)
    canvas.drawText(prefix, tx, 240f, titlePaint)
    val outline = type.heading(titleSize, Color.BLACK).apply {
        letterSpacing = -0.01f
        style = Paint.Style.STROKE
        strokeWidth = titleSize * 5f / 88f
        strokeJoin = Paint.Join.ROUND
    }
    canvas.drawText(year2, tx + prefixW, 240f, outline)
    canvas.drawText(year2, tx + prefixW, 240f, type.heading(titleSize, URB_PINK).apply { letterSpacing = -0.01f })
    canvas.restore()

    // Three pills, centred: holder (yellow) / member-since (white) / plays (blue).
    val plays = context.replayCount(summary.totalPlays, R.plurals.replay_play_count)
    val pillTexts = listOf(
        holder.ifBlank { context.getString(R.string.default_replay_holder) }.uppercase(Locale.ROOT) to URB_YELLOW,
        (memberSince?.let { context.getString(R.string.member_since_value, it) } ?: "").uppercase(Locale.ROOT) to Color.WHITE,
        plays.uppercase(Locale.ROOT) to URB_BLUE,
    ).filter { it.first.isNotBlank() }
    val pillFont = type.body(22f, Color.BLACK, bold = true)
    val widths = pillTexts.map { pillFont.measureText(it.first) + 28f }
    val gap = 12f
    val pillsW = widths.sum() + gap * (pillTexts.size - 1)
    var px = (POSTER_W - pillsW) / 2f
    val py = 268f
    pillTexts.forEachIndexed { i, (text, bg) ->
        val w = widths[i]
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
        canvas.drawRoundRect(RectF(px + 2f, py + 2f, px + w + 2f, py + 40f + 2f), 8f, 8f, shadowPaint)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 2.5f
        }
        canvas.drawRoundRect(RectF(px, py, px + w, py + 40f), 8f, 8f, bgPaint)
        canvas.drawRoundRect(RectF(px, py, px + w, py + 40f), 8f, 8f, borderPaint)
        // All three texts straight: the middle pill used to rotate its text
        // -2 deg while the pill stayed straight, which read as a mistake.
        canvas.drawText(text, px + 14f, py + 28f, pillFont)
        px += w + gap
    }
    return 328f
}




/**
 * Bento hero cell (pink, full width): the minutes huge, the label, the
 * counts, and the #1 song as a dark chip inside the cell.
 * Layout: y=250..570 (height 320).
 */
// ── Urban doodles ───────────────────────────────────────────────────────
// Every doodle rotates around its own centre via save/rotate/restore, so a
// tilt is one number. All of them are drawn with Paths/rects — no emoji, no
// image assets — so they render identically on every device.

private fun drawBolt(canvas: Canvas, cx: Float, cy: Float, size: Float, color: Int, degrees: Float) {
    // Lightning bolt, 40x60 box scaled to `size` (height).
    val s = size / 60f
    val xs = floatArrayOf(24f, 4f, 16f, 10f, 36f, 22f)
    val ys = floatArrayOf(0f, 34f, 34f, 60f, 24f, 24f)
    val path = Path()
    for (i in xs.indices) {
        val x = cx + (xs[i] - 20f) * s
        val y = cy + (ys[i] - 30f) * s
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    canvas.save()
    canvas.rotate(degrees, cx, cy)
    canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 2.5f; strokeJoin = Paint.Join.ROUND
    })
    canvas.restore()
}

private fun drawSprayCan(canvas: Canvas, cx: Float, cy: Float, size: Float, degrees: Float) {
    // Spray can, ~52x62 box scaled to `size` (height). Pink body, white cap
    // + label, blue + yellow spray dots.
    val s = size / 62f
    canvas.save()
    canvas.rotate(degrees, cx, cy)
    canvas.translate(cx - 26f * s, cy - 31f * s)
    canvas.scale(s, s)
    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 2.5f
    }
    val pink = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = URB_PINK_LIGHT }
    val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    val blue = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = URB_BLUE }
    val yellow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = URB_YELLOW }
    canvas.drawRoundRect(RectF(14f, 18f, 38f, 58f), 4f, 4f, pink)
    canvas.drawRoundRect(RectF(14f, 18f, 38f, 58f), 4f, 4f, stroke)
    canvas.drawRect(RectF(20f, 8f, 32f, 18f), white)
    canvas.drawRect(RectF(20f, 8f, 32f, 18f), stroke)
    canvas.drawRect(RectF(17f, 30f, 35f, 42f), white)
    canvas.drawRect(RectF(17f, 30f, 35f, 42f), stroke)
    canvas.drawCircle(44f, 14f, 4f, blue)
    canvas.drawCircle(8f, 22f, 3f, yellow)
    canvas.restore()
}

private fun drawSkull(canvas: Canvas, cx: Float, cy: Float, size: Float, degrees: Float) {
    // Simple skull: white head + jaw, black eyes + nose.
    canvas.save()
    canvas.rotate(degrees, cx, cy)
    val r = size / 2f
    val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    val black = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 2.5f
    }
    canvas.drawCircle(cx, cy - r * 0.15f, r * 0.85f, white)
    canvas.drawCircle(cx, cy - r * 0.15f, r * 0.85f, stroke)
    canvas.drawRoundRect(RectF(cx - r * 0.45f, cy + r * 0.35f, cx + r * 0.45f, cy + r * 0.95f), 4f, 4f, white)
    canvas.drawRoundRect(RectF(cx - r * 0.45f, cy + r * 0.35f, cx + r * 0.45f, cy + r * 0.95f), 4f, 4f, stroke)
    canvas.drawCircle(cx - r * 0.32f, cy - r * 0.15f, r * 0.2f, black)
    canvas.drawCircle(cx + r * 0.32f, cy - r * 0.15f, r * 0.2f, black)
    val nose = Path().apply {
        moveTo(cx, cy + r * 0.15f); lineTo(cx - r * 0.14f, cy + r * 0.4f); lineTo(cx + r * 0.14f, cy + r * 0.4f); close()
    }
    canvas.drawPath(nose, black)
    canvas.restore()
}

private fun drawFlower(canvas: Canvas, cx: Float, cy: Float, size: Float, petalColor: Int, centerColor: Int, degrees: Float) {
    canvas.save()
    canvas.rotate(degrees, cx, cy)
    val r = size / 2f
    val petal = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = petalColor }
    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 2f
    }
    val center = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = centerColor }
    listOf(0f to -r * 0.5f, r * 0.5f to 0f, 0f to r * 0.5f, -r * 0.5f to 0f).forEach { (dx, dy) ->
        canvas.drawCircle(cx + dx, cy + dy, r * 0.38f, petal)
        canvas.drawCircle(cx + dx, cy + dy, r * 0.38f, stroke)
    }
    canvas.drawCircle(cx, cy, r * 0.32f, center)
    canvas.drawCircle(cx, cy, r * 0.32f, stroke)
    canvas.restore()
}

private fun drawStar(canvas: Canvas, cx: Float, cy: Float, size: Float, color: Int, degrees: Float) {
    val path = Path()
    val r = size / 2f
    for (i in 0 until 10) {
        val angle = Math.toRadians(-90.0 + i * 36.0)
        val rad = if (i % 2 == 0) r else r * 0.45f
        val x = cx + (rad * kotlin.math.cos(angle)).toFloat()
        val y = cy + (rad * kotlin.math.sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    canvas.save()
    canvas.rotate(degrees, cx, cy)
    canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 2f; strokeJoin = Paint.Join.ROUND
    })
    canvas.restore()
}

/**
 * Spiky starburst rank badge ("#1", "#2", "#3"): 12 spikes, yellow fill,
 * black stroke, black bold text centred. Drawn centred on a card corner
 * so it sticks out ("menjorok") past the card edge, sticker style.
 */
private fun drawStarburst(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    size: Float,
    text: String,
    degrees: Float,
    type: Fonts,
) {
    val path = Path()
    val r = size / 2f
    for (i in 0 until 24) {
        val angle = Math.toRadians(-90.0 + i * 15.0)
        val rad = if (i % 2 == 0) r else r * 0.62f
        val x = cx + (rad * kotlin.math.cos(angle)).toFloat()
        val y = cy + (rad * kotlin.math.sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    canvas.save()
    canvas.rotate(degrees, cx, cy)
    canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = URB_YELLOW })
    canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 3f; strokeJoin = Paint.Join.ROUND
    })
    val font = type.body(26f, Color.BLACK, bold = true)
    val tw = font.measureText(text)
    canvas.drawText(text, cx - tw / 2f, cy + 9f, font)
    canvas.restore()
}

private fun drawSmiley(canvas: Canvas, cx: Float, cy: Float, size: Float, degrees: Float) {
    canvas.save()
    canvas.rotate(degrees, cx, cy)
    val r = size / 2f
    val yellow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = URB_YELLOW }
    val black = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 2.5f
    }
    canvas.drawCircle(cx, cy, r, yellow)
    canvas.drawCircle(cx, cy, r, stroke)
    canvas.drawCircle(cx - r * 0.35f, cy - r * 0.25f, r * 0.12f, black)
    canvas.drawCircle(cx + r * 0.35f, cy - r * 0.25f, r * 0.12f, black)
    val smile = Path().apply {
        moveTo(cx - r * 0.5f, cy + r * 0.1f)
        quadTo(cx, cy + r * 0.65f, cx + r * 0.5f, cy + r * 0.1f)
    }
    val smilePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 3f; strokeCap = Paint.Cap.ROUND
    }
    canvas.drawPath(smile, smilePaint)
    canvas.restore()
}

private fun drawSticker(canvas: Canvas, text: String, cx: Float, cy: Float, bgColor: Int, textColor: Int, textSize: Float, degrees: Float, type: Fonts) {
    val font = type.heading(textSize, textColor)
    val w = font.measureText(text) + 24f
    val h = textSize + 14f
    canvas.save()
    canvas.rotate(degrees, cx, cy)
    val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
    canvas.drawRoundRect(RectF(cx - w / 2f + 3f, cy - h / 2f + 3f, cx + w / 2f + 3f, cy + h / 2f + 3f), 6f, 6f, shadow)
    canvas.drawRoundRect(RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f), 6f, 6f,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor })
    canvas.drawRoundRect(RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f), 6f, 6f,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 2f })
    canvas.drawText(text, cx - (w - 24f) / 2f, cy + textSize / 2f - 2f, font)
    canvas.restore()
}

private fun drawOneWay(canvas: Canvas, cx: Float, cy: Float, degrees: Float, type: Fonts) {
    val font = type.body(20f, Color.BLACK, bold = true)
    val text = "ONE WAY →"
    val w = font.measureText(text) + 20f
    val h = 34f
    canvas.save()
    canvas.rotate(degrees, cx, cy)
    val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
    canvas.drawRect(RectF(cx - w / 2f + 2f, cy - h / 2f + 2f, cx + w / 2f + 2f, cy + h / 2f + 2f), shadow)
    canvas.drawRect(RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f),
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
    canvas.drawRect(RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f),
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 2f })
    canvas.drawText(text, cx - (w - 20f) / 2f, cy + 7f, font)
    canvas.restore()
}

/** Draw [bitmap] centre-cropped into [dest], in grayscale (saturation 0). */
private fun drawGrayscaleCover(canvas: Canvas, bitmap: Bitmap?, dest: RectF) {
    if (bitmap == null) return
    val gray = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
    }
    val destAspect = dest.width() / dest.height()
    val bmpAspect = bitmap.width.toFloat() / bitmap.height.toFloat()
    // drawBitmap's source rect is an int Rect; the dest may stay a RectF.
    val src: Rect = if (bmpAspect > destAspect) {
        val w = bitmap.height * destAspect
        Rect(((bitmap.width - w) / 2f).toInt(), 0, ((bitmap.width + w) / 2f).toInt(), bitmap.height)
    } else {
        val h = bitmap.width / destAspect
        Rect(0, ((bitmap.height - h) / 2f).toInt(), bitmap.width, ((bitmap.height + h) / 2f).toInt())
    }
    canvas.drawBitmap(bitmap, src, dest, gray)
}

/** Draw one count ("15 putaran"): the number in [numFont], the rest in [font]. Returns the end x. */
private fun drawCountPart(canvas: Canvas, text: String, font: Paint, numFont: Paint, x: Float, y: Float): Float {
    val space = text.indexOf(' ')
    val num = if (space > 0) text.substring(0, space) else text
    val rest = if (space > 0) text.substring(space) else ""
    canvas.drawText(num, x, y, numFont)
    var nx = x + numFont.measureText(num)
    canvas.drawText(rest, nx, y, font)
    return nx + font.measureText(rest)
}

/**
 * Outlandish feature cell (212..572, height 360): purple→magenta→blue
 * gradient, green blob top-right, halftone dots, "48'" huge + "MENIT
 * DIDENGARKAN." in tight all-caps + counts + #1 song chip.
 */
/**
 * Urban hero (265..625, height 360, tilted +0.6 deg): black cell, the top
 * artist's artwork in grayscale as the photo, 10 doodles, "81'" huge white
 * with a pink shadow, "MENIT DIDENGARKAN.", counts with yellow numbers.
 */
private fun drawTotals(
    canvas: Canvas,
    context: Context,
    type: Fonts,
    summary: ReplaySummary,
    top: Float,
    songs: List<ReplayRow>,
    artists: List<ReplayRow>,
    covers: Map<String, Bitmap?>,
): Float {
    val h = HERO_H
    val cell = RectF(UX, top, UX + UW, top + h)
    canvas.save()
    canvas.rotate(0.6f, cell.centerX(), cell.centerY())
    // Black cell + hard pink shadow.
    val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = URB_PINK }
    canvas.drawRect(RectF(cell.left + 5f, cell.top + 5f, cell.right + 5f, cell.bottom + 5f), shadow)
    canvas.drawRect(cell, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK })
    canvas.drawRect(cell, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 3f
    })
    // Clip the photo + gradient to the cell.
    canvas.save()
    canvas.clipRect(cell)
    val topArtist = artists.firstOrNull()
    val art = topArtist?.artworkUrl?.let { covers[it] }
    if (art != null) {
        drawGrayscaleCover(canvas, art, cell)
    } else {
        val fallback = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.RadialGradient(
                cell.left + cell.width() * 0.6f, cell.top + cell.height() * 0.25f, cell.width() * 0.7f,
                intArrayOf(0xFF555555.toInt(), 0xFF222222.toInt(), 0xFF000000.toInt()),
                floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(cell, fallback)
        fallback.shader = null
    }
    // Bottom gradient so the type stays readable.
    val shade = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = android.graphics.LinearGradient(
            0f, cell.top + cell.height() * 0.4f, 0f, cell.bottom,
            intArrayOf(0x00000000, 0xEB000000.toInt()),
            floatArrayOf(0f, 1f), Shader.TileMode.CLAMP,
        )
    }
    canvas.drawRect(cell.left, cell.top + cell.height() * 0.4f, cell.right, cell.bottom, shade)
    shade.shader = null
    canvas.restore()

    // 10 doodles (positions mirror the HTML preview; all inside the cell).
    drawBolt(canvas, cell.left + 40f, cell.top + 44f, 64f, URB_YELLOW, -14f)
    drawSprayCan(canvas, cell.right - 44f, cell.top + 42f, 62f, 10f)
    drawSticker(canvas, "DREAM", cell.right - 70f, cell.top + 128f, URB_PINK_LIGHT, Color.BLACK, 26f, 6f, type)
    drawSkull(canvas, cell.right - 52f, cell.top + 200f, 40f, -8f)
    drawFlower(canvas, cell.left + 140f, cell.top + 56f, 44f, URB_YELLOW, URB_PINK, 12f)
    drawOneWay(canvas, cell.right - 70f, cell.top + 246f, -3f, type)
    drawBolt(canvas, cell.right - 60f, cell.top + 400f, 44f, URB_BLUE, 18f)
    drawSmiley(canvas, cell.right - 54f, cell.top + 352f, 44f, 12f)
    drawStar(canvas, cell.right - 300f, cell.top + 60f, 40f, URB_PINK, 20f)
    drawSticker(canvas, "YOUNG!", cell.left + 60f, cell.top + 150f, URB_YELLOW, Color.BLACK, 20f, -6f, type)

    // Protruding doodles (user's idea): centred on the hero edge so they
    // stick out ("menjorok") past it, sticker style. Spread along the
    // edges — the corners bunched them into pairs with the stickers just
    // inside the photo while the middle of each edge sat empty.
    drawStar(canvas, cell.left, cell.top + h / 2f, 48f, URB_YELLOW, -12f)
    drawBolt(canvas, cell.right, cell.top + h / 2f, 64f, URB_YELLOW, 14f)
    drawStar(canvas, POSTER_W / 2f, cell.bottom, 44f, URB_BLUE, 18f)

    // "81'" huge white with a pink shadow, then "MENIT DIDENGARKAN.".
    // v8: hero 460->560 — the number/label/counts shift down 100 so the
    // text block keeps its 40px margin above the hero bottom.
    val numX = UX + 20f
    val numY = top + 430f
    val numPaint = type.heading(140f, Color.WHITE).apply { letterSpacing = -0.02f }
    val numShadow = type.heading(140f, URB_PINK).apply { letterSpacing = -0.02f }
    canvas.drawText(formatMinutes(summary.totalMs) + "'", numX + 5f, numY + 5f, numShadow)
    canvas.drawText(formatMinutes(summary.totalMs) + "'", numX, numY, numPaint)
    val heroLabel = context.getString(R.string.minutes_listened).uppercase(context.resources.configuration.locales[0]) + "."
    canvas.drawText(heroLabel, numX, top + 478f, type.heading(34f, Color.WHITE).apply { letterSpacing = -0.01f })
    // Counts: numbers yellow, words white.
    val countFont = type.body(24f, Color.WHITE, bold = true)
    val numFont = type.body(24f, URB_YELLOW, bold = true)
    val cy = top + 510f
    var cx = numX
    cx = drawCountPart(canvas, context.replayCount(summary.totalPlays, R.plurals.replay_play_count), countFont, numFont, cx, cy)
    canvas.drawText(" · ", cx, cy, countFont)
    cx += countFont.measureText(" · ")
    cx = drawCountPart(canvas, context.replayCount(summary.distinctSongs, R.plurals.replay_song_count), countFont, numFont, cx, cy)
    canvas.drawText(" · ", cx, cy, countFont)
    cx += countFont.measureText(" · ")
    drawCountPart(canvas, context.replayCount(summary.distinctArtists, R.plurals.replay_artist_count), countFont, numFont, cx, cy)
    canvas.restore()
    return top + h
}




/**
 * The two charts side by side.
 *
 * Songs on the left because that is what people go looking for first, and
 * artists on the right as circles — the one distinction that needs no heading,
 * since every music app on the device makes it.
 */
/**
 * Bento main row (y 594..1274, height 680).
 * Left column (456 wide): Artist #1 yellow cell (280) + Artists green cell (384).
 * Right column (456 wide): Songs white cell (680).
 */
/**
 * Two black list cells (590..1130, height 540): Songs left, Artists right.
 * Black #161616, white type, green section labels, rank 1 in magenta.
 */
/**
 * Urban lists, stacked full-width: "LAGU TERATAS" (pink label, -2 deg) with
 * 5 white row cards, then "ARTIS TERATAS" (blue label, +1.5 deg) with 5.
 * Rows tilt alternately (-0.8 / +0.8 deg). Rank 1 pink, the rest black.
 * Returns the y after the last artist row.
 */
private fun drawColumns(
    canvas: Canvas,
    context: Context,
    type: Fonts,
    songs: List<ReplayRow>,
    artists: List<ReplayRow>,
    covers: Map<String, Bitmap?>,
    top: Float,
): Float {
    // Side by side: songs left, artists right. Each column is
    // (UW - 20) / 2 = 486 wide, 5 rows each.
    val colW = (UW - 20f) / 2f
    val colGap = 20f
    var y = top
    val songsLabelBottom = drawSectionLabel(canvas, type, context.getString(R.string.top_songs).uppercase(context.resources.configuration.locales[0]), URB_PINK, Color.WHITE, -2f, UX, y)
    val artistsLabelBottom = drawSectionLabel(canvas, type, context.getString(R.string.top_artists).uppercase(context.resources.configuration.locales[0]), URB_BLUE, Color.BLACK, 1.5f, UX + colW + colGap, y)
    y = maxOf(songsLabelBottom, artistsLabelBottom)
    songs.take(POSTER_ROWS).forEachIndexed { i, row ->
        drawUrbanRow(canvas, context, type, row, covers, UX, y, colW, false, if (i % 2 == 0) -0.8f else 0.8f)
        y += URB_ROW_H + URB_ROW_GAP
    }
    var y2 = maxOf(songsLabelBottom, artistsLabelBottom)
    artists.take(POSTER_ROWS).forEachIndexed { i, row ->
        drawUrbanRow(canvas, context, type, row, covers, UX + colW + colGap, y2, colW, true, if (i % 2 == 0) 0.8f else -0.8f)
        y2 += URB_ROW_H + URB_ROW_GAP
    }
    return maxOf(y, y2) - URB_ROW_GAP
}

/** A tilted section label: coloured pill, black border, hard shadow. Returns y + 50. */
private fun drawSectionLabel(
    canvas: Canvas,
    type: Fonts,
    text: String,
    bgColor: Int,
    textColor: Int,
    degrees: Float,
    x: Float,
    top: Float,
): Float {
    val font = type.heading(30f, textColor).apply { letterSpacing = 0.06f }
    val w = font.measureText(text) + 28f
    val h = 40f
    canvas.save()
    canvas.rotate(degrees, x + w / 2f, top + h / 2f)
    val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
    canvas.drawRoundRect(RectF(x + 4f, top + 4f, x + w + 4f, top + h + 4f), 6f, 6f, shadow)
    canvas.drawRoundRect(RectF(x, top, x + w, top + h), 6f, 6f,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor })
    canvas.drawRoundRect(RectF(x, top, x + w, top + h), 6f, 6f,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 4f })
    canvas.drawText(text, x + 14f, top + 29f, font)
    canvas.restore()
    return top + h + 10f
}



/** One chart row inside a bento cell: rank, artwork, title, subtitle. */
/**
 * One Urban list row: white card, 2.5px black border, hard black shadow,
 * tilted [degrees] around its centre. Rank 1 pink, the rest black.
 * Artwork thumb 64px (circular for artists), title 36 bold, subtitle 28 grey.
 */
private fun drawUrbanRow(
    canvas: Canvas,
    context: Context,
    type: Fonts,
    row: ReplayRow,
    covers: Map<String, Bitmap?>,
    x: Float,
    y: Float,
    width: Float,
    circular: Boolean,
    degrees: Float,
) {
    val h = URB_ROW_H
    canvas.save()
    canvas.rotate(degrees, x + width / 2f, y + h / 2f)
    val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
    canvas.drawRect(RectF(x + 4f, y + 4f, x + width + 4f, y + h + 4f), shadow)
    canvas.drawRect(RectF(x, y, x + width, y + h),
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
    canvas.drawRect(RectF(x, y, x + width, y + h),
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 4f })
    val rankPaint = type.heading(36f, if (row.rank == 1) URB_PINK else Color.BLACK)
    canvas.drawText(row.rank.toString(), x + 16f, y + 58f, rankPaint)
    val artSize = 64f
    val artX = x + 56f
    val artY = y + (h - artSize) / 2f
    val art = row.artworkUrl?.let { covers[it] }
    if (art != null) {
        drawArtwork(canvas, art, row.title, artX, artY, artSize, circular)
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 2f
        }
        if (circular) {
            canvas.drawCircle(artX + artSize / 2f, artY + artSize / 2f, artSize / 2f, border)
        } else {
            canvas.drawRoundRect(RectF(artX, artY, artX + artSize, artY + artSize), artSize * 0.10f, artSize * 0.10f, border)
        }
    } else {
        val hue = (row.title.hashCode().toFloat() % 360f + 360f) % 360f
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ColorUtils.HSLToColor(floatArrayOf(hue, 0.55f, 0.45f))
        }
        if (circular) {
            canvas.drawCircle(artX + artSize / 2f, artY + artSize / 2f, artSize / 2f, fill)
        } else {
            canvas.drawRoundRect(RectF(artX, artY, artX + artSize, artY + artSize), artSize * 0.10f, artSize * 0.10f, fill)
        }
    }
    val textX = artX + artSize + 12f
    val textW = x + width - 14f - textX
    // Long titles autofit (36->30->26) instead of truncating: "A Little Piece
    // of Heaven" and "My Chemical Romance" print whole on the poster.
    val titlePaint = run {
        var p = type.body(36f, Color.BLACK, bold = true)
        for (s in listOf(36f, 30f, 26f)) {
            p = type.body(s, Color.BLACK, bold = true)
            if (p.measureText(row.title) <= textW) break
        }
        p
    }
    canvas.drawText(ellipsised(row.title, titlePaint, textW), textX, y + 44f, titlePaint)
    val sub = row.subtitle ?: formatListening(context, row.ms)
    val subPaint = type.body(28f, 0xFF666666.toInt())
    canvas.drawText(ellipsised(sub, subPaint, textW), textX, y + 72f, subPaint)
    canvas.restore()
}



private fun drawRow(
    canvas: Canvas,
    context: Context,
    type: Fonts,
    row: ReplayRow,
    covers: Map<String, Bitmap?>,
    x: Float,
    y: Float,
    width: Float,
    circular: Boolean,
) {
    canvas.drawText(
        row.rank.toString(),
        x,
        y + ART * 0.68f,
        type.heading(34f, if (row.rank == 1) ACCENT else 0x73FFFFFF),
    )
    val artX = x + 44f
    val art = row.artworkUrl?.let { covers[it] }
    drawArtwork(canvas, art, row.title, artX, y, ART, circular)

    val textX = artX + ART + 20f
    val textWidth = width - (textX - x)
    val title = type.body(30f, Color.WHITE, bold = true)
    canvas.drawText(ellipsised(row.title, title, textWidth), textX, y + 36f, title)
    val sub = type.body(25f, 0x99FFFFFF.toInt())
    val detail = listOfNotNull(row.subtitle, formatListening(context, row.ms)).joinToString(" · ")
    canvas.drawText(ellipsised(detail, sub, textWidth), textX, y + 72f, sub)
}

/**
 * Albums as a full-width blue bento cell (height 360).
 */
/**
 * Albums as a full-width purple-gradient cell (height 300).
 */
/**
 * Urban albums: yellow label (-1.5 deg) + 3 white cards in a row, tilted
 * alternately. Each card is horizontal: 120px cover left, title + subtitle
 * right. Card height 140px.
 */
// Unused since Urban v7: albums are off the main poster (story ALBUMS
// page only). Kept for reference; the badges moved to drawGenreCards.
private fun drawAlbums(
    canvas: Canvas,
    context: Context,
    type: Fonts,
    albums: List<ReplayRow>,
    covers: Map<String, Bitmap?>,
    top: Float,
): Float {
    if (albums.isEmpty()) return top
    var y = drawSectionLabel(canvas, type, context.getString(R.string.top_albums).uppercase(context.resources.configuration.locales[0]), URB_YELLOW, Color.BLACK, -1.5f, UX, top)
    // Clearance for the rank badges below: they stick 32px above the card
    // tops, so the cards sit 30px lower or the #1 badge would hit the label.
    // (The label itself stays left-aligned; only the cards move down.)
    y += 30f
    val cardW = (UW - 20f) / 3f
    val cardH = 280f
    albums.take(POSTER_ALBUMS).forEachIndexed { index, album ->
        val x = UX + index * (cardW + 10f)
        val degrees = if (index % 2 == 0) -1.5f else 1.5f
        canvas.save()
        canvas.rotate(degrees, x + cardW / 2f, y + cardH / 2f)
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
        canvas.drawRect(RectF(x + 4f, y + 4f, x + cardW + 4f, y + cardH + 4f), shadow)
        canvas.drawRect(RectF(x, y, x + cardW, y + cardH),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        canvas.drawRect(RectF(x, y, x + cardW, y + cardH),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 4f })
        // Vertical: cover centred on top (170px), title + subtitle below.
        // Full card width for the text, so long titles fit without truncating.
        val coverSize = 180f
        val coverX = x + (cardW - coverSize) / 2f
        val coverY = y + 12f
        val art = album.artworkUrl?.let { covers[it] }
        if (art != null) {
            drawArtwork(canvas, art, album.title, coverX, coverY, coverSize, false)
            canvas.drawRect(RectF(coverX, coverY, coverX + coverSize, coverY + coverSize),
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 2f })
        } else {
            val hue = (album.title.hashCode().toFloat() % 360f + 360f) % 360f
            canvas.drawRect(RectF(coverX, coverY, coverX + coverSize, coverY + coverSize),
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ColorUtils.HSLToColor(floatArrayOf(hue, 0.55f, 0.45f)) })
        }
        val textX = x + 12f
        val textW = cardW - 24f
        val name = type.body(24f, Color.BLACK, bold = true)
        canvas.drawText(ellipsised(album.title, name, textW), textX, y + 226f, name)
        val sub = type.body(21f, 0xFF666666.toInt())
        canvas.drawText(
            ellipsised(album.subtitle ?: formatListening(context, album.ms), sub, textW),
            textX, y + 254f, sub,
        )
        canvas.restore()
        // Rank badge centred on the card's top-right corner, sticking out.
        drawStarburst(canvas, x + cardW, y, 64f, "#${index + 1}", if (index == 1) 7f else -8f, type)
    }
    return y + cardH
}




/**
 * Genres as a full-width black bento cell (height 150), pills in the
 * dopamine colours in order: pink, yellow, green, blue.
 */
/**
 * Banner cell (black, height 240): "HEAVY ROTATION" outlined, "2026" solid
 * magenta, one-line description. Sits between Albums and Genres.
 */
/**
 * Urban banner (height 190, tilted -0.7 deg): black, pink hard shadow.
 * "HEAVY ROTATION" white, "2026" yellow + star, top artist + top song as
 * the line, and the "Dihitung di perangkat ini dengan noevx" footer inside
 * (the separate drawFooter is skipped for the main poster — see render).
 */

/**
 * Roast line for the bottom banner, picked from the listener's own data:
 * late-night peak hour, top-artist obsession, or a fallback. Indonesian,
 * playful, never mean about the music itself.
 */
private fun roastLine(summary: ReplaySummary): String {
    val topArtist = summary.artistRows(1).firstOrNull()
    val share = if (summary.totalMs > 0 && topArtist != null) {
        topArtist.ms.toFloat() / summary.totalMs
    } else 0f
    val peak = summary.peakHour
    return when {
        peak != null && (peak >= 23 || peak < 5) ->
            "Jam $peak.00 masih muter lagu. Besok ngantuk, salahin playlist."
        peak != null && peak in 0..5 ->
            "Paling sering play jam $peak.00. Lagu pengantar tidur, katanya."
        share > 0.4f && topArtist != null ->
            "${(share * 100).toInt()}% waktumu cuma buat ${topArtist.title}. Yang lain nganggur."
        topArtist != null ->
            "${topArtist.title} mulu. Coba dengerin yang lain, berani?"
        else -> "${summary.minutes} menit tahun ini. Tahun depan naikin lagi."
    }
}

private fun drawBanner(
    canvas: Canvas,
    context: Context,
    type: Fonts,
    summary: ReplaySummary,
    top: Float,
): Float {
    val h = 190f
    canvas.save()
    canvas.rotate(-0.7f, POSTER_W / 2f, top + h / 2f)
    val cell = RectF(UX, top, UX + UW, top + h)
    val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = URB_PINK }
    canvas.drawRect(RectF(cell.left + 5f, cell.top + 5f, cell.right + 5f, cell.bottom + 5f), shadow)
    canvas.drawRect(cell, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK })
    canvas.drawRect(cell, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 3f
    })
    // Roast banner: "DIROAST" + year + the roast line. The old
    // "HEAVY ROTATION" heading meant nothing to the reader, so it is gone.
    canvas.drawText("DIROAST", UX + 20f, top + 62f, type.heading(52f, Color.WHITE).apply { letterSpacing = -0.01f })
    val yearPaint = type.heading(52f, URB_YELLOW).apply { letterSpacing = -0.01f }
    canvas.drawText("2026", UX + 20f, top + 118f, yearPaint)
    canvas.drawText("★", UX + 20f + yearPaint.measureText("2026") + 16f, top + 118f, type.heading(52f, Color.WHITE))
    val d = type.body(24f, 0x99FFFFFF.toInt())
    canvas.drawText(ellipsised(roastLine(summary), d, UW - 40f), UX + 20f, top + 152f, d)
    canvas.drawText(
        context.getString(R.string.counted_on_device_with_noevx),
        UX + 20f, top + h - 12f,
        type.label(20f, 0x73FFFFFF.toInt(), tracking = 0.08f),
    )
    canvas.restore()
    return top + h
}


/**
 * Genres as a full-width magenta strip (height 110): label + pills.
 * Pills: green, black, white, yellow in order.
 */
/**
 * Urban genres: "GENRE" label (tilted -2 deg) + sticker pills, each with a
 * black border, hard shadow, and its own tilt. Pills: pink, yellow, blue,
 * black, in order.
 */
// Centred footer for the main poster: logo glyph + "Dihitung di perangkat
// ini dengan noevx". Used under the genre strip (replaces the old banner
// footer).
private fun drawMainFooter(canvas: Canvas, context: Context, type: Fonts, top: Float) {
    val text = context.getString(R.string.counted_on_device_with_noevx)
    val paint = type.body(20f, 0xFF666666.toInt())
    val logoSize = 24f
    val gap = 8f
    val totalW = logoSize + gap + paint.measureText(text)
    var x = (POSTER_W - totalW) / 2f
    val logoDrawable = runCatching {
        ResourcesCompat.getDrawable(context.resources, R.drawable.ic_logo, null)
    }.getOrNull()
    if (logoDrawable != null) {
        logoDrawable.setTint(Color.BLACK)
        val logoTop = top + (24f - logoSize) / 2f
        logoDrawable.setBounds(
            x.toInt(), logoTop.toInt(),
            (x + logoSize).toInt(), (logoTop + logoSize).toInt(),
        )
        logoDrawable.draw(canvas)
    }
    canvas.drawText(text, x + logoSize + gap, top + 20f, paint)
}


/**
 * Urban v8: Genre Teratas as 3 big sticker pills in a row (font 44, no
 * minutes), replacing the v7 cards. The #1/#2/#3 starburst badges are drawn
 * AFTER all three pills, so no badge is ever covered by the next pill.
 * Layout: label 50 + badge clearance 28 + pills 72 + 12 = 162.
 * Returns the y after the pills, or [top] when there are no genres.
 */
private fun drawGenrePills(
    canvas: Canvas,
    context: Context,
    type: Fonts,
    genres: List<ReplayRow>,
    top: Float,
): Float {
    if (genres.isEmpty()) return top
    val labelBottom = drawSectionLabel(canvas, type, context.getString(R.string.top_genres).uppercase(context.resources.configuration.locales[0]), URB_YELLOW, Color.BLACK, -1.5f, UX, top)
    // The pills sit 28px below the label.
    val pillsY = labelBottom + 28f
    val pillH = 72f
    val pillColors = listOf(
        URB_PINK to Color.WHITE,
        URB_YELLOW to Color.BLACK,
        URB_BLUE to Color.BLACK,
    )
    val tilts = listOf(-1.5f, 1.5f, -1f)
    val gap = 12f
    val topGenres = genres.take(POSTER_GENRE_CARDS)
    // Fit all three pills on one row: shrink the pill font until the row fits.
    var pillSize = 44f
    for (s in listOf(44f, 40f, 36f, 32f)) {
        val p = type.heading(s, Color.WHITE).apply { letterSpacing = 0.02f }
        var total = (topGenres.size - 1) * gap
        for (g in topGenres) total += p.measureText(g.title.uppercase(context.resources.configuration.locales[0])) + 56f
        if (total <= UW) { pillSize = s; break }
        pillSize = s
    }
    var x = UX
    topGenres.forEachIndexed { index, genre ->
        val name = genre.title.uppercase(context.resources.configuration.locales[0])
        val (bg, fg) = pillColors[index % pillColors.size]
        val degrees = tilts[index % tilts.size]
        val paint = type.heading(pillSize, fg).apply { letterSpacing = 0.02f }
        val w = paint.measureText(name) + 56f
        canvas.save()
        canvas.rotate(degrees, x + w / 2f, pillsY + pillH / 2f)
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
        canvas.drawRoundRect(RectF(x + 4f, pillsY + 4f, x + w + 4f, pillsY + pillH + 4f), pillH / 2f, pillH / 2f, shadow)
        canvas.drawRoundRect(RectF(x, pillsY, x + w, pillsY + pillH), pillH / 2f, pillH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg })
        canvas.drawRoundRect(RectF(x, pillsY, x + w, pillsY + pillH), pillH / 2f, pillH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 4f })
        canvas.drawText(name, x + 28f, pillsY + pillH / 2f + pillSize * 0.35f, paint)
        canvas.restore()
        x += w + gap
    }
    return pillsY + pillH + 12f
}

// Unused since Urban v8: the main poster uses drawGenrePills now.
/**
 * Urban v7: Genre Teratas as 3 big coloured cards in a row (variant A),
 * replacing both the album cards and the genre pills on the main poster.
 * Same slot and visual weight the album cards had: yellow label, 30px of
 * badge clearance, 3 cards tilted alternately, #1/#2/#3 starburst badges
 * centred on the top-right corners. Card colours in order: pink, yellow,
 * blue. Genre name autofits (44->36->30->26) so long names like
 * "Alternative Rock" fit without truncating; minutes below in
 * [formatListening]. Returns the y after the cards, or [top] when there
 * are no genres to show.
 */
private fun drawGenreCards(
    canvas: Canvas,
    context: Context,
    type: Fonts,
    genres: List<ReplayRow>,
    top: Float,
): Float {
    if (genres.isEmpty()) return top
    var y = drawSectionLabel(canvas, type, context.getString(R.string.top_genres).uppercase(context.resources.configuration.locales[0]), URB_YELLOW, Color.BLACK, -1.5f, UX, top)
    // Clearance for the rank badges below: they stick 32px above the card
    // tops, so the cards sit 30px lower or the #1 badge would hit the label.
    // (The label itself stays left-aligned; only the cards move down.)
    y += 30f
    val cardW = (UW - 20f) / 3f
    val cardH = GENRE_CARD_H
    val cardColors = listOf(
        URB_PINK to Color.WHITE,
        URB_YELLOW to Color.BLACK,
        URB_BLUE to Color.BLACK,
    )
    genres.take(POSTER_GENRE_CARDS).forEachIndexed { index, genre ->
        val x = UX + index * (cardW + 10f)
        val degrees = if (index % 2 == 0) -1.5f else 1.5f
        val (bg, fg) = cardColors[index % cardColors.size]
        canvas.save()
        canvas.rotate(degrees, x + cardW / 2f, y + cardH / 2f)
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
        canvas.drawRect(RectF(x + 4f, y + 4f, x + cardW + 4f, y + cardH + 4f), shadow)
        canvas.drawRect(RectF(x, y, x + cardW, y + cardH),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg })
        canvas.drawRect(RectF(x, y, x + cardW, y + cardH),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 4f })
        // Genre name, autofit so long names fit whole; minutes below.
        val name = genre.title.uppercase(context.resources.configuration.locales[0])
        val textW = cardW - 24f
        var nameSize = 44f
        var namePaint = type.heading(nameSize, fg).apply { letterSpacing = 0.02f }
        for (s in listOf(44f, 36f, 30f, 26f)) {
            namePaint = type.heading(s, fg).apply { letterSpacing = 0.02f }
            if (namePaint.measureText(name) <= textW) { nameSize = s; break }
            nameSize = s
        }
        canvas.drawText(name, x + 12f, y + 108f, namePaint)
        val minPaint = type.body(28f, fg, bold = true)
        canvas.drawText(formatListening(context, genre.ms), x + 12f, y + 154f, minPaint)
        canvas.restore()
        // Rank badge centred on the card's top-right corner, sticking out.
        drawStarburst(canvas, x + cardW, y, 64f, "#${index + 1}", if (index == 1) 7f else -8f, type)
    }
    return y + cardH
}

// Unused since Urban v7: the main poster uses drawGenreCards now; the
// pills live only in history (the story GENRES save renders its own pills).
private fun drawGenres(canvas: Canvas, context: Context, type: Fonts, summary: ReplaySummary, top: Float) {
    val genres = summary.genreRows(POSTER_GENRES)
    if (genres.isEmpty()) return
    val labelPaint = type.heading(34f, Color.BLACK).apply { letterSpacing = 0.06f }
    val label = context.getString(R.string.top_genres).uppercase(context.resources.configuration.locales[0])
    var x = UX
    val y = top
    canvas.save()
    canvas.rotate(-2f, x + labelPaint.measureText(label) / 2f, y + 20f)
    canvas.drawText(label, x, y + 32f, labelPaint)
    canvas.restore()
    x += labelPaint.measureText(label) + 20f
    val pillColors = listOf(URB_PINK to Color.WHITE, URB_YELLOW to Color.BLACK, URB_BLUE to Color.BLACK, Color.BLACK to Color.WHITE)
    val tilts = listOf(-2.5f, 2f, -1.5f, 2.5f)
    // Fit all pills on one row: shrink the pill font until the row fits.
    // Long names like "Alternative Rock" used to push the last pill off the
    // strip (early return), so the poster showed 3 of 4 genres.
    var pillSize = 22f
    var pillPad = 26f
    for (s in listOf(30f, 26f, 22f)) {
        val p = type.heading(s, Color.WHITE).apply { letterSpacing = 0.04f }
        val pad = s * 1.2f
        var total = (genres.size - 1) * 10f
        for (g in genres) total += p.measureText(g.title) + pad
        if (x + total <= UX + UW) { pillSize = s; pillPad = pad; break }
        pillSize = s; pillPad = pad
    }
    val paint = type.heading(pillSize, Color.WHITE).apply { letterSpacing = 0.04f }
    genres.forEachIndexed { i, genre ->
        val (bg, fg) = pillColors[i % pillColors.size]
        val width = paint.measureText(genre.title) + pillPad
        if (x + width > UX + UW) return
        val h = pillSize + 22f
        val degrees = tilts[i % tilts.size]
        canvas.save()
        canvas.rotate(degrees, x + width / 2f, y + h / 2f)
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
        canvas.drawRoundRect(RectF(x + 2f, y + 2f, x + width + 2f, y + h + 2f), 22f, 22f, shadow)
        canvas.drawRoundRect(RectF(x, y, x + width, y + h), 22f, 22f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg })
        canvas.drawRoundRect(RectF(x, y, x + width, y + h), 22f, 22f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 2f })
        canvas.drawText(genre.title, x + pillPad / 2f, y + pillSize + 6f, type.heading(pillSize, fg).apply { letterSpacing = 0.04f })
        canvas.restore()
        x += width + 10f
    }
}



/**
 * The footer under a saved story card, in the flow right after the card —
 * the same sentence the screen shows under its content
 * ("Dibuat secara pribadi dari riwayat mendengarkan Anda di perangkat
 * ini"), wrapped to two lines, not the old "Dihitung di perangkat ini
 * dengan noevx" pinned to the bottom edge.
 */
private fun drawFooter(canvas: Canvas, context: Context, type: Fonts, top: Float) {
    val text = context.getString(R.string.replay_private_counting)
    val paint = type.body(38f, 0x80000000.toInt())
    wrapTwoLines(text, paint, CONTENT_W).forEachIndexed { i, line ->
        canvas.drawText(line, MARGIN, top + 38f + i * 48f, paint)
    }
}

// ── Pieces ──────────────────────────────────────────────────────────────────

/**
 * A cover, cropped square and rounded — or, where one never loaded, the same
 * lettered stand-in the lists use, so a missing sleeve is a deliberate-looking
 * tile rather than a hole.
 */
internal fun drawArtwork(
    canvas: Canvas,
    bitmap: Bitmap?,
    fallback: String,
    x: Float,
    y: Float,
    size: Float,
    circular: Boolean,
) {
    val bounds = RectF(x, y, x + size, y + size)
    val radius = if (circular) size / 2f else size * 0.10f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    if (bitmap != null) {
        val scale = size / minOf(bitmap.width, bitmap.height).toFloat()
        val matrix = Matrix().apply {
            setScale(scale, scale)
            postTranslate(
                x - (bitmap.width * scale - size) / 2f,
                y - (bitmap.height * scale - size) / 2f,
            )
        }
        paint.shader = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            .apply { setLocalMatrix(matrix) }
        canvas.drawRoundRect(bounds, radius, radius, paint)
        paint.shader = null
    } else {
        val hue = (fallback.hashCode().toFloat() % 360f + 360f) % 360f
        paint.color = ColorUtils.HSLToColor(floatArrayOf(hue, 0.55f, 0.45f))
        canvas.drawRoundRect(bounds, radius, radius, paint)
    }
}

/**
 * A card's sentence, wrapped, with the emphasised runs in the heavier face.
 *
 * Laid out by hand because a canvas has no notion of a paragraph made of two
 * typefaces: the runs are broken into words, each word keeps the weight of the
 * run it came from, and they are placed greedily until the next one would not
 * fit. Measuring per word rather than per run is what lets a line break in the
 * middle of the bold part — which every one of these sentences does.
 */
private fun drawRuns(
    canvas: Canvas,
    type: Fonts,
    runs: List<HeadlineRun>,
    x: Float,
    top: Float,
    maxWidth: Float,
): Float {
    val bold = type.heading(HEADLINE_SIZE, URB_PINK)
    val plain = type.body(HEADLINE_SIZE, 0x9E000000.toInt(), bold = true)

    // Flattened first, with a weight remembered per character, and only then
    // split on whitespace. Splitting the runs individually looked equivalent and
    // was not: a run ending mid-word — "4 songs" bold followed by ", one was…"
    // plain — became two tokens with a space invented between them, and the
    // sentence read "4 songs , one was your anthem". A word that straddles a
    // weight boundary takes the weight of its first letter, which is why the
    // comma there comes out bold; that is the right way to be wrong, since the
    // alternative is a comma floating a space away from what it punctuates.
    val text = StringBuilder()
    val weights = ArrayList<Boolean>()
    runs.forEach { run ->
        text.append(run.text)
        repeat(run.text.length) { weights += run.bold }
    }

    var lineX = x
    var y = top + HEADLINE_SIZE
    var index = 0
    while (index < text.length) {
        if (text[index].isWhitespace()) {
            index++
            continue
        }
        var end = index
        while (end < text.length && !text[end].isWhitespace()) end++
        val word = text.substring(index, end)
        val paint = if (weights[index]) bold else plain
        val width = paint.measureText("$word ")
        if (lineX + width - x > maxWidth && lineX > x) {
            lineX = x
            y += HEADLINE_LEADING
        }
        canvas.drawText(word, lineX, y, paint)
        lineX += width
        index = end
    }
    return y + 24f
}

/**
 * The Noevx mark, optically centred on the word beside it.
 *
 * The same vector the app draws everywhere, tinted and given bounds rather than
 * rasterised to a PNG first — a vector drawable renders into an ordinary canvas
 * on every version this app supports, so there is nothing to be gained by
 * keeping a second copy of the logo around at a fixed size.
 *
 * The box is centred on the wordmark's cap-height band — the strip between
 * [baseline] and the top of its capitals — rather than parked on the baseline.
 * At this size a baseline-parked mark puts all of its extra height above the
 * caps, which reads as floating, and slightly tipped against the word. The cap
 * height is measured off [wordmark] itself (a capital's ink is exactly that
 * band) instead of assumed from the type size, so the centring stays true if
 * the word is ever set at another size or in the fallback face.
 */
internal fun drawLogo(canvas: Canvas, context: Context, right: Float, baseline: Float, wordmark: Paint, tint: Int = 0xE6FFFFFF.toInt(), logoW: Float = LOGO_W, logoH: Float = LOGO_H) {
    val logo = runCatching {
        ResourcesCompat.getDrawable(context.resources, R.drawable.ic_logo, null)
    }.getOrNull() ?: return
    val caps = Rect()
    wordmark.getTextBounds("N", 0, 1, caps)
    val capCentre = baseline + (caps.top + caps.bottom) / 2f
    val left = right - logoW
    val top = capCentre - logoH / 2f
    logo.setTint(tint)
    logo.setBounds(left.toInt(), top.toInt(), (left + logoW).toInt(), (top + logoH).toInt())
    logo.draw(canvas)
}

/** Trims [text] to [width], with an ellipsis, the way a single-line row would. */
internal fun ellipsised(text: String, paint: Paint, width: Float): String {
    if (paint.measureText(text) <= width) return text
    var end = text.length
    while (end > 1 && paint.measureText(text.take(end) + "…") > width) end--
    return text.take(end).trimEnd() + "…"
}

/** Greedy word wrap into at most two lines; a still-overflowing second line
 * is ellipsised. One line out for a short title, two for a long one. */
internal fun wrapTwoLines(text: String, paint: Paint, width: Float): List<String> {
    val words = text.split(" ")
    val lines = mutableListOf<String>()
    var cur = ""
    for (w in words) {
        val trial = if (cur.isEmpty()) w else "$cur $w"
        if (paint.measureText(trial) <= width) {
            cur = trial
        } else {
            if (cur.isNotEmpty()) lines += cur
            cur = w
            if (lines.size == 2) break
        }
    }
    if (lines.size < 2 && cur.isNotEmpty()) lines += cur
    if (lines.size == 2 && paint.measureText(lines[1]) > width) {
        lines[1] = ellipsised(lines[1], paint, width)
    }
    return lines.ifEmpty { listOf("") }
}

/**
 * The app's own face, on a canvas.
 *
 * The poster is the one thing from this app that ends up somewhere else, so it
 * has more reason than any screen to be set in the type the app is set in.
 * Falls back to the platform sans if a weight can't be loaded, which keeps a
 * missing font resource a slightly plainer picture rather than a crash on the
 * share button.
 */
internal class Fonts(context: Context) {
    private val heavy = font(context, R.font.sf_pro_display_heavy) ?: Typeface.DEFAULT_BOLD
    private val semibold = font(context, R.font.sf_pro_display_semibold) ?: Typeface.DEFAULT_BOLD
    private val regular = font(context, R.font.sf_pro_display_regular) ?: Typeface.DEFAULT

    fun heading(size: Float, color: Int) = paint(heavy, size, color)

    fun body(size: Float, color: Int, bold: Boolean = false) =
        paint(if (bold) semibold else regular, size, color)

    fun label(size: Float, color: Int, tracking: Float = 0.10f) =
        paint(semibold, size, color).apply { letterSpacing = tracking }

    private fun paint(face: Typeface, size: Float, color: Int) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = face
            textSize = size
            this.color = color
        }

    private fun font(context: Context, id: Int): Typeface? =
        runCatching { ResourcesCompat.getFont(context, id) }.getOrNull()
}

internal suspend fun loadBitmap(context: Context, url: String, px: Int = CARD_ART_PX): Bitmap? = runCatching {
    val request = ImageRequest.Builder(context)
        .data(url.artworkAt(px))
        // Palette needs pixel access, and a hardware bitmap cannot be drawn
        // into a software canvas at all — which is the whole of this file.
        .allowHardware(false)
        .build()
    (SingletonImageLoader.get(context).execute(request) as? SuccessResult)?.image?.toBitmap()
}.getOrNull()

// ── Bento Y2K (main poster redesign, Nov 2026) ─────────────────────────
// Deep purple base + dopamine cell colours + chrome title. The per-page
// story cards keep the old backdrop; only the whole-Replay poster is bento.
private const val BENTO_BG = 0xFF12081F.toInt()
private const val BENTO_PINK = 0xFFFF00B8.toInt()
private const val BENTO_PINK2 = 0xFFFF5CA8.toInt()
private const val BENTO_YELLOW = 0xFFEAFF00.toInt()
private const val BENTO_GREEN = 0xFF00FF2E.toInt()
private const val BENTO_BLUE = 0xFF2A00FF.toInt()
private const val BENTO_BLUE2 = 0xFF6A5CFF.toInt()
private const val BENTO_CELL_R = 32f
// TEGESS x Outlandish (Nov 2026): magenta page, black frame, gradient feature.
private const val OUT_MAGENTA = 0xFFE600E6.toInt()
private const val OUT_GREEN = 0xFF00FF2E.toInt()
private const val OUT_PURPLE = 0xFF7B2FFF.toInt()
private const val OUT_BLUE = 0xFF2A00FF.toInt()
private const val OUT_CELL_BLACK = 0xFF161616.toInt()
private const val FRAME_X = 36f
private const val FRAME_R = 40f
private const val CONTENT_X = 64f
private const val CONTENT_W2 = 952f
// Urban Stickerbomb v2 (Nov 2026): white page, checkerboard frame, flat
// colours, thick black borders, hard shadows, doodles, tilted positions.
private const val URB_PINK = 0xFFFF2E88.toInt()
private const val URB_PINK_LIGHT = 0xFFFF7AD9.toInt()
private const val URB_YELLOW = 0xFFEAFF00.toInt()
private const val URB_BLUE = 0xFF4FC3F7.toInt()
private const val URB_GREEN = 0xFF00FF2E.toInt()
private const val URB_CHECK = 16f
private const val URB_CHECK_ROWS = 4
private const val UX = 44f
private const val UW = 992f
private const val URB_ROW_H = 100f
private const val URB_ROW_GAP = 26f
private const val HERO_H = 560f
private const val GENRE_CARD_H = 200f
private const val GENRE_PILLS_H = 162f
private const val BENTO_GAP = 24f
private const val BENTO_COL_GAP = 24f

/** 9:16, the shape the story cards are held to — see `StoryFrame`. */
private const val POSTER_W = 1080
private const val POSTER_H = 1920

private const val MARGIN = 72f

/** The mark's drawn size. 730×484 in the vector, so this keeps its proportions. */
// The mark's own bounds since ic_logo was cropped to the glyph: a 7204x6284
// viewport with the art at ~95% of it. 62x54 keeps that aspect and gives the
// glyph about 1.66x the area of the 48x42 it replaces — at 48x42 the brand
// lockup read as an afterthought next to the 46px wordmark, where the
// reference poster carries its mark boldly, clearly prouder than the title
// text around it. The height deliberately overshoots the wordmark's cap
// height (~34px); drawLogo centres the box on the cap band, so the overshoot
// is shared evenly above and below instead of all of it floating on top.
private const val LOGO_W = 62f
private const val LOGO_H = 54f
private const val LOGO_GAP = 26f

/** The width type and artwork are laid out in. */
private const val CONTENT_W = POSTER_W - MARGIN * 2

/** Matches the 30sp the card on screen sets its sentence at, at 3x. */
private const val HEADLINE_SIZE = 70f
private const val HEADLINE_LEADING = 87f

/** How far down a chart a shared card goes — the same five the card shows. */
private const val CARD_ROWS = 5
private const val COLUMN_GAP = 36f
private const val ROW_HEIGHT = 116f
private const val ART = 84f
private const val ACCENT = 0xFF57C9C0.toInt()

private const val POSTER_ROWS = 5
private const val POSTER_ALBUMS = 3
private const val POSTER_GENRES = 4
private const val POSTER_GENRE_CARDS = 3
