package com.slate.widgets.linter

import com.google.gson.JsonParser
import com.slate.widgets.coreconfig.BrandConfig

data class LintIssue(
    val code: String,
    val file: String,
    val line: Int,
    val column: Int,
    val message: String,
    val autoFix: Boolean,
    val fixDescription: String? = null
)

data class LintResult(
    val file: String,
    val issues: List<LintIssue>
) {
    val passed: Boolean get() = issues.isEmpty()
}

class SlateLinter {
    private val maxTapTargets = BrandConfig.MAX_TAP_TARGETS

    private val validActions = setOf(
        "refresh", "play-pause", "next", "previous", "timer-start", "timer-pause",
        "timer-reset", "timer-toggle", "torch", "open-url", "open-app", "api",
        "text-input", "broadcast", "tone", "block-open"
    )

    fun lintHtml(html: String, fileName: String = BrandConfig.ENTRY_HTML): LintResult {
        val issues = mutableListOf<LintIssue>()
        val shellTags = listOf("<html", "<head", "<body", "<style", "<script", "<link", "<meta", "<title")
        val actionRegex = Regex("data-slate-action=\"([^\"]+)\"")

        html.lines().forEachIndexed { idx, line ->
            val lineNo = idx + 1

            shellTags.forEach { tag ->
                val pos = line.indexOf(tag, ignoreCase = true)
                if (pos >= 0) {
                    issues.add(
                        LintIssue(
                            code = "shell-tag",
                            file = fileName,
                            line = lineNo,
                            column = pos + 1,
                            message = "Forbidden tag '$tag' in widget.html — only a <main> fragment is allowed.",
                            autoFix = true,
                            fixDescription = "Remove the $tag tag; widget.html must be a single <main> fragment."
                        )
                    )
                }
            }

            for (match in actionRegex.findAll(line)) {
                val action = match.groupValues[1]
                val prefix = action.substringBefore(':')
                val isQualified = action.contains(':') && prefix in setOf("open-url", "open-app", "api", "text-input", "broadcast", "tone")
                if (prefix !in validActions || (action.contains(':') && !isQualified && prefix in setOf("refresh", "play-pause", "next", "previous", "torch"))) {
                    issues.add(
                        LintIssue(
                            code = "bad-action",
                            file = fileName,
                            line = lineNo,
                            column = match.range.first + 1,
                            message = "Unknown action '$action'.",
                            autoFix = false
                        )
                    )
                }
            }

            // unknown-token / missing-input: {{token}} must be a declared input or known system token
            for (match in Regex("\\{\\{([A-Za-z0-9_.\\-]+)\\}\\}").findAll(line)) {
                val token = match.groupValues[1]
                if (token.startsWith("secret:")) {
                    issues.add(
                        LintIssue(
                            code = "secret-leak",
                            file = fileName,
                            line = lineNo,
                            column = match.range.first + 1,
                            message = "Secret token '$token' in widget.html — secrets belong only in Keystore vault URLs.",
                            autoFix = false
                        )
                    )
                }
            }
        }

        val tapCount = countMatches(html, "data-slate-action=")
        if (tapCount > maxTapTargets) {
            issues.add(
                LintIssue(
                    code = "tap-limit",
                    file = fileName,
                    line = 1,
                    column = 1,
                    message = "$tapCount tap targets exceed maximum of $maxTapTargets.",
                    autoFix = false
                )
            )
        }

        return LintResult(fileName, issues)
    }

