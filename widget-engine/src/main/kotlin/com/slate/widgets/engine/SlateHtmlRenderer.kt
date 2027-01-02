package com.slate.widgets.engine

import android.util.Base64
import com.slate.widgets.config.BrandConfig
import com.slate.widgets.data.SlateTokenEngine
import com.slate.widgets.model.SlateWidgetPackage

/**
 * Sandboxed HTML document assembler for both live Compose previews and headless WebView snapshots.
 * - Automatically inlines ZIP `assets/` images as base64 data URIs.
 * - Hides empty or broken `<img>` elements so broken-image icons never appear.
 */
object SlateHtmlRenderer {

    fun assembleDocument(
        pkg: SlateWidgetPackage,
        snapshot: SlateTokenEngine.Snapshot,
        darkMode: Boolean = true
    ): String {
        val rawHtml = SlateTokenEngine.resolveTemplate(pkg.html, pkg, snapshot)
        val rawCss = SlateTokenEngine.resolveTemplate(pkg.css, pkg, snapshot)
        val resolvedHtml = inlineAssets(rawHtml, pkg.assets)
        val resolvedCss = inlineAssets(rawCss, pkg.assets)
        val resolvedJs = SlateTokenEngine.resolveTemplate(pkg.js, pkg, snapshot)
            .replace("</script", "<\\/script", ignoreCase = true)
        val cssVars = SlateTokenEngine.buildCssVariables(pkg, snapshot)
        val jsBootstrap = SlateTokenEngine.buildJsBridgeBootstrap(pkg, snapshot)
        val themeClass = if (darkMode) "dark" else "light"

        return """
            <!doctype html>
            <html class="$themeClass">
            <head>
              <meta charset="utf-8"/>
              <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no"/>
              <style>
                html, body {
                  margin: 0;
                  padding: 0;
                  width: 100vw;
                  height: 100vh;
                  min-height: 100%;
                  background: transparent;
                  font-family: -apple-system, Roboto, "Inter", sans-serif;
                  -webkit-font-smoothing: antialiased;
                  overflow: hidden;
                  user-select: none;
                  -webkit-tap-highlight-color: transparent;
                }
                * { box-sizing: border-box; }
                img:not([src]), img[src=""], img[data-slate-broken="1"] {
                  display: none !important;
                }
                main {
                  width: 100%;
                  height: 100%;
                  min-height: 100%;
                  box-sizing: border-box;
                  overflow: hidden;
                }
                $cssVars
                $resolvedCss
              </style>
            </head>
            <body>
              $resolvedHtml
              <script>
                window.onerror = function(msg, src, line) {
                  if (window.SlateNativeBridge && window.SlateNativeBridge.onError) {
                    window.SlateNativeBridge.onError("L" + line + ": " + String(msg));
                  }
                };
                window.onunhandledrejection = function(e) {
                  if (window.SlateNativeBridge && window.SlateNativeBridge.onError) {
                    window.SlateNativeBridge.onError(String(e && e.reason ? e.reason : e));
                  }
                };
                // Hide any unresolvable or empty <img> tags so broken image icons never show
                document.addEventListener('error', function(e) {
                  if (e && e.target && e.target.tagName === 'IMG') {
                    e.target.setAttribute('data-slate-broken', '1');
                    e.target.style.display = 'none';
                  }
                }, true);
                document.querySelectorAll('img').forEach(function(img) {
                  var s = (img.getAttribute('src') || '').trim();
                  if (!s || s.indexOf('{{') !== -1 || (img.complete && img.naturalWidth === 0)) {
                    img.setAttribute('data-slate-broken', '1');
                    img.style.display = 'none';
                  }
                });
                $jsBootstrap
                document.addEventListener('click', function(e) {
                  var el = e.target.closest('[${BrandConfig.ATTR_ACTION}]');
                  if (el) {
                    var action = el.getAttribute('${BrandConfig.ATTR_ACTION}');
                    if (action && action !== 'block-open' && window.SlateNativeBridge && window.SlateNativeBridge.triggerAction) {
                      window.SlateNativeBridge.triggerAction(action);
                    }
                  }
                });
                try {
                  $resolvedJs
                } catch (err) {
                  if (window.SlateNativeBridge && window.SlateNativeBridge.onError) {
                    window.SlateNativeBridge.onError(String(err));
                  }
                }
              </script>
            </body>
            </html>
        """.trimIndent()
    }

    private fun inlineAssets(source: String, assets: Map<String, ByteArray>): String {
        if (assets.isEmpty() || source.isBlank()) return source
        var out = source
        assets.forEach { (rawPath, bytes) ->
            if (bytes.isEmpty()) return@forEach
            val lower = rawPath.lowercase()
            val mime = when {
                lower.endsWith(".svg") -> "image/svg+xml"
                lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
                lower.endsWith(".webp") -> "image/webp"
                lower.endsWith(".gif") -> "image/gif"
                else -> "image/png"
            }
            val dataUri = "data:$mime;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
            val cleanPath = rawPath.removePrefix("/")
            val fileName = cleanPath.substringAfterLast('/')
            out = out.replace(cleanPath, dataUri)
            if (fileName != cleanPath && fileName.length >= 4) {
                out = out.replace("assets/$fileName", dataUri)
            }
        }
        return out
    }

    /** Detects declarative frosted glass intent in widget HTML/CSS. */
    fun requestsBackdropBlur(pkg: SlateWidgetPackage): Boolean {
        val combined = "${pkg.html}\n${pkg.css}"
        return combined.contains("backdrop-filter", ignoreCase = true) ||
            combined.contains("backdrop-blur-", ignoreCase = true)
    }
}
