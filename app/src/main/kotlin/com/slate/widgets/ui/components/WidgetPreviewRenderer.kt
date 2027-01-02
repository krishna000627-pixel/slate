package com.slate.widgets.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slate.widgets.data.SlateTokenEngine
import com.slate.widgets.model.SlateWidgetPackage
import com.slate.widgets.ui.theme.SlateColors
import com.slate.widgets.ui.theme.SlateMonoFont
import kotlin.math.sin

/**
 * High-craft native Compose preview renderer for Slate widgets.
 * Renders crisp 60fps previews matching each widget's tokens and live device telemetry.
 */
@Composable
fun SlateWidgetPreview(
    widget: SlateWidgetPackage,
    snapshot: SlateTokenEngine.Snapshot,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    interactive: Boolean = false
) {
    val accent = parseHexColor(widget.inputValues["accent"] ?: widget.manifest.accentHex)
    val previewBitmap = remember(widget.manifest.id, widget.previewPng) {
        widget.previewPng?.let { bytes ->
            runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }.getOrNull()
        }
    }
    if (previewBitmap != null) {
        Image(
            bitmap = previewBitmap,
            contentDescription = widget.manifest.name,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
                .border(1.dp, SlateColors.BorderLight, RoundedCornerShape(if (compact) 14.dp else 20.dp))
        )
        return
    }

    when (widget.manifest.id) {
        "starter-clock-progress" -> MintPixelSummaryPreview(snapshot, compact, modifier)
        "starter-battery-ring" -> BatteryRingPreview(snapshot, accent, compact, modifier)
        "starter-weather-aqi" -> WeatherGlassPreview(snapshot, compact, modifier)
        "starter-now-playing" -> WavyMediaPreview(snapshot, accent, compact, modifier)
        "starter-habit-counter" -> HabitCounterPreview(widget, compact, modifier)
        "starter-daily-checklist" -> ChecklistPreview(widget, compact, modifier)
        "starter-nothing-dot" -> NothingDotPreview(widget, snapshot, compact, modifier)
        "starter-material-vitals" -> MaterialVitalsPreview(widget, snapshot, compact, modifier)
        "starter-finance-tracker" -> FinanceTrackerPreview(widget, compact, modifier)
        "starter-retro-crt" -> RetroCrtPreview(widget, snapshot, compact, modifier)
        "starter-quick-note" -> QuickNotePreview(widget, compact, modifier)
        "starter-connectivity-hub" -> ConnectivityHubPreview(snapshot, compact, modifier)
        "starter-quote-clock" -> QuoteClockPreview(widget, snapshot, compact, modifier)
        "starter-m3-temp-pill" -> M3TempPillPreview(snapshot, compact, modifier)
        "starter-thermostat-arc" -> ThermostatArcPreview(snapshot, compact, modifier)
        "starter-editorial-clock" -> EditorialClockPreview(snapshot, accent, compact, modifier)
        "starter-nothing-weather" -> NothingWeatherPreview(snapshot, compact, modifier)
        "starter-bento-command" -> BentoCommandPreview(snapshot, compact, modifier)
        else -> if (!compact) {
            SlateLiveWebViewPreview(
                widget = widget,
                snapshot = snapshot,
                interactive = interactive,
                modifier = modifier
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, SlateColors.BorderLight, RoundedCornerShape(20.dp))
            )
        } else {
            CustomWidgetCompactCard(widget, accent, modifier)
        }
    }
}

