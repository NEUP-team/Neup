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

data class MyCommentBoard(
    val id: Long,
    val postId: Long,
    val subjectName: String,
    val category: String,
    val content: String,
    val isHidden: Boolean,
    val createdAt: String
)

data class PostCommentCreateBoard(
    val content: String
)