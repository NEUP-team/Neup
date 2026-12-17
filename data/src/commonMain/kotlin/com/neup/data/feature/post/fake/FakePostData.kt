package com.neup.data.feature.post.fake

import com.neup.domain.feature.post.model.PostAuthorBoard
import com.neup.domain.feature.post.model.PostBoard

internal object FakePostData {
    private val mocha = PostAuthorBoard(id = 1L, nickname = "모카")
    private val seori = PostAuthorBoard(id = 2L, nickname = "서리")
    private val dotori = PostAuthorBoard(id = 3L, nickname = "도토리")
    private val me = PostAuthorBoard(id = 4L, nickname = "나")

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
}