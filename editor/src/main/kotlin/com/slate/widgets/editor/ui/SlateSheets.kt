package com.slate.widgets.editor.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.slate.widgets.editor.ui.theme.*

@Composable
fun NewWidgetSheet(onDescribe: () -> Unit, onCode: () -> Unit, onBlocks: () -> Unit, onDismiss: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(SlateColors.surfaceSheet, RoundedCornerShape(SlateDimens.modalRadius))
            .padding(20.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("New Widget", style = SlateType.headlineLarge)
            Text("×", style = SlateType.labelLarge, modifier = Modifier.clickable { onDismiss() })
        }
        Spacer(Modifier.height(16.dp))
        SheetCard("Describe it", "Natural language AI builder", SlateColors.accentLavender, onDescribe)
        Spacer(Modifier.height(10.dp))
        SheetCard("Code Editor", "HTML / CSS / JS IDE", SlateColors.accentLime, onCode)
        Spacer(Modifier.height(10.dp))
        SheetCard("Visual Blocks", "Drag-and-drop no-code canvas", SlateColors.accentSky, onBlocks)
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SlatePill("Starters", onClick = onDismiss)
            SlatePill("Scan QR", onClick = onDismiss)
            SlatePill("Import .slate", onClick = onDismiss)
        }
    }
}

@Composable
private fun SheetCard(title: String, sub: String, accent: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }
            .background(SlateColors.surfaceCard, RoundedCornerShape(SlateDimens.cardRadius))
            .border(1.dp, SlateColors.borderSubtle, RoundedCornerShape(SlateDimens.cardRadius))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = SlateType.bodyLarge, color = accent)
            Text(sub, style = SlateType.labelMedium, color = SlateColors.textSecondary)
        }
        Text("›", style = SlateType.headlineMedium, color = accent)
    }
}

@Composable
fun SendToAiSheet(onCopy: () -> Unit, onImport: () -> Unit, onDismiss: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(SlateColors.surfaceSheet, RoundedCornerShape(SlateDimens.modalRadius))
            .padding(20.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Send to your AI", style = SlateType.headlineLarge)
            Text("×", style = SlateType.labelLarge, modifier = Modifier.clickable { onDismiss() })
        }
        Spacer(Modifier.height(12.dp))
        Text("FREE", style = SlateType.labelLarge, color = SlateColors.accentLime)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().background(SlateColors.codeSurface, RoundedCornerShape(SlateDimens.cardRadius)).padding(14.dp)) {
            Column {
                Text("READY PROMPT", style = SlateType.labelMedium, color = SlateColors.accentLime)
                Spacer(Modifier.height(6.dp))
                Text("slate-ai-spec.txt + .slate instructions + your prompt + size", style = SlateType.codeMedium)
            }
        }
        Spacer(Modifier.height(14.dp))
        SlatePill("Copy prompt for any AI", filled = true, onClick = onCopy, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Claude", "ChatGPT", "Gemini", "Any/Local").forEach { ai ->
                SlatePill(ai, onClick = onCopy, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(16.dp))
        SlatePill("Got a .slate file back? Import / Paste →", onClick = onImport, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun PresetPickerSheet(onSelect: () -> Unit, onDismiss: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(SlateColors.surfaceSheet, RoundedCornerShape(SlateDimens.modalRadius))
            .padding(20.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Start from a Preset", style = SlateType.headlineLarge)
            Text("×", style = SlateType.labelLarge, modifier = Modifier.clickable { onDismiss() })
        }
        Spacer(Modifier.height(16.dp))
        listOf("Weather Glass Card", "Earbuds L·R·Case", "Wavy Media Player", "Focus Timer").forEach { preset ->
            SlatePill(preset, onClick = onSelect, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
        }
    }
}

@Composable
fun CodeReferenceSheet(onInsert: () -> Unit, onDismiss: () -> Unit) {
    var dontShow by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth().background(SlateColors.surfaceSheet, RoundedCornerShape(SlateDimens.modalRadius))
            .padding(20.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Slate Code Reference", style = SlateType.headlineLarge)
            Text("×", style = SlateType.labelLarge, modifier = Modifier.clickable { onDismiss() })
        }
        Spacer(Modifier.height(12.dp))
        listOf(
            "Built-in libraries" to "window.slate, tokens, inputs",
            "Slate methods" to "setInput, onTap, refresh",
            "Live variables" to "{{battery-pct}}, {{time}}",
            "Native tiles & actions" to "refresh, play-pause, api:<id>"
        ).forEach { (title, desc) ->
            SheetCard(title, desc, SlateColors.accentLime, onInsert)
            Spacer(Modifier.height(8.dp))
        }
        SlatePill("Read Slate Docs ↗", onClick = onInsert, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = dontShow, onCheckedChange = { dontShow = it })
            Text("Don't show again", style = SlateType.labelMedium, color = SlateColors.textSecondary)
        }
    }
}
