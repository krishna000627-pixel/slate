package com.slate.widgets.editor.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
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
