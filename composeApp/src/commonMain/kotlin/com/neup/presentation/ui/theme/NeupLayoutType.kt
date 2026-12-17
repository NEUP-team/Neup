package com.neup.presentation.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private object NeupLayoutTypeDimens {
    val webMinWidth = 600.dp
}

enum class NeupLayoutType {
    PHONE,
    WEB;

    companion object {
        fun from(width: Dp): NeupLayoutType =
            if (width < NeupLayoutTypeDimens.webMinWidth) PHONE else WEB
    }
}

internal val LocalNeupLayoutType = staticCompositionLocalOf { NeupLayoutType.WEB }