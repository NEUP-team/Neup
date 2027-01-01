package com.neup.presentation.ui.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.HtmlElementView
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.placeBehindCanvas
import com.neup.presentation.util.placeInFrontOfCanvas
import kotlin.math.ceil

@Composable
actual fun NeupTextInput(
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
    modifier: Modifier
) {
    val overlayState = LocalNeupOverlayState.current
    val overlayLevel = LocalNeupOverlayLevel.current
    val caretColor = NeupTheme.colors.primaryDefault

    var bounds by remember { mutableStateOf(Rect.Zero) }
    val webTextInput = remember(state, maxLength, lineLimits, isDigitsOnly) {
        WebTextInput(
            isSingleLine = lineLimits == TextFieldLineLimits.SingleLine,
            maxLength = maxLength,
            isDigitsOnly = isDigitsOnly,
            onTextChange = { text -> state.setTextAndPlaceCursorAtEnd(text) }
        )
    }

    val isBehindCanvas = !enabled || overlayState.isCovering(bounds = bounds, level = overlayLevel)
    val isTextVisibleBehind = isBehindCanvas && state.text.isNotEmpty()
    val heightModifier = when (lineLimits) {
        is TextFieldLineLimits.MultiLine -> {
            val minHeight = textStyle.minHeight(
                minLines = lineLimits.minHeightInLines,
                contentPadding = contentPadding
            )
            Modifier.height(maxOf(minHeight, webTextInput.contentHeight.dp))
        }

        else -> Modifier
    }

    HtmlElementView(
        factory = { webTextInput.element },
        modifier = modifier
            .then(heightModifier)
            .onFocusChanged { focusState -> if (!focusState.hasFocus) webTextInput.blur() }
            .onSizeChanged { webTextInput.measure() }
            .onGloballyPositioned { coordinates -> bounds = coordinates.boundsInWindow() }
            .drawBehind {
                if (!isTextVisibleBehind) return@drawBehind

                val left = contentPadding.calculateLeftPadding(LayoutDirection.Ltr).toPx()
                val top = contentPadding.calculateTopPadding().toPx()
                val right = contentPadding.calculateRightPadding(LayoutDirection.Ltr).toPx()
                val bottom = contentPadding.calculateBottomPadding().toPx()
                val textSize = Size(
                    width = size.width - left - right,
                    height = size.height - top - bottom
                )
                // 뒤로 간 입력 칸의 글자가 비치도록 캔버스의 그 자리를 비운다
                drawRect(
                    color = Color.Transparent,
                    topLeft = Offset(x = left, y = top),
                    size = textSize,
                    blendMode = BlendMode.Clear
                )
            },
        update = { element ->
            webTextInput.applyStyle(
                textStyle = textStyle,
                caretColor = caretColor,
                backgroundColor = if (isBehindCanvas) backgroundColor else Color.Transparent,
                contentPadding = contentPadding
            )
            webTextInput.setSubmit(imeAction = imeAction, onSubmit = onSubmit)
            webTextInput.setEnabled(enabled)
            webTextInput.setText(state.text.toString())
            if (isBehindCanvas) element.placeBehindCanvas() else element.placeInFrontOfCanvas()
        }
    )
}

private fun TextStyle.minHeight(minLines: Int, contentPadding: PaddingValues): Dp {
    val textHeight = ceil(fontSize.value * lineHeight.value * minLines).dp
    val topPadding = contentPadding.calculateTopPadding()
    val bottomPadding = contentPadding.calculateBottomPadding()
    return textHeight + topPadding + bottomPadding
}