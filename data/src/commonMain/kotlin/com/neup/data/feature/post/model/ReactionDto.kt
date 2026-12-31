package com.neup.data.feature.post.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostReactionBoard
import kotlinx.serialization.Serializable

@Serializable
internal data class ReactionResponse(
    val id: Long,
    val type: String,
    val postId: Long,
    val subjectName: String,
    val author: PostAuthorResponse,
    val content: String?,
    val violatedRule: String?,
    val isRead: Boolean,
    val createdAt: String
)

@Serializable
internal data class ReactionListResponse(
    val items: List<ReactionResponse>,
    val nextCursor: String?
)

@Serializable
internal data class UnseenReactionCountResponse(val count: Int)

internal fun ReactionResponse.toDomainModel(): PostReactionBoard =
    PostReactionBoard(
        id = id,
        type = type,
        postId = postId,
        subjectName = subjectName,
        author = author.toDomainModel(),
        content = content,
        violatedRule = violatedRule,
        isRead = isRead,
        createdAt = createdAt
    )

internal fun ReactionListResponse.toDomainModel(): CursorPageBoard<PostReactionBoard> =
    CursorPageBoard(
        items = items.map { it.toDomainModel() },
        nextCursor = nextCursor
    )