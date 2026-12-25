package com.neup.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.neup.resources.ic_menu_reaction
import com.neup.resources.login_title
import com.neup.resources.menu_feed
import com.neup.resources.menu_my_page
import com.neup.resources.menu_post_write
import com.neup.resources.menu_post_write_short
import com.neup.resources.menu_reaction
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
    val topBarIconSize = 24.dp
    val phoneTopBarMinHeight = 56.dp
    val phoneTopBarHorizontalPadding = 16.dp
    val phoneTopBarSpacing = 8.dp
    val bottomBarMinHeight = 64.dp
    val bottomBarIconSize = 24.dp
    val bottomBarIconLabelSpacing = 4.dp
    val dividerThickness = 1.dp
}

private val bottomBarMenus = listOf(MenuItem.FEED, MenuItem.POST_WRITE, MenuItem.MY_PAGE)

@Composable
fun NeupMenuScaffold(
    isMenuVisible: Boolean,
    selectedMenu: MenuItem?,
    hasNewReaction: Boolean,
    isLoginVisible: Boolean,
    onMenuClick: (MenuItem) -> Unit,
    onLoginClick: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onLogoClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NeupTheme.colors.surfaceDefault)
    ) {
        if (NeupTheme.layoutType == NeupLayoutType.WEB) {
            NeupMenuTopBar(
                isMenuVisible = isMenuVisible,
                selectedMenu = selectedMenu,
                hasNewReaction = hasNewReaction,
                isLoginVisible = isLoginVisible,
                onMenuClick = onMenuClick,
                onLoginClick = onLoginClick,
                onLogoClick = onLogoClick
            )
        } else {
            NeupMenuPhoneTopBar(
                isMenuVisible = isMenuVisible,
                selectedMenu = selectedMenu,
                hasNewReaction = hasNewReaction,
                isLoginVisible = isLoginVisible,
                onMenuClick = onMenuClick,
                onLoginClick = onLoginClick,
                onLogoClick = onLogoClick
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            content()

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter)
            ) { snackbarData ->
                NeupSnackbar(message = snackbarData.visuals.message)
            }
        }

        if (isMenuVisible && NeupTheme.layoutType == NeupLayoutType.PHONE) {
            NeupMenuBottomBar(
                selectedMenu = selectedMenu,
                onMenuClick = onMenuClick
            )
        }
    }
}

@Composable
private fun NeupMenuTopBar(
    isMenuVisible: Boolean,
    selectedMenu: MenuItem?,
    hasNewReaction: Boolean,
    isLoginVisible: Boolean,
    onMenuClick: (MenuItem) -> Unit,
    onLoginClick: () -> Unit,
    onLogoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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
            NeupMenuLogo(onClick = onLogoClick)

            if (isMenuVisible) {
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

                NeupMenuReactionButton(
                    selected = selectedMenu == MenuItem.REACTION,
                    hasNewReaction = hasNewReaction,
                    onClick = { onMenuClick(MenuItem.REACTION) }
                )

                if (isLoginVisible) {
                    NeupButton(
                        text = stringResource(Res.string.login_title),
                        onClick = onLoginClick,
                        color = NeupButtonColor.SECONDARY
                    )
                }

                NeupButton(
                    text = stringResource(MenuItem.POST_WRITE.topBarLabelRes()),
                    onClick = { onMenuClick(MenuItem.POST_WRITE) }
                )
            }
        }

        HorizontalDivider(
            thickness = NeupMenuScaffoldDimens.dividerThickness,
            color = NeupTheme.colors.borderDefault
        )
    }
}

