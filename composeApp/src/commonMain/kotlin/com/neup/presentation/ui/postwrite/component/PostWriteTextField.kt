package com.neup.presentation.ui.postwrite.component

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
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme

private object PostWriteTextFieldDimens {
    val minHeight = 50.dp
    val radius = 12.dp
    val borderWidth = 1.dp
    val padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
}

private const val MULTI_LINE_MIN_LINES = 5

@Composable
fun PostWriteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        textStyle = NeupTheme.typography.bodyLgRegular,
        singleLine = true,
        decorationBox = { innerTextField ->
            PostWriteTextFieldFrame(
                isEmpty = value.isEmpty(),
                placeholder = placeholder,
                contentAlignment = Alignment.CenterStart,
                innerTextField = innerTextField
            )
        }
    )
}

@Composable
fun PostWriteTextField(
    state: TextFieldState,
    placeholder: String,
    maxLength: Int,
    modifier: Modifier = Modifier
) {
    val inputTransformation = remember(maxLength) { MaxLengthTruncation(maxLength) }

    BasicTextField(
        state = state,
        modifier = modifier,
        inputTransformation = inputTransformation,
        textStyle = NeupTheme.typography.bodyLgRegular,
        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = MULTI_LINE_MIN_LINES),
        decorator = TextFieldDecorator { innerTextField ->
            PostWriteTextFieldFrame(
                isEmpty = state.text.isEmpty(),
                placeholder = placeholder,
                contentAlignment = Alignment.TopStart,
                innerTextField = innerTextField
            )
        }
    )
}

@Composable
private fun PostWriteTextFieldFrame(
    isEmpty: Boolean,
    placeholder: String,
    contentAlignment: Alignment,
    modifier: Modifier = Modifier,
    innerTextField: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(PostWriteTextFieldDimens.radius)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = PostWriteTextFieldDimens.minHeight)
            .border(
                width = PostWriteTextFieldDimens.borderWidth,
                color = NeupTheme.colors.borderInput,
                shape = shape
            )
            .padding(PostWriteTextFieldDimens.padding),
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
private fun PostWriteTextFieldPreview() {
    NeupTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PostWriteTextField(
                value = "",
                onValueChange = {},
                placeholder = "예: 뜨개질, 좋아하는 캐릭터 이름"
            )
            PostWriteTextField(
                value = "뜨개질",
                onValueChange = {},
                placeholder = "예: 뜨개질, 좋아하는 캐릭터 이름"
            )
            PostWriteTextField(
                state = rememberTextFieldState(),
                placeholder = "어디에 빠졌나요.",
                maxLength = 200
            )
        }
    }
}