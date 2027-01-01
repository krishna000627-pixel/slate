package com.slate.widgets.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.ForkRight
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Redo
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slate.widgets.config.BrandConfig
import com.slate.widgets.data.SlateTokenEngine
import com.slate.widgets.editor.SlateBlockType
import com.slate.widgets.editor.SlateVisualBlocksEngine
import com.slate.widgets.editor.VisualBlock
import com.slate.widgets.linter.SlateLinter
import com.slate.widgets.model.LintSeverity
import com.slate.widgets.model.SlateVersionSnapshot
import com.slate.widgets.model.SlateWidgetPackage
import com.slate.widgets.model.UserPreferences
import com.slate.widgets.model.WidgetSize
import com.slate.widgets.ui.components.MeshBackdrop
import com.slate.widgets.ui.components.ModeTogglePill
import com.slate.widgets.ui.components.MotionBadge
import com.slate.widgets.ui.components.SizeSelectorRow
import com.slate.widgets.ui.components.SlateCodeVisualTransformation
import com.slate.widgets.ui.components.SlateWidgetPreview
import com.slate.widgets.ui.components.WidgetInfoCard
import com.slate.widgets.ui.sheets.VersionHistorySheet
import com.slate.widgets.ui.theme.SlateColors
import com.slate.widgets.ui.theme.SlateMonoFont

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WidgetDetailScreen(
    widget: SlateWidgetPackage,
    snapshot: SlateTokenEngine.Snapshot,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onRemix: () -> Unit,
    onAddToHome: (String) -> Unit
) {
    var selectedSizeLabel by remember { mutableStateOf("M") }
    var following by remember { mutableStateOf(false) }
    val sizeKey = when (selectedSizeLabel) {
        "S" -> "2x2"
        "L" -> "4x4"
        else -> "4x2"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ChevronLeft, "Back", tint = SlateColors.TextPrimary) }
            Row {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (widget.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        "Favorite",
                        tint = if (widget.isFavorite) SlateColors.AccentLavender else SlateColors.TextPrimary
                    )
                }
                IconButton(onClick = onShare) { Icon(Icons.Rounded.Share, "Share", tint = SlateColors.TextPrimary) }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Showcase Box
            MeshBackdrop(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                if (widget.manifest.isMotion) {
                    MotionBadge(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                    )
                }
                widget.primaryInputKey?.let { key ->
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xAA16151E))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Tune, null, tint = SlateColors.TextPrimary, modifier = Modifier.size(13.dp))
                        Text(key, color = SlateColors.TextPrimary, fontFamily = SlateMonoFont, fontSize = 11.sp)
                    }
                }

                val previewHeight = when (selectedSizeLabel) {
                    "S" -> 124.dp
                    "L" -> 178.dp
                    else -> 148.dp
                }
                val previewWidth = when (selectedSizeLabel) {
                    "S" -> 150.dp
                    else -> 280.dp
                }
                SlateWidgetPreview(
                    widget = widget,
                    snapshot = snapshot,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(width = previewWidth, height = previewHeight)
                )

                // Floating S | M | L pill
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xCC16151E))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf("S", "M", "L").forEach { lbl ->
                        val active = lbl == selectedSizeLabel
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (active) SlateColors.AccentLavender else Color.Transparent)
                                .clickable { selectedSizeLabel = lbl },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                lbl,
                                color = if (active) SlateColors.OnLavender else SlateColors.TextSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Title & Creator row
            Text(widget.manifest.name, color = SlateColors.TextPrimary, style = MaterialTheme.typography.headlineLarge)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(SlateColors.AccentLavenderSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text(widget.manifest.author.take(1).uppercase(), color = SlateColors.AccentLavender, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(widget.manifest.author, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                        if (widget.verifiedCreator) {
                            Icon(Icons.Rounded.Verified, null, tint = SlateColors.AccentLime, modifier = Modifier.size(15.dp))
                        }
                    }
                    Text("${widget.manifest.authorHandle} · ${widget.followersLabel} followers", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (following) SlateColors.SurfaceSheet else SlateColors.AccentLavender)
                        .clickable { following = !following }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        if (following) "Following" else "Follow",
                        color = if (following) SlateColors.TextPrimary else SlateColors.OnLavender,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // USES chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("USES", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    widget.manifest.permissions.forEach { perm ->
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(SlateColors.SurfaceCard)
                                .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(999.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(perm.replaceFirstChar { it.uppercaseChar() }, color = SlateColors.TextPrimary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (widget.manifest.isMotion) {
                        MotionBadge("Motion loop")
                    }
                }
            }

            WidgetInfoCard(widget.manifest.widgetInfo.ifBlank { widget.manifest.description })
            Spacer(Modifier.height(10.dp))
        }

        // Sticky bottom action bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateColors.BgCanvas)
                .border(1.dp, SlateColors.BorderSubtle.copy(alpha = 0.5f))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onRemix,
                modifier = Modifier.weight(0.35f).height(52.dp),
                shape = RoundedCornerShape(999.dp)
            ) {
                Icon(Icons.Rounded.ForkRight, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Remix")
            }
            Button(
                onClick = { onAddToHome(sizeKey) },
                modifier = Modifier.weight(0.65f).height(52.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)
            ) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add to Home", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun VisualEditorScreen(
    widget: SlateWidgetPackage,
    snapshot: SlateTokenEngine.Snapshot,
    versions: List<SlateVersionSnapshot>,
    onBack: () -> Unit,
    onSwitchToCode: (SlateWidgetPackage) -> Unit,
    onOpenPresets: () -> Unit,
    onSave: (SlateWidgetPackage) -> Unit,
    onPin: (SlateWidgetPackage, String) -> Unit
) {
    var draft by remember(widget.manifest.id) { mutableStateOf(widget) }
    var blocks by remember(widget.manifest.id) { mutableStateOf(SlateVisualBlocksEngine.parseBlocks(widget.html)) }
    var undoStack by remember(widget.manifest.id) { mutableStateOf(listOf<SlateWidgetPackage>()) }
    var redoStack by remember(widget.manifest.id) { mutableStateOf(listOf<SlateWidgetPackage>()) }
    var sizeKey by remember { mutableStateOf(widget.manifest.defaultSize) }
    var canvasMode by remember { mutableStateOf("Preview") }
    var zoom by remember { mutableFloatStateOf(1f) }
    var showAddBlock by remember { mutableStateOf(false) }
    var showLintDialog by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }

    fun pushEdit(next: SlateWidgetPackage) {
        undoStack = (undoStack + draft).takeLast(25)
        redoStack = emptyList()
        draft = next
        blocks = SlateVisualBlocksEngine.parseBlocks(next.html)
    }

    val size = WidgetSize.fromKey(sizeKey)
    val lintIssues = remember(draft) { SlateLinter.lint(draft) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ChevronLeft, "Back", tint = SlateColors.TextPrimary) }
                Column {
                    Text(draft.manifest.name, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text("Saved", color = SlateColors.TextMuted, fontSize = 11.sp)
                }
            }
            ModeTogglePill(isCodeMode = false, onSelectCode = { if (it) onSwitchToCode(draft) })
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = { onPin(draft, sizeKey) },
                modifier = Modifier.size(38.dp).clip(CircleShape).background(SlateColors.AccentLavender)
            ) { Icon(Icons.Rounded.Send, "Pin", tint = SlateColors.OnLavender, modifier = Modifier.size(18.dp)) }
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = { onSave(draft) },
                modifier = Modifier.size(38.dp).clip(CircleShape).background(SlateColors.AccentLavender)
            ) { Icon(Icons.Rounded.Save, "Save", tint = SlateColors.OnLavender, modifier = Modifier.size(18.dp)) }
        }

        // Row 2 Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SizeSelectorRow(listOf("2x2", "4x2", "4x4"), sizeKey, onSelect = { sizeKey = it })
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(
                    onClick = {
                        if (undoStack.isNotEmpty()) {
                            val prev = undoStack.last()
                            undoStack = undoStack.dropLast(1)
                            redoStack = redoStack + draft
                            draft = prev
                            blocks = SlateVisualBlocksEngine.parseBlocks(prev.html)
                        }
                    },
                    enabled = undoStack.isNotEmpty(),
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        Icons.Rounded.Undo,
                        "Undo",
                        tint = if (undoStack.isNotEmpty()) SlateColors.TextPrimary else SlateColors.TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = {
                        if (redoStack.isNotEmpty()) {
                            val next = redoStack.last()
                            redoStack = redoStack.dropLast(1)
                            undoStack = undoStack + draft
                            draft = next
                            blocks = SlateVisualBlocksEngine.parseBlocks(next.html)
                        }
                    },
                    enabled = redoStack.isNotEmpty(),
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        Icons.Rounded.Redo,
                        "Redo",
                        tint = if (redoStack.isNotEmpty()) SlateColors.TextPrimary else SlateColors.TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = { showHistorySheet = true }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.History, "Version history", tint = SlateColors.TextPrimary, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { showLintDialog = true }, modifier = Modifier.size(34.dp)) {
                    Icon(
                        Icons.Rounded.Shield,
                        "Linter",
                        tint = if (lintIssues.any { it.severity == LintSeverity.ERROR }) SlateColors.ErrorRed else SlateColors.SuccessGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Row 3 Canvas controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(SlateColors.SurfaceCard)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf("Arrange", "Move", "Preview").forEach { mode ->
                    val active = mode == canvasMode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) SlateColors.AccentLavender else Color.Transparent)
                            .clickable { canvasMode = mode }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(mode, color = if (active) SlateColors.OnLavender else SlateColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(SlateColors.SurfaceCard)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Remove, null, tint = SlateColors.TextSecondary, modifier = Modifier.size(16.dp).clickable { zoom = (zoom - 0.1f).coerceAtLeast(0.7f) })
                Text("Fit", color = SlateColors.TextPrimary, fontSize = 11.sp)
                Icon(Icons.Rounded.Add, null, tint = SlateColors.TextSecondary, modifier = Modifier.size(16.dp).clickable { zoom = (zoom + 0.1f).coerceAtMost(1.3f) })
            }
        }

        // Center dotted MeshBackdrop canvas
        MeshBackdrop(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            showDotGrid = true
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0x9916151E))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text("Live preview · Tap buttons & animations", color = SlateColors.AccentLavender, fontSize = 11.sp)
                }

                SlateWidgetPreview(
                    widget = draft,
                    snapshot = snapshot,
                    modifier = Modifier.size(
                        width = (size.widthDp * zoom).dp.coerceAtMost(320.dp),
                        height = (size.heightDp * zoom).dp.coerceAtMost(240.dp)
                    )
                )

                Text(
                    "${size.widthDp} × ${size.heightDp} dp · ${blocks.size} blocks",
                    color = SlateColors.TextSecondary,
                    fontFamily = SlateMonoFont,
                    fontSize = 11.sp
                )
            }
        }

        // Bottom Docked 5-Item Editor Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateColors.SurfaceSheet)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditorBarItem(Icons.Rounded.Widgets, "Presets", onOpenPresets)
            EditorBarItem(Icons.Rounded.Layers, "Layers") { showAddBlock = true }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(SlateColors.AccentLavender)
                    .clickable { showAddBlock = true }
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text("+ Add", color = SlateColors.OnLavender, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            EditorBarItem(Icons.Rounded.Palette, "Canvas") {
                val next = if (draft.manifest.accentHex == "#A78BFA") "#CCFF3F" else "#A78BFA"
                pushEdit(draft.copy(manifest = draft.manifest.copy(accentHex = next)))
            }
            EditorBarItem(Icons.Rounded.Code, "Code") { onSwitchToCode(draft) }
        }
    }

    if (showAddBlock) {
        AlertDialog(
            onDismissRequest = { showAddBlock = false },
            containerColor = SlateColors.SurfaceSheet,
            title = { Text("Add visual block", color = SlateColors.TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SlateBlockType.entries.forEach { type ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SlateColors.SurfaceCard)
                                .clickable {
                                    val newBlocks = blocks + VisualBlock(type = type)
                                    pushEdit(draft.copy(html = SlateVisualBlocksEngine.generateHtml(newBlocks)))
                                    showAddBlock = false
                                }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(type.label, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                            Text(type.defaultHtml, color = SlateColors.AccentLime, fontFamily = SlateMonoFont, fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAddBlock = false }) { Text("Close") } }
        )
    }

    if (showHistorySheet) {
        VersionHistorySheet(
            currentHtml = draft.html,
            versions = versions,
            onDismiss = { showHistorySheet = false },
            onRestore = { snap ->
                pushEdit(draft.copy(html = snap.html, css = snap.css, js = snap.js))
            }
        )
    }

    if (showLintDialog) {
        LintDialog(
            issues = lintIssues,
            onDismiss = { showLintDialog = false },
            onAutoFix = {
                pushEdit(SlateLinter.autoFix(draft))
                showLintDialog = false
            }
        )
    }
}

