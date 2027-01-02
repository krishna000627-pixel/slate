package com.slate.widgets.ui.components

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.slate.widgets.data.SlateTokenEngine
import com.slate.widgets.engine.SlateHtmlRenderer
import com.slate.widgets.model.SlateWidgetPackage

/**
 * Live sandboxed WebView preview rendering actual widget HTML/CSS/JS + live {{tokens}}.
 * Re-renders whenever the widget source, inputs, accent, or snapshot hash changes.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SlateLiveWebViewPreview(
    widget: SlateWidgetPackage,
    snapshot: SlateTokenEngine.Snapshot,
    modifier: Modifier = Modifier,
    darkMode: Boolean = true,
    interactive: Boolean = true,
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

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(Color.TRANSPARENT)
                    setLayerType(View.LAYER_TYPE_HARDWARE, null)
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    overScrollMode = View.OVER_SCROLL_NEVER
                    isEnabled = interactive
                    isClickable = interactive
                    isFocusable = interactive
                    isFocusableInTouchMode = interactive
                    if (!interactive) {
                        setOnTouchListener { _, _ -> false }
                    }
                    settings.javaScriptEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.domStorageEnabled = false
                    settings.databaseEnabled = false
                    settings.cacheMode = WebSettings.LOAD_NO_CACHE
                    settings.textZoom = 100
                    settings.useWideViewPort = false
                    settings.loadWithOverviewMode = false
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            view?.post {
                                view.requestLayout()
                                view.invalidate()
                            }
                        }
                    }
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
                    loadDataWithBaseURL("https://slate.local/", htmlDoc, "text/html", "UTF-8", null)
                }
            },
            update = { webView ->
                webView.isEnabled = interactive
                webView.isClickable = interactive
                val nextTag = htmlDoc.hashCode()
                if (webView.tag != nextTag) {
                    webView.tag = nextTag
                    webView.loadDataWithBaseURL("https://slate.local/", htmlDoc, "text/html", "UTF-8", null)
                }
            },
            onRelease = { webView ->
                runCatching {
                    webView.stopLoading()
                    webView.removeJavascriptInterface("SlateNativeBridge")
                    webView.destroy()
                }
            }
        )
    }
}
