package com.slate.widgets.editor.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.slate.widgets.editor.ui.theme.SlateCard
import com.slate.widgets.editor.ui.theme.SlateTheme
import com.slate.widgets.editor.ui.components.MotionBadge
import com.slate.widgets.editor.ui.components.SegmentedPill
import com.slate.widgets.editor.ui.components.FilterChipRow
import com.slate.widgets.editor.ui.components.WidgetShowcaseCard
import com.slate.widgets.editor.ui.components.CollectionCollageCard
import com.slate.widgets.editor.ui.components.WidgetInfoCard
import com.slate.widgets.editor.ui.components.SizeSelectorRow
import com.slate.widgets.editor.ui.theme.MeshBackdrop
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.slate.widgets.editor.ui.components.SlateBottomBar
import com.slate.widgets.editor.ui.theme.SlateColors.accentLavender
import com.slate.widgets.editor.ui.theme.SlateColors.accentLime
import com.slate.widgets.editor.ui.theme.SlateColors.accentSky
import com.slate.widgets.editor.ui.theme.SlateColors.bgCanvas
import com.slate.widgets.editor.ui.theme.SlateColors.borderSubtle
import com.slate.widgets.editor.ui.theme.SlateColors.codeSurface
import com.slate.widgets.editor.ui.theme.SlateColors.error
import com.slate.widgets.editor.ui.theme.SlateColors.errorTint
import com.slate.widgets.editor.ui.theme.SlateColors.lightBgCanvas
import com.slate.widgets.editor.ui.theme.SlateColors.lightSurfaceCard
import com.slate.widgets.editor.ui.theme.SlateColors.lightTextPrimary
import com.slate.widgets.editor.ui.theme.SlateColors.meshIndigo
import com.slate.widgets.editor.ui.theme.SlateColors.meshSlate
import com.slate.widgets.editor.ui.theme.SlateColors.meshTeal
import com.slate.widgets.editor.ui.theme.SlateColors.onPrimary
import com.slate.widgets.editor.ui.theme.SlateColors.success
import com.slate.widgets.editor.ui.theme.SlateColors.successTint
import com.slate.widgets.editor.ui.theme.SlateColors.surface
import com.slate.widgets.editor.ui.theme.SlateColors.surfaceCard
import com.slate.widgets.editor.ui.theme.SlateColors.surfaceSheet
import com.slate.widgets.editor.ui.theme.SlateColors.textMuted
import com.slate.widgets.editor.ui.theme.SlateColors.textPrimary
import com.slate.widgets.editor.ui.theme.SlateColors.textSecondary
import com.slate.widgets.editor.ui.theme.SlateType.bodyLarge
import com.slate.widgets.editor.ui.theme.SlateType.bodyMedium
import com.slate.widgets.editor.ui.theme.SlateType.codeFontFamily
import com.slate.widgets.editor.ui.theme.SlateType.codeLarge
import com.slate.widgets.editor.ui.theme.SlateType.codeMedium
import com.slate.widgets.editor.ui.theme.SlateType.codeToken
import com.slate.widgets.editor.ui.theme.SlateType.headlineLarge
import com.slate.widgets.editor.ui.theme.SlateType.headlineMedium
import com.slate.widgets.editor.ui.theme.SlateType.labelLarge
import com.slate.widgets.editor.ui.theme.SlateType.labelMedium
import com.slate.widgets.editor.ui.theme.SlateType.uiFontFamily

