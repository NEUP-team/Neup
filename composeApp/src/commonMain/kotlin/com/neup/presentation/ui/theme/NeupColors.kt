package com.neup.presentation.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class NeupColors(
    val surfaceDefault: Color,
    val surfaceInverse: Color,
    val surfaceSubtle: Color,
    val surfaceSelected: Color,
    val textDefault: Color,
    val textSubtle: Color,
    val textMuted: Color,
    val textOnPrimary: Color,
    val textInverse: Color,
    val textError: Color,
    val borderDefault: Color,
    val borderStrong: Color,
    val borderTag: Color,
    val borderInput: Color,
    val primaryDefault: Color,
    val primarySubtle: Color,
    val primaryStrong: Color,
    val categoryIdolSurface: Color,
    val categoryIdolText: Color,
    val categoryCharacterSurface: Color,
    val categoryCharacterText: Color,
    val categoryHobbySurface: Color,
    val categoryHobbyText: Color,
    val categoryGoodsSurface: Color,
    val categoryGoodsText: Color
)

internal val LightNeupColors = NeupColors(
    surfaceDefault = Color(0xFFFFFFFF),
    surfaceInverse = Color(0xFF17211E),
    surfaceSubtle = Color(0xFFEFF4F2),
    surfaceSelected = Color(0xFFEFF4F2),
    textDefault = Color(0xFF17211E),
    textSubtle = Color(0xFF3D4845),
    textMuted = Color(0xFF5C6965),
    textOnPrimary = Color(0xFFFFFFFF),
    textInverse = Color(0xFFFFFFFF),
    textError = Color(0xFFB3261E),
    borderDefault = Color(0xFFE1E7E5),
    borderStrong = Color(0xFFC9D3D0),
    borderTag = Color(0xFFD5DDDA),
    borderInput = Color(0xFF8FA39D),
    primaryDefault = Color(0xFF17614E),
    primarySubtle = Color(0xFFE3EFEA),
    primaryStrong = Color(0xFF0F4638),
    categoryIdolSurface = Color(0xFFFFE3EC),
    categoryIdolText = Color(0xFFA3154A),
    categoryCharacterSurface = Color(0xFFE3ECFF),
    categoryCharacterText = Color(0xFF1F3FA3),
    categoryHobbySurface = Color(0xFFE5F5E9),
    categoryHobbyText = Color(0xFF1E6B34),
    categoryGoodsSurface = Color(0xFFFFF1D6),
    categoryGoodsText = Color(0xFF8A5200)
)

internal val LocalNeupColors = staticCompositionLocalOf { LightNeupColors }