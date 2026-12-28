package com.neup.presentation.ui.mypage.model

import com.neup.domain.common.model.CursorPageBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel
import com.neup.presentation.ui.model.CursorPageUiModel

data class MyBookmarkUiModel(
    val id: Long,
    val subjectName: String,
    val authorNickname: String
)

fun PostBoard.toMyBookmarkUiModel(): MyBookmarkUiModel = MyBookmarkUiModel(
    id = id,
    subjectName = subjectName,
    authorNickname = author.nickname
)

fun PostDetailUiModel.toMyBookmarkUiModel(): MyBookmarkUiModel = MyBookmarkUiModel(
    id = id,
    subjectName = subjectName,
    authorNickname = authorNickname
)

fun CursorPageBoard<PostBoard>.toMyBookmarksUiModel(): CursorPageUiModel<MyBookmarkUiModel> =
    CursorPageUiModel(
        items = items.map { it.toMyBookmarkUiModel() },
        nextCursor = nextCursor
    )

fun CursorPageUiModel<MyBookmarkUiModel>.updateBookmark(
    post: PostDetailUiModel
): CursorPageUiModel<MyBookmarkUiModel> {
    val otherBookmarks = items.filter { bookmark -> bookmark.id != post.id }
    val bookmarks = if (post.isBookmarked) {
        listOf(post.toMyBookmarkUiModel()) + otherBookmarks
    } else {
        otherBookmarks
    }

    return copy(items = bookmarks)
}