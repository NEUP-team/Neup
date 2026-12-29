package com.neup.presentation.ui.mypage.mythanks.model

import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel
import com.neup.presentation.ui.model.CursorPageUiModel

internal sealed interface MyThanksMutation {

    data class MyThanksLoaded(
        val posts: CursorPageUiModel<PostUiModel>
    ) : MyThanksMutation

    data object MyThanksLoadFailed : MyThanksMutation

    data class NextMyThanksLoaded(
        val posts: CursorPageUiModel<PostUiModel>
    ) : MyThanksMutation

    data object NextMyThanksLoadFailed : MyThanksMutation

    data class ThanksToggled(val post: PostDetailUiModel) : MyThanksMutation
}