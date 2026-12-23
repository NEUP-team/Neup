package com.neup.domain.common.model

data class CursorPageBoard<T>(
    val items: List<T>,
    val nextCursor: String?
)