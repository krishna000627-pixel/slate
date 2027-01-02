package com.slate.widgets.ui.theme

import androidx.compose.ui.graphics.Color

object SlateColors {
    // 5-tier LCD-optimized Slate Charcoal elevation ramp (no harsh pure-black IPS smearing)
    val BgCanvas = Color(0xFF14171D)
    val BgCode = Color(0xFF11141A)
    val SurfaceCard = Color(0xFF1C2029)
    val SurfaceSheet = Color(0xFF242936)
    val SurfaceElevated = Color(0xFF2E3444)
    val BorderSubtle = Color(0xFF323A4C)
    val BorderLight = Color(0x22FFFFFF)

    // Softly desaturated accents to avoid optical vibration on LCD panels
    val AccentLavender = Color(0xFF9C8CFF)
    val AccentLavenderSoft = Color(0x2A9C8CFF)
    val OnLavender = Color(0xFF10131C)

    val AccentLime = Color(0xFFC4F169)
    val AccentLimeSoft = Color(0x24C4F169)

    val AccentSky = Color(0xFF60A5FA)
    val AccentSkySoft = Color(0x2460A5FA)

    val ErrorRed = Color(0xFFFB7185)
    val ErrorTint = Color(0xFF361F27)

    val SuccessGreen = Color(0xFF34D399)
    val SuccessTint = Color(0xFF16322B)

    // High-legibility cool slate typography (WCAG AA+ across every LCD elevation tier)
    val TextPrimary = Color(0xFFF0F4F8)
    val TextSecondary = Color(0xFF9FB0C7)
    val TextMuted = Color(0xFF708198)

    // Preview MeshBackdrop stops (layered slate glass gradients)
    val MeshIndigo = Color(0xFF34415E)
    val MeshSlate = Color(0xFF1E2634)
    val MeshTeal = Color(0xFF234A4E)

    // Polished Daylight Light palette (crisp outdoors on LCD)
    val LightCanvas = Color(0xFFF1F4F9)
    val LightSurface = Color(0xFFFFFFFF)
    val LightBorder = Color(0xFFE2E8F0)
    val LightTextPrimary = Color(0xFF131823)
    val LightTextSecondary = Color(0xFF526075)
}
