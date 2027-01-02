package com.neup.di

import com.neup.domain.feature.auth.usecase.GetSignupUseCase
import com.neup.domain.feature.auth.usecase.LogoutUseCase
import com.neup.domain.feature.auth.usecase.RestoreLoginUseCase
import com.neup.domain.feature.auth.usecase.SignUpUseCase
import com.neup.domain.feature.post.usecase.AddBookmarkUseCase
import com.neup.domain.feature.post.usecase.CancelThanksUseCase
import com.neup.domain.feature.post.usecase.CreateCommentUseCase
import com.neup.domain.feature.post.usecase.CreatePostUseCase
import com.neup.domain.feature.post.usecase.DeleteCommentUseCase
import com.neup.domain.feature.post.usecase.DeletePostUseCase
import com.neup.domain.feature.post.usecase.GetBookmarkedPostsUseCase
import com.neup.domain.feature.post.usecase.GetCommentUseCase
import com.neup.domain.feature.post.usecase.GetCommentsUseCase
import com.neup.domain.feature.post.usecase.GetMyCommentsUseCase
import com.neup.domain.feature.post.usecase.GetMyPostsUseCase
import com.neup.domain.feature.post.usecase.GetMyReportsUseCase
import com.neup.domain.feature.post.usecase.GetMyStatsUseCase
import com.neup.domain.feature.post.usecase.GetThankedPostsUseCase
import com.neup.domain.feature.post.usecase.GetPostDetailUseCase
import com.neup.domain.feature.post.usecase.GetPostsUseCase
import com.neup.domain.feature.post.usecase.GetReactionsUseCase
import com.neup.domain.feature.post.usecase.GetRelatedPostsUseCase
import com.neup.domain.feature.post.usecase.GetUnseenReactionCountUseCase
import com.neup.domain.feature.post.usecase.MarkReactionsSeenUseCase
import com.neup.domain.feature.post.usecase.ReadReactionUseCase
import com.neup.domain.feature.post.usecase.RemoveBookmarkUseCase
import com.neup.domain.feature.post.usecase.ReportCommentUseCase
import com.neup.domain.feature.post.usecase.ReportPostUseCase
import com.neup.domain.feature.post.usecase.SendThanksUseCase
import com.neup.domain.feature.post.usecase.UpdatePostUseCase
import com.neup.domain.feature.user.usecase.GetLoginUserUseCase
import com.neup.domain.feature.user.usecase.GetMySanctionUseCase
import com.neup.domain.feature.user.usecase.UpdateAnalyticsConsentUseCase
import com.neup.domain.feature.user.usecase.UpdateMyConsentUseCase
import com.neup.domain.feature.user.usecase.UpdateNicknameUseCase
import com.neup.domain.feature.user.usecase.WithdrawUseCase
import com.neup.domain.feature.welcome.usecase.CloseWelcomeUseCase
import com.neup.domain.feature.welcome.usecase.HideWelcomeTodayUseCase
import com.neup.domain.feature.welcome.usecase.IsWelcomeHiddenUseCase
import org.koin.dsl.module

val useCaseModule = module {
    factory { GetPostsUseCase(get()) }
    factory { GetMyPostsUseCase(get()) }
    factory { GetRelatedPostsUseCase(get()) }
    factory { GetPostDetailUseCase(get()) }
    factory { GetMyStatsUseCase(get()) }
    factory { CreatePostUseCase(get()) }
    factory { UpdatePostUseCase(get()) }
    factory { DeletePostUseCase(get()) }
    factory { GetCommentsUseCase(get()) }
    factory { GetMyCommentsUseCase(get()) }
    factory { GetCommentUseCase(get()) }
    factory { CreateCommentUseCase(get()) }
    factory { DeleteCommentUseCase(get()) }
    factory { SendThanksUseCase(get()) }
    factory { CancelThanksUseCase(get()) }
    factory { GetThankedPostsUseCase(get()) }
    factory { GetBookmarkedPostsUseCase(get()) }
    factory { AddBookmarkUseCase(get()) }
    factory { RemoveBookmarkUseCase(get()) }
    factory { GetReactionsUseCase(get()) }
    factory { GetUnseenReactionCountUseCase(get()) }
    factory { ReadReactionUseCase(get()) }
    factory { MarkReactionsSeenUseCase(get()) }
    factory { GetMyReportsUseCase(get()) }
    factory { ReportPostUseCase(get()) }
    factory { ReportCommentUseCase(get()) }
    factory { RestoreLoginUseCase(get(), get()) }
    factory { GetSignupUseCase(get()) }
    factory { SignUpUseCase(get(), get()) }
    factory { LogoutUseCase(get()) }
    factory { GetLoginUserUseCase(get()) }
    factory { UpdateNicknameUseCase(get()) }
    factory { UpdateMyConsentUseCase(get()) }
    factory { UpdateAnalyticsConsentUseCase(get()) }
    factory { GetMySanctionUseCase(get()) }
    factory { WithdrawUseCase(get()) }
    factory { IsWelcomeHiddenUseCase(get()) }
    factory { CloseWelcomeUseCase(get()) }
    factory { HideWelcomeTodayUseCase(get()) }
}