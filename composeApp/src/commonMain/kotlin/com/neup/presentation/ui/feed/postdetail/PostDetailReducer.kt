package com.neup.presentation.ui.feed.postdetail

import com.neup.presentation.ui.feed.postdetail.model.PostDetailDialog
import com.neup.presentation.ui.feed.postdetail.model.PostDetailMutation
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiAction
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiState
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.append
import com.neup.presentation.ui.model.mapLoaded

internal fun reduce(state: PostDetailUiState, action: PostDetailUiAction): PostDetailUiState =
    when (action) {
        is PostDetailUiAction.SideEffectOnly -> state

        PostDetailUiAction.ThanksClick -> {
            if (state.isThanksRequestable) state.copy(isRequesting = true) else state
        }

        PostDetailUiAction.ThanksCancelClick -> {
            if (state.isThanksRequestEnabled) state.copy(isRequesting = true) else state
        }

        PostDetailUiAction.BookmarkClick -> {
            if (state.isBookmarkRequestable) state.copy(isRequesting = true) else state
        }

        PostDetailUiAction.BookmarkCancelClick -> {
            if (state.isBookmarkRequestEnabled) state.copy(isRequesting = true) else state
        }

        PostDetailUiAction.PostDeleteClick -> state.copy(dialog = PostDetailDialog.POST_DELETE)

        PostDetailUiAction.CommentSubmitClick -> {
            if (state.isCommentSubmittable) state.copy(isRequesting = true) else state
        }

        is PostDetailUiAction.CommentDeleteClick -> {
            state.copy(
                dialog = PostDetailDialog.COMMENT_DELETE,
                deleteTargetCommentId = action.commentId
            )
        }

        PostDetailUiAction.CommentsLoadMoreClick -> {
            if (state.isCommentsLoadMoreEnabled) state.copy(isCommentListLoading = true) else state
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

        is PostDetailMutation.NextCommentsLoaded -> {
            val loadState = state.loadState.mapLoaded { data ->
                val comments = data.comments.append(mutation.comments) { comment -> comment.id }
                val sortedComments = comments.items.sortedBy { comment -> comment.createdAt }
                data.copy(comments = comments.copy(items = sortedComments))
            }
            state.copy(loadState = loadState, isCommentListLoading = false)
        }

        PostDetailMutation.NextCommentsLoadFailed -> state.copy(isCommentListLoading = false)

        is PostDetailMutation.LoginStateChanged -> state.copy(loginState = mutation.loginState)

        PostDetailMutation.ThanksSent -> {
            val loadState = state.loadState.mapLoaded { data ->
                val thanksCount = data.post.thanksCount + 1
                val comments = data.comments.items.map { comment ->
                    if (comment.isMine) comment.copy(hasSentThanks = true) else comment
                }
                data.copy(
                    post = data.post.copy(thanksCount = thanksCount, isThanked = true),
                    comments = data.comments.copy(items = comments)
                )
            }
            state.copy(loadState = loadState)
        }

        PostDetailMutation.ThanksCanceled -> {
            val loadState = state.loadState.mapLoaded { data ->
                val thanksCount = data.post.thanksCount - 1
                val comments = data.comments.items.map { comment ->
                    if (comment.isMine) comment.copy(hasSentThanks = false) else comment
                }
                data.copy(
                    post = data.post.copy(thanksCount = thanksCount, isThanked = false),
                    comments = data.comments.copy(items = comments)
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
                val commentCount = data.post.commentCount + 1
                val comments = data.comments.items + mutation.comment
                data.copy(
                    post = data.post.copy(commentCount = commentCount),
                    comments = data.comments.copy(items = comments)
                )
            }
            state.copy(loadState = loadState)
        }

        is PostDetailMutation.CommentDeleted -> {
            val loadState = state.loadState.mapLoaded { data ->
                val commentCount = data.post.commentCount - 1
                val comments = data.comments.items.filterNot { it.id == mutation.commentId }
                data.copy(
                    post = data.post.copy(commentCount = commentCount),
                    comments = data.comments.copy(items = comments)
                )
            }
            state.copy(loadState = loadState)
        }

        is PostDetailMutation.PostUpdated -> {
            val loadState = state.loadState.mapLoaded { data ->
                if (data.post.id == mutation.post.id) {
                    val relatedPosts = data.relatedPosts.items.filter { relatedPost ->
                        relatedPost.hooks.any { hook -> hook in mutation.post.hooks }
                    }
                    data.copy(
                        post = mutation.post,
                        relatedPosts = data.relatedPosts.copy(items = relatedPosts)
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