@Composable
fun HomeScreen(
    onCreateWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    var draftsPill by remember { mutableStateOf("0 drafts") }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top app bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(top = 24.dp),
                horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.SpaceBetween,
                verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(32.dp).background(accentLavender, com.slate.widgets.editor.ui.theme.SlateShape.card),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "S", style = com.slate.widgets.editor.ui.theme.SlateType.headlineMedium, color = onPrimary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Slate", style = com.slate.widgets.editor.ui.theme.SlateType.headlineLarge)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .border(1.dp, borderSubtle, com.slate.widgets.editor.ui.theme.SlateShape.pill)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = draftsPill, style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium, color = textSecondary)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    IconButtonButton(onClick = {}) {
                        Text(text = "QR", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium)
                    }
                }
            }

            // Live telemetry strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(surfaceSheet, com.slate.widgets.editor.ui.theme.SlateShape.pill)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.spacedBy(16.dp)) {
                    Box(
                        modifier = Modifier.size(8.dp, 8.dp).background(accentLime, com.slate.widgets.editor.ui.theme.SlateShape.card),
                        contentAlignment = Alignment.Center
                    )
                    Text(text = "0 live", style = com.slate.widgets.editor.ui.theme.SlateType.bodyMedium, color = textSecondary)
                    Text(text = "●", style = com.slate.widgets.editor.ui.theme.SlateType.bodyMedium, color = accentLime)
                    Text(text = "battery icon <0.1% today", style = com.slate.widgets.editor.ui.theme.SlateType.bodyMedium, color = textMuted)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Hero prompt card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(32.dp).background(accentLavender.copy(alpha = 0.2f), com.slate.widgets.editor.ui.theme.SlateShape.card),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "✎", style = com.slate.widgets.editor.ui.theme.SlateType.bodyLarge, color = accentLavender)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Describe a widget", style = com.slate.widgets.editor.ui.theme.SlateType.labelLarge, color = textPrimary)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, borderSubtle, com.slate.widgets.editor.ui.theme.SlateShape.card)
                            .background(surfaceSheet, com.slate.widgets.editor.ui.theme.SlateShape.card)
                            .padding(16.dp)
                    ) {
                        Text(text = "Weather & fitness. Calm and rounded.", style = com.slate.widgets.editor.ui.theme.SlateType.bodyLarge, color = textPrimary)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Free with your own AI or any model ›", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium, color = accentLavender)
                        Spacer(modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier.size(40.dp, 40.dp).background(accentLavender, com.slate.widgets.editor.ui.theme.SlateShape.card),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "→", style = com.slate.widgets.editor.ui.theme.SlateType.headlineMedium, color = onPrimary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Popular starters carousel
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "POPULAR STARTERS", style = com.slate.widgets.editor.ui.theme.SlateType.labelLarge, color = accentLavender)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Hide", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium, color = textMuted)
            }
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.spacedBy(12.dp)
            ) {
                items(listOf("Clock", "Battery Ring", "Weather + AQI", "Now Playing", "Habit Counter", "Daily Checklist")) { starter ->
                    Text(text = starter, style = com.slate.widgets.editor.ui.theme.SlateType.bodyLarge, color = textPrimary)
                }
            }
        }
    }
}

