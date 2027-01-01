package com.slate.widgets.linter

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
    val issues: List<LintIssue>,
    val passed: Boolean get() = issues.isEmpty()
)

class SlateLinter {
    private val maxTapTargets = BrandConfig.MAX_TAP_TARGETS

    fun lintHtml(html: String, fileName: String = BrandConfig.ENTRY_HTML): LintResult {
        val issues = mutableListOf<LintIssue>()

        val lines = html.lines()
        lines.withIndex().forEach { (idx, line) ->
            val lineNo = idx + 1

            // shell-tag: forbidden document/style/script/link/meta/title tags
            val shellTags = listOf("<html", "<head", "<body", "<style", "<script", "<link", "<meta", "<title")
            shellTags.forEach { tag ->
                if (line.contains(tag, ignoreCase = true)) {
                    issues.add(LintIssue(
                        code = "shell-tag",
                        file = fileName,
                        line = lineNo,
                        column = line.indexOf(tag, ignoreCase = true) + 1,
                        message = "Forbidden tag '$tag' in widget.html — only a <main> fragment is allowed.",
                        autoFix = true,
                        fixDescription = "Remove the <$tag> tag; widget.html must be a single <main> fragment."
                    ))
                }
            }

            // bad-action: validate data-slate-action values
            val actionRegex = android.util.Pattern.compile("data-slate-action=\"([^\"]+)\"")
            val actionMatcher = actionRegex.matcher(line)
            while (actionMatcher.find()) {
                val action = actionMatcher.group(1)
                val validActions = listOf("refresh", "play-pause", "next", "previous", "timer-start",
                    "timer-pause", "timer-reset", "timer-toggle", "torch", "open-url", "open-app",
                    "api", "text-input", "broadcast", "tone", "block-open")
                val prefix = action.substringBefore(':')
                if (!validActions.contains(prefix) && !action.startsWith("open-url:") &&
                    !action.startsWith("open-app:") && !action.startsWith("api:") &&
                    !action.startsWith("text-input:") && !action.startsWith("broadcast:") &&
                    !action.startsWith("tone:")) {
                    issues.add(LintIssue(
                        code = "bad-action",
                        file = fileName,
                        line = lineNo,
                        column = actionMatcher.start() + 1,
                        message = "Unknown action '$action'.",
                        autoFix = false
                    ))
                }
            }
        }

        // tap-limit: max 10 tap targets
        val tapCount = countMatches(html, "data-slate-action=")
        if (tapCount > maxTapTargets) {
            issues.add(LintIssue(
                code = "tap-limit",
                file = fileName,
                line = 1,
                column = 1,
                message = "$tapCount tap targets exceed maximum of $maxTapTargets.",
                autoFix = false
            ))
        }

        return LintResult(fileName, issues)
    }

