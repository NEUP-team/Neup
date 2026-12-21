package com.neup.presentation.ui.feed.postdetail.model

import com.neup.domain.feature.post.model.PostCommentBoard
import kotlin.time.Instant

data class PostCommentUiModel(
    val id: Long,
    val authorNickname: String,
    val content: String,
    val isPostAuthor: Boolean,
    val hasSentThanks: Boolean,
    val isMine: Boolean,
    val createdAt: Instant
)

fun PostCommentBoard.toUiModel(): PostCommentUiModel = PostCommentUiModel(
    id = id,
    authorNickname = author.nickname,
    content = content,
    isPostAuthor = isPostAuthor,
    hasSentThanks = hasSentThanks,
    isMine = isMine,
    createdAt = Instant.parse(createdAt)
)