package com.music.noevx.ui.icons

import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.unit.dp

/**
 * The SF Symbols the settings pages and the iOS-style menus draw, named for
 * what they stand for here rather than for the symbol, so a call site reads
 * `SfIcons.Download` and the choice of symbol lives in one place.
 *
 * The symbols are the ones BitChord takes from Jetpack_SF_Symbols, the port
 * Convx uses, vendored as plain vectors in [SfGlyphs] for the glyphs used
 * here. Apple licenses SF Symbols for apps on its own platforms; using them
 * here follows BitChord's deliberate choice.
 *
 * The port's ready-made vectors are Apple's Regular weight, drawn at 85% opacity,
 * which reads thin and grey beside Convx — that draws them at Bold through the
 * port's own renderer. Here each is rebuilt fully opaque and traced with a stroke
 * of its own colour, which thickens every line evenly to about Bold, and stays a
 * plain vector that drops into any `Icon`.
 */
object SfIcons {
    // ---- Settings ----
    val AccountPlaceholder: ImageVector by lazy { bold(SfGlyphs.SFPersonCropCircleFill) }
    val Add: ImageVector by lazy { bold(SfGlyphs.SFPlus) }
    val Animation: ImageVector by lazy { bold(SfGlyphs.SFFigureWalkMotion) }
    val Appearance: ImageVector by lazy { bold(SfGlyphs.SFPaintbrushPointed) }
    val Apps: ImageVector by lazy { bold(SfGlyphs.SFSquareGrid2x2) }
    val ArrowBack: ImageVector by lazy { bold(SfGlyphs.SFChevronBackward) }
    val AutoAwesome: ImageVector by lazy { bold(SfGlyphs.SFSparkles) }
    val BarChart: ImageVector by lazy { bold(SfGlyphs.SFChartBar) }
    val Bluetooth: ImageVector by lazy { bold(SfGlyphs.SFHeadphones) }
    val BlurOff: ImageVector by lazy { bold(SfGlyphs.SFDrop) }
    val BlurOn: ImageVector by lazy { bold(SfGlyphs.SFDropHalffull) }
    val Brightness: ImageVector by lazy { bold(SfGlyphs.SFSunMax) }
    val Cached: ImageVector by lazy { bold(SfGlyphs.SFArrowTrianglehead2Clockwise) }
    val Check: ImageVector by lazy { bold(SfGlyphs.SFCheckmark) }
    val ChevronRight: ImageVector by lazy { bold(SfGlyphs.SFChevronRight) }
    val Clock: ImageVector by lazy { bold(SfGlyphs.SFClock) }
    val Cloud: ImageVector by lazy { bold(SfGlyphs.SFIcloud) }
    val CloudUpload: ImageVector by lazy { bold(SfGlyphs.SFIcloudAndArrowUp) }
    val Phone: ImageVector by lazy { bold(SfGlyphs.SFIphone) }
    val CloudDone: ImageVector by lazy { bold(SfGlyphs.SFCheckmarkIcloud) }
    val CloudOff: ImageVector by lazy { bold(SfGlyphs.SFIcloudSlash) }
    val ContentCopy: ImageVector by lazy { bold(SfGlyphs.SFDocumentOnDocument) }
    val DeleteSweep: ImageVector by lazy { bold(SfGlyphs.SFTrash) }
    val Dns: ImageVector by lazy { bold(SfGlyphs.SFServerRack) }
    val Download: ImageVector by lazy { bold(SfGlyphs.SFArrowDownCircle) }
    val DragHandle: ImageVector by lazy { bold(SfGlyphs.SFLine3Horizontal) }
    val Draw: ImageVector by lazy { bold(SfGlyphs.SFPencilTip) }
    val ErrorOutline: ImageVector by lazy { bold(SfGlyphs.SFExclamationmarkCircle) }
    val Extension: ImageVector by lazy { bold(SfGlyphs.SFPuzzlepieceExtension) }
    val FileDownload: ImageVector by lazy { bold(SfGlyphs.SFArrowDownDocument) }
    val FileDownloadOff: ImageVector by lazy { bold(SfGlyphs.SFIcloudSlash) }
    val FileUpload: ImageVector by lazy { bold(SfGlyphs.SFArrowUpDocument) }
    val FilterAlt: ImageVector by lazy { bold(SfGlyphs.SFLine3HorizontalDecreaseCircle) }
    val Folder: ImageVector by lazy { bold(SfGlyphs.SFFolder) }
    val Font: ImageVector by lazy { bold(SfGlyphs.SFTextformat) }
    val FrameRate: ImageVector by lazy { bold(SfGlyphs.SFStopwatch) }
    val Fullscreen: ImageVector by lazy { bold(SfGlyphs.SFArrowUpLeftAndArrowDownRight) }
    val Gradient: ImageVector by lazy { bold(SfGlyphs.SFCircleLefthalfFilled) }
    val GraphicEq: ImageVector by lazy { bold(SfGlyphs.SFWaveform) }
    val Groups: ImageVector by lazy { bold(SfGlyphs.SFPerson2) }
    val History: ImageVector by lazy { bold(SfGlyphs.SFClockArrowTriangleheadCounterclockwiseRotate90) }
    val Key: ImageVector by lazy { bold(SfGlyphs.SFKey) }
    val Label: ImageVector by lazy { bold(SfGlyphs.SFTag) }
    val Language: ImageVector by lazy { bold(SfGlyphs.SFGlobe) }
    val LibraryMusic: ImageVector by lazy { bold(SfGlyphs.SFMusicNoteHouse) }
    val LocalOffer: ImageVector by lazy { bold(SfGlyphs.SFTag) }
    val Lock: ImageVector by lazy { bold(SfGlyphs.SFLock) }
    val Login: ImageVector by lazy { bold(SfGlyphs.SFArrowRightCircle) }
    val Logout: ImageVector by lazy { bold(SfGlyphs.SFRectanglePortraitAndArrowRight) }
    val Miscellaneous: ImageVector by lazy { bold(SfGlyphs.SFEllipsisCircle) }
    val MotionPhotosOff: ImageVector by lazy { bold(SfGlyphs.SFLivephotoSlash) }
    val MusicNote: ImageVector by lazy { bold(SfGlyphs.SFMusicNote) }
    val MusicOff: ImageVector by lazy { bold(SfGlyphs.SFMusicNoteSlash) }
    val Notes: ImageVector by lazy { bold(SfGlyphs.SFTextAlignleft) }
    val Performance: ImageVector by lazy { bold(SfGlyphs.SFGaugeWithDotsNeedle67percent) }
    val Person: ImageVector by lazy { bold(SfGlyphs.SFPerson) }
    val PlayCircle: ImageVector by lazy { bold(SfGlyphs.SFPlayCircle) }
    val PlaylistPlay: ImageVector by lazy { bold(SfGlyphs.SFMusicNoteList) }
    val RadioButtonChecked: ImageVector by lazy { bold(SfGlyphs.SFRecordCircle) }
    val Settings: ImageVector by lazy { bold(SfGlyphs.SFGearshape) }
    val Share: ImageVector by lazy { bold(SfGlyphs.SFSquareAndArrowUp) }
    val ShowChart: ImageVector by lazy { bold(SfGlyphs.SFChartLineUptrendXyaxis) }
    val SignalCellularAlt: ImageVector by lazy { bold(SfGlyphs.SFCellularbars) }
    val SmartButton: ImageVector by lazy { bold(SfGlyphs.SFHandTap) }
    val Storage: ImageVector by lazy { bold(SfGlyphs.SFInternaldrive) }
    val SurroundSound: ImageVector by lazy { bold(SfGlyphs.SFHifispeaker) }
    val SwitchAccount: ImageVector by lazy { bold(SfGlyphs.SFPersonCropCircle) }
    val Translate: ImageVector by lazy { bold(SfGlyphs.SFCharacterBubble) }
    val Tune: ImageVector by lazy { bold(SfGlyphs.SFSliderHorizontal3) }
    val Usb: ImageVector by lazy { bold(SfGlyphs.SFCableConnector) }
    val VisibilityOff: ImageVector by lazy { bold(SfGlyphs.SFEyeSlash) }
    val VolumeOff: ImageVector by lazy { bold(SfGlyphs.SFSpeakerSlash) }
    val VolumeUp: ImageVector by lazy { bold(SfGlyphs.SFSpeakerWave2) }
    val Warning: ImageVector by lazy { bold(SfGlyphs.SFExclamationmarkTriangle) }
    val Watch: ImageVector by lazy { bold(SfGlyphs.SFApplewatch) }
    val Waves: ImageVector by lazy { bold(SfGlyphs.SFWaterWaves) }
    val WebAssetOff: ImageVector by lazy { bold(SfGlyphs.SFRectangleSlash) }
    val Wifi: ImageVector by lazy { bold(SfGlyphs.SFWifi) }
    val YourData: ImageVector by lazy { bold(SfGlyphs.SFArchivebox) }
    val Message: ImageVector by lazy { bold(SfGlyphs.SFMessage) }
    val Flame: ImageVector by lazy { bold(SfGlyphs.SFFlame) }
    val Home: ImageVector by lazy { bold(SfGlyphs.SFHouse) }
    val Bell: ImageVector by lazy { bold(SfGlyphs.SFBell) }
    val Pause: ImageVector by lazy { bold(SfGlyphs.SFPause) }
    val Link: ImageVector by lazy { bold(SfGlyphs.SFLink) }
    val Send: ImageVector by lazy { bold(SfGlyphs.SFPaperplane) }
    val Remove: ImageVector by lazy { bold(SfGlyphs.SFMinus) }
    val Circle: ImageVector by lazy { bold(SfGlyphs.SFCircle) }
    val Image: ImageVector by lazy { bold(SfGlyphs.SFPhoto) }
    val ArrowUp: ImageVector by lazy { bold(SfGlyphs.SFArrowUp) }
    val ArrowDown: ImageVector by lazy { bold(SfGlyphs.SFArrowDown) }
    val Search: ImageVector by lazy { bold(SfGlyphs.SFMagnifyingglass) }
    val Memory: ImageVector by lazy { bold(SfGlyphs.SFMemorychip) }
    val Badge: ImageVector by lazy { bold(SfGlyphs.SFPersonBadgeShieldCheckmark) }
    val MoreHoriz: ImageVector by lazy { bold(SfGlyphs.SFEllipsis) }
    val AlignCenter: ImageVector by lazy { bold(SfGlyphs.SFTextAligncenter) }
    val Tv: ImageVector by lazy { bold(SfGlyphs.SFTv) }
    val FastRewind: ImageVector by lazy { bold(SfGlyphs.SFBackwardFill) }
    val FastForward: ImageVector by lazy { bold(SfGlyphs.SFForwardFill) }
    val NorthWest: ImageVector by lazy { bold(SfGlyphs.SFArrowUpLeft) }

