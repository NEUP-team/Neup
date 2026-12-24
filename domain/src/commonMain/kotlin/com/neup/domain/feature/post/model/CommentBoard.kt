package com.neup.domain.feature.post.model

data class PostCommentBoard(
    val id: Long,
    val author: PostAuthorBoard,
    val content: String,
    val isPostAuthor: Boolean,
    val hasSentThanks: Boolean,
    val isMine: Boolean,
    val createdAt: String
)

data class PostCommentCreateBoard(
    val content: String
)