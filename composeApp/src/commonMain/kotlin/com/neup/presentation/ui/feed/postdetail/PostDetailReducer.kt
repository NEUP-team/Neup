package com.neup.presentation.ui.feed.postdetail

import com.neup.presentation.ui.feed.postdetail.model.PostDetailDialog
import com.neup.presentation.ui.feed.postdetail.model.PostDetailMutation
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiAction
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiState
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.mapLoaded

internal fun reduce(state: PostDetailUiState, action: PostDetailUiAction): PostDetailUiState =
    when (action) {
        is PostDetailUiAction.SideEffectOnly -> state

        PostDetailUiAction.ThanksClick -> {
            if (state.isThanksRequestEnabled) state.copy(isRequesting = true) else state
        }

        PostDetailUiAction.ThanksCancelClick -> {
            if (state.isThanksRequestEnabled) state.copy(isRequesting = true) else state
        }

        PostDetailUiAction.BookmarkClick -> {
            if (state.isBookmarkRequestEnabled) state.copy(isRequesting = true) else state
        }

        PostDetailUiAction.BookmarkCancelClick -> {
            if (state.isBookmarkRequestEnabled) state.copy(isRequesting = true) else state
        }

        PostDetailUiAction.PostDeleteClick -> state.copy(dialog = PostDetailDialog.POST_DELETE)

        PostDetailUiAction.CommentSubmitClick -> {
            if (state.isCommentSubmitEnabled) state.copy(isRequesting = true) else state
        }

        is PostDetailUiAction.CommentDeleteClick -> {
            state.copy(
                dialog = PostDetailDialog.COMMENT_DELETE,
                deleteTargetCommentId = action.commentId
            )
        }

        PostDetailUiAction.PostDeleteConfirm -> {
            if (state.isPostDeleteRequestEnabled) {
                state.copy(dialog = null, isRequesting = true)
            } else {
                state
            }
        }

        PostDetailUiAction.PostDeleteDismiss -> state.copy(dialog = null)

        PostDetailUiAction.CommentDeleteConfirm -> {
            if (state.isCommentDeleteRequestEnabled) {
                state.copy(
                    dialog = null,
                    deleteTargetCommentId = null,
                    isRequesting = true
                )
            } else {
                state
            }
        }

        PostDetailUiAction.CommentDeleteDismiss -> {
            state.copy(dialog = null, deleteTargetCommentId = null)
        }
    }

internal fun reduce(state: PostDetailUiState, mutation: PostDetailMutation): PostDetailUiState {
    val reduced = when (mutation) {
        PostDetailMutation.RequestFailed -> state

        is PostDetailMutation.PostDetailLoaded -> {
            state.copy(loadState = LoadState.Loaded(mutation.data))
        }

        PostDetailMutation.PostDetailNotFound -> {
            state.copy(loadState = LoadState.NotFound)
        }

        PostDetailMutation.PostDetailLoadFailed -> {
            state.copy(loadState = LoadState.Failed)
        }

        is PostDetailMutation.RelatedPostsLoaded -> {
            val loadState = state.loadState.mapLoaded { data ->
                data.copy(relatedPosts = mutation.relatedPosts)
            }
            state.copy(loadState = loadState)
        }

        PostDetailMutation.ThanksSent -> {
            val loadState = state.loadState.mapLoaded { data ->
                val thanksCount = data.post.thanksCount + 1
                data.copy(
                    post = data.post.copy(thanksCount = thanksCount, isThanked = true),
                    comments = data.comments.map { comment ->
                        if (comment.isMine) comment.copy(hasSentThanks = true) else comment
                    }
                )
            }
            state.copy(loadState = loadState)
        }

        PostDetailMutation.ThanksCanceled -> {
            val loadState = state.loadState.mapLoaded { data ->
                val thanksCount = data.post.thanksCount - 1
                data.copy(
                    post = data.post.copy(thanksCount = thanksCount, isThanked = false),
                    comments = data.comments.map { comment ->
                        if (comment.isMine) comment.copy(hasSentThanks = false) else comment
                    }
                )
            }
            state.copy(loadState = loadState)
        }

        PostDetailMutation.BookmarkAdded -> {
            val loadState = state.loadState.mapLoaded { data ->
                data.copy(post = data.post.copy(isBookmarked = true))
            }
            state.copy(loadState = loadState)
        }

        PostDetailMutation.BookmarkRemoved -> {
            val loadState = state.loadState.mapLoaded { data ->
                data.copy(post = data.post.copy(isBookmarked = false))
            }
            state.copy(loadState = loadState)
        }

        is PostDetailMutation.CommentInputEdited -> {
            state.copy(isCommentInputFilled = mutation.isFilled)
        }

        is PostDetailMutation.CommentCreated -> {
            val loadState = state.loadState.mapLoaded { data ->
                data.copy(comments = data.comments + mutation.comment)
            }
            state.copy(loadState = loadState)
        }

        is PostDetailMutation.CommentDeleted -> {
            val loadState = state.loadState.mapLoaded { data ->
                data.copy(comments = data.comments.filterNot { it.id == mutation.commentId })
            }
            state.copy(loadState = loadState)
        }

        is PostDetailMutation.PostUpdated -> {
            val loadState = state.loadState.mapLoaded { data ->
                if (data.post.id == mutation.post.id) {
                    data.copy(
                        post = mutation.post,
                        relatedPosts = data.relatedPosts.copy(
                            items = data.relatedPosts.items.filter { relatedPost ->
                                relatedPost.hooks.any { hook -> hook in mutation.post.hooks }
                            }
                        )
                    )
                } else {
                    data
                }
            }
            state.copy(loadState = loadState)
        }
    }

    return if (mutation is PostDetailMutation.RequestFinished) {
        reduced.copy(isRequesting = false)
    } else {
        reduced
    }
}