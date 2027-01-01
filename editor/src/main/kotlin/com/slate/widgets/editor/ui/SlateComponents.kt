package com.slate.widgets.editor.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.slate.widgets.editor.ui.theme.*

/** Pill button / chip — 999.dp radius, pill styling. */
@Composable
fun SlatePill(
    text: String,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    accent: Color = SlateColors.accentLavender,
    onClick: () -> Unit
) {
    Box(
        modifier
            .clickable { onClick() }
            .background(
                if (filled) accent else SlateColors.surfaceSheet,
                RoundedCornerShape(SlateDimens.pillRadius)
            )
            .then(
                if (filled) Modifier else Modifier.border(
                    1.dp, SlateColors.borderSubtle, RoundedCornerShape(SlateDimens.pillRadius)
                )
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = SlateType.labelLarge, color = if (filled) SlateColors.onPrimary else SlateColors.textSecondary)
    }
}

/** Segmented control with soft lavender active pill. */
@Composable
fun SegmentedPill(
    items: List<String>,
    selected: String,
    modifier: Modifier = Modifier,
    onSelect: (String) -> Unit
) {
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
                        if (active) SlateColors.accentLavender.copy(alpha = 0.16f) else Color.Transparent,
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
fun FilterChipRow(items: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { item ->
            val active = item == selected
            SlatePill(item, filled = active, onClick = { onSelect(item) })
        }
    }
}

@Composable
fun MotionBadge(modifier: Modifier = Modifier) {
    Box(
        modifier
            .border(1.dp, SlateColors.accentLime, RoundedCornerShape(SlateDimens.pillRadius))
            .background(SlateColors.bgCanvas.copy(alpha = 0.55f), RoundedCornerShape(SlateDimens.pillRadius))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text("Motion", style = SlateType.labelMedium, color = SlateColors.accentLime)
    }
}

@Composable
fun PinnedBadge(modifier: Modifier = Modifier) {
    Box(
        modifier
            .background(SlateColors.accentLavender, CircleShape)
            .size(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("P", style = SlateType.labelMedium, color = SlateColors.onPrimary)
    }
}

@Composable
fun SlateHeader(title: String, subtitle: String? = null, right: @Composable () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, style = SlateType.headlineLarge)
            if (subtitle != null) Text(subtitle, style = SlateType.labelMedium, color = SlateColors.textMuted)
        }
        right()
    }
}

@Composable
fun SlateLogo(size: androidx.compose.ui.unit.Dp = 32.dp) {
    Box(
        Modifier.size(size).background(
            Brush.linearGradient(listOf(SlateColors.accentLavender, SlateColors.accentSky)),
            RoundedCornerShape(10.dp)
        ),
        contentAlignment = Alignment.Center
    ) {
        Text("S", style = SlateType.headlineMedium, color = SlateColors.onPrimary)
    }
}

/** Rich drawn widget mini-previews — 8 distinct visual styles. */
@Composable
fun WidgetMiniPreview(variant: Int, modifier: Modifier = Modifier) {
    Box(
        modifier
            .background(SlateColors.surfaceCard, RoundedCornerShape(SlateDimens.previewRadius))
            .border(1.dp, SlateColors.borderSubtle, RoundedCornerShape(SlateDimens.previewRadius))
    ) {
        when (variant % 8) {
            0 -> ClockPreview()
            1 -> BatteryRingPreview()
            2 -> WeatherChartPreview()
            3 -> MediaWavePreview()
            4 -> ChecklistPreview()
            5 -> EarbudsPreview()
            6 -> FocusTimerPreview()
            7 -> AgendaPreview()
        }
    }
}

@Composable
private fun ClockPreview() {
    Column(Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Text("3:06", style = SlateType.headlineLarge, color = SlateColors.textPrimary)
        Text("THU · JAN 1", style = SlateType.labelMedium, color = SlateColors.textMuted)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(4.dp).background(SlateColors.surfaceSheet, RoundedCornerShape(999.dp))) {
            Box(Modifier.fillMaxWidth(0.62f).height(4.dp).background(SlateColors.accentLavender, RoundedCornerShape(999.dp)))
        }
    }
}

