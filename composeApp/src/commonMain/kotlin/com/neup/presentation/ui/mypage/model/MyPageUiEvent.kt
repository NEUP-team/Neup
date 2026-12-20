package com.neup.presentation.ui.mypage.model

sealed interface MyPageUiEvent {

    data object ShowLoadFailedSnackbar : MyPageUiEvent
}