@Composable
private fun MintPixelSummaryPreview(
    snapshot: SlateTokenEngine.Snapshot,
    compact: Boolean,
    modifier: Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF10342C), Color(0xFF152928))))
            .border(1.dp, Color(0xFF2DD4BF).copy(alpha = 0.42f), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 6.dp else 10.dp),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)
    ) {
        // Left mint pixel donut card
        Column(
            modifier = Modifier
                .weight(0.4f)
                .fillMaxSize()
                .clip(RoundedCornerShape(if (compact) 9.dp else 14.dp))
                .background(Color(0xFF5EEAD4))
                .padding(if (compact) 4.dp else 7.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(5) {
                    Box(Modifier.weight(1f).height(if (compact) 2.dp else 3.dp).clip(RoundedCornerShape(2.dp)).background(Color(0x55052E2B)))
                }
            }
            Canvas(modifier = Modifier.size(if (compact) 26.dp else 44.dp)) {
                val r = size.minDimension / 2f
                drawCircle(Color(0xFF1F2937), radius = r)
                drawCircle(Color(0xFFFCD34D), radius = r * 0.84f)
                drawArc(Color(0xFFF472B6), startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(r * 0.16f, r * 0.16f), size = Size(r * 1.68f, r * 1.68f))
                drawCircle(Color(0xFF5EEAD4), radius = r * 0.30f)
            }
            Text(
                snapshot.displayValues["steps"] ?: "8,412",
                color = Color(0xFF052E2B),
                fontFamily = SlateMonoFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (compact) 7.sp else 11.sp,
                maxLines = 1
            )
        }

        // Right retro summary metrics
        Column(
            modifier = Modifier
                .weight(0.6f)
                .fillMaxSize()
                .padding(vertical = 2.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("SUMMARY", color = Color(0xFF6EE7B7), fontFamily = SlateMonoFont, fontSize = if (compact) 6.sp else 9.sp, fontWeight = FontWeight.Bold)
                Text(snapshot.displayValues["day-short"] ?: "SAT", color = Color(0xFF6EE7B7), fontFamily = SlateMonoFont, fontSize = if (compact) 6.sp else 9.sp)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(snapshot.displayValues["battery-pct"] ?: "84%", color = Color(0xFF5EEAD4), fontFamily = SlateMonoFont, fontWeight = FontWeight.Bold, fontSize = if (compact) 9.sp else 16.sp)
                    Text("BATTERY", color = Color(0xAA6EE7B7), fontFamily = SlateMonoFont, fontSize = if (compact) 5.sp else 8.sp)
                }
                Column {
                    Text(snapshot.displayValues["notif-count"] ?: "3", color = Color(0xFFECFDF5), fontFamily = SlateMonoFont, fontWeight = FontWeight.Bold, fontSize = if (compact) 9.sp else 16.sp)
                    Text("ALERTS", color = Color(0xAA6EE7B7), fontFamily = SlateMonoFont, fontSize = if (compact) 5.sp else 8.sp)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(snapshot.displayValues["temp"] ?: "27°C", color = Color(0xFF5EEAD4), fontFamily = SlateMonoFont, fontWeight = FontWeight.Bold, fontSize = if (compact) 9.sp else 16.sp)
                    Text("WEATHER", color = Color(0xAA6EE7B7), fontFamily = SlateMonoFont, fontSize = if (compact) 5.sp else 8.sp)
                }
                Column {
                    Text(snapshot.displayValues["events-today"] ?: "4", color = Color(0xFFECFDF5), fontFamily = SlateMonoFont, fontWeight = FontWeight.Bold, fontSize = if (compact) 9.sp else 16.sp)
                    Text("EVENTS", color = Color(0xAA6EE7B7), fontFamily = SlateMonoFont, fontSize = if (compact) 5.sp else 8.sp)
                }
            }
        }
    }
}

@Composable
private fun HorizonClockPreview(
    snapshot: SlateTokenEngine.Snapshot,
    accent: Color,
    compact: Boolean,
    modifier: Modifier
) {
    val progress = snapshot.normalizedValues["day-progress"] ?: 0.56f
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(SlateColors.SurfaceCard)
            .border(1.dp, SlateColors.BorderLight, RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 10.dp else 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                snapshot.displayValues["date"] ?: "Sat, Jan 2",
                color = SlateColors.TextSecondary,
                fontSize = if (compact) 8.sp else 12.sp
            )
            Text(
                snapshot.displayValues["day-progress-pct"] ?: "56%",
                color = SlateColors.AccentLime,
                fontFamily = SlateMonoFont,
                fontSize = if (compact) 8.sp else 11.sp
            )
        }
        Text(
            snapshot.displayValues["time"] ?: "10:42",
            color = SlateColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 18.sp else 34.sp,
            letterSpacing = (-1).sp
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 4.dp else 7.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(SlateColors.BorderSubtle)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.08f, 1f))
                    .fillMaxSize()
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.horizontalGradient(listOf(accent, SlateColors.AccentLime)))
            )
        }
    }
}

