package org.umn.multimedianusantaraclinic.ui.screen.services

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.HomeRepairService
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
fun MedicToolCheckoutScreen(
    toolId: String,
    onBackClick: () -> Unit = {},
    onSuccess: () -> Unit = {}
) {
    val toolName = when (toolId) {
        "tool_1" -> "First Aid Kit"
        "tool_2" -> "Blood Pressure Monitor"
        "tool_3" -> "Stethoscope"
        "tool_4" -> "Wheelchair"
        "tool_5" -> "Crutches"
        "tool_6" -> "Pulse Oximeter"
        else -> "Medical Tool"
    }

    var borrowDate by remember { mutableStateOf("2026-10-22") }
    var borrowTime by remember { mutableStateOf("10:00 AM") }
    var durationDays by remember { mutableStateOf("2") }
    var organization by remember { mutableStateOf("BEM UMN") }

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
                        text = "Checkout Tool",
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
                            val daysInt = durationDays.toIntOrNull() ?: 1
                            val finalDays = if (daysInt > 3) 3 else daysInt

                            val id = "ID-${(1000..9999).random()}-${(1000..9999).random()}"
                            val currentTime = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())

                            val item = ActivityItemData(
                                id = id,
                                title = "Clinic Tools Request",
                                category = ActivityCategoryTab.REQUESTS,
                                subCategory = "Clinic Tools Request",
                                description = "$toolName borrowed by $organization for $finalDays days",
                                status = ActivityStatus.PENDING,
                                statusBgColor = Color(0xFFFFF3E0),
                                lastUpdated = currentTime,
                                icon = Icons.Default.HomeRepairService,
                                iconBgColor = Color(0xFFE0F7FA),
                                iconTint = Color(0xFF1B9AAA)
                            )

                            val detail = ActivityDetailData(
                                requestId = id,
                                title = "Clinic Tools Request",
                                date = "$borrowDate, $borrowTime",
                                status = ActivityStatus.PENDING,
                                bannerResId = R.drawable.wheelchairbanner,
                                bannerDescription = "Tool Banner",
                                bannerBgColor = Green80,
                                profileTitle = "PIC Profile",
                                profileName = organization,
                                profileId = "Org-01",
                                profileResId = R.drawable.profilepictureplaceholder,
                                detailContent = ActivityDetailContent.TextDetails(
                                    items = listOf(
                                        DetailItem("Tool Name", toolName),
                                        DetailItem("Borrow Date", borrowDate),
                                        DetailItem("Duration", "$finalDays days (Max 3 days)"),
                                        DetailItem("Organization", organization)
                                    )
                                ),
                                progressSteps = listOf(
                                    ProgressStep("Request submitted", Color(0xFFFFA726), true),
                                    ProgressStep("Awaiting clinic approval & pickup", Color(0xFFFFA726))
                                )
                            )

                            ActivityRepository.addRequest(item, detail)
                            onSuccess()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF338111))
                    ) {
                        Text("Confirm Checkout", style = MaterialTheme.typography.bodyLarge, color = Color.White)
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
                text = "Checkout form for: $toolName",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF338111)
            )

            OutlinedTextField(
                value = borrowDate,
                onValueChange = { borrowDate = it },
                label = { Text("Date of Borrow (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = borrowTime,
                onValueChange = { borrowTime = it },
                label = { Text("Time (HH:MM AM/PM)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = durationDays,
                onValueChange = { durationDays = it },
                label = { Text("Duration in Days (Max 3 days)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = organization,
                onValueChange = { organization = it },
                label = { Text("Responsible Organization") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}
