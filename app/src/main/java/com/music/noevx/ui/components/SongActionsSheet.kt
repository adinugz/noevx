package com.music.noevx.ui.components

import com.music.noevx.ui.icons.BrokenHeart

import com.music.noevx.ui.icons.SfIcons

import com.music.noevx.R

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.PlaylistRemove
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbDownOffAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.util.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.music.noevx.data.model.LikeStatus
import com.music.noevx.data.settings.AppSettings
import com.music.noevx.data.settings.AppStyle
import com.music.noevx.data.model.ROW_ART_PX
import com.music.noevx.data.model.Song
import com.music.noevx.data.model.isPodcastEpisode
import com.music.noevx.data.model.artworkAt
import com.music.noevx.data.webdav.WebDavUploads
import com.music.noevx.download.DownloadState
import com.music.noevx.download.Downloads
import com.music.noevx.playback.SleepTimer
import com.music.noevx.ui.components.thumbnailBorder
import com.music.noevx.ui.icons.NoevxIcons
import com.music.noevx.ui.components.backdrop.Backdrop
import com.music.noevx.ui.components.backdrop.backdrops.SnapshotBackdrop
import com.music.noevx.ui.components.backdrop.drawBackdrop
import com.music.noevx.ui.components.backdrop.effects.blur
import com.music.noevx.ui.components.backdrop.effects.colorControls
import com.music.noevx.ui.player.SystemVolume
import com.music.noevx.ui.player.ThinSlider
import com.music.noevx.ui.theme.ArtworkPalette
import com.music.noevx.ui.theme.rememberArtworkPalette
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale

/**
 * Long-press menu for a track, in the shape music apps normally use.
 *
 * The account actions lead — rating, playlists, library — because they are
 * what the menu is opened for; the queue and navigation rows below it were
 * always the fallback for "I meant to do something with this song".
 *
 * Everything that writes to the account is hidden outright when [signedIn] is
 * false rather than shown and refused. The same goes for a track that is
 * playing from a local file or a finished download (`song.localUri != null`):
 * rating, playlists and downloading it again all assume a YouTube
 * identity the file doesn't carry, so those rows drop out regardless of
 * [signedIn].
 *
 * [showSleepTimer] is the player's extra: a sleep timer isn't a
 * property of some row in a list, so it only appears where it means something.
 *
 * [onDownload] is only the *start* of a download — cancelling one and deleting
 * a saved file are answered here, because neither needs anything the caller
 * has. Starting one might: below API 29 it needs a storage permission that only
 * an Activity can ask for.
 *
 * The sheet is painted in the track's own colours, the same way its album page
 * is — it is opened *from* that artwork, usually with it still on screen behind
 * the scrim, and a slab of flat grey in front of a coloured page reads as
 * something borrowed from another app. The host supplies no container colour
 * and no drag handle; both are drawn here, over the tint.
 */
