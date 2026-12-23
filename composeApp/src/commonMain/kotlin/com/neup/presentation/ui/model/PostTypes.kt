package com.neup.presentation.ui.model

import com.neup.presentation.util.hasFinalConsonant
import com.neup.resources.Res
import com.neup.resources.post_category_character
import com.neup.resources.post_category_goods
import com.neup.resources.post_category_hobby
import com.neup.resources.post_category_idol
import com.neup.resources.post_guide_format_link
import com.neup.resources.post_guide_format_photo
import com.neup.resources.post_guide_format_video
import com.neup.resources.post_hook_comfort
import com.neup.resources.post_hook_cuteness
import com.neup.resources.post_hook_growth_story
import com.neup.resources.post_hook_handmade_joy
import com.neup.resources.post_hook_overwhelming_skill
import com.neup.resources.post_hook_relationship
import com.neup.resources.post_hook_twist_charm
import com.neup.resources.post_hook_worldview
import com.neup.resources.post_title_eul
import com.neup.resources.post_title_reul
import org.jetbrains.compose.resources.StringResource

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

enum class PostGuideFormat {
    VIDEO,
    PHOTO,
    LINK,
    UNKNOWN;

    companion object {
        fun from(value: String): PostGuideFormat = entries.find { it.name == value } ?: UNKNOWN
    }
}

fun PostCategory.labelRes(): StringResource? = when (this) {
    PostCategory.IDOL -> Res.string.post_category_idol
    PostCategory.CHARACTER -> Res.string.post_category_character
    PostCategory.HOBBY -> Res.string.post_category_hobby
    PostCategory.GOODS -> Res.string.post_category_goods
    PostCategory.UNKNOWN -> null
}

fun PostHook.labelRes(): StringResource? = when (this) {
    PostHook.GROWTH_STORY -> Res.string.post_hook_growth_story
    PostHook.TWIST_CHARM -> Res.string.post_hook_twist_charm
    PostHook.OVERWHELMING_SKILL -> Res.string.post_hook_overwhelming_skill
    PostHook.RELATIONSHIP -> Res.string.post_hook_relationship
    PostHook.CUTENESS -> Res.string.post_hook_cuteness
    PostHook.HANDMADE_JOY -> Res.string.post_hook_handmade_joy
    PostHook.WORLDVIEW -> Res.string.post_hook_worldview
    PostHook.COMFORT -> Res.string.post_hook_comfort
    PostHook.UNKNOWN -> null
}

fun PostGuideFormat.labelRes(): StringResource? = when (this) {
    PostGuideFormat.VIDEO -> Res.string.post_guide_format_video
    PostGuideFormat.PHOTO -> Res.string.post_guide_format_photo
    PostGuideFormat.LINK -> Res.string.post_guide_format_link
    PostGuideFormat.UNKNOWN -> null
}

fun postTitleRes(subjectName: String): StringResource =
    if (subjectName.hasFinalConsonant()) Res.string.post_title_eul else Res.string.post_title_reul