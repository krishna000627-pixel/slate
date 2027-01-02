package com.slate.widgets.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class AiBrand(val label: String, val accent: Color, val bg: Color) {
    CLAUDE("Claude", Color(0xFFE07A4D), Color(0xFF2B1C16)),
    CHATGPT("ChatGPT", Color(0xFF3FD3A0), Color(0xFF132620)),
    GEMINI("Gemini", Color(0xFF9F8CFF), Color(0xFF201C36)),
    LOCAL("Any AI", Color(0xFF3B82F6), Color(0xFF122138))
}

/** Crisp custom Canvas vector icon for each AI assistant (no repeated generic sparkles). */
@Composable
fun AiBrandBadge(
    brand: AiBrand,
    size: Dp = 32.dp,
    circular: Boolean = false,
    showBorder: Boolean = false,
    modifier: Modifier = Modifier
) {
    val shape = if (circular) CircleShape else RoundedCornerShape(size * 0.28f)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(brand.bg)
            .then(
                if (showBorder) Modifier.border(1.dp, brand.accent.copy(alpha = 0.55f), shape)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.58f)) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = this.size.minDimension / 2f

            when (brand) {
                AiBrand.CLAUDE -> {
                    // Terracotta 10-ray sunburst asterisk
                    val strokeW = (this.size.minDimension * 0.14f).coerceAtLeast(1.6f)
                    for (i in 0 until 10) {
                        val angle = (i * 36.0) * PI / 180.0
                        val inner = r * 0.18f
                        val outer = if (i % 2 == 0) r else r * 0.84f
                        drawLine(
                            color = brand.accent,
                            start = Offset(cx + (inner * cos(angle)).toFloat(), cy + (inner * sin(angle)).toFloat()),
                            end = Offset(cx + (outer * cos(angle)).toFloat(), cy + (outer * sin(angle)).toFloat()),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round
                        )
                    }
                }

                AiBrand.CHATGPT -> {
                    // Clean hexagonal outline + inner ring (stays razor-sharp at 22dp)
                    val stroke = Stroke(width = (this.size.minDimension * 0.11f).coerceAtLeast(1.3f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val hex = Path().apply {
                        for (i in 0 until 6) {
                            val angle = ((i * 60.0) - 30.0) * PI / 180.0
                            val px = cx + (r * 0.92f * cos(angle)).toFloat()
                            val py = cy + (r * 0.92f * sin(angle)).toFloat()
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(hex, color = brand.accent, style = stroke)
                    drawCircle(color = Color.White, radius = r * 0.36f, center = Offset(cx, cy), style = stroke)
                    for (i in 0 until 3) {
                        val angle = ((i * 120.0) - 30.0) * PI / 180.0
                        drawLine(
                            color = Color.White,
                            start = Offset(cx + (r * 0.36f * cos(angle)).toFloat(), cy + (r * 0.36f * sin(angle)).toFloat()),
                            end = Offset(cx + (r * 0.92f * cos(angle)).toFloat(), cy + (r * 0.92f * sin(angle)).toFloat()),
                            strokeWidth = stroke.width,
                            cap = StrokeCap.Round
                        )
                    }
                }

                AiBrand.GEMINI -> {
                    // Smooth 4-point star
                    val p = Path().apply {
                        moveTo(cx, cy - r)
                        quadraticTo(cx, cy, cx + r, cy)
                        quadraticTo(cx, cy, cx, cy + r)
                        quadraticTo(cx, cy, cx - r, cy)
                        quadraticTo(cx, cy, cx, cy - r)
                        close()
                    }
                    drawPath(p, color = brand.accent)
                }

                AiBrand.LOCAL -> {
                    // Crisp stylized wave / M mark
                    val p = Path().apply {
                        val w = this@Canvas.size.width
                        val h = this@Canvas.size.height
                        moveTo(w * 0.08f, h * 0.78f)
                        lineTo(w * 0.32f, h * 0.24f)
                        lineTo(w * 0.46f, h * 0.68f)
                        lineTo(w * 0.70f, h * 0.24f)
                        lineTo(w * 0.88f, h * 0.74f)
                    }
                    drawPath(
                        path = p,
                        color = brand.accent,
                        style = Stroke(
                            width = (this.size.minDimension * 0.19f).coerceAtLeast(2f),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun AiBrandStackRow(
    size: Dp = 22.dp,
    overlap: Dp = (-5).dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(overlap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AiBrand.entries.forEach { brand ->
            AiBrandBadge(brand = brand, size = size, circular = true, showBorder = true)
        }
    }
}