@Composable
fun SongActionsSheet(
    song: Song,
    signedIn: Boolean,
    likeStatus: LikeStatus,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onStartRadio: () -> Unit,
    onDownload: () -> Unit,
    /**
     * Copies this track to the WebDAV server. Null hides the row — the caller
     * passes one only for a readable device file while a server is
     * configured. Uploading while another upload of the same track runs just
     * re-runs it; the conflict dialog keeps that idempotent.
     */
    onUploadToWebDav: (() -> Unit)? = null,
    onToggleLike: () -> Unit,
    onToggleDislike: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String) -> Unit,
    modifier: Modifier = Modifier,
    onRemoveFromPlaylist: (() -> Unit)? = null,
    showSleepTimer: Boolean = false,
    /** Opens the sheet with the sleep timer picker already up (transport timer icon). */
    startWithSleepTimerPicker: Boolean = false,
    /** Closes the whole sheet (back to the player). The timer picker calls
     * this when it was opened straight from the transport timer icon, so
     * picking a time or going back behaves like Spotify's standalone timer
     * sheet instead of landing in the "..." menu. */
    onDismissRequest: () -> Unit = {},
    /**
     * Sends the playing track back to YouTube's own upload, and keeps it there.
     * Offered for any player item that has one behind it — a substituted copy
     * can be the wrong recording from the first second, not only after a
     * visible upgrade. See
     * [com.music.noevx.playback.hasYouTubeOriginal].
     */
    onRollbackToOriginal: (() -> Unit)? = null,
    /**
     * The way back from a revert: available only for a player item the listener
     * has pinned to YouTube's own upload, where nothing will go looking for a
     * better copy again until they ask.
     * See [com.music.noevx.playback.OriginalVersion].
     */
    onUpgradeQuality: (() -> Unit)? = null,
    /** Keeps the upgrade row visible but untappable while its lookup is running. */
    upgradeQualityInProgress: Boolean = false,
    /**
     * Switches the playing track between its video and audio-only cuts. Null
     * hides the row — offered only from the player, and only once an
     * alternate cut is known to exist. See
     * [com.music.noevx.playback.PlaybackService.smoothSwapCurrentTrackVersion].
     */
    onToggleAudioVersion: (() -> Unit)? = null,
    /** Which cut is playing now, so the row can offer the other one. */
    isAudioVersion: Boolean = false,
    /**
     * Copies what the app logged while starting this track. Null everywhere
     * except the player, where "this track" means something.
     */
    onCopyLog: (() -> Unit)? = null,
    /** Saves cover full quality to gallery. Player menu only. */
    onSaveArtwork: (() -> Unit)? = null,
    /** Opens the timing control offered only by the main player's menu. */
    onLyricsOffset: (() -> Unit)? = null,
    /**
     * Listen Together, offered only from the player: the row starts a party
     * around the track that is playing, or opens the party that is already
     * live. Null hides the row — everywhere else has no playing track to
     * share and no party to open.
     */
    onListenTogether: (() -> Unit)? = null,
    /** The live party's code, shown at the row's far edge while in one. */
    listenTogetherCode: String? = null,
    /**
     * True while a lookup for this track's album/artist ids is still in
     * flight, so it isn't yet known whether "Open album" and "Open artist"
     * belong on this sheet at all. Only the player ever opens a sheet before
     * it knows; everywhere else this is simply false, and the two rows behave
     * as before — present when the id is there, absent when it never was.
     */
    resolvingLinks: Boolean = false,
    /**
     * The system volume, offered only from the player: the volume bar left
     * the player for this menu and leads the sheet, right under the track
     * header. Null everywhere else — the sheet is exactly as it was.
     */
    volume: SystemVolume? = null,
    /** Playback-speed control, offered only for a podcast episode. */
    speedSelector: (@Composable () -> Unit)? = null,
    /**
     * Where the rows are drawn. [SongActionsPresentation.Panel] is the side
     * panel the ⋮ opens, hung off the right edge; [SongActionsPresentation.Menu]
     * is only the rows, compact and in the theme's own colours, for the
     * left-hand panel a held row opens — see [HeldContextMenu], which draws
     * the held row itself above them. [SongActionsPresentation.Sheet] is the
     * tinted bottom sheet with its own track header, kept for callers that
     * still raise one.
     */
    presentation: SongActionsPresentation = SongActionsPresentation.Sheet,
    /**
     * The page's haze source, for the panel surface in Frost style (and as
     * Glass's fallback below Android 12). Null fills the panel solid.
     */
    hazeState: HazeState? = null,
    /**
     * Keep the panel on the track's own artwork wash instead of the App
     * Style's material. The player's menu passes this: it hangs over the
     * player, whose ground is that artwork, and its panel is not part of
     * the style change.
     */
    artworkSurface: Boolean = false,
    /** The ⋮/⋯ this panel hangs off, in window coordinates — see [SideMenuPanel]. */
    menuAnchor: Rect? = null,
) {
    var pickingSleepTimer by remember(startWithSleepTimerPicker) { mutableStateOf(startWithSleepTimerPicker) }
    val menu = presentation == SongActionsPresentation.Menu
    // Read from the thumbnail the row that opened this sheet was already
    // showing, not a larger copy of it: the tint is a blur and a handful of
    // swatches, neither of which a bigger image improves, and going back for
    // one is what had the sheet opening grey and colouring in afterwards.
    //
    // The popup stays neutral instead: it floats over a blurred page rather
    // than sitting on the sleeve's own ground, and an accent pitched against
    // that tint is not guaranteed to read against the theme's surface.
    val palette = if (menu) {
        neutralMenuPalette()
    } else {
        rememberArtworkPalette(song.thumbnailUrl, artPx = ROW_ART_PX)
    }
    val liked = likeStatus == LikeStatus.LIKE
    val disliked = likeStatus == LikeStatus.DISLIKE
    // A local file or a finished download has no YouTube identity behind it to
    // rate, save, queue into a playlist, or fetch again.
    val isOffline = song.localUri != null
    // An episode is not a song: no rating, playlist, download, radio or
    // lyrics rows — volume, speed, queue and sleep timer still apply.
    val isEpisode = song.isPodcastEpisode

    val rows: @Composable ColumnScope.() -> Unit = {
        // First when it's offered at all: the volume left the player for this
        // menu, so it leads the sheet rather than hiding among the song rows.
        volume?.let { systemVolume ->
            VolumeActionRow(volume = systemVolume, palette = palette)
        }
        speedSelector?.let { selector ->
            Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) { selector() }
        }
        // Leads the list whenever it's available: which recording is playing
        // is the one question that has to be answered before any of the rows
        // below mean anything — there is no point rating, queueing or
        // downloading the wrong version of a song.
        //
        // The two are never both present — one is offered for a track playing
        // a substituted copy, the other for a track held on YouTube's own —
        // and between them they are the whole of the choice, which is why they
        // sit in the same place under the same divider.
        if (onRollbackToOriginal != null || onUpgradeQuality != null || onToggleAudioVersion != null) {
            (onRollbackToOriginal ?: onUpgradeQuality)?.let {
                ActionRow(
                    icon = if (onRollbackToOriginal != null) {
                        Icons.AutoMirrored.Rounded.Undo
                    } else {
                        SfIcons.AutoAwesome
                    },
                    label = stringResource(
                        if (onRollbackToOriginal != null) {
                            R.string.revert_to_original
                        } else {
                            R.string.upgrade_quality
                        },
                    ),
                    accent = palette.accent,
                    enabled = onRollbackToOriginal != null || !upgradeQualityInProgress,
                    onClick = it,
                )
            }
            // Which recording, not which quality — a different question from
            // the row above, so it sits right under it rather than merged
            // into it, but still ahead of the divider both share.
            onToggleAudioVersion?.let {
                ActionRow(
                    icon = if (isAudioVersion) SfIcons.Video else NoevxIcons.MusicNote,
                    label = stringResource(
                        if (isAudioVersion) R.string.convert_to_video else R.string.convert_to_audio,
                    ),
                    accent = palette.accent,
                    onClick = it,
                )
            }
            GroupSeparator(palette)
        }

        if (signedIn && !isOffline && !isEpisode) {
            ActionRow(
                icon = if (liked) SfIcons.HeartFill else SfIcons.Heart,
                label = if (liked) stringResource(R.string.remove_from_liked) else stringResource(R.string.like),
                tint = if (liked) palette.accent else null,
                accent = palette.accent,
                onClick = onToggleLike,
            )
            ActionRow(
                icon = if (disliked) BrokenHeart.Fill else BrokenHeart.Outline,
                label = if (disliked) stringResource(R.string.undo_dislike) else stringResource(R.string.dislike),
                tint = if (disliked) palette.accent else null,
                accent = palette.accent,
                onClick = onToggleDislike,
            )
            ActionRow(
                icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                label = stringResource(R.string.add_to_playlist),
                accent = palette.accent,
                onClick = onAddToPlaylist,
            )
            onRemoveFromPlaylist?.let {
                ActionRow(
                    icon = SfIcons.RemoveFromPlaylist,
                    label = stringResource(R.string.remove_from_playlist),
                    accent = palette.accent,
                    onClick = it,
                )
            }
            GroupSeparator(palette)
        }

        if (!isEpisode) {
            DownloadRow(song, palette, isOffline, onDownload)
            WebDavUploadRow(song, palette, isOffline, onUploadToWebDav)
            ActionRow(
                icon = SfIcons.Radio,
                label = stringResource(R.string.start_radio),
                accent = palette.accent,
                onClick = onStartRadio,
            )
        }
        // Listen Together, player only: a party around the track that is
        // playing, or the party that is already live. A local file has
        // nothing the other members could play, so the row stays hidden
        // for one.
        if (!isOffline && !isEpisode) {
            onListenTogether?.let { listenTogether ->
                ActionRow(
                    icon = SfIcons.Groups,
                    label = stringResource(R.string.listen_together),
                    value = listenTogetherCode,
                    accent = palette.accent,
                    onClick = listenTogether,
                )
            }
        }
        ActionRow(
            icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
            label = stringResource(R.string.play_next),
            accent = palette.accent,
            onClick = onPlayNext,
        )
        ActionRow(
            icon = Icons.AutoMirrored.Rounded.QueueMusic,
            label = stringResource(R.string.add_to_queue),
            accent = palette.accent,
            onClick = onAddToQueue,
        )
        GroupSeparator(palette)
        when (val id = song.albumId) {
            null -> if (resolvingLinks) {
                LoadingActionRow(SfIcons.Album, stringResource(R.string.open_album), palette)
            }
            else -> ActionRow(
                SfIcons.Album,
                stringResource(R.string.open_album),
                accent = palette.accent,
                description = song.albumName,
            ) { onOpenAlbum(id) }
        }
        when (val id = song.artistId) {
            null -> if (resolvingLinks) {
                LoadingActionRow(SfIcons.Person, stringResource(R.string.open_artist), palette)
            }
            else -> ActionRow(
                SfIcons.Person,
                stringResource(R.string.open_artist),
                accent = palette.accent,
                description = song.artist.takeIf { it.isNotBlank() },
            ) { onOpenArtist(id) }
        }
        if (showSleepTimer || onLyricsOffset != null || onCopyLog != null || onSaveArtwork != null) {
            GroupSeparator(palette)
        }
        if (showSleepTimer) {
            ActionRow(
                icon = SfIcons.SleepTimer,
                label = stringResource(R.string.sleep_timer),
                value = sleepTimerStatus(),
                accent = palette.accent,
            ) { pickingSleepTimer = true }
        }
        // Deliberately outside the online-only block below. Local files and
        // completed downloads use the same player lyric clock (including
        // embedded synced lyrics), so they need this control just as much as
        // streamed songs do.
        if (!isEpisode) onLyricsOffset?.let {
            ActionRow(
                icon = SfIcons.Tune,
                label = stringResource(R.string.lyrics_offset),
                accent = palette.accent,
                onClick = it,
            )
        }
        // Last, and only from the player: it is about the track playing right
        // now rather than about the song as a thing in a library, and it is
        // the one row here nobody reaches for by accident.
        if (song.thumbnailUrl != null) {
            onSaveArtwork?.let {
                ActionRow(SfIcons.Image, stringResource(R.string.save_cover_art), accent = palette.accent, onClick = it)
            }
        }
        onCopyLog?.let {
            ActionRow(SfIcons.Bug, stringResource(R.string.copy_log), accent = palette.accent, onClick = it)
        }
    }

    if (menu) {
        CompositionLocalProvider(LocalActionRowStyle provides ActionRowStyle.Menu) {
            Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()), content = rows)
        }
        return
    }

    if (presentation == SongActionsPresentation.Panel || presentation == SongActionsPresentation.PanelLeft) {
        SideMenuPanel(
            side = if (presentation == SongActionsPresentation.PanelLeft) MenuPanelSide.Start else MenuPanelSide.End,
            anchor = menuAnchor,
            hazeState = hazeState,
            onDismiss = onDismissRequest,
            modifier = modifier,
            artworkPalette = if (artworkSurface) palette else null,
            artworkImageUrl = if (artworkSurface) song.thumbnailUrl else null,
        ) {
            if (pickingSleepTimer) {
                SleepTimerPicker(
                    palette = palette,
                    onBack = {
                        if (startWithSleepTimerPicker) onDismissRequest() else pickingSleepTimer = false
                    },
                )
            } else {
                rows()
                Spacer(Modifier.height(16.dp))
            }
        }
        return
    }

    TintedSheet(palette = palette, imageUrl = song.thumbnailUrl, modifier = modifier) {
        if (pickingSleepTimer) {
            SleepTimerPicker(
                palette = palette,
                onBack = {
                    // Standalone timer (transport icon): picking a time or
                    // going back closes the sheet to the player, Spotify-style.
                    // From the "..." menu: back returns to the menu as before.
                    if (startWithSleepTimerPicker) onDismissRequest() else pickingSleepTimer = false
                },
            )
            return@TintedSheet
        }

        SheetTrackHeader(song, subtitleColor = palette.onBackgroundVariant)
        HorizontalDivider(thickness = 0.5.dp, color = palette.divider)
        rows()
        Spacer(Modifier.height(24.dp))
    }
}

