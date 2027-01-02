package com.slate.widgets.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slate.widgets.data.SlateTokenEngine
import com.slate.widgets.model.SlateWidgetPackage
import com.slate.widgets.ui.components.MeshBackdrop
import com.slate.widgets.ui.components.SlateLiveWebViewPreview
import com.slate.widgets.ui.components.parseHexColor
import com.slate.widgets.ui.theme.SlateColors
import com.slate.widgets.ui.theme.SlateMonoFont
import kotlin.math.roundToInt

private data class RemixThemePreset(
    val id: String,
    val label: String,
    val bgCss: String,
    val textHex: String,
    val mutedHex: String,
    val borderCss: String,
    val fontCss: String = ""
)

private val REMIX_THEMES = listOf(
    RemixThemePreset("original", "Original", "", "", "", ""),
    RemixThemePreset(
        id = "oled",
        label = "Slate Graphite",
        bgCss = "linear-gradient(145deg, rgba(32,38,52,0.92) 0%, rgba(20,24,33,0.95) 100%)",
        textHex = "#F0F4F8",
        mutedHex = "#9FB0C7",
        borderCss = "1px solid rgba(255,255,255,0.16)"
    ),
    RemixThemePreset(
        id = "nothing",
        label = "Nothing Dot",
        bgCss = "radial-gradient(rgba(255,255,255,0.09) 1px, transparent 1px) 0 0 / 7px 7px, #0A0A0A",
        textHex = "#FFFFFF",
        mutedHex = "#9CA3AF",
        borderCss = "1px solid rgba(255,255,255,0.22)",
        fontCss = "font-family: ui-monospace, 'SFMono-Regular', monospace !important;"
    ),
    RemixThemePreset(
        id = "material",
        label = "Material You",
        bgCss = "linear-gradient(145deg, #2B2440 0%, #1C2636 100%)",
        textHex = "#F3EFFD",
        mutedHex = "#B7AECB",
        borderCss = "1px solid rgba(167,139,250,0.34)"
    ),
    RemixThemePreset(
        id = "sunset",
        label = "Sunset Warm",
        bgCss = "linear-gradient(145deg, #2B171D 0%, #191118 100%)",
        textHex = "#FFF3EC",
        mutedHex = "#C9A59B",
        borderCss = "1px solid rgba(251,146,60,0.34)"
    ),
    RemixThemePreset(
        id = "forest",
        label = "Forest Sage",
        bgCss = "linear-gradient(145deg, #10241D 0%, #0B1613 100%)",
        textHex = "#ECFEF5",
        mutedHex = "#90B8A8",
        borderCss = "1px solid rgba(74,222,128,0.32)"
    ),
    RemixThemePreset(
        id = "light",
        label = "Clean Light",
        bgCss = "linear-gradient(145deg, #FAF9FE 0%, #ECEAF6 100%)",
        textHex = "#151320",
        mutedHex = "#5A5570",
        borderCss = "1px solid rgba(21,19,32,0.12)"
    )
)

private data class RemixFontPreset(
    val id: String,
    val label: String,
    val cssFamily: String
)

private val REMIX_FONTS = listOf(
    RemixFontPreset("original", "Original", ""),
    RemixFontPreset("sans", "Modern Sans", "system-ui, -apple-system, Roboto, 'Inter', sans-serif"),
    RemixFontPreset("mono", "Mono Tech", "ui-monospace, 'SFMono-Regular', 'Roboto Mono', monospace"),
    RemixFontPreset("serif", "Editorial Serif", "Georgia, 'Noto Serif', 'Times New Roman', serif"),
    RemixFontPreset("rounded", "Rounded Soft", "'Nunito', 'Quicksand', ui-rounded, sans-serif"),
    RemixFontPreset("pixel", "Pixel Retro", "'Courier New', ui-monospace, monospace")
)

private val KNOWN_ACCENT_SHADES = listOf(
    "#5EEAD4", "#6EE7B7", "#2DD4BF", "#99F6E4",
    "#A78BFA", "#9C8CFF", "#C4B5FD", "#D8CBFF",
    "#CCFF3F", "#C4F169", "#E2FF7A",
    "#4ADE80", "#34D399", "#86EFAC",
    "#60A5FA", "#93C5FD",
    "#FB923C", "#FDBA74",
    "#F472B6", "#FF3B30"
)

