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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.slate.widgets.editor.ui.theme.*

@Composable
fun SlateOnboarding(onFinished: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val total = 6

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Slate", style = SlateType.headlineLarge, color = SlateColors.accentLavender)
            Text("Skip", style = SlateType.labelLarge, color = SlateColors.textSecondary,
                modifier = Modifier.clickable { onFinished() })
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            (0 until total).forEach { i ->
                Box(
                    Modifier.weight(1f).height(4.dp).background(
                        if (i <= page) SlateColors.accentLavender else SlateColors.borderSubtle
                    )
                )
            }
        }
        Spacer(Modifier.height(24.dp))

        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            when (page) {
                0 -> OnboardPage("Browse.", "Find one you love.", "Discover, remix, and place AI-powered widgets on your home screen.", "Get started")
                1 -> OnboardPage("Build widgets with", "any AI", "Ask any AI, share the .slate file, add to Home Screen.", "Continue")
                2 -> OnboardPage("Four ways to", "create", "Make, Visual Blocks, Code IDE, or Ask AI — all synced.", "Continue")
                3 -> OnboardPage("What do you like", "on your home screen?", "Pick interests to tailor your Explore feed and permissions.", "Explore Widgets")
                4 -> OnboardPage("Units and", "Region", "3:06pm · 27°C · 6.1 km · week starts Mon", "Continue")
                5 -> OnboardPage("Allow only what", "your picks need", "Every widget works either way. Access just swaps sample data for yours.", "Continue")
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            (0 until total).forEach { i ->
                Box(
                    Modifier.padding(horizontal = 4.dp).size(8.dp)
                        .background(if (i == page) SlateColors.accentLavender else SlateColors.borderSubtle, CircleShape)
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        SlatePill(
            text = if (page == total - 1) "Continue" else "Continue",
            filled = true,
            onClick = { if (page < total - 1) page++ else onFinished() },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun OnboardPage(line1: String, line2: String, sub: String, cta: String) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(140.dp).background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(SlateColors.accentLavender, SlateColors.accentSky)
                ),
                RoundedCornerShape(SlateDimens.cardRadius)
            ),
            contentAlignment = Alignment.Center
        ) {
            Text("S", style = SlateType.headlineLarge, color = SlateColors.onPrimary)
        }
        Spacer(Modifier.height(28.dp))
        Text(line1, style = SlateType.headlineLarge)
        Text(line2, style = SlateType.headlineLarge, color = SlateColors.accentLavender)
        Spacer(Modifier.height(12.dp))
        Text(sub, style = SlateType.bodyMedium, color = SlateColors.textSecondary)
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier.border(1.dp, SlateColors.accentLime, RoundedCornerShape(SlateDimens.pillRadius))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text("Free · 1 tap", style = SlateType.labelMedium, color = SlateColors.accentLime)
        }
    }
}
