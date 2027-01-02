package com.slate.widgets.ui.sheets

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slate.widgets.editor.CanvasStyle
import com.slate.widgets.editor.VisualBlock
import com.slate.widgets.ui.components.parseHexColor
import com.slate.widgets.ui.theme.SlateColors
import com.slate.widgets.ui.theme.SlateMonoFont

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayersManagerSheet(
    blocks: List<VisualBlock>,
    onDismiss: () -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onDelete: (Int) -> Unit,
    onEditBlock: (Int, VisualBlock) -> Unit,
    onAddNewBlock: () -> Unit
) {
    var editingIndex by remember { mutableStateOf<Int?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SlateColors.SurfaceSheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Layers, null, tint = SlateColors.AccentLavender)
                    Text("Layers (${blocks.size})", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, "Close", tint = SlateColors.TextSecondary)
                }
            }

            if (blocks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SlateColors.SurfaceCard)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No blocks yet. Add your first block below.", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height((blocks.size * 68).coerceIn(100, 320).dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(blocks, key = { idx, b -> "${b.id}-$idx" }) { idx, block ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(SlateColors.SurfaceCard)
                                .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(block.type.label, color = SlateColors.AccentLavender, style = MaterialTheme.typography.labelMedium)
                                Text(
                                    block.content.ifBlank { "(empty)" },
                                    color = SlateColors.TextPrimary,
                                    fontFamily = SlateMonoFont,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = idx > 0) { onMoveUp(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, "Move up", tint = if (idx > 0) SlateColors.TextPrimary else SlateColors.TextMuted, modifier = Modifier.size(16.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = idx < blocks.lastIndex) { onMoveDown(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, "Move down", tint = if (idx < blocks.lastIndex) SlateColors.TextPrimary else SlateColors.TextMuted, modifier = Modifier.size(16.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable { editingIndex = idx },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Edit, "Edit", tint = SlateColors.AccentSky, modifier = Modifier.size(16.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable { onDelete(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Delete, "Delete", tint = SlateColors.ErrorRed, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { onDismiss(); onAddNewBlock() },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)
            ) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add Block", fontWeight = FontWeight.Bold)
            }
        }
    }

    editingIndex?.let { idx ->
        val block = blocks.getOrNull(idx) ?: return@let
        BlockEditDialog(
            block = block,
            onDismiss = { editingIndex = null },
            onSave = { updated ->
                onEditBlock(idx, updated)
                editingIndex = null
            }
        )
    }
}

@Composable
fun BlockEditDialog(
    block: VisualBlock,
    onDismiss: () -> Unit,
    onSave: (VisualBlock) -> Unit
) {
    var content by remember(block.id) { mutableStateOf(block.content) }
    var action by remember(block.id) { mutableStateOf(block.action) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateColors.SurfaceSheet,
        title = { Text("Edit ${block.type.label}", color = SlateColors.TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Text or {{token}}") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = action,
                    onValueChange = { action = it },
                    label = { Text("Tap action (optional, e.g. refresh)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Tokens: {{time}}  {{date}}  {{battery-pct}}  {{temp}}  {{steps}}",
                    color = SlateColors.AccentLime,
                    fontFamily = SlateMonoFont,
                    fontSize = 10.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(block.copy(content = content, action = action.trim())) },
                colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)
            ) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanvasStyleSheet(
    currentStyle: CanvasStyle,
    onDismiss: () -> Unit,
    onApply: (CanvasStyle) -> Unit
) {
    var bgHex by remember(currentStyle) { mutableStateOf(currentStyle.backgroundHex) }
    var accentHex by remember(currentStyle) { mutableStateOf(currentStyle.accentHex) }
    var radius by remember(currentStyle) { mutableStateOf(currentStyle.cornerRadiusDp.toFloat()) }
    var padding by remember(currentStyle) { mutableStateOf(currentStyle.paddingDp.toFloat()) }

    val bgSwatches = listOf("#16151E", "#0E0D14", "#101F18", "#142131", "#22170F", "#271E3E")
    val accentSwatches = listOf("#A78BFA", "#CCFF3F", "#60A5FA", "#4ADE80", "#FB923C", "#EC4899")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SlateColors.SurfaceSheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Palette, null, tint = SlateColors.AccentLavender)
                    Text("Canvas Style", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, "Close", tint = SlateColors.TextSecondary) }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("BACKGROUND", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    bgSwatches.forEach { hex ->
                        val active = hex.equals(bgHex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(if (active) 2.5.dp else 1.dp, if (active) SlateColors.TextPrimary else SlateColors.BorderSubtle, CircleShape)
                                .clickable { bgHex = hex }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ACCENT", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    accentSwatches.forEach { hex ->
                        val active = hex.equals(accentHex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(if (active) 2.5.dp else 0.dp, Color.White, CircleShape)
                                .clickable { accentHex = hex }
                        )
                    }
                }
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("CORNER RADIUS", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall)
                    Text("${radius.toInt()} px", color = SlateColors.AccentLime, fontFamily = SlateMonoFont, fontSize = 11.sp)
                }
                Slider(
                    value = radius,
                    onValueChange = { radius = it },
                    valueRange = 8f..32f,
                    colors = SliderDefaults.colors(thumbColor = SlateColors.AccentLavender, activeTrackColor = SlateColors.AccentLavender)
                )
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("PADDING", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall)
                    Text("${padding.toInt()} px", color = SlateColors.AccentLime, fontFamily = SlateMonoFont, fontSize = 11.sp)
                }
                Slider(
                    value = padding,
                    onValueChange = { padding = it },
                    valueRange = 8f..24f,
                    colors = SliderDefaults.colors(thumbColor = SlateColors.AccentLavender, activeTrackColor = SlateColors.AccentLavender)
                )
            }

            Button(
                onClick = {
                    onApply(CanvasStyle(bgHex, accentHex, radius.toInt(), padding.toInt()))
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)
            ) {
                Text("Apply style", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputsEditorSheet(
    inputs: Map<String, String>,
    onDismiss: () -> Unit,
    onSave: (Map<String, String>) -> Unit
) {
    var map by remember(inputs) { mutableStateOf(inputs.toMutableMap()) }
    var newKey by remember { mutableStateOf("") }
    var newValue by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SlateColors.SurfaceSheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Widget Inputs (${map.size})", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, "Close", tint = SlateColors.TextSecondary) }
            }
            Text(
                "Use {{input.key}} or {{key}} in HTML/CSS and window.slate.getInput('key') in JS.",
                color = SlateColors.TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )

            if (map.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.height((map.size * 72).coerceIn(80, 260).dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(map.entries.toList(), key = { _, e -> e.key }) { _, entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = entry.value,
                                onValueChange = { v ->
                                    map = map.toMutableMap().apply { put(entry.key, v) }
                                },
                                label = { Text(entry.key, fontFamily = SlateMonoFont, fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                map = map.toMutableMap().apply { remove(entry.key) }
                            }) {
                                Icon(Icons.Rounded.Delete, "Remove", tint = SlateColors.ErrorRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newKey,
                    onValueChange = { newKey = it.filter { c -> c.isLetterOrDigit() || c == '_' || c == '-' } },
                    label = { Text("New key") },
                    singleLine = true,
                    modifier = Modifier.weight(0.45f)
                )
                OutlinedTextField(
                    value = newValue,
                    onValueChange = { newValue = it },
                    label = { Text("Value") },
                    singleLine = true,
                    modifier = Modifier.weight(0.55f)
                )
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SlateColors.AccentLavender)
                        .clickable {
                            val k = newKey.trim()
                            if (k.isNotBlank()) {
                                map = map.toMutableMap().apply { put(k, newValue) }
                                newKey = ""
                                newValue = ""
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, "Add input", tint = SlateColors.OnLavender)
                }
            }

            Button(
                onClick = { onSave(map.toMap()); onDismiss() },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)
            ) {
                Text("Save inputs", fontWeight = FontWeight.Bold)
            }
        }
    }
}
