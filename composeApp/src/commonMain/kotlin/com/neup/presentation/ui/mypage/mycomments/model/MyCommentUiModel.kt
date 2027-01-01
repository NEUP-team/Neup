package com.neup.presentation.ui.mypage.mycomments.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.MyCommentBoard
import com.neup.presentation.ui.feed.postdetail.model.PostCommentUiModel
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel
import com.neup.presentation.ui.model.CursorPageUiModel
import kotlin.time.Instant

data class MyCommentUiModel(
    val id: Long,
    val postId: Long,
    val subjectName: String,
    val content: String,
    val isHidden: Boolean,
    val createdAt: Instant
)

fun MyCommentBoard.toUiModel(): MyCommentUiModel = MyCommentUiModel(
    id = id,
    postId = postId,
    subjectName = subjectName,
    content = content,
    isHidden = isHidden,
    createdAt = Instant.parse(createdAt)
)

fun PostCommentUiModel.toMyCommentUiModel(post: PostDetailUiModel): MyCommentUiModel =
    MyCommentUiModel(
        id = id,
        postId = post.id,
        subjectName = post.subjectName,
        content = content,
        isHidden = false,
        createdAt = createdAt
    )

fun CursorPageBoard<MyCommentBoard>.toUiModel(): CursorPageUiModel<MyCommentUiModel> =
    CursorPageUiModel(
        items = items.map { it.toUiModel() },
        nextCursor = nextCursor
    )