// RevealOnAppear.kt — rows fading and sliding up the first time they show,
// adapted from Mochy Music (GPL-3.0, github.com/realidkroo/mochy-music):
// ui/component/RevealOnAppear.kt, re-read in Noevx's own materials.
//
// Mochy times its burst window with android.os.SystemClock; sharedUi is
// multiplatform, so the window is timed with kotlin.time instead. The
// bones-to-content crossfade (Mochy's RevealWhenLoaded) is not carried over:
// Home's loading state is list-level (skeletons swap for shelves wholesale),
// so the per-row reveal is the animation this page gets.

package com.music.noevx.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

private val RevealEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private const val RevealFadeInMs = 520
private val RevealSlideDistance = 20.dp

// Reveals that start together (a whole page of rows landing at once) go one
// after another.
private val BurstWindow = 120.milliseconds
private const val BurstStepMs = 60
private const val BurstMaxSteps = 6

/**
 * Which keys already played their reveal. Kept with rememberSaveable so
 * coming back to a screen (or scrolling a row back in) doesn't animate
 * everything a second time. The burst clock is transient — a restored state
 * starts a fresh burst.
 */
@Stable
class RevealSeenState(initial: Collection<String> = emptyList()) {
    private val seen = HashSet(initial)
    fun hasSeen(key: String) = key in seen
    fun markSeen(key: String) {
        seen.add(key)
    }

    private var burstStartedAt = TimeSource.Monotonic.markNow()
    private var burstCount = 0

    /** How long this reveal waits for the ones that started with it. */
    internal fun nextBurstDelay(): Int {
        val now = TimeSource.Monotonic.markNow()
        if (now - burstStartedAt > BurstWindow) {
            burstStartedAt = now
            burstCount = 0
        }
        return min(burstCount++, BurstMaxSteps) * BurstStepMs
    }

    companion object {
        val Saver: Saver<RevealSeenState, ArrayList<String>> = Saver(
            save = { ArrayList(it.seen) },
            restore = { RevealSeenState(it) },
        )
    }
}

@Composable
fun rememberRevealSeenState(): RevealSeenState =
    rememberSaveable(saver = RevealSeenState.Saver) { RevealSeenState() }

/**
 * Fades and slides an item up the first time it shows for [key]. [enabled]
 * holds it hidden until something else is ready without losing the only-once
 * part. With [cascade], items that appear together take turns instead of all
 * moving at once.
 */
@Composable
fun Modifier.revealOnAppear(
    key: String,
    seenState: RevealSeenState,
    enabled: Boolean = true,
    delayMillis: Int = 0,
    cascade: Boolean = false,
): Modifier {
    val alreadySeen = remember(key) { seenState.hasSeen(key) }
    if (alreadySeen) return this

    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key, enabled) {
        if (!enabled) return@LaunchedEffect
        // Marked up front: a fast fling that disposes the row mid-animation
        // shouldn't replay it later.
        seenState.markSeen(key)
        val wait = delayMillis + if (cascade) seenState.nextBurstDelay() else 0
        progress.animateTo(1f, tween(RevealFadeInMs, delayMillis = wait, easing = RevealEasing))
    }

    val slidePx = with(LocalDensity.current) { RevealSlideDistance.toPx() }
    return graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * slidePx
        // Faded per draw: as a buffer every revealing card was a gpu layer of
        // its own for half a second, dozens at once in a fling.
        compositingStrategy = CompositingStrategy.ModulateAlpha
    }
}

/** How far a row's reveal is staggered behind the one above it, at most. */
fun revealCascadeDelay(index: Int): Int = min(index, 4) * 60
