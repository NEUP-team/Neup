package com.neup.presentation.ui.login.consent.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupAnalyticsNotice
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.consent_analytics
import com.neup.resources.consent_analytics_collapse
import com.neup.resources.consent_analytics_expand
import org.jetbrains.compose.resources.stringResource

private object ConsentAnalyticsItemDimens {
    val noticeStartPadding = 32.dp
}

@Composable
fun ConsentAnalyticsItem(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false
) {
    var isExpanded by rememberSaveable { mutableStateOf(initiallyExpanded) }

    Column(modifier = modifier) {
        ConsentCheckItem(
            checked = checked,
            onCheckedChange = onCheckedChange,
            text = stringResource(Res.string.consent_analytics),
            isRequired = false,
            linkText = stringResource(Res.string.consent_analytics_expand),
            onLinkClick = { isExpanded = !isExpanded },
            expandedLinkText = stringResource(Res.string.consent_analytics_collapse),
            isExpanded = isExpanded
        )

        if (isExpanded) {
            NeupAnalyticsNotice(
                modifier = Modifier.padding(start = ConsentAnalyticsItemDimens.noticeStartPadding)
            )
        }
    }
}

@Preview(name = "접음")
@Composable
private fun ConsentAnalyticsItemPreview() {
    NeupTheme {
        ConsentAnalyticsItem(
            checked = false,
            onCheckedChange = {}
        )
    }
}

@Preview(name = "펼침")
@Composable
private fun ConsentAnalyticsItemExpandedPreview() {
    NeupTheme {
        ConsentAnalyticsItem(
            checked = true,
            onCheckedChange = {},
            initiallyExpanded = true
        )
    }
}