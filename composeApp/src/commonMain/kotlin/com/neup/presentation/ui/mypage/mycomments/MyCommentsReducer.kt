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

        is MyCommentsUiAction.CommentDeleteClick -> {
            state.copy(isCommentDeleteDialogVisible = true, deleteTargetComment = action.comment)
        }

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

        MyCommentsUiAction.CommentDeleteConfirm -> {
            if (state.isCommentDeleteRequestEnabled) {
                state.copy(
                    isCommentDeleteDialogVisible = false,
                    deleteTargetComment = null,
                    isRequesting = true
                )
            } else {
                state
            }
        }

        MyCommentsUiAction.CommentDeleteDismiss -> {
            state.copy(isCommentDeleteDialogVisible = false, deleteTargetComment = null)
        }
    }

internal fun reduce(state: MyCommentsUiState, mutation: MyCommentsMutation): MyCommentsUiState {
    val reduced = when (mutation) {
        MyCommentsMutation.RequestFailed -> state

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

        is MyCommentsMutation.CommentDeleted -> {
            val loadState = state.loadState.mapLoaded { comments ->
                val items = comments.items.filter { comment -> comment.id != mutation.commentId }
                comments.copy(items = items)
            }
            state.copy(loadState = loadState)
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

    return if (mutation is MyCommentsMutation.RequestFinished) {
        reduced.copy(isRequesting = false)
    } else {
        reduced
    }
}