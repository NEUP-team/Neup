package com.neup.presentation.ui.mypage.model

sealed interface MyPageUiAction {

    data class PostClick(val postId: Long) : MyPageUiAction
}