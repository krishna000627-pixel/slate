package com.slate.widgets.ui.screens

import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.DeleteOutline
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
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Switch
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
    onQuickAdd: (SlateWidgetPackage) -> Unit,
    onToggleFavorite: (String) -> Unit = {}
) {
    var showStarters by remember { mutableStateOf(true) }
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val wifiState = snapshot.displayValues["wifi-state"] ?: "Offline"
                val cellType = snapshot.displayValues["cell-type"] ?: "Offline"
                val netLabel = when {
                    wifiState.equals("Connected", ignoreCase = true) -> "Wi-Fi"
                    !cellType.equals("Offline", ignoreCase = true) && !cellType.equals("None", ignoreCase = true) -> cellType
                    else -> "Offline"
                }
                val isOnline = netLabel != "Offline"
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
                    Icon(
                        if (isOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        null,
                        tint = if (isOnline) SlateColors.SuccessGreen else SlateColors.TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(netLabel, color = if (isOnline) SlateColors.TextSecondary else SlateColors.TextMuted, style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.BatteryStd, null, tint = SlateColors.TextSecondary, modifier = Modifier.size(14.dp))
                    Text(snapshot.displayValues["battery-pct"] ?: "—", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Hero Prompt Card ("Describe a widget") — sits cleanly right at top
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
        items(widgets.take(6), key = { it.manifest.id }) { widget ->
            WidgetShowcaseCard(
                widget = widget,
                snapshot = snapshot,
                isPinnedBadge = widget.isPinned,
                onClick = { onOpenWidget(widget.manifest.id) },
                onQuickAdd = { onQuickAdd(widget) },
                onToggleFavorite = { onToggleFavorite(widget.manifest.id) }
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
    onToggleFavorite: (String) -> Unit = {},
    onOpenQr: () -> Unit
) {
    var feedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val categories = listOf("All", "Clock", "Battery", "Weather", "Media", "Health", "Calendar", "Network", "Utilities")
    val filtered = remember(widgets, selectedCategory, query, feedTab) {
        widgets.filter { w ->
            val catOk = selectedCategory == "All" || w.manifest.category.equals(selectedCategory, ignoreCase = true)
            val favOk = feedTab != 2 || w.isFavorite
            val qOk = query.isBlank() || w.manifest.name.contains(query, ignoreCase = true) ||
                w.manifest.description.contains(query, ignoreCase = true) ||
                w.manifest.category.contains(query, ignoreCase = true)
            catOk && favOk && qOk
        }.let { list ->
            when (feedTab) {
                1 -> list.sortedByDescending { it.updatedAtMillis }
                else -> list
            }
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
                        "Network" -> Icons.Rounded.Wifi
                        "Utilities" -> Icons.Rounded.Tune
                        else -> Icons.Rounded.Star
                    }
                }
            )
        }

        if (filtered.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(SlateColors.SurfaceCard)
                        .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        if (feedTab == 2) Icons.Rounded.Favorite else Icons.Rounded.Search,
                        null,
                        tint = SlateColors.TextMuted,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        if (feedTab == 2) "No favorite widgets yet" else "No matching widgets",
                        color = SlateColors.TextPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        if (feedTab == 2) "Tap the heart on any widget card to save it here." else "Try another search or category.",
                        color = SlateColors.TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(filtered, key = { it.manifest.id }) { widget ->
                WidgetShowcaseCard(
                    widget = widget,
                    snapshot = snapshot,
                    isPinnedBadge = widget.isPinned,
                    onClick = { onOpenWidget(widget.manifest.id) },
                    onQuickAdd = { onQuickAdd(widget) },
                    onToggleFavorite = { onToggleFavorite(widget.manifest.id) }
                )
            }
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
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("All") }

    // Auto-generated "Your Created" collection so new self-made/remixed widgets are always easy to spot
    val userWidgets = remember(widgets) {
        widgets.filter { !it.manifest.id.startsWith("starter-") }
    }
    val allCollections = remember(collections, userWidgets) {
        if (userWidgets.isNotEmpty()) {
            val createdPack = SlateCollection(
                id = "col-your-created",
                title = "Your Created",
                description = "All widgets you built, imported, or remixed in Slate.",
                creatorName = "You",
                creatorHandle = "",
                accentHex = "#C4F169",
                backdropStartHex = "#2A3622",
                backdropMidHex = "#1B232B",
                backdropEndHex = "#2B324C",
                tags = listOf("Mine", "Custom"),
                featuredHeroIds = userWidgets.take(3).map { it.manifest.id },
                widgetIds = userWidgets.map { it.manifest.id },
                isUserCreated = true
            )
            listOf(createdPack) + collections
        } else {
            collections
        }
    }

    val tags = remember(allCollections) {
        val dynamic = allCollections.flatMap { it.tags }.distinct().sorted()
        (listOf("All", "Mine") + dynamic.filter { it != "Mine" }).take(8)
    }

    val displayed = remember(allCollections, query, selectedTag) {
        allCollections.filter { col ->
            val qOk = query.isBlank() || col.title.contains(query, ignoreCase = true) ||
                col.description.contains(query, ignoreCase = true) ||
                col.tags.any { it.contains(query, ignoreCase = true) }
            val tagOk = when (selectedTag) {
                "All" -> true
                "Mine" -> col.isUserCreated
                else -> col.tags.any { it.equals(selectedTag, ignoreCase = true) }
            }
            qOk && tagOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Collections", color = SlateColors.TextPrimary, style = MaterialTheme.typography.headlineLarge)
                Text("${displayed.size} packs · ${userWidgets.size} yours", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
            }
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
                IconButton(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SlateColors.AccentLavender)
                ) {
                    Icon(Icons.Rounded.Add, "New collection", tint = SlateColors.OnLavender)
                }
            }
        }

        if (searchOpen) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search collections or tags…") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Single clean chip row (lower style)
        FilterChipRow(
            chips = tags,
            selected = selectedTag,
            onSelect = { selectedTag = it }
        )

        if (displayed.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SlateColors.SurfaceCard)
                    .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Layers, null, tint = SlateColors.TextMuted, modifier = Modifier.size(28.dp))
                Text("No collections match", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (selectedTag == "Mine") "Create, remix, or import a widget to see it in Your Created." else "Try clearing filters or search.",
                    color = SlateColors.TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(displayed, key = { it.id }) { col ->
                    CollectionCollageCard(
                        collection = col,
                        widgets = widgets,
                        snapshot = snapshot,
                        onClick = { onOpenCollection(col.id) }
                    )
                }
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
    onOpenWidget: (String) -> Unit,
    onDeleteCollection: ((String) -> Unit)? = null
) {
    val start = parseHexColor(collection.backdropStartHex, SlateColors.MeshIndigo)
    val mid = parseHexColor(collection.backdropMidHex, SlateColors.MeshSlate)
    val end = parseHexColor(collection.backdropEndHex, SlateColors.MeshTeal)
    val colWidgets = collection.widgetIds.mapNotNull { id -> widgets.find { it.manifest.id == id } }.ifEmpty { widgets }
    val heroWidgets = collection.featuredHeroIds.mapNotNull { id -> widgets.find { it.manifest.id == id } }.ifEmpty { colWidgets.take(3) }
    var confirmDelete by remember { mutableStateOf(false) }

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
                        Row {
                            if (collection.isUserCreated && onDeleteCollection != null) {
                                IconButton(onClick = { confirmDelete = true }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete collection", tint = SlateColors.ErrorRed)
                                }
                            }
                            IconButton(onClick = onShare) {
                                Icon(Icons.Rounded.Share, "Share", tint = Color.White)
                            }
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

        // Categorized widget sections inside each collection
        val groupedByCategory = colWidgets.groupBy { it.manifest.category.ifBlank { "Utilities" } }
            .toSortedMap()
        groupedByCategory.forEach { (cat, catWidgets) ->
            item(key = "hdr-$cat") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        cat.uppercase(),
                        color = SlateColors.AccentLavender,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${catWidgets.size}",
                        color = SlateColors.TextMuted,
                        fontFamily = SlateMonoFont,
                        fontSize = 11.sp
                    )
                }
            }
            items(catWidgets, key = { it.manifest.id }) { widget ->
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

    if (confirmDelete && onDeleteCollection != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = SlateColors.SurfaceSheet,
            title = { Text("Delete \"${collection.title}\"?", color = SlateColors.TextPrimary) },
            text = { Text("This removes the collection only. Your widgets stay safe.", color = SlateColors.TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDeleteCollection(collection.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SlateColors.ErrorRed, contentColor = Color.White)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun ProfileScreen(
    displayName: String,
    userHandle: String,
    creatorBio: String,
    darkMode: Boolean,
    tempUnit: String,
    timeFormat: String,
    weekStarts: String,
    distanceUnit: String,
    aiProvider: String,
    hasAiKey: Boolean,
    widgetCount: Int,
    collectionCount: Int,
    remixCount: Int,
    liveCount: Int,
    onUpdateProfile: (String, String, String) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onUpdateUnits: (String, String, String, String) -> Unit,
    onOpenSettings: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    var showEditProfile by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Account", color = SlateColors.TextPrimary, style = MaterialTheme.typography.headlineLarge)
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

        // Sleek compact profile header + slim single-row stats bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF282F42), SlateColors.SurfaceCard)
                    )
                )
                .border(1.dp, SlateColors.AccentLavender.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(SlateColors.AccentLavender, SlateColors.AccentLime, SlateColors.AccentSky, SlateColors.AccentLavender)
                            )
                        )
                        .padding(2.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = com.slate.widgets.R.drawable.avatar_anime_creator),
                        contentDescription = displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(displayName, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleLarge, maxLines = 1)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(userHandle, color = SlateColors.AccentLavender, fontFamily = SlateMonoFont, fontSize = 12.sp)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(SlateColors.SuccessTint)
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(Modifier.size(5.dp).clip(CircleShape).background(SlateColors.SuccessGreen))
                            Text("Offline", color = SlateColors.SuccessGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
                        .clickable { showEditProfile = true }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text("Edit", color = SlateColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Hairline divider + slim 4-stat horizontal bar
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.08f)))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                InlineStat("Widgets", "$widgetCount", SlateColors.AccentLavender)
                InlineStat("Remixes", "$remixCount", SlateColors.AccentLime)
                InlineStat("Packs", "$collectionCount", SlateColors.AccentSky)
                InlineStat("Live", "$liveCount", SlateColors.SuccessGreen)
            }
        }

        // Quick Preferences Card (real working inline toggles!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SlateColors.SurfaceCard)
                .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("QUICK PREFERENCES", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Slate Dark Theme", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleSmall)
                    Text(if (darkMode) "LCD-tuned charcoal slate" else "Crisp daylight light mode", color = SlateColors.TextSecondary, fontSize = 11.sp)
                }
                Switch(checked = darkMode, onCheckedChange = onToggleDarkMode)
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(SlateColors.BorderSubtle.copy(alpha = 0.55f)))
            QuickUnitRow("Temperature", listOf("°C", "°F"), tempUnit) {
                onUpdateUnits(it, timeFormat, weekStarts, distanceUnit)
            }
            QuickUnitRow("Clock format", listOf("12h", "24h"), timeFormat) {
                onUpdateUnits(tempUnit, it, weekStarts, distanceUnit)
            }
            QuickUnitRow("Distance", listOf("km", "mi"), distanceUnit) {
                onUpdateUnits(tempUnit, timeFormat, weekStarts, it)
            }
        }

        // Backup & restore row
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SlateColors.SurfaceCard)
                .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("WORKSPACE BACKUP", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onExportBackup,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SlateColors.AccentLavender,
                        contentColor = SlateColors.OnLavender
                    )
                ) {
                    Icon(Icons.Rounded.FileDownload, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Backup", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = onImportBackup,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Icon(Icons.Rounded.FileUpload, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Restore", fontSize = 13.sp)
                }
            }
        }

        // About Creator card (replaces redundant Settings rows)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SlateColors.SurfaceCard)
                .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("ABOUT CREATOR", color = SlateColors.TextMuted, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
                Text(
                    "Edit",
                    color = SlateColors.AccentLavender,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { showEditProfile = true }
                )
            }
            Text(creatorBio, color = SlateColors.TextPrimary, style = MaterialTheme.typography.bodyMedium)
            Text(
                "Slate Personal Studio · Local-first · Zero login · Zero paywall",
                color = SlateColors.TextMuted,
                fontSize = 11.sp
            )
        }

        // Single dedicated AI Provider & Keystore Vault entry
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SlateColors.SurfaceCard)
                .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
        ) {
            AccountActionRow(
                icon = Icons.Rounded.AutoAwesome,
                title = "AI Provider · ${aiProvider.replaceFirstChar { it.uppercaseChar() }}",
                subtitle = if (hasAiKey) "API key saved encrypted in Keystore" else "Full spec prompt mode · Add optional key",
                onClick = onOpenSettings
            )
        }
        Spacer(Modifier.height(10.dp))
    }

    if (showEditProfile) {
        var nameInput by remember { mutableStateOf(displayName) }
        var handleInput by remember { mutableStateOf(userHandle.removePrefix("@")) }
        var bioInput by remember { mutableStateOf(creatorBio) }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            containerColor = SlateColors.SurfaceSheet,
            title = { Text("Edit creator profile", color = SlateColors.TextPrimary) },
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
                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it },
                        label = { Text("About / Bio") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameInput, handleInput, bioInput)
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
private fun InlineStat(label: String, value: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(value, color = accent, fontFamily = SlateMonoFont, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = SlateColors.TextMuted, fontSize = 10.sp)
    }
}

@Composable
private fun QuickUnitRow(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(SlateColors.BgCanvas)
                .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(999.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            options.forEach { opt ->
                val active = opt == selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (active) SlateColors.AccentLavender else Color.Transparent)
                        .clickable { onSelect(opt) }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        opt,
                        color = if (active) SlateColors.OnLavender else SlateColors.TextSecondary,
                        fontFamily = SlateMonoFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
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
