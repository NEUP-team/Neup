package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.NeupAvatar
import com.neup.presentation.ui.component.NeupAvatarSize
import com.neup.presentation.ui.component.NeupBadge
import com.neup.presentation.ui.component.NeupBadgeColor
import com.neup.presentation.ui.component.NeupTextButton
import com.neup.presentation.ui.feed.postdetail.model.PostCommentUiModel
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatRelativeTime
import com.neup.resources.Res
import com.neup.resources.post_detail_comment_author_badge
import com.neup.resources.post_detail_comment_delete
import com.neup.resources.post_detail_comment_submitting
import com.neup.resources.post_detail_comment_thanks_badge
import com.neup.resources.post_detail_report_button
import com.neup.resources.post_detail_report_done
import org.jetbrains.compose.resources.stringResource

private object PostCommentItemDimens {
    val spacing = 4.dp
    val headerSpacing = 6.dp
    val actionSpacing = 12.dp
    val avatarSpacing = 12.dp
    val highlightOutset = 12.dp
    val highlightRadius = 14.dp
}

private const val SUBMITTING_ALPHA = 0.5f

@Composable
fun PostCommentItem(
    comment: PostCommentUiModel,
    isReported: Boolean,
    isDeletable: Boolean,
    isReportable: Boolean,
    onDeleteClick: () -> Unit,
    onReportClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSubmitting: Boolean = false,
    isHighlighted: Boolean = false
) {
    val highlightColor = NeupTheme.colors.surfaceSubtle

    val timeText = if (isSubmitting) {
        stringResource(Res.string.post_detail_comment_submitting)
    } else {
        formatRelativeTime(comment.createdAt)
    }

    val alpha = if (isSubmitting) SUBMITTING_ALPHA else 1f
    val reportTextRes = if (isReported) {
        Res.string.post_detail_report_done
    } else {
        Res.string.post_detail_report_button
    }

    Row(
        modifier = modifier
            .then(if (isHighlighted) Modifier.highlight(highlightColor) else Modifier)
            .alpha(alpha),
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(PostCommentItemDimens.actionSpacing)
            ) {
                FlowRow(
                    modifier = Modifier
                        .weight(1f)
                        .alignByBaseline(),
                    horizontalArrangement = Arrangement.spacedBy(
                        PostCommentItemDimens.headerSpacing
                    ),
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
                        text = timeText,
                        color = NeupTheme.colors.textMuted,
                        style = NeupTheme.typography.captionLgRegular
                    )
                }

                if (isDeletable) {
                    NeupTextButton(
                        text = stringResource(Res.string.post_detail_comment_delete),
                        onClick = onDeleteClick,
                        modifier = Modifier.alignByBaseline()
                    )
                }

                if (isReportable) {
                    NeupTextButton(
                        text = stringResource(reportTextRes),
                        onClick = onReportClick,
                        modifier = Modifier.alignByBaseline(),
                        enabled = !isReported
                    )
                }
            }

            SelectionContainer {
                Text(
                    text = comment.content,
                    style = NeupTheme.typography.bodyMdRegular
                )
            }
        }
    }
}

private fun Modifier.highlight(color: Color): Modifier = this
    .drawBehind {
        val outset = PostCommentItemDimens.highlightOutset.toPx()
        val highlightWidth = size.width + outset * 2

        drawRoundRect(
            color = color,
            topLeft = Offset(x = -outset, y = 0f),
            size = Size(width = highlightWidth, height = size.height),
            cornerRadius = CornerRadius(PostCommentItemDimens.highlightRadius.toPx())
        )
    }
    .padding(vertical = PostCommentItemDimens.highlightOutset)

@Preview(name = "웹사이트")
@Composable
private fun PostCommentItemWebPreview() {
    NeupTheme {
        PostCommentItem(
            comment = DummyData.dummyPostComments.items.first(),
            isReported = false,
            isDeletable = false,
            isReportable = true,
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
            isDeletable = false,
            isReportable = true,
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
            isDeletable = false,
            isReportable = true,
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
            isDeletable = true,
            isReportable = false,
            onDeleteClick = {},
            onReportClick = {}
        )
    }
}

@Preview(name = "내 글에 달린 댓글")
@Composable
private fun PostCommentItemOnMyPostPreview() {
    NeupTheme {
        PostCommentItem(
            comment = DummyData.dummyPostComments.items.first(),
            isReported = false,
            isDeletable = true,
            isReportable = true,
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
            isDeletable = false,
            isReportable = false,
            onDeleteClick = {},
            onReportClick = {}
        )
    }
}

@Preview(name = "올리는 중")
@Composable
private fun PostCommentItemSubmittingPreview() {
    val comment = DummyData.dummyPostComments.items.first().copy(
        authorNickname = "나",
        isMine = true
    )

    NeupTheme {
        PostCommentItem(
            comment = comment,
            isReported = false,
            isDeletable = false,
            isReportable = false,
            onDeleteClick = {},
            onReportClick = {},
            isSubmitting = true
        )
    }
}

@Preview(name = "눌러서 온 댓글")
@Composable
private fun PostCommentItemHighlightedPreview() {
    NeupTheme {
        PostCommentItem(
            comment = DummyData.dummyPostComments.items.first(),
            isReported = false,
            isDeletable = true,
            isReportable = false,
            onDeleteClick = {},
            onReportClick = {},
            isHighlighted = true
        )
    }
}