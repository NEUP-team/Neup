package com.neup.di

import com.neup.presentation.ui.feed.FeedViewModel
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.postdetail.PostDetailViewModel
import com.neup.presentation.ui.mypage.MyPageViewModel
import com.neup.presentation.ui.postwrite.PostWriteViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    single { PostChangeBus() }

    viewModel { FeedViewModel(get(), get()) }
    viewModel { params -> PostDetailViewModel(get(), get(), get(), get(), get(), params.get()) }
    viewModel { MyPageViewModel(get()) }
    viewModel { PostWriteViewModel(get()) }
}