@Composable
private fun EditorBarItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(icon, label, tint = SlateColors.TextSecondary, modifier = Modifier.size(19.dp))
        Text(label, color = SlateColors.TextSecondary, fontSize = 10.sp)
    }
}

@Composable
fun CodeEditorScreen(
    widget: SlateWidgetPackage,
    snapshot: SlateTokenEngine.Snapshot,
    onBack: () -> Unit,
    onSwitchToVisual: (SlateWidgetPackage) -> Unit,
    onOpenReference: () -> Unit,
    onSave: (SlateWidgetPackage) -> Unit,
    onPin: (SlateWidgetPackage, String) -> Unit
) {
    var draft by remember(widget.manifest.id) { mutableStateOf(widget) }
    var activeTab by remember { mutableStateOf("HTML") }
    var showLintDialog by remember { mutableStateOf(false) }

    val currentText = when (activeTab) {
        "CSS" -> draft.css
        "JS" -> draft.js
        else -> draft.html
    }
    val lintIssues = remember(draft) { SlateLinter.lint(draft) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas)
            .imePadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ChevronLeft, "Back", tint = SlateColors.TextPrimary) }
                Column {
                    Text(draft.manifest.name, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text("${lintIssues.size} lint note${if (lintIssues.size == 1) "" else "s"}", color = SlateColors.TextMuted, fontSize = 11.sp)
                }
            }
            ModeTogglePill(isCodeMode = true, onSelectCode = { if (!it) onSwitchToVisual(draft) })
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = { onPin(draft, draft.manifest.defaultSize) },
                modifier = Modifier.size(38.dp).clip(CircleShape).background(SlateColors.AccentLavender)
            ) { Icon(Icons.Rounded.Send, "Pin", tint = SlateColors.OnLavender, modifier = Modifier.size(18.dp)) }
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = { onSave(draft) },
                modifier = Modifier.size(38.dp).clip(CircleShape).background(SlateColors.AccentLavender)
            ) { Icon(Icons.Rounded.Save, "Save", tint = SlateColors.OnLavender, modifier = Modifier.size(18.dp)) }
        }

        // Upper Live Preview Pane
        MeshBackdrop(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            Box(Modifier.align(Alignment.TopStart).padding(12.dp).size(32.dp).clip(CircleShape).background(Color(0x9916151E)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Shield, "Lint", tint = if (lintIssues.any { it.severity == LintSeverity.ERROR }) SlateColors.ErrorRed else SlateColors.AccentLime, modifier = Modifier.size(16.dp).clickable { showLintDialog = true })
            }
            Box(Modifier.align(Alignment.TopEnd).padding(12.dp).size(32.dp).clip(CircleShape).background(Color(0x9916151E)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.MenuBook, "Reference", tint = SlateColors.TextPrimary, modifier = Modifier.size(16.dp).clickable(onClick = onOpenReference))
            }
            SlateWidgetPreview(
                widget = draft,
                snapshot = snapshot,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(width = 250.dp, height = 132.dp)
            )
            Box(Modifier.align(Alignment.BottomEnd).padding(12.dp).size(32.dp).clip(CircleShape).background(Color(0x9916151E)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.ZoomIn, "Fit", tint = SlateColors.TextPrimary, modifier = Modifier.size(16.dp))
            }
        }

        // Split handle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateColors.BgCanvas)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.size(width = 36.dp, height = 4.dp).clip(RoundedCornerShape(999.dp)).background(SlateColors.BorderSubtle))
        }

        // Scrollable code toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateColors.SurfaceCard)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("HTML", "CSS", "JS").forEach { tab ->
                val active = tab == activeTab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (active) SlateColors.AccentLavenderSoft else Color.Transparent)
                        .clickable { activeTab = tab }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(tab, color = if (active) SlateColors.AccentLavender else SlateColors.TextSecondary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(SlateColors.SurfaceSheet)
                    .clickable(onClick = onOpenReference)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text("+ Token", color = SlateColors.AccentLime, style = MaterialTheme.typography.labelMedium)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(SlateColors.SurfaceSheet)
                    .clickable {
                        draft = SlateLinter.autoFix(draft)
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text("Auto-fix", color = SlateColors.AccentSky, style = MaterialTheme.typography.labelMedium)
            }
            Icon(Icons.Rounded.MoreVert, null, tint = SlateColors.TextSecondary, modifier = Modifier.size(18.dp))
        }

        val fileIssues = remember(lintIssues, activeTab) {
            val targetFile = when (activeTab) {
                "CSS" -> BrandConfig.CSS_FILE
                "JS" -> BrandConfig.JS_FILE
                else -> BrandConfig.HTML_FILE
            }
            lintIssues.filter { it.file == targetFile }
        }
        val highlighter = remember(activeTab, fileIssues) {
            SlateCodeVisualTransformation(activeTab, fileIssues)
        }

        // Live inline lint diagnostic strip
        fileIssues.firstOrNull()?.let { firstIssue ->
            val col = when (firstIssue.severity) {
                LintSeverity.ERROR -> SlateColors.ErrorRed
                LintSeverity.WARNING -> SlateColors.AccentLime
                LintSeverity.INFO -> SlateColors.AccentSky
            }
            val bg = when (firstIssue.severity) {
                LintSeverity.ERROR -> SlateColors.ErrorTint
                LintSeverity.WARNING -> SlateColors.AccentLimeSoft
                LintSeverity.INFO -> SlateColors.AccentSkySoft
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bg)
                    .clickable { showLintDialog = true }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "L${firstIssue.line} · ${firstIssue.code}: ${firstIssue.message}",
                    color = col,
                    fontFamily = SlateMonoFont,
                    fontSize = 11.sp,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Fix",
                    color = col,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { draft = SlateLinter.autoFix(draft) }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        // Full-bleed dark code surface (#0D0C12) with line numbers + syntax highlighting + lint underlines
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(SlateColors.BgCode)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            val lineCount = currentText.lines().size.coerceAtLeast(1)
            Column(modifier = Modifier.padding(end = 12.dp), horizontalAlignment = Alignment.End) {
                for (i in 1..lineCount) {
                    val hasIssue = fileIssues.any { it.line == i }
                    Text(
                        "$i",
                        color = if (hasIssue) SlateColors.ErrorRed else SlateColors.TextMuted,
                        fontFamily = SlateMonoFont,
                        fontSize = 12.sp,
                        lineHeight = 20.sp
                    )
                }
            }
            BasicTextField(
                value = currentText,
                onValueChange = { updated ->
                    draft = when (activeTab) {
                        "CSS" -> draft.copy(css = updated)
                        "JS" -> draft.copy(js = updated)
                        else -> draft.copy(html = updated)
                    }
                },
                visualTransformation = highlighter,
                textStyle = TextStyle(
                    color = SlateColors.TextPrimary,
                    fontFamily = SlateMonoFont,
                    fontSize = 12.sp,
                    lineHeight = 20.sp
                ),
                cursorBrush = SolidColor(SlateColors.AccentLavender),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showLintDialog) {
        LintDialog(
            issues = lintIssues,
            onDismiss = { showLintDialog = false },
            onAutoFix = {
                draft = SlateLinter.autoFix(draft)
                showLintDialog = false
            }
        )
    }
}

