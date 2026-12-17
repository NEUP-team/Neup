package com.neup

import androidx.compose.ui.window.ComposeViewport
import com.neup.di.repositoryModule
import com.neup.di.useCaseModule
import com.neup.di.viewModelModule
import com.neup.presentation.App
import org.koin.core.context.startKoin

fun main() {
    startKoin {
        modules(repositoryModule, useCaseModule, viewModelModule)
    }

    ComposeViewport {
        App()
    }
}