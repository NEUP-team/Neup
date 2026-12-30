package com.neup

import androidx.compose.ui.window.ComposeViewport
import com.neup.di.platformModule
import com.neup.di.repositoryModule
import com.neup.di.useCaseModule
import com.neup.di.viewModelModule
import com.neup.presentation.App
import com.neup.presentation.util.installTextInputGuard
import org.koin.core.context.startKoin

fun main() {
    startKoin {
        modules(platformModule, repositoryModule, useCaseModule, viewModelModule)
    }

    installTextInputGuard()

    ComposeViewport {
        App()
    }
}