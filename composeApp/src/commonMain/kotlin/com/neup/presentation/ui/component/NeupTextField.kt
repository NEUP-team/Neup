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
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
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
    onSubmit: (() -> Unit)? = null
) {
    val isSingleLine = lineLimits == TextFieldLineLimits.SingleLine
    val textStyle = type.textStyle()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(type.frameModifier()),
        contentAlignment = if (isSingleLine) Alignment.CenterStart else Alignment.TopStart
    ) {
        Text(
            text = placeholder,
            modifier = Modifier
                .padding(type.contentPadding())
                .alpha(if (state.text.isEmpty()) 1f else 0f),
            color = NeupTheme.colors.textMuted,
            maxLines = if (isSingleLine) 1 else Int.MAX_VALUE,
            style = textStyle
        )

        NeupTextInput(
            state = state,
            textStyle = textStyle,
            backgroundColor = type.backgroundColor(),
            contentPadding = type.contentPadding(),
            enabled = enabled,
            maxLength = maxLength,
            lineLimits = lineLimits,
            isDigitsOnly = isDigitsOnly,
            imeAction = imeAction,
            onSubmit = onSubmit,
            modifier = if (isSingleLine) Modifier.matchParentSize() else Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun NeupTextFieldType.textStyle(): TextStyle = when {
    this == NeupTextFieldType.BOX -> {
        NeupTheme.typography.bodyLgRegular.copy(color = NeupTheme.colors.textDefault)
    }

    this == NeupTextFieldType.LOCKED -> {
        NeupTheme.typography.bodyLgRegular.copy(color = NeupTheme.colors.textMuted)
    }

    NeupTheme.layoutType == NeupLayoutType.PHONE -> {
        NeupTheme.typography.headingMdExtraBold.copy(color = NeupTheme.colors.textDefault)
    }

    else -> NeupTheme.typography.headingLgExtraBold.copy(color = NeupTheme.colors.textDefault)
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
        }

        NeupTextFieldType.LOCKED -> {
            Modifier
                .heightIn(min = NeupTextFieldDimens.minHeight)
                .background(color = backgroundColor(), shape = shape)
        }

        NeupTextFieldType.TITLE -> {
            Modifier.drawBehind {
                val lineWidth = NeupTextFieldDimens.titleLineWidth.toPx()
                val lineTop = size.height - lineWidth
                drawRect(
                    color = lineColor,
                    topLeft = Offset(x = 0f, y = lineTop),
                    size = Size(width = size.width, height = lineWidth)
                )
            }
        }
    }
}

@Composable
private fun NeupTextFieldType.backgroundColor(): Color =
    if (this == NeupTextFieldType.LOCKED) {
        NeupTheme.colors.surfaceSubtle
    } else {
        NeupTheme.colors.surfaceDefault
    }

private fun NeupTextFieldType.contentPadding(): PaddingValues =
    if (this == NeupTextFieldType.TITLE) {
        NeupTextFieldDimens.titlePadding
    } else {
        NeupTextFieldDimens.padding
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