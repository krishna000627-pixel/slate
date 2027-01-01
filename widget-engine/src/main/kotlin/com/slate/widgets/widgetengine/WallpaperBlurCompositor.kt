package com.slate.widgets.widgetengine

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import com.slate.widgets.coreconfig.BrandConfig

/**
 * Frosted-glass wallpaper blur: detect backdrop-blur-* classes or CSS
 * backdrop-filter: blur(Npx) and auto-crop + blur the wallpaper behind the
 * widget's exact screen coordinates.
 */
class WallpaperBlurCompositor(private val context: Context) {

    /** Returns a blurred Bitmap cropped to the widget's screen bounds, or null if unavailable. */
    fun blurBehindWidget(
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        blurRadius: Float = 24f
    ): Bitmap? {
        val wallpaper = wallpaperSnapshot() ?: return null
        val cropW = (right - left).coerceAtLeast(1).coerceAtMost(wallpaper.width)
        val cropH = (bottom - top).coerceAtLeast(1).coerceAtMost(wallpaper.height)

        return try {
            val cropped = Bitmap.createBitmap(
                wallpaper,
                left.coerceIn(0, (wallpaper.width - cropW).coerceAtLeast(0)),
                top.coerceIn(0, (wallpaper.height - cropH).coerceAtLeast(0)),
                cropW,
                cropH
            )
            blurBitmap(cropped, blurRadius.toInt())
        } catch (_: Exception) {
            null
        }
    }

    private fun wallpaperSnapshot(): Bitmap? {
        return try {
            val display = context.resources.displayMetrics
            val w = display.widthPixels.coerceAtLeast(1)
            val h = display.heightPixels.coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val drawable = WallpaperManager.getInstance(context).peekDrawable() ?: return null
            drawable.bounds = Rect(0, 0, w, h)
            drawable.draw(canvas)
            bitmap
        } catch (_: Exception) {
            null
        }
    }

    /** Fast box-blur approximation on a downscaled bitmap (no RenderScript dependency). */
    private fun blurBitmap(input: Bitmap, radius: Int): Bitmap {
        val r = radius.coerceIn(1, 25)
        val scale = 4
        val small = Bitmap.createScaledBitmap(
            input,
            (input.width / scale).coerceAtLeast(1),
            (input.height / scale).coerceAtLeast(1),
            true
        )
        val w = small.width
        val h = small.height
        val pixels = IntArray(w * h)
        small.getPixels(pixels, 0, w, 0, 0, w, h)
        val out = IntArray(pixels.size)
        val box = (r / scale).coerceIn(1, 6)

        for (y in 0 until h) {
            for (x in 0 until w) {
                var sumR = 0; var sumG = 0; var sumB = 0; var count = 0
                val y0 = (y - box).coerceAtLeast(0)
                val y1 = (y + box).coerceAtMost(h - 1)
                val x0 = (x - box).coerceAtLeast(0)
                val x1 = (x + box).coerceAtMost(w - 1)
                for (ny in y0..y1) {
                    for (nx in x0..x1) {
                        val p = pixels[ny * w + nx]
                        sumR += (p shr 16) and 0xFF
                        sumG += (p shr 8) and 0xFF
                        sumB += p and 0xFF
                        count++
                    }
                }
                val a = pixels[y * w + x] and -0x1000000
                out[y * w + x] = a or
                    ((sumR / count) shl 16) or
                    ((sumG / count) shl 8) or
                    (sumB / count)
            }
        }
        small.setPixels(out, 0, w, 0, 0, w, h)
        return Bitmap.createScaledBitmap(small, input.width, input.height, true)
    }

    /** Parse blur radius (px) from backdrop-filter: blur(Npx) in CSS. */
    fun parseBlurRadius(css: String): Float {
        val match = Regex("backdrop-filter\\s*:\\s*blur\\(\\s*([\\d.]+)\\s*px\\)").find(css)
        return match?.groupValues?.get(1)?.toFloatOrNull() ?: 24f
    }

    companion object {
        const val ATTR_BACKDROP_BLUR = "${BrandConfig.ATTR_PREFIX}backdrop-blur"
    }
}
