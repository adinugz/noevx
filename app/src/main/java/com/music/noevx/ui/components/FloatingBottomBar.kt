package com.music.noevx.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import kotlin.math.roundToInt
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.noevx.data.settings.AppSettings
import com.music.noevx.ui.haptics.Haptic
import com.music.noevx.ui.haptics.rememberHaptics
import com.music.noevx.ui.theme.AccentPastel
import com.music.noevx.ui.theme.rememberArtworkPalette
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import kotlin.math.roundToInt

data class BottomTab(
    val label: String,
    val icon: ImageVector,
)

/**
 * The gap between the pill's glass edge and the tabs inside it.
 *
 * 8dp on every side, matching [PILL_VERTICAL_INSET]: the pill sits as far
 * from the wrapper's ends as from its top and bottom, so the selection
 * reads centred rather than pinched at the sides.
 *
 * Shared with [GlassNavBar], which is meant to measure the same as this bar
 * rather than merely near it.
 */
internal val PILL_INSET = 4.dp

/**
 * How far the floating bars stand off the bottom edge: the system navigation
 * bar's inset, but never less than a gesture bar's.
 *
 * With the gesture hint (or the navigation bar itself) switched off that inset
 * is zero, and the tab bar dropped onto the screen's very edge. It keeps the
 * height it has with the hint showing instead. Three-button navigation is
 * taller than the floor, so it still wins there.
 */
internal val floatingBarInsets: WindowInsets
    @Composable get() = WindowInsets.navigationBars.union(WindowInsets(bottom = GESTURE_BAR_FLOOR))

/** A gesture bar's inset — 45px at the test phone's 3x density. */
private val GESTURE_BAR_FLOOR = 15.dp

/**
 * Each tab's own vertical padding, and the counterweight to [PILL_INSET].
 *
 * The pill has no height of its own — it is whatever its contents come to — so
 * taking 2dp off the inset above would have shortened the whole bar by 4. The
 * same 2dp is added back here instead, which leaves the bar's outer height
 * exactly where it was and moves the boundary rather than the bar. The two
 * numbers are a pair: change one and the bar's height moves unless the other
 * moves against it.
 */
internal val TAB_VERTICAL_PADDING = 5.dp

/** The gap between a tab's glyph and its label, in both bars. */
internal val TAB_ICON_LABEL_GAP = 2.dp

/**
 * The spring the glass bar's selection and glyphs travel on.
 *
 * Damping 0.72 rather than the 0.5 it was: half-damped overshoots two or three
 * times, and a run of diminishing bounces is what makes a control read as a
 * spring rather than as a material. This settles on the second approach — one
 * soft pass beyond the mark and done — which is the difference between bouncy
 * and alive.
 *
 * Stiffness 320 puts the whole movement at roughly a third of a second, quick
 * enough that the tap and the arrival feel like one event.
 */
internal val GlassSpring = spring<Float>(dampingRatio = 0.42f, stiffness = 380f)

/**
 * The classic bar's height, and so its stadium corner.
 *
 * 64dp to stand level with the mini player above it: at 72 the bar read
 * taller than the player it sits under. The stack measures this bar's
 * height at runtime (floatingBarsHeight), so the page's bottom padding
 * and the mini player follow the new height with no other change.
 */
private val BAR_HEIGHT = 64.dp

/**
 * Search's circle, standing beside the pill rather than a quarter of it.
 *
 * The bar's own height, so the two stand level: at 60dp the circle sat 6dp
 * short of the pill's top and bottom edge, and the row read as uneven.
 */
private val SEARCH_CIRCLE_SIZE = BAR_HEIGHT

/** The sliding pill's height inside the bar: the bar's, less this top and bottom. */
private val PILL_VERTICAL_INSET = 8.dp

/** A tab slot's touch target, and the width its glyph centres on. */
private val SLOT_SIZE = 48.dp

/** The sliding pill's share of the bar's width, before the clamps below. */
private const val PILL_WIDTH_FRACTION = 0.58f
private val PILL_WIDTH_MIN = 150.dp
private val PILL_WIDTH_MAX = 200.dp