/** How [SongActionsSheet] (and [BrowseActionsSheet]) is being presented. */
enum class SongActionsPresentation {
    /** Tinted bottom sheet with its own header. */
    Sheet,

    /** Rows only, compact — inside [HeldContextMenu]'s separate menu panel. */
    Menu,

    /** Side panel off the right edge: what the ⋮ opens. */
    Panel,

    /** Side panel off the left edge: what holding an item opens. */
    PanelLeft,
}

/** Which edge a [SideMenuPanel] hangs off. */
internal enum class MenuPanelSide { Start, End }

/** Row density and layout, set by whichever surface the rows are drawn on. */
internal enum class ActionRowStyle { Sheet, Menu }

internal val LocalActionRowStyle = staticCompositionLocalOf { ActionRowStyle.Sheet }

/**
 * The still of the screen a menu panel was opened over, for its surface to
 * sample — the page for a ⋮/held menu, the player for the player's ⋯ (see
 * [SnapshotBackdrop], ported from BitChord). Provided by whoever hosts the
 * menu; null leaves the panel on the page layer/haze it sampled before,
 * which over the player was the page underneath it — Beranda, usually —
 * rather than the screen actually opened.
 */
val LocalMenuSnapshotBackdrop = compositionLocalOf<SnapshotBackdrop?> { null }

