package com.neup.presentation.ui.mypage.mythanks.model

sealed interface MyThanksUiEvent {

    data object NavigateBack : MyThanksUiEvent

    data class NavigateToPostDetail(val postId: Long) : MyThanksUiEvent

    data object ShowLoadFailedSnackbar : MyThanksUiEvent
}