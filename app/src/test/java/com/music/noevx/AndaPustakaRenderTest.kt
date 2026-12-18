package com.music.noevx

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.music.noevx.data.model.HomeShelf
import com.music.noevx.data.model.LibraryPage
import com.music.noevx.data.model.ShelfItem
import com.music.noevx.data.model.Song
import com.music.noevx.data.model.UiState
import com.music.noevx.ui.screens.AndaDay
import com.music.noevx.ui.screens.AndaScreen
import com.music.noevx.ui.screens.LibraryScreen
import com.music.noevx.ui.screens.SettingsCategory
import com.music.noevx.ui.screens.SettingsGroup
import com.music.noevx.ui.screens.SettingsRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.res.stringResource
import com.music.noevx.ui.theme.NoevxTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the new Anda tab and Mochy-style Library with stand-in data so the
 * shapes can be judged from PNGs before any install. Same harness as
 * NavRenderTest. Covers are local files generated for the render only.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "in-w411dp-h891dp-xxhdpi", application = Application::class)
class AndaPustakaRenderTest {

    @get:Rule
    val compose = createComposeRule()

    private fun cover(i: Int) = "file:///home/hatch/workspace/render-covers/c${i % 16}.png"

    private fun item(title: String, subtitle: String, i: Int, browseId: String) = ShelfItem(
        title = title,
        subtitle = subtitle,
        thumbnailUrl = cover(i),
        videoId = null,
        browseId = browseId,
    )

