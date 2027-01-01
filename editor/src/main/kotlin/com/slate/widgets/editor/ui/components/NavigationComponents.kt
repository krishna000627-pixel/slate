package com.slate.widgets.editor.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Brush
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
import com.slate.widgets.editor.ui.theme.SlateShape.card
import com.slate.widgets.editor.ui.theme.SlateShape.collectionCard
import com.slate.widgets.editor.ui.theme.SlateShape.modal
import com.slate.widgets.editor.ui.theme.SlateShape.pill
import com.slate.widgets.editor.ui.theme.SlateShape.widgetPreview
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
        "Collections" to androidx.compose.material.icons.Icons.Default.GridView,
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
