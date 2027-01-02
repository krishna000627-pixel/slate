package com.slate.widgets.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.ForkRight
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MotionPhotosAuto
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slate.widgets.data.SlateTokenEngine
import com.slate.widgets.model.DiffLine
import com.slate.widgets.model.DiffLineType
import com.slate.widgets.model.SlateCollection
import com.slate.widgets.model.SlateWidgetPackage
import com.slate.widgets.ui.theme.SlateColors
import com.slate.widgets.ui.theme.SlateMonoFont

/** Stacked isometric two-layer Slate logo mark (lavender + electric lime). */
@Composable
fun SlateLogoMark(size: Dp = 28.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val cardSize = w * 0.62f
        val r = CornerRadius(w * 0.18f, w * 0.18f)
        rotate(degrees = -8f, pivot = Offset(w * 0.42f, w * 0.42f)) {
            drawRoundRect(
                color = SlateColors.AccentLavender,
                topLeft = Offset(w * 0.08f, w * 0.08f),
                size = androidx.compose.ui.geometry.Size(cardSize, cardSize),
                cornerRadius = r
            )
        }
        rotate(degrees = 6f, pivot = Offset(w * 0.58f, w * 0.58f)) {
            drawRoundRect(
                color = SlateColors.AccentLime,
                topLeft = Offset(w * 0.30f, w * 0.30f),
                size = androidx.compose.ui.geometry.Size(cardSize, cardSize),
                cornerRadius = r
            )
        }
    }
}

/** Diagonal indigo -> slate -> teal backdrop with optional dot-grid overlay. */
@Composable
fun MeshBackdrop(
    modifier: Modifier = Modifier,
    startColor: Color = SlateColors.MeshIndigo,
    midColor: Color = SlateColors.MeshSlate,
    endColor: Color = SlateColors.MeshTeal,
    showDotGrid: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(startColor, midColor, endColor),
                start = Offset.Zero,
                end = Offset(900f, 900f)
            )
        )
    ) {
        if (showDotGrid) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val spacing = 22.dp.toPx()
                val radius = 1.dp.toPx()
                var x = spacing / 2f
                while (x < size.width) {
                    var y = spacing / 2f
                    while (y < size.height) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.09f),
                            radius = radius,
                            center = Offset(x, y)
                        )
                        y += spacing
                    }
                    x += spacing
                }
            }
        }
        content()
    }
}

