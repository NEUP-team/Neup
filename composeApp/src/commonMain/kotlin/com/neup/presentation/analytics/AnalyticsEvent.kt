package com.neup.presentation.analytics

import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostGuideFormat
import com.neup.presentation.ui.model.PostHook

sealed interface AnalyticsEvent {
    val name: String
    val properties: Map<String, Any>

    data class AppOpen(val isLoggedIn: Boolean) : AnalyticsEvent {
        override val name = "app_open"
        override val properties = mapOf("is_logged_in" to isLoggedIn)
    }

    data class LoginComplete(val isFirstLogin: Boolean) : AnalyticsEvent {
        override val name = "login_complete"
        override val properties = mapOf("is_first_login" to isFirstLogin)
    }

    data class FilterSelect(
        val category: PostCategory? = null,
        val hook: PostHook? = null
    ) : AnalyticsEvent {
        override val name = "filter_select"
        override val properties = buildMap {
            category?.let { put("category", it.name) }
            hook?.let { put("hook", it.name) }
        }
    }

    data class PostSearch(val resultCount: Int) : AnalyticsEvent {
        override val name = "post_search"
        override val properties = mapOf("result_count" to resultCount)
    }

    data class PostOpen(
        val postId: Long,
        val category: PostCategory,
        val isMine: Boolean
    ) : AnalyticsEvent {
        override val name = "post_open"
        override val properties = mapOf(
            "post_id" to postId,
            "category" to category.name,
            "is_mine" to isMine
        )
    }

    data class GuideOpen(
        val postId: Long,
        val order: Int,
        val format: PostGuideFormat
    ) : AnalyticsEvent {
        override val name = "guide_open"
        override val properties = mapOf(
            "post_id" to postId,
            "guide_order" to order,
            "guide_format" to format.name
        )
    }

    data class ThanksSend(
        val postId: Long,
        val category: PostCategory
    ) : AnalyticsEvent {
        override val name = "thanks_send"
        override val properties = mapOf(
            "post_id" to postId,
            "category" to category.name
        )
    }

    data class PostShare(
        val postId: Long,
        val category: PostCategory
    ) : AnalyticsEvent {
        override val name = "post_share"
        override val properties = mapOf(
            "post_id" to postId,
            "category" to category.name
        )
    }

    data class RelatedPostClick(
        val postId: Long,
        val source: RelatedPostSource
    ) : AnalyticsEvent {
        override val name = "related_post_click"
        override val properties = mapOf(
            "post_id" to postId,
            "source" to source.name
        )
    }

    data object PostWriteOpen : AnalyticsEvent {
        override val name = "post_write_open"
        override val properties = emptyMap<String, Any>()
    }

    data class PostCreate(
        val postId: Long,
        val category: String,
        val guideCount: Int
    ) : AnalyticsEvent {
        override val name = "post_create"
        override val properties = mapOf(
            "post_id" to postId,
            "category" to category,
            "guide_count" to guideCount
        )
    }
}

enum class RelatedPostSource {
    POST_DETAIL,
    RELATED_POSTS
}