@Composable
private fun LintDialog(
    issues: List<com.slate.widgets.model.SlateLintIssue>,
    onDismiss: () -> Unit,
    onAutoFix: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateColors.SurfaceSheet,
        title = { Text("Slate Linter (${issues.size})", color = SlateColors.TextPrimary) },
        text = {
            if (issues.isEmpty()) {
                Text("All checks passed! Zero issues in HTML, CSS, JS, or inputs.", color = SlateColors.SuccessGreen)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    issues.take(8).forEach { issue ->
                        val col = when (issue.severity) {
                            LintSeverity.ERROR -> SlateColors.ErrorRed
                            LintSeverity.WARNING -> SlateColors.AccentLime
                            LintSeverity.INFO -> SlateColors.AccentSky
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SlateColors.BgCode)
                                .padding(10.dp)
                        ) {
                            Text("${issue.code} · ${issue.file}:${issue.line}", color = col, fontFamily = SlateMonoFont, fontSize = 11.sp)
                            Text(issue.message, color = SlateColors.TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (issues.isNotEmpty()) {
                Button(onClick = onAutoFix, colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)) {
                    Icon(Icons.Rounded.AutoFixHigh, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Auto-fix")
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    hasKey: Boolean,
    onBack: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSaveAi: (String, String, String, String) -> Unit
) {
    var provider by remember { mutableStateOf(prefs.aiProvider) }
    var model by remember { mutableStateOf(prefs.aiModel) }
    var baseUrl by remember { mutableStateOf(prefs.aiBaseUrl) }
    var apiKey by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ChevronLeft, "Back", tint = SlateColors.TextPrimary) }
            Text("Settings", color = SlateColors.TextPrimary, style = MaterialTheme.typography.headlineMedium)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SlateColors.SurfaceCard)
                .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Bring Your Own AI", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleLarge)
            Text("Keys are encrypted in Android Keystore and never leave your device in .slate exports.", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("gemini", "openai", "openrouter", "ollama").forEach { p ->
                    val active = p == provider
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) SlateColors.AccentLavender else SlateColors.SurfaceSheet)
                            .clickable { provider = p }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(p.replaceFirstChar { it.uppercaseChar() }, color = if (active) SlateColors.OnLavender else SlateColors.TextPrimary, fontSize = 12.sp)
                    }
                }
            }
            OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            if (provider == "openai" || provider == "ollama") {
                OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it }, label = { Text("Base URL (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text(if (hasKey) "API Key (saved in Keystore)" else "API Key") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = { onSaveAi(provider, model, baseUrl, apiKey); apiKey = "" },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)
            ) { Text("Save AI Settings", fontWeight = FontWeight.Bold) }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SlateColors.SurfaceCard)
                .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("OLED Dark Theme", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                Switch(checked = prefs.darkMode, onCheckedChange = onToggleDarkMode)
            }
            HorizontalDivider(color = SlateColors.BorderSubtle)
            Text("Package: ${BrandConfig.PACKAGE_ID}", color = SlateColors.TextSecondary, fontFamily = SlateMonoFont, fontSize = 11.sp)
            Text("Format: ${BrandConfig.FILE_EXT} (${BrandConfig.MIME_TYPE})", color = SlateColors.TextSecondary, fontFamily = SlateMonoFont, fontSize = 11.sp)
        }
    }
}
