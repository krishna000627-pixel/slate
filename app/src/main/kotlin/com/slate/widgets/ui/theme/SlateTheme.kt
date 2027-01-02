package com.slate.widgets.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SlateDarkColorScheme = darkColorScheme(
    primary = SlateColors.AccentLavender,
    onPrimary = SlateColors.OnLavender,
    secondary = SlateColors.AccentLime,
    onSecondary = SlateColors.OnLavender,
    tertiary = SlateColors.AccentSky,
    onTertiary = SlateColors.OnLavender,
    background = SlateColors.BgCanvas,
    onBackground = SlateColors.TextPrimary,
    surface = SlateColors.SurfaceCard,
    onSurface = SlateColors.TextPrimary,
    surfaceVariant = SlateColors.SurfaceSheet,
    onSurfaceVariant = SlateColors.TextSecondary,
    surfaceContainerLowest = SlateColors.BgCode,
    surfaceContainerLow = SlateColors.BgCanvas,
    surfaceContainer = SlateColors.SurfaceCard,
    surfaceContainerHigh = SlateColors.SurfaceSheet,
    surfaceContainerHighest = SlateColors.SurfaceElevated,
    outline = SlateColors.BorderSubtle,
    outlineVariant = SlateColors.BorderLight,
    error = SlateColors.ErrorRed,
    onError = SlateColors.BgCanvas
)

private val SlateLightColorScheme = lightColorScheme(
    primary = SlateColors.AccentLavender,
    onPrimary = SlateColors.OnLavender,
    secondary = SlateColors.AccentLime,
    onSecondary = SlateColors.OnLavender,
    tertiary = SlateColors.AccentSky,
    onTertiary = SlateColors.OnLavender,
    background = SlateColors.LightCanvas,
    onBackground = SlateColors.LightTextPrimary,
    surface = SlateColors.LightSurface,
    onSurface = SlateColors.LightTextPrimary,
    surfaceVariant = SlateColors.LightBorder,
    onSurfaceVariant = SlateColors.LightTextSecondary,
    outline = SlateColors.LightBorder,
    error = SlateColors.ErrorRed
)

@Composable
fun SlateTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) SlateDarkColorScheme else SlateLightColorScheme,
        typography = SlateTypography,
        shapes = SlateShapes,
        content = content
    )
}