@Composable
private fun BatteryRingPreview(
    snapshot: SlateTokenEngine.Snapshot,
    accent: Color,
    compact: Boolean,
    modifier: Modifier
) {
    val pct = snapshot.normalizedValues["battery"] ?: 0.84f
    val pctLabel = snapshot.displayValues["battery-pct"] ?: "84%"
    val state = snapshot.displayValues["battery-state"] ?: "Charging"
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF242C3C), Color(0xFF181E2A))))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 8.dp else 14.dp),
        contentAlignment = Alignment.Center
    ) {
        val ringSize = if (compact) 52.dp else 104.dp
        Box(modifier = Modifier.size(ringSize), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = (if (compact) 6.dp else 11.dp).toPx()
                drawArc(
                    color = Color(0xFF262533),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    size = Size(size.width, size.height)
                )
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = pct * 360f,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    size = Size(size.width, size.height)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = pctLabel,
                    color = SlateColors.TextPrimary,
                    fontFamily = SlateMonoFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 11.sp else 20.sp
                )
                if (!compact) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(state, color = SlateColors.TextSecondary, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherGlassPreview(
    snapshot: SlateTokenEngine.Snapshot,
    compact: Boolean,
    modifier: Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xDD273352), Color(0xCC161B29))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 10.dp else 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    snapshot.displayValues["temp"] ?: "27°C",
                    color = SlateColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 18.sp else 32.sp
                )
                Text(
                    snapshot.displayValues["weather-condition"] ?: "Partly cloudy",
                    color = SlateColors.TextSecondary,
                    fontSize = if (compact) 7.sp else 11.sp
                )
            }
            if (!compact) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(SlateColors.SuccessTint)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "AQI ${snapshot.displayValues["aqi"] ?: "34"}",
                        color = SlateColors.SuccessGreen,
                        fontFamily = SlateMonoFont,
                        fontSize = 10.sp
                    )
                }
            } else {
                Icon(Icons.Rounded.WbCloudy, null, tint = SlateColors.AccentSky, modifier = Modifier.size(16.dp))
            }
        }
        if (!compact) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Humidity ${snapshot.displayValues["humidity"] ?: "58%"}", color = SlateColors.TextSecondary, fontSize = 11.sp)
                Text("Wind ${snapshot.displayValues["wind"] ?: "11 km/h"}", color = SlateColors.TextSecondary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun WavyMediaPreview(
    snapshot: SlateTokenEngine.Snapshot,
    accent: Color,
    compact: Boolean,
    modifier: Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF281F44), Color(0xFF13111C))
                )
            )
            .border(1.dp, SlateColors.AccentLavender.copy(alpha = 0.34f), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 8.dp else 13.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            // Layered album art card
            Box(
                modifier = Modifier
                    .size(if (compact) 26.dp else 44.dp)
                    .clip(RoundedCornerShape(if (compact) 8.dp else 12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(SlateColors.AccentLavender, Color(0xFF4C1D95), Color(0xFF0F172A))
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = SlateColors.AccentLime,
                        radius = size.minDimension * 0.14f,
                        center = Offset(size.width * 0.7f, size.height * 0.3f)
                    )
                    val hill = Path().apply {
                        moveTo(0f, size.height * 0.75f)
                        quadraticTo(size.width * 0.35f, size.height * 0.45f, size.width * 0.65f, size.height * 0.72f)
                        lineTo(size.width, size.height * 0.6f)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(hill, color = Color(0xAA0B0A10))
                }
            }
            Spacer(Modifier.width(if (compact) 7.dp else 10.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (!compact) {
                    Text(
                        "● NOW PLAYING",
                        color = SlateColors.AccentLime,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                }
                Text(
                    snapshot.displayValues["media-title"] ?: "Afterglow",
                    color = SlateColors.TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (compact) 9.sp else 14.sp,
                    maxLines = 1
                )
                Text(
                    snapshot.displayValues["media-artist"] ?: "Lumen",
                    color = SlateColors.TextSecondary,
                    fontSize = if (compact) 7.sp else 11.sp,
                    maxLines = 1
                )
            }
            if (!compact) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.height(16.dp)
                ) {
                    listOf(7.dp, 15.dp, 10.dp, 13.dp).forEach { h ->
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(h)
                                .clip(RoundedCornerShape(999.dp))
                                .background(SlateColors.AccentLime)
                        )
                    }
                }
            }
        }
        // Expressive gradient progress bar
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 8.dp else 12.dp)
        ) {
            val midY = size.height / 2f
            val path = Path().apply {
                moveTo(0f, midY)
                var x = 0f
                val activeW = size.width * 0.62f
                while (x <= activeW) {
                    val y = midY + sin(x / 8f) * (size.height * 0.28f)
                    lineTo(x, y)
                    x += 3f
                }
            }
            drawPath(path, color = SlateColors.AccentLime, style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round))
            drawLine(
                color = Color.White.copy(alpha = 0.16f),
                start = Offset(size.width * 0.64f, midY),
                end = Offset(size.width, midY),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        if (!compact) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(24.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.SkipPrevious, null, tint = SlateColors.TextPrimary, modifier = Modifier.size(14.dp))
                    }
                    Box(
                        modifier = Modifier.size(28.dp).clip(CircleShape).background(SlateColors.AccentLime),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Pause, null, tint = SlateColors.OnLavender, modifier = Modifier.size(16.dp))
                    }
                    Box(
                        Modifier.size(24.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.SkipNext, null, tint = SlateColors.TextPrimary, modifier = Modifier.size(14.dp))
                    }
                }
                Text(
                    "HI-FI",
                    color = SlateColors.AccentLavender,
                    fontFamily = SlateMonoFont,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(SlateColors.AccentLavenderSoft)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun HabitCounterPreview(
    widget: SlateWidgetPackage,
    compact: Boolean,
    modifier: Modifier
) {
    val label = widget.inputValues["habit_label"] ?: "Hydration"
    val count = widget.inputValues["count"] ?: "5"
    val goal = widget.inputValues["goal"] ?: "8"
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(Color(0xFF101F18))
            .border(1.dp, SlateColors.SuccessGreen.copy(alpha = 0.25f), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 10.dp else 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = SlateColors.SuccessGreen, fontSize = if (compact) 8.sp else 12.sp, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                count,
                color = SlateColors.TextPrimary,
                fontFamily = SlateMonoFont,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 18.sp else 32.sp
            )
            Text(
                "/$goal",
                color = SlateColors.TextMuted,
                fontFamily = SlateMonoFont,
                fontSize = if (compact) 11.sp else 16.sp,
                modifier = Modifier.padding(bottom = if (compact) 2.dp else 4.dp)
            )
        }
        if (!compact) {
            Text("Tap to log", color = SlateColors.TextSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ChecklistPreview(
    widget: SlateWidgetPackage,
    compact: Boolean,
    modifier: Modifier
) {
    val items = listOf(
        (widget.inputValues["item_1"] ?: "Review UI sketches") to true,
        (widget.inputValues["item_2"] ?: "Ship v1 release") to false,
        (widget.inputValues["item_3"] ?: "Evening walk") to false
    )
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(SlateColors.SurfaceCard)
            .border(1.dp, SlateColors.BorderLight, RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 8.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 6.dp)
    ) {
        Text("TODAY", color = SlateColors.AccentLavender, style = MaterialTheme.typography.labelSmall, fontSize = if (compact) 7.sp else 10.sp)
        items.take(if (compact) 2 else 3).forEach { (text, done) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (done) SlateColors.AccentLime else SlateColors.TextMuted,
                    modifier = Modifier.size(if (compact) 10.dp else 14.dp)
                )
                Text(
                    text,
                    color = if (done) SlateColors.TextMuted else SlateColors.TextPrimary,
                    fontSize = if (compact) 8.sp else 12.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CustomWidgetCompactCard(
    widget: SlateWidgetPackage,
    accent: Color,
    modifier: Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SlateColors.SurfaceCard)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            widget.manifest.defaultSize.uppercase(),
            color = accent,
            fontFamily = SlateMonoFont,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            widget.manifest.name,
            color = SlateColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            maxLines = 2
        )
        Text(
            widget.manifest.category,
            color = SlateColors.TextMuted,
            fontSize = 8.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun NothingDotPreview(
    widget: SlateWidgetPackage,
    snapshot: SlateTokenEngine.Snapshot,
    compact: Boolean,
    modifier: Modifier
) {
    val label = widget.inputValues["label"] ?: "NODE-01"
    val mode = widget.inputValues["mode"] ?: "RING"
    val time = snapshot.displayValues["time"] ?: "9:41"
    val bat = snapshot.displayValues["battery-pct"] ?: "84%"
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF232833), Color(0xFF171A22))))
            .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 8.dp else 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(Modifier.size(if (compact) 5.dp else 7.dp).clip(CircleShape).background(Color(0xFFFF3B30)))
                Text(label, color = Color.White, fontFamily = SlateMonoFont, fontSize = if (compact) 7.sp else 10.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                mode,
                color = if (mode == "RING") Color.White else Color(0xFF171A22),
                fontFamily = SlateMonoFont,
                fontSize = if (compact) 6.sp else 9.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (mode == "RING") Color(0xFFFF3B30) else Color.White)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
        Text(time, color = Color.White, fontFamily = SlateMonoFont, fontWeight = FontWeight.ExtraBold, fontSize = if (compact) 20.sp else 32.sp)
        Text("PWR $bat", color = Color(0xFFA1A1AA), fontFamily = SlateMonoFont, fontSize = if (compact) 7.sp else 10.sp)
    }
}