    // ---- Menus ----
    val AddToPlaylist: ImageVector by lazy { bold(SfGlyphs.SFTextBadgePlus) }
    val Album: ImageVector by lazy { bold(SfGlyphs.SFSquareStack) }
    val Artist: ImageVector by lazy { bold(SfGlyphs.SFMusicMicrophone) }
    val Bug: ImageVector by lazy { bold(SfGlyphs.SFLadybug) }
    val Close: ImageVector by lazy { bold(SfGlyphs.SFXmark) }
    val Downloaded: ImageVector by lazy { bold(SfGlyphs.SFCheckmarkCircle) }
    val Heart: ImageVector by lazy { bold(SfGlyphs.SFHeart) }
    val HeartFill: ImageVector by lazy { bold(SfGlyphs.SFHeartFill) }
    val Info: ImageVector by lazy { bold(SfGlyphs.SFInfoCircle) }
    val Open: ImageVector by lazy { bold(SfGlyphs.SFChevronRight) }
    val Pencil: ImageVector by lazy { bold(SfGlyphs.SFPencil) }
    val Pin: ImageVector by lazy { bold(SfGlyphs.SFPin) }
    val Play: ImageVector by lazy { bold(SfGlyphs.SFPlay) }
    val PlayLast: ImageVector by lazy { bold(SfGlyphs.SFTextLineLastAndArrowtriangleForward) }
    val PlayNext: ImageVector by lazy { bold(SfGlyphs.SFTextLineFirstAndArrowtriangleForward) }
    val Radio: ImageVector by lazy { bold(SfGlyphs.SFDotRadiowavesLeftAndRight) }
    val RemoveFromPlaylist: ImageVector by lazy { bold(SfGlyphs.SFTextBadgeMinus) }
    val Reorder: ImageVector by lazy { bold(SfGlyphs.SFArrowUpArrowDown) }
    val Revert: ImageVector by lazy { bold(SfGlyphs.SFArrowUturnBackward) }
    val Shuffle: ImageVector by lazy { bold(SfGlyphs.SFShuffle) }
    val SleepTimer: ImageVector by lazy { bold(SfGlyphs.SFMoonZzz) }
    val Sliders: ImageVector by lazy { bold(SfGlyphs.SFSliderHorizontal3) }
    val Star: ImageVector by lazy { bold(SfGlyphs.SFStar) }
    val StarFill: ImageVector by lazy { bold(SfGlyphs.SFStarFill) }
    val Trash: ImageVector by lazy { bold(SfGlyphs.SFTrash) }
    val Upgrade: ImageVector by lazy { bold(SfGlyphs.SFSparkles) }
    val Upload: ImageVector by lazy { bold(SfGlyphs.SFArrowUpCircle) }
    val Video: ImageVector by lazy { bold(SfGlyphs.SFVideo) }

