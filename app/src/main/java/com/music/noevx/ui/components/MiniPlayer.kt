package com.music.noevx.ui.components

import com.music.noevx.ui.icons.SfIcons

import com.music.noevx.R

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.music.noevx.data.model.ROW_ART_PX
import com.music.noevx.data.model.Song
import com.music.noevx.data.model.artworkAt
import com.music.noevx.data.settings.AppSettings
import com.music.noevx.playback.PlaybackPosition
import com.music.noevx.sharedui.resources.Res as SharedRes
import com.music.noevx.sharedui.resources.ic_player_next
import com.music.noevx.sharedui.resources.ic_player_previous
import com.music.noevx.ui.components.thumbnailBorder
import com.music.noevx.ui.haptics.Haptic
import com.music.noevx.ui.haptics.rememberHaptics
import com.music.noevx.ui.player.PlayerDock
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sqrt

/**
 * The transport buttons' touch target. Material's default 48dp is what a bar
 * this slim is really made of, so it sets the height on its own.
 */
private val GLYPH_SLOT = 40.dp

/**
 * The play and skip glyphs themselves.
 *
 * Deliberately grown inside [GLYPH_SLOT] rather than by growing the slot: the
 * slot is level with the 40dp artwork opposite it, and it is the taller of the
 * two that sets the row's height — so a bigger slot would make the whole bar
 * taller, which is not what a bigger glyph is being asked for. At 32 there is
 * still 4dp of clearance to the slot's edge on every side.
 */
private val GLYPH_SIZE = 32.dp

/** The spinner that stands in for the play glyph, kept in proportion to it. */
private val SPINNER_SIZE = 22.dp

/**
 * The gap between the two transport controls.
 *
 * Material asks for at least 8dp between adjacent touch targets, and these had
 * none: two [GLYPH_SLOT] boxes sharing an edge, so the boundary between "pause"
 * and "skip" was a line with nothing either side of it. What space there looked
 * to be was only the margin each glyph keeps inside its own slot, and a thumb
 * lands on a target's edge far more often than it lands on a glyph's.
 *
 * Taken from the title's width rather than the bar's height, so nothing above
 * or below it moves.
 */
private val TRANSPORT_GAP = 8.dp

/**
 * Vertical padding, which with the 40dp artwork sets the bar's height at 56dp
 * and so its pill radius at 28.
 */
private val ROW_PADDING_VERTICAL = 8.dp

/**
 * Horizontal padding, deliberately larger than the vertical.
 *
 * A pill's ends are semicircles, so the edge nearest the artwork is not the
 * one beside it but the one curving away above and below it. At the artwork's
 * top corner that edge has already come 8.4dp in from the left — level with
 * where square corners would have put the whole side. Padding the ends by the
 * vertical figure would leave the artwork touching the curve; 12 clears it
 * with room, and reads as centred rather than jammed into the round.
 */
private val ROW_PADDING_HORIZONTAL = 12.dp

/**
 * The artwork's corner, on the 8dp every other thumbnail in the app carries.
 *
 * It used to be 7, picked so the bar's corner could sit concentric with it.
 * A pill has no corner to be concentric with — its radius is whatever half the
 * height happens to be — so that constraint is gone and the artwork can go
 * back to matching [SongRow].
 */
private val ART_CORNER = 8.dp

/**
 * Distance that makes a horizontal drag deliberate — now only the gate on a
 * locked party guest's swipe being answered with the host notice, since an
 * unlocked sideways drag closes the player instead (see [DISMISS_FRACTION]).
 */
private val TRACK_SWIPE_THRESHOLD = 72.dp

/** Share of the bar's own width a sideways drag has to cover to close the player. */
private const val DISMISS_FRACTION = 0.5f

/**
 * How much further a drag may go sideways than up and still be a pull. A
 * thumb swiping up from the bottom of the screen travels on an arc, and judged
 * level, 1:1, a good share of real pulls came out sideways — too short to skip
 * a track, so they did nothing at all. Steeper than about 34 degrees above
 * level is a pull.
 */
private const val PULL_BIAS = 1.5f

