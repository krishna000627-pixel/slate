package com.slate.widgets.editor

import com.slate.widgets.config.BrandConfig
import com.slate.widgets.model.DiffLine
import com.slate.widgets.model.DiffLineType
import java.util.UUID

enum class SlateBlockType(val label: String, val defaultHtml: String) {
    TEXT("Text", "Welcome to Slate"),
    METRIC("Metric", "{{battery-pct}}"),
    RING("Ring", "{{battery}}"),
    BAR("Progress Bar", "{{day-progress-pct}}"),
    BUTTON("Button", "Refresh"),
    LIST("List Item", "● {{next-event}}"),
    STACK("Row Stack", "{{time}} · {{temp}}"),
    SPACER("Spacer", "")
}

data class VisualBlock(
    val id: String = "blk-${UUID.randomUUID().toString().take(6)}",
    val type: SlateBlockType,
    val content: String = type.defaultHtml,
    val action: String = if (type == SlateBlockType.BUTTON) "refresh" else ""
)

/**
 * Bidirectional Visual Blocks <-> HTML/CSS sync using `data-slate-block-id` markers.
 */
object SlateVisualBlocksEngine {

    private val blockRegex = Regex(
        """<([a-z0-9]+)[^>]*${BrandConfig.ATTR_BLOCK_ID}="([^"]+)"[^>]*>(.*?)</\1>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    fun parseBlocks(html: String): List<VisualBlock> {
        val matches = blockRegex.findAll(html).toList()
        if (matches.isEmpty()) {
            return listOf(
                VisualBlock("blk-hdr", SlateBlockType.TEXT, "{{date}}"),
                VisualBlock("blk-main", SlateBlockType.METRIC, "{{time}}"),
                VisualBlock("blk-bar", SlateBlockType.BAR, "{{day-progress-pct}}")
            )
        }
        return matches.map { m ->
            val tag = m.groupValues[1].lowercase()
            val id = m.groupValues[2]
            val inner = m.groupValues[3].replace(Regex("<[^>]+>"), " ").trim()
            val type = when {
                tag == "button" -> SlateBlockType.BUTTON
                inner.contains("track") || id.contains("bar") -> SlateBlockType.BAR
                id.contains("ring") -> SlateBlockType.RING
                id.contains("clock") || id.contains("metric") -> SlateBlockType.METRIC
                else -> SlateBlockType.TEXT
            }
            VisualBlock(id = id, type = type, content = inner.ifBlank { type.defaultHtml })
        }
    }

    fun generateHtml(blocks: List<VisualBlock>): String {
        val body = blocks.joinToString("\n") { block ->
            val idAttr = "${BrandConfig.ATTR_BLOCK_ID}=\"${block.id}\""
            val actionAttr = if (block.action.isNotBlank()) " ${BrandConfig.ATTR_ACTION}=\"${block.action}\"" else ""
            when (block.type) {
                SlateBlockType.TEXT -> "  <div $idAttr class=\"blk-text\">${block.content}</div>"
                SlateBlockType.METRIC -> "  <div $idAttr class=\"blk-metric\">${block.content}</div>"
                SlateBlockType.RING -> "  <div $idAttr class=\"blk-ring\"><span>${block.content}</span></div>"
                SlateBlockType.BAR -> "  <div $idAttr class=\"blk-bar\"><div class=\"fill\"></div></div>"
                SlateBlockType.BUTTON -> "  <button $idAttr$actionAttr class=\"blk-btn\">${block.content}</button>"
                SlateBlockType.LIST -> "  <div $idAttr class=\"blk-list\">${block.content}</div>"
                SlateBlockType.STACK -> "  <div $idAttr class=\"blk-stack\">${block.content}</div>"
                SlateBlockType.SPACER -> "  <div $idAttr class=\"blk-spacer\"></div>"
            }
        }
        return "<main ${BrandConfig.ATTR_ACTION}=\"block-open\" class=\"card\">\n$body\n</main>"
    }

    /** Generates a compact unified diff for inline diff cards & version history. */
    fun computeLineDiff(before: String, after: String): List<DiffLine> {
        val oldLines = before.lines()
        val newLines = after.lines()
        val out = mutableListOf<DiffLine>()
        val max = maxOf(oldLines.size, newLines.size)
        for (i in 0 until max) {
            val o = oldLines.getOrNull(i)
            val n = newLines.getOrNull(i)
            when {
                o == n && o != null -> out += DiffLine(o, DiffLineType.CONTEXT)
                o != null && n == null -> out += DiffLine(o, DiffLineType.REMOVE)
                o == null && n != null -> out += DiffLine(n, DiffLineType.ADD)
                o != null && n != null -> {
                    out += DiffLine(o, DiffLineType.REMOVE)
                    out += DiffLine(n, DiffLineType.ADD)
                }
            }
        }
        return out
    }
}
