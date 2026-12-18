package com.neup.presentation.ui.feed.postdetail.model

sealed interface PostDetailUiAction {

    data object BackClick : PostDetailUiAction

    data object FeedClick : PostDetailUiAction
}