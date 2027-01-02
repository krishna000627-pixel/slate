package com.slate.widgets.data

import com.slate.widgets.config.BrandConfig
import com.slate.widgets.model.SlateManifest
import com.slate.widgets.model.SlateWidgetPackage
import com.slate.widgets.model.WidgetSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Generates `slate-ai-spec.txt` prompts so users can build `.slate` widgets
 * with any external AI (Claude, ChatGPT, Gemini, or local models).
 */
object SlateAiSpecGenerator {

    /** Compact 2-line hosted spec URL prompt (avoids chat/API token limits). */
    fun buildShortPrompt(userPrompt: String, size: WidgetSize): String {
        val cleanPrompt = userPrompt.trim().ifBlank { "Calm weather & battery ring widget" }
        return """
            Read ${BrandConfig.SPEC_URL}
            Follow it exactly. Output a ${BrandConfig.FILE_EXT} widget (Size: ${size.key}): "$cleanPrompt"
        """.trimIndent()
    }

    /** Full inline spec prompt so external/local AIs never miss rules or emit broken tags. */
    fun buildPrompt(userPrompt: String, size: WidgetSize): String {
        val cleanPrompt = userPrompt.trim().ifBlank { "Frosted glass weather, clock & battery widget" }
        return """
            # ${BrandConfig.SPEC_FILENAME} — ${BrandConfig.APP_NAME} Complete Interactive Widget Spec
            Build a single valid ${BrandConfig.FILE_EXT} widget ZIP archive (all files at ZIP root, NO wrapper folder) for:
            "$cleanPrompt"
            Target default size: ${size.key} (${size.widthDp} × ${size.heightDp} dp)

            ## 1. Required Files at ZIP Root
            1. ${BrandConfig.MANIFEST_FILE}:
               {"format":"slate-widget","schemaVersion":1,"id":"slug-id","name":"Widget Name","author":"AI","version":"1.0.0","defaultSize":"${size.key}","supportedSizes":["1x1","2x2","4x2","4x4"],"permissions":["time","battery","weather","local-state"],"refreshMode":"balanced","allowRemix":true,"category":"Utilities","description":"1-line summary","widgetInfo":"Details about data & tap behavior","isMotion":false,"accentHex":"#9C8CFF"}
            2. ${BrandConfig.HTML_FILE}:
               - ONE <main ${BrandConfig.ATTR_ACTION}="block-open"> fragment ONLY.
               - STRICTLY FORBIDDEN: <html>, <head>, <body>, <style>, <script>, <link>, <meta>, <title>.
               - NEVER emit empty <img src="">, unbundled local paths (unless you include the image in assets/), or remote HTTP image links that break offline.
               - Prefer crisp inline <svg> icons OR `{{weather-icon}}` (Slate resolves it to an inline SVG data URI).
            3. ${BrandConfig.CSS_FILE}:
               - Put `container-type: size; height: 100%; width: 100%; min-height: 100%; box-sizing: border-box;` on `main`.
               - Design for **LCD & Daylight clarity** (NOT harsh pure black `#000`):
                 Use layered Slate Charcoal glass (`linear-gradient(145deg, rgba(30,36,48,0.88), rgba(20,24,33,0.92))`), subtle top-lit border (`1px solid rgba(255,255,255,0.16)`), soft shadows, off-white text (`#F0F4F8` / `#9FB0C7`), and `backdrop-filter: blur(22px);` on `main`.
               - Support `html.light` with crisp bright glass (`rgba(255,255,255,0.88)`, `#141821` ink).
               - Put `min-width: 0; overflow: hidden;` on flex/grid children. Use `clamp(minPx, Ncqmin, maxPx)` and `@container (max-width: 190px)` so `2×2` (`160×160 dp`) never clips or collides.
            4. ${BrandConfig.JS_FILE}:
               - Classic JS ONLY. FORBIDDEN: `import`/`export`, `setInterval`, `localStorage`, `sessionStorage`.
               - **CRITICAL — Interactive tap counting MUST update DOM immediately AND persist!**
                 Read initial value with `${BrandConfig.JS_BRIDGE}.getInput(key, fallback)`.
                 On click: call `if (e) e.stopPropagation();`, update your local variable, re-render the DOM element IMMEDIATELY (0ms feedback), AND call `${BrandConfig.JS_BRIDGE}.setInput(key, value)` to save to Room.
                 Always add `type="button"` to `<button>` elements.
            5. ${BrandConfig.INPUTS_FILE}:
               - Schema-driven Pre-Add Setup Sheet (max ${BrandConfig.MAX_INPUTS} inputs). Only declare inputs relevant to this widget:
                 `{"inputs":[{"key":"title","label":"Title","type":"text","defaultValue":"My Widget","description":"Shown at top."}]}`
               - Allowed types: `text` | `number` | `toggle` | `select` (with `options`) | `color` | `date` | `timezone` | `url` | `image` | `list` | `secret`.
               - Use key `count` for habit/tap counters, `spent` + `budget` for finance trackers, `items` + `done_mask` for checklists so Home-screen taps also auto-increment cleanly.

            ## 2. Exact Working Live Tokens (`{{token}}`)
            - Time: `{{time}}`, `{{time-12h}}`, `{{time-24h}}`, `{{date}}`, `{{day}}`, `{{day-short}}`, `{{month-short}}`, `{{year}}`, `{{day-progress-pct}}`, `{{next-alarm}}`
            - Calendar: `{{next-event}}`, `{{next-event-time}}`, `{{events-today}}`, `{{free-until}}`, `{{agenda-1}}`..`{{agenda-4}}`
            - Battery & Device: `{{battery}}`, `{{battery-pct}}`, `{{battery-state}}`, `{{battery-temp}}`, `{{charging}}`, `{{storage-used}}`, `{{storage-pct}}`, `{{ram-used}}`, `{{ram-total}}`, `{{ram-pct}}`, `{{device-model}}`, `{{os-version}}`, `{{uptime}}`
            - Weather: `{{temp}}`, `{{temp-c}}`, `{{temp-f}}`, `{{weather-condition}}`, `{{weather-icon}}` (inline SVG data URI), `{{humidity}}`, `{{wind}}`, `{{aqi}}`, `{{aqi-label}}`, `{{city}}`, `{{uv-index}}`
            - Network & BT: `{{wifi-state}}`, `{{wifi-signal}}`, `{{network-status}}`, `{{cell-type}}`, `{{vpn-state}}`, `{{is-online}}`, `{{bt-device}}`, `{{bt-battery}}`
            - Media & Alerts: `{{media-title}}`, `{{media-artist}}`, `{{media-playing}}`, `{{media-progress}}`, `{{media-duration}}`, `{{notif-count}}`
            - Health: `{{steps}}`, `{{steps-goal}}`, `{{steps-pct}}`, `{{sleep}}`, `{{heart-rate}}`, `{{calories}}`
            - CSS float vars (0.0–1.0): `var(--battery)`, `var(--day-progress)`, `var(--storage)`, `var(--ram)`, `var(--steps)`, `var(--media)`, `var(--accent)`
            - JS bridge: `${BrandConfig.JS_BRIDGE}.data["kebab-key"]`, `${BrandConfig.JS_BRIDGE}.getInput(k, fb)`, `${BrandConfig.JS_BRIDGE}.setInput(k, v)`, `${BrandConfig.JS_BRIDGE}.action(name)`

            ## 3. Built-in Actions (`data-slate-action`)
            `block-open` | `refresh` | `play-pause` | `next` | `previous` | `torch` | `open-url` | `open-app:<pkg>` | `text-input:<key>` | `broadcast:<name>`

            ## 4. Images, Linter & Pre-Delivery Rules (CRITICAL)
            - **Default for text-only AIs:** Build a layered inline `<svg>` background directly inside `<main>` (zero external URLs, zero empty `src=""`).
            - **For real/painterly backgrounds:** Crop to `2:1` for `4x2` (`640×320` px, zero watermarks), compress as **progressive JPEG (`quality=75`, `< 25 KB` raw / `< 35 KB` base64)**, and embed directly as `<img src="data:image/jpeg;base64,..." alt="" aria-hidden="true" />` in `widget.html` with a CSS gradient scrim. **DO NOT rely on `assets/` relative paths.**
            - Put `data-slate-block-id="unique-id"` on top-level elements inside `<main>`.
            - In `inputs.json`, ALL `defaultValue` fields MUST be **strings** (e.g., `"true"`, `"false"`, `"C"`, `"#F4A6BE"`).
            - Max **10** `data-slate-action` tap targets (excluding `block-open`). No `http://`, no API keys, no forbidden tags/JS.
            - Keep `{}` / `()` / `[]` balanced in CSS/JS — never write an unmatched `"{{"` literal in JS (use `String.fromCharCode(123, 123)`).
            - Verify files sit at ZIP root, JSON parses cleanly, balanced braces, `< 40 KB` total ZIP.
            - If your platform blocks `.slate` uploads, deliver `.zip` and tell the user to rename `.zip` → `.slate`. If you cannot zip files, output each file cleanly labeled with inline `<svg>` artwork.

            Output each file cleanly labeled (`manifest.json`, `widget.html`, `widget.css`, `widget.js`, `inputs.json`) with zero placeholders, zero broken images, and zero third-party brand names.
            KWGT-caliber style presets you can craft: Quote Clock (serif sentence weaving `{{time}}` + dark/paper toggle), Editorial Split Clock (stacked oversized `{{hour}}`/`{{minute}}` + vertical battery rail), M3 Expressive Temp Pill (pastel pill + `{{weather-icon}}` SVG), Thermostat Arc Gauge (SVG cool→warm dial), Nothing Dot Glass (dot-matrix + `#FF3B30` dot), and Bento Command Bar (4×2 Clock + Temp/Bat/Net/Alerts tiles).
            Full docs: https://krishna000627-pixel.github.io/slate/llms-full.txt
        """.trimIndent()
    }
}

