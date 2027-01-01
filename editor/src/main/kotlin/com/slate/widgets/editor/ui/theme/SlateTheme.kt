package com.slate.widgets.editor.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TonalElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradient
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.slate.widgets.editor.ui.theme.SlateColors.*
import com.slate.widgets.editor.ui.theme.SlateDimens.*
import com.slate.widgets.editor.ui.theme.SlateShape.*

@Composable
fun SlateTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColors()
    } else {
        lightColors()
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = SlateTypography,
        shapes = Shapes(
            card = RoundedCornerShape(card),
            default = RoundedCornerShape(card),
            large = RoundedCornerShape(modal)
        ),
        content = content
    )
}

private val SlateTypography = androidx.compose.material3.Typography(
    headlineLarge = SlateType.headlineLarge,
    headlineMedium = SlateType.headlineMedium,
    bodyLarge = SlateType.bodyLarge,
    bodyMedium = SlateType.bodyMedium,
    labelLarge = SlateType.labelLarge,
    labelMedium = SlateType.labelMedium
)

private fun darkColors() = androidx.compose.material3.ColorScheme(
    background = SlateColors.bgCanvas,
    surface = SlateColors.surfaceCard,
    surfaceVariant = SlateColors.surfaceSheet,
    primary = SlateColors.accentLavender,
    onPrimary = SlateColors.onPrimary,
    secondary = SlateColors.accentLime,
    onSecondary = Color(0xFF0E0B1A),
    tertiary = SlateColors.accentSky,
    error = SlateColors.error,
    onError = Color(0xFF35191D),
    surfaceContainerHighest = SlateColors.borderSubtle
)

private fun lightColors() = androidx.compose.material3.ColorScheme(
    background = SlateColors.lightBgCanvas,
    surface = SlateColors.lightSurfaceCard,
    surfaceVariant = Color.White,
    primary = SlateColors.accentLavender,
    onPrimary = SlateColors.onPrimary,
    secondary = SlateColors.accentLime,
    onSecondary = Color(0xFF0E0B1A),
    tertiary = SlateColors.accentSky,
    error = SlateColors.error,
    onError = Color(0xFF35191D),
    surfaceContainerHighest = Color(0xFF2B2938).copy(alpha = 0.08f)
)

/** MeshBackdrop — diagonal gradient of indigo/plum/slate/teal with optional dot grid. */
@Composable
fun MeshBackdrop(
    modifier: Modifier = Modifier,
    showDotGrid: Boolean = false
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        meshIndigo,
                        meshSlate,
                        meshTeal,
                        meshIndigo
                    ),
                    degrees = 45f
                )
            )
    ) {
        if (showDotGrid) {
            DotGridOverlay()
        }
    }
}

@Composable
private fun DotGridOverlay() {
    // Subtle dot-grid overlay for editor canvases
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.02f),
                        Color.White.copy(alpha = 0.0f)
                    )
                )
            )
    )
}

/** Hairline border used on cards/sheets. */
@Composable
fun SlateBorder(modifier: Modifier = Modifier) = Modifier
    .border(
        width = 1.dp,
        color = borderSubtle,
        shape = RoundedCornerShape(card)
    )
    .then(modifier)

/** Surface card with Slate styling. */
@Composable
fun SlateCard(
    modifier: Modifier = Modifier,
    elevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .background(surfaceCard, RoundedCornerShape(card))
            .then(SlateBorder(modifier)),
        color = Color.Unspecified,
        tonalElevation = TonalElevation(elevation),
        shape = RoundedCornerShape(card),
        content = content
    )
}
