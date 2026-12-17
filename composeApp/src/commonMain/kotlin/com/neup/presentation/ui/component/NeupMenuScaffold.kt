package com.neup.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.navigation.MenuItem
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.app_name
import com.neup.resources.ic_menu_feed
import com.neup.resources.ic_menu_my_page
import com.neup.resources.ic_menu_post_write
import com.neup.resources.menu_feed
import com.neup.resources.menu_my_page
import com.neup.resources.menu_post_write
import com.neup.resources.menu_post_write_short
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object NeupMenuScaffoldDimens {
    val topBarHorizontalPadding = 24.dp
    val topBarVerticalPadding = 12.dp
    val topBarSpacing = 24.dp
    val topBarMenuSpacing = 4.dp
    val topBarItemMinHeight = 44.dp
    val topBarMenuHorizontalPadding = 14.dp
    val postWriteButtonHorizontalPadding = 18.dp
    val postWriteButtonRadius = 12.dp
    val bottomBarMinHeight = 64.dp
    val bottomBarIconSize = 24.dp
    val bottomBarIconLabelSpacing = 4.dp
    val dividerThickness = 1.dp
}

private val bottomBarMenus = listOf(MenuItem.FEED, MenuItem.POST_WRITE, MenuItem.MY_PAGE)

@Composable
fun NeupMenuScaffold(
    selectedMenu: MenuItem?,
    onMenuClick: (MenuItem) -> Unit,
    onLogoClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val layoutType = NeupTheme.layoutType
    val colors = NeupTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surfaceDefault)
    ) {
        if (layoutType == NeupLayoutType.WEB) {
            NeupMenuTopBar(
                selectedMenu = selectedMenu,
                onMenuClick = onMenuClick,
                onLogoClick = onLogoClick
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            content()
        }

        if (layoutType == NeupLayoutType.PHONE) {
            NeupMenuBottomBar(
                selectedMenu = selectedMenu,
                onMenuClick = onMenuClick
            )
        }
    }
}

@Composable
private fun NeupMenuTopBar(
    selectedMenu: MenuItem?,
    onMenuClick: (MenuItem) -> Unit,
    onLogoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = NeupTheme.colors
    val typography = NeupTheme.typography

    val postWriteButtonShape = RoundedCornerShape(NeupMenuScaffoldDimens.postWriteButtonRadius)
    val postWriteButtonPadding = PaddingValues(
        horizontal = NeupMenuScaffoldDimens.postWriteButtonHorizontalPadding
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = NeupMenuScaffoldDimens.topBarHorizontalPadding,
                    vertical = NeupMenuScaffoldDimens.topBarVerticalPadding
                ),
            horizontalArrangement = Arrangement.spacedBy(NeupMenuScaffoldDimens.topBarSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = NeupMenuScaffoldDimens.topBarItemMinHeight)
                    .clickable(
                        interactionSource = null,
                        indication = null,
                        onClick = onLogoClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(Res.string.app_name),
                    style = typography.headingSmExtraBold
                )
            }

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(
                    NeupMenuScaffoldDimens.topBarMenuSpacing
                )
            ) {
                NeupMenuTopBarItem(
                    label = stringResource(MenuItem.FEED.topBarLabelRes()),
                    selected = selectedMenu == MenuItem.FEED,
                    onClick = { onMenuClick(MenuItem.FEED) }
                )
                NeupMenuTopBarItem(
                    label = stringResource(MenuItem.MY_PAGE.topBarLabelRes()),
                    selected = selectedMenu == MenuItem.MY_PAGE,
                    onClick = { onMenuClick(MenuItem.MY_PAGE) }
                )
            }

            Button(
                onClick = { onMenuClick(MenuItem.POST_WRITE) },
                modifier = Modifier.heightIn(min = NeupMenuScaffoldDimens.topBarItemMinHeight),
                shape = postWriteButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryDefault,
                    contentColor = colors.textOnPrimary
                ),
                contentPadding = postWriteButtonPadding
            ) {
                Text(
                    text = stringResource(MenuItem.POST_WRITE.topBarLabelRes()),
                    style = typography.bodyMdExtraBold
                )
            }
        }

        HorizontalDivider(
            thickness = NeupMenuScaffoldDimens.dividerThickness,
            color = colors.borderDefault
        )
    }
}

@Composable
private fun NeupMenuTopBarItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = NeupTheme.colors
    val typography = NeupTheme.typography

    val labelColor = if (selected) colors.primaryDefault else colors.textSubtle

    Box(
        modifier = modifier
            .heightIn(min = NeupMenuScaffoldDimens.topBarItemMinHeight)
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = NeupMenuScaffoldDimens.topBarMenuHorizontalPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = labelColor,
            style = typography.bodyMdBold
        )
    }
}

@Composable
private fun NeupMenuBottomBar(
    selectedMenu: MenuItem?,
    onMenuClick: (MenuItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = NeupTheme.colors

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            thickness = NeupMenuScaffoldDimens.dividerThickness,
            color = colors.borderDefault
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            bottomBarMenus.forEach { item ->
                NeupMenuBottomBarItem(
                    item = item,
                    selected = selectedMenu == item,
                    onClick = { onMenuClick(item) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun NeupMenuBottomBarItem(
    item: MenuItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = NeupTheme.colors
    val typography = NeupTheme.typography

    val itemColor = if (selected) colors.primaryDefault else colors.textSubtle

    Column(
        modifier = modifier
            .heightIn(min = NeupMenuScaffoldDimens.bottomBarMinHeight)
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(item.bottomBarIconRes()),
            contentDescription = null,
            modifier = Modifier.size(NeupMenuScaffoldDimens.bottomBarIconSize),
            tint = itemColor
        )

        Spacer(modifier = Modifier.height(NeupMenuScaffoldDimens.bottomBarIconLabelSpacing))
        Text(
            text = stringResource(item.bottomBarLabelRes()),
            color = itemColor,
            style = typography.captionMdBold
        )
    }
}

private fun MenuItem.topBarLabelRes(): StringResource = when (this) {
    MenuItem.FEED -> Res.string.menu_feed
    MenuItem.MY_PAGE -> Res.string.menu_my_page
    MenuItem.POST_WRITE -> Res.string.menu_post_write
}

private fun MenuItem.bottomBarLabelRes(): StringResource = when (this) {
    MenuItem.FEED -> Res.string.menu_feed
    MenuItem.MY_PAGE -> Res.string.menu_my_page
    MenuItem.POST_WRITE -> Res.string.menu_post_write_short
}

private fun MenuItem.bottomBarIconRes(): DrawableResource = when (this) {
    MenuItem.FEED -> Res.drawable.ic_menu_feed
    MenuItem.MY_PAGE -> Res.drawable.ic_menu_my_page
    MenuItem.POST_WRITE -> Res.drawable.ic_menu_post_write
}

@Preview(name = "웹사이트")
@Composable
private fun NeupMenuScaffoldWebPreview() {
    NeupTheme {
        NeupMenuScaffold(
            selectedMenu = MenuItem.FEED,
            onMenuClick = {},
            onLogoClick = {}
        ) {
            Text(text = "본문")
        }
    }
}

@Preview(name = "휴대폰")
@Composable
private fun NeupMenuScaffoldPhonePreview() {
    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        NeupMenuScaffold(
            selectedMenu = MenuItem.FEED,
            onMenuClick = {},
            onLogoClick = {}
        ) {
            Text(text = "본문")
        }
    }
}