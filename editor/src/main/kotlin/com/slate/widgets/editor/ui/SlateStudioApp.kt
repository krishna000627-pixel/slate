package com.slate.widgets.editor.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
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

class SlateStudioActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SlateStudioApp() }
    }
}

@Composable
fun SlateStudioApp() {
    SlateTheme(darkTheme = true) {
        var onboardingDone by remember { mutableStateOf(false) }
        var tab by remember { mutableStateOf("Home") }
        var showNewWidget by remember { mutableStateOf(false) }
        var showSendToAi by remember { mutableStateOf(false) }
        var showPresetPicker by remember { mutableStateOf(false) }
        var showCodeRef by remember { mutableStateOf(false) }
        var fullScreen by remember { mutableStateOf("") }

        Box(Modifier.fillMaxSize().background(SlateColors.bgCanvas)) {
            if (!onboardingDone) {
                SlateOnboarding(onFinished = { onboardingDone = true })
            } else if (fullScreen.isNotEmpty()) {
                FullScreenDestination(
                    destination = fullScreen,
                    onBack = { fullScreen = "" },
                    onEditorAction = { showPresetPicker = true },
                    onCodeRef = { showCodeRef = true }
                )
            } else {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f)) {
                        when (tab) {
                            "Home" -> HomeScreen(
                                onDescribe = { showSendToAi = true },
                                onStarter = { fullScreen = "WidgetDetail" }
                            )
                            "Explore" -> ExploreScreen(onOpen = { fullScreen = "WidgetDetail" })
                            "Collections" -> CollectionsScreen(onOpen = { fullScreen = "CollectionDetail" })
                            "Profile" -> ProfileScreen()
                            else -> Unit
                        }
                    }
                    SlateBottomBar(tab) { selected ->
                        if (selected == "Create") showNewWidget = true else tab = selected
                    }
                }
            }

            if (showNewWidget) {
                NewWidgetSheet(
                    onDescribe = { showNewWidget = false; showSendToAi = true },
                    onCode = { showNewWidget = false; fullScreen = "CodeEditor" },
                    onBlocks = { showNewWidget = false; fullScreen = "VisualEditor" }
                ) { showNewWidget = false }
            }
            if (showSendToAi) {
                SendToAiSheet(onCopy = {}, onImport = { showSendToAi = false }) { showSendToAi = false }
            }
            if (showPresetPicker) {
                PresetPickerSheet(onSelect = { showPresetPicker = false }) { showPresetPicker = false }
            }
            if (showCodeRef) {
                CodeReferenceSheet(onInsert = {}) { showCodeRef = false }
            }
        }
    }
}

@Composable
private fun SlateBottomBar(selected: String, onSelect: (String) -> Unit) {
    val items = listOf(
        "Home" to Icons.Default.Home,
        "Explore" to Icons.Default.Search,
        "Create" to Icons.Default.Add,
        "Collections" to Icons.Default.GridView,
        "Profile" to Icons.Default.Person
    )
    Row(
        Modifier
            .fillMaxWidth()
            .background(SlateColors.surfaceSheet)
            .border(topWidth = 1.dp, color = SlateColors.borderSubtle),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (label, icon) ->
            val active = label == selected
            Box(
                Modifier
                    .weight(1f)
                    .clickable { onSelect(label) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .background(
                            if (active) SlateColors.accentLavender.copy(alpha = 0.16f) else androidx.compose.ui.graphics.Color.Transparent,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = label, tint = if (active) SlateColors.accentLavender else SlateColors.textSecondary)
                }
            }
        }
    }
}
