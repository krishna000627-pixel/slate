package com.slate.widgets.editor.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slate.widgets.editor.ui.theme.SlateCard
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
