package com.slate.widgets.widgetengine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import android.view.WindowManager
import com.slate.widgets.coreconfig.BrandConfig

/**
 * Frosted-glass wallpaper blur: detect backdrop-blur-* classes or CSS
 * backdrop-filter: blur(Npx) and auto-crop + blur the wallpaper behind the
 * widget's exact screen coordinates.
 */
class WallpaperBlurCompositor(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    /** Returns a blurred Bitmap cropped to the widget's screen bounds, or null if unavailable. */
    fun blurBehindWidget(
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        blurRadius: Float = 24f
    ): Bitmap? {
        val wallpaper = context.window?.let { takeWallpaperSnapshot(it) } ?: return null
        if (wallpaper == null) return null

        val cropW = (right - left).coerceAtLeast(1)
        val cropH = (bottom - top).coerceAtLeast(1)

        val cropped = Bitmap.createBitmap(wallpaper, left, top, cropW, cropH)
        wallpaper.recycle()

        return blurBitmap(cropped, blurRadius)
    }

    private fun takeWallpaperSnapshot(display: android.view.Display): Bitmap? {
        try {
            val width = display.width
            val height = display.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            val wallpaper = context.wallpaperManager?.peekDrawable() ?: return null
            val rect = Rect(0, 0, width, height)
            wallpaper.setBounds(rect)
            wallpaper.draw(canvas)
            return bitmap
        } catch (e: Exception) {
            return null
        }
    }

    private fun blurBitmap(input: Bitmap, radius: Float): Bitmap {
        val output = Bitmap.createBitmap(input.width, input.height, Bitmap.Config.ARGB_8888)
        android.graphics.RenderScript.create(context)?.use { rs ->
            val allocIn = android.renderscript.Allocation.createFromBitmap(rs, input)
            val allocOut = android.renderscript.Allocation.createTyped(rs, allocIn.type)
            val script = android.renderscript.ScriptIntrinsicBlur.create(rs, android.renderscript.Element.U8_4(rs))
            script.setRadius(radius.coerceIn(0f, 25f))
            script.setInput(allocIn)
            script.forEach(allocOut)
            allocOut.copyTo(output)
        }
        return output
    }

    /** Parse blur radius (px) from backdrop-filter: blur(Npx) in CSS. */
    fun parseBlurRadius(css: String): Float {
        val regex = android.util.Pattern.compile("backdrop-filter\\s*:\\s*blur\\(\\s*([\\d.]+)\\s*px\\)")
        val matcher = regex.matcher(css)
        return if (matcher.find()) matcher.group(1).toFloatOrNull() ?: 24f else 24f
    }

    companion object {
        const val ATTR_BACKDROP_BLUR = "${BrandConfig.ATTR_PREFIX}backdrop-blur"
    }
}
