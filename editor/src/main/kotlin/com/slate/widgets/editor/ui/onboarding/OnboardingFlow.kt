package com.slate.widgets.editor.ui.onboarding
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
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
import com.slate.widgets.editor.ui.components.SlateBottomBar
import com.slate.widgets.editor.ui.components.SizeSelectorRow
import com.slate.widgets.editor.ui.theme.MeshBackdrop
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
import com.slate.widgets.editor.ui.theme.SlateDimens.avatarLarge
import com.slate.widgets.editor.ui.theme.SlateDimens.bannerHeight
import com.slate.widgets.editor.ui.theme.SlateDimens.cardShape
import com.slate.widgets.editor.ui.theme.SlateDimens.collectionCardShape
import com.slate.widgets.editor.ui.theme.SlateDimens.modalShape
import com.slate.widgets.editor.ui.theme.SlateDimens.pillShape
import com.slate.widgets.editor.ui.theme.SlateDimens.splitHandleHeight
import com.slate.widgets.editor.ui.theme.SlateDimens.splitHandleWidth
import com.slate.widgets.editor.ui.theme.SlateDimens.touchTargetMin
import com.slate.widgets.editor.ui.theme.SlateDimens.widgetPreviewShape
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
fun OnboardingFlow(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var page by remember { mutableIntStateOf(0) }
    val totalPages = 6

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = androidx.compose.foundation.layout.VerticalArrangement.spacedBy(16.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.SpaceBetween,
                verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
            ) {
                Text(text = "Slate", style = headlineLarge, color = accentLavender)
                Button(onClick = { onFinished() }) {
                    Text(text = "Skip", style = labelLarge)
                }
            }

            // Progress track
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.spacedBy(4.dp)
            ) {
                (0 until totalPages).forEach { i ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .background(
                                if (i <= page) accentLavender else borderSubtle
                            )
                    }
                }
            }

            // Page content
            when (page) {
                0 -> WelcomeHeroPage(onNext = { page = 1 })
                1 -> AiFlowStep(onNext = { page = 2 })
                2 -> FourWaysTourStep(onNext = { page = 3 })
                3 -> InterestsStep(onNext = { page = 4 })
                4 -> UnitsRegionStep(onNext = { page = 5 })
                5 -> SmartPermissionsStep(onNext = { onFinished() })
            }

            Spacer(modifier = Modifier.weight(1f))

            // Pager dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                (0 until totalPages).forEach { i ->
                    Box(
                        modifier = Modifier
                            .size(8.dp, 8.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(if (i == page) accentLavender else borderSubtle)
                    )
                }
            }

            // Bottom CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
            ) {
                PillButton(text = "Continue", onClick = {
                    if (page < totalPages - 1) page = page + 1 else onFinished()
                }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun WelcomeHeroPage(onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(Brush.linearGradient(colors = listOf(accentLavender, accentSky)), com.slate.widgets.editor.ui.theme.SlateShape.card)
        ) {
            Text(text = "S", style = headlineMedium, color = onPrimary)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Browse.", style = headlineLarge)
        Text(text = "Find one you love.", style = headlineLarge.copy(color = accentLavender))
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "Discover, remix, and place AI-powered widgets on your home screen.", style = bodyMedium, color = textSecondary)
        Spacer(modifier = Modifier.height(24.dp))
        PillButton(text = "Get started", onClick = onNext, modifier = Modifier.width(200.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onNext) {
            Text(text = "I already have an account", style = labelLarge)
        }
    }
}

@Composable
private fun AiFlowStep(onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Build widgets with", style = headlineLarge)
        Text(text = "any AI", style = headlineLarge.copy(color = accentLavender))
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .border(1.dp, accentLime, SlateShape.pill)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Free · 1 tap", style = labelMedium, color = accentLime)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "1 Ask any AI   2 Share the .slate file   3 Add to Home Screen", style = bodyMedium, color = textSecondary)
        Spacer(modifier = Modifier.height(24.dp))
        PillButton(text = "Continue", onClick = onNext, modifier = Modifier.width(200.dp))
    }
}

@Composable
private fun FourWaysTourStep(onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Four ways to create", style = headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))
        SegmentedPill(
            items = listOf("Make", "Blocks", "Code", "Ask AI"),
            selected = "Make",
            onSelectionChange = {},
            modifier = Modifier.width(260.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier.size(140.dp, 140.dp).background(surfaceSheet, SlateShape.card),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "✨", style = headlineMedium)
        }
        Spacer(modifier = Modifier.height(16.dp))
        PillButton(text = "Continue", onClick = onNext, modifier = Modifier.width(200.dp))
    }
}

@Composable
private fun InterestsStep(onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "What do you like on your home screen?", style = headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "5 PICKED", style = labelLarge, color = accentLavender)
        Spacer(modifier = Modifier.height(24.dp))
        PillButton(text = "Explore Widgets", onClick = onNext, modifier = Modifier.width(260.dp))
    }
}

@Composable
private fun UnitsRegionStep(onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .border(1.dp, borderSubtle, SlateShape.pill)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "3:06pm · 27°C · 6.1 km · week starts Mon", style = codeMedium, color = textPrimary)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Temperature", style = labelLarge)
        SegmentedPill(
            items = listOf("°C", "°F"),
            selected = "°C",
            onSelectionChange = {},
            modifier = Modifier.width(140.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        PillButton(text = "Continue", onClick = onNext, modifier = Modifier.width(200.dp))
    }
}

@Composable
private fun SmartPermissionsStep(onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Allow only what your picks need", style = headlineLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Every widget works either way. Access just swaps sample data for yours.", style = bodyMedium, color = textSecondary)
        Spacer(modifier = Modifier.height(24.dp))
        PillButton(text = "Continue", onClick = onNext, modifier = Modifier.width(260.dp))
    }
}

@Composable
private fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clickable { onClick() }
            .background(accentLavender, RoundedCornerShape(999.dp))
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = labelLarge, color = onPrimary)
    }
}
