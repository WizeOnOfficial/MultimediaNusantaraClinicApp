package org.umn.multimedianusantaraclinic.ui.screen.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.umn.multimedianusantaraclinic.ui.theme.Black
import org.umn.multimedianusantaraclinic.ui.theme.Gray
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme
import org.umn.multimedianusantaraclinic.ui.theme.White
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AccountSetupRoute(
    email: String,
    onSetupComplete: () -> Unit,
    onBackToSignIn: () -> Unit,
    viewModel: AccountSetupVM = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSetupComplete) {
        if (uiState.isSetupComplete) {
            viewModel.consumeNavigation()
            onSetupComplete()
        }
    }

    LaunchedEffect(uiState.isSignedOut) {
        if (uiState.isSignedOut) {
            viewModel.consumeSignOutNavigation()
            onBackToSignIn()
        }
    }

    BackHandler(enabled = true) {
        viewModel.onBackPressed()
    }

    AccountSetupScreen(
        uiState = uiState,
        onDismissExitDialog = viewModel::dismissExitDialog,
        onConfirmExitToSignIn = viewModel::confirmExitToSignIn,
        onSelectRole = viewModel::selectRole,
        onNameChanged = viewModel::onNameChanged,
        onMajorChanged = viewModel::onMajorChanged,
        onBatchYearChanged = viewModel::onBatchYearChanged,
        onNimChanged = viewModel::onNimChanged,
        onBirthDateSelected = viewModel::onBirthDateSelected,
        onConditionSearchChanged = viewModel::onConditionSearchChanged,
        onAddCondition = viewModel::addCondition,
        onRemoveCondition = viewModel::removeCondition,
        onAllergySearchChanged = viewModel::onAllergySearchChanged,
        onAddAllergy = viewModel::addAllergy,
        onRemoveAllergy = viewModel::removeAllergy,
        onPhoneChanged = viewModel::onPhoneChanged,
        onNextStep = viewModel::nextStep,
        onSubmit = { viewModel.submitAccountSetup(fallbackEmail = email) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSetupScreen(
    uiState: AccountSetupUIState,
    onDismissExitDialog: () -> Unit,
    onConfirmExitToSignIn: () -> Unit,
    onSelectRole: (String) -> Unit,
    onNameChanged: (String) -> Unit,
    onMajorChanged: (String) -> Unit,
    onBatchYearChanged: (String) -> Unit,
    onNimChanged: (String) -> Unit,
    onBirthDateSelected: (Long) -> Unit,
    onConditionSearchChanged: (String) -> Unit,
    onAddCondition: (String) -> Unit,
    onRemoveCondition: (String) -> Unit,
    onAllergySearchChanged: (String) -> Unit,
    onAddAllergy: (String) -> Unit,
    onRemoveAllergy: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onNextStep: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    if (uiState.showExitDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isSubmitting) onDismissExitDialog()
            },
            properties = DialogProperties(
                dismissOnBackPress = !uiState.isSubmitting,
                dismissOnClickOutside = !uiState.isSubmitting
            ),
            title = {
                Text(
                    text = "Leave Account Setup?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Your profile setup is not finished yet. If you return to Sign In, your progress will be canceled!"
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismissExitDialog,
                    enabled = !uiState.isSubmitting
                ) {
                    Text("Continue", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onConfirmExitToSignIn,
                    enabled = !uiState.isSubmitting
                ) {
                    Text(
                        text = "Exit Setup",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Section (Title & Subtitle)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Account Set-up",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 32.sp
                )

                val subtitleText = when (uiState.logicalStep) {
                    1 -> "Are you a Student or Staff of the Multimedia Nusantara Group?"
                    2 -> "What is your Full Name?"
                    3 -> "What major are you studying for as a Student of Universitas Multimedia Nusantara?"
                    4 -> "What batch are you in as a Student of Universitas Multimedia Nusantara?"
                    5 -> "What is your NIM as a Student of Universitas Multimedia Nusantara?"
                    6 -> "Please enter in your Birth Date."
                    7 -> "Setting up your Account! Please select the Body Conditions you currently have."
                    8 -> "We're almost there! Please select the Allergies you currently have."
                    9 -> "One last thing! Please enter your emergency contact for emergency purposes."
                    else -> ""
                }

                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )
            }

            // Middle Content (Inputs / Buttons depending on logicalStep)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                when (uiState.logicalStep) {
                    1 -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Button(
                                onClick = { onSelectRole("Student") },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("As Student >", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                            }

                            Button(
                                onClick = { onSelectRole("Staff") },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("As Staff >", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }

                    2 -> {
                        // Full Name
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            OutlinedTextField(
                                value = uiState.name,
                                onValueChange = onNameChanged,
                                placeholder = { Text("Enter your Full Name") },
                                isError = uiState.nameError != null,
                                supportingText = uiState.nameError?.let { { Text(it) } },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        onNextStep()
                                    }
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    onNextStep()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }

                    3 -> {
                        var expanded by remember { mutableStateOf(false) }
                        val filteredMajors = uiState.availableMajors.filter {
                            it.contains(uiState.major, ignoreCase = true)
                        }
                        val isMenuExpanded = expanded && filteredMajors.isNotEmpty()

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            ExposedDropdownMenuBox(
                                expanded = expanded,
                                onExpandedChange = { expanded = !expanded }
                            ) {
                                OutlinedTextField(
                                    value = uiState.major,
                                    onValueChange = {
                                        onMajorChanged(it)
                                        expanded = true
                                    },
                                    placeholder = { Text("Search & Select Major") },
                                    isError = uiState.majorError != null,
                                    supportingText = uiState.majorError?.let { { Text(it) } },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = isMenuExpanded)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(
                                            ExposedDropdownMenuAnchorType.PrimaryEditable,
                                            true
                                        ),
                                    singleLine = true
                                )

                                ExposedDropdownMenu(
                                    expanded = isMenuExpanded,
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.heightIn(max = 320.dp)
                                ) {
                                    filteredMajors.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option) },
                                            onClick = {
                                                onMajorChanged(option)
                                                expanded = false
                                                focusManager.clearFocus()
                                            }
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    onNextStep()
                                },
                                colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }

                    4 -> {
                        // Batch: Scroll & Select Year Input
                        val batches = listOf("2021", "2022", "2023", "2024", "2025", "2026")
                        var expanded by remember { mutableStateOf(false) }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            ExposedDropdownMenuBox(
                                expanded = expanded,
                                onExpandedChange = { expanded = !expanded }
                            ) {
                                OutlinedTextField(
                                    value = uiState.batchYear,
                                    onValueChange = {},
                                    readOnly = true,
                                    placeholder = { Text("Select Batch Year") },
                                    isError = uiState.batchYearError != null,
                                    supportingText = uiState.batchYearError?.let { { Text(it) } },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                                    singleLine = true
                                )

                                ExposedDropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.heightIn(max = 320.dp)
                                ) {
                                    batches.forEach { year ->
                                        DropdownMenuItem(
                                            text = { Text(year) },
                                            onClick = {
                                                onBatchYearChanged(year)
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = onNextStep,
                                colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }

                    5 -> {
                        // NIM: Type input, exactly 11 number characters
                        var nimError by remember { mutableStateOf(false) }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            OutlinedTextField(
                                value = uiState.nim,
                                onValueChange = onNimChanged,
                                placeholder = { Text("Type NIM (11 digits)") },
                                isError = uiState.nimError != null,
                                supportingText = uiState.nimError?.let {
                                    {
                                        Text(
                                            text = it,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    onNextStep()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }

                    6 -> {
                        // Birth Date: Material 3 DatePickerDialog
                        var showDatePicker by remember { mutableStateOf(false) }
                        val datePickerState = rememberDatePickerState(
                            initialSelectedDateMillis = uiState.birthDateMillis
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            OutlinedTextField(
                                value = uiState.formattedBirthDate,
                                onValueChange = {},
                                enabled = false,
                                readOnly = true,
                                placeholder = { Text("Select your Birth Date") },
                                isError = uiState.birthDateError != null,
                                supportingText = uiState.birthDateError?.let { { Text(it) } },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = "Select Date"
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = if (uiState.birthDateError != null) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    },
                                    disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledSupportingTextColor = MaterialTheme.colorScheme.error
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showDatePicker = true },
                                singleLine = true
                            )

                            if (showDatePicker) {
                                DatePickerDialog(
                                    onDismissRequest = { showDatePicker = false },
                                    confirmButton = {
                                        TextButton(
                                            onClick = {
                                                datePickerState.selectedDateMillis?.let(
                                                    onBirthDateSelected
                                                )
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

                            Button(
                                onClick = onNextStep,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }

                    7 -> {
                        // Body Conditions: Search & Select from Room/Supabase Catalog
                        var expanded by remember { mutableStateOf(false) }
                        val filteredConditions = uiState.availableConditions.filter {
                            it.contains(uiState.conditionSearch, ignoreCase = true) &&
                                    it !in uiState.selectedConditions
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ExposedDropdownMenuBox(
                                expanded = expanded && uiState.conditionSearch.isNotBlank() && filteredConditions.isNotEmpty(),
                                onExpandedChange = { expanded = !expanded }
                            ) {
                                OutlinedTextField(
                                    value = uiState.conditionSearch,
                                    onValueChange = {
                                        onConditionSearchChanged(it)
                                        expanded = it.isNotBlank()
                                    },
                                    placeholder = { Text("Search & Select Conditions") },
                                    trailingIcon = {
                                        Icon(
                                            Icons.Default.Search,
                                            contentDescription = null
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(
                                            ExposedDropdownMenuAnchorType.PrimaryEditable,
                                            true
                                        ),
                                    singleLine = true
                                )

                                ExposedDropdownMenu(
                                    expanded = expanded && uiState.conditionSearch.isNotBlank() && filteredConditions.isNotEmpty(),
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.heightIn(max = 160.dp)
                                ) {
                                    filteredConditions.forEach { cond ->
                                        DropdownMenuItem(
                                            text = { Text(cond) },
                                            onClick = {
                                                onAddCondition(cond)
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            if (uiState.selectedConditions.isNotEmpty()) {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uiState.selectedConditions.forEach { cond ->
                                        AssistChip(
                                            onClick = { onRemoveCondition(cond) },
                                            label = { Text(cond) },
                                            trailingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Remove $cond",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    onNextStep()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }

                    8 -> {
                        // Allergies: Search & Select from Room/Supabase Catalog
                        var expanded by remember { mutableStateOf(false) }
                        val filteredAllergies = uiState.availableAllergies.filter {
                            it.contains(uiState.allergySearch, ignoreCase = true) &&
                                    it !in uiState.selectedAllergies
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ExposedDropdownMenuBox(
                                expanded = expanded && uiState.allergySearch.isNotBlank() && filteredAllergies.isNotEmpty(),
                                onExpandedChange = { expanded = !expanded }
                            ) {
                                OutlinedTextField(
                                    value = uiState.allergySearch,
                                    onValueChange = {
                                        onAllergySearchChanged(it)
                                        expanded = it.isNotBlank()
                                    },
                                    placeholder = { Text("Search & Select Allergies") },
                                    trailingIcon = {
                                        Icon(
                                            Icons.Default.Search,
                                            contentDescription = null
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(
                                            ExposedDropdownMenuAnchorType.PrimaryEditable,
                                            true
                                        ),
                                    singleLine = true
                                )

                                ExposedDropdownMenu(
                                    expanded = expanded && uiState.allergySearch.isNotBlank() && filteredAllergies.isNotEmpty(),
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.heightIn(max = 160.dp)
                                ) {
                                    filteredAllergies.forEach { allergy ->
                                        DropdownMenuItem(
                                            text = { Text(allergy) },
                                            onClick = {
                                                onAddAllergy(allergy)
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            if (uiState.selectedAllergies.isNotEmpty()) {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uiState.selectedAllergies.forEach { allergy ->
                                        AssistChip(
                                            onClick = { onRemoveAllergy(allergy) },
                                            label = { Text(allergy) },
                                            trailingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Remove $allergy",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    onNextStep()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }

                    9 -> {
                        // Emergency Contact & Final Submit
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            OutlinedTextField(
                                value = uiState.phone,
                                onValueChange = onPhoneChanged,
                                enabled = !uiState.isSubmitting,
                                placeholder = { Text("Emergency Contact (e.g. +62 812...)") },
                                isError = uiState.phoneError != null,
                                supportingText = uiState.phoneError?.let { { Text(it) } },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Phone,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        if (!uiState.isSubmitting) onSubmit()
                                    }
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            if (uiState.errorMessage != null) {
                                Text(
                                    text = uiState.errorMessage,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    onSubmit()
                                },
                                enabled = !uiState.isSubmitting,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                if (uiState.isSubmitting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Text(
                                        "Confirm",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Progress Bar (dynamic segments)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    repeat(uiState.totalSteps) { index ->
                        val active = index < uiState.step
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AccountSetupPreview() {
    MultimediaNusantaraClinicTheme {
        AccountSetupScreen(
            uiState = AccountSetupUIState(step = 1),
            onDismissExitDialog = {},
            onConfirmExitToSignIn = {},
            onSelectRole = {},
            onNameChanged = {},
            onMajorChanged = {},
            onBatchYearChanged = {},
            onNimChanged = {},
            onBirthDateSelected = {},
            onConditionSearchChanged = {},
            onAddCondition = {},
            onRemoveCondition = {},
            onAllergySearchChanged = {},
            onAddAllergy = {},
            onRemoveAllergy = {},
            onPhoneChanged = {},
            onNextStep = {},
            onSubmit = {}
        )
    }
}
