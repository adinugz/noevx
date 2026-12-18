package com.music.noevx.playback

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import com.music.noevx.data.model.NOTIFICATION_ART_PX
import java.io.ByteArrayOutputStream

/**
 * The cover a track with no cover of its own is published with.
 *
 * A media item that carries no artwork at all does not stay blank on system
 * surfaces. The media panel (and the lock screen, and Android Auto) fall back
 * to the *app icon* as the artwork — and those same surfaces badge the
 * artwork's corner with the app icon again to name the source app. A coverless
 * track therefore showed the noevx mark twice: once large, as the "cover",
 * and once small, stamped over its own bottom-right corner. Nothing in the
 * app drew either copy; the duplication is what a missing cover is made of.
 *
 * Publishing a real placeholder as the item's artwork data is what ends it:
 * the surfaces draw this tile as the cover, and the only logo left anywhere
 * is the system's small source badge — the same badge a real cover gets.
 *
 * The tile deliberately carries no glyph. A placeholder that drew the logo
 * itself would still sit under that badge and read as the logo twice; a
 * branded wash cannot collide with it. The wash is the app's own pastel mesh
 * (the Replay backdrop / welcome palette family) over the icon's near-black
 * navy, so a coverless track looks dressed rather than broken.
 *
 * Rendered once per process and kept as JPEG bytes: artwork data crosses to
 * controllers in a bundle, so it has to stay small — a few tens of KB here,
 * against the megabytes a PNG of soft gradients would cost.
 */
object FallbackArtwork {

    @Volatile
    private var cached: ByteArray? = null

    /** JPEG bytes of the placeholder cover, rendered on first use. */
    fun bytes(): ByteArray {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: render().also { cached = it }
        }
    }

    private fun render(): ByteArray {
        val size = NOTIFICATION_ART_PX
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // The icon's own near-black navy, lightened toward the bottom so the
        // tile has a floor rather than reading as a hole.
        paint.shader = LinearGradient(
            0f, 0f, 0f, size.toFloat(),
            Color.rgb(13, 15, 22), Color.rgb(27, 31, 44),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), paint)

        // The pastel mesh: soft radial washes in the brand's cyan → mint,
        // laid off-centre the way the welcome mesh lays them, so no two
        // corners of the tile carry the same light.
        fun glow(cx: Float, cy: Float, radius: Float, color: Int, alpha: Int) {
            val rgb = Color.rgb(Color.red(color), Color.green(color), Color.blue(color))
            paint.shader = RadialGradient(
                cx * size, cy * size, radius * size,
                Color.argb(alpha, Color.red(rgb), Color.green(rgb), Color.blue(rgb)),
                Color.argb(0, Color.red(rgb), Color.green(rgb), Color.blue(rgb)),
                Shader.TileMode.CLAMP,
            )
            canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), paint)
        }
        glow(0.16f, 0.10f, 0.85f, Color.rgb(127, 219, 224), 165) // pastel cyan
        glow(0.92f, 0.30f, 0.70f, Color.rgb(87, 201, 192), 110) // accent teal
        glow(0.78f, 0.92f, 0.90f, Color.rgb(169, 232, 184), 150) // pastel mint
        glow(0.08f, 0.86f, 0.55f, Color.rgb(87, 201, 192), 70)

        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
        bitmap.recycle()
        paint.shader = null
        return out.toByteArray()
    }
}
