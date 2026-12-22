package com.neup.presentation.ui.feed.postdetail.model

sealed interface PostStarterOpen {

    data class Video(
        val embedUrl: String,
        val url: String
    ) : PostStarterOpen

    data class Photo(val url: String) : PostStarterOpen

    data class Link(val url: String) : PostStarterOpen

    data object None : PostStarterOpen
}

enum class PostDetailDialog {
    POST_DELETE,
    COMMENT_DELETE
}