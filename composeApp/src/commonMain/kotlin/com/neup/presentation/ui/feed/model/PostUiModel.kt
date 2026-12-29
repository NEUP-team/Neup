package com.neup.presentation.ui.feed.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.model.PostGuideBoard
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostGuideFormat
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.util.toYoutubeThumbnailUrl

data class PostUiModel(
    val id: Long,
    val authorId: Long,
    val authorNickname: String,
    val subjectName: String,
    val category: PostCategory,
    val reason: String,
    val hooks: List<PostHook>,
    val photoUrl: String?,
    val thanksCount: Int,
    val isThanked: Boolean,
    val isBookmarked: Boolean
)

fun PostBoard.toUiModel(): PostUiModel = PostUiModel(
    id = id,
    authorId = author.id,
    authorNickname = author.nickname,
    subjectName = subjectName,
    category = PostCategory.from(category),
    reason = reason,
    hooks = hooks.map { PostHook.from(it) },
    photoUrl = firstGuide?.photoUrl(),
    thanksCount = thanksCount,
    isThanked = isThanked,
    isBookmarked = isBookmarked
)

internal fun PostGuideBoard.photoUrl(): String? = when (PostGuideFormat.from(kind)) {
    PostGuideFormat.VIDEO -> url.toYoutubeThumbnailUrl()
    PostGuideFormat.PHOTO -> url.trim().ifEmpty { null }
    PostGuideFormat.LINK, PostGuideFormat.UNKNOWN -> null
}

fun CursorPageBoard<PostBoard>.toUiModel(): CursorPageUiModel<PostUiModel> = CursorPageUiModel(
    items = items.map { it.toUiModel() },
    nextCursor = nextCursor
)