@Composable
private fun BatteryRingPreview() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(76.dp)) {
            val r = size.minDimension / 2 - 8f
            drawArc(Color.White.copy(alpha = 0.10f), 0f, 360f, false,
                style = Stroke(8f, cap = StrokeCap.Round))
            drawArc(SlateColors.accentLime, -90f, 288f, false,
                style = Stroke(8f, cap = StrokeCap.Round))
        }
        Text("80%", style = SlateType.headlineMedium, color = SlateColors.accentLime)
    }
}

@Composable
private fun WeatherChartPreview() {
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Text("27°", style = SlateType.headlineMedium, color = SlateColors.textPrimary)
        Text("Haze · AQI 62", style = SlateType.labelMedium, color = SlateColors.textSecondary)
        Spacer(Modifier.height(6.dp))
        Canvas(Modifier.fillMaxWidth().weight(1f)) {
            val path = Path().apply {
                moveTo(0f, size.height * 0.7f)
                cubicTo(size.width * 0.25f, size.height * 0.2f, size.width * 0.5f, size.height * 0.9f, size.width * 0.75f, size.height * 0.35f)
                lineTo(size.width, size.height * 0.5f)
            }
            drawPath(path, SlateColors.accentLavender, style = Stroke(3f, cap = StrokeCap.Round))
        }
    }
}

@Composable
private fun MediaWavePreview() {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.Center) {
        Text("Now Playing", style = SlateType.labelMedium, color = SlateColors.textMuted)
        Spacer(Modifier.height(6.dp))
        Canvas(Modifier.fillMaxWidth().height(36.dp)) {
            val bars = listOf(0.4f, 0.8f, 0.55f, 1f, 0.7f, 0.3f, 0.9f, 0.6f, 0.45f, 0.85f, 0.5f, 0.75f)
            val bw = size.width / (bars.size * 1.6f)
            bars.forEachIndexed { i, h ->
                drawRoundRect(
                    SlateColors.accentLime,
                    topLeft = Offset(i * bw * 1.6f, (size.height - size.height * h) / 2),
                    size = Size(bw, size.height * h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(bw / 2)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("⏮   ⏯   ⏭", style = SlateType.bodyMedium, color = SlateColors.textPrimary)
    }
}

@Composable
private fun ChecklistPreview() {
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Text("Today", style = SlateType.labelLarge, color = SlateColors.textPrimary)
        Spacer(Modifier.height(6.dp))
        listOf("☑  Morning run", "☐  Read 20 min", "☐  Hydrate").forEach {
            Text(it, style = SlateType.labelMedium, color = SlateColors.textSecondary)
        }
    }
}

@Composable
private fun EarbudsPreview() {
    Row(Modifier.fillMaxSize().padding(14.dp), horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically) {
        listOf("L" to "92%", "R" to "88%", "CASE" to "64%").forEach { (label, pct) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, style = SlateType.labelMedium, color = SlateColors.textMuted)
                Text(pct, style = SlateType.headlineMedium, color = SlateColors.accentSky)
            }
        }
    }
}

@Composable
private fun FocusTimerPreview() {
    Column(Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Text("24:59", style = SlateType.headlineMedium, color = SlateColors.accentLime)
        Text("FOCUS", style = SlateType.labelMedium, color = SlateColors.textMuted)
    }
}

@Composable
private fun AgendaPreview() {
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Text("Next", style = SlateType.labelMedium, color = SlateColors.accentLavender)
        Spacer(Modifier.height(6.dp))
        Text("10:30  Standup", style = SlateType.bodyMedium, color = SlateColors.textPrimary)
        Text("14:00  Design review", style = SlateType.bodyMedium, color = SlateColors.textSecondary)
    }
}

/** Rich showcase card: MeshBackdrop preview + badges + creator footer + quick-add. */
@Composable
fun WidgetShowcaseCard(
    title: String,
    subtitle: String,
    variant: Int,
    onClick: () -> Unit,
    pinned: Boolean = false,
    motion: Boolean = false,
    modifier: Modifier = Modifier
) {
    SlateCard(modifier.fillMaxWidth().clickable { onClick() }) {
        Column {
            Box(Modifier.fillMaxWidth().height(180.dp)) {
                MeshBackdrop(Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    WidgetMiniPreview(variant, Modifier.size(150.dp, 112.dp))
                }
                if (motion) MotionBadge(Modifier.align(Alignment.TopStart).padding(10.dp))
                if (pinned) PinnedBadge(Modifier.align(Alignment.TopEnd).padding(10.dp))
            }
            Row(
                Modifier.fillMaxWidth().background(SlateColors.surfaceSheet).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(28.dp).background(SlateColors.accentLavender.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center) {
                    Text("S", style = SlateType.labelMedium, color = SlateColors.accentLavender)
                }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, style = SlateType.bodyLarge, color = SlateColors.textPrimary)
                    Text(subtitle, style = SlateType.labelMedium, color = SlateColors.textMuted)
                }
                Box(
                    Modifier.size(32.dp).background(SlateColors.accentLavender, CircleShape).clickable { onClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", style = SlateType.headlineMedium, color = SlateColors.onPrimary)
                }
            }
        }
    }
}

