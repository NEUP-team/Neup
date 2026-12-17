package com.neup.presentation.ui.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme

private object NeupButtonDimens {
    val minHeight = 44.dp
    val horizontalPadding = 18.dp
    val radius = 12.dp
}

@Composable
fun NeupButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = NeupTheme.colors
    val typography = NeupTheme.typography

    val shape = RoundedCornerShape(NeupButtonDimens.radius)
    val contentPadding = PaddingValues(horizontal = NeupButtonDimens.horizontalPadding)

    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = NeupButtonDimens.minHeight),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primaryDefault,
            contentColor = colors.textOnPrimary
        ),
        contentPadding = contentPadding
    ) {
        Text(
            text = text,
            style = typography.bodyMdExtraBold
        )
    }
}

@Preview
@Composable
private fun NeupButtonPreview() {
    NeupTheme {
        NeupButton(
            text = "내 최애 소개하기",
            onClick = {}
        )
    }
}