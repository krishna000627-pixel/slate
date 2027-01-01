package com.slate.widgets.editor.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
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

/** 5-tab bottom navigation bar. Active tab icon inside soft lavender pill alpha=0.16f. */
@Composable
fun SlateBottomBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Home", "Explore", "Create", "Collections", "Profile")
    val icons = mapOf(
        "Home" to androidx.compose.material.icons.Icons.Default.Home,
        "Explore" to androidx.compose.material.icons.Icons.Default.Search,
        "Create" to androidx.compose.material.icons.Icons.Default.Add,
        "Collections" to androidx.compose.material.icons.Icons.Default.Collection,
        "Profile" to androidx.compose.material.icons.Icons.Default.Person
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(surfaceSheet)
            .border(topWidth = 1.dp, color = borderSubtle),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { tab ->
            val isSelected = tab == selectedTab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onTabSelected(tab) }
                    .size(48.dp, 48.dp)
                    .background(
                        if (isSelected) accentLavender.copy(alpha = 0.16f) else Color.Transparent,
                        RoundedCornerShape(pill)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icons[tab]!!,
                    contentDescription = null,
                    tint = if (isSelected) accentLavender else textSecondary
                )
            }
        }
    }
}

/** Mode toggle pill — Grid | Code switcher. */
@Composable
fun ModeTogglePill(
    selected: String,
    onSelectionChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    SegmentedPill(
        items = listOf("Grid", "</> Code"),
        selected = selected,
        onSelectionChange = onSelectionChange,
        modifier = modifier
    )
}

/** Size selector row — 2x2, 4x2, 4x4 pills. */
@Composable
fun SizeSelectorRow(
    selected: String,
    onSizeSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    SegmentedPill(
        items = listOf("2×2", "4×2", "4×4"),
        selected = selected,
        onSelectionChange = onSizeSelected,
        modifier = modifier
    )
}
