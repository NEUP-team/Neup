package com.neup.presentation.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class NeupAvatarColor(
    val surface: Color,
    val text: Color
)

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
    val borderInput: Color,
    val primaryDefault: Color,
    val primarySubtle: Color,
    val primaryStrong: Color,
    val avatars: List<NeupAvatarColor>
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
    borderInput = Color(0xFF8FA39D),
    primaryDefault = Color(0xFF17614E),
    primarySubtle = Color(0xFFE3EFEA),
    primaryStrong = Color(0xFF0F4638),
    avatars = listOf(
        NeupAvatarColor(surface = Color(0xFFE9DCC9), text = Color(0xFF5A4326)),
        NeupAvatarColor(surface = Color(0xFFCFDDE8), text = Color(0xFF26425A)),
        NeupAvatarColor(surface = Color(0xFFE8D3D3), text = Color(0xFF5E2F2F)),
        NeupAvatarColor(surface = Color(0xFFE6E0C8), text = Color(0xFF514A24)),
        NeupAvatarColor(surface = Color(0xFFCFE3DA), text = Color(0xFF1F4F3F)),
        NeupAvatarColor(surface = Color(0xFFDBE5C6), text = Color(0xFF3F5120))
    )
)

internal val LocalNeupColors = staticCompositionLocalOf { LightNeupColors }