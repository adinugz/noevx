package com.music.noevx.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * The SF Symbol glyphs [SfIcons] draws, as plain vectors — the same shapes
 * BitChord takes from the Jetpack_SF_Symbols port, vendored for the glyphs
 * actually used so the whole 7,000-symbol library stays out of the APK.
 * Apple licenses SF Symbols for apps on its own platforms; using them here
 * follows BitChord's deliberate choice, as [SfIcons] records.
 */
internal object SfGlyphs {
    val SFApplewatch: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFApplewatch",
            defaultWidth = 16.883.dp,
            defaultHeight = 24.dp,
            viewportWidth = 18.418f,
            viewportHeight = 26.182f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0.762 17.949C0.762 19.893 1.504 21.27 2.92 22.051C3.584 22.412 3.936 22.813 4.189 23.613L4.629 25.078C4.854 25.82 5.381 26.182 6.152 26.182L11.826 26.182C12.637 26.182 13.125 25.83 13.35 25.078L13.799 23.613C14.043 22.813 14.404 22.412 15.068 22.051C16.484 21.27 17.217 19.893 17.217 17.949L17.217 8.242C17.217 6.299 16.484 4.912 15.068 4.131C14.404 3.779 14.043 3.379 13.799 2.578L13.35 1.113C13.144 0.381 12.627 0.01 11.826 0.01L6.152 0.01C5.381 0.01 4.854 0.371 4.629 1.113L4.189 2.578C3.945 3.369 3.594 3.789 2.92 4.131C1.514 4.883 0.762 6.279 0.762 8.242ZM2.344 17.725L2.344 8.467C2.344 6.465 3.516 5.264 5.488 5.264L12.51 5.264C14.473 5.264 15.635 6.465 15.635 8.467L15.635 17.725C15.635 19.717 14.473 20.918 12.51 20.918L5.488 20.918C3.516 20.918 2.344 19.717 2.344 17.725ZM16.914 12.246L17.393 12.246C18.008 12.246 18.418 11.816 18.418 11.143L18.418 9.414C18.418 8.73 18.008 8.301 17.393 8.301L16.914 8.301Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFArchivebox: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFArchivebox",
            defaultWidth = 24.dp,
            defaultHeight = 21.77.dp,
            viewportWidth = 25.332f,
            viewportHeight = 22.979f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M5.518 22.979L19.443 22.979C21.846 22.979 23.135 21.729 23.135 19.336L23.135 5.85L21.396 5.85L21.396 19.404C21.396 20.664 20.693 21.348 19.453 21.348L5.518 21.348C4.248 21.348 3.564 20.664 3.564 19.404L3.564 5.85L1.836 5.85L1.836 19.336C1.836 21.738 3.125 22.979 5.518 22.979ZM8.271 11.68L16.699 11.68C17.207 11.68 17.539 11.338 17.539 10.82L17.539 10.439C17.539 9.912 17.207 9.59 16.699 9.59L8.271 9.59C7.773 9.59 7.441 9.912 7.441 10.439L7.441 10.82C7.441 11.338 7.773 11.68 8.271 11.68ZM2.246 6.641L22.725 6.641C24.17 6.641 24.971 5.723 24.971 4.297L24.971 2.373C24.971 0.938 24.17 0.029 22.725 0.029L2.246 0.029C0.859 0.029 0 0.938 0 2.373L0 4.297C0 5.723 0.801 6.641 2.246 6.641ZM2.646 5.01C2.012 5.01 1.729 4.707 1.729 4.063L1.729 2.598C1.729 1.963 2.012 1.66 2.646 1.66L22.334 1.66C22.969 1.66 23.242 1.963 23.242 2.598L23.242 4.063C23.242 4.707 22.969 5.01 22.334 5.01Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFArrowDown: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFArrowDown",
            defaultWidth = 19.527.dp,
            defaultHeight = 24.dp,
            viewportWidth = 19.268f,
            viewportHeight = 23.682f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M9.453 23.682C9.717 23.682 9.961 23.574 10.166 23.359L18.613 14.912C18.818 14.697 18.906 14.482 18.906 14.229C18.906 13.691 18.516 13.291 17.988 13.291C17.734 13.291 17.48 13.379 17.315 13.545L13.848 16.973L9.443 21.738L5.059 16.973L1.592 13.545C1.426 13.379 1.172 13.291 0.918 13.291C0.391 13.291 0 13.691 0 14.229C0 14.482 0.088 14.697 0.293 14.912L8.74 23.359C8.945 23.574 9.189 23.682 9.453 23.682ZM9.453 22.5C9.951 22.5 10.293 22.148 10.293 21.65L10.4 18.115L10.4 0.938C10.4 0.391 10.01 0 9.453 0C8.896 0 8.506 0.391 8.506 0.938L8.506 18.115L8.613 21.66C8.613 22.148 8.955 22.5 9.453 22.5Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFArrowDownCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFArrowDownCircle",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M12.715 6.416C12.256 6.416 11.865 6.797 11.865 7.256L11.865 14.795L11.934 17.266C11.953 17.734 12.324 18.008 12.715 18.008C13.106 18.008 13.486 17.734 13.496 17.266L13.574 14.795L13.574 7.256C13.574 6.797 13.184 6.416 12.715 6.416ZM12.715 19.023C12.939 19.023 13.125 18.955 13.34 18.74L17.52 14.678C17.676 14.512 17.773 14.336 17.773 14.111C17.773 13.672 17.432 13.35 16.992 13.35C16.777 13.35 16.553 13.438 16.396 13.613L14.326 15.791L12.715 17.48L12.715 17.48L11.104 15.791L9.023 13.613C8.877 13.438 8.643 13.35 8.428 13.35C7.979 13.35 7.656 13.672 7.656 14.111C7.656 14.336 7.744 14.512 7.91 14.678L12.1 18.74C12.305 18.955 12.5 19.023 12.715 19.023Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFArrowDownDocument: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFArrowDownDocument",
            defaultWidth = 19.012.dp,
            defaultHeight = 24.dp,
            viewportWidth = 21.328f,
            viewportHeight = 26.924f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M3.76 26.924L17.207 26.924C19.707 26.924 20.967 25.635 20.967 23.125L20.967 11.436C20.967 9.98 20.791 9.346 19.883 8.428L12.646 1.094C11.787 0.205 11.084 0.01 9.785 0.01L3.76 0.01C1.279 0.01 0 1.289 0 3.809L0 23.125C0 25.645 1.26 26.924 3.76 26.924ZM3.848 25.195C2.451 25.195 1.729 24.453 1.729 23.086L1.729 3.848C1.729 2.51 2.451 1.738 3.857 1.738L9.639 1.738L9.639 9.219C9.639 10.713 10.391 11.436 11.856 11.436L19.238 11.436L19.238 23.086C19.238 24.453 18.516 25.195 17.109 25.195ZM12.041 9.805C11.494 9.805 11.269 9.59 11.269 9.033L11.269 2.08L18.896 9.805Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M6.709 18.389C6.27 18.389 5.947 18.701 5.947 19.141C5.947 19.404 6.064 19.59 6.24 19.756L9.912 23.193C10.137 23.398 10.303 23.477 10.518 23.477C10.752 23.477 10.908 23.398 11.123 23.193L14.795 19.756C14.981 19.59 15.098 19.404 15.098 19.141C15.098 18.701 14.766 18.389 14.336 18.389C14.111 18.389 13.896 18.477 13.75 18.633L12.705 19.707L10.644 21.816L10.391 21.816L8.34 19.707L7.285 18.633C7.139 18.477 6.914 18.389 6.709 18.389ZM10.518 13.164C10.078 13.164 9.697 13.525 9.697 13.965L9.697 18.965L9.805 22.021C9.844 22.949 11.191 22.949 11.231 22.021L11.348 18.965L11.348 13.965C11.348 13.525 10.967 13.164 10.518 13.164Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFArrowRightCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFArrowRightCircle",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M7.275 13.564L15.195 13.564L17.188 13.496C17.617 13.477 17.969 13.135 17.969 12.715C17.969 12.285 17.617 11.953 17.188 11.934L15.195 11.865L7.275 11.856C6.816 11.856 6.436 12.246 6.436 12.715C6.436 13.174 6.816 13.564 7.275 13.564ZM14.131 17.773C14.365 17.773 14.531 17.685 14.697 17.52L18.76 13.33C18.975 13.115 19.053 12.93 19.053 12.715C19.053 12.49 18.975 12.305 18.76 12.09L14.697 7.91C14.531 7.744 14.365 7.656 14.131 7.656C13.691 7.656 13.369 7.998 13.369 8.438C13.369 8.652 13.457 8.877 13.633 9.023L15.811 11.104L17.5 12.715L17.5 12.715L15.811 14.326L13.633 16.406C13.457 16.553 13.369 16.787 13.369 17.002C13.369 17.441 13.691 17.773 14.131 17.773Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFArrowTrianglehead2Clockwise: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFArrowTrianglehead2Clockwise",
            defaultWidth = 20.25.dp,
            defaultHeight = 24.dp,
            viewportWidth = 25.801f,
            viewportHeight = 30.579f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M10.957 0.792L10.957 6.486C10.957 7.277 11.504 7.492 12.129 7.052L16.084 4.279C16.602 3.917 16.611 3.38 16.084 3.009L12.139 0.236C11.504 -0.223 10.957 0.001 10.957 0.792ZM1.816 15.285C1.816 9.259 6.689 4.386 12.715 4.386C13.213 4.386 13.623 3.976 13.623 3.468C13.623 2.98 13.223 2.57 12.725 2.56C5.684 2.57 0 8.263 0 15.285C0 19.025 1.631 22.443 4.258 24.777C4.746 25.216 5.361 25.07 5.654 24.669C5.908 24.318 5.928 23.839 5.449 23.41C3.203 21.398 1.816 18.488 1.816 15.285ZM14.482 29.767L14.482 24.074C14.482 23.292 13.936 23.068 13.311 23.507L9.355 26.281C8.828 26.652 8.818 27.189 9.355 27.56L13.301 30.333C13.936 30.783 14.482 30.568 14.482 29.767ZM23.613 15.285C23.613 21.31 18.74 26.183 12.715 26.183C12.227 26.183 11.816 26.593 11.816 27.091C11.816 27.589 12.217 27.99 12.705 27.999C19.746 27.99 25.44 22.306 25.44 15.285C25.44 11.544 23.809 8.126 21.172 5.783C20.693 5.353 20.068 5.499 19.785 5.9C19.521 6.251 19.512 6.72 19.98 7.15C22.236 9.171 23.613 12.082 23.613 15.285Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFArrowUp: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFArrowUp",
            defaultWidth = 19.527.dp,
            defaultHeight = 24.dp,
            viewportWidth = 19.268f,
            viewportHeight = 23.682f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0.918 10.391C1.172 10.391 1.426 10.303 1.592 10.137L5.059 6.709L9.443 1.943L13.848 6.709L17.315 10.137C17.48 10.303 17.734 10.391 17.988 10.391C18.516 10.391 18.906 9.99 18.906 9.453C18.906 9.199 18.818 8.984 18.613 8.77L10.166 0.322C9.961 0.107 9.717 0 9.453 0C9.189 0 8.945 0.107 8.74 0.322L0.293 8.77C0.088 8.984 0 9.199 0 9.453C0 9.99 0.391 10.391 0.918 10.391ZM9.453 23.682C10.01 23.682 10.4 23.291 10.4 22.744L10.4 5.566L10.293 2.031C10.293 1.533 9.951 1.182 9.453 1.182C8.955 1.182 8.613 1.533 8.613 2.021L8.506 5.566L8.506 22.744C8.506 23.291 8.896 23.682 9.453 23.682Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFArrowUpArrowDown: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFArrowUpArrowDown",
            defaultWidth = 24.dp,
            defaultHeight = 19.351.dp,
            viewportWidth = 29.717f,
            viewportHeight = 23.96f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M22.705 21.995L22.91 18.176L22.91 0.96C22.91 0.413 22.51 0.002 21.953 0.002C21.396 0.002 20.996 0.413 20.996 0.96L20.996 18.176L21.221 21.995C21.26 22.473 21.602 22.737 21.963 22.737C22.334 22.737 22.676 22.473 22.705 21.995ZM16.172 15.774C15.986 15.579 15.771 15.491 15.498 15.491C14.941 15.491 14.551 15.872 14.551 16.438C14.551 16.682 14.668 16.956 14.863 17.151L21.24 23.635C21.631 24.045 22.256 24.065 22.666 23.635L29.043 17.151C29.238 16.956 29.355 16.682 29.355 16.438C29.355 15.872 28.965 15.491 28.418 15.491C28.145 15.491 27.93 15.579 27.734 15.774L24.961 18.616L21.953 22.044L18.955 18.616Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M8.154 1.946C8.125 1.477 7.783 1.204 7.412 1.204C7.061 1.204 6.709 1.477 6.67 1.946L6.455 5.764L6.455 22.991C6.455 23.538 6.846 23.948 7.402 23.948C7.959 23.948 8.359 23.538 8.359 22.991L8.359 5.764ZM1.621 8.176L4.404 5.335L7.402 1.907L10.41 5.335L13.184 8.176C13.379 8.372 13.594 8.46 13.867 8.46C14.414 8.46 14.814 8.079 14.814 7.512C14.814 7.258 14.697 6.985 14.502 6.79L8.125 0.315C7.705 -0.115 7.09 -0.095 6.689 0.315L0.313 6.79C0.117 6.985 0 7.258 0 7.512C0 8.079 0.391 8.46 0.947 8.46C1.221 8.46 1.436 8.372 1.621 8.176Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFArrowUpCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFArrowUpCircle",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M12.715 19.023C13.184 19.023 13.574 18.643 13.574 18.193L13.574 10.654L13.496 8.184C13.486 7.705 13.106 7.432 12.715 7.432C12.324 7.432 11.953 7.705 11.934 8.184L11.865 10.654L11.865 18.193C11.865 18.643 12.256 19.023 12.715 19.023ZM12.715 6.416C12.5 6.416 12.305 6.484 12.1 6.699L7.91 10.771C7.744 10.928 7.656 11.104 7.656 11.328C7.656 11.768 7.979 12.09 8.428 12.09C8.643 12.09 8.877 12.002 9.023 11.836L11.104 9.648L12.715 7.959L12.715 7.959L14.326 9.648L16.396 11.836C16.553 12.002 16.777 12.09 16.992 12.09C17.432 12.09 17.773 11.768 17.773 11.328C17.773 11.104 17.676 10.928 17.52 10.771L13.34 6.699C13.125 6.484 12.939 6.416 12.715 6.416Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFArrowUpDocument: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFArrowUpDocument",
            defaultWidth = 19.012.dp,
            defaultHeight = 24.dp,
            viewportWidth = 21.328f,
            viewportHeight = 26.924f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M3.76 26.924L17.207 26.924C19.707 26.924 20.967 25.635 20.967 23.125L20.967 11.436C20.967 9.98 20.791 9.346 19.883 8.428L12.646 1.094C11.787 0.205 11.084 0.01 9.785 0.01L3.76 0.01C1.279 0.01 0 1.289 0 3.809L0 23.125C0 25.645 1.26 26.924 3.76 26.924ZM3.848 25.195C2.451 25.195 1.729 24.453 1.729 23.086L1.729 3.848C1.729 2.51 2.451 1.738 3.857 1.738L9.639 1.738L9.639 9.219C9.639 10.713 10.391 11.436 11.856 11.436L19.238 11.436L19.238 23.086C19.238 24.453 18.516 25.195 17.109 25.195ZM12.041 9.805C11.494 9.805 11.269 9.59 11.269 9.033L11.269 2.08L18.896 9.805Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M6.709 18.252C6.914 18.252 7.139 18.164 7.285 18.008L8.34 16.934L10.391 14.824L10.644 14.824L12.705 16.934L13.75 18.008C13.896 18.164 14.111 18.252 14.336 18.252C14.766 18.252 15.098 17.94 15.098 17.5C15.098 17.236 14.981 17.051 14.795 16.885L11.123 13.438C10.908 13.242 10.752 13.164 10.518 13.164C10.303 13.164 10.137 13.242 9.912 13.438L6.24 16.885C6.064 17.051 5.947 17.236 5.947 17.5C5.947 17.94 6.27 18.252 6.709 18.252ZM10.518 23.477C10.967 23.477 11.348 23.115 11.348 22.676L11.348 17.676L11.231 14.619C11.191 13.691 9.844 13.691 9.805 14.619L9.697 17.676L9.697 22.676C9.697 23.115 10.078 23.477 10.518 23.477Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFArrowUpLeft: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFArrowUpLeft",
            defaultWidth = 24.dp,
            defaultHeight = 23.527.dp,
            viewportWidth = 18.838f,
            viewportHeight = 18.467f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M18.203 18.164C18.594 17.773 18.604 17.227 18.203 16.826L4.961 3.574L2.344 1.113C1.982 0.752 1.484 0.762 1.143 1.104C0.801 1.455 0.781 1.943 1.152 2.305L3.613 4.922L16.855 18.164C17.266 18.574 17.813 18.545 18.203 18.164ZM1.934 8.33L1.709 1.699L8.838 1.914L13.916 1.914C14.424 1.914 14.873 1.484 14.873 0.967C14.873 0.459 14.473 0 13.867 0L1.055 0C0.42 0 0.02 0.43 0.02 1.035L0 13.848C0 14.424 0.459 14.854 0.977 14.854C1.504 14.854 1.934 14.394 1.934 13.887Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFArrowUpLeftAndArrowDownRight: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFArrowUpLeftAndArrowDownRight",
            defaultWidth = 24.dp,
            defaultHeight = 23.662.dp,
            viewportWidth = 24.238f,
            viewportHeight = 23.896f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0.986 10.029C1.553 10.029 1.953 9.609 1.953 9.033L1.953 7.314L1.729 3.008L5.361 6.768L9.365 10.811C9.551 10.996 9.785 11.094 10.049 11.094C10.654 11.094 11.094 10.693 11.094 10.088C11.094 9.814 10.996 9.561 10.801 9.365L6.777 5.332L3.008 1.719L7.324 1.943L9.043 1.943C9.609 1.943 10.049 1.553 10.049 0.977C10.049 0.4 9.619 0 9.043 0L1.719 0C0.635 0 0 0.635 0 1.719L0 9.033C0 9.59 0.41 10.029 0.986 10.029ZM14.834 23.887L22.148 23.887C23.242 23.887 23.877 23.252 23.877 22.168L23.877 14.854C23.877 14.297 23.467 13.857 22.891 13.857C22.324 13.857 21.924 14.277 21.924 14.854L21.924 16.572L22.148 20.879L18.506 17.119L14.512 13.076C14.326 12.891 14.082 12.793 13.828 12.793C13.223 12.793 12.783 13.193 12.783 13.799C12.783 14.072 12.881 14.326 13.076 14.521L17.1 18.555L20.869 22.168L16.543 21.943L14.834 21.943C14.268 21.943 13.828 22.334 13.828 22.91C13.828 23.486 14.258 23.887 14.834 23.887Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFArrowUturnBackward: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFArrowUturnBackward",
            defaultWidth = 24.dp,
            defaultHeight = 23.152.dp,
            viewportWidth = 24.043f,
            viewportHeight = 23.193f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0 8.408C0 8.672 0.098 8.916 0.313 9.121L7.793 16.504C7.979 16.69 8.252 16.797 8.486 16.797C9.053 16.797 9.424 16.406 9.424 15.859C9.424 15.586 9.336 15.371 9.17 15.205L5.313 11.416L1.885 8.408L5.313 5.4L9.17 1.611C9.336 1.445 9.424 1.23 9.424 0.957C9.424 0.41 9.053 0.02 8.486 0.02C8.252 0.02 7.979 0.127 7.793 0.313L0.313 7.695C0.098 7.9 0 8.145 0 8.408ZM10.928 22.246C10.928 22.764 11.318 23.193 11.904 23.193L15.166 23.193C20.557 23.193 23.682 20.059 23.682 15.361C23.682 10.674 20.488 7.461 15.01 7.461L5.762 7.461L1.826 7.607C1.377 7.627 1.025 7.969 1.025 8.408C1.025 8.848 1.377 9.189 1.826 9.209L5.762 9.355L15.146 9.355C19.414 9.355 21.787 11.768 21.787 15.264C21.787 18.76 19.414 21.299 15.146 21.299L11.894 21.299C11.309 21.299 10.928 21.719 10.928 22.246Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFBackwardFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFBackwardFill",
            defaultWidth = 24.dp,
            defaultHeight = 12.488.dp,
            viewportWidth = 36.465f,
            viewportHeight = 18.975f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M33.486 17.363L33.486 1.602C33.486 0.508 32.842 0 32.1 0C31.768 0 31.435 0.098 31.104 0.283L17.871 8.047C17.041 8.525 16.709 8.906 16.709 9.482C16.709 10.059 17.041 10.43 17.871 10.908L31.104 18.672C31.435 18.857 31.768 18.955 32.1 18.955C32.842 18.955 33.486 18.457 33.486 17.363ZM16.777 17.363L16.777 1.602C16.777 0.508 16.133 0 15.391 0C15.059 0 14.727 0.098 14.394 0.283L1.172 8.047C0.342 8.525 0 8.906 0 9.482C0 10.059 0.342 10.43 1.172 10.908L14.394 18.672C14.727 18.857 15.059 18.955 15.391 18.955C16.133 18.955 16.777 18.457 16.777 17.363Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFBell: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFBell",
            defaultWidth = 22.272.dp,
            defaultHeight = 24.dp,
            viewportWidth = 23.916f,
            viewportHeight = 25.771f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0 20.029C0 20.83 0.615 21.367 1.621 21.367L7.354 21.367C7.441 23.75 9.248 25.752 11.777 25.752C14.307 25.752 16.113 23.76 16.201 21.367L21.924 21.367C22.94 21.367 23.555 20.83 23.555 20.029C23.555 18.77 22.305 17.646 21.24 16.533C20.283 15.508 20.137 13.418 19.971 11.631C19.805 7.08 18.525 4.033 15.273 2.93C14.883 1.26 13.564 0 11.777 0C9.99 0 8.662 1.26 8.281 2.93C5.029 4.033 3.75 7.08 3.584 11.631C3.418 13.418 3.271 15.508 2.314 16.533C1.24 17.646 0 18.77 0 20.029ZM2.08 19.736L2.08 19.59C2.256 19.131 3.066 18.301 3.77 17.529C4.824 16.377 5.107 14.365 5.293 11.787C5.488 6.807 7.002 5.02 9.18 4.424C9.531 4.336 9.727 4.17 9.746 3.838C9.824 2.529 10.576 1.592 11.777 1.592C12.979 1.592 13.731 2.529 13.799 3.838C13.828 4.17 14.023 4.336 14.375 4.424C16.553 5.02 18.066 6.807 18.262 11.787C18.447 14.365 18.73 16.377 19.785 17.529C20.488 18.301 21.299 19.131 21.475 19.59L21.475 19.736ZM9.033 21.367L14.521 21.367C14.424 23.115 13.32 24.238 11.777 24.238C10.234 24.238 9.131 23.115 9.033 21.367Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFCableConnector: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFCableConnector",
            defaultWidth = 7.181.dp,
            defaultHeight = 24.dp,
            viewportWidth = 8.477f,
            viewportHeight = 28.33f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M3.135 28.33L4.99 28.33L4.99 16.377L3.135 16.377ZM1.475 18.271L6.641 18.271C7.676 18.271 8.115 17.842 8.115 16.807L8.115 7.031C8.115 5.996 7.676 5.557 6.641 5.557L1.475 5.557C0.439 5.557 0 5.996 0 7.031L0 16.807C0 17.842 0.439 18.271 1.475 18.271Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M1.68 4.199L6.436 4.199L6.436 1.465C6.436 0.43 5.986 0 4.951 0L3.164 0C2.129 0 1.68 0.43 1.68 1.465Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFCellularbars: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFCellularbars",
            defaultWidth = 24.dp,
            defaultHeight = 16.461.dp,
            viewportWidth = 31.338f,
            viewportHeight = 21.494f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M26.924 21.484L29.746 21.484C30.488 21.484 30.977 20.967 30.977 20.215L30.977 1.27C30.977 0.508 30.488 0 29.746 0L26.924 0C26.182 0 25.684 0.508 25.684 1.27L25.684 20.215C25.684 20.967 26.182 21.484 26.924 21.484Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M18.359 21.484L21.172 21.484C21.914 21.484 22.412 20.967 22.412 20.215L22.412 6.211C22.412 5.449 21.914 4.941 21.172 4.941L18.359 4.941C17.617 4.941 17.119 5.449 17.119 6.211L17.119 20.215C17.119 20.967 17.617 21.484 18.359 21.484Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M9.795 21.484L12.617 21.484C13.359 21.484 13.857 20.967 13.857 20.215L13.857 10.732C13.857 9.971 13.359 9.463 12.617 9.463L9.795 9.463C9.063 9.463 8.564 9.971 8.564 10.732L8.564 20.215C8.564 20.967 9.063 21.484 9.795 21.484Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M1.24 21.484L4.053 21.484C4.795 21.484 5.293 20.967 5.293 20.215L5.293 14.629C5.293 13.877 4.795 13.369 4.053 13.369L1.24 13.369C0.498 13.369 0 13.877 0 14.629L0 20.215C0 20.967 0.498 21.484 1.24 21.484Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFCharacterBubble: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFCharacterBubble",
            defaultWidth = 24.dp,
            defaultHeight = 23.487.dp,
            viewportWidth = 27.871f,
            viewportHeight = 27.275f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M7.422 27.275C7.959 27.275 8.33 26.992 8.965 26.426L13.369 22.549L22.002 22.549C25.537 22.549 27.51 20.527 27.51 17.051L27.51 7.09C27.51 3.604 25.537 1.582 22.002 1.582L5.508 1.582C1.963 1.582 0 3.594 0 7.09L0 17.051C0 20.547 1.963 22.549 5.508 22.549L6.24 22.549L6.24 25.908C6.24 26.738 6.67 27.275 7.422 27.275ZM7.852 25.313L7.852 21.641C7.852 21.045 7.627 20.82 7.041 20.82L5.518 20.82C2.998 20.82 1.729 19.473 1.729 17.031L1.729 7.1C1.729 4.658 2.998 3.311 5.518 3.311L21.992 3.311C24.482 3.311 25.781 4.658 25.781 7.1L25.781 17.031C25.781 19.473 24.482 20.82 21.992 20.82L13.33 20.82C12.715 20.82 12.393 20.918 11.963 21.357Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M9.619 17.969C10.01 17.969 10.283 17.793 10.449 17.275L11.445 14.443L16.055 14.443L17.051 17.275C17.227 17.783 17.49 17.969 17.9 17.969C18.369 17.969 18.691 17.666 18.691 17.227C18.691 17.06 18.662 16.904 18.574 16.67L14.951 6.953C14.736 6.396 14.326 6.113 13.74 6.113C13.164 6.113 12.764 6.396 12.549 6.953L8.926 16.67C8.848 16.904 8.809 17.06 8.809 17.227C8.809 17.676 9.121 17.969 9.619 17.969ZM11.894 13.115L13.691 8.027L13.809 8.027L15.606 13.115Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFChartBar: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFChartBar",
            defaultWidth = 24.dp,
            defaultHeight = 17.794.dp,
            viewportWidth = 31.914f,
            viewportHeight = 23.662f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M25.273 23.633L28.779 23.633C30.605 23.633 31.553 22.744 31.553 20.977L31.553 2.656C31.553 0.889 30.605 0 28.779 0L25.273 0C23.447 0 22.51 0.889 22.51 2.656L22.51 20.977C22.51 22.744 23.447 23.633 25.273 23.633ZM25.537 22.002C24.58 22.002 24.219 21.641 24.219 20.693L24.219 2.939C24.219 1.992 24.58 1.631 25.537 1.631L28.525 1.631C29.482 1.631 29.844 1.992 29.844 2.939L29.844 20.693C29.844 21.641 29.482 22.002 28.525 22.002Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M14.014 23.633L17.52 23.633C19.355 23.633 20.293 22.744 20.293 20.977L20.293 6.328C20.293 4.561 19.355 3.662 17.52 3.662L14.014 3.662C12.188 3.662 11.26 4.561 11.26 6.328L11.26 20.977C11.26 22.744 12.188 23.633 14.014 23.633ZM14.287 22.002C13.33 22.002 12.969 21.641 12.969 20.693L12.969 6.611C12.969 5.664 13.33 5.293 14.287 5.293L17.266 5.293C18.223 5.293 18.584 5.664 18.584 6.611L18.584 20.693C18.584 21.641 18.223 22.002 17.266 22.002Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M2.764 23.633L6.27 23.633C8.096 23.633 9.043 22.744 9.043 20.977L9.043 9.961C9.043 8.193 8.096 7.305 6.27 7.305L2.764 7.305C0.928 7.305 0 8.193 0 9.961L0 20.977C0 22.744 0.928 23.633 2.764 23.633ZM3.027 22.002C2.07 22.002 1.709 21.641 1.709 20.693L1.709 10.244C1.709 9.297 2.07 8.936 3.027 8.936L6.016 8.936C6.973 8.936 7.334 9.297 7.334 10.244L7.334 20.693C7.334 21.641 6.973 22.002 6.016 22.002Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFChartLineUptrendXyaxis: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFChartLineUptrendXyaxis",
            defaultWidth = 24.dp,
            defaultHeight = 20.56.dp,
            viewportWidth = 27.324f,
            viewportHeight = 23.408f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M9.004 8.77L13.809 13.623C13.965 13.779 14.111 13.848 14.258 13.848C14.404 13.848 14.57 13.76 14.707 13.623L19.981 8.319L21.27 9.612L15.859 15.029C15.342 15.557 14.814 15.82 14.258 15.82C13.701 15.82 13.164 15.566 12.646 15.029L7.852 10.186C7.695 10.029 7.549 9.951 7.402 9.951C7.256 9.951 7.109 10.029 6.953 10.186L1.729 15.459L1.729 12.864L5.801 8.77C6.338 8.213 6.846 7.988 7.402 7.988C7.959 7.988 8.486 8.232 9.004 8.77Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M26.23 4.131L24.502 11.416C24.346 11.963 23.848 12.188 23.457 11.807L17.773 6.104C17.383 5.723 17.607 5.225 18.154 5.078L25.44 3.34C25.938 3.213 26.357 3.613 26.23 4.131Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M0 22.5C0 23.047 0.361 23.408 0.908 23.408L26.094 23.408C26.563 23.408 26.963 23.037 26.963 22.549C26.963 22.06 26.563 21.69 26.094 21.69L2.051 21.69C1.807 21.69 1.729 21.611 1.729 21.367L1.729 0.986C1.729 0.527 1.357 0.117 0.869 0.117C0.381 0.117 0 0.527 0 0.986Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFCheckmark: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFCheckmark",
            defaultWidth = 23.839.dp,
            defaultHeight = 24.dp,
            viewportWidth = 21.68f,
            viewportHeight = 21.826f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M7.9 21.826C8.359 21.826 8.701 21.621 8.955 21.25L21.045 2.295C21.24 1.992 21.318 1.758 21.318 1.523C21.318 0.928 20.928 0.537 20.332 0.537C19.922 0.537 19.678 0.684 19.434 1.084L7.852 19.385L1.934 11.865C1.67 11.504 1.416 11.348 1.016 11.348C0.42 11.348 0 11.758 0 12.344C0 12.598 0.098 12.861 0.313 13.125L6.807 21.23C7.129 21.641 7.451 21.826 7.9 21.826Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFCheckmarkCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFCheckmarkCircle",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M11.338 18.701C11.699 18.701 11.992 18.535 12.207 18.203L18.193 8.818C18.32 8.623 18.447 8.379 18.447 8.145C18.447 7.666 18.018 7.344 17.578 7.344C17.295 7.344 17.021 7.52 16.826 7.832L11.299 16.611L8.545 13.164C8.291 12.832 8.047 12.734 7.754 12.734C7.285 12.734 6.914 13.115 6.914 13.594C6.914 13.828 7.012 14.063 7.168 14.268L10.43 18.203C10.703 18.555 10.977 18.701 11.338 18.701Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFCheckmarkIcloud: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFCheckmarkIcloud",
            defaultWidth = 24.dp,
            defaultHeight = 17.755.dp,
            viewportWidth = 31.563f,
            viewportHeight = 23.35f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M24.58 21.475C28.301 21.475 31.201 18.789 31.201 15.41C31.201 12.822 29.736 10.557 27.256 9.58C27.324 4.033 23.359 0 18.301 0C14.873 0 12.481 1.855 11.035 4.092C7.988 3.105 4.629 5.449 4.59 8.945C1.787 9.336 0 11.787 0 14.824C0 18.467 3.164 21.465 7.373 21.465ZM24.57 19.746L7.363 19.736C4.131 19.736 1.729 17.5 1.729 14.824C1.729 12.285 3.262 10.293 5.938 10.293C6.094 10.293 6.162 10.205 6.162 10.049C6.162 6.279 8.965 4.961 11.582 5.879C11.729 5.928 11.816 5.898 11.894 5.762C13.125 3.574 15.019 1.729 18.301 1.729C22.422 1.729 25.342 5 25.576 8.857C25.615 9.395 25.576 10.029 25.537 10.596C25.527 10.742 25.586 10.84 25.723 10.869C28.008 11.406 29.473 13.125 29.473 15.41C29.473 17.842 27.334 19.746 24.57 19.746Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M14.59 16.748C14.951 16.748 15.254 16.592 15.459 16.25L20.625 7.832C20.732 7.656 20.859 7.412 20.859 7.158C20.859 6.68 20.449 6.318 19.951 6.318C19.639 6.318 19.346 6.494 19.17 6.807L14.541 14.502L12.227 11.523C12.021 11.25 11.758 11.104 11.426 11.104C10.947 11.104 10.537 11.475 10.537 11.992C10.537 12.227 10.625 12.451 10.791 12.676L13.682 16.27C13.955 16.611 14.238 16.748 14.59 16.748Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFChevronBackward: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFChevronBackward",
            defaultWidth = 17.557.dp,
            defaultHeight = 24.dp,
            viewportWidth = 15.596f,
            viewportHeight = 21.318f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0 10.654C0 10.928 0.107 11.162 0.313 11.367L10.352 21.025C10.537 21.201 10.771 21.309 11.045 21.309C11.592 21.309 12.021 20.889 12.021 20.332C12.021 20.059 11.914 19.824 11.738 19.648L2.383 10.654L11.738 1.65C11.914 1.475 12.021 1.23 12.021 0.967C12.021 0.41 11.592 0 11.045 0C10.771 0 10.537 0.098 10.352 0.283L0.313 9.941C0.107 10.137 0 10.371 0 10.654Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFChevronRight: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFChevronRight",
            defaultWidth = 16.744.dp,
            defaultHeight = 24.dp,
            viewportWidth = 14.873f,
            viewportHeight = 21.318f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M14.873 10.654C14.873 10.371 14.766 10.137 14.561 9.941L4.521 0.283C4.336 0.098 4.102 0 3.828 0C3.281 0 2.852 0.41 2.852 0.967C2.852 1.23 2.959 1.475 3.135 1.65L12.49 10.654L3.135 19.648C2.959 19.824 2.852 20.059 2.852 20.332C2.852 20.889 3.281 21.309 3.828 21.309C4.102 21.309 4.336 21.201 4.521 21.025L14.561 11.367C14.766 11.162 14.873 10.928 14.873 10.654Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFCircle",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFCircleLefthalfFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFCircleLefthalfFilled",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 24.326L12.715 1.113C6.152 1.113 1.113 6.152 1.113 12.725C1.113 19.287 6.152 24.326 12.715 24.326ZM12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFClock: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFClock",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M5.957 14.004L12.705 14.004C13.135 14.004 13.467 13.672 13.467 13.242L13.467 4.531C13.467 4.111 13.135 3.779 12.705 3.779C12.295 3.779 11.953 4.111 11.953 4.531L11.953 12.49L5.957 12.49C5.527 12.49 5.205 12.822 5.205 13.242C5.205 13.672 5.527 14.004 5.957 14.004Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFClockArrowTriangleheadCounterclockwiseRotate90: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFClockArrowTriangleheadCounterclockwiseRotate90",
            defaultWidth = 24.dp,
            defaultHeight = 19.931.dp,
            viewportWidth = 30.656f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0.802 10.361C0.001 10.361 -0.224 10.908 0.235 11.543L3.009 15.488C3.38 16.025 3.917 16.016 4.278 15.488L7.052 11.533C7.491 10.908 7.276 10.361 6.485 10.361ZM27.862 12.725C27.862 5.703 22.169 0 15.148 0C8.126 0 2.442 5.693 2.433 12.734C2.442 13.242 2.843 13.633 3.331 13.633C3.829 13.633 4.249 13.232 4.249 12.725C4.249 6.699 9.122 1.826 15.148 1.826C21.173 1.826 26.046 6.699 26.046 12.725C26.046 18.75 21.173 23.623 15.148 23.623C11.407 23.623 8.116 21.729 6.183 18.877C5.86 18.438 5.353 18.301 4.903 18.574C4.474 18.828 4.347 19.443 4.698 19.922C6.993 23.252 10.782 25.44 15.148 25.44C22.169 25.44 27.862 19.746 27.862 12.725Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M15.148 5.469C14.64 5.469 14.229 5.869 14.229 6.387L14.229 13.486C14.229 13.789 14.317 14.014 14.513 14.277L17.569 18.301C17.97 18.818 18.526 18.887 18.976 18.555C19.376 18.262 19.435 17.715 19.073 17.236L15.118 11.865L16.065 14.785L16.065 6.387C16.065 5.869 15.655 5.469 15.148 5.469Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFDocumentOnDocument: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFDocumentOnDocument",
            defaultWidth = 19.761.dp,
            defaultHeight = 24.dp,
            viewportWidth = 25.947f,
            viewportHeight = 31.514f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M17.754 1.123L24.463 7.92C25.313 8.789 25.586 9.648 25.586 10.986L25.586 21.504C25.586 24.023 24.326 25.303 21.826 25.303L19.482 25.303L19.482 23.574L21.738 23.574C23.135 23.574 23.857 22.832 23.857 21.475L23.857 10.479L17.646 10.479C16.289 10.479 15.615 9.844 15.615 8.447L15.615 1.729L9.961 1.729C8.555 1.729 7.832 2.5 7.832 3.838L7.832 6.172L6.104 6.172L6.104 3.799C6.104 1.279 7.383 0 9.873 0L14.854 0C16.025 0 16.934 0.293 17.754 1.123ZM17.188 8.213C17.188 8.711 17.393 8.906 17.881 8.906L23.369 8.906L17.188 2.646Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M0 27.676C0 30.205 1.26 31.475 3.76 31.475L15.723 31.475C18.223 31.475 19.482 30.195 19.482 27.676L19.482 17.598C19.482 16.143 19.307 15.508 18.398 14.59L11.162 7.256C10.303 6.377 9.6 6.172 8.301 6.172L3.76 6.172C1.279 6.172 0 7.461 0 9.971ZM1.729 27.646L1.729 10.01C1.729 8.672 2.451 7.9 3.857 7.9L8.281 7.9L8.281 15.391C8.281 16.885 9.033 17.598 10.488 17.598L17.754 17.598L17.754 27.646C17.754 29.004 17.031 29.746 15.625 29.746L3.848 29.746C2.451 29.746 1.729 29.004 1.729 27.646ZM10.684 15.967C10.127 15.967 9.912 15.752 9.912 15.195L9.912 8.369L17.412 15.967Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFDotRadiowavesLeftAndRight: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFDotRadiowavesLeftAndRight",
            defaultWidth = 24.dp,
            defaultHeight = 16.698.dp,
            viewportWidth = 32.139f,
            viewportHeight = 22.361f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0 11.185C0 15.394 1.611 19.222 4.365 22.064C4.746 22.474 5.293 22.435 5.596 22.094C5.908 21.761 5.84 21.263 5.469 20.883C2.979 18.305 1.621 14.896 1.621 11.185C1.621 7.474 2.979 4.056 5.469 1.488C5.84 1.097 5.908 0.609 5.596 0.267C5.293 -0.074 4.746 -0.114 4.365 0.297C1.611 3.148 0 6.976 0 11.185ZM31.777 11.185C31.777 6.976 30.166 3.148 27.412 0.297C27.031 -0.114 26.494 -0.074 26.182 0.267C25.879 0.609 25.938 1.097 26.309 1.488C28.799 4.056 30.156 7.474 30.156 11.185C30.156 14.896 28.799 18.305 26.309 20.883C25.938 21.263 25.879 21.761 26.182 22.094C26.494 22.435 27.031 22.474 27.412 22.064C30.166 19.222 31.777 15.394 31.777 11.185Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M4.395 11.185C4.395 14.164 5.498 16.918 7.432 18.969C7.813 19.388 8.359 19.398 8.682 19.027C9.004 18.666 8.916 18.197 8.555 17.797C6.914 16.019 6.016 13.705 6.016 11.185C6.016 8.666 6.914 6.351 8.555 4.574C8.916 4.164 9.004 3.695 8.682 3.334C8.359 2.972 7.813 2.972 7.432 3.392C5.498 5.443 4.395 8.197 4.395 11.185ZM27.383 11.185C27.383 8.197 26.289 5.443 24.355 3.392C23.975 2.972 23.418 2.972 23.096 3.334C22.773 3.695 22.861 4.164 23.232 4.574C24.863 6.351 25.762 8.666 25.762 11.185C25.762 13.705 24.863 16.019 23.232 17.797C22.861 18.197 22.773 18.666 23.096 19.027C23.418 19.398 23.975 19.388 24.355 18.969C26.289 16.918 27.383 14.164 27.383 11.185Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M8.789 11.185C8.789 12.865 9.375 14.437 10.41 15.658C10.762 16.107 11.357 16.107 11.689 15.736C12.002 15.375 11.875 14.935 11.553 14.496C10.811 13.607 10.41 12.455 10.41 11.185C10.41 9.916 10.811 8.754 11.553 7.865C11.875 7.435 12.002 6.996 11.689 6.635C11.357 6.263 10.762 6.263 10.41 6.703C9.375 7.924 8.789 9.496 8.789 11.185ZM22.988 11.185C22.988 9.496 22.402 7.924 21.377 6.703C21.016 6.263 20.42 6.263 20.088 6.635C19.775 6.996 19.902 7.435 20.234 7.865C20.967 8.754 21.367 9.916 21.367 11.185C21.367 12.455 20.967 13.607 20.234 14.496C19.902 14.935 19.775 15.375 20.088 15.736C20.42 16.107 21.016 16.107 21.377 15.658C22.402 14.437 22.988 12.865 22.988 11.185Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M13.652 11.215C13.652 12.396 14.688 13.402 15.908 13.402C17.129 13.402 18.135 12.396 18.135 11.185C18.135 9.945 17.139 8.939 15.908 8.939C14.668 8.939 13.652 9.984 13.652 11.215Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFDrop: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFDrop",
            defaultWidth = 16.691.dp,
            defaultHeight = 24.dp,
            viewportWidth = 17.529f,
            viewportHeight = 25.205f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M8.584 25.205C13.74 25.205 17.168 21.855 17.168 16.836C17.168 14.443 16.221 11.943 15.381 10.068C14.043 7.08 11.992 3.809 10.156 0.977C9.746 0.352 9.268 0 8.584 0C7.891 0 7.422 0.352 7.021 0.977C5.176 3.809 3.125 7.08 1.787 10.068C0.947 11.943 0 14.443 0 16.836C0 21.855 3.438 25.205 8.584 25.205ZM8.584 23.447C4.492 23.447 1.758 20.801 1.758 16.836C1.758 14.824 2.559 12.754 3.359 10.928C4.756 7.725 6.602 4.941 8.389 2.246C8.506 2.061 8.682 2.061 8.799 2.246C10.566 4.941 12.422 7.725 13.799 10.918C14.609 12.754 15.41 14.824 15.41 16.836C15.41 20.801 12.686 23.447 8.584 23.447Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFDropHalffull: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFDropHalffull",
            defaultWidth = 16.691.dp,
            defaultHeight = 24.dp,
            viewportWidth = 17.529f,
            viewportHeight = 25.205f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M8.76 23.77C15.01 23.77 16.338 17.832 15.859 14.844C14.834 15.644 13.594 17.021 11.279 17.021C7.959 17.021 6.729 14.316 3.232 14.316C2.705 14.316 2.139 14.394 1.504 14.59C0.635 18.672 2.51 23.77 8.76 23.77ZM8.584 25.205C13.74 25.205 17.168 21.855 17.168 16.836C17.168 14.443 16.221 11.943 15.381 10.068C14.043 7.08 11.992 3.809 10.156 0.977C9.746 0.352 9.268 0 8.584 0C7.891 0 7.422 0.352 7.021 0.977C5.176 3.809 3.125 7.08 1.787 10.068C0.947 11.943 0 14.443 0 16.836C0 21.855 3.438 25.205 8.584 25.205ZM8.584 23.447C4.492 23.447 1.758 20.801 1.758 16.836C1.758 14.824 2.559 12.754 3.359 10.928C4.756 7.725 6.602 4.941 8.389 2.246C8.506 2.061 8.682 2.061 8.799 2.246C10.566 4.941 12.422 7.725 13.799 10.918C14.609 12.754 15.41 14.824 15.41 16.836C15.41 20.801 12.686 23.447 8.584 23.447Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFEllipsis: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFEllipsis",
            defaultWidth = 24.dp,
            defaultHeight = 4.745.dp,
            viewportWidth = 23.164f,
            viewportHeight = 4.58f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M20.518 4.561C21.777 4.561 22.803 3.545 22.803 2.285C22.803 1.016 21.777 0 20.518 0C19.258 0 18.232 1.016 18.232 2.285C18.232 3.545 19.258 4.561 20.518 4.561Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M11.396 4.561C12.666 4.561 13.682 3.545 13.682 2.285C13.682 1.016 12.666 0 11.396 0C10.137 0 9.121 1.016 9.121 2.285C9.121 3.545 10.137 4.561 11.396 4.561Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M2.285 4.561C3.545 4.561 4.57 3.545 4.57 2.285C4.57 1.016 3.545 0 2.285 0C1.016 0 0 1.016 0 2.285C0 3.545 1.016 4.561 2.285 4.561Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFEllipsisCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFEllipsisCircle",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M18.545 14.453C19.502 14.453 20.283 13.672 20.283 12.705C20.283 11.748 19.502 10.967 18.545 10.967C17.578 10.967 16.797 11.748 16.797 12.705C16.797 13.672 17.578 14.453 18.545 14.453Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M12.705 14.453C13.672 14.453 14.453 13.672 14.453 12.705C14.453 11.748 13.672 10.967 12.705 10.967C11.748 10.967 10.967 11.748 10.967 12.705C10.967 13.672 11.748 14.453 12.705 14.453Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M6.875 14.453C7.832 14.453 8.613 13.672 8.613 12.705C8.613 11.748 7.822 10.967 6.875 10.967C5.908 10.967 5.127 11.748 5.127 12.705C5.127 13.672 5.908 14.453 6.875 14.453Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFExclamationmarkCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFExclamationmarkCircle",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M12.695 14.99C13.223 14.99 13.535 14.678 13.545 14.102L13.701 7.393C13.711 6.826 13.271 6.406 12.686 6.406C12.09 6.406 11.68 6.816 11.689 7.383L11.836 14.102C11.846 14.668 12.158 14.99 12.695 14.99ZM12.695 18.965C13.369 18.965 13.936 18.428 13.936 17.764C13.936 17.09 13.379 16.563 12.695 16.563C12.021 16.563 11.465 17.1 11.465 17.764C11.465 18.418 12.031 18.965 12.695 18.965Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFExclamationmarkTriangle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFExclamationmarkTriangle",
            defaultWidth = 24.dp,
            defaultHeight = 21.678.dp,
            viewportWidth = 26.65f,
            viewportHeight = 24.072f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M3.262 23.867L23.018 23.867C25.059 23.867 26.289 22.441 26.289 20.635C26.289 20.049 26.123 19.443 25.801 18.887L15.928 1.621C15.313 0.537 14.229 0 13.144 0C12.051 0 10.977 0.537 10.361 1.621L0.488 18.887C0.156 19.453 0 20.049 0 20.635C0 22.441 1.23 23.867 3.262 23.867ZM3.281 22.178C2.314 22.178 1.738 21.445 1.738 20.625C1.738 20.332 1.816 20 1.982 19.688L11.836 2.441C12.129 1.924 12.646 1.719 13.144 1.719C13.643 1.719 14.15 1.924 14.434 2.441L24.297 19.697C24.463 20.01 24.541 20.332 24.541 20.625C24.541 21.445 23.955 22.178 22.988 22.178Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M13.135 15.439C13.652 15.439 13.965 15.137 13.975 14.561L14.131 7.852C14.141 7.285 13.711 6.865 13.125 6.865C12.529 6.865 12.119 7.275 12.129 7.842L12.275 14.561C12.285 15.127 12.588 15.439 13.135 15.439ZM13.135 19.414C13.799 19.414 14.375 18.887 14.375 18.223C14.375 17.549 13.809 17.021 13.135 17.021C12.461 17.021 11.894 17.559 11.894 18.223C11.894 18.877 12.471 19.414 13.135 19.414Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFEyeSlash: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFEyeSlash",
            defaultWidth = 24.dp,
            defaultHeight = 18.518.dp,
            viewportWidth = 34.414f,
            viewportHeight = 26.553f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M7.793 7.156C4.189 9.416 1.904 12.343 1.904 13.281C1.904 15.107 8.564 22.285 17.031 22.285C18.811 22.285 20.511 21.967 22.079 21.436L23.487 22.844C21.54 23.569 19.368 24.014 17.031 24.014C7.109 24.014 0 15.83 0 13.281C0 11.792 2.437 8.383 6.448 5.812ZM34.053 13.281C34.053 14.733 31.783 18.015 27.969 20.567L26.644 19.242C30.022 17.054 32.148 14.313 32.148 13.281C32.148 11.68 25.488 4.277 17.031 4.277C15.411 4.277 13.856 4.549 12.404 5.002L11.002 3.599C12.842 2.948 14.871 2.559 17.031 2.559C27.021 2.559 34.053 10.732 34.053 13.281ZM15.053 14.413C15.252 14.762 15.542 15.053 15.892 15.252L20.211 19.569C19.258 20.059 18.177 20.332 17.031 20.332C13.135 20.332 9.961 17.158 9.961 13.262C9.961 12.118 10.233 11.037 10.722 10.085ZM24.102 13.262C24.102 14.271 23.889 15.233 23.503 16.1L14.193 6.79C15.061 6.404 16.022 6.191 17.031 6.191C20.938 6.191 24.102 9.355 24.102 13.262Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M27.06 24.209C27.383 24.531 27.9 24.551 28.242 24.209C28.594 23.848 28.565 23.359 28.242 23.027L7.002 1.807C6.689 1.484 6.152 1.475 5.82 1.807C5.498 2.119 5.498 2.666 5.82 2.988Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFFigureWalkMotion: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFFigureWalkMotion",
            defaultWidth = 24.dp,
            defaultHeight = 22.493.dp,
            viewportWidth = 30.791f,
            viewportHeight = 28.857f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M5.43 4.834L12.49 4.834C12.881 4.834 13.174 4.512 13.174 4.121C13.174 3.721 12.881 3.408 12.49 3.408L5.43 3.408C5.039 3.408 4.736 3.721 4.736 4.121C4.736 4.512 5.039 4.834 5.43 4.834ZM0.684 11.104L9.395 11.104C9.785 11.104 10.088 10.781 10.088 10.391C10.088 9.99 9.785 9.678 9.395 9.678L0.684 9.678C0.293 9.678 0 10 0 10.391C0 10.771 0.293 11.104 0.684 11.104ZM4.365 17.373L9.277 17.373C9.668 17.373 9.961 17.06 9.961 16.66C9.961 16.26 9.658 15.947 9.277 15.947L4.365 15.947C3.975 15.947 3.672 16.27 3.672 16.66C3.672 17.06 3.975 17.373 4.365 17.373ZM1.113 23.584L7.793 23.584C8.184 23.584 8.477 23.271 8.477 22.871C8.477 22.471 8.174 22.158 7.793 22.158L1.113 22.158C0.713 22.158 0.42 22.48 0.42 22.871C0.42 23.271 0.713 23.584 1.113 23.584Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M15.068 27.891L18.975 23.232C19.365 22.783 19.414 22.676 19.56 22.197L19.902 21.172L17.822 18.574L17.158 21.641L13.291 26.221C12.061 27.666 14.053 29.092 15.068 27.891ZM24.619 27.51C25.41 29.121 27.793 28.135 26.924 26.387L24.268 20.996C24.072 20.596 23.789 20.166 23.535 19.815L21.846 17.412L21.963 17.051C22.422 15.713 22.588 14.893 22.676 13.564L22.949 9.805C23.076 7.998 22.012 6.66 20.195 6.66C18.838 6.66 17.91 7.363 16.641 8.594L14.648 10.557C14.014 11.191 13.789 11.709 13.721 12.549L13.496 15.635C13.438 16.396 13.857 16.943 14.57 16.963C15.293 17.012 15.723 16.592 15.791 15.771L16.084 12.393L17.041 11.533C17.393 11.211 17.881 11.416 17.842 11.787L17.627 14.648C17.51 16.084 17.852 16.768 18.848 18.008L21.484 21.309C21.748 21.65 21.777 21.777 21.885 21.992ZM29.131 11.758L26.123 11.758L24.111 9.531L23.916 12.656L24.775 13.516C25.195 13.945 25.557 14.072 26.328 14.072L29.131 14.072C29.912 14.072 30.43 13.623 30.43 12.91C30.43 12.207 29.902 11.758 29.131 11.758ZM21.641 5.479C23.164 5.479 24.375 4.258 24.375 2.734C24.375 1.221 23.164 0 21.641 0C20.127 0 18.896 1.221 18.896 2.734C18.896 4.258 20.127 5.479 21.641 5.479Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFFlame: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFFlame",
            defaultWidth = 17.279.dp,
            defaultHeight = 24.dp,
            viewportWidth = 21.113f,
            viewportHeight = 29.326f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M9.805 27.021C16.367 27.021 20.752 22.578 20.752 15.859C20.752 4.697 11.25 0 4.531 0C3.447 0 2.783 0.381 2.783 1.113C2.783 1.396 2.91 1.689 3.164 1.982C4.668 3.789 6.182 5.957 6.201 8.379C6.201 9.004 6.104 9.57 5.664 10.254L6.25 10.137C5.664 8.32 4.082 7.061 2.832 7.061C2.373 7.061 2.07 7.393 2.07 7.881C2.07 8.213 2.168 8.984 2.168 9.541C2.168 12.51 0 14.072 0 18.565C0 23.652 3.887 27.021 9.805 27.021ZM9.912 25.498C4.902 25.498 1.543 22.705 1.543 18.565C1.543 14.385 3.74 13.144 3.74 9.707C3.74 9.219 3.643 8.75 3.545 8.32L3.281 8.77C4.268 9.277 5.137 10.371 5.566 12.031C5.625 12.275 5.742 12.383 5.928 12.383C6.816 12.383 7.568 10.146 7.568 8.535C7.568 5.771 6.357 3.223 4.277 1.123L3.984 1.475C12.939 1.572 19.141 7.578 19.141 15.811C19.141 21.592 15.43 25.498 9.912 25.498ZM10.059 23.477C12.988 23.477 14.414 21.338 14.414 18.896C14.414 16.494 13.008 13.838 10.322 12.559C10.215 12.51 10.137 12.578 10.156 12.686C10.391 14.727 10.078 16.582 9.424 17.461C9.111 16.748 8.73 16.123 8.164 15.625C8.066 15.557 7.998 15.586 7.979 15.703C7.773 17.09 6.25 17.871 6.25 20.029C6.25 22.1 7.764 23.477 10.059 23.477Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFFolder: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFFolder",
            defaultWidth = 24.dp,
            defaultHeight = 19.162.dp,
            viewportWidth = 28.73f,
            viewportHeight = 22.94f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M3.799 22.803L24.863 22.803C27.1 22.803 28.369 21.523 28.369 19.043L28.369 6.084C28.369 3.594 27.09 2.324 24.57 2.324L12.412 2.324C11.494 2.324 10.996 2.129 10.342 1.563L9.6 0.938C8.77 0.215 8.174 0 6.914 0L3.33 0C1.191 0 0 1.182 0 3.574L0 19.043C0 21.533 1.279 22.803 3.799 22.803ZM3.838 21.074C2.471 21.074 1.729 20.352 1.729 18.945L1.729 3.682C1.729 2.373 2.402 1.719 3.672 1.719L6.484 1.719C7.383 1.719 7.871 1.914 8.535 2.5L9.277 3.125C10.078 3.818 10.723 4.053 11.982 4.053L24.541 4.053C25.879 4.053 26.641 4.775 26.641 6.172L26.641 18.955C26.641 20.352 25.879 21.074 24.541 21.074ZM3.125 7.725L25.234 7.725L25.234 7.1C25.234 6.279 24.795 5.83 23.867 5.83L4.492 5.83C3.564 5.83 3.125 6.279 3.125 7.1Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFForwardFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFForwardFill",
            defaultWidth = 24.dp,
            defaultHeight = 12.741.dp,
            viewportWidth = 35.742f,
            viewportHeight = 18.975f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M2.256 17.363C2.256 18.457 2.9 18.955 3.643 18.955C3.975 18.955 4.307 18.857 4.639 18.672L17.871 10.908C18.701 10.43 19.033 10.059 19.033 9.482C19.033 8.906 18.701 8.525 17.871 8.047L4.639 0.283C4.307 0.098 3.975 0 3.643 0C2.9 0 2.256 0.508 2.256 1.602ZM18.965 17.363C18.965 18.457 19.609 18.955 20.352 18.955C20.684 18.955 21.016 18.857 21.348 18.672L34.57 10.908C35.41 10.43 35.742 10.059 35.742 9.482C35.742 8.906 35.41 8.525 34.57 8.047L21.348 0.283C21.016 0.098 20.684 0 20.352 0C19.609 0 18.965 0.508 18.965 1.602Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFGaugeWithDotsNeedle67percent: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFGaugeWithDotsNeedle67percent",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M7.412 18.975C7.949 18.975 8.398 18.525 8.398 17.979C8.398 17.441 7.949 16.992 7.412 16.992C6.865 16.992 6.416 17.441 6.416 17.979C6.416 18.525 6.865 18.975 7.412 18.975ZM5.215 13.711C5.752 13.711 6.201 13.262 6.201 12.725C6.201 12.178 5.752 11.729 5.215 11.729C4.678 11.729 4.229 12.178 4.229 12.725C4.229 13.262 4.678 13.711 5.215 13.711ZM7.412 8.447C7.949 8.447 8.398 8.008 8.398 7.461C8.398 6.924 7.949 6.475 7.412 6.475C6.865 6.475 6.416 6.924 6.416 7.461C6.416 8.008 6.865 8.447 7.412 8.447ZM12.705 6.23C13.252 6.23 13.701 5.781 13.701 5.234C13.701 4.697 13.252 4.248 12.705 4.248C12.168 4.248 11.719 4.697 11.719 5.234C11.719 5.781 12.168 6.23 12.705 6.23ZM20.185 13.711C20.723 13.711 21.172 13.262 21.172 12.725C21.172 12.178 20.723 11.729 20.185 11.729C19.639 11.729 19.19 12.178 19.19 12.725C19.19 13.262 19.639 13.711 20.185 13.711ZM17.988 18.975C18.525 18.975 18.975 18.525 18.975 17.979C18.975 17.441 18.525 16.992 17.988 16.992C17.441 16.992 17.002 17.441 17.002 17.979C17.002 18.525 17.441 18.975 17.988 18.975ZM10.791 14.492C11.563 15.264 12.686 15.264 13.457 14.492C13.594 14.356 13.799 14.063 13.936 13.887L18.281 7.734C18.467 7.471 18.418 7.207 18.252 7.031C18.076 6.865 17.813 6.816 17.549 7.002L11.396 11.357C11.221 11.484 10.928 11.699 10.791 11.836C10.029 12.598 10.029 13.731 10.791 14.492Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFGearshape: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFGearshape",
            defaultWidth = 24.dp,
            defaultHeight = 23.662.dp,
            viewportWidth = 27.051f,
            viewportHeight = 26.67f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.07 26.67L14.619 26.67C15.537 26.67 16.23 26.123 16.435 25.225L16.992 22.822L17.52 22.637L19.609 23.926C20.391 24.414 21.27 24.316 21.924 23.662L23.682 21.895C24.346 21.23 24.453 20.361 23.965 19.59L22.656 17.5L22.842 16.992L25.244 16.435C26.133 16.23 26.69 15.527 26.69 14.609L26.69 12.109C26.69 11.201 26.143 10.508 25.244 10.293L22.861 9.717L22.666 9.189L23.975 7.109C24.463 6.328 24.365 5.459 23.691 4.795L21.934 3.027C21.289 2.383 20.41 2.266 19.629 2.754L17.539 4.043L16.992 3.838L16.435 1.445C16.23 0.537 15.537 0 14.619 0L12.07 0C11.152 0 10.459 0.537 10.254 1.445L9.697 3.838L9.141 4.043L7.061 2.754C6.279 2.266 5.4 2.383 4.756 3.027L2.988 4.795C2.324 5.459 2.227 6.328 2.715 7.109L4.023 9.189L3.818 9.717L1.445 10.293C0.547 10.508 0 11.201 0 12.109L0 14.609C0 15.527 0.557 16.23 1.445 16.435L3.838 16.992L4.033 17.5L2.725 19.59C2.236 20.361 2.344 21.23 2.998 21.895L4.766 23.662C5.42 24.316 6.299 24.414 7.08 23.926L9.16 22.637L9.697 22.822L10.254 25.225C10.459 26.123 11.152 26.67 12.07 26.67ZM12.246 24.99C11.982 24.99 11.836 24.863 11.787 24.619L11.055 21.533C10.332 21.338 9.648 21.065 9.121 20.752L6.426 22.432C6.221 22.559 6.006 22.549 5.82 22.344L4.307 20.83C4.111 20.645 4.102 20.459 4.238 20.234L5.908 17.539C5.645 17.031 5.342 16.348 5.146 15.625L2.051 14.902C1.807 14.854 1.68 14.707 1.68 14.434L1.68 12.275C1.68 12.002 1.797 11.865 2.051 11.807L5.137 11.074C5.332 10.322 5.674 9.619 5.889 9.15L4.229 6.465C4.082 6.23 4.092 6.035 4.287 5.85L5.811 4.346C6.006 4.16 6.191 4.131 6.426 4.268L9.102 5.918C9.629 5.635 10.352 5.332 11.064 5.137L11.787 2.051C11.836 1.797 11.982 1.68 12.246 1.68L14.443 1.68C14.717 1.68 14.854 1.787 14.902 2.051L15.635 5.156C16.377 5.342 17.031 5.645 17.568 5.928L20.254 4.268C20.498 4.131 20.674 4.16 20.879 4.346L22.402 5.85C22.588 6.035 22.598 6.23 22.451 6.465L20.791 9.15C21.025 9.619 21.357 10.313 21.553 11.074L24.639 11.807C24.893 11.865 25.01 12.002 25.01 12.275L25.01 14.434C25.01 14.707 24.883 14.854 24.639 14.902L21.543 15.625C21.348 16.348 21.055 17.031 20.771 17.539L22.441 20.234C22.578 20.459 22.568 20.645 22.383 20.83L20.869 22.344C20.674 22.549 20.469 22.559 20.254 22.432L17.559 20.752C17.041 21.065 16.367 21.338 15.635 21.533L14.902 24.619C14.854 24.873 14.717 24.99 14.443 24.99ZM13.35 18.135C16.006 18.135 18.154 15.986 18.154 13.33C18.154 10.664 16.006 8.525 13.35 8.525C10.684 8.525 8.535 10.664 8.535 13.33C8.535 15.986 10.684 18.135 13.35 18.135ZM13.35 16.465C11.611 16.465 10.215 15.059 10.215 13.33C10.215 11.592 11.611 10.195 13.35 10.195C15.078 10.195 16.484 11.592 16.484 13.33C16.484 15.059 15.078 16.465 13.35 16.465Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFGlobe: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFGlobe",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M25.44 12.725C25.44 19.746 19.736 25.44 12.715 25.44C5.693 25.44 0 19.746 0 12.725C0 5.703 5.693 0 12.715 0C19.736 0 25.44 5.703 25.44 12.725ZM12.205 0.639C11.384 0.758 10.604 1.178 9.899 1.855C8.05 2.328 6.386 3.262 5.038 4.529C4.948 4.48 4.87 4.423 4.795 4.365C4.463 4.111 4.053 4.092 3.77 4.365C3.496 4.639 3.496 5.088 3.799 5.361C3.882 5.433 3.969 5.504 4.063 5.572C2.594 7.335 1.662 9.561 1.515 12.002L1.299 12.002C0.898 12.002 0.576 12.324 0.576 12.725C0.576 13.115 0.898 13.438 1.299 13.438L1.515 13.438C1.661 15.896 2.606 18.139 4.097 19.909C3.991 19.986 3.893 20.066 3.799 20.146C3.496 20.42 3.496 20.869 3.77 21.143C4.053 21.416 4.463 21.396 4.795 21.143C4.883 21.075 4.973 21.009 5.077 20.952C6.409 22.187 8.042 23.101 9.854 23.573C10.555 24.257 11.33 24.688 12.146 24.82C12.276 24.994 12.483 25.107 12.715 25.107C12.953 25.107 13.163 24.993 13.294 24.819C14.108 24.684 14.882 24.254 15.58 23.573C17.395 23.101 19.029 22.187 20.362 20.951C20.466 21.009 20.556 21.075 20.645 21.143C20.967 21.396 21.387 21.416 21.66 21.143C21.934 20.869 21.943 20.42 21.641 20.146C21.547 20.066 21.448 19.986 21.342 19.908C22.833 18.138 23.778 15.896 23.925 13.438L24.336 13.438C24.736 13.438 25.059 13.115 25.059 12.725C25.059 12.324 24.736 12.002 24.336 12.002L23.924 12.002C23.777 9.562 22.846 7.336 21.376 5.573C21.47 5.504 21.557 5.433 21.641 5.361C21.943 5.088 21.934 4.639 21.66 4.365C21.387 4.092 20.967 4.111 20.645 4.365C20.569 4.423 20.491 4.481 20.401 4.53C19.052 3.262 17.387 2.328 15.535 1.855C14.833 1.18 14.054 0.76 13.234 0.64C13.104 0.504 12.919 0.42 12.715 0.42C12.516 0.42 12.335 0.503 12.205 0.639Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M12.002 23.408L12.002 24.395C12.002 24.554 12.055 24.701 12.146 24.82C10.271 24.509 8.603 22.646 7.563 19.779C8.005 19.631 8.486 19.51 8.999 19.415C9.75 21.491 10.824 22.983 12.002 23.408ZM17.87 19.778C16.833 22.641 15.17 24.504 13.294 24.819C13.384 24.701 13.438 24.553 13.438 24.395L13.438 23.405C14.616 22.977 15.686 21.486 16.434 19.414C16.947 19.509 17.428 19.629 17.87 19.778ZM8.579 18.066C8.076 18.172 7.596 18.297 7.145 18.44C6.741 16.963 6.494 15.277 6.453 13.438L7.917 13.438C7.963 15.092 8.201 16.672 8.579 18.066ZM18.287 18.438C17.836 18.295 17.356 18.17 16.853 18.065C17.23 16.671 17.467 15.092 17.513 13.438L18.977 13.438C18.935 15.276 18.69 16.962 18.287 18.438ZM8.558 7.437C8.196 8.804 7.967 10.357 7.918 12.002L6.455 12.002C6.5 10.189 6.743 8.525 7.138 7.065C7.585 7.208 8.061 7.332 8.558 7.437ZM18.975 12.002L17.511 12.002C17.463 10.357 17.235 8.805 16.874 7.438C17.372 7.333 17.847 7.21 18.294 7.067C18.688 8.526 18.93 10.189 18.975 12.002ZM17.881 5.727C17.443 5.874 16.967 5.994 16.459 6.088C15.711 3.978 14.63 2.485 13.438 2.06L13.438 1.143C13.438 0.949 13.362 0.773 13.238 0.644C15.147 0.929 16.836 2.814 17.881 5.727ZM12.002 1.143L12.002 2.058C10.81 2.479 9.725 3.973 8.973 6.087C8.466 5.992 7.99 5.873 7.552 5.725C8.6 2.809 10.293 0.924 12.201 0.643C12.078 0.773 12.002 0.948 12.002 1.143Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M12.715 25.107C13.115 25.107 13.438 24.785 13.438 24.395L13.438 1.143C13.438 0.742 13.115 0.42 12.715 0.42C12.324 0.42 12.002 0.742 12.002 1.143L12.002 24.395C12.002 24.785 12.324 25.107 12.715 25.107ZM4.795 21.143C6.523 19.815 9.248 19.082 12.715 19.082C16.191 19.082 18.916 19.815 20.645 21.143C20.967 21.396 21.387 21.416 21.66 21.143C21.934 20.869 21.943 20.42 21.641 20.146C19.932 18.672 16.563 17.646 12.715 17.646C8.877 17.646 5.508 18.672 3.799 20.146C3.496 20.42 3.496 20.869 3.77 21.143C4.053 21.416 4.463 21.396 4.795 21.143ZM1.299 13.438L24.336 13.438C24.736 13.438 25.059 13.115 25.059 12.725C25.059 12.324 24.736 12.002 24.336 12.002L1.299 12.002C0.898 12.002 0.576 12.324 0.576 12.725C0.576 13.115 0.898 13.438 1.299 13.438ZM12.715 7.861C16.563 7.861 19.932 6.836 21.641 5.361C21.943 5.088 21.934 4.639 21.66 4.365C21.387 4.092 20.967 4.111 20.645 4.365C18.916 5.693 16.191 6.426 12.715 6.426C9.248 6.426 6.523 5.693 4.795 4.365C4.463 4.111 4.053 4.092 3.77 4.365C3.496 4.639 3.496 5.088 3.799 5.361C5.508 6.836 8.877 7.861 12.715 7.861Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFHandTap: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFHandTap",
            defaultWidth = 18.299.dp,
            defaultHeight = 24.dp,
            viewportWidth = 23.76f,
            viewportHeight = 31.162f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M6.035 0C2.695 0 0 2.695 0 6.016C0 7.441 0.498 8.77 1.338 9.814C1.523 10.039 1.748 10.127 1.963 10.127C2.5 10.127 2.949 9.502 2.5 8.955C1.826 8.154 1.436 7.129 1.436 6.016C1.436 3.477 3.486 1.436 6.035 1.436C8.564 1.436 10.606 3.486 10.606 6.016C10.606 6.094 10.606 6.162 10.606 6.27C10.615 6.758 10.957 6.973 11.299 6.973C11.66 6.973 12.002 6.719 12.031 6.338C12.041 6.26 12.041 6.162 12.041 6.016C12.041 2.695 9.346 0 6.035 0Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M17.656 27.08C22.48 25.332 24.658 20.928 22.656 15.43L21.748 12.939C20.762 10.225 18.955 9.111 16.807 9.873C16.24 9.111 15.342 8.838 14.365 9.199C14.004 9.326 13.672 9.521 13.369 9.766C12.754 8.945 11.797 8.652 10.781 9.014C10.488 9.121 10.205 9.287 9.941 9.482L8.477 5.459C7.949 4.023 6.66 3.447 5.361 3.916C4.043 4.395 3.428 5.664 3.936 7.1L7.646 17.266C7.666 17.324 7.646 17.373 7.588 17.402C7.539 17.422 7.5 17.402 7.461 17.354L5.693 15.41C4.971 14.639 4.121 14.414 3.311 14.707C2.207 15.098 1.494 16.162 1.953 17.412C2.07 17.744 2.314 18.164 2.568 18.486L6.865 23.691C9.941 27.402 13.594 28.565 17.656 27.08ZM17.197 25.664C13.877 26.875 10.752 26.172 7.959 22.783L3.672 17.598C3.535 17.441 3.438 17.295 3.359 17.07C3.193 16.631 3.398 16.133 3.916 15.947C4.326 15.791 4.697 15.947 5.039 16.328L7.939 19.375C8.379 19.834 8.779 19.893 9.18 19.746C9.648 19.57 9.854 19.102 9.668 18.584L5.283 6.523C5.068 5.957 5.293 5.43 5.84 5.225C6.377 5.039 6.875 5.293 7.08 5.869L10.195 14.434C10.332 14.805 10.732 14.99 11.104 14.844C11.465 14.717 11.641 14.326 11.504 13.955L10.371 10.85C10.566 10.664 10.83 10.488 11.084 10.4C11.729 10.166 12.266 10.439 12.519 11.133L13.467 13.75C13.613 14.16 14.023 14.297 14.375 14.18C14.717 14.043 14.932 13.691 14.775 13.281L13.955 11.016C14.15 10.84 14.424 10.664 14.668 10.576C15.313 10.342 15.85 10.615 16.104 11.309L16.748 13.076C16.885 13.486 17.305 13.623 17.646 13.496C17.988 13.379 18.193 13.008 18.057 12.598L17.539 11.182C18.691 10.762 19.736 11.641 20.459 13.633L21.24 15.771C22.988 20.566 21.318 24.16 17.197 25.664Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFHeadphones: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFHeadphones",
            defaultWidth = 23.413.dp,
            defaultHeight = 24.dp,
            viewportWidth = 25.693f,
            viewportHeight = 26.338f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0 13.633C0 17.412 1.094 21.563 2.93 24.785C3.193 25.244 3.701 25.371 4.18 25.107C4.639 24.854 4.756 24.355 4.473 23.848C2.773 20.752 1.816 17.051 1.816 13.633C1.816 6.553 6.162 1.816 12.666 1.816C19.16 1.816 23.516 6.553 23.516 13.633C23.516 17.051 22.549 20.752 20.85 23.848C20.566 24.355 20.693 24.854 21.143 25.107C21.621 25.371 22.129 25.244 22.393 24.785C24.229 21.563 25.332 17.412 25.332 13.633C25.332 5.43 20.293 0 12.666 0C5.029 0 0 5.43 0 13.633ZM3.672 24.463C4.082 25.82 5.225 26.435 6.602 26.035C7.959 25.635 8.594 24.463 8.184 23.096L6.348 16.963C5.938 15.606 4.805 14.99 3.418 15.391C2.061 15.791 1.426 16.953 1.836 18.32ZM21.65 24.463L23.486 18.32C23.896 16.943 23.262 15.791 21.904 15.391C20.527 14.99 19.385 15.606 18.984 16.963L17.139 23.096C16.729 24.473 17.363 25.635 18.721 26.035C20.107 26.435 21.24 25.82 21.65 24.463Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFHeart: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFHeart",
            defaultWidth = 24.dp,
            defaultHeight = 22.449.dp,
            viewportWidth = 25.088f,
            viewportHeight = 23.467f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0 8.154C0 13.457 4.551 18.652 11.543 23.154C11.787 23.31 12.129 23.467 12.363 23.467C12.607 23.467 12.949 23.31 13.193 23.154C20.176 18.652 24.727 13.457 24.727 8.154C24.727 3.799 21.729 0.693 17.715 0.693C15.42 0.693 13.467 1.846 12.363 3.613C11.269 1.855 9.316 0.693 7.012 0.693C2.998 0.693 0 3.799 0 8.154ZM1.729 8.154C1.729 4.736 3.965 2.422 6.992 2.422C9.346 2.422 10.762 3.887 11.611 5.264C11.904 5.713 12.1 5.85 12.363 5.85C12.637 5.85 12.803 5.703 13.125 5.264C14.014 3.906 15.391 2.422 17.734 2.422C20.762 2.422 22.998 4.736 22.998 8.154C22.998 12.871 18.057 17.891 12.598 21.523C12.49 21.592 12.412 21.65 12.363 21.65C12.314 21.65 12.236 21.592 12.129 21.523C6.67 17.891 1.729 12.871 1.729 8.154Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFHeartFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFHeartFill",
            defaultWidth = 24.dp,
            defaultHeight = 22.449.dp,
            viewportWidth = 25.088f,
            viewportHeight = 23.467f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.363 23.467C12.607 23.467 12.949 23.31 13.193 23.154C20.176 18.652 24.727 13.457 24.727 8.154C24.727 3.799 21.729 0.693 17.813 0.693C15.42 0.693 13.467 2.041 12.363 4.111C11.269 2.051 9.316 0.693 6.914 0.693C2.998 0.693 0 3.799 0 8.154C0 13.457 4.551 18.652 11.543 23.154C11.787 23.31 12.129 23.467 12.363 23.467Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFHifispeaker: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFHifispeaker",
            defaultWidth = 17.998.dp,
            defaultHeight = 24.dp,
            viewportWidth = 19.326f,
            viewportHeight = 25.771f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0 3.418L0 22.334C0 24.6 1.143 25.762 3.389 25.762L15.576 25.762C17.822 25.762 18.965 24.6 18.965 22.334L18.965 3.418C18.965 1.152 17.832 0 15.576 0L3.389 0C1.133 0 0 1.152 0 3.418ZM1.729 3.447C1.729 2.314 2.314 1.729 3.447 1.729L15.518 1.729C16.65 1.729 17.236 2.314 17.236 3.447L17.236 22.315C17.236 23.428 16.641 24.033 15.518 24.033L3.447 24.033C2.324 24.033 1.729 23.428 1.729 22.315ZM9.482 21.904C12.344 21.904 14.648 19.619 14.648 16.738C14.648 13.857 12.344 11.582 9.482 11.572C6.621 11.553 4.316 13.857 4.316 16.738C4.316 19.619 6.621 21.904 9.482 21.904ZM9.482 19.023C8.223 19.023 7.188 18.008 7.188 16.738C7.188 15.43 8.193 14.434 9.482 14.434C10.771 14.434 11.777 15.43 11.777 16.738C11.777 18.008 10.771 19.023 9.482 19.023ZM9.482 9.482C11.045 9.482 12.324 8.242 12.305 6.67C12.295 5.107 11.045 3.887 9.482 3.867C7.92 3.848 6.66 5.098 6.66 6.67C6.66 8.242 7.92 9.482 9.482 9.482ZM9.482 8.262C8.604 8.262 7.891 7.539 7.891 6.67C7.891 5.762 8.594 5.088 9.482 5.088C10.342 5.088 11.074 5.801 11.074 6.67C11.074 7.539 10.361 8.262 9.482 8.262Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFHouse: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFHouse",
            defaultWidth = 24.dp,
            defaultHeight = 21.1.dp,
            viewportWidth = 29.824f,
            viewportHeight = 26.221f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M11.113 25.107L18.35 25.107L18.35 16.924C18.35 16.377 17.998 16.025 17.451 16.025L12.021 16.025C11.475 16.025 11.113 16.377 11.113 16.924ZM0.928 13.018C1.221 13.018 1.465 12.861 1.68 12.676L14.258 2.119C14.404 1.992 14.57 1.934 14.727 1.934C14.893 1.934 15.059 1.992 15.205 2.119L27.783 12.676C27.998 12.861 28.232 13.018 28.535 13.018C29.111 13.018 29.463 12.598 29.463 12.168C29.463 11.904 29.355 11.65 29.111 11.445L16.143 0.566C15.693 0.186 15.215 0 14.727 0C14.248 0 13.769 0.186 13.32 0.566L0.352 11.445C0.107 11.65 0 11.904 0 12.168C0 12.598 0.342 13.018 0.928 13.018ZM23.057 6.904L25.928 9.326L25.928 3.77C25.928 3.281 25.605 2.969 25.117 2.969L23.877 2.969C23.389 2.969 23.057 3.281 23.057 3.77ZM6.23 26.201L23.232 26.201C24.951 26.201 25.928 25.234 25.928 23.545L25.928 9.619L24.199 8.418L24.199 23.125C24.199 24.014 23.75 24.473 22.861 24.473L6.592 24.473C5.713 24.473 5.264 24.014 5.264 23.125L5.264 8.438L3.535 9.619L3.535 23.545C3.535 25.244 4.512 26.201 6.23 26.201Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFIcloud: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFIcloud",
            defaultWidth = 24.dp,
            defaultHeight = 17.755.dp,
            viewportWidth = 31.563f,
            viewportHeight = 23.35f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M24.58 21.475C28.301 21.475 31.201 18.789 31.201 15.41C31.201 12.822 29.736 10.557 27.256 9.58C27.324 4.033 23.359 0 18.301 0C14.873 0 12.481 1.855 11.035 4.092C7.988 3.105 4.629 5.449 4.59 8.945C1.787 9.336 0 11.787 0 14.824C0 18.467 3.164 21.465 7.373 21.465ZM24.57 19.746L7.363 19.736C4.131 19.736 1.729 17.5 1.729 14.824C1.729 12.285 3.262 10.293 5.938 10.293C6.094 10.293 6.162 10.205 6.162 10.049C6.162 6.279 8.965 4.961 11.582 5.879C11.729 5.928 11.816 5.898 11.894 5.762C13.125 3.574 15.019 1.729 18.301 1.729C22.422 1.729 25.342 5 25.576 8.857C25.615 9.395 25.576 10.029 25.537 10.596C25.527 10.742 25.586 10.84 25.723 10.869C28.008 11.406 29.473 13.125 29.473 15.41C29.473 17.842 27.334 19.746 24.57 19.746Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFIcloudAndArrowUp: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFIcloudAndArrowUp",
            defaultWidth = 23.315.dp,
            defaultHeight = 24.dp,
            viewportWidth = 31.563f,
            viewportHeight = 32.49f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M27.256 13.086C29.736 14.014 31.201 16.084 31.201 18.565C31.201 21.543 28.994 23.809 25.244 23.809L18.662 23.809L18.662 22.08L25.244 22.08C28.027 22.08 29.473 20.596 29.473 18.565C29.473 16.396 28.008 14.893 25.723 14.375C25.586 14.346 25.527 14.248 25.537 14.102C25.576 13.535 25.615 12.9 25.576 12.363C25.342 8.506 22.422 5.234 18.301 5.234C15.019 5.234 13.125 7.08 11.894 9.268C11.816 9.404 11.729 9.424 11.582 9.385C8.955 8.613 6.162 9.785 6.162 13.555C6.162 13.711 6.094 13.799 5.938 13.799C3.262 13.799 1.729 15.596 1.729 18.018C1.729 20.283 3.35 22.08 6.396 22.08L12.549 22.08L12.549 23.809L6.406 23.809C2.373 23.809 0 21.24 0 18.018C0 15.098 1.787 12.832 4.59 12.451C4.629 8.965 8.174 6.777 11.035 7.598C12.481 5.361 14.873 3.506 18.301 3.506C23.359 3.506 27.324 7.539 27.256 13.086Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M11.318 18.291C11.523 18.291 11.758 18.203 11.914 18.037L14.033 15.801L15.606 14.16L17.158 15.801L19.287 18.037C19.434 18.203 19.658 18.291 19.873 18.291C20.313 18.291 20.654 17.969 20.654 17.539C20.654 17.305 20.566 17.129 20.4 16.973L16.221 12.9C16.006 12.686 15.82 12.617 15.606 12.617C15.381 12.617 15.195 12.686 14.981 12.9L10.791 16.973C10.635 17.129 10.537 17.305 10.537 17.539C10.537 17.969 10.869 18.291 11.318 18.291ZM15.606 30.44C16.065 30.44 16.455 30.059 16.455 29.609L16.455 16.855L16.328 13.731C16.309 13.34 15.996 12.998 15.606 12.998C15.205 12.998 14.893 13.34 14.873 13.731L14.746 16.855L14.746 29.609C14.746 30.059 15.137 30.44 15.606 30.44Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFIcloudSlash: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFIcloudSlash",
            defaultWidth = 24.dp,
            defaultHeight = 22.314.dp,
            viewportWidth = 31.563f,
            viewportHeight = 29.346f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M6.622 10.72C6.33 11.351 6.162 12.126 6.162 13.047C6.162 13.203 6.094 13.291 5.938 13.291C3.262 13.291 1.729 15.283 1.729 17.822C1.729 20.498 4.131 22.734 7.363 22.734L18.653 22.741L20.384 24.47L7.373 24.463C3.164 24.463 0 21.465 0 17.822C0 14.785 1.787 12.334 4.59 11.943C4.6 10.991 4.857 10.125 5.293 9.393ZM27.256 12.578C29.736 13.555 31.201 15.82 31.201 18.408C31.201 21.221 29.191 23.554 26.368 24.25L24.849 22.732C27.477 22.614 29.473 20.757 29.473 18.408C29.473 16.123 28.008 14.404 25.723 13.867C25.586 13.838 25.527 13.74 25.537 13.594C25.576 13.027 25.615 12.393 25.576 11.856C25.342 7.998 22.422 4.727 18.301 4.727C15.019 4.727 13.125 6.572 11.894 8.76C11.816 8.896 11.729 8.926 11.582 8.877C11.312 8.782 11.04 8.711 10.769 8.666L9.01 6.909C9.674 6.817 10.362 6.872 11.035 7.09C12.481 4.854 14.873 2.998 18.301 2.998C23.359 2.998 27.324 7.031 27.256 12.578Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M25.576 27.744C25.908 28.066 26.435 28.066 26.758 27.744C27.08 27.422 27.08 26.895 26.758 26.563L5.615 5.43C5.293 5.107 4.746 5.117 4.424 5.43C4.111 5.742 4.121 6.299 4.424 6.611Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFInfoCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFInfoCircle",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M10.479 19.717L15.625 19.717C16.074 19.717 16.426 19.385 16.426 18.945C16.426 18.516 16.074 18.174 15.625 18.174L13.906 18.174L13.906 11.348C13.906 10.781 13.613 10.391 13.066 10.391L10.664 10.391C10.215 10.391 9.863 10.723 9.863 11.152C9.863 11.592 10.215 11.924 10.664 11.924L12.197 11.924L12.197 18.174L10.479 18.174C10.029 18.174 9.688 18.516 9.688 18.945C9.688 19.385 10.029 19.717 10.479 19.717ZM12.627 8.164C13.457 8.164 14.102 7.5 14.102 6.689C14.102 5.859 13.457 5.195 12.627 5.195C11.807 5.195 11.152 5.859 11.152 6.689C11.152 7.5 11.807 8.164 12.627 8.164Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFInternaldrive: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFInternaldrive",
            defaultWidth = 24.dp,
            defaultHeight = 17.1.dp,
            viewportWidth = 29.756f,
            viewportHeight = 21.201f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M11.143 17.012C11.143 17.393 11.436 17.676 11.807 17.676C12.168 17.676 12.451 17.393 12.451 17.012L12.451 14.424C12.451 14.063 12.168 13.769 11.807 13.769C11.436 13.769 11.143 14.063 11.143 14.424ZM14.043 17.012C14.043 17.393 14.326 17.676 14.697 17.676C15.059 17.676 15.352 17.393 15.352 17.012L15.352 14.424C15.352 14.063 15.059 13.769 14.697 13.769C14.326 13.769 14.043 14.063 14.043 14.424ZM16.934 17.012C16.934 17.393 17.227 17.676 17.598 17.676C17.959 17.676 18.242 17.393 18.242 17.012L18.242 14.424C18.242 14.063 17.959 13.769 17.598 13.769C17.227 13.769 16.934 14.063 16.934 14.424ZM19.834 17.012C19.834 17.393 20.117 17.676 20.488 17.676C20.85 17.676 21.143 17.393 21.143 17.012L21.143 14.424C21.143 14.063 20.85 13.769 20.488 13.769C20.117 13.769 19.834 14.063 19.834 14.424ZM22.725 17.012C22.725 17.393 23.018 17.676 23.389 17.676C23.75 17.676 24.033 17.393 24.033 17.012L24.033 14.424C24.033 14.063 23.75 13.769 23.389 13.769C23.018 13.769 22.725 14.063 22.725 14.424ZM0 15.732C0 18.799 2.393 21.201 5.703 21.201L23.701 21.201C27.002 21.201 29.395 18.799 29.395 15.732C29.395 14.824 29.121 13.994 28.809 13.223L24.395 2.92C23.594 1.016 21.992 0.029 19.873 0.029L9.521 0.029C7.412 0.029 5.811 1.016 5.01 2.92L0.586 13.223C0.273 13.984 0 14.824 0 15.732ZM1.729 15.732C1.729 13.623 3.35 12.002 5.703 12.002L23.701 12.002C26.045 12.002 27.666 13.623 27.666 15.732C27.666 18.037 26.045 19.463 23.701 19.463L5.703 19.463C3.35 19.463 1.729 17.842 1.729 15.732ZM3.623 10.703L6.67 3.379C7.168 2.168 8.184 1.553 9.58 1.553L19.824 1.553C21.211 1.553 22.236 2.168 22.725 3.379L25.762 10.693C25.146 10.43 24.443 10.264 23.701 10.264L5.703 10.264C4.951 10.264 4.248 10.43 3.623 10.703Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFIphone: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFIphone",
            defaultWidth = 14.657.dp,
            defaultHeight = 24.dp,
            viewportWidth = 16.025f,
            viewportHeight = 26.24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M3.33 26.221L12.324 26.221C14.365 26.221 15.664 24.971 15.664 22.998L15.664 3.223C15.664 1.25 14.365 0 12.324 0L3.33 0C1.289 0 0 1.25 0 3.223L0 22.998C0 24.971 1.289 26.221 3.33 26.221ZM3.545 24.492C2.354 24.492 1.729 23.887 1.729 22.744L1.729 3.477C1.729 2.334 2.354 1.729 3.545 1.729L12.119 1.729C13.301 1.729 13.926 2.334 13.926 3.477L13.926 22.744C13.926 23.887 13.301 24.492 12.119 24.492ZM5.195 23.584L10.469 23.584C10.781 23.584 10.996 23.369 10.996 23.057C10.996 22.744 10.781 22.529 10.469 22.529L5.195 22.529C4.893 22.529 4.668 22.744 4.668 23.057C4.668 23.369 4.893 23.584 5.195 23.584ZM6.348 4.18L9.326 4.18C9.775 4.18 10.127 3.828 10.127 3.369C10.127 2.93 9.775 2.578 9.326 2.578L6.348 2.578C5.889 2.578 5.537 2.93 5.537 3.369C5.537 3.828 5.889 4.18 6.348 4.18Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFKey: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFKey",
            defaultWidth = 12.958.dp,
            defaultHeight = 24.dp,
            viewportWidth = 16.836f,
            viewportHeight = 31.182f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M7.5 30.723C7.939 31.104 8.545 31.152 8.975 30.732L12.861 26.846C13.291 26.416 13.271 25.771 12.852 25.361L10.771 23.291L13.75 20.313C14.16 19.912 14.15 19.258 13.731 18.828L10.908 15.986C14.463 14.375 16.475 11.563 16.475 8.213C16.475 3.662 12.793 0 8.232 0C3.662 0 0 3.652 0 8.213C0 11.553 1.943 14.521 5 15.811L5 27.783C5 28.154 5.117 28.574 5.449 28.867ZM8.232 29.014L6.738 27.52L6.738 14.561C3.77 13.848 1.719 11.269 1.719 8.213C1.719 4.629 4.629 1.738 8.232 1.738C11.836 1.738 14.736 4.619 14.736 8.213C14.736 11.24 12.676 13.848 9.326 14.697L9.326 16.895L12.021 19.59L9.189 22.383L9.189 24.16L11.133 26.084ZM8.232 7.754C9.346 7.754 10.244 6.855 10.244 5.752C10.244 4.639 9.346 3.75 8.232 3.75C7.119 3.75 6.24 4.639 6.24 5.752C6.24 6.855 7.129 7.754 8.232 7.754Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFLadybug: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFLadybug",
            defaultWidth = 23.197.dp,
            defaultHeight = 24.dp,
            viewportWidth = 28.477f,
            viewportHeight = 29.463f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M14.053 29.463C20.596 29.463 24.951 24.961 24.951 18.184C24.951 14.463 23.291 10.625 20.693 8.369C20.674 4.951 18.008 2.813 14.053 2.813C10.098 2.813 7.441 4.961 7.422 8.379C4.805 10.664 3.164 14.424 3.164 18.184C3.164 24.961 7.52 29.463 14.053 29.463ZM14.053 11.172C16.318 11.172 18.574 10.723 20.02 10.088C21.67 11.758 23.262 14.717 23.262 18.184C23.262 23.935 19.58 27.773 14.053 27.773C8.535 27.773 4.854 23.935 4.854 18.184C4.854 14.736 6.387 11.807 8.096 10.088C9.531 10.723 11.797 11.172 14.053 11.172ZM13.301 28.242L14.736 28.242L14.736 13.564C14.736 13.174 14.414 12.852 14.014 12.852C13.623 12.852 13.301 13.174 13.301 13.564ZM10 15.654C10.879 15.654 11.582 14.932 11.582 14.063C11.582 13.193 10.889 12.471 10 12.471C9.141 12.471 8.428 13.193 8.428 14.063C8.428 14.922 9.141 15.654 10 15.654ZM8.496 20.684C9.512 20.684 10.342 19.854 10.342 18.828C10.342 17.813 9.512 16.982 8.496 16.982C7.471 16.982 6.641 17.813 6.641 18.828C6.641 19.854 7.471 20.684 8.496 20.684ZM10 24.971C10.801 24.971 11.445 24.326 11.445 23.535C11.445 22.734 10.801 22.1 10 22.1C9.209 22.1 8.564 22.734 8.564 23.535C8.564 24.326 9.209 24.971 10 24.971ZM18.115 15.654C18.975 15.654 19.688 14.922 19.688 14.063C19.688 13.193 18.975 12.471 18.115 12.471C17.227 12.471 16.523 13.193 16.523 14.063C16.523 14.932 17.236 15.654 18.115 15.654ZM19.619 20.684C20.635 20.684 21.465 19.854 21.465 18.828C21.465 17.813 20.635 16.982 19.619 16.982C18.604 16.982 17.773 17.813 17.773 18.828C17.773 19.854 18.604 20.684 19.619 20.684ZM18.115 24.971C18.906 24.971 19.551 24.326 19.551 23.535C19.551 22.734 18.906 22.1 18.115 22.1C17.315 22.1 16.67 22.734 16.67 23.535C16.67 24.326 17.315 24.971 18.115 24.971ZM8.418 1.826L9.434 2.256C9.971 2.461 10.176 2.754 10.078 3.213L9.932 3.926L11.514 3.906L11.621 3.213C11.768 2.09 11.24 1.279 10.098 0.83L8.975 0.332C7.91 -0.049 7.383 1.504 8.418 1.826ZM19.697 1.826C20.732 1.504 20.205 -0.049 19.141 0.332L18.018 0.83C16.875 1.279 16.348 2.09 16.494 3.213L16.602 3.906L18.184 3.926L18.037 3.213C17.94 2.754 18.145 2.461 18.682 2.256ZM6.23 10.596L3.867 8.623C3.457 8.281 2.93 8.252 2.598 8.652C2.275 9.053 2.393 9.57 2.793 9.902L5.195 11.904ZM3.945 16.611L0.898 16.611C0.352 16.611 0 16.943 0 17.451C0 17.959 0.352 18.291 0.898 18.291L3.945 18.281ZM5.068 23.975L2.715 25.928C2.314 26.26 2.197 26.777 2.539 27.178C2.861 27.588 3.389 27.549 3.799 27.207L6.123 25.264ZM21.875 10.615L22.9 11.924L25.322 9.902C25.723 9.57 25.84 9.053 25.518 8.652C25.185 8.252 24.658 8.281 24.248 8.623ZM24.17 16.611L24.17 18.281L27.217 18.291C27.764 18.291 28.115 17.959 28.115 17.451C28.115 16.943 27.764 16.611 27.217 16.611ZM23.027 23.955L21.992 25.254L24.316 27.207C24.727 27.549 25.254 27.588 25.576 27.178C25.918 26.777 25.801 26.26 25.4 25.928Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFLine3Horizontal: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFLine3Horizontal",
            defaultWidth = 24.dp,
            defaultHeight = 12.096.dp,
            viewportWidth = 25.674f,
            viewportHeight = 12.939f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0.82 12.939L24.482 12.939C24.941 12.939 25.313 12.578 25.313 12.109C25.313 11.66 24.941 11.299 24.482 11.299L0.82 11.299C0.361 11.299 0 11.66 0 12.109C0 12.578 0.361 12.939 0.82 12.939Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M0.82 7.314L24.482 7.314C24.941 7.314 25.313 6.953 25.313 6.494C25.313 6.035 24.941 5.674 24.482 5.674L0.82 5.674C0.361 5.674 0 6.035 0 6.494C0 6.953 0.361 7.314 0.82 7.314Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M0.82 1.68L24.482 1.68C24.941 1.68 25.313 1.318 25.313 0.869C25.313 0.41 24.941 0.049 24.482 0.049L0.82 0.049C0.361 0.049 0 0.41 0 0.869C0 1.318 0.361 1.68 0.82 1.68Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFLine3HorizontalDecreaseCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFLine3HorizontalDecreaseCircle",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M5.781 10.068L19.668 10.068C20.146 10.068 20.488 9.766 20.488 9.307C20.488 8.848 20.146 8.535 19.668 8.535L5.781 8.535C5.303 8.535 4.961 8.848 4.961 9.307C4.961 9.766 5.303 10.068 5.781 10.068ZM7.637 14.229L17.813 14.229C18.291 14.229 18.633 13.926 18.633 13.467C18.633 13.008 18.291 12.695 17.813 12.695L7.637 12.695C7.158 12.695 6.816 13.008 6.816 13.467C6.816 13.926 7.158 14.229 7.637 14.229ZM9.58 18.418L15.879 18.418C16.348 18.418 16.69 18.105 16.69 17.646C16.69 17.188 16.348 16.885 15.879 16.885L9.58 16.885C9.102 16.885 8.76 17.188 8.76 17.646C8.76 18.105 9.102 18.418 9.58 18.418Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFLink: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFLink",
            defaultWidth = 24.dp,
            defaultHeight = 23.912.dp,
            viewportWidth = 26.692f,
            viewportHeight = 26.594f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.872 8.077L11.417 9.542C13.234 9.601 14.415 10.109 15.333 11.036C17.579 13.273 17.57 16.486 15.323 18.722L11.212 22.833C8.956 25.079 5.763 25.099 3.527 22.863C1.271 20.607 1.29 17.404 3.536 15.167L6.31 12.384C6.027 11.72 5.949 10.909 6.085 10.177L2.218 14.044C-0.721 16.984 -0.76 21.163 2.228 24.152C5.216 27.14 9.406 27.101 12.335 24.161L16.642 19.855C19.581 16.906 19.62 12.726 16.632 9.738C15.743 8.859 14.64 8.273 12.872 8.077ZM13.458 18.302L14.904 16.837C13.097 16.779 11.915 16.271 10.997 15.343C8.751 13.107 8.761 9.894 11.007 7.657L15.118 3.546C17.374 1.3 20.568 1.281 22.804 3.517C25.06 5.773 25.04 8.976 22.794 11.212L20.021 13.995C20.304 14.659 20.382 15.47 20.245 16.202L24.113 12.335C27.052 9.396 27.081 5.216 24.103 2.228C21.105 -0.76 16.925 -0.721 13.995 2.218L9.689 6.525C6.749 9.464 6.71 13.654 9.698 16.642C10.587 17.521 11.681 18.107 13.458 18.302Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFLivephotoSlash: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFLivephotoSlash",
            defaultWidth = 24.dp,
            defaultHeight = 23.667.dp,
            viewportWidth = 28.174f,
            viewportHeight = 27.783f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M14.502 27.158C14.502 27.5 14.229 27.764 13.887 27.764C13.545 27.764 13.281 27.5 13.281 27.158C13.281 26.816 13.545 26.543 13.887 26.543C14.229 26.543 14.502 26.816 14.502 27.158ZM12.188 26.953C12.188 27.295 11.924 27.559 11.572 27.559C11.231 27.559 10.967 27.295 10.967 26.953C10.967 26.602 11.231 26.338 11.572 26.338C11.924 26.338 12.188 26.602 12.188 26.953ZM16.816 26.953C16.816 27.295 16.543 27.559 16.201 27.559C15.859 27.559 15.596 27.295 15.596 26.953C15.596 26.602 15.859 26.338 16.201 26.338C16.543 26.338 16.816 26.602 16.816 26.953ZM9.951 26.357C9.951 26.699 9.688 26.963 9.346 26.963C9.004 26.963 8.73 26.699 8.73 26.357C8.73 26.006 9.004 25.742 9.346 25.742C9.688 25.742 9.951 26.006 9.951 26.357ZM19.053 26.357C19.053 26.699 18.779 26.963 18.438 26.963C18.096 26.963 17.822 26.699 17.822 26.357C17.822 26.006 18.096 25.742 18.438 25.742C18.779 25.742 19.053 26.006 19.053 26.357ZM7.852 25.361C7.852 25.703 7.578 25.967 7.236 25.967C6.895 25.967 6.631 25.703 6.631 25.361C6.631 25.02 6.895 24.746 7.236 24.746C7.578 24.746 7.852 25.02 7.852 25.361ZM21.152 25.361C21.152 25.703 20.889 25.967 20.537 25.967C20.195 25.967 19.932 25.703 19.932 25.361C19.932 25.02 20.195 24.746 20.537 24.746C20.889 24.746 21.152 25.02 21.152 25.361ZM5.957 24.033C5.957 24.375 5.684 24.648 5.342 24.648C5 24.648 4.736 24.375 4.736 24.033C4.736 23.691 5 23.428 5.342 23.428C5.684 23.428 5.957 23.691 5.957 24.033ZM4.307 22.402C4.307 22.744 4.043 23.008 3.701 23.008C3.359 23.008 3.086 22.744 3.086 22.402C3.086 22.051 3.359 21.787 3.701 21.787C4.043 21.787 4.307 22.051 4.307 22.402ZM2.988 20.488C2.988 20.84 2.715 21.104 2.373 21.104C2.031 21.104 1.758 20.84 1.758 20.488C1.758 20.146 2.031 19.883 2.373 19.883C2.715 19.883 2.988 20.146 2.988 20.488ZM26.016 20.488C26.016 20.84 25.752 21.104 25.41 21.104C25.068 21.104 24.795 20.84 24.795 20.488C24.795 20.146 25.068 19.883 25.41 19.883C25.752 19.883 26.016 20.146 26.016 20.488ZM2.012 18.398C2.012 18.74 1.738 19.014 1.396 19.014C1.055 19.014 0.791 18.74 0.791 18.398C0.791 18.057 1.055 17.783 1.396 17.783C1.738 17.783 2.012 18.057 2.012 18.398ZM26.992 18.398C26.992 18.74 26.729 19.014 26.387 19.014C26.035 19.014 25.771 18.74 25.771 18.398C25.771 18.057 26.035 17.783 26.387 17.783C26.729 17.783 26.992 18.057 26.992 18.398ZM27.588 16.172C27.588 16.514 27.324 16.777 26.982 16.777C26.631 16.777 26.367 16.514 26.367 16.172C26.367 15.83 26.631 15.557 26.982 15.557C27.324 15.557 27.588 15.83 27.588 16.172ZM1.416 16.172C1.416 16.514 1.143 16.777 0.801 16.777C0.459 16.777 0.195 16.514 0.195 16.172C0.195 15.83 0.459 15.557 0.801 15.557C1.143 15.557 1.416 15.83 1.416 16.172ZM27.783 13.887C27.783 14.229 27.52 14.492 27.178 14.492C26.836 14.492 26.563 14.229 26.563 13.887C26.563 13.545 26.836 13.271 27.178 13.271C27.52 13.271 27.783 13.545 27.783 13.887ZM1.221 13.887C1.221 14.229 0.947 14.492 0.605 14.492C0.264 14.492 0 14.229 0 13.887C0 13.545 0.264 13.271 0.605 13.271C0.947 13.271 1.221 13.545 1.221 13.887ZM27.588 11.592C27.588 11.943 27.324 12.207 26.982 12.207C26.631 12.207 26.367 11.943 26.367 11.592C26.367 11.25 26.631 10.986 26.982 10.986C27.324 10.986 27.588 11.25 27.588 11.592ZM1.416 11.592C1.416 11.943 1.143 12.207 0.801 12.207C0.459 12.207 0.195 11.943 0.195 11.592C0.195 11.25 0.459 10.986 0.801 10.986C1.143 10.986 1.416 11.25 1.416 11.592ZM26.992 9.365C26.992 9.707 26.729 9.98 26.387 9.98C26.035 9.98 25.771 9.707 25.771 9.365C25.771 9.023 26.035 8.76 26.387 8.76C26.729 8.76 26.992 9.023 26.992 9.365ZM2.012 9.365C2.012 9.707 1.738 9.98 1.396 9.98C1.055 9.98 0.791 9.707 0.791 9.365C0.791 9.023 1.055 8.76 1.396 8.76C1.738 8.76 2.012 9.023 2.012 9.365ZM26.016 7.275C26.016 7.617 25.752 7.881 25.41 7.881C25.068 7.881 24.795 7.617 24.795 7.275C24.795 6.934 25.068 6.66 25.41 6.66C25.752 6.66 26.016 6.934 26.016 7.275ZM2.988 7.275C2.988 7.617 2.715 7.881 2.373 7.881C2.031 7.881 1.758 7.617 1.758 7.275C1.758 6.934 2.031 6.66 2.373 6.66C2.715 6.66 2.988 6.934 2.988 7.275ZM24.697 5.371C24.697 5.713 24.424 5.977 24.082 5.977C23.74 5.977 23.467 5.713 23.467 5.371C23.467 5.029 23.74 4.756 24.082 4.756C24.424 4.756 24.697 5.029 24.697 5.371ZM23.047 3.73C23.047 4.072 22.783 4.346 22.441 4.346C22.09 4.346 21.826 4.072 21.826 3.73C21.826 3.389 22.09 3.125 22.441 3.125C22.783 3.125 23.047 3.389 23.047 3.73ZM7.852 2.412C7.852 2.754 7.578 3.018 7.236 3.018C6.895 3.018 6.631 2.754 6.631 2.412C6.631 2.07 6.895 1.797 7.236 1.797C7.578 1.797 7.852 2.07 7.852 2.412ZM21.152 2.412C21.152 2.754 20.889 3.018 20.537 3.018C20.195 3.018 19.932 2.754 19.932 2.412C19.932 2.07 20.195 1.797 20.537 1.797C20.889 1.797 21.152 2.07 21.152 2.412ZM19.053 1.416C19.053 1.758 18.779 2.021 18.438 2.021C18.096 2.021 17.822 1.758 17.822 1.416C17.822 1.074 18.096 0.801 18.438 0.801C18.779 0.801 19.053 1.074 19.053 1.416ZM9.951 1.416C9.951 1.758 9.688 2.021 9.346 2.021C9.004 2.021 8.73 1.758 8.73 1.416C8.73 1.074 9.004 0.801 9.346 0.801C9.688 0.801 9.951 1.074 9.951 1.416ZM16.816 0.82C16.816 1.162 16.543 1.426 16.201 1.426C15.859 1.426 15.596 1.162 15.596 0.82C15.596 0.479 15.859 0.205 16.201 0.205C16.543 0.205 16.816 0.479 16.816 0.82ZM12.188 0.82C12.188 1.162 11.924 1.426 11.572 1.426C11.231 1.426 10.967 1.162 10.967 0.82C10.967 0.479 11.231 0.205 11.572 0.205C11.924 0.205 12.188 0.479 12.188 0.82ZM14.502 0.605C14.502 0.957 14.229 1.221 13.887 1.221C13.545 1.221 13.281 0.957 13.281 0.605C13.281 0.264 13.545 0 13.887 0C14.229 0 14.502 0.264 14.502 0.605Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M6.214 9.305C5.408 10.638 4.951 12.207 4.951 13.887C4.951 18.867 8.906 22.822 13.887 22.822C15.57 22.822 17.14 22.364 18.475 21.556L19.288 22.368C17.732 23.37 15.877 23.945 13.887 23.945C8.291 23.945 3.828 19.482 3.828 13.887C3.828 11.896 4.4 10.043 5.398 8.489ZM23.945 13.887C23.945 15.869 23.376 17.714 22.385 19.262L21.575 18.452C22.377 17.122 22.832 15.56 22.832 13.887C22.832 8.955 18.818 4.941 13.887 4.941C12.212 4.941 10.649 5.397 9.318 6.2L8.505 5.388C10.054 4.397 11.9 3.828 13.887 3.828C19.434 3.828 23.945 8.35 23.945 13.887Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M10.964 14.051C11.033 15.57 12.234 16.776 13.754 16.839L15.556 18.639C15.035 18.827 14.473 18.926 13.887 18.926C11.094 18.926 8.867 16.699 8.867 13.906C8.867 13.321 8.966 12.76 9.153 12.241ZM18.916 13.906C18.916 14.474 18.823 15.019 18.646 15.524L16.816 13.695C16.715 12.241 15.551 11.078 14.097 10.977L12.267 9.148C12.773 8.971 13.318 8.877 13.887 8.877C16.67 8.877 18.916 11.123 18.916 13.906Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M25 26.162C25.322 26.475 25.869 26.484 26.182 26.162C26.504 25.83 26.504 25.303 26.182 24.98L2.803 1.611C2.48 1.299 1.953 1.279 1.621 1.611C1.299 1.934 1.299 2.48 1.621 2.793Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFLock: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFLock",
            defaultWidth = 16.663.dp,
            defaultHeight = 24.dp,
            viewportWidth = 17.5f,
            viewportHeight = 25.205f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M2.734 24.541L14.404 24.541C16.152 24.541 17.139 23.535 17.139 21.66L17.139 12.773C17.139 10.898 16.152 9.893 14.404 9.893L2.734 9.893C0.977 9.893 0 10.898 0 12.773L0 21.66C0 23.535 0.977 24.541 2.734 24.541ZM2.773 22.91C2.139 22.91 1.738 22.48 1.738 21.768L1.738 12.656C1.738 11.943 2.139 11.523 2.773 11.523L14.375 11.523C15.01 11.523 15.391 11.943 15.391 12.656L15.391 21.768C15.391 22.48 15.01 22.91 14.375 22.91ZM2.236 10.713L3.955 10.713L3.955 6.729C3.955 3.477 6.016 1.631 8.564 1.631C11.113 1.631 13.193 3.477 13.193 6.729L13.193 10.713L14.912 10.713L14.912 6.924C14.912 2.383 11.943 0 8.564 0C5.195 0 2.236 2.383 2.236 6.924Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFMagnifyingglass: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFMagnifyingglass",
            defaultWidth = 24.dp,
            defaultHeight = 23.877.dp,
            viewportWidth = 24.766f,
            viewportHeight = 24.639f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0 9.883C0 15.322 4.434 19.756 9.883 19.756C12.08 19.756 14.102 19.033 15.742 17.813L22.178 24.258C22.422 24.512 22.764 24.639 23.115 24.639C23.887 24.639 24.404 24.053 24.404 23.32C24.404 22.959 24.277 22.646 24.043 22.402L17.637 15.967C18.965 14.297 19.766 12.178 19.766 9.883C19.766 4.434 15.332 0 9.883 0C4.434 0 0 4.434 0 9.883ZM1.826 9.883C1.826 5.439 5.439 1.826 9.883 1.826C14.326 1.826 17.93 5.439 17.93 9.883C17.93 14.316 14.326 17.93 9.883 17.93C5.439 17.93 1.826 14.316 1.826 9.883Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFMemorychip: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFMemorychip",
            defaultWidth = 24.dp,
            defaultHeight = 19.067.dp,
            viewportWidth = 27.129f,
            viewportHeight = 21.553f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M3.799 19.238L22.959 19.238C25.488 19.238 26.768 17.959 26.768 15.479L26.768 6.104C26.768 3.623 25.488 2.344 22.959 2.344L3.799 2.344C1.279 2.344 0 3.604 0 6.104L0 15.479C0 17.979 1.279 19.238 3.799 19.238ZM3.838 17.51C2.471 17.51 1.729 16.787 1.729 15.381L1.729 6.201C1.729 4.795 2.471 4.072 3.838 4.072L22.93 4.072C24.268 4.072 25.039 4.795 25.039 6.201L25.039 15.381C25.039 16.787 24.268 17.51 22.93 17.51ZM4.395 3.066L6.123 3.066L6.123 0.898C6.123 0.381 5.771 0.029 5.264 0.029C4.746 0.029 4.395 0.381 4.395 0.898ZM8.457 3.066L10.186 3.066L10.186 0.898C10.186 0.381 9.834 0.029 9.326 0.029C8.809 0.029 8.457 0.381 8.457 0.898ZM12.519 3.066L14.248 3.066L14.248 0.898C14.248 0.381 13.896 0.029 13.379 0.029C12.871 0.029 12.519 0.381 12.519 0.898ZM16.582 3.066L18.31 3.066L18.31 0.898C18.31 0.381 17.959 0.029 17.441 0.029C16.934 0.029 16.582 0.381 16.582 0.898ZM20.635 3.066L22.373 3.066L22.373 0.898C22.373 0.381 22.012 0.029 21.504 0.029C20.986 0.029 20.635 0.381 20.635 0.898ZM4.395 18.574L4.395 20.684C4.395 21.191 4.746 21.553 5.264 21.553C5.771 21.553 6.123 21.191 6.123 20.684L6.123 18.574ZM8.457 18.574L8.457 20.684C8.457 21.191 8.809 21.553 9.326 21.553C9.834 21.553 10.186 21.191 10.186 20.684L10.186 18.574ZM12.519 18.574L12.519 20.684C12.519 21.191 12.871 21.553 13.379 21.553C13.896 21.553 14.248 21.191 14.248 20.684L14.248 18.574ZM16.582 18.574L16.582 20.684C16.582 21.191 16.934 21.553 17.441 21.553C17.959 21.553 18.31 21.191 18.31 20.684L18.31 18.574ZM20.635 18.574L20.635 20.684C20.635 21.191 20.986 21.553 21.504 21.553C22.012 21.553 22.373 21.191 22.373 20.684L22.373 18.574Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFMessage: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFMessage",
            defaultWidth = 24.dp,
            defaultHeight = 21.295.dp,
            viewportWidth = 29.287f,
            viewportHeight = 25.986f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M14.463 24.16C22.822 24.16 28.926 19.082 28.926 12.08C28.926 5.059 22.813 0 14.463 0C6.104 0 0 5.059 0 12.08C0 14.394 0.674 16.543 1.875 18.301C2.48 19.209 2.705 19.854 2.705 20.4C2.705 21.123 2.461 21.66 1.875 22.188C0.986 22.93 1.436 24.16 2.598 24.16C4.16 24.16 5.908 23.584 7.188 22.695C9.307 23.652 11.787 24.16 14.463 24.16ZM14.463 22.432C12.012 22.432 9.805 21.963 7.949 21.123C7.266 20.81 6.748 20.898 6.084 21.299C5.43 21.729 4.609 22.08 3.818 22.197C4.18 21.709 4.434 21.162 4.434 20.4C4.434 19.502 4.102 18.506 3.32 17.324C2.295 15.84 1.729 14.043 1.729 12.08C1.729 6.094 7.002 1.729 14.463 1.729C21.924 1.729 27.197 6.094 27.197 12.08C27.197 18.057 21.924 22.432 14.463 22.432Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFMinus: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFMinus",
            defaultWidth = 24.dp,
            defaultHeight = 2.23.dp,
            viewportWidth = 20.918f,
            viewportHeight = 1.943f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0.957 1.943L19.6 1.943C20.117 1.943 20.557 1.504 20.557 0.986C20.557 0.459 20.117 0.029 19.6 0.029L0.957 0.029C0.439 0.029 0 0.459 0 0.986C0 1.504 0.439 1.943 0.957 1.943Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFMoonZzz: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFMoonZzz",
            defaultWidth = 19.232.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.346f,
            viewportHeight = 30.381f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M18.047 5.234L15.137 5.234L15.137 5.166L18.096 1.289C18.34 0.977 18.438 0.791 18.438 0.576C18.438 0.215 18.154 0 17.773 0L13.867 0C13.525 0 13.271 0.225 13.271 0.566C13.271 0.928 13.525 1.152 13.867 1.152L16.621 1.152L16.621 1.211L13.633 5.088C13.398 5.391 13.311 5.557 13.311 5.811C13.311 6.143 13.564 6.387 13.945 6.387L18.047 6.387C18.389 6.387 18.633 6.162 18.633 5.801C18.633 5.459 18.389 5.234 18.047 5.234ZM23.779 9.98L21.641 9.98L21.641 9.922L23.828 7.07C24.053 6.777 24.15 6.602 24.15 6.387C24.15 6.045 23.877 5.84 23.516 5.84L20.469 5.84C20.146 5.84 19.902 6.064 19.902 6.387C19.902 6.729 20.146 6.943 20.469 6.943L22.422 6.943L22.422 7.002L20.244 9.844C20.029 10.127 19.941 10.303 19.941 10.537C19.941 10.859 20.185 11.084 20.547 11.084L23.779 11.084C24.111 11.084 24.346 10.869 24.346 10.527C24.346 10.205 24.111 9.98 23.779 9.98ZM18.34 14.18L16.543 14.18L16.543 14.131L18.379 11.709C18.594 11.416 18.691 11.269 18.691 11.055C18.691 10.732 18.428 10.527 18.086 10.527L15.43 10.527C15.117 10.527 14.883 10.742 14.883 11.055C14.883 11.387 15.117 11.582 15.43 11.582L17.041 11.582L17.041 11.641L15.215 14.043C15.01 14.326 14.912 14.482 14.912 14.707C14.912 15.019 15.156 15.234 15.498 15.234L18.34 15.234C18.652 15.234 18.867 15.019 18.867 14.707C18.867 14.394 18.652 14.18 18.34 14.18Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M11.231 28.262C15.693 28.262 19.355 25.576 20.957 22.07C21.26 21.445 20.879 21.016 20.264 21.211C19.521 21.475 18.232 21.758 16.943 21.758C10.713 21.758 7.158 18.213 7.158 11.973C7.158 10.723 7.422 9.453 7.832 8.457C8.096 7.783 7.637 7.383 7.002 7.666C3.525 9.131 0.498 12.832 0.498 17.529C0.498 23.457 5.303 28.262 11.231 28.262ZM11.231 26.699C6.172 26.699 2.051 22.588 2.051 17.529C2.051 14.258 3.789 11.689 5.83 10.186C5.684 10.762 5.605 11.328 5.605 11.973C5.605 19.072 9.844 23.32 16.943 23.32C17.5 23.32 18.008 23.242 18.418 23.135C16.826 25.273 14.229 26.699 11.231 26.699Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFMusicMicrophone: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFMusicMicrophone",
            defaultWidth = 22.942.dp,
            defaultHeight = 24.dp,
            viewportWidth = 25.243f,
            viewportHeight = 26.407f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.724 25.494C13.32 25.494 13.779 25.035 13.779 24.449L13.779 15.064L17.578 11.548C19.033 11.773 20.585 11.158 21.982 9.761L15.117 2.886C13.71 4.283 13.154 5.777 13.388 7.242L1.66 19.878C1.191 20.396 1.162 21.05 1.767 21.656L0.097 23.765C-0.04 23.931 -0.04 24.175 0.146 24.371L0.517 24.732C0.703 24.917 0.927 24.927 1.123 24.781L3.232 23.091C3.798 23.707 4.492 23.667 4.99 23.199L11.66 17.027L11.66 24.449C11.66 25.035 12.128 25.494 12.724 25.494ZM2.724 20.816L13.974 8.853C14.199 9.263 14.482 9.654 14.824 10.045C15.165 10.415 15.556 10.728 15.937 10.943L4.062 22.164ZM16.259 1.744L23.125 8.619C25.38 6.373 25.468 3.628 23.339 1.519C21.24 -0.571 18.505 -0.512 16.259 1.744Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFMusicNote: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFMusicNote",
            defaultWidth = 14.424.dp,
            defaultHeight = 24.dp,
            viewportWidth = 15.371f,
            viewportHeight = 25.576f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M15.01 6.221L15.01 1.563C15.01 0.938 14.512 0.527 13.896 0.654L7.588 2.031C6.846 2.188 6.445 2.598 6.445 3.252L6.475 17.139C6.533 17.793 6.211 18.232 5.635 18.35L3.633 18.77C1.162 19.277 0 20.518 0 22.393C0 24.268 1.436 25.576 3.486 25.576C5.313 25.576 8.008 24.248 8.008 20.645L8.008 9.238C8.008 8.535 8.154 8.369 8.799 8.223L14.375 7.002C14.766 6.914 15.01 6.621 15.01 6.221Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFMusicNoteHouse: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFMusicNoteHouse",
            defaultWidth = 24.dp,
            defaultHeight = 21.1.dp,
            viewportWidth = 29.824f,
            viewportHeight = 26.221f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0.928 13.018C1.221 13.018 1.465 12.861 1.68 12.676L14.258 2.119C14.404 1.992 14.57 1.934 14.727 1.934C14.893 1.934 15.059 1.992 15.205 2.119L27.783 12.676C27.998 12.861 28.232 13.018 28.535 13.018C29.111 13.018 29.463 12.598 29.463 12.168C29.463 11.904 29.355 11.65 29.111 11.445L16.143 0.566C15.693 0.186 15.215 0 14.727 0C14.248 0 13.769 0.186 13.32 0.566L0.352 11.445C0.107 11.65 0 11.904 0 12.168C0 12.598 0.342 13.018 0.928 13.018ZM23.057 6.904L25.928 9.326L25.928 3.77C25.928 3.281 25.605 2.969 25.117 2.969L23.877 2.969C23.389 2.969 23.057 3.281 23.057 3.77ZM6.23 26.201L23.232 26.201C24.951 26.201 25.928 25.234 25.928 23.545L25.928 9.619L24.199 8.418L24.199 23.125C24.199 24.014 23.75 24.473 22.861 24.473L6.592 24.473C5.713 24.473 5.264 24.014 5.264 23.125L5.264 8.438L3.535 9.619L3.535 23.545C3.535 25.244 4.512 26.201 6.23 26.201Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M18.164 12.998C18.77 12.861 18.945 12.725 18.945 12.002L18.945 9.59C18.945 9.111 18.789 8.906 18.115 9.072L14.512 9.951C13.896 10.107 13.769 10.234 13.769 10.977L13.769 16.758C13.769 17.315 13.721 17.422 13.086 17.588L11.914 17.9C10.781 18.203 9.844 18.867 9.844 20.078C9.844 21.143 10.635 21.904 11.885 21.904C13.662 21.904 14.844 20.635 14.844 18.828L14.844 14.346C14.844 13.887 14.941 13.779 15.225 13.711Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFMusicNoteList: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFMusicNoteList",
            defaultWidth = 24.dp,
            defaultHeight = 23.863.dp,
            viewportWidth = 25.723f,
            viewportHeight = 25.576f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0.742 15.566L12.168 15.566C12.588 15.566 12.91 15.244 12.91 14.824C12.91 14.424 12.578 14.092 12.168 14.092L0.742 14.092C0.332 14.092 0 14.424 0 14.824C0 15.244 0.322 15.566 0.742 15.566Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M0.742 11.143L12.168 11.143C12.588 11.143 12.91 10.811 12.91 10.4C12.91 10 12.578 9.678 12.168 9.678L0.742 9.678C0.332 9.678 0 10 0 10.4C0 10.811 0.322 11.143 0.742 11.143Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M0.742 6.729L12.168 6.729C12.578 6.729 12.91 6.396 12.91 5.986C12.91 5.586 12.578 5.254 12.168 5.254L0.742 5.254C0.332 5.254 0 5.586 0 5.986C0 6.396 0.332 6.729 0.742 6.729Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M25.361 6.221L25.361 1.563C25.361 0.938 24.854 0.527 24.248 0.654L17.94 2.031C17.197 2.188 16.797 2.598 16.797 3.252L16.826 17.139C16.875 17.793 16.563 18.232 15.977 18.35L13.984 18.77C11.514 19.277 10.352 20.518 10.352 22.393C10.352 24.268 11.787 25.576 13.828 25.576C15.654 25.576 18.359 24.248 18.359 20.645L18.359 9.238C18.359 8.535 18.506 8.369 19.141 8.223L24.727 7.002C25.117 6.914 25.361 6.621 25.361 6.221Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFMusicNoteSlash: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFMusicNoteSlash",
            defaultWidth = 21.856.dp,
            defaultHeight = 24.dp,
            viewportWidth = 23.845f,
            viewportHeight = 26.184f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.25 18.804L12.25 20.948C12.25 24.552 9.545 25.88 7.719 25.88C5.677 25.88 4.232 24.572 4.232 22.697C4.232 20.822 5.394 19.581 7.865 19.073L9.867 18.654C10.443 18.536 10.765 18.097 10.717 17.443L10.716 17.271ZM19.252 1.866L19.252 6.525C19.252 6.925 19.008 7.218 18.607 7.306L13.031 8.527C12.396 8.673 12.25 8.839 12.25 9.542L12.25 12.042L10.702 10.494L10.687 3.556C10.687 2.902 11.088 2.491 11.83 2.335L18.138 0.958C18.744 0.831 19.252 1.241 19.252 1.866Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M20.033 24.376C20.355 24.698 20.892 24.708 21.215 24.376C21.537 24.044 21.537 23.527 21.215 23.195L2.972 4.972C2.65 4.65 2.123 4.64 1.791 4.972C1.469 5.284 1.469 5.831 1.791 6.154Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPaintbrushPointed: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPaintbrushPointed",
            defaultWidth = 24.dp,
            defaultHeight = 22.164.dp,
            viewportWidth = 27.666f,
            viewportHeight = 25.549f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0.41 22.75C2.744 25.797 7.637 26.471 10.508 24.205C12.92 22.321 13.438 19.381 11.475 16.93C9.717 14.674 7.1 14.157 5.137 15.709C3.311 17.155 3.945 19.118 2.891 19.957C2.031 20.621 1.094 20.241 0.43 20.787C-0.058 21.188 -0.215 21.94 0.41 22.75ZM2.539 22.506C2.315 22.252 2.334 22.008 2.481 21.871C2.705 21.657 3.467 21.705 4.053 21.119C5.244 19.938 4.824 18.229 6.172 17.135C7.354 16.139 9.072 16.471 10.215 17.868C11.582 19.518 11.162 21.53 9.512 22.877C7.588 24.489 4.356 24.459 2.539 22.506ZM12.344 19.655C13.691 19.528 14.785 18.893 16.055 17.623C20.01 13.658 26.319 4.537 26.865 3.756C28.34 1.666 25.811 -0.843 23.721 0.612C22.949 1.159 13.809 7.438 9.854 11.422C8.604 12.682 7.969 13.766 7.822 15.094L9.531 15.543C9.541 14.596 10.039 13.668 11.074 12.643C15.039 8.727 23.945 2.565 24.551 2.116C25.127 1.696 25.772 2.33 25.352 2.936C24.971 3.493 18.691 12.535 14.824 16.403C13.75 17.477 12.949 17.868 12.051 17.936ZM14.756 16.715L16.153 16.373C15.957 13.971 13.545 11.539 11.191 11.325L10.742 12.721C12.451 12.741 14.707 14.996 14.756 16.715Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPaperplane: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPaperplane",
            defaultWidth = 24.dp,
            defaultHeight = 23.84.dp,
            viewportWidth = 27.754f,
            viewportHeight = 27.568f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M15.625 27.568C16.455 27.568 17.041 26.885 17.461 25.771L25.801 3.984C25.996 3.477 26.104 3.027 26.104 2.656C26.104 1.914 25.654 1.455 24.912 1.455C24.531 1.455 24.092 1.572 23.584 1.768L1.699 10.137C0.713 10.518 0 11.104 0 11.943C0 12.969 0.762 13.34 1.914 13.691L11.162 16.396L13.857 25.566C14.209 26.758 14.58 27.568 15.625 27.568ZM11.65 14.756L2.715 12.07C2.402 11.973 2.334 11.904 2.334 11.797C2.334 11.68 2.402 11.582 2.656 11.494L20.771 4.619C21.631 4.287 22.461 3.867 23.232 3.516C22.529 4.082 21.592 4.814 21.025 5.381ZM15.781 25.254C15.664 25.254 15.596 25.156 15.498 24.854L12.803 15.918L22.188 6.533C22.744 5.977 23.496 5.029 24.063 4.316C23.711 5.088 23.281 5.928 22.949 6.787L16.074 24.902C15.977 25.166 15.898 25.254 15.781 25.254Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPause: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPause",
            defaultWidth = 12.245.dp,
            defaultHeight = 24.dp,
            viewportWidth = 10.488f,
            viewportHeight = 20.557f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0.918 20.537C1.416 20.537 1.826 20.146 1.826 19.648L1.826 0.898C1.826 0.391 1.416 0 0.918 0C0.41 0 0 0.391 0 0.898L0 19.648C0 20.146 0.41 20.537 0.918 20.537ZM9.219 20.537C9.717 20.537 10.127 20.146 10.127 19.648L10.127 0.898C10.127 0.391 9.717 0 9.219 0C8.711 0 8.301 0.391 8.301 0.898L8.301 19.648C8.301 20.146 8.711 20.537 9.219 20.537Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPencil: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPencil",
            defaultWidth = 24.dp,
            defaultHeight = 23.514.dp,
            viewportWidth = 20.395f,
            viewportHeight = 19.982f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M3.249 18.805L17.331 4.742L15.329 2.73L1.247 16.793L0.027 19.488C-0.091 19.762 0.202 20.074 0.476 19.957ZM18.376 3.726L19.558 2.555C20.163 1.949 20.192 1.314 19.655 0.777L19.304 0.426C18.777 -0.102 18.132 -0.053 17.536 0.533L16.345 1.705Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPencilTip: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPencilTip",
            defaultWidth = 16.306.dp,
            defaultHeight = 24.dp,
            viewportWidth = 16.09f,
            viewportHeight = 23.682f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0.867 23.682C1.375 23.682 1.619 23.408 1.707 22.969L4.275 10.146L3.192 11.035L12.537 11.035L11.453 10.146L14.022 22.969C14.109 23.408 14.354 23.682 14.861 23.682C15.584 23.682 15.828 23.174 15.711 22.598L13.27 10.449C13.133 9.736 12.547 9.248 11.844 9.248L3.885 9.248C3.192 9.248 2.606 9.736 2.469 10.449L0.027 22.598C-0.09 23.193 0.164 23.682 0.867 23.682ZM3.797 10.059L11.922 10.059L8.826 0.732C8.67 0.264 8.358 0 7.879 0C7.381 0 7.029 0.264 6.883 0.732Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPerson: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPerson",
            defaultWidth = 23.017.dp,
            defaultHeight = 24.dp,
            viewportWidth = 22.188f,
            viewportHeight = 23.135f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M2.861 23.125L18.965 23.125C20.908 23.125 21.826 22.52 21.826 21.211C21.826 17.92 17.676 13.193 10.908 13.193C4.15 13.193 0 17.92 0 21.211C0 22.52 0.918 23.125 2.861 23.125ZM2.383 21.494C1.904 21.494 1.729 21.367 1.729 21.016C1.729 18.74 5.039 14.834 10.908 14.834C16.787 14.834 20.098 18.74 20.098 21.016C20.098 21.367 19.922 21.494 19.443 21.494ZM10.928 11.533C13.887 11.533 16.27 8.926 16.27 5.693C16.27 2.52 13.887 0 10.928 0C7.979 0 5.576 2.559 5.576 5.713C5.576 8.936 7.969 11.533 10.928 11.533ZM10.928 9.902C8.945 9.902 7.305 8.066 7.305 5.713C7.305 3.428 8.936 1.631 10.928 1.631C12.92 1.631 14.541 3.398 14.541 5.693C14.541 8.047 12.91 9.902 10.928 9.902Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPerson2: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPerson2",
            defaultWidth = 24.dp,
            defaultHeight = 16.707.dp,
            viewportWidth = 37.666f,
            viewportHeight = 26.221f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M16.241 16.292C15.802 16.653 15.405 17.037 15.058 17.44C13.795 16.734 12.282 16.309 10.684 16.309C6.445 16.309 2.803 19.297 2.803 22.578C2.803 22.93 2.969 23.066 3.35 23.066L12.738 23.066C12.78 23.665 12.955 24.209 13.274 24.668L3.584 24.668C1.992 24.668 1.191 24.004 1.191 22.666C1.191 18.604 5.313 14.717 10.684 14.717C12.787 14.717 14.699 15.315 16.241 16.292ZM15.342 8.096C15.342 10.947 13.271 13.223 10.693 13.223C8.125 13.223 6.045 10.957 6.045 8.115C6.045 5.381 8.145 3.105 10.693 3.105C13.271 3.105 15.342 5.342 15.342 8.096ZM7.656 8.115C7.656 10.068 9.033 11.611 10.693 11.611C12.363 11.611 13.74 10.068 13.74 8.096C13.74 6.221 12.383 4.717 10.693 4.717C9.033 4.717 7.656 6.25 7.656 8.115Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M25.215 13.076C28.174 13.076 30.557 10.469 30.557 7.236C30.557 4.063 28.174 1.543 25.215 1.543C22.266 1.543 19.863 4.102 19.863 7.256C19.863 10.479 22.256 13.076 25.215 13.076ZM25.215 11.445C23.232 11.445 21.592 9.609 21.592 7.256C21.592 4.971 23.223 3.174 25.215 3.174C27.207 3.174 28.828 4.941 28.828 7.236C28.828 9.59 27.197 11.445 25.215 11.445ZM17.148 24.668L33.252 24.668C35.195 24.668 36.113 24.063 36.113 22.754C36.113 19.463 31.963 14.736 25.195 14.736C18.438 14.736 14.287 19.463 14.287 22.754C14.287 24.063 15.205 24.668 17.148 24.668ZM16.67 23.037C16.191 23.037 16.016 22.91 16.016 22.559C16.016 20.283 19.326 16.377 25.195 16.377C31.074 16.377 34.385 20.283 34.385 22.559C34.385 22.91 34.209 23.037 33.73 23.037Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPerson2BadgeGearshape: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPerson2BadgeGearshape",
            defaultWidth = 24.dp,
            defaultHeight = 16.512.dp,
            viewportWidth = 50.547f,
            viewportHeight = 34.775f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M22.95 20.57C22.51 20.93 22.114 21.314 21.767 21.718C20.504 21.011 18.991 20.586 17.393 20.586C13.154 20.586 9.512 23.574 9.512 26.855C9.512 27.207 9.678 27.344 10.059 27.344L19.447 27.344C19.489 27.942 19.664 28.486 19.983 28.945L10.293 28.945C8.701 28.945 7.9 28.281 7.9 26.943C7.9 22.881 12.021 18.994 17.393 18.994C19.496 18.994 21.408 19.592 22.95 20.57ZM22.051 12.373C22.051 15.225 19.98 17.5 17.402 17.5C14.834 17.5 12.754 15.234 12.754 12.393C12.754 9.658 14.854 7.383 17.402 7.383C19.98 7.383 22.051 9.619 22.051 12.373ZM14.365 12.393C14.365 14.346 15.742 15.889 17.402 15.889C19.072 15.889 20.449 14.346 20.449 12.373C20.449 10.498 19.092 8.994 17.402 8.994C15.742 8.994 14.365 10.527 14.365 12.393Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M38.074 20.546C37.602 20.88 37.173 21.271 36.796 21.708C35.458 21.068 33.817 20.654 31.904 20.654C26.035 20.654 22.725 24.56 22.725 26.836C22.725 27.188 22.9 27.315 23.379 27.315L34.826 27.315C34.845 27.878 34.933 28.424 35.084 28.945L23.857 28.945C21.914 28.945 20.996 28.34 20.996 27.031C20.996 23.74 25.146 19.014 31.904 19.014C34.32 19.014 36.402 19.616 38.074 20.546ZM37.266 11.514C37.266 14.746 34.883 17.354 31.924 17.354C28.965 17.354 26.572 14.756 26.572 11.533C26.572 8.379 28.975 5.82 31.924 5.82C34.883 5.82 37.266 8.34 37.266 11.514ZM28.301 11.533C28.301 13.887 29.941 15.723 31.924 15.723C33.906 15.723 35.537 13.867 35.537 11.514C35.537 9.219 33.916 7.451 31.924 7.451C29.932 7.451 28.301 9.248 28.301 11.533Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M42.148 33.311L43.203 33.311C43.594 33.311 43.887 33.076 43.984 32.686L44.277 31.465C44.443 31.416 44.648 31.338 44.814 31.25L45.889 31.895C46.221 32.1 46.572 32.1 46.865 31.807L47.598 31.065C47.861 30.781 47.891 30.43 47.676 30.068L47.041 28.994C47.148 28.828 47.188 28.672 47.256 28.496L48.477 28.203C48.867 28.115 49.111 27.813 49.111 27.432L49.111 26.377C49.111 26.006 48.848 25.732 48.477 25.635L47.275 25.332C47.188 25.127 47.109 24.971 47.051 24.824L47.725 23.73C47.92 23.398 47.881 22.998 47.627 22.754L46.865 22.021C46.592 21.738 46.221 21.68 45.908 21.885L44.814 22.559C44.619 22.461 44.443 22.412 44.277 22.344L43.984 21.104C43.887 20.732 43.594 20.479 43.203 20.479L42.148 20.479C41.768 20.479 41.455 20.752 41.377 21.104L41.094 22.324C40.879 22.412 40.703 22.461 40.518 22.559L39.443 21.885C39.15 21.69 38.77 21.738 38.486 22.021L37.764 22.754C37.5 23.018 37.412 23.398 37.617 23.73L38.301 24.824C38.242 24.971 38.164 25.146 38.086 25.332L36.875 25.635C36.504 25.732 36.26 26.016 36.26 26.377L36.26 27.432C36.26 27.813 36.504 28.115 36.875 28.203L38.096 28.496C38.174 28.672 38.242 28.828 38.32 28.994L37.686 30.088C37.48 30.43 37.51 30.801 37.773 31.065L38.486 31.807C38.77 32.1 39.141 32.1 39.463 31.895L40.557 31.25C40.752 31.357 40.928 31.416 41.094 31.465L41.377 32.686C41.455 33.057 41.768 33.311 42.148 33.311ZM42.676 28.975C41.543 28.975 40.605 28.047 40.605 26.904C40.605 25.771 41.543 24.834 42.676 24.834C43.809 24.834 44.746 25.771 44.746 26.904C44.746 28.047 43.809 28.975 42.676 28.975Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPersonBadgeShieldCheckmark: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPersonBadgeShieldCheckmark",
            defaultWidth = 23.136.dp,
            defaultHeight = 24.dp,
            viewportWidth = 33.506f,
            viewportHeight = 34.757f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M22.232 20.274L21.729 20.459C21.196 20.656 20.785 20.941 20.482 21.292C19.344 20.89 18.034 20.645 16.563 20.645C10.693 20.645 7.383 24.551 7.383 26.826C7.383 27.178 7.559 27.305 8.037 27.305L19.785 27.305L19.785 27.901C19.785 28.271 19.81 28.615 19.861 28.936L8.516 28.936C6.572 28.936 5.654 28.33 5.654 27.022C5.654 23.731 9.805 19.004 16.563 19.004C18.743 19.004 20.651 19.495 22.232 20.274ZM21.924 11.504C21.924 14.737 19.541 17.344 16.582 17.344C13.623 17.344 11.231 14.746 11.231 11.524C11.231 8.369 13.633 5.811 16.582 5.811C19.541 5.811 21.924 8.33 21.924 11.504ZM12.959 11.524C12.959 13.877 14.6 15.713 16.582 15.713C18.565 15.713 20.195 13.858 20.195 11.504C20.195 9.209 18.574 7.442 16.582 7.442C14.59 7.442 12.959 9.239 12.959 11.524Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M27.236 20.547C28.037 20.85 30.117 21.592 30.957 21.924C31.69 22.217 31.953 22.657 31.953 23.389L31.953 27.93C31.953 30.244 30.625 31.084 27.197 33.086C26.836 33.301 26.367 33.252 26.084 33.086C22.666 31.094 21.338 30.244 21.338 27.93L21.338 23.389C21.338 22.657 21.602 22.217 22.334 21.924C23.164 21.592 25.244 20.86 25.977 20.586C26.406 20.41 26.855 20.42 27.236 20.547ZM28.926 24.092L25.85 28.34L24.287 26.651C24.16 26.524 23.975 26.397 23.721 26.397C23.32 26.397 23.008 26.709 23.008 27.119C23.008 27.285 23.066 27.5 23.203 27.647L25.303 29.951C25.459 30.118 25.684 30.205 25.879 30.205C26.143 30.205 26.357 30.098 26.484 29.932L30.098 24.922C30.195 24.776 30.254 24.619 30.254 24.483C30.254 24.082 29.922 23.77 29.531 23.77C29.268 23.77 29.063 23.897 28.926 24.092Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPersonCropCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPersonCropCircle",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623ZM21.299 20.967L21.27 20.85C20.596 19.033 17.295 16.963 12.715 16.963C8.154 16.963 4.854 19.023 4.16 20.83L4.131 20.967C6.387 23.223 10.068 24.57 12.725 24.57C15.381 24.57 19.004 23.252 21.299 20.967ZM12.715 14.814C15.137 14.834 17.021 12.764 17.021 10.068C17.021 7.529 15.117 5.42 12.715 5.42C10.313 5.42 8.398 7.529 8.408 10.068C8.418 12.764 10.293 14.795 12.715 14.814Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPersonCropCircleBadgePlus: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPersonCropCircleBadgePlus",
            defaultWidth = 24.dp,
            defaultHeight = 18.032.dp,
            viewportWidth = 38.408f,
            viewportHeight = 28.857f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M31.748 14.424C31.748 21.445 26.045 27.139 19.023 27.139C17.186 27.139 15.44 26.749 13.867 26.039C15.034 24.667 15.742 22.898 15.742 20.986C15.742 20.337 15.662 19.706 15.503 19.105C16.553 18.826 17.738 18.662 19.023 18.662C22.921 18.662 25.892 20.162 27.1 21.728C28.858 19.804 29.922 17.24 29.922 14.424C29.922 8.398 25.049 3.525 19.023 3.525C13.436 3.525 8.839 7.716 8.208 13.132C8.098 13.118 7.985 13.115 7.871 13.115C7.357 13.115 6.854 13.166 6.367 13.265C6.947 6.785 12.393 1.699 19.023 1.699C26.045 1.699 31.748 7.402 31.748 14.424ZM23.33 11.768C23.33 14.463 21.445 16.533 19.023 16.514C16.602 16.494 14.727 14.463 14.717 11.768C14.707 9.229 16.621 7.119 19.023 7.119C21.426 7.119 23.33 9.229 23.33 11.768Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M14.189 20.986C14.189 24.443 11.299 27.305 7.871 27.305C4.414 27.305 1.553 24.463 1.553 20.986C1.553 17.529 4.414 14.668 7.871 14.668C11.338 14.668 14.189 17.52 14.189 20.986ZM7.158 17.715L7.158 20.273L4.59 20.273C4.18 20.273 3.887 20.547 3.887 20.986C3.887 21.416 4.18 21.699 4.59 21.699L7.158 21.699L7.158 24.268C7.158 24.688 7.432 24.971 7.871 24.971C8.301 24.971 8.584 24.688 8.584 24.268L8.584 21.699L11.143 21.699C11.563 21.699 11.856 21.416 11.856 20.986C11.856 20.547 11.563 20.273 11.143 20.273L8.584 20.273L8.584 17.715C8.584 17.295 8.301 17.002 7.871 17.002C7.432 17.002 7.158 17.295 7.158 17.715Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPersonCropCircleFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPersonCropCircleFill",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M25.44 12.725C25.44 19.727 19.727 25.44 12.715 25.44C5.713 25.44 0 19.727 0 12.725C0 5.713 5.713 0 12.715 0C19.727 0 25.44 5.713 25.44 12.725ZM4.824 20.479C6.738 22.52 9.668 23.809 12.715 23.809C15.752 23.809 18.691 22.52 20.605 20.479C19.219 18.281 16.152 16.973 12.715 16.973C9.248 16.973 6.191 18.301 4.824 20.479ZM8.408 10.078C8.408 12.783 10.293 14.814 12.715 14.834C15.137 14.854 17.021 12.783 17.021 10.078C17.021 7.539 15.117 5.43 12.715 5.43C10.313 5.43 8.389 7.539 8.408 10.078Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPhoto: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPhoto",
            defaultWidth = 24.dp,
            defaultHeight = 18.397.dp,
            viewportWidth = 29.951f,
            viewportHeight = 22.959f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M3.682 22.168L25.244 22.168C27.461 22.168 28.496 20.928 28.506 18.75L20.908 11.67C20.332 11.133 19.688 10.869 18.975 10.869C18.262 10.869 17.646 11.123 17.06 11.65L11.338 16.758L8.984 14.609C8.447 14.131 7.891 13.877 7.275 13.877C6.689 13.877 6.162 14.111 5.654 14.59L0.879 18.945C1.006 21.133 1.846 22.168 3.682 22.168ZM3.799 22.959L25.781 22.959C28.31 22.959 29.59 21.68 29.59 19.199L29.59 3.77C29.59 1.279 28.31 0 25.781 0L3.799 0C1.279 0 0 1.27 0 3.77L0 19.199C0 21.699 1.279 22.959 3.799 22.959ZM3.838 21.23C2.471 21.23 1.729 20.508 1.729 19.102L1.729 3.857C1.729 2.461 2.471 1.729 3.838 1.729L25.752 1.729C27.09 1.729 27.852 2.461 27.852 3.857L27.852 19.102C27.852 20.508 27.09 21.23 25.752 21.23Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M9.307 11.641C10.938 11.641 12.266 10.313 12.266 8.672C12.266 7.041 10.938 5.693 9.307 5.693C7.666 5.693 6.338 7.041 6.338 8.672C6.338 10.313 7.666 11.641 9.307 11.641Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPin: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPin",
            defaultWidth = 15.59.dp,
            defaultHeight = 24.dp,
            viewportWidth = 19.443f,
            viewportHeight = 29.932f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M9.541 29.932C9.824 29.932 10.518 28.486 10.518 26.787L10.518 19.541L8.564 19.541L8.564 26.787C8.564 28.486 9.268 29.932 9.541 29.932ZM1.719 20.41L17.373 20.41C18.418 20.41 19.082 19.766 19.082 18.799C19.082 15.107 15.059 11.475 9.541 11.475C4.033 11.475 0 15.107 0 18.799C0 19.766 0.674 20.41 1.719 20.41ZM2.109 18.779C1.816 18.779 1.67 18.613 1.709 18.271C1.924 15.771 5 13.057 9.541 13.057C14.092 13.057 17.158 15.771 17.373 18.271C17.412 18.613 17.266 18.779 16.973 18.779ZM1.699 2.119C1.699 2.461 1.846 2.852 2.139 3.252C2.783 4.131 4.316 5.313 5.811 6.289L5.361 12.881L7.08 12.881L7.529 5.527C7.549 5.352 7.52 5.293 7.412 5.234C5.605 4.297 4.023 3.018 3.945 2.686C3.867 2.52 3.965 2.412 4.121 2.412L14.961 2.412C15.117 2.412 15.215 2.52 15.137 2.686C15.059 3.018 13.477 4.297 11.67 5.234C11.563 5.293 11.533 5.352 11.553 5.527L12.012 12.881L13.731 12.881L13.271 6.289C14.766 5.313 16.299 4.131 16.943 3.252C17.246 2.852 17.383 2.461 17.383 2.119C17.383 1.406 16.846 0.879 16.016 0.879L3.076 0.879C2.246 0.879 1.699 1.406 1.699 2.119Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPlay: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPlay",
            defaultWidth = 23.798.dp,
            defaultHeight = 24.dp,
            viewportWidth = 20.693f,
            viewportHeight = 20.869f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M2.256 19.17C2.256 20.322 2.93 20.859 3.721 20.859C4.063 20.859 4.424 20.752 4.766 20.557L19.453 11.924C20.361 11.396 20.693 11.025 20.693 10.43C20.693 9.824 20.361 9.453 19.453 8.926L4.766 0.293C4.424 0.098 4.063 0 3.721 0C2.93 0 2.256 0.527 2.256 1.68ZM3.994 18.477L3.994 2.373C3.994 2.1 4.219 1.992 4.453 2.129L18.213 10.195C18.32 10.254 18.369 10.342 18.369 10.43C18.369 10.508 18.32 10.596 18.213 10.654L4.453 18.73C4.219 18.867 3.994 18.75 3.994 18.477Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPlayCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPlayCircle",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M10.332 17.646L17.52 13.379C18.027 13.076 18.018 12.393 17.52 12.09L10.332 7.803C9.824 7.5 9.15 7.744 9.15 8.311L9.15 17.148C9.15 17.715 9.785 17.979 10.332 17.646Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPlus: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPlus",
            defaultWidth = 24.dp,
            defaultHeight = 23.608.dp,
            viewportWidth = 20.918f,
            viewportHeight = 20.576f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M11.231 19.6L11.231 0.957C11.231 0.439 10.801 0 10.273 0C9.756 0 9.326 0.439 9.326 0.957L9.326 19.6C9.326 20.117 9.756 20.557 10.273 20.557C10.801 20.557 11.231 20.117 11.231 19.6ZM0.957 11.231L19.6 11.231C20.117 11.231 20.557 10.801 20.557 10.283C20.557 9.756 20.117 9.326 19.6 9.326L0.957 9.326C0.439 9.326 0 9.756 0 10.283C0 10.801 0.439 11.231 0.957 11.231Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFPuzzlepieceExtension: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFPuzzlepieceExtension",
            defaultWidth = 24.dp,
            defaultHeight = 18.529.dp,
            viewportWidth = 31.23f,
            viewportHeight = 24.111f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0.605 20.498C0.605 22.803 1.885 24.063 4.229 24.063L19.932 24.063C22.275 24.063 23.555 22.803 23.555 20.498L23.555 15.83C23.555 15.596 23.73 15.469 23.984 15.644C24.766 16.201 25.664 16.69 26.855 16.69C29.219 16.69 31.23 14.844 31.23 12.119C31.23 9.395 29.219 7.549 26.855 7.549C25.664 7.549 24.766 8.037 23.984 8.584C23.73 8.77 23.555 8.643 23.555 8.408L23.555 3.564C23.555 1.26 22.275 0 19.932 0L4.229 0C1.885 0 0.605 1.26 0.605 3.564L0.605 9.209C0.605 10.176 1.23 10.732 2.041 10.732C2.48 10.732 2.92 10.557 3.379 10.146C4.023 9.57 4.727 9.199 5.557 9.199C7.1 9.199 8.33 10.332 8.33 12.051C8.33 13.76 7.1 14.902 5.557 14.902C4.727 14.902 4.023 14.531 3.379 13.955C2.92 13.545 2.48 13.359 2.041 13.359C1.23 13.359 0.605 13.926 0.605 14.883ZM2.344 20.42L2.344 15.869C2.344 15.322 2.637 15.488 2.9 15.664C3.662 16.162 4.492 16.621 5.635 16.621C7.998 16.621 10.01 14.775 10.01 12.051C10.01 9.326 7.998 7.48 5.635 7.48C4.492 7.48 3.662 7.93 2.9 8.428C2.637 8.604 2.344 8.77 2.344 8.223L2.344 3.643C2.344 2.432 3.066 1.738 4.268 1.738L19.902 1.738C21.094 1.738 21.826 2.432 21.826 3.643L21.826 9.219C21.826 10.186 22.451 10.811 23.262 10.811C23.691 10.811 24.141 10.625 24.59 10.215C25.244 9.639 25.938 9.268 26.777 9.268C28.32 9.268 29.551 10.4 29.551 12.119C29.551 13.838 28.32 14.971 26.777 14.971C25.938 14.971 25.244 14.6 24.59 14.023C24.141 13.613 23.691 13.428 23.262 13.428C22.451 13.428 21.826 14.053 21.826 15.019L21.826 20.42C21.826 21.631 21.094 22.324 19.902 22.324L4.268 22.324C3.066 22.324 2.344 21.631 2.344 20.42Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFRecordCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFRecordCircle",
            defaultWidth = 24.dp,
            defaultHeight = 23.682.dp,
            viewportWidth = 25.801f,
            viewportHeight = 25.459f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 25.44C19.736 25.44 25.44 19.746 25.44 12.725C25.44 5.703 19.736 0 12.715 0C5.693 0 0 5.703 0 12.725C0 19.746 5.693 25.44 12.715 25.44ZM12.715 23.623C6.689 23.623 1.816 18.75 1.816 12.725C1.816 6.699 6.689 1.826 12.715 1.826C18.74 1.826 23.613 6.699 23.613 12.725C23.613 18.75 18.74 23.623 12.715 23.623Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M12.705 17.588C15.41 17.588 17.598 15.391 17.598 12.695C17.598 9.99 15.41 7.803 12.705 7.803C10.01 7.803 7.813 9.99 7.813 12.695C7.813 15.391 10.01 17.588 12.705 17.588Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFRectanglePortraitAndArrowRight: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFRectanglePortraitAndArrowRight",
            defaultWidth = 24.dp,
            defaultHeight = 19.864.dp,
            viewportWidth = 32.529f,
            viewportHeight = 26.924f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M22.617 5.215L22.617 10.4L20.889 10.4L20.889 5.205C20.889 2.988 19.639 1.738 17.422 1.738L6.855 1.738C4.629 1.738 3.389 2.988 3.389 5.205L3.389 21.719C3.389 23.945 4.629 25.195 6.855 25.195L17.422 25.195C19.639 25.195 20.889 23.945 20.889 21.719L20.889 16.514L22.617 16.514L22.617 21.719C22.617 25.068 20.762 26.924 17.422 26.924L6.865 26.924C3.516 26.924 1.65 25.068 1.65 21.719L1.65 5.215C1.65 1.865 3.516 0.01 6.865 0.01L17.422 0.01C20.762 0.01 22.617 1.865 22.617 5.215Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M12.334 13.457C12.334 13.916 12.715 14.307 13.164 14.307L26.279 14.307L29.395 14.18C29.795 14.16 30.127 13.848 30.127 13.457C30.127 13.057 29.795 12.744 29.395 12.725L26.279 12.598L13.164 12.598C12.715 12.598 12.334 12.988 12.334 13.457ZM24.834 9.17C24.834 9.375 24.922 9.609 25.098 9.766L27.324 11.885L28.975 13.457L27.324 15.01L25.098 17.139C24.922 17.295 24.834 17.52 24.834 17.725C24.834 18.164 25.156 18.506 25.596 18.506C25.82 18.506 25.996 18.418 26.162 18.252L30.225 14.072C30.44 13.857 30.508 13.672 30.508 13.457C30.508 13.232 30.44 13.047 30.225 12.832L26.162 8.652C25.996 8.486 25.82 8.389 25.596 8.389C25.156 8.389 24.834 8.721 24.834 9.17Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFRectangleSlash: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFRectangleSlash",
            defaultWidth = 24.dp,
            defaultHeight = 23.767.dp,
            viewportWidth = 29.951f,
            viewportHeight = 29.661f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M2.398 5.514C1.965 5.867 1.738 6.436 1.738 7.208L1.738 22.452C1.738 23.859 2.48 24.581 3.838 24.581L21.481 24.581L23.211 26.31L3.809 26.31C1.289 26.31 0 25.05 0 22.55L0 7.12C0 5.797 0.361 4.819 1.078 4.194ZM29.59 7.12L29.59 22.55C29.59 23.844 29.244 24.811 28.551 25.437L27.228 24.115C27.64 23.762 27.861 23.205 27.861 22.452L27.861 7.208C27.861 5.812 27.09 5.079 25.752 5.079L8.185 5.079L6.456 3.351L25.791 3.351C28.32 3.351 29.59 4.63 29.59 7.12Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M26.875 28.048C27.207 28.38 27.734 28.38 28.057 28.048C28.379 27.716 28.379 27.198 28.057 26.876L2.793 1.622C2.471 1.3 1.943 1.29 1.611 1.622C1.289 1.935 1.289 2.482 1.611 2.804Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFServerRack: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFServerRack",
            defaultWidth = 24.dp,
            defaultHeight = 18.397.dp,
            viewportWidth = 29.951f,
            viewportHeight = 22.959f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M23.359 6.045C24.199 6.025 24.902 5.322 24.902 4.492C24.902 3.633 24.199 2.92 23.359 2.92C22.52 2.92 21.797 3.633 21.797 4.492C21.797 5.322 22.52 6.055 23.359 6.045ZM23.359 13.027C24.199 13.008 24.902 12.305 24.902 11.465C24.902 10.615 24.199 9.893 23.359 9.893C22.52 9.893 21.797 10.615 21.797 11.465C21.797 12.305 22.52 13.037 23.359 13.027ZM23.359 20C24.199 19.99 24.902 19.287 24.902 18.447C24.902 17.598 24.199 16.875 23.359 16.875C22.52 16.875 21.797 17.598 21.797 18.447C21.797 19.287 22.52 20.02 23.359 20ZM28.662 8.789L28.662 7.158L0.986 7.158L0.986 8.789ZM28.662 15.83L28.662 14.199L0.986 14.199L0.986 15.83ZM3.799 22.959L25.781 22.959C28.31 22.959 29.59 21.68 29.59 19.199L29.59 3.77C29.59 1.279 28.31 0 25.781 0L3.799 0C1.279 0 0 1.27 0 3.77L0 19.199C0 21.699 1.279 22.959 3.799 22.959ZM3.838 21.23C2.471 21.23 1.729 20.508 1.729 19.102L1.729 3.857C1.729 2.461 2.471 1.729 3.838 1.729L25.752 1.729C27.09 1.729 27.852 2.461 27.852 3.857L27.852 19.102C27.852 20.508 27.09 21.23 25.752 21.23Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFShuffle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFShuffle",
            defaultWidth = 24.dp,
            defaultHeight = 18.798.dp,
            viewportWidth = 28.565f,
            viewportHeight = 22.373f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M21.865 0.732L21.865 8.584C21.865 9.033 22.129 9.287 22.598 9.287C22.813 9.287 23.008 9.219 23.193 9.072L27.9 5.234C28.301 4.922 28.301 4.414 27.9 4.082L23.193 0.244C23.008 0.098 22.813 0.029 22.598 0.029C22.129 0.029 21.865 0.283 21.865 0.732ZM0 17.559C0 18.115 0.41 18.486 1.016 18.486L3.867 18.486C5.889 18.486 7.051 17.92 8.525 16.201L15.986 7.461C17.1 6.162 18.008 5.684 19.385 5.684L23.73 5.684C24.238 5.684 24.658 5.273 24.658 4.756C24.658 4.248 24.238 3.828 23.73 3.828L19.355 3.828C17.324 3.828 16.152 4.404 14.688 6.123L7.236 14.854C6.123 16.162 5.234 16.631 3.936 16.631L1.016 16.631C0.42 16.631 0 17.021 0 17.559ZM21.865 21.67C21.865 22.119 22.129 22.373 22.598 22.373C22.813 22.373 23.008 22.305 23.193 22.158L27.9 18.32C28.301 17.988 28.301 17.48 27.9 17.168L23.193 13.33C23.008 13.184 22.813 13.115 22.598 13.115C22.129 13.115 21.865 13.369 21.865 13.818ZM0 4.844C0 5.381 0.42 5.771 1.016 5.771L3.936 5.771C5.234 5.771 6.123 6.24 7.236 7.549L14.688 16.279C16.152 17.998 17.324 18.574 19.355 18.574L23.73 18.574C24.238 18.574 24.658 18.154 24.658 17.646C24.658 17.129 24.238 16.719 23.73 16.719L19.385 16.719C18.008 16.719 17.1 16.24 15.986 14.941L8.525 6.201C7.051 4.492 5.889 3.916 3.867 3.916L1.016 3.916C0.41 3.916 0 4.287 0 4.844Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFSliderHorizontal3: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFSliderHorizontal3",
            defaultWidth = 24.dp,
            defaultHeight = 20.044.dp,
            viewportWidth = 25.479f,
            viewportHeight = 21.279f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M14.307 18.369C14.307 18.668 14.352 18.957 14.437 19.229L0.869 19.229C0.381 19.229 0 18.848 0 18.369C0 17.881 0.381 17.5 0.869 17.5L14.442 17.5C14.354 17.775 14.307 18.067 14.307 18.369ZM25.117 18.369C25.117 18.848 24.736 19.229 24.287 19.229L19.987 19.229C20.072 18.957 20.117 18.668 20.117 18.369C20.117 18.067 20.07 17.775 19.982 17.5L24.287 17.5C24.736 17.5 25.117 17.881 25.117 18.369Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M20.117 18.369C20.117 19.971 18.809 21.279 17.207 21.279C15.615 21.279 14.307 19.971 14.307 18.369C14.307 16.777 15.615 15.469 17.207 15.469C18.809 15.469 20.117 16.777 20.117 18.369ZM15.693 18.369C15.693 19.219 16.357 19.893 17.207 19.893C18.066 19.893 18.73 19.219 18.73 18.369C18.73 17.51 18.066 16.846 17.207 16.846C16.357 16.846 15.693 17.51 15.693 18.369Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M5.254 10.674C5.254 10.973 5.3 11.262 5.384 11.533L0.869 11.533C0.381 11.533 0 11.152 0 10.664C0 10.186 0.381 9.805 0.869 9.805L5.387 9.805C5.301 10.079 5.254 10.371 5.254 10.674ZM25.117 10.664C25.117 11.152 24.736 11.533 24.287 11.533L10.934 11.533C11.019 11.262 11.064 10.973 11.064 10.674C11.064 10.371 11.018 10.079 10.931 9.805L24.287 9.805C24.736 9.805 25.117 10.186 25.117 10.664Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M11.064 10.674C11.064 12.275 9.756 13.574 8.154 13.574C6.563 13.574 5.254 12.275 5.254 10.674C5.254 9.072 6.563 7.764 8.154 7.764C9.756 7.764 11.064 9.072 11.064 10.674ZM6.641 10.664C6.641 11.514 7.305 12.197 8.154 12.197C9.014 12.197 9.678 11.514 9.678 10.664C9.678 9.805 9.014 9.141 8.154 9.141C7.305 9.141 6.641 9.805 6.641 10.664Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M14.307 2.949C14.307 3.255 14.354 3.551 14.444 3.828L0.869 3.828C0.381 3.828 0 3.447 0 2.969C0 2.48 0.381 2.1 0.869 2.1L14.436 2.1C14.352 2.369 14.307 2.654 14.307 2.949ZM25.117 2.969C25.117 3.447 24.736 3.828 24.287 3.828L19.98 3.828C20.069 3.551 20.117 3.255 20.117 2.949C20.117 2.654 20.072 2.369 19.988 2.1L24.287 2.1C24.736 2.1 25.117 2.48 25.117 2.969Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M17.207 5.859C18.809 5.859 20.117 4.551 20.117 2.949C20.117 1.357 18.809 0.049 17.207 0.049C15.615 0.049 14.307 1.357 14.307 2.949C14.307 4.551 15.615 5.859 17.207 5.859ZM17.207 4.473C16.357 4.473 15.693 3.799 15.693 2.949C15.693 2.09 16.357 1.426 17.207 1.426C18.066 1.426 18.73 2.09 18.73 2.949C18.73 3.799 18.066 4.473 17.207 4.473Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFSparkles: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFSparkles",
            defaultWidth = 18.187.dp,
            defaultHeight = 24.dp,
            viewportWidth = 23.496f,
            viewportHeight = 31.006f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M10.869 6.074C11.025 6.074 11.104 5.977 11.133 5.83C11.475 3.828 11.445 3.662 13.672 3.291C13.818 3.271 13.906 3.184 13.906 3.037C13.906 2.891 13.818 2.793 13.672 2.773C11.445 2.402 11.475 2.236 11.133 0.234C11.104 0.088 11.025 0 10.869 0C10.713 0 10.635 0.088 10.606 0.234C10.264 2.236 10.293 2.402 8.066 2.773C7.92 2.793 7.832 2.891 7.832 3.037C7.832 3.184 7.92 3.271 8.066 3.291C10.293 3.662 10.264 3.828 10.606 5.83C10.635 5.977 10.713 6.074 10.869 6.074Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M4.727 14.678C4.922 14.678 5.068 14.541 5.098 14.346C5.566 10.967 5.645 10.996 9.121 10.332C9.307 10.293 9.453 10.166 9.453 9.961C9.453 9.756 9.307 9.619 9.121 9.59C5.645 9.063 5.557 8.994 5.098 5.586C5.068 5.381 4.922 5.244 4.727 5.244C4.531 5.244 4.385 5.381 4.355 5.596C3.916 8.965 3.789 8.926 0.332 9.59C0.146 9.629 0 9.756 0 9.961C0 10.176 0.146 10.293 0.371 10.332C3.809 10.908 3.916 10.957 4.355 14.326C4.385 14.541 4.531 14.678 4.727 14.678Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M13.271 28.682C13.574 28.682 13.799 28.477 13.838 28.164C14.697 21.065 15.615 20.127 22.598 19.395C22.92 19.365 23.135 19.141 23.135 18.838C23.135 18.535 22.92 18.301 22.598 18.271C15.615 17.539 14.697 16.602 13.838 9.502C13.799 9.199 13.574 8.984 13.271 8.984C12.969 8.984 12.754 9.199 12.705 9.502C11.846 16.602 10.928 17.539 3.945 18.271C3.623 18.301 3.408 18.535 3.408 18.838C3.408 19.141 3.623 19.365 3.945 19.395C10.908 20.293 11.787 21.074 12.705 28.164C12.754 28.477 12.969 28.682 13.271 28.682Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFSpeakerSlash: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFSpeakerSlash",
            defaultWidth = 22.086.dp,
            defaultHeight = 24.dp,
            viewportWidth = 25.581f,
            viewportHeight = 27.798f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M5.597 10.924C5.554 11.029 5.535 11.159 5.535 11.316L5.535 16.541C5.535 17.058 5.75 17.283 6.267 17.283L10.281 17.283C10.623 17.283 10.877 17.351 11.17 17.615L16.707 22.586C16.795 22.673 16.873 22.703 16.941 22.703C17.039 22.703 17.117 22.634 17.117 22.507L17.117 22.434L18.719 24.034C18.547 24.534 18.094 24.871 17.517 24.871C16.97 24.871 16.541 24.626 16.023 24.158L10.232 18.992C10.134 18.904 10.017 18.855 9.89 18.855L6.199 18.855C4.626 18.855 3.855 18.083 3.855 16.414L3.855 11.453C3.855 10.68 4.022 10.094 4.361 9.69ZM18.796 4.285L18.796 17.911L17.117 16.232L17.117 5.281C17.117 5.164 17.039 5.085 16.941 5.085C16.843 5.085 16.775 5.144 16.697 5.212L11.17 10.252C11.163 10.257 11.157 10.263 11.15 10.268L9.873 8.992L9.89 8.992C10.017 8.992 10.134 8.962 10.232 8.875L16.023 3.699C16.589 3.201 16.951 2.927 17.498 2.927C18.259 2.927 18.796 3.543 18.796 4.285Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M22.8 26.189C23.123 26.521 23.66 26.521 23.982 26.189C24.304 25.857 24.304 25.339 23.982 25.017L2.791 3.835C2.468 3.513 1.931 3.503 1.599 3.835C1.287 4.148 1.287 4.695 1.599 5.007Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFSpeakerWave2: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFSpeakerWave2",
            defaultWidth = 24.dp,
            defaultHeight = 18.777.dp,
            viewportWidth = 28.047f,
            viewportHeight = 21.943f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M23.916 19.58C24.316 19.854 24.815 19.766 25.098 19.355C26.719 17.168 27.685 14.092 27.685 10.967C27.685 7.832 26.729 4.736 25.098 2.578C24.815 2.168 24.316 2.07 23.916 2.344C23.525 2.617 23.457 3.115 23.77 3.564C25.205 5.557 26.016 8.203 26.016 10.967C26.016 13.731 25.185 16.367 23.77 18.369C23.467 18.809 23.525 19.316 23.916 19.58Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M19.404 16.289C19.775 16.543 20.283 16.455 20.566 16.045C21.533 14.775 22.139 12.93 22.139 10.967C22.139 8.994 21.533 7.158 20.566 5.879C20.283 5.469 19.775 5.391 19.404 5.645C18.975 5.947 18.906 6.475 19.238 6.924C20.039 8.018 20.469 9.414 20.469 10.967C20.469 12.51 20.029 13.896 19.238 15.01C18.916 15.459 18.975 15.977 19.404 16.289Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M2.344 15.928L6.035 15.928C6.162 15.928 6.279 15.977 6.377 16.065L12.168 21.23C12.686 21.699 13.115 21.943 13.662 21.943C14.404 21.943 14.941 21.387 14.941 20.645L14.941 1.357C14.941 0.615 14.404 0 13.643 0C13.096 0 12.734 0.273 12.168 0.771L6.377 5.947C6.279 6.035 6.162 6.064 6.035 6.064L2.344 6.064C0.771 6.064 0 6.865 0 8.525L0 13.486C0 15.156 0.771 15.928 2.344 15.928ZM2.412 14.356C1.895 14.356 1.68 14.131 1.68 13.613L1.68 8.389C1.68 7.871 1.895 7.646 2.412 7.646L6.426 7.646C6.768 7.646 7.021 7.588 7.314 7.324L12.842 2.285C12.92 2.217 12.988 2.158 13.086 2.158C13.184 2.158 13.262 2.236 13.262 2.354L13.262 19.58C13.262 19.707 13.184 19.775 13.086 19.775C13.018 19.775 12.939 19.746 12.852 19.658L7.314 14.688C7.021 14.424 6.768 14.356 6.426 14.356Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFSquareAndArrowUp: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFSquareAndArrowUp",
            defaultWidth = 15.769.dp,
            defaultHeight = 24.dp,
            viewportWidth = 22.451f,
            viewportHeight = 34.17f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M22.09 15.098L22.09 24.736C22.09 28.076 20.234 29.941 16.885 29.941L5.205 29.941C1.855 29.941 0 28.076 0 24.736L0 15.098C0 11.758 1.855 9.902 5.205 9.902L7.988 9.902L7.988 11.631L5.195 11.631C2.979 11.631 1.729 12.881 1.729 15.098L1.729 24.746C1.729 26.963 2.979 28.213 5.195 28.213L16.885 28.213C19.111 28.213 20.361 26.963 20.361 24.746L20.361 15.098C20.361 12.881 19.111 11.631 16.885 11.631L14.102 11.631L14.102 9.902L16.885 9.902C20.234 9.902 22.09 11.758 22.09 15.098Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M6.758 7.686C6.963 7.686 7.197 7.598 7.354 7.422L9.482 5.195L11.045 3.555L12.607 5.195L14.727 7.422C14.883 7.598 15.107 7.686 15.313 7.686C15.762 7.686 16.104 7.363 16.104 6.924C16.104 6.699 16.006 6.523 15.85 6.357L11.67 2.295C11.455 2.08 11.26 2.012 11.045 2.012C10.83 2.012 10.635 2.08 10.42 2.295L6.24 6.357C6.074 6.523 5.986 6.699 5.986 6.924C5.986 7.363 6.309 7.686 6.758 7.686ZM11.045 20.185C11.504 20.185 11.904 19.805 11.904 19.355L11.904 6.25L11.777 3.125C11.758 2.725 11.445 2.393 11.045 2.393C10.644 2.393 10.332 2.725 10.313 3.125L10.186 6.25L10.186 19.355C10.186 19.805 10.586 20.185 11.045 20.185Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFSquareGrid2x2: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFSquareGrid2x2",
            defaultWidth = 24.dp,
            defaultHeight = 23.628.dp,
            viewportWidth = 23.32f,
            viewportHeight = 22.959f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M14.795 22.959L20.713 22.959C22.197 22.959 22.959 22.227 22.959 20.674L22.959 14.834C22.959 13.281 22.197 12.549 20.713 12.549L14.795 12.549C13.301 12.549 12.549 13.281 12.549 14.834L12.549 20.674C12.549 22.227 13.301 22.959 14.795 22.959ZM14.824 21.426C14.307 21.426 14.082 21.191 14.082 20.674L14.082 14.844C14.082 14.326 14.307 14.082 14.824 14.082L20.693 14.082C21.191 14.082 21.426 14.326 21.426 14.844L21.426 20.674C21.426 21.191 21.191 21.426 20.693 21.426Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M2.246 22.959L8.164 22.959C9.648 22.959 10.41 22.227 10.41 20.674L10.41 14.834C10.41 13.281 9.648 12.549 8.164 12.549L2.246 12.549C0.762 12.549 0 13.281 0 14.834L0 20.674C0 22.227 0.762 22.959 2.246 22.959ZM2.266 21.426C1.768 21.426 1.533 21.191 1.533 20.674L1.533 14.844C1.533 14.326 1.768 14.082 2.266 14.082L8.135 14.082C8.633 14.082 8.877 14.326 8.877 14.844L8.877 20.674C8.877 21.191 8.633 21.426 8.135 21.426Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M14.795 10.41L20.713 10.41C22.197 10.41 22.959 9.688 22.959 8.125L22.959 2.285C22.959 0.732 22.197 0 20.713 0L14.795 0C13.301 0 12.549 0.732 12.549 2.285L12.549 8.125C12.549 9.688 13.301 10.41 14.795 10.41ZM14.824 8.877C14.307 8.877 14.082 8.643 14.082 8.115L14.082 2.285C14.082 1.777 14.307 1.533 14.824 1.533L20.693 1.533C21.191 1.533 21.426 1.777 21.426 2.285L21.426 8.115C21.426 8.643 21.191 8.877 20.693 8.877Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M2.246 10.41L8.164 10.41C9.648 10.41 10.41 9.688 10.41 8.125L10.41 2.285C10.41 0.732 9.648 0 8.164 0L2.246 0C0.762 0 0 0.732 0 2.285L0 8.125C0 9.688 0.762 10.41 2.246 10.41ZM2.266 8.877C1.768 8.877 1.533 8.643 1.533 8.115L1.533 2.285C1.533 1.777 1.768 1.533 2.266 1.533L8.135 1.533C8.633 1.533 8.877 1.777 8.877 2.285L8.877 8.115C8.877 8.643 8.633 8.877 8.135 8.877Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFSquareStack: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFSquareStack",
            defaultWidth = 19.247.dp,
            defaultHeight = 24.dp,
            viewportWidth = 26.338f,
            viewportHeight = 32.842f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M18.636 3.535L7.34 3.535C7.403 2.649 7.977 2.129 8.916 2.129L17.06 2.129C17.999 2.129 18.574 2.649 18.636 3.535Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M21.156 6.942C20.809 6.889 20.442 6.865 20.059 6.865L5.918 6.865C5.531 6.865 5.16 6.889 4.811 6.943C4.944 5.913 5.66 5.332 6.807 5.332L19.17 5.332C20.317 5.332 21.024 5.913 21.156 6.942Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M5.918 30.732L20.059 30.732C22.578 30.732 23.857 29.453 23.857 26.963L23.857 12.744C23.857 10.264 22.578 8.984 20.059 8.984L5.918 8.984C3.389 8.984 2.119 10.254 2.119 12.744L2.119 26.963C2.119 29.463 3.389 30.732 5.918 30.732ZM5.947 29.004C4.59 29.004 3.848 28.271 3.848 26.875L3.848 12.842C3.848 11.436 4.59 10.713 5.947 10.713L20.029 10.713C21.357 10.713 22.129 11.436 22.129 12.842L22.129 26.875C22.129 28.271 21.357 29.004 20.029 29.004Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFStar: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFStar",
            defaultWidth = 23.864.dp,
            defaultHeight = 24.dp,
            viewportWidth = 28.014f,
            viewportHeight = 28.174f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M5.301 26.211C5.76 26.553 6.336 26.445 7.029 25.938L13.826 20.957L20.613 25.938C21.316 26.445 21.883 26.553 22.351 26.211C22.801 25.869 22.908 25.303 22.625 24.482L19.959 16.494L26.805 11.572C27.508 11.074 27.771 10.557 27.596 10.01C27.42 9.473 26.902 9.199 26.033 9.209L17.625 9.258L15.066 1.23C14.793 0.41 14.392 0 13.826 0C13.25 0 12.85 0.41 12.586 1.23L10.017 9.258L1.609 9.209C0.74 9.199 0.232 9.473 0.057 10.01C-0.129 10.557 0.144 11.074 0.838 11.572L7.684 16.494L5.018 24.482C4.744 25.303 4.852 25.869 5.301 26.211ZM6.824 24.121C6.795 24.092 6.805 24.072 6.824 23.994L9.383 16.523C9.539 16.074 9.451 15.713 9.051 15.439L2.576 10.918C2.508 10.879 2.478 10.85 2.498 10.811C2.518 10.771 2.547 10.771 2.635 10.771L10.525 10.879C10.994 10.889 11.297 10.693 11.443 10.234L13.738 2.686C13.767 2.598 13.787 2.568 13.826 2.568C13.865 2.568 13.885 2.598 13.904 2.686L16.199 10.234C16.346 10.693 16.648 10.889 17.117 10.879L25.017 10.771C25.096 10.771 25.135 10.771 25.145 10.811C25.164 10.85 25.135 10.879 25.066 10.918L18.601 15.439C18.191 15.713 18.104 16.074 18.26 16.523L20.818 23.994C20.838 24.072 20.857 24.092 20.828 24.121C20.799 24.16 20.76 24.131 20.691 24.092L14.402 19.326C14.031 19.043 13.611 19.043 13.25 19.326L6.951 24.092C6.893 24.131 6.853 24.16 6.824 24.121Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFStarFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFStarFill",
            defaultWidth = 23.864.dp,
            defaultHeight = 24.dp,
            viewportWidth = 28.014f,
            viewportHeight = 28.174f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M5.301 26.211C5.76 26.553 6.336 26.445 7.029 25.938L13.826 20.957L20.613 25.938C21.316 26.445 21.883 26.553 22.351 26.211C22.801 25.869 22.908 25.303 22.625 24.482L19.959 16.494L26.805 11.572C27.508 11.074 27.771 10.557 27.596 10.01C27.42 9.473 26.902 9.209 26.033 9.209L17.625 9.209L15.066 1.23C14.793 0.41 14.392 0 13.826 0C13.25 0 12.85 0.41 12.586 1.23L10.017 9.209L1.609 9.209C0.74 9.209 0.232 9.473 0.057 10.01C-0.129 10.557 0.144 11.074 0.838 11.572L7.684 16.494L5.018 24.482C4.744 25.303 4.852 25.869 5.301 26.211Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFStopwatch: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFStopwatch",
            defaultWidth = 20.162.dp,
            defaultHeight = 24.dp,
            viewportWidth = 25.801f,
            viewportHeight = 30.713f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M12.715 28.066C19.678 28.066 25.44 22.305 25.44 15.352C25.44 8.389 19.668 2.627 12.705 2.627C5.752 2.627 0 8.389 0 15.352C0 22.305 5.762 28.066 12.715 28.066ZM12.715 26.25C6.68 26.25 1.826 21.387 1.826 15.352C1.826 9.307 6.67 4.453 12.705 4.453C18.75 4.453 23.604 9.307 23.613 15.352C23.623 21.387 18.76 26.25 12.715 26.25ZM11.533 3.369L13.887 3.369L13.887 1.211C13.887 0.547 13.369 0 12.705 0C12.061 0 11.533 0.547 11.533 1.211ZM20.615 6.201L22.246 7.881L23.809 6.299C24.063 6.045 24.209 5.713 24.209 5.41C24.209 4.795 23.711 4.297 23.066 4.297C22.705 4.297 22.432 4.404 22.168 4.658Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M12.715 17.236C13.75 17.236 14.57 16.396 14.57 15.361C14.57 14.629 14.16 14.004 13.467 13.672L13.467 7.051C13.467 6.631 13.135 6.309 12.705 6.309C12.295 6.309 11.953 6.631 11.953 7.051L11.953 13.662C11.279 14.004 10.85 14.629 10.85 15.361C10.85 16.396 11.67 17.236 12.715 17.236Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFSunMax: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFSunMax",
            defaultWidth = 24.dp,
            defaultHeight = 23.753.dp,
            viewportWidth = 27.48f,
            viewportHeight = 27.197f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M13.555 4.697C14.072 4.697 14.482 4.277 14.482 3.77L14.482 0.928C14.482 0.42 14.072 0 13.555 0C13.047 0 12.637 0.42 12.637 0.928L12.637 3.77C12.637 4.277 13.047 4.697 13.555 4.697ZM19.834 7.314C20.195 7.666 20.781 7.686 21.152 7.314L23.164 5.303C23.525 4.941 23.516 4.346 23.164 3.984C22.803 3.633 22.217 3.623 21.855 3.984L19.834 6.006C19.473 6.367 19.482 6.953 19.834 7.314ZM22.432 13.594C22.432 14.102 22.852 14.512 23.359 14.512L26.191 14.512C26.699 14.512 27.119 14.102 27.119 13.594C27.119 13.086 26.699 12.666 26.191 12.666L23.359 12.666C22.852 12.666 22.432 13.086 22.432 13.594ZM19.834 19.873C19.482 20.234 19.473 20.83 19.834 21.182L21.855 23.203C22.217 23.565 22.803 23.545 23.164 23.193C23.516 22.832 23.525 22.246 23.164 21.895L21.143 19.873C20.781 19.521 20.195 19.521 19.834 19.873ZM13.555 22.49C13.047 22.49 12.637 22.9 12.637 23.408L12.637 26.25C12.637 26.768 13.047 27.178 13.555 27.178C14.072 27.178 14.482 26.768 14.482 26.25L14.482 23.408C14.482 22.9 14.072 22.49 13.555 22.49ZM7.285 19.873C6.924 19.521 6.328 19.521 5.967 19.873L3.955 21.885C3.594 22.236 3.604 22.822 3.945 23.184C4.307 23.535 4.902 23.555 5.254 23.193L7.275 21.182C7.627 20.83 7.627 20.234 7.285 19.873ZM4.678 13.594C4.678 13.086 4.268 12.666 3.76 12.666L0.928 12.666C0.42 12.666 0 13.086 0 13.594C0 14.102 0.42 14.512 0.928 14.512L3.76 14.512C4.268 14.512 4.678 14.102 4.678 13.594ZM7.275 7.314C7.627 6.963 7.627 6.357 7.285 6.006L5.264 3.984C4.922 3.643 4.326 3.633 3.965 3.984C3.613 4.346 3.604 4.941 3.955 5.293L5.967 7.314C6.328 7.676 6.914 7.666 7.275 7.314Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M13.555 19.873C17.021 19.873 19.844 17.06 19.844 13.594C19.844 10.127 17.021 7.305 13.555 7.305C10.088 7.305 7.275 10.127 7.275 13.594C7.275 17.06 10.088 19.873 13.555 19.873ZM13.555 18.232C10.986 18.232 8.916 16.162 8.916 13.594C8.916 11.016 10.986 8.945 13.555 8.945C16.133 8.945 18.203 11.016 18.203 13.594C18.203 16.162 16.133 18.232 13.555 18.232Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFTag: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFTag",
            defaultWidth = 23.176.dp,
            defaultHeight = 24.dp,
            viewportWidth = 28.298f,
            viewportHeight = 29.304f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M14.637 27.987L26.971 15.624C27.87 14.735 27.938 14.257 27.938 12.929L27.938 8.134C27.938 6.864 27.665 6.483 26.708 5.536L23.788 2.606C22.831 1.649 22.45 1.385 21.18 1.385L16.395 1.385C15.057 1.385 14.589 1.454 13.69 2.343L1.317 14.677C-0.431 16.415 -0.45 18.231 1.327 19.989L9.325 27.977C11.102 29.755 12.899 29.735 14.637 27.987ZM13.466 26.698C12.499 27.675 11.473 27.684 10.477 26.688L2.616 18.827C1.62 17.831 1.639 16.796 2.606 15.839L14.911 3.563C15.204 3.28 15.507 3.114 15.956 3.114L21.268 3.114C21.688 3.114 21.991 3.27 22.294 3.563L25.751 7.02C26.053 7.323 26.2 7.626 26.2 8.055L26.2 13.358C26.2 13.817 26.044 14.12 25.751 14.403ZM19.745 11.18C20.653 11.18 21.346 10.477 21.346 9.579C21.346 8.68 20.653 7.977 19.745 7.977C18.827 7.977 18.133 8.68 18.133 9.579C18.133 10.477 18.827 11.18 19.745 11.18Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFTextAligncenter: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFTextAligncenter",
            defaultWidth = 24.dp,
            defaultHeight = 20.284.dp,
            viewportWidth = 25.479f,
            viewportHeight = 21.533f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M5.693 21.514L19.414 21.514C19.902 21.514 20.293 21.143 20.293 20.654C20.293 20.156 19.902 19.785 19.414 19.785L5.693 19.785C5.205 19.785 4.824 20.156 4.824 20.654C4.824 21.143 5.205 21.514 5.693 21.514Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M0.869 14.922L24.238 14.922C24.727 14.922 25.117 14.541 25.117 14.053C25.117 13.564 24.727 13.193 24.238 13.193L0.869 13.193C0.371 13.193 0 13.564 0 14.053C0 14.541 0.371 14.922 0.869 14.922Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M5.693 8.33L19.414 8.33C19.902 8.33 20.293 7.949 20.293 7.461C20.293 6.973 19.902 6.592 19.414 6.592L5.693 6.592C5.205 6.592 4.824 6.973 4.824 7.461C4.824 7.949 5.205 8.33 5.693 8.33Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M0.869 1.729L24.238 1.729C24.727 1.729 25.117 1.357 25.117 0.869C25.117 0.381 24.727 0 24.238 0L0.869 0C0.371 0 0 0.381 0 0.869C0 1.357 0.371 1.729 0.869 1.729Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFTextAlignleft: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFTextAlignleft",
            defaultWidth = 24.dp,
            defaultHeight = 20.284.dp,
            viewportWidth = 25.479f,
            viewportHeight = 21.533f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M0.869 21.514L15.205 21.514C15.703 21.514 16.084 21.143 16.084 20.654C16.084 20.156 15.703 19.785 15.205 19.785L0.869 19.785C0.371 19.785 0 20.156 0 20.654C0 21.143 0.371 21.514 0.869 21.514Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M0.869 14.922L24.238 14.922C24.727 14.922 25.117 14.541 25.117 14.053C25.117 13.564 24.727 13.193 24.238 13.193L0.869 13.193C0.371 13.193 0 13.564 0 14.053C0 14.541 0.371 14.922 0.869 14.922Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M0.869 8.33L15.205 8.33C15.703 8.33 16.084 7.949 16.084 7.461C16.084 6.973 15.703 6.592 15.205 6.592L0.869 6.592C0.371 6.592 0 6.973 0 7.461C0 7.949 0.371 8.33 0.869 8.33Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M0.869 1.729L24.238 1.729C24.727 1.729 25.117 1.357 25.117 0.869C25.117 0.381 24.727 0 24.238 0L0.869 0C0.371 0 0 0.381 0 0.869C0 1.357 0.371 1.729 0.869 1.729Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFTextBadgeMinus: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFTextBadgeMinus",
            defaultWidth = 23.763.dp,
            defaultHeight = 24.dp,
            viewportWidth = 25.479f,
            viewportHeight = 25.732f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M25.117 22.754C25.117 23.242 24.727 23.613 24.238 23.613L0.869 23.613C0.371 23.613 0 23.242 0 22.754C0 22.256 0.371 21.885 0.869 21.885L24.238 21.885C24.727 21.885 25.117 22.256 25.117 22.754Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M25.117 16.152C25.117 16.641 24.727 17.021 24.238 17.021L0.869 17.021C0.371 17.021 0 16.641 0 16.152C0 15.664 0.371 15.293 0.869 15.293L24.238 15.293C24.727 15.293 25.117 15.664 25.117 16.152Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M25.117 9.561C25.117 10.049 24.727 10.43 24.238 10.43L15.635 10.43C15.146 10.43 14.775 10.049 14.775 9.561C14.775 9.072 15.146 8.691 15.635 8.691L24.238 8.691C24.727 8.691 25.117 9.072 25.117 9.561Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M25.117 2.969C25.117 3.457 24.727 3.828 24.238 3.828L15.635 3.828C15.146 3.828 14.775 3.457 14.775 2.969C14.775 2.48 15.146 2.1 15.635 2.1L24.238 2.1C24.727 2.1 25.117 2.48 25.117 2.969Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M12.637 6.318C12.637 9.775 9.756 12.637 6.318 12.637C2.861 12.637 0.01 9.795 0.01 6.318C0.01 2.861 2.861 0 6.318 0C9.785 0 12.637 2.852 12.637 6.318ZM3.037 5.605C2.656 5.605 2.324 5.938 2.324 6.318C2.324 6.689 2.656 7.031 3.037 7.031L9.6 7.031C9.99 7.031 10.313 6.689 10.313 6.318C10.313 5.938 9.99 5.605 9.6 5.605Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFTextBadgePlus: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFTextBadgePlus",
            defaultWidth = 23.763.dp,
            defaultHeight = 24.dp,
            viewportWidth = 25.479f,
            viewportHeight = 25.732f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M25.117 22.754C25.117 23.242 24.727 23.613 24.238 23.613L0.869 23.613C0.371 23.613 0 23.242 0 22.754C0 22.256 0.371 21.885 0.869 21.885L24.238 21.885C24.727 21.885 25.117 22.256 25.117 22.754Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M25.117 16.152C25.117 16.641 24.727 17.021 24.238 17.021L0.869 17.021C0.371 17.021 0 16.641 0 16.152C0 15.664 0.371 15.293 0.869 15.293L24.238 15.293C24.727 15.293 25.117 15.664 25.117 16.152Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M25.117 9.561C25.117 10.049 24.727 10.43 24.238 10.43L15.635 10.43C15.146 10.43 14.775 10.049 14.775 9.561C14.775 9.072 15.146 8.691 15.635 8.691L24.238 8.691C24.727 8.691 25.117 9.072 25.117 9.561Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M25.117 2.969C25.117 3.457 24.727 3.828 24.238 3.828L15.635 3.828C15.146 3.828 14.775 3.457 14.775 2.969C14.775 2.48 15.146 2.1 15.635 2.1L24.238 2.1C24.727 2.1 25.117 2.48 25.117 2.969Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M12.637 6.318C12.637 9.775 9.756 12.637 6.318 12.637C2.861 12.637 0.01 9.795 0.01 6.318C0.01 2.861 2.861 0 6.318 0C9.785 0 12.637 2.852 12.637 6.318ZM5.615 3.047L5.615 5.605L3.047 5.605C2.627 5.605 2.334 5.889 2.334 6.318C2.334 6.748 2.627 7.031 3.047 7.031L5.615 7.031L5.615 9.6C5.615 10.019 5.889 10.303 6.318 10.303C6.758 10.303 7.031 10.019 7.031 9.6L7.031 7.031L9.59 7.031C10.019 7.031 10.303 6.748 10.303 6.318C10.303 5.889 10.019 5.605 9.59 5.605L7.031 5.605L7.031 3.047C7.031 2.627 6.758 2.334 6.318 2.334C5.889 2.334 5.615 2.627 5.615 3.047Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFTextLineFirstAndArrowtriangleForward: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFTextLineFirstAndArrowtriangleForward",
            defaultWidth = 24.dp,
            defaultHeight = 17.009.dp,
            viewportWidth = 37.822f,
            viewportHeight = 26.806f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M8.643 24.15L32.021 24.15C32.51 24.15 32.891 23.779 32.891 23.291C32.891 22.792 32.51 22.421 32.021 22.421L8.643 22.421C8.154 22.421 7.783 22.792 7.783 23.291C7.783 23.779 8.154 24.15 8.643 24.15Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M8.643 17.558L32.021 17.558C32.51 17.558 32.891 17.177 32.891 16.689C32.891 16.201 32.51 15.83 32.021 15.83L8.643 15.83C8.154 15.83 7.783 16.201 7.783 16.689C7.783 17.177 8.154 17.558 8.643 17.558Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M8.643 10.966L32.021 10.966C32.51 10.966 32.891 10.585 32.891 10.097C32.891 9.609 32.51 9.228 32.021 9.228L8.643 9.228C8.154 9.228 7.783 9.609 7.783 10.097C7.783 10.585 8.154 10.966 8.643 10.966Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M9.209 5.38L31.465 5.38C32.412 5.38 32.891 4.912 32.891 3.964L32.891 3.037C32.891 2.109 32.412 1.621 31.465 1.621L9.209 1.621C8.262 1.621 7.783 2.109 7.783 3.037L7.783 3.964C7.783 4.912 8.262 5.38 9.209 5.38Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M1.035 6.875L5.527 4.14C6.045 3.828 6.035 3.203 5.527 2.89L1.035 0.136C0.508 -0.186 0 0.087 0 0.703L0 6.328C0 6.953 0.508 7.197 1.035 6.875Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFTextLineLastAndArrowtriangleForward: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFTextLineLastAndArrowtriangleForward",
            defaultWidth = 24.dp,
            defaultHeight = 16.985.dp,
            viewportWidth = 37.822f,
            viewportHeight = 26.767f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M8.643 2.617C8.154 2.617 7.783 2.998 7.783 3.486C7.783 3.974 8.154 4.345 8.643 4.345L32.021 4.345C32.51 4.345 32.891 3.974 32.891 3.486C32.891 2.998 32.51 2.617 32.021 2.617Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M8.643 9.209C8.154 9.209 7.783 9.589 7.783 10.078C7.783 10.566 8.154 10.947 8.643 10.947L32.021 10.947C32.51 10.947 32.891 10.566 32.891 10.078C32.891 9.589 32.51 9.209 32.021 9.209Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M8.643 15.81C8.154 15.81 7.783 16.181 7.783 16.67C7.783 17.158 8.154 17.539 8.643 17.539L32.021 17.539C32.51 17.539 32.891 17.158 32.891 16.67C32.891 16.181 32.51 15.81 32.021 15.81Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M9.209 21.386C8.262 21.386 7.783 21.865 7.783 22.802L7.783 23.74C7.783 24.667 8.262 25.146 9.209 25.146L31.465 25.146C32.412 25.146 32.891 24.667 32.891 23.74L32.891 22.802C32.891 21.865 32.412 21.386 31.465 21.386Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M1.035 19.892C0.508 19.57 0 19.824 0 20.449L0 26.064C0 26.679 0.508 26.953 1.035 26.63L5.527 23.876C6.035 23.564 6.045 22.939 5.527 22.626Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFTextformat: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFTextformat",
            defaultWidth = 24.dp,
            defaultHeight = 15.431.dp,
            viewportWidth = 28.965f,
            viewportHeight = 18.623f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M22.119 18.594C24.17 18.594 26.055 17.471 26.807 15.771L26.846 15.771L26.846 17.715C26.846 18.252 27.207 18.604 27.725 18.604C28.242 18.604 28.604 18.252 28.604 17.666L28.604 9.131C28.604 6.357 26.631 4.58 23.477 4.58C21.045 4.58 19.131 5.664 18.418 7.373C18.301 7.676 18.203 7.969 18.203 8.223C18.203 8.701 18.565 9.004 19.023 9.004C19.375 9.004 19.629 8.867 19.785 8.555C20.43 6.963 21.611 6.143 23.428 6.143C25.537 6.143 26.787 7.363 26.787 9.277L26.787 10.391L22.529 10.644C19.336 10.83 17.598 12.295 17.598 14.619C17.598 17.002 19.453 18.594 22.119 18.594ZM22.529 17.09C20.713 17.09 19.453 16.065 19.453 14.57C19.453 13.135 20.586 12.178 22.764 12.031L26.787 11.748L26.787 13.291C26.787 15.4 24.883 17.09 22.529 17.09Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M0.908 18.594C1.455 18.594 1.738 18.379 1.943 17.793L7.549 2.422L7.617 2.422L13.223 17.793C13.428 18.379 13.711 18.594 14.258 18.594C14.824 18.594 15.186 18.262 15.186 17.715C15.186 17.539 15.146 17.363 15.068 17.139L8.936 0.977C8.691 0.332 8.262 0 7.588 0C6.924 0 6.484 0.322 6.26 0.967L0.117 17.148C0.039 17.373 0 17.549 0 17.725C0 18.271 0.342 18.594 0.908 18.594ZM3.525 12.939L11.66 12.939C12.1 12.939 12.461 12.588 12.461 12.139C12.461 11.689 12.1 11.338 11.66 11.338L3.525 11.338C3.086 11.338 2.725 11.689 2.725 12.139C2.725 12.588 3.086 12.939 3.525 12.939Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFTrash: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFTrash",
            defaultWidth = 19.637.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24.57f,
            viewportHeight = 30.029f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M8.35 23.935C8.77 23.935 9.043 23.662 9.033 23.281L8.633 9.502C8.623 9.121 8.34 8.867 7.949 8.867C7.529 8.867 7.256 9.131 7.266 9.521L7.666 23.281C7.676 23.672 7.949 23.935 8.35 23.935ZM12.109 23.935C12.519 23.935 12.813 23.662 12.813 23.281L12.813 9.521C12.813 9.131 12.519 8.867 12.109 8.867C11.699 8.867 11.406 9.131 11.406 9.521L11.406 23.281C11.406 23.662 11.699 23.935 12.109 23.935ZM15.859 23.935C16.26 23.935 16.533 23.682 16.543 23.291L16.943 9.521C16.953 9.131 16.68 8.877 16.27 8.877C15.879 8.877 15.596 9.121 15.586 9.512L15.186 23.281C15.176 23.662 15.439 23.935 15.859 23.935ZM6.67 5.586L8.379 5.586L8.379 2.9C8.379 2.119 8.916 1.611 9.756 1.611L14.434 1.611C15.273 1.611 15.811 2.119 15.811 2.9L15.811 5.586L17.52 5.586L17.52 2.803C17.52 1.064 16.396 0 14.531 0L9.658 0C7.803 0 6.67 1.064 6.67 2.803ZM0.811 6.436L23.398 6.436C23.848 6.436 24.209 6.064 24.209 5.625C24.209 5.176 23.848 4.805 23.398 4.805L0.811 4.805C0.381 4.805 0 5.186 0 5.625C0 6.074 0.381 6.436 0.811 6.436ZM6.377 27.891L17.852 27.891C19.531 27.891 20.713 26.748 20.801 25.068L21.729 6.211L19.98 6.211L19.102 24.893C19.063 25.684 18.467 26.26 17.685 26.26L6.514 26.26C5.752 26.26 5.146 25.674 5.107 24.893L4.18 6.221L2.49 6.221L3.418 25.078C3.506 26.758 4.668 27.891 6.377 27.891Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFTv: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFTv",
            defaultWidth = 24.dp,
            defaultHeight = 18.849.dp,
            viewportWidth = 31.348f,
            viewportHeight = 24.619f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M3.057 20.605L27.94 20.605C29.844 20.605 30.986 19.463 30.986 17.559L30.986 3.047C30.986 1.143 29.844 0 27.94 0L3.057 0C1.152 0 0 1.143 0 3.047L0 17.559C0 19.463 1.152 20.605 3.057 20.605ZM3.086 18.877C2.236 18.877 1.729 18.379 1.729 17.529L1.729 3.086C1.729 2.227 2.236 1.729 3.086 1.729L27.9 1.729C28.75 1.729 29.258 2.227 29.258 3.086L29.258 17.529C29.258 18.379 28.75 18.877 27.9 18.877ZM9.248 24.609L21.748 24.609C22.227 24.609 22.617 24.219 22.617 23.74C22.617 23.252 22.227 22.861 21.748 22.861L9.248 22.861C8.76 22.861 8.369 23.252 8.369 23.74C8.369 24.219 8.76 24.609 9.248 24.609Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFVideo: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFVideo",
            defaultWidth = 24.dp,
            defaultHeight = 15.238.dp,
            viewportWidth = 32.5f,
            viewportHeight = 20.635f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M6.24 20.615L19.629 20.615C22.617 20.615 24.365 18.896 24.365 15.918L24.365 4.697C24.365 1.719 22.617 0 19.629 0L6.24 0C3.369 0 1.504 1.719 1.504 4.697L1.504 15.918C1.504 18.896 3.262 20.615 6.24 20.615ZM6.553 18.994C4.414 18.994 3.232 17.891 3.232 15.654L3.232 4.971C3.232 2.725 4.414 1.621 6.553 1.621L19.316 1.621C21.455 1.621 22.637 2.725 22.637 4.971L22.637 15.654C22.637 17.891 21.455 18.994 19.316 18.994ZM24.102 6.953L24.102 8.984L30.117 4.072C30.273 3.945 30.4 3.857 30.537 3.857C30.732 3.857 30.83 4.014 30.83 4.258L30.83 16.357C30.83 16.611 30.732 16.758 30.537 16.758C30.4 16.758 30.273 16.66 30.117 16.543L24.102 11.631L24.102 13.672L29.277 17.998C29.775 18.398 30.293 18.672 30.81 18.672C31.826 18.672 32.5 17.93 32.5 16.816L32.5 3.809C32.5 2.695 31.826 1.943 30.81 1.943C30.293 1.943 29.775 2.217 29.277 2.627Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFWaterWaves: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFWaterWaves",
            defaultWidth = 24.dp,
            defaultHeight = 17.33.dp,
            viewportWidth = 26.602f,
            viewportHeight = 19.209f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M13.115 19.16C16.465 19.16 17.002 16.602 19.102 16.602C21.25 16.602 21.582 19.16 25.41 19.16L25.469 19.16C25.898 19.16 26.24 18.818 26.24 18.389C26.24 17.969 25.898 17.627 25.469 17.627L25.41 17.627C24.014 17.627 23.223 17.041 22.266 16.367C21.445 15.771 20.459 15.068 19.102 15.068C17.695 15.068 16.699 15.82 15.879 16.426C15.01 17.09 14.287 17.627 13.115 17.627C11.943 17.627 11.231 17.09 10.361 16.426C9.541 15.82 8.535 15.068 7.139 15.068C5.771 15.068 4.785 15.771 3.965 16.367C3.018 17.041 2.227 17.627 0.83 17.627L0.762 17.627C0.342 17.627 0 17.969 0 18.389C0 18.818 0.342 19.16 0.762 19.16L0.83 19.16C4.648 19.16 4.99 16.602 7.139 16.602C9.238 16.602 9.775 19.16 13.115 19.16Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M13.115 11.621C16.465 11.621 17.002 9.063 19.102 9.063C21.25 9.063 21.582 11.621 25.41 11.621L25.469 11.621C25.898 11.621 26.24 11.279 26.24 10.859C26.24 10.43 25.898 10.088 25.469 10.088L25.41 10.088C24.014 10.088 23.223 9.502 22.266 8.838C21.445 8.242 20.459 7.529 19.102 7.529C17.695 7.529 16.699 8.281 15.879 8.896C15.01 9.551 14.287 10.088 13.115 10.088C11.943 10.088 11.231 9.551 10.361 8.896C9.541 8.281 8.535 7.529 7.139 7.529C5.771 7.529 4.785 8.242 3.965 8.838C3.018 9.502 2.227 10.088 0.83 10.088L0.762 10.088C0.342 10.088 0 10.43 0 10.859C0 11.279 0.342 11.621 0.762 11.621L0.83 11.621C4.648 11.621 4.99 9.063 7.139 9.063C9.238 9.063 9.775 11.621 13.115 11.621Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M13.115 4.092C16.465 4.092 17.002 1.533 19.102 1.533C21.25 1.533 21.582 4.092 25.41 4.092L25.469 4.092C25.898 4.092 26.24 3.75 26.24 3.32C26.24 2.9 25.898 2.559 25.469 2.559L25.41 2.559C24.014 2.559 23.223 1.973 22.266 1.299C21.445 0.703 20.459 0 19.102 0C17.695 0 16.699 0.752 15.879 1.357C15.01 2.021 14.287 2.559 13.115 2.559C11.943 2.559 11.231 2.021 10.361 1.357C9.541 0.752 8.535 0 7.139 0C5.771 0 4.785 0.703 3.965 1.299C3.018 1.973 2.227 2.559 0.83 2.559L0.762 2.559C0.342 2.559 0 2.9 0 3.32C0 3.75 0.342 4.092 0.762 4.092L0.83 4.092C4.648 4.092 4.99 1.533 7.139 1.533C9.238 1.533 9.775 4.092 13.115 4.092Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFWaveform: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFWaveform",
            defaultWidth = 21.06.dp,
            defaultHeight = 24.dp,
            viewportWidth = 22.871f,
            viewportHeight = 26.065f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M21.65 17.178C22.139 17.178 22.51 16.787 22.51 16.309L22.51 9.756C22.51 9.277 22.139 8.877 21.65 8.877C21.152 8.877 20.781 9.277 20.781 9.756L20.781 16.309C20.781 16.787 21.152 17.178 21.65 17.178Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M17.49 23.115C17.979 23.115 18.359 22.725 18.359 22.246L18.359 3.818C18.359 3.34 17.979 2.939 17.49 2.939C16.992 2.939 16.631 3.34 16.631 3.818L16.631 22.246C16.631 22.725 16.992 23.115 17.49 23.115Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M13.33 19.56C13.828 19.56 14.199 19.18 14.199 18.701L14.199 7.363C14.199 6.885 13.828 6.494 13.33 6.494C12.832 6.494 12.471 6.885 12.471 7.363L12.471 18.701C12.471 19.18 12.832 19.56 13.33 19.56Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M9.17 26.065C9.668 26.065 10.039 25.684 10.039 25.205L10.039 0.859C10.039 0.381 9.668 0 9.17 0C8.682 0 8.311 0.381 8.311 0.859L8.311 25.205C8.311 25.684 8.682 26.065 9.17 26.065Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M5.01 20.986C5.508 20.986 5.889 20.605 5.889 20.127L5.889 5.938C5.889 5.459 5.508 5.068 5.01 5.068C4.521 5.068 4.16 5.459 4.16 5.938L4.16 20.127C4.16 20.605 4.521 20.986 5.01 20.986Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M0.859 16.025C1.357 16.025 1.729 15.644 1.729 15.156L1.729 10.908C1.729 10.42 1.357 10.029 0.859 10.029C0.361 10.029 0 10.42 0 10.908L0 15.156C0 15.644 0.361 16.025 0.859 16.025Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFWifi: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFWifi",
            defaultWidth = 24.dp,
            defaultHeight = 17.106.dp,
            viewportWidth = 29.198f,
            viewportHeight = 20.81f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M1.835 8.682C2.07 8.906 2.402 8.906 2.636 8.662C5.722 5.391 9.824 3.652 14.413 3.652C19.023 3.652 23.154 5.391 26.21 8.672C26.435 8.896 26.757 8.887 26.992 8.652L28.671 6.973C28.886 6.758 28.876 6.494 28.71 6.279C25.761 2.656 20.185 0.01 14.413 0.01C8.642 0.01 3.056 2.646 0.117 6.279C-0.049 6.494 -0.04 6.758 0.156 6.973Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M7.07 13.945C7.324 14.189 7.636 14.16 7.89 13.896C9.413 12.207 11.904 11.006 14.413 11.016C16.943 11.006 19.433 12.236 20.986 13.926C21.21 14.18 21.503 14.17 21.757 13.936L23.652 12.051C23.857 11.865 23.867 11.592 23.691 11.377C21.806 9.063 18.281 7.363 14.413 7.363C10.546 7.363 7.031 9.063 5.136 11.377C4.96 11.592 4.96 11.846 5.175 12.051Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M14.413 20.81C14.667 20.81 14.892 20.693 15.37 20.225L18.417 17.305C18.603 17.129 18.642 16.875 18.476 16.65C17.685 15.625 16.132 14.727 14.413 14.727C12.656 14.727 11.103 15.654 10.312 16.709C10.185 16.914 10.234 17.129 10.419 17.305L13.456 20.225C13.935 20.684 14.16 20.81 14.413 20.81Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFWrenchAndScrewdriver: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFWrenchAndScrewdriver",
            defaultWidth = 23.823.dp,
            defaultHeight = 24.dp,
            viewportWidth = 29.89f,
            viewportHeight = 30.113f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M23.563 22.034L24.745 22.21C25.155 22.268 25.516 22.522 25.77 22.884L28.436 26.809C28.68 27.161 28.71 27.532 28.446 27.796L26.327 29.905C26.063 30.169 25.712 30.188 25.331 29.925L21.415 27.239C21.053 26.985 20.8 26.624 20.741 26.214L20.555 25.032L14.916 19.41C15.213 19.032 15.539 18.634 15.896 18.215L22.079 24.407L22.343 25.843L25.682 28.372L26.903 27.161L24.374 23.802L22.938 23.567L16.671 17.318C16.991 16.955 17.333 16.577 17.702 16.182ZM8.046 2.698L16.06 10.713C16.067 10.73 16.075 10.747 16.083 10.764C15.717 11.128 15.362 11.475 15.02 11.8L6.913 3.684C5.995 2.766 4.93 2.766 3.993 3.704L2.255 5.471C1.317 6.428 1.298 7.454 2.216 8.382L9.976 16.134C9.536 16.462 9.121 16.757 8.73 17.021L1.229 9.505C-0.421 7.864 -0.402 6.018 1.239 4.378L2.909 2.708C4.55 1.067 6.395 1.048 8.046 2.698ZM4.628 7.063L9.403 11.839C9.589 12.014 9.579 12.278 9.413 12.444C9.247 12.62 8.964 12.63 8.788 12.454L4.003 7.688C3.827 7.522 3.846 7.239 4.003 7.063C4.178 6.887 4.481 6.907 4.628 7.063ZM6.2 5.491L10.985 10.257C11.151 10.423 11.151 10.696 10.975 10.891C10.829 11.048 10.526 11.067 10.36 10.891L5.595 6.096C5.428 5.93 5.419 5.667 5.595 5.491C5.751 5.325 6.024 5.315 6.2 5.491Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
            addPath(
                pathData = addPathNodes("M1.854 28.479C3.983 30.589 6.845 30.608 8.944 28.499C11.649 25.774 10.985 22.864 19.569 14.241C22.206 15.501 25.419 15.081 27.548 12.952C29.755 10.755 30.155 7.307 28.593 4.524L25.272 7.845C24.882 8.235 24.423 8.245 24.013 7.845L22.499 6.321C22.098 5.911 22.069 5.442 22.46 5.052L25.79 1.741C23.016 0.169 19.589 0.569 17.382 2.786C15.243 4.915 14.823 8.128 16.083 10.764C7.46 19.339 4.55 18.675 1.825 21.37C-0.284 23.479 -0.265 26.341 1.854 28.479ZM18.544 11.78C16.298 9.524 16.229 5.95 18.397 3.792C19.686 2.512 21.513 2.014 23.222 2.346L21.307 4.251C20.399 5.169 20.419 6.282 21.356 7.2L23.124 8.968C24.052 9.886 25.165 9.895 26.053 9.016L27.987 7.073C28.319 8.811 27.821 10.637 26.522 11.936C24.354 14.094 20.809 14.016 18.544 11.78ZM2.928 27.395C1.444 25.882 1.454 23.938 2.899 22.493C5.78 19.622 7.684 20.911 16.825 11.975C17.03 12.259 17.264 12.532 17.518 12.796C17.782 13.05 18.055 13.294 18.358 13.499C9.413 22.639 10.702 24.544 7.831 27.425C6.386 28.87 4.432 28.889 2.928 27.395ZM5.35 26.526C6.19 26.526 6.864 25.852 6.864 25.013C6.864 24.173 6.19 23.499 5.35 23.499C4.511 23.499 3.837 24.173 3.837 25.013C3.837 25.852 4.511 26.526 5.35 26.526Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

    val SFXmark: ImageVector by lazy {
        ImageVector.Builder(
            name = "Monochrome.SFXmark",
            defaultWidth = 24.dp,
            defaultHeight = 23.592.dp,
            viewportWidth = 20.12f,
            viewportHeight = 19.778f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = addPathNodes("M18.126 0.304L0.275 18.156C-0.087 18.517 -0.096 19.132 0.275 19.503C0.656 19.865 1.261 19.865 1.632 19.503L19.474 1.652C19.845 1.29 19.855 0.675 19.474 0.304C19.103 -0.057 18.497 -0.067 18.126 0.304ZM19.474 18.156L1.632 0.304C1.261 -0.057 0.646 -0.067 0.275 0.304C-0.087 0.685 -0.087 1.29 0.275 1.652L18.126 19.503C18.488 19.865 19.113 19.874 19.474 19.503C19.845 19.122 19.845 18.517 19.474 18.156Z"),
                pathFillType = PathFillType.NonZero,
                name = "",
                fill = SolidColor(Color.Black),
                fillAlpha = 0.85f,
                strokeAlpha = 1f,
                strokeLineWidth = 0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 4f,
            )
        }.build()
    }

}
