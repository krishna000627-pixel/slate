package com.slate.widgets.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.ForkRight
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slate.widgets.data.SlateTokenEngine
import com.slate.widgets.model.SlateCollection
import com.slate.widgets.model.SlateWidgetPackage
import com.slate.widgets.ui.components.CollectionCollageCard
import com.slate.widgets.ui.components.FilterChipRow
import com.slate.widgets.ui.components.MeshBackdrop
import com.slate.widgets.ui.components.SegmentedPill
import com.slate.widgets.ui.components.SlateLogoMark
import com.slate.widgets.ui.components.SlateWidgetPreview
import com.slate.widgets.ui.components.WidgetShowcaseCard
import com.slate.widgets.ui.components.parseHexColor
import com.slate.widgets.ui.theme.SlateColors
import com.slate.widgets.ui.theme.SlateMonoFont

@Composable
fun HomeScreen(
    widgets: List<SlateWidgetPackage>,
    snapshot: SlateTokenEngine.Snapshot,
    liveCount: Int,
    isGenerating: Boolean,
    promptText: String,
    onPromptChange: (String) -> Unit,
    onSubmitPrompt: (String) -> Unit,
    onOpenSendToAi: () -> Unit,
    onOpenQr: () -> Unit,
    onOpenWidget: (String) -> Unit,
    onQuickAdd: (SlateWidgetPackage) -> Unit
) {
    var showStarters by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SlateLogoMark(28.dp)
                    Text("Slate", color = SlateColors.TextPrimary, style = MaterialTheme.typography.headlineMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(SlateColors.SurfaceCard)
                            .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Layers, null, tint = SlateColors.AccentLavender, modifier = Modifier.size(16.dp))
                        Text("${widgets.size}", color = SlateColors.TextPrimary, fontFamily = SlateMonoFont, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SlateColors.SurfaceCard)
                            .border(1.dp, SlateColors.BorderSubtle, CircleShape)
                            .clickable(onClick = onOpenQr),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.QrCodeScanner, "Scan QR", tint = SlateColors.TextPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Live telemetry strip
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (liveCount > 0) SlateColors.AccentLime else SlateColors.TextMuted)
                    )
                    Text("$liveCount live", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.BatteryStd, null, tint = SlateColors.TextSecondary, modifier = Modifier.size(14.dp))
                    Text("<0.1% today", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Hero Prompt Card ("Describe a widget")
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(SlateColors.SurfaceCard)
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                SlateColors.AccentLavender.copy(alpha = 0.45f),
                                SlateColors.BorderSubtle,
                                SlateColors.AccentLime.copy(alpha = 0.25f)
                            )
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Edit, null, tint = SlateColors.AccentLavender, modifier = Modifier.size(17.dp))
                    Text("Describe a widget", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                }

                BasicTextField(
                    value = promptText,
                    onValueChange = onPromptChange,
                    textStyle = TextStyle(
                        color = SlateColors.TextPrimary,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    ),
                    cursorBrush = SolidColor(SlateColors.AccentLavender),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp),
                    decorationBox = { inner ->
                        if (promptText.isEmpty()) {
                            Text(
                                "A retro themed At a Glance widget with greetings, time, steps count…",
                                color = SlateColors.TextMuted,
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            )
                        }
                        inner()
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onOpenSendToAi)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                            listOf(Color(0xFFDF8C59), Color(0xFF4ADE80), SlateColors.AccentLavender, SlateColors.AccentSky).forEach { col ->
                                Box(
                                    Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(SlateColors.SurfaceSheet)
                                        .border(1.dp, col.copy(alpha = 0.7f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, null, tint = col, modifier = Modifier.size(11.dp))
                                }
                            }
                        }
                        Text(
                            "Free with your own AI ›",
                            color = SlateColors.TextSecondary,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (promptText.isNotBlank()) SlateColors.AccentLavender else SlateColors.SurfaceSheet)
                            .clickable(enabled = !isGenerating) {
                                if (promptText.isBlank()) onOpenSendToAi()
                                else onSubmitPrompt(promptText)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = SlateColors.OnLavender)
                        } else {
                            Icon(
                                Icons.Rounded.ArrowUpward,
                                contentDescription = "Build widget",
                                tint = if (promptText.isNotBlank()) SlateColors.OnLavender else SlateColors.TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Popular Starters Carousel
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "POPULAR STARTERS",
                    color = SlateColors.TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.2.sp
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { showStarters = !showStarters }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        if (showStarters) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        null,
                        tint = SlateColors.TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(if (showStarters) "Hide" else "Show", color = SlateColors.TextMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        if (showStarters) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    widgets.take(5).forEach { w ->
                        Column(
                            modifier = Modifier
                                .width(220.dp)
                                .clickable { onOpenWidget(w.manifest.id) },
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SlateWidgetPreview(
                                widget = w,
                                snapshot = snapshot,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(126.dp)
                            )
                            Text(w.manifest.name, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                            Text(w.manifest.description, color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Quick library list
        item {
            Text(
                "YOUR LIBRARY",
                color = SlateColors.TextMuted,
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.2.sp
            )
        }
        items(widgets.take(4), key = { it.manifest.id }) { widget ->
            WidgetShowcaseCard(
                widget = widget,
                snapshot = snapshot,
                isPinnedBadge = widget.isPinned,
                onClick = { onOpenWidget(widget.manifest.id) },
                onQuickAdd = { onQuickAdd(widget) }
            )
        }
    }
}

@Composable
fun ExploreScreen(
    widgets: List<SlateWidgetPackage>,
    snapshot: SlateTokenEngine.Snapshot,
    onOpenWidget: (String) -> Unit,
    onQuickAdd: (SlateWidgetPackage) -> Unit,
    onOpenQr: () -> Unit
) {
    var feedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val categories = listOf("All", "Battery", "Calendar", "Weather", "Media", "Health", "Clock")
    val filtered = remember(widgets, selectedCategory, query, feedTab) {
        widgets.filter { w ->
            val catOk = selectedCategory == "All" || w.manifest.category.equals(selectedCategory, ignoreCase = true)
            val qOk = query.isBlank() || w.manifest.name.contains(query, ignoreCase = true) ||
                w.manifest.description.contains(query, ignoreCase = true)
            catOk && qOk
        }.let { list ->
            if (feedTab == 1) list.reversed() else list
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Explore", color = SlateColors.TextPrimary, style = MaterialTheme.typography.headlineLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SlateColors.SurfaceCard)
                            .border(1.dp, SlateColors.BorderSubtle, CircleShape)
                            .clickable { searchOpen = !searchOpen },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(if (searchOpen) Icons.Rounded.Close else Icons.Rounded.Search, "Search", tint = SlateColors.TextPrimary, modifier = Modifier.size(19.dp))
                    }
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SlateColors.SurfaceCard)
                            .border(1.dp, SlateColors.BorderSubtle, CircleShape)
                            .clickable(onClick = onOpenQr),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.QrCodeScanner, "Scan QR", tint = SlateColors.TextPrimary, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }

        if (searchOpen) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search widgets…") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            SegmentedPill(
                options = listOf("Featured", "New", "Following"),
                selectedIndex = feedTab,
                onSelect = { feedTab = it }
            )
        }

        item {
            FilterChipRow(categories, selectedCategory, onSelect = { selectedCategory = it })
        }

        items(filtered, key = { it.manifest.id }) { widget ->
            WidgetShowcaseCard(
                widget = widget,
                snapshot = snapshot,
                isPinnedBadge = widget.manifest.id == "starter-clock-progress" && selectedCategory == "All",
                onClick = { onOpenWidget(widget.manifest.id) },
                onQuickAdd = { onQuickAdd(widget) }
            )
        }
    }
}

@Composable
fun CollectionsScreen(
    collections: List<SlateCollection>,
    widgets: List<SlateWidgetPackage>,
    snapshot: SlateTokenEngine.Snapshot,
    onOpenCollection: (String) -> Unit,
    onCreateCollection: (String, String) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Collections", color = SlateColors.TextPrimary, style = MaterialTheme.typography.headlineLarge)
            IconButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SlateColors.SurfaceCard)
                    .border(1.dp, SlateColors.BorderSubtle, CircleShape)
            ) {
                Icon(Icons.Rounded.Add, "New collection", tint = SlateColors.TextPrimary)
            }
        }
        Spacer(Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(collections, key = { it.id }) { col ->
                CollectionCollageCard(
                    collection = col,
                    widgets = widgets,
                    snapshot = snapshot,
                    onClick = { onOpenCollection(col.id) }
                )
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = SlateColors.SurfaceSheet,
            title = { Text("New collection", color = SlateColors.TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateCollection(title, desc)
                        showCreateDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun CollectionDetailScreen(
    collection: SlateCollection,
    widgets: List<SlateWidgetPackage>,
    snapshot: SlateTokenEngine.Snapshot,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onOpenWidget: (String) -> Unit
) {
    val start = parseHexColor(collection.backdropStartHex, SlateColors.MeshIndigo)
    val mid = parseHexColor(collection.backdropMidHex, SlateColors.MeshSlate)
    val end = parseHexColor(collection.backdropEndHex, SlateColors.MeshTeal)
    val colWidgets = collection.widgetIds.mapNotNull { id -> widgets.find { it.manifest.id == id } }.ifEmpty { widgets }
    val heroWidgets = collection.featuredHeroIds.mapNotNull { id -> widgets.find { it.manifest.id == id } }.ifEmpty { colWidgets.take(3) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Full-bleed CollectionBannerHeader
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
            ) {
                MeshBackdrop(
                    modifier = Modifier.fillMaxSize(),
                    startColor = start,
                    midColor = mid,
                    endColor = end
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        heroWidgets.getOrNull(0)?.let { w ->
                            SlateWidgetPreview(
                                widget = w,
                                snapshot = snapshot,
                                compact = true,
                                modifier = Modifier
                                    .size(width = 210.dp, height = 115.dp)
                                    .graphicsLayer {
                                        translationY = -120f
                                        rotationZ = -4f
                                    }
                            )
                        }
                        heroWidgets.getOrNull(1)?.let { w ->
                            SlateWidgetPreview(
                                widget = w,
                                snapshot = snapshot,
                                compact = true,
                                modifier = Modifier
                                    .size(width = 225.dp, height = 122.dp)
                                    .graphicsLayer {
                                        translationY = -15f
                                        rotationZ = 2f
                                    }
                            )
                        }
                        heroWidgets.getOrNull(2)?.let { w ->
                            SlateWidgetPreview(
                                widget = w,
                                snapshot = snapshot,
                                compact = false,
                                modifier = Modifier
                                    .size(width = 250.dp, height = 128.dp)
                                    .graphicsLayer {
                                        translationY = 95f
                                    }
                            )
                        }
                    }

                    // Bottom dark scrim blending into #0B0A10
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Transparent, Color(0xAA0B0A10), SlateColors.BgCanvas)
                                )
                            )
                    )

                    // Overlay top bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Rounded.ChevronLeft, "Back", tint = Color.White)
                        }
                        IconButton(onClick = onShare) {
                            Icon(Icons.Rounded.Share, "Share", tint = Color.White)
                        }
                    }

                    // Bottom-left title & creator attribution
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(collection.title, color = SlateColors.TextPrimary, style = MaterialTheme.typography.headlineLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    collection.creatorName.take(2).lowercase(),
                                    color = SlateColors.BgCanvas,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Made by", color = SlateColors.TextSecondary, fontSize = 11.sp)
                                Text("${collection.creatorName}  ${collection.creatorHandle}", color = SlateColors.TextPrimary, style = MaterialTheme.typography.labelLarge)
                            }
                            Icon(Icons.Rounded.ChevronRight, null, tint = SlateColors.TextSecondary)
                        }
                    }
                }
            }
        }

        item {
            Text(
                "WIDGETS",
                color = SlateColors.TextMuted,
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        items(colWidgets, key = { it.manifest.id }) { widget ->
            WidgetShowcaseCard(
                widget = widget,
                snapshot = snapshot,
                showCreatorFooter = false,
                onClick = { onOpenWidget(widget.manifest.id) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}

@Composable
fun ProfileScreen(
    widgetCount: Int,
    onOpenSettings: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onSignInClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Account", color = SlateColors.TextPrimary, style = MaterialTheme.typography.headlineLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(SlateColors.SurfaceCard)
                        .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Layers, null, tint = SlateColors.AccentLavender, modifier = Modifier.size(16.dp))
                    Text("$widgetCount", color = SlateColors.TextPrimary, fontFamily = SlateMonoFont, fontWeight = FontWeight.Bold)
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SlateColors.SurfaceCard)
                        .border(1.dp, SlateColors.BorderSubtle, CircleShape)
                ) {
                    Icon(Icons.Rounded.Settings, "Settings", tint = SlateColors.TextPrimary)
                }
            }
        }

        Spacer(Modifier.height(44.dp))

        Box(
            Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(SlateColors.SurfaceCard)
                .border(1.dp, SlateColors.BorderSubtle, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.PersonOutline, null, tint = SlateColors.TextSecondary, modifier = Modifier.size(36.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text("Login", color = SlateColors.TextPrimary, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            "Everything works 100% offline. Sign in optionally to publish widgets, get remix credit, and sync across phones.",
            color = SlateColors.TextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(Modifier.height(28.dp))
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            BenefitRow(Icons.Rounded.CloudUpload, "Publish and share by link or QR")
            BenefitRow(Icons.Rounded.ForkRight, "Get credit for every remix")
            BenefitRow(Icons.Rounded.Layers, "Restore your library on a new phone")
        }

        Spacer(Modifier.height(34.dp))
        Button(
            onClick = onSignInClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SlateColors.AccentLavender,
                contentColor = SlateColors.OnLavender
            )
        ) {
            Text("Sign in with Google", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onExportBackup,
                modifier = Modifier.weight(1f).height(46.dp),
                shape = RoundedCornerShape(999.dp)
            ) {
                Icon(Icons.Rounded.FileDownload, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Backup")
            }
            OutlinedButton(
                onClick = onImportBackup,
                modifier = Modifier.weight(1f).height(46.dp),
                shape = RoundedCornerShape(999.dp)
            ) {
                Icon(Icons.Rounded.FileUpload, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Restore")
            }
        }
    }
}

@Composable
private fun BenefitRow(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SlateColors.AccentLavenderSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = SlateColors.AccentLavender, modifier = Modifier.size(20.dp))
        }
        Text(label, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
    }
}