@Composable
fun ExploreScreen(
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(top = 24.dp),
                horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.SpaceBetween,
                verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
            ) {
                Text(text = "Explore", style = com.slate.widgets.editor.ui.theme.SlateType.headlineLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButtonButton(onClick = {}) { Text(text = "S", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium) }
                    IconButtonButton(onClick = {}) { Text(text = "QR", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium) }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            com.slate.widgets.editor.ui.components.SegmentedPill(
                items = listOf("Featured", "New", "Following"),
                selected = "Featured",
                onSelectionChange = {},
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            com.slate.widgets.editor.ui.components.FilterChipRow(
                items = listOf("All", "Battery", "Calendar", "Weather", "Media", "Health", "Games"),
                selected = "All",
                onSelectionChange = {},
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = androidx.compose.foundation.layout.VerticalArrangement.spacedBy(16.dp)
            ) {
                items(1..8) { i ->
                    com.slate.widgets.editor.ui.components.WidgetShowcaseCard(
                        title = "Widget $i",
                        subtitle = "Subtitle goes here",
                        preview = {
                            Box(
                                modifier = Modifier.size(120.dp, 80.dp).background(surfaceSheet, com.slate.widgets.editor.ui.theme.SlateShape.widgetPreview),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "Prev", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium, color = textMuted)
                            }
                        },
                        onClick = {},
                        motion = i % 3 == 0,
                        pinned = i % 4 == 0,
                        modifier = Modifier.height(200.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CollectionsScreen(
    onCreateCollection: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(top = 24.dp),
                horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.SpaceBetween,
                verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
            ) {
                Text(text = "Collections", style = com.slate.widgets.editor.ui.theme.SlateType.headlineLarge)
                IconButtonButton(onClick = onCreateCollection) {
                    Text(text = "+", style = com.slate.widgets.editor.ui.theme.SlateType.headlineMedium)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = androidx.compose.foundation.layout.VerticalArrangement.spacedBy(16.dp)
            ) {
                items(listOf("Almost Nothing", "Material You", "Slate Originals", "Mini Games", "Interactive Widgets", "Focus & Timers")) { collection ->
                    com.slate.widgets.editor.ui.components.CollectionCollageCard(
                        title = collection,
                        subtitle = "17 widgets · Public",
                        previews = listOf(
                            { Box(modifier = Modifier.size(60.dp, 60.dp).background(accentLavender, com.slate.widgets.editor.ui.theme.SlateShape.card)) },
                            { Box(modifier = Modifier.size(60.dp, 60.dp).background(accentLime.copy(alpha = 0.3f), com.slate.widgets.editor.ui.theme.SlateShape.card)) },
                            { Box(modifier = Modifier.size(60.dp, 60.dp).background(accentSky.copy(alpha = 0.3f), com.slate.widgets.editor.ui.theme.SlateShape.card)) }
                        ),
                        onClick = {},
                        modifier = Modifier.height(200.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WidgetDetailScreen(
    widgetName: String = "Weather + AQI",
    onAddToHome: () -> Unit,
    onRemix: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(top = 24.dp),
                horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.SpaceBetween,
                verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
            ) {
                IconButtonButton(onClick = {}) {
                    Text(text = "<", style = com.slate.widgets.editor.ui.theme.SlateType.headlineLarge)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButtonButton(onClick = {}) { Text(text = "♥", style = com.slate.widgets.editor.ui.theme.SlateType.headlineLarge) }
                    IconButtonButton(onClick = {}) { Text(text = "↗", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium) }
                }
            }

            // Hero showcase box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(260.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().background(surfaceSheet, com.slate.widgets.editor.ui.theme.SlateShape.card),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = widgetName, style = com.slate.widgets.editor.ui.theme.SlateType.headlineLarge)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Title & creator row
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = widgetName, style = com.slate.widgets.editor.ui.theme.SlateType.headlineMedium)
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier.size(32.dp).background(surfaceSheet, com.slate.widgets.editor.ui.theme.SlateShape.card),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "S", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium, color = textPrimary)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(text = "Slate Team", style = com.slate.widgets.editor.ui.theme.SlateType.bodyMedium, color = textPrimary)
                    Text(text = "@slate · 12k followers", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium, color = textMuted)
                }
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .border(1.dp, accentLavender, com.slate.widgets.editor.ui.theme.SlateShape.pill)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Follow", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium, color = accentLavender)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // USES section
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Text(text = "USES", style = com.slate.widgets.editor.ui.theme.SlateType.labelLarge, color = accentLavender)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.spacedBy(8.dp)
                ) {
                    listOf("Local state", "Time", "Network", "Date", "Battery", "Weather", "Steps").forEach { chip ->
                        Box(
                            modifier = Modifier
                                .border(1.dp, borderSubtle, com.slate.widgets.editor.ui.theme.SlateShape.pill)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = chip, style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium, color = textSecondary)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .border(1.dp, accentLime, com.slate.widgets.editor.ui.theme.SlateShape.pill)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Motion loop", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium, color = accentLime)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Widget info card
            com.slate.widgets.editor.ui.components.WidgetInfoCard(
                title = "Widget Info",
                description = "This widget displays current weather and air quality. It fetches data via HTTPS, caches results, and works offline using the last cached snapshot.",
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(30.dp))
        }

        // Sticky bottom bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.3f)
                        .clickable { onRemix() }
                        .border(1.dp, borderSubtle, com.slate.widgets.editor.ui.theme.SlateShape.pill)
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Remix", style = com.slate.widgets.editor.ui.theme.SlateType.labelLarge, color = textSecondary)
                }
                Box(
                    modifier = Modifier
                        .weight(0.7f)
                        .clickable { onAddToHome() }
                        .background(accentLavender, com.slate.widgets.editor.ui.theme.SlateShape.pill)
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "+ Add to Home", style = com.slate.widgets.editor.ui.theme.SlateType.labelLarge, color = onPrimary)
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(top = 24.dp),
                horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.SpaceBetween,
                verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
            ) {
                Text(text = "Account", style = com.slate.widgets.editor.ui.theme.SlateType.headlineLarge)
                IconButtonButton(onClick = {}) {
                    Text(text = "⚙", style = com.slate.widgets.editor.ui.theme.SlateType.headlineMedium)
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(84.dp, 84.dp).background(surfaceSheet, com.slate.widgets.editor.ui.theme.SlateShape.card),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "S", style = com.slate.widgets.editor.ui.theme.SlateType.headlineLarge, color = textPrimary)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Login", style = com.slate.widgets.editor.ui.theme.SlateType.headlineMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Local-first usage works offline without signing in. Sign in to publish, share, and restore.", style = com.slate.widgets.editor.ui.theme.SlateType.bodyMedium, color = textSecondary)
                Spacer(modifier = Modifier.height(24.dp))
                listOf(
                    "Publish and share by link or QR",
                    "Get credit for every remix",
                    "Restore your library on a new phone"
                ).forEach { benefit ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(32.dp).background(accentLavender.copy(alpha = 0.16f), com.slate.widgets.editor.ui.theme.SlateShape.card),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "✦", style = com.slate.widgets.editor.ui.theme.SlateType.bodyMedium, color = accentLavender)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = benefit, style = com.slate.widgets.editor.ui.theme.SlateType.bodyMedium, color = textSecondary)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                Spacer(modifier = Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .clickable { }
                        .background(accentLavender, com.slate.widgets.editor.ui.theme.SlateShape.pill)
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Sign in with Google", style = com.slate.widgets.editor.ui.theme.SlateType.labelLarge, color = onPrimary)
                }
            }
        }
    }
}

@Composable
fun VisualEditorScreen(
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(top = 24.dp),
                horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.SpaceBetween,
                verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
            ) {
                IconButtonButton(onClick = {}) {
                    Text(text = "<", style = com.slate.widgets.editor.ui.theme.SlateType.headlineLarge)
                }
                Column {
                    Text(text = "Untitled Widget", style = com.slate.widgets.editor.ui.theme.SlateType.headlineMedium)
                    Text(text = "Saved", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium, color = accentLime)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButtonButton(onClick = {}) { Text(text = "📌", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium) }
                    IconButtonButton(onClick = {}) { Text(text = "↗", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium) }
                    IconButtonButton(onClick = {}) { Text(text = "💾", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium) }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            com.slate.widgets.editor.ui.components.SizeSelectorRow(
                selected = "2×2",
                onSizeSelected = {},
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                com.slate.widgets.editor.ui.components.SegmentedPill(
                    items = listOf("Arrange", "Move", "Preview"),
                    selected = "Preview",
                    onSelectionChange = {},
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .border(1.dp, borderSubtle, com.slate.widgets.editor.ui.theme.SlateShape.pill)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "−", style = com.slate.widgets.editor.ui.theme.SlateType.labelLarge)
                        Text(text = "Fit", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium)
                        Text(text = "+", style = com.slate.widgets.editor.ui.theme.SlateType.labelLarge)
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            // Center canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(160.dp, 160.dp).background(surfaceSheet, com.slate.widgets.editor.ui.theme.SlateShape.widgetPreview),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Widget", style = com.slate.widgets.editor.ui.theme.SlateType.bodyMedium, color = textMuted)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "160 × 160 dp", style = com.slate.widgets.editor.ui.theme.SlateType.codeMedium, color = textMuted)
                Box(
                    modifier = Modifier
                        .border(1.dp, accentLavender.copy(alpha = 0.3f), com.slate.widgets.editor.ui.theme.SlateShape.pill)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Live preview · Tap buttons & animations", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium, color = accentLavender)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            // Bottom docked editor bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .background(surfaceSheet),
                contentAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.spacedBy(12.dp)) {
                    BottomBarItem(icon = "Presets", selected = false)
                    BottomBarItem(icon = "Layers", selected = false)
                    Box(
                        modifier = Modifier
                            .size(48.dp, 48.dp)
                            .background(accentLavender, com.slate.widgets.editor.ui.theme.SlateShape.pill),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "+ Add", style = com.slate.widgets.editor.ui.theme.SlateType.labelLarge, color = onPrimary)
                    }
                    BottomBarItem(icon = "Canvas", selected = false)
                    BottomBarItem(icon = "Code </>", selected = false)
                }
            }
        }
    }
}

