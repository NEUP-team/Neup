package com.neup.presentation.ui.mypage.model

import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel
import com.neup.presentation.ui.feed.postdetail.model.toPostUiModel
import com.neup.presentation.ui.model.CursorPageUiModel

fun CursorPageUiModel<PostUiModel>.updateThanks(
    post: PostDetailUiModel
): CursorPageUiModel<PostUiModel> {
    val otherPosts = items.filter { thankedPost -> thankedPost.id != post.id }
    val thankedPosts = if (post.isThanked) {
        listOf(post.toPostUiModel()) + otherPosts
    } else {
        otherPosts
    }

    return copy(items = thankedPosts)
}