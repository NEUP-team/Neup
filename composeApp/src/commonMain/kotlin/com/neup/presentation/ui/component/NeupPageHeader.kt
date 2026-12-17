package com.neup.presentation.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object NeupPageHeaderDimens {
    val webSpacing = 8.dp
    val phoneSpacing = 4.dp
}

enum class NeupPageHeaderSize {
    LARGE,
    MEDIUM
}

@Composable
fun NeupPageHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    size: NeupPageHeaderSize = NeupPageHeaderSize.MEDIUM,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start
) {
    val layoutType = NeupTheme.layoutType
    val colors = NeupTheme.colors
    val typography = NeupTheme.typography

    val titleStyle = pageTitleStyle(layoutType = layoutType, size = size)
    val subtitleStyle = if (layoutType == NeupLayoutType.PHONE) {
        typography.bodySmRegular
    } else {
        typography.bodyLgRegular
    }
    val spacing = if (layoutType == NeupLayoutType.PHONE) {
        NeupPageHeaderDimens.phoneSpacing
    } else {
        NeupPageHeaderDimens.webSpacing
    }

    val textAlign = when (horizontalAlignment) {
        Alignment.CenterHorizontally -> TextAlign.Center
        Alignment.End -> TextAlign.End
        else -> TextAlign.Start
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing),
        horizontalAlignment = horizontalAlignment
    ) {
        Text(
            text = title,
            textAlign = textAlign,
            style = titleStyle
        )
        subtitle?.let {
            Text(
                text = it,
                color = colors.textMuted,
                textAlign = textAlign,
                style = subtitleStyle
            )
        }
    }
}

@Composable
private fun pageTitleStyle(layoutType: NeupLayoutType, size: NeupPageHeaderSize): TextStyle {
    val typography = NeupTheme.typography

    return when {
        layoutType == NeupLayoutType.PHONE -> typography.headingMdExtraBold
        size == NeupPageHeaderSize.LARGE -> typography.headingXlExtraBold
        else -> typography.headingLgExtraBold
    }
}

@Preview(name = "웹사이트")
@Composable
private fun NeupPageHeaderWebPreview() {
    NeupTheme {
        NeupPageHeader(
            title = "다음에 빠질 것을 찾아서",
            subtitle = "누군가의 최애를 구경하다 보면, 다음 최애를 만나게 됩니다.",
            size = NeupPageHeaderSize.LARGE
        )
    }
}

@Preview(name = "휴대폰")
@Composable
private fun NeupPageHeaderPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        NeupPageHeader(
            title = "다음에 빠질 것을 찾아서",
            subtitle = "누군가의 최애를 구경하다 보면, 다음 최애를 만나게 됩니다.",
            size = NeupPageHeaderSize.LARGE
        )
    }
}