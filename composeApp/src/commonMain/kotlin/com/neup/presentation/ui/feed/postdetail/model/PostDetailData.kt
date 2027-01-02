package com.neup.presentation.ui.feed.postdetail.model

import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.model.CursorPageUiModel

data class PostDetailData(
    val post: PostDetailUiModel,
    val relatedPosts: CursorPageUiModel<PostUiModel>,
    val comments: CursorPageUiModel<PostCommentUiModel>,
    val highlightedCommentId: Long? = null
)

internal fun PostDetailData.withHighlightedComment(comment: PostCommentUiModel): PostDetailData {
    val otherComments = comments.items.filter { it.id != comment.id }

    return copy(
        comments = comments.copy(items = listOf(comment) + otherComments),
        highlightedCommentId = comment.id
    )
}