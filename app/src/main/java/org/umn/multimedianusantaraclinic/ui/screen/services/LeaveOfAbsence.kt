package org.umn.multimedianusantaraclinic.ui.screen.services

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.umn.multimedianusantaraclinic.ui.theme.Gray
import java.io.File

@Composable
fun LeaveOfAbsenceRoute(
    onBackClick: () -> Unit,
    onSubmitSuccess: () -> Unit,
    viewModel: LeaveOfAbsenceVM = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSubmitted) {
        if (uiState.isSubmitted) {
            viewModel.consumeSubmission()
            onSubmitSuccess()
        }
    }

    LeaveOfAbsenceScreen(
        uiState = uiState,
        onBackClick = onBackClick
    )
}

private fun Context.queryFileMetadata(uri: Uri): Pair<String?, String?> {
    // Keep read permission alive so AppSyncWorker can still read the file later if offline
    runCatching {
        contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }

    val mimeType = contentResolver.getType(uri)
    var displayName: String? = null
    contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0) displayName = cursor.getString(idx)
        }
    }
    return displayName to mimeType
}

private fun Context.createTempCameraImageUri(): Uri {
    val imagesDir = File(cacheDir, "evidence_captures").apply { mkdirs() }
    val imageFile = File(imagesDir, "capture_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(this, "${packageName}.fileprovider", imageFile)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveOfAbsenceScreen(
    uiState: LeaveOfAbsenceUIState,
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var classExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showAttachmentSourceDialog by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, mime) = context.queryFileMetadata(uri)
            uiState.onAttachmentSelected(uri, name, mime)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val capturedUri = pendingCameraUri
        if (success && capturedUri != null) {
            uiState.onAttachmentSelected(
                capturedUri,
                "absence_photo_${System.currentTimeMillis()}.jpg",
                "image/jpeg"
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        uiState.onDateSelected(datePickerState.selectedDateMillis)
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showAttachmentSourceDialog) {
        AlertDialog(
            onDismissRequest = { showAttachmentSourceDialog = false },
            title = { Text("Upload Evidence", fontWeight = FontWeight.Bold) },
            text = { Text("Choose how you want to attach your medical certificate or supporting document.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAttachmentSourceDialog = false
                        documentPickerLauncher.launch(
                            arrayOf("image/jpeg", "image/png", "application/pdf")
                        )
                    }
                ) {
                    Text("Choose File (PDF / Image)")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAttachmentSourceDialog = false
                        val uri = context.createTempCameraImageUri()
                        pendingCameraUri = uri
                        cameraLauncher.launch(uri)
                    }
                ) {
                    Text("Take Photo")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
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
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Text(
                        text = "Leave of Absence",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = uiState.onSubmitClick,
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = "Submit Request",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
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
                color = Gray
            )

            // Date of Class
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = uiState.formattedDate,
                    onValueChange = {},
                    readOnly = true,
                    enabled = !uiState.isSubmitting,
                    label = { Text("Date of Class (YYYY-MM-DD)") },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Select Date"
                        )
                    },
                    isError = uiState.dateError != null,
                    supportingText = uiState.dateError?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(enabled = !uiState.isSubmitting) { showDatePicker = true }
                )
            }

            // Subject Name
            OutlinedTextField(
                value = uiState.subjectName,
                onValueChange = uiState.onSubjectChange,
                enabled = !uiState.isSubmitting,
                singleLine = true,
                label = { Text("Subject Name") },
                isError = uiState.subjectError != null,
                supportingText = uiState.subjectError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Specific Class (Enum A - G)
            ExposedDropdownMenuBox(
                expanded = classExpanded,
                onExpandedChange = { if (!uiState.isSubmitting) classExpanded = !classExpanded }
            ) {
                OutlinedTextField(
                    value = "Class ${uiState.classSection.name}",
                    onValueChange = {},
                    readOnly = true,
                    enabled = !uiState.isSubmitting,
                    label = { Text("Specific Class") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = classExpanded,
                    onDismissRequest = { classExpanded = false }
                ) {
                    uiState.availableClasses.forEach { section ->
                        DropdownMenuItem(
                            text = { Text("Class ${section.name}") },
                            onClick = {
                                uiState.onClassSectionChange(section)
                                classExpanded = false
                            }
                        )
                    }
                }
            }

            // Reason for Absence
            OutlinedTextField(
                value = uiState.reason,
                onValueChange = uiState.onReasonChange,
                enabled = !uiState.isSubmitting,
                label = { Text("Reason for Absence") },
                isError = uiState.reasonError != null,
                supportingText = uiState.reasonError?.let { { Text(it) } },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )

            // Evidence Attachment Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Text(
                            text = "Evidence Document / Photo",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = uiState.attachmentName ?: "No file chosen (PDF, JPG, PNG)",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (uiState.attachmentUri != null) MaterialTheme.colorScheme.primary else Gray
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (uiState.attachmentUri != null) {
                            IconButton(
                                onClick = uiState.onClearAttachment,
                                enabled = !uiState.isSubmitting
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove attachment",
                                    tint = Gray
                                )
                            }
                        }
                        Button(
                            onClick = { showAttachmentSourceDialog = true },
                            enabled = !uiState.isSubmitting,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(if (uiState.attachmentUri != null) "Change" else "Upload")
                        }
                    }
                }
            }

            if (uiState.submitError != null) {
                Text(
                    text = uiState.submitError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
