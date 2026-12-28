package com.neup.di

import com.neup.presentation.ui.feed.PostSharer
import com.neup.presentation.ui.feed.WebPostSharer
import org.koin.dsl.module

val platformModule = module {
    single<PostSharer> { WebPostSharer() }
}