package org.umn.multimedianusantaraclinic.ui.screen.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import org.umn.multimedianusantaraclinic.Graph
import org.umn.multimedianusantaraclinic.Screen
import org.umn.multimedianusantaraclinic.ui.screen.auth.IntroductionScreen
import org.umn.multimedianusantaraclinic.ui.screen.auth.SignInRoute
import org.umn.multimedianusantaraclinic.ui.screen.auth.SignUpScreen
import org.umn.multimedianusantaraclinic.ui.screen.auth.LoginScreen
import org.umn.multimedianusantaraclinic.ui.screen.auth.SignUpScreen

fun NavGraphBuilder.authNavigationGraph(navController: NavHostController) {
    navigation(
        route = Graph.Auth.route,
        startDestination = Screen.SignIn.route
    ) {
        composable(route = Screen.SignIn.route) {
            SignInRoute(
                onNavigateHome = {
                    navController.navigate(Graph.Home.route) {
                        popUpTo(Screen.SignIn.route) { inclusive = true }
                    }
                },
                onNavigateSignUp = {
                    navController.navigate(Screen.SignUp.route)
                },
            )
        }

        composable(route = Screen.SignUp.route) {
            SignUpScreen(
                onSignUpSuccess = { navController.popBackStack() },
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