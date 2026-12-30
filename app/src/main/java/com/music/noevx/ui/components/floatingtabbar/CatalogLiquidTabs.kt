/*
 * Port 100% navbar katalog Kyant0/AndroidLiquidGlass (master lama v1.0.6,
 * catalog/components/LiquidBottomTabs.kt + LiquidBottomTab.kt +
 * catalog/utils/DampedDragAnimation.kt + InteractiveHighlight.kt +
 * DragGestureInspector.kt), gaya/animasi/geometri/warna aksen apa adanya.
 * Penyesuaian hanya: package + backdrop vendored noevx, Capsule ->
 * RoundedCornerShape(percent = 50), tema dari luminance surface app (bukan
 * isSystemInDarkTheme, tema app bisa beda dari sistem), slider Intensitas
 * Liquid Glass mengali blur/lens/alpha highlight-shadow, dan indikator bisa
 * disembunyikan saat tab Cari (standalone) yang terpilih.
 */
package com.music.noevx.ui.components.floatingtabbar

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastFirstOrNull
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.music.noevx.ui.components.LocalGlassPlayground
import com.music.noevx.ui.components.LocalLiquidGlassIntensity
import com.music.noevx.ui.components.backdrop.Backdrop
import com.music.noevx.ui.components.backdrop.backdrops.layerBackdrop
import com.music.noevx.ui.components.backdrop.backdrops.rememberCombinedBackdrop
import com.music.noevx.ui.components.backdrop.backdrops.rememberLayerBackdrop
import com.music.noevx.ui.components.backdrop.drawBackdrop
import com.music.noevx.ui.components.backdrop.effects.blur
import com.music.noevx.ui.components.backdrop.effects.lens
import com.music.noevx.ui.components.backdrop.effects.vibrancy
import com.music.noevx.ui.components.backdrop.highlight.Highlight
import com.music.noevx.ui.components.backdrop.shadow.InnerShadow
import com.music.noevx.ui.components.backdrop.shadow.Shadow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.android.awaitFrame
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

internal val LocalLiquidBottomTabScale =
    staticCompositionLocalOf { { 1f } }

/** Salinan tersembunyi tidak boleh menerima tap. */
internal val LocalLiquidBottomTabClickable =
    staticCompositionLocalOf { true }

/** Rotasi miring khas noevx per indeks tab, derajat. */
internal val LocalLiquidBottomTabScaleByIndex =
    staticCompositionLocalOf { { _: Int -> 1f } }

internal val LocalCatalogSelectedIndex =
    staticCompositionLocalOf { { -1 } }

internal val LocalCatalogTabClick =
    staticCompositionLocalOf { { _: Int -> false } }

internal val LocalLiquidBottomTabRotation =
    staticCompositionLocalOf { { _: Int -> 0f } }

/** Revisi38: lompatan ikon berper per indeks, px (negatif = naik). */
internal val LocalLiquidBottomTabIconJump =
    staticCompositionLocalOf { { _: Int -> 0f } }

/** Revisi38: zoom title per indeks. */
internal val LocalLiquidBottomTabTitleScale =
    staticCompositionLocalOf { { _: Int -> 1f } }

@Composable
internal fun RowScope.CatalogLiquidBottomTab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    index: Int = -1,
    icon: @Composable () -> Unit,
    title: @Composable () -> Unit
) {
    val scale = LocalLiquidBottomTabScale.current
    val clickableEnabled = LocalLiquidBottomTabClickable.current
    val rotation = LocalLiquidBottomTabRotation.current
    val iconJump = LocalLiquidBottomTabIconJump.current
    val titleScale = LocalLiquidBottomTabTitleScale.current
    val catalogClick = LocalCatalogTabClick.current
    val selectedIndex = LocalCatalogSelectedIndex.current
    val scaleByIndex = LocalLiquidBottomTabScaleByIndex.current
    val capsule = remember { RoundedCornerShape(percent = 50) }
    Column(
        modifier
            .clip(capsule)
            .then(
                // Salinan tersembunyi: tanpa clickable sama sekali, supaya
                // tap jatuh ke bar utama (disabled clickable tetap menelan).
                if (clickableEnabled) Modifier.clickable(
                    interactionSource = null,
                    indication = null,
                    role = Role.Tab,
                    onClick = { if (index < 0 || !catalogClick(index)) onClick() }
                ) else Modifier
            )
            .fillMaxHeight()
            .weight(1f)
            .graphicsLayer {
                val scale = scale() * scaleByIndex(index)
                scaleX = scale
                scaleY = scale
                rotationZ = rotation(index)
            },
        verticalArrangement = Arrangement.spacedBy(2f.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.graphicsLayer { translationY = iconJump(index) }) { icon() }
        Box(Modifier.graphicsLayer {
            val ts = titleScale(index); scaleX = ts; scaleY = ts
        }) { title() }
    }
}

