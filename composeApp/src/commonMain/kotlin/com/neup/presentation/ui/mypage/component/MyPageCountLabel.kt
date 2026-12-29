package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatCount
import com.neup.resources.Res
import com.neup.resources.ic_chevron_right
import com.neup.resources.list_more
import com.neup.resources.my_page_list_count
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object MyPageCountLabelDimens {
    val spacing = 8.dp
    val iconSize = 24.dp
}

@Composable
fun MyPageCountLabel(
    count: Int?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MyPageCountLabelDimens.spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        count?.let {
            Text(
                text = stringResource(Res.string.my_page_list_count, formatCount(it)),
                color = NeupTheme.colors.textMuted,
                style = NeupTheme.typography.bodySmRegular
            )
        }
        Icon(
            painter = painterResource(Res.drawable.ic_chevron_right),
            contentDescription = stringResource(Res.string.list_more),
            modifier = Modifier.size(MyPageCountLabelDimens.iconSize),
            tint = NeupTheme.colors.textMuted
        )
    }
}

@Preview(name = "개수 있음")
@Composable
private fun MyPageCountLabelPreview() {
    NeupTheme {
        MyPageCountLabel(count = 14)
    }
}

@Preview(name = "개수 없음")
@Composable
private fun MyPageCountLabelUnknownPreview() {
    NeupTheme {
        MyPageCountLabel(count = null)
    }
}