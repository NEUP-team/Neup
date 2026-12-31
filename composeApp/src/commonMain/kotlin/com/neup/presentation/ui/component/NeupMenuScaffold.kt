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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neup.presentation.navigation.MenuItem
import com.neup.presentation.ui.theme.NeupLayoutType
import com.neup.presentation.ui.theme.NeupTheme
import com.neup.resources.Res
import com.neup.resources.app_name
import com.neup.resources.ic_menu_feed
import com.neup.resources.ic_menu_feed_filled
import com.neup.resources.ic_menu_my_page
import com.neup.resources.ic_menu_my_page_filled
import com.neup.resources.ic_menu_post_write
import com.neup.resources.ic_menu_reaction
import com.neup.resources.ic_menu_reaction_filled
import com.neup.resources.ic_menu_search
import com.neup.resources.ic_menu_search_filled
import com.neup.resources.login_title
import com.neup.resources.menu_feed
import com.neup.resources.menu_my_page
import com.neup.resources.menu_post_write
import com.neup.resources.menu_reaction
import com.neup.resources.menu_search
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private object NeupMenuScaffoldDimens {
    val topBarHorizontalPadding = 24.dp
    val topBarVerticalPadding = 12.dp
    val topBarSpacing = 8.dp
    val topBarItemMinHeight = 44.dp
    val profileHorizontalPadding = 8.dp
    val profileSpacing = 8.dp
    val profileNicknameMaxWidth = 160.dp
    val phoneTopBarMinHeight = 56.dp
    val phoneTopBarHorizontalPadding = 16.dp
    val phoneTopBarSpacing = 8.dp
    val bottomBarMinHeight = 60.dp
    val menuIconSize = 26.dp
    val dividerThickness = 1.dp
}

private val topBarIconMenus = listOf(MenuItem.SEARCH, MenuItem.REACTION)

private val bottomBarMenus = listOf(MenuItem.FEED, MenuItem.POST_WRITE, MenuItem.MY_PAGE)

@Composable
fun NeupMenuScaffold(
    isMenuVisible: Boolean,
    selectedMenu: MenuItem?,
    hasNewReaction: Boolean,
    isLoginVisible: Boolean,
    nickname: String?,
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
                nickname = nickname,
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
                NeupPartialOverlay {
                    NeupSnackbar(message = snackbarData.visuals.message)
                }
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
    nickname: String?,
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

            Spacer(modifier = Modifier.weight(1f))
            if (isMenuVisible) {
                topBarIconMenus.forEach { item ->
                    NeupMenuIconItem(
                        selected = selectedMenu == item,
                        onClick = { onMenuClick(item) },
                        item = item,
                        modifier = Modifier.size(NeupMenuScaffoldDimens.topBarItemMinHeight),
                        hasBadge = item == MenuItem.REACTION && hasNewReaction
                    )
                }

                nickname?.let {
                    NeupMenuProfileItem(
                        selected = selectedMenu == MenuItem.MY_PAGE,
                        onClick = { onMenuClick(MenuItem.MY_PAGE) },
                        nickname = it
                    )
                }

                if (isLoginVisible) {
                    NeupButton(
                        text = stringResource(Res.string.login_title),
                        onClick = onLoginClick,
                        color = NeupButtonColor.SECONDARY
                    )
                }

                NeupButton(
                    text = stringResource(MenuItem.POST_WRITE.labelRes()),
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
                    topBarIconMenus.forEach { item ->
                        NeupMenuIconItem(
                            selected = selectedMenu == item,
                            onClick = { onMenuClick(item) },
                            item = item,
                            modifier = Modifier.size(NeupMenuScaffoldDimens.topBarItemMinHeight),
                            hasBadge = item == MenuItem.REACTION && hasNewReaction
                        )
                    }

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
            color = NeupTheme.colors.primaryDefault,
            style = NeupTheme.typography.headingMdExtraBold
        )
    }
}

@Composable
private fun NeupMenuBottomBar(
    selectedMenu: MenuItem?,
    onMenuClick: (MenuItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            thickness = NeupMenuScaffoldDimens.dividerThickness,
            color = NeupTheme.colors.borderDefault
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            bottomBarMenus.forEach { item ->
                NeupMenuIconItem(
                    selected = selectedMenu == item,
                    onClick = { onMenuClick(item) },
                    item = item,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = NeupMenuScaffoldDimens.bottomBarMinHeight)
                )
            }
        }
    }
}

