package com.neup.presentation.ui.mypage

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.append
import com.neup.presentation.ui.model.mapLoaded
import com.neup.presentation.ui.mypage.model.MyPageMutation
import com.neup.presentation.ui.mypage.model.MyPageUiAction
import com.neup.presentation.ui.mypage.model.MyPageUiState

internal fun reduce(state: MyPageUiState, action: MyPageUiAction): MyPageUiState =
    when (action) {
        is MyPageUiAction.SideEffectOnly -> state

        MyPageUiAction.PostsLoadMoreClick -> {
            if (state.isPostsLoadMoreEnabled) state.copy(isPostListLoading = true) else state
        }

        MyPageUiAction.BookmarksLoadMoreClick -> {
            if (state.isBookmarksLoadMoreEnabled) {
                state.copy(isBookmarkListLoading = true)
            } else {
                state
            }
        }
    }

internal fun reduce(state: MyPageUiState, mutation: MyPageMutation): MyPageUiState =
    when (mutation) {
        is MyPageMutation.MyPageLoaded -> state.copy(loadState = LoadState.Loaded(mutation.data))

        MyPageMutation.MyPageLoadFailed -> state.copy(loadState = LoadState.Failed)

        is MyPageMutation.NextPostsLoaded -> {
            val loadState = state.loadState.mapLoaded { data ->
                val posts = data.posts.append(mutation.posts) { post -> post.id }
                data.copy(posts = posts)
            }
            state.copy(loadState = loadState, isPostListLoading = false)
        }

        MyPageMutation.NextPostsLoadFailed -> state.copy(isPostListLoading = false)

        is MyPageMutation.NextBookmarksLoaded -> {
            val loadState = state.loadState.mapLoaded { data ->
                val bookmarks =
                    data.bookmarks.append(mutation.bookmarks) { bookmark -> bookmark.id }
                data.copy(bookmarks = bookmarks)
            }
            state.copy(loadState = loadState, isBookmarkListLoading = false)
        }

        MyPageMutation.NextBookmarksLoadFailed -> state.copy(isBookmarkListLoading = false)

        is MyPageMutation.BookmarkChanged -> {
            val loadState = state.loadState.mapLoaded { data ->
                val bookmarks = data.bookmarks.items.map { bookmark ->
                    if (bookmark.id == mutation.postId) {
                        bookmark.copy(isBookmarked = mutation.isBookmarked)
                    } else {
                        bookmark
                    }
                }
                data.copy(bookmarks = data.bookmarks.copy(items = bookmarks))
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
                val deletedPosts = data.posts.items.filter { post -> post.id == mutation.postId }
                val posts = data.posts.items - deletedPosts.toSet()
                val postCount = data.stats.postCount - deletedPosts.size
                val thanksCount =
                    data.stats.thanksCount - deletedPosts.sumOf { post -> post.thanksCount }
                data.copy(
                    stats = data.stats.copy(postCount = postCount, thanksCount = thanksCount),
                    posts = data.posts.copy(items = posts)
                )
            }
            state.copy(loadState = loadState)
        }
    }