package com.slate.widgets.linter

import com.slate.widgets.config.BrandConfig
import com.slate.widgets.model.LintSeverity
import com.slate.widgets.model.SlateLintIssue
import com.slate.widgets.model.SlateWidgetPackage

/**
 * Built-in static linter for Slate widgets.
 * Runs before save, pin, or .slate import and provides one-tap auto-fixes where safe.
 */
object SlateLinter {

    private val forbiddenHtmlTags = listOf("html", "head", "body", "style", "script", "link", "meta", "title")
    private val tokenRegex = Regex("""\{\{\s*([a-zA-Z0-9_-]+)\s*\}\}""")
    private val actionRegex = Regex("""${BrandConfig.ATTR_ACTION}\s*=\s*["']([^"']+)["']""")
    private val httpRegex = Regex("""http://(?!localhost|127\.0\.0\.1)[^\s"'`<>]+""")
    private val secretPatterns = listOf(
        Regex("""sk-[a-zA-Z0-9]{20,}"""),
        Regex("""AIza[0-9A-Za-z\-_]{25,}"""),
        Regex("""ghp_[0-9A-Za-z]{25,}"""),
        Regex("""xox[baprs]-[0-9A-Za-z\-]{10,}""")
    )

    fun lint(pkg: SlateWidgetPackage): List<SlateLintIssue> {
        val issues = mutableListOf<SlateLintIssue>()
        val declaredInputs = pkg.inputsSchema.inputs.map { it.key }.toSet()

        // 1. HTML checks
        val htmlLines = pkg.html.lines()
        if (!pkg.html.contains("<main")) {
            issues += SlateLintIssue(
                code = "parse-error",
                file = BrandConfig.HTML_FILE,
                line = 1,
                message = "widget.html must wrap its content in a single <main> element.",
                severity = LintSeverity.ERROR,
                autoFixLabel = "Wrap in <main>"
            )
        }
        htmlLines.forEachIndexed { index, line ->
            val lineNum = index + 1
            for (tag in forbiddenHtmlTags) {
                if (Regex("""<\s*/?\s*$tag(\s|>|$)""", RegexOption.IGNORE_CASE).containsMatchIn(line)) {
                    issues += SlateLintIssue(
                        code = "shell-tag",
                        file = BrandConfig.HTML_FILE,
                        line = lineNum,
                        message = "Forbidden <$tag> tag in widget.html. Only a <main> fragment is allowed.",
                        severity = LintSeverity.ERROR,
                        autoFixLabel = "Strip <$tag> tags"
                    )
                }
            }
            checkTokensAndHttp(line, BrandConfig.HTML_FILE, lineNum, declaredInputs, issues)
        }

        // Action validation & tap limit
        var tapCount = 0
        htmlLines.forEachIndexed { index, line ->
            actionRegex.findAll(line).forEach { match ->
                val action = match.groupValues[1].trim()
                if (action != "block-open") {
                    tapCount++
                }
                val isValid = action in BrandConfig.BUILT_IN_ACTIONS ||
                    BrandConfig.ACTION_PREFIXES.any { action.startsWith(it) && action.length > it.length }
                if (!isValid) {
                    issues += SlateLintIssue(
                        code = "bad-action",
                        file = BrandConfig.HTML_FILE,
                        line = index + 1,
                        message = "Unknown action \"$action\" in ${BrandConfig.ATTR_ACTION}.",
                        severity = LintSeverity.ERROR
                    )
                }
            }
        }
        if (tapCount > BrandConfig.MAX_TAP_TARGETS) {
            issues += SlateLintIssue(
                code = "tap-limit",
                file = BrandConfig.HTML_FILE,
                line = 1,
                message = "Found $tapCount interactive tap targets (max ${BrandConfig.MAX_TAP_TARGETS}).",
                severity = LintSeverity.WARNING
            )
        }

        // 2. CSS checks
        pkg.css.lines().forEachIndexed { index, line ->
            checkTokensAndHttp(line, BrandConfig.CSS_FILE, index + 1, declaredInputs, issues)
            checkSecretLeak(line, BrandConfig.CSS_FILE, index + 1, issues)
        }
        if (!pkg.css.contains("container-type") && pkg.html.contains("<main")) {
            issues += SlateLintIssue(
                code = "parse-error",
                file = BrandConfig.CSS_FILE,
                line = 1,
                message = "Recommended: set container-type: size; on main for responsive cqmin sizing.",
                severity = LintSeverity.INFO,
                autoFixLabel = "Add main rule"
            )
        }
        checkBalancedBraces(pkg.css, BrandConfig.CSS_FILE, issues)

        // 3. Classic JS checks
        pkg.js.lines().forEachIndexed { index, line ->
            val lineNum = index + 1
            val trimmed = line.trim()
            if (Regex("""^\s*(import|export)\s+""").containsMatchIn(line)) {
                issues += SlateLintIssue(
                    code = "classic-script",
                    file = BrandConfig.JS_FILE,
                    line = lineNum,
                    message = "ES module import/export is not allowed. widget.js must be classic JS.",
                    severity = LintSeverity.ERROR
                )
            }
            if (trimmed.contains("setInterval(")) {
                issues += SlateLintIssue(
                    code = "classic-script",
                    file = BrandConfig.JS_FILE,
                    line = lineNum,
                    message = "setInterval is forbidden. Slate widgets are stateless per render.",
                    severity = LintSeverity.ERROR,
                    autoFixLabel = "Comment out setInterval"
                )
            }
            if (trimmed.contains("localStorage") || trimmed.contains("sessionStorage")) {
                issues += SlateLintIssue(
                    code = "classic-script",
                    file = BrandConfig.JS_FILE,
                    line = lineNum,
                    message = "Use window.slate.setInput(key, value) instead of Web Storage.",
                    severity = LintSeverity.ERROR
                )
            }
            checkTokensAndHttp(line, BrandConfig.JS_FILE, lineNum, declaredInputs, issues)
            checkSecretLeak(line, BrandConfig.JS_FILE, lineNum, issues)
        }
        checkBalancedBraces(pkg.js, BrandConfig.JS_FILE, issues)

        // 4. Schema limits
        if (pkg.inputsSchema.inputs.size > BrandConfig.MAX_INPUTS) {
            issues += SlateLintIssue(
                code = "missing-input",
                file = BrandConfig.INPUTS_FILE,
                line = 1,
                message = "Too many inputs (${pkg.inputsSchema.inputs.size}). Maximum is ${BrandConfig.MAX_INPUTS}.",
                severity = LintSeverity.ERROR
            )
        }
        pkg.inputsSchema.inputs.forEachIndexed { idx, input ->
            if (input.options.size > BrandConfig.MAX_SELECT_OPTIONS) {
                issues += SlateLintIssue(
                    code = "parse-error",
                    file = BrandConfig.INPUTS_FILE,
                    line = idx + 1,
                    message = "Input \"${input.key}\" exceeds ${BrandConfig.MAX_SELECT_OPTIONS} options.",
                    severity = LintSeverity.WARNING
                )
            }
            if (input.fields.size > BrandConfig.MAX_LIST_FIELDS) {
                issues += SlateLintIssue(
                    code = "parse-error",
                    file = BrandConfig.INPUTS_FILE,
                    line = idx + 1,
                    message = "List input \"${input.key}\" exceeds ${BrandConfig.MAX_LIST_FIELDS} fields.",
                    severity = LintSeverity.WARNING
                )
            }
        }

        // 5. HTML secret leak scan
        htmlLines.forEachIndexed { index, line ->
            checkSecretLeak(line, BrandConfig.HTML_FILE, index + 1, issues)
        }

        return issues
    }