/**
 * Where the sliding pill's left edge rests, as a share of the bar's width,
 * per selected tab. Measured geometry rather than derived: the pill is wide
 * enough that dividing the bar into equal slots and centring it on the
 * selected one would push it past the bar's ends at both extremes, and the
 * middle position sits a shade right of centre — the price of the pill
 * carrying a label beside its glyph.
 */
private val PILL_X_FRACTIONS = listOf(0.05f, 0.235f, 0.41f)

/**
 * Where each tab's glyph centre rests, as a share of the bar's width, per
 * selected tab (the outer list) and per tab (the inner). The selected tab's
 * centre is its pill's centre; the other two cluster in the space the pill
 * leaves, so the row rearranges itself around the selection instead of the
 * pill sliding over a fixed row.
 */
private val ICON_CENTER_FRACTIONS = listOf(
    listOf(0.32f, 0.68f, 0.85f),
    listOf(0.15f, 0.50f, 0.85f),
    listOf(0.15f, 0.33f, 0.68f),
)

/** The sliding pill's fill: the brand pastel, laid translucent over the frost. */
private const val PILL_FILL_ALPHA = 0.55f

/** What rides on the pastel: a deep ink of the same hue, legible in both themes. */
private val PILL_CONTENT_COLOR = Color(0xFF07332E)

/** The classic stack's frost, shared by the pill and Search's circle. */
private fun classicBarFrost(surface: Color): HazeStyle = HazeStyle(
    backgroundColor = surface,
    tint = HazeTint(surface.copy(alpha = 0.45f)),
    blurRadius = 28.dp,
    noiseFactor = 0f,
)

