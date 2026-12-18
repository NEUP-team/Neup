package com.neup.data.feature.post.fake

import com.neup.domain.feature.post.model.PostAuthorBoard
import com.neup.domain.feature.post.model.PostBoard
import com.neup.domain.feature.post.model.PostStarterBoard

internal object FakePostData {
    private val mocha = PostAuthorBoard(id = 1L, nickname = "모카")
    private val seori = PostAuthorBoard(id = 2L, nickname = "서리")
    private val dotori = PostAuthorBoard(id = 3L, nickname = "도토리")
    private val me = PostAuthorBoard(id = 4L, nickname = "나")

    val myAuthorId: Long = me.id

    val posts: List<PostBoard> = listOf(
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
        )
    )

    val starters: Map<Long, List<PostStarterBoard>> = mapOf(
        1L to listOf(
            PostStarterBoard(
                order = 1,
                kind = "VIDEO",
                title = "코 잡기부터 겉뜨기까지, 10분 입문",
                url = "https://example.com/starter/1-1"
            ),
            PostStarterBoard(
                order = 2,
                kind = "PHOTO",
                title = "내 첫 작품, 삐뚤빼뚤한 목도리",
                url = "https://example.com/starter/1-2"
            ),
            PostStarterBoard(
                order = 3,
                kind = "LINK",
                title = "처음 살 준비물 세 가지",
                url = "https://example.com/starter/1-3"
            )
        ),
        2L to listOf(
            PostStarterBoard(
                order = 1,
                kind = "VIDEO",
                title = "첫 등장 장면, 꼴찌로 들어오는 카이",
                url = "https://example.com/starter/2-1"
            ),
            PostStarterBoard(
                order = 2,
                kind = "LINK",
                title = "핵심 에피소드, 12화 결승전",
                url = "https://example.com/starter/2-2"
            ),
            PostStarterBoard(
                order = 3,
                kind = "PHOTO",
                title = "명대사 모음",
                url = "https://example.com/starter/2-3"
            )
        ),
        3L to listOf(
            PostStarterBoard(
                order = 1,
                kind = "VIDEO",
                title = "데뷔 무대 직캠",
                url = "https://example.com/starter/3-1"
            ),
            PostStarterBoard(
                order = 2,
                kind = "VIDEO",
                title = "자체 콘텐츠 3화, 요리 대결",
                url = "https://example.com/starter/3-2"
            ),
            PostStarterBoard(
                order = 3,
                kind = "VIDEO",
                title = "예능 출연 명장면 모음",
                url = "https://example.com/starter/3-3"
            )
        ),
        4L to listOf(
            PostStarterBoard(
                order = 1,
                kind = "PHOTO",
                title = "내 책상 위 수집품",
                url = "https://example.com/starter/4-1"
            ),
            PostStarterBoard(
                order = 2,
                kind = "LINK",
                title = "입문하기 좋은 손바닥 크기 인형",
                url = "https://example.com/starter/4-2"
            ),
            PostStarterBoard(
                order = 3,
                kind = "LINK",
                title = "구하는 곳과 고르는 법",
                url = "https://example.com/starter/4-3"
            )
        ),
        5L to listOf(
            PostStarterBoard(
                order = 1,
                kind = "LINK",
                title = "걷기와 뛰기를 섞는 8주 계획",
                url = "https://example.com/starter/5-1"
            ),
            PostStarterBoard(
                order = 2,
                kind = "VIDEO",
                title = "무릎 안 아프게 뛰는 자세",
                url = "https://example.com/starter/5-2"
            ),
            PostStarterBoard(
                order = 3,
                kind = "PHOTO",
                title = "내 첫 5km 기록",
                url = "https://example.com/starter/5-3"
            )
        ),
        6L to listOf(
            PostStarterBoard(
                order = 1,
                kind = "PHOTO",
                title = "표정 모음",
                url = "https://example.com/starter/6-1"
            ),
            PostStarterBoard(
                order = 2,
                kind = "VIDEO",
                title = "주인공과 처음 만나는 장면",
                url = "https://example.com/starter/6-2"
            ),
            PostStarterBoard(
                order = 3,
                kind = "LINK",
                title = "미루가 주인공인 번외편",
                url = "https://example.com/starter/6-3"
            )
        ),
        7L to listOf(
            PostStarterBoard(
                order = 1,
                kind = "PHOTO",
                title = "첫 롤에서 건진 세 장",
                url = "https://example.com/starter/7-1"
            ),
            PostStarterBoard(
                order = 2,
                kind = "VIDEO",
                title = "필름 넣는 법, 3분",
                url = "https://example.com/starter/7-2"
            ),
            PostStarterBoard(
                order = 3,
                kind = "LINK",
                title = "입문용 카메라 고르는 기준",
                url = "https://example.com/starter/7-3"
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
}