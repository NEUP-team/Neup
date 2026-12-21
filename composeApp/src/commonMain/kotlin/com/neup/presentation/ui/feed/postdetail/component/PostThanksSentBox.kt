package com.neup.presentation.ui.feed.postdetail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupButtonColor
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.post_detail_thanks_cancel
import com.neup.resources.post_detail_thanks_sent
import org.jetbrains.compose.resources.stringResource

private object PostThanksSentBoxDimens {
    val radius = 14.dp
    val padding = 14.dp
    val spacing = 10.dp
}

@Composable
fun PostThanksSentBox(
    isCancelEnabled: Boolean,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(PostThanksSentBoxDimens.radius))
            .background(NeupTheme.colors.primarySubtle)
            .padding(PostThanksSentBoxDimens.padding),
        verticalArrangement = Arrangement.spacedBy(PostThanksSentBoxDimens.spacing)
    ) {
        Text(
            text = stringResource(Res.string.post_detail_thanks_sent),
            color = NeupTheme.colors.primaryStrong,
            style = NeupTheme.typography.bodyMdExtraBold
        )

        NeupButton(
            text = stringResource(Res.string.post_detail_thanks_cancel),
            onClick = onCancelClick,
            modifier = Modifier.fillMaxWidth(),
            color = NeupButtonColor.SECONDARY,
            enabled = isCancelEnabled
        )
    }
}

@Preview
@Composable
private fun PostThanksSentBoxPreview() {
    NeupTheme {
        PostThanksSentBox(
            isCancelEnabled = true,
            onCancelClick = {}
        )
    }
}