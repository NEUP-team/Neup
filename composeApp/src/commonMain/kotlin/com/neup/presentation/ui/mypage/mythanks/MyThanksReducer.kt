package com.neup.presentation.ui.mypage.mythanks

import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.append
import com.neup.presentation.ui.model.mapLoaded
import com.neup.presentation.ui.mypage.model.updateThanks
import com.neup.presentation.ui.mypage.mythanks.model.MyThanksMutation
import com.neup.presentation.ui.mypage.mythanks.model.MyThanksUiAction
import com.neup.presentation.ui.mypage.mythanks.model.MyThanksUiState

internal fun reduce(state: MyThanksUiState, action: MyThanksUiAction): MyThanksUiState =
    when (action) {
        is MyThanksUiAction.SideEffectOnly -> state

        MyThanksUiAction.EndReach -> {
            if (state.isEndReachEnabled) state.copy(isListLoading = true) else state
        }

        MyThanksUiAction.LoadMoreClick -> {
            if (state.isLoadMoreEnabled) {
                state.copy(isListLoading = true, isListLoadFailed = false)
            } else {
                state
            }
        }
    }

internal fun reduce(state: MyThanksUiState, mutation: MyThanksMutation): MyThanksUiState =
    when (mutation) {
        is MyThanksMutation.MyThanksLoaded -> {
            state.copy(loadState = LoadState.Loaded(mutation.posts))
        }

        MyThanksMutation.MyThanksLoadFailed -> state.copy(loadState = LoadState.Failed)

        is MyThanksMutation.NextMyThanksLoaded -> {
            val loadState = state.loadState.mapLoaded { posts ->
                posts.append(mutation.posts) { post -> post.id }
            }
            state.copy(loadState = loadState, isListLoading = false)
        }

        MyThanksMutation.NextMyThanksLoadFailed -> {
            state.copy(isListLoading = false, isListLoadFailed = true)
        }

        is MyThanksMutation.ThanksToggled -> {
            val loadState = state.loadState.mapLoaded { posts ->
                posts.updateThanks(mutation.post)
            }
            state.copy(loadState = loadState)
        }
    }