/**
 * The classic bar's material on [shape]: the clip lands BEFORE the effect, so
 * the blur is cut to the shape instead of bleeding past it as a rectangle, and
 * the hairline edge the bars wear goes over both. The same three materials
 * the bar has always had — solid under "reduce dynamic blur", liquid glass
 * where it is supported and switched on, the tuned Haze frost otherwise.
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
private fun Modifier.barSurface(
    shape: RoundedCornerShape,
    hazeState: HazeState,
    reduceDynamicBlur: Boolean,
    useGlass: Boolean,
    container: Color,
): Modifier = clip(shape)
    .then(
        when {
            reduceDynamicBlur -> Modifier.background(container, shape)
            useGlass -> Modifier.liquidGlass(shape = shape)
            else -> Modifier.optimizedHazeEffect(
                state = hazeState,
                style = classicBarFrost(container),
            )
        },
    )
    .border(GLASS_EDGE_WIDTH, GLASS_EDGE_COLOR, shape)

/**
 * The classic floating tab bar, in the arrangement the listener's other app
 * proved out: a frosted pill holding every tab but Search, and Search
 * standing alone as a frosted circle of its own beside it.
 *
 * Inside the pill the motion is the point. One accent pill SLIDES to the
 * selected tab on a 375ms fast-out-slow-in tween, carrying that tab's glyph
 * and label with it, the label crossfading and shifting as it travels. The
 * tabs' own glyphs are not fixed to slots: their centres are shares of the
 * bar's width that depend on the selection, animated on the same spec, so the
 * unselected two cluster into whatever space the pill has left them. The
 * selected tab's own glyph fades out under its pill — the pill is already
 * carrying it, and two of the same glyph a label's width apart would read as
 * a printing error.
 *
 * The bar's own gestures are gone with the arrangement: there is no row of
 * equal slots left to drag an indicator along, and the pill's travel is the
 * tap's answer. (The glass bar keeps its drag; its pill is a different
 * mechanism, owned by its library.)
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun FloatingBottomBar(
    tabs: List<BottomTab>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    hazeState: HazeState,
    /**
     * The tab standing alone as a circle beside the pill — Search, picked by
     * identity from the caller (TAB_SEARCH), not by position: the tab list
     * order changed with the search+grid merge and the last tab is Library
     * now. Defaults to the last tab for other callers.
     */
    standaloneIndex: Int = tabs.lastIndex,
    /** The playing track's cover: Solid wears its colour, Frost/Glass sample. */
    artworkUrl: String? = null,
    modifier: Modifier = Modifier,
) {
    if (tabs.size < 2) return
    val reduceDynamicBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val solidDynamic by AppSettings.solidDynamic.collectAsStateWithLifecycle()
    // Solid dynamic: the bar takes the cover's own elevated tint instead of
    // the flat theme surface. Frost and Glass keep sampling what is behind.
    val palette = rememberArtworkPalette(artworkUrl)
    val container = if (reduceDynamicBlur && solidDynamic && artworkUrl != null) {
        palette.elevated
    } else {
        MaterialTheme.colorScheme.surface
    }
    val useGlass = LocalLiquidGlassEnabled.current && isGlassSupported()
    val reduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val haptics = rememberHaptics()

    // The standalone circle is Search, picked by identity rather than by
    // position: the tab list order changed with the search+grid merge and
    // the last tab is Library now. The pill holds every other tab, in order.
    val searchIndex = standaloneIndex.coerceIn(0, tabs.lastIndex)
    val pillTabIndices = remember(tabs, searchIndex) { tabs.indices.filter { it != searchIndex } }
    val pillTabs = remember(tabs, searchIndex) { pillTabIndices.map { tabs[it] } }
    val searchTab = tabs[searchIndex]
    val searchSelected = selectedIndex == searchIndex

    // Where the pill rests. While Search is the page on screen no pill tab is
    // selected, and the pill keeps the tab the listener came from rather than
    // snapping home — Search is a visit, not a move.
    var lastPillIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(selectedIndex) {
        val pillPos = pillTabIndices.indexOf(selectedIndex)
        if (pillPos >= 0) lastPillIndex = pillPos
    }
    val pillIndex =
        pillTabIndices.indexOf(selectedIndex).takeIf { it >= 0 }
            ?: lastPillIndex.coerceIn(0, pillTabs.lastIndex)

    // The travel the pill and the glyph centres share, so the row and the
    // pill arrive together. "Reduce animation" keeps the promise it makes
    // everywhere else: the tap lands at once.
    val travelSpec: AnimationSpec<Dp> =
        if (reduceAnimation) snap() else tween(durationMillis = 375, easing = FastOutSlowInEasing)

    val pillShape = RoundedCornerShape(percent = 50)
    // A real glass pill samples whatever is behind it, so a fixed grey can
    // lose contrast against it; glass mode reads black or white off the
    // surface instead, as it did before. See [glassContentColor].
    val unselectedTint = if (useGlass) {
        glassContentColor().copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    // Original bar, Podcast gone: Beranda + Pustaka keep their original
    // slot width in one pill, Search keeps its own circle beside it, and
    // the three together centre on screen.
    BoxWithConstraints(
        modifier = modifier
            .windowInsetsPadding(floatingBarInsets)
            .padding(horizontal = BAR_GUTTER)
            .padding(bottom = 2.dp)
            .fillMaxWidth()
            .height(BAR_HEIGHT),
    ) {
        val slotWidth = (maxWidth - SEARCH_CIRCLE_SIZE - 8.dp - PILL_INSET * 2) / 3
        val pillWidth = slotWidth * pillTabs.size + PILL_INSET * 2
        val clusterInset = ((maxWidth - (pillWidth + 8.dp + SEARCH_CIRCLE_SIZE)) / 2)
            .coerceAtLeast(0.dp)
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = clusterInset)
                .width(pillWidth)
                .height(BAR_HEIGHT)
                .barSurface(pillShape, hazeState, reduceDynamicBlur, useGlass, container),
        ) {
            SlidingPillTabs(
                pillTabs = pillTabs,
                selectedIndex = pillIndex,
                travelSpec = travelSpec,
                reduceAnimation = reduceAnimation,
                unselectedTint = unselectedTint,
                // Pill-local index back to the tab list's index: the pill
                // no longer holds a prefix of the tabs.
                onTabSelected = { pillIndex -> onTabSelected(pillTabIndices[pillIndex]) },
            )
        }

        // Search: a circle of its own, frosted like the pill, washed with the
        // accent while it is the page on screen.
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = clusterInset)
                .size(SEARCH_CIRCLE_SIZE)
                .barSurface(CircleShape, hazeState, reduceDynamicBlur, useGlass, container)
                .background(
                    if (searchSelected) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f) else Color.Transparent,
                    CircleShape,
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    if (!searchSelected) haptics.play(Haptic.Select)
                    onTabSelected(searchIndex)
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = searchTab.icon,
                contentDescription = searchTab.label,
                tint = if (searchSelected) MaterialTheme.colorScheme.onSurface else unselectedTint,
                modifier = Modifier.size(23.dp),
            )
        }
    }
}

