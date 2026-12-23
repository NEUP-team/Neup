package com.neup.presentation.ui.mypage

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.mapLoaded
import com.neup.presentation.ui.mypage.model.MyPageMutation
import com.neup.presentation.ui.mypage.model.MyPageUiState

internal fun reduce(state: MyPageUiState, mutation: MyPageMutation): MyPageUiState =
    when (mutation) {
        is MyPageMutation.MyPageLoaded -> state.copy(loadState = LoadState.Loaded(mutation.data))

        MyPageMutation.MyPageLoadFailed -> state.copy(loadState = LoadState.Failed)

        is MyPageMutation.MyPostsLoaded -> {
            val loadState = state.loadState.mapLoaded { data ->
                val stats = data.stats.copy(
                    postCount = mutation.stats.postCount,
                    thanksCount = mutation.stats.thanksCount
                )
                data.copy(stats = stats, posts = mutation.posts)
            }
            state.copy(loadState = loadState)
        }

        is MyPageMutation.MyBookmarksLoaded -> {
            val loadState = state.loadState.mapLoaded { data ->
                val stats = data.stats.copy(bookmarkCount = mutation.stats.bookmarkCount)
                data.copy(stats = stats, bookmarks = mutation.bookmarks)
            }
            state.copy(loadState = loadState)
        }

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