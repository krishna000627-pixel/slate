package com.slate.widgets.engine

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.slate.widgets.data.SlateTokenEngine
import com.slate.widgets.model.SlateWidgetPackage
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Reusable headless sandboxed WebView snapshotter for rich HTML/CSS/SVG widgets.
 * Skips re-rendering when the dirty hash matches the last rendered frame.
 */
object SlateWebViewSnapshotter {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val lastHashes = mutableMapOf<String, String>()

    fun shouldRender(widgetKey: String, pkg: SlateWidgetPackage, snapshot: SlateTokenEngine.Snapshot, sizeKey: String): Boolean {
        val newHash = SlateTokenEngine.computeDirtyHash(pkg, snapshot, sizeKey)
        val changed = lastHashes[widgetKey] != newHash
        if (changed) lastHashes[widgetKey] = newHash
        return changed
    }

    fun invalidate(widgetKey: String) {
        lastHashes.remove(widgetKey)
    }

    @SuppressLint("SetJavaScriptEnabled")
    suspend fun captureBitmap(
        context: Context,
        pkg: SlateWidgetPackage,
        snapshot: SlateTokenEngine.Snapshot,
        widthPx: Int,
        heightPx: Int,
        darkMode: Boolean = true
    ): Bitmap? = suspendCancellableCoroutine { cont ->
        mainHandler.post {
            runCatching {
                val widthSafe = widthPx.coerceIn(180, 1280)
                val heightSafe = heightPx.coerceIn(180, 1280)
                val webView = WebView(context.applicationContext).apply {
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    settings.apply {
                        javaScriptEnabled = true
                        allowFileAccess = false
                        allowContentAccess = false
                        domStorageEnabled = false
                        databaseEnabled = false
                        cacheMode = WebSettings.LOAD_NO_CACHE
                        textZoom = 100
                        useWideViewPort = true
                    }
                    measure(
                        View.MeasureSpec.makeMeasureSpec(widthSafe, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(heightSafe, View.MeasureSpec.EXACTLY)
                    )
                    layout(0, 0, widthSafe, heightSafe)
                }

                var completed = false
                val finish = { bmp: Bitmap? ->
                    if (!completed) {
                        completed = true
                        runCatching { webView.destroy() }
                        if (cont.isActive) cont.resume(bmp)
                    }
                }

                webView.webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        mainHandler.postDelayed({
                            runCatching {
                                webView.measure(
                                    View.MeasureSpec.makeMeasureSpec(widthSafe, View.MeasureSpec.EXACTLY),
                                    View.MeasureSpec.makeMeasureSpec(heightSafe, View.MeasureSpec.EXACTLY)
                                )
                                webView.layout(0, 0, widthSafe, heightSafe)
                                val bmp = Bitmap.createBitmap(widthSafe, heightSafe, Bitmap.Config.ARGB_8888)
                                val canvas = Canvas(bmp)
                                webView.draw(canvas)
                                finish(bmp)
                            }.onFailure { finish(null) }
                        }, 300L)
                    }
                }

                val html = SlateHtmlRenderer.assembleDocument(pkg, snapshot, darkMode)
                webView.loadDataWithBaseURL("https://slate.local/", html, "text/html", "UTF-8", null)
                mainHandler.postDelayed({ finish(null) }, 4500L)
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }
}
