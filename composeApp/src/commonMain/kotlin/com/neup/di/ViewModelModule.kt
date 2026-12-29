package com.neup.di

import com.neup.presentation.AppViewModel
import com.neup.presentation.LoginGuide
import com.neup.presentation.LoginSession
import com.neup.presentation.ui.feed.FeedViewModel
import com.neup.presentation.ui.feed.PostChangeBus
import com.neup.presentation.ui.feed.postdetail.PostDetailViewModel
import com.neup.presentation.ui.feed.relatedposts.RelatedPostsViewModel
import com.neup.presentation.ui.login.LoginViewModel
import com.neup.presentation.ui.login.logincallback.LoginCallbackViewModel
import com.neup.presentation.ui.login.nickname.NicknameViewModel
import com.neup.presentation.ui.mypage.MyPageViewModel
import com.neup.presentation.ui.mypage.mybookmarks.MyBookmarksViewModel
import com.neup.presentation.ui.mypage.myposts.MyPostsViewModel
import com.neup.presentation.ui.mypage.settings.SettingsViewModel
import com.neup.presentation.ui.postwrite.PostWriteViewModel
import com.neup.presentation.ui.reaction.ReactionChangeBus
import com.neup.presentation.ui.reaction.ReactionViewModel
import com.neup.presentation.ui.search.SearchViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    single { LoginSession() }
    single { LoginGuide() }
    single { PostChangeBus() }
    single { ReactionChangeBus() }

    viewModel { AppViewModel(get(), get(), get(), get(), get()) }
    viewModel { LoginViewModel(get()) }
    viewModel { params ->
        LoginCallbackViewModel(
            isLoginFailed = params[0],
            isAccountRestored = params[1],
            getMyInfoUseCase = get(),
            loginSession = get()
        )
    }
    viewModel { params ->
        NicknameViewModel(
            mode = params.get(),
            updateNicknameUseCase = get(),
            loginSession = get()
        )
    }
    viewModel { FeedViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { SearchViewModel(get(), get()) }
    viewModel { params ->
        PostDetailViewModel(
            savedStateHandle = get(),
            getPostDetailUseCase = get(),
            getRelatedPostsUseCase = get(),
            getCommentsUseCase = get(),
            sendThanksUseCase = get(),
            cancelThanksUseCase = get(),
            addBookmarkUseCase = get(),
            removeBookmarkUseCase = get(),
            createCommentUseCase = get(),
            deleteCommentUseCase = get(),
            deletePostUseCase = get(),
            reportPostUseCase = get(),
            reportCommentUseCase = get(),
            loginSession = get(),
            loginGuide = get(),
            postChangeBus = get(),
            uriHandler = params.get(),
            postSharer = get()
        )
    }
    viewModel { RelatedPostsViewModel(get(), get(), get()) }
    viewModel { MyPageViewModel(get(), get(), get(), get(), get()) }
    viewModel { MyPostsViewModel(get(), get()) }
    viewModel { MyBookmarksViewModel(get(), get()) }
    viewModel { SettingsViewModel(get(), get(), get()) }
    viewModel { params ->
        PostWriteViewModel(
            mode = params.get(),
            savedStateHandle = get(),
            getPostDetailUseCase = get(),
            createPostUseCase = get(),
            updatePostUseCase = get(),
            loginSession = get(),
            loginGuide = get(),
            postChangeBus = get()
        )
    }
    viewModel { ReactionViewModel(get(), get(), get(), get(), get()) }
}