@Composable
internal fun CatalogLiquidBottomTabs(
    selectedTabIndex: () -> Int,
    onTabSelected: (index: Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    indicatorVisible: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val isLightTheme = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val accentColor =
        if (isLightTheme) Color.Black
        else Color.White
    val containerColor =
        if (isLightTheme) Color(0xFFFAFAFA).copy(0.4f)
        else Color(0xFF121212).copy(0.4f)
    val intensity = LocalLiquidGlassIntensity.current
    val playground = LocalGlassPlayground.current
    val capsule = remember { RoundedCornerShape(percent = 50) }

    val tabsBackdrop = rememberLayerBackdrop()

    BoxWithConstraints(
        modifier,
        contentAlignment = Alignment.CenterStart
    ) {
        val density = LocalDensity.current
        val tabWidth = with(density) {
            (constraints.maxWidth.toFloat() - 8f.dp.toPx()) / tabsCount
        }

        val offsetAnimation = remember { Animatable(0f) }
        val panelOffset by remember(density) {
            derivedStateOf {
                val fraction = (offsetAnimation.value / constraints.maxWidth).fastCoerceIn(-1f, 1f)
                with(density) {
                    4f.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction))
                }
            }
        }

        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val animationScope = rememberCoroutineScope()
        var currentIndex by remember {
            mutableIntStateOf(selectedTabIndex())
        }
        // Revisi38: ikon tab terpilih melompat berper, title zoom.
        val jumpAnimation = remember { Animatable(0f) }
        var jumpIndex by remember { mutableIntStateOf(-1) }
        var firstJump by remember { mutableStateOf(true) }
        LaunchedEffect(currentIndex) {
            if (firstJump) { firstJump = false; return@LaunchedEffect }
            jumpIndex = currentIndex
            jumpAnimation.snapTo(0f)
            jumpAnimation.animateTo(1f, spring(0.45f, 320f, 0.001f))
        }
        val jumpPx = with(density) { 4.5f.dp.toPx() }
        val iconJump: (Int) -> Float = { index ->
            if (index == jumpIndex)
                -jumpPx * kotlin.math.sin(kotlin.math.PI.toFloat() * jumpAnimation.value.coerceIn(0f, 1.15f))
            else 0f
        }
        val titleScale: (Int) -> Float = { index ->
            if (index == jumpIndex)
                1f + 0.12f * kotlin.math.sin(kotlin.math.PI.toFloat() * jumpAnimation.value.coerceIn(0f, 1f))
            else 1f
        }
        val dampedDragAnimation = remember(animationScope) {
            DampedDragAnimation(
                animationScope = animationScope,
                initialValue = selectedTabIndex().toFloat(),
                valueRange = 0f..(tabsCount - 1).toFloat(),
                visibilityThreshold = 0.001f,
                initialScale = 1f,
                pressedScale = 78f / 56f,
                onDragStarted = {},
                onDragStopped = {
                    val targetIndex = targetValue.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                    currentIndex = targetIndex
                    animateToValue(targetIndex.toFloat())
                    onTabSelected(targetIndex)
                    animationScope.launch {
                        offsetAnimation.animateTo(
                            0f,
                            spring(1f, 300f, 0.5f)
                        )
                    }
                },
                onDrag = { _, dragAmount ->
                    updateValue(
                        (targetValue + dragAmount.x / tabWidth * if (isLtr) 1f else -1f)
                            .fastCoerceIn(0f, (tabsCount - 1).toFloat())
                    )
                    animationScope.launch {
                        offsetAnimation.snapTo(offsetAnimation.value + dragAmount.x)
                    }
                }
            )
        }
        // Sinkron eksternal (mis. Cari/back): hanya kalau beda dari posisi
        // indikator sekarang, supaya tidak melawan tap yang sedang jalan.
        LaunchedEffect(Unit) {
            snapshotFlow { selectedTabIndex() }
                .collectLatest { index ->
                    if (index != currentIndex) {
                        currentIndex = index
                        dampedDragAnimation.animateToValue(index.toFloat())
                    }
                }
        }

        val interactiveHighlight = remember(animationScope) {
            InteractiveHighlight(
                animationScope = animationScope,
                position = { size, offset ->
                    Offset(
                        if (isLtr) (dampedDragAnimation.value + 0.5f) * tabWidth + panelOffset
                        else size.width - (dampedDragAnimation.value + 0.5f) * tabWidth + panelOffset,
                        size.height / 2f
                    )
                }
            )
        }

        CompositionLocalProvider(
            LocalCatalogSelectedIndex provides { currentIndex },
            LocalCatalogTabClick provides { index: Int ->
                if (index == currentIndex) false else {
                    currentIndex = index
                    dampedDragAnimation.animateToValue(index.toFloat())
                    onTabSelected(index)
                    true
                }
            },
            LocalLiquidBottomTabScaleByIndex provides { index: Int ->
                val proximity = (1f - abs(dampedDragAnimation.value - index)).coerceIn(0f, 1f)
                1f + 0.18f * proximity * dampedDragAnimation.pressProgress
            },
            LocalLiquidBottomTabRotation provides { index: Int ->
                val proximity = (1f - abs(dampedDragAnimation.value - index)).coerceIn(0f, 1f)
                // Miring halus: sisa jarak ke target (tap) + kecepatan geser,
                // tanh supaya tidak kaku sign kasar; mendarat -> 0.
                val lean = kotlin.math.tanh(
                    (dampedDragAnimation.targetValue - dampedDragAnimation.value) * 1.5f +
                        dampedDragAnimation.velocity * 0.35f
                )
                lean * 12f * proximity * dampedDragAnimation.pressProgress
            },
            LocalLiquidBottomTabIconJump provides iconJump,
            LocalLiquidBottomTabTitleScale provides titleScale
        ) {
        Row(
            Modifier
                .graphicsLayer {
                    translationX = panelOffset
                }
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { capsule },
                    effects = {
                        vibrancy()
                        blur(playground.blurRadiusDp.dp.toPx() * intensity)
                        lens(24f.dp.toPx() * (playground.refractionHeightDp / 10f) * intensity, 24f.dp.toPx() * (playground.refractionAmountDp / 14f) * intensity, chromaticAberration = playground.chromaticAberration > 0f)
                    },
                    layerBlock = {
                        val progress = dampedDragAnimation.pressProgress
                        val scale = lerp(1f, 1f + 16f.dp.toPx() / size.width, progress)
                        scaleX = scale
                        scaleY = scale
                    },
                    onDrawSurface = { drawRect(containerColor) }
                )
                .then(interactiveHighlight.modifier)
                .height(64f.dp)
                .fillMaxWidth()
                .padding(4f.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
        }

        CompositionLocalProvider(
            LocalCatalogSelectedIndex provides { currentIndex },
            LocalLiquidBottomTabScale provides {
                lerp(1f, 1.2f, dampedDragAnimation.pressProgress)
            },
            LocalLiquidBottomTabClickable provides false,
            LocalLiquidBottomTabRotation provides { index: Int ->
                val proximity = (1f - abs(dampedDragAnimation.value - index)).coerceIn(0f, 1f)
                // Miring halus: sisa jarak ke target (tap) + kecepatan geser,
                // tanh supaya tidak kaku sign kasar; mendarat -> 0.
                val lean = kotlin.math.tanh(
                    (dampedDragAnimation.targetValue - dampedDragAnimation.value) * 1.5f +
                        dampedDragAnimation.velocity * 0.35f
                )
                lean * 12f * proximity * dampedDragAnimation.pressProgress
            },
            LocalLiquidBottomTabIconJump provides iconJump,
            LocalLiquidBottomTabTitleScale provides titleScale
        ) {
            Row(
                Modifier
                    .clearAndSetSemantics {}
                    .alpha(0f)
                    .layerBackdrop(tabsBackdrop)
                    .graphicsLayer {
                        translationX = panelOffset
                    }
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { capsule },
                        effects = {
                            val progress = dampedDragAnimation.pressProgress
                            vibrancy()
                            blur(playground.blurRadiusDp.dp.toPx() * intensity)
                            lens(
                                24f.dp.toPx() * (playground.refractionHeightDp / 10f) * progress * intensity,
                                24f.dp.toPx() * (playground.refractionAmountDp / 14f) * progress * intensity,
                                chromaticAberration = playground.chromaticAberration > 0f
                            )
                        },
                        highlight = {
                            val progress = dampedDragAnimation.pressProgress
                            Highlight.Default.copy(alpha = progress * intensity)
                        },
                        onDrawSurface = { drawRect(containerColor) }
                    )
                    .then(interactiveHighlight.modifier)
                    .height(56f.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 4f.dp)
                    .graphicsLayer(colorFilter = ColorFilter.tint(accentColor)),
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }

        Box(
            Modifier
                .padding(horizontal = 4f.dp)
                .alpha(if (indicatorVisible) 1f else 0f)
                .graphicsLayer {
                    translationX =
                        if (isLtr) dampedDragAnimation.value * tabWidth + panelOffset
                        else size.width - (dampedDragAnimation.value + 1f) * tabWidth + panelOffset
                }
                .then(interactiveHighlight.gestureModifier)
                .then(dampedDragAnimation.modifier)
                .drawBackdrop(
                    backdrop = rememberCombinedBackdrop(backdrop, tabsBackdrop),
                    shape = { capsule },
                    effects = {
                        val progress = dampedDragAnimation.pressProgress
                        lens(
                            playground.refractionHeightDp.dp.toPx() * progress * intensity,
                            playground.refractionAmountDp.dp.toPx() * progress * intensity,
                            chromaticAberration = playground.chromaticAberration > 0f
                        )
                    },
                    highlight = {
                        val progress = dampedDragAnimation.pressProgress
                        Highlight.Default.copy(alpha = progress * intensity)
                    },
                    shadow = {
                        val progress = dampedDragAnimation.pressProgress
                        Shadow(alpha = progress * intensity)
                    },
                    innerShadow = {
                        val progress = dampedDragAnimation.pressProgress
                        InnerShadow(
                            radius = 8f.dp * progress,
                            alpha = progress * intensity
                        )
                    },
                    layerBlock = {
                        scaleX = dampedDragAnimation.scaleX
                        scaleY = dampedDragAnimation.scaleY
                        val velocity = dampedDragAnimation.velocity / 10f
                        scaleX /= 1f - (velocity * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                        scaleY *= 1f - (velocity * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                    },
                    onDrawSurface = {
                        val progress = dampedDragAnimation.pressProgress
                        drawRect(
                            if (isLightTheme) Color.Black.copy(0.1f)
                            else Color.White.copy(0.1f),
                            alpha = 1f - progress
                        )
                        drawRect(Color.Black.copy(alpha = 0.03f * progress))
                    }
                )
                .height(56f.dp)
                .fillMaxWidth(1f / tabsCount)
        )
    }
}

private class DampedDragAnimation(
    private val animationScope: CoroutineScope,
    val initialValue: Float,
    val valueRange: ClosedRange<Float>,
    val visibilityThreshold: Float,
    val initialScale: Float,
    val pressedScale: Float,
    val onDragStarted: DampedDragAnimation.(position: Offset) -> Unit,
    val onDragStopped: DampedDragAnimation.() -> Unit,
    val onDrag: DampedDragAnimation.(size: IntSize, dragAmount: Offset) -> Unit,
) {

    // Perpindahan tap kayak BitChord: damping 0.72, stiffness 320 —
    // satu loncatan lembut lewat target lalu selesai.
    private val valueAnimationSpec =
        spring(0.72f, 320f, visibilityThreshold)
    private val velocityAnimationSpec =
        spring(0.5f, 300f, visibilityThreshold * 10f)
    private val pressProgressAnimationSpec =
        spring(1f, 700f, 0.001f)
    private val scaleXAnimationSpec =
        spring(0.75f, 200f, 0.001f)
    private val scaleYAnimationSpec =
        spring(0.8f, 200f, 0.001f)

    private val valueAnimation =
        Animatable(initialValue, visibilityThreshold)
    private val velocityAnimation =
        Animatable(0f, 5f)
    private val pressProgressAnimation =
        Animatable(0f, 0.001f)
    private val scaleXAnimation =
        Animatable(initialScale, 0.001f)
    private val scaleYAnimation =
        Animatable(initialScale, 0.001f)

    private val mutatorMutex = MutatorMutex()

    private val velocityTracker = VelocityTracker()

    val value: Float get() = valueAnimation.value
    val progress: Float get() = (value - valueRange.start) / (valueRange.endInclusive - valueRange.start)
    val targetValue: Float get() = valueAnimation.targetValue
    val pressProgress: Float get() = pressProgressAnimation.value
    val scaleX: Float get() = scaleXAnimation.value
    val scaleY: Float get() = scaleYAnimation.value
    val velocity: Float get() = velocityAnimation.value

    val modifier: Modifier = Modifier.pointerInput(Unit) {
        inspectDragGestures(
            onDragStart = { down ->
                onDragStarted(down.position)
                press()
            },
            onDragEnd = {
                onDragStopped()
                release()
            },
            onDragCancel = {
                onDragStopped()
                release()
            }
        ) { change, dragAmount ->
            onDrag(size, dragAmount)
        }
    }

    fun press() {
        velocityTracker.resetTracking()
        animationScope.launch {
            launch { pressProgressAnimation.animateTo(1f, pressProgressAnimationSpec) }
            launch { scaleXAnimation.animateTo(pressedScale, scaleXAnimationSpec) }
            launch { scaleYAnimation.animateTo(pressedScale, scaleYAnimationSpec) }
        }
    }

    fun release() {
        animationScope.launch {
            awaitFrame()
            if (value != targetValue) {
                val threshold = (valueRange.endInclusive - valueRange.start) * 0.025f
                snapshotFlow { valueAnimation.value }
                    .filter { abs(it - valueAnimation.targetValue) < threshold }
                    .first()
            }
            launch { pressProgressAnimation.animateTo(0f, pressProgressAnimationSpec) }
            launch { scaleXAnimation.animateTo(initialScale, scaleXAnimationSpec) }
            launch { scaleYAnimation.animateTo(initialScale, scaleYAnimationSpec) }
        }
    }

    fun updateValue(value: Float) {
        val targetValue = value.coerceIn(valueRange)
        animationScope.launch {
            launch { valueAnimation.snapTo(targetValue); updateVelocity() }
        }
    }

    fun animateToValue(value: Float) {
        animationScope.launch {
            mutatorMutex.mutate {
                press()
                val targetValue = value.coerceIn(valueRange)
                launch { valueAnimation.animateTo(targetValue, valueAnimationSpec) }
                if (velocity != 0f) {
                    launch { velocityAnimation.animateTo(0f, velocityAnimationSpec) }
                }
                release()
            }
        }
    }

    private fun updateVelocity() {
        velocityTracker.addPosition(
            System.currentTimeMillis(),
            Offset(value, 0f)
        )
        val targetVelocity = velocityTracker.calculateVelocity().x / (valueRange.endInclusive - valueRange.start)
        animationScope.launch { velocityAnimation.animateTo(targetVelocity, velocityAnimationSpec) }
    }
}

private class InteractiveHighlight(
    val animationScope: CoroutineScope,
    val position: (size: Size, offset: Offset) -> Offset = { _, offset -> offset }
) {

    private val pressProgressAnimationSpec =
        spring(0.5f, 300f, 0.001f)
    private val positionAnimationSpec =
        spring(0.5f, 300f, Offset.VisibilityThreshold)

    private val pressProgressAnimation =
        Animatable(0f, 0.001f)
    private val positionAnimation =
        Animatable(Offset.Zero, Offset.VectorConverter, Offset.VisibilityThreshold)

    private var startPosition = Offset.Zero
    val pressProgress: Float get() = pressProgressAnimation.value
    val offset: Offset get() = positionAnimation.value - startPosition

    private val shader =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            RuntimeShader(
                """
uniform float2 size;
layout(color) uniform half4 color;
uniform float radius;
uniform float2 position;

half4 main(float2 coord) {
    float dist = distance(coord, position);
    float intensity = smoothstep(radius, radius * 0.5, dist);
    return color * intensity;
}"""
            )
        } else {
            null
        }

    val modifier: Modifier =
        Modifier.drawWithContent {
            val progress = pressProgressAnimation.value
            if (progress > 0f) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader != null) {
                    drawRect(
                        Color.White.copy(0.08f * progress),
                        blendMode = BlendMode.Plus
                    )
                    shader.apply {
                        val position = position(size, positionAnimation.value)
                        setFloatUniform("size", size.width, size.height)
                        setColorUniform("color", Color.White.copy(0.15f * progress).toArgb())
                        setFloatUniform("radius", size.minDimension * 1.5f)
                        setFloatUniform(
                            "position",
                            position.x.fastCoerceIn(0f, size.width),
                            position.y.fastCoerceIn(0f, size.height)
                        )
                    }
                    drawRect(
                        ShaderBrush(shader),
                        blendMode = BlendMode.Plus
                    )
                } else {
                    drawRect(
                        Color.White.copy(0.25f * progress),
                        blendMode = BlendMode.Plus
                    )
                }
            }

            drawContent()
        }

    val gestureModifier: Modifier =
        Modifier.pointerInput(animationScope) {
            inspectDragGestures(
                onDragStart = { down ->
                    startPosition = down.position
                    animationScope.launch {
                        launch { pressProgressAnimation.animateTo(1f, pressProgressAnimationSpec) }
                        launch { positionAnimation.snapTo(startPosition) }
                    }
                },
                onDragEnd = {
                    animationScope.launch {
                        launch { pressProgressAnimation.animateTo(0f, pressProgressAnimationSpec) }
                        launch { positionAnimation.animateTo(startPosition, positionAnimationSpec) }
                    }
                },
                onDragCancel = {
                    animationScope.launch {
                        launch { pressProgressAnimation.animateTo(0f, pressProgressAnimationSpec) }
                        launch { positionAnimation.animateTo(startPosition, positionAnimationSpec) }
                    }
                }
            ) { change, _ ->
                animationScope.launch { positionAnimation.snapTo(change.position) }
            }
        }
}