@Composable
private fun MaterialVitalsPreview(
    widget: SlateWidgetPackage,
    snapshot: SlateTokenEngine.Snapshot,
    compact: Boolean,
    modifier: Modifier
) {
    val steps = snapshot.displayValues["steps"] ?: "8,412"
    val hr = snapshot.displayValues["heart-rate"] ?: "72 bpm"
    val sleep = widget.inputValues["sleep_label"] ?: "7h 42m"
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(Color(0xFF14121C))
            .border(1.dp, SlateColors.BorderLight, RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 5.dp else 8.dp),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(0.45f)
                .fillMaxSize()
                .clip(RoundedCornerShape(if (compact) 10.dp else 14.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFD8CBFF), Color(0xFFA78BFA))))
                .padding(if (compact) 6.dp else 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text("STEPS", color = Color(0xAA161320), fontSize = if (compact) 6.sp else 9.sp, fontWeight = FontWeight.Bold)
            Text(steps, color = Color(0xFF161320), fontSize = if (compact) 12.sp else 20.sp, fontWeight = FontWeight.Black, maxLines = 1)
        }
        Column(modifier = Modifier.weight(0.55f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(if (compact) 8.dp else 12.dp))
                    .background(Color(0xFFCCFF3F))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text("HEART", color = Color(0xAA161320), fontSize = if (compact) 6.sp else 8.sp, fontWeight = FontWeight.Bold)
                Text(hr, color = Color(0xFF161320), fontSize = if (compact) 10.sp else 14.sp, fontWeight = FontWeight.Black, maxLines = 1)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(if (compact) 8.dp else 12.dp))
                    .background(Color(0xFFBAE6FD))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text("SLEEP", color = Color(0xAA161320), fontSize = if (compact) 6.sp else 8.sp, fontWeight = FontWeight.Bold)
                Text(sleep, color = Color(0xFF161320), fontSize = if (compact) 10.sp else 13.sp, fontWeight = FontWeight.Black, maxLines = 1)
            }
        }
    }
}

