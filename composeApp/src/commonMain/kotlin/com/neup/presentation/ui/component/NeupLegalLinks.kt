package com.neup.presentation.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.legal_privacy_policy
import com.neup.resources.legal_terms
import org.jetbrains.compose.resources.stringResource

object NeupLegalLinksDefaults {
    const val TERMS_URL =
        "https://cumbersome-garden-4a4.notion.site/445520b13f1f8166a568cc2f31c39957"
    const val PRIVACY_POLICY_URL =
        "https://cumbersome-garden-4a4.notion.site/445520b13f1f81bcbb4ee67b30d25eea"
}

private object NeupLegalLinksDimens {
    val minHeight = 44.dp
    val spacing = 12.dp
    val dividerHeight = 12.dp
}

@Composable
fun NeupLegalLinks(
    onTermsClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(NeupLegalLinksDimens.spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegalLink(
            text = stringResource(Res.string.legal_terms),
            onClick = onTermsClick
        )

        VerticalDivider(
            modifier = Modifier.height(NeupLegalLinksDimens.dividerHeight),
            color = NeupTheme.colors.borderDefault
        )

        LegalLink(
            text = stringResource(Res.string.legal_privacy_policy),
            onClick = onPrivacyPolicyClick
        )
    }
}

@Composable
private fun LegalLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = NeupLegalLinksDimens.minHeight)
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = NeupTheme.colors.textMuted,
            style = NeupTheme.typography.bodySmRegular
        )
    }
}

@Preview
@Composable
private fun NeupLegalLinksPreview() {
    NeupTheme {
        NeupLegalLinks(
            onTermsClick = {},
            onPrivacyPolicyClick = {}
        )
    }
}