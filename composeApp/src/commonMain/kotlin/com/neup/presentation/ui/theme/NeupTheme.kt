package com.neup.presentation.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.neup.resources.Res
import com.neup.resources.ibm_plex_sans_kr_bold
import com.neup.resources.ibm_plex_sans_kr_regular
import org.jetbrains.compose.resources.Font

object NeupTheme {
    val colors: NeupColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNeupColors.current

    val typography: NeupTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalNeupTypography.current

    val layoutType: NeupLayoutType
        @Composable
        @ReadOnlyComposable
        get() = LocalNeupLayoutType.current
}

@Composable
fun NeupTheme(
    layoutType: NeupLayoutType = NeupLayoutType.WEB,
    content: @Composable () -> Unit
) {
    val regularFont = Font(resource = Res.font.ibm_plex_sans_kr_regular, weight = FontWeight.Normal)
    val boldFont = Font(resource = Res.font.ibm_plex_sans_kr_bold, weight = FontWeight.Bold)

    val typography = remember(regularFont, boldFont) {
        neupTypography(FontFamily(regularFont, boldFont))
    }

    CompositionLocalProvider(
        LocalNeupColors provides LightNeupColors,
        LocalNeupTypography provides typography,
        LocalNeupLayoutType provides layoutType,
        LocalContentColor provides LightNeupColors.textDefault,
        content = content
    )
}