    /** Added to every line, in the symbols' own units: Regular's ~1.7 to Bold's ~2.6. */
    internal const val BOLD_STROKE = 0.9f

    /**
     * The port cuts every symbol to its own bounds, so drawn as it comes each one
     * is stretched to fill whatever box it is given: a square gear fills it, a wide
     * two-person glyph shrinks to fit its width, and a row of them reads as a jumble
     * of sizes. Apple sets them all at one point size instead. So does this: every
     * symbol goes onto one square canvas of [CANVAS] units, at the units it was
     * drawn in, centred — only one too large for the canvas is scaled to fit.
     */
    internal const val CANVAS = 31f

    /** A [width]×[height] drawing, in symbol units, centred on the shared canvas. */
    internal inline fun canvas(
        name: String,
        width: Float,
        height: Float,
        autoMirror: Boolean = false,
        content: ImageVector.Builder.() -> Unit,
    ): ImageVector {
        val fit = minOf(1f, CANVAS / width, CANVAS / height)
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = CANVAS,
            viewportHeight = CANVAS,
            autoMirror = autoMirror,
        ).apply {
            addGroup(
                translationX = (CANVAS - width * fit) / 2f,
                translationY = (CANVAS - height * fit) / 2f,
                scaleX = fit,
                scaleY = fit,
            )
            content()
            clearGroup()
        }.build()
    }

    /** Grown by half the stroke on every side, which the added line reaches into. */
    private fun bold(regular: ImageVector): ImageVector {
        val pad = BOLD_STROKE / 2f
        return canvas(
            name = regular.name + ".bold",
            width = regular.viewportWidth + pad * 2f,
            height = regular.viewportHeight + pad * 2f,
            autoMirror = regular.autoMirror,
        ) {
            addGroup(translationX = pad, translationY = pad)
            copyInto(this, regular.root)
            clearGroup()
        }
    }

    /**
     * Adds every node of [group] to [builder], each fully opaque and traced with
     * [extraStroke] more line — Bold's by default. Give it Apple's own Regular
     * vectors: a symbol already made bold here would be thickened twice.
     */
    internal fun copyInto(builder: ImageVector.Builder, group: VectorGroup, extraStroke: Float = BOLD_STROKE) {
        for (node in group) {
            when (node) {
                is VectorGroup -> {
                    builder.addGroup(
                        name = node.name,
                        rotate = node.rotation,
                        pivotX = node.pivotX,
                        pivotY = node.pivotY,
                        scaleX = node.scaleX,
                        scaleY = node.scaleY,
                        translationX = node.translationX,
                        translationY = node.translationY,
                        clipPathData = node.clipPathData,
                    )
                    copyInto(builder, node, extraStroke)
                    builder.clearGroup()
                }
                is VectorPath -> builder.addPath(
                    pathData = node.pathData,
                    pathFillType = node.pathFillType,
                    name = node.name,
                    fill = node.fill,
                    fillAlpha = 1f,
                    // A filled shape's outline traced in its own colour: every
                    // line grows by the stroke's width, half on each side.
                    stroke = node.stroke ?: node.fill,
                    strokeAlpha = 1f,
                    strokeLineWidth = node.strokeLineWidth + extraStroke,
                    strokeLineCap = node.strokeLineCap,
                    strokeLineJoin = StrokeJoin.Round,
                    strokeLineMiter = node.strokeLineMiter,
                )
            }
        }
    }
}
