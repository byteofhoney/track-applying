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
import com.task.trackapplying.ui.home.HomeScreen
import com.task.trackapplying.ui.edit.EditApplicationScreen
import com.task.trackapplying.ui.detail.DetailScreen
import com.task.trackapplying.ui.search.SearchScreen
import com.task.trackapplying.ui.cv.CvVersionsScreen
import com.task.trackapplying.ui.stats.StatisticsScreen
import com.task.trackapplying.ui.settings.SettingsScreen
import androidx.compose.runtime.LaunchedEffect
/** The root of the app UI: the drawer wrapped around the navigation graph. */
@Composable
fun AppRoot(
    openApplicationId: Long? = null,
    onOpenApplicationHandled: () -> Unit = {}
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // The screen currently showing, so the drawer can highlight its item.
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route


    // A tapped reminder notification asks to open that application's Detail screen
    LaunchedEffect(openApplicationId) {
        if (openApplicationId != null) {
            drawerState.close()
            navController.navigate(Routes.detail(openApplicationId))
            onOpenApplicationHandled() // clear it so a rotation does not open it again
        }
    }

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

        composable(Routes.HOME)
        {
            HomeScreen(
                onMenuClick = openDrawer,
                onSearchClick = { navController.navigate(Routes.SEARCH) },
                onAddClick = { navController.navigate(Routes.edit()) },
                onApplicationClick = { id -> navController.navigate(Routes.detail(id)) }
            )
        }

        composable(Routes.SEARCH) {
            SearchScreen(
                onBackClick = { navController.popBackStack() },
                onApplicationClick = { id -> navController.navigate(Routes.detail(id)) }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_APPLICATION_ID) { type = NavType.LongType })
        ) {
            DetailScreen(
                onBackClick = { navController.popBackStack() },
                onEditClick = { id -> navController.navigate(Routes.edit(id)) },
                // After a confirmed delete, go to Home, as in the flow diagram.
                onDeleted = { navController.popBackStack(Routes.HOME, inclusive = false) }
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
            val applicationId = entry.arguments?.getLong(Routes.ARG_APPLICATION_ID) ?: Routes.NO_ID

            EditApplicationScreen(
                onBackClick = { navController.popBackStack() },
                // Save goes back to Home, as in the flow diagram.
                onSaved = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        composable(Routes.CV_VERSIONS) {
            CvVersionsScreen(onMenuClick = openDrawer)
        }

        composable(Routes.STATISTICS) {
            StatisticsScreen(onMenuClick = openDrawer)
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(onMenuClick = openDrawer)
        }
    }
}