package com.neup.di

import com.neup.presentation.ui.feed.FeedViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { FeedViewModel(get()) }
}