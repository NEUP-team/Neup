package com.neup.di

import com.neup.presentation.link.LinkOpener
import com.neup.presentation.link.WebLinkOpener
import com.neup.presentation.ui.feed.PostSharer
import com.neup.presentation.ui.feed.WebPostSharer
import com.neup.presentation.ui.login.LoginProviderNavigation
import com.neup.presentation.ui.login.WebLoginProviderNavigation
import org.koin.dsl.module

val platformModule = module {
    single<LinkOpener> { WebLinkOpener() }
    single<PostSharer> { WebPostSharer() }
    single<LoginProviderNavigation> { WebLoginProviderNavigation() }
}