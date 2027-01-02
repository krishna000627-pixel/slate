package com.slate.widgets.data

import com.slate.widgets.config.BrandConfig
import com.slate.widgets.model.SlateWidgetPackage
import org.json.JSONObject

/**
 * Unified three-spelling token engine:
 * 1. HTML / CSS / JS token: `{{battery-pct}}` -> "85%"
 * 2. JS bridge object: `window.slate.batteryPct` + `window.slate.data["events-today"]`
 * 3. CSS normalized variable: `var(--battery)` -> "0.85" (0.0..1.0 float)
 *
 * Unpermitted or unavailable tokens resolve cleanly to "".
 */
object SlateTokenEngine {

    private val tokenPattern = Regex("""\{\{\s*([a-zA-Z0-9_.-]+)\s*\}\}""")

    data class Snapshot(
        val displayValues: Map<String, String>,
        val normalizedValues: Map<String, Float> = emptyMap(),
        val cssVars: Map<String, String> = emptyMap()
    )

    /** Resolves `{{tokens}}` (including `{{input.key}}` and `{{data.key}}`) respecting manifest permissions. */
    fun resolveTemplate(
        source: String,
        pkg: SlateWidgetPackage,
        snapshot: Snapshot
    ): String {
        val permitted = pkg.manifest.permissions.toSet()
        return tokenPattern.replace(source) { match ->
            val rawKey = match.groupValues[1]
            // Dotted or hyphenated input lookups: {{input.title}} / {{input-title}} / {{inputs.title}}
            if (rawKey.startsWith("input.") || rawKey.startsWith("inputs.") || rawKey.startsWith("input-")) {
                val inputKey = rawKey
                    .removePrefix("inputs.")
                    .removePrefix("input.")
                    .removePrefix("input-")
                return@replace pkg.inputValues[inputKey]
                    ?: pkg.inputsSchema.inputs.firstOrNull { it.key == inputKey }?.defaultValue
                    ?: ""
            }
            val key = rawKey.removePrefix("data.")
            // User inputs always resolve directly
            if (pkg.inputValues.containsKey(key)) {
                return@replace pkg.inputValues[key].orEmpty()
            }
            pkg.inputsSchema.inputs.firstOrNull { it.key == key }?.let { def ->
                if (key !in snapshot.displayValues) return@replace def.defaultValue
            }
            if (!isTokenPermitted(key, permitted)) {
                return@replace ""
            }
            snapshot.displayValues[key].orEmpty()
        }
    }

    /** Generates the CSS `:root` variable block with normalized floats and Material You tokens. */
    fun buildCssVariables(pkg: SlateWidgetPackage, snapshot: Snapshot): String {
        val permitted = pkg.manifest.permissions.toSet()
        val lines = mutableListOf<String>()
        lines += ":root {"
        snapshot.normalizedValues.forEach { (key, value) ->
            if (isTokenPermitted(key, permitted)) {
                val clamped = value.coerceIn(0f, 1f)
                lines += "  --$key: ${"%.3f".format(clamped)};"
            }
        }
        snapshot.cssVars.forEach { (key, value) ->
            if (isTokenPermitted(key, permitted) || key.startsWith("md-") || key == "accent") {
                lines += "  --$key: $value;"
            }
        }
        lines += "  --accent: ${pkg.inputValues["accent"] ?: pkg.manifest.accentHex};"
        lines += "}"
        return lines.joinToString("\n")
    }

