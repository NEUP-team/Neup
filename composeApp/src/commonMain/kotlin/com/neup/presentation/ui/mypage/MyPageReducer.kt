package com.neup.presentation.ui.mypage

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.mapLoaded
import com.neup.presentation.ui.mypage.model.MyPageMutation
import com.neup.presentation.ui.mypage.model.MyPageUiState

internal fun reduce(state: MyPageUiState, mutation: MyPageMutation): MyPageUiState =
    when (mutation) {
        is MyPageMutation.MyPageLoaded -> state.copy(loadState = LoadState.Loaded(mutation.data))

        MyPageMutation.MyPageLoadFailed -> state.copy(loadState = LoadState.Failed)

        is MyPageMutation.BookmarkChanged -> {
            val loadState = state.loadState.mapLoaded { data ->
                data.copy(
                    bookmarks = data.bookmarks.map { bookmark ->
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
            val loadState = state.loadState.mapLoaded { data ->
                data.copy(
                    posts = data.posts.map { post ->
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
            val loadState = state.loadState.mapLoaded { data ->
                val deletedPosts = data.posts.filter { post -> post.id == mutation.postId }
                val postCount = data.stats.postCount - deletedPosts.size
                val thanksCount =
                    data.stats.thanksCount - deletedPosts.sumOf { post -> post.thanksCount }
                data.copy(
                    stats = data.stats.copy(postCount = postCount, thanksCount = thanksCount),
                    posts = data.posts - deletedPosts.toSet()
                )
            }
            state.copy(loadState = loadState)
        }
    }