    fun lintJs(js: String, fileName: String = BrandConfig.ENTRY_JS): LintResult {
        val issues = mutableListOf<LintIssue>()
        val secretRegex = Regex("(api[_-]?key|apikey|secret|token)\\s*[:=]\\s*['\"][A-Za-z0-9]{8,}['\"]", RegexOption.IGNORE_CASE)
        val urlRegex = Regex("https?://[^\\s'\"\\)]+")

        js.lines().forEachIndexed { idx, line ->
            val lineNo = idx + 1

            if (Regex("\\bimport\\b").containsMatchIn(line)) {
                issues.add(
                    LintIssue("classic-script", fileName, lineNo, 1,
                        "ES modules (import) not allowed in widget.js — classic JS only.",
                        true, "Remove import statements; use window.slate bridge instead.")
                )
            }
            if (Regex("\\bexport\\b").containsMatchIn(line)) {
                issues.add(
                    LintIssue("classic-script", fileName, lineNo, 1,
                        "ES modules (export) not allowed in widget.js — classic JS only.",
                        true, "Remove export statements.")
                )
            }
            if (line.contains("setInterval", ignoreCase = true)) {
                issues.add(
                    LintIssue("classic-script", fileName, lineNo, 1,
                        "setInterval not allowed — widgets are stateless on every run.",
                        true, "Remove setInterval; rely on SlateDataSyncService refresh instead.")
                )
            }
            if (line.contains("localStorage") || line.contains("sessionStorage")) {
                issues.add(
                    LintIssue("classic-script", fileName, lineNo, 1,
                        "Web storage not allowed — persist state via window.slate.setInput().",
                        true, "Replace localStorage/sessionStorage with window.slate.setInput(key, value).")
                )
            }

            val secretMatch = secretRegex.find(line)
            if (secretMatch != null) {
                issues.add(
                    LintIssue("secret-leak", fileName, lineNo, secretMatch.range.first + 1,
                        "Possible plaintext API key/secret detected. Use the Keystore vault instead.", false)
                )
            }

            for (urlMatch in urlRegex.findAll(line)) {
                val url = urlMatch.value
                if (url.startsWith("http://", ignoreCase = true)) {
                    issues.add(
                        LintIssue("insecure-http", fileName, lineNo, urlMatch.range.first + 1,
                            "Insecure HTTP endpoint: $url — use HTTPS only.",
                            true, "Change http:// to https://.")
                    )
                }
            }
        }
        return LintResult(fileName, issues)
    }

    fun lintCss(css: String, fileName: String = BrandConfig.ENTRY_CSS): LintResult {
        val issues = mutableListOf<LintIssue>()
        val open = countMatches(css, "{")
        val close = countMatches(css, "}")
        if (open != close) {
            issues.add(
                LintIssue("parse-error", fileName, 1, 1,
                    "Unbalanced braces in CSS ($open open, $close close).", false)
            )
        }
        return LintResult(fileName, issues)
    }

    fun lintInputs(inputsJson: String, fileName: String = BrandConfig.ENTRY_INPUTS): LintResult {
        val issues = mutableListOf<LintIssue>()
        try {
            val array = JsonParser.parseString(inputsJson).asJsonArray
            if (array.size() > BrandConfig.MAX_INPUTS) {
                issues.add(
                    LintIssue("missing-input", fileName, 1, 1,
                        "${array.size()} inputs exceed maximum of ${BrandConfig.MAX_INPUTS}.", false)
                )
            }
            val keys = mutableSetOf<String>()
            for (element in array) {
                val obj = element.asJsonObject
                val key = obj.get("key")?.asString
                if (key.isNullOrBlank()) {
                    issues.add(LintIssue("missing-input", fileName, 1, 1, "Input missing 'key' field.", false))
                } else if (!keys.add(key)) {
                    issues.add(LintIssue("missing-input", fileName, 1, 1, "Duplicate input key '$key'.", false))
                }
            }
        } catch (e: Exception) {
            issues.add(
                LintIssue("parse-error", fileName, 1, 1,
                    "Invalid inputs.json: ${e.message}", false)
            )
        }
        return LintResult(fileName, issues)
    }

    fun lintManifest(manifestJson: String, fileName: String = BrandConfig.ENTRY_MANIFEST): LintResult {
        val issues = mutableListOf<LintIssue>()
        try {
            JsonParser.parseString(manifestJson).asJsonObject
        } catch (e: Exception) {
            issues.add(
                LintIssue("parse-error", fileName, 1, 1,
                    "Invalid manifest.json: ${e.message}", false)
            )
        }
        return LintResult(fileName, issues)
    }

    fun lintBundle(html: String, css: String, js: String, inputsJson: String, manifestJson: String): List<LintResult> {
        return listOf(
            lintHtml(html),
            lintCss(css),
            lintJs(js),
            lintInputs(inputsJson),
            lintManifest(manifestJson)
        )
    }

    private fun countMatches(source: String, token: String): Int {
        var count = 0
        var index = 0
        while (true) {
            index = source.indexOf(token, index)
            if (index == -1) break
            count++
            index += token.length
        }
        return count
    }
}
