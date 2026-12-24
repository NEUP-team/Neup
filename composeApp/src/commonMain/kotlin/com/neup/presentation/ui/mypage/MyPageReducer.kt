package com.neup.presentation.ui.mypage

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.mapLoaded
import com.neup.presentation.ui.mypage.model.MyPageMutation
import com.neup.presentation.ui.mypage.model.MyPageUiState
import com.neup.presentation.ui.mypage.model.updateBookmark

internal fun reduce(state: MyPageUiState, mutation: MyPageMutation): MyPageUiState =
    when (mutation) {
        is MyPageMutation.MyPageLoaded -> state.copy(loadState = LoadState.Loaded(mutation.data))

        MyPageMutation.MyPageLoadFailed -> state.copy(loadState = LoadState.Failed)

        is MyPageMutation.LoginStateChanged -> state.copy(loginState = mutation.loginState)

        is MyPageMutation.BookmarkChanged -> {
            val loadState = state.loadState.mapLoaded { data ->
                val countChange = if (mutation.post.isBookmarked) 1 else -1
                val bookmarkCount = data.stats.bookmarkCount + countChange
                val bookmarks = data.bookmarks.updateBookmark(mutation.post)
                data.copy(
                    stats = data.stats.copy(bookmarkCount = bookmarkCount),
                    bookmarks = bookmarks
                )
            }
            state.copy(loadState = loadState)
        }

        is MyPageMutation.PostUpdated -> {
            val updatedPost = mutation.post
            val loadState = state.loadState.mapLoaded { data ->
                val posts = data.posts.items.map { post ->
                    if (post.id == updatedPost.id) {
                        post.copy(
                            subjectName = updatedPost.subjectName,
                            category = updatedPost.category
                        )
                    } else {
                        post
                    }
                }
                data.copy(posts = data.posts.copy(items = posts))
            }
            state.copy(loadState = loadState)
        }

        is MyPageMutation.PostDeleted -> {
            val loadState = state.loadState.mapLoaded { data ->
                val deletedPost = data.posts.items.find { post -> post.id == mutation.postId }
                val posts = data.posts.items.filter { post -> post.id != mutation.postId }
                val postCount = data.stats.postCount - 1
                val deletedThanksCount = deletedPost?.thanksCount ?: mutation.thanksCount
                val thanksCount = data.stats.thanksCount - deletedThanksCount
                data.copy(
                    stats = data.stats.copy(postCount = postCount, thanksCount = thanksCount),
                    posts = data.posts.copy(items = posts)
                )
            }
            state.copy(loadState = loadState)
        }
    }