package org.umn.multimedianusantaraclinic.ui.screen.services

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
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
import java.util.Date
import java.util.Locale

data class AppointmentItem(
    val title: String,
    val date: String,
    val time: String,
    val status: ActivityStatus
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalAppointmentScreen(
    onBackClick: () -> Unit = {}
) {
    var appointments = remember {
        mutableStateListOf(
            AppointmentItem("General Checkup", "2026-10-20", "10:00 AM", ActivityStatus.APPROVED),
            AppointmentItem("Dental Consultation", "2026-10-25", "02:00 PM", ActivityStatus.PENDING)
        )
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newDate by remember { mutableStateOf("2026-10-30") }
    var newTime by remember { mutableStateOf("09:00 AM") }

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
                        text = "Medical Appointment",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF338111),
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Appointment")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Your Scheduled Appointments & Checkups",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }

            items(appointments) { appt ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color(0xFFE8F5E9), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MedicalServices,
                                    contentDescription = null,
                                    tint = Color(0xFF338111)
                                )
                            }
                            Column {
                                Text(
                                    text = appt.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${appt.date} at ${appt.time}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when (appt.status) {
                                ActivityStatus.APPROVED -> Color(0xFFE8F5E9)
                                ActivityStatus.PENDING -> Color(0xFFFFF3E0)
                                else -> Color(0xFFFFEBEE)
                            }
                        ) {
                            Text(
                                text = when (appt.status) {
                                    ActivityStatus.APPROVED -> "Approved"
                                    ActivityStatus.PENDING -> "Pending"
                                    else -> "Rejected"
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = when (appt.status) {
                                    ActivityStatus.APPROVED -> Color(0xFF338111)
                                    ActivityStatus.PENDING -> Color(0xFFFFA726)
                                    else -> Color(0xFFD32F2F)
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("New Medical Appointment") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            label = { Text("Appointment Title") }
                        )
                        OutlinedTextField(
                            value = newDate,
                            onValueChange = { newDate = it },
                            label = { Text("Date (YYYY-MM-DD)") }
                        )
                        OutlinedTextField(
                            value = newTime,
                            onValueChange = { newTime = it },
                            label = { Text("Time (HH:MM)") }
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newTitle.isNotBlank()) {
                                appointments.add(AppointmentItem(newTitle, newDate, newTime, ActivityStatus.PENDING))
                                
                                val id = "ID-${(1000..9999).random()}-${(1000..9999).random()}"
                                val currentTime = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
                                
                                val item = ActivityItemData(
                                    id = id,
                                    title = newTitle,
                                    category = ActivityCategoryTab.SERVICES,
                                    subCategory = "Medical Checkup",
                                    description = "Appointment scheduled for $newDate at $newTime",
                                    status = ActivityStatus.PENDING,
                                    statusBgColor = Color(0xFFFFF3E0),
                                    lastUpdated = currentTime,
                                    icon = Icons.Default.MedicalServices,
                                    iconBgColor = Color(0xFFE8F5E9),
                                    iconTint = Color(0xFF338111)
                                )

                                val detail = ActivityDetailData(
                                    requestId = id,
                                    title = newTitle,
                                    date = "$newDate, $newTime",
                                    status = ActivityStatus.PENDING,
                                    bannerResId = R.drawable.wheelchairbanner,
                                    bannerDescription = "Appointment Banner",
                                    bannerBgColor = Green80,
                                    profileTitle = "Attending Doctor",
                                    profileName = "Dr. Clinic UMN",
                                    profileId = "Doc-01",
                                    profileResId = R.drawable.profilepictureplaceholder,
                                    detailContent = ActivityDetailContent.TextDetails(
                                        items = listOf(
                                            DetailItem("Appointment Title", newTitle),
                                            DetailItem("Date & Time", "$newDate at $newTime"),
                                            DetailItem("Location", "UMN Campus Clinic")
                                        )
                                    ),
                                    progressSteps = listOf(
                                        ProgressStep("Appointment requested", Color(0xFFFFA726), true),
                                        ProgressStep("Pending doctor schedule confirmation", Color(0xFFFFA726))
                                    )
                                )
                                ActivityRepository.addRequest(item, detail)

                                newTitle = ""
                                showAddDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF338111))
                    ) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
