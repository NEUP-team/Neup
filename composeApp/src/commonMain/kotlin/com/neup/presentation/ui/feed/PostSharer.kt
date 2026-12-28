package com.neup.presentation.ui.feed

import com.neup.presentation.ui.feed.model.PostShareResult

interface PostSharer {
    suspend fun share(postId: Long, subjectName: String): PostShareResult
}