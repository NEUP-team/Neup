package com.neup.presentation.navigation

enum class MenuItem(val route: AppRoute) {
    FEED(AppRoute.Feed),
    SEARCH(AppRoute.Search),
    MY_PAGE(AppRoute.MyPage),
    POST_WRITE(AppRoute.PostWrite),
    REACTION(AppRoute.Reaction)
}