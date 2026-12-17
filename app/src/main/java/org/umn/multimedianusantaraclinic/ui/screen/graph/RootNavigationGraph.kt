package org.umn.multimedianusantaraclinic.ui.screen.graph

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import org.umn.multimedianusantaraclinic.Graph
import org.umn.multimedianusantaraclinic.Screen
import org.umn.multimedianusantaraclinic.ui.screen.HomeScreen
import org.umn.multimedianusantaraclinic.ui.screen.auth.IntroductionScreen

@Composable
fun RootNavigationGraph(
    navController: NavHostController,
    pendingActivityId: String? = null,
    onConsumePendingActivityId: () -> Unit = {},
    startDestination: String,
    accountSetupEmail: String? = null,
    isSessionInvalidated: Boolean,
    onCompleteIntroduction: () -> Unit
) {
    LaunchedEffect(isSessionInvalidated) {
        val isInHomeGraph = navController.currentDestination
            ?.hierarchy
            ?.any { it.route == Graph.Home.route } == true

        if (isSessionInvalidated && isInHomeGraph) {
            navController.navigate(Graph.Auth.route) {
                popUpTo(Graph.Home.route) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(accountSetupEmail) {
        if (!accountSetupEmail.isNullOrBlank()) {
            navController.navigate(Screen.AccountSetup.createRoute(accountSetupEmail)) {
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        route = Graph.Root.route
    ) {
        composable(route = Screen.Introduction.route) {
            IntroductionScreen(
                onFinished = {
                    onCompleteIntroduction()
                    navController.navigate(Screen.SignIn.route) {
                        popUpTo(Screen.Introduction.route) { inclusive = true }
                    }
                }
            )
        }
        authNavigationGraph(navController = navController)
        composable(route = Graph.Home.route) {
            HomeScreen(
                pendingActivityId = pendingActivityId,
                onConsumePendingActivityId = onConsumePendingActivityId,
                onLogout = {
                    navController.navigate(Graph.Auth.route) {
                        popUpTo(Graph.Home.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}