package org.umn.multimedianusantaraclinic.ui.screen.services

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ReportProblem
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
fun ReportMisconductScreen(
    onBackClick: () -> Unit = {},
    onSubmitSuccess: () -> Unit = {}
) {
    var misconductType by remember { mutableStateOf("Harassment / Bullying") }
    var description by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("14:00") }
    var location by remember { mutableStateOf("Building C") }
    var typeExpanded by remember { mutableStateOf(false) }

    val types = listOf("Harassment / Bullying", "Facility Damage", "Academic Misconduct", "Safety Violation", "Other")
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
                        text = "Report Misconduct",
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
                                title = "Reporting Misconduct",
                                category = ActivityCategoryTab.REPORTS,
                                subCategory = "Reporting Misconduct",
                                description = "Report filed: $misconductType at $location",
                                status = ActivityStatus.PENDING,
                                statusBgColor = Color(0xFFFFF3E0),
                                lastUpdated = currentTime,
                                icon = Icons.Default.ReportProblem,
                                iconBgColor = Color(0xFFFFEBEE),
                                iconTint = Color(0xFFD32F2F)
                            )

                            val detail = ActivityDetailData(
                                requestId = id,
                                title = "Reporting Misconduct",
                                date = currentTime,
                                status = ActivityStatus.PENDING,
                                bannerResId = R.drawable.wheelchairbanner,
                                bannerDescription = "Misconduct Banner",
                                bannerBgColor = Green80,
                                profileTitle = "Investigator",
                                profileName = "Clinic Administration",
                                profileId = "Admin-01",
                                profileResId = R.drawable.profilepictureplaceholder,
                                detailContent = ActivityDetailContent.TextDetails(
                                    items = listOf(
                                        DetailItem("Misconduct Type", misconductType),
                                        DetailItem("Location", location),
                                        DetailItem("Time", time),
                                        DetailItem("Description", description.ifBlank { "No description provided" })
                                    )
                                ),
                                progressSteps = listOf(
                                    ProgressStep("Report received", Color(0xFFFFA726), true),
                                    ProgressStep("Under review by administration", Color(0xFFFFA726))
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
                        Text("Submit Report", style = MaterialTheme.typography.bodyLarge, color = Color.White)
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
                text = "Report confidential incidents or misconduct to clinic administration.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            ExposedDropdownMenuBox(
                expanded = typeExpanded,
                onExpandedChange = { typeExpanded = !typeExpanded }
            ) {
                OutlinedTextField(
                    value = misconductType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Type of Misconduct") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false }
                ) {
                    types.forEach { t ->
                        DropdownMenuItem(
                            text = { Text(t) },
                            onClick = {
                                misconductType = t
                                typeExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = time,
                onValueChange = { time = it },
                label = { Text("Time") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 5
            )
        }
    }
}
