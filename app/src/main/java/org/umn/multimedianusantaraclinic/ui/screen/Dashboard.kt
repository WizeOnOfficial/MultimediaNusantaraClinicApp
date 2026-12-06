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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.umn.multimedianusantaraclinic.R
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.delay
import org.umn.multimedianusantaraclinic.R
import org.umn.multimedianusantaraclinic.Screen
import org.umn.multimedianusantaraclinic.data.sampleActivities
import org.umn.multimedianusantaraclinic.data.sampleHighlights
import org.umn.multimedianusantaraclinic.ui.component.activity.ActivityListItem
import org.umn.multimedianusantaraclinic.ui.component.activity.HighlightBannerCard
import org.umn.multimedianusantaraclinic.ui.component.dashboard.DashboardMenuItem
import org.umn.multimedianusantaraclinic.ui.theme.Gray
import org.umn.multimedianusantaraclinic.ui.theme.Green40
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme
import org.umn.multimedianusantaraclinic.ui.theme.Red
import java.util.Calendar

data class DashboardItemData(
    val id: String,
    val title: String,
    val icon: Int,
    val route: String? = null
)

val dashboardItems = listOf(
    DashboardItemData("wheelchair", "Wheelchair Assistance", R.drawable.wheelchair_icon, null),
    DashboardItemData("medicine", "Request Medicine", R.drawable.medicine_request_icon, Screen.MedicineCatalog.route),
    DashboardItemData("misconduct", "Report Misconduct", R.drawable.report_misconduct_icon, null),
    DashboardItemData("appointment", "Medical Checkup", R.drawable.medical_checkup_icon, null),
    DashboardItemData("absence", "Leave of Absence", R.drawable.class_absence_icon, null),
    DashboardItemData("service", "Medical Service", R.drawable.medical_service_request_icon, null),
    DashboardItemData("tools", "Request Medic Tool", R.drawable.medical_tool_icon, null),
    DashboardItemData("all", "View All", R.drawable.viewall, null)
)

@Composable
fun DashboardScreen(
    userName: String = "Barbara",
    profileImageUri: Uri? = null,
    onNavigateToRoute: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val ongoingActivities = remember {
        sampleActivities.filter { it.status == ActivityStatus.ONGOING }.take(2)
    }

    val (greetingText) = remember {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

        val greeting = when (hour) {
            in 4..11 -> "Good Morning,"
            in 12..17 -> "Good Afternoon,"
            else -> "Good Evening,"
        }
        val isWeekday = dayOfWeek in Calendar.MONDAY..Calendar.FRIDAY
        val isOpen = isWeekday && (hour in 8..16)
        greeting to isOpen
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Green Header Banner with Search Bar overlapping bottom
            // Green Header Banner with Search Bar overlapping bottom
            item {
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Green Banner (No outer padding so the doctors image can touch the bottom/right edges)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                            .background(color = Color(0xFF338111))
                    ) {
                        // 1. Top-Left Logo
                        Image(
                            painter = painterResource(id = R.drawable.whitelogomnc),
                            contentDescription = "MNC Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 20.dp, top = 10.dp)
                                .height(80.dp) // Keeps aspect ratio instead of forcing a 50x50 square
                        )

                        // 2. Bottom-Right Doctors Illustration (Flush with bottom & right edges)
                        Image(
                            painter = painterResource(id = R.drawable.doctors_pana__1_),
                            contentDescription = "Doctors Illustration",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .height(200.dp) // Large enough to overlap behind the search bar
                        )

                        // 3. Middle-Left Greeting Text (Placed after the image so text stays on top if they overlap)
                        Text(
                            text = "Hello,\n$userName!",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            lineHeight = 36.sp,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 24.dp, bottom = 40.dp)
                        )
                    }

                    // Search Bar overlapping bottom
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .align(Alignment.BottomCenter)
                            .offset(y = 26.dp)
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp), // Matches the mockup's rounded rectangle
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.search_24dp_1f1f1f_fill0_wght400_grad0_opsz24__1_),
                                contentDescription = "Search",
                                tint = Color.DarkGray,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Search",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }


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
                        color = Color.Black
                    )

                    dashboardItems.chunked(4).forEach { rowItems ->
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
                        color = Color.Black
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(144.dp)
                            .clickable { onNavigateToRoute(Screen.ActivityList.route) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E0E0))
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "HEY WHATSUP!",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = Color.Black
                            )
                            Text(
                                text = "See All",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Green40,
                                modifier = Modifier.clickable {
                                    onNavigateToRoute(Screen.ActivityList.route)
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ongoingActivities.forEach { activity ->
                                ActivityListItem(
                                    data = activity,
                                    onItemClick = { activityId ->
                                        onNavigateToRoute(Screen.ActivityDetail.createRoute(activityId))
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    MultimediaNusantaraClinicTheme {
        DashboardScreen(
            onNavigateToRoute = {}
        )
    }
}
