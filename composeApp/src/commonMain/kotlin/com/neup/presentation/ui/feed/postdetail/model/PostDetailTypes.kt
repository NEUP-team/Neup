package com.neup.presentation.ui.feed.postdetail.model

sealed interface PostGuideOpen {

    data class Video(
        val embedUrl: String,
        val url: String
    ) : PostGuideOpen

    data class Photo(val url: String) : PostGuideOpen

    data class Link(val url: String) : PostGuideOpen

    data object None : PostGuideOpen
}

enum class PostReportReason {
    SUBJECT_BASHING,
    ABUSE,
    SPAM,
    SEXUAL,
    ILLEGAL,
    PERSONAL_INFO,
    OTHER
}

enum class PostDetailDialog {
    POST_REPORT,
    POST_DELETE,
    COMMENT_DELETE,
    COMMENT_REPORT
}