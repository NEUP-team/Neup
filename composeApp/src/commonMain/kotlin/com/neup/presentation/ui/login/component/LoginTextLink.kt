package com.neup.presentation.ui.login.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme

private object LoginTextLinkDimens {
    val minHeight = 44.dp
}

@Composable
fun LoginTextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    expandedText: String? = null,
    isExpanded: Boolean = false
) {
    Box(
        modifier = modifier
            .heightIn(min = LoginTextLinkDimens.minHeight)
            .clickable(
                interactionSource = null,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.CenterEnd
    ) {
        Text(
            text = text,
            modifier = Modifier.visibleWhen(!isExpanded),
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.bodySmRegular
        )

        expandedText?.let {
            Text(
                text = it,
                modifier = Modifier.visibleWhen(isExpanded),
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.bodySmRegular
            )
        }
    }
}

private fun Modifier.visibleWhen(isVisible: Boolean): Modifier =
    if (isVisible) this else alpha(0f).clearAndSetSemantics { }

@Preview
@Composable
private fun LoginTextLinkPreview() {
    NeupTheme {
        LoginTextLink(
            text = "이용약관",
            onClick = {}
        )
    }
}