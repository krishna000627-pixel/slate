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

    /** Full inline offline spec prompt for local/offline AIs that cannot open URLs. */
    fun buildPrompt(userPrompt: String, size: WidgetSize): String {
        val cleanPrompt = userPrompt.trim().ifBlank { "Calm weather & battery ring widget" }
        return """
            # ${BrandConfig.SPEC_FILENAME} — ${BrandConfig.APP_NAME} Widget Builder Spec
            Build a single ${BrandConfig.FILE_EXT} widget package (ZIP root, no wrapper folder) for:
            "$cleanPrompt"
            Target default size: ${size.key} (${size.widthDp} × ${size.heightDp} dp)

            Required files at ZIP root:
            1. ${BrandConfig.MANIFEST_FILE} — format="slate-widget", schemaVersion=1, defaultSize="${size.key}", supportedSizes=["1x1","2x2","4x2","4x4"], permissions=[...]
            2. ${BrandConfig.HTML_FILE} — SINGLE <main ${BrandConfig.ATTR_ACTION}="block-open"> fragment only.
               FORBID: <html>, <head>, <body>, <style>, <script>, <link>, <meta>, <title>.
            3. ${BrandConfig.CSS_FILE} — container-type: size; min-height: 100%; box-sizing: border-box; on main. Use cqmin units, html.dark/html.light, and var(--accent).
            4. ${BrandConfig.JS_FILE} — classic JS only (no import/export, no setInterval, no localStorage). Persist state via ${BrandConfig.JS_BRIDGE}.setInput(key, value).
            5. ${BrandConfig.INPUTS_FILE} — up to ${BrandConfig.MAX_INPUTS} user-configurable inputs.

            Live token engine (all 3 spellings match):
            - HTML/CSS: {{battery-pct}}, {{time}}, {{date}}, {{temp}}, {{weather-condition}}, {{steps}}, {{media-title}}
            - JS: ${BrandConfig.JS_BRIDGE}.batteryPct, ${BrandConfig.JS_BRIDGE}.data["next-event"]
            - CSS normalized (0.0–1.0): var(--battery), var(--day-progress), var(--steps)

            Built-in actions (${BrandConfig.ATTR_ACTION}="..."):
            block-open | refresh | play-pause | next | previous | timer-toggle | torch | open-url | text-input:<name> | broadcast:<name>

            Design style: Dark OLED (#0B0A10 / #16151E), accent #A78BFA (lavender) or #CCFF3F (lime), crisp rounded geometry.
            Image backgrounds: You can add rich backgrounds with local `assets/bg.png` (inside ZIP), CSS `background-image: url('{{input.bg_image}}')`, or SVG artwork (`background-size: cover; background-position: center;` + dark overlay scrim for readable text).
            No third-party brand names. Output each file clearly labeled so I can save it as a ${BrandConfig.FILE_EXT} archive.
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
