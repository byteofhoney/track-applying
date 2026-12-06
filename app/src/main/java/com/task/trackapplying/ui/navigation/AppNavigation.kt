package com.task.trackapplying.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.task.trackapplying.ui.components.BackTopBar
import com.task.trackapplying.ui.components.MenuTopBar
import kotlinx.coroutines.launch

/** The root of the app UI: the drawer wrapped around the navigation graph. */
@Composable
fun AppRoot() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // The screen currently showing, so the drawer can highlight its item.
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    ModalNavigationDrawer(
        drawerState = drawerState,
        // Swiping open is only allowed on drawer screens, not on forms or detail.
        gesturesEnabled = currentRoute in TopLevelRoutes,
        drawerContent = {
            AppDrawerContent(
                selectedRoute = currentRoute,
                onItemClick = { route ->
                    scope.launch { drawerState.close() }
                    navigateToTopLevel(navController, route)
                }
            )
        }
    ) {
        AppNavHost(
            navController = navController,
            openDrawer = { scope.launch { drawerState.open() } }
        )
    }
}

/**
 * Drawer navigation rule: Home is always the bottom of the stack, so pressing back
 * from Documents, Statistics or Settings returns to Home
 */
private fun navigateToTopLevel(navController: NavHostController, route: String) {
    if (route == Routes.HOME) {
        navController.popBackStack(Routes.HOME, inclusive = false)
    } else {
        navController.navigate(route) {
            popUpTo(Routes.HOME)       // remove anything above Home first
            launchSingleTop = true     // tapping the same item twice does nothing
        }
    }
}

@Composable
private fun AppNavHost(navController: NavHostController, openDrawer: () -> Unit) {
    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            PlaceholderScreen(
                title = "Home (application list)",
                topBar = {
                    MenuTopBar(title = "TrackApplying", onMenuClick = openDrawer, actions = {
                        IconButton(onClick = { navController.navigate(Routes.SEARCH) }) {
                            Icon(Icons.Outlined.Search, contentDescription = "Search")
                        }
                    })
                },
                navigationButtons = listOf(
                    "Add application (+ button)" to { navController.navigate(Routes.edit()) },
                    "Open an application card" to { navController.navigate(Routes.detail(1)) }
                )
            )
        }

        composable(Routes.SEARCH) {
            PlaceholderScreen(
                title = "Search and filter",
                topBar = { BackTopBar(title = "Search", onBackClick = { navController.popBackStack() }) },
                navigationButtons = listOf(
                    "Open a result card" to { navController.navigate(Routes.detail(1)) }
                )
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_APPLICATION_ID) { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong(Routes.ARG_APPLICATION_ID) ?: Routes.NO_ID
            PlaceholderScreen(
                title = "Application detail (id $id)",
                topBar = { BackTopBar(title = "Application", onBackClick = { navController.popBackStack() }) },
                navigationButtons = listOf(
                    "Edit" to { navController.navigate(Routes.edit(id)) },
                    "Delete (confirm dialog comes later)" to {
                        navController.popBackStack(Routes.HOME, inclusive = false)
                    }
                )
            )
        }

        composable(
            route = Routes.EDIT,
            arguments = listOf(
                navArgument(Routes.ARG_APPLICATION_ID) {
                    type = NavType.LongType
                    defaultValue = Routes.NO_ID // no id passed means "add new"
                }
            )
        ) { entry ->
            val id = entry.arguments?.getLong(Routes.ARG_APPLICATION_ID) ?: Routes.NO_ID
            val isNew = id == Routes.NO_ID
            PlaceholderScreen(
                title = if (isNew) "Add application" else "Edit application (id $id)",
                topBar = {
                    BackTopBar(
                        title = if (isNew) "Add application" else "Edit application",
                        onBackClick = { navController.popBackStack() }
                    )
                },
                navigationButtons = listOf(
                    "Save" to { navController.popBackStack(Routes.HOME, inclusive = false) }
                )
            )
        }

        composable(Routes.CV_VERSIONS) {
            PlaceholderScreen(
                title = "CV versions",
                topBar = { MenuTopBar(title = "My CV versions", onMenuClick = openDrawer) }
            )
        }

        composable(Routes.STATISTICS) {
            PlaceholderScreen(
                title = "Statistics",
                topBar = { MenuTopBar(title = "Statistics", onMenuClick = openDrawer) }
            )
        }

        composable(Routes.SETTINGS) {
            PlaceholderScreen(
                title = "Settings",
                topBar = { MenuTopBar(title = "Settings", onMenuClick = openDrawer) }
            )
        }
    }
}