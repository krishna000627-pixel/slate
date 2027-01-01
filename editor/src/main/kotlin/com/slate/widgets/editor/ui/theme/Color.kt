package com.slate.widgets.editor.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object SlateColors {
    // Canvas Background — dark-first OLED
    val bgCanvas = Color(0xFF0B0A10)

    // Card Surface
    val surfaceCard = Color(0xFF16151E)

    // Elevated Sheet / Bar
    val surfaceSheet = Color(0xFF1B1A24)

    // Hairline Border
    val borderSubtle = Color.White.copy(alpha = 0.08f)

    // Primary Accent — lavender
    val accentLavender = Color(0xFFA78BFA)
    val onPrimary = Color(0xFF0E0B1A)

    // Secondary Accent — lime
    val accentLime = Color(0xFFCCFF3F)

    // Tertiary Accent — sky
    val accentSky = Color(0xFF60A5FA)

    // Error / Diff Remove
    val error = Color(0xFFF87171)
    val errorTint = Color(0xFF35191D)

    // Success / Diff Add
    val success = Color(0xFF4ADE80)
    val successTint = Color(0xFF143023)

    // Text Hierarchy
    val textPrimary = Color(0xFFF5F4F8)
    val textSecondary = Color(0xFFA4A1B5)
    val textMuted = Color(0xFF6F6C80)

    // Mesh Backdrop gradient stops
    val meshIndigo = Color(0xFF46386D)
    val meshSlate = Color(0xFF232B3A)
    val meshTeal = Color(0xFF2F595E)

    // Code surface
    val codeSurface = Color(0xFF0D0C12)

    // Surface at various elevations
    val surface = surfaceCard

    // Light mode fallback
    val lightBgCanvas = Color.White
    val lightSurfaceCard = Color(0xFFF5F4F8)
    val lightTextPrimary = Color(0xFF0B0A10)
}

object SlateDimens {
    val pillShape = 999.dp
    val cardShape = 20.dp
    val modalShape = 24.dp
    val widgetPreviewShape = 16.dp
    val collectionCardShape = 18.dp
    val splitHandleWidth = 36.dp
    val splitHandleHeight = 4.dp
    val avatarLarge = 84.dp
    val touchTargetMin = 48.dp
    val bannerHeight = 300.dp
}
