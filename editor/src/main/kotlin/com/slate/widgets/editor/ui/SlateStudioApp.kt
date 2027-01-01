package com.slate.widgets.editor.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.slate.widgets.editor.ui.components.SlateBottomBar
import com.slate.widgets.editor.ui.onboarding.OnboardingFlow
import com.slate.widgets.editor.ui.screens.*
import com.slate.widgets.editor.ui.sheets.*
import com.slate.widgets.editor.ui.theme.SlateColors.*
import com.slate.widgets.editor.ui.theme.SlateType.*
import com.slate.widgets.editor.ui.theme.SlateTheme

class SlateStudioActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SlateStudioApp()
        }
    }
}

@Composable
fun SlateStudioApp() {
    SlateTheme(darkTheme = true) {
        var onboardingComplete by remember { mutableStateOf(false) }
        var selectedTab by remember { mutableStateOf("Home") }
        var showNewWidgetSheet by remember { mutableStateOf(false) }
        var showSendToAiSheet by remember { mutableStateOf(false) }
        var showPresetPickerSheet by remember { mutableStateOf(false) }
        var showCodeReferenceSheet by remember { mutableStateOf(false) }

        if (!onboardingComplete) {
            OnboardingFlow(onFinished = { onboardingComplete = true })
        } else {
            Box(Modifier.fillMaxSize()) {
                when (selectedTab) {
                    "Home" -> HomeScreen(
                        onCreateWidget = { showNewWidgetSheet = true },
                        modifier = Modifier.fillMaxSize()
                    )
                    "Explore" -> ExploreScreen(modifier = Modifier.fillMaxSize())
                    "Create" -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Create — open New Widget sheet", style = bodyMedium, color = textSecondary)
                    }
                    "Collections" -> CollectionsScreen(
                        onCreateCollection = {},
                        modifier = Modifier.fillMaxSize()
                    )
                    "Profile" -> ProfileScreen(modifier = Modifier.fillMaxSize())
                }

                // Slate Bottom Bar (hidden on full-screen destinations)
                SlateBottomBar(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                // Sheets
                if (showNewWidgetSheet) {
                    NewWidgetSheet(
                        onDescribe = { showNewWidgetSheet = false; showSendToAiSheet = true },
                        onCodeEditor = { showNewWidgetSheet = false },
                        onVisualBlocks = { showNewWidgetSheet = false },
                        onImportSlate = { showNewWidgetSheet = false },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
                if (showSendToAiSheet) {
                    SendToAiSheet(
                        userPrompt = "Create a minimal battery widget with a ring and percentage text",
                        onCopyPrompt = { },
                        onAilaunched = { ai -> showSendToAiSheet = false },
                        onImportSlate = { showSendToAiSheet = false },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
                if (showPresetPickerSheet) {
                    PresetPickerSheet(
                        onPresetSelected = { showPresetPickerSheet = false },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
                if (showCodeReferenceSheet) {
                    CodeReferenceSheet(
                        onInsert = { },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}
