package com.neup.data.feature.post.model

import com.neup.domain.feature.post.model.PostAuthorBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.model.PostPageBoard
import kotlinx.serialization.Serializable

@Serializable
internal data class PostResponse(
    val id: Long,
    val author: PostAuthorResponse,
    val subjectName: String,
    val category: String,
    val reason: String,
    val hooks: List<String>,
    val thanksCount: Int,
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
internal data class PostAuthorResponse(
    val id: Long,
    val nickname: String
)

internal fun PostResponse.toDomainModel(): PostBoard =
    PostBoard(
        id = id,
        author = author.toDomainModel(),
        subjectName = subjectName,
        category = category,
        reason = reason,
        hooks = hooks,
        thanksCount = thanksCount,
        createdAt = createdAt
    )

internal fun PostPageResponse.toDomainModel(): PostPageBoard =
    PostPageBoard(
        items = items.map { it.toDomainModel() },
        page = page,
        totalPages = totalPages,
        totalCount = totalCount.toInt()
    )

internal fun PostAuthorResponse.toDomainModel(): PostAuthorBoard =
    PostAuthorBoard(
        id = id,
        nickname = nickname
    )