/**
 * The finger distance over which the bar's own rise slows to about half its
 * starting rate. It is the player that follows the finger; the bar gives a
 * little and then less, so the pull visibly takes hold of something before
 * the player has come up over it.
 */
private val PULL_LIFT_EASE = 72.dp

/** The bar's rise per pixel of finger as a pull starts. */
private const val PULL_LIFT_RATE = 0.5f

/**
 * How far the bar rises for [pulled] pixels of finger: [PULL_LIFT_RATE] of the
 * finger to begin with, slowing the further it goes — a rubber band with no
 * end to it, so the bar keeps creeping up for as long as the finger does
 * rather than meeting a ceiling. Its rate is RATE / sqrt(1 + pulled / ease).
 */
private fun pullLift(pulled: Float, ease: Float): Float =
    if (pulled <= 0f || ease <= 0f) {
        0f
    } else {
        PULL_LIFT_RATE * 2f * ease * (sqrt(1f + pulled / ease) - 1f)
    }

/**
 * Pulling the mini player up into the full player, the way the full player is
 * pulled back down into it: the player follows the finger the whole way, and
 * on release carries on to whichever end the gesture meant — open for a flick
 * upwards or for most of the way up, closed for anything less.
 *
 * Implemented by the host, which owns the player's sheet.
 */
interface MiniPlayerPull {
    /** The finger moved this far, in pixels — negative is upwards. */
    fun drag(delta: Float)

    /** The finger lifted, moving this fast in pixels a second. */
    fun release(velocity: Float)
}

/**
 * Both of the bar's drags, for both mini-player materials: sideways to close
 * the player ([onDismiss]) and up into the player through [pull].
 *
 * One detector rather than one per axis, so a gesture is decided once, by the
 * way it is heading as it passes the touch slop. Two detectors raced each
 * other to their own axis's slop, and the sideways one was asked first — see
 * [PULL_BIAS] for what that did to pulls. The tap to expand is left to the
 * clickable, and is cancelled by this consuming the drag, as it was before.
 *
 * Under a pull the bar itself rises with it, less and less ([pullLift]), so this goes
 * where the bar's own transforms start: the finger is read outside that lift,
 * so a rising bar doesn't take distance off the finger it is following.
 *
 * Sideways, the bar follows the finger. Falling short of [DISMISS_FRACTION]
 * of its own width it springs back; past it, it is carried the rest of the
 * way out before [onDismiss] lands, because the dismiss clears the queue and
 * takes the bar off screen — the leaving has to be finished first. Skipping
 * tracks sideways is the full player's artwork's gesture; the bar's own
 * transport has buttons for it now.
 */