/**
 * The pill's contents in Frost and Solid: equal slots, every tab wearing
 * its icon and label, and a plain grey pill that simply slides to the
 * selected tab — the BitChord treatment. No accent tint, no clustering,
 * no expressive motion; that belongs to the glass bar's lens.
 */
@Composable
private fun SlidingPillTabs(
    pillTabs: List<BottomTab>,
    selectedIndex: Int,
    travelSpec: AnimationSpec<Dp>,
    reduceAnimation: Boolean,
    unselectedTint: Color,
    onTabSelected: (Int) -> Unit,
) {
    val haptics = rememberHaptics()
    val indicatorColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val selectedTint = MaterialTheme.colorScheme.onSurface
    BoxWithConstraints(Modifier.fillMaxSize().padding(PILL_INSET)) {
        val slotWidth = maxWidth / pillTabs.size
        val animatedX by animateDpAsState(
            targetValue = slotWidth * selectedIndex,
            animationSpec = travelSpec,
            label = "navPillX",
        )
        // Drag polos Frost/Solid: pill ikut jari tanpa animasi pegas,
        // lepas menetap di tab terdekat.
        var dragX by remember { mutableFloatStateOf(Float.NaN) }
        val density = androidx.compose.ui.platform.LocalDensity.current
        val slotPx = with(density) { slotWidth.toPx() }
        val maxDragPx = slotPx * (pillTabs.size - 1)
        Box(
            modifier = Modifier
                .offset {
                    if (dragX.isNaN()) IntOffset(animatedX.roundToPx(), 0)
                    else IntOffset(dragX.roundToInt(), 0)
                }
                .width(slotWidth)
                .fillMaxHeight()
                .background(indicatorColor, CircleShape),
        )
        Row(Modifier.fillMaxSize()) {
            pillTabs.forEachIndexed { index, tab ->
                val selected = index == selectedIndex
                val tint = if (selected) selectedTint else unselectedTint
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            if (!selected) haptics.play(Haptic.Select)
                            onTabSelected(index)
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(23.dp),
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = TAB_ICON_LABEL_GAP),
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(pillTabs.size, selectedIndex) {
                    detectTapGestures { offset ->
                        val target = (offset.x / slotPx).toInt()
                            .coerceIn(0, pillTabs.size - 1)
                        // Re-tap must reach MainActivity too: it scrolls
                        // the active tab to top. This overlay sits above
                        // the tab clickables, so swallowing the active
                        // tab here made re-tap do nothing in Frost/Solid.
                        if (target != selectedIndex) haptics.play(Haptic.Select)
                        onTabSelected(target)
                    }
                }
                .pointerInput(pillTabs.size, selectedIndex) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragX = slotPx * selectedIndex },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            dragX = (dragX + dragAmount).coerceIn(0f, maxDragPx)
                        },
                        onDragEnd = {
                            val target = (dragX / slotPx).roundToInt()
                                .coerceIn(0, pillTabs.size - 1)
                            dragX = Float.NaN
                            if (target != selectedIndex) {
                                haptics.play(Haptic.Select)
                                onTabSelected(target)
                            }
                        },
                        onDragCancel = { dragX = Float.NaN },
                    )
                },
        )
    }
}
