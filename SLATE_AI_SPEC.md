# Slate — Master AI Widget Generation Prompt & Specification

> Copy this entire file and paste it into **any AI** (Gemini, Claude, ChatGPT, OpenRouter, Ollama) along with your widget request. Slate is brand-exclusive: `.slate`, `window.slate`, `data-slate-*`, `slate-ai-spec.txt`. No third-party app names, no paywalls or upsell banners.

---

## 0. Brand & Contract Constants (`BrandConfig`)

| Constant | Value |
|----------|-------|
| `APP_NAME` | `Slate` |
| `PACKAGE_ID` | `com.slate.widgets` |
| `FILE_EXT` | `.slate` (ZIP archive, custom extension) |
| `BACKUP_EXT` | `.slate-backup.zip` (full workspace backup) |
| `MIME_TYPE` | `application/vnd.slate.widget+zip` |
| `DEEP_LINK_SCHEME` | `slate` (`slate://com.slate.widgets/import?payload=...`) |
| `ATTR_PREFIX` | `data-slate-` |
| `JS_BRIDGE` | `window.slate` |
| `SPEC_FILENAME` | `slate-ai-spec.txt` |

All filenames, MIME types, attributes, deep links, and services derive from these constants.

---

## 1. `.slate` Package Format (ZIP root — NO wrapper folder)

A `.slate` file is a ZIP archive with these entries at the root:

| Entry | Required | Description |
|-------|----------|-------------|
| `manifest.json` | Yes | Metadata (schemaVersion 1) |
| `widget.html` | Yes | Single `<main>` fragment ONLY |
| `widget.css` | Yes | Responsive CSS with `cqmin`, Material You tokens |
| `widget.js` | Yes | Classic JS only, stateless on every run |
| `inputs.json` | Yes | User-editable input schema |
| `preview.png` | Optional | Auto-generated thumbnail |
| `assets/name.png` | Optional | Local images referenced as `assets/name.png` |

### `manifest.json` schema

```json
{
  "format": "slate-widget",
  "schemaVersion": 1,
  "id": "uuid",
  "name": "My Widget",
  "author": "",
  "version": "1.0.0",
  "defaultSize": "4x2",
  "supportedSizes": ["1x1", "2x1", "2x2", "4x1", "4x2", "4x4"],
  "permissions": ["battery", "weather", "media"],
  "refreshMode": "balanced",
  "allowRemix": true
}
```

Refresh modes: `on-tap` | `battery-saver` (60m) | `balanced` (15m) | `charging-live`.

### `widget.html` rules

- **Only a single `<main>` fragment.** Forbidden: `<html>`, `<head>`, `<body>`, `<style>`, `<script>`, `<link>`, `<meta>`, `<title>` (linter code: `shell-tag`).
- `<main>` must have `container-type: size; min-height: 100%; box-sizing: border-box;`.
- Live values use `{{token}}` placeholders, e.g. `{{battery-pct}}`, `{{time}}`, `{{date}}`, `{{weather}}`, `{{aqi}}`, `{{rss-title-1}}`.
- Tap actions use `data-slate-action="..."`. Maximum **10 tap targets** (`tap-limit`). Put `data-slate-action="block-open"` on `<main>` to prevent accidental launches on empty space.
- Declarative scrolling/stacking: `data-slate-scroll="list"`, `data-slate-stack` (mapped to native `RemoteViews` collections — never JS touch listeners).
- Visual block sync: `data-slate-block-id` markers with the Visual Blocks editor.

### `widget.css` rules

- Fluid typography with `cqmin` (container query units).
- Theme variants: `html.light` / `html.dark`.
- Responsive breakpoints: `@media (max-width: 320px)` etc. for `sm`, `md`, `lg` so one widget adapts when resized (`1x1`, `2x1`, `2x2`, `4x1`, `4x2`, `4x4`).
- Material You tonal tokens: `--md-primary`, `--md-surface`, `--md-on-surface`, etc.
- Slate normalized CSS variables: `var(--battery)` → `0.0–1.0` float for rings/progress bars, `var(--dark)` → `0.0/1.0`, `var(--accent)`, `var(--surface)`, `var(--on-surface)`.
- Frosted glass: `backdrop-filter: blur(Npx)` or `data-slate-backdrop-blur` → Slate auto-crops + blurs the wallpaper behind the widget's exact screen coordinates.

### `widget.js` rules

- **Classic JS only** — no ES `import`/`export` (`classic-script`).
- **Stateless on every run** — no `setInterval`, no `localStorage`, no `sessionStorage` (`classic-script`).
- Persist interactive state via `window.slate.setInput(key, value)`.
- Read inputs via `window.slate.data["key"]` or `window.slate.<camelCaseKey>`.
- Read system tokens via `window.slate.batteryPct`, `window.slate.time`, etc.
- Security: never hardcode API keys (`secret-leak`), never use `http://` (`insecure-http`).

### `inputs.json` rules

Max **16 inputs**, 12 fields per list item, 50 list items, 16 select options.
Types: `text`, `number`, `toggle`, `select`, `color`, `date`, `timezone`, `url`, `image`, `list`, `secret`.

