package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupAppealGuide
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.appeal_message
import com.neup.resources.post_detail_hidden_notice
import com.neup.resources.post_detail_under_review_appeal
import com.neup.resources.post_detail_under_review_notice
import com.neup.resources.post_hidden_badge
import org.jetbrains.compose.resources.stringResource

private object PostHiddenNoticeDimens {
    val radius = 14.dp
    val padding = 16.dp
    val spacing = 8.dp
}

@Composable
fun PostHiddenNotice(
    isUnderReview: Boolean,
    onContactCopyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(PostHiddenNoticeDimens.radius)
    val appealRes = if (isUnderReview) {
        Res.string.post_detail_under_review_appeal
    } else {
        Res.string.appeal_message
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = NeupTheme.colors.surfaceSubtle, shape = shape)
            .padding(PostHiddenNoticeDimens.padding),
        verticalArrangement = Arrangement.spacedBy(PostHiddenNoticeDimens.spacing)
    ) {
        Text(
            text = stringResource(Res.string.post_hidden_badge),
            color = NeupTheme.colors.textDefault,
            style = NeupTheme.typography.bodyMdBold
        )
        if (isUnderReview) {
            Text(
                text = stringResource(Res.string.post_detail_under_review_notice),
                color = NeupTheme.colors.textSubtle,
                style = NeupTheme.typography.bodyMdRegular
            )
        }

        Text(
            text = stringResource(Res.string.post_detail_hidden_notice),
            color = NeupTheme.colors.textSubtle,
            style = NeupTheme.typography.bodyMdRegular
        )

        NeupAppealGuide(
            message = stringResource(appealRes),
            onCopyClick = onContactCopyClick
        )
    }
}

@Preview(name = "내린 글")
@Composable
private fun PostHiddenNoticePreview() {
    NeupTheme {
        PostHiddenNotice(
            isUnderReview = false,
            onContactCopyClick = {}
        )
    }
}

@Preview(name = "확인 중인 글")
@Composable
private fun PostHiddenNoticeUnderReviewPreview() {
    NeupTheme {
        PostHiddenNotice(
            isUnderReview = true,
            onContactCopyClick = {}
        )
    }
}