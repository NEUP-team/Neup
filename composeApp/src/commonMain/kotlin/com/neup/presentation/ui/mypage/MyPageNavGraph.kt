package com.neup.presentation.ui.mypage

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute

fun NavGraphBuilder.myPageGraph() {
    composable<AppRoute.MyPage> {
        MyPageScreen()
    }
}