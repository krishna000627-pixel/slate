package com.slate.widgets.widgetengine

import android.content.Context
import android.content.SharedPreferences
import com.slate.widgets.coreconfig.BrandConfig
import com.slate.widgets.databridge.SecretVault
import kotlin.math.roundToInt

class SlateTokenEngine(
    private val context: Context,
    private val dataProviderRegistry: com.slate.widgets.widgetengine.data.DataProviderRegistry? = null
) {

    private val prefs: SharedPreferences = context.getSharedPreferences("slate_token_cache", Context.MODE_PRIVATE)

    /** Dynamic web/RSS/API tokens available for the current widget instance. */
    var dynamicTokens: Map<String, String> = emptyMap()

    /** Resolve {{token}} using dynamic web tokens, inputs, then system tokens. */
    private fun resolveAny(token: String, inputs: Map<String, String>): String {
        return when {
            dynamicTokens.containsKey(token) -> dynamicTokens[token]!!
            inputs.containsKey(token) -> inputs[token]!!
            else -> BrandConfig.SYSTEM_TOKENS[token]?.invoke() ?: ""
        }
    }

    // ---- HTML/CSS/JS token: {{key}} -> "value" ----
    fun resolveHtml(html: String, inputs: Map<String, String>): String {
        val webTokens = dataProviderRegistry?.gatherAll() ?: emptyMap()
        val allInputs = webTokens + inputs

        // Replace all {{token}} placeholders in one pass (supports dots, dashes, underscores)
        return Regex("\\{\\{([A-Za-z0-9_.\\-]+)\\}\\}").replace(html) { match ->
            resolveAny(match.groupValues[1], allInputs)
        }
    }

    // ---- CSS normalized variable: var(--key) -> 0.0-1.0 float ----
    fun resolveCss(css: String): String {
        var result = css
        BrandConfig.CSS_TOKENS.forEach { (cssVar, resolver) ->
            val value = resolver()
            result = result.replace("var($cssVar)", value.toString(), ignoreCase = false)
        }
        return result
    }

    // ---- JS bridge property: window.slate.prop ----
    fun buildBridgeJson(inputs: Map<String, String>): String {
        val allInputs = (dataProviderRegistry?.gatherAll() ?: emptyMap()) + dynamicTokens + inputs
        val sb = StringBuilder("window.slate = window.slate || {};\n")
        BrandConfig.SYSTEM_TOKENS.keys.forEach { token ->
            sb.append("Object.defineProperty(window.slate, '${token.toCamelCase()}', { get: () => '${resolveToken(token)}' });\n")
        }
        allInputs.forEach { (key, value) ->
            sb.append("Object.defineProperty(window.slate, '${key.toCamelCase()}', { get: () => '${value.escapeJs()}' });\n")
        }
        sb.append("window.slate.data = window.slate.data || {};\n")
        allInputs.forEach { (key, value) ->
            sb.append("window.slate.data['${key.escapeJs()}'] = '${value.escapeJs()}';\n")
        }
        sb.append("window.slate.setInput = function(key, value) {\n")
        sb.append("  window.slate.data[key] = value;\n")
        sb.append("};\n")
        return sb.toString()
    }

    // Extract tap zones (data-slate-action attributes) from HTML for PendingIntent overlay
    fun extractTapZones(html: String): List<TapZone> {
        val zones = mutableListOf<TapZone>()
        val actionRegex = android.util.Pattern.compile(
            "data-slate-action=\"([^\"]+)\"[^>]*id=\"([^\"]+)\"",
            android.util.Pattern.CASE_INSENSITIVE
        )
        val matcher = actionRegex.matcher(html)
        while (matcher.find()) {
            val action = matcher.group(1)
            val targetId = matcher.group(2)
            zones.add(TapZone(targetId, action, 0, 0, 0, 0))
        }
        return zones
    }

    private fun resolveToken(token: String): String = BrandConfig.SYSTEM_TOKENS[token]?.invoke() ?: ""

    private fun String.toCamelCase(): String {
        var result = ""
        var capitalize = false
        for (c in this) {
            when {
                c == '-' || c == '_' -> capitalize = true
                capitalize -> { result += c.uppercase(); capitalize = false }
                else -> result += c
            }
        }
        return result
    }

    private fun String.escapeJs(): String = replace("\\", "\\\\").replace("'", "\\'").replace("\n", "\\n").replace("\"", "\\\"")

    companion object {
        // System token resolvers (permission-gated by providers at runtime)
        val SYSTEM_TOKENS: Map<String, () -> String> = mutableMapOf(
            "battery-pct"  -> { "0%" },
            "charging"     -> { "false" },
            "date"         -> { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()) },
            "time"         -> { java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date()) },
            "day-progress" -> { "0%" },
            "wifi"         -> { "" },
            "signal"       -> { "" },
            "theme-dark"   -> { "false" }
        )

        val CSS_TOKENS: Map<String, () -> String> = mutableMapOf(
            "--battery"   -> { "0.0" },
            "--dark"      -> { "0.0" },
            "--accent"    -> { "#000000" },
            "--surface"   -> { "#FFFFFF" },
            "--on-surface"-> { "#000000" }
        )
    }
}
