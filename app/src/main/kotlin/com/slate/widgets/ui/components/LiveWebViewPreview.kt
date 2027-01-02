package com.slate.widgets.ui.components

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.slate.widgets.data.SlateTokenEngine
import com.slate.widgets.engine.SlateHtmlRenderer
import com.slate.widgets.model.SlateWidgetPackage
import com.slate.widgets.ui.theme.SlateColors
import com.slate.widgets.ui.theme.SlateMonoFont

/**
 * Reliable sandboxed WebView preview rendering actual widget HTML/CSS/JS + live {{tokens}}.
 * - Uses default layer type (fixes blank transparent boxes on Android 12–15 GPUs).
 * - Smooth fade-in on load with loading indicator.
 * - Live error pill + console callback for JS debugging.
 * - Routes `window.slate.setInput(k, v)` through `onInputChanged` for real interactive state.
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
    onInputChanged: (String, String) -> Unit = { _, _ -> },
    onConsoleMessage: (String) -> Unit = {},
    onJsError: (String) -> Unit = {}
) {
    val structuralKey = remember(
        widget.manifest.id,
        widget.manifest.accentHex,
        widget.html,
        widget.css,
        widget.js,
        widget.updatedAtMillis,
        snapshot.displayValues["time"],
        snapshot.displayValues["battery-pct"],
        snapshot.displayValues["temp"],
        darkMode
    ) {
        listOf(
            widget.manifest.id,
            widget.manifest.accentHex,
            widget.html,
            widget.css,
            widget.js,
            widget.updatedAtMillis,
            snapshot.displayValues["time"],
            snapshot.displayValues["battery-pct"],
            snapshot.displayValues["temp"],
            darkMode
        ).joinToString("::")
    }

    val htmlDoc = remember(
        structuralKey,
        widget.inputValues.entries.sortedBy { it.key }.joinToString("|") { "${it.key}=${it.value}" }
    ) {
        SlateHtmlRenderer.assembleDocument(widget, snapshot, darkMode)
    }

    val currentAction by rememberUpdatedState(onActionTriggered)
    val currentInput by rememberUpdatedState(onInputChanged)
    val currentConsole by rememberUpdatedState(onConsoleMessage)
    val currentError by rememberUpdatedState(onJsError)

    var isLoading by remember { mutableStateOf(true) }
    var hasLoadedOnce by remember(widget.manifest.id) { mutableStateOf(false) }
    var lastError by remember(structuralKey) { mutableStateOf<String?>(null) }
    // Track structural key so rapid JS taps (setInput) update DOM + Room WITHOUT reloading WebView
    var lastLoadedStructuralKey by remember(widget.manifest.id) { mutableStateOf("") }
    var lastJsInputTs by remember(widget.manifest.id) { mutableStateOf(0L) }

    val webAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isLoading && !hasLoadedOnce) 0.15f else 1f,
        animationSpec = tween(durationMillis = 200),
        label = "webview_fade"
    )

    Box(modifier = modifier.background(SlateColors.SurfaceCard.copy(alpha = 0.45f))) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = webAlpha },
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    // Avoid forcing LAYER_TYPE_HARDWARE here — it blanks clipped transparent WebViews on some GPUs
                    setBackgroundColor(Color.TRANSPARENT)
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    overScrollMode = WebView.OVER_SCROLL_NEVER
                    isEnabled = interactive
                    isClickable = interactive
                    isFocusable = interactive
                    isFocusableInTouchMode = interactive
                    if (!interactive) {
                        setOnTouchListener { _, _ -> false }
                    }
                    settings.apply {
                        javaScriptEnabled = true
                        allowFileAccess = false
                        allowContentAccess = false
                        domStorageEnabled = false
                        databaseEnabled = false
                        cacheMode = WebSettings.LOAD_NO_CACHE
                        textZoom = 100
                        useWideViewPort = true
                        loadWithOverviewMode = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    }
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            view?.post {
                                isLoading = false
                                hasLoadedOnce = true
                                view.requestLayout()
                                view.invalidate()
                            }
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onConsoleMessage(msg: ConsoleMessage): Boolean {
                            val formatted = "[${msg.messageLevel()}] L${msg.lineNumber()}: ${msg.message()}"
                            post {
                                currentConsole(formatted)
                                if (msg.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                                    lastError = msg.message()
                                    currentError(formatted)
                                }
                            }
                            return true
                        }
                    }
                    addJavascriptInterface(
                        object {
                            @JavascriptInterface
                            fun triggerAction(action: String) {
                                post { currentAction(action) }
                            }

                            @JavascriptInterface
                            fun setInput(key: String, value: String) {
                                post {
                                    lastJsInputTs = System.currentTimeMillis()
                                    currentInput(key, value)
                                }
                            }

                            @JavascriptInterface
                            fun onError(message: String) {
                                post {
                                    lastError = message
                                    currentConsole("[ERROR] $message")
                                    currentError(message)
                                }
                            }
                        },
                        "SlateNativeBridge"
                    )
                    lastLoadedStructuralKey = structuralKey
                    tag = htmlDoc
                    loadDataWithBaseURL("https://slate.local/", htmlDoc, "text/html", "UTF-8", null)
                }
            },
            update = { webView ->
                webView.isEnabled = interactive
                webView.isClickable = interactive
                webView.setOnTouchListener(if (!interactive) { _, _ -> false } else null)
                val structureChanged = lastLoadedStructuralKey != structuralKey
                val recentJsTap = (System.currentTimeMillis() - lastJsInputTs) < 1500L
                if (webView.tag != htmlDoc && (structureChanged || !recentJsTap)) {
                    if (!hasLoadedOnce) isLoading = true
                    lastLoadedStructuralKey = structuralKey
                    webView.tag = htmlDoc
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

        AnimatedVisibility(
            visible = isLoading && !hasLoadedOnce,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = SlateColors.AccentLavender
            )
        }

        lastError?.let { err ->
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SlateColors.ErrorTint.copy(alpha = 0.94f))
                    .clickable { lastError = null }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    Icons.Rounded.ErrorOutline,
                    contentDescription = "JS error",
                    tint = SlateColors.ErrorRed,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = err,
                    color = SlateColors.ErrorRed,
                    fontFamily = SlateMonoFont,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
