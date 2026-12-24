package com.neup.data.feature.post.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostCommentBoard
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