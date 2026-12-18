package com.music.noevx.ui.player

import com.music.noevx.ui.icons.SfIcons

import android.content.Context
import android.content.res.Configuration
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.activity.compose.BackHandler
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.noevx.data.settings.AppSettings
import java.util.Locale
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import com.music.noevx.R
import com.music.noevx.ui.haptics.Haptic
import com.music.noevx.ui.haptics.rememberHaptics
import com.music.noevx.ui.replay.cacheForSharing
import com.music.noevx.ui.replay.saveToGallery
import com.music.noevx.ui.replay.sendIntent
import com.music.noevx.ui.utils.containSheetGestures
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Which edit panel is raised over the editor — one at a time, or none. */
private enum class LyricsShareEditSection {
    COLOR,
    BACKGROUND,
    TEXT,
}

/**
 * The picked lines, drawn, in a full-screen editor.
 *
 * The editor is a page of its own, not a drawer: the card sits large in
 * the middle, the four icons and Selesai stay put under it, and tapping
 * an icon raises its choices as a [PlayerDrawer] over the editor — so
 * nothing in the editor ever scrolls out of reach. That is the whole
 * reason it is full-screen: in the drawer the panel pushed the share
 * button below the fold and reaching it meant dragging the sheet a
 * little first, which is what the editor is here to stop.
 *
 * What is shared is still only the card in the middle — the editor is
 * the canvas, not the picture. The render happens on a background
 * dispatcher and the preview is a plain `Image` of the result — no
 * second layout pass, no offscreen Compose, and the identical pixels
 * that the Save and Share buttons then write to disk.
 */
