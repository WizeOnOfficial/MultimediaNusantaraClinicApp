package org.umn.multimedianusantaraclinic.ui.component

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import org.umn.multimedianusantaraclinic.R
import org.umn.multimedianusantaraclinic.Screen
import org.umn.multimedianusantaraclinic.ui.theme.Black
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme
import org.umn.multimedianusantaraclinic.ui.theme.White

sealed class BottomNavItem(
    val route: String?,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem(Screen.Home.route, "Home", Icons.Default.Home)
    object Activity : BottomNavItem(Screen.ActivityList.route, "Activity", Icons.Default.DateRange)
    object Hotline : BottomNavItem(Screen.Hotline.route, "Hotline", Icons.Default.Phone)
    object Profile : BottomNavItem(Screen.Profile.route, "Profile", Icons.Default.Person)
    object Settings : BottomNavItem(Screen.Settings.route, "Settings", Icons.Default.Settings)
}

// Native Feature - Opens the phone app on user's phone. Not yet apply - UNUSED
//fun triggerEmergencyCall(context: Context, phoneNumber: String = "112") {
//    val intent = Intent(Intent.ACTION_DIAL).apply {
//        data = Uri.parse("tel:$phoneNumber")
//    }
//    context.startActivity(intent)
//}

@Composable
fun BottomNavbar(navController: NavHostController, modifier: Modifier) {
    val screens = listOf(
        BottomNavItem.Home,
        BottomNavItem.Activity,
        BottomNavItem.Profile,
        BottomNavItem.Settings,
        BottomNavItem.Hotline
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination

    val screensWithBottomNavbar = screens.any { it.route == currentRoute?.route }
    if(screensWithBottomNavbar) {
        CustomBottomNavbar(navController, currentRoute, modifier)
    }
}

@Composable
fun CustomBottomNavbar(
    navController: NavHostController,
    currentDestination: NavDestination?,
    modifier: Modifier
) {
    val raisedTonalColor = MaterialTheme.colorScheme.surfaceColorAtElevation(6.dp)
    val leftItems = listOf(BottomNavItem.Home, BottomNavItem.Activity)
    val rightItems = listOf(BottomNavItem.Profile, BottomNavItem.Settings)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .height(65.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Tabs
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    leftItems.forEach { item ->
                        NavItem(
                            screen = item,
                            icon = item.icon,
                            currentDestination = currentDestination,
                            navController = navController,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Center FAB Gap spacer
                Spacer(modifier = Modifier.width(64.dp))

                // Right Tabs
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rightItems.forEach { item ->
                        NavItem(
                            screen = item,
                            icon = item.icon,
                            currentDestination = currentDestination,
                            navController = navController,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Floating Emergency Dial Button (FAB) overlapping the top edge
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-12.dp))
                .size(64.dp)
                .shadow(8.dp, CircleShape)
                .background(Color(0xFFE53935), CircleShape)
                .clip(CircleShape)
                .clickable {
                    BottomNavItem.Hotline.route?.let {
                        navController.navigate(it) {
                            launchSingleTop = true
                        }
                    }
                    BottomNavItem.Hotline.route?.let {
                        navController.navigate(it) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.e911_avatar),
                contentDescription = "Hotline",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun NavItem(
    screen: BottomNavItem,
    icon: ImageVector,
    currentDestination: NavDestination?,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val isSelected = currentDestination?.hierarchy?.any {
        it.route == screen.route
    } == true
    val activeColor = Color(0xFF338111)
    val inactiveColor = Color.Gray

    Column(
        modifier = modifier
            .clickable(onClick = {
                screen.route?.let {
                    navController.navigate(it) {
                        popUpTo(navController.graph.findStartDestination().id)
                        // STILL NOT FIXED AGAINST RE PRESSING THE ITEM AGAIN
                        launchSingleTop = true
                    }
                }
            })
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Active indicator line at top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp))
                        .background(activeColor)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Icon(
            imageVector = icon,
            contentDescription = screen.title,
            tint = if (isSelected) activeColor else inactiveColor,
            modifier = Modifier.size(30.dp)
        )

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Preview(showBackground = true)
@Composable
fun BottomNavbarPreview() {
    MultimediaNusantaraClinicTheme {
        BottomNavbar(
            navController = rememberNavController(),
            modifier = Modifier
        )
    }
}
