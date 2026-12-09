package org.umn.multimedianusantaraclinic.ui.screen.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import org.umn.multimedianusantaraclinic.Graph
import org.umn.multimedianusantaraclinic.Screen
import org.umn.multimedianusantaraclinic.ui.screen.auth.AccountSetupRoute
import org.umn.multimedianusantaraclinic.ui.screen.auth.SignInRoute
import org.umn.multimedianusantaraclinic.ui.screen.auth.SignUpRoute

fun NavGraphBuilder.authNavigationGraph(navController: NavHostController) {
    navigation(
        route = Graph.Auth.route,
        startDestination = Screen.SignIn.route
    ) {
        composable(route = Screen.SignIn.route) {
            SignInRoute(
                onNavigateHome = {
                    navController.navigate(Graph.Home.route) {
                        popUpTo(Graph.Auth.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateSignUp = {
                    navController.navigate(Screen.SignUp.route) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(route = Screen.SignUp.route) {
            SignUpRoute(
                onNavigateToCompleteProfile = { email ->
                    navController.navigate(Screen.AccountSetup.createRoute(email)) {
                        popUpTo(Screen.SignIn.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBackToSignInClick = { navController.popBackStack() },
            )
        }

        composable(
            route = Screen.AccountSetup.route,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email").orEmpty()
            AccountSetupRoute(
                email = email,
                onSetupComplete = {
                    navController.navigate(Graph.Home.route) {
                        popUpTo(Graph.Auth.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBackToSignIn = {
                    navController.navigate(Graph.Auth.route) {
                        popUpTo(Graph.Auth.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}