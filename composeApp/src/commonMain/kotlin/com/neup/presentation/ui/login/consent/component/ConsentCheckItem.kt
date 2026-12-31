package com.neup.presentation.ui.login.consent.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.login.component.LoginTextLink
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.consent_optional
import com.neup.resources.consent_required
import org.jetbrains.compose.resources.stringResource

private object ConsentCheckItemDimens {
    val minHeight = 44.dp
    val verticalPadding = 10.dp
    val spacing = 12.dp
}

@Composable
fun ConsentCheckItem(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    text: String,
    isRequired: Boolean,
    modifier: Modifier = Modifier,
    linkText: String? = null,
    onLinkClick: () -> Unit = {},
    expandedLinkText: String? = null,
    isExpanded: Boolean = false
) {
    val requirementRes = if (isRequired) {
        Res.string.consent_required
    } else {
        Res.string.consent_optional
    }
    val requirementText = stringResource(requirementRes)

    val requirementStyle = if (isRequired) {
        NeupTheme.typography.bodyLgBold.toSpanStyle().copy(color = NeupTheme.colors.primaryDefault)
    } else {
        SpanStyle(color = NeupTheme.colors.textMuted)
    }
    val itemText = buildAnnotatedString {
        append(text)
        append(" ")
        withStyle(requirementStyle) { append(requirementText) }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ConsentCheckItemDimens.spacing)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .toggleable(
                    value = checked,
                    interactionSource = null,
                    indication = null,
                    role = Role.Checkbox,
                    onValueChange = onCheckedChange
                )
                .heightIn(min = ConsentCheckItemDimens.minHeight)
                .padding(vertical = ConsentCheckItemDimens.verticalPadding),
            horizontalArrangement = Arrangement.spacedBy(ConsentCheckItemDimens.spacing)
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = NeupTheme.colors.primaryDefault,
                    uncheckedColor = NeupTheme.colors.borderInput,
                    checkmarkColor = NeupTheme.colors.textOnPrimary
                )
            )
            Text(
                text = itemText,
                color = NeupTheme.colors.textDefault,
                style = NeupTheme.typography.bodyLgRegular
            )
        }

        linkText?.let {
            LoginTextLink(
                text = it,
                onClick = onLinkClick,
                expandedText = expandedLinkText,
                isExpanded = isExpanded
            )
        }
    }
}

@Preview(name = "필수, 체크함")
@Composable
private fun ConsentCheckItemRequiredPreview() {
    NeupTheme {
        ConsentCheckItem(
            checked = true,
            onCheckedChange = {},
            text = "이용약관에 동의해요",
            isRequired = true,
            linkText = "보기"
        )
    }
}

@Preview(name = "선택, 체크 안 함")
@Composable
private fun ConsentCheckItemOptionalPreview() {
    NeupTheme {
        ConsentCheckItem(
            checked = false,
            onCheckedChange = {},
            text = "서비스를 고치는 데 쓰도록 이용 기록을 모으는 데 동의해요",
            isRequired = false,
            linkText = "자세히"
        )
    }
}