    /** Generates the JS injection script defining `window.slate` before `widget.js` executes. */
    fun buildJsBridgeBootstrap(pkg: SlateWidgetPackage, snapshot: Snapshot): String {
        val permitted = pkg.manifest.permissions.toSet()
        val dataJson = JSONObject()
        val camelProps = mutableListOf<String>()

        snapshot.displayValues.forEach { (key, value) ->
            if (isTokenPermitted(key, permitted)) {
                dataJson.put(key, value)
                camelProps += "  ${toCamelCase(key)}: ${JSONObject.quote(value)}"
            }
        }
        val inputsJson = JSONObject()
        pkg.inputValues.forEach { (k, v) -> inputsJson.put(k, v) }

        val camelBody = if (camelProps.isNotEmpty()) camelProps.joinToString(",\n") + ",\n" else ""
        return """
            (function() {
              const _data = $dataJson;
              const _inputs = $inputsJson;
              ${BrandConfig.JS_BRIDGE} = {
            $camelBody  data: _data,
                inputs: _inputs,
                input: _inputs,
                getInput: function(key, fallback) {
                  return Object.prototype.hasOwnProperty.call(_inputs, key) ? _inputs[key] : (fallback ?? "");
                },
                setInput: function(key, value) {
                  var sKey = String(key);
                  var sVal = String(value);
                  _inputs[sKey] = sVal;
                  if (window.SlateNativeBridge && window.SlateNativeBridge.setInput) {
                    window.SlateNativeBridge.setInput(sKey, sVal);
                  }
                  try {
                    window.dispatchEvent(new CustomEvent('slate-input', { detail: { key: sKey, value: sVal } }));
                  } catch (_e) {}
                },
                action: function(name) {
                  if (window.SlateNativeBridge && window.SlateNativeBridge.triggerAction) {
                    window.SlateNativeBridge.triggerAction(String(name));
                  }
                }
              };
            })();
        """.trimIndent()
    }

    /** Computes a fast deterministic hash to skip re-rendering unchanged snapshots. */
    fun computeDirtyHash(pkg: SlateWidgetPackage, snapshot: Snapshot, sizeKey: String): String {
        val builder = StringBuilder()
            .append(sizeKey).append('|')
            .append(pkg.html).append('|')
            .append(pkg.css).append('|')
            .append(pkg.js).append('|')
            .append(pkg.inputValues.entries.sortedBy { it.key }.joinToString(","))
            .append('|')
            .append(snapshot.displayValues.entries.sortedBy { it.key }.joinToString(","))
        var hash = 0x811c9dc5.toInt()
        for (c in builder.toString()) {
            hash = hash xor c.code
            hash *= 0x01000193
        }
        return Integer.toHexString(hash).padStart(8, '0').take(6)
    }

    fun toCamelCase(kebab: String): String {
        val parts = kebab.split('-', '_')
        return parts.firstOrNull().orEmpty() + parts.drop(1).joinToString("") { part ->
            part.replaceFirstChar { it.uppercaseChar() }
        }
    }

    fun isTokenPermitted(token: String, declaredPermissions: Set<String>): Boolean {
        if (declaredPermissions.isEmpty()) return true // Preview/demo convenience when undeclared
        return when {
            token in setOf("time", "time-12h", "time-24h", "hour", "minute", "ampm",
                "date", "day", "day-short", "month", "month-short", "year",
                "day-progress", "day-progress-pct", "next-alarm") ->
                "time" in declaredPermissions || "calendar" in declaredPermissions
            token.startsWith("agenda-") || token in setOf("next-event", "next-event-time", "events-today", "free-until") ->
                "calendar" in declaredPermissions
            token.startsWith("battery") || token == "charging" ->
                "battery" in declaredPermissions
            token.startsWith("storage") || token.startsWith("ram") ||
                token in setOf("device-model", "os-version", "uptime") ->
                "device" in declaredPermissions || "battery" in declaredPermissions
            token in setOf("screen-time", "top-app-1", "top-app-2", "top-app-3") ->
                "usage" in declaredPermissions
            token in setOf("temp", "temp-c", "temp-f", "weather-condition", "weather-icon",
                "humidity", "wind", "aqi", "aqi-label", "city", "uv-index") || token.startsWith("forecast-") ->
                "weather" in declaredPermissions
            token.startsWith("media-") ->
                "media" in declaredPermissions
            token in setOf("notif-count", "unread-count") ->
                "notifications" in declaredPermissions
            token.startsWith("wifi") || token in setOf("cell-type", "vpn-state", "data-used") ->
                "network" in declaredPermissions
            token.startsWith("bt-") || token.startsWith("earbuds-") ->
                "bluetooth" in declaredPermissions
            token in setOf("steps", "steps-goal", "steps-pct", "sleep", "heart-rate", "hrv", "hydration", "calories") ->
                "health" in declaredPermissions
            token in setOf("light-lux", "pressure", "heading") ->
                "sensors" in declaredPermissions
            token in setOf("dark-mode", "font-scale", "accent") || token.startsWith("wallpaper-") ->
                true
            else -> token in declaredPermissions || "local-state" in declaredPermissions
        }
    }
}
