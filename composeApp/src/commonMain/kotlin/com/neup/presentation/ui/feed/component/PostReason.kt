package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.preview.DummyData
import com.neup.presentation.ui.model.PostHook
import com.neup.presentation.ui.model.labelRes
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.afterFirstSentence
import com.neup.resources.Res
import com.neup.resources.post_hooks_fallen
import org.jetbrains.compose.resources.stringResource

private object PostReasonDimens {
    val spacing = 6.dp
}

private const val HOOK_SEPARATOR = ", "

@Composable
fun PostReason(
    reason: String,
    hooks: List<PostHook>,
    modifier: Modifier = Modifier
) {
    val hookLabels = hooks.mapNotNull { it.labelRes() }.map { stringResource(it) }

    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val reasonStyle = if (isPhone) {
        NeupTheme.typography.bodyLgRegular
    } else {
        NeupTheme.typography.bodyXlRegular
    }
    val hooksText = hookLabels.joinToString(HOOK_SEPARATOR)
    val restReason = reason.afterFirstSentence()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PostReasonDimens.spacing)
    ) {
        if (hooksText.isNotEmpty()) {
            Text(
                text = stringResource(Res.string.post_hooks_fallen, hooksText),
                color = NeupTheme.colors.primaryDefault,
                style = NeupTheme.typography.bodyMdBold
            )
        }
        if (restReason.isNotEmpty()) {
            Text(
                text = restReason,
                style = reasonStyle
            )
        }
    }
}

@Preview(name = "웹사이트")
@Composable
private fun PostReasonWebPreview() {
    NeupTheme {
        PostReason(
            reason = DummyData.dummyPosts.first().reason,
            hooks = DummyData.dummyPosts.first().hooks
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun PostReasonPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        PostReason(
            reason = DummyData.dummyPosts.first().reason,
            hooks = DummyData.dummyPosts.first().hooks
        )
    }
}