package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.postdetail.model.PostCommentUiModel
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatRelativeTime
import com.neup.resources.Res
import com.neup.resources.post_detail_comment_author_badge
import com.neup.resources.post_detail_comment_delete
import com.neup.resources.post_detail_comment_thanks_badge
import com.neup.resources.post_detail_report_button
import com.neup.resources.post_detail_report_done
import org.jetbrains.compose.resources.stringResource

private object PostCommentItemDimens {
    val spacing = 4.dp
    val headerSpacing = 6.dp
    val badgeRadius = 10.dp
    val badgePadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
}

@Composable
fun PostCommentItem(
    comment: PostCommentUiModel,
    isReported: Boolean,
    onDeleteClick: () -> Unit,
    onReportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val actionTextRes = when {
        comment.isMine -> Res.string.post_detail_comment_delete
        isReported -> Res.string.post_detail_report_done
        else -> Res.string.post_detail_report_button
    }
    val onActionClick = if (comment.isMine) onDeleteClick else onReportClick

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PostCommentItemDimens.spacing)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(PostCommentItemDimens.headerSpacing),
            verticalArrangement = Arrangement.spacedBy(PostCommentItemDimens.spacing),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = comment.authorNickname,
                style = NeupTheme.typography.bodyMdBold
            )

            if (comment.isPostAuthor) {
                PostCommentBadge(
                    text = stringResource(Res.string.post_detail_comment_author_badge),
                    containerColor = NeupTheme.colors.surfaceSubtle,
                    contentColor = NeupTheme.colors.textSubtle
                )
            }

            if (comment.hasSentThanks) {
                PostCommentBadge(
                    text = stringResource(Res.string.post_detail_comment_thanks_badge),
                    containerColor = NeupTheme.colors.primarySubtle,
                    contentColor = NeupTheme.colors.primaryStrong
                )
            }

            Text(
                text = formatRelativeTime(comment.createdAt),
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.captionLgRegular
            )
            Text(
                text = stringResource(actionTextRes),
                modifier = Modifier.clickable(
                    interactionSource = null,
                    indication = null,
                    enabled = !isReported,
                    onClick = onActionClick
                ),
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.captionLgExtraBold
            )
        }

        Text(
            text = comment.content,
            style = NeupTheme.typography.bodyMdRegular
        )
    }
}

@Composable
private fun PostCommentBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier
            .clip(RoundedCornerShape(PostCommentItemDimens.badgeRadius))
            .background(containerColor)
            .padding(PostCommentItemDimens.badgePadding),
        color = contentColor,
        style = NeupTheme.typography.captionMdBold
    )
}

@Preview(name = "웹사이트")
@Composable
private fun PostCommentItemWebPreview() {
    NeupTheme {
        PostCommentItem(
            comment = DummyData.dummyPostComments.items.first(),
            isReported = false,
            onDeleteClick = {},
            onReportClick = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostCommentItemPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostCommentItem(
            comment = DummyData.dummyPostComments.items.first(),
            isReported = false,
            onDeleteClick = {},
            onReportClick = {}
        )
    }
}

@Preview(name = "신고함")
@Composable
private fun PostCommentItemReportedPreview() {
    NeupTheme {
        PostCommentItem(
            comment = DummyData.dummyPostComments.items.first(),
            isReported = true,
            onDeleteClick = {},
            onReportClick = {}
        )
    }
}

@Preview(name = "내 댓글")
@Composable
private fun PostCommentItemMinePreview() {
    val comment = DummyData.dummyPostComments.items.first().copy(
        authorNickname = "나",
        isMine = true
    )

    NeupTheme {
        PostCommentItem(
            comment = comment,
            isReported = false,
            onDeleteClick = {},
            onReportClick = {}
        )
    }
}