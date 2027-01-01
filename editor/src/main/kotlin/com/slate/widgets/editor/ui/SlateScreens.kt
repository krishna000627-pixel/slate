package com.slate.widgets.editor.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.slate.widgets.editor.ui.theme.*

@Composable
fun HomeScreen(onDescribe: () -> Unit, onStarter: () -> Unit) {
    var prompt by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SlateHeader("Slate", right = {
            SlatePill("0 drafts") {}
        })
        Box(
            Modifier.fillMaxWidth().background(SlateColors.surfaceSheet, RoundedCornerShape(SlateDimens.pillRadius))
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text("● 0 live   ·   battery <0.1% today", style = SlateType.labelMedium, color = SlateColors.textSecondary)
        }
        Spacer(Modifier.height(20.dp))

        SlateCard {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("✎  Describe a widget", style = SlateType.labelLarge, color = SlateColors.accentLavender)
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier.fillMaxWidth().background(SlateColors.surfaceSheet, RoundedCornerShape(SlateDimens.cardRadius))
                        .padding(14.dp)
                ) {
                    Text(if (prompt.isEmpty()) "Weather & fitness. Calm and rounded." else prompt, style = SlateType.bodyLarge)
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Free with your own AI or any model ›", style = SlateType.labelMedium,
                        color = SlateColors.accentLavender, modifier = Modifier.clickable { onDescribe() })
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier.size(40.dp).background(SlateColors.accentLavender, CircleShape)
                            .clickable { onDescribe() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("→", style = SlateType.headlineMedium, color = SlateColors.onPrimary)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("POPULAR STARTERS", style = SlateType.labelLarge, color = SlateColors.accentLavender)
        Spacer(Modifier.height(12.dp))
        listOf("Clock", "Battery Ring", "Weather + AQI", "Now Playing", "Habit Counter", "Daily Checklist")
            .forEach { name ->
                SlateCard(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onStarter() }) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        WidgetPreviewBox(name, Modifier.size(56.dp, 40.dp))
                        Spacer(Modifier.size(12.dp))
                        Column {
                            Text(name, style = SlateType.bodyLarge)
                            Text("Offline starter", style = SlateType.labelMedium, color = SlateColors.textMuted)
                        }
                    }
                }
            }
    }
}

@Composable
fun ExploreScreen(onOpen: () -> Unit) {
    var segment by remember { mutableStateOf("Featured") }
    var category by remember { mutableStateOf("All") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SlateHeader("Explore")
        SegmentedPill(listOf("Featured", "New", "Following"), segment) { segment = it }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Battery", "Calendar", "Weather", "Media", "Health", "Games").forEach { cat ->
                SlatePill(cat, filled = cat == category, onClick = { category = cat },
                    modifier = Modifier.padding(end = 4.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        (1..4).forEach { i ->
            SlateCard(Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onOpen() }) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    WidgetPreviewBox("Widget $i", Modifier.fillMaxWidth().height(110.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Widget $i  ·  @slate", style = SlateType.bodyMedium, color = SlateColors.textSecondary)
                }
            }
        }
    }
}

@Composable
fun CollectionsScreen(onOpen: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SlateHeader("Collections", right = { SlatePill("+") {} })
        listOf("Almost Nothing", "Material You", "Slate Originals", "Mini Games", "Interactive Widgets", "Focus & Timers")
            .forEach { name ->
                SlateCard(Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onOpen() }) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        WidgetPreviewBox("S", Modifier.size(72.dp, 72.dp))
                        Spacer(Modifier.size(12.dp))
                        Column {
                            Text(name, style = SlateType.bodyLarge)
                            Text("17 widgets · Public", style = SlateType.labelMedium, color = SlateColors.textMuted)
                        }
                    }
                }
            }
    }
}

@Composable
fun ProfileScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SlateHeader("Account", right = { SlatePill("⚙") {} })
        Spacer(Modifier.height(40.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(84.dp).background(SlateColors.surfaceSheet, RoundedCornerShape(SlateDimens.cardRadius)),
                contentAlignment = Alignment.Center) {
                Text("S", style = SlateType.headlineLarge)
            }
            Spacer(Modifier.height(16.dp))
            Text("Login", style = SlateType.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text("Local-first usage works offline without signing in.", style = SlateType.bodyMedium, color = SlateColors.textSecondary)
            Spacer(Modifier.height(24.dp))
            listOf(
                "Publish and share by link or QR",
                "Get credit for every remix",
                "Restore your library on a new phone"
            ).forEach { benefit ->
                Text("✦  $benefit", style = SlateType.bodyMedium, color = SlateColors.textSecondary,
                    modifier = Modifier.padding(vertical = 6.dp))
            }
            Spacer(Modifier.height(24.dp))
            SlatePill("Sign in with Google", filled = true, onClick = {}, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun FullScreenDestination(
    destination: String,
    onBack: () -> Unit,
    onEditorAction: () -> Unit,
    onCodeRef: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(SlateColors.bgCanvas)) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SlatePill("< Back", onClick = onBack)
            Text(destination, style = SlateType.headlineMedium)
            SlatePill("⋮") { onCodeRef() }
        }
        Box(Modifier.weight(1f).padding(16.dp), contentAlignment = Alignment.Center) {
            when (destination) {
                "VisualEditor", "CodeEditor" -> WidgetPreviewBox("Live preview", Modifier.fillMaxWidth().height(220.dp))
                "CollectionDetail" -> WidgetPreviewBox("Collection Banner", Modifier.fillMaxWidth().height(260.dp))
                else -> WidgetPreviewBox("Widget Showcase", Modifier.fillMaxWidth().height(260.dp))
            }
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (destination == "WidgetDetail") {
                SlatePill("Remix", onClick = onEditorAction, modifier = Modifier.weight(0.3f))
                SlatePill("+ Add to Home", filled = true, onClick = onBack, modifier = Modifier.weight(0.7f))
            } else {
                SlatePill("Presets", onClick = onEditorAction, modifier = Modifier.weight(1f))
                SlatePill("Code </>", onClick = onCodeRef, modifier = Modifier.weight(1f))
            }
        }
    }
}
