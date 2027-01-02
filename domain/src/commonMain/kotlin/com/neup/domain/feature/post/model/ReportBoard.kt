package com.neup.domain.feature.post.model

data class MyReportBoard(
    val id: Long,
    val targetType: String,
    val postId: Long,
    val commentId: Long?,
    val subjectName: String?,
    val content: String?,
    val reason: String,
    val detail: String?,
    val status: String,
    val isPostVisible: Boolean,
    val createdAt: String,
    val decidedAt: String?
)

data class PostReportCreateBoard(
    val reason: String,
    val detail: String?
)