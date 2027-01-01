package com.slate.widgets.editor.ui.theme

import androidx.compose.foundation.text.FontFamily
import androidx.compose.ui.text.FontStyle
import androidx.compose.ui.text.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Unit

object SlateType {
    // Plus Jakarta Sans / Inter for UI, JetBrains Mono for code
    val uiFontFamily = FontFamily("Plus Jakarta Sans", "Inter")
    val codeFontFamily = FontFamily("JetBrains Mono")

    // Headlines — bold tight-tracked 22–28.sp
    val headlineLarge = TextStyle(
        fontFamily = uiFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        letterSpacing = (-0.25).sp,
        color = SlateColors.textPrimary
    )
    val headlineMedium = TextStyle(
        fontFamily = uiFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        letterSpacing = (-0.2).sp,
        color = SlateColors.textPrimary
    )

    // Labels — crisp 12–14.sp
    val labelLarge = TextStyle(
        fontFamily = uiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        letterSpacing = 0.1.sp,
        color = SlateColors.textSecondary
    )
    val labelMedium = TextStyle(
        fontFamily = uiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.1.sp,
        color = SlateColors.textMuted
    )

    // Body
    val bodyLarge = TextStyle(
        fontFamily = uiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = SlateColors.textPrimary
    )
    val bodyMedium = TextStyle(
        fontFamily = uiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = SlateColors.textSecondary
    )

    // Code / mono — JetBrains Mono with tabular numerals
    val codeLarge = TextStyle(
        fontFamily = codeFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = SlateColors.accentLime
    )
    val codeMedium = TextStyle(
        fontFamily = codeFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        color = SlateColors.textSecondary
    )
    val codeToken = TextStyle(
        fontFamily = codeFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = SlateColors.accentLime
    )
}