@Composable
internal fun Modifier.miniPlayerGestures(
    pull: MiniPlayerPull?,
    onDismiss: () -> Unit,
    /** Listening in a party whose host holds the controls. Swipes say so instead of acting. */
    locked: Boolean = false,
    onBlocked: () -> Unit = {},
): Modifier {
    // Playback state updates can recompose the bar while a finger is down.
    // Keep the gesture coroutine alive through those updates while still
    // dispatching to the latest controller callbacks when the drag finishes.
    val currentPull by rememberUpdatedState(pull)
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val currentLocked by rememberUpdatedState(locked)
    val currentOnBlocked by rememberUpdatedState(onBlocked)
    val scope = rememberCoroutineScope()
    // Read at draw only, in the layer below: a pull or a sideways drag moves
    // the bar without recomposing it.
    val lift = remember { mutableFloatStateOf(0f) }
    val settle = remember { arrayOfNulls<Job>(1) }
    val slide = remember { mutableFloatStateOf(0f) }
    val slideSettle = remember { arrayOfNulls<Job>(1) }
    return pointerInput(Unit) {
        val trackThreshold = TRACK_SWIPE_THRESHOLD.toPx()
        val liftEase = PULL_LIFT_EASE.toPx()
        val barWidth = size.width.toFloat()
        val maxVelocity = viewConfiguration.maximumFlingVelocity
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val pointer = down.id
            // Up to the slop: which way this is heading, or nothing at all.
            var start: PointerInputChange? = null
            var vertical = false
            while (start == null) {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == pointer }
                    ?: return@awaitEachGesture
                // Lifted inside the slop is a tap, and the tap is the clickable's.
                if (!change.pressed || change.isConsumed) return@awaitEachGesture
                val moved = change.position - down.position
                if (moved.getDistance() < viewConfiguration.touchSlop) continue
                vertical = moved.y < 0f && abs(moved.x) < -moved.y * PULL_BIAS
                // Downwards has nothing to do on the bar, and nor has a pull
                // with no player to pull: left as they always were, a drag that
                // ends inside the bar still counts as its tap.
                if (!vertical && abs(moved.x) < abs(moved.y)) return@awaitEachGesture
                if (vertical && currentPull == null) return@awaitEachGesture
                change.consume()
                start = change
            }
            val slopped = start ?: return@awaitEachGesture

            if (!vertical) {
                if (currentLocked) {
                    // A guest's sideways drag goes nowhere and moves nothing:
                    // the bar stays put, and a deliberate one is answered with
                    // the host notice once the finger lifts.
                    var dragged = slopped.position.x - down.position.x
                    // Read before consuming: a consumed change reports no movement.
                    val finished = drag(pointer) { change ->
                        dragged += change.positionChange().x
                        change.consume()
                    }
                    if (finished && abs(dragged) >= trackThreshold) currentOnBlocked()
                    return@awaitEachGesture
                }
                slideSettle[0]?.cancel()
                // Measured from here rather than from the touch down, for the
                // same reason the pull measures from here: the bar starts
                // from nothing, so it never jumps by the slop in its first
                // frame of travel.
                var slid = 0f
                val finished = drag(pointer) { change ->
                    slid += change.positionChange().x
                    change.consume()
                    slide.floatValue = slid
                }
                if (finished && barWidth > 0f && abs(slid) >= barWidth * DISMISS_FRACTION) {
                    // Out the way it was heading, then the dismiss: it clears
                    // the queue, the song goes and the bar goes with it, so
                    // the callback waits for the leaving to finish.
                    val from = slid
                    val out = if (slid < 0f) -barWidth else barWidth
                    slideSettle[0] = scope.launch {
                        animate(
                            initialValue = from,
                            targetValue = out,
                            animationSpec = tween(durationMillis = 160),
                        ) { value, _ -> slide.floatValue = value }
                        currentOnDismiss()
                    }
                } else {
                    // Fell short, or the gesture was taken away: spring home.
                    val from = slide.floatValue
                    slideSettle[0] = scope.launch {
                        animate(
                            initialValue = from,
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = 0.65f,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                        ) { value, _ -> slide.floatValue = value }
                    }
                }
                return@awaitEachGesture
            }

            val target = currentPull ?: return@awaitEachGesture
            settle[0]?.cancel()
            val tracker = VelocityTracker()
            tracker.addPointerInputChange(down)
            tracker.addPointerInputChange(slopped)
            // The player gets all of it from the touch down, slop included, so
            // it starts out level with the finger. The bar starts from here,
            // from nothing: lifted by the slop as well, it jumped a few pixels
            // in one frame before it began to follow.
            target.drag(slopped.position.y - down.position.y)
            var pulled = 0f
            val finished = drag(pointer) { change ->
                val delta = change.positionChange().y
                change.consume()
                tracker.addPointerInputChange(change)
                pulled -= delta
                target.drag(delta)
                lift.floatValue = pullLift(pulled, liftEase)
            }
            target.release(
                if (finished) tracker.calculateVelocity().y.coerceIn(-maxVelocity, maxVelocity) else 0f,
            )
            // Let go, the bar springs home: under the player on its way up, or
            // in full view if the pull fell short and the player went back.
            val from = lift.floatValue
            settle[0] = scope.launch {
                animate(
                    initialValue = from,
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.65f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ) { value, _ -> lift.floatValue = value }
            }
        }
    }.graphicsLayer {
        translationY = -lift.floatValue
        translationX = slide.floatValue
    }
}

