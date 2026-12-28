package com.neup.presentation.ui.postwrite.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupAvatar
import com.neup.presentation.ui.component.NeupFieldError
import com.neup.presentation.ui.component.NeupTextField
import com.neup.presentation.ui.component.NeupTextFieldType
import com.neup.presentation.ui.postwrite.model.PostWriteUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.post_author_favorite
import com.neup.resources.post_write_subject_name_error
import com.neup.resources.post_write_subject_name_placeholder
import org.jetbrains.compose.resources.stringResource

private object PostWriteSubjectFieldDimens {
    val spacing = 12.dp
}

@Composable
fun PostWriteSubjectField(
    state: TextFieldState,
    authorNickname: String,
    isErrorVisible: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(PostWriteSubjectFieldDimens.spacing)
    ) {
        NeupAvatar(nickname = authorNickname)

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.post_author_favorite, authorNickname),
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.bodySmRegular
            )

            NeupTextField(
                state = state,
                placeholder = stringResource(Res.string.post_write_subject_name_placeholder),
                type = NeupTextFieldType.TITLE,
                maxLength = PostWriteUiState.SUBJECT_NAME_MAX_LENGTH
            )

            NeupFieldError(
                message = stringResource(Res.string.post_write_subject_name_error),
                isVisible = isErrorVisible
            )
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun PostWriteSubjectFieldWebPreview() {
    NeupTheme {
        PostWriteSubjectField(
            state = rememberTextFieldState("필름 카메라"),
            authorNickname = "새벽",
            isErrorVisible = false
        )
    }
}

@Preview(name = "휴대폰 오류")
@Composable
private fun PostWriteSubjectFieldPhoneErrorPreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostWriteSubjectField(
            state = rememberTextFieldState(),
            authorNickname = "새벽",
            isErrorVisible = true
        )
    }
}