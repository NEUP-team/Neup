package com.neup.presentation.ui.component

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object NeupTextFieldDimens {
    val minHeight = 50.dp
    val radius = 12.dp
    val borderWidth = 1.dp
    val padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    val titleLineWidth = 2.dp
    val titlePadding = PaddingValues(top = 2.dp, bottom = 8.dp)
}

enum class NeupTextFieldType {
    BOX,
    LOCKED,
    TITLE
}

@Composable
fun NeupTextField(
    state: TextFieldState,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    type: NeupTextFieldType = NeupTextFieldType.BOX,
    maxLength: Int? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.SingleLine,
    isDigitsOnly: Boolean = false,
    imeAction: ImeAction = ImeAction.Go,
    onKeyboardAction: KeyboardActionHandler? = null
) {
    val inputTransformation = remember(maxLength, isDigitsOnly) {
        val digitsOnly = if (isDigitsOnly) DigitsOnlyFilter else InputTransformation
        if (maxLength == null) digitsOnly else digitsOnly.then(MaxLengthTruncation(maxLength))
    }
    val keyboardOptions = KeyboardOptions(
        keyboardType = if (isDigitsOnly) KeyboardType.Number else KeyboardType.Unspecified,
        imeAction = if (onKeyboardAction == null) ImeAction.Unspecified else imeAction
    )
    val contentAlignment = if (lineLimits == TextFieldLineLimits.SingleLine) {
        Alignment.CenterStart
    } else {
        Alignment.TopStart
    }
    val textStyle = type.textStyle()

    BasicTextField(
        state = state,
        modifier = modifier,
        enabled = enabled,
        inputTransformation = inputTransformation,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = lineLimits,
        onTextLayout = { getResult -> val _ = getResult() },
        decorator = TextFieldDecorator { innerTextField ->
            NeupTextFieldFrame(
                isEmpty = state.text.isEmpty(),
                placeholder = placeholder,
                type = type,
                textStyle = textStyle,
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
    type: NeupTextFieldType,
    textStyle: TextStyle,
    contentAlignment: Alignment,
    modifier: Modifier = Modifier,
    innerTextField: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(type.frameModifier()),
        contentAlignment = contentAlignment
    ) {
        if (isEmpty) {
            Text(
                text = placeholder,
                color = NeupTheme.colors.textMuted,
                style = textStyle
            )
        }
        innerTextField()
    }
}

@Composable
private fun NeupTextFieldType.textStyle(): TextStyle = when {
    this == NeupTextFieldType.BOX -> NeupTheme.typography.bodyLgRegular

    this == NeupTextFieldType.LOCKED -> {
        NeupTheme.typography.bodyLgRegular.copy(color = NeupTheme.colors.textMuted)
    }

    NeupTheme.layoutType == NeupLayoutType.PHONE -> NeupTheme.typography.headingMdExtraBold

    else -> NeupTheme.typography.headingLgExtraBold
}

@Composable
private fun NeupTextFieldType.frameModifier(): Modifier {
    val lineColor = NeupTheme.colors.primaryDefault
    val shape = RoundedCornerShape(NeupTextFieldDimens.radius)

    return when (this) {
        NeupTextFieldType.BOX -> {
            Modifier
                .heightIn(min = NeupTextFieldDimens.minHeight)
                .border(
                    width = NeupTextFieldDimens.borderWidth,
                    color = NeupTheme.colors.borderInput,
                    shape = shape
                )
                .padding(NeupTextFieldDimens.padding)
        }

        NeupTextFieldType.LOCKED -> {
            Modifier
                .heightIn(min = NeupTextFieldDimens.minHeight)
                .background(color = NeupTheme.colors.surfaceSubtle, shape = shape)
                .padding(NeupTextFieldDimens.padding)
        }

        NeupTextFieldType.TITLE -> {
            Modifier
                .drawBehind {
                    val lineWidth = NeupTextFieldDimens.titleLineWidth.toPx()
                    val lineTop = size.height - lineWidth
                    drawRect(
                        color = lineColor,
                        topLeft = Offset(x = 0f, y = lineTop),
                        size = Size(width = size.width, height = lineWidth)
                    )
                }
                .padding(NeupTextFieldDimens.titlePadding)
        }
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
            NeupTextField(
                state = rememberTextFieldState("뜨개질"),
                placeholder = "무엇을 소개하나요",
                type = NeupTextFieldType.TITLE
            )
            NeupTextField(
                state = rememberTextFieldState("뜨개구리"),
                placeholder = "2~12자, 한글·영문·숫자·밑줄(_)",
                enabled = false,
                type = NeupTextFieldType.LOCKED
            )
        }
    }
}