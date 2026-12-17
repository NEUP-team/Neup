package com.neup.presentation.ui.feed.model

import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook

sealed interface FeedUiAction {

    data class CategoryClick(val category: PostCategory?) : FeedUiAction

    data class HookClick(val hook: PostHook) : FeedUiAction

    data object ClearFiltersClick : FeedUiAction
}