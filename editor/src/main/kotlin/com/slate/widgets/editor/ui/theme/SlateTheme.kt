package com.slate.widgets.editor.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

@Composable
fun MeshBackdrop(
    modifier: Modifier = Modifier,
    dotGrid: Boolean = false
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        SlateColors.meshIndigo,
                        SlateColors.meshSlate,
                        SlateColors.meshTeal,
                        SlateColors.meshIndigo
                    )
                )
            )
    ) {
        if (dotGrid) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(SlateColors.borderSubtle)
            )
        }
    }
}

@Composable
fun SlateCard(
    modifier: Modifier = Modifier,
    elevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .background(SlateColors.surfaceCard, RoundedCornerShape(SlateDimens.cardRadius))
            .border(1.dp, SlateColors.borderSubtle, RoundedCornerShape(SlateDimens.cardRadius)),
        color = Color.Unspecified,
        tonalElevation = elevation,
        shape = RoundedCornerShape(SlateDimens.cardRadius),
        content = content
    )
}
