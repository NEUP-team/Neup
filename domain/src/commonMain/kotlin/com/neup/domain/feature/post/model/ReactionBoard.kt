package com.neup.domain.feature.post.model

data class PostReactionBoard(
    val id: Long,
    val type: String,
    val postId: Long,
    val subjectName: String,
    val author: PostAuthorBoard,
    val content: String?,
    val violatedRule: String?,
    val isRead: Boolean,
    val createdAt: String
)