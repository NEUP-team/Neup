package com.neup.presentation.preview

import com.neup.presentation.ui.feed.model.PostPageUiModel
import com.neup.presentation.ui.feed.model.PostUiModel
import com.neup.presentation.ui.feed.postdetail.model.PostCommentUiModel
import com.neup.presentation.ui.feed.postdetail.model.PostDetailUiModel
import com.neup.presentation.ui.feed.postdetail.model.PostGuideOpen
import com.neup.presentation.ui.feed.postdetail.model.PostGuideUiModel
import com.neup.presentation.ui.model.ViolatedRule
import com.neup.presentation.ui.mypage.model.MyBookmarkUiModel
import com.neup.presentation.ui.mypage.model.MyPageData
import com.neup.presentation.ui.mypage.model.MyPageStatsUiModel
import com.neup.presentation.ui.mypage.model.MyPostUiModel
import com.neup.presentation.ui.mypage.mycomments.model.MyCommentUiModel
import com.neup.presentation.ui.mypage.myreports.model.MyReportReason
import com.neup.presentation.ui.mypage.myreports.model.MyReportStatus
import com.neup.presentation.ui.mypage.myreports.model.MyReportTarget
import com.neup.presentation.ui.mypage.myreports.model.MyReportUiModel
import com.neup.presentation.ui.model.CursorPageUiModel
import com.neup.presentation.ui.model.PostCategory
import com.neup.presentation.ui.model.PostGuideFormat
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.reaction.model.ReactionKind
import com.neup.presentation.ui.reaction.model.ReactionUiModel
import kotlin.time.Instant

