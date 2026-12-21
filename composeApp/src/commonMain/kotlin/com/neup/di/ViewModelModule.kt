package com.neup.di

import com.neup.presentation.ui.feed.FeedViewModel
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.postdetail.PostDetailViewModel
import com.neup.presentation.ui.mypage.MyPageViewModel
import com.neup.presentation.ui.postwrite.PostWriteViewModel
import com.neup.presentation.ui.reaction.ReactionViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    single { PostChangeBus() }

    viewModel { FeedViewModel(get(), get()) }
    viewModel { params ->
        PostDetailViewModel(
            savedStateHandle = get(),
            getPostDetailUseCase = get(),
            getCommentsUseCase = get(),
            sendThanksUseCase = get(),
            cancelThanksUseCase = get(),
            createCommentUseCase = get(),
            deleteCommentUseCase = get(),
            postChangeBus = get(),
            uriHandler = params.get()
        )
    }
    viewModel { MyPageViewModel(get()) }
    viewModel { PostWriteViewModel(get()) }
    viewModel { ReactionViewModel(get(), get()) }
}