package org.umn.multimedianusantaraclinic.ui.screen.services

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.umn.multimedianusantaraclinic.R
import org.umn.multimedianusantaraclinic.data.ActivityRepository
import org.umn.multimedianusantaraclinic.ui.component.activity.DetailItem
import org.umn.multimedianusantaraclinic.ui.component.activity.ProgressStep
import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityCategoryTab
import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityDetailContent
import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityDetailData
import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityItemData
import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityStatus
import org.umn.multimedianusantaraclinic.ui.theme.Green80
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalServiceRequestScreen(
    onBackClick: () -> Unit = {},
    onSubmitSuccess: () -> Unit = {}
) {
    var eventDate by remember { mutableStateOf("2026-11-01") }
    var time by remember { mutableStateOf("08:00 AM") }
    var reason by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("UMN Sports Hall") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(
                        color = Color(0xFF338111),
                        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "Request Medical Service",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = {
                            try {
                                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                val parsedEventDate = sdf.parse(eventDate)
                                val calendar = Calendar.getInstance()
                                calendar.add(Calendar.DAY_OF_YEAR, 7)
                                val minAllowedDate = calendar.time

                                if (parsedEventDate != null && parsedEventDate.before(minAllowedDate)) {
                                    errorMessage = "Event date must be at least 7 days before the requested service."
                                    return@Button
                                }
                            } catch (e: Exception) {
                                // Ignore parse exception for demo
                            }

                            errorMessage = null
                            val id = "ID-${(1000..9999).random()}-${(1000..9999).random()}"
                            val currentTime = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())

                            val item = ActivityItemData(
                                id = id,
                                title = "Medical Service Request",
                                category = ActivityCategoryTab.SERVICES,
                                subCategory = "Event Service",
                                description = "Standby medical team requested for $location on $eventDate",
                                status = ActivityStatus.PENDING,
                                statusBgColor = Color(0xFFFFF3E0),
                                lastUpdated = currentTime,
                                icon = Icons.Default.MedicalServices,
                                iconBgColor = Color(0xFFE0F7FA),
                                iconTint = Color(0xFF1B9AAA)
                            )

                            val detail = ActivityDetailData(
                                requestId = id,
                                title = "Medical Service Request",
                                date = "$eventDate, $time",
                                status = ActivityStatus.PENDING,
                                bannerResId = R.drawable.wheelchairbanner,
                                bannerDescription = "Medical Service Banner",
                                bannerBgColor = Green80,
                                profileTitle = "Allocated Lead",
                                profileName = "Pending Assignment",
                                profileId = "Team-Pending",
                                profileResId = R.drawable.profilepictureplaceholder,
                                detailContent = ActivityDetailContent.TextDetails(
                                    items = listOf(
                                        DetailItem("Event Location", location),
                                        DetailItem("Event Date & Time", "$eventDate at $time"),
                                        DetailItem("Reason / Details", reason.ifBlank { "Standby clinic team for event" })
                                    )
                                ),
                                progressSteps = listOf(
                                    ProgressStep("Request submitted", Color(0xFFFFA726), true),
                                    ProgressStep("Validating 7-day advance notice & staff allocation", Color(0xFFFFA726))
                                )
                            )

                            ActivityRepository.addRequest(item, detail)
                            onSubmitSuccess()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF338111))
                    ) {
                        Text("Submit Service Request", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Request campus medical team standby for events (Minimum 7 days advance notice required).",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            if (errorMessage != null) {
                Surface(
                    color = Color(0xFFFFEBEE),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = errorMessage!!,
                        color = Color(0xFFD32F2F),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = eventDate,
                onValueChange = { eventDate = it },
                label = { Text("Date of Event (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                isError = errorMessage != null
            )

            OutlinedTextField(
                value = time,
                onValueChange = { time = it },
                label = { Text("Time (HH:MM AM/PM)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location of Event") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Reason / Event Details") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 5
            )
        }
    }
}
