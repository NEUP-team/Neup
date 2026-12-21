package com.neup.presentation.ui.feed.postdetail.model

import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.domain.feature.post.model.PostStarterBoard
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.PostStarterKind
import com.neup.presentation.util.toYoutubeEmbedUrl

data class PostDetailUiModel(
    val id: Long,
    val authorNickname: String,
    val subjectName: String,
    val category: PostCategory,
    val reason: String,
    val hooks: List<PostHook>,
    val starters: List<PostStarterUiModel>,
    val nextStep: String?,
    val thanksCount: Int,
    val isThanked: Boolean,
    val isBookmarked: Boolean,
    val isMine: Boolean
)

data class PostStarterUiModel(
    val order: Int,
    val kind: PostStarterKind,
    val title: String,
    val open: PostStarterOpen
)

fun PostDetailBoard.toUiModel(): PostDetailUiModel = PostDetailUiModel(
    id = id,
    authorNickname = author.nickname,
    subjectName = subjectName,
    category = PostCategory.from(category),
    reason = reason,
    hooks = hooks.map { PostHook.from(it) },
    starters = starters.map { it.toUiModel() },
    nextStep = nextStep,
    thanksCount = thanksCount,
    isThanked = isThanked,
    isBookmarked = isBookmarked,
    isMine = isMine
)

fun PostStarterBoard.toUiModel(): PostStarterUiModel {
    val starterKind = PostStarterKind.from(kind)

    return PostStarterUiModel(
        order = order,
        kind = starterKind,
        title = title,
        open = starterOpen(kind = starterKind, url = url.trim())
    )
}

private fun starterOpen(kind: PostStarterKind, url: String): PostStarterOpen {
    if (url.isBlank()) return PostStarterOpen.None

    return when (kind) {
        PostStarterKind.VIDEO -> {
            url.toYoutubeEmbedUrl()
                ?.let { embedUrl -> PostStarterOpen.Video(embedUrl = embedUrl, url = url) }
                ?: PostStarterOpen.Link(url)
        }

        PostStarterKind.PHOTO -> PostStarterOpen.Photo(url)

        PostStarterKind.LINK -> PostStarterOpen.Link(url)

        PostStarterKind.UNKNOWN -> PostStarterOpen.None
    }
}