package com.neup.presentation.ui.mypage.mycomments

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.append
import com.neup.presentation.ui.model.mapLoaded
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentsMutation
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentsUiAction
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentsUiState

internal fun reduce(state: MyCommentsUiState, action: MyCommentsUiAction): MyCommentsUiState =
    when (action) {
        is MyCommentsUiAction.SideEffectOnly -> state

        MyCommentsUiAction.EndReach -> {
            if (state.isEndReachEnabled) state.copy(isListLoading = true) else state
        }

        MyCommentsUiAction.LoadMoreClick -> {
            if (state.isLoadMoreEnabled) {
                state.copy(isListLoading = true, isListLoadFailed = false)
            } else {
                state
            }
        }
    }

internal fun reduce(state: MyCommentsUiState, mutation: MyCommentsMutation): MyCommentsUiState =
    when (mutation) {
        is MyCommentsMutation.MyCommentsLoaded -> {
            state.copy(loadState = LoadState.Loaded(mutation.comments))
        }

        MyCommentsMutation.MyCommentsLoadFailed -> state.copy(loadState = LoadState.Failed)

        is MyCommentsMutation.NextMyCommentsLoaded -> {
            val loadState = state.loadState.mapLoaded { comments ->
                comments.append(mutation.comments) { comment -> comment.id }
            }
            state.copy(loadState = loadState, isListLoading = false)
        }

        MyCommentsMutation.NextMyCommentsLoadFailed -> {
            state.copy(isListLoading = false, isListLoadFailed = true)
        }

        is MyCommentsMutation.PostUpdated -> {
            val updatedPost = mutation.post
            val loadState = state.loadState.mapLoaded { comments ->
                val items = comments.items.map { comment ->
                    if (comment.postId == updatedPost.id) {
                        comment.copy(subjectName = updatedPost.subjectName)
                    } else {
                        comment
                    }
                }
                comments.copy(items = items)
            }
            state.copy(loadState = loadState)
        }

        is MyCommentsMutation.PostDeleted -> {
            val loadState = state.loadState.mapLoaded { comments ->
                val items = comments.items.filter { comment -> comment.postId != mutation.postId }
                comments.copy(items = items)
            }
            state.copy(loadState = loadState)
        }

        is MyCommentsMutation.MyCommentCreated -> {
            val loadState = state.loadState.mapLoaded { comments ->
                comments.copy(items = listOf(mutation.comment) + comments.items)
            }
            state.copy(loadState = loadState)
        }

        is MyCommentsMutation.MyCommentDeleted -> {
            val loadState = state.loadState.mapLoaded { comments ->
                val items = comments.items.filter { comment -> comment.id != mutation.commentId }
                comments.copy(items = items)
            }
            state.copy(loadState = loadState)
        }
    }