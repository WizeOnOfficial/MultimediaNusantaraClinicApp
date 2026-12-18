package org.umn.multimedianusantaraclinic.ui.screen

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.umn.multimedianusantaraclinic.ui.component.activity.ActivityCard
import org.umn.multimedianusantaraclinic.ui.component.activity.ActivityDetailHeader
import org.umn.multimedianusantaraclinic.ui.component.activity.ActivityProfileCard
import org.umn.multimedianusantaraclinic.ui.component.activity.BannerCard
import org.umn.multimedianusantaraclinic.ui.component.activity.DetailItem
import org.umn.multimedianusantaraclinic.ui.component.activity.ProductDetailList
import org.umn.multimedianusantaraclinic.ui.component.activity.ProductItem
import org.umn.multimedianusantaraclinic.ui.component.activity.ProgressTracker
import org.umn.multimedianusantaraclinic.ui.component.activity.TextDetailList
import org.umn.multimedianusantaraclinic.data.components.ActivityStatus
import org.umn.multimedianusantaraclinic.data.components.ActivityType
import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityDetailsEvent
import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityDetailsUIState
import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityDetailsVM
import org.umn.multimedianusantaraclinic.ui.theme.Green80
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme
import org.umn.multimedianusantaraclinic.ui.theme.Red
import org.umn.multimedianusantaraclinic.ui.theme.White
sealed interface ActivityDetailContent {
    data class TextDetails(
        val items: List<DetailItem>
    ) : ActivityDetailContent

    data class ProductDetails(
        val products: List<ProductItem>,
        val totalPrice: String
    ) : ActivityDetailContent
}