@Composable
internal fun AndroidLyricsShareSheet(
    hazeState: HazeState,
    request: LyricsShareRequest,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    // Labels off the app language, not the device one — see [withAppLocale].
    val appLanguage by AppSettings.appLanguage.collectAsStateWithLifecycle()
    val appContext = remember(context, appLanguage) { context.withAppLocale(appLanguage) }
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()

    var image by remember(request) { mutableStateOf<Bitmap?>(null) }
    var failed by remember(request) { mutableStateOf(false) }
    // The customisation, all of it off the sleeve: the four palette colours
    // for the colour row, which of them is the card's colour, which
    // cover-derived background, and the three text choices — face, range,
    // capitals — each independent of the others. No stickers — that was
    // left out on purpose.
    var palette by remember(request) { mutableStateOf(lyricsPaletteOf(null)) }
    var colorIndex by remember(request) { mutableIntStateOf(0) }
    var background by remember(request) { mutableStateOf(LyricsShareBackground.BLUR) }
    var style by remember(request) { mutableStateOf(LyricsShareTextStyle.CLASSIC) }
    var align by remember(request) { mutableStateOf(LyricsShareTextAlign.LEFT) }
    var allCaps by remember(request) { mutableStateOf(false) }
    var openSection by remember(request) { mutableStateOf<LyricsShareEditSection?>(null) }
    // The share view: a drawer over the editor, its content the targets.
    // The system sheet was tried first — on this phone createChooser
    // opens MIUI's grid, not the sheet YT Music shows, and that sheet is
    // YT Music's own, built in-app. So this one is built in-app too: the
    // app row, Simpan gambar, and Aplikasi lain.
    var shareOpen by remember(request) { mutableStateOf(false) }

    LaunchedEffect(request) {
        palette = loadLyricsSharePalette(context, request.artworkUrl)
    }

    LaunchedEffect(request, background, colorIndex, style, align, allCaps) {
        image = null
        failed = false
        image = runCatching {
            renderLyricsShareCard(
                // The preview is always the strip: the story frame is
                // decided by where the card goes, not by a switch here.
                context, request, false, background, colorIndex, style, align, allCaps,
            )
        }
            .onFailure { failed = true }
            .getOrNull()
    }

    // Back closes the topmost thing: the targets, then the open panel,
    // then the editor itself.
    BackHandler {
        when {
            shareOpen -> shareOpen = false
            openSection != null -> openSection = null
            else -> onDismiss()
        }
    }

    // The ground: the card's own colour, darkened to the shade the
    // reference editor sits on, shading into near-black at the bottom.
    val ground = palette.getOrElse(colorIndex) { palette.firstOrNull() ?: 0xFF121212.toInt() }
    Box(
        modifier = modifier
            .fillMaxSize()
            .containSheetGestures()
            .background(
                Brush.verticalGradient(
                    listOf(Color(darkenForEditor(ground)), Color(0xFF0A0A0A)),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ── Close ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .clickable {
                            haptics.play(Haptic.Tap)
                            onDismiss()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = SfIcons.Close,
                        contentDescription = appContext.resources.getString(R.string.close),
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            // ── The card, large in the middle ──
            // The card is only as tall as its lines, so the frame follows
            // it: a strip comes out wide, a full verse narrow, both about
            // the same height on screen rather than a fixed box with bands
            // to spare. The width is held to what the space allows in both
            // directions, so the card never runs off the bottom.
            val bitmap = image
            val ratio = bitmap?.let { it.width.toFloat() / it.height } ?: (9f / 16f)
            BoxWithConstraints(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val width = minOf(maxWidth, maxHeight * ratio) * 0.92f
                val preview = Modifier
                    .width(width)
                    .aspectRatio(ratio)
                    .clip(RoundedCornerShape(18.dp))
                if (bitmap == null) {
                    Box(
                        modifier = preview.background(Color.White.copy(alpha = 0.06f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            strokeWidth = 2.5.dp,
                            color = Color.White.copy(alpha = 0.75f),
                        )
                    }
                } else {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = appContext.resources.getString(R.string.your_lyrics_card),
                        modifier = preview,
                    )
                }
            }

            // ── The three icons ──
            // One tap raises that panel as a drawer over the editor; a
            // second tap puts it away.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LyricsShareEditIcon(
                    label = appContext.resources.getString(R.string.lyrics_share_color),
                    active = openSection == LyricsShareEditSection.COLOR,
                    onClick = {
                        haptics.play(Haptic.Tap)
                        openSection = if (openSection == LyricsShareEditSection.COLOR) {
                            null
                        } else {
                            LyricsShareEditSection.COLOR
                        }
                    },
                ) {
                    Icon(
                        imageVector = SfIcons.Appearance,
                        contentDescription = null,
                        tint = if (openSection == LyricsShareEditSection.COLOR) {
                            Color(0xFF121212)
                        } else {
                            Color.White.copy(alpha = 0.85f)
                        },
                    )
                }
                LyricsShareEditIcon(
                    label = appContext.resources.getString(R.string.lyrics_share_tab_background),
                    active = openSection == LyricsShareEditSection.BACKGROUND,
                    onClick = {
                        haptics.play(Haptic.Tap)
                        openSection = if (openSection == LyricsShareEditSection.BACKGROUND) {
                            null
                        } else {
                            LyricsShareEditSection.BACKGROUND
                        }
                    },
                ) {
                    Icon(
                        imageVector = SfIcons.Image,
                        contentDescription = null,
                        tint = if (openSection == LyricsShareEditSection.BACKGROUND) {
                            Color(0xFF121212)
                        } else {
                            Color.White.copy(alpha = 0.85f)
                        },
                    )
                }
                LyricsShareEditIcon(
                    label = appContext.resources.getString(R.string.lyrics_share_tab_text),
                    active = openSection == LyricsShareEditSection.TEXT,
                    onClick = {
                        haptics.play(Haptic.Tap)
                        openSection = if (openSection == LyricsShareEditSection.TEXT) {
                            null
                        } else {
                            LyricsShareEditSection.TEXT
                        }
                    },
                ) {
                    Text(
                        text = "Aa",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.W800,
                        color = if (openSection == LyricsShareEditSection.TEXT) {
                            Color(0xFF121212)
                        } else {
                            Color.White.copy(alpha = 0.85f)
                        },
                    )
                }
            }

            // ── Bagikan ──
            // A white pill, centred, the way the reference editor's Done
            // sits under its three buttons. It opens the targets drawer;
            // it does not share anything itself.
            LyricsShareShareButton(
                enabled = image != null,
                onClick = {
                    haptics.play(Haptic.Tap)
                    openSection = null
                    shareOpen = true
                },
            )

            if (failed) {
                Text(
                    text = appContext.resources.getString(R.string.couldnt_draw_picture),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // ── The open panel, if any, as a drawer over the editor ──
        // The editor itself never grows: the choices rise over it and
        // the icons and Selesai stay where they were, so nothing is
        // ever below the fold.
        when (openSection) {
            LyricsShareEditSection.COLOR -> PlayerDrawer(
                hazeState = hazeState,
                title = appContext.resources.getString(R.string.lyrics_share_color),
                onDismiss = { openSection = null },
            ) {
                LyricsShareColorPanel(
                    palette = palette,
                    colorIndex = colorIndex,
                    onSelect = { colorIndex = it },
                )
            }
            LyricsShareEditSection.BACKGROUND -> PlayerDrawer(
                hazeState = hazeState,
                title = appContext.resources.getString(R.string.lyrics_share_background),
                onDismiss = { openSection = null },
            ) {
                LyricsShareBackgroundPanel(
                    appContext = appContext,
                    background = background,
                    onSelect = { background = it },
                )
            }
            LyricsShareEditSection.TEXT -> PlayerDrawer(
                hazeState = hazeState,
                title = appContext.resources.getString(R.string.lyrics_share_text_style),
                onDismiss = { openSection = null },
            ) {
                LyricsShareTextPanel(
                    appContext = appContext,
                    style = style,
                    align = align,
                    allCaps = allCaps,
                    onStyle = { style = it },
                    onAlignCycle = {
                        align = when (align) {
                            LyricsShareTextAlign.LEFT -> LyricsShareTextAlign.CENTER
                            LyricsShareTextAlign.CENTER -> LyricsShareTextAlign.RIGHT
                            LyricsShareTextAlign.RIGHT -> LyricsShareTextAlign.LEFT
                        }
                    },
                    onCapsToggle = { allCaps = !allCaps },
                )
            }
            null -> Unit
        }

        // ── The targets, as a drawer over the editor ──
        if (shareOpen) {
            PlayerDrawer(
                hazeState = hazeState,
                title = appContext.resources.getString(R.string.share),
                onDismiss = { shareOpen = false },
            ) {
                LyricsShareTargetsView(
                    context = context,
                    scope = scope,
                    image = image,
                    request = request,
                    background = background,
                    colorIndex = colorIndex,
                    style = style,
                    align = align,
                    allCaps = allCaps,
                    palette = palette,
                    onBack = { shareOpen = false },
                )
            }
        }
    }
}

/** The editor's ground: the card's colour, darkened to the shade the reference editor sits on. */
private fun darkenForEditor(color: Int): Int {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color, hsl)
    hsl[2] = (hsl[2] * 0.45f).coerceIn(0.05f, 0.5f)
    return ColorUtils.HSLToColor(hsl)
}

/**
 * [context] re-wrapped in the app language.
 *
 * The sheet is composed in the bottom sheet's own window, so the context it
 * holds is not the AppCompatActivity context AppCompat wraps with the
 * application locale — the same trap renderReplayPoster works around with
 * its own copy of this, and the one MainActivity documents for the strings
 * it reads off its own resources. stringResource resolves through the
 * composition's LocalResources snapshot, which misses that wrap, so the
 * editor came out in English on a phone whose app runs in Indonesian.
 * Read through a context re-wrapped in the application locale instead.
 */
private fun Context.withAppLocale(storedTag: String): Context {
    // The stored pick wins. The AppCompat getter is only a middle
    // fallback: it reads empty on this phone (2026-11-20), so a helper
    // that trusted it alone returned the raw context and the editor
    // came out English. The device default is the last fallback: when
    // nothing was ever picked, the app follows the device anyway, so
    // the editor matching it is the correct behaviour, not a guess.
    val locale = when {
        storedTag.isNotBlank() -> Locale.forLanguageTag(storedTag)
        else -> AppCompatDelegate.getApplicationLocales()[0]
            ?: Locale.getDefault()
    }
    // "in" is Android's legacy code for Indonesian, but the app's
    // Indonesian strings live in values-id: resolve "in" to "id", or the
    // editor lands in the stale values-in folder and comes out English
    // (2026-11-20: every lyrics-share string was missing from values-in).
    val resolved = if (locale.language == "in") Locale.forLanguageTag("id") else locale
    if (resources.configuration.locales[0] == resolved) return this
    val config = Configuration(resources.configuration)
    config.setLocale(resolved)
    return createConfigurationContext(config)
}

/** Bagikan: the white pill under the three icons, the way the reference editor's Done sits. */
@Composable
private fun LyricsShareShareButton(
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    // Labels off the app language, not the device one — see [withAppLocale].
    val appLanguage by AppSettings.appLanguage.collectAsStateWithLifecycle()
    val appContext = remember(context, appLanguage) { context.withAppLocale(appLanguage) }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = if (enabled) 1f else 0.4f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 28.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = appContext.resources.getString(R.string.share),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.W800,
            color = Color(0xFF121212),
            maxLines = 1,
        )
    }
}