    private fun checkTokensAndHttp(
        line: String,
        file: String,
        lineNum: Int,
        declaredInputs: Set<String>,
        issues: MutableList<SlateLintIssue>
    ) {
        tokenRegex.findAll(line).forEach { match ->
            val token = match.groupValues[1]
            if (token !in BrandConfig.KNOWN_TOKENS &&
                !token.startsWith("input-") &&
                token !in declaredInputs
            ) {
                issues += SlateLintIssue(
                    code = if (token.startsWith("input")) "missing-input" else "unknown-token",
                    file = file,
                    line = lineNum,
                    message = "Unknown token {{$token}}. Verify spelling or declare it in inputs.json.",
                    severity = LintSeverity.WARNING
                )
            }
        }
        if (httpRegex.containsMatchIn(line)) {
            issues += SlateLintIssue(
                code = "insecure-http",
                file = file,
                line = lineNum,
                message = "Insecure http:// URL found. Slate requires HTTPS for external requests.",
                severity = LintSeverity.ERROR,
                autoFixLabel = "Upgrade to https://"
            )
        }
    }

    private fun checkSecretLeak(
        line: String,
        file: String,
        lineNum: Int,
        issues: MutableList<SlateLintIssue>
    ) {
        if (secretPatterns.any { it.containsMatchIn(line) }) {
            issues += SlateLintIssue(
                code = "secret-leak",
                file = file,
                line = lineNum,
                message = "Possible plaintext API key detected. Store secrets in Keystore via secret input.",
                severity = LintSeverity.ERROR
            )
        }
    }

