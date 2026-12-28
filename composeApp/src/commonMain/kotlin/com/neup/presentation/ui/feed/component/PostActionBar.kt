package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupButtonColor
import com.neup.presentation.ui.component.NeupIconButton
import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.ic_bookmark
import com.neup.resources.ic_bookmark_filled
import com.neup.resources.ic_comment
import com.neup.resources.ic_share
import com.neup.resources.post_comment_view
import com.neup.resources.post_detail_bookmark_button
import com.neup.resources.post_detail_bookmarked
import com.neup.resources.post_detail_thanks_button
import com.neup.resources.post_share
import org.jetbrains.compose.resources.stringResource

@Composable
fun PostActionBar(
    post: PostUiModel,
    isMine: Boolean,
    onThanksClick: () -> Unit,
    onThanksCancelClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onBookmarkCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val onThanksButtonClick = if (post.isThanked) onThanksCancelClick else onThanksClick
    val thanksColor = if (post.isThanked) NeupButtonColor.SUBTLE else NeupButtonColor.PRIMARY
    val onBookmarkButtonClick = if (post.isBookmarked) onBookmarkCancelClick else onBookmarkClick
    val bookmarkIcon = if (post.isBookmarked) {
        Res.drawable.ic_bookmark_filled
    } else {
        Res.drawable.ic_bookmark
    }
    val bookmarkTextRes = if (post.isBookmarked) {
        Res.string.post_detail_bookmarked
    } else {
        Res.string.post_detail_bookmark_button
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!isMine) {
            NeupButton(
                text = stringResource(Res.string.post_detail_thanks_button),
                onClick = onThanksButtonClick,
                modifier = Modifier.semantics { selected = post.isThanked },
                color = thanksColor
            )
        }

        Spacer(Modifier.weight(1f))
        NeupIconButton(
            icon = Res.drawable.ic_comment,
            contentDescription = stringResource(Res.string.post_comment_view),
            onClick = onCommentClick
        )
        NeupIconButton(
            icon = Res.drawable.ic_share,
            contentDescription = stringResource(Res.string.post_share),
            onClick = onShareClick
        )

        if (!isMine) {
            NeupIconButton(
                icon = bookmarkIcon,
                contentDescription = stringResource(bookmarkTextRes),
                onClick = onBookmarkButtonClick
            )
        }
    }
}

@Preview(name = "누르기 전")
@Composable
private fun PostActionBarPreview() {
    NeupTheme {
        PostActionBar(
            post = DummyData.dummyPosts.first(),
            isMine = false,
            onThanksClick = {},
            onThanksCancelClick = {},
            onCommentClick = {},
            onShareClick = {},
            onBookmarkClick = {},
            onBookmarkCancelClick = {}
        )
    }
}

@Preview(name = "누른 뒤")
@Composable
private fun PostActionBarSelectedPreview() {
    NeupTheme {
        PostActionBar(
            post = DummyData.dummyPosts.first().copy(isThanked = true, isBookmarked = true),
            isMine = false,
            onThanksClick = {},
            onThanksCancelClick = {},
            onCommentClick = {},
            onShareClick = {},
            onBookmarkClick = {},
            onBookmarkCancelClick = {}
        )
    }
}

@Preview(name = "내 글")
@Composable
private fun PostActionBarMinePreview() {
    NeupTheme {
        PostActionBar(
            post = DummyData.dummyPosts.first(),
            isMine = true,
            onThanksClick = {},
            onThanksCancelClick = {},
            onCommentClick = {},
            onShareClick = {},
            onBookmarkClick = {},
            onBookmarkCancelClick = {}
        )
    }
}