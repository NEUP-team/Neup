package com.neup.presentation.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.neup.presentation.ui.theme.NeupTheme

@Composable
fun NeupTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Text(
        text = text,
        modifier = modifier.clickable(
            interactionSource = null,
            indication = null,
            enabled = enabled,
            onClick = onClick
        ),
        color = NeupTheme.colors.textMuted,
        style = NeupTheme.typography.captionLgExtraBold
    )
}

@Preview
@Composable
private fun NeupTextButtonPreview() {
    NeupTheme {
        NeupTextButton(
            text = "지우기",
            onClick = {}
        )
    }
}