@Composable
private fun NeupMenuPhoneTopBar(
    isMenuVisible: Boolean,
    selectedMenu: MenuItem?,
    hasNewReaction: Boolean,
    isLoginVisible: Boolean,
    onMenuClick: (MenuItem) -> Unit,
    onLoginClick: () -> Unit,
    onLogoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = NeupMenuScaffoldDimens.phoneTopBarMinHeight)
                .padding(horizontal = NeupMenuScaffoldDimens.phoneTopBarHorizontalPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeupMenuLogo(onClick = onLogoClick)

            if (isMenuVisible) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(
                        NeupMenuScaffoldDimens.phoneTopBarSpacing
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeupMenuReactionButton(
                        selected = selectedMenu == MenuItem.REACTION,
                        hasNewReaction = hasNewReaction,
                        onClick = { onMenuClick(MenuItem.REACTION) }
                    )

                    if (isLoginVisible) {
                        NeupButton(
                            text = stringResource(Res.string.login_title),
                            onClick = onLoginClick,
                            color = NeupButtonColor.SECONDARY
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            thickness = NeupMenuScaffoldDimens.dividerThickness,
            color = NeupTheme.colors.borderDefault
        )
    }
}

@Composable
private fun NeupMenuLogo(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = NeupMenuScaffoldDimens.topBarItemMinHeight)
            .clickable(
                interactionSource = null,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(Res.string.app_name),
            style = NeupTheme.typography.headingSmExtraBold
        )
    }
}

@Composable
private fun NeupMenuReactionButton(
    selected: Boolean,
    hasNewReaction: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconColor = menuItemColor(selected)

    Box(
        modifier = modifier
            .size(NeupMenuScaffoldDimens.topBarItemMinHeight)
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        BadgedBox(
            badge = {
                if (hasNewReaction) {
                    Badge(containerColor = NeupTheme.colors.primaryDefault)
                }
            }
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_menu_reaction),
                contentDescription = stringResource(Res.string.menu_reaction),
                modifier = Modifier.size(NeupMenuScaffoldDimens.topBarIconSize),
                tint = iconColor
            )
        }
    }
}

@Composable
private fun NeupMenuTopBarItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labelColor = menuItemColor(selected)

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
            style = NeupTheme.typography.bodyMdBold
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
    val itemColor = menuItemColor(selected)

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
            style = NeupTheme.typography.captionMdBold
        )
    }
}

@Composable
private fun menuItemColor(selected: Boolean): Color =
    if (selected) NeupTheme.colors.primaryDefault else NeupTheme.colors.textSubtle

private fun MenuItem.topBarLabelRes(): StringResource = when (this) {
    MenuItem.FEED -> Res.string.menu_feed
    MenuItem.MY_PAGE -> Res.string.menu_my_page
    MenuItem.POST_WRITE -> Res.string.menu_post_write
    MenuItem.REACTION -> Res.string.menu_reaction
}

private fun MenuItem.bottomBarLabelRes(): StringResource = when (this) {
    MenuItem.FEED -> Res.string.menu_feed
    MenuItem.MY_PAGE -> Res.string.menu_my_page
    MenuItem.POST_WRITE -> Res.string.menu_post_write_short
    MenuItem.REACTION -> Res.string.menu_reaction
}

private fun MenuItem.bottomBarIconRes(): DrawableResource = when (this) {
    MenuItem.FEED -> Res.drawable.ic_menu_feed
    MenuItem.MY_PAGE -> Res.drawable.ic_menu_my_page
    MenuItem.POST_WRITE -> Res.drawable.ic_menu_post_write
    MenuItem.REACTION -> Res.drawable.ic_menu_reaction
}

@Preview(name = "웹사이트")
@Composable
private fun NeupMenuScaffoldWebPreview() {
    val snackbarHostState = remember { SnackbarHostState() }

    NeupTheme {
        NeupMenuScaffold(
            isMenuVisible = true,
            selectedMenu = MenuItem.FEED,
            hasNewReaction = true,
            isLoginVisible = true,
            onMenuClick = {},
            onLoginClick = {},
            snackbarHostState = snackbarHostState,
            onLogoClick = {}
        ) {
            Text(text = "본문")
        }
    }
}

@Preview(name = "휴대폰")
@Composable
private fun NeupMenuScaffoldPhonePreview() {
    val snackbarHostState = remember { SnackbarHostState() }

    NeupTheme(layoutType = NeupLayoutType.PHONE) {
        NeupMenuScaffold(
            isMenuVisible = true,
            selectedMenu = MenuItem.FEED,
            hasNewReaction = true,
            isLoginVisible = true,
            onMenuClick = {},
            onLoginClick = {},
            snackbarHostState = snackbarHostState,
            onLogoClick = {}
        ) {
            Text(text = "본문")
        }
    }
}