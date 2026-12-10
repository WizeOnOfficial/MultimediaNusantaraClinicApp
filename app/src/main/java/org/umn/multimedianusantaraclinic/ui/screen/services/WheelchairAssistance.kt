package org.umn.multimedianusantaraclinic.ui.screen.services

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Accessible
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WheelchairAssistanceScreen(
    onBackClick: () -> Unit = {},
    onSubmitSuccess: () -> Unit = {}
) {
    var date by remember { mutableStateOf("2026-10-25") }
    var time by remember { mutableStateOf("10:00 AM") }
    var location by remember { mutableStateOf("UMN Lobby B") }
    var purpose by remember { mutableStateOf("Bringing to class") }
    var duration by remember { mutableStateOf("30 Minutes") }

    var locationExpanded by remember { mutableStateOf(false) }
    var purposeExpanded by remember { mutableStateOf(false) }

    val locations = listOf("UMN Lobby B", "UMN Lobby D", "Building C Classroom", "Building D Classroom", "Main Library")
    val purposes = listOf("Bringing to class", "Participate in competitions/events", "Bringing to transport vehicle", "Other")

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
                        text = "Wheelchair Assistance",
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
                            val id = "ID-${(1000..9999).random()}-${(1000..9999).random()}"
                            val currentTime = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
                            
                            val item = ActivityItemData(
                                id = id,
                                title = "Wheelchair Request",
                                category = ActivityCategoryTab.SERVICES,
                                subCategory = "Wheelchair Service",
                                description = "Request submitted for $location ($purpose)",
                                status = ActivityStatus.PENDING,
                                statusBgColor = Color(0xFFFFF3E0),
                                lastUpdated = currentTime,
                                icon = Icons.AutoMirrored.Filled.Accessible,
                                iconBgColor = Color(0xFFC6EBBE),
                                iconTint = Color(0xFF338111)
                            )

                            val detail = ActivityDetailData(
                                requestId = id,
                                title = "Wheelchair Request",
                                date = "$date, $time",
                                status = ActivityStatus.PENDING,
                                bannerResId = R.drawable.wheelchairbanner,
                                bannerDescription = "Wheelchair Banner",
                                bannerBgColor = Green80,
                                profileTitle = "Assigned Staff",
                                profileName = "Pending Assignment",
                                profileId = "Staff-Pending",
                                profileResId = R.drawable.profilepictureplaceholder,
                                detailContent = ActivityDetailContent.TextDetails(
                                    items = listOf(
                                        DetailItem("Pick-up Location", location),
                                        DetailItem("Purpose", purpose),
                                        DetailItem("Duration", duration),
                                        DetailItem("Date & Time", "$date at $time")
                                    )
                                ),
                                progressSteps = listOf(
                                    ProgressStep("Request submitted successfully", Color(0xFFFFA726), true),
                                    ProgressStep("Awaiting clinic staff assignment", Color(0xFFFFA726))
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
                        Text("Submit Request", style = MaterialTheme.typography.bodyLarge, color = Color.White)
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
                text = "Fill in the details for wheelchair assistance request.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("Date (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = time,
                onValueChange = { time = it },
                label = { Text("Time (HH:MM AM/PM)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            ExposedDropdownMenuBox(
                expanded = locationExpanded,
                onExpandedChange = { locationExpanded = !locationExpanded }
            ) {
                OutlinedTextField(
                    value = location,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pick-up Location") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = locationExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = locationExpanded,
                    onDismissRequest = { locationExpanded = false }
                ) {
                    locations.forEach { loc ->
                        DropdownMenuItem(
                            text = { Text(loc) },
                            onClick = {
                                location = loc
                                locationExpanded = false
                            }
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = purposeExpanded,
                onExpandedChange = { purposeExpanded = !purposeExpanded }
            ) {
                OutlinedTextField(
                    value = purpose,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Purpose of Assistance") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = purposeExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = purposeExpanded,
                    onDismissRequest = { purposeExpanded = false }
                ) {
                    purposes.forEach { pur ->
                        DropdownMenuItem(
                            text = { Text(pur) },
                            onClick = {
                                purpose = pur
                                purposeExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it },
                label = { Text("Estimated Duration of Service") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}
