package com.neup.data.feature.post.fake

import com.neup.domain.feature.post.model.PostAuthorBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.model.PostCommentBoard
import com.neup.domain.feature.post.model.PostGuideBoard
import com.neup.domain.feature.post.model.PostReactionBoard
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

internal object FakePostData {
    private val mocha = PostAuthorBoard(id = 1L, nickname = "모카")
    private val seori = PostAuthorBoard(id = 2L, nickname = "서리")
    private val dotori = PostAuthorBoard(id = 3L, nickname = "도토리")
    private val me = PostAuthorBoard(id = 4L, nickname = "나")

    val myAuthor: PostAuthorBoard = me
    val myAuthorId: Long = me.id

    private val mainPosts: List<PostBoard> = listOf(
        PostBoard(
            id = 1L,
            author = mocha,
            subjectName = "뜨개질",
            category = "HOBBY",
            reason = "실 한 타래가 목도리가 되는 걸 보면 멈출 수가 없어요. 손은 바쁜데 머리는 조용해지는 시간이 좋아서, 퇴근하고 한 단씩 뜨다 보니 겨울이 기다려지기 시작했어요.",
            hooks = listOf("HANDMADE_JOY", "COMFORT"),
            thanksCount = 12,
            createdAt = "2026-12-16T21:10:00+09:00"
        ),
        PostBoard(
            id = 2L,
            author = seori,
            subjectName = "최애 캐릭터 카이",
            category = "CHARACTER",
            reason = "늘 지기만 하던 아이가 끝내 이기는 순간을 보고 울었어요. 재능이 없다는 말을 듣고도 매일 같은 자리에 나오는 장면이 쌓이다가, 12화에서 한 번에 터집니다.",
            hooks = listOf("GROWTH_STORY", "TWIST_CHARM"),
            thanksCount = 31,
            createdAt = "2026-12-16T18:40:00+09:00"
        ),
        PostBoard(
            id = 3L,
            author = dotori,
            subjectName = "최애 그룹 노바틴",
            category = "IDOL",
            reason = "무대 위 실력과 무대 밖 허당의 차이에 빠졌어요. 직캠을 보고 들어왔다가 자체 콘텐츠에서 서로 놀리는 걸 보고 못 나가게 됐습니다.",
            hooks = listOf("OVERWHELMING_SKILL", "RELATIONSHIP", "TWIST_CHARM"),
            thanksCount = 48,
            createdAt = "2026-12-15T22:05:00+09:00"
        ),
        PostBoard(
            id = 4L,
            author = mocha,
            subjectName = "인형 컬렉션",
            category = "GOODS",
            reason = "책상 위에 하나 올려 두면 하루가 조금 덜 힘들어요.",
            hooks = listOf("CUTENESS", "COMFORT"),
            thanksCount = 7,
            createdAt = "2026-12-15T12:30:00+09:00"
        ),
        PostBoard(
            id = 5L,
            author = seori,
            subjectName = "러닝",
            category = "HOBBY",
            reason = "1분도 못 뛰던 사람이 30분을 뛰게 되는 과정이 기록으로 남아요. 어제의 나보다 조금 나아진 게 숫자로 보이는 게 좋습니다.",
            hooks = listOf("GROWTH_STORY", "COMFORT"),
            thanksCount = 19,
            createdAt = "2026-12-14T07:50:00+09:00"
        ),
        PostBoard(
            id = 6L,
            author = dotori,
            subjectName = "최애 캐릭터 미루",
            category = "CHARACTER",
            reason = "말은 한마디도 안 하는데 표정으로 다 말해요. 주인공 옆에 붙어 다니는 것만 봐도 웃음이 납니다.",
            hooks = listOf("CUTENESS", "RELATIONSHIP"),
            thanksCount = 9,
            createdAt = "2026-12-13T20:15:00+09:00"
        ),
        PostBoard(
            id = 7L,
            author = me,
            subjectName = "필름 카메라",
            category = "HOBBY",
            reason = "서른여섯 장밖에 못 찍으니까 한 장을 오래 보게 돼요. 현상을 기다리는 일주일까지가 사진이라는 걸 알았습니다.",
            hooks = listOf("HANDMADE_JOY", "COMFORT"),
            thanksCount = 5,
            createdAt = "2026-12-12T16:00:00+09:00"
        ),
        PostBoard(
            id = 8L,
            author = dotori,
            subjectName = "도자기 빚기",
            category = "HOBBY",
            reason = "흙을 만지는 동안은 휴대폰을 볼 수가 없어요. 삐뚤어진 컵 하나가 가마에서 나오던 날, 그 컵으로 마신 커피가 제일 맛있었습니다.",
            hooks = listOf("HANDMADE_JOY", "COMFORT"),
            thanksCount = 14,
            createdAt = "2026-12-11T19:20:00+09:00"
        ),
        PostBoard(
            id = 9L,
            author = seori,
            subjectName = "스티커 모으기",
            category = "GOODS",
            reason = "다이어리 한 쪽을 꾸미고 나면 별일 없던 하루도 기억에 남아요. 고르고 붙이는 순서까지 재미있습니다.",
            hooks = listOf("CUTENESS", "HANDMADE_JOY"),
            thanksCount = 6,
            createdAt = "2026-12-10T11:45:00+09:00"
        )
    )

