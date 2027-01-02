package com.slate.widgets.ui.sheets

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slate.widgets.data.SlateAiSpecGenerator
import com.slate.widgets.data.SlateTokenEngine
import com.slate.widgets.model.SlateWidgetPackage
import com.slate.widgets.model.WidgetSize
import com.slate.widgets.ui.components.AiBrand
import com.slate.widgets.ui.components.AiBrandBadge
import com.slate.widgets.ui.components.AiBrandStackRow
import com.slate.widgets.ui.components.SizeSelectorRow
import com.slate.widgets.ui.components.SlateWidgetPreview
import com.slate.widgets.ui.theme.SlateColors
import com.slate.widgets.ui.theme.SlateMonoFont

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewWidgetSheet(
    onDismiss: () -> Unit,
    onDescribeIt: () -> Unit,
    onCodeEditor: () -> Unit,
    onVisualBlocks: () -> Unit,
    onStarters: () -> Unit,
    onImportFile: () -> Unit,
    onScanQr: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SlateColors.SurfaceSheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("New widget", color = SlateColors.TextPrimary, style = MaterialTheme.typography.headlineMedium)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, null, tint = SlateColors.TextSecondary)
                }
            }

            CreateOptionCard(
                title = "Describe it",
                subtitle = "Turn a prompt into a widget with any AI",
                badge = "Free · Instant",
                tags = listOf("Claude", "ChatGPT", "Gemini", "Any AI"),
                accent = SlateColors.AccentLavender,
                tintBg = Color(0xFF231F36),
                icon = Icons.Rounded.Edit,
                showAiIcons = true,
                onClick = { onDismiss(); onDescribeIt() }
            )
            CreateOptionCard(
                title = "Code Editor",
                subtitle = "Build anything from scratch with HTML/CSS/JS",
                badge = "Full control",
                tags = listOf("HTML", "CSS", "JS"),
                accent = SlateColors.AccentLime,
                tintBg = Color(0xFF1E2414),
                icon = Icons.Rounded.Code,
                onClick = { onDismiss(); onCodeEditor() }
            )
            CreateOptionCard(
                title = "Visual Blocks",
                subtitle = "Tweak layouts, text, and styles visually",
                badge = "Best for edits",
                tags = listOf("Layout", "Style", "Text"),
                accent = SlateColors.AccentSky,
                tintBg = Color(0xFF142131),
                icon = Icons.Rounded.GridView,
                onClick = { onDismiss(); onVisualBlocks() }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SlateColors.SurfaceCard)
                    .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(16.dp))
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FooterAction(Icons.Rounded.Widgets, "Starters") { onDismiss(); onStarters() }
                FooterAction(Icons.Rounded.QrCodeScanner, "Scan QR") { onDismiss(); onScanQr() }
                FooterAction(Icons.Rounded.FileUpload, "Import .slate") { onDismiss(); onImportFile() }
            }
        }
    }
}