/**
 * The mini player's cover as one end of the player opening and closing — see
 * [PlayerDock]. Shared by both mini-player materials.
 *
 * Reports where it is on being placed, and nothing more: the coordinates are
 * the same object for as long as the cover is on screen, and the player turns
 * them into a position only on the frames it is actually flying to them, so a
 * bar folding and unfolding on every scroll pays nothing for this.
 *
 * Stands aside while the player's own artwork is on its way to or from here.
 * Read at draw, off the sheet's offset — a layer property per frame of the
 * sheet's travel, never a recomposition of the bar.
 */
@Composable
internal fun Modifier.playerDockArt(dock: PlayerDock?, corner: Dp): Modifier {
    if (dock == null) return this
    val placed = remember { arrayOfNulls<LayoutCoordinates>(1) }
    DisposableEffect(dock) {
        onDispose { placed[0]?.let(dock::releaseMiniArt) }
    }
    return this
        .onPlaced { coordinates ->
            placed[0] = coordinates
            dock.reportMiniArt(coordinates, corner)
        }
        .graphicsLayer { alpha = if (dock.coversMiniArt) 0f else 1f }
}

/** The progress ring's stroke — thin enough to read as a rim, not a border. */
private val RING_STROKE = 2.5.dp

/** The breathing room between the artwork's edge and the ring around it. */
private val RING_GAP = 2.dp

/** The pastel pair the ring's progress is drawn in — the logo's gradient. */
private val RING_GRADIENT_START = Color(0xFF7FDBE0)
private val RING_GRADIENT_END = Color(0xFFA9E8B8)

/**
 * A rounded-rect path that starts at the top centre and runs clockwise, so a
 * [PathMeasure] segment of it is the playhead's progress starting where a
 * listener expects a ring to start. Built by hand rather than taken from
 * [Path.addRoundRect], whose own starting point is the platform's business.
 */
private fun progressRingPath(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    radius: Float,
): Path {
    val r = radius.coerceAtMost(min(right - left, bottom - top) / 2f)
    return Path().apply {
        moveTo((left + right) / 2f, top)
        lineTo(right - r, top)
        arcTo(Rect(right - 2f * r, top, right, top + 2f * r), -90f, 90f, false)
        lineTo(right, bottom - r)
        arcTo(Rect(right - 2f * r, bottom - 2f * r, right, bottom), 0f, 90f, false)
        lineTo(left + r, bottom)
        arcTo(Rect(left, bottom - 2f * r, left + 2f * r, bottom), 90f, 90f, false)
        lineTo(left, top + r)
        arcTo(Rect(left, top, left + 2f * r, top + 2f * r), 180f, 90f, false)
        close()
    }
}

/**
 * The artwork wearing its progress as a ring — what a bar this slim has
 * instead of a progress bar.
 *
 * A rounded rect rather than a circle, hugging the artwork's own shape: the
 * app's artwork is a rounded square on every surface, and a circle around it
 * would leave the corners reading as an accident. The ring is the brand
 * gradient over a faint full track, with a rounded cap at the playhead.
 *
 * The progress is read in the draw phase only, off the shared
 * [PlaybackPosition]: its ticks redraw this ring and nothing else — the bar
 * around it is never recomposed by them, which is the whole reason the
 * playhead is carried the way it is. [durationMs] settles once per track, so
 * it travels as an ordinary argument.
 *
 * The ring stands aside with the artwork while the player's own cover is
 * flying to or from it — see [playerDockArt], whose layer does the same for
 * the image inside.
 */
