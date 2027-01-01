package com.neup.data.feature.post.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.MyCommentBoard
import com.neup.domain.feature.post.model.PostCommentBoard
import com.neup.domain.feature.post.model.PostCommentCreateBoard
import kotlinx.serialization.Serializable

@Serializable
internal data class CommentResponse(
    val id: Long,
    val author: PostAuthorResponse,
    val content: String,
    val isPostAuthor: Boolean,
    val hasSentThanks: Boolean,
    val isMine: Boolean,
    val createdAt: String
)

@Serializable
internal data class CommentListResponse(
    val items: List<CommentResponse>,
    val nextCursor: String?
)

@Serializable
internal data class MyCommentResponse(
    val id: Long,
    val postId: Long,
    val subjectName: String,
    val category: String,
    val content: String,
    val isHidden: Boolean,
    val createdAt: String
)

@Serializable
internal data class MyCommentListResponse(
    val items: List<MyCommentResponse>,
    val nextCursor: String?
)

@Serializable
internal data class CommentCreateRequest(val content: String)

internal fun CommentResponse.toDomainModel(): PostCommentBoard =
    PostCommentBoard(
        id = id,
        author = author.toDomainModel(),
        content = content,
        isPostAuthor = isPostAuthor,
        hasSentThanks = hasSentThanks,
        isMine = isMine,
        createdAt = createdAt
    )

internal fun CommentListResponse.toDomainModel(): CursorPageBoard<PostCommentBoard> =
    CursorPageBoard(
        items = items.map { it.toDomainModel() },
        nextCursor = nextCursor
    )

internal fun MyCommentResponse.toDomainModel(): MyCommentBoard =
    MyCommentBoard(
        id = id,
        postId = postId,
        subjectName = subjectName,
        category = category,
        content = content,
        isHidden = isHidden,
        createdAt = createdAt
    )

internal fun MyCommentListResponse.toDomainModel(): CursorPageBoard<MyCommentBoard> =
    CursorPageBoard(
        items = items.map { it.toDomainModel() },
        nextCursor = nextCursor
    )

internal fun PostCommentCreateBoard.toDataModel(): CommentCreateRequest =
    CommentCreateRequest(content = content)