object DummyData {
    val dummyPosts: List<PostUiModel> = listOf(
        PostUiModel(
            id = 1L,
            authorId = 1L,
            authorNickname = "모카",
            subjectName = "뜨개질",
            category = PostCategory.HOBBY,
            reason = "실 한 타래가 목도리가 되는 걸 보면 멈출 수가 없어요. 손은 바쁜데 머리는 조용해지는 시간이 좋아서, 퇴근하고 한 단씩 뜨다 보니 겨울이 기다려지기 시작했어요.",
            hooks = listOf(PostHook.HANDMADE_JOY, PostHook.COMFORT),
            photoUrl = "https://example.com/knitting.jpg",
            thanksCount = 12,
            isThanked = false,
            isBookmarked = false
        ),
        PostUiModel(
            id = 2L,
            authorId = 2L,
            authorNickname = "서리",
            subjectName = "최애 캐릭터 카이",
            category = PostCategory.CHARACTER,
            reason = "늘 지기만 하던 아이가 끝내 이기는 순간을 보고 울었어요. 재능이 없다는 말을 듣고도 매일 같은 자리에 나오는 장면이 쌓이다가, 12화에서 한 번에 터집니다.",
            hooks = listOf(PostHook.GROWTH_STORY, PostHook.TWIST_CHARM),
            photoUrl = null,
            thanksCount = 31,
            isThanked = false,
            isBookmarked = false
        ),
        PostUiModel(
            id = 3L,
            authorId = 3L,
            authorNickname = "도토리",
            subjectName = "최애 그룹 노바틴",
            category = PostCategory.IDOL,
            reason = "무대 위 실력과 무대 밖 허당의 차이에 빠졌어요. 직캠을 보고 들어왔다가 자체 콘텐츠에서 서로 놀리는 걸 보고 못 나가게 됐습니다.",
            hooks = listOf(
                PostHook.OVERWHELMING_SKILL,
                PostHook.RELATIONSHIP,
                PostHook.TWIST_CHARM
            ),
            photoUrl = null,
            thanksCount = 48,
            isThanked = false,
            isBookmarked = false
        ),
        PostUiModel(
            id = 4L,
            authorId = 1L,
            authorNickname = "모카",
            subjectName = "인형 컬렉션",
            category = PostCategory.GOODS,
            reason = "책상 위에 하나 올려 두면 하루가 조금 덜 힘들어요.",
            hooks = listOf(PostHook.CUTENESS, PostHook.COMFORT),
            photoUrl = null,
            thanksCount = 7,
            isThanked = false,
            isBookmarked = false
        ),
        PostUiModel(
            id = 5L,
            authorId = 2L,
            authorNickname = "서리",
            subjectName = "러닝",
            category = PostCategory.HOBBY,
            reason = "1분도 못 뛰던 사람이 30분을 뛰게 되는 과정이 기록으로 남아요. 어제의 나보다 조금 나아진 게 숫자로 보이는 게 좋습니다.",
            hooks = listOf(PostHook.GROWTH_STORY, PostHook.COMFORT),
            photoUrl = null,
            thanksCount = 19,
            isThanked = false,
            isBookmarked = false
        ),
        PostUiModel(
            id = 6L,
            authorId = 3L,
            authorNickname = "도토리",
            subjectName = "최애 캐릭터 미루",
            category = PostCategory.CHARACTER,
            reason = "말은 한마디도 안 하는데 표정으로 다 말해요. 주인공 옆에 붙어 다니는 것만 봐도 웃음이 납니다.",
            hooks = listOf(PostHook.CUTENESS, PostHook.RELATIONSHIP),
            photoUrl = null,
            thanksCount = 9,
            isThanked = false,
            isBookmarked = false
        ),
        PostUiModel(
            id = 7L,
            authorId = 4L,
            authorNickname = "나",
            subjectName = "필름 카메라",
            category = PostCategory.HOBBY,
            reason = "서른여섯 장밖에 못 찍으니까 한 장을 오래 보게 돼요. 현상을 기다리는 일주일까지가 사진이라는 걸 알았습니다.",
            hooks = listOf(PostHook.HANDMADE_JOY, PostHook.COMFORT),
            photoUrl = null,
            thanksCount = 5,
            isThanked = false,
            isBookmarked = false
        ),
        PostUiModel(
            id = 8L,
            authorId = 3L,
            authorNickname = "도토리",
            subjectName = "도자기 빚기",
            category = PostCategory.HOBBY,
            reason = "흙을 만지는 동안은 휴대폰을 볼 수가 없어요. 삐뚤어진 컵 하나가 가마에서 나오던 날, 그 컵으로 마신 커피가 제일 맛있었습니다.",
            hooks = listOf(PostHook.HANDMADE_JOY, PostHook.COMFORT),
            photoUrl = null,
            thanksCount = 14,
            isThanked = false,
            isBookmarked = false
        ),
        PostUiModel(
            id = 9L,
            authorId = 2L,
            authorNickname = "서리",
            subjectName = "스티커 모으기",
            category = PostCategory.GOODS,
            reason = "다이어리 한 쪽을 꾸미고 나면 별일 없던 하루도 기억에 남아요. 고르고 붙이는 순서까지 재미있습니다.",
            hooks = listOf(PostHook.CUTENESS, PostHook.HANDMADE_JOY),
            photoUrl = null,
            thanksCount = 6,
            isThanked = false,
            isBookmarked = false
        )
    )

    val dummyPostPage: PostPageUiModel = PostPageUiModel(
        items = dummyPosts,
        page = 3,
        totalPages = 6,
        totalCount = 109
    )

    val dummyRelatedPosts: CursorPageUiModel<PostUiModel> = CursorPageUiModel(
        items = listOf(
            dummyPosts[7],
            dummyPosts[3],
            dummyPosts[4]
        ),
        nextCursor = "5"
    )

