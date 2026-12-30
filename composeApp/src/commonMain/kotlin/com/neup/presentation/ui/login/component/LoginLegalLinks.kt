package com.neup.presentation.ui.login.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.legal_privacy_policy
import com.neup.resources.legal_terms
import org.jetbrains.compose.resources.stringResource

private object LoginLegalLinksDimens {
    val spacing = 12.dp
    val dividerHeight = 12.dp
}

@Composable
fun LoginLegalLinks(
    onTermsClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(LoginLegalLinksDimens.spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LoginTextLink(
            text = stringResource(Res.string.legal_terms),
            onClick = onTermsClick
        )

        VerticalDivider(
            modifier = Modifier.height(LoginLegalLinksDimens.dividerHeight),
            color = NeupTheme.colors.borderDefault
        )

        LoginTextLink(
            text = stringResource(Res.string.legal_privacy_policy),
            onClick = onPrivacyPolicyClick
        )
    }
}

@Preview
@Composable
private fun LoginLegalLinksPreview() {
    NeupTheme {
        LoginLegalLinks(
            onTermsClick = {},
            onPrivacyPolicyClick = {}
        )
    }
}