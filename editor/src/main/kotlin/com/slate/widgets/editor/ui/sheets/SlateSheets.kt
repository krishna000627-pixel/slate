package com.slate.widgets.editor.ui.sheets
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

/** New Widget Sheet — 3 stacked tinted cards: Describe it / Code Editor / Visual Blocks. */
@Composable
fun NewWidgetSheet(
    onDescribe: () -> Unit,
    onCodeEditor: () -> Unit,
    onVisualBlocks: () -> Unit,
    onImportSlate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(surfaceSheet, RoundedCornerShape(modal))
            .padding(24.dp, 16.dp, 24.dp, 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "New Widget", style = headlineLarge)
            Text(text = "×", style = labelLarge, color = textMuted)
        }
        Spacer(modifier = Modifier.height(20.dp))

        // 3 stacked tinted cards
        NewWidgetCard(
            title = "Describe it",
            subtitle = "Natural language AI builder",
            accent = accentLavender,
            onClick = onDescribe
        )
        Spacer(modifier = Modifier.height(12.dp))
        NewWidgetCard(
            title = "Code Editor",
            subtitle = "HTML / CSS / JS IDE",
            accent = accentLime,
            onClick = onCodeEditor
        )
        Spacer(modifier = Modifier.height(12.dp))
        NewWidgetCard(
            title = "Visual Blocks",
            subtitle = "Drag-and-drop no-code canvas",
            accent = accentSky,
            onClick = onVisualBlocks
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Footer row: Starters | Scan QR | Import .slate
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.spacedBy(12.dp)
        ) {
            FooterChip("Starters", onImportSlate)
            FooterChip("Scan QR", onImportSlate)
            FooterChip("Import .slate", onImportSlate)
        }
    }
}

@Composable
private fun NewWidgetCard(
    title: String,
    subtitle: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(surfaceCard, RoundedCornerShape(card))
            .border(1.dp, borderSubtle, RoundedCornerShape(card))
            .padding(16.dp),
        contentAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp, 40.dp).background(accent.copy(alpha = 0.16f), RoundedCornerShape(pill)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "✦", style = bodyLarge, color = accent)
            }
            Column {
                Text(text = title, style = bodyLarge, color = textPrimary)
                Text(text = subtitle, style = labelMedium, color = textSecondary)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(text = "›", style = bodyLarge, color = accent)
        }
    }
}

@Composable
private fun FooterChip(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clickable { onClick() }
            .background(surfaceCard, RoundedCornerShape(pill))
            .border(1.dp, borderSubtle, RoundedCornerShape(pill))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = labelMedium, color = textSecondary)
    }
}

/** Send to your AI Sheet — FREE pill, READY PROMPT box, AI launcher cards. */
@Composable
fun SendToAiSheet(
    userPrompt: String,
    onCopyPrompt: () -> Unit,
    onAilaunched: (String) -> Unit,
    onImportSlate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(surfaceSheet, RoundedCornerShape(modal))
            .padding(24.dp, 16.dp, 24.dp, 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Send to your AI", style = headlineLarge)
            Text(text = "×", style = labelLarge, color = textMuted)
        }
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .border(1.dp, accentLime, RoundedCornerShape(pill))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "FREE", style = labelLarge, color = accentLime)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(codeSurface, RoundedCornerShape(card))
                .padding(16.dp),
            contentAlignment = Alignment.TopStart
        ) {
            Text(text = "READY PROMPT", style = labelMedium, color = accentLime)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "slate-ai-spec.txt + .slate instructions + user prompt + size", style = codeMedium, color = textSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = userPrompt, style = bodyMedium, color = textPrimary)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .clickable { onCopyPrompt() }
                .background(accentLavender, RoundedCornerShape(pill))
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Copy prompt for any AI", style = labelLarge, color = onPrimary)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Choose an AI", style = labelLarge, color = textSecondary)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.spacedBy(8.dp)
        ) {
            listOf("Claude", "ChatGPT", "Gemini", "Any/Local").forEach { ai ->
                AICard(ai, onClick = { onAilaunched(ai) })
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Got the .slate or .zip file back? Import / Paste →", style = labelMedium, color = textMuted)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .clickable { onImportSlate() }
                .background(surfaceCard, RoundedCornerShape(pill))
                .border(1.dp, borderSubtle, RoundedCornerShape(pill))
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Import .slate", style = labelMedium, color = textPrimary)
        }
    }
}

