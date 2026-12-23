package com.neup.presentation.ui.mypage.myposts

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.append
import com.neup.presentation.ui.model.mapLoaded
import com.neup.presentation.ui.mypage.myposts.model.MyPostsMutation
import com.neup.presentation.ui.mypage.myposts.model.MyPostsUiAction
import com.neup.presentation.ui.mypage.myposts.model.MyPostsUiState

internal fun reduce(state: MyPostsUiState, action: MyPostsUiAction): MyPostsUiState =
    when (action) {
        is MyPostsUiAction.SideEffectOnly -> state

        MyPostsUiAction.EndReach -> {
            if (state.isEndReachEnabled) state.copy(isListLoading = true) else state
        }

        MyPostsUiAction.LoadMoreClick -> {
            if (state.isLoadMoreEnabled) {
                state.copy(isListLoading = true, isListLoadFailed = false)
            } else {
                state
            }
        }
    }

internal fun reduce(state: MyPostsUiState, mutation: MyPostsMutation): MyPostsUiState =
    when (mutation) {
        is MyPostsMutation.MyPostsLoaded -> state.copy(loadState = LoadState.Loaded(mutation.posts))

        MyPostsMutation.MyPostsLoadFailed -> state.copy(loadState = LoadState.Failed)

        is MyPostsMutation.NextMyPostsLoaded -> {
            val loadState = state.loadState.mapLoaded { posts ->
                posts.append(mutation.posts) { post -> post.id }
            }
            state.copy(loadState = loadState, isListLoading = false)
        }

        MyPostsMutation.NextMyPostsLoadFailed -> {
            state.copy(isListLoading = false, isListLoadFailed = true)
        }

        is MyPostsMutation.PostUpdated -> {
            val updatedPost = mutation.post
            val loadState = state.loadState.mapLoaded { posts ->
                val updatedPosts = posts.items.map { post ->
                    if (post.id == updatedPost.id) {
                        post.copy(
                            subjectName = updatedPost.subjectName,
                            category = updatedPost.category
                        )
                    } else {
                        post
                    }
                }
                posts.copy(items = updatedPosts)
            }
            state.copy(loadState = loadState)
        }

        is MyPostsMutation.PostDeleted -> {
            val loadState = state.loadState.mapLoaded { posts ->
                val remainingPosts = posts.items.filter { post -> post.id != mutation.postId }
                posts.copy(items = remainingPosts)
            }
            state.copy(loadState = loadState)
        }
    }