    fun lintJs(js: String, fileName: String = BrandConfig.ENTRY_JS): LintResult {
        val issues = mutableListOf<LintIssue>()
        val lines = js.lines()
        lines.withIndex().forEach { (idx, line) ->
            val lineNo = idx + 1

            // classic-script: no import/export, no setInterval, no localStorage/sessionStorage
            if (line.contains("import ", ignoreCase = true) || line.contains("import(", ignoreCase = true)) {
                issues.add(LintIssue(
                    code = "classic-script",
                    file = fileName,
                    line = lineNo,
                    column = 1,
                    message = "ES modules (import) not allowed in widget.js — classic JS only.",
                    autoFix = true,
                    fixDescription = "Remove import/export statements; use window.slate bridge instead."
                ))
            }
            if (line.contains("export ", ignoreCase = true)) {
                issues.add(LintIssue(
                    code = "classic-script",
                    file = fileName,
                    line = lineNo,
                    column = 1,
                    message = "ES modules (export) not allowed in widget.js — classic JS only.",
                    autoFix = true,
                    fixDescription = "Remove export statements."
                ))
            }
            if (line.contains("setInterval", ignoreCase = true)) {
                issues.add(LintIssue(
                    code = "classic-script",
                    file = fileName,
                    line = lineNo,
                    column = 1,
                    message = "setInterval not allowed — widgets are stateless on every run.",
                    autoFix = true,
                    fixDescription = "Remove setInterval; rely on SlateDataSyncService refresh instead."
                ))
            }
            if (line.contains("localStorage") || line.contains("sessionStorage")) {
                issues.add(LintIssue(
                    code = "classic-script",
                    file = fileName,
                    line = lineNo,
                    column = 1,
                    message = "Web storage not allowed — persist state via window.slate.setInput().",
                    autoFix = true,
                    fixDescription = "Replace localStorage/sessionStorage with window.slate.setInput(key, value)."
                ))
            }

            // secret-leak: plaintext API key in code
            val secretRegex = android.util.Pattern.compile(
                "(api[_-]?key|apikey|secret|token)\\s*[:=]\\s*['\"][A-Za-z0-9]{8,}['\"]",
                android.util.Pattern.CASE_INSENSITIVE
            )
            val secretMatcher = secretRegex.matcher(line)
            if (secretMatcher.find()) {
                issues.add(LintIssue(
                    code = "secret-leak",
                    file = fileName,
                    line = lineNo,
                    column = secretMatcher.start() + 1,
                    message = "Possible plaintext API key/secret detected. Use the Keystore vault instead.",
                    autoFix = false
                ))
            }

            // insecure-http: non-HTTPS endpoint
            val httpRegex = android.util.Pattern.compile("https?://[^\\s'\"\)]+")
            val httpMatcher = httpRegex.matcher(line)
            while (httpMatcher.find()) {
                val url = httpMatcher.group()
                if (url.startsWith("http://")) {
                    issues.add(LintIssue(
                        code = "insecure-http",
                        file = fileName,
                        line = lineNo,
                        column = httpMatcher.start() + 1,
                        message = "Insecure HTTP endpoint: $url — use HTTPS only.",
                        autoFix = true,
                        fixDescription = "Change http:// to https://."
                    ))
                }
            }
        }

        return LintResult(fileName, issues)
    }

    fun lintCss(css: String, fileName: String = BrandConfig.ENTRY_CSS): LintResult {
        val issues = mutableListOf<LintIssue>()
        // CSS parse-error basic check: unbalanced braces
        val open = countMatches(css, "{")
        val close = countMatches(css, "}")
        if (open != close) {
            issues.add(LintIssue(
                code = "parse-error",
                file = fileName,
                line = 1,
                column = 1,
                message = "Unbalanced braces in CSS ($open open, $close close).",
                autoFix = false
            ))
        }
        return LintResult(fileName, issues)
    }

    fun lintInputs(inputsJson: String, fileName: String = BrandConfig.ENTRY_INPUTS): LintResult {
        val issues = mutableListOf<LintIssue>()
        try {
            val inputs = com.google.gson.Gson().fromJson(inputsJson, Array::class.javaObjectType) as? Array<*> ?: arrayOf()
            if (inputs.size > BrandConfig.MAX_INPUTS) {
                issues.add(LintIssue(
                    code = "missing-input",
                    file = fileName,
                    line = 1,
                    column = 1,
                    message = "${inputs.size} inputs exceed maximum of ${BrandConfig.MAX_INPUTS}.",
                    autoFix = false
                ))
            }
        } catch (e: Exception) {
            issues.add(LintIssue(
                code = "parse-error",
                file = fileName,
                line = 1,
                column = 1,
                message = "Invalid inputs.json: ${e.message}",
                autoFix = false
            ))
        }
        return LintResult(fileName, issues)
    }

    fun lintManifest(manifestJson: String, fileName: String = BrandConfig.ENTRY_MANIFEST): LintResult {
        val issues = mutableListOf<LintIssue>()
        try {
            val gson = com.google.gson.Gson()
            val map = gson.fromJson(manifestJson, Map::class.javaObjectType) as? Map<*, *> ?: emptyMap()
            val permissions = map["permissions"] as? List<*> ?: emptyList()
            // All widgets must declare permissions they use; tokens referenced must be permitted
        } catch (e: Exception) {
            issues.add(LintIssue(
                code = "parse-error",
                file = fileName,
                line = 1,
                column = 1,
                message = "Invalid manifest.json: ${e.message}",
                autoFix = false
            ))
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
        while ((index = source.indexOf(token, index)) != -1) {
            count++
            index += token.length
        }
        return count
    }
}