    private val morePostTemplates: List<PostBoard> = listOf(
        PostBoard(
            id = 0L,
            author = mocha,
            subjectName = "손글씨 쓰기",
            category = "HOBBY",
            reason = "같은 문장을 여러 번 써도 매번 다른 표정이 나와요.",
            hooks = listOf("HANDMADE_JOY", "COMFORT"),
            thanksCount = 3,
            createdAt = ""
        ),
        PostBoard(
            id = 0L,
            author = seori,
            subjectName = "최애 캐릭터 하루",
            category = "CHARACTER",
            reason = "겁이 많은데도 친구를 위해 한 걸음 나서는 장면에서 빠졌어요.",
            hooks = listOf("GROWTH_STORY", "RELATIONSHIP"),
            thanksCount = 11,
            createdAt = ""
        ),
        PostBoard(
            id = 0L,
            author = dotori,
            subjectName = "최애 그룹 루미에르",
            category = "IDOL",
            reason = "라이브 한 번 보고 나서 모든 무대를 찾아보게 됐어요.",
            hooks = listOf("OVERWHELMING_SKILL", "WORLDVIEW"),
            thanksCount = 26,
            createdAt = ""
        ),
        PostBoard(
            id = 0L,
            author = me,
            subjectName = "엽서 모으기",
            category = "GOODS",
            reason = "여행지마다 한 장씩 사 두면 벽이 작은 지도가 돼요.",
            hooks = listOf("CUTENESS", "COMFORT"),
            thanksCount = 2,
            createdAt = ""
        )
    )

    private val morePosts: List<PostBoard> = List(100) { index ->
        val template = morePostTemplates[index % morePostTemplates.size]
        val number = index / morePostTemplates.size + 1
        val id = index + 10L
        val createdAt = Instant.parse("2026-12-10T09:00:00+09:00") - index.hours

        template.copy(
            id = id,
            subjectName = "${template.subjectName} $number",
            createdAt = createdAt.toString()
        )
    }

    val posts: List<PostBoard> = mainPosts + morePosts