/** Colour: the sleeve's own palette, four swatches. */
@Composable
private fun LyricsShareColorPanel(
    palette: List<Int>,
    colorIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val haptics = rememberHaptics()
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        palette.take(4).forEachIndexed { index, color ->
            val selected = index == colorIndex
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(color))
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) Color.White
                        else Color.White.copy(alpha = 0.25f),
                        shape = CircleShape,
                    )
                    .clickable {
                        haptics.play(Haptic.Tap)
                        onSelect(index)
                    },
            )
        }
    }
}

/** Background: five ways to use the sleeve. */
@Composable
private fun LyricsShareBackgroundPanel(
    appContext: Context,
    background: LyricsShareBackground,
    onSelect: (LyricsShareBackground) -> Unit,
) {
    val haptics = rememberHaptics()
    Row(
        // Five pills do not fit the width — without this the last
        // one (Black) is clipped at the edge and unreachable.
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LyricsShareBackground.entries.forEach { option ->
            LyricsSharePill(
                label = appContext.resources.getString(
                    when (option) {
                        LyricsShareBackground.SOLID -> R.string.lyrics_share_bg_solid
                        LyricsShareBackground.BLUR -> R.string.lyrics_share_bg_blur
                        LyricsShareBackground.FULL -> R.string.lyrics_share_bg_full
                        LyricsShareBackground.GRADIENT -> R.string.lyrics_share_bg_gradient
                        LyricsShareBackground.BLACK -> R.string.lyrics_share_bg_black
                    },
                ),
                selected = option == background,
                onClick = {
                    haptics.play(Haptic.Tap)
                    onSelect(option)
                },
            )
        }
    }
}

