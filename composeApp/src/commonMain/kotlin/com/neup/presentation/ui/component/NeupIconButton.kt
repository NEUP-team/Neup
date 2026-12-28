package com.neup.presentation.ui.component

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.ic_arrow_back
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private object NeupIconButtonDimens {
    val size = 44.dp
    val iconSize = 24.dp
}

@Composable
fun NeupIconButton(
    icon: DrawableResource,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(NeupIconButtonDimens.size),
        enabled = enabled
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            modifier = Modifier.size(NeupIconButtonDimens.iconSize),
            tint = NeupTheme.colors.textDefault
        )
    }
}

@Preview
@Composable
private fun NeupIconButtonPreview() {
    NeupTheme {
        NeupIconButton(
            icon = Res.drawable.ic_arrow_back,
            contentDescription = "뒤로",
            onClick = {}
        )
    }
}