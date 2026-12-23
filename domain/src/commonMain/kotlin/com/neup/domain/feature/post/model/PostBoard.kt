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

data class PostPageBoard(
    val items: List<PostBoard>,
    val page: Int,
    val totalPages: Int,
    val totalCount: Int
)

data class PostAuthorBoard(
    val id: Long,
    val nickname: String
)

data class PostDetailBoard(
    val id: Long,
    val author: PostAuthorBoard,
    val subjectName: String,
    val category: String,
    val reason: String,
    val hooks: List<String>,
    val guides: List<PostGuideBoard>,
    val nextStep: String?,
    val thanksCount: Int,
    val commentCount: Int,
    val isThanked: Boolean,
    val isBookmarked: Boolean,
    val isMine: Boolean,
    val createdAt: String
)

data class PostGuideBoard(
    val order: Int,
    val kind: String,
    val title: String,
    val url: String
)

data class PostStatsBoard(
    val postCount: Int,
    val thanksCount: Int,
    val bookmarkCount: Int,
    val topHooks: List<String>
)

data class PostCommentBoard(
    val id: Long,
    val author: PostAuthorBoard,
    val content: String,
    val isPostAuthor: Boolean,
    val hasSentThanks: Boolean,
    val isMine: Boolean,
    val createdAt: String
)

data class PostReactionBoard(
    val id: Long,
    val type: String,
    val postId: Long,
    val subjectName: String,
    val author: PostAuthorBoard,
    val content: String?,
    val isRead: Boolean,
    val createdAt: String
)

data class PostWriteBoard(
    val subjectName: String,
    val category: String,
    val reason: String,
    val guides: List<PostGuideBoard>,
    val nextStep: String?,
    val hooks: List<String>
)

data class PostCommentCreateBoard(
    val content: String
)