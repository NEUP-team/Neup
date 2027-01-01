package com.neup.presentation.ui.mypage

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.mapLoaded
import com.neup.presentation.ui.mypage.model.MyPageMutation
import com.neup.presentation.ui.mypage.model.MyPageUiState
import com.neup.presentation.ui.mypage.model.updateThanks

internal fun reduce(state: MyPageUiState, mutation: MyPageMutation): MyPageUiState =
    when (mutation) {
        is MyPageMutation.MyPageLoaded -> state.copy(loadState = LoadState.Loaded(mutation.data))

        MyPageMutation.MyPageLoadFailed -> state.copy(loadState = LoadState.Failed)

        is MyPageMutation.MyStatsLoaded -> {
            val loadState = state.loadState.mapLoaded { data -> data.copy(stats = mutation.stats) }
            state.copy(loadState = loadState)
        }

        is MyPageMutation.LoginStateChanged -> state.copy(loginState = mutation.loginState)

        is MyPageMutation.ThanksToggled -> {
            val loadState = state.loadState.mapLoaded { data ->
                val countChange = if (mutation.post.isThanked) 1 else -1
                val thankedPostCount = data.stats.thankedPostCount?.plus(countChange)
                data.copy(
                    stats = data.stats.copy(thankedPostCount = thankedPostCount),
                    thankedPosts = data.thankedPosts.updateThanks(mutation.post)
                )
            }
            state.copy(loadState = loadState)
        }

        is MyPageMutation.BookmarkChanged -> {
            val loadState = state.loadState.mapLoaded { data ->
                val countChange = if (mutation.isBookmarked) 1 else -1
                val bookmarkCount = data.stats.bookmarkCount + countChange
                data.copy(stats = data.stats.copy(bookmarkCount = bookmarkCount))
            }
            state.copy(loadState = loadState)
        }

        is MyPageMutation.PostUpdated -> {
            val updatedPost = mutation.post
            val loadState = state.loadState.mapLoaded { data ->
                val posts = data.posts.items.map { post ->
                    if (post.id == updatedPost.id) {
                        post.copy(subjectName = updatedPost.subjectName)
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

        MyPageMutation.MyCommentCreated -> {
            val loadState = state.loadState.mapLoaded { data ->
                val commentCount = data.stats.commentCount?.plus(1)
                data.copy(stats = data.stats.copy(commentCount = commentCount))
            }
            state.copy(loadState = loadState)
        }

        MyPageMutation.MyCommentDeleted -> {
            val loadState = state.loadState.mapLoaded { data ->
                val commentCount = data.stats.commentCount?.minus(1)
                data.copy(stats = data.stats.copy(commentCount = commentCount))
            }
            state.copy(loadState = loadState)
        }
    }