/** Text: the face, then the two switches that belong to no face — range and capitals. */
@Composable
private fun LyricsShareTextPanel(
    appContext: Context,
    style: LyricsShareTextStyle,
    align: LyricsShareTextAlign,
    allCaps: Boolean,
    onStyle: (LyricsShareTextStyle) -> Unit,
    onAlignCycle: () -> Unit,
    onCapsToggle: () -> Unit,
) {
    val haptics = rememberHaptics()
    // The two rows sit in one column with air between them: the drawer
    // they rise in spaces nothing of its own, so without this the rows
    // touch — on device the pills looked glued together.
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LyricsShareTextStyle.entries.forEach { option ->
            LyricsSharePill(
                label = appContext.resources.getString(
                    when (option) {
                        LyricsShareTextStyle.CLASSIC -> R.string.lyrics_share_style_classic
                        LyricsShareTextStyle.BOLD -> R.string.lyrics_share_style_wide
                        LyricsShareTextStyle.NARROW -> R.string.lyrics_share_style_narrow
                        LyricsShareTextStyle.SLANTED -> R.string.lyrics_share_style_slanted
                    },
                ),
                selected = option == style,
                onClick = {
                    haptics.play(Haptic.Tap)
                    onStyle(option)
                },
            )
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LyricsShareIconPill(
            label = appContext.resources.getString(
                when (align) {
                    LyricsShareTextAlign.LEFT -> R.string.lyrics_share_align_left
                    LyricsShareTextAlign.CENTER -> R.string.lyrics_share_align_center
                    LyricsShareTextAlign.RIGHT -> R.string.lyrics_share_align_right
                },
            ),
            onClick = {
                haptics.play(Haptic.Tap)
                onAlignCycle()
            },
        ) {
            Icon(
                imageVector = when (align) {
                    LyricsShareTextAlign.LEFT -> Icons.AutoMirrored.Rounded.FormatAlignLeft
                    LyricsShareTextAlign.CENTER -> SfIcons.AlignCenter
                    LyricsShareTextAlign.RIGHT -> Icons.AutoMirrored.Rounded.FormatAlignRight
                },
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp),
            )
        }
        LyricsShareIconPill(
            label = appContext.resources.getString(
                if (allCaps) {
                    R.string.lyrics_share_caps_all
                } else {
                    R.string.lyrics_share_caps_normal
                },
            ),
            onClick = {
                haptics.play(Haptic.Tap)
                onCapsToggle()
            },
        ) {
            Text(
                text = if (allCaps) "AA" else "Aa",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.W800,
                color = Color.White.copy(alpha = 0.85f),
            )
        }
    }
    }
}

