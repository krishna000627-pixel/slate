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

data class CanvasStyle(
    val backgroundHex: String = "#16151E",
    val accentHex: String = "#A78BFA",
    val cornerRadiusDp: Int = 20,
    val paddingDp: Int = 14
)

/**
 * Bidirectional Visual Blocks <-> HTML/CSS sync using `data-slate-block-id` markers.
 */
object SlateVisualBlocksEngine {

    private val blockRegex = Regex(
        """<([a-z0-9]+)[^>]*${BrandConfig.ATTR_BLOCK_ID}="([^"]+)"([^>]*)>(.*?)</\1>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val classRegex = Regex("""class="([^"]+)"""")
    private val actionRegex = Regex("""${BrandConfig.ATTR_ACTION}="([^"]+)"""")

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
            val attrs = m.groupValues[3]
            val cls = classRegex.find(attrs)?.groupValues?.get(1).orEmpty().lowercase()
            val action = actionRegex.find(attrs)?.groupValues?.get(1).orEmpty()
            val inner = m.groupValues[4].replace(Regex("<[^>]+>"), " ").trim()
            val type = when {
                tag == "button" || cls.contains("btn") -> SlateBlockType.BUTTON
                cls.contains("ring") || id.contains("ring") -> SlateBlockType.RING
                cls.contains("bar") || cls.contains("track") || id.contains("bar") -> SlateBlockType.BAR
                cls.contains("list") || cls.contains("item") -> SlateBlockType.LIST
                cls.contains("stack") || cls.contains("row") -> SlateBlockType.STACK
                cls.contains("spacer") -> SlateBlockType.SPACER
                cls.contains("metric") || cls.contains("time") || id.contains("clock") || id.contains("metric") -> SlateBlockType.METRIC
                else -> SlateBlockType.TEXT
            }
            VisualBlock(
                id = id,
                type = type,
                content = inner.ifBlank { type.defaultHtml },
                action = action
            )
        }
    }

    fun generateHtml(blocks: List<VisualBlock>): String {
        val body = blocks.joinToString("\n") { block ->
            val idAttr = "${BrandConfig.ATTR_BLOCK_ID}=\"${block.id}\""
            val actionAttr = if (block.action.isNotBlank()) " ${BrandConfig.ATTR_ACTION}=\"${block.action}\"" else ""
            when (block.type) {
                SlateBlockType.TEXT -> "  <div $idAttr$actionAttr class=\"blk-text\">${block.content}</div>"
                SlateBlockType.METRIC -> "  <div $idAttr$actionAttr class=\"blk-metric\">${block.content}</div>"
                SlateBlockType.RING -> "  <div $idAttr$actionAttr class=\"blk-ring\"><span>${block.content}</span></div>"
                SlateBlockType.BAR -> "  <div $idAttr$actionAttr class=\"blk-bar\"><div class=\"fill\"></div></div>"
                SlateBlockType.BUTTON -> "  <button $idAttr${actionAttr.ifBlank { " ${BrandConfig.ATTR_ACTION}=\"refresh\"" }} class=\"blk-btn\">${block.content}</button>"
                SlateBlockType.LIST -> "  <div $idAttr$actionAttr class=\"blk-list\">${block.content}</div>"
                SlateBlockType.STACK -> "  <div $idAttr$actionAttr class=\"blk-stack\">${block.content}</div>"
                SlateBlockType.SPACER -> "  <div $idAttr class=\"blk-spacer\"></div>"
            }
        }
        return "<main ${BrandConfig.ATTR_ACTION}=\"block-open\" class=\"card\">\n$body\n</main>"
    }

    /** Generates complete responsive OLED CSS for Visual Blocks + custom CanvasStyle. */
    fun generateCss(style: CanvasStyle): String = """
        main.card {
          container-type: size;
          min-height: 100%;
          width: 100%;
          padding: ${style.paddingDp}px;
          border-radius: ${style.cornerRadiusDp}px;
          background: ${style.backgroundHex};
          color: #F5F4F8;
          display: flex;
          flex-direction: column;
          justify-content: space-between;
          gap: 6px;
          border: 1px solid rgba(255,255,255,0.09);
        }
        .blk-text { font-size: 9cqmin; color: #A4A1B5; font-weight: 500; }
        .blk-metric { font-size: 26cqmin; font-weight: 700; letter-spacing: -0.04em; color: #F5F4F8; line-height: 1.05; }
        .blk-ring {
          width: 48cqmin; height: 48cqmin; border-radius: 50%;
          background: conic-gradient(${style.accentHex} calc(var(--battery, 0.72) * 360deg), #262533 0);
          display: grid; place-items: center; align-self: center;
        }
        .blk-ring span {
          width: 36cqmin; height: 36cqmin; border-radius: 50%;
          background: ${style.backgroundHex};
          display: grid; place-items: center;
          font-size: 10cqmin; font-weight: 700; font-family: monospace; color: #F5F4F8;
        }
        .blk-bar { height: 6px; border-radius: 99px; background: #2B2938; overflow: hidden; width: 100%; }
        .blk-bar .fill { height: 100%; width: calc(var(--day-progress, 0.52) * 100%); background: linear-gradient(90deg, ${style.accentHex}, #CCFF3F); border-radius: 99px; }
        .blk-btn {
          border: none; border-radius: 999px; padding: 7px 14px;
          background: ${style.accentHex}; color: #0E0B1A;
          font-size: 9cqmin; font-weight: 700; align-self: flex-start;
        }
        .blk-list { font-size: 8.5cqmin; padding: 6px 8px; border-radius: 10px; background: rgba(255,255,255,0.06); color: #F5F4F8; }
        .blk-stack { display: flex; align-items: center; justify-content: space-between; font-size: 10cqmin; font-weight: 600; color: ${style.accentHex}; }
        .blk-spacer { flex: 1; min-height: 4px; }
    """.trimIndent()

    fun parseCanvasStyle(css: String, fallbackAccent: String = "#A78BFA"): CanvasStyle {
        val bg = Regex("""background\s*:\s*(#[0-9a-fA-F]{6})""").find(css)?.groupValues?.get(1) ?: "#16151E"
        val radius = Regex("""border-radius\s*:\s*(\d+)px""").find(css)?.groupValues?.get(1)?.toIntOrNull() ?: 20
        val pad = Regex("""padding\s*:\s*(\d+)px""").find(css)?.groupValues?.get(1)?.toIntOrNull() ?: 14
        return CanvasStyle(
            backgroundHex = bg,
            accentHex = fallbackAccent,
            cornerRadiusDp = radius.coerceIn(8, 32),
            paddingDp = pad.coerceIn(8, 24)
        )
    }

    /** Patches existing CSS card background, radius, padding, and accent while keeping custom rules intact. */
    fun applyCanvasStyle(existingCss: String, style: CanvasStyle): String {
        var css = existingCss
        if (!css.contains("main")) return generateCss(style)
        css = if (Regex("""(main[^{]*\{[^}]*?)background\s*:\s*[^;]+;""", RegexOption.DOT_MATCHES_ALL).containsMatchIn(css)) {
            css.replaceFirst(
                Regex("""(main[^{]*\{[^}]*?)background\s*:\s*[^;]+;""", RegexOption.DOT_MATCHES_ALL),
                "$1background: ${style.backgroundHex};"
            )
        } else css
        css = if (Regex("""(main[^{]*\{[^}]*?)border-radius\s*:\s*[^;]+;""", RegexOption.DOT_MATCHES_ALL).containsMatchIn(css)) {
            css.replaceFirst(
                Regex("""(main[^{]*\{[^}]*?)border-radius\s*:\s*[^;]+;""", RegexOption.DOT_MATCHES_ALL),
                "$1border-radius: ${style.cornerRadiusDp}px;"
            )
        } else css
        css = if (Regex("""(main[^{]*\{[^}]*?)padding\s*:\s*[^;]+;""", RegexOption.DOT_MATCHES_ALL).containsMatchIn(css)) {
            css.replaceFirst(
                Regex("""(main[^{]*\{[^}]*?)padding\s*:\s*[^;]+;""", RegexOption.DOT_MATCHES_ALL),
                "$1padding: ${style.paddingDp}px;"
            )
        } else css
        return css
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
