package com.slate.widgets.ui.components

import android.annotation.SuppressLint
import android.graphics.Color
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.slate.widgets.data.SlateTokenEngine
import com.slate.widgets.engine.SlateHtmlRenderer
import com.slate.widgets.model.SlateWidgetPackage

/**
 * Real live sandboxed WebView preview rendering actual widget HTML/CSS/JS + live {{tokens}}.
 * Re-renders whenever the widget source, inputs, accent, or snapshot hash changes.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SlateLiveWebViewPreview(
    widget: SlateWidgetPackage,
    snapshot: SlateTokenEngine.Snapshot,
    modifier: Modifier = Modifier,
    darkMode: Boolean = true,
    onActionTriggered: (String) -> Unit = {},
    onJsError: (String) -> Unit = {}
) {
    val htmlDoc = remember(
        widget.manifest.id,
        widget.manifest.accentHex,
        widget.html,
        widget.css,
        widget.js,
        widget.inputValues,
        snapshot,
        darkMode
    ) {
        SlateHtmlRenderer.assembleDocument(widget, snapshot, darkMode)
    }

    var webViewRef: WebView? = remember { null }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                setBackgroundColor(Color.TRANSPARENT)
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                settings.javaScriptEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.domStorageEnabled = false
                settings.databaseEnabled = false
                settings.useWideViewPort = false
                settings.loadWithOverviewMode = false
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                addJavascriptInterface(
                    object {
                        @JavascriptInterface
                        fun triggerAction(action: String) {
                            post { onActionTriggered(action) }
                        }

                        @JavascriptInterface
                        fun setInput(key: String, value: String) {
                            post { onActionTriggered("input:$key=$value") }
                        }

                        @JavascriptInterface
                        fun onError(message: String) {
                            post { onJsError(message) }
                        }
                    },
                    "SlateNativeBridge"
                )
                tag = htmlDoc.hashCode()
                loadDataWithBaseURL(null, htmlDoc, "text/html", "UTF-8", null)
                webViewRef = this
            }
        },
        update = { webView ->
            webViewRef = webView
            val nextTag = htmlDoc.hashCode()
            if (webView.tag != nextTag) {
                webView.tag = nextTag
                webView.loadDataWithBaseURL(null, htmlDoc, "text/html", "UTF-8", null)
            }
        }
    )

    DisposableEffect(Unit) {
        onDispose {
            runCatching { webViewRef?.destroy() }
        }
    }
}
