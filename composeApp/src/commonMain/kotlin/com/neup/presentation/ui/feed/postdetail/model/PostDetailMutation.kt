package com.neup.presentation.ui.feed.postdetail.model

internal sealed interface PostDetailMutation {

    sealed interface RequestFinished : PostDetailMutation

    data object RequestFailed : RequestFinished

    data class PostDetailLoaded(val page: PostDetailPage) : PostDetailMutation

    data object PostDetailNotFound : PostDetailMutation

    data object PostDetailLoadFailed : PostDetailMutation

    data object ThanksSent : RequestFinished

    data object ThanksCanceled : RequestFinished
}