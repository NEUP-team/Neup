package com.neup.di

import com.neup.data.common.network.AccessTokenManager
import com.neup.data.common.network.NeupHttpClient
import com.neup.data.feature.auth.api.AuthApi
import com.neup.data.feature.auth.repository.AuthRepositoryImpl
import com.neup.data.feature.post.api.PostApi
import com.neup.data.feature.post.repository.PostRepositoryImpl
import com.neup.data.feature.user.api.UserApi
import com.neup.data.feature.user.repository.UserRepositoryImpl
import com.neup.data.feature.welcome.repository.WelcomeRepositoryImpl
import com.neup.domain.feature.auth.repository.AuthRepository
import com.neup.domain.feature.post.repository.PostRepository
import com.neup.domain.feature.user.repository.UserRepository
import com.neup.domain.feature.welcome.repository.WelcomeRepository
import com.neup.presentation.LoginSession
import com.neup.presentation.model.LoginState
import org.koin.dsl.module

val repositoryModule = module {
    single { NeupHttpClient() }
    single { AuthApi(get()) }
    single { UserApi(get()) }
    single { PostApi(get()) }
    single {
        AccessTokenManager(
            authApi = get(),
            onLoginExpired = { get<LoginSession>().update(LoginState.LoggedOut) },
            onConsentRequired = { get<LoginSession>().requestConsent() }
        )
    }

    single<PostRepository> { PostRepositoryImpl(get(), get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<UserRepository> { UserRepositoryImpl(get(), get()) }
    single<WelcomeRepository> { WelcomeRepositoryImpl() }
}