private suspend fun PointerInputScope.inspectDragGestures(
    onDragStart: (down: PointerInputChange) -> Unit = {},
    onDragEnd: (change: PointerInputChange) -> Unit = {},
    onDragCancel: () -> Unit = {},
    onDrag: (change: PointerInputChange, dragAmount: Offset) -> Unit
) {
    awaitEachGesture {
        val initialDown = awaitFirstDown(false, PointerEventPass.Initial)

        val down = awaitFirstDown(false)
        val drag = initialDown

        onDragStart(down)
        onDrag(drag, Offset.Zero)
        val upEvent =
            drag(
                pointerId = drag.id,
                onDrag = { onDrag(it, it.positionChange()) }
            )
        if (upEvent == null) {
            onDragCancel()
        } else {
            onDragEnd(upEvent)
        }
    }
}

private suspend inline fun AwaitPointerEventScope.drag(
    pointerId: PointerId,
    onDrag: (PointerInputChange) -> Unit
): PointerInputChange? {
    val isPointerUp = currentEvent.changes.fastFirstOrNull { it.id == pointerId }?.pressed != true
    if (isPointerUp) {
        return null
    }
    var pointer = pointerId
    while (true) {
        val change = awaitDragOrUp(pointer) ?: return null
        if (change.isConsumed) {
            return null
        }
        if (change.changedToUpIgnoreConsumed()) {
            return change
        }
        onDrag(change)
        pointer = change.id
    }
}

private suspend inline fun AwaitPointerEventScope.awaitDragOrUp(
    pointerId: PointerId
): PointerInputChange? {
    var pointer = pointerId
    while (true) {
        val event = awaitPointerEvent()
        val dragEvent = event.changes.fastFirstOrNull { it.id == pointer } ?: return null
        if (dragEvent.changedToUpIgnoreConsumed()) {
            val otherDown = event.changes.fastFirstOrNull { it.pressed }
            if (otherDown == null) {
                return dragEvent
            } else {
                pointer = otherDown.id
            }
        } else {
            val hasDragged = dragEvent.previousPosition != dragEvent.position
            if (hasDragged) {
                return dragEvent
            }
        }
    }
}
