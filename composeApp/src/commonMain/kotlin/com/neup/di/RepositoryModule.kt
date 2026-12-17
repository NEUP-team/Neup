package com.neup.di

import com.neup.data.feature.post.repository.PostRepositoryImpl
import com.neup.domain.feature.post.repository.PostRepository
import org.koin.dsl.module

val repositoryModule = module {
    single<PostRepository> { PostRepositoryImpl() }
}