@Composable
fun CodeEditorScreen(
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(top = 24.dp),
                horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.SpaceBetween,
                verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
            ) {
                IconButtonButton(onClick = {}) {
                    Text(text = "<", style = com.slate.widgets.editor.ui.theme.SlateType.headlineLarge)
                }
                Column {
                    Text(text = "Untitled Widget", style = com.slate.widgets.editor.ui.theme.SlateType.headlineMedium)
                    Text(text = "Saved", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium, color = accentLime)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButtonButton(onClick = {}) { Text(text = "📌", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium) }
                    IconButtonButton(onClick = {}) { Text(text = "↗", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium) }
                    IconButtonButton(onClick = {}) { Text(text = "💾", style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium) }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            // Upper pane live preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.45f)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(200.dp, 120.dp).background(surfaceSheet, com.slate.widgets.editor.ui.theme.SlateShape.card),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Live Preview", style = com.slate.widgets.editor.ui.theme.SlateType.bodyMedium, color = textMuted)
                }
            }
            // Split handle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(com.slate.widgets.editor.ui.theme.SlateDimens.splitHandleHeight)
                    .padding(horizontal = ((com.slate.widgets.editor.ui.theme.SlateDimens.splitHandleWidth - 4.dp) / 2))
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp, 4.dp)
                        .background(borderSubtle, com.slate.widgets.editor.ui.theme.SlateShape.card),
                    contentAlignment = Alignment.Center
                )
            }
            // Lower pane code
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(0.55f)
                    .background(codeSurface),
                contentAlignment = Alignment.TopStart
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.spacedBy(8.dp)
                    ) {
                        TabChip("HTML", selected = true)
                        TabChip("CSS", selected = false)
                        TabChip("JS", selected = false)
                        TabChip("+ Add", selected = false)
                        TabChip("Action", selected = false)
                        TabChip("Inputs", selected = false)
                        Text(text = "⋮", style = com.slate.widgets.editor.ui.theme.SlateType.bodyMedium, color = textMuted)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier.fillMaxSize().border(1.dp, borderSubtle, com.slate.widgets.editor.ui.theme.SlateShape.card),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Text(
                            text = "<main>\n  {{time}}\n</main>\n\n/* CSS */\nmain { ... }\n\n/* JS */\n// stateless",
                            style = com.slate.widgets.editor.ui.theme.SlateType.codeMedium,
                            color = textPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomBarItem(icon: String, selected: Boolean) {
    Box(
        modifier = Modifier.size(48.dp, 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = icon, style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium, color = if (selected) accentLavender else textSecondary)
    }
}

@Composable
private fun TabChip(text: String, selected: Boolean) {
    Box(
        modifier = Modifier
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .background(if (selected) accentLavender.copy(alpha = 0.16f) else Color.Transparent, com.slate.widgets.editor.ui.theme.SlateShape.pill),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = com.slate.widgets.editor.ui.theme.SlateType.labelMedium, color = if (selected) accentLavender else textSecondary)
    }
}

@Composable
private fun IconButtonButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(40.dp, 40.dp)
            .clickable { onClick() }
            .background(surfaceSheet, com.slate.widgets.editor.ui.theme.SlateShape.card),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "•",
            style = com.slate.widgets.editor.ui.theme.SlateType.headlineMedium,
            color = textSecondary
        )
    }
}