/**
 * The popup's colours: the theme's own, so the menu reads the same in light and
 * dark whatever the artwork is. Shaped as an [ArtworkPalette] so every row below
 * takes it exactly as it takes a sleeve's.
 */
@Composable
private fun neutralMenuPalette(): ArtworkPalette {
    val scheme = MaterialTheme.colorScheme
    return remember(scheme) {
        ArtworkPalette(
            background = scheme.surfaceContainerHigh,
            wash = scheme.surfaceContainerHigh,
            elevated = scheme.surfaceContainerHighest,
            accent = scheme.primary,
            onBackground = scheme.onSurface,
            onBackgroundVariant = scheme.onSurfaceVariant,
            divider = scheme.onSurface.copy(alpha = 0.08f),
        )
    }
}

/**
 * The break between groups of rows: a hairline on the sheet, and on the
 * menu BitChord's inset hairline with air either side (IosMenuSeparator).
 */
@Composable
private fun GroupSeparator(palette: ArtworkPalette) {
    if (LocalActionRowStyle.current == ActionRowStyle.Menu) {
        // BitChord's IosMenuSeparator: a hairline inset from the panel's
        // edges, with air either side.
        Box(
            Modifier
                .fillMaxWidth()
                .height(17.dp)
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.divider),
            )
        }
    } else {
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 6.dp),
            thickness = 0.5.dp,
            color = palette.divider,
        )
    }
}


/**
 * The material a menu panel is made of, following the listener's App Style:
 * Glass samples the screen behind through [liquidGlass], Frost is a blur of
 * the same screen, Solid is an opaque fill with nothing sampled. What is
 * sampled is [LocalMenuSnapshotBackdrop]'s still of the screen the menu was
 * opened over — the player for its ⋯, the page (bars and all) for a ⋮ — so
 * the panel never shows the page under the player. Without a still (below
 * Android 12, where the backdrop effects cannot run) Glass and Frost fall
 * back to the page's haze, and Frost with no haze source fills solid rather
 * than see-through.
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
internal fun Modifier.menuPanelSurface(shape: RoundedCornerShape, hazeState: HazeState?): Modifier {
    val liquidGlass by AppSettings.liquidGlass.collectAsStateWithLifecycle()
    val reduceDynamicBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val snapshot = LocalMenuSnapshotBackdrop.current
    val surface = MaterialTheme.colorScheme.surfaceContainerHigh
    // A base tint under the sampled materials: the ⋮ panel is composed in a
    // dialog window (it has to sit over the player sheet), and if sampling
    // the page layer across windows ever draws nothing, the panel still has
    // a surface to read against instead of bare scrim. Where sampling works
    // it is opaque and this never shows.
    return clip(shape)
        .background(surface.copy(alpha = 0.6f))
        .then(
            when (AppStyle.of(liquidGlass, reduceDynamicBlur)) {
                AppStyle.GLASS ->
                    if (isGlassSupported()) {
                        Modifier.liquidGlass(shape = shape, backdropOverride = snapshot)
                    } else if (hazeState != null) {
                        Modifier.optimizedHazeEffect(
                            state = hazeState,
                            style = HazeMaterials.regular(surface),
                        )
                    } else {
                        Modifier.background(surface)
                    }
                AppStyle.FROST ->
                    if (snapshot != null && isGlassSupported()) {
                        Modifier.snapshotFrost(snapshot, shape, surface)
                    } else if (hazeState != null) {
                        Modifier.optimizedHazeEffect(
                            state = hazeState,
                            style = HazeMaterials.regular(surface),
                        )
                    } else {
                        Modifier.background(surface)
                    }
                AppStyle.SOLID -> Modifier.background(surface)
            },
        )
        .border(GLASS_EDGE_WIDTH, GLASS_EDGE_COLOR, shape)
}

/**
 * Frost drawn from a recorded [backdrop] instead of the live haze: the still
 * blurred under a surface slab, no lens — BitChord's `menuBackdropFrost`
 * recipe (saturation drawn up, 24dp blur sampled at a quarter) wearing this
 * app's surface colour. The slab is thinner on a dark panel, as there.
 */
private fun Modifier.snapshotFrost(backdrop: Backdrop, shape: RoundedCornerShape, surface: Color): Modifier {
    val fill = surface.copy(alpha = if (surface.luminance() > 0.5f) 0.72f else 0.60f)
    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            colorControls(saturation = 1.8f)
            blur(24.dp.toPx() * 0.25f)
        },
        highlight = null,
        shadow = null,
        onDrawSurface = { drawRect(fill) },
        backdropScale = 0.25f,
    )
}

/** The longest a panel waits for its still before sliding in without it. */
private const val MENU_STILL_WAIT_MS = 150L

/**
 * A menu as a compact panel hung off one edge of the screen: the page
 * left as it stands (no dimming scrim — that is the held menu's, see
 * [HeldContextMenu]), panel growing on a spring from [side] — the ⋮'s from the
 * right, a held item's from the left — wearing the App Style's material (see
 * [menuPanelSurface]). 256dp wide (BitChord's `IosMenuWidth`) and as tall as
 * its rows, capped by the space between the bars' insets, where the rows
 * scroll instead. Shared by the track menu and the album/playlist menu;
 * the held menu is its own lifted-card layout (see [HeldContextMenu]).
 *
 * [scrollContent] can be turned off by a caller whose rows already scroll
 * in their own column; nesting the two vertical scrolls would measure the
 * inner one with unbounded height.
 */
