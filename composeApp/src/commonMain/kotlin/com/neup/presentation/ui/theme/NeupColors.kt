package com.neup.presentation.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class NeupColors(
    val surfaceDefault: Color,
    val surfaceInverse: Color,
    val textDefault: Color,
    val textSubtle: Color,
    val textMuted: Color,
    val textOnPrimary: Color,
    val textInverse: Color,
    val borderDefault: Color,
    val primaryDefault: Color
)

internal val LightNeupColors = NeupColors(
    surfaceDefault = Color(0xFFFFFFFF),
    surfaceInverse = Color(0xFF1B1B1F),
    textDefault = Color(0xFF1B1B1F),
    textSubtle = Color(0xFF3F3F4A),
    textMuted = Color(0xFF5A5A66),
    textOnPrimary = Color(0xFFFFFFFF),
    textInverse = Color(0xFFFFFFFF),
    borderDefault = Color(0xFFE4E4EA),
    primaryDefault = Color(0xFFC2185B)
)

internal val LocalNeupColors = staticCompositionLocalOf { LightNeupColors }