package com.neup.domain.feature.post.model

data class PostBoard(
    val id: Long,
    val author: PostAuthorBoard,
    val subjectName: String,
    val category: String,
    val reason: String,
    val hooks: List<String>,
    val thanksCount: Int,
    val createdAt: String
)

data class PostAuthorBoard(
    val id: Long,
    val nickname: String
)