@Composable
internal fun SideMenuPanel(
    side: MenuPanelSide,
    hazeState: HazeState?,
    /**
     * The button (⋮/⋯) or held item this panel hangs off, in window
     * coordinates — BitChord's `IosMenuPopover` anchor. The panel lines its
     * edge up with the anchor's and grows out of the corner nearest it: an
     * anchor in the upper half hangs the panel down from its top, one lower
     * settles the panel at the bottom. Null takes the bottom of [side]'s edge.
     */
    anchor: Rect? = null,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    scrollContent: Boolean = true,
    /**
     * Progress driven by the caller instead of the panel's own entrance,
     * for a caller that keeps its last item composed to play the panel back
     * out. Null animates in on a spring and stays.
     */
    externalProgress: Float? = null,
    /** False fades the panel in place rather than sliding it (reduce motion). */
    travel: Boolean = true,
    /**
     * The track's palette when the panel keeps its artwork wash (the
     * player's menu) instead of the App Style's material; null everywhere
     * else. [artworkImageUrl] is the cover the wash is blurred from.
     */
    artworkPalette: ArtworkPalette? = null,
    artworkImageUrl: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val entrance = remember { Animatable(0f) }
    val reduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val snapshot = LocalMenuSnapshotBackdrop.current
    LaunchedEffect(Unit) {
        if (externalProgress == null) {
            // The still the surface samples is taken as the menu opens and
            // read back a frame or two later; sliding in ahead of it shows
            // the bare base tint, then the screen popping in under the rows.
            // Wait for it, briefly, unseen at progress 0 — BitChord's
            // IosMenuPopover does the same. Only a still that will be sampled
            // is waited for: Solid (reduce dynamic blur) takes none.
            if (snapshot != null && isGlassSupported() && !AppSettings.reduceDynamicBlur.value) {
                withFrameNanos { }
                withFrameNanos { }
                withTimeoutOrNull(MENU_STILL_WAIT_MS) {
                    snapshotFlow { snapshot.hasStill }.first { it }
                }
            }
            entrance.animateTo(
                1f,
                if (reduceAnimation) tween(durationMillis = 140) else spring(dampingRatio = 0.82f, stiffness = 380f),
            )
        }
    }
    val progress = externalProgress ?: entrance.value
    val shape = RoundedCornerShape(30.dp)
    val insets = WindowInsets.safeDrawing
    var overlayOffset by remember { mutableStateOf(Offset.Zero) }
    Layout(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { overlayOffset = it.positionInWindow() },
        content = {
            // No dimming scrim: a ⋮/⋯ panel hangs over the page as it
            // stands, BitChord-style. Only a held item pushes the page
            // back and darkens it (see HeldContextMenu) — the two entries
            // read apart by exactly that. This layer only catches the
            // tap that closes the panel.
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )
            Box(
                Modifier
                    .then(
                        if (artworkPalette != null) {
                            Modifier
                                .clip(shape)
                                .border(0.5.dp, artworkPalette.onBackground.copy(alpha = 0.14f), shape)
                        } else {
                            Modifier.menuPanelSurface(shape, hazeState)
                        },
                    ),
                propagateMinConstraints = true,
            ) {
                if (artworkPalette != null) {
                    ArtworkBackdrop(
                        palette = artworkPalette,
                        imageUrl = artworkImageUrl,
                        modifier = Modifier.matchParentSize(),
                        washFraction = 0.9f,
                        artPx = ROW_ART_PX,
                    )
                    Box(Modifier.matchParentSize().background(artworkPalette.background.copy(alpha = 0.55f)))
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .then(if (scrollContent) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                        .padding(vertical = 14.dp),
                    content = content,
                )
            }
        },
    ) { measurables, constraints ->
        // BitChord IosMenuPopover placement: 14dp margin, safe-drawing top/bottom,
        // panel edge lined up with the anchor's, hangsDown in the upper half,
        // otherwise settled at the lowest spot; growth from the nearest corner.
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val margin = 14.dp.roundToPx()
        val top = insets.getTop(this) + 8.dp.roundToPx()
        val bottom = height - insets.getBottom(this) - 12.dp.roundToPx()
        val scrimPlaceable = measurables[0].measure(Constraints.fixed(width, height))
        val panelWidth = 256.dp.roundToPx().coerceAtMost((width - margin * 2).coerceAtLeast(0))
        val panel = measurables[1].measure(
            Constraints(minWidth = panelWidth, maxWidth = panelWidth, maxHeight = (bottom - top).coerceAtLeast(0)),
        )
        val anchorBounds = anchor?.translate(-overlayOffset)
        val panelX = if (side == MenuPanelSide.Start) {
            (anchorBounds?.left?.toInt() ?: margin)
                .coerceIn(margin, (width - margin - panel.width).coerceAtLeast(margin))
        } else {
            ((anchorBounds?.right?.toInt() ?: (width - margin)) - panel.width)
                .coerceIn(margin, (width - margin - panel.width).coerceAtLeast(margin))
        }
        val lowest = (bottom - panel.height).coerceAtLeast(top)
        val hangsDown = anchorBounds != null && anchorBounds.center.y < height / 2f
        val panelY = if (hangsDown) anchorBounds.top.toInt().coerceIn(top, lowest) else lowest
        layout(width, height) {
            scrimPlaceable.place(0, 0)
            panel.placeWithLayer(panelX, panelY) {
                val p = progress
                alpha = (p * 2.5f).coerceIn(0f, 1f)
                if (travel && !reduceAnimation) {
                    transformOrigin = TransformOrigin(
                        if (side == MenuPanelSide.Start) 0f else 1f,
                        if (hangsDown) 0f else 1f,
                    )
                    val scale = lerp(0.3f, 1f, p)
                    scaleX = scale
                    scaleY = scale
                }
                compositingStrategy = CompositingStrategy.Offscreen
            }
        }
    }
}

/**
 * A bottom sheet wearing the artwork's colours: the tint and its blurred wash
 * behind, the rounded top corners and the drag handle drawn over it.
 *
 * The corners and the handle are this composable's job rather than
 * `ModalBottomSheet`'s because the host has to pass a transparent container for
 * the wash to be visible at all — and a transparent container has nothing left
 * to clip or to hang a handle on.
 *
 * The row list is capped to a fraction of the screen and scrolls internally.
 * Left unbounded, a track with every optional row present — playlist removal,
 * revert, the log — runs past the bottom of the screen with no way to
 * reach what's cut off: a plain Column neither scrolls nor shrinks, so the
 * sheet just grows past the window and sits there stuck at full height.
 */
