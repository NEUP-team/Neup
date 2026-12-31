package com.neup.presentation.ui.component.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupButtonColor
import com.neup.presentation.ui.component.NeupFullScreenOverlay
import com.neup.presentation.ui.theme.NeupTheme

private object NeupConfirmDialogDimens {
    val maxWidth = 400.dp
    val radius = 18.dp
    val padding = 24.dp
    val textSpacing = 8.dp
    val buttonTopPadding = 24.dp
    val buttonSpacing = 8.dp
}

@Composable
fun NeupConfirmDialog(
    title: String,
    message: String?,
    dismissText: String?,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    content: (@Composable () -> Unit)? = null
) {
    val scrollState = rememberScrollState()

    val shape = RoundedCornerShape(NeupConfirmDialogDimens.radius)

    Dialog(onDismissRequest = onDismiss) {
        NeupFullScreenOverlay {
            Column(
                modifier = modifier
                    .widthIn(max = NeupConfirmDialogDimens.maxWidth)
                    .background(color = NeupTheme.colors.surfaceDefault, shape = shape)
                    .padding(NeupConfirmDialogDimens.padding),
                verticalArrangement = Arrangement.spacedBy(NeupConfirmDialogDimens.textSpacing)
            ) {
                Column(
                    modifier = Modifier
                        .weight(weight = 1f, fill = false)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(NeupConfirmDialogDimens.textSpacing)
                ) {
                    Text(
                        text = title,
                        color = NeupTheme.colors.textDefault,
                        style = NeupTheme.typography.headingSmExtraBold
                    )
                    message?.let {
                        Text(
                            text = it,
                            color = NeupTheme.colors.textSubtle,
                            style = NeupTheme.typography.bodyMdRegular
                        )
                    }
                    content?.invoke()
                }

                Row(
                    modifier = Modifier.padding(top = NeupConfirmDialogDimens.buttonTopPadding),
                    horizontalArrangement = Arrangement.spacedBy(
                        NeupConfirmDialogDimens.buttonSpacing
                    )
                ) {
                    dismissText?.let {
                        NeupButton(
                            text = it,
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            color = NeupButtonColor.SUBTLE
                        )
                    }

                    NeupButton(
                        text = confirmText,
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Preview(name = "설명 있음", showBackground = true, showSystemUi = true)
@Composable
private fun NeupConfirmDialogPreview() {
    NeupTheme {
        NeupConfirmDialog(
            title = "소개를 그만 쓸까요?",
            message = "적은 내용은 저장되지 않아요.",
            dismissText = "계속 쓰기",
            confirmText = "나가기",
            onDismiss = {},
            onConfirm = {}
        )
    }
}

@Preview(name = "설명 없음", showBackground = true, showSystemUi = true)
@Composable
private fun NeupConfirmDialogTitleOnlyPreview() {
    NeupTheme {
        NeupConfirmDialog(
            title = "로그아웃할까요?",
            message = null,
            dismissText = "취소",
            confirmText = "로그아웃",
            onDismiss = {},
            onConfirm = {}
        )
    }
}

@Preview(name = "확인만 있음", showBackground = true, showSystemUi = true)
@Composable
private fun NeupConfirmDialogConfirmOnlyPreview() {
    NeupTheme {
        NeupConfirmDialog(
            title = "이용이 정지됐어요",
            message = "이용 규칙을 크게 어기거나 여러 번 어겨서 로그인할 수 없어요.",
            dismissText = null,
            confirmText = "확인",
            onDismiss = {},
            onConfirm = {}
        )
    }
}