package com.neup.domain.feature.post.model

data class PostBoard(
    val id: Long,
    val author: PostAuthorBoard,
    val subjectName: String,
    val category: String,
    val reason: String,
    val hooks: List<String>,
    val firstGuide: PostGuideBoard?,
    val thanksCount: Int,
    val commentCount: Int,
    val isThanked: Boolean,
    val isBookmarked: Boolean,
    val isHidden: Boolean,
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
    val isHidden: Boolean,
    val isUnderReview: Boolean,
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
    val thankedPostCount: Int?,
    val bookmarkCount: Int,
    val commentCount: Int?,
    val topHooks: List<String>
)

data class PostWriteBoard(
    val subjectName: String,
    val category: String,
    val reason: String,
    val guides: List<PostGuideBoard>,
    val nextStep: String?,
    val hooks: List<String>
)