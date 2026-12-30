package com.neup.presentation.ui.feed.postdetail.model

import com.neup.domain.feature.post.model.PostDetailBoard
import com.neup.domain.feature.post.model.PostGuideBoard
import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.feed.model.photoUrl
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostGuideFormat
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.util.toYoutubeEmbedUrl

data class PostDetailUiModel(
    val id: Long,
    val authorId: Long,
    val authorNickname: String,
    val subjectName: String,
    val category: PostCategory,
    val reason: String,
    val hooks: List<PostHook>,
    val photoUrl: String?,
    val guides: List<PostGuideUiModel>,
    val nextStep: String?,
    val thanksCount: Int,
    val commentCount: Int,
    val isThanked: Boolean,
    val isBookmarked: Boolean,
    val isMine: Boolean,
    val isHidden: Boolean,
    val isUnderReview: Boolean
)

data class PostGuideUiModel(
    val order: Int,
    val format: PostGuideFormat,
    val title: String,
    val open: PostGuideOpen
)

fun PostDetailBoard.toUiModel(): PostDetailUiModel = PostDetailUiModel(
    id = id,
    authorId = author.id,
    authorNickname = author.nickname,
    subjectName = subjectName,
    category = PostCategory.from(category),
    reason = reason,
    hooks = hooks.map { PostHook.from(it) },
    photoUrl = guides.firstNotNullOfOrNull { it.photoUrl() },
    guides = guides.map { it.toUiModel() },
    nextStep = nextStep,
    thanksCount = thanksCount,
    commentCount = commentCount,
    isThanked = isThanked,
    isBookmarked = isBookmarked,
    isMine = isMine,
    isHidden = isHidden,
    isUnderReview = isUnderReview
)

fun PostDetailUiModel.toPostUiModel(): PostUiModel = PostUiModel(
    id = id,
    authorId = authorId,
    authorNickname = authorNickname,
    subjectName = subjectName,
    category = category,
    reason = reason,
    hooks = hooks,
    photoUrl = photoUrl,
    thanksCount = thanksCount,
    isThanked = isThanked,
    isBookmarked = isBookmarked
)

fun PostGuideBoard.toUiModel(): PostGuideUiModel {
    val guideFormat = PostGuideFormat.from(kind)

    return PostGuideUiModel(
        order = order,
        format = guideFormat,
        title = title,
        open = guideOpen(format = guideFormat, url = url.trim())
    )
}

private fun guideOpen(format: PostGuideFormat, url: String): PostGuideOpen {
    if (url.isBlank()) return PostGuideOpen.None

    return when (format) {
        PostGuideFormat.VIDEO -> {
            url.toYoutubeEmbedUrl()
                ?.let { embedUrl -> PostGuideOpen.Video(embedUrl = embedUrl, url = url) }
                ?: PostGuideOpen.Link(url)
        }

        PostGuideFormat.PHOTO -> PostGuideOpen.Photo(url)

        PostGuideFormat.LINK -> PostGuideOpen.Link(url)

        PostGuideFormat.UNKNOWN -> PostGuideOpen.None
    }
}