@Composable
private fun TintedSheet(
    palette: ArtworkPalette,
    imageUrl: String?,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val maxHeight = LocalConfiguration.current.screenHeightDp.dp * 0.85f
    Box(
        modifier
            .fillMaxWidth()
            .clip(SHEET_SHAPE),
    ) {
        ArtworkBackdrop(
            palette = palette,
            imageUrl = imageUrl,
            modifier = Modifier.matchParentSize(),
            // A sheet is a fraction of the height of a page, so the wash has
            // to resolve over a much shorter run to read the same way.
            washFraction = 0.75f,
            artPx = ROW_ART_PX,
        )
        // Padded for the navigation bar (the host sheet draws edge-to-edge
            // with windowInsets = 0): the rows sit above the gesture strip
            // while the wash behind them — matchParentSize of this Box — runs
            // to the bottom of the screen, so the strip is the sheet's own
            // dark wash instead of the dialog window's grey.
            Column(Modifier.fillMaxWidth().heightIn(max = maxHeight).navigationBarsPadding()) {
            // Drawn rather than taken from BottomSheetDefaults, whose handle
            // carries 22dp of padding on each side — half a row's worth of
            // nothing between the grip and the track it is about. Kept outside
            // the scrolling rows below so it stays put as a grab target rather
            // than travelling with the list.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(width = 34.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(palette.onBackground.copy(alpha = 0.35f)),
                )
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                content = content,
            )
        }
    }
}

private val SHEET_SHAPE = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/**
 * One row carrying the whole life of a download: start it, watch it, cancel it,
 * and delete what it produced.
 *
 * A row rather than a screen because that is the size of the decision. The
 * files land in the device's own Music folder, which already has a manager
 * — the Files app — and building a second one inside this app would be
 * duplicating it in a worse place. What this app uniquely knows is which *song*
 * a file belongs to, and that is exactly what this row says.
 *
 * The state comes straight from [Downloads] rather than through the caller: it
 * changes while the sheet is open, and threading a flow through the sheet's
 * signature would buy nothing over reading it where it's drawn — the same
 * arrangement the sleep timer row already uses.
 */
@Composable
private fun DownloadRow(song: Song, palette: ArtworkPalette, isOffline: Boolean, onDownload: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val active by Downloads.active.collectAsStateWithLifecycle()
    val saved by Downloads.saved.collectAsStateWithLifecycle()

    // The record is a claim about a folder the user manages themselves, so it
    // is checked against the disk rather than trusted — re-checked whenever the
    // record for this track changes, which is what makes the row settle onto
    // "Saved" the moment a download finishes.
    //
    // Seeded with the record rather than with null so that moment isn't a
    // flicker: a finished download clears the running state and writes the
    // record in the same breath, and starting pessimistic would show "Download"
    // again for as long as the check off the main thread takes.
    val recorded = saved[song.videoId]
    val file by produceState(recorded?.let(Uri::parse), song.videoId, recorded) {
        value = Downloads.savedUri(context, song.videoId)
    }

    // A failure is worth stating once. Leaving it set would have the row still
    // reporting last week's dead connection the next time the sheet is opened.
    DisposableEffect(song.videoId) {
        onDispose { Downloads.dismissFailure(song.videoId) }
    }

    when (val state = active[song.videoId]) {
        is DownloadState.Queued -> ActionRow(
            icon = SfIcons.Download,
            label = stringResource(R.string.queued),
            value = stringResource(R.string.cancel),
            accent = palette.accent,
        ) { Downloads.cancel(song.videoId) }

        is DownloadState.Running -> ActionRow(
            icon = SfIcons.Download,
            label = stringResource(R.string.download_notification_title),
            // Indeterminate until the first response names a length; a
            // stuck "0%" reads as broken where a bare label reads as starting.
            value = if (state.fraction > 0f) "${(state.fraction * 100).toInt()}%" else null,
            tint = palette.accent,
            accent = palette.accent,
        ) { Downloads.cancel(song.videoId) }

        is DownloadState.Failed -> ActionRow(
            icon = SfIcons.ErrorOutline,
            label = state.reason,
            value = stringResource(R.string.retry),
            // Not the artwork's colour: a failure has to stay legible as a
            // failure whatever the sleeve happens to be tinted.
            tint = MaterialTheme.colorScheme.error,
            accent = MaterialTheme.colorScheme.error,
            onClick = onDownload,
        )

        null -> if (file != null) {
            ActionRow(
                icon = SfIcons.Downloaded,
                label = stringResource(R.string.saved_to_downloads),
                value = stringResource(R.string.delete),
                tint = palette.accent,
                accent = palette.accent,
            ) { scope.launch { Downloads.delete(context, song.videoId) } }
        } else if (!isOffline) {
            ActionRow(
                icon = SfIcons.Download,
                label = stringResource(R.string.download),
                accent = palette.accent,
                onClick = onDownload,
            )
        }
    }
}

/**
 * Sends a device file to the WebDAV server. Sits beside the download row
 * because it is the same idea in the other direction — and like that row it
 * reads its state where it is drawn rather than threading it through the
 * sheet's signature.
 *
 * Shown only for readable local files. A track already on the server, or a
 * stream with no bytes on this device, has nothing to send up.
 */
@Composable
private fun WebDavUploadRow(
    song: Song,
    palette: ArtworkPalette,
    isOffline: Boolean,
    onUpload: (() -> Unit)?,
) {
    onUpload ?: return
    if (!isOffline || !WebDavUploads.isUploadable(song)) return
    val active by WebDavUploads.active.collectAsStateWithLifecycle()
    when (val state = active[song.videoId]) {
        is WebDavUploads.TrackState.Running -> ActionRow(
            icon = SfIcons.FileUpload,
            label = stringResource(R.string.upload_to_webdav),
            value = "${(state.fraction * 100).toInt()}%",
            tint = palette.accent,
            accent = palette.accent,
            // In flight already; there is no cancel, so the row only reports.
            onClick = {},
        )
        is WebDavUploads.TrackState.Failed -> ActionRow(
            icon = SfIcons.FileUpload,
            label = state.reason,
            value = stringResource(R.string.try_again),
            tint = MaterialTheme.colorScheme.error,
            accent = MaterialTheme.colorScheme.error,
            onClick = onUpload,
        )
        else -> ActionRow(
            icon = SfIcons.FileUpload,
            label = stringResource(R.string.upload_to_webdav),
            accent = palette.accent,
            onClick = onUpload,
        )
    }
}