@Composable
internal fun RingedArtwork(
    position: PlaybackPosition?,
    durationMs: Long,
    artSize: Dp,
    corner: Dp,
    dock: PlayerDock?,
    modifier: Modifier = Modifier,
    artwork: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(artSize + (RING_GAP + RING_STROKE) * 2)
            .graphicsLayer { alpha = if (dock?.coversMiniArt == true) 0f else 1f }
            .drawWithContent {
                val strokePx = RING_STROKE.toPx()
                val inset = RING_GAP.toPx() + strokePx / 2f
                val path = progressRingPath(
                    left = inset,
                    top = inset,
                    right = size.width - inset,
                    bottom = size.height - inset,
                    radius = (corner + RING_GAP + RING_STROKE / 2).toPx(),
                )
                // The track the progress runs on: the whole ring, faintly.
                drawPath(
                    path = path,
                    color = Color.White.copy(alpha = 0.15f),
                    style = Stroke(width = strokePx),
                )
                val progress = if (position != null && durationMs > 0L) {
                    (position.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }
                if (progress > 0f) {
                    val measure = PathMeasure()
                    measure.setPath(path, false)
                    val segment = Path()
                    measure.getSegment(0f, measure.length * progress, segment, true)
                    drawPath(
                        path = segment,
                        brush = Brush.linearGradient(
                            colors = listOf(RING_GRADIENT_START, RING_GRADIENT_END),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        ),
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                }
                drawContent()
            },
        contentAlignment = Alignment.Center,
    ) {
        artwork()
    }
}

/** The share of the surface colour the mini player's frost lays over its blur. */
private const val FROST_TINT_ALPHA = 0.45f

/** How hard the backdrop is smeared under the mini player. */
private val FROST_BLUR_RADIUS = 28.dp

/**
 * The mini player's material: a Telegram-style frost, not one of the
 * [HazeMaterials] presets. `thin` lays the surface down at 0.6–0.65 alpha
 * over a 24dp blur, which reads as a solid bar that happens to be blurred
 * behind; this drops the tint under half and widens the blur, so the page
 * behind visibly smears through and the bar reads as glass first. The
 * background colour stays the full surface — it is what Haze draws where it
 * cannot sample, and what the hairline border and the text sit against over
 * the brightest artwork.
 */
internal fun miniPlayerFrost(surface: Color): HazeStyle = HazeStyle(
    backgroundColor = surface,
    tint = HazeTint(surface.copy(alpha = FROST_TINT_ALPHA)),
    blurRadius = FROST_BLUR_RADIUS,
    noiseFactor = 0f,
)

/** Frosted mini player that rides just above the floating tab bar. */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun MiniPlayer(
    song: Song,
    isPlaying: Boolean,
    isLoading: Boolean,
    hazeState: HazeState,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onExpand: () -> Unit,
    /** @see com.music.noevx.data.listentogether.ListenTogether.State.controlsLocked */
    controlsLocked: Boolean = false,
    onBlockedControl: () -> Unit = {},
    /** Where the player's artwork lands when it closes into this bar. */
    dock: PlayerDock? = null,
    /** Dragging the bar up into the player. */
    pull: MiniPlayerPull? = null,
    /** A sideways swipe past halfway: stop playback and clear the queue. */
    onDismiss: () -> Unit = {},
    /** The shared playhead, drawn as the artwork's progress ring. */
    position: PlaybackPosition? = null,
    /** The playing track's length, settling once per track. */
    durationMs: Long = 0L,
    modifier: Modifier = Modifier,
) {
    val reduceDynamicBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val solidDynamic by AppSettings.solidDynamic.collectAsStateWithLifecycle()
    // Solid dynamic, same cover tint as the tab bar below.
    val palette = com.music.noevx.ui.theme.rememberArtworkPalette(song.thumbnailUrl)
    val solidContainer = if (solidDynamic && song.thumbnailUrl != null) {
        palette.elevated
    } else {
        MaterialTheme.colorScheme.surface
    }
    val haptics = rememberHaptics()
    // percent rather than a dp figure, so the corner stays exactly half the
    // height if the row's contents ever change it — which is what keeps a pill
    // a pill instead of a rounded rectangle. Same idiom as [FloatingBottomBar]
    // directly below it, so the two shapes are the same family.
    val shape = RoundedCornerShape(percent = 50)
    Box(
        modifier = modifier
            .padding(horizontal = BAR_GUTTER)
            // Ahead of the surface, so a pull lifts the whole of it, frost and all.
            .miniPlayerGestures(
                pull = pull,
                onDismiss = onDismiss,
                locked = controlsLocked,
                onBlocked = onBlockedControl,
            )
            .clip(shape)
            .then(
                if (reduceDynamicBlur) {
                    Modifier.background(solidContainer)
                } else {
                    Modifier.optimizedHazeEffect(
                        state = hazeState,
                        style = miniPlayerFrost(MaterialTheme.colorScheme.surface),
                    )
                },
            )
            .border(0.5.dp, Color.White.copy(alpha = 0.10f), shape)
            // Deliberately silent: the whole bar is the target, so it catches
            // stray taps meant for the page behind it, and the sheet rising is
            // its own confirmation. The glyphs on it still buzz.
            .clickable(onClick = onExpand),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = ROW_PADDING_HORIZONTAL,
                    vertical = ROW_PADDING_VERTICAL,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RingedArtwork(
                position = position,
                durationMs = durationMs,
                artSize = 40.dp,
                corner = ART_CORNER,
                dock = dock,
            ) {
                AsyncImage(
                    model = rememberRemoteArtworkUrl(song)?.artworkAt(ROW_ART_PX),
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .playerDockArt(dock, ART_CORNER)
                        .clip(RoundedCornerShape(ART_CORNER))
                        .thumbnailBorder(RoundedCornerShape(ART_CORNER))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                ExplicitSongTitle(
                    song = song,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            // Faded and inert while the host holds the controls, the same
            // treatment the skip-forward beside it has always had.
            IconButton(
                onClick = {
                    haptics.play(Haptic.SkipPrevious)
                    onPrevious()
                },
                enabled = !controlsLocked,
                modifier = Modifier.size(GLYPH_SLOT),
            ) {
                MiniPlayerPreviousGlyph(
                    tint = MaterialTheme.colorScheme.onBackground
                        .copy(alpha = if (controlsLocked) 0.3f else 1f),
                )
            }
            Spacer(Modifier.width(TRANSPORT_GAP))
            if (isLoading) {
                Box(Modifier.size(GLYPH_SLOT), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onBackground,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(SPINNER_SIZE),
                    )
                }
            } else {
                IconButton(
                    onClick = {
                        haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                        onPlayPause()
                    },
                    modifier = Modifier.size(GLYPH_SLOT),
                ) {
                    Icon(
                        imageVector = if (isPlaying) SfIcons.Pause else SfIcons.Play,
                        contentDescription = stringResource(if (isPlaying) R.string.pause else R.string.play),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(GLYPH_SIZE),
                    )
                }
            }
            Spacer(Modifier.width(TRANSPORT_GAP))
            // Faded and inert rather than removed while the host holds the
            // controls, so the bar keeps its shape — see [controlsLocked].
            IconButton(
                onClick = {
                    haptics.play(Haptic.SkipNext)
                    onNext()
                },
                enabled = !controlsLocked,
                modifier = Modifier.size(GLYPH_SLOT),
            ) {
                MiniPlayerNextGlyph(
                    tint = MaterialTheme.colorScheme.onBackground
                        .copy(alpha = if (controlsLocked) 0.3f else 1f),
                )
            }
        }
    }
}

/**
 * The full player's skip-forward glyph, at the mini player's scale.
 *
 * Sized against the play glyph beside it the way the full player sizes it
 * against its own play button — about half as wide again and two thirds as
 * tall — and squashed by the same 0.85, so the two players' next buttons
 * read as one glyph at two sizes. Shared with the glass bar's docked player.
 */
@Composable
internal fun MiniPlayerNextGlyph(tint: Color) {
    Icon(
        painter = painterResource(SharedRes.drawable.ic_player_next),
        contentDescription = stringResource(R.string.widget_next),
        tint = tint,
        modifier = Modifier
            .size(NEXT_GLYPH_SIZE)
            .graphicsLayer { scaleY = 0.85f },
    )
}

/**
 * The full player's skip-back glyph, at the mini player's scale.
 *
 * Its own vector rather than [MiniPlayerNextGlyph] flipped: the two drawable
 * files are a drawn pair on the same canvas, so the previous button matches
 * the full player's instead of reading as the next button in a mirror.
 */
@Composable
internal fun MiniPlayerPreviousGlyph(tint: Color) {
    Icon(
        painter = painterResource(SharedRes.drawable.ic_player_previous),
        contentDescription = stringResource(R.string.widget_previous),
        tint = tint,
        modifier = Modifier
            .size(NEXT_GLYPH_SIZE)
            .graphicsLayer { scaleY = 0.85f },
    )
}

private val NEXT_GLYPH_SIZE = 25.dp
