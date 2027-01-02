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
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.ForkRight
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Redo
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WbSunny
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
import com.slate.widgets.editor.CanvasStyle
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
import com.slate.widgets.ui.components.SlateLiveWebViewPreview
import com.slate.widgets.ui.components.WidgetInfoCard
import com.slate.widgets.ui.sheets.BlockEditDialog
import com.slate.widgets.ui.sheets.CanvasStyleSheet
import com.slate.widgets.ui.sheets.InputsEditorSheet
import com.slate.widgets.ui.sheets.LayersManagerSheet
import com.slate.widgets.ui.sheets.PresetPickerSheet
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
    onAddToHome: (String) -> Unit,
    onInputChanged: (String, String) -> Unit = { _, _ -> },
    onActionTriggered: (String) -> Unit = {}
) {
    var selectedSizeLabel by remember { mutableStateOf("M") }
    var following by remember { mutableStateOf(false) }
    var liveInputs by remember(widget.manifest.id, widget.inputValues) { mutableStateOf(widget.inputValues) }
    val liveWidget = remember(widget, liveInputs) { widget.copy(inputValues = liveInputs) }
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
                SlateLiveWebViewPreview(
                    widget = liveWidget,
                    snapshot = snapshot,
                    interactive = true,
                    onActionTriggered = onActionTriggered,
                    onInputChanged = { k, v ->
                        liveInputs = liveInputs.toMutableMap().apply { put(k, v) }
                        onInputChanged(k, v)
                    },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(width = previewWidth, height = previewHeight)
                        .clip(RoundedCornerShape(20.dp))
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
                    val updatedLabel = remember(widget.updatedAtMillis) {
                        java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.getDefault())
                            .format(java.util.Date(widget.updatedAtMillis))
                    }
                    Text("${widget.manifest.category} · Updated $updatedLabel", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (following) SlateColors.SurfaceSheet else SlateColors.AccentLavender)
                        .clickable { following = !following }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        if (following) "Pinned" else "Bookmark",
                        color = if (following) SlateColors.TextPrimary else SlateColors.OnLavender,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // USES chips with matching Material vector icons
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("USES", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    widget.manifest.permissions.forEach { perm ->
                        val chipIcon = when (perm.lowercase()) {
                            "time" -> Icons.Rounded.Schedule
                            "calendar" -> Icons.Rounded.CalendarMonth
                            "battery" -> Icons.Rounded.BatteryChargingFull
                            "device", "usage" -> Icons.Rounded.Memory
                            "weather" -> Icons.Rounded.WbSunny
                            "network" -> Icons.Rounded.Public
                            "media" -> Icons.Rounded.MusicNote
                            "notifications" -> Icons.Rounded.Notifications
                            "bluetooth" -> Icons.Rounded.Bluetooth
                            "location" -> Icons.Rounded.LocationOn
                            "health", "sensors" -> Icons.Rounded.FitnessCenter
                            "local-state" -> Icons.Rounded.Storage
                            else -> Icons.Rounded.Tune
                        }
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(SlateColors.SurfaceCard)
                                .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(999.dp))
                                .padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(chipIcon, contentDescription = null, tint = SlateColors.TextSecondary, modifier = Modifier.size(13.dp))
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
    presets: List<SlateWidgetPackage>,
    onBack: () -> Unit,
    onSwitchToCode: (SlateWidgetPackage) -> Unit,
    onSave: (SlateWidgetPackage) -> Unit,
    onAutoSave: (SlateWidgetPackage) -> Unit = {},
    onPin: (SlateWidgetPackage, String) -> Unit,
    onPreviewAction: (String) -> Unit
) {
    var draft by remember(widget.manifest.id) { mutableStateOf(widget) }
    var lastSaved by remember(widget.manifest.id) { mutableStateOf(widget) }
    var blocks by remember(widget.manifest.id) { mutableStateOf(SlateVisualBlocksEngine.parseBlocks(widget.html)) }
    var undoStack by remember(widget.manifest.id) { mutableStateOf(listOf<SlateWidgetPackage>()) }
    var redoStack by remember(widget.manifest.id) { mutableStateOf(listOf<SlateWidgetPackage>()) }
    var sizeKey by remember { mutableStateOf(widget.manifest.defaultSize) }
    var canvasMode by remember { mutableStateOf("Preview") }
    var zoom by remember { mutableFloatStateOf(1f) }
    var showAddBlock by remember { mutableStateOf(false) }
    var showLayersSheet by remember { mutableStateOf(false) }
    var showCanvasSheet by remember { mutableStateOf(false) }
    var showPresetSheet by remember { mutableStateOf(false) }
    var showLintDialog by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var editingBlockIndex by remember { mutableStateOf<Int?>(null) }

    val isDirty = draft.html != lastSaved.html ||
        draft.css != lastSaved.css ||
        draft.js != lastSaved.js ||
        draft.manifest.name != lastSaved.manifest.name ||
        draft.manifest.accentHex != lastSaved.manifest.accentHex

    // Auto-save draft silently after 1.2s so Android killing the app never loses edits
    androidx.compose.runtime.LaunchedEffect(draft) {
        if (isDirty) {
            kotlinx.coroutines.delay(1200L)
            onAutoSave(draft)
            lastSaved = draft
        }
    }

    fun pushEdit(next: SlateWidgetPackage) {
        undoStack = (undoStack + draft).takeLast(25)
        redoStack = emptyList()
        draft = next
        blocks = SlateVisualBlocksEngine.parseBlocks(next.html)
    }

    fun moveBlock(from: Int, to: Int) {
        if (from !in blocks.indices || to !in blocks.indices) return
        val mutable = blocks.toMutableList()
        val item = mutable.removeAt(from)
        mutable.add(to, item)
        pushEdit(draft.copy(html = SlateVisualBlocksEngine.generateHtml(mutable)))
    }

    val size = WidgetSize.fromKey(sizeKey)
    val lintIssues = remember(draft) { SlateLinter.lint(draft) }
    val currentStyle = remember(draft.css, draft.manifest.accentHex) {
        SlateVisualBlocksEngine.parseCanvasStyle(draft.css, draft.manifest.accentHex)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas)
    ) {
        // Compact Top Bar (zero overlapping buttons)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.ChevronLeft, "Back", tint = SlateColors.TextPrimary)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showRenameDialog = true }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    draft.manifest.name,
                    color = SlateColors.TextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
                Text(
                    if (isDirty) "Unsaved changes" else "Saved",
                    color = if (isDirty) SlateColors.AccentLime else SlateColors.TextMuted,
                    fontSize = 11.sp
                )
            }
            Spacer(Modifier.width(6.dp))
            ModeTogglePill(isCodeMode = false, onSelectCode = { if (it) onSwitchToCode(draft) })
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SlateColors.SurfaceSheet)
                    .border(1.dp, SlateColors.BorderSubtle, CircleShape)
                    .clickable { onPin(draft, sizeKey); lastSaved = draft },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Send, "Pin to Home", tint = SlateColors.AccentLavender, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SlateColors.AccentLavender)
                    .clickable { onSave(draft); lastSaved = draft },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Save, "Save", tint = SlateColors.OnLavender, modifier = Modifier.size(17.dp))
            }
        }

        // Row 2 Compact Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SizeSelectorRow(listOf("2x2", "4x2", "4x4"), sizeKey, onSelect = { sizeKey = it })
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                CompactIconCircle(Icons.Rounded.Undo, "Undo", enabled = undoStack.isNotEmpty()) {
                    val prev = undoStack.last()
                    undoStack = undoStack.dropLast(1)
                    redoStack = redoStack + draft
                    draft = prev
                    blocks = SlateVisualBlocksEngine.parseBlocks(prev.html)
                }
                CompactIconCircle(Icons.Rounded.Redo, "Redo", enabled = redoStack.isNotEmpty()) {
                    val next = redoStack.last()
                    redoStack = redoStack.dropLast(1)
                    undoStack = undoStack + draft
                    draft = next
                    blocks = SlateVisualBlocksEngine.parseBlocks(next.html)
                }
                CompactIconCircle(Icons.Rounded.History, "Version history") { showHistorySheet = true }
                CompactIconCircle(
                    Icons.Rounded.Shield,
                    "Linter",
                    tint = if (lintIssues.any { it.severity == LintSeverity.ERROR }) SlateColors.ErrorRed else SlateColors.SuccessGreen
                ) { showLintDialog = true }
            }
        }

        // Row 3 Canvas Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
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
                listOf(
                    "Arrange" to Icons.Rounded.DashboardCustomize,
                    "Move" to Icons.Rounded.OpenWith,
                    "Preview" to Icons.Rounded.Visibility
                ).forEach { (mode, icon) ->
                    val active = mode == canvasMode
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) SlateColors.AccentLavender else Color.Transparent)
                            .clickable { canvasMode = mode }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = if (active) SlateColors.OnLavender else SlateColors.TextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            mode,
                            color = if (active) SlateColors.OnLavender else SlateColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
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
                Icon(
                    Icons.Rounded.Remove,
                    "Zoom out",
                    tint = SlateColors.TextSecondary,
                    modifier = Modifier.size(16.dp).clickable { zoom = (zoom - 0.1f).coerceAtLeast(0.7f) }
                )
                Text(
                    if (kotlin.math.abs(zoom - 1f) < 0.02f) "Fit" else "${(zoom * 100).toInt()}%",
                    color = SlateColors.TextPrimary,
                    fontSize = 11.sp,
                    modifier = Modifier.clickable { zoom = 1f }
                )
                Icon(
                    Icons.Rounded.Add,
                    "Zoom in",
                    tint = SlateColors.TextSecondary,
                    modifier = Modifier.size(16.dp).clickable { zoom = (zoom + 0.1f).coerceAtMost(1.3f) }
                )
            }
        }

        // Center dotted MeshBackdrop canvas with REAL live WebView
        MeshBackdrop(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            showDotGrid = true
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0x9916151E))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        when (canvasMode) {
                            "Arrange" -> "Arrange mode · Tap any block to edit or delete"
                            "Move" -> "Move mode · Use arrows to reorder layers"
                            else -> "Live WebView preview · Interactive HTML/CSS/JS"
                        },
                        color = SlateColors.AccentLavender,
                        fontSize = 11.sp
                    )
                }

                // Real live sandboxed WebView rendering actual HTML/CSS/JS
                SlateLiveWebViewPreview(
                    widget = draft,
                    snapshot = snapshot,
                    onActionTriggered = onPreviewAction,
                    onInputChanged = { k, v ->
                        val updatedInputs = draft.inputValues.toMutableMap().apply { put(k, v) }
                        pushEdit(draft.copy(inputValues = updatedInputs))
                    },
                    modifier = Modifier
                        .size(
                            width = (size.widthDp * zoom).dp.coerceAtMost(328.dp),
                            height = (size.heightDp * zoom).dp.coerceAtMost(280.dp)
                        )
                        .clip(RoundedCornerShape(currentStyle.cornerRadiusDp.dp))
                )

                Text(
                    "${size.widthDp} × ${size.heightDp} dp · ${blocks.size} blocks",
                    color = SlateColors.TextSecondary,
                    fontFamily = SlateMonoFont,
                    fontSize = 11.sp
                )

                // Interactive block strip for Arrange & Move modes
                if (canvasMode != "Preview") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xCC16151E))
                            .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(16.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        blocks.forEachIndexed { idx, block ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SlateColors.SurfaceSheet)
                                    .clickable {
                                        if (canvasMode == "Arrange") editingBlockIndex = idx
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    block.type.label,
                                    color = SlateColors.AccentLavender,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.width(66.dp)
                                )
                                Text(
                                    block.content.ifBlank { "(empty)" },
                                    color = SlateColors.TextPrimary,
                                    fontFamily = SlateMonoFont,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                                if (canvasMode == "Move") {
                                    Icon(
                                        Icons.Rounded.ArrowUpward,
                                        "Up",
                                        tint = if (idx > 0) SlateColors.TextPrimary else SlateColors.TextMuted,
                                        modifier = Modifier.size(18.dp).clickable(enabled = idx > 0) { moveBlock(idx, idx - 1) }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        Icons.Rounded.ArrowDownward,
                                        "Down",
                                        tint = if (idx < blocks.lastIndex) SlateColors.TextPrimary else SlateColors.TextMuted,
                                        modifier = Modifier.size(18.dp).clickable(enabled = idx < blocks.lastIndex) { moveBlock(idx, idx + 1) }
                                    )
                                } else {
                                    Icon(
                                        Icons.Rounded.Edit,
                                        "Edit",
                                        tint = SlateColors.AccentSky,
                                        modifier = Modifier.size(16.dp).clickable { editingBlockIndex = idx }
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Icon(
                                        Icons.Rounded.Delete,
                                        "Delete",
                                        tint = SlateColors.ErrorRed,
                                        modifier = Modifier.size(16.dp).clickable {
                                            val updated = blocks.filterIndexed { i, _ -> i != idx }
                                            pushEdit(draft.copy(html = SlateVisualBlocksEngine.generateHtml(updated)))
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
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
            EditorBarItem(Icons.Rounded.Widgets, "Presets") { showPresetSheet = true }
            EditorBarItem(Icons.Rounded.Layers, "Layers") { showLayersSheet = true }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(SlateColors.AccentLavender)
                    .clickable { showAddBlock = true }
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text("+ Add", color = SlateColors.OnLavender, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            EditorBarItem(Icons.Rounded.Palette, "Canvas") { showCanvasSheet = true }
            EditorBarItem(Icons.Rounded.Code, "Code") { onSwitchToCode(draft) }
        }
    }

    if (showRenameDialog) {
        var name by remember(draft.manifest.name) { mutableStateOf(draft.manifest.name) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = SlateColors.SurfaceSheet,
            title = { Text("Rename widget", color = SlateColors.TextPrimary) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Widget name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleaned = name.trim().ifBlank { draft.manifest.name }
                        pushEdit(draft.copy(manifest = draft.manifest.copy(name = cleaned)))
                        showRenameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)
                ) { Text("Rename") }
            },
            dismissButton = { TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") } }
        )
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
                                    val nextCss = if (draft.css.contains(".blk-")) draft.css else SlateVisualBlocksEngine.generateCss(currentStyle)
                                    pushEdit(draft.copy(html = SlateVisualBlocksEngine.generateHtml(newBlocks), css = nextCss))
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

    if (showLayersSheet) {
        LayersManagerSheet(
            blocks = blocks,
            onDismiss = { showLayersSheet = false },
            onMoveUp = { idx -> moveBlock(idx, idx - 1) },
            onMoveDown = { idx -> moveBlock(idx, idx + 1) },
            onDelete = { idx ->
                val updated = blocks.filterIndexed { i, _ -> i != idx }
                pushEdit(draft.copy(html = SlateVisualBlocksEngine.generateHtml(updated)))
            },
            onEditBlock = { idx, updatedBlock ->
                val mutable = blocks.toMutableList()
                mutable[idx] = updatedBlock
                pushEdit(draft.copy(html = SlateVisualBlocksEngine.generateHtml(mutable)))
            },
            onAddNewBlock = { showAddBlock = true }
        )
    }

    if (showCanvasSheet) {
        CanvasStyleSheet(
            currentStyle = currentStyle,
            onDismiss = { showCanvasSheet = false },
            onApply = { style ->
                val updatedCss = SlateVisualBlocksEngine.applyCanvasStyle(draft.css, style)
                pushEdit(
                    draft.copy(
                        css = updatedCss,
                        manifest = draft.manifest.copy(accentHex = style.accentHex)
                    )
                )
            }
        )
    }

    if (showPresetSheet) {
        PresetPickerSheet(
            presets = presets,
            snapshot = snapshot,
            onDismiss = { showPresetSheet = false },
            onPick = { preset ->
                // Apply in place into current draft (Undoable!) instead of spawning a duplicate
                pushEdit(
                    draft.copy(
                        html = preset.html,
                        css = preset.css,
                        js = preset.js,
                        inputsSchema = preset.inputsSchema,
                        inputValues = preset.inputValues,
                        manifest = draft.manifest.copy(
                            accentHex = preset.manifest.accentHex,
                            permissions = preset.manifest.permissions
                        )
                    )
                )
                sizeKey = preset.manifest.defaultSize
            }
        )
    }

    editingBlockIndex?.let { idx ->
        val block = blocks.getOrNull(idx) ?: return@let
        BlockEditDialog(
            block = block,
            onDismiss = { editingBlockIndex = null },
            onSave = { updatedBlock ->
                val mutable = blocks.toMutableList()
                mutable[idx] = updatedBlock
                pushEdit(draft.copy(html = SlateVisualBlocksEngine.generateHtml(mutable)))
                editingBlockIndex = null
            }
        )
    }

    if (showHistorySheet) {
        VersionHistorySheet(
            currentHtml = draft.html,
            versions = versions,
            onDismiss = { showHistorySheet = false },
            onRestore = { snap ->
                val restored = draft.copy(html = snap.html, css = snap.css, js = snap.js)
                pushEdit(restored)
                // Auto-save restored version to Room & Home screen immediately
                onSave(restored)
                lastSaved = restored
                showHistorySheet = false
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
private fun CompactIconCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean = true,
    tint: Color = SlateColors.TextPrimary,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(SlateColors.SurfaceCard)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else SlateColors.TextMuted,
            modifier = Modifier.size(17.dp)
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
    onAutoSave: (SlateWidgetPackage) -> Unit = {},
    onPin: (SlateWidgetPackage, String) -> Unit,
    onPreviewAction: (String) -> Unit
) {
    var draft by remember(widget.manifest.id) { mutableStateOf(widget) }
    var lastSaved by remember(widget.manifest.id) { mutableStateOf(widget) }
    var undoStack by remember(widget.manifest.id) { mutableStateOf(listOf<SlateWidgetPackage>()) }
    var redoStack by remember(widget.manifest.id) { mutableStateOf(listOf<SlateWidgetPackage>()) }
    var activeTab by remember { mutableStateOf("HTML") }
    var sizeKey by remember { mutableStateOf(widget.manifest.defaultSize) }
    var showLintDialog by remember { mutableStateOf(false) }
    var showInputsSheet by remember { mutableStateOf(false) }
    var showConsole by remember { mutableStateOf(false) }
    var consoleLogs by remember(widget.manifest.id) { mutableStateOf(listOf<String>()) }

    fun pushCodeEdit(next: SlateWidgetPackage) {
        undoStack = (undoStack + draft).takeLast(25)
        redoStack = emptyList()
        draft = next
    }

    val size = WidgetSize.fromKey(sizeKey)
    val currentText = when (activeTab) {
        "CSS" -> draft.css
        "JS" -> draft.js
        else -> draft.html
    }
    val lintIssues = remember(draft) { SlateLinter.lint(draft) }
    val isDirty = draft.html != lastSaved.html || draft.css != lastSaved.css ||
        draft.js != lastSaved.js || draft.inputValues != lastSaved.inputValues

    androidx.compose.runtime.LaunchedEffect(draft) {
        if (isDirty) {
            kotlinx.coroutines.delay(1200L)
            onAutoSave(draft)
            lastSaved = draft
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas)
            .imePadding()
    ) {
        // Compact Top Bar (zero overlap)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.ChevronLeft, "Back", tint = SlateColors.TextPrimary)
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                Text(draft.manifest.name, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(
                    "${if (isDirty) "Unsaved" else "Saved"} · ${lintIssues.size} note${if (lintIssues.size == 1) "" else "s"}",
                    color = if (isDirty) SlateColors.AccentLime else SlateColors.TextMuted,
                    fontSize = 11.sp
                )
            }
            Spacer(Modifier.width(6.dp))
            ModeTogglePill(isCodeMode = true, onSelectCode = { if (!it) onSwitchToVisual(draft) })
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SlateColors.SurfaceSheet)
                    .border(1.dp, SlateColors.BorderSubtle, CircleShape)
                    .clickable { onPin(draft, sizeKey); lastSaved = draft },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Send, "Pin", tint = SlateColors.AccentLavender, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SlateColors.AccentLavender)
                    .clickable { onSave(draft); lastSaved = draft },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Save, "Save", tint = SlateColors.OnLavender, modifier = Modifier.size(17.dp))
            }
        }

        // Upper Live WebView Preview Pane
        MeshBackdrop(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            showDotGrid = true
        ) {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0x9916151E))
                    .clickable { showLintDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Shield,
                    "Lint",
                    tint = if (lintIssues.any { it.severity == LintSeverity.ERROR }) SlateColors.ErrorRed else SlateColors.AccentLime,
                    modifier = Modifier.size(16.dp)
                )
            }
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0x9916151E))
                    .clickable(onClick = onOpenReference),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.MenuBook, "Reference", tint = SlateColors.TextPrimary, modifier = Modifier.size(16.dp))
            }
            SlateLiveWebViewPreview(
                widget = draft,
                snapshot = snapshot,
                onActionTriggered = { act ->
                    consoleLogs = (consoleLogs + "[ACTION] $act").takeLast(25)
                    onPreviewAction(act)
                },
                onInputChanged = { k, v ->
                    consoleLogs = (consoleLogs + "[INPUT] $k=$v").takeLast(25)
                    val updatedInputs = draft.inputValues.toMutableMap().apply { put(k, v) }
                    draft = draft.copy(inputValues = updatedInputs)
                },
                onConsoleMessage = { msg ->
                    consoleLogs = (consoleLogs + msg).takeLast(25)
                },
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(
                        width = size.widthDp.dp.coerceAtMost(310.dp),
                        height = size.heightDp.dp.coerceAtMost(176.dp)
                    )
                    .clip(RoundedCornerShape(20.dp))
            )
            // Floating size switcher bottom-left
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xBB16151E))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf("2x2", "4x2", "4x4").forEach { s ->
                    val active = s == sizeKey
                    Text(
                        s.replace('x', '×'),
                        color = if (active) SlateColors.OnLavender else SlateColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) SlateColors.AccentLavender else Color.Transparent)
                            .clickable { sizeKey = s }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            // Console toggle bottom-right
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (showConsole) SlateColors.AccentLavender else Color(0x9916151E))
                    .clickable { showConsole = !showConsole }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    "Log (${consoleLogs.size})",
                    color = if (showConsole) SlateColors.OnLavender else SlateColors.TextPrimary,
                    fontFamily = SlateMonoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Collapsible JS Console strip
        if (showConsole) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .background(Color(0xFF0A090F))
                    .border(1.dp, SlateColors.BorderSubtle)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (consoleLogs.isEmpty()) {
                    Text("No console output yet. Tap preview or log with console.log().", color = SlateColors.TextMuted, fontFamily = SlateMonoFont, fontSize = 10.sp)
                } else {
                    consoleLogs.forEach { entry ->
                        val tint = when {
                            entry.startsWith("[ERROR]") -> SlateColors.ErrorRed
                            entry.startsWith("[ACTION]") || entry.startsWith("[INPUT]") -> SlateColors.AccentLime
                            else -> SlateColors.TextSecondary
                        }
                        Text(entry, color = tint, fontFamily = SlateMonoFont, fontSize = 10.sp)
                    }
                }
            }
        }

        // Split handle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateColors.BgCanvas)
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.size(width = 36.dp, height = 4.dp).clip(RoundedCornerShape(999.dp)).background(SlateColors.BorderSubtle))
        }

        // Scrollable code toolbar with Undo/Redo, Inputs, Tokens & Auto-fix
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateColors.SurfaceCard)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                "HTML" to Icons.Rounded.Code,
                "CSS" to Icons.Rounded.Style,
                "JS" to Icons.Rounded.DataObject
            ).forEach { (tab, icon) ->
                val active = tab == activeTab
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (active) SlateColors.AccentLavenderSoft else Color.Transparent)
                        .clickable { activeTab = tab }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(icon, contentDescription = null, tint = if (active) SlateColors.AccentLavender else SlateColors.TextSecondary, modifier = Modifier.size(14.dp))
                    Text(tab, color = if (active) SlateColors.AccentLavender else SlateColors.TextSecondary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
            CompactIconCircle(Icons.Rounded.Undo, "Undo", enabled = undoStack.isNotEmpty()) {
                val prev = undoStack.last()
                undoStack = undoStack.dropLast(1)
                redoStack = redoStack + draft
                draft = prev
            }
            CompactIconCircle(Icons.Rounded.Redo, "Redo", enabled = redoStack.isNotEmpty()) {
                val next = redoStack.last()
                redoStack = redoStack.dropLast(1)
                undoStack = undoStack + draft
                draft = next
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(SlateColors.SurfaceSheet)
                    .clickable { showInputsSheet = true }
                    .padding(horizontal = 11.dp, vertical = 6.dp)
            ) {
                Text("Inputs (${draft.inputValues.size})", color = SlateColors.TextPrimary, style = MaterialTheme.typography.labelMedium)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(SlateColors.SurfaceSheet)
                    .clickable(onClick = onOpenReference)
                    .padding(horizontal = 11.dp, vertical = 6.dp)
            ) {
                Text("+ Token", color = SlateColors.AccentLime, style = MaterialTheme.typography.labelMedium)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(SlateColors.SurfaceSheet)
                    .clickable { pushCodeEdit(SlateLinter.autoFix(draft)) }
                    .padding(horizontal = 11.dp, vertical = 6.dp)
            ) {
                Text("Auto-fix", color = SlateColors.AccentSky, style = MaterialTheme.typography.labelMedium)
            }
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
                        .clickable { pushCodeEdit(SlateLinter.autoFix(draft)) }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        // Full-bleed dark code surface (#0D0C12) with synced line numbers + horizontal scroll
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
            Box(modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState())) {
                BasicTextField(
                    value = currentText,
                    onValueChange = { updated ->
                        val next = when (activeTab) {
                            "CSS" -> draft.copy(css = updated)
                            "JS" -> draft.copy(js = updated)
                            else -> draft.copy(html = updated)
                        }
                        pushCodeEdit(next)
                    },
                    visualTransformation = highlighter,
                    textStyle = TextStyle(
                        color = SlateColors.TextPrimary,
                        fontFamily = SlateMonoFont,
                        fontSize = 12.sp,
                        lineHeight = 20.sp
                    ),
                    cursorBrush = SolidColor(SlateColors.AccentLavender),
                    modifier = Modifier.width(680.dp)
                )
            }
        }
    }

    if (showInputsSheet) {
        InputsEditorSheet(
            inputs = draft.inputValues,
            onDismiss = { showInputsSheet = false },
            onSave = { updated -> pushCodeEdit(draft.copy(inputValues = updated)) }
        )
    }

    if (showLintDialog) {
        LintDialog(
            issues = lintIssues,
            onDismiss = { showLintDialog = false },
            onAutoFix = {
                pushCodeEdit(SlateLinter.autoFix(draft))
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
    onUpdateProfile: (String, String, String) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onUpdateUnits: (String, String, String, String) -> Unit,
    onSaveAi: (String, String, String, String) -> Unit
) {
    var provider by remember { mutableStateOf(prefs.aiProvider) }
    var model by remember { mutableStateOf(prefs.aiModel) }
    var baseUrl by remember { mutableStateOf(prefs.aiBaseUrl) }
    var apiKey by remember { mutableStateOf("") }
    var nameInput by remember(prefs.displayName) { mutableStateOf(prefs.displayName) }
    var handleInput by remember(prefs.userHandle) { mutableStateOf(prefs.userHandle.removePrefix("@")) }
    var bioInput by remember(prefs.creatorBio) { mutableStateOf(prefs.creatorBio) }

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

        // Creator Profile (moved from Account for clean separation)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SlateColors.SurfaceCard)
                .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Creator Profile", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("Display name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = handleInput, onValueChange = { handleInput = it.replace(" ", "").lowercase() }, label = { Text("Handle") }, prefix = { Text("@", color = SlateColors.TextMuted) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = bioInput, onValueChange = { bioInput = it }, label = { Text("About / Bio") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = { onUpdateProfile(nameInput, handleInput, bioInput) },
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)
            ) { Text("Save Profile", fontWeight = FontWeight.Bold) }
        }

        // Workspace Backup & Restore (moved from Account)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SlateColors.SurfaceCard)
                .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Workspace Backup", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleLarge)
            Text("Save or restore all widgets & collections as a .slate-backup.zip file (API keys stay safe on phone).", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onExportBackup,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)
                ) { Text("Backup", fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = onImportBackup,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(999.dp)
                ) { Text("Restore") }
            }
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Units & Display", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleLarge)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Slate Dark Theme", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                Switch(checked = prefs.darkMode, onCheckedChange = onToggleDarkMode)
            }
            HorizontalDivider(color = SlateColors.BorderSubtle)
            SettingsChoiceRow("Temperature", listOf("°C", "°F"), prefs.tempUnit) {
                onUpdateUnits(it, prefs.timeFormat, prefs.weekStarts, prefs.distanceUnit)
            }
            SettingsChoiceRow("Time format", listOf("12h", "24h"), prefs.timeFormat) {
                onUpdateUnits(prefs.tempUnit, it, prefs.weekStarts, prefs.distanceUnit)
            }
            SettingsChoiceRow("Week starts", listOf("Mon", "Sun"), prefs.weekStarts) {
                onUpdateUnits(prefs.tempUnit, prefs.timeFormat, it, prefs.distanceUnit)
            }
            SettingsChoiceRow("Distance", listOf("km", "mi"), prefs.distanceUnit) {
                onUpdateUnits(prefs.tempUnit, prefs.timeFormat, prefs.weekStarts, it)
            }
            HorizontalDivider(color = SlateColors.BorderSubtle)
            Text("Package: ${BrandConfig.PACKAGE_ID}", color = SlateColors.TextSecondary, fontFamily = SlateMonoFont, fontSize = 11.sp)
            Text("Format: ${BrandConfig.FILE_EXT} (${BrandConfig.MIME_TYPE})", color = SlateColors.TextSecondary, fontFamily = SlateMonoFont, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SettingsChoiceRow(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = SlateColors.TextPrimary, style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { opt ->
                val active = opt == selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (active) SlateColors.AccentLavender else SlateColors.SurfaceSheet)
                        .clickable { onSelect(opt) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        opt,
                        color = if (active) SlateColors.OnLavender else SlateColors.TextSecondary,
                        fontFamily = SlateMonoFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
