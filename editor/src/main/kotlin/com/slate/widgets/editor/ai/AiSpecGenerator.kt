package com.slate.widgets.editor.ai

import com.slate.widgets.coreconfig.BrandConfig
import com.slate.widgets.coremodel.WidgetManifest

/** Generates slate-ai-spec.txt so users can build .slate widgets with any external AI. */
object AiSpecGenerator {
    fun generate(manifest: WidgetManifest): String {
        return """
        # Slate AI Widget Spec — ${manifest.name}
        # Use this file with any AI (Gemini, OpenAI, OpenRouter, Ollama) to generate .slate widgets.
        # Feed this spec + your app context to the AI, then paste the result into Slate's Code IDE.

        ## Format
        - Package: ${BrandConfig.PACKAGE_ID}
        - File extension: ${BrandConfig.FILE_EXT} (ZIP archive, no wrapper folder)
        - MIME type: ${BrandConfig.MIME_TYPE}
        - Deep link: ${BrandConfig.DEEP_LINK_SCHEME}://${BrandConfig.DEEP_LINK_HOST}${BrandConfig.DEEP_LINK_IMPORT_PATH}

        ## Archive entries (ZIP root)
        - manifest.json    : widget metadata (schemaVersion 1)
        - widget.html      : single <main> fragment ONLY — no <html>/<head>/<body>/<style>/<script>/<link>/<meta>/<title>
        - widget.css       : responsive CSS with cqmin fluid typography, html.light/html.dark, @media (sm|md|lg)
        - widget.js        : classic JS only — no import/export, no setInterval, no localStorage/sessionStorage
        - inputs.json      : user inputs schema (max ${BrandConfig.MAX_INPUTS} inputs)
        - preview.png      : optional thumbnail
        - assets/          : local images referenced as assets/name.png

        ## Manifest schema
        {
          "format": "slate-widget",
          "schemaVersion": 1,
          "id": "uuid",
          "name": "${manifest.name}",
          "author": "",
          "version": "${manifest.version}",
          "defaultSize": "${manifest.defaultSize}",
          "supportedSizes": ${manifest.supportedSizes},
          "permissions": ${manifest.permissions},
          "refreshMode": "${manifest.refreshMode}",
          "allowRemix": ${manifest.allowRemix}
        }

        ## widget.html requirements
        - Root element must be <main>
        - Add container-type: size; min-height: 100%; box-sizing: border-box; on <main>
        - Use {{token}} placeholders for live data (e.g. {{battery-pct}}, {{time}}, {{date}})
        - Use data-slate-action="..." for tap actions (max ${BrandConfig.MAX_TAP_TARGETS} targets)
        - Supported actions: refresh, play-pause, next, previous, timer-start, timer-pause, timer-reset, timer-toggle, torch, open-url, open-app:<pkg>, api:<id>, text-input:<name>, broadcast:<name>, tone:<name>

        ## widget.js constraints
        - Classic JS only (no ES modules)
        - Stateless on every run — no setInterval, localStorage, or sessionStorage
        - Persist interactive state via window.slate.setInput(key, value)
        - Read inputs via window.slate.data["key"]
        - Bridge object: window.slate

        ## widget.css tokens
        - var(--battery)  : 0.0–1.0 float
        - var(--dark)     : 0.0 or 1.0
        - var(--accent)   : Material You accent color
        - var(--surface)  : surface color
        - var(--on-surface): on-surface color
        - Use html.light / html.dark for theme variants
        - Use @media (max-width: 320px) etc. for size breakpoints (sm, md, lg)

        ## Live Web Data (HTTPS-only JSON & RSS/Atom)
        - Slate fetches HTTPS JSON and RSS/Atom feeds on battery-aware schedules with domain caching.
        - Endpoints are configured per widget in the Keystore vault:
            feed_url:<instanceId>       -> RSS/Atom URL (exposes {{rss-title-1}}, {{rss-link-1}}, {{rss-desc-1}}, {{rss-date-1}}, {{rss-count}})
            feed_url:<instanceId>:news  -> RSS/Atom URL (exposes {{news-title-1}}, {{news-link-1}}, ...)
            api_url:<instanceId>:<id>   -> JSON API URL (flattened to {{api.<id>.field}} dot-notation tokens)
        - API keys/secrets are NEVER written in code or exports. Use {{secret:key}} inside endpoint URLs/headers;
          Slate substitutes the value from the encrypted Keystore vault at fetch time.
        - Weather + AQI are built in via HTTPS Open-Meteo: {{weather.temperature_2m}} (or {{weather}}), {{aqi}}.
        - Offline fallback: last cached snapshot is served automatically, so widgets never go blank.
        - Tap actions can trigger a fetch via data-slate-action="api:<id>"; results broadcast a widget refresh.
        - Never use http:// — Slate rejects non-HTTPS endpoints (linter code insecure-http).
        - Never hardcode API keys in widget.js/css/html (linter code secret-leak).

        ## Permissions (declare only what you use)
        battery, weather, media, notifications, calendar, location, health, sensors, network

        ## Example
        {{"widget.html": "<main><div>{{time}}</div></main>", "widget.css": "main{...}", "widget.js": "// ...", "inputs.json": []}}

        ## Refresh modes
        on-tap | battery-saver (60m) | balanced (15m) | charging-live

        ## Generated by Slate — ${BrandConfig.APP_NAME} ${manifest.version}
        """.trimStart()
    }
}