@Composable
fun MotionBadge(text: String = "Motion", outlined: Boolean = true, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (outlined) Color(0xCC11130C) else SlateColors.AccentLimeSoft)
            .border(
                width = 1.dp,
                color = SlateColors.AccentLime.copy(alpha = 0.72f),
                shape = RoundedCornerShape(999.dp)
            )
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.MotionPhotosAuto,
            contentDescription = null,
            tint = SlateColors.AccentLime,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = text,
            color = SlateColors.AccentLime,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun SegmentedPill(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    icons: List<ImageVector>? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(SlateColors.SurfaceCard)
            .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(999.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            val bgColor by animateColorAsState(
                targetValue = if (selected) SlateColors.AccentLavenderSoft else Color.Transparent,
                label = "seg_bg"
            )
            val txtColor by animateColorAsState(
                targetValue = if (selected) SlateColors.AccentLavender else SlateColors.TextSecondary,
                label = "seg_txt"
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(bgColor)
                    .clickable { onSelect(idx) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                icons?.getOrNull(idx)?.let { icon ->
                    Icon(icon, contentDescription = null, tint = txtColor, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                }
                Text(
                    text = label,
                    color = txtColor,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun FilterChipRow(
    chips: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    chipIcons: ((String) -> ImageVector)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chips.forEach { label ->
            val isSelected = label == selected
            val contentColor = if (isSelected) SlateColors.OnLavender else SlateColors.TextPrimary
            Row(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isSelected) SlateColors.AccentLavender else SlateColors.SurfaceCard)
                    .border(
                        1.dp,
                        if (isSelected) Color.Transparent else SlateColors.BorderSubtle,
                        RoundedCornerShape(999.dp)
                    )
                    .clickable { onSelect(label) }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                chipIcons?.invoke(label)?.let { icon ->
                    Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(15.dp))
                }
                Text(
                    text = label,
                    color = contentColor,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun ModeTogglePill(
    isCodeMode: Boolean,
    onSelectCode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(SlateColors.SurfaceSheet)
            .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(999.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 40.dp, height = 34.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (!isCodeMode) SlateColors.AccentLavenderSoft else Color.Transparent)
                .clickable { onSelectCode(false) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.GridView,
                contentDescription = "Visual Blocks",
                tint = if (!isCodeMode) SlateColors.AccentLavender else SlateColors.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        Box(
            modifier = Modifier
                .size(width = 40.dp, height = 34.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (isCodeMode) SlateColors.AccentLavenderSoft else Color.Transparent)
                .clickable { onSelectCode(true) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Code,
                contentDescription = "Code IDE",
                tint = if (isCodeMode) SlateColors.AccentLavender else SlateColors.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun SizeSelectorRow(
    sizes: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        sizes.forEach { size ->
            val active = size == selected
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (active) SlateColors.AccentLavender else SlateColors.SurfaceSheet)
                    .border(
                        1.dp,
                        if (active) Color.Transparent else SlateColors.BorderSubtle,
                        RoundedCornerShape(999.dp)
                    )
                    .clickable { onSelect(size) }
                    .padding(horizontal = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = size.replace('x', '×'),
                    color = if (active) SlateColors.OnLavender else SlateColors.TextPrimary,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
fun InlineDiffCard(lines: List<DiffLine>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SlateColors.BgCode)
            .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp)
    ) {
        lines.forEach { line ->
            val bg = when (line.type) {
                DiffLineType.ADD -> SlateColors.SuccessTint
                DiffLineType.REMOVE -> SlateColors.ErrorTint
                DiffLineType.CONTEXT -> Color.Transparent
            }
            val prefix = when (line.type) {
                DiffLineType.ADD -> "+"
                DiffLineType.REMOVE -> "-"
                DiffLineType.CONTEXT -> " "
            }
            val textColor = when (line.type) {
                DiffLineType.ADD -> SlateColors.SuccessGreen
                DiffLineType.REMOVE -> SlateColors.ErrorRed
                DiffLineType.CONTEXT -> SlateColors.TextSecondary
            }
            Text(
                text = "$prefix ${line.text}",
                color = textColor,
                fontFamily = SlateMonoFont,
                fontSize = 11.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bg)
                    .padding(horizontal = 12.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun WidgetInfoCard(text: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SlateColors.SurfaceCard)
            .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "WIDGET INFO",
            color = SlateColors.TextMuted,
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 1.sp
        )
        Text(
            text = text,
            color = SlateColors.TextSecondary,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun WidgetShowcaseCard(
    widget: SlateWidgetPackage,
    snapshot: SlateTokenEngine.Snapshot,
    showCreatorFooter: Boolean = true,
    isPinnedBadge: Boolean = false,
    onClick: () -> Unit,
    onQuickAdd: (() -> Unit)? = null,
    onToggleFavorite: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_press_scale"
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(22.dp))
            .background(SlateColors.SurfaceCard)
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.09f), SlateColors.BorderSubtle)
                ),
                RoundedCornerShape(22.dp)
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    ) {
        MeshBackdrop(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
            showDotGrid = false
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                SlateWidgetPreview(
                    widget = widget,
                    snapshot = snapshot,
                    interactive = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp)
                )
                // Click catcher guarantees WebView cards always open WidgetDetail on tap
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(onClick = onClick)
                )
            }
            if (isPinnedBadge) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xBB16151E))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = SlateColors.AccentLavender,
                        modifier = Modifier.size(12.dp)
                    )
                    Text("Pinned", color = SlateColors.TextPrimary, style = MaterialTheme.typography.labelSmall)
                }
            } else if (widget.manifest.isMotion) {
                MotionBadge(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                )
            }
            if (onToggleFavorite != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xBB16151E))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                        .clickable(onClick = onToggleFavorite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (widget.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (widget.isFavorite) SlateColors.AccentLavender else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (showCreatorFooter) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(SlateColors.AccentLavenderSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = widget.manifest.author.take(1).uppercase().ifBlank { "S" },
                        color = SlateColors.AccentLavender,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = widget.manifest.name,
                            color = SlateColors.TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (widget.verifiedCreator) {
                            Icon(
                                Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = SlateColors.AccentLime,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = widget.manifest.category,
                            color = SlateColors.TextSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text("·", color = SlateColors.TextMuted, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = widget.manifest.defaultSize.replace('x', '×'),
                            color = SlateColors.TextMuted,
                            fontFamily = SlateMonoFont,
                            fontSize = 11.sp
                        )
                        if (widget.manifest.authorHandle.isNotBlank()) {
                            Text("·", color = SlateColors.TextMuted, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = widget.manifest.authorHandle,
                                color = SlateColors.TextMuted,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (onQuickAdd != null) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SlateColors.AccentLavender)
                            .clickable(onClick = onQuickAdd),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = "Add to Home",
                            tint = SlateColors.OnLavender
                        )
                    }
                }
            }
        } else {
            Text(
                text = widget.manifest.name,
                color = SlateColors.TextPrimary,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
            )
        }
    }
}

@Composable
fun CollectionCollageCard(
    collection: SlateCollection,
    widgets: List<SlateWidgetPackage>,
    snapshot: SlateTokenEngine.Snapshot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val start = parseHexColor(collection.backdropStartHex, SlateColors.MeshIndigo)
    val mid = parseHexColor(collection.backdropMidHex, SlateColors.MeshSlate)
    val end = parseHexColor(collection.backdropEndHex, SlateColors.MeshTeal)
    val heroWidgets = collection.featuredHeroIds.mapNotNull { id ->
        widgets.find { it.manifest.id == id }
    }.ifEmpty {
        collection.widgetIds.mapNotNull { id -> widgets.find { it.manifest.id == id } }
    }.ifEmpty { widgets.take(3) }
    val density = androidx.compose.ui.platform.LocalDensity.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SlateColors.SurfaceCard)
            .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(bottom = 12.dp)
    ) {
        MeshBackdrop(
            modifier = Modifier
                .fillMaxWidth()
                .height(146.dp)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
            startColor = start,
            midColor = mid,
            endColor = end
        ) {
            val dx = with(density) { 18.dp.toPx() }
            val dyTop = with(density) { (-16).dp.toPx() }
            val dyMid = with(density) { 4.dp.toPx() }
            val dyBot = with(density) { 24.dp.toPx() }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                heroWidgets.getOrNull(0)?.let { w ->
                    SlateWidgetPreview(
                        widget = w,
                        snapshot = snapshot,
                        compact = true,
                        modifier = Modifier
                            .size(width = 114.dp, height = 66.dp)
                            .graphicsLayer {
                                translationX = -dx
                                translationY = dyTop
                                rotationZ = -6f
                                shadowElevation = 10f
                            }
                    )
                }
                heroWidgets.getOrNull(1)?.let { w ->
                    SlateWidgetPreview(
                        widget = w,
                        snapshot = snapshot,
                        compact = true,
                        modifier = Modifier
                            .size(width = 114.dp, height = 66.dp)
                            .graphicsLayer {
                                translationX = dx
                                translationY = dyMid
                                rotationZ = 5f
                                shadowElevation = 12f
                            }
                    )
                }
                heroWidgets.getOrNull(2)?.let { w ->
                    SlateWidgetPreview(
                        widget = w,
                        snapshot = snapshot,
                        compact = true,
                        modifier = Modifier
                            .size(width = 126.dp, height = 72.dp)
                            .graphicsLayer {
                                translationY = dyBot
                                rotationZ = -1f
                                shadowElevation = 14f
                            }
                    )
                }
            }
            // Subtle bottom vignette + count badge
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Transparent, Color(0x880B0A10))
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xAA0B0A10))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    "${collection.widgetIds.size}",
                    color = Color.White,
                    fontFamily = SlateMonoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Column(modifier = Modifier.padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = collection.title,
                color = SlateColors.TextPrimary,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (collection.isUserCreated) "Personal · ${collection.widgetIds.size} widgets"
                else collection.tags.firstOrNull()?.let { "$it · ${collection.widgetIds.size} widgets" }
                    ?: "${collection.widgetIds.size} widgets",
                color = SlateColors.TextSecondary,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

enum class BottomNavTab(val label: String) {
    HOME("Home"),
    EXPLORE("Explore"),
    CREATE("Create"),
    COLLECTIONS("Collections"),
    PROFILE("Account")
}

@Composable
fun SlateBottomBar(
    selectedTab: BottomNavTab,
    onSelectTab: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(SlateColors.BgCanvas.copy(alpha = 0.97f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.12f), Color.Transparent)
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavTab.entries.forEach { tab ->
                val active = tab == selectedTab
                val isCreate = tab == BottomNavTab.CREATE
                val icon = when (tab) {
                    BottomNavTab.HOME -> Icons.Rounded.Home
                    BottomNavTab.EXPLORE -> Icons.Rounded.Explore
                    BottomNavTab.CREATE -> Icons.Rounded.Add
                    BottomNavTab.COLLECTIONS -> Icons.Rounded.Layers
                    BottomNavTab.PROFILE -> Icons.Rounded.Person
                }
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = if (isCreate) 42.dp else 48.dp, height = 30.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                when {
                                    isCreate -> SlateColors.AccentLavender
                                    active -> SlateColors.AccentLavenderSoft
                                    else -> Color.Transparent
                                }
                            )
                            .border(
                                width = if (active && !isCreate) 1.dp else 0.dp,
                                color = if (active && !isCreate) SlateColors.AccentLavender.copy(alpha = 0.35f) else Color.Transparent,
                                shape = RoundedCornerShape(999.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = when {
                                isCreate -> SlateColors.OnLavender
                                active -> SlateColors.AccentLavender
                                else -> SlateColors.TextSecondary
                            },
                            modifier = Modifier.size(if (isCreate) 20.dp else 21.dp)
                        )
                    }
                    Text(
                        text = tab.label,
                        color = if (active) SlateColors.AccentLavender else SlateColors.TextSecondary,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

fun parseHexColor(hex: String, fallback: Color = SlateColors.AccentLavender): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(fallback)
}