@Composable
private fun NeupMenuIconItem(
    selected: Boolean,
    onClick: () -> Unit,
    item: MenuItem,
    modifier: Modifier = Modifier,
    hasBadge: Boolean = false
) {
    Box(
        modifier = modifier.selectable(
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
                if (hasBadge) {
                    Badge(containerColor = NeupTheme.colors.primaryDefault)
                }
            }
        ) {
            Icon(
                painter = painterResource(
                    if (selected) item.selectedIconRes() else item.iconRes()
                ),
                contentDescription = stringResource(item.labelRes()),
                modifier = Modifier.size(NeupMenuScaffoldDimens.menuIconSize),
                tint = if (selected) {
                    NeupTheme.colors.primaryDefault
                } else {
                    NeupTheme.colors.textDefault
                }
            )
        }
    }
}

@Composable
private fun NeupMenuProfileItem(
    selected: Boolean,
    onClick: () -> Unit,
    nickname: String,
    modifier: Modifier = Modifier
) {
    val myPageText = stringResource(MenuItem.MY_PAGE.labelRes())

    Row(
        modifier = modifier
            .heightIn(min = NeupMenuScaffoldDimens.topBarItemMinHeight)
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics { contentDescription = myPageText }
            .padding(horizontal = NeupMenuScaffoldDimens.profileHorizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(NeupMenuScaffoldDimens.profileSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NeupAvatar(
            nickname = nickname,
            size = NeupAvatarSize.SMALL
        )

        Text(
            text = nickname,
            modifier = Modifier.widthIn(max = NeupMenuScaffoldDimens.profileNicknameMaxWidth),
            color = if (selected) {
                NeupTheme.colors.primaryDefault
            } else {
                NeupTheme.colors.textDefault
            },
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            style = NeupTheme.typography.bodyMdBold
        )
    }
}

private fun MenuItem.labelRes(): StringResource = when (this) {
    MenuItem.FEED -> Res.string.menu_feed
    MenuItem.SEARCH -> Res.string.menu_search
    MenuItem.MY_PAGE -> Res.string.menu_my_page
    MenuItem.POST_WRITE -> Res.string.menu_post_write
    MenuItem.REACTION -> Res.string.menu_reaction
}

private fun MenuItem.iconRes(): DrawableResource = when (this) {
    MenuItem.FEED -> Res.drawable.ic_menu_feed
    MenuItem.SEARCH -> Res.drawable.ic_menu_search
    MenuItem.MY_PAGE -> Res.drawable.ic_menu_my_page
    MenuItem.POST_WRITE -> Res.drawable.ic_menu_post_write
    MenuItem.REACTION -> Res.drawable.ic_menu_reaction
}

private fun MenuItem.selectedIconRes(): DrawableResource = when (this) {
    MenuItem.FEED -> Res.drawable.ic_menu_feed_filled
    MenuItem.SEARCH -> Res.drawable.ic_menu_search_filled
    MenuItem.MY_PAGE -> Res.drawable.ic_menu_my_page_filled
    MenuItem.POST_WRITE -> Res.drawable.ic_menu_post_write
    MenuItem.REACTION -> Res.drawable.ic_menu_reaction_filled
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
            nickname = null,
            onMenuClick = {},
            onLoginClick = {},
            snackbarHostState = snackbarHostState,
            onLogoClick = {}
        ) {
            Text(text = "본문")
        }
    }
}

@Preview(name = "웹사이트, 로그인함")
@Composable
private fun NeupMenuScaffoldLoggedInPreview() {
    val snackbarHostState = remember { SnackbarHostState() }

    NeupTheme {
        NeupMenuScaffold(
            isMenuVisible = true,
            selectedMenu = MenuItem.MY_PAGE,
            hasNewReaction = false,
            isLoginVisible = false,
            nickname = "뜨개구리",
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
            nickname = null,
            onMenuClick = {},
            onLoginClick = {},
            snackbarHostState = snackbarHostState,
            onLogoClick = {}
        ) {
            Text(text = "본문")
        }
    }
}