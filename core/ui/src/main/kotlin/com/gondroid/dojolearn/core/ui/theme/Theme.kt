package com.gondroid.dojolearn.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = DojoLearnColors.Accent,
    background = DojoLearnColors.Background,
    surface = DojoLearnColors.BackgroundCard,
    onPrimary = DojoLearnColors.TextPrimary,
    onBackground = DojoLearnColors.TextPrimary,
    onSurface = DojoLearnColors.TextPrimary,
    error = DojoLearnColors.Warm,
)

@Composable
fun DojoLearnTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = DojoLearnTypography,
        shapes = DojoLearnShapes,
        content = content
    )
}
