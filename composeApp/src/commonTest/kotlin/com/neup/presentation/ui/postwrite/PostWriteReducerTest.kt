package com.neup.presentation.ui.postwrite

import com.neup.presentation.model.LoginState
import com.neup.presentation.ui.model.LoadState
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostGuideFormat
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.postwrite.model.PostWriteFormSummary
import com.neup.presentation.ui.postwrite.model.PostWriteGuideInputUiModel
import com.neup.presentation.ui.postwrite.model.PostWriteGuideSummary
import com.neup.presentation.ui.postwrite.model.PostWriteInputUiModel
import com.neup.presentation.ui.postwrite.model.PostWriteMutation
import com.neup.presentation.ui.postwrite.model.PostWriteUiAction
import com.neup.presentation.ui.postwrite.model.PostWriteUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PostWriteReducerTest {
    private val filledState = PostWriteUiState(
        form = PostWriteFormSummary(subjectName = "뜨개질", reason = "손이 바빠서 좋아요."),
        category = PostCategory.HOBBY
    )

    @Test
    fun `올리기를 누르기 전에는 오류를 보여 주지 않는다`() {
        val emptyState = PostWriteUiState()

        assertFalse(emptyState.isSubjectNameErrorVisible)
        assertFalse(emptyState.isCategoryErrorVisible)
        assertFalse(emptyState.isReasonErrorVisible)
        assertTrue(emptyState.guides.none { guide -> guide.isErrorVisible })
    }

    @Test
    fun `필수 칸 셋 중 하나만 비어도 올릴 수 없고 그 칸에만 오류가 보인다`() {
        val noNameState = filledState.copy(form = filledState.form.copy(subjectName = ""))
        val noReasonState = filledState.copy(form = filledState.form.copy(reason = ""))
        val noCategoryState = filledState.copy(category = null)

        val states = listOf(noNameState, noReasonState, noCategoryState)
            .map { state -> reduce(state, PostWriteUiAction.SubmitClick) }

        assertTrue(states.none { state -> state.isRequesting })
        assertEquals(
            listOf(true, false, false),
            states.map { state -> state.isSubjectNameErrorVisible }
        )
        assertEquals(
            listOf(false, true, false),
            states.map { state -> state.isReasonErrorVisible }
        )
        assertEquals(
            listOf(false, false, true),
            states.map { state -> state.isCategoryErrorVisible }
        )
    }

    @Test
    fun `오류가 보인 뒤 칸을 채우면 오류가 사라지고 올릴 수 있다`() {
        val errorState = reduce(PostWriteUiState(), PostWriteUiAction.SubmitClick)

        val formState = reduce(errorState, PostWriteMutation.FormEdited(filledState.form))
        val fixedState = reduce(formState, PostWriteUiAction.CategorySelect(PostCategory.HOBBY))

        assertFalse(fixedState.isSubjectNameErrorVisible)
        assertFalse(fixedState.isCategoryErrorVisible)
        assertTrue(reduce(fixedState, PostWriteUiAction.SubmitClick).isRequesting)
    }

    @Test
    fun `입문 자료는 둘 다 비었거나 둘 다 채웠을 때만 올릴 수 있다`() {
        val empty = PostWriteGuideSummary()
        val complete = PostWriteGuideSummary(title = "준비물", url = "https://example.com")
        val noTitle = PostWriteGuideSummary(url = "https://example.com")
        val noUrl = PostWriteGuideSummary(title = "준비물")

        assertTrue(stateOf(empty, complete).isSubmittable)
        assertFalse(stateOf(empty, noTitle).isSubmittable)
        assertFalse(stateOf(complete, noUrl).isSubmittable)
    }

    @Test
    fun `요청 중에 다시 올리면 상태가 바뀌지 않는다`() {
        val requestingState = reduce(filledState, PostWriteUiAction.SubmitClick)

        assertEquals(requestingState, reduce(requestingState, PostWriteUiAction.SubmitClick))
    }

    @Test
    fun `자료 종류는 고른 칸만 바뀐다`() {
        val action = PostWriteUiAction.GuideFormatSelect(index = 1, format = PostGuideFormat.LINK)

        val formats = filledState.guideFormats
        val changedFormats = reduce(filledState, action).guideFormats

        assertEquals(PostGuideFormat.LINK, changedFormats[1])
        assertEquals(formats[0], changedFormats[0])
        assertEquals(formats[2], changedFormats[2])
    }

    @Test
    fun `포인트는 누른 순서와 상관없이 정해진 순서로 둔다`() {
        val comfortState = reduce(filledState, PostWriteUiAction.HookToggle(PostHook.COMFORT))

        val hooks = reduce(comfortState, PostWriteUiAction.HookToggle(PostHook.CUTENESS)).hooks

        assertEquals(listOf(PostHook.CUTENESS, PostHook.COMFORT), hooks)
    }

    @Test
    fun `고칠 글이 없거나 불러오지 못하면 상태로 구분한다`() {
        val loadingState = PostWriteUiState(loadState = LoadState.Loading)

        val notFoundState = reduce(loadingState, PostWriteMutation.PostNotFound)
        val failedState = reduce(loadingState, PostWriteMutation.PostLoadFailed)

        assertEquals(LoadState.NotFound, notFoundState.loadState)
        assertEquals(LoadState.Failed, failedState.loadState)
        assertFalse(notFoundState.isLeaveConfirmRequired)
    }

    @Test
    fun `올리는 동안 글이 지워지면 요청이 끝난다`() {
        val requestingState = filledState.copy(isRequesting = true)

        assertFalse(reduce(requestingState, PostWriteMutation.PostNotFound).isRequesting)
    }

    @Test
    fun `새 글은 무엇이든 적었을 때만 나가기를 확인하고 올리는 중에는 묻지 않는다`() {
        assertFalse(PostWriteUiState().isLeaveConfirmRequired)
        assertTrue(filledState.isLeaveConfirmRequired)
        assertFalse(filledState.copy(isRequesting = true).isLeaveConfirmRequired)
    }

    @Test
    fun `빈 자료 칸은 종류를 바꿔도 적은 것으로 보지 않는다`() {
        val emptyForm = PostWriteFormSummary(guides = listOf(PostWriteGuideSummary()))
        val emptyState = PostWriteUiState(form = emptyForm)
        val action = PostWriteUiAction.GuideFormatSelect(index = 0, format = PostGuideFormat.LINK)

        assertFalse(reduce(emptyState, action).isLeaveConfirmRequired)
    }

    @Test
    fun `자료의 제목이나 주소 하나만 적어도 나가기를 확인한다`() {
        val guides = listOf(
            PostWriteGuideSummary(title = "준비물"),
            PostWriteGuideSummary(url = "https://example.com")
        )

        guides.forEach { guide ->
            val form = PostWriteFormSummary(guides = listOf(guide))
            assertTrue(PostWriteUiState(form = form).isLeaveConfirmRequired)
        }
    }

    @Test
    fun `나가기 창은 나가거나 머물면 닫힌다`() {
        val openedState = reduce(filledState, PostWriteUiAction.LeaveRequest)

        assertTrue(openedState.isLeaveDialogVisible)
        assertEquals(filledState, reduce(openedState, PostWriteUiAction.LeaveConfirm))
        assertEquals(filledState, reduce(openedState, PostWriteUiAction.LeaveDismiss))
    }

    @Test
    fun `닉네임은 로그인했을 때만 보여 준다`() {
        val loggedIn = LoginState.LoggedIn(
            userId = 1L,
            nickname = "모카",
            isNicknameConfirmed = true
        )

        val loggedInState = reduce(filledState, PostWriteMutation.LoginStateChanged(loggedIn))

        assertNull(filledState.authorNickname)
        assertEquals("모카", loggedInState.authorNickname)
    }

    @Test
    fun `필수 칸을 비우고 올리면 요청하지 않고 오류를 보여 준다`() {
        val submittedState = reduce(PostWriteUiState(), PostWriteUiAction.SubmitClick)

        assertFalse(submittedState.isRequesting)
        assertTrue(submittedState.isSubjectNameErrorVisible)
        assertTrue(submittedState.isCategoryErrorVisible)
        assertTrue(submittedState.isReasonErrorVisible)
    }

    @Test
    fun `필수 칸을 채우고 올리면 요청을 시작한다`() {
        val submittedState = reduce(filledState, PostWriteUiAction.SubmitClick)

        assertTrue(submittedState.isRequesting)
        assertFalse(submittedState.isSubmittable)
        assertFalse(submittedState.isSubmitAttempted)
    }

    @Test
    fun `입문 자료의 제목이나 주소 하나만 채우면 올릴 수 없다`() {
        val guides = listOf(PostWriteGuideSummary(title = "10분 입문"))
        val incompleteState = filledState.copy(form = filledState.form.copy(guides = guides))

        val submittedState = reduce(incompleteState, PostWriteUiAction.SubmitClick)

        assertFalse(submittedState.isRequesting)
        assertTrue(submittedState.guides.first().isErrorVisible)
    }

    @Test
    fun `빠지는 포인트는 세 개까지만 고를 수 있다`() {
        val hooks = listOf(PostHook.GROWTH_STORY, PostHook.CUTENESS, PostHook.COMFORT)
        val selectedState = filledState.copy(hooks = hooks)

        val addedState = reduce(selectedState, PostWriteUiAction.HookToggle(PostHook.WORLDVIEW))
        val removedState = reduce(selectedState, PostWriteUiAction.HookToggle(PostHook.CUTENESS))

        assertEquals(hooks, addedState.hooks)
        assertEquals(listOf(PostHook.GROWTH_STORY, PostHook.COMFORT), removedState.hooks)
    }

    @Test
    fun `올리지 못하면 다시 올릴 수 있다`() {
        val requestingState = filledState.copy(isRequesting = true)

        assertTrue(reduce(requestingState, PostWriteMutation.RequestFailed).isSubmittable)
    }

    @Test
    fun `고칠 글을 불러온 뒤 바꾼 것이 있을 때만 나가기를 확인한다`() {
        val guide = PostWriteGuideInputUiModel(
            format = PostGuideFormat.LINK,
            title = "준비물",
            url = "https://example.com"
        )
        val input = PostWriteInputUiModel(
            subjectName = "뜨개질",
            category = PostCategory.HOBBY,
            reason = "손이 바빠서 좋아요.",
            guides = listOf(guide),
            hooks = listOf(PostHook.COMFORT)
        )
        val form = PostWriteFormSummary(
            subjectName = input.subjectName,
            reason = input.reason,
            guides = listOf(PostWriteGuideSummary(title = guide.title, url = guide.url))
        )

        val loadedState = reduce(
            PostWriteUiState(loadState = LoadState.Loading),
            PostWriteMutation.PostLoaded(input = input, form = form)
        )
        val changedState = reduce(loadedState, PostWriteUiAction.HookToggle(PostHook.CUTENESS))

        assertEquals(PostGuideFormat.LINK, loadedState.guideFormats.first())
        assertFalse(loadedState.isLeaveConfirmRequired)
        assertTrue(changedState.isLeaveConfirmRequired)
    }

    private fun stateOf(vararg guides: PostWriteGuideSummary): PostWriteUiState =
        filledState.copy(form = filledState.form.copy(guides = guides.toList()))
}