/**
 * Pluggable AI adapter supporting Gemini, OpenAI-compatible APIs, OpenRouter, or local Ollama.
 */
class SlateAiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .build()

    suspend fun generateWidget(
        provider: String,
        apiKey: String,
        model: String,
        baseUrl: String,
        userPrompt: String,
        size: WidgetSize,
        existingWidget: SlateWidgetPackage? = null
    ): Result<SlateWidgetPackage> = withContext(Dispatchers.IO) {
        runCatching {
            val specPrompt = buildString {
                appendLine(SlateAiSpecGenerator.buildPrompt(userPrompt, size))
                appendLine()
                appendLine("Return ONLY valid JSON with keys: name, description, widgetInfo, permissions (array), html, css, js.")
                if (existingWidget != null) {
                    appendLine("Modify this existing widget instead of starting from scratch:")
                    appendLine("HTML: ${existingWidget.html}")
                    appendLine("CSS: ${existingWidget.css}")
                    appendLine("JS: ${existingWidget.js}")
                }
            }

            val rawText = when (provider.lowercase()) {
                "gemini" -> callGemini(apiKey, model.ifBlank { "gemini-2.0-flash" }, specPrompt)
                "ollama" -> callOpenAiCompat(
                    url = (baseUrl.ifBlank { "http://127.0.0.1:11434" }).trimEnd('/') + "/v1/chat/completions",
                    apiKey = apiKey,
                    model = model.ifBlank { "llama3.2" },
                    prompt = specPrompt
                )
                "openrouter" -> callOpenAiCompat(
                    url = "https://openrouter.ai/api/v1/chat/completions",
                    apiKey = apiKey,
                    model = model.ifBlank { "google/gemini-2.0-flash-001" },
                    prompt = specPrompt
                )
                else -> callOpenAiCompat(
                    url = (baseUrl.ifBlank { "https://api.openai.com" }).trimEnd('/') + "/v1/chat/completions",
                    apiKey = apiKey,
                    model = model.ifBlank { "gpt-4o-mini" },
                    prompt = specPrompt
                )
            }

            parseGeneratedWidget(rawText, userPrompt, size, existingWidget)
        }
    }

    private fun callGemini(apiKey: String, model: String, prompt: String): String {
        require(apiKey.isNotBlank()) { "Add a Gemini API key in Settings, or use Free → Send to your AI." }
        val body = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            }))
        }.toString().toRequestBody("application/json".toMediaType())

        val req = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey")
            .post(body)
            .build()

        client.newCall(req).execute().use { res ->
            val raw = res.body?.string().orEmpty()
            if (!res.isSuccessful) error("AI error (${res.code}): ${raw.take(200)}")
            val obj = JSONObject(raw)
            return obj.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
        }
    }

    private fun callOpenAiCompat(url: String, apiKey: String, model: String, prompt: String): String {
        val body = JSONObject().apply {
            put("model", model)
            put("messages", JSONArray().put(JSONObject().apply {
                put("role", "user")
                put("content", prompt)
            }))
        }.toString().toRequestBody("application/json".toMediaType())

        val reqBuilder = Request.Builder().url(url).post(body)
        if (apiKey.isNotBlank()) reqBuilder.header("Authorization", "Bearer $apiKey")
        client.newCall(reqBuilder.build()).execute().use { res ->
            val raw = res.body?.string().orEmpty()
            if (!res.isSuccessful) error("AI error (${res.code}): ${raw.take(200)}")
            val obj = JSONObject(raw)
            return obj.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
        }
    }

    private fun parseGeneratedWidget(
        rawText: String,
        prompt: String,
        size: WidgetSize,
        base: SlateWidgetPackage?
    ): SlateWidgetPackage {
        val jsonStart = rawText.indexOf('{')
        val jsonEnd = rawText.lastIndexOf('}')
        require(jsonStart >= 0 && jsonEnd > jsonStart) { "AI response did not contain JSON widget output." }
        val obj = JSONObject(rawText.substring(jsonStart, jsonEnd + 1))

        val perms = mutableListOf<String>()
        val permsArr = obj.optJSONArray("permissions")
        if (permsArr != null) {
            for (i in 0 until permsArr.length()) perms += permsArr.optString(i)
        }
        val manifest = (base?.manifest ?: SlateManifest(
            id = UUID.randomUUID().toString(),
            name = obj.optString("name", prompt.take(28).ifBlank { "AI Widget" }),
            author = "You",
            authorHandle = "",
            defaultSize = size.key
        )).copy(
            name = obj.optString("name", base?.manifest?.name ?: "AI Widget"),
            description = obj.optString("description", prompt),
            widgetInfo = obj.optString("widgetInfo", "Generated from prompt: $prompt"),
            permissions = if (perms.isNotEmpty()) perms else listOf("time", "battery", "local-state")
        )

        return SlateWidgetPackage(
            manifest = manifest,
            html = obj.optString("html", base?.html ?: "<main data-slate-action=\"block-open\"><h2>{{time}}</h2></main>"),
            css = obj.optString("css", base?.css ?: "main { container-type: size; min-height: 100%; box-sizing: border-box; }"),
            js = obj.optString("js", base?.js.orEmpty()),
            inputsSchema = base?.inputsSchema ?: com.slate.widgets.model.SlateInputsSchema(),
            inputValues = base?.inputValues.orEmpty()
        )
    }
}
