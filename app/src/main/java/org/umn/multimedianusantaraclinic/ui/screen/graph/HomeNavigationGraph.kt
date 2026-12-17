package org.umn.multimedianusantaraclinic.ui.screen.graph

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import org.umn.multimedianusantaraclinic.Graph
import org.umn.multimedianusantaraclinic.Screen
import org.umn.multimedianusantaraclinic.data.getHighlightById
import org.umn.multimedianusantaraclinic.ui.screen.ActivityDetailsRoute
import org.umn.multimedianusantaraclinic.ui.screen.DashboardRoute
import org.umn.multimedianusantaraclinic.ui.screen.HighlightDetailScreen
import org.umn.multimedianusantaraclinic.ui.screen.HotlineRoute
import org.umn.multimedianusantaraclinic.ui.screen.HotlineScreen
import org.umn.multimedianusantaraclinic.ui.screen.ProfileRoute
import org.umn.multimedianusantaraclinic.ui.screen.ProfileScreen
import org.umn.multimedianusantaraclinic.ui.screen.SettingsRoute
import org.umn.multimedianusantaraclinic.ui.screen.SettingsScreen
import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityListRoute
import org.umn.multimedianusantaraclinic.ui.screen.admin.AccountDetailRoute
import org.umn.multimedianusantaraclinic.ui.screen.admin.AccountManagementRoute

@Composable
fun HomeNavigationGraph(
    pendingActivityId: String? = null,
    onConsumePendingActivityId: () -> Unit = {},
    navController: NavHostController,
    onLogoutToAuth: () -> Unit = {}
) {
    LaunchedEffect(pendingActivityId) {
        val targetId = pendingActivityId ?: return@LaunchedEffect
        navController.navigate(Screen.ActivityDetail.createRoute(targetId)) {
            launchSingleTop = true
        }
        onConsumePendingActivityId()
    }

    NavHost(
        navController = navController,
        route = Graph.Home.route,
        startDestination = Screen.Dashboard.route
    ) {
        composable(route = Screen.Dashboard.route) {
            DashboardRoute(
                onNavigateToRoute = { targetRoute ->
                    navController.navigate(targetRoute) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        servicesNavigationGraph(navController = navController)

        composable(route = Screen.ActivityList.route) {
            ActivityListRoute(
                onItemClick = { activityId ->
                    navController.navigate(Screen.ActivityDetail.createRoute(activityId))
                }
            )
        }

        composable(
            route = Screen.ActivityDetail.route,
            arguments = listOf(navArgument("activityId") { type = NavType.StringType })
        ) {
            ActivityDetailsRoute(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.HighlightDetail.route,
            arguments = listOf(navArgument("highlightId") { type = NavType.StringType })
        ) { backStackEntry ->
            val highlightId = backStackEntry.arguments?.getString("highlightId")
            val highlightItem = getHighlightById(highlightId)

            HighlightDetailScreen(
                item = highlightItem,
                onBackClick = { navController.popBackStack() },
                onContactClinicClick = {
                    navController.navigate(Screen.Hotline.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(route = Screen.Hotline.route) {
            HotlineRoute()
        }

        composable(Screen.Profile.route) {
            ProfileRoute(
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsRoute(
                onLogout = {
                    onLogoutToAuth()
                }
            )
        }

        composable(route = Screen.AccountManagement.route) {
            AccountManagementRoute(
                onBackClick = { navController.popBackStack() },
                onAccountClick = { userId ->
                    navController.navigate(Screen.AccountDetail.createRoute(userId))
                }
            )
        }

        composable(
            route = Screen.AccountDetail.route,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) {
            AccountDetailRoute(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
