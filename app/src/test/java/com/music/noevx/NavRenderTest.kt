package com.music.noevx

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.github.takahirom.roborazzi.captureRoboImage
import com.music.noevx.data.model.Song
import com.music.noevx.ui.components.BottomTab
import com.music.noevx.ui.components.GlassNavBar
import com.music.noevx.ui.components.LocalAppBackdrop
import com.music.noevx.ui.components.LocalLiquidGlassEnabled
import com.music.noevx.ui.components.backdrop.backdrops.layerBackdrop
import com.music.noevx.ui.components.backdrop.backdrops.rememberLayerBackdrop
import com.music.noevx.ui.components.floatingtabbar.FloatingTabBarScrollConnection
import com.music.noevx.ui.icons.NoevxIcons
import com.music.noevx.ui.theme.NoevxTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the real [GlassNavBar] over rich backdrop content so navigation
 * variants can be judged from PNGs in chat instead of install-over-install.
 * Same harness as GlassProbeTest (Robolectric native graphics, SDK 35,
 * Roborazzi capture). One composition, state switched between captures so
 * the sandbox startup is paid once for every variant.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi", application = Application::class)
class NavRenderTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun nav_variants() {
        val outDir = File("build/outputs/robolectric-probe").apply { mkdirs() }
        var selected by mutableIntStateOf(0)
        var song by mutableStateOf<Song?>(null)

        compose.setContent {
            NavRenderScreen(selectedIndex = selected, song = song)
        }
        compose.mainClock.autoAdvance = false
        fun settle() = repeat(30) { compose.mainClock.advanceTimeByFrame() }

        settle()
        compose.onRoot().captureRoboImage(File(outDir, "nav_no_song_beranda.png"))
        println("NAV_RENDERED=nav_no_song_beranda.png")

        song = Song(
            videoId = "probe",
            title = "Ini Abadi",
            artist = "Perunggu",
            thumbnailUrl = null,
            durationText = "4:12",
        )
        selected = 2
        settle()
        compose.onRoot().captureRoboImage(File(outDir, "nav_song_pustaka.png"))
        println("NAV_RENDERED=nav_song_pustaka.png")

        selected = 3
        settle()
        compose.onRoot().captureRoboImage(File(outDir, "nav_song_anda.png"))
        println("NAV_RENDERED=nav_song_anda.png")
        println("NAV_OUT=${outDir.absolutePath}")
    }
}

@Composable
private fun NavRenderScreen(selectedIndex: Int, song: Song?) {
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
                            .padding(start = 24.dp, bottom = 150.dp),
                    )
                }

                GlassNavBar(
                    tabs = listOf(
                        BottomTab("Beranda", NoevxIcons.Home),
                        BottomTab("Cari", NoevxIcons.TabSearch),
                        BottomTab("Pustaka", NoevxIcons.TabLibrary),
                        BottomTab("Anda", NoevxIcons.Logo),
                    ),
                    selectedIndex = selectedIndex,
                    standaloneIndex = 1,
                    onTabSelected = {},
                    scrollConnection = remember { FloatingTabBarScrollConnection(scrollThresholdPx = 100f) },
                    song = song,
                    isPlaying = true,
                    isLoading = false,
                    onPlayPause = {},
                    onNext = {},
                    onPrevious = {},
                    onExpand = {},
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}
