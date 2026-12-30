package com.neup

import androidx.compose.ui.window.ComposeViewport
import com.neup.di.platformModule
import com.neup.di.repositoryModule
import com.neup.di.useCaseModule
import com.neup.di.viewModelModule
import com.neup.presentation.App
import com.neup.presentation.FirstLoadingEffect
import com.neup.presentation.limitFirstLoading
import com.neup.presentation.util.installDeleteKeyGuard
import com.neup.presentation.util.installEnterGuard
import com.neup.presentation.util.installTextInputGuard
import org.koin.core.context.startKoin

private const val APP_CONTAINER_ID = "app"

fun main() {
    startKoin {
        modules(platformModule, repositoryModule, useCaseModule, viewModelModule)
    }

    installEnterGuard()
    installTextInputGuard()
    installDeleteKeyGuard()
    limitFirstLoading()

    ComposeViewport(viewportContainerId = APP_CONTAINER_ID) {
        FirstLoadingEffect()

        App()
    }
}