@Composable
private fun FinanceTrackerPreview(
    widget: SlateWidgetPackage,
    compact: Boolean,
    modifier: Modifier
) {
    val cur = widget.inputValues["currency"] ?: "$"
    val spent = widget.inputValues["spent"] ?: "42"
    val budget = widget.inputValues["budget"] ?: "200"
    val spentNum = spent.toIntOrNull() ?: 42
    val budgetNum = (budget.toIntOrNull() ?: 200).coerceAtLeast(1)
    val left = budgetNum - spentNum
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(Color(0xFF101D18))
            .border(1.dp, SlateColors.SuccessGreen.copy(alpha = 0.28f), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 8.dp else 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("SPENT TODAY", color = SlateColors.SuccessGreen, fontSize = if (compact) 6.sp else 9.sp, fontWeight = FontWeight.Bold)
            Text(if (left >= 0) "Left $cur$left" else "Over $cur${-left}", color = if (left >= 0) SlateColors.TextSecondary else SlateColors.ErrorRed, fontFamily = SlateMonoFont, fontSize = if (compact) 6.sp else 9.sp)
        }
        Text("$cur$spent", color = SlateColors.TextPrimary, fontFamily = SlateMonoFont, fontWeight = FontWeight.ExtraBold, fontSize = if (compact) 18.sp else 28.sp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("−10", "+10", "+50").forEachIndexed { idx, lbl ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (idx == 0) Color(0xFF1B2420) else SlateColors.SuccessGreen)
                        .padding(vertical = if (compact) 2.dp else 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(lbl, color = if (idx == 0) SlateColors.TextPrimary else Color(0xFF052E16), fontFamily = SlateMonoFont, fontSize = if (compact) 7.sp else 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RetroCrtPreview(
    widget: SlateWidgetPackage,
    snapshot: SlateTokenEngine.Snapshot,
    compact: Boolean,
    modifier: Modifier
) {
    val tag = widget.inputValues["prompt_tag"] ?: "slate@android"
    val time = snapshot.displayValues["time"] ?: "9:41"
    val bat = snapshot.displayValues["battery-pct"] ?: "84%"
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(Color(0xFF050805))
            .border(1.5.dp, Color(0xFF2D4A1E), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 8.dp else 13.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("> $tag", color = Color(0xFFCCFF3F).copy(alpha = 0.85f), fontFamily = SlateMonoFont, fontSize = if (compact) 6.sp else 9.sp)
            Text("ONLINE", color = Color(0xFF4ADE80), fontFamily = SlateMonoFont, fontSize = if (compact) 6.sp else 9.sp, fontWeight = FontWeight.Bold)
        }
        Text(time, color = Color(0xFFCCFF3F), fontFamily = SlateMonoFont, fontWeight = FontWeight.ExtraBold, fontSize = if (compact) 18.sp else 30.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("BAT $bat", color = Color(0xFF86EFAC), fontFamily = SlateMonoFont, fontSize = if (compact) 7.sp else 9.sp)
            Text(
                "SYNC",
                color = Color(0xFFCCFF3F),
                fontFamily = SlateMonoFont,
                fontSize = if (compact) 6.sp else 9.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .border(1.dp, Color(0xFFCCFF3F), RoundedCornerShape(5.dp))
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun QuickNotePreview(
    widget: SlateWidgetPackage,
    compact: Boolean,
    modifier: Modifier
) {
    val note = widget.inputValues["note"] ?: "Ship small, ship often, stay curious."
    val author = widget.inputValues["author"] ?: "Daily note"
    val paper = widget.inputValues["paper"] == "paper"
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(if (paper) Color(0xFFFBF7F0) else Color(0xFF1A1622))
            .border(1.dp, Color(0xFFFB923C).copy(alpha = 0.35f), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 8.dp else 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("“", color = Color(0xFFFB923C), fontSize = if (compact) 16.sp else 24.sp, fontWeight = FontWeight.Black)
        Text(
            note,
            color = if (paper) Color(0xFF1F1B16) else SlateColors.TextPrimary,
            fontSize = if (compact) 8.sp else 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2
        )
        Text(author, color = Color(0xFFFB923C), fontSize = if (compact) 7.sp else 10.sp)
    }
}

@Composable
private fun ConnectivityHubPreview(
    snapshot: SlateTokenEngine.Snapshot,
    compact: Boolean,
    modifier: Modifier
) {
    val wifiState = snapshot.displayValues["wifi-state"] ?: "Offline"
    val netStatus = snapshot.displayValues["network-status"] ?: wifiState
    val vpn = snapshot.displayValues["vpn-state"] ?: "Off"
    val btBat = snapshot.displayValues["bt-battery"] ?: "88%"
    val online = !wifiState.equals("Offline", ignoreCase = true)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF101A2B), Color(0xFF0C1018))))
            .border(1.dp, Color(0xFF60A5FA).copy(alpha = 0.34f), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 8.dp else 13.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(if (online) SlateColors.SuccessGreen else SlateColors.TextMuted))
                Text(netStatus, color = Color(0xFF93C5FD), fontFamily = SlateMonoFont, fontSize = if (compact) 7.sp else 10.sp, fontWeight = FontWeight.Bold)
            }
            if (!compact) {
                Text("VPN $vpn", color = SlateColors.TextSecondary, fontFamily = SlateMonoFont, fontSize = 9.sp)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.05f)).padding(horizontal = 8.dp, vertical = if (compact) 4.dp else 6.dp)
            ) {
                Text("WI-FI", color = SlateColors.TextMuted, fontSize = if (compact) 6.sp else 8.sp, fontWeight = FontWeight.Bold)
                Text(wifiState, color = SlateColors.TextPrimary, fontSize = if (compact) 8.sp else 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.05f)).padding(horizontal = 8.dp, vertical = if (compact) 4.dp else 6.dp)
            ) {
                Text("BT", color = SlateColors.TextMuted, fontSize = if (compact) 6.sp else 8.sp, fontWeight = FontWeight.Bold)
                Text(btBat, color = SlateColors.TextPrimary, fontSize = if (compact) 8.sp else 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
private fun QuoteClockPreview(
    widget: SlateWidgetPackage,
    snapshot: SlateTokenEngine.Snapshot,
    compact: Boolean,
    modifier: Modifier
) {
    val paper = widget.inputValues["paper"] == "paper"
    val time = snapshot.displayValues["time"] ?: "9:41"
    val fg = if (paper) Color(0xFF1D1A16) else SlateColors.TextPrimary
    val accent = if (paper) Color(0xFF3F6212) else SlateColors.AccentLime
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(if (paper) Color(0xFFFBF8F1) else Color(0xFF1E2430))
            .border(1.dp, if (paper) Color(0x221D1A16) else Color.White.copy(alpha = 0.16f), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 8.dp else 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(snapshot.displayValues["day"]?.uppercase() ?: "SATURDAY", color = fg.copy(alpha = 0.6f), fontSize = if (compact) 6.sp else 8.sp, fontWeight = FontWeight.Bold)
        Text(
            "It’s $time — a quiet hour to build.",
            color = fg,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
            fontSize = if (compact) 9.sp else 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2
        )
        Text(snapshot.displayValues["date"] ?: "Jan 2", color = accent, fontSize = if (compact) 6.sp else 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun M3TempPillPreview(
    snapshot: SlateTokenEngine.Snapshot,
    compact: Boolean,
    modifier: Modifier
) {
    val temp = snapshot.displayValues["temp"] ?: "24°C"
    val city = snapshot.displayValues["city"] ?: "Local"
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 18.dp else 26.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFDBEAFE), Color(0xFFEDE9FE))))
            .padding(if (compact) 8.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.72f))
                .padding(horizontal = if (compact) 8.dp else 14.dp, vertical = if (compact) 5.dp else 8.dp)
        ) {
            Text(temp, color = Color(0xFF172554), fontWeight = FontWeight.Black, fontSize = if (compact) 13.sp else 24.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(city, color = Color(0xFF172554), fontWeight = FontWeight.ExtraBold, fontSize = if (compact) 8.sp else 13.sp)
            Text(snapshot.displayValues["weather-condition"] ?: "Clear", color = Color(0xFF334155), fontSize = if (compact) 6.sp else 10.sp)
        }
    }
}

