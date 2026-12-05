package org.umn.multimedianusantaraclinic.ui.screen.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import org.umn.multimedianusantaraclinic.Graph
import org.umn.multimedianusantaraclinic.Screen
import org.umn.multimedianusantaraclinic.ui.screen.auth.AccountSetupScreen
import org.umn.multimedianusantaraclinic.ui.screen.auth.IntroductionScreen
import org.umn.multimedianusantaraclinic.ui.screen.auth.LoginScreen
import org.umn.multimedianusantaraclinic.ui.screen.auth.SignUpScreen

fun NavGraphBuilder.authNavigationGraph(navController: NavHostController) {
    navigation(
        route = Graph.Auth.route,
        startDestination = Screen.Introduction.route
    ) {
        composable(route = Screen.Introduction.route) {
            IntroductionScreen(
                onFinished = {
                    navController.navigate(Screen.SignIn.route) {
                        popUpTo(Screen.Introduction.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.SignIn.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Graph.Home.route) {
                        popUpTo(Screen.SignIn.route) { inclusive = true }
                    }
                },
                onSignUpClick = {
                    navController.navigate(Screen.SignUp.route) {
                        popUpTo(Screen.SignIn.route) { inclusive = false }
                    }
                }
            )
        }

        composable(route = Screen.SignUp.route) {
            SignUpScreen(
                onSignUpSuccess = { email -> navController.navigate(Screen.AccountSetup.createRoute(email)) },
                onBackToSignInClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AccountSetup.route,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: "admin@gmail.com"
            AccountSetupScreen(
                email = email,
                onSetupComplete = {
                    navController.navigate(Graph.Home.route) {
                        popUpTo(Graph.Auth.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