    val dummyPostDetail: PostDetailUiModel = PostDetailUiModel(
        id = 1L,
        authorId = 1L,
        authorNickname = "모카",
        subjectName = "뜨개질",
        category = PostCategory.HOBBY,
        reason = "실 한 타래가 목도리가 되는 걸 보면 멈출 수가 없어요. 손은 바쁜데 머리는 조용해지는 시간이 좋아서, 퇴근하고 한 단씩 뜨다 보니 겨울이 기다려지기 시작했어요.",
        hooks = listOf(PostHook.HANDMADE_JOY, PostHook.COMFORT),
        photoUrl = "https://i.ytimg.com/vi/xa0nTVffjYs/hqdefault.jpg",
        guides = listOf(
            PostGuideUiModel(
                order = 1,
                format = PostGuideFormat.VIDEO,
                title = "코 잡기부터 겉뜨기까지, 10분 입문",
                open = PostGuideOpen.Video(
                    embedUrl = "https://www.youtube.com/embed/xa0nTVffjYs",
                    url = "https://www.youtube.com/watch?v=xa0nTVffjYs"
                )
            ),
            PostGuideUiModel(
                order = 2,
                format = PostGuideFormat.PHOTO,
                title = "내 첫 작품, 삐뚤빼뚤한 목도리",
                open = PostGuideOpen.Photo(
                    "https://commons.wikimedia.org/wiki/Special:FilePath/Drop_stitch_scarf.jpg"
                )
            ),
            PostGuideUiModel(
                order = 3,
                format = PostGuideFormat.LINK,
                title = "처음 살 준비물 세 가지",
                open = PostGuideOpen.Link("https://ko.wikipedia.org/wiki/뜨개질")
            )
        ),
        nextStep = "겉뜨기가 손에 익으면 모자 뜨기로 넘어가 보세요.",
        thanksCount = 12,
        commentCount = 3,
        isThanked = false,
        isBookmarked = false,
        isMine = false,
        isHidden = false,
        isUnderReview = false
    )

    val dummyPostComments: CursorPageUiModel<PostCommentUiModel> = CursorPageUiModel(
        items = listOf(
            PostCommentUiModel(
                id = 1L,
                authorNickname = "서리",
                content = "영상 보면서 코 잡기를 따라 해 봤어요. 생각보다 어렵지 않네요!",
                isPostAuthor = false,
                hasSentThanks = true,
                isMine = false,
                createdAt = Instant.parse("2026-12-17T09:20:00+09:00")
            ),
            PostCommentUiModel(
                id = 2L,
                authorNickname = "모카",
                content = "처음엔 다들 삐뚤빼뚤해요. 목도리까지 꼭 가 보세요!",
                isPostAuthor = true,
                hasSentThanks = false,
                isMine = false,
                createdAt = Instant.parse("2026-12-17T12:05:00+09:00")
            ),
            PostCommentUiModel(
                id = 3L,
                authorNickname = "도토리",
                content = "실은 어디서 사는 게 좋아요? 종류가 너무 많아서 고르기 어려워요.",
                isPostAuthor = false,
                hasSentThanks = false,
                isMine = false,
                createdAt = Instant.parse("2026-12-19T22:40:00+09:00")
            )
        ),
        nextCursor = null
    )

    val dummyMyPosts: List<MyPostUiModel> = listOf(
        MyPostUiModel(
            id = 7L,
            subjectName = "필름 카메라",
            thanksCount = 5,
            isHidden = false
        ),
        MyPostUiModel(
            id = 13L,
            subjectName = "엽서 모으기 1",
            thanksCount = 2,
            isHidden = false
        )
    )

    val dummyMyBookmarks: List<MyBookmarkUiModel> = listOf(
        MyBookmarkUiModel(
            id = 2L,
            subjectName = "최애 캐릭터 카이",
            authorNickname = "서리"
        ),
        MyBookmarkUiModel(
            id = 6L,
            subjectName = "최애 캐릭터 미루",
            authorNickname = "도토리"
        )
    )

    val dummyMyComments: CursorPageUiModel<MyCommentUiModel> = CursorPageUiModel(
        items = listOf(
            MyCommentUiModel(
                id = 9L,
                postId = 1L,
                subjectName = "코바늘 뜨개질",
                content = "저도 오늘 첫 코를 떴어요!",
                isHidden = false,
                createdAt = Instant.parse("2026-12-21T08:40:00+09:00")
            ),
            MyCommentUiModel(
                id = 8L,
                postId = 7L,
                subjectName = "필름 카메라",
                content = "필름은 어디서 사요? 동네 사진관에도 파는지 궁금해요. 첫 롤은 감도 200으로 시작하면 될까요?",
                isHidden = false,
                createdAt = Instant.parse("2026-12-20T21:10:00+09:00")
            ),
            MyCommentUiModel(
                id = 5L,
                postId = 6L,
                subjectName = "최애 캐릭터 미루",
                content = "이 캐릭터 때문에 저도 하나 샀어요.",
                isHidden = true,
                createdAt = Instant.parse("2026-12-19T22:40:00+09:00")
            )
        ),
        nextCursor = null
    )

