package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupTextField
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiState
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.post_detail_comment_placeholder
import com.neup.resources.post_write_submit
import org.jetbrains.compose.resources.stringResource

private const val COMMENT_MIN_LINES = 2

private object PostCommentFormDimens {
    val spacing = 8.dp
}

@Composable
fun PostCommentForm(
    fieldState: TextFieldState,
    isSubmitEnabled: Boolean,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PostCommentFormDimens.spacing),
        horizontalAlignment = Alignment.End
    ) {
        NeupTextField(
            state = fieldState,
            placeholder = stringResource(Res.string.post_detail_comment_placeholder),
            modifier = Modifier.fillMaxWidth(),
            maxLength = PostDetailUiState.COMMENT_MAX_LENGTH,
            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = COMMENT_MIN_LINES)
        )

        NeupButton(
            text = stringResource(Res.string.post_write_submit),
            onClick = onSubmitClick,
            enabled = isSubmitEnabled
        )
    }
}

@Preview(name = "입력 전")
@Composable
private fun PostCommentFormEmptyPreview() {
    val fieldState = rememberTextFieldState()

    NeupTheme {
        PostCommentForm(
            fieldState = fieldState,
            isSubmitEnabled = false,
            onSubmitClick = {}
        )
    }
}

@Preview(name = "입력함")
@Composable
private fun PostCommentFormFilledPreview() {
    val fieldState = rememberTextFieldState("저도 이 글 덕분에 뜨개질에 빠졌어요")

    NeupTheme {
        PostCommentForm(
            fieldState = fieldState,
            isSubmitEnabled = true,
            onSubmitClick = {}
        )
    }
}