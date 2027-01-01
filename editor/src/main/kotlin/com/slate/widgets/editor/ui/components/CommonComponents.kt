package com.slate.widgets.editor.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.slate.widgets.editor.ui.theme.SlateColors.*
import com.slate.widgets.editor.ui.theme.SlateDimens.*
import com.slate.widgets.editor.ui.theme.SlateShape.*
import com.slate.widgets.editor.ui.theme.SlateType.*

/** Segmented pill used for segmented controls, mode switchers, etc. */
@Composable
fun SegmentedPill(
    items: List<String>,
    selected: String,
    onSelectionChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(surfaceSheet, RoundedCornerShape(pill))
            .border(1.dp, borderSubtle, RoundedCornerShape(pill)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val weight = 1f / items.size
        items.forEach { item ->
            val isSelected = item == selected
            Box(
                modifier = Modifier
                    .weight(weight)
                    .height(32.dp)
                    .clickable { onSelectionChange(item) }
                    .background(
                        if (isSelected) accentLavender.copy(alpha = 0.16f) else Color.Transparent,
                        RoundedCornerShape(pill)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item,
                    style = labelLarge,
                    color = if (isSelected) accentLavender else textSecondary
                )
            }
        }
    }
}

/** Filter chip row for category filtering. */
@Composable
fun FilterChipRow(
    items: List<String>,
    selected: String,
    onSelectionChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            val isSelected = item == selected
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .clickable { onSelectionChange(item) }
                    .background(
                        if (isSelected) accentLavender else surfaceSheet,
                        RoundedCornerShape(pill)
                    )
                    .border(
                        if (isSelected) 0.dp else 1.dp,
                        borderSubtle,
                        RoundedCornerShape(pill)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item,
                    style = labelMedium,
                    color = if (isSelected) onPrimary else textSecondary
                )
            }
        }
    }
}

/** Motion badge — lime-outlined chip for animated widgets. */
@Composable
fun MotionBadge(modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .border(1.dp, accentLime, RoundedCornerShape(pill))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Motion", style = labelMedium, color = accentLime)
    }
}

/** Inline diff card showing +/- changes. */
@Composable
fun InlineDiffCard(
    removals: List<String>,
    additions: List<String>,
    modifier: Modifier = Modifier
) {
    SlateCard(
        modifier = modifier,
        content = {
            Column {
                if (removals.isNotEmpty()) {
                    Row(verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically) {
                        Text(text = "-", style = codeMedium, color = error)
                        Text(text = removals.joinToString("\n"), style = codeMedium, color = error)
                    }
                }
                if (additions.isNotEmpty()) {
                    Row(verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically) {
                        Text(text = "+", style = codeMedium, color = success)
                        Text(text = additions.joinToString("\n"), style = codeMedium, color = success)
                    }
                }
            }
        }
    )
}
