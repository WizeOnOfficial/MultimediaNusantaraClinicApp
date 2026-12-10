package org.umn.multimedianusantaraclinic.ui.screen.services

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Event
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
fun LeaveOfAbsenceScreen(
    onBackClick: () -> Unit = {},
    onSubmitSuccess: () -> Unit = {}
) {
    var classDate by remember { mutableStateOf("2026-10-28") }
    var subject by remember { mutableStateOf("Mobile Application Development") }
    var specificClass by remember { mutableStateOf("A") }
    var reason by remember { mutableStateOf("") }
    var isEvidenceAttached by remember { mutableStateOf(false) }

    var classExpanded by remember { mutableStateOf(false) }
    val classes = listOf("A", "B", "C", "D")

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
                        text = "Leave of Absence",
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
                                title = "Leave of Absence",
                                category = ActivityCategoryTab.SERVICES,
                                subCategory = "Leave of Absence",
                                description = "Absence request for $subject (Class $specificClass)",
                                status = ActivityStatus.PENDING,
                                statusBgColor = Color(0xFFFFF3E0),
                                lastUpdated = currentTime,
                                icon = Icons.Default.Event,
                                iconBgColor = Color(0xFFE8F5E9),
                                iconTint = Color(0xFF338111)
                            )

                            val detail = ActivityDetailData(
                                requestId = id,
                                title = "Leave of Absence",
                                date = classDate,
                                status = ActivityStatus.PENDING,
                                bannerResId = R.drawable.wheelchairbanner,
                                bannerDescription = "Absence Banner",
                                bannerBgColor = Green80,
                                profileTitle = "Academic Advisor / Clinic",
                                profileName = "Pending Approval",
                                profileId = "Advisor-01",
                                profileResId = R.drawable.profilepictureplaceholder,
                                detailContent = ActivityDetailContent.TextDetails(
                                    items = listOf(
                                        DetailItem("Subject", subject),
                                        DetailItem("Class", specificClass),
                                        DetailItem("Date of Class", classDate),
                                        DetailItem("Reason", reason.ifBlank { "Medical leave" }),
                                        DetailItem("Evidence Attached", if (isEvidenceAttached) "Yes (document.pdf)" else "No")
                                    )
                                ),
                                progressSteps = listOf(
                                    ProgressStep("Request submitted", Color(0xFFFFA726), true),
                                    ProgressStep("Pending lecturer & clinic validation", Color(0xFFFFA726))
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
                text = "Submit class leave of absence due to medical reasons.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            OutlinedTextField(
                value = classDate,
                onValueChange = { classDate = it },
                label = { Text("Date of Class (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Subject Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            ExposedDropdownMenuBox(
                expanded = classExpanded,
                onExpandedChange = { classExpanded = !classExpanded }
            ) {
                OutlinedTextField(
                    value = specificClass,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Specific Class") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = classExpanded,
                    onDismissRequest = { classExpanded = false }
                ) {
                    classes.forEach { c ->
                        DropdownMenuItem(
                            text = { Text("Class $c") },
                            onClick = {
                                specificClass = c
                                classExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Reason for Absence") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Evidence Document / Photo",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEvidenceAttached) "Attached: medical_certificate.pdf" else "No file chosen",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isEvidenceAttached) Color(0xFF338111) else Color.Gray
                        )
                    }
                    Button(
                        onClick = { isEvidenceAttached = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF338111))
                    ) {
                        Text(if (isEvidenceAttached) "Change" else "Upload")
                    }
                }
            }
        }
    }
}
