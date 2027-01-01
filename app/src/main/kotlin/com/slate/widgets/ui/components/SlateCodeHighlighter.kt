package com.slate.widgets.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import com.slate.widgets.model.LintSeverity
import com.slate.widgets.model.SlateLintIssue
import com.slate.widgets.ui.theme.SlateColors

/**
 * Live syntax highlighter + inline lint underline VisualTransformation for Slate's Code IDE.
 */
class SlateCodeVisualTransformation(
    private val language: String,
    private val lintIssues: List<SlateLintIssue>
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val annotated = buildAnnotatedString {
            append(raw)
            // Base code color
            addStyle(SpanStyle(color = SlateColors.TextPrimary), 0, raw.length)

            when (language.uppercase()) {
                "HTML" -> highlightHtml(raw)
                "CSS" -> highlightCss(raw)
                "JS" -> highlightJs(raw)
            }

            // Always highlight {{tokens}} prominently in electric lime
            tokenRegex.findAll(raw).forEach { m ->
                addStyle(
                    SpanStyle(color = SlateColors.AccentLime, fontWeight = FontWeight.Bold),
                    m.range.first,
                    m.range.last + 1
                )
            }

            // Underline lines with active lint issues
            if (lintIssues.isNotEmpty() && raw.isNotEmpty()) {
                val lines = raw.lines()
                var offset = 0
                lines.forEachIndexed { idx, line ->
                    val lineNum = idx + 1
                    val issue = lintIssues.firstOrNull { it.line == lineNum }
                    if (issue != null && line.isNotEmpty()) {
                        val color = when (issue.severity) {
                            LintSeverity.ERROR -> SlateColors.ErrorRed
                            LintSeverity.WARNING -> SlateColors.AccentLime
                            LintSeverity.INFO -> SlateColors.AccentSky
                        }
                        val bg = when (issue.severity) {
                            LintSeverity.ERROR -> SlateColors.ErrorTint.copy(alpha = 0.55f)
                            LintSeverity.WARNING -> SlateColors.AccentLimeSoft
                            LintSeverity.INFO -> SlateColors.AccentSkySoft
                        }
                        addStyle(
                            SpanStyle(
                                background = bg,
                                textDecoration = TextDecoration.Underline,
                                color = color
                            ),
                            offset,
                            (offset + line.length).coerceAtMost(raw.length)
                        )
                    }
                    offset += line.length + 1
                }
            }
        }
        return TransformedText(annotated, OffsetMapping.Identity)
    }

    private fun AnnotatedString.Builder.highlightHtml(raw: String) {
        htmlTagRegex.findAll(raw).forEach { m ->
            addStyle(SpanStyle(color = SlateColors.AccentSky), m.range.first, m.range.last + 1)
        }
        htmlAttrRegex.findAll(raw).forEach { m ->
            addStyle(SpanStyle(color = SlateColors.AccentLavender), m.groups[1]!!.range.first, m.groups[1]!!.range.last + 1)
        }
        stringRegex.findAll(raw).forEach { m ->
            addStyle(SpanStyle(color = SlateColors.SuccessGreen), m.range.first, m.range.last + 1)
        }
        htmlCommentRegex.findAll(raw).forEach { m ->
            addStyle(SpanStyle(color = SlateColors.TextMuted), m.range.first, m.range.last + 1)
        }
    }

    private fun AnnotatedString.Builder.highlightCss(raw: String) {
        cssSelectorRegex.findAll(raw).forEach { m ->
            addStyle(SpanStyle(color = SlateColors.AccentLavender, fontWeight = FontWeight.Medium), m.groups[1]!!.range.first, m.groups[1]!!.range.last + 1)
        }
        cssPropRegex.findAll(raw).forEach { m ->
            addStyle(SpanStyle(color = SlateColors.AccentSky), m.groups[1]!!.range.first, m.groups[1]!!.range.last + 1)
        }
        hexColorRegex.findAll(raw).forEach { m ->
            addStyle(SpanStyle(color = SlateColors.SuccessGreen, fontWeight = FontWeight.Medium), m.range.first, m.range.last + 1)
        }
        cssVarRegex.findAll(raw).forEach { m ->
            addStyle(SpanStyle(color = SlateColors.AccentLime), m.range.first, m.range.last + 1)
        }
        blockCommentRegex.findAll(raw).forEach { m ->
            addStyle(SpanStyle(color = SlateColors.TextMuted), m.range.first, m.range.last + 1)
        }
    }

    private fun AnnotatedString.Builder.highlightJs(raw: String) {
        jsKeywordRegex.findAll(raw).forEach { m ->
            addStyle(SpanStyle(color = SlateColors.AccentLavender, fontWeight = FontWeight.SemiBold), m.range.first, m.range.last + 1)
        }
        stringRegex.findAll(raw).forEach { m ->
            addStyle(SpanStyle(color = SlateColors.SuccessGreen), m.range.first, m.range.last + 1)
        }
        jsNumberRegex.findAll(raw).forEach { m ->
            addStyle(SpanStyle(color = Color(0xFFFB923C)), m.range.first, m.range.last + 1)
        }
        lineCommentRegex.findAll(raw).forEach { m ->
            addStyle(SpanStyle(color = SlateColors.TextMuted), m.range.first, m.range.last + 1)
        }
        blockCommentRegex.findAll(raw).forEach { m ->
            addStyle(SpanStyle(color = SlateColors.TextMuted), m.range.first, m.range.last + 1)
        }
    }

    companion object {
        private val tokenRegex = Regex("""\{\{[^}]+\}\}""")
        private val htmlTagRegex = Regex("""</?[a-zA-Z0-9-]+|\s*/?>""")
        private val htmlAttrRegex = Regex("""\s([a-zA-Z0-9-:]+)(?==)""")
        private val htmlCommentRegex = Regex("""<!--[\s\S]*?-->""")
        private val stringRegex = Regex(""""[^"]*"|'[^']*'|`[^`]*`""")
        private val cssSelectorRegex = Regex("""^([^{/\n]+)(?=\s*\{)""", RegexOption.MULTILINE)
        private val cssPropRegex = Regex("""\b([a-z-]+)(?=\s*:)""")
        private val hexColorRegex = Regex("""#[0-9a-fA-F]{3,8}\b""")
        private val cssVarRegex = Regex("""var\(--[a-zA-Z0-9-]+\)""")
        private val jsKeywordRegex = Regex("""\b(const|let|var|function|return|if|else|for|while|try|catch|new|null|true|false|window|document)\b""")
        private val jsNumberRegex = Regex("""\b\d+(\.\d+)?\b""")
        private val lineCommentRegex = Regex("""//[^\n]*""")
        private val blockCommentRegex = Regex("""/\*[\s\S]*?\*/""")
    }
}
