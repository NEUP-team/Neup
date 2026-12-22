package com.neup.presentation.ui.feed.postdetail.model

import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.domain.feature.post.model.PostGuideBoard
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostGuideKind
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.util.toYoutubeEmbedUrl

data class PostDetailUiModel(
    val id: Long,
    val authorNickname: String,
    val subjectName: String,
    val category: PostCategory,
    val reason: String,
    val hooks: List<PostHook>,
    val guides: List<PostGuideUiModel>,
    val nextStep: String?,
    val thanksCount: Int,
    val isThanked: Boolean,
    val isBookmarked: Boolean,
    val isMine: Boolean
)

data class PostGuideUiModel(
    val order: Int,
    val kind: PostGuideKind,
    val title: String,
    val open: PostGuideOpen
)

fun PostDetailBoard.toUiModel(): PostDetailUiModel = PostDetailUiModel(
    id = id,
    authorNickname = author.nickname,
    subjectName = subjectName,
    category = PostCategory.from(category),
    reason = reason,
    hooks = hooks.map { PostHook.from(it) },
    guides = guides.map { it.toUiModel() },
    nextStep = nextStep,
    thanksCount = thanksCount,
    isThanked = isThanked,
    isBookmarked = isBookmarked,
    isMine = isMine
)

fun PostGuideBoard.toUiModel(): PostGuideUiModel {
    val guideKind = PostGuideKind.from(kind)

    return PostGuideUiModel(
        order = order,
        kind = guideKind,
        title = title,
        open = guideOpen(kind = guideKind, url = url.trim())
    )
}

private fun guideOpen(kind: PostGuideKind, url: String): PostGuideOpen {
    if (url.isBlank()) return PostGuideOpen.None

    return when (kind) {
        PostGuideKind.VIDEO -> {
            url.toYoutubeEmbedUrl()
                ?.let { embedUrl -> PostGuideOpen.Video(embedUrl = embedUrl, url = url) }
                ?: PostGuideOpen.Link(url)
        }

        PostGuideKind.PHOTO -> PostGuideOpen.Photo(url)

        PostGuideKind.LINK -> PostGuideOpen.Link(url)

        PostGuideKind.UNKNOWN -> PostGuideOpen.None
    }
}