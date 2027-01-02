package com.neup.presentation.ui.mypage.mycomments.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.NeupBadge
import com.neup.presentation.ui.component.NeupBadgeColor
import com.neup.presentation.ui.component.NeupTextButton
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentUiModel
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatRelativeTime
import com.neup.resources.Res
import com.neup.resources.my_page_comment_hidden_badge
import com.neup.resources.my_page_comment_time
import com.neup.resources.post_detail_comment_delete
import org.jetbrains.compose.resources.stringResource

private object MyCommentItemDimens {
    val webPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
    val phonePadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    val spacing = 4.dp
    val infoSpacing = 4.dp
    val actionSpacing = 12.dp
}

private const val SUBJECT_NAME_MAX_LINES = 1
private const val CONTENT_MAX_LINES = 2

@Composable
fun MyCommentItem(
    comment: MyCommentUiModel,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeText = formatRelativeTime(comment.createdAt)

    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val padding = if (isPhone) MyCommentItemDimens.phonePadding else MyCommentItemDimens.webPadding

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(MyCommentItemDimens.spacing)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MyCommentItemDimens.actionSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(MyCommentItemDimens.infoSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = comment.subjectName,
                    modifier = Modifier.weight(weight = 1f, fill = false),
                    color = NeupTheme.colors.textMuted,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = SUBJECT_NAME_MAX_LINES,
                    style = NeupTheme.typography.captionLgRegular
                )
                Text(
                    text = stringResource(Res.string.my_page_comment_time, timeText),
                    color = NeupTheme.colors.textMuted,
                    style = NeupTheme.typography.captionLgRegular
                )

                if (comment.isHidden) {
                    NeupBadge(
                        text = stringResource(Res.string.my_page_comment_hidden_badge),
                        color = NeupBadgeColor.NEUTRAL
                    )
                }
            }

            if (!comment.isHidden) {
                NeupTextButton(
                    text = stringResource(Res.string.post_detail_comment_delete),
                    onClick = onDeleteClick
                )
            }
        }

        Text(
            text = comment.content,
            overflow = TextOverflow.Ellipsis,
            maxLines = CONTENT_MAX_LINES,
            style = NeupTheme.typography.bodyLgRegular
        )
    }
}

@Preview(name = "웹사이트")
@Composable
private fun MyCommentItemWebPreview() {
    NeupTheme {
        MyCommentItem(
            comment = DummyData.dummyMyComments.items.first(),
            onClick = {},
            onDeleteClick = {}
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyCommentItemPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyCommentItem(
            comment = DummyData.dummyMyComments.items[1],
            onClick = {},
            onDeleteClick = {}
        )
    }
}

@Preview(name = "숨겨진 댓글")
@Composable
private fun MyCommentItemHiddenPreview() {
    NeupTheme {
        MyCommentItem(
            comment = DummyData.dummyMyComments.items.last(),
            onClick = {},
            onDeleteClick = {}
        )
    }
}