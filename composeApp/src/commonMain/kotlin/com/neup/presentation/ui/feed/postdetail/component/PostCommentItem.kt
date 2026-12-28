package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.NeupAvatar
import com.neup.presentation.ui.component.NeupAvatarSize
import com.neup.presentation.ui.component.NeupBadge
import com.neup.presentation.ui.component.NeupBadgeColor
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
    val avatarSpacing = 12.dp
}

@Composable
fun PostCommentItem(
    comment: PostCommentUiModel,
    isReported: Boolean,
    isActionVisible: Boolean,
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

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(PostCommentItemDimens.avatarSpacing)
    ) {
        NeupAvatar(
            nickname = comment.authorNickname,
            size = NeupAvatarSize.SMALL
        )

        Column(
            modifier = Modifier.weight(1f),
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
                    NeupBadge(
                        text = stringResource(Res.string.post_detail_comment_author_badge),
                        color = NeupBadgeColor.NEUTRAL
                    )
                }

                if (comment.hasSentThanks) {
                    NeupBadge(
                        text = stringResource(Res.string.post_detail_comment_thanks_badge),
                        color = NeupBadgeColor.PRIMARY
                    )
                }

                Text(
                    text = formatRelativeTime(comment.createdAt),
                    color = NeupTheme.colors.textMuted,
                    style = NeupTheme.typography.captionLgRegular
                )

                if (isActionVisible) {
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
            }

            Text(
                text = comment.content,
                style = NeupTheme.typography.bodyMdRegular
            )
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun PostCommentItemWebPreview() {
    NeupTheme {
        PostCommentItem(
            comment = DummyData.dummyPostComments.items.first(),
            isReported = false,
            isActionVisible = true,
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
            isActionVisible = true,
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
            isActionVisible = true,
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
            isActionVisible = true,
            onDeleteClick = {},
            onReportClick = {}
        )
    }
}

@Preview(name = "숨겨진 글의 댓글")
@Composable
private fun PostCommentItemActionHiddenPreview() {
    NeupTheme {
        PostCommentItem(
            comment = DummyData.dummyPostComments.items.first(),
            isReported = false,
            isActionVisible = false,
            onDeleteClick = {},
            onReportClick = {}
        )
    }
}