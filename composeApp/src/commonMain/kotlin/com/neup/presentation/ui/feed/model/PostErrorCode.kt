package com.neup.presentation.ui.feed.model

internal object PostErrorCode {
    const val INVALID_REQUEST = "INVALID_REQUEST"
    const val UNAUTHORIZED = "UNAUTHORIZED"
    const val INVALID_REFRESH_TOKEN = "INVALID_REFRESH_TOKEN"
    const val ACCOUNT_SUSPENDED = "ACCOUNT_SUSPENDED"
    const val WRITE_SUSPENDED = "WRITE_SUSPENDED"
    const val CONTENT_NOT_ALLOWED = "CONTENT_NOT_ALLOWED"
    const val POST_NOT_FOUND = "POST_NOT_FOUND"
    const val POST_HIDDEN = "POST_HIDDEN"
    const val COMMENT_NOT_FOUND = "COMMENT_NOT_FOUND"
    const val TOO_MANY_REQUESTS = "TOO_MANY_REQUESTS"
    const val DAILY_LIMIT_EXCEEDED = "DAILY_LIMIT_EXCEEDED"
}