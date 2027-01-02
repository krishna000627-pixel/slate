package com.slate.widgets.ui.screens

import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.ForkRight
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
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
import com.slate.widgets.ui.components.AiBrandStackRow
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
    exploredCollectionsDone: Boolean = false,
    triedMakerDone: Boolean = false,
    onPromptChange: (String) -> Unit,
    onSubmitPrompt: (String) -> Unit,
    onOpenSendToAi: () -> Unit,
    onOpenQr: () -> Unit,
    onOpenExplore: () -> Unit,
    onOpenCollections: () -> Unit,
    onOpenCreate: () -> Unit,
    onOpenWidget: (String) -> Unit,
    onQuickAdd: (SlateWidgetPackage) -> Unit
) {
    var showStarters by remember { mutableStateOf(true) }
    var showChecklist by remember { mutableStateOf(true) }
    var typedHint by remember { mutableStateOf("") }
    var showCursor by remember { mutableStateOf(true) }

    // Cycling typewriter + backspace delete effect matching concept screenshots
    val samplePrompts = remember {
        listOf(
            "Minimal widget with my daily 10 task todo list.",
            "An interactive pet that reacts to my touch.",
            "A retro pixel weather & battery dashboard.",
            "A calm Pomodoro timer with deep focus stats."
        )
    }
    LaunchedEffect(promptText.isEmpty()) {
        if (promptText.isEmpty()) {
            var idx = 0
            while (true) {
                val target = samplePrompts[idx % samplePrompts.size]
                for (i in 1..target.length) {
                    typedHint = target.substring(0, i)
                    delay(46L)
                }
                delay(1500L)
                for (i in target.length - 1 downTo 0) {
                    typedHint = target.substring(0, i)
                    delay(22L)
                }
                delay(320L)
                idx++
            }
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            showCursor = !showCursor
            delay(520L)
        }
    }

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

        // Live telemetry strip with pulsing active dot
        item {
            val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "live_pulse")
            val pulseAlpha by infiniteTransition.animateFloat(
                initialValue = 0.45f,
                targetValue = 1f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    animation = androidx.compose.animation.core.tween(950),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                ),
                label = "pulse_alpha"
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .graphicsLayer { alpha = if (liveCount > 0) pulseAlpha else 0.7f }
                            .clip(CircleShape)
                            .background(if (liveCount > 0) SlateColors.AccentLime else SlateColors.AccentLavender.copy(alpha = 0.65f))
                    )
                    Text("$liveCount live · ${widgets.size} widgets", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.BatteryStd, null, tint = SlateColors.TextSecondary, modifier = Modifier.size(14.dp))
                    Text("<0.1% today", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Getting Started Checklist Card (no paywall / gift banner)
        if (showChecklist) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(SlateColors.SurfaceCard)
                        .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(22.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("GETTING STARTED", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
                        Text(
                            "Hide",
                            color = SlateColors.TextMuted,
                            fontSize = 11.sp,
                            modifier = Modifier.clickable { showChecklist = false }
                        )
                    }
                    ChecklistStepRow("Add a widget to your Home", done = liveCount > 0, onClick = onOpenExplore)
                    ChecklistStepRow("Explore collections", done = exploredCollectionsDone, onClick = onOpenCollections)
                    ChecklistStepRow("Try the widget maker", done = triedMakerDone, onClick = onOpenCreate)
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
                                text = typedHint + if (showCursor) "|" else "",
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AiBrandStackRow(size = 22.dp, overlap = (-5).dp)
                        Text(
                            "Free with your own AI or any model",
                            color = SlateColors.TextSecondary,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1
                        )
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = SlateColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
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
                options = listOf("Featured", "New", "Favorites"),
                icons = listOf(Icons.Rounded.Star, Icons.Rounded.ForkRight, Icons.Rounded.Favorite),
                selectedIndex = feedTab,
                onSelect = { feedTab = it }
            )
        }

        item {
            FilterChipRow(
                chips = categories,
                selected = selectedCategory,
                onSelect = { selectedCategory = it },
                chipIcons = { cat ->
                    when (cat) {
                        "All" -> Icons.Rounded.GridView
                        "Battery" -> Icons.Rounded.BatteryChargingFull
                        "Calendar" -> Icons.Rounded.CalendarMonth
                        "Weather" -> Icons.Rounded.WbSunny
                        "Media" -> Icons.Rounded.MusicNote
                        "Health" -> Icons.Rounded.FitnessCenter
                        "Clock" -> Icons.Rounded.Schedule
                        else -> Icons.Rounded.Star
                    }
                }
            )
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
                                Text("Collection", color = SlateColors.TextSecondary, fontSize = 11.sp)
                                Text(if (collection.creatorHandle.isNotBlank()) "${collection.creatorName}  ${collection.creatorHandle}" else collection.creatorName, color = SlateColors.TextPrimary, style = MaterialTheme.typography.labelLarge)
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
    displayName: String,
    userHandle: String,
    tempUnit: String,
    timeFormat: String,
    widgetCount: Int,
    collectionCount: Int,
    remixCount: Int,
    liveCount: Int,
    onUpdateProfile: (String, String) -> Unit,
    onOpenSettings: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    var showEditProfile by remember { mutableStateOf(false) }
    val initials = remember(displayName) {
        displayName.trim().split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "SC" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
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
                        .background(SlateColors.SuccessTint)
                        .border(1.dp, SlateColors.SuccessGreen.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(SlateColors.SuccessGreen)
                    )
                    Text("Local · Offline", color = SlateColors.SuccessGreen, fontFamily = SlateMonoFont, fontSize = 10.sp, fontWeight = FontWeight.Bold)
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

        // Local Account Profile Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF1F1A31), SlateColors.SurfaceCard)
                    )
                )
                .border(1.dp, SlateColors.AccentLavender.copy(alpha = 0.28f), RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(SlateColors.AccentLavender, SlateColors.AccentLime, SlateColors.AccentSky, SlateColors.AccentLavender)
                            )
                        )
                        .padding(2.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color(0xFF161322)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            initials,
                            color = SlateColors.TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(displayName, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleLarge, maxLines = 1)
                    Text(userHandle, color = SlateColors.AccentLavender, fontFamily = SlateMonoFont, fontSize = 12.sp, maxLines = 1)
                    Text("On-device profile · No login required", color = SlateColors.TextMuted, fontSize = 11.sp)
                }
                OutlinedButton(
                    onClick = { showEditProfile = true },
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Edit", fontSize = 12.sp)
                }
            }
        }

        // 4-Stat Grid (2x2 clean layout)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LocalStatTile("Widgets", "$widgetCount", SlateColors.AccentLavender, Modifier.weight(1f))
            LocalStatTile("Remixes", "$remixCount", SlateColors.AccentLime, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LocalStatTile("Collections", "$collectionCount", SlateColors.AccentSky, Modifier.weight(1f))
            LocalStatTile("Live pinned", "$liveCount", SlateColors.SuccessGreen, Modifier.weight(1f))
        }

        // Backup & restore card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SlateColors.SurfaceCard)
                .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Local Backup", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
            Text(
                "Export every widget and collection as a single .slate-backup.zip file (API secrets stay safely on this phone).",
                color = SlateColors.TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onExportBackup,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SlateColors.AccentLavender,
                        contentColor = SlateColors.OnLavender
                    )
                ) {
                    Icon(Icons.Rounded.FileDownload, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Backup", fontWeight = FontWeight.Bold)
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

        // Account & Settings rows
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SlateColors.SurfaceCard)
                .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
        ) {
            AccountActionRow(
                icon = Icons.Rounded.AutoAwesome,
                title = "AI Providers & Keys",
                subtitle = "Bring your own key or use free prompt links",
                onClick = onOpenSettings
            )
            Box(Modifier.fillMaxWidth().height(1.dp).background(SlateColors.BorderSubtle.copy(alpha = 0.6f)))
            AccountActionRow(
                icon = Icons.Rounded.Tune,
                title = "Units & Preferences",
                subtitle = "$tempUnit · $timeFormat · Dark OLED theme",
                onClick = onOpenSettings
            )
            Box(Modifier.fillMaxWidth().height(1.dp).background(SlateColors.BorderSubtle.copy(alpha = 0.6f)))
            AccountActionRow(
                icon = Icons.Rounded.Lock,
                title = "Private by default",
                subtitle = "Zero accounts, zero paywall, encrypted vault",
                onClick = onOpenSettings
            )
        }
        Spacer(Modifier.height(12.dp))
    }

    if (showEditProfile) {
        var nameInput by remember { mutableStateOf(displayName) }
        var handleInput by remember { mutableStateOf(userHandle.removePrefix("@")) }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            containerColor = SlateColors.SurfaceSheet,
            title = { Text("Edit local profile", color = SlateColors.TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Display name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = handleInput,
                        onValueChange = { handleInput = it.replace(" ", "").lowercase() },
                        label = { Text("Handle") },
                        prefix = { Text("@", color = SlateColors.TextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameInput, handleInput)
                        showEditProfile = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfile = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AccountActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SlateColors.AccentLavenderSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = SlateColors.AccentLavender, modifier = Modifier.size(19.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = SlateColors.TextMuted, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun LocalStatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(SlateColors.SurfaceCard)
            .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(value, color = accent, fontFamily = SlateMonoFont, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(label, color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ChecklistStepRow(title: String, done: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) SlateColors.AccentLavender else SlateColors.TextMuted,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            color = if (done) SlateColors.TextSecondary else SlateColors.TextPrimary,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Icon(Icons.Rounded.ChevronRight, null, tint = SlateColors.TextMuted, modifier = Modifier.size(18.dp))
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
