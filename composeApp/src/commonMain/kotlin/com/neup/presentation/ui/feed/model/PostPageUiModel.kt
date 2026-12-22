package com.neup.presentation.ui.feed.model

import com.neup.domain.feature.post.model.PostPageBoard

data class PostPageUiModel(
    val items: List<PostUiModel>,
    val page: Int,
    val totalPages: Int,
    val totalCount: Int
)

fun PostPageBoard.toUiModel(): PostPageUiModel = PostPageUiModel(
    items = items.map { it.toUiModel() },
    page = page,
    totalPages = totalPages,
    totalCount = totalCount
)