private val REMIX_ACCENTS = listOf(
    "#9C8CFF", "#C4F169", "#5EEAD4", "#60A5FA", "#34D399", "#FB923C", "#F472B6", "#FF3B30"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemixStudioSheet(
    source: SlateWidgetPackage,
    snapshot: SlateTokenEngine.Snapshot,
    onDismiss: () -> Unit,
    onCreateRemix: (SlateWidgetPackage) -> Unit,
    onSaveOnly: (SlateWidgetPackage) -> Unit = onCreateRemix,
    onSendToAi: (String) -> Unit,
    onCopied: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboard = LocalClipboardManager.current

    var draftName by remember(source.manifest.id) { mutableStateOf("${source.manifest.name} Remix") }
    var selectedAccent by remember(source.manifest.id) { mutableStateOf(source.inputValues["accent"] ?: source.manifest.accentHex) }
    var selectedThemeId by remember(source.manifest.id) { mutableStateOf("original") }
    var selectedFontId by remember(source.manifest.id) { mutableStateOf("original") }
    var cornerRadius by remember(source.manifest.id) { mutableFloatStateOf(20f) }
    var paddingPx by remember(source.manifest.id) { mutableFloatStateOf(14f) }
    var bgMode by remember(source.manifest.id) { mutableStateOf("Card") }
    var bgImageUrl by remember(source.manifest.id) { mutableStateOf(source.inputValues["bg_image"] ?: "") }
    var twistPrompt by remember(source.manifest.id) { mutableStateOf("") }

    val selectedTheme = REMIX_THEMES.firstOrNull { it.id == selectedThemeId } ?: REMIX_THEMES.first()
    val selectedFont = REMIX_FONTS.firstOrNull { it.id == selectedFontId } ?: REMIX_FONTS.first()

    val mutatedWidget = remember(
        source,
        draftName,
        selectedAccent,
        selectedThemeId,
        selectedFontId,
        cornerRadius,
        paddingPx,
        bgMode,
        bgImageUrl
    ) {
        applyRemixMutation(
            source = source,
            newName = draftName.trim().ifBlank { "${source.manifest.name} Remix" },
            accentHex = selectedAccent,
            theme = selectedTheme,
            font = selectedFont,
            radiusPx = cornerRadius.roundToInt(),
            paddingPx = paddingPx.roundToInt(),
            bgMode = bgMode,
            bgImageUrl = bgImageUrl.trim()
        )
    }

    val remixPrompt = remember(source.manifest.name, draftName, selectedTheme.label, selectedFont.label, selectedAccent, cornerRadius, paddingPx, bgMode, bgImageUrl, twistPrompt) {
        buildString {
            append("Remix the Slate widget \"${source.manifest.name}\" (${source.manifest.defaultSize}, ${source.manifest.category}) ")
            append("into \"$draftName\". ")
            append("Theme: ${selectedTheme.label}. Font: ${selectedFont.label}. Accent: $selectedAccent. ")
            append("Corner radius: ${cornerRadius.roundToInt()}px, padding: ${paddingPx.roundToInt()}px. ")
            when (bgMode) {
                "Transparent" -> append("Background: transparent glass floating directly on the wallpaper. ")
                "Image" -> append("Background: image URL (${bgImageUrl.ifBlank { "user HTTPS image" }}) with subtle dark scrim. ")
                else -> append("Background: solid styled card surface. ")
            }
            if (twistPrompt.isNotBlank()) {
                append("Custom twist: ${twistPrompt.trim()}. ")
            }
            append("Keep all existing {{tokens}} and interactive window.slate.setInput() controls working.")
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateColors.SurfaceSheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Remix Studio", color = SlateColors.TextPrimary, style = MaterialTheme.typography.headlineSmall)
                    Text("Mutate style, theme, background & prompt live", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, "Close", tint = SlateColors.TextSecondary)
                }
            }

            // Live interactive mutated preview
            MeshBackdrop(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                SlateLiveWebViewPreview(
                    widget = mutatedWidget,
                    snapshot = snapshot,
                    interactive = true,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(
                            width = if (source.manifest.defaultSize == "2x2") 148.dp else 280.dp,
                            height = 140.dp
                        )
                        .clip(RoundedCornerShape(cornerRadius.dp))
                )
            }

            OutlinedTextField(
                value = draftName,
                onValueChange = { draftName = it },
                label = { Text("Remix name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Accent Color Swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ACCENT COLOUR", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    REMIX_ACCENTS.forEach { hex ->
                        val active = hex.equals(selectedAccent, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(
                                    width = if (active) 2.5.dp else 1.dp,
                                    color = if (active) Color.White else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedAccent = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (active) {
                                Icon(Icons.Rounded.Check, null, tint = Color(0xFF10131C), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Theme Presets
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("THEME PRESET", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    REMIX_THEMES.forEach { preset ->
                        val active = preset.id == selectedThemeId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) SlateColors.AccentLavender else SlateColors.SurfaceCard)
                                .border(
                                    1.dp,
                                    if (active) SlateColors.AccentLavender else SlateColors.BorderSubtle,
                                    RoundedCornerShape(999.dp)
                                )
                                .clickable { selectedThemeId = preset.id }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                preset.label,
                                color = if (active) SlateColors.OnLavender else SlateColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Font Style Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("FONT STYLE", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    REMIX_FONTS.forEach { font ->
                        val active = font.id == selectedFontId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) SlateColors.AccentLavenderSoft else SlateColors.SurfaceCard)
                                .border(
                                    1.dp,
                                    if (active) SlateColors.AccentLavender else SlateColors.BorderSubtle,
                                    RoundedCornerShape(999.dp)
                                )
                                .clickable { selectedFontId = font.id }
                                .padding(horizontal = 13.dp, vertical = 7.dp)
                        ) {
                            Text(
                                font.label,
                                color = if (active) SlateColors.AccentLavender else SlateColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Corner Radius & Padding sliders
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Radius", color = SlateColors.TextSecondary, fontSize = 12.sp)
                        Text("${cornerRadius.roundToInt()}px", color = SlateColors.AccentLavender, fontFamily = SlateMonoFont, fontSize = 12.sp)
                    }
                    Slider(
                        value = cornerRadius,
                        onValueChange = { cornerRadius = it },
                        valueRange = 8f..32f,
                        colors = SliderDefaults.colors(
                            thumbColor = SlateColors.AccentLavender,
                            activeTrackColor = SlateColors.AccentLavender
                        )
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Padding", color = SlateColors.TextSecondary, fontSize = 12.sp)
                        Text("${paddingPx.roundToInt()}px", color = SlateColors.AccentLavender, fontFamily = SlateMonoFont, fontSize = 12.sp)
                    }
                    Slider(
                        value = paddingPx,
                        onValueChange = { paddingPx = it },
                        valueRange = 6f..24f,
                        colors = SliderDefaults.colors(
                            thumbColor = SlateColors.AccentLavender,
                            activeTrackColor = SlateColors.AccentLavender
                        )
                    )
                }
            }

            // Background Mode
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("BACKGROUND", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Card", "Transparent", "Image").forEach { mode ->
                        val active = mode == bgMode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) SlateColors.AccentLime else SlateColors.SurfaceCard)
                                .border(1.dp, if (active) SlateColors.AccentLime else SlateColors.BorderSubtle, RoundedCornerShape(999.dp))
                                .clickable { bgMode = mode }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                mode,
                                color = if (active) SlateColors.OnLavender else SlateColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                if (bgMode == "Image") {
                    OutlinedTextField(
                        value = bgImageUrl,
                        onValueChange = { bgImageUrl = it },
                        label = { Text("HTTPS image URL") },
                        placeholder = { Text("https://images.unsplash.com/...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Auto-generated matched AI Remix Prompt
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SlateColors.SurfaceCard)
                    .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = SlateColors.AccentLavender, modifier = Modifier.size(16.dp))
                        Text("Matched Remix Prompt", color = SlateColors.TextPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(SlateColors.AccentLavenderSoft)
                            .clickable {
                                clipboard.setText(AnnotatedString(remixPrompt))
                                onCopied("Copied remix prompt")
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.ContentCopy, null, tint = SlateColors.AccentLavender, modifier = Modifier.size(12.dp))
                        Text("Copy", color = SlateColors.AccentLavender, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedTextField(
                    value = twistPrompt,
                    onValueChange = { twistPrompt = it },
                    placeholder = { Text("Optional twist (e.g. add steps bar, make bold)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    remixPrompt,
                    color = SlateColors.TextSecondary,
                    fontFamily = SlateMonoFont,
                    fontSize = 10.5.sp,
                    lineHeight = 15.sp
                )
            }

            // Action Buttons (Save Remix directly, Open in Editor, Send to AI)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onSendToAi(remixPrompt) },
                    modifier = Modifier.weight(0.32f).height(48.dp),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("AI", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { onCreateRemix(mutatedWidget) },
                    modifier = Modifier.weight(0.34f).height(48.dp),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Edit", fontSize = 12.sp)
                }
                Button(
                    onClick = { onSaveOnly(mutatedWidget) },
                    modifier = Modifier.weight(0.34f).height(48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)
                ) {
                    Icon(Icons.Rounded.Check, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

private fun applyRemixMutation(
    source: SlateWidgetPackage,
    newName: String,
    accentHex: String,
    theme: RemixThemePreset,
    font: RemixFontPreset,
    radiusPx: Int,
    paddingPx: Int,
    bgMode: String,
    bgImageUrl: String
): SlateWidgetPackage {
    val oldAccent = source.inputValues["accent"] ?: source.manifest.accentHex
    val originalChanged = !oldAccent.equals(accentHex, ignoreCase = true)
    // Strip any previous remix override block so edits stay idempotent
    var patchedCss = source.css.substringBefore("/* SLATE_REMIX_OVERRIDE */").trimEnd()
    var patchedHtml = source.html

    if (originalChanged) {
        val shadesToSwap = (listOf(oldAccent, source.manifest.accentHex) + KNOWN_ACCENT_SHADES)
            .filter { it.isNotBlank() && !it.equals(accentHex, ignoreCase = true) }
            .distinct()
        shadesToSwap.forEach { shade ->
            patchedCss = patchedCss.replace(shade, accentHex, ignoreCase = true)
            patchedHtml = patchedHtml.replace(shade, accentHex, ignoreCase = true)
        }
    }

    val bgOverride = when (bgMode) {
        "Transparent" -> "background: transparent !important; border-color: rgba(255,255,255,0.16) !important;"
        "Image" -> if (bgImageUrl.isNotBlank()) {
            "background: linear-gradient(180deg, rgba(16,20,28,0.42), rgba(16,20,28,0.72)), url('$bgImageUrl') center/cover no-repeat !important;"
        } else if (theme.bgCss.isNotBlank()) {
            "background: ${theme.bgCss} !important;"
        } else ""
        else -> if (theme.bgCss.isNotBlank()) "background: ${theme.bgCss} !important;" else ""
    }
    val textOverride = if (theme.textHex.isNotBlank()) "color: ${theme.textHex} !important;" else ""
    val borderOverride = if (theme.borderCss.isNotBlank()) "border: ${theme.borderCss} !important;" else ""
    val fontOverride = if (font.cssFamily.isNotBlank()) "font-family: ${font.cssFamily} !important;" else theme.fontCss
    val overrideBlock = buildString {
        appendLine()
        appendLine("/* SLATE_REMIX_OVERRIDE */")
        appendLine(":root { --accent: $accentHex !important; }")
        appendLine("main {")
        appendLine("  border-radius: ${radiusPx}px !important;")
        appendLine("  padding: ${paddingPx}px !important;")
        if (bgOverride.isNotBlank()) appendLine("  $bgOverride")
        if (textOverride.isNotBlank()) appendLine("  $textOverride")
        if (borderOverride.isNotBlank()) appendLine("  $borderOverride")
        if (fontOverride.isNotBlank()) appendLine("  $fontOverride")
        appendLine("}")
        if (font.cssFamily.isNotBlank()) {
            appendLine("main * { font-family: ${font.cssFamily} !important; }")
        }
        if (theme.mutedHex.isNotBlank()) {
            // Keep bright accent panels readable (never wash out .left .lbl inside Mint Pixel!)
            appendLine("main .right .hdr, main .right small, main .artist, main .sub, main .cond { color: ${theme.mutedHex} !important; }")
        }
        appendLine("main .left { color: #091318 !important; }")
        appendLine("main .left .lbl, main .left .num { color: #091318 !important; }")
        appendLine("main button.add, main .play, main .badge { background-color: $accentHex !important; }")
    }

    val nextInputs = source.inputValues.toMutableMap().apply {
        put("accent", accentHex)
        put("background", bgMode.lowercase())
        if (font.id != "original") put("font_style", font.id)
        if (bgMode == "Image" && bgImageUrl.isNotBlank()) put("bg_image", bgImageUrl)
    }

    return source.copy(
        manifest = source.manifest.copy(
            name = newName,
            accentHex = accentHex
        ),
        html = patchedHtml,
        css = patchedCss + overrideBlock,
        inputValues = nextInputs,
        updatedAtMillis = System.currentTimeMillis()
    )
}
