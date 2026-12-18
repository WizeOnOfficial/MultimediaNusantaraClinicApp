package org.umn.multimedianusantaraclinic.ui.screen.services

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Accessible
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.umn.multimedianusantaraclinic.data.components.ExtraAssistance
import org.umn.multimedianusantaraclinic.ui.theme.Gray
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme
import java.time.LocalTime

@Preview
@Composable
fun WheelchairPreview() {
    MultimediaNusantaraClinicTheme(darkTheme = true) {
        WheelchairAssistanceScreen(
            uiState = WheelchairAssistanceUIState(),

        )
    }
}

@Composable
fun WheelchairAssistanceRoute(
    onBackClick: () -> Unit,
    onSubmitSuccess: () -> Unit,
    viewModel: WheelchairAssistanceVM = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSubmitted) {
        if (uiState.isSubmitted) {
            viewModel.consumeSubmission()
            onSubmitSuccess()
        }
    }

    WheelchairAssistanceScreen(
        uiState = uiState,
        onBackClick = onBackClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WheelchairAssistanceScreen(
    uiState: WheelchairAssistanceUIState,
    onBackClick: () -> Unit = {}
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pickupExpanded by remember { mutableStateOf(false) }
    var destinationExpanded by remember { mutableStateOf(false) }
    var purposeExpanded by remember { mutableStateOf(false) }
    var durationExpanded by remember { mutableStateOf(false) }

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

    if (showTimePicker) {
        val initialTime = remember(uiState.formattedTime) {
            runCatching { LocalTime.parse(uiState.formattedTime) }.getOrDefault(LocalTime.now())
        }
        val timePickerState = rememberTimePickerState(
            initialHour = initialTime.hour,
            initialMinute = initialTime.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select Service Time", fontWeight = FontWeight.Bold) },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        uiState.onTimeSelected(timePickerState.hour, timePickerState.minute)
                        showTimePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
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
                        text = "Wheelchair Assistance",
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
                color = MaterialTheme.colorScheme.background,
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Fill in the details for wheelchair assistance request.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Service Date
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = uiState.formattedDate,
                    onValueChange = {},
                    readOnly = true,
                    enabled = !uiState.isSubmitting,
                    label = { Text("Date (YYYY-MM-DD)") },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Select Date"
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(enabled = !uiState.isSubmitting) { showDatePicker = true }
                )
            }

            // Service Time
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = uiState.formattedTime,
                    onValueChange = {},
                    readOnly = true,
                    enabled = !uiState.isSubmitting,
                    label = { Text("Time (HH:MM)") },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Select Time"
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(enabled = !uiState.isSubmitting) { showTimePicker = true }
                )
            }

            // Pick-up Location
            ExposedDropdownMenuBox(
                expanded = pickupExpanded,
                onExpandedChange = { if (!uiState.isSubmitting) pickupExpanded = !pickupExpanded }
            ) {
                OutlinedTextField(
                    value = uiState.pickupLocation.label,
                    onValueChange = {},
                    readOnly = true,
                    enabled = !uiState.isSubmitting,
                    label = { Text("Pick-up Location") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = pickupExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = pickupExpanded,
                    onDismissRequest = { pickupExpanded = false }
                ) {
                    uiState.availableLocations.forEach { loc ->
                        DropdownMenuItem(
                            text = { Text(loc.label) },
                            onClick = {
                                uiState.onPickupLocationChange(loc)
                                pickupExpanded = false
                            }
                        )
                    }
                }
            }

            // Destination Location
            ExposedDropdownMenuBox(
                expanded = destinationExpanded,
                onExpandedChange = { if (!uiState.isSubmitting) destinationExpanded = !destinationExpanded }
            ) {
                OutlinedTextField(
                    value = uiState.destinationLocation.label,
                    onValueChange = {},
                    readOnly = true,
                    enabled = !uiState.isSubmitting,
                    label = { Text("Destination Location") },
                    isError = uiState.locationError != null,
                    supportingText = uiState.locationError?.let { { Text(it) } },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = destinationExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = destinationExpanded,
                    onDismissRequest = { destinationExpanded = false }
                ) {
                    uiState.availableLocations.forEach { loc ->
                        DropdownMenuItem(
                            text = { Text(loc.label) },
                            onClick = {
                                uiState.onDestinationLocationChange(loc)
                                destinationExpanded = false
                            }
                        )
                    }
                }
            }

            // Purpose of Assistance
            ExposedDropdownMenuBox(
                expanded = purposeExpanded,
                onExpandedChange = { if (!uiState.isSubmitting) purposeExpanded = !purposeExpanded }
            ) {
                OutlinedTextField(
                    value = uiState.purpose.label,
                    onValueChange = {},
                    readOnly = true,
                    enabled = !uiState.isSubmitting,
                    label = { Text("Purpose of Assistance") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = purposeExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = purposeExpanded,
                    onDismissRequest = { purposeExpanded = false }
                ) {
                    uiState.availablePurposes.forEach { purpose ->
                        DropdownMenuItem(
                            text = { Text(purpose.label) },
                            onClick = {
                                uiState.onPurposeChange(purpose)
                                purposeExpanded = false
                            }
                        )
                    }
                }
            }

            // Estimated Duration of Service
            ExposedDropdownMenuBox(
                expanded = durationExpanded,
                onExpandedChange = { if (!uiState.isSubmitting) durationExpanded = !durationExpanded }
            ) {
                OutlinedTextField(
                    value = uiState.estimatedDuration.label,
                    onValueChange = {},
                    readOnly = true,
                    enabled = !uiState.isSubmitting,
                    label = { Text("Estimated Duration of Service") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = durationExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = durationExpanded,
                    onDismissRequest = { durationExpanded = false }
                ) {
                    uiState.availableDurations.forEach { duration ->
                        DropdownMenuItem(
                            text = { Text(duration.label) },
                            onClick = {
                                uiState.onDurationChange(duration)
                                durationExpanded = false
                            }
                        )
                    }
                }
            }

            // Extra Staff Assistance Toggle (Maps to wheelchair_request_details.extra_assistance)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = "Extra Staff Assistance",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Request a clinic staff member to accompany and push the wheelchair.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Gray
                        )
                    }
                    Switch(
                        checked = uiState.extraAssistance == ExtraAssistance.YES,
                        onCheckedChange = uiState.onExtraAssistanceToggle,
                        enabled = !uiState.isSubmitting,
                        colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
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