@Composable
private fun ThermostatArcPreview(
    snapshot: SlateTokenEngine.Snapshot,
    compact: Boolean,
    modifier: Modifier
) {
    val temp = snapshot.displayValues["temp"] ?: "24°C"
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF202736), Color(0xFF151922))))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 8.dp else 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(if (compact) 56.dp else 94.dp)) {
            drawArc(Color.White.copy(alpha = 0.14f), 140f, 260f, false, style = Stroke(if (compact) 6.dp.toPx() else 9.dp.toPx(), cap = StrokeCap.Round))
            drawArc(
                Brush.horizontalGradient(listOf(Color(0xFF60A5FA), Color(0xFFC4F169), Color(0xFFFB923C))),
                140f,
                195f,
                false,
                style = Stroke(if (compact) 6.dp.toPx() else 9.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Text(temp, color = SlateColors.TextPrimary, fontFamily = SlateMonoFont, fontWeight = FontWeight.Bold, fontSize = if (compact) 12.sp else 20.sp)
    }
}

@Composable
private fun EditorialClockPreview(
    snapshot: SlateTokenEngine.Snapshot,
    accent: Color,
    compact: Boolean,
    modifier: Modifier
) {
    val hr = snapshot.displayValues["hour"] ?: "09"
    val min = snapshot.displayValues["minute"] ?: "41"
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF202634), Color(0xFF13161E))))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 8.dp else 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy((-6).dp)) {
            Text(hr, color = SlateColors.TextPrimary, fontWeight = FontWeight.Black, fontSize = if (compact) 20.sp else 36.sp)
            Text(min, color = accent, fontWeight = FontWeight.Light, fontSize = if (compact) 20.sp else 36.sp)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.SpaceBetween) {
            Text(snapshot.displayValues["day-short"]?.uppercase() ?: "SAT", color = accent, fontFamily = SlateMonoFont, fontSize = if (compact) 7.sp else 10.sp, fontWeight = FontWeight.Bold)
            Text(snapshot.displayValues["battery-pct"] ?: "84%", color = SlateColors.AccentLime, fontFamily = SlateMonoFont, fontSize = if (compact) 7.sp else 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun NothingWeatherPreview(
    snapshot: SlateTokenEngine.Snapshot,
    compact: Boolean,
    modifier: Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF222630), Color(0xFF14171F))))
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 8.dp else 13.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFFF3B30)))
            Text(snapshot.displayValues["city"]?.uppercase() ?: "LOCAL", color = SlateColors.TextPrimary, fontFamily = SlateMonoFont, fontSize = if (compact) 6.sp else 9.sp, fontWeight = FontWeight.Bold)
        }
        Text(snapshot.displayValues["temp"] ?: "24°C", color = SlateColors.TextPrimary, fontFamily = SlateMonoFont, fontWeight = FontWeight.ExtraBold, fontSize = if (compact) 18.sp else 30.sp)
        Text("AQI ${snapshot.displayValues["aqi"] ?: "34"} · ${snapshot.displayValues["humidity"] ?: "58%"}", color = SlateColors.TextSecondary, fontFamily = SlateMonoFont, fontSize = if (compact) 6.sp else 9.sp)
    }
}

