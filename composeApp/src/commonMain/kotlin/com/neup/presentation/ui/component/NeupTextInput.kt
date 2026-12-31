package com.neup.presentation.ui.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction

@Composable
expect fun NeupTextInput(
    state: TextFieldState,
    textStyle: TextStyle,
    backgroundColor: Color,
    contentPadding: PaddingValues,
    enabled: Boolean,
    maxLength: Int?,
    lineLimits: TextFieldLineLimits,
    isDigitsOnly: Boolean,
    imeAction: ImeAction,
    onSubmit: (() -> Unit)?,
    modifier: Modifier = Modifier
)

internal fun String.toAllowedInput(maxLength: Int?, isDigitsOnly: Boolean): String {
    val allowedText = if (isDigitsOnly) filter { char -> char in '0'..'9' } else this
    return maxLength?.let(allowedText::take) ?: allowedText
}