/** End of track or a duration, plus a way out once one is running. */
@Composable
private fun SleepTimerPicker(palette: ArtworkPalette, onBack: () -> Unit) {
    val chosen by SleepTimer.minutes.collectAsStateWithLifecycle()
    val afterTrack by SleepTimer.afterTrack.collectAsStateWithLifecycle()
    val countdown = sleepTimerCountdown()
    val lastCustom by AppSettings.sleepTimerCustomMinutes.collectAsStateWithLifecycle()
    var editingCustom by remember { mutableStateOf(false) }

    if (editingCustom) {
        CustomSleepTimerEditor(
            palette = palette,
            initialMinutes = lastCustom,
            onCancel = { editingCustom = false },
            onStart = { totalMinutes ->
                SleepTimer.startCustom(totalMinutes)
                AppSettings.setSleepTimerCustomMinutes(totalMinutes)
                onBack()
            },
        )
        return
    }

    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 22.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.sleep_timer),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = when {
                        countdown != null -> stringResource(R.string.pause_countdown, countdown)
                        afterTrack -> stringResource(R.string.pause_after_song)
                        else -> stringResource(R.string.pause_after_a_while)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = palette.divider)

        // Finishing the song is the one people reach for at the end of a
        // listen, so it leads rather than sitting under the durations.
        SleepOption(
            label = stringResource(R.string.after_this_song),
            selected = afterTrack,
            accent = palette.accent,
        ) {
            SleepTimer.startAfterTrack()
            onBack()
        }
        SleepTimer.PRESETS.forEach { minutes ->
            SleepOption(
                label = if (minutes == 60) {
                    stringResource(R.string.one_hour)
                } else {
                    pluralStringResource(R.plurals.minute_count, minutes, minutes)
                },
                selected = minutes == chosen,
                accent = palette.accent,
            ) {
                SleepTimer.start(minutes)
                onBack()
            }
        }
        // Any other duration, set with steppers. The row carries the value
        // it will reopen on — the running custom duration while one is
        // armed, otherwise the last one used — so it reads as a choice
        // already made rather than a form to fill in.
        val activeCustom = chosen?.takeIf { SleepTimer.isCustom(it) }
        SleepOption(
            label = stringResource(
                R.string.sleep_timer_custom_value,
                formatSleepDuration(activeCustom ?: lastCustom),
            ),
            selected = activeCustom != null,
            accent = palette.accent,
        ) {
            editingCustom = true
        }
        if (chosen != null || afterTrack) {
            ActionRow(SfIcons.Close, stringResource(R.string.turn_off_timer), accent = palette.accent) {
                SleepTimer.cancel()
                onBack()
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/**
 * The custom-duration editor: hour and minute steppers over the same range
 * the engine accepts (1 minute to 12 hours). Starting here arms the timer
 * exactly like a preset — the caller persists the value for next time.
 */
@Composable
private fun CustomSleepTimerEditor(
    palette: ArtworkPalette,
    initialMinutes: Int,
    onCancel: () -> Unit,
    onStart: (Int) -> Unit,
) {
    var hours by remember(initialMinutes) { mutableStateOf(initialMinutes / 60) }
    var minutes by remember(initialMinutes) { mutableStateOf(initialMinutes % 60) }
    val total = hours * 60 + minutes

    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 22.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onCancel) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.sleep_timer_custom).trimEnd('…'),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = if (total > 0) {
                        formatSleepDuration(total)
                    } else {
                        stringResource(R.string.pause_after_a_while)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = palette.divider)

        SleepStepperRow(
            label = stringResource(R.string.sleep_timer_hours),
            value = hours.toString(),
            onDecrease = { if (hours > 0) hours-- },
            onIncrease = {
                if (hours < SleepTimer.MAX_CUSTOM_MINUTES / 60) {
                    hours++
                    // Twelve hours is the ceiling: no minutes past it.
                    if (hours * 60 + minutes > SleepTimer.MAX_CUSTOM_MINUTES) minutes = 0
                }
            },
        )
        SleepStepperRow(
            label = stringResource(R.string.sleep_timer_minutes),
            value = "%02d".format(minutes),
            onDecrease = {
                if (total > 0) {
                    if (minutes == 0) {
                        minutes = 59
                        hours--
                    } else {
                        minutes--
                    }
                }
            },
            onIncrease = {
                if (total < SleepTimer.MAX_CUSTOM_MINUTES) {
                    if (minutes == 59) {
                        minutes = 0
                        hours++
                    } else {
                        minutes++
                    }
                }
            },
        )
        ActionRow(
            icon = SfIcons.SleepTimer,
            label = stringResource(R.string.sleep_timer_start),
            value = if (total > 0) formatSleepDuration(total) else null,
            accent = palette.accent,
            enabled = total >= SleepTimer.MIN_CUSTOM_MINUTES,
        ) {
            onStart(total)
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** One stepper line of the custom sleep-timer editor: label, − value +. */
@Composable
private fun SleepStepperRow(
    label: String,
    value: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onDecrease) {
            Icon(
                SfIcons.Remove,
                contentDescription = stringResource(R.string.sleep_timer_decrease),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.width(44.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        IconButton(onClick = onIncrease) {
            Icon(
                SfIcons.Add,
                contentDescription = stringResource(R.string.sleep_timer_increase),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

/** "45 minutes", "1 hour", "2 h", "2 h 15 min" — for the custom timer rows. */
@Composable
private fun formatSleepDuration(totalMinutes: Int): String = when {
    totalMinutes < 60 ->
        pluralStringResource(R.plurals.minute_count, totalMinutes, totalMinutes)
    totalMinutes == 60 -> stringResource(R.string.one_hour)
    totalMinutes % 60 == 0 ->
        stringResource(R.string.sleep_timer_duration_h, totalMinutes / 60)
    else ->
        stringResource(R.string.sleep_timer_duration_hm, totalMinutes / 60, totalMinutes % 60)
}

@Composable
private fun SleepOption(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                SfIcons.Check,
                contentDescription = stringResource(R.string.running),
                tint = accent,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

/** What the sleep timer row shows on the right, or null when none is armed. */
@Composable
private fun sleepTimerStatus(): String? {
    val afterTrack by SleepTimer.afterTrack.collectAsStateWithLifecycle()
    return sleepTimerCountdown() ?: stringResource(R.string.after_this_song).takeIf { afterTrack }
}

/** Live "m:ss" until the sleep timer fires, or null when none is running. */
@Composable
private fun sleepTimerCountdown(): String? {
    val deadline by SleepTimer.deadline.collectAsStateWithLifecycle()
    val remaining by produceState<Long?>(initialValue = SleepTimer.remainingMs(), deadline) {
        while (deadline != null) {
            value = SleepTimer.remainingMs()
            delay(1_000)
        }
        value = null
    }
    return remaining?.let {
        val seconds = it / 1000
        "%d:%02d".format(Locale.ROOT, seconds / 60, seconds % 60)
    }
}

/**
 * One line of a bottom sheet's menu. Shared with the playlist picker so the
 * two sheets read as the same control rather than as two lists that happen to
 * look alike.
 *
 * [tint] is for rows whose icon carries state — a filled heart on a liked
 * track — and is otherwise the ordinary foreground. [accent] colours the
 * trailing [value], and defaults to the app's own red: a sheet tinted from
 * artwork passes the artwork's accent instead, so the row belongs to the sheet
 * it is drawn on.
 */
@Composable
internal fun ActionRow(
    icon: ImageVector,
    label: String,
    value: String? = null,
    tint: Color? = null,
    accent: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true,
    description: String? = null,
    onClick: () -> Unit,
) {
    val menu = LocalActionRowStyle.current == ActionRowStyle.Menu
    // The popup sits on a surface rather than the page background, so its
    // text follows the surface's colour — the two differ in light mode.
    val foreground = if (menu) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onBackground
    val alpha = if (enabled) 1f else 0.4f
    val iconView: @Composable () -> Unit = {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = (tint ?: foreground).copy(alpha = alpha),
            modifier = Modifier.size(if (menu) 20.dp else 22.dp),
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .then(
                if (menu) {
                    Modifier.heightIn(min = 44.dp).padding(start = 12.dp, end = 14.dp, top = 11.dp, bottom = 11.dp)
                } else {
                    Modifier.padding(horizontal = 22.dp, vertical = 15.dp)
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The glyph leads in both, as BitChord's IosMenuRow draws it —
        // a fixed column on the menu so labels line up row to row.
        if (menu) {
            Box(Modifier.width(28.dp), contentAlignment = Alignment.Center) { iconView() }
            Spacer(Modifier.width(10.dp))
        } else {
            iconView()
            Spacer(Modifier.width(18.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = foreground.copy(alpha = alpha),
                maxLines = if (menu) 2 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
            )
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = foreground.copy(alpha = alpha * 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (value != null) {
            Spacer(Modifier.width(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = accent.copy(alpha = alpha),
                maxLines = 1,
            )
        }
    }
}

/**
 * The volume bar, moved here from the player: the same hairline slider with
 * its two speaker glyphs, drawn in the sheet's own colours and at the rows'
 * own horizontal padding. No label and no click — the bar is the control.
 */
@Composable
private fun VolumeActionRow(
    volume: SystemVolume,
    palette: ArtworkPalette,
) {
    val level by volume.level.collectAsStateWithLifecycle()
    // Wrapped in its own pill, so the one control in the menu that is a
    // slider reads as a control, not as another row in the list.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(palette.onBackground.copy(alpha = 0.10f))
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
        Icon(
            Icons.AutoMirrored.Rounded.VolumeDown,
            contentDescription = null,
            tint = palette.onBackgroundVariant,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        ThinSlider(
            value = level,
            onValueChange = { volume.set(it) },
            onValueChangeFinished = { volume.refresh() },
            idleHeight = 6.dp,
            activeHeight = 10.dp,
            activeColor = palette.onBackground,
            inactiveColor = palette.onBackground.copy(alpha = 0.26f),
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(10.dp))
        Icon(
            Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = null,
            tint = palette.onBackgroundVariant,
            modifier = Modifier.size(20.dp),
        )
        }
    }
}

/**
 * Stands in for [ActionRow] while whether it belongs on the sheet at all is
 * still unknown — "Open album" or "Open artist" before the lookup for their
 * ids has come back. A spinner rather than the row simply being missing, so
 * it doesn't read as decided against until it actually is.
 */
@Composable
private fun LoadingActionRow(icon: ImageVector, label: String, palette: ArtworkPalette) {
    val menu = LocalActionRowStyle.current == ActionRowStyle.Menu
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (menu) {
                    Modifier.heightIn(min = 44.dp).padding(start = 12.dp, end = 14.dp, top = 11.dp, bottom = 11.dp)
                } else {
                    Modifier.padding(horizontal = 22.dp, vertical = 15.dp)
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.onBackground.copy(alpha = 0.4f),
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(18.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.onBackground.copy(alpha = 0.4f),
            modifier = Modifier.weight(1f),
        )
        CircularProgressIndicator(
            color = palette.onBackgroundVariant,
            strokeWidth = 2.dp,
            modifier = Modifier.size(16.dp),
        )
    }
}

/**
 * The track a sheet is about, drawn at its head. Shared by the actions menu
 * and the playlist picker, which is the same track two taps later.
 *
 * [subtitleColor] exists because the two sheets stand on different ground: the
 * picker's is the flat theme background, where the usual dim grey is right,
 * while the actions sheet is tinted from this very artwork and needs the
 * credit brighter to stay off the wash.
 */
@Composable
internal fun SheetTrackHeader(
    song: Song,
    modifier: Modifier = Modifier,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = song.artworkAt(ROW_ART_PX),
            contentDescription = null,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(8.dp))
                .thumbnailBorder(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            ExplicitSongTitle(
                song = song,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodyMedium,
                color = subtitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** The heading over a sheet's second half — "Add to playlist". */
@Composable
internal fun SheetHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 4.dp),
    )
}
