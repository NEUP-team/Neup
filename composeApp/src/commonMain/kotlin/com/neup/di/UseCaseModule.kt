package com.neup.di

import com.neup.domain.feature.post.usecase.GetPostDetailUseCase
import com.neup.domain.feature.post.usecase.GetPostsUseCase
import org.koin.dsl.module

val useCaseModule = module {
    factory { GetPostsUseCase(get()) }
    factory { GetPostDetailUseCase(get()) }
}