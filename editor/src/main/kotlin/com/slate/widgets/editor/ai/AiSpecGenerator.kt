package com.slate.widgets.editor.ai

import com.slate.widgets.coreconfig.BrandConfig
import com.slate.widgets.coremodel.WidgetManifest

/**
 * Generates a SHORT, copy-ready prompt for any AI.
 * The highly detailed specification is hosted on the web at BrandConfig.SPEC_RAW_URL,
 * so this stays lean and paste-friendly.
 */
object AiSpecGenerator {
    fun generate(manifest: WidgetManifest): String {
        return """
        # Slate Widget Prompt (${manifest.name}, ${manifest.defaultSize})

        First read the full Slate spec: ${BrandConfig.SPEC_RAW_URL}
        Then generate a ${manifest.defaultSize} widget named "${manifest.name}" using my request.

        Output 5 files (exact names):
        - manifest.json (format: slate-widget, schemaVersion: 1, defaultSize: "${manifest.defaultSize}")
        - widget.html  — single <main> fragment ONLY; no <html>/<head>/<body>/<style>/<script>; add container-type:size; min-height:100%; box-sizing:border-box
        - widget.css   — cqmin typography, html.light/html.dark, var(--battery) 0.0–1.0, var(--accent)
        - widget.js    — classic JS only; NO import/export, setInterval, localStorage, sessionStorage; state via window.slate.setInput()
        - inputs.json  — max 16 inputs (text, number, toggle, select, color, date, timezone, url, image, list, secret)

        Tokens resolve identically as {{battery-pct}}, window.slate.batteryPct, and var(--battery).
        Live HTTPS JSON / RSS / Atom supported via {{rss-title-1}}, {{api.id.field}}, {{weather}}, {{aqi}}, {{secret:key}} (vault only, never hardcoded).
        Actions: data-slate-action="refresh|play-pause|open-url:|open-app:|api:|text-input:|broadcast:|block-open" (max 10 targets).
        HTTPS only; no plaintext API keys.

        Return each file under its exact filename so I can paste into Slate's Code IDE or save as a .slate ZIP.
        """.trimStart()
    }
}
