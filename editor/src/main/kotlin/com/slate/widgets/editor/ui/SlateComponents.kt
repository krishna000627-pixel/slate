package com.slate.widgets.editor.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.slate.widgets.editor.ui.theme.*

@Composable
fun SlatePill(text: String, modifier: Modifier = Modifier, filled: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier
            .clickable { onClick() }
            .background(
                if (filled) SlateColors.accentLavender else SlateColors.surfaceSheet,
                RoundedCornerShape(SlateDimens.pillRadius)
            )
            .then(
                if (filled) Modifier else Modifier.border(1.dp, SlateColors.borderSubtle, RoundedCornerShape(SlateDimens.pillRadius))
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = SlateType.labelLarge, color = if (filled) SlateColors.onPrimary else SlateColors.textSecondary)
    }
}

@Composable
fun SegmentedPill(items: List<String>, selected: String, modifier: Modifier = Modifier, onSelect: (String) -> Unit) {
    Row(
        modifier
            .background(SlateColors.surfaceSheet, RoundedCornerShape(SlateDimens.pillRadius))
            .border(1.dp, SlateColors.borderSubtle, RoundedCornerShape(SlateDimens.pillRadius))
            .padding(4.dp)
    ) {
        items.forEach { item ->
            val active = item == selected
            Box(
                Modifier
                    .weight(1f)
                    .clickable { onSelect(item) }
                    .background(
                        if (active) SlateColors.accentLavender.copy(alpha = 0.16f) else androidx.compose.ui.graphics.Color.Transparent,
                        RoundedCornerShape(SlateDimens.pillRadius)
                    )
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(item, style = SlateType.labelLarge, color = if (active) SlateColors.accentLavender else SlateColors.textSecondary)
            }
        }
    }
}

@Composable
fun MotionBadge() {
    Box(
        Modifier
            .border(1.dp, SlateColors.accentLime, RoundedCornerShape(SlateDimens.pillRadius))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text("Motion", style = SlateType.labelMedium, color = SlateColors.accentLime)
    }
}

@Composable
fun SlateHeader(title: String, right: @Composable () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = SlateType.headlineLarge)
        right()
    }
}

@Composable
fun WidgetPreviewBox(title: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .background(SlateColors.surfaceSheet, RoundedCornerShape(SlateDimens.previewRadius))
            .border(1.dp, SlateColors.borderSubtle, RoundedCornerShape(SlateDimens.previewRadius)),
        contentAlignment = Alignment.Center
    ) {
        Text(title, style = SlateType.headlineMedium, color = SlateColors.accentLavender)
    }
}
