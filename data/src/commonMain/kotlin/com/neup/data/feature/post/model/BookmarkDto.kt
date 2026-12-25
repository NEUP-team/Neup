package com.neup.data.feature.post.model

import com.neup.domain.feature.post.model.PostBookmarkBoard
import kotlinx.serialization.Serializable

@Serializable
internal data class BookmarkResponse(val isBookmarked: Boolean)

internal fun BookmarkResponse.toDomainModel(): PostBookmarkBoard =
    PostBookmarkBoard(isBookmarked = isBookmarked)