```json
[
  { "key": "city", "label": "City", "type": "text", "defaultValue": "New Delhi" },
  { "key": "unit", "label": "Units", "type": "select", "defaultValue": "C", "options": ["C", "F"] }
]
```

---

## 2. Unified Three-Spelling Token Engine (`SlateTokenEngine`)

Every live value resolves identically in three places:

| Surface | Example | Resolves to |
|---------|---------|-------------|
| HTML / CSS / JS token | `{{battery-pct}}` | `"85%"` |
| JS bridge property | `window.slate.batteryPct` | `"85%"` |
| CSS normalized variable | `var(--battery)` | `0.85` (0.0–1.0 float) |

Raw keys are also available at `window.slate.data["events-today"]`. Unpermitted or unavailable tokens resolve cleanly to `""`.

### Permission-gated data providers

Only permissions declared in `manifest.json` are requested at runtime:

- **Time & Calendar**: local/world clocks, day progress, next alarm, `CalendarContract` agenda (`next-event`, `agenda-1..10`, `free-until`).
- **Device & Battery**: battery %, charging, temp, voltage, health, cycles, storage, RAM, screen time & top apps (`UsageStatsManager`), OS/device info.
- **Web, Weather & RSS**: HTTPS-only JSON / RSS 2.0 / Atom fetcher with domain caching, automatic `{{secret:key}}` substitution from the Android Keystore vault, and offline fallback to the last cached snapshot (see §3).
- **Media, Notifications & Connectivity**: now playing, unread counts/icons (**never read or expose private message text**), Wi-Fi/cellular/VPN/data usage, connected Bluetooth devices & earbuds battery.
- **Health & Sensors**: optional Health Connect (steps, sleep, HR, HRV, hydration) and basic sensors (light, pressure, heading).
- **Theme & Material You**: `dark-mode`, `font-scale`, `accent`, `wallpaper-primary/secondary/tertiary`, and tonal variables.

---

## 3. Live Web Data: HTTPS JSON, RSS/Atom, Secrets & Caching

Slate supports live web data in widgets — no proxy required.

### Endpoint configuration (stored in the encrypted Keystore vault)

| Vault key | Purpose | Exposed tokens |
|-----------|---------|----------------|
| `feed_url:<instanceId>` | RSS/Atom feed URL | `{{rss-title-1}}`, `{{rss-link-1}}`, `{{rss-desc-1}}`, `{{rss-date-1}}`, `{{rss-count}}` (up to 10 items) |
| `feed_url:<instanceId>:<prefix>` | Named RSS/Atom feed | `{{<prefix>-title-1}}`, `{{<prefix>-link-1}}`, ... |
| `api_url:<instanceId>:<id>` | JSON API endpoint | Flattened dot-notation `{{api.<id>.field}}` (nested objects flattened up to depth 4) |

### Secrets

- **Never** hardcode API keys in `widget.html`, `widget.css`, `widget.js`, or `inputs.json` (`secret-leak` linter error).
- Put keys in the Keystore vault and reference them inside endpoint URLs/headers as `{{secret:key}}`.
- Slate substitutes them at fetch time; secrets are never written to the cache, `.slate` exports, or `.slate-backup.zip`.
- Example vault URL: `https://api.weather.com/v1?apikey={{secret:weather_key}}&q=London`

### Security, caching & offline behavior

- **HTTPS only** — `http://` is rejected by the fetcher and flagged by the linter (`insecure-http`).
- URL + domain disk cache with TTL matching the widget's refresh mode.
- On network failure or offline, the last cached snapshot is served automatically so widgets never go blank.
- Tap action `data-slate-action="api:<id>"` triggers a live fetch and broadcasts a widget refresh.
- Built-in weather + AQI via HTTPS Open-Meteo: `{{weather.temperature_2m}}` (or `{{weather}}`) and `{{aqi}}`.

---

## 4. Built-In Declarative Actions

Single-tap gestures only, max **10 tap targets** per widget:

`refresh` · `play-pause` · `next` · `previous` · `timer-start` · `timer-pause` · `timer-reset` · `timer-toggle` · `torch` · `open-url:<url>` · `open-app:<pkg>` · `api:<id>` · `text-input:<name>` · `broadcast:<name>` · `tone:<name>` · `block-open`

- `text-input:<name>` opens `SlateQuickInputActivity`, a translucent overlay sheet (up to 500 chars) writing directly into the target Input key — **no keyboard inside the widget itself**.
- `broadcast:<name>` and Android shortcuts enable cross-widget and automation triggers.

---

## 5. Linter Rules (run before save, pin, or import)

| Code | Meaning | Auto-fix |
|------|---------|----------|
| `shell-tag` | Forbidden document/style/script tags in `widget.html` | Safe |
| `classic-script` | `import`/`export`, `setInterval`, or web storage in `widget.js` | Safe |
| `unknown-token` / `missing-input` | Undeclared token or input key | No |
| `bad-action` | Unknown `data-slate-action` value | No |
| `tap-limit` | More than 10 tap targets | No |
| `secret-leak` | Plaintext API key detected inside code files | No |
| `insecure-http` | Non-HTTPS endpoint | Safe |
| `parse-error` | Malformed HTML, CSS, JS, or JSON | No |

