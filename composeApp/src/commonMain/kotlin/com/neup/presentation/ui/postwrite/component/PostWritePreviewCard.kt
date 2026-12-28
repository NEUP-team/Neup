package com.neup.presentation.ui.postwrite.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.component.PostLead
import com.neup.presentation.ui.feed.component.PostReason
import com.neup.presentation.ui.feed.component.PostTitle
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.afterFirstSentence
import com.neup.resources.Res
import com.neup.resources.post_write_preview_reason_empty
import com.neup.resources.post_write_preview_subject_name_empty
import org.jetbrains.compose.resources.stringResource

private object PostWritePreviewCardDimens {
    val radius = 16.dp
    val borderWidth = 1.dp
    val padding = 16.dp
    val spacing = 14.dp
}

@Composable
fun PostWritePreviewCard(
    authorNickname: String,
    subjectName: String,
    reason: String,
    hooks: List<PostHook>,
    modifier: Modifier = Modifier
) {
    val emptySubjectName = stringResource(Res.string.post_write_preview_subject_name_empty)
    val emptyReason = stringResource(Res.string.post_write_preview_reason_empty)

    val shape = RoundedCornerShape(PostWritePreviewCardDimens.radius)
    val previewReason = reason.ifBlank { emptyReason }

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .border(
                    width = PostWritePreviewCardDimens.borderWidth,
                    color = NeupTheme.colors.borderDefault,
                    shape = shape
                )
                .padding(PostWritePreviewCardDimens.padding),
            verticalArrangement = Arrangement.spacedBy(PostWritePreviewCardDimens.spacing)
        ) {
            PostTitle(
                authorNickname = authorNickname,
                subjectName = subjectName.ifBlank { emptySubjectName }
            )

            PostLead(reason = previewReason)

            PostReason(
                reason = previewReason.afterFirstSentence(),
                hooks = hooks
            )
        }
    }
}

@Preview(name = "빈 폼")
@Composable
private fun PostWritePreviewCardEmptyPreview() {
    NeupTheme {
        PostWritePreviewCard(
            authorNickname = "새벽",
            subjectName = "",
            reason = "",
            hooks = emptyList()
        )
    }
}

@Preview(name = "입력")
@Composable
private fun PostWritePreviewCardFilledPreview() {
    val post = DummyData.dummyPosts.first()

    NeupTheme {
        PostWritePreviewCard(
            authorNickname = post.authorNickname,
            subjectName = post.subjectName,
            reason = post.reason,
            hooks = post.hooks
        )
    }
}