    private fun song(title: String, artist: String, i: Int) = Song(
        videoId = "v$i-$title",
        title = title,
        artist = artist,
        thumbnailUrl = cover(i),
        durationText = "3:45",
    )

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun anda_and_library() {
        com.music.noevx.ui.AppUi.install(object : com.music.noevx.ui.AppUiHost {
            override val swipeToPlayNext =
                kotlinx.coroutines.flow.MutableStateFlow(false)
            override val homeRecentsViewType =
                kotlinx.coroutines.flow.MutableStateFlow(
                    com.music.noevx.data.settings.LibraryViewType.GRID,
                )
            override fun setHomeRecentsViewType(
                value: com.music.noevx.data.settings.LibraryViewType,
            ) = Unit
            override val pinnedPlaylists =
                kotlinx.coroutines.flow.MutableStateFlow(listOf("PL1", "PL3", "PL5"))
            override val librarySort =
                kotlinx.coroutines.flow.MutableStateFlow(
                    com.music.noevx.data.settings.LibrarySort.DEFAULT,
                )
            @Composable
            override fun downloadedIds(): Set<String> = emptySet()
        })
        val outDir = File("build/outputs/robolectric-probe").apply { mkdirs() }
        var screen by mutableIntStateOf(0)

        val playlists = HomeShelf(
            title = "Playlists",
            items = listOf(
                item("Galau Malam", "Playlist • 42 lagu", 1, "PL1"),
                item("Kerja Fokus", "Playlist • 18 lagu", 2, "PL2"),
                item("Perunggu Semua", "Playlist • 27 lagu", 3, "PL3"),
                item("Road Trip", "Playlist • 31 lagu", 4, "PL4"),
                item("Akustik Santai", "Playlist • 12 lagu", 5, "PL5"),
                item("Hujan di Luar", "Playlist • 9 lagu", 6, "PL6"),
            ),
        )
        val page = LibraryPage(
            likedSongs = listOf(
                song("Ini Abadi", "Perunggu", 3),
                song("33x", "Perunggu", 7),
                song("Romansa Biru", "Overnight", 8),
                song("Gunslinger", "Avenged Sevenfold", 9),
            ),
            librarySongs = listOf(
                song("Secukupnya", "Hindia", 10),
                song("Evaluasi", "Hindia", 11),
                song("Diri", "Tulus", 12),
                song("Hati-Hati di Jalan", "Tulus", 13),
                song("Sial", "Mahalini", 14),
            ),
            shelves = listOf(
                playlists,
                HomeShelf(
                    title = "Albums",
                    items = listOf(
                        item("Memorandum", "Album • Perunggu", 3, "AL1"),
                        item("Menari dengan Bayangan", "Album • Hindia", 10, "AL2"),
                        item("Manusia", "Album • Tulus", 12, "AL3"),
                    ),
                ),
                HomeShelf(
                    title = "Artists",
                    items = listOf(
                        item("Perunggu", "Artis", 3, "AR1"),
                        item("Hindia", "Artis", 10, "AR2"),
                        item("Last Child", "Artis", 15, "AR3"),
                        item("Ajeng Febria", "Artis", 0, "AR4"),
                    ),
                ),
                HomeShelf(
                    title = "Subscriptions",
                    items = listOf(
                        item("Perunggu", "Artis", 3, "AR1"),
                        item("Hindia", "Artis", 10, "AR2"),
                    ),
                ),
                HomeShelf(
                    title = "Podcasts",
                    items = listOf(
                        item("Podcast Malam", "Podcast", 5, "PO1"),
                    ),
                ),
            ),
            likedContinuation = null,
        )

        compose.setContent {
            NoevxTheme(darkTheme = true) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    when (screen) {
                        0 -> AndaScreen(
                            signedIn = true,
                            holderName = "Nhoe",
                            accountEmail = "nhoe@contoh.id",
                            accountThumbnailUrl = cover(2),
                            streakDays = 6,
                            todayMinutes = 47,
                            week = listOf(
                                AndaDay("S", 32, false),
                                AndaDay("S", 0, false),
                                AndaDay("R", 58, false),
                                AndaDay("K", 21, false),
                                AndaDay("J", 74, false),
                                AndaDay("S", 96, false),
                                AndaDay("M", 47, true),
                            ),
                            weekTotalMinutes = 328,
                            weekAverageMinutes = 46,
                            topSongTitle = "33x",
                            topSongArtist = "Perunggu",
                            unreadChats = 2,
                            onSignIn = {},
                            onOpenChatList = {},
                            onOpenListenTogether = {},
                            onOpenHistory = {},
                            onOpenReplay = {},
                            onOpenPattern = {},
                            onOpenEqualizer = {},
                            onOpenAccount = {},
                            onOpenSettings = {},
                            onOpenAbout = {},
                            onLightStreak = {},
                            listState = rememberLazyListState(),
                            contentPadding = PaddingValues(top = 24.dp, bottom = 120.dp),
                        )
                        2 -> Column(Modifier.padding(top = 24.dp)) {
                            SettingsGroup {
                                SettingsCategory.entries.filter { it != SettingsCategory.ABOUT }.forEach { category ->
                                    SettingsRow(
                                        icon = category.icon,
                                        title = stringResource(category.titleRes),
                                        onClick = {},
                                    )
                                }
                            }
                        }
                        else -> LibraryScreen(
                            signedIn = true,
                            state = UiState.Success(page),
                            listState = rememberLazyListState(),
                            onShelfItemClick = {},
                            onShelfItemLongPress = {},
                            onNewPlaylist = {},
                            onImportSpotifyPlaylist = {},
                            onShowAll = {},
                            onSignIn = {},
                            onRetry = {},
                            refreshing = false,
                            onRefresh = {},
                            pullState = rememberPullToRefreshState(),
                            contentPadding = PaddingValues(top = 24.dp, bottom = 120.dp),
                            links = emptyList(),
                            deviceItems = emptyList(),
                        )
                    }
                }
            }
        }
        compose.mainClock.autoAdvance = false
        fun settle() {
            compose.waitForIdle()
            repeat(40) { compose.mainClock.advanceTimeByFrame() }
            compose.waitForIdle()
        }

        settle()
        compose.onRoot().captureRoboImage(File(outDir, "anda_baru.png"))
        println("RENDERED=anda_baru.png")

        screen = 1
        settle()
        compose.onRoot().captureRoboImage(File(outDir, "pustaka_baru.png"))
        println("RENDERED=pustaka_baru.png")

        screen = 2
        settle()
        compose.onRoot().captureRoboImage(File(outDir, "pengaturan_baru.png"))
        println("RENDERED=pengaturan_baru.png")
        println("RENDERED=pustaka_baru.png")
        println("RENDER_OUT=${outDir.absolutePath}")
    }
}
