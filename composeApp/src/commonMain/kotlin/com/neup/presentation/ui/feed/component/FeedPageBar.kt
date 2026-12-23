package com.neup.presentation.ui.feed.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.ui.component.NeupButton
import com.neup.presentation.ui.component.NeupButtonColor
import com.neup.presentation.ui.component.NeupTextField
import com.neup.presentation.ui.feed.model.FeedUiState
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.presentation.util.formatCount
import com.neup.resources.Res
import com.neup.resources.feed_page_input_placeholder
import com.neup.resources.feed_page_input_submit
import com.neup.resources.feed_page_next
import com.neup.resources.feed_page_next_description
import com.neup.resources.feed_page_position
import com.neup.resources.feed_page_previous
import com.neup.resources.feed_page_previous_description
import org.jetbrains.compose.resources.stringResource

private object FeedPageBarDimens {
    val spacing = 8.dp
    val rowSpacing = 12.dp
    val inputWidth = 96.dp
}

private const val VISIBLE_PAGE_COUNT = 5

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeedPageBar(
    page: Int,
    totalPages: Int,
    inputFieldState: TextFieldState,
    enabled: Boolean,
    onPageClick: (Int) -> Unit,
    onInputClick: () -> Unit,
    onInputSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPhone = NeupTheme.layoutType == NeupLayoutType.PHONE
    val previousPage = page - 1
    val nextPage = page + 1
    val previousDescription = stringResource(Res.string.feed_page_previous_description)
    val nextDescription = stringResource(Res.string.feed_page_next_description)

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            space = FeedPageBarDimens.spacing,
            alignment = Alignment.CenterHorizontally
        ),
        verticalArrangement = Arrangement.spacedBy(FeedPageBarDimens.rowSpacing),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(FeedPageBarDimens.spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeupButton(
                text = stringResource(Res.string.feed_page_previous),
                onClick = { onPageClick(previousPage) },
                modifier = Modifier.semantics { contentDescription = previousDescription },
                color = NeupButtonColor.SECONDARY,
                enabled = enabled && page > 1
            )

            if (isPhone) {
                NeupButton(
                    text = stringResource(
                        Res.string.feed_page_position,
                        formatCount(page),
                        formatCount(totalPages)
                    ),
                    onClick = onInputClick,
                    color = NeupButtonColor.SECONDARY,
                    enabled = enabled
                )
            } else {
                visiblePages(page = page, totalPages = totalPages).forEach { visiblePage ->
                    val buttonColor = if (visiblePage == page) {
                        NeupButtonColor.PRIMARY
                    } else {
                        NeupButtonColor.SECONDARY
                    }

                    NeupButton(
                        text = formatCount(visiblePage),
                        onClick = { onPageClick(visiblePage) },
                        color = buttonColor,
                        enabled = enabled
                    )
                }
            }

            NeupButton(
                text = stringResource(Res.string.feed_page_next),
                onClick = { onPageClick(nextPage) },
                modifier = Modifier.semantics { contentDescription = nextDescription },
                color = NeupButtonColor.SECONDARY,
                enabled = enabled && page < totalPages
            )
        }

        if (!isPhone) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(FeedPageBarDimens.spacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeupTextField(
                    state = inputFieldState,
                    placeholder = stringResource(
                        Res.string.feed_page_input_placeholder,
                        formatCount(totalPages)
                    ),
                    modifier = Modifier.width(FeedPageBarDimens.inputWidth),
                    maxLength = FeedUiState.PAGE_INPUT_MAX_LENGTH,
                    isDigitsOnly = true,
                    onKeyboardAction = { onInputSubmit() }
                )

                NeupButton(
                    text = stringResource(Res.string.feed_page_input_submit),
                    onClick = onInputSubmit,
                    color = NeupButtonColor.SECONDARY,
                    enabled = enabled
                )
            }
        }
    }
}

private fun visiblePages(page: Int, totalPages: Int): IntRange {
    val lastStartPage = (totalPages - VISIBLE_PAGE_COUNT + 1).coerceAtLeast(1)
    val centeredStartPage = page - VISIBLE_PAGE_COUNT / 2
    val startPage = centeredStartPage.coerceIn(
        minimumValue = 1,
        maximumValue = lastStartPage
    )
    val endPage = (startPage + VISIBLE_PAGE_COUNT - 1).coerceAtMost(totalPages)

    return startPage..endPage
}

@Preview(name = "웹사이트")
@Composable
private fun FeedPageBarWebPreview() {
    NeupTheme {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            FeedPageBar(
                page = 1,
                totalPages = 3,
                inputFieldState = rememberTextFieldState(),
                enabled = true,
                onPageClick = {},
                onInputClick = {},
                onInputSubmit = {}
            )
            FeedPageBar(
                page = 6,
                totalPages = 12,
                inputFieldState = rememberTextFieldState("9"),
                enabled = true,
                onPageClick = {},
                onInputClick = {},
                onInputSubmit = {}
            )
        }
    }
}

@Preview(name = "휴대폰")
@Composable
private fun FeedPageBarPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        FeedPageBar(
            page = 3,
            totalPages = 12,
            inputFieldState = rememberTextFieldState(),
            enabled = true,
            onPageClick = {},
            onInputClick = {},
            onInputSubmit = {}
        )
    }
}