package com.neup.data.feature.post.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostAuthorBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.domain.feature.post.model.PostGuideBoard
import com.neup.domain.feature.post.model.PostPageBoard
import com.neup.domain.feature.post.model.PostStatsBoard
import com.neup.domain.feature.post.model.PostWriteBoard
import kotlinx.serialization.Serializable

@Serializable
internal data class PostResponse(
    val id: Long,
    val author: PostAuthorResponse,
    val subjectName: String,
    val category: String,
    val reason: String,
    val hooks: List<String>,
    val firstGuide: PostGuideResponse?,
    val thanksCount: Int,
    val isThanked: Boolean,
    val isBookmarked: Boolean,
    val commentCount: Int,
    val isHidden: Boolean,
    val createdAt: String
)

@Serializable
internal data class PostPageResponse(
    val items: List<PostResponse>,
    val page: Int,
    val totalPages: Int,
    val totalCount: Long
)

@Serializable
internal data class PostListResponse(
    val items: List<PostResponse>,
    val nextCursor: String?
)

@Serializable
internal data class PostDetailResponse(
    val id: Long,
    val author: PostAuthorResponse,
    val subjectName: String,
    val category: String,
    val reason: String,
    val hooks: List<String>,
    val guides: List<PostGuideResponse>,
    val nextStep: String?,
    val thanksCount: Int,
    val isThanked: Boolean,
    val isBookmarked: Boolean,
    val isMine: Boolean,
    val commentCount: Int,
    val isHidden: Boolean,
    val isUnderReview: Boolean,
    val createdAt: String
)

@Serializable
internal data class PostStatsResponse(
    val postCount: Long,
    val thanksCount: Long,
    val thankedPostCount: Long?,
    val bookmarkCount: Long,
    val commentCount: Long?,
    val topHooks: List<String>
)

@Serializable
internal data class PostGuideResponse(
    val order: Int,
    val kind: String,
    val title: String,
    val url: String
)

@Serializable
internal data class PostAuthorResponse(
    val id: Long,
    val nickname: String
)

@Serializable
internal data class PostRequest(
    val subjectName: String,
    val category: String,
    val reason: String,
    val guides: List<PostGuideRequest>,
    val nextStep: String?,
    val hooks: List<String>
)

@Serializable
internal data class PostGuideRequest(
    val kind: String,
    val title: String,
    val url: String
)

internal fun PostResponse.toDomainModel(): PostBoard =
    PostBoard(
        id = id,
        author = author.toDomainModel(),
        subjectName = subjectName,
        category = category,
        reason = reason,
        hooks = hooks,
        firstGuide = firstGuide?.toDomainModel(),
        thanksCount = thanksCount,
        commentCount = commentCount,
        isThanked = isThanked,
        isBookmarked = isBookmarked,
        isHidden = isHidden,
        createdAt = createdAt
    )

internal fun PostPageResponse.toDomainModel(): PostPageBoard =
    PostPageBoard(
        items = items.map { it.toDomainModel() },
        page = page,
        totalPages = totalPages,
        totalCount = totalCount.toInt()
    )

internal fun PostListResponse.toDomainModel(): CursorPageBoard<PostBoard> =
    CursorPageBoard(
        items = items.map { it.toDomainModel() },
        nextCursor = nextCursor
    )

internal fun PostDetailResponse.toDomainModel(): PostDetailBoard =
    PostDetailBoard(
        id = id,
        author = author.toDomainModel(),
        subjectName = subjectName,
        category = category,
        reason = reason,
        hooks = hooks,
        guides = guides.map { it.toDomainModel() },
        nextStep = nextStep,
        thanksCount = thanksCount,
        commentCount = commentCount,
        isThanked = isThanked,
        isBookmarked = isBookmarked,
        isMine = isMine,
        isHidden = isHidden,
        isUnderReview = isUnderReview,
        createdAt = createdAt
    )

internal fun PostStatsResponse.toDomainModel(): PostStatsBoard =
    PostStatsBoard(
        postCount = postCount.toInt(),
        thanksCount = thanksCount.toInt(),
        thankedPostCount = thankedPostCount?.toInt(),
        bookmarkCount = bookmarkCount.toInt(),
        commentCount = commentCount?.toInt(),
        topHooks = topHooks
    )

internal fun PostGuideResponse.toDomainModel(): PostGuideBoard =
    PostGuideBoard(
        order = order,
        kind = kind,
        title = title,
        url = url
    )

internal fun PostAuthorResponse.toDomainModel(): PostAuthorBoard =
    PostAuthorBoard(
        id = id,
        nickname = nickname
    )

internal fun PostWriteBoard.toDataModel(): PostRequest =
    PostRequest(
        subjectName = subjectName,
        category = category,
        reason = reason,
        guides = guides.sortedBy { it.order }.map { it.toDataModel() },
        nextStep = nextStep,
        hooks = hooks
    )

internal fun PostGuideBoard.toDataModel(): PostGuideRequest =
    PostGuideRequest(
        kind = kind,
        title = title,
        url = url
    )