package org.umn.multimedianusantaraclinic.ui.screen.graph

import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import org.umn.multimedianusantaraclinic.Graph
import org.umn.multimedianusantaraclinic.Screen
import org.umn.multimedianusantaraclinic.ui.screen.medicine.MedicineCatalogRoute
import org.umn.multimedianusantaraclinic.ui.screen.medicine.MedicineDetailRoute
import org.umn.multimedianusantaraclinic.ui.screen.medicine.MedicineViewModel
import org.umn.multimedianusantaraclinic.ui.screen.medicine.ShoppingCartRoute
import org.umn.multimedianusantaraclinic.ui.screen.services.LeaveOfAbsenceRoute
import org.umn.multimedianusantaraclinic.ui.screen.services.MedicToolCatalogRoute
import org.umn.multimedianusantaraclinic.ui.screen.services.MedicToolCheckoutRoute
import org.umn.multimedianusantaraclinic.ui.screen.services.MedicalAppointmentRoute
import org.umn.multimedianusantaraclinic.ui.screen.services.MedicalServiceRequestRoute
import org.umn.multimedianusantaraclinic.ui.screen.services.ReportMisconductRoute
import org.umn.multimedianusantaraclinic.ui.screen.services.WheelchairAssistanceRoute

fun NavGraphBuilder.servicesNavigationGraph(
    navController: NavHostController
) {
    navigation(
        route = Graph.Services.route,
        startDestination = Screen.LeaveOfAbsence.route
    ) {
        composable(route = Screen.LeaveOfAbsence.route) {
            LeaveOfAbsenceRoute(
                onBackClick = { navController.popBackStack() },
                onSubmitSuccess = { navController.popBackStack() }
            )
        }
        composable(route = Screen.MedicalAppointment.route) {
            MedicalAppointmentRoute(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(route = Screen.MedicalServiceRequest.route) {
            MedicalServiceRequestRoute(
                onBackClick = { navController.popBackStack() },
                onSubmitSuccess = { navController.popBackStack() }
            )
        }
        composable(route = Screen.ReportMisconduct.route) {
            ReportMisconductRoute(
                onBackClick = { navController.popBackStack() },
                onSubmitSuccess = { navController.popBackStack() }
            )
        }
        composable(route = Screen.WheelchairAssistance.route) {
            WheelchairAssistanceRoute(
                onBackClick = { navController.popBackStack() },
                onSubmitSuccess = { navController.popBackStack() }
            )
        }
        composable(route = Screen.MedicToolCatalog.route) {
            MedicToolCatalogRoute(
                onBackClick = { navController.popBackStack() },
                onItemClick = { toolId ->
                    navController.navigate(Screen.MedicToolCheckout.createRoute(toolId))
                }
            )
        }
        composable(
            route = Screen.MedicToolCheckout.route,
            arguments = listOf(navArgument("toolId") { type = NavType.IntType })
        ) {
            MedicToolCheckoutRoute(
                onBackClick = { navController.popBackStack() },
                onSuccess = {
                    navController.navigate(Screen.ActivityList.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        navigation(
            startDestination = Screen.MedicineCatalog.route,
            route = Graph.Medicine.route
        ) {
            composable(route = Screen.MedicineCatalog.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Graph.Medicine.route)
                }
                val sharedVm: MedicineViewModel = hiltViewModel(parentEntry)

                MedicineCatalogRoute(
                    viewModel = sharedVm,
                    onItemClick = { medicineId ->
                        navController.navigate(Screen.MedicineDetails.createRoute(medicineId))
                    },
                    onCartClick = {
                        navController.navigate(Screen.ShoppingCart.route)
                    }
                )
            }

            composable(
                route = Screen.MedicineDetails.route,
                arguments = listOf(navArgument("medicineId") { type = NavType.IntType })
            ) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Graph.Medicine.route)
                }
                val sharedVm: MedicineViewModel = hiltViewModel(parentEntry)
                val medicineId = backStackEntry.arguments?.getInt("medicineId") ?: -1

                MedicineDetailRoute(
                    medicineId = medicineId,
                    viewModel = sharedVm,
                    onBackClick = { navController.popBackStack() },
                    onCartClick = { navController.navigate(Screen.ShoppingCart.route) }
                )
            }

            composable(route = Screen.ShoppingCart.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Graph.Medicine.route)
                }
                val sharedVm: MedicineViewModel = hiltViewModel(parentEntry)

                ShoppingCartRoute(
                    viewModel = sharedVm,
                    onBackClick = { navController.popBackStack() },
                    onAddItemsClick = {
                        navController.popBackStack(
                            route = Screen.MedicineCatalog.route,
                            inclusive = false
                        )
                    },
                    onOrderSuccess = {
                        navController.navigate(Screen.ActivityList.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}