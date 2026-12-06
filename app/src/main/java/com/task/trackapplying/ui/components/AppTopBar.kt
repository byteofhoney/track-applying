package com.task.trackapplying.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import com.task.trackapplying.ui.theme.Navy
import com.task.trackapplying.ui.theme.White

/**
 * The navy top bar shared by every screen.
 * The bar stays navy in both light and dark theme
 * Most screens use [MenuTopBar] or [BackTopBar] instead of calling this directly.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    navigationIcon: ImageVector,
    navigationDescription: String,
    onNavigationClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis // long titles never overflow small screens
            )
        },
        navigationIcon = {
            // IconButton is 48 x 48 dp
            IconButton(onClick = onNavigationClick) {
                Icon(navigationIcon, contentDescription = navigationDescription)
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Navy,
            titleContentColor = White,
            navigationIconContentColor = White,
            actionIconContentColor = White
        ),
        modifier = modifier
    )
}

/** Top bar with a hamburger icon, for the main screens reached from the drawer. */
@Composable
fun MenuTopBar(
    title: String,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) = AppTopBar(title, Icons.Outlined.Menu, "Open menu", onMenuClick, modifier, actions)

/** Top bar with a back arrow, for inner screens such as Add application and Detail. */
@Composable
fun BackTopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) = AppTopBar(title, Icons.AutoMirrored.Outlined.ArrowBack, "Go back", onBackClick, modifier, actions)