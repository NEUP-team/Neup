package com.neup.presentation.ui.mypage.myreports.model

sealed interface MyReportTarget {

    data class Post(val subjectName: String?) : MyReportTarget

    data class Comment(
        val commentId: Long,
        val subjectName: String?,
        val content: String?
    ) : MyReportTarget
}

enum class MyReportTargetType {
    POST,
    COMMENT,
    UNKNOWN;

    companion object {
        fun from(value: String): MyReportTargetType =
            entries.find { it.name == value } ?: UNKNOWN
    }
}

enum class MyReportReason {
    SUBJECT_BASHING,
    ABUSE,
    SPAM,
    SEXUAL,
    ILLEGAL,
    PERSONAL_INFO,
    OTHER,
    UNKNOWN;

    companion object {
        fun from(value: String): MyReportReason = entries.find { it.name == value } ?: UNKNOWN
    }
}

enum class MyReportStatus {
    WAITING,
    REMOVED,
    KEPT,
    UNKNOWN;

    companion object {
        fun from(value: String): MyReportStatus = entries.find { it.name == value } ?: UNKNOWN
    }
}