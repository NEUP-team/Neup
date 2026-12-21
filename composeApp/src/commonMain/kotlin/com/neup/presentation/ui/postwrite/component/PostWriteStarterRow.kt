package com.neup.presentation.ui.postwrite.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupTextField
import com.neup.presentation.ui.model.PostStarterKind
import com.neup.presentation.ui.model.labelRes
import com.neup.presentation.ui.postwrite.model.PostWriteStarterFieldState
import com.neup.presentation.ui.postwrite.model.PostWriteUiState
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.ic_arrow_drop_down
import com.neup.resources.post_write_starter_error
import com.neup.resources.post_write_starter_url_placeholder
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object PostWriteStarterRowDimens {
    val spacing = 8.dp
    val orderSize = 30.dp
    val urlStartPadding = 38.dp
    val kindMinHeight = 50.dp
    val kindRadius = 12.dp
    val kindBorderWidth = 1.dp
    val kindPadding = PaddingValues(start = 12.dp, end = 8.dp)
    val kindSpacing = 4.dp
    val kindIconSize = 20.dp
}

@Composable
fun PostWriteStarterRow(
    kind: PostStarterKind,
    onKindSelect: (PostStarterKind) -> Unit,
    fieldState: PostWriteStarterFieldState,
    order: Int,
    titlePlaceholder: String,
    isErrorVisible: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PostWriteStarterRowDimens.spacing)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PostWriteStarterRowDimens.spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(PostWriteStarterRowDimens.orderSize)
                    .clip(CircleShape)
                    .background(NeupTheme.colors.surfaceInverse),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = order.toString(),
                    color = NeupTheme.colors.textInverse,
                    style = NeupTheme.typography.bodySmExtraBold
                )
            }

            PostWriteStarterKindSelect(
                kind = kind,
                onKindSelect = onKindSelect
            )

            NeupTextField(
                state = fieldState.title,
                placeholder = titlePlaceholder,
                modifier = Modifier.weight(1f),
                maxLength = PostWriteUiState.STARTER_TITLE_MAX_LENGTH
            )
        }

        Column(modifier = Modifier.padding(start = PostWriteStarterRowDimens.urlStartPadding)) {
            NeupTextField(
                state = fieldState.url,
                placeholder = stringResource(Res.string.post_write_starter_url_placeholder),
                modifier = Modifier.fillMaxWidth()
            )

            PostWriteFieldError(
                message = stringResource(Res.string.post_write_starter_error),
                isVisible = isErrorVisible
            )
        }
    }
}

@Composable
private fun PostWriteStarterKindSelect(
    kind: PostStarterKind,
    onKindSelect: (PostStarterKind) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }

    val shape = RoundedCornerShape(PostWriteStarterRowDimens.kindRadius)
    val kindLabelRes = kind.labelRes()

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .heightIn(min = PostWriteStarterRowDimens.kindMinHeight)
                .clip(shape)
                .border(
                    width = PostWriteStarterRowDimens.kindBorderWidth,
                    color = NeupTheme.colors.borderInput,
                    shape = shape
                )
                .clickable(role = Role.DropdownList) { isExpanded = true }
                .padding(PostWriteStarterRowDimens.kindPadding),
            horizontalArrangement = Arrangement.spacedBy(PostWriteStarterRowDimens.kindSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            kindLabelRes?.let {
                Text(
                    text = stringResource(it),
                    style = NeupTheme.typography.bodyMdRegular
                )
            }
            Icon(
                painter = painterResource(Res.drawable.ic_arrow_drop_down),
                contentDescription = null,
                modifier = Modifier.size(PostWriteStarterRowDimens.kindIconSize)
            )
        }

        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false }
        ) {
            PostStarterKind.entries.forEach { menuKind ->
                menuKind.labelRes()?.let { labelRes ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(labelRes),
                                style = NeupTheme.typography.bodyMdRegular
                            )
                        },
                        onClick = {
                            onKindSelect(menuKind)
                            isExpanded = false
                        }
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun PostWriteStarterRowPreview() {
    val emptyFieldState = remember { PostWriteStarterFieldState() }
    val titleOnlyFieldState = remember {
        PostWriteStarterFieldState().apply {
            title.setTextAndPlaceCursorAtEnd("뜨개질 기초 코 잡기")
        }
    }

    NeupTheme {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PostWriteStarterRow(
                kind = PostStarterKind.VIDEO,
                onKindSelect = {},
                fieldState = emptyFieldState,
                order = 1,
                titlePlaceholder = "처음 볼 것의 제목",
                isErrorVisible = false
            )
            PostWriteStarterRow(
                kind = PostStarterKind.LINK,
                onKindSelect = {},
                fieldState = titleOnlyFieldState,
                order = 2,
                titlePlaceholder = "그다음에 볼 것",
                isErrorVisible = true
            )
        }
    }
}