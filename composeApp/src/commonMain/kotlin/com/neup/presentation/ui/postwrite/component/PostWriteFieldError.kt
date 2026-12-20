package com.neup.presentation.ui.postwrite.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme

private object PostWriteFieldErrorDimens {
    val topPadding = 4.dp
}

@Composable
fun PostWriteFieldError(
    message: String,
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    val visibilityModifier = if (isVisible) {
        Modifier
    } else {
        Modifier
            .alpha(0f)
            .clearAndSetSemantics { }
    }

    Text(
        text = message,
        modifier = modifier
            .padding(top = PostWriteFieldErrorDimens.topPadding)
            .then(visibilityModifier),
        color = NeupTheme.colors.textError,
        style = NeupTheme.typography.bodySmBold
    )
}

@Preview
@Composable
private fun PostWriteFieldErrorPreview() {
    NeupTheme {
        Column {
            Text(text = "입력칸 자리")

            PostWriteFieldError(
                message = "소개할 대상을 적어 주세요.",
                isVisible = true
            )
        }
    }
}