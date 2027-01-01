package com.slate.widgets.editor.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
            .border(1.dp, borderSubtle, RoundedCornerShape(card)),
        color = Color.Unspecified,
        tonalElevation = elevation,
        shape = RoundedCornerShape(card),
        content = content
    )
}
