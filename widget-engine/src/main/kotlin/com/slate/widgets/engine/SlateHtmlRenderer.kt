package com.slate.widgets.engine

import com.slate.widgets.config.BrandConfig
import com.slate.widgets.data.SlateTokenEngine
import com.slate.widgets.model.SlateWidgetPackage

/**
 * Sandboxed HTML document assembler for both live Compose previews and headless WebView snapshots.
 */
object SlateHtmlRenderer {

    fun assembleDocument(
        pkg: SlateWidgetPackage,
        snapshot: SlateTokenEngine.Snapshot,
        darkMode: Boolean = true
    ): String {
        val resolvedHtml = SlateTokenEngine.resolveTemplate(pkg.html, pkg, snapshot)
        val resolvedCss = SlateTokenEngine.resolveTemplate(pkg.css, pkg, snapshot)
        val resolvedJs = SlateTokenEngine.resolveTemplate(pkg.js, pkg, snapshot)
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
                  width: 100%;
                  height: 100%;
                  background: transparent;
                  font-family: -apple-system, Roboto, "Inter", sans-serif;
                  overflow: hidden;
                  user-select: none;
                  -webkit-tap-highlight-color: transparent;
                }
                * { box-sizing: border-box; }
                main { width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; }
                $cssVars
                $resolvedCss
              </style>
            </head>
            <body>
              $resolvedHtml
              <script>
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

    /** Detects declarative frosted glass intent in widget HTML/CSS. */
    fun requestsBackdropBlur(pkg: SlateWidgetPackage): Boolean {
        val combined = "${pkg.html}\n${pkg.css}"
        return combined.contains("backdrop-filter", ignoreCase = true) ||
            combined.contains("backdrop-blur-", ignoreCase = true)
    }
}
