package com.neup.presentation.ui.postwrite

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.neup.presentation.navigation.AppRoute

fun NavGraphBuilder.postWriteGraph() {
    composable<AppRoute.PostWrite> {
        PostWriteScreen()
    }
}