All issues include file, line number, column, and message.

---

## 6. Architecture & Editors

- **Dual-Path Renderer**: native `RemoteViews` fast path for simple clocks/meters/lists (near-zero RAM/battery) + sandboxed `WebView` snapshot path for rich custom HTML/CSS/SVG layouts. Dirty-hash caching skips re-rendering unchanged snapshots. Tap-zone bounding boxes map to `PendingIntent` overlays.
- **Three Synchronized Editors** (single source of truth):
  1. **Describe (AI Studio)** — natural language builder & iterative patcher sending current widget files as context. Pluggable adapter: Gemini, OpenAI-compatible APIs, OpenRouter, or local Ollama. Includes **Copy AI Spec** (`slate-ai-spec.txt`).
  2. **Visual Blocks (No-Code)** — drag-and-drop Text, Metric, Ring/Bar, Button, List, Stack, Icon/Image, Spacer synced bidirectionally with `widget.html`/`widget.css` via `data-slate-block-id`.
  3. **Code IDE** — tabbed `widget.html`, `widget.css`, `widget.js`, `inputs.json`, `manifest.json` with syntax highlighting, line numbers, find/replace, live multi-size preview, tap simulator, JS console overlay.
- **Automatic Version History & Diff**: every AI edit or code save records a Room snapshot for one-tap rollback and diff viewing.
- **Zero Artificial Limits**: unlimited local drafts, unlimited live widget slots, bring-your-own-AI (no forced subscription).
- **Background Services** (Android 12–15 compliant): `SlateRenderService`, `SlateDataSyncService` + WorkManager, `SlateMediaListenerService`, `SlateActionReceiver`/`SlateActionService`, `SlateQuickInputActivity`.

---

## 7. Visual Design System (Compose UI, Material 3)

Dark-first OLED aesthetic with optional Light fallback:

| Token | Hex |
|-------|-----|
| `bgCanvas` | `#0B0A10` |
| `surfaceCard` | `#16151E` |
| `surfaceSheet` | `#1B1A24` |
| `borderSubtle` | `#2B2938` (`Color.White.copy(alpha = 0.08f)`) |
| `accentLavender` | `#A78BFA` (active pills, primary CTAs, focus) |
| `onPrimary` | `#0E0B1A` |
| `accentLime` | `#CCFF3F` (Code badge, Motion chips, live micro-metrics) |
| `accentSky` | `#60A5FA` (Visual Blocks badge) |
| `error` / `errorTint` | `#F87171` / `#35191D` |
| `success` / `successTint` | `#4ADE80` / `#143023` |
| Text primary / secondary / muted | `#F5F4F8` / `#A4A1B5` / `#6F6C80` |

`MeshBackdrop`: diagonal gradient blending `#46386D`, `#232B3A`, `#2F595E` with optional dot-grid overlay.
Typography: Plus Jakarta Sans / Inter (bold tight-tracked 22–28sp headlines, 12–14sp labels) + JetBrains Mono tabular numerals for code/diffs/previews.
Shapes: `999.dp` pills, `20–24.dp` cards/sheets, `16.dp`+ widget previews. Touch targets ≥ `48.dp`.

### Navigation & Screens

- 6-screen skippable onboarding → 5-tab bottom bar: **Home, Explore, Create (New Widget sheet), Collections, Profile**.
- Full-screen destinations (bottom bar hidden): Collection Detail, Widget Detail, Visual Blocks Canvas, Code IDE.
- Modal sheets: New Widget, Send to your AI, Start from a Preset, Slate Code Quick-Reference.
- **AI Collection Builder Rule**: when asked to create a collection, generate the entire collection package + hero banner (`featuredHeroIds` up to 3, `backdropGradient`, tilt angles, ambient glow), metadata (`title`, `description`, `accentColor`, `visibility`, `tags`, ordered `widgetIds`), and per-widget capability badges (`Motion`, `Live API`, `Interactive`, `Health`) + `widgetInfo`.

---

## 8. Starter Templates (6 offline)

Clock · Battery Ring · Weather + AQI · Now Playing · Habit Counter · Daily Checklist

---

## 9. Example Prompt to Any AI

> Build a `.slate` widget called "Morning Digest" at size `4x2`. It shows the current time (`{{time}}`), temperature (`{{weather.temperature_2m}}`), and the 3 latest headlines from an RSS feed (`{{rss-title-1}}`..`{{rss-title-3}}`). Use a dark card with `backdrop-filter: blur(18px)`, lavender accent (`#A78BFA`), and `cqmin` typography. Include a tap action `data-slate-action="refresh"` and `data-slate-action="api:digest"`. Keep `widget.js` classic and stateless; use `window.slate.setInput()` for state.

Return the files separated by their exact filenames (`manifest.json`, `widget.html`, `widget.css`, `widget.js`, `inputs.json`) so they can be pasted into Slate's Code IDE or zipped into `morning-digest.slate`.

---

*Hosted by Slate — `https://github.com/krishna000627-pixel/slate` · Raw spec: `SLATE_AI_SPEC.md`*
