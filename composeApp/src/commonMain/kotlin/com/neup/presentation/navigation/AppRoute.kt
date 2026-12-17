package com.neup.presentation.navigation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed interface AppRoute {
    @Serializable
    @SerialName("feed")
    data object Feed : AppRoute

    @Serializable
    @SerialName("my-page")
    data object MyPage : AppRoute

    @Serializable
    @SerialName("post-write")
    data object PostWrite : AppRoute

    @Serializable
    @SerialName("not-found")
    data object NotFound : AppRoute
}