package com.neup.presentation.ui.mypage.model

sealed interface MyPageUiAction {

    sealed interface StateOnly : MyPageUiAction

    sealed interface SideEffectOnly : MyPageUiAction

    data object NicknameClick : SideEffectOnly

    data object LogoutClick : MyPageUiAction

    data object WithdrawalClick : StateOnly

    data object PostsViewAllClick : SideEffectOnly

    data class PostClick(val postId: Long) : SideEffectOnly

    data object BookmarksViewAllClick : SideEffectOnly

    data object WithdrawalConfirm : MyPageUiAction

    data object WithdrawalDismiss : StateOnly
}