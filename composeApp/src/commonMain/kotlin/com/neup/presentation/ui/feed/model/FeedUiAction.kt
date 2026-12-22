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

    data class PageClick(val page: Int) : FeedUiAction

    data object PageInputClick : StateOnly

    data object PageInputSubmit : FeedUiAction

    data object PageInputDismiss : FeedUiAction
}