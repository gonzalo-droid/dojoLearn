package com.gondroid.dojolearn.core.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object DojoLearnColors {
    // Backgrounds
    val Background = Color(0xFF0F1729)
    val BackgroundCard = Color(0xFF1A2342)
    val BackgroundCardHover = Color(0xFF1E2A4A)
    val BackgroundSurface = Color(0xFF141D35)

    // Accent
    val Accent = Color(0xFF6C63FF)
    val AccentLight = Color(0xFF8B83FF)
    val AccentSoft = Color(0xFF6C63FF).copy(alpha = 0.12f)
    val AccentGlow = Color(0xFF6C63FF).copy(alpha = 0.30f)

    // Semantic
    val Warm = Color(0xFFFF6B6B)
    val WarmSoft = Color(0xFFFF6B6B).copy(alpha = 0.12f)
    val Success = Color(0xFF4ECDC4)
    val SuccessSoft = Color(0xFF4ECDC4).copy(alpha = 0.12f)
    val Amber = Color(0xFFFFB347)
    val AmberSoft = Color(0xFFFFB347).copy(alpha = 0.12f)

    // Text
    val TextPrimary = Color(0xFFF0F0F5)
    val TextSecondary = Color(0xFF8892B0)
    val TextMuted = Color(0xFF5A6380)

    // Borders
    val Border = Color.White.copy(alpha = 0.06f)
    val BorderLight = Color.White.copy(alpha = 0.10f)

    // Gradients
    val AccentGradient = Brush.linearGradient(listOf(Color(0xFF6C63FF), Color(0xFF4158D0)))
    val SuccessGradient = Brush.linearGradient(listOf(Color(0xFF4ECDC4), Color(0xFF2C9F97)))
    val WarmGradient = Brush.linearGradient(listOf(Color(0xFFFF6B6B), Color(0xFFD44040)))
    val AmberGradient = Brush.linearGradient(listOf(Color(0xFFFFB347), Color(0xFFD4872E)))
}