@Composable
fun ActivityDetailsRoute(
    onBackClick: () -> Unit,
    onReportIssueClick: () -> Unit = {},
    viewModel: ActivityDetailsVM = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.showCancelConfirmDialog) {
        AlertDialog(
            onDismissRequest = { uiState.onEvent(ActivityDetailsEvent.DismissCancelDialog) },
            title = {
                Text(
                    text = "Cancel Request?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Are you sure you want to cancel this request? Any reserved tools or medicines will be returned to clinic stock.")
            },
            confirmButton = {
                TextButton(
                    onClick = { uiState.onEvent(ActivityDetailsEvent.ConfirmCancelRequest) }
                ) {
                    Text(
                        text = "Yes, Cancel",
                        color = Red,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { uiState.onEvent(ActivityDetailsEvent.DismissCancelDialog) }
                ) {
                    Text("Keep Request")
                }
            }
        )
    }

    ActivityDetailsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onReportIssueClick = onReportIssueClick
    )
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityDetailsScreen(
    uiState: ActivityDetailsUIState,
    onBackClick: () -> Unit = {},
    onReportIssueClick: () -> Unit = {}
) {
    val data = uiState.detailData
    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectReasonInput by remember { mutableStateOf("") }
    var showAssignStaffDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Activity Details",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .wrapContentSize()
                            .padding(start = 8.dp, end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back Button"
                        )
                    }
                },
                modifier = Modifier.padding(0.dp)
            )
        },
        bottomBar = {
            if (data != null) {
                Surface(
                    modifier = Modifier.wrapContentHeight(),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (uiState.isAdmin) {
                            val isFinalApproved = data?.status == ActivityStatus.APPROVED &&
                                (uiState.activityType == ActivityType.LEAVE_OF_ABSENCE ||
                                    uiState.activityType == ActivityType.MEDICINE_REQUEST)
                            if (data != null &&
                                uiState.activityType != ActivityType.MISCONDUCT_REPORT &&
                                !isFinalApproved &&
                                data.status != ActivityStatus.COMPLETED &&
                                data.status != ActivityStatus.REJECTED &&
                                data.status != ActivityStatus.CANCELLED
                            ) {
                                Button(
                                    onClick = {
                                        rejectReasonInput = ""
                                        showRejectDialog = true
                                    },
                                    enabled = !uiState.isUpdating,
                                    colors = ButtonDefaults.buttonColors(Red),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Text("Reject", style = MaterialTheme.typography.bodyLarge, color = White)
                                }
                            }
                        } else if (uiState.activityType != ActivityType.MISCONDUCT_REPORT) {
                            OutlinedButton(
                                onClick = onReportIssueClick,
                                enabled = !uiState.isCancelling,
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text("Report an issue", style = MaterialTheme.typography.bodyLarge)
                            }
                        }

                        uiState.rejectionReason?.takeIf { it.isNotBlank() }?.let { reason ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Rejection Reason",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Red
                                    )
                                    Text(
                                        text = reason,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF5D1F1F)
                                    )
                                }
                            }
                        }

                        if (uiState.isAdmin && data != null && data.status != ActivityStatus.COMPLETED && data.status != ActivityStatus.REJECTED && data.status != ActivityStatus.CANCELLED) {
                            val type = uiState.activityType
                            if (type != null && type != ActivityType.MISCONDUCT_REPORT) {
                                when (data.status) {
                                    ActivityStatus.PENDING -> {
                                        Button(
                                            onClick = { uiState.onEvent(ActivityDetailsEvent.AdminAcceptClicked) },
                                            enabled = !uiState.isUpdating,
                                            colors = ButtonDefaults.buttonColors(Color(0xFF338111)),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                        ) {
                                            Text("Approve", color = White)
                                        }
                                    }
                                    ActivityStatus.APPROVED, ActivityStatus.ONGOING -> {
                                        if (type == ActivityType.WHEELCHAIR_REQUEST || type == ActivityType.MEDICAL_SERVICE_REQUEST) {
                                            OutlinedButton(
                                                onClick = { showAssignStaffDialog = true },
                                                enabled = !uiState.isUpdating,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                            ) {
                                                Text("Assign Staff")
                                            }
                                        }
                                        if (type == ActivityType.WHEELCHAIR_REQUEST ||
                                            type == ActivityType.MEDICAL_SERVICE_REQUEST ||
                                            type == ActivityType.MEDICAL_TOOLS ||
                                            type == ActivityType.MEDICAL_CHECKUP
                                        ) {
                                            Button(
                                                onClick = { uiState.onEvent(ActivityDetailsEvent.AdminCompleteClicked) },
                                                enabled = !uiState.isUpdating,
                                                colors = ButtonDefaults.buttonColors(Color(0xFF338111)),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                            ) {
                                                Text("Complete Request", color = White)
                                            }
                                        }
                                    }
                                    else -> Unit
                                }
                            }
                        }

                        if (uiState.canCancel) {
                            Button(
                                onClick = {
                                    uiState.onEvent(ActivityDetailsEvent.CancelRequestClicked)
                                },
                                enabled = !uiState.isCancelling,
                                colors = ButtonDefaults.buttonColors(Red),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                if (uiState.isCancelling) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = White
                                    )
                                } else {
                                    Text(
                                        text = "Cancel Request",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (data == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    // Intentionally separate (innerPadding -> Top & Bottom bar pushes)
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .padding(innerPadding)
            ) {
                if (uiState.errorMessage != null) {
                    item {
                        Text(
                            text = uiState.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                item {
                    ActivityDetailHeader(
                        title = data.title,
                        date = data.date,
                        status = data.status,
                        requestId = data.requestId,
                    )
                }

                if (uiState.activityType != ActivityType.MISCONDUCT_REPORT) {
                    item {
                        BannerCard(
                            imagePainter = painterResource(data.bannerResId),
                            contentDescription = data.bannerDescription,
                            modifier = Modifier,
                            backgroundColor = data.bannerBgColor
                        )
                    }
                }

                if (uiState.activityType != ActivityType.LEAVE_OF_ABSENCE &&
                    uiState.activityType != ActivityType.MEDICAL_TOOLS &&
                    uiState.activityType != ActivityType.MEDICINE_REQUEST &&
                    uiState.activityType != ActivityType.MISCONDUCT_REPORT
                ) {
                    item {
                        ActivityProfileCard(
                            title = data.profileTitle,
                            name = data.profileName,
                            userId = data.profileId,
                            imagePainter = painterResource(data.profileResId),
                            modifier = Modifier,
                        )
                    }
                }

                item {
                    ActivityCard(title = "Request Details", modifier = Modifier) {
                        when (val content = data.detailContent) {
                            is ActivityDetailContent.TextDetails -> {
                                TextDetailList(items = content.items)
                            }
                            is ActivityDetailContent.ProductDetails -> {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    ProductDetailList(
                                        products = content.products,
                                        totalPrice = content.totalPrice
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.activityType == ActivityType.LEAVE_OF_ABSENCE && (!data.attachmentUrl.isNullOrBlank() || !data.attachmentName.isNullOrBlank())) {
                    item {
                        val context = LocalContext.current
                        ActivityCard(title = "Evidence Attachment", modifier = Modifier) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = data.attachmentName ?: "Leave of Absence Evidence",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Button(
                                    onClick = {
                                        val url = data.attachmentUrl ?: return@Button
                                        runCatching {
                                            if (url.startsWith("http://") || url.startsWith("https://")) {
                                                val request = DownloadManager.Request(Uri.parse(url))
                                                    .setTitle(data.attachmentName ?: "Leave of Absence Evidence")
                                                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                                    .setDestinationInExternalPublicDir(
                                                        Environment.DIRECTORY_DOWNLOADS,
                                                        data.attachmentName ?: "evidence_${System.currentTimeMillis()}.jpg"
                                                    )
                                                val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                                dm.enqueue(request)
                                            } else {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                context.startActivity(intent)
                                            }
                                        }
                                    },
                                    enabled = !data.attachmentUrl.isNullOrBlank(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Download Evidence")
                                }
                            }
                        }
                    }
                }

                if (uiState.activityType != ActivityType.MISCONDUCT_REPORT) {
                    item {
                        ActivityCard(title = "Activity Progress", modifier = Modifier) {
                            ProgressTracker(steps = data.progressSteps)
                        }
                    }
                }
            }
        }
    }

    if (showRejectDialog) {
        val requiresReason = uiState.activityType != ActivityType.LEAVE_OF_ABSENCE
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("Reject Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Please enter the reason for rejecting this request.")
                    OutlinedTextField(
                        value = rejectReasonInput,
                        onValueChange = { rejectReasonInput = it },
                        label = { Text("Reasoning") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        uiState.onEvent(ActivityDetailsEvent.AdminRejectConfirmed(rejectReasonInput.trim()))
                        showRejectDialog = false
                    },
                    enabled = !requiresReason || rejectReasonInput.isNotBlank()
                ) {
                    Text("Reject", color = Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showAssignStaffDialog) {
        var staffNameInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAssignStaffDialog = false },
            title = { Text("Assign Staff") },
            text = {
                OutlinedTextField(
                    value = staffNameInput,
                    onValueChange = { staffNameInput = it },
                    label = { Text("Staff Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        uiState.onEvent(
                            ActivityDetailsEvent.AdminAssignStaff(
                                staffName = staffNameInput.trim(),
                                staffAvatarUri = null
                            )
                        )
                        showAssignStaffDialog = false
                    },
                    enabled = staffNameInput.isNotBlank()
                ) {
                    Text("Assign")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAssignStaffDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ActivityPreviewA() {
    MultimediaNusantaraClinicTheme {
        ActivityDetailsScreen(
            uiState = ActivityDetailsUIState(
                canCancel = true
            )
        )
    }
}