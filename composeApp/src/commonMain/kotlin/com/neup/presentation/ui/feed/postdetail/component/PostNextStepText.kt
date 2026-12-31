package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.post_detail_next_step_empty
import com.neup.resources.post_detail_next_step_title
import org.jetbrains.compose.resources.stringResource

private const val TITLE_SEPARATOR = " "

@Composable
fun PostNextStepText(
    nextStep: String?,
    modifier: Modifier = Modifier
) {
    val title = stringResource(Res.string.post_detail_next_step_title)

    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val textStyle = if (isPhone) {
        NeupTheme.typography.bodyLgRegular
    } else {
        NeupTheme.typography.bodyXlRegular
    }

    if (nextStep == null) {
        PostEmptyText(
            text = stringResource(Res.string.post_detail_next_step_empty),
            modifier = modifier
        )
    } else {
        SelectionContainer(modifier = modifier) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(title) }
                    append(TITLE_SEPARATOR)
                    append(nextStep)
                },
                style = textStyle
            )
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun PostNextStepTextWebPreview() {
    NeupTheme {
        PostNextStepText(nextStep = DummyData.dummyPostDetail.nextStep)
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostNextStepTextPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostNextStepText(nextStep = DummyData.dummyPostDetail.nextStep)
    }
}

@Preview(name = "비어 있음")
@Composable
private fun PostNextStepTextEmptyPreview() {
    NeupTheme {
        PostNextStepText(nextStep = null)
    }
}