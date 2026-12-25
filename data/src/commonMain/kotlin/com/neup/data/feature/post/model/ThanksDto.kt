package com.neup.data.feature.post.model

import com.neup.domain.feature.post.model.PostThanksBoard
import kotlinx.serialization.Serializable

@Serializable
internal data class ThanksResponse(
    val thanksCount: Int,
    val isThanked: Boolean
)

internal fun ThanksResponse.toDomainModel(): PostThanksBoard =
    PostThanksBoard(
        thanksCount = thanksCount,
        isThanked = isThanked
    )