    private fun checkBalancedBraces(
        code: String,
        file: String,
        issues: MutableList<SlateLintIssue>
    ) {
        if (code.isBlank()) return
        // Strip comments & string literals so "{{" inside JS strings never throws a false parse-error
        val stripped = stripCommentsAndStrings(code)
        var balance = 0
        stripped.forEach { ch ->
            if (ch == '{') balance++
            else if (ch == '}') balance--
        }
        if (balance != 0) {
            issues += SlateLintIssue(
                code = "parse-error",
                file = file,
                line = code.lines().size,
                message = "Unbalanced curly braces ({ }) in $file (delta: $balance).",
                severity = LintSeverity.ERROR
            )
        }
    }

    private fun stripCommentsAndStrings(code: String): String {
        val out = StringBuilder(code.length)
        var i = 0
        var inSingle = false
        var inDouble = false
        var inBacktick = false
        var inLineComment = false
        var inBlockComment = false
        while (i < code.length) {
            val c = code[i]
            val next = if (i + 1 < code.length) code[i + 1] else '\u0000'
            when {
                inLineComment -> {
                    if (c == '\n') {
                        inLineComment = false
                        out.append('\n')
                    }
                }
                inBlockComment -> {
                    if (c == '*' && next == '/') {
                        inBlockComment = false
                        i++
                    }
                }
                inSingle -> {
                    if (c == '\\') i++
                    else if (c == '\'') inSingle = false
                }
                inDouble -> {
                    if (c == '\\') i++
                    else if (c == '"') inDouble = false
                }
                inBacktick -> {
                    if (c == '\\') i++
                    else if (c == '`') inBacktick = false
                }
                else -> when {
                    c == '/' && next == '/' -> { inLineComment = true; i++ }
                    c == '/' && next == '*' -> { inBlockComment = true; i++ }
                    c == '\'' -> inSingle = true
                    c == '"' -> inDouble = true
                    c == '`' -> inBacktick = true
                    else -> out.append(c)
                }
            }
            i++
        }
        return out.toString()
    }

    /** Applies all safe automatic fixes and returns the updated widget package. */
    fun autoFix(pkg: SlateWidgetPackage): SlateWidgetPackage {
        var html = pkg.html
        for (tag in forbiddenHtmlTags) {
            html = html.replace(Regex("""<\s*/?\s*$tag[^>]*>""", RegexOption.IGNORE_CASE), "")
        }
        html = html.replace(httpRegex) { it.value.replaceFirst("http://", "https://") }
        if (!html.contains("<main")) {
            html = "<main ${BrandConfig.ATTR_ACTION}=\"block-open\">\n${html.trim()}\n</main>"
        }

        var css = pkg.css.replace(httpRegex) { it.value.replaceFirst("http://", "https://") }
        if (!css.contains("container-type")) {
            css = "main { container-type: size; min-height: 100%; box-sizing: border-box; }\n\n$css"
        }

        val js = pkg.js
            .replace(httpRegex) { it.value.replaceFirst("http://", "https://") }
            .lines()
            .joinToString("\n") { line ->
                if (line.contains("setInterval(") && !line.trimStart().startsWith("//")) {
                    "// [slate-lint] disabled: $line"
                } else line
            }

        return pkg.copy(html = html.trim(), css = css.trim(), js = js.trim())
    }
}
