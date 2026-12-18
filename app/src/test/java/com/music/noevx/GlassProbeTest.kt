package com.music.noevx

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.noevx.ui.components.LocalAppBackdrop
import com.music.noevx.ui.components.LocalLiquidGlassEnabled
import com.music.noevx.ui.components.backdrop.backdrops.layerBackdrop
import com.music.noevx.ui.components.backdrop.backdrops.rememberLayerBackdrop
import com.music.noevx.ui.components.glassContentColor
import com.music.noevx.ui.components.liquidGlass
import com.music.noevx.ui.theme.NoevxTheme
import com.github.takahirom.roborazzi.captureRoboImage
import java.io.File
import kotlin.system.measureNanoTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Glass probe (2026-12-11): does noevx's liquid glass — Haze-style backdrop
 * blur plus the AGSL lens/highlight from the vendored Kyant0 backdrop —
 * render faithfully under Robolectric native graphics (real Skia, SDK 35),
 * and how long does one capture take? Two captures separate shader-compile
 * warmup from steady state; the second number is the one that decides
 * whether this can be the daily visual loop instead of install-over-install.
 *
 * The composition mirrors production wiring (MainActivity): dark theme,
 * rememberLayerBackdrop with the window background painted first so the
 * recording is opaque, LocalAppBackdrop + LocalLiquidGlassEnabled provided,
 * page content recorded via Modifier.layerBackdrop, glass surfaces sampling
 * it through Modifier.liquidGlass.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Plain Application: NoevxApplication.onCreate drags in innertubex, whose
// classes are compiled for Java 21 while the test JVM is 17
// (UnsupportedClassVersionError before the first frame). The probe screen
// needs no app init — theme and settings defaults stand alone.
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi", application = Application::class)
class GlassProbeTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun glass_screen_probe() {
        val outDir = File("build/outputs/robolectric-probe").apply { mkdirs() }

        var firstNanos = 0L
        var secondNanos = 0L

        try {
            compose.setContent { GlassProbeScreen() }
            // captureToImage() cannot complete under Robolectric:
            // WindowCapture.forceRedraw waits for a window frame the paused
            // looper never delivers (ComposeTimeoutException, two runs, even
            // with the clock pumped). captureRoboImage is the capture path
            // built for this environment. The clock pumping stays: the
            // backdrop needs frame cycles to fill before the glass samples it.
            compose.mainClock.autoAdvance = false
            repeat(10) { compose.mainClock.advanceTimeByFrame() }

            firstNanos = measureNanoTime {
                compose.onRoot().captureRoboImage(File(outDir, "glass_probe_1.png"))
            }

            // Second capture: separates shader compile / warmup cost from
            // steady state. This is the number that matters for the loop.
            repeat(3) { compose.mainClock.advanceTimeByFrame() }
            secondNanos = measureNanoTime {
                compose.onRoot().captureRoboImage(File(outDir, "glass_probe_2.png"))
            }

            println("PROBE_FIRST_MS=${firstNanos / 1_000_000}")
            println("PROBE_SECOND_MS=${secondNanos / 1_000_000}")
            println("PROBE_OUT=${outDir.absolutePath}")
        } catch (t: Throwable) {
            // Failure here is informative: we need to know whether AGSL
            // compile, the backdrop blur, or PixelCopy is what broke.
            println("PROBE_FAILED=${t::class.java.name}: ${t.message}")
            t.stackTrace.take(30).forEach { println("  at $it") }
            throw t
        }
    }
}

@Composable
private fun GlassProbeScreen() {
    NoevxTheme(darkTheme = true) {
        val windowBackground = MaterialTheme.colorScheme.background
        val paintBackdrop: ContentDrawScope.() -> Unit = remember(windowBackground) {
            {
                drawRect(windowBackground)
                drawContent()
            }
        }
        val backdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
        CompositionLocalProvider(
            LocalLiquidGlassEnabled provides true,
            LocalAppBackdrop provides backdrop,
        ) {
            Box(Modifier.fillMaxSize()) {
                // Backdrop content the glass samples: saturated gradient,
                // shapes and big text, including behind both glass surfaces.
                // Without rich content behind it, blur has nothing to show
                // and a flat result would mean nothing.
                Box(
                    Modifier
                        .fillMaxSize()
                        .layerBackdrop(backdrop)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF0E7C86),
                                    Color(0xFF2743A6),
                                    Color(0xFF7B2D8E),
                                    Color(0xFFD64541),
                                    Color(0xFFF2A541),
                                ),
                            ),
                        ),
                ) {
                    Box(
                        Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 24.dp, top = 90.dp)
                            .size(150.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF57C9C0)),
                    )
                    Box(
                        Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 16.dp)
                            .size(190.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFD166)),
                    )
                    Text(
                        text = "noevx\nliquid\nglass\nprobe",
                        color = Color.White,
                        fontSize = 64.sp,
                        lineHeight = 68.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 24.dp),
                    )
                    Text(
                        text = "teks tajam di belakang kaca",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 24.dp, bottom = 110.dp),
                    )
                }

                // Glass card, centre: lens refraction shows at its edges.
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 180.dp)
                        .size(width = 300.dp, height = 170.dp)
                        .liquidGlass(RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Kartu kaca",
                        color = glassContentColor(),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                // Glass nav pill, bottom: the surface (g)/(h) are about.
                Row(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                        .fillMaxWidth()
                        .height(64.dp)
                        .liquidGlass(RoundedCornerShape(50)),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Beranda", color = glassContentColor(), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Pustaka", color = glassContentColor(), fontSize = 16.sp)
                    Text("Anda", color = glassContentColor(), fontSize = 16.sp)
                }
            }
        }
    }
}
