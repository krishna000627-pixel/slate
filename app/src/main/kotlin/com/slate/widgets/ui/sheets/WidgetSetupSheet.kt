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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slate.widgets.model.SlateWidgetPackage
import com.slate.widgets.ui.theme.SlateColors

/**
 * Pre-Add Widget Setup Sheet ("Filled in once, then kept on this phone.")
 * Matches concept UI: list items with + Add item, custom title/inputs, Card colour (Ink / Wallpaper),
 * Background (Card / Transparent), filled lavender Add to Home, Reset, and Not now.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetSetupSheet(
    widget: SlateWidgetPackage,
    sizeKey: String,
    onDismiss: () -> Unit,
    onAddToHome: (SlateWidgetPackage, String) -> Unit
) {
    val initialList = remember(widget.manifest.id) {
        widget.inputValues["items"]
            ?.split("\n")
            ?.filter { it.isNotBlank() }
            ?: listOf("Drink a glass of water", "Ten minute walk", "Read five pages")
    }
    val listItems = remember(widget.manifest.id) { mutableStateListOf(*initialList.toTypedArray()) }
    var newItemText by remember { mutableStateOf("") }
    var listName by remember(widget.manifest.id) {
        mutableStateOf(widget.inputValues["title"] ?: widget.inputValues["habit_label"] ?: widget.manifest.name)
    }
    var cardColorMode by remember { mutableStateOf("Ink") }
    var backgroundMode by remember { mutableStateOf("Card") }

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
                    "Filled in once, then kept on this phone.",
                    color = SlateColors.TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Items / Habits card
            SetupCard(
                title = "Items",
                note = "Up to 8 short items, about 30 characters each."
            ) {
                listItems.forEachIndexed { idx, item ->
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
                            modifier = Modifier.size(16.dp).clickable { listItems.removeAt(idx) }
                        )
                    }
                }
                if (listItems.size < 8) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newItemText,
                            onValueChange = { if (it.length <= 32) newItemText = it },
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
                                    val clean = newItemText.trim()
                                    if (clean.isNotBlank()) {
                                        listItems.add(clean)
                                        newItemText = ""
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

            // List name / title card
            SetupCard(
                title = "Widget label",
                note = "Optional. Shown on the top line, up to 24 characters."
            ) {
                OutlinedTextField(
                    value = listName,
                    onValueChange = { if (it.length <= 24) listName = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Card colour card
            SetupCard(
                title = "Card colour",
                note = "Ink keeps this widget's own palette. Wallpaper tints the card with Material You colours."
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Ink", "Wallpaper").forEach { mode ->
                        SetupPill(mode, active = cardColorMode == mode) { cardColorMode = mode }
                    }
                }
            }

            // Background card
            SetupCard(
                title = "Background",
                note = "Card keeps the coloured fill. Transparent sits straight on your wallpaper."
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Card", "Transparent").forEach { mode ->
                        SetupPill(mode, active = backgroundMode == mode) { backgroundMode = mode }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    val updatedInputs = widget.inputValues.toMutableMap().apply {
                        put("title", listName.trim().ifBlank { widget.manifest.name })
                        put("items", listItems.joinToString("\n"))
                        put("card_color", cardColorMode.lowercase())
                        put("background_mode", backgroundMode.lowercase())
                    }
                    val updatedCss = if (backgroundMode == "Transparent") {
                        widget.css.replace(Regex("""background\s*:\s*#[0-9a-fA-F]{6}\s*;"""), "background: transparent;")
                    } else {
                        widget.css
                    }
                    val updated = widget.copy(inputValues = updatedInputs, css = updatedCss)
                    onAddToHome(updated, sizeKey)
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

            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    "Reset",
                    color = SlateColors.TextPrimary,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            listName = widget.manifest.name
                            cardColorMode = "Ink"
                            backgroundMode = "Card"
                            listItems.clear()
                            listItems.addAll(initialList)
                        }
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    "Not now",
                    color = SlateColors.TextMuted,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SetupCard(title: String, note: String, content: @Composable () -> Unit) {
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
                Icon(Icons.Rounded.Tune, null, tint = SlateColors.AccentLavender, modifier = Modifier.size(16.dp))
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (active) SlateColors.TextPrimary else SlateColors.TextSecondary,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
