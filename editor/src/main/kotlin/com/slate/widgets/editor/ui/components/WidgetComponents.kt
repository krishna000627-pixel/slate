package com.slate.widgets.editor.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.IconButton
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

/** Widget showcase card — rich preview card used in carousels and feeds. */
@Composable
fun WidgetShowcaseCard(
    title: String,
    subtitle: String,
    preview: @Composable () -> Unit,
    onClick: () -> Unit,
    pinned: Boolean = false,
    motion: Boolean = false,
    modifier: Modifier = Modifier
) {
    SlateCard(
        modifier = modifier
            .clickable { onClick() }
            .size(160.dp, 200.dp),
        content = {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                preview()
                if (motion) {
                    MotionBadge(
                        modifier = Modifier.align(Alignment.TopStart)
                            .padding(8.dp)
                    )
                }
                if (pinned) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(accentLavender, CircleShape)
                            .size(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "P", style = labelMedium, color = onPrimary)
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .align(Alignment.BottomCenter)
            ) {
                Text(text = title, style = bodyLarge, maxLines = 1)
                Text(text = subtitle, style = labelMedium, color = textMuted, maxLines = 1)
            }
        }
    )
}

/** Collection collage card — fanned stack of 3 tilted mini previews. */
@Composable
fun CollectionCollageCard(
    title: String,
    subtitle: String,
    previews: List<@Composable () -> Unit>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SlateCard(
        modifier = modifier
            .clickable { onClick() }
            .size(160.dp, 200.dp),
        content = {
            Box(modifier = Modifier.fillMaxSize()) {
                previews.forEachIndexed { index, preview ->
                    val angle = when (index) { 0 -> -4f; 1 -> 2f; else -> 0f }
                    Box(
                        modifier = Modifier
                            .size(110.dp, 110.dp)
                            .rotate(angle)
                            .align(
                                when (index) {
                                    0 -> Alignment.TopStart
                                    1 -> Alignment.Center
                                    else -> Alignment.TopEnd
                                }
                            )
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        preview()
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .align(Alignment.BottomCenter)
            ) {
                Text(text = title, style = bodyLarge, maxLines = 1)
                Text(text = subtitle, style = labelMedium, color = textMuted, maxLines = 1)
            }
        }
    )
}

/** Collection banner header — full-bleed hero with fanned 3 widgets over gradient backdrop. */
@Composable
fun CollectionBannerHeader(
    title: String,
    subtitle: String,
    backdropColor: Color = meshIndigo,
    heroPreviews: List<@Composable () -> Unit> = emptyList(),
    onBack: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bannerHeight)
                .background(backdropColor)
        ) {
            // Fanned stack of hero widgets
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                heroPreviews.forEachIndexed { index, preview ->
                    val angle = when (index) { 0 -> -4f; 1 -> 2f; else -> 0f }
                    Box(
                        modifier = Modifier
                            .size(120.dp, 120.dp)
                            .rotate(angle)
                            .align(Alignment.Center),
                        contentAlignment = Alignment.Center
                    ) {
                        preview()
                    }
                }
            }
            // Bottom scrim fading into bgCanvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                bgCanvas.copy(alpha = 0f),
                                bgCanvas.copy(alpha = 0.95f)
                            ),
                            start = Alignment.TopCenter,
                            end = Alignment.BottomCenter
                        )
                    )
                    .height(120.dp)
            )
        }
        // Transparent top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .padding(top = 24.dp)
                .zIndex(1f),
            horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = textPrimary
                )
            }
            IconButton(onClick = onShare) {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Share,
                    contentDescription = "Share",
                    tint = textPrimary
                )
            }
        }
        // Bottom-left overlay: title + creator
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.BottomStart)
                .padding(bottom = 40.dp)
                .zIndex(1f)
        ) {
            Text(text = title, style = headlineLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(32.dp).background(surfaceSheet, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "S", style = labelMedium, color = textPrimary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = "Made by", style = labelMedium, color = textMuted)
                    Text(text = "Slate Team @slate", style = bodyMedium, color = textPrimary)
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
                Text(text = "›", style = bodyLarge, color = accentLavender)
            }
        }
    }
}

/** Widget info card — dark rounded card explaining widget behavior. */
@Composable
fun WidgetInfoCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    SlateCard(
        modifier = modifier,
        content = {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(text = title, style = labelLarge, color = accentLavender)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = description, style = bodyMedium, color = textSecondary)
            }
        }
    )
}
