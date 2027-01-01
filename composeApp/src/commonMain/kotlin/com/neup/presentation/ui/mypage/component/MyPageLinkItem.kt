package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.ic_bookmark
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private object MyPageLinkItemDimens {
    val minHeight = 60.dp
    val spacing = 8.dp
    val iconSize = 24.dp
}

@Composable
fun MyPageLinkItem(
    icon: DrawableResource,
    title: String,
    count: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .heightIn(min = MyPageLinkItemDimens.minHeight),
        horizontalArrangement = Arrangement.spacedBy(MyPageLinkItemDimens.spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(MyPageLinkItemDimens.iconSize),
            tint = NeupTheme.colors.textMuted
        )
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = NeupTheme.typography.bodyLgRegular
        )

        MyPageCountLabel(count = count)
    }
}

@Preview
@Composable
private fun MyPageLinkItemPreview() {
    NeupTheme {
        MyPageLinkItem(
            icon = Res.drawable.ic_bookmark,
            title = "빠질 뻔한 것",
            count = 8,
            onClick = {}
        )
    }
}