@Composable
private fun AICard(name: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clickable { onClick() }
            .background(surfaceCard, RoundedCornerShape(card))
            .border(1.dp, borderSubtle, RoundedCornerShape(card))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = name, style = bodyMedium, color = textPrimary)
    }
}

/** Preset Picker Sheet — 2-column grid of mini-preview cards. */
@Composable
fun PresetPickerSheet(
    onPresetSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(surfaceSheet, RoundedCornerShape(modal))
            .padding(24.dp, 16.dp, 24.dp, 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Start from a Preset", style = headlineLarge)
            Text(text = "×", style = labelLarge, color = textMuted)
        }
        Spacer(modifier = Modifier.height(20.dp))

        val presets = listOf(
            "Weather Glass Card" to "Weather",
            "Earbuds L·R·Case" to "Battery",
            "Wavy Media Player" to "Media",
            "Focus Timer" to "Timer",
            "Habit Streak" to "Health",
            "Calendar Agenda" to "Calendar"
        )

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            presets.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.spacedBy(12.dp)
                ) {
                    row.forEach { (name, category) ->
                        PresetCard(name, category, onClick = { onPresetSelected(name) })
                    }
                    // Fill empty slot if odd count
                    if (row.size == 1) {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun PresetCard(
    name: String,
    category: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(0.5f)
            .clickable { onClick() }
            .background(surfaceCard, RoundedCornerShape(card))
            .border(1.dp, borderSubtle, RoundedCornerShape(card))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp, 40.dp).background(accentLavender.copy(alpha = 0.16f), RoundedCornerShape(pill)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "✦", style = bodyLarge, color = accentLavender)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = name, style = bodyMedium, color = textPrimary, maxLines = 1)
            Text(text = category, style = labelMedium, color = textSecondary)
        }
    }
}

/** Slate Code Quick-Reference Sheet — 4 cards with insert chips. */
@Composable
fun CodeReferenceSheet(
    onInsert: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(surfaceSheet, RoundedCornerShape(modal))
            .padding(24.dp, 16.dp, 24.dp, 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Slate Code Reference", style = headlineLarge)
            Text(text = "×", style = labelLarge, color = textMuted)
        }
        Spacer(modifier = Modifier.height(20.dp))

        val refs = listOf(
            "Built-in libraries" to "window.slate, tokens, inputs",
            "Slate methods" to "setInput, onTap, refresh",
            "Live variables" to "{{battery-pct}}, {{time}}, {{weather}}",
            "Native tiles & actions" to "refresh, play-pause, open-url, text-input"
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            refs.forEachIndexed { index, (title, desc) ->
                RefCard(title, desc, onClick = { onInsert(title) })
                if (index < refs.size - 1) Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .clickable { }
                .border(1.dp, accentLavender, RoundedCornerShape(pill))
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Read Slate Docs ↗", style = labelMedium, color = accentLavender)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.Checkbox(
                checked = false,
                onCheckedChange = {}
            )
            Text(text = "Don't show again", style = labelMedium, color = textSecondary)
        }
    }
}

@Composable
private fun RefCard(
    title: String,
    desc: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(surfaceCard, RoundedCornerShape(card))
            .border(1.dp, borderSubtle, RoundedCornerShape(card))
            .padding(16.dp),
        contentAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.HorizontalArrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, style = bodyMedium, color = textPrimary)
            Spacer(modifier = Modifier.weight(1f))
            Text(text = desc, style = labelMedium, color = textSecondary)
            Text(text = "›", style = bodyMedium, color = accentLavender)
        }
    }
}

private fun Spacer(modifier: Modifier = Modifier) = androidx.compose.foundation.layout.Spacer(modifier = modifier)
