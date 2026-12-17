package com.neup.presentation.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

object NeupTheme {
    val colors: NeupColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNeupColors.current

    val typography: NeupTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalNeupTypography.current
}

@Composable
fun NeupTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalNeupColors provides LightNeupColors,
        LocalNeupTypography provides DefaultNeupTypography,
        LocalContentColor provides LightNeupColors.textDefault,
        content = content
    )
}