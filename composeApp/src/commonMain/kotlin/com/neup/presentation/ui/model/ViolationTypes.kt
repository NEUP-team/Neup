package com.neup.presentation.ui.model

import com.neup.resources.Res
import com.neup.resources.violated_rule_abuse
import com.neup.resources.violated_rule_false_info
import com.neup.resources.violated_rule_illegal
import com.neup.resources.violated_rule_personal_info
import com.neup.resources.violated_rule_rights_violation
import com.neup.resources.violated_rule_sexual
import com.neup.resources.violated_rule_spam
import com.neup.resources.violated_rule_subject_bashing
import org.jetbrains.compose.resources.StringResource

enum class ViolatedRule {
    SEXUAL,
    ILLEGAL,
    ABUSE,
    SUBJECT_BASHING,
    PERSONAL_INFO,
    RIGHTS_VIOLATION,
    FALSE_INFO,
    SPAM,
    UNKNOWN;

    companion object {
        fun from(value: String?): ViolatedRule = entries.find { it.name == value } ?: UNKNOWN
    }
}

enum class WriteSuspensionReason {
    CONTENT_REMOVED,
    REPEATED_BLOCK,
    UNKNOWN;

    companion object {
        fun from(value: String?): WriteSuspensionReason =
            entries.find { it.name == value } ?: UNKNOWN
    }
}

fun ViolatedRule.labelRes(): StringResource? = when (this) {
    ViolatedRule.SEXUAL -> Res.string.violated_rule_sexual
    ViolatedRule.ILLEGAL -> Res.string.violated_rule_illegal
    ViolatedRule.ABUSE -> Res.string.violated_rule_abuse
    ViolatedRule.SUBJECT_BASHING -> Res.string.violated_rule_subject_bashing
    ViolatedRule.PERSONAL_INFO -> Res.string.violated_rule_personal_info
    ViolatedRule.RIGHTS_VIOLATION -> Res.string.violated_rule_rights_violation
    ViolatedRule.FALSE_INFO -> Res.string.violated_rule_false_info
    ViolatedRule.SPAM -> Res.string.violated_rule_spam
    ViolatedRule.UNKNOWN -> null
}