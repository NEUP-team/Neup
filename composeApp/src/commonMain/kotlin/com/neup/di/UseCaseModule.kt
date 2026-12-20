package com.neup.di

import com.neup.domain.feature.post.usecase.CancelThanksUseCase
import com.neup.domain.feature.post.usecase.CreatePostUseCase
import com.neup.domain.feature.post.usecase.GetPostDetailUseCase
import com.neup.domain.feature.post.usecase.GetPostsUseCase
import com.neup.domain.feature.post.usecase.SendThanksUseCase
import org.koin.dsl.module

val useCaseModule = module {
    factory { GetPostsUseCase(get()) }
    factory { GetPostDetailUseCase(get()) }
    factory { CreatePostUseCase(get()) }
    factory { SendThanksUseCase(get()) }
    factory { CancelThanksUseCase(get()) }
}