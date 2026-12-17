package org.umn.multimedianusantaraclinic.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.umn.multimedianusantaraclinic.Screen
import org.umn.multimedianusantaraclinic.ui.component.BottomNavbar
import org.umn.multimedianusantaraclinic.ui.screen.graph.HomeNavigationGraph
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme

@Composable
fun HomeScreen(
    pendingActivityId: String? = null,
    onConsumePendingActivityId: () -> Unit = {},
    navController: NavHostController = rememberNavController(),
    onLogout: () -> Unit = {}
) {
    Scaffold(
        bottomBar = {
            BottomNavbar(
                navController = navController,
                modifier = Modifier.navigationBarsPadding()
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HomeNavigationGraph(
                navController = navController,
                onLogoutToAuth = onLogout
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    MultimediaNusantaraClinicTheme {
        HomeScreen(
            onLogout = {}
        )
    }
}