@Composable
private fun BentoCommandPreview(
    snapshot: SlateTokenEngine.Snapshot,
    compact: Boolean,
    modifier: Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF222938), Color(0xFF151923))))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(if (compact) 14.dp else 20.dp))
            .padding(if (compact) 8.dp else 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(snapshot.displayValues["time"] ?: "9:41", color = SlateColors.TextPrimary, fontWeight = FontWeight.Black, fontSize = if (compact) 14.sp else 24.sp)
            if (!compact) {
                Text(snapshot.displayValues["next-event"] ?: "Design review", color = SlateColors.TextSecondary, fontSize = 10.sp, maxLines = 1)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf(
                "TEMP" to (snapshot.displayValues["temp"] ?: "24°"),
                "BAT" to (snapshot.displayValues["battery-pct"] ?: "84%"),
                "NET" to (snapshot.displayValues["cell-type"] ?: "Wi-Fi")
            ).forEach { (k, v) ->
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(9.dp)).background(Color.White.copy(alpha = 0.06f)).padding(vertical = if (compact) 3.dp else 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(k, color = SlateColors.TextMuted, fontSize = if (compact) 5.sp else 7.sp, fontWeight = FontWeight.Bold)
                    Text(v, color = SlateColors.TextPrimary, fontSize = if (compact) 7.sp else 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}
