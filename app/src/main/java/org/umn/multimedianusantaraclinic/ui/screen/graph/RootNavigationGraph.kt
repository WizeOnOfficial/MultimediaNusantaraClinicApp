package org.umn.multimedianusantaraclinic.ui.screen.graph

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import org.umn.multimedianusantaraclinic.Graph
import org.umn.multimedianusantaraclinic.Screen
import org.umn.multimedianusantaraclinic.ui.screen.HomeScreen
import org.umn.multimedianusantaraclinic.ui.screen.auth.IntroductionScreen

@Composable
fun RootNavigationGraph(navController: NavHostController, startDestination: String, onCompleteIntroduction: () -> Unit) {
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