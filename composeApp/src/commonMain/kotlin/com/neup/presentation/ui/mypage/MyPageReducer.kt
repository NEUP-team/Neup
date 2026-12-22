package com.neup.presentation.ui.mypage

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.mapLoaded
import com.neup.presentation.ui.mypage.model.MyPageMutation
import com.neup.presentation.ui.mypage.model.MyPageUiState

internal fun reduce(state: MyPageUiState, mutation: MyPageMutation): MyPageUiState =
    when (mutation) {
        is MyPageMutation.MyPageLoaded -> state.copy(loadState = LoadState.Loaded(mutation.page))

        MyPageMutation.MyPageLoadFailed -> state.copy(loadState = LoadState.Failed)

        is MyPageMutation.BookmarkChanged -> {
            val loadState = state.loadState.mapLoaded { page ->
                page.copy(
                    bookmarks = page.bookmarks.map { bookmark ->
                        if (bookmark.id == mutation.postId) {
                            bookmark.copy(isBookmarked = mutation.isBookmarked)
                        } else {
                            bookmark
                        }
                    }
                )
            }
            state.copy(loadState = loadState)
        }

        is MyPageMutation.PostUpdated -> {
            val updatedPost = mutation.post
            val loadState = state.loadState.mapLoaded { page ->
                page.copy(
                    posts = page.posts.map { post ->
                        if (post.id == updatedPost.id) {
                            post.copy(
                                subjectName = updatedPost.subjectName,
                                category = updatedPost.category
                            )
                        } else {
                            post
                        }
                    }
                )
            }
            state.copy(loadState = loadState)
        }

        is MyPageMutation.PostDeleted -> {
            val loadState = state.loadState.mapLoaded { page ->
                page.copy(posts = page.posts.filter { post -> post.id != mutation.postId })
            }
            state.copy(loadState = loadState)
        }
    }