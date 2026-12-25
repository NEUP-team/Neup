package com.neup.presentation.ui.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.then
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme

private object NeupTextFieldDimens {
    val minHeight = 50.dp
    val radius = 12.dp
    val borderWidth = 1.dp
    val padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
}

@Composable
fun NeupTextField(
    state: TextFieldState,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxLength: Int? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.SingleLine,
    isDigitsOnly: Boolean = false,
    onKeyboardAction: KeyboardActionHandler? = null
) {
    val inputTransformation = remember(maxLength, isDigitsOnly) {
        val digitsOnly = if (isDigitsOnly) DigitsOnlyFilter else InputTransformation
        if (maxLength == null) digitsOnly else digitsOnly.then(MaxLengthTruncation(maxLength))
    }
    val keyboardOptions = KeyboardOptions(
        keyboardType = if (isDigitsOnly) KeyboardType.Number else KeyboardType.Unspecified,
        imeAction = if (onKeyboardAction == null) ImeAction.Unspecified else ImeAction.Go
    )
    val contentAlignment = if (lineLimits == TextFieldLineLimits.SingleLine) {
        Alignment.CenterStart
    } else {
        Alignment.TopStart
    }

    BasicTextField(
        state = state,
        modifier = modifier,
        enabled = enabled,
        inputTransformation = inputTransformation,
        textStyle = NeupTheme.typography.bodyLgRegular,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = lineLimits,
        onTextLayout = { getResult -> val _ = getResult() },
        decorator = TextFieldDecorator { innerTextField ->
            NeupTextFieldFrame(
                isEmpty = state.text.isEmpty(),
                placeholder = placeholder,
                contentAlignment = contentAlignment,
                innerTextField = innerTextField
            )
        }
    )
}

@Composable
private fun NeupTextFieldFrame(
    isEmpty: Boolean,
    placeholder: String,
    contentAlignment: Alignment,
    modifier: Modifier = Modifier,
    innerTextField: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(NeupTextFieldDimens.radius)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = NeupTextFieldDimens.minHeight)
            .border(
                width = NeupTextFieldDimens.borderWidth,
                color = NeupTheme.colors.borderInput,
                shape = shape
            )
            .padding(NeupTextFieldDimens.padding),
        contentAlignment = contentAlignment
    ) {
        if (isEmpty) {
            Text(
                text = placeholder,
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.bodyLgRegular
            )
        }
        innerTextField()
    }
}

private object DigitsOnlyFilter : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        val digits = asCharSequence().filter { char -> char in '0'..'9' }
        if (digits.length == length) return

        replace(start = 0, end = length, text = digits)
    }
}

private class MaxLengthTruncation(private val maxLength: Int) : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        val overflowLength = length - maxLength
        if (overflowLength <= 0) return

        val insertedEnd = selection.end
        val truncateStart = (insertedEnd - overflowLength).coerceAtLeast(0)
        replace(start = truncateStart, end = insertedEnd, text = "")
    }
}

@Preview
@Composable
private fun NeupTextFieldPreview() {
    NeupTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NeupTextField(
                state = rememberTextFieldState(),
                placeholder = "예: 뜨개질, 좋아하는 캐릭터 이름"
            )
            NeupTextField(
                state = rememberTextFieldState("뜨개질"),
                placeholder = "예: 뜨개질, 좋아하는 캐릭터 이름"
            )
            NeupTextField(
                state = rememberTextFieldState(),
                placeholder = "어디에 빠졌나요.",
                maxLength = 200,
                lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 5)
            )
        }
    }
}