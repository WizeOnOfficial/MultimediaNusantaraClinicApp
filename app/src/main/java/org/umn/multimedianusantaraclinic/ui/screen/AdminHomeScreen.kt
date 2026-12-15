package org.umn.multimedianusantaraclinic.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.umn.multimedianusantaraclinic.R
import org.umn.multimedianusantaraclinic.Screen
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme

data class AdminMenuItemData(
    val id: String,
    val title: String,
    val iconRes: Int,
    val route: String
)

@Composable
fun AdminHomeScreen(
    userName: String = "Barbara",
    onNavigateToRoute: (String) -> Unit = {}
) {
    val adminItems = listOf(
        AdminMenuItemData("account", "Account Management", R.drawable.account_management, Screen.AccountManagement.route),
        AdminMenuItemData("appointment", "Medical Appointment", R.drawable.medical_checkup_icon, Screen.MedicalAppointment.route),
        AdminMenuItemData("medicine", "Medicine Catalog", R.drawable.medicine_request_icon, Screen.MedicineCatalog.route),
        AdminMenuItemData("tools", "Medical Tools Catalog", R.drawable.medical_tool_icon, Screen.MedicToolCatalog.route)
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Green Header Banner with MNC Logo & Doctors Illustration
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(color = MaterialTheme.colorScheme.primary)
                ) {
                    // 1. Top-Left MNC Logo
                    Image(
                        painter = painterResource(id = R.drawable.whitelogomnc),
                        contentDescription = "MNC Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 20.dp, top = 10.dp)
                            .height(80.dp)
                    )

                    // 2. Bottom-Right Doctors Illustration
                    Image(
                        painter = painterResource(id = R.drawable.doctors_pana__1_),
                        contentDescription = "Doctors Illustration",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .height(200.dp)
                    )

                    // 3. Middle-Left Greeting Text using Material Typography
                    Text(
                        text = "Hello,\n$userName!",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        lineHeight = 36.sp,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 24.dp, bottom = 40.dp)
                    )
                }
            }

            // Admin Panel Title & Menu Grid
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        text = "Admin Panel",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    // 2x2 Grid with MUCH BIGGER icons as requested
                    adminItems.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            rowItems.forEach { item ->
                                AdminMenuItemCard(
                                    data = item,
                                    onClick = { onNavigateToRoute(item.route) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun AdminMenuItemCard(
    data: AdminMenuItemData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(160.dp)
            .height(190.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onClick)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // MUCH BIGGER icon size (96.dp as requested)
            Image(
                painter = painterResource(id = data.iconRes),
                contentDescription = data.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(96.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = data.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminHomeScreenPreview() {
    MultimediaNusantaraClinicTheme {
        AdminHomeScreen()
    }
}