/** Collection collage card — fanned stack of 3 tilted mini previews over tinted backdrop. */
@Composable
fun CollectionCollageCard(
    title: String,
    subtitle: String,
    tint: Color,
    variants: List<Int>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SlateCard(modifier.clickable { onClick() }) {
        Column {
            Box(Modifier.fillMaxWidth().height(150.dp)) {
                MeshBackdrop(Modifier.fillMaxSize(), tint = tint)
                val angles = listOf(-6f, 4f, 0f)
                val offsets = listOf((-18).dp, 14.dp, 0.dp)
                variants.take(3).forEachIndexed { i, v ->
                    WidgetMiniPreview(
                        v,
                        Modifier
                            .align(Alignment.Center)
                            .size(96.dp, 78.dp)
                            .rotate(angles[i])
                            .padding(start = if (i == 0) offsets[0].coerceAtLeast(0.dp) else 0.dp)
                    )
                }
            }
            Column(Modifier.padding(12.dp)) {
                Text(title, style = SlateType.bodyLarge, color = SlateColors.textPrimary, maxLines = 1)
                Text(subtitle, style = SlateType.labelMedium, color = SlateColors.textMuted)
            }
        }
    }
}

/** Full-bleed Collection Detail hero banner — 300.dp, fanned 3 hero widgets + scrim + creator overlay. */
@Composable
fun CollectionBannerHeader(
    title: String,
    tint: Color,
    variants: List<Int>,
    onBack: () -> Unit,
    onShare: () -> Unit
) {
    Box(Modifier.fillMaxWidth().height(SlateDimens.bannerHeight)) {
        MeshBackdrop(Modifier.fillMaxSize(), tint = tint)
        val angles = listOf(-4f, 2f, 0f)
        variants.take(3).forEachIndexed { i, v ->
            WidgetMiniPreview(
                v,
                Modifier.align(Alignment.Center).size(150.dp, 118.dp).rotate(angles[i])
            )
        }
        ScrimFade(Modifier.fillMaxWidth().height(150.dp).align(Alignment.BottomCenter))
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SlatePill("<", onClick = onBack)
            SlatePill("↗", onClick = onShare)
        }
        Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text(title, style = SlateType.headlineLarge)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(30.dp).background(SlateColors.surfaceSheet, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center) {
                    Text("S", style = SlateType.labelMedium, color = SlateColors.textPrimary)
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Made by", style = SlateType.labelMedium, color = SlateColors.textMuted)
                    Text("Slate Team @slate", style = SlateType.bodyMedium, color = SlateColors.textPrimary)
                }
                Spacer(Modifier.weight(1f))
                Text("›", style = SlateType.headlineMedium, color = SlateColors.accentLavender)
            }
        }
    }
}

@Composable
fun WidgetInfoCard(title: String, description: String) {
    SlateCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, style = SlateType.labelLarge, color = SlateColors.accentLavender)
            Spacer(Modifier.height(8.dp))
            Text(description, style = SlateType.bodyMedium, color = SlateColors.textSecondary)
        }
    }
}

@Composable
fun InlineDiffCard(removals: List<String>, additions: List<String>) {
    SlateCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            removals.forEach { Text("- $it", style = SlateType.codeMedium, color = SlateColors.error) }
            additions.forEach { Text("+ $it", style = SlateType.codeMedium, color = SlateColors.success) }
        }
    }
}

@Composable
fun MiniCodeCard(code: String) {
    Box(
        Modifier.fillMaxWidth()
            .background(SlateColors.codeSurface, RoundedCornerShape(SlateDimens.cardRadius))
            .border(1.dp, SlateColors.borderSubtle, RoundedCornerShape(SlateDimens.cardRadius))
            .padding(14.dp)
    ) {
        Text(code, style = SlateType.codeMedium, color = SlateColors.accentLime)
    }
}