    val dummyMyReports: CursorPageUiModel<MyReportUiModel> = CursorPageUiModel(
        items = listOf(
            MyReportUiModel(
                id = 4L,
                postId = 7L,
                target = MyReportTarget.Comment(
                    commentId = 12L,
                    subjectName = "필름 카메라",
                    content = "이런 걸 왜 좋아하는지 모르겠네요."
                ),
                reason = MyReportReason.SUBJECT_BASHING,
                status = MyReportStatus.WAITING,
                isTargetVisible = true,
                createdAt = Instant.parse("2026-12-21T08:40:00+09:00")
            ),
            MyReportUiModel(
                id = 3L,
                postId = 21L,
                target = MyReportTarget.Post(subjectName = "무료 굿즈 나눔"),
                reason = MyReportReason.SPAM,
                status = MyReportStatus.REMOVED,
                isTargetVisible = false,
                createdAt = Instant.parse("2026-12-20T15:30:00+09:00")
            ),
            MyReportUiModel(
                id = 2L,
                postId = 6L,
                target = MyReportTarget.Comment(
                    commentId = 8L,
                    subjectName = "최애 캐릭터 미루",
                    content = null
                ),
                reason = MyReportReason.ABUSE,
                status = MyReportStatus.REMOVED,
                isTargetVisible = false,
                createdAt = Instant.parse("2026-12-18T20:10:00+09:00")
            ),
            MyReportUiModel(
                id = 1L,
                postId = 2L,
                target = MyReportTarget.Post(subjectName = "최애 캐릭터 카이"),
                reason = MyReportReason.OTHER,
                status = MyReportStatus.KEPT,
                isTargetVisible = true,
                createdAt = Instant.parse("2026-12-16T19:20:00+09:00")
            )
        ),
        nextCursor = null
    )

    val dummyMyPage: MyPageData = MyPageData(
        stats = MyPageStatsUiModel(
            postCount = 1,
            thanksCount = 5,
            thankedPostCount = 14,
            bookmarkCount = 2,
            commentCount = 3
        ),
        thankedPosts = CursorPageUiModel(items = dummyPosts.take(4), nextCursor = "4"),
        posts = CursorPageUiModel(items = dummyMyPosts, nextCursor = "13")
    )

    val dummyReactions: CursorPageUiModel<ReactionUiModel> = CursorPageUiModel(
        items = listOf(
            ReactionUiModel(
                id = 4L,
                kind = ReactionKind.Thanks,
                postId = 7L,
                subjectName = "필름 카메라",
                authorNickname = "도토리",
                violatedRule = ViolatedRule.UNKNOWN,
                isRead = false,
                createdAt = Instant.parse("2026-12-21T08:40:00+09:00")
            ),
            ReactionUiModel(
                id = 3L,
                kind = ReactionKind.Comment(
                    content = "필름 넣는 영상 덕분에 첫 롤을 끼웠어요. 현상 맡기는 곳도 알려 주실 수 있나요?"
                ),
                postId = 7L,
                subjectName = "필름 카메라",
                authorNickname = "서리",
                violatedRule = ViolatedRule.UNKNOWN,
                isRead = false,
                createdAt = Instant.parse("2026-12-20T15:30:00+09:00")
            ),
            ReactionUiModel(
                id = 2L,
                kind = ReactionKind.Thanks,
                postId = 7L,
                subjectName = "필름 카메라",
                authorNickname = "서리",
                violatedRule = ViolatedRule.UNKNOWN,
                isRead = false,
                createdAt = Instant.parse("2026-12-20T15:10:00+09:00")
            ),
            ReactionUiModel(
                id = 1L,
                kind = ReactionKind.Thanks,
                postId = 7L,
                subjectName = "필름 카메라",
                authorNickname = "모카",
                violatedRule = ViolatedRule.UNKNOWN,
                isRead = true,
                createdAt = Instant.parse("2026-12-15T19:20:00+09:00")
            )
        ),
        nextCursor = null
    )
}