    val guides: Map<Long, List<PostGuideBoard>> = mapOf(
        1L to listOf(
            PostGuideBoard(
                order = 1,
                kind = "VIDEO",
                title = "코 잡기부터 겉뜨기까지, 10분 입문",
                url = "https://www.youtube.com/watch?v=xa0nTVffjYs"
            ),
            PostGuideBoard(
                order = 2,
                kind = "PHOTO",
                title = "내 첫 작품, 삐뚤빼뚤한 목도리",
                url = commonsPhotoUrl("Drop_stitch_scarf.jpg")
            ),
            PostGuideBoard(
                order = 3,
                kind = "LINK",
                title = "처음 살 준비물 세 가지",
                url = "https://ko.wikipedia.org/wiki/뜨개질"
            )
        ),
        2L to listOf(
            PostGuideBoard(
                order = 1,
                kind = "VIDEO",
                title = "첫 등장 장면, 꼴찌로 들어오는 카이",
                url = "https://www.youtube.com/watch?v=VmYmTR49mQM"
            ),
            PostGuideBoard(
                order = 2,
                kind = "LINK",
                title = "핵심 에피소드, 12화 결승전",
                url = "https://ko.wikipedia.org/wiki/웹툰"
            ),
            PostGuideBoard(
                order = 3,
                kind = "PHOTO",
                title = "명대사 모음",
                url = commonsPhotoUrl("Kodak_Portra_160_-_Mamiya_7ii_-_Flickr_-_minka6.jpg")
            )
        ),
        3L to listOf(
            PostGuideBoard(
                order = 1,
                kind = "VIDEO",
                title = "데뷔 무대 직캠",
                url = "https://youtube.com/watch?pp=0gcJCdgAo7VqN5tD&v=B2SM-jOoICA"
            ),
            PostGuideBoard(
                order = 2,
                kind = "VIDEO",
                title = "자체 콘텐츠 3화, 요리 대결",
                url = "https://www.youtube.com/watch?v=Q7UPTAdSPYs"
            ),
            PostGuideBoard(
                order = 3,
                kind = "PHOTO",
                title = "여름 페스티벌 무대 사진",
                url = commonsPhotoUrl("Seventeen_(세븐틴)_at_2015_Summer_K-POP_Festival.jpg")
            )
        ),
        4L to listOf(
            PostGuideBoard(
                order = 1,
                kind = "PHOTO",
                title = "내 책상 위 수집품",
                url = commonsPhotoUrl("Plushies_Mexico.jpg")
            ),
            PostGuideBoard(
                order = 2,
                kind = "LINK",
                title = "입문하기 좋은 손바닥 크기 인형",
                url = "https://ko.wikipedia.org/wiki/봉제인형"
            ),
            PostGuideBoard(
                order = 3,
                kind = "LINK",
                title = "구하는 곳과 고르는 법",
                url = "https://en.wikipedia.org/wiki/Stuffed_toy"
            )
        ),
        5L to listOf(
            PostGuideBoard(
                order = 1,
                kind = "LINK",
                title = "걷기와 뛰기를 섞는 8주 계획",
                url = "https://ko.wikipedia.org/wiki/달리기"
            ),
            PostGuideBoard(
                order = 2,
                kind = "VIDEO",
                title = "무릎 안 아프게 뛰는 자세",
                url = "https://www.youtube.com/watch?v=RHNOiSf_92A"
            ),
            PostGuideBoard(
                order = 3,
                kind = "PHOTO",
                title = "내 첫 5km 기록",
                url = commonsPhotoUrl("On_Cloud_Running_Shoes.jpg")
            )
        ),
        6L to listOf(
            PostGuideBoard(
                order = 1,
                kind = "PHOTO",
                title = "표정 모음",
                url = commonsPhotoUrl(
                    "IVE_(아이브)_performing_at_the_2023_World_Scout_Jamboree_K-POP_Super_Live_Concert.jpg"
                )
            ),
            PostGuideBoard(
                order = 2,
                kind = "VIDEO",
                title = "주인공과 처음 만나는 장면",
                url = "https://www.youtube.com/shorts/6KgahZqvbfA"
            ),
            PostGuideBoard(
                order = 3,
                kind = "LINK",
                title = "미루가 주인공인 번외편",
                url = "https://ko.wikipedia.org/wiki/만화"
            )
        ),
        7L to listOf(
            PostGuideBoard(
                order = 1,
                kind = "PHOTO",
                title = "첫 롤에서 건진 세 장",
                url = commonsPhotoUrl(
                    "Krausnickstraße_und_Sophienkirche,_Berlin-Mitte,_161127,_ako.jpg"
                )
            ),
            PostGuideBoard(
                order = 2,
                kind = "VIDEO",
                title = "필름 넣는 법, 3분",
                url = "https://www.youtube.com/watch?v=KTgSLWUnh8I"
            ),
            PostGuideBoard(
                order = 3,
                kind = "LINK",
                title = "입문용 카메라 고르는 기준",
                url = "https://ko.wikipedia.org/wiki/사진기"
            )
        )
    )

    val nextSteps: Map<Long, String> = mapOf(
        1L to "겉뜨기가 손에 익으면 모자 뜨기로 넘어가 보세요.",
        2L to "12화까지 봤다면 1화부터 정주행을 권해요.",
        3L to "멤버가 구분되기 시작하면 자체 콘텐츠를 1화부터 보세요.",
        4L to "하나를 들였다면 계절 옷 입히기를 해 보세요.",
        5L to "30분을 쉬지 않고 뛰게 되면 동네 대회를 신청해 보세요.",
        6L to "번외편이 좋았다면 본편 3화부터 보세요.",
        7L to "첫 롤을 현상했다면 흑백 필름을 써 보세요."
    )

    private val moreComments: List<PostCommentBoard> = List(25) { index ->
        val id = index + 6L
        val author = listOf(seori, dotori, mocha)[index % 3]
        val createdAt = Instant.parse("2026-12-19T23:00:00+09:00") + index.hours

        PostCommentBoard(
            id = id,
            author = author,
            content = "이 글 보고 시작했어요. 오늘로 ${index + 1}일째예요.",
            isPostAuthor = author == mocha,
            hasSentThanks = false,
            isMine = false,
            createdAt = createdAt.toString()
        )
    }

