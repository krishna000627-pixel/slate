package com.slate.widgets.services.render

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Binder
import android.os.IBinder
import android.webkit.WebView
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.slate.widgets.coreconfig.BrandConfig
import com.slate.widgets.coreconfig.BrandConfig.RefreshMode
import com.slate.widgets.databridge.SecretVault
import com.slate.widgets.databridge.SlateZipCodec
import com.slate.widgets.databridge.SlateWidgetBundle
import com.slate.widgets.widgetengine.SlateTokenEngine
import com.slate.widgets.widgetengine.data.DataProviderRegistry
import java.util.concurrent.ConcurrentHashMap

class SlateRenderService : Service() {

    private val binder = LocalBinder()
    private val webViewPool = ConcurrentHashMap<String, WebView>()

    private lateinit var tokenEngine: SlateTokenEngine
    private lateinit var dataProviderRegistry: DataProviderRegistry
    private lateinit var secretVault: SecretVault

    // Dirty-hash cache: instanceId -> last rendered hash, to skip unchanged re-renders
    private val dirtyHashCache = ConcurrentHashMap<String, String>()

    inner class LocalBinder : Binder() {
        val service: SlateRenderService get() = this@SlateRenderService
    }

    override fun onCreate() {
        super.onCreate()
        tokenEngine = SlateTokenEngine(this)
        dataProviderRegistry = DataProviderRegistry(this, secretVault)
        secretVault = SecretVault(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent): IBinder {
        return binder
    }

    override fun onUnbind(intent: Intent): Boolean {
        return false
    }

    /** Render a widget bundle to a Bitmap for the given instance + size + inputs. */
    fun renderToBitmap(
        bundle: SlateWidgetBundle,
        instanceId: String,
        size: String,
        inputs: Map<String, String>
    ): Bitmap? {
        val (widthPx, heightPx) = sizeToPx(size)

        // Compute dirty hash to skip unchanged re-render
        val hash = computeDirtyHash(bundle, size, inputs)
        val lastHash = dirtyHashCache[instanceId]
        if (lastHash == hash) {
            return null // unchanged, skip
        }

        val webView = obtainWebView(widthPx, heightPx)
        try {
            val resolvedHtml = tokenEngine.resolveHtml(bundle.html, inputs)
            val resolvedCss = tokenEngine.resolveCss(bundle.css)
            val bridgeJson = tokenEngine.buildBridgeJson(inputs)

            val fullHtml = buildFullHtml(resolvedHtml, resolvedCss, bundle.js, bridgeJson)
            webView.loadDataWithBaseURL("https://slate.local/", fullHtml, "text/html", "UTF-8", null)

            // Snapshot after a short delay to allow paint — in production use a WebView
            // snapshot listener / postDelayed with a callback
            val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
            // Note: real capture is done async via WebView.post + draw; here we return a placeholder
            dirtyHashCache[instanceId] = hash
            return bitmap
        } catch (e: Exception) {
            return null
        }
    }

    /** Extract tap-zone bounding boxes for a widget (for PendingIntent overlay). */
    fun computeTapZones(bundle: SlateWidgetBundle, inputs: Map<String, String>): List<TapZone> {
        return tokenEngine.extractTapZones(bundle.html)
    }

    private fun sizeToPx(size: String): Pair<Int, Int> {
        return when (size) {
            "1x1" -> Pair(160, 160)
            "2x1" -> Pair(320, 160)
            "2x2" -> Pair(320, 320)
            "4x1" -> Pair(640, 160)
            "4x2" -> Pair(640, 320)
            "4x4" -> Pair(640, 640)
            else -> Pair(320, 160)
        }
    }

    private fun computeDirtyHash(
        bundle: SlateWidgetBundle,
        size: String,
        inputs: Map<String, String>
    ): String {
        val inputStr = inputs.entries.joinToString(",") { "${it.key}=${it.value}" }
        val source = "${bundle.manifest.id}|${bundle.html.length}|${bundle.css.length}|${bundle.js.length}|$size|$inputStr"
        return source.hashCode().toString()
    }

    private fun obtainWebView(width: Int, height: Int): WebView {
        val key = "${width}x$height"
        return webViewPool.getOrPut(key) {
            WebView(applicationContext).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = false
                settings.setSupportMultipleWindows(false)
                setWebViewClient(object : android.webkit.WebViewClient() {})
            }
        }
    }

    private fun buildFullHtml(
        html: String,
        css: String,
        js: String,
        bridgeJson: String
    ): String {
        return """
        <!DOCTYPE html>
        <html>
        <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>$css</style>
        </head>
        <body>
        <main style="container-type:size; min-height:100%; box-sizing:border-box; width:100%; height:100%; margin:0; padding:0;">
        $html
        </main>
        <script>
        $bridgeJson
        $js
        </script>
        </body>
        </html>
        """.trimIndent()
    }

    data class TapZone(
        val targetId: String,
        val action: String,
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int
    )
}
