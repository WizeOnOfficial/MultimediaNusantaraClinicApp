package org.umn.multimedianusantaraclinic.ui.screen.graph

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import org.umn.multimedianusantaraclinic.Graph
import org.umn.multimedianusantaraclinic.Screen
import org.umn.multimedianusantaraclinic.data.defaultActivityDetail
import org.umn.multimedianusantaraclinic.data.mockActivityDetailMap
import org.umn.multimedianusantaraclinic.ui.screen.DashboardScreen
import org.umn.multimedianusantaraclinic.ui.screen.HotlineScreen
import org.umn.multimedianusantaraclinic.ui.screen.ProfileScreen
import org.umn.multimedianusantaraclinic.ui.screen.SettingsScreen
import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityDetailsScreen
import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityListScreen
import org.umn.multimedianusantaraclinic.ui.screen.medicine.MedicineCatalogScreen
import org.umn.multimedianusantaraclinic.ui.screen.medicine.MedicineDetailScreen
import org.umn.multimedianusantaraclinic.ui.screen.medicine.ShoppingCartScreen
import org.umn.multimedianusantaraclinic.ui.screen.services.LeaveOfAbsenceScreen
import org.umn.multimedianusantaraclinic.ui.screen.services.MedicalAppointmentScreen
import org.umn.multimedianusantaraclinic.ui.screen.services.MedicalServiceRequestScreen
import org.umn.multimedianusantaraclinic.ui.screen.services.MedicToolCatalogScreen
import org.umn.multimedianusantaraclinic.ui.screen.services.MedicToolCheckoutScreen
import org.umn.multimedianusantaraclinic.ui.screen.services.ReportMisconductScreen
import org.umn.multimedianusantaraclinic.ui.screen.services.WheelchairAssistanceScreen

@Composable
fun HomeNavigationGraph(
    navController: NavHostController
) {
    NavHost (
        navController = navController,
        route = Graph.Home.route,
        startDestination = Screen.Home.route
    ) {
        composable(route = Screen.Home.route) {
            DashboardScreen(
                onNavigateToRoute = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = Screen.ActivityList.route) {
            ActivityListScreen(
                onItemClick = { activityId ->
                    navController.navigate(Screen.ActivityDetail.createRoute(activityId))
                }
            )
        }

        composable(
            route = Screen.ActivityDetail.route,
            arguments = listOf(navArgument("activityId") { type = NavType.StringType })
        ) { backStackEntry ->
            val activityId = backStackEntry.arguments?.getString("activityId") ?: ""
            val detailData = mockActivityDetailMap[activityId] ?: defaultActivityDetail

            ActivityDetailsScreen(
                data = detailData,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = Screen.Hotline.route) {
            HotlineScreen()
        }

        composable(route = Screen.MedicineCatalog.route) {
            MedicineCatalogScreen(
                navController = navController,
                onItemClick = { medicineId ->
                    navController.navigate(Screen.MedicineDetail.createRoute(medicineId))
                },
                onCartClick = {
                    navController.navigate(Screen.ShoppingCart.route)
                }
            )
        }

        composable(
            route = Screen.MedicineDetail.route,
            arguments = listOf(navArgument("medicineId") { type = NavType.StringType })
        ) { backStackEntry ->
            val medicineId = backStackEntry.arguments?.getString("medicineId") ?: "med_1"
            MedicineDetailScreen(
                medicineId = medicineId,
                navController = navController,
                onBackClick = { navController.popBackStack() },
                onCartClick = { navController.navigate(Screen.ShoppingCart.route) }
            )
        }

        composable(route = Screen.ShoppingCart.route) {
            ShoppingCartScreen(
                navController = navController,
                onBackClick = { navController.popBackStack() },
                onAddItemsClick = { navController.popBackStack() },
                onRequestOrder = {
                    navController.popBackStack()
                    navController.navigate(Screen.ActivityList.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                    }
                }
            )
        }

        composable(route = Screen.WheelchairAssistance.route) {
            WheelchairAssistanceScreen(
                onBackClick = { navController.popBackStack() },
                onSubmitSuccess = {
                    navController.popBackStack()
                    navController.navigate(Screen.ActivityList.route)
                }
            )
        }

        composable(route = Screen.ReportMisconduct.route) {
            ReportMisconductScreen(
                onBackClick = { navController.popBackStack() },
                onSubmitSuccess = {
                    navController.popBackStack()
                    navController.navigate(Screen.ActivityList.route)
                }
            )
        }

        composable(route = Screen.LeaveOfAbsence.route) {
            LeaveOfAbsenceScreen(
                onBackClick = { navController.popBackStack() },
                onSubmitSuccess = {
                    navController.popBackStack()
                    navController.navigate(Screen.ActivityList.route)
                }
            )
        }

        composable(route = Screen.MedicalAppointment.route) {
            MedicalAppointmentScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = Screen.MedicToolCatalog.route) {
            MedicToolCatalogScreen(
                onBackClick = { navController.popBackStack() },
                onItemClick = { toolId ->
                    navController.navigate(Screen.MedicToolCheckout.createRoute(toolId))
                }
            )
        }

        composable(
            route = Screen.MedicToolCheckout.route,
            arguments = listOf(navArgument("toolId") { type = NavType.StringType })
        ) { backStackEntry ->
            val toolId = backStackEntry.arguments?.getString("toolId") ?: "tool_1"
            MedicToolCheckoutScreen(
                toolId = toolId,
                onBackClick = { navController.popBackStack() },
                onSuccess = {
                    navController.popBackStack()
                    navController.popBackStack()
                    navController.navigate(Screen.ActivityList.route)
                }
            )
        }

        composable(route = Screen.MedicalServiceRequest.route) {
            MedicalServiceRequestScreen(
                onBackClick = { navController.popBackStack() },
                onSubmitSuccess = {
                    navController.popBackStack()
                    navController.navigate(Screen.ActivityList.route)
                }
            )
        }

        composable(route = Screen.Profile.route) {
            ProfileScreen()
        }

        composable(route = Screen.Settings.route) {
            SettingsScreen(
                onLogout = {
                    navController.navigate(Graph.Auth.route) {
                        popUpTo(Graph.Home.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
