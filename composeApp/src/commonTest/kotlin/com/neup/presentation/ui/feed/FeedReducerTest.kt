package com.neup.presentation.ui.feed

import com.neup.presentation.model.LoginState
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.feed.model.FeedMutation
import com.neup.presentation.ui.feed.model.FeedUiAction
import com.neup.presentation.ui.feed.model.FeedUiState
import com.neup.presentation.ui.feed.model.PostPageUiModel
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.loadedValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FeedReducerTest {
    private val post = DummyData.dummyPosts.first().copy(
        id = 1L,
        category = PostCategory.HOBBY,
        hooks = listOf(PostHook.COMFORT),
        thanksCount = 12,
        isThanked = false,
        isBookmarked = false
    )
    private val otherPost = post.copy(id = 2L)
    private val postPage = PostPageUiModel(
        items = listOf(post, otherPost),
        page = 1,
        totalPages = 1,
        totalCount = 2
    )
    private val loadedState = FeedUiState(loadState = LoadState.Loaded(postPage))
    private val postDetail = DummyData.dummyPostDetail.copy(
        id = post.id,
        subjectName = "고친 이름",
        category = PostCategory.HOBBY,
        hooks = listOf(PostHook.COMFORT),
        photoUrl = "https://example.com/new.jpg"
    )

    @Test
    fun `처음 불러오면 목록을 보여 주고 실패하면 실패로 바꾼다`() {
        val postsLoaded = FeedMutation.PostsLoaded(postPage)

        assertEquals(loadedState, reduce(FeedUiState(), postsLoaded))
        assertEquals(
            LoadState.Failed,
            reduce(FeedUiState(), FeedMutation.PostsLoadFailed).loadState
        )
    }

    @Test
    fun `다른 페이지로 옮겼을 때만 이동 횟수를 센다`() {
        val nextPage = postPage.copy(page = 2)

        val movedState = reduce(loadedState, FeedMutation.PostsLoaded(nextPage))
        val reloadedState = reduce(movedState, FeedMutation.PostsLoaded(nextPage))
        val firstLoadedState = reduce(FeedUiState(), FeedMutation.PostsLoaded(nextPage))

        assertEquals(1, movedState.pageMoveCount)
        assertEquals(1, reloadedState.pageMoveCount)
        assertEquals(0, firstLoadedState.pageMoveCount)
    }

    @Test
    fun `포인트를 더 누르면 함께 골라지고 다시 누르면 그것만 풀린다`() {
        val firstState = reduce(loadedState, FeedUiAction.HookClick(PostHook.CUTENESS))
        val bothState = reduce(firstState, FeedUiAction.HookClick(PostHook.COMFORT))
        val oneLeftState = reduce(bothState, FeedUiAction.HookClick(PostHook.CUTENESS))
        val clearedState = reduce(oneLeftState, FeedUiAction.HookClick(PostHook.COMFORT))

        assertEquals(listOf(PostHook.CUTENESS), firstState.selectedHooks)
        assertEquals(listOf(PostHook.CUTENESS, PostHook.COMFORT), bothState.selectedHooks)
        assertEquals(listOf(PostHook.COMFORT), oneLeftState.selectedHooks)
        assertEquals(emptyList(), clearedState.selectedHooks)
        listOf(firstState, bothState, oneLeftState, clearedState).forEach { state ->
            assertEquals(LoadState.Loading, state.loadState)
        }
    }

    @Test
    fun `포인트는 개수 제한 없이 모두 고를 수 있다`() {
        val hooks = PostHook.entries.filter { hook -> hook != PostHook.UNKNOWN }

        val states = hooks.runningFold(loadedState) { state, hook ->
            reduce(state, FeedUiAction.HookClick(hook))
        }

        states.forEachIndexed { selectedCount, state ->
            assertEquals(hooks.take(selectedCount), state.selectedHooks)
        }
    }

    @Test
    fun `불러오는 중이거나 실패한 뒤에도 포인트를 고르면 새로 불러온다`() {
        val states = listOf(
            FeedUiState(),
            FeedUiState(loadState = LoadState.Failed),
            loadedState.copy(isListLoading = true)
        )

        states.forEach { state ->
            val selectedState = reduce(state, FeedUiAction.HookClick(PostHook.CUTENESS))

            assertEquals(LoadState.Loading, selectedState.loadState)
            assertFalse(selectedState.isListLoading)
            assertEquals(listOf(PostHook.CUTENESS), selectedState.selectedHooks)
        }
    }

    @Test
    fun `종류를 바꿔도 고른 포인트는 남는다`() {
        val hooks = listOf(PostHook.CUTENESS, PostHook.COMFORT)
        val filteredState = loadedState.copy(selectedHooks = hooks)

        val changedState = reduce(filteredState, FeedUiAction.CategoryClick(PostCategory.IDOL))

        assertEquals(PostCategory.IDOL, changedState.selectedCategory)
        assertEquals(hooks, changedState.selectedHooks)
    }

    @Test
    fun `전체를 누르면 고른 종류만 풀린다`() {
        val filteredState = loadedState.copy(
            selectedCategory = PostCategory.IDOL,
            selectedHooks = listOf(PostHook.CUTENESS)
        )

        val allState = reduce(filteredState, FeedUiAction.CategoryClick(category = null))

        assertNull(allState.selectedCategory)
        assertEquals(listOf(PostHook.CUTENESS), allState.selectedHooks)
    }

    @Test
    fun `페이지를 부르던 중에 조건을 바꾸면 페이지 부르기를 멈춘다`() {
        val pageLoadingState = loadedState.copy(isListLoading = true)
        val actions = listOf(
            FeedUiAction.CategoryClick(PostCategory.IDOL),
            FeedUiAction.HookClick(PostHook.CUTENESS),
            FeedUiAction.ClearFiltersClick
        )

        actions.forEach { action ->
            val changedState = reduce(pageLoadingState, action)

            assertEquals(LoadState.Loading, changedState.loadState)
            assertFalse(changedState.isListLoading)
        }
    }

    @Test
    fun `목록이 없거나 페이지를 부르는 중이면 페이지를 눌러도 그대로다`() {
        val states = listOf(
            FeedUiState(),
            FeedUiState(loadState = LoadState.Failed),
            loadedState.copy(isListLoading = true)
        )

        states.forEach { state ->
            assertEquals(state, reduce(state, FeedUiAction.PageClick(2)))
        }
    }

    @Test
    fun `페이지 입력 창은 보내거나 닫으면 사라진다`() {
        val openedState = reduce(loadedState, FeedUiAction.PageInputClick)

        assertTrue(openedState.isPageInputDialogVisible)
        assertEquals(loadedState, reduce(openedState, FeedUiAction.PageInputSubmit))
        assertEquals(loadedState, reduce(openedState, FeedUiAction.PageInputDismiss))
    }

    @Test
    fun `안내 띠는 처음에 없고 닫거나 오늘 그만 보기를 누르면 사라진다`() {
        val shownState = reduce(loadedState, FeedMutation.WelcomeShown)

        assertFalse(FeedUiState().isWelcomeBarVisible)
        assertTrue(shownState.isWelcomeBarVisible)
        assertEquals(loadedState, reduce(shownState, FeedUiAction.WelcomeCloseClick))
        assertEquals(loadedState, reduce(shownState, FeedUiAction.WelcomeHideTodayClick))
    }

    @Test
    fun `안내 띠가 떠 있는 동안 목록을 불러오거나 조건을 바꿔도 띠는 남는다`() {
        val shownState = reduce(loadedState, FeedMutation.WelcomeShown)
        val filteredState = reduce(shownState, FeedUiAction.CategoryClick(PostCategory.HOBBY))
        val mutations = listOf(
            FeedMutation.PostsLoaded(postPage),
            FeedMutation.PostsLoadFailed,
            FeedMutation.LoginStateChanged(LoginState.LoggedOut)
        )

        assertTrue(filteredState.isWelcomeBarVisible)
        mutations.forEach { mutation ->
            assertTrue(reduce(shownState, mutation).isWelcomeBarVisible)
        }
    }

    @Test
    fun `안내 띠를 닫아도 진행 중인 요청은 그대로다`() {
        val requestingState = loadedState.copy(isRequesting = true)
        val shownState = reduce(requestingState, FeedMutation.WelcomeShown)

        assertTrue(shownState.isRequesting)
        assertEquals(requestingState, reduce(shownState, FeedUiAction.WelcomeCloseClick))
    }

    @Test
    fun `반응과 취소는 로그인 확인 중에도 시작하고 요청 중에는 다시 시작하지 않는다`() {
        val requestingState = loadedState.copy(isRequesting = true)
        val actions = listOf(
            FeedUiAction.ThanksClick(post.id),
            FeedUiAction.ThanksCancelClick(post.id),
            FeedUiAction.BookmarkClick(post.id),
            FeedUiAction.BookmarkCancelClick(post.id)
        )

        actions.forEach { action ->
            assertEquals(LoginState.Checking, loadedState.loginState)
            assertTrue(reduce(loadedState, action).isRequesting)
            assertEquals(requestingState, reduce(requestingState, action))
        }
    }

    @Test
    fun `담아 두기는 누른 글만 바뀌고 요청이 끝난다`() {
        val requestingState = loadedState.copy(isRequesting = true)
        val mutation = FeedMutation.BookmarkChanged(postId = post.id, isBookmarked = true)

        val changedState = reduce(requestingState, mutation)

        assertFalse(changedState.isRequesting)
        assertEquals(
            listOf(post.copy(isBookmarked = true), otherPost),
            changedState.loadState.loadedValue?.items
        )
    }

    @Test
    fun `다른 화면에서 바뀐 반응은 그 글에만 보인다`() {
        val thanksChanged = FeedMutation.PostThanksChanged(
            postId = otherPost.id,
            thanksCount = 7,
            isThanked = true
        )
        val bookmarkChanged = FeedMutation.PostBookmarkChanged(
            postId = otherPost.id,
            isBookmarked = true
        )

        val changedState = reduce(reduce(loadedState, thanksChanged), bookmarkChanged)

        val changedPost = otherPost.copy(thanksCount = 7, isThanked = true, isBookmarked = true)
        assertEquals(listOf(post, changedPost), changedState.loadState.loadedValue?.items)
    }

    @Test
    fun `불러오기 전에 온 변화는 버린다`() {
        val mutations = listOf(
            FeedMutation.PostThanksChanged(postId = 1L, thanksCount = 1, isThanked = true),
            FeedMutation.PostBookmarkChanged(postId = 1L, isBookmarked = true),
            FeedMutation.PostUpdated(postDetail),
            FeedMutation.PostDeleted(postId = 1L)
        )

        mutations.forEach { mutation ->
            assertEquals(FeedUiState(), reduce(FeedUiState(), mutation))
        }
    }

    @Test
    fun `고친 글은 종류와 고른 포인트가 모두 맞아야 목록에 남는다`() {
        val filteredState = loadedState.copy(
            selectedCategory = PostCategory.HOBBY,
            selectedHooks = listOf(PostHook.CUTENESS, PostHook.COMFORT)
        )
        val matchedHooks = listOf(PostHook.CUTENESS, PostHook.WORLDVIEW, PostHook.COMFORT)
        val unmatchedHooks = listOf(
            listOf(PostHook.COMFORT),
            listOf(PostHook.WORLDVIEW),
            emptyList()
        )

        val matchedPost = postDetail.copy(hooks = matchedHooks)
        val remainingPage = reduce(filteredState, FeedMutation.PostUpdated(matchedPost))
            .loadState.loadedValue

        assertEquals(listOf(post.id, otherPost.id), remainingPage?.items?.map { it.id })
        unmatchedHooks.forEach { hooks ->
            val unmatchedPost = postDetail.copy(hooks = hooks)
            val removedPage = reduce(filteredState, FeedMutation.PostUpdated(unmatchedPost))
                .loadState.loadedValue

            assertEquals(listOf(otherPost), removedPage?.items)
        }
    }

    @Test
    fun `고른 포인트가 없으면 고친 글의 포인트가 없어도 목록에 남는다`() {
        val updatedPost = postDetail.copy(hooks = emptyList())

        val updatedPage = reduce(loadedState, FeedMutation.PostUpdated(updatedPost))
            .loadState.loadedValue

        assertEquals(listOf(post.id, otherPost.id), updatedPage?.items?.map { it.id })
    }

    @Test
    fun `로그인한 사람의 번호는 로그인했을 때만 있다`() {
        val loggedIn = LoginState.LoggedIn(
            userId = 3L,
            nickname = null,
            isNicknameConfirmed = false
        )

        val loggedInState = reduce(loadedState, FeedMutation.LoginStateChanged(loggedIn))
        val loggedOutState = reduce(
            loggedInState,
            FeedMutation.LoginStateChanged(LoginState.LoggedOut)
        )

        assertEquals(3L, loggedInState.loggedInUserId)
        assertNull(loggedOutState.loggedInUserId)
        assertNull(loadedState.loggedInUserId)
    }

    @Test
    fun `고른 종류를 다시 누르면 풀리고 목록을 새로 불러온다`() {
        val selectedState = reduce(loadedState, FeedUiAction.CategoryClick(PostCategory.IDOL))
        val clearedState = reduce(selectedState, FeedUiAction.CategoryClick(PostCategory.IDOL))

        assertEquals(PostCategory.IDOL, selectedState.selectedCategory)
        assertEquals(LoadState.Loading, selectedState.loadState)
        assertNull(clearedState.selectedCategory)
    }

    @Test
    fun `종류와 포인트는 함께 고를 수 있고 한 번에 지울 수 있다`() {
        val categoryState = reduce(loadedState, FeedUiAction.CategoryClick(PostCategory.IDOL))
        val selectedState = reduce(categoryState, FeedUiAction.HookClick(PostHook.CUTENESS))
        val clearedState = reduce(selectedState, FeedUiAction.ClearFiltersClick)

        assertEquals(PostCategory.IDOL, selectedState.selectedCategory)
        assertEquals(listOf(PostHook.CUTENESS), selectedState.selectedHooks)
        assertNull(clearedState.selectedCategory)
        assertEquals(emptyList(), clearedState.selectedHooks)
    }

    @Test
    fun `로그아웃 상태에서는 반응 요청을 시작하지 않는다`() {
        val loggedOutState = loadedState.copy(loginState = LoginState.LoggedOut)

        assertFalse(reduce(loggedOutState, FeedUiAction.ThanksClick(post.id)).isRequesting)
        assertFalse(reduce(loggedOutState, FeedUiAction.BookmarkClick(post.id)).isRequesting)
    }

    @Test
    fun `반응 요청은 성공하거나 실패하면 끝난다`() {
        val requestingState = reduce(loadedState, FeedUiAction.ThanksClick(post.id))
        val thanksChanged = FeedMutation.ThanksChanged(
            postId = post.id,
            thanksCount = 13,
            isThanked = true
        )

        assertTrue(requestingState.isRequesting)
        assertFalse(reduce(requestingState, thanksChanged).isRequesting)
        assertFalse(reduce(requestingState, FeedMutation.RequestFailed).isRequesting)
    }

    @Test
    fun `다른 화면에서 온 반응 변화는 진행 중인 요청을 끝내지 않는다`() {
        val requestingState = loadedState.copy(isRequesting = true)
        val mutation = FeedMutation.PostBookmarkChanged(postId = post.id, isBookmarked = true)

        assertTrue(reduce(requestingState, mutation).isRequesting)
    }

    @Test
    fun `덕분에 빠졌어요는 누른 글만 바뀐다`() {
        val mutation = FeedMutation.ThanksChanged(
            postId = post.id,
            thanksCount = 13,
            isThanked = true
        )

        val posts = reduce(loadedState, mutation).loadState.loadedValue?.items

        assertEquals(listOf(post.copy(thanksCount = 13, isThanked = true), otherPost), posts)
    }

    @Test
    fun `페이지를 불러오는 동안에는 다른 페이지를 부르지 않는다`() {
        val loadingState = reduce(loadedState, FeedUiAction.PageClick(2))

        assertTrue(loadedState.isPageRequestEnabled)
        assertTrue(loadingState.isListLoading)
        assertFalse(loadingState.isPageRequestEnabled)
    }

    @Test
    fun `페이지를 불러오지 못하면 보던 목록을 남긴다`() {
        val loadingState = loadedState.copy(isListLoading = true)

        assertEquals(loadedState, reduce(loadingState, FeedMutation.PageLoadFailed))
    }

    @Test
    fun `고친 글은 카드에도 바뀐 내용이 보인다`() {
        val updatedState = reduce(loadedState, FeedMutation.PostUpdated(postDetail))

        val updatedPage = updatedState.loadState.loadedValue
        assertEquals("고친 이름", updatedPage?.items?.first()?.subjectName)
        assertEquals("https://example.com/new.jpg", updatedPage?.items?.first()?.photoUrl)
        assertEquals(otherPost, updatedPage?.items?.last())
        assertEquals(2, updatedPage?.totalCount)
    }

    @Test
    fun `고친 글이 고른 조건과 맞지 않으면 목록에서 빠진다`() {
        val updatedPost = postDetail.copy(category = PostCategory.GOODS)
        val filteredState = loadedState.copy(selectedCategory = PostCategory.HOBBY)

        val updatedState = reduce(filteredState, FeedMutation.PostUpdated(updatedPost))

        val updatedPage = updatedState.loadState.loadedValue
        assertEquals(listOf(otherPost), updatedPage?.items)
        assertEquals(1, updatedPage?.totalCount)
    }

    @Test
    fun `목록에 없는 글을 지우면 글 수가 줄지 않는다`() {
        assertEquals(loadedState, reduce(loadedState, FeedMutation.PostDeleted(postId = 99L)))
    }

    @Test
    fun `지운 글은 목록과 글 수에서 빠진다`() {
        val deletedState = reduce(loadedState, FeedMutation.PostDeleted(post.id))

        val remainingPage = deletedState.loadState.loadedValue
        assertEquals(listOf(otherPost), remainingPage?.items)
        assertEquals(1, remainingPage?.totalCount)
    }
}