@Composable
private fun CreateOptionCard(
    title: String,
    subtitle: String,
    badge: String,
    tags: List<String>,
    accent: Color,
    tintBg: Color,
    icon: ImageVector,
    showAiIcons: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(tintBg)
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accent),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = SlateColors.OnLavender, modifier = Modifier.size(24.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleLarge)
                Box(
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(badge, color = accent, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
                }
            }
            Text(subtitle, color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
            if (showAiIcons) {
                AiBrandStackRow(size = 24.dp, overlap = (-4).dp, modifier = Modifier.padding(top = 2.dp))
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tags.forEach { tag ->
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.26f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(tag, color = SlateColors.TextSecondary, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = SlateColors.TextSecondary)
    }
}

@Composable
private fun FooterAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, null, tint = SlateColors.TextSecondary, modifier = Modifier.size(16.dp))
        Text(label, color = SlateColors.TextPrimary, style = MaterialTheme.typography.labelMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendToAiSheet(
    userPrompt: String,
    onDismiss: () -> Unit,
    onImportTap: () -> Unit,
    onCopied: (String) -> Unit
) {
    val context = LocalContext.current
    var sizeKey by remember { mutableStateOf("4x2") }
    var useShortUrl by remember { mutableStateOf(false) }
    val size = WidgetSize.fromKey(sizeKey)
    val promptText = remember(userPrompt, sizeKey, useShortUrl) {
        if (useShortUrl) SlateAiSpecGenerator.buildShortPrompt(userPrompt, size)
        else SlateAiSpecGenerator.buildPrompt(userPrompt, size)
    }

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
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Send to your AI", color = SlateColors.TextPrimary, style = MaterialTheme.typography.headlineMedium)
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .border(1.dp, SlateColors.AccentLime, RoundedCornerShape(999.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("FREE", color = SlateColors.AccentLime, style = MaterialTheme.typography.labelSmall)
                    }
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, null, tint = SlateColors.TextSecondary) }
            }
            Text(
                if (useShortUrl) "Compact 2-line URL prompt (requires AI web access)."
                else "FULL complete spec included — prevents broken tags, missing icons & dead buttons.",
                color = SlateColors.TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(SlateColors.SurfaceCard)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(false to "Full spec (Best)", true to "Short URL").forEach { (short, label) ->
                    val active = useShortUrl == short
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) SlateColors.AccentLavenderSoft else Color.Transparent)
                            .clickable { useShortUrl = short }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            color = if (active) SlateColors.AccentLavender else SlateColors.TextSecondary,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // Ready prompt box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SlateColors.BgCode)
                    .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("READY PROMPT", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall)
                        Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SlateColors.SurfaceSheet)
                            .clickable {
                                copyAndToast(context, promptText)
                                onCopied(if (useShortUrl) "Copied short URL prompt" else "Copied FULL Slate AI spec prompt")
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, null, tint = SlateColors.TextPrimary, modifier = Modifier.size(13.dp))
                        Text("Copy", color = SlateColors.TextPrimary, fontSize = 11.sp)
                    }
                }
                Text(
                    promptText.lines().take(5).joinToString("\n"),
                    color = SlateColors.AccentLavender,
                    fontFamily = SlateMonoFont,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SIZE", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall)
                SizeSelectorRow(listOf("2x2", "4x2", "4x4"), sizeKey, onSelect = { sizeKey = it })
            }

            // 2x2 link-based launcher grid (distinct brand marks + direct URL prefill + clipboard backup)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AiAppTile(AiBrand.CLAUDE, "Prefills prompt", Modifier.weight(1f)) {
                    openAiWithLink(context, "https://claude.ai/new?q=", promptText)
                    onCopied("Opened Claude with prompt (also copied)")
                }
                AiAppTile(AiBrand.CHATGPT, "Prefills prompt", Modifier.weight(1f)) {
                    openAiWithLink(context, "https://chatgpt.com/?q=", promptText)
                    onCopied("Opened ChatGPT with prompt (also copied)")
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AiAppTile(AiBrand.GEMINI, "Copy & open", Modifier.weight(1f)) {
                    openAiWithLink(context, "https://gemini.google.com/app", promptText, appendQuery = false)
                    onCopied("Copied prompt & opened Gemini")
                }
                AiAppTile(AiBrand.LOCAL, "Copy & share", Modifier.weight(1f)) {
                    sharePrompt(context, promptText)
                    onCopied("Copied prompt & opened share sheet")
                }
            }

            Button(
                onClick = {
                    copyAndToast(context, promptText)
                    onCopied("Copied prompt for any AI")
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SlateColors.SurfaceCard, contentColor = SlateColors.TextPrimary)
            ) {
                Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Copy prompt for any AI")
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SlateColors.SurfaceCard)
                    .clickable { onDismiss(); onImportTap() }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Got the .slate or .zip file back?", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Import / Paste", color = SlateColors.AccentLavender, style = MaterialTheme.typography.labelMedium)
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = SlateColors.AccentLavender, modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}

