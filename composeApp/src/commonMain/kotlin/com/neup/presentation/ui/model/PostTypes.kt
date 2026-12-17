package com.neup.presentation.ui.model

enum class PostCategory {
    IDOL,
    CHARACTER,
    HOBBY,
    GOODS,
    UNKNOWN;

    companion object {
        fun from(value: String): PostCategory = entries.find { it.name == value } ?: UNKNOWN
    }
}

enum class PostHook {
    GROWTH_STORY,
    TWIST_CHARM,
    OVERWHELMING_SKILL,
    RELATIONSHIP,
    CUTENESS,
    HANDMADE_JOY,
    WORLDVIEW,
    COMFORT,
    UNKNOWN;

    companion object {
        fun from(value: String): PostHook = entries.find { it.name == value } ?: UNKNOWN
    }
}