/** Where one tap in the targets view sends the card. */
private enum class LyricsShareTargetKind {
    IG_STORY,
    FB_STORY,
    FB_FEED,
    PLAIN,
}

/** One destination in the targets row: its label, its package, its kind. */
private data class LyricsShareTarget(
    val label: String,
    val packageName: String,
    val kind: LyricsShareTargetKind,
)

/**
 * The targets view: the app row, a divider, Simpan gambar, and
 * Aplikasi lain — the shape of the sheet in the reference, built
 * here because the system sheet on this phone is MIUI's grid.
 *
 * Quick Share is deliberately not a row: there is no public way to
 * open it from another app, and a row that opens the grid would
 * defeat the point of this sheet. The chooser survives only behind
 * "Aplikasi lain", where the user asked for it.
 */
@Composable
private fun LyricsShareTargetsView(
    context: Context,
    scope: CoroutineScope,
    image: Bitmap?,
    request: LyricsShareRequest,
    background: LyricsShareBackground,
    colorIndex: Int,
    style: LyricsShareTextStyle,
    align: LyricsShareTextAlign,
    allCaps: Boolean,
    palette: List<Int>,
    onBack: () -> Unit,
) {
    val haptics = rememberHaptics()
    var saved by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    // Labels off the app language, not the device one — see [withAppLocale].
    val appLanguage by AppSettings.appLanguage.collectAsStateWithLifecycle()
    val appContext = remember(context, appLanguage) { context.withAppLocale(appLanguage) }

    // The row, in the order of the reference: the two story targets,
    // the feed, then the apps. Only what is installed shows up — the
    // icon lookup is what filters it, and the <queries> block in the
    // manifest is what lets that lookup see them at all.
    val targets = remember {
        listOf(
            LyricsShareTarget(
                "Stories",
                "com.instagram.android",
                LyricsShareTargetKind.IG_STORY,
            ),
            LyricsShareTarget(
                "Stories",
                "com.facebook.katana",
                LyricsShareTargetKind.FB_STORY,
            ),
            LyricsShareTarget(
                "Feed Berita",
                "com.facebook.katana",
                LyricsShareTargetKind.FB_FEED,
            ),
            LyricsShareTarget("WhatsApp", "com.whatsapp", LyricsShareTargetKind.PLAIN),
            LyricsShareTarget("Gmail", "com.google.android.gm", LyricsShareTargetKind.PLAIN),
            LyricsShareTarget(
                "Telegram",
                "org.telegram.messenger",
                LyricsShareTargetKind.PLAIN,
            ),
            LyricsShareTarget("Discord", "com.discord", LyricsShareTargetKind.PLAIN),
        )
    }
    val icons = remember {
        targets.mapNotNull { target ->
            runCatching {
                context.packageManager.getApplicationIcon(target.packageName)
            }.getOrNull()?.let { target to drawableToBitmap(it) }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onBack)
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = appContext.resources.getString(R.string.lyrics_share_back_to_edit),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.W600,
                color = Color.White.copy(alpha = 0.85f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            icons.forEach { (target, icon) ->
                LyricsShareAppTarget(
                    label = target.label,
                    onClick = {
                        haptics.play(Haptic.Tap)
                        shareToTarget(
                            context, scope, image, request, background,
                            colorIndex, style, align, allCaps, palette, target,
                        ) { failed = true }
                    },
                ) {
                    Image(
                        bitmap = icon.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp).clip(CircleShape),
                    )
                }
            }
        }

        Box(
            modifier = Modifier.fillMaxWidth().height(1.dp)
                .background(Color.White.copy(alpha = 0.12f)),
        )

        LyricsShareSheetRow(
            label = appContext.resources.getString(R.string.lyrics_share_save_image),
            icon = if (saved) SfIcons.Check else SfIcons.Download,
            onClick = {
                haptics.play(Haptic.Tap)
                val bitmap = image ?: return@LyricsShareSheetRow
                scope.launch {
                    saved = saveToGallery(context, bitmap, "lyrics", "noevx-lyrics")
                    if (!saved) failed = true
                }
            },
        )
        LyricsShareSheetRow(
            label = appContext.resources.getString(R.string.lyrics_share_other_apps),
            icon = SfIcons.Share,
            onClick = {
                haptics.play(Haptic.Tap)
                shareCard(context, scope, image, null) { failed = true }
            },
        )

        if (failed) {
            Text(
                text = appContext.resources.getString(R.string.couldnt_draw_picture),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** One app in the targets row: its real icon, full-bleed, over its label. */
@Composable
private fun LyricsShareAppTarget(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.width(64.dp).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier.size(56.dp).clip(CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            fontWeight = FontWeight.W600,
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** One row under the divider: a circled icon and its label. */
@Composable
private fun LyricsShareSheetRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.W600,
            color = Color.White.copy(alpha = 0.9f),
            maxLines = 1,
        )
    }
}

/**
 * Sends the card to one target. A story target gets the sticker, not the
 * picture: the platform places it in the middle of the story, where it
 * can be moved and resized, and supplies the background itself. Anything
 * else gets the card as it stands.
 */
private fun shareToTarget(
    context: Context,
    scope: CoroutineScope,
    image: Bitmap?,
    request: LyricsShareRequest,
    background: LyricsShareBackground,
    colorIndex: Int,
    style: LyricsShareTextStyle,
    align: LyricsShareTextAlign,
    allCaps: Boolean,
    palette: List<Int>,
    target: LyricsShareTarget,
    onFailed: () -> Unit,
) {
    if (target.kind == LyricsShareTargetKind.IG_STORY ||
        target.kind == LyricsShareTargetKind.FB_STORY
    ) {
        val action = if (target.kind == LyricsShareTargetKind.IG_STORY) {
            "com.instagram.share.ADD_TO_STORY"
        } else {
            "com.facebook.stories.ADD_TO_STORY"
        }
        shareStickerToStory(
            context, scope, request, background, colorIndex, style, align,
            allCaps, palette, action, target.packageName, onFailed,
        )
        return
    }
    scope.launch {
        val bitmap = image ?: return@launch
        val uri = cacheForSharing(context, bitmap, LYRICS_FILE_NAME)
            ?: run { onFailed(); return@launch }
        val launched = runCatching {
            context.startActivity(sendIntent(uri).apply { setPackage(target.packageName) })
        }.isSuccess
        if (!launched) onFailed()
    }
}

/**
 * The story API: the card as a sticker on the platform's own background,
 * two palette colours shading into each other behind it. Without an App
 * ID the platform refuses the sticker outright, so a blank ID — and any
 * refusal — falls back to the baked story frame, the way it shared
 * before, rather than failing.
 */
private fun shareStickerToStory(
    context: Context,
    scope: CoroutineScope,
    request: LyricsShareRequest,
    background: LyricsShareBackground,
    colorIndex: Int,
    style: LyricsShareTextStyle,
    align: LyricsShareTextAlign,
    allCaps: Boolean,
    palette: List<Int>,
    action: String,
    packageName: String,
    onFailed: () -> Unit,
) {
    scope.launch {
        val sticker = runCatching {
            renderLyricsShareSticker(
                context, request, background, colorIndex, style, align, allCaps,
            )
        }.getOrNull()
        val uri = sticker?.let { cacheForSharing(context, it, LYRICS_STICKER_FILE_NAME) }
        if (uri == null) {
            shareBakedStory(
                context, request, background, colorIndex, style, align,
                allCaps, packageName, onFailed,
            )
            return@launch
        }
        val top = palette.getOrElse(colorIndex.coerceIn(palette.indices)) { palette.first() }
        val bottom = palette.getOrElse((colorIndex + 1) % palette.size) { top }
        val intent = Intent(action).apply {
            // Meta's own sticker sample sets a MIME type on the intent
            // (setType(MEDIA_TYPE_JPEG) for its JPEG); without one the
            // story activity's image/* filter does not match, the launch
            // fails, and the share falls back to the resolver. The sticker
            // here is PNG (lyrics-sticker.png), so image/png.
            setType("image/png")
            putExtra("interactive_asset_uri", uri)
            putExtra("top_background_color", "#%06X".format(top and 0xFFFFFF))
            putExtra("bottom_background_color", "#%06X".format(bottom and 0xFFFFFF))
            // The ID is attribution, not a key: the story activity is
            // matched on the action, not on this extra, so the intent
            // goes out without it too. If the platform refuses it, the
            // launch fails and the baked frame is shared instead.
            if (FACEBOOK_APP_ID.isNotBlank()) {
                putExtra("source_application", FACEBOOK_APP_ID)
            }
            setPackage(packageName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        // The official sample grants the read permission on the URI
        // explicitly instead of only flagging the intent; do both.
        context.grantUriPermission(packageName, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val launched = runCatching { context.startActivity(intent) }.isSuccess
        if (!launched) {
            shareBakedStory(
                context, request, background, colorIndex, style, align,
                allCaps, packageName, onFailed,
            )
        }
    }
}

/**
 * The baked story frame, plain-shared into one app — the fallback when
 * the sticker API cannot be used.
 */
private suspend fun shareBakedStory(
    context: Context,
    request: LyricsShareRequest,
    background: LyricsShareBackground,
    colorIndex: Int,
    style: LyricsShareTextStyle,
    align: LyricsShareTextAlign,
    allCaps: Boolean,
    packageName: String,
    onFailed: () -> Unit,
) {
    val frame = runCatching {
        renderLyricsShareCard(context, request, true, background, colorIndex, style, align, allCaps)
    }.getOrNull() ?: run { onFailed(); return }
    val uri = cacheForSharing(context, frame, LYRICS_FILE_NAME)
        ?: run { onFailed(); return }
    val launched = runCatching {
        context.startActivity(sendIntent(uri).apply { setPackage(packageName) })
    }.isSuccess
    if (!launched) onFailed()
}

/** An app icon, drawn into a square bitmap for the targets row. */
private fun drawableToBitmap(drawable: Drawable): Bitmap {
    val size = 144
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, size, size)
    drawable.draw(canvas)
    return bitmap
}

/** One of the four edit icons: a circle over its one-word label. */
@Composable
private fun LyricsShareEditIcon(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.width(64.dp).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier.size(56.dp).clip(CircleShape)
                .background(
                    if (active) Color.White else Color.White.copy(alpha = 0.10f),
                )
                .border(
                    width = 1.dp,
                    color = if (active) Color.White else Color.White.copy(alpha = 0.18f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            fontWeight = FontWeight.W600,
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** One choice in a row of choices: solid when it is the one in use. */
@Composable
private fun LyricsSharePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(
                if (selected) Color.White else Color.White.copy(alpha = 0.10f),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.W800 else FontWeight.W600,
            color = if (selected) Color(0xFF121212) else Color.White.copy(alpha = 0.85f),
            maxLines = 1,
        )
    }
}

/** One small switch in the text panel: an icon and its current mode. */
@Composable
private fun LyricsShareIconPill(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.10f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        icon()
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.W600,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 1,
        )
    }
}

/**
 * Sends the drawn card to one app, or to the system chooser when
 * [packageName] is null. A direct target that disappears (uninstalled
 * mid-tap, or refusing the image) falls back to the chooser rather than
 * failing silently — the chooser is the escape hatch, not the default.
 */
private fun shareCard(
    context: Context,
    scope: CoroutineScope,
    bitmap: Bitmap?,
    packageName: String?,
    onFailed: () -> Unit,
) {
    val drawn = bitmap ?: return
    scope.launch {
        val uri = cacheForSharing(context, drawn, LYRICS_FILE_NAME)
        if (uri == null) {
            onFailed()
            return@launch
        }
        val intent = if (packageName == null) {
            Intent.createChooser(
                sendIntent(uri),
                context.getString(R.string.share_your_lyrics),
            )
        } else {
            sendIntent(uri).apply { setPackage(packageName) }
        }
        val launched = runCatching { context.startActivity(intent) }.isSuccess
        if (!launched) {
            runCatching {
                context.startActivity(
                    Intent.createChooser(
                        sendIntent(uri),
                        context.getString(R.string.share_your_lyrics),
                    ),
                )
            }.onFailure { onFailed() }
        }
    }
}

/**
 * The cache name, deliberately not the Replay's, so a replay share and a
 * lyrics share cannot overwrite each other while the receiving app is
 * still reading the first.
 */
private const val LYRICS_FILE_NAME = "lyrics.png"

/** The sticker's cache name — its own file, so it never collides with the picture. */
private const val LYRICS_STICKER_FILE_NAME = "lyrics-sticker.png"

/**
 * The Facebook App ID the story APIs file the share under — the name
 * the story is shared under, nothing more. It is a public identifier,
 * not a secret. The story intent goes out with or without it; if the
 * platform refuses a share with no ID, the launch fails and the story
 * targets fall back to the baked frame.
 */
private const val FACEBOOK_APP_ID = "1140297725055370"
