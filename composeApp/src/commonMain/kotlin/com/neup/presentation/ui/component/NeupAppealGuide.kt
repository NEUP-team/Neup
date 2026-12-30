package com.neup.presentation.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.link.Contact
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.appeal_contact_copy
import org.jetbrains.compose.resources.stringResource

private object NeupAppealGuideDimens {
    val contactSpacing = 4.dp
    val copyPadding = 8.dp
}

@Composable
fun NeupAppealGuide(
    message: String,
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = message,
            color = NeupTheme.colors.textSubtle,
            style = NeupTheme.typography.bodyMdRegular
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(NeupAppealGuideDimens.contactSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = Contact.EMAIL,
                modifier = Modifier.weight(weight = 1f, fill = false),
                color = NeupTheme.colors.textDefault,
                style = NeupTheme.typography.bodyMdBold
            )
            Text(
                text = stringResource(Res.string.appeal_contact_copy),
                modifier = Modifier
                    .clickable(
                        interactionSource = null,
                        indication = null,
                        role = Role.Button,
                        onClick = onCopyClick
                    )
                    .padding(NeupAppealGuideDimens.copyPadding),
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.bodyMdBold
            )
        }
    }
}

@Preview
@Composable
private fun NeupAppealGuidePreview() {
    NeupTheme {
        NeupAppealGuide(
            message = "다시 확인받고 싶으면 메일로 알려 주세요.",
            onCopyClick = {}
        )
    }
}