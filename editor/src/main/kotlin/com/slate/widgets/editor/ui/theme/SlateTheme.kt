package com.slate.widgets.editor.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SlateTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    val scheme = if (darkTheme) {
        androidx.compose.material3.darkColorScheme(
            background = SlateColors.bgCanvas,
            surface = SlateColors.surfaceCard,
            surfaceVariant = SlateColors.surfaceSheet,
            primary = SlateColors.accentLavender,
            onPrimary = SlateColors.onPrimary,
            secondary = SlateColors.accentLime,
            tertiary = SlateColors.accentSky,
            error = SlateColors.error,
            onError = SlateColors.errorTint
        )
    } else {
        androidx.compose.material3.lightColorScheme(
            background = SlateColors.lightBgCanvas,
            surface = SlateColors.lightSurfaceCard,
            primary = SlateColors.accentLavender,
            onPrimary = SlateColors.onPrimary,
            secondary = SlateColors.accentLime,
            tertiary = SlateColors.accentSky
        )
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = androidx.compose.material3.Typography(
            headlineLarge = SlateType.headlineLarge,
            headlineMedium = SlateType.headlineMedium,
            bodyLarge = SlateType.bodyLarge,
            bodyMedium = SlateType.bodyMedium,
            labelLarge = SlateType.labelLarge,
            labelMedium = SlateType.labelMedium
        ),
        content = content
    )
}

/** Diagonal mesh gradient blending deep indigo/plum, slate, and muted teal. */
@Composable
fun MeshBackdrop(
    modifier: Modifier = Modifier,
    dotGrid: Boolean = false,
    tint: Color? = null
) {
    val colors = if (tint != null) {
        listOf(tint, SlateColors.meshSlate, SlateColors.meshTeal)
    } else {
        listOf(SlateColors.meshIndigo, SlateColors.meshSlate, SlateColors.meshTeal, SlateColors.meshIndigo)
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.linearGradient(colors = colors))
            .drawBehind {
                if (dotGrid) drawDotGrid()
            }
    )
}

private fun DrawScope.drawDotGrid() {
    val step = 24f
    var x = step
    while (x < size.width) {
        var y = step
        while (y < size.height) {
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = 1.1f,
                center = Offset(x, y)
            )
            y += step
        }
        x += step
    }
}

@Composable
fun SlateCard(
    modifier: Modifier = Modifier,
    elevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.Surface(
        modifier = modifier
            .background(SlateColors.surfaceCard, RoundedCornerShape(SlateDimens.cardRadius))
            .border(1.dp, SlateColors.borderSubtle, RoundedCornerShape(SlateDimens.cardRadius)),
        color = Color.Unspecified,
        tonalElevation = elevation,
        shape = RoundedCornerShape(SlateDimens.cardRadius),
        content = content
    )
}

@Composable
fun ScrimFade(modifier: Modifier = Modifier) {
    Box(
        modifier.background(
            Brush.verticalGradient(
                listOf(Color.Transparent, SlateColors.bgCanvas.copy(alpha = 0.96f))
            )
        )
    )
}
