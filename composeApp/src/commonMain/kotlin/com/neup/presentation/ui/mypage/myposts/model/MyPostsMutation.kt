package com.neup.presentation.ui.mypage.myposts.model

import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.mypage.model.MyPostUiModel

internal sealed interface MyPostsMutation {

    data class MyPostsLoaded(val posts: CursorPageUiModel<MyPostUiModel>) : MyPostsMutation

    data object MyPostsLoadFailed : MyPostsMutation

    data class NextMyPostsLoaded(val posts: CursorPageUiModel<MyPostUiModel>) : MyPostsMutation

    data object NextMyPostsLoadFailed : MyPostsMutation

    data class PostUpdated(val post: PostDetailUiModel) : MyPostsMutation

    data class PostDeleted(val postId: Long) : MyPostsMutation
}