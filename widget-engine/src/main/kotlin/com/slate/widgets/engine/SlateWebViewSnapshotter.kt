package com.slate.widgets.engine

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.view.View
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
    private var lastHashes = mutableMapOf<String, String>()

    fun shouldRender(widgetKey: String, pkg: SlateWidgetPackage, snapshot: SlateTokenEngine.Snapshot, sizeKey: String): Boolean {
        val newHash = SlateTokenEngine.computeDirtyHash(pkg, snapshot, sizeKey)
        val changed = lastHashes[widgetKey] != newHash
        if (changed) lastHashes[widgetKey] = newHash
        return changed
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
                val webView = WebView(context.applicationContext).apply {
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    settings.javaScriptEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.domStorageEnabled = false
                    settings.databaseEnabled = false
                    layout(0, 0, widthPx.coerceAtLeast(1), heightPx.coerceAtLeast(1))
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
                                    View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
                                    View.MeasureSpec.makeMeasureSpec(heightPx, View.MeasureSpec.EXACTLY)
                                )
                                webView.layout(0, 0, widthPx, heightPx)
                                val bmp = Bitmap.createBitmap(
                                    widthPx.coerceAtLeast(1),
                                    heightPx.coerceAtLeast(1),
                                    Bitmap.Config.ARGB_8888
                                )
                                val canvas = Canvas(bmp)
                                webView.draw(canvas)
                                finish(bmp)
                            }.onFailure { finish(null) }
                        }, 160L)
                    }
                }

                val html = SlateHtmlRenderer.assembleDocument(pkg, snapshot, darkMode)
                webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                mainHandler.postDelayed({ finish(null) }, 4000L)
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }
}
