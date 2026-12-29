package com.neup.presentation.ui.feed.model

import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook

sealed interface FeedUiAction {

    sealed interface StateOnly : FeedUiAction

    sealed interface SideEffectOnly : FeedUiAction

    data class CategoryClick(val category: PostCategory?) : FeedUiAction

    data class HookClick(val hook: PostHook) : FeedUiAction

    data object ClearFiltersClick : FeedUiAction

    data class PostClick(val postId: Long) : SideEffectOnly

    data class ThanksClick(val postId: Long) : FeedUiAction

    data class ThanksCancelClick(val postId: Long) : FeedUiAction

    data class ShareClick(val postId: Long) : SideEffectOnly

    data class BookmarkClick(val postId: Long) : FeedUiAction

    data class BookmarkCancelClick(val postId: Long) : FeedUiAction

    data class PageClick(val page: Int) : FeedUiAction

    data object PageInputClick : StateOnly

    data object TermsClick : SideEffectOnly

    data object PrivacyPolicyClick : SideEffectOnly

    data object WelcomeHideTodayClick : FeedUiAction

    data object WelcomeCloseClick : FeedUiAction

    data object PageInputSubmit : FeedUiAction

    data object PageInputDismiss : FeedUiAction
}