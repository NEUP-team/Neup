package com.neup.presentation.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme

private object NeupButtonDimens {
    val minHeight = 44.dp
    val horizontalPadding = 18.dp
    val radius = 12.dp
    val borderWidth = 1.dp
}

private const val DISABLED_CONTENT_ALPHA = 0.5f

enum class NeupButtonColor {
    PRIMARY,
    SECONDARY,
    SELECTED,
    SUBTLE
}

@Composable
fun NeupButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: NeupButtonColor = NeupButtonColor.PRIMARY,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(NeupButtonDimens.radius)
    val contentPadding = PaddingValues(horizontal = NeupButtonDimens.horizontalPadding)
    val contentColor = when (color) {
        NeupButtonColor.PRIMARY -> NeupTheme.colors.textOnPrimary
        NeupButtonColor.SECONDARY,
        NeupButtonColor.SELECTED,
        NeupButtonColor.SUBTLE -> NeupTheme.colors.textDefault
    }
    val border = when (color) {
        NeupButtonColor.PRIMARY, NeupButtonColor.SUBTLE -> null

        NeupButtonColor.SECONDARY, NeupButtonColor.SELECTED -> {
            BorderStroke(
                width = NeupButtonDimens.borderWidth,
                color = NeupTheme.colors.borderStrong
            )
        }
    }

    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = NeupButtonDimens.minHeight),
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = color.containerColor(),
            contentColor = contentColor,
            disabledContainerColor = color.containerColor(),
            disabledContentColor = contentColor.copy(alpha = DISABLED_CONTENT_ALPHA)
        ),
        border = border,
        contentPadding = contentPadding
    ) {
        Text(
            text = text,
            style = NeupTheme.typography.bodyMdExtraBold
        )
    }
}

@Composable
private fun NeupButtonColor.containerColor(): Color = when (this) {
    NeupButtonColor.PRIMARY -> NeupTheme.colors.primaryDefault
    NeupButtonColor.SECONDARY -> NeupTheme.colors.surfaceDefault
    NeupButtonColor.SELECTED -> NeupTheme.colors.surfaceSelected
    NeupButtonColor.SUBTLE -> NeupTheme.colors.surfaceSubtle
}

@Preview(name = "기본")
@Composable
private fun NeupButtonPrimaryPreview() {
    NeupTheme {
        NeupButton(
            text = "내 최애 소개하기",
            onClick = {}
        )
    }
}

@Preview(name = "보조")
@Composable
private fun NeupButtonSecondaryPreview() {
    NeupTheme {
        NeupButton(
            text = "조건 지우기",
            onClick = {},
            color = NeupButtonColor.SECONDARY
        )
    }
}

@Preview(name = "선택됨")
@Composable
private fun NeupButtonSelectedPreview() {
    NeupTheme {
        NeupButton(
            text = "담아 둠",
            onClick = {},
            color = NeupButtonColor.SELECTED
        )
    }
}

@Preview(name = "연한 바탕")
@Composable
private fun NeupButtonSubtlePreview() {
    NeupTheme {
        NeupButton(
            text = "취소",
            onClick = {},
            color = NeupButtonColor.SUBTLE
        )
    }
}