    val comments: Map<Long, List<PostCommentBoard>> = mapOf(
        1L to listOf(
            PostCommentBoard(
                id = 1L,
                author = seori,
                content = "영상 보면서 코 잡기를 따라 해 봤어요. 생각보다 어렵지 않네요!",
                isPostAuthor = false,
                hasSentThanks = true,
                isMine = false,
                createdAt = "2026-12-17T09:20:00+09:00"
            ),
            PostCommentBoard(
                id = 2L,
                author = mocha,
                content = "처음엔 다들 삐뚤빼뚤해요. 목도리까지 꼭 가 보세요!",
                isPostAuthor = true,
                hasSentThanks = false,
                isMine = false,
                createdAt = "2026-12-17T12:05:00+09:00"
            ),
            PostCommentBoard(
                id = 3L,
                author = dotori,
                content = "실은 어디서 사는 게 좋아요? 종류가 너무 많아서 고르기 어려워요.",
                isPostAuthor = false,
                hasSentThanks = false,
                isMine = false,
                createdAt = "2026-12-19T22:40:00+09:00"
            )
        ) + moreComments,
        3L to listOf(
            PostCommentBoard(
                id = 4L,
                author = mocha,
                content = "직캠 보고 들어왔다가 요리 대결 편에서 완전히 빠졌어요.",
                isPostAuthor = false,
                hasSentThanks = true,
                isMine = false,
                createdAt = "2026-12-18T23:10:00+09:00"
            )
        ),
        7L to listOf(
            PostCommentBoard(
                id = 5L,
                author = seori,
                content = "필름 넣는 영상 덕분에 첫 롤을 끼웠어요. 현상 맡기는 곳도 알려 주실 수 있나요?",
                isPostAuthor = false,
                hasSentThanks = true,
                isMine = false,
                createdAt = "2026-12-20T15:30:00+09:00"
            )
        )
    )

    private val mainReactions: List<PostReactionBoard> = listOf(
        PostReactionBoard(
            id = 4L,
            type = "THANKS",
            postId = 7L,
            subjectName = "필름 카메라",
            author = dotori,
            content = null,
            isRead = false,
            createdAt = "2026-12-21T08:40:00+09:00"
        ),
        PostReactionBoard(
            id = 3L,
            type = "COMMENT",
            postId = 7L,
            subjectName = "필름 카메라",
            author = seori,
            content = "필름 넣는 영상 덕분에 첫 롤을 끼웠어요. 현상 맡기는 곳도 알려 주실 수 있나요?",
            isRead = false,
            createdAt = "2026-12-20T15:30:00+09:00"
        ),
        PostReactionBoard(
            id = 2L,
            type = "THANKS",
            postId = 7L,
            subjectName = "필름 카메라",
            author = seori,
            content = null,
            isRead = false,
            createdAt = "2026-12-20T15:10:00+09:00"
        ),
        PostReactionBoard(
            id = 1L,
            type = "THANKS",
            postId = 7L,
            subjectName = "필름 카메라",
            author = mocha,
            content = null,
            isRead = true,
            createdAt = "2026-12-15T19:20:00+09:00"
        )
    )

    private val moreReactions: List<PostReactionBoard> = List(41) { index ->
        val id = index + 5L
        val author = listOf(mocha, seori, dotori)[index % 3]
        val createdAt = Instant.parse("2026-12-14T09:00:00+09:00") - index.hours

        PostReactionBoard(
            id = id,
            type = "THANKS",
            postId = 7L,
            subjectName = "필름 카메라",
            author = author,
            content = null,
            isRead = true,
            createdAt = createdAt.toString()
        )
    }

    val reactions: List<PostReactionBoard> = mainReactions + moreReactions

    private val mainBookmarks: Map<Long, String> = mapOf(
        2L to "2026-12-20T22:30:00+09:00",
        6L to "2026-12-19T13:10:00+09:00"
    )

    private val moreBookmarks: Map<Long, String> = morePosts
        .filter { post -> post.author != me }
        .take(23)
        .associate { post -> post.id to post.createdAt }

    val bookmarks: Map<Long, String> = mainBookmarks + moreBookmarks

    private fun commonsPhotoUrl(fileName: String): String =
        "https://commons.wikimedia.org/wiki/Special:FilePath/$fileName?width=1200"
}