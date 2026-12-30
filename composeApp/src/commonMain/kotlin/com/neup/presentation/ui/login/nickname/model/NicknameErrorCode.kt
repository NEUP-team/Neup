package com.neup.presentation.ui.login.nickname.model

internal object NicknameErrorCode {
    const val INVALID_REQUEST = "INVALID_REQUEST"
    const val CONTENT_NOT_ALLOWED = "CONTENT_NOT_ALLOWED"
    const val ACCOUNT_SUSPENDED = "ACCOUNT_SUSPENDED"
    const val WRITE_SUSPENDED = "WRITE_SUSPENDED"
    const val NICKNAME_DUPLICATED = "NICKNAME_DUPLICATED"
    const val NICKNAME_CHANGE_LIMITED = "NICKNAME_CHANGE_LIMITED"
    const val TOO_MANY_REQUESTS = "TOO_MANY_REQUESTS"
    const val DAILY_LIMIT_EXCEEDED = "DAILY_LIMIT_EXCEEDED"
}