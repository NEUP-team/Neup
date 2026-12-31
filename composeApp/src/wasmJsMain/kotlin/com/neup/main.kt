package com.neup

import androidx.compose.ui.window.ComposeViewport
import com.neup.di.platformModule
import com.neup.di.repositoryModule
import com.neup.di.useCaseModule
import com.neup.di.viewModelModule
import com.neup.presentation.App
import com.neup.presentation.FirstLoadingEffect
import com.neup.presentation.limitFirstLoading
import org.koin.core.context.startKoin

private const val APP_CONTAINER_ID = "app"

fun main() {
    startKoin {
        modules(platformModule, repositoryModule, useCaseModule, viewModelModule)
    }

    limitFirstLoading()

    ComposeViewport(viewportContainerId = APP_CONTAINER_ID) {
        FirstLoadingEffect()

        App()
    }
}