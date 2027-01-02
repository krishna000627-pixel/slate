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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slate.widgets.model.InputType
import com.slate.widgets.model.SlateInputDefinition
import com.slate.widgets.model.SlateWidgetPackage
import com.slate.widgets.ui.components.parseHexColor
import com.slate.widgets.ui.theme.SlateColors
import com.slate.widgets.ui.theme.SlateMonoFont

/**
 * Dynamic, schema-driven Pre-Add Widget Setup Sheet.
 * Renders ONLY the widget's real `inputsSchema` fields (text, number, toggle, select,
 * color, date, url, image, list) plus universal appearance cards (Accent, Card colour,
 * Background incl. Image URL support). Never shows fake habit lists on non-habit widgets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetSetupSheet(
    widget: SlateWidgetPackage,
    sizeKey: String,
    onDismiss: () -> Unit,
    onAddToHome: (SlateWidgetPackage, String) -> Unit
) {
    val schemaInputs = widget.inputsSchema.inputs
    val values = remember(widget.manifest.id) {
        mutableStateMapOf<String, String>().apply {
            schemaInputs.forEach { def ->
                put(def.key, widget.inputValues[def.key] ?: def.defaultValue)
            }
            putAll(widget.inputValues)
        }
    }

    var accentHex by remember(widget.manifest.id) {
        mutableStateOf(widget.inputValues["accent"] ?: widget.manifest.accentHex)
    }
    var cardColorMode by remember(widget.manifest.id) {
        mutableStateOf(widget.inputValues["card_color"]?.replaceFirstChar { it.uppercaseChar() } ?: "Ink")
    }
    var backgroundMode by remember(widget.manifest.id) {
        mutableStateOf(widget.inputValues["background_mode"]?.replaceFirstChar { it.uppercaseChar() } ?: "Card")
    }
    var bgImageUrl by remember(widget.manifest.id) {
        mutableStateOf(widget.inputValues["bg_image"].orEmpty())
    }
    var customSize by remember(sizeKey) { mutableStateOf(sizeKey) }

    val accentSwatches = listOf("#A78BFA", "#CCFF3F", "#5EEAD4", "#60A5FA", "#4ADE80", "#FB923C", "#F472B6")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SlateColors.SurfaceSheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(widget.manifest.name, color = SlateColors.TextPrimary, style = MaterialTheme.typography.headlineMedium)
                Text(
                    if (schemaInputs.isEmpty()) "Choose size and appearance before pinning."
                    else "Filled in once, then kept on this phone.",
                    color = SlateColors.TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Dynamic schema-driven input cards (unique to each widget!)
            schemaInputs.forEach { def ->
                val current = values[def.key] ?: def.defaultValue
                when (def.type) {
                    InputType.list -> ListInputCard(
                        def = def,
                        rawValue = current,
                        onChange = { values[def.key] = it }
                    )

                    InputType.toggle -> SetupCard(
                        icon = Icons.Rounded.ToggleOn,
                        title = def.label,
                        note = def.description.ifBlank { "Toggle this option on or off." }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val checked = current.equals("true", ignoreCase = true) || current == "1"
                            Text(if (checked) "Enabled" else "Disabled", color = SlateColors.TextPrimary, style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = checked,
                                onCheckedChange = { values[def.key] = if (it) "true" else "false" }
                            )
                        }
                    }

                    InputType.number -> SetupCard(
                        icon = Icons.Rounded.Tune,
                        title = def.label,
                        note = def.description.ifBlank { "Adjust the numeric value." }
                    ) {
                        val num = current.toIntOrNull() ?: def.defaultValue.toIntOrNull() ?: 0
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SlateColors.SurfaceSheet)
                                    .clickable { values[def.key] = (num - 1).coerceAtLeast(0).toString() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Remove, "Decrease", tint = SlateColors.TextPrimary)
                            }
                            Text(
                                "$num",
                                color = SlateColors.AccentLime,
                                fontFamily = SlateMonoFont,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SlateColors.SurfaceSheet)
                                    .clickable { values[def.key] = (num + 1).toString() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Add, "Increase", tint = SlateColors.TextPrimary)
                            }
                        }
                    }

                    InputType.select -> SetupCard(
                        icon = Icons.Rounded.Tune,
                        title = def.label,
                        note = def.description.ifBlank { "Pick one option." }
                    ) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            def.options.ifEmpty { listOf(def.defaultValue) }.forEach { opt ->
                                SetupPill(opt, active = current == opt) { values[def.key] = opt }
                            }
                        }
                    }

                    InputType.color -> SetupCard(
                        icon = Icons.Rounded.Palette,
                        title = def.label,
                        note = def.description.ifBlank { "Pick a highlight color." }
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            accentSwatches.forEach { hex ->
                                val active = current.equals(hex, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(parseHexColor(hex))
                                        .border(if (active) 2.5.dp else 0.dp, Color.White, CircleShape)
                                        .clickable { values[def.key] = hex }
                                )
                            }
                        }
                    }

                    InputType.image -> SetupCard(
                        icon = Icons.Rounded.Image,
                        title = def.label,
                        note = def.description.ifBlank { "Paste an HTTPS image URL for the background." }
                    ) {
                        OutlinedTextField(
                            value = current,
                            onValueChange = { values[def.key] = it },
                            placeholder = { Text("https://example.com/bg.jpg", fontSize = 13.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    InputType.date -> SetupCard(
                        icon = Icons.Rounded.CalendarMonth,
                        title = def.label,
                        note = def.description.ifBlank { "Format: YYYY-MM-DD" }
                    ) {
                        OutlinedTextField(
                            value = current,
                            onValueChange = { values[def.key] = it },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    else -> SetupCard(
                        icon = Icons.Rounded.TextFields,
                        title = def.label,
                        note = def.description.ifBlank { "Kept locally on your phone." }
                    ) {
                        OutlinedTextField(
                            value = current,
                            onValueChange = { values[def.key] = it },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Universal Widget Size Card
            SetupCard(
                icon = Icons.Rounded.Tune,
                title = "Widget size",
                note = "You can also resize on your home screen later."
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    widget.manifest.supportedSizes
                        .filter { it in listOf("2x2", "4x2", "4x4") }
                        .ifEmpty { listOf("2x2", "4x2", "4x4") }
                        .forEach { sz ->
                            SetupPill(sz.replace('x', '×'), active = customSize == sz) { customSize = sz }
                        }
                }
            }

            // Universal Accent Card
            SetupCard(
                icon = Icons.Rounded.Palette,
                title = "Accent colour",
                note = "Applies immediately to rings, progress bars, and highlights."
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    accentSwatches.forEach { hex ->
                        val active = accentHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(if (active) 2.5.dp else 0.dp, Color.White, CircleShape)
                                .clickable { accentHex = hex }
                        )
                    }
                }
            }

            // Card colour mode
            SetupCard(
                icon = Icons.Rounded.Palette,
                title = "Card colour",
                note = "Ink keeps this widget's own palette. Wallpaper tints the card with Material You colours."
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Ink", "Wallpaper").forEach { mode ->
                        SetupPill(mode, active = cardColorMode == mode) { cardColorMode = mode }
                    }
                }
            }

            // Background mode (Card / Transparent / Image)
            SetupCard(
                icon = Icons.Rounded.Image,
                title = "Background",
                note = "Card keeps the fill. Transparent floats on your wallpaper. Image adds a photo behind the widget."
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Card", "Transparent", "Image").forEach { mode ->
                        SetupPill(mode, active = backgroundMode == mode) { backgroundMode = mode }
                    }
                }
                if (backgroundMode == "Image") {
                    OutlinedTextField(
                        value = bgImageUrl,
                        onValueChange = { bgImageUrl = it },
                        placeholder = { Text("https://... background image URL", fontSize = 13.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    val updatedInputs = values.toMutableMap().apply {
                        put("accent", accentHex)
                        put("card_color", cardColorMode.lowercase())
                        put("background_mode", backgroundMode.lowercase())
                        if (backgroundMode == "Image" && bgImageUrl.isNotBlank()) {
                            put("bg_image", bgImageUrl.trim())
                        }
                    }
                    var updatedCss = widget.css
                    when (backgroundMode) {
                        "Transparent" -> {
                            updatedCss = updatedCss.replace(
                                Regex("""(main[^{]*\{[^}]*?)background\s*:\s*[^;]+;""", RegexOption.DOT_MATCHES_ALL),
                                "$1background: transparent;"
                            )
                        }
                        "Image" -> if (bgImageUrl.startsWith("https://")) {
                            updatedCss = "$updatedCss\nmain { background-image: linear-gradient(180deg, rgba(11,10,16,0.38), rgba(11,10,16,0.78)), url('${bgImageUrl.trim()}') !important; background-size: cover !important; background-position: center !important; }"
                        }
                    }
                    val updated = widget.copy(
                        manifest = widget.manifest.copy(accentHex = accentHex, defaultSize = customSize),
                        inputValues = updatedInputs,
                        css = updatedCss
                    )
                    onAddToHome(updated, customSize)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SlateColors.AccentLavender,
                    contentColor = SlateColors.OnLavender
                )
            ) {
                Text("Add to Home", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Reset",
                    color = SlateColors.TextPrimary,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            schemaInputs.forEach { def -> values[def.key] = def.defaultValue }
                            accentHex = widget.manifest.accentHex
                            cardColorMode = "Ink"
                            backgroundMode = "Card"
                            bgImageUrl = ""
                            customSize = widget.manifest.defaultSize
                        }
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "Not now",
                    color = SlateColors.TextMuted,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun ListInputCard(
    def: SlateInputDefinition,
    rawValue: String,
    onChange: (String) -> Unit
) {
    val items = rawValue.split("\n").filter { it.isNotBlank() }
    var draftText by remember { mutableStateOf("") }

    SetupCard(
        icon = Icons.Rounded.Tune,
        title = def.label,
        note = def.description.ifBlank { "Up to 8 short items." }
    ) {
        items.forEachIndexed { idx, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SlateColors.SurfaceSheet)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(item, color = SlateColors.TextPrimary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Remove",
                    tint = SlateColors.TextMuted,
                    modifier = Modifier.size(16.dp).clickable {
                        val updated = items.filterIndexed { i, _ -> i != idx }
                        onChange(updated.joinToString("\n"))
                    }
                )
            }
        }
        if (items.size < 8) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draftText,
                    onValueChange = { if (it.length <= 40) draftText = it },
                    placeholder = { Text("Add an item…", fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SlateColors.SurfaceSheet)
                        .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(12.dp))
                        .clickable {
                            val clean = draftText.trim()
                            if (clean.isNotBlank()) {
                                onChange((items + clean).joinToString("\n"))
                                draftText = ""
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Add, null, tint = SlateColors.AccentLavender, modifier = Modifier.size(16.dp))
                        Text("Add", color = SlateColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupCard(icon: ImageVector, title: String, note: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SlateColors.SurfaceCard)
            .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)).background(SlateColors.AccentLavenderSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = SlateColors.AccentLavender, modifier = Modifier.size(16.dp))
            }
            Text(title, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
        }
        Text(note, color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
        content()
    }
}

@Composable
private fun SetupPill(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) SlateColors.AccentLavenderSoft else SlateColors.SurfaceSheet)
            .border(1.dp, if (active) SlateColors.AccentLavender else SlateColors.BorderSubtle, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (active) SlateColors.TextPrimary else SlateColors.TextSecondary,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