@Composable
private fun AiAppTile(brand: AiBrand, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SlateColors.SurfaceCard)
            .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AiBrandBadge(brand = brand, size = 36.dp, circular = false, showBorder = true)
        Column {
            Text(brand.label, color = SlateColors.TextPrimary, style = MaterialTheme.typography.labelLarge)
            Text(subtitle, color = SlateColors.TextMuted, fontSize = 10.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetPickerSheet(
    presets: List<SlateWidgetPackage>,
    snapshot: SlateTokenEngine.Snapshot,
    onDismiss: () -> Unit,
    onPick: (SlateWidgetPackage) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SlateColors.SurfaceSheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Start from a preset", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleLarge)
                    Text("${presets.size} editable offline widgets", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, null, tint = SlateColors.TextSecondary) }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.height(340.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(presets) { preset ->
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(SlateColors.SurfaceCard)
                            .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(16.dp))
                            .clickable { onPick(preset); onDismiss() }
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SlateWidgetPreview(
                            widget = preset,
                            snapshot = snapshot,
                            compact = true,
                            modifier = Modifier.fillMaxWidth().height(92.dp)
                        )
                        Text(preset.manifest.name, color = SlateColors.TextPrimary, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        Text(preset.manifest.description, color = SlateColors.TextSecondary, fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CodeReferenceSheet(
    onDismiss: () -> Unit,
    onInsertSnippet: (String) -> Unit,
    onDontShowAgain: (Boolean) -> Unit
) {
    var dontShow by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = {
            if (dontShow) onDontShowAgain(true)
            onDismiss()
        },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SlateColors.SurfaceSheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(SlateColors.AccentLavenderSoft), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MenuBook, null, tint = SlateColors.AccentLavender, modifier = Modifier.size(20.dp))
                    }
                    Text("Slate Code Quick-Reference", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, null, tint = SlateColors.TextSecondary) }
            }

            RefCard("Built-in libraries", listOf("Tailwind", "SVG Charts", "Material You", "CSS Grid"), onInsertSnippet)
            RefCard("Slate methods", listOf("window.slate.setInput('k','v')", "window.slate.action('refresh')", "window.slate.batteryPct"), onInsertSnippet)
            RefCard("Live variables", listOf("{{time}}", "{{battery-pct}}", "{{temp}}", "{{steps}}", "var(--battery)"), onInsertSnippet)
            RefCard("Native tiles & actions", listOf("data-slate-action=\"refresh\"", "data-slate-action=\"play-pause\"", "data-slate-scroll=\"list\""), onInsertSnippet)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = dontShow, onCheckedChange = { dontShow = it })
                Text("Don't show again", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = { if (dontShow) onDontShowAgain(true); onDismiss() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)
            ) {
                Text("Got it", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RefCard(title: String, chips: List<String>, onInsert: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SlateColors.SurfaceCard)
            .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, color = SlateColors.TextPrimary, style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            chips.forEach { snippet ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(SlateColors.SurfaceSheet)
                        .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(999.dp))
                        .clickable { onInsert(snippet) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(snippet, color = SlateColors.AccentLime, fontFamily = SlateMonoFont, fontSize = 11.sp)
                }
            }
        }
    }
}

private fun copyAndToast(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText("Slate AI Spec", text))
}

private fun sharePrompt(context: Context, text: String) {
    copyAndToast(context, text)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Send prompt to your AI"))
    }
}


private fun openAiWithLink(
    context: android.content.Context,
    baseUrl: String,
    prompt: String,
    appendQuery: Boolean = true
) {
    copyAndToast(context, prompt)
    runCatching {
        val url = if (appendQuery) {
            baseUrl + java.net.URLEncoder.encode(prompt, "UTF-8")
        } else {
            baseUrl
        }
        val uri = android.net.Uri.parse(url)
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, uri).apply {
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        sharePrompt(context, prompt)
    }
}
