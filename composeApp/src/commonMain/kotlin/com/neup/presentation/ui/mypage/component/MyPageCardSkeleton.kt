package com.neup.presentation.ui.mypage.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme

private object MyPageCardSkeletonDimens {
    val webRadius = 16.dp
    val phoneRadius = 14.dp
    val webHeight = 110.dp
    val phoneHeight = 96.dp
}

@Composable
fun MyPageCardSkeleton(modifier: Modifier = Modifier) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val radius = if (isPhone) {
        MyPageCardSkeletonDimens.phoneRadius
    } else {
        MyPageCardSkeletonDimens.webRadius
    }
    val height = if (isPhone) {
        MyPageCardSkeletonDimens.phoneHeight
    } else {
        MyPageCardSkeletonDimens.webHeight
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(radius))
            .background(NeupTheme.colors.surfaceSubtle)
    )
}

@Preview(name = "웹사이트")
@Composable
private fun MyPageCardSkeletonWebPreview() {
    NeupTheme {
        MyPageCardSkeleton()
    }
}

@Preview(name = "휴대폰")
@Composable
private fun MyPageCardSkeletonPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        MyPageCardSkeleton()
    }
}