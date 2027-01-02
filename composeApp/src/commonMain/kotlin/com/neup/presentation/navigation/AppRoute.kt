package com.neup.presentation.navigation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed interface AppRoute {
    @Serializable
    @SerialName("start")
    data object Start : AppRoute

    @Serializable
    @SerialName("feed")
    data object Feed : AppRoute

    @Serializable
    @SerialName("search")
    data object Search : AppRoute

    @Serializable
    @SerialName("my-page")
    data object MyPage : AppRoute

    @Serializable
    @SerialName("my-page/thanks")
    data object MyThanks : AppRoute

    @Serializable
    @SerialName("my-page/posts")
    data object MyPosts : AppRoute

    @Serializable
    @SerialName("my-page/bookmarks")
    data object MyBookmarks : AppRoute

    @Serializable
    @SerialName("my-page/comments")
    data object MyComments : AppRoute

    @Serializable
    @SerialName("my-page/settings")
    data object Settings : AppRoute

    @Serializable
    @SerialName("my-page/settings/nickname")
    data object NicknameEdit : AppRoute

    @Serializable
    @SerialName("my-page/settings/reports")
    data object MyReports : AppRoute

    @Serializable
    @SerialName("post-write")
    data object PostWrite : AppRoute

    @Serializable
    @SerialName("reaction")
    data object Reaction : AppRoute

    @Serializable
    @SerialName("post")
    data class PostDetail(val postId: Long) : AppRoute

    @Serializable
    @SerialName("search/post")
    data class SearchPostDetail(val postId: Long) : AppRoute

    @Serializable
    @SerialName("my-page/post")
    data class MyPagePostDetail(val postId: Long) : AppRoute

    @Serializable
    @SerialName("my-page/comments/post")
    data class MyPageCommentPostDetail(val postId: Long, val commentId: Long) : AppRoute

    @Serializable
    @SerialName("reaction/post")
    data class ReactionPostDetail(val postId: Long) : AppRoute

    @Serializable
    @SerialName("post-edit")
    data class PostEdit(val postId: Long) : AppRoute

    @Serializable
    @SerialName("search/post-edit")
    data class SearchPostEdit(val postId: Long) : AppRoute

    @Serializable
    @SerialName("my-page/post-edit")
    data class MyPagePostEdit(val postId: Long) : AppRoute

    @Serializable
    @SerialName("reaction/post-edit")
    data class ReactionPostEdit(val postId: Long) : AppRoute

    @Serializable
    @SerialName("related-posts")
    data class RelatedPosts(val postId: Long) : AppRoute

    @Serializable
    @SerialName("search/related-posts")
    data class SearchRelatedPosts(val postId: Long) : AppRoute

    @Serializable
    @SerialName("my-page/related-posts")
    data class MyPageRelatedPosts(val postId: Long) : AppRoute

    @Serializable
    @SerialName("reaction/related-posts")
    data class ReactionRelatedPosts(val postId: Long) : AppRoute

    @Serializable
    @SerialName("login")
    data object Login : AppRoute

    @Serializable
    @SerialName("login/callback")
    data object LoginCallback : AppRoute

    @Serializable
    @SerialName("login/consent")
    data object Consent : AppRoute

    @Serializable
    @SerialName("nickname")
    data object Nickname : AppRoute

    @Serializable
    @SerialName("not-found")
    data object NotFound : AppRoute
}