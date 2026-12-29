package com.neup.presentation.ui.mypage

import com.neup.presentation.model.LoginState
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.loadedValue
import com.neup.presentation.ui.mypage.model.MyPageData
import com.neup.presentation.ui.mypage.model.MyPageMutation
import com.neup.presentation.ui.mypage.model.MyPageStatsUiModel
import com.neup.presentation.ui.mypage.model.MyPageUiState
import com.neup.presentation.ui.mypage.model.toMyBookmarkUiModel
import kotlin.test.Test
import kotlin.test.assertEquals

class MyPageReducerTest {
    private val post = DummyData.dummyMyPosts.first().copy(id = 1L, thanksCount = 5)
    private val otherPost = post.copy(id = 2L, thanksCount = 2)
    private val bookmark = DummyData.dummyMyBookmarks.first().copy(id = 7L)
    private val stats = MyPageStatsUiModel(postCount = 4, thanksCount = 20, bookmarkCount = 1)
    private val data = MyPageData(
        stats = stats,
        posts = CursorPageUiModel(items = listOf(post, otherPost), nextCursor = "2"),
        bookmarks = CursorPageUiModel(items = listOf(bookmark), nextCursor = null)
    )
    private val loadedState = MyPageUiState(loadState = LoadState.Loaded(data))

    @Test
    fun `불러오기 전에는 비어 있고 불러오면 세 개까지만 미리 보여 준다`() {
        val posts = listOf(1L, 2L, 3L, 4L).map { id -> post.copy(id = id) }
        val bookmarks = listOf(1L, 2L, 3L, 4L).map { id -> bookmark.copy(id = id) }
        val longData = data.copy(
            posts = CursorPageUiModel(items = posts, nextCursor = null),
            bookmarks = CursorPageUiModel(items = bookmarks, nextCursor = null)
        )

        val longState = reduce(MyPageUiState(), MyPageMutation.MyPageLoaded(longData))

        assertEquals(emptyList(), MyPageUiState().posts)
        assertEquals(emptyList(), MyPageUiState().bookmarks)
        assertEquals(posts.take(3), longState.posts)
        assertEquals(bookmarks.take(3), longState.bookmarks)
    }

    @Test
    fun `불러오지 못하면 실패로 바꾼다`() {
        val failedState = reduce(MyPageUiState(), MyPageMutation.MyPageLoadFailed)

        assertEquals(LoadState.Failed, failedState.loadState)
    }

    @Test
    fun `로그인 상태가 바뀌면 불러온 값은 그대로 두고 로그인 상태만 바꾼다`() {
        val loginState = LoginState.LoggedIn(
            userId = 1L,
            nickname = "새 이름",
            isNicknameConfirmed = true
        )

        val changedState = reduce(loadedState, MyPageMutation.LoginStateChanged(loginState))

        assertEquals(loadedState.copy(loginState = loginState), changedState)
    }

    @Test
    fun `담아 두거나 취소하면 목록과 개수가 함께 바뀐다`() {
        val postDetail = DummyData.dummyPostDetail.copy(id = 9L, isBookmarked = true)
        val canceledPost = postDetail.copy(isBookmarked = false)

        val addedState = reduce(loadedState, MyPageMutation.BookmarkChanged(postDetail))
        val canceledState = reduce(addedState, MyPageMutation.BookmarkChanged(canceledPost))

        val addedData = addedState.loadState.loadedValue
        assertEquals(2, addedData?.stats?.bookmarkCount)
        assertEquals(
            listOf(postDetail.toMyBookmarkUiModel(), bookmark),
            addedData?.bookmarks?.items
        )
        assertEquals(loadedState, canceledState)
    }

    @Test
    fun `글을 고치면 그 글의 이름만 바뀐다`() {
        val postDetail = DummyData.dummyPostDetail.copy(id = post.id, subjectName = "고친 이름")

        val updatedState = reduce(loadedState, MyPageMutation.PostUpdated(postDetail))

        assertEquals(listOf(post.copy(subjectName = "고친 이름"), otherPost), updatedState.posts)
    }

    @Test
    fun `글을 지우면 글 수와 그 글이 받은 덕분에 수를 뺀다`() {
        val mutation = MyPageMutation.PostDeleted(postId = post.id, thanksCount = 99)

        val deletedData = reduce(loadedState, mutation).loadState.loadedValue

        assertEquals(listOf(otherPost), deletedData?.posts?.items)
        assertEquals(stats.copy(postCount = 3, thanksCount = 15), deletedData?.stats)
    }

    @Test
    fun `목록에 아직 없는 글을 지워도 받은 덕분에 수를 뺀다`() {
        val mutation = MyPageMutation.PostDeleted(postId = 50L, thanksCount = 3)

        val deletedData = reduce(loadedState, mutation).loadState.loadedValue

        assertEquals(data.posts, deletedData?.posts)
        assertEquals(stats.copy(postCount = 3, thanksCount = 17), deletedData?.stats)
    }

    @Test
    fun `불러오기 전에 온 변화는 버린다`() {
        val mutations = listOf(
            MyPageMutation.BookmarkChanged(DummyData.dummyPostDetail),
            MyPageMutation.PostUpdated(DummyData.dummyPostDetail),
            MyPageMutation.PostDeleted(postId = 1L, thanksCount = 1)
        )

        mutations.forEach { mutation ->
            assertEquals(MyPageUiState(), reduce(MyPageUiState(), mutation))
        }
    }
}