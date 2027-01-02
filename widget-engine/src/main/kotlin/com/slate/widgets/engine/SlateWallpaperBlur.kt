package com.slate.widgets.engine

import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import androidx.core.graphics.scale

/**
 * Composites a softly blurred wallpaper crop behind frosted-glass widgets
 * when CSS `backdrop-filter: blur(...)` or `backdrop-blur-*` classes are detected.
 */
object SlateWallpaperBlur {

    @SuppressLint("MissingPermission")
    fun compositeFrostedBackdrop(
        context: Context,
        foreground: Bitmap,
        cornerRadiusPx: Float = 44f
    ): Bitmap {
        val w = foreground.width.coerceAtLeast(1)
        val h = foreground.height.coerceAtLeast(1)
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)

        // Clip rounded widget bounds
        val clipPath = Path().apply {
            addRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), cornerRadiusPx, cornerRadiusPx, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        val backdrop = sampleBlurredWallpaper(context, w, h)
        if (backdrop != null) {
            canvas.drawBitmap(backdrop, 0f, 0f, null)
            // Soft cool slate scrim tuned for LCD readability over bright wallpapers
            canvas.drawColor(0x3814171D)
            backdrop.recycle()
        }
        canvas.drawBitmap(foreground, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        // Subtle crisp glass rim
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = 0x2EFFFFFF
        }
        canvas.drawRoundRect(
            RectF(1f, 1f, w - 1f, h - 1f),
            cornerRadiusPx,
            cornerRadiusPx,
            rimPaint
        )
        canvas.restore()
        return out
    }

    @SuppressLint("MissingPermission")
    private fun sampleBlurredWallpaper(context: Context, targetW: Int, targetH: Int): Bitmap? {
        return runCatching {
            val wm = WallpaperManager.getInstance(context)
            val drawable = wm.drawable ?: return null
            val raw = (drawable as? BitmapDrawable)?.bitmap ?: return null
            // Fast downsample + smooth upscale approximates a clean Gaussian frost with near-zero RAM
            val tinyW = (targetW / 18).coerceIn(10, 40)
            val tinyH = (targetH / 18).coerceIn(10, 40)
            val crop = Bitmap.createBitmap(
                raw,
                ((raw.width - targetW).coerceAtLeast(0)) / 2,
                ((raw.height - targetH).coerceAtLeast(0)) / 2,
                targetW.coerceAtMost(raw.width),
                targetH.coerceAtMost(raw.height)
            )
            val blurredSmall = crop.scale(tinyW, tinyH, filter = true)
            if (crop !== raw) crop.recycle()
            val result = blurredSmall.scale(targetW, targetH, filter = true)
            if (blurredSmall !== result) blurredSmall.recycle()
            result
        }.getOrNull()
    }
}
