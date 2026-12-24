package com.neup.presentation.ui.login.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.login.model.LoginProvider
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.ui.theme.SocialBrandColors
import com.neup.resources.Res
import com.neup.resources.ic_login_google
import com.neup.resources.ic_login_kakao
import com.neup.resources.login_google
import com.neup.resources.login_kakao
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object LoginProviderButtonDimens {
    val minHeight = 48.dp
    val horizontalPadding = 12.dp
    val radius = 12.dp
    val borderWidth = 1.dp
    val symbolSize = 20.dp
    val symbolTextSpacing = 10.dp
}

@Composable
fun LoginProviderButton(
    provider: LoginProvider,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(LoginProviderButtonDimens.radius)
    val contentPadding = PaddingValues(horizontal = LoginProviderButtonDimens.horizontalPadding)
    val containerColor = when (provider) {
        LoginProvider.KAKAO -> SocialBrandColors.kakaoContainer
        LoginProvider.GOOGLE -> SocialBrandColors.googleContainer
    }
    val contentColor = when (provider) {
        LoginProvider.KAKAO -> SocialBrandColors.kakaoLabel
        LoginProvider.GOOGLE -> SocialBrandColors.googleLabel
    }
    val border = when (provider) {
        LoginProvider.KAKAO -> null

        LoginProvider.GOOGLE -> {
            BorderStroke(
                width = LoginProviderButtonDimens.borderWidth,
                color = SocialBrandColors.googleBorder
            )
        }
    }
    val symbolRes = when (provider) {
        LoginProvider.KAKAO -> Res.drawable.ic_login_kakao
        LoginProvider.GOOGLE -> Res.drawable.ic_login_google
    }
    val labelRes = when (provider) {
        LoginProvider.KAKAO -> Res.string.login_kakao
        LoginProvider.GOOGLE -> Res.string.login_google
    }

    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = LoginProviderButtonDimens.minHeight),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = border,
        contentPadding = contentPadding
    ) {
        Image(
            painter = painterResource(symbolRes),
            contentDescription = null,
            modifier = Modifier.size(LoginProviderButtonDimens.symbolSize)
        )

        Spacer(modifier = Modifier.width(LoginProviderButtonDimens.symbolTextSpacing))
        Text(
            text = stringResource(labelRes),
            style = NeupTheme.typography.bodySmMedium
        )
    }
}

@Preview
@Composable
private fun LoginProviderButtonPreview() {
    NeupTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LoginProviderButton(
                provider = LoginProvider.KAKAO,
                onClick = {}
            )
            LoginProviderButton(
                provider = LoginProvider.GOOGLE,
                onClick = {}
            )
        }
    }
}