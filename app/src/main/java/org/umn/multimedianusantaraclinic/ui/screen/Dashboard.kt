package org.umn.multimedianusantaraclinic.ui.screen

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.umn.multimedianusantaraclinic.R
import org.umn.multimedianusantaraclinic.Screen
import org.umn.multimedianusantaraclinic.data.SessionManager
import org.umn.multimedianusantaraclinic.data.UserDatabaseHelper
import org.umn.multimedianusantaraclinic.ui.component.activity.ActivityListItem
import org.umn.multimedianusantaraclinic.ui.component.dashboard.DashboardMenuItem
import org.umn.multimedianusantaraclinic.ui.theme.Green40
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme
import org.umn.multimedianusantaraclinic.ui.theme.White
import java.util.Calendar

@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    MultimediaNusantaraClinicTheme(true) {
        DashboardScreen(
            uiState = DashboardUIState(),
            onNavigateToRoute = {}
        )
    }
}

@Composable
fun DashboardRoute(
    onNavigateToRoute: (String) -> Unit,
    viewModel: DashboardVM = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isAdmin) {
        AdminHomeScreen(
            userName = uiState.firstName,
            onNavigateToRoute = onNavigateToRoute
        )
    } else {
        DashboardScreen(
            uiState = uiState,
            onNavigateToRoute = onNavigateToRoute
        )
    }
}

@Composable
fun DashboardScreen(
    uiState: DashboardUIState,
    onNavigateToRoute: (String) -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Green Header Banner with Search Bar overlapping bottom
            item {
//                Box(
//                    modifier = Modifier.fillMaxWidth()
//                ) {
                    // Green Banner (No outer padding so the doctors image can touch the bottom/right edges)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                            .background(color = MaterialTheme.colorScheme.primary)
                    ) {
                        // 1. Top-Left Logo
                        Image(
                            painter = painterResource(id = R.drawable.whitelogomnc),
                            contentDescription = "MNC Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 20.dp, top = 10.dp)
                                .height(80.dp)
                        )

                        // 2. Bottom-Right Doctors Illustration (Flush with bottom & right edges)
                        Image(
                            painter = painterResource(id = R.drawable.doctors_pana__1_),
                            contentDescription = "Doctors Illustration",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .height(200.dp)
                        )

                        // 3. Middle-Left Greeting Text
                        Text(
                            text = "Hello,\n${uiState.firstName}!",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            lineHeight = 36.sp,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 24.dp, bottom = 40.dp)
                        )
                    }

//                    // Search Bar overlapping bottom
//                    Card(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(horizontal = 24.dp)
//                            .align(Alignment.BottomCenter)
//                            .offset(y = 26.dp)
//                            .height(52.dp),
//                        shape = RoundedCornerShape(12.dp),
//                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
//                        colors = CardDefaults.cardColors(containerColor = Color.White)
//                    ) {
//                        Row(
//                            modifier = Modifier
//                                .fillMaxSize()
//                                .padding(horizontal = 16.dp),
//                            verticalAlignment = Alignment.CenterVertically,
//                            horizontalArrangement = Arrangement.spacedBy(12.dp)
//                        ) {
//                            Icon(
//                                painter = painterResource(id = R.drawable.search_24dp_1f1f1f_fill0_wght400_grad0_opsz24__1_),
//                                contentDescription = "Search",
//                                tint = Color.DarkGray,
//                                modifier = Modifier.size(24.dp)
//                            )
//                            Text(
//                                text = "Search",
//                                color = Color.Gray,
//                                style = MaterialTheme.typography.bodyLarge
//                            )
//                        }
//                    }
                }
//                Spacer(modifier = Modifier.height(32.dp))
//            }


            // Our Services Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Our Services",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    uiState.services.chunked(4).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            rowItems.forEach { item ->
                                DashboardMenuItem(
                                    data = item,
                                    imagePainter = painterResource(item.icon),
                                    contentDescription = null,
                                    onClick = {
                                        item.route?.let { targetRoute ->
                                            onNavigateToRoute(targetRoute)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Announcements Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Annoucements",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(144.dp)
                            .clickable { onNavigateToRoute(Screen.ActivityList.route) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "HEY WHATSUP!",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//fun DashboardScreenPreview() {
//    MultimediaNusantaraClinicTheme {
//        DashboardScreen(
//
//        )
//    }
//}
