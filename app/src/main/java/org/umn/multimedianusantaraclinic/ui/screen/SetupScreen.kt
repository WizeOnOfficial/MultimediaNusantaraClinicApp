package org.umn.multimedianusantaraclinic.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.multimedianusantaraclinic.data.UserType
import org.umn.multimedianusantaraclinic.ui.theme.Black
import org.umn.multimedianusantaraclinic.ui.theme.Green40
import org.umn.multimedianusantaraclinic.ui.theme.Green80
import org.umn.multimedianusantaraclinic.ui.theme.White
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private const val NIM_LENGTH = 11

private val MAJORS = listOf(
    "Informatics", "Information Systems", "Computer Engineering", "Electrical Engineering",
    "Engineering Physics", "Management", "Accounting", "Communication Science", "Journalism",
    "Visual Communication Design", "Architecture", "Film and Animation", "Hospitality"
)
private val CONDITION_OPTIONS = listOf(
    "Diabetes", "Cholesterol", "Hypertension", "Asthma", "Heart Disease",
    "Epilepsy", "Migraine", "Anemia", "Gastritis"
)
private val ALLERGY_OPTIONS = listOf(
    "Peanuts", "Fish", "Shellfish", "Eggs", "Milk", "Soy", "Wheat",
    "Tree Nuts", "Dust", "Pollen", "Penicillin"
)

@Composable
fun SetupScreen(
    onFinished: () -> Unit,
    viewModel: SetupViewModel = viewModel()
) {
    val data = viewModel.data
    val progress = viewModel.progress

    BackHandler(enabled = viewModel.stepIndex > 0) { viewModel.back() }

    Box(modifier = Modifier.fillMaxSize()) {
        when (viewModel.currentStep) {
            SetupStep.ROLE -> SetupLayout(
                subtitle = "Are you a Student or Staff of the Multimedia Nusantara Group?",
                progress = progress
            ) {
                RoleButton("As Student") {
                    viewModel.update { copy(userType = UserType.STUDENT) }
                    viewModel.next(onFinished)
                }
                Spacer(Modifier.height(16.dp))
                RoleButton("As Staff") {
                    viewModel.update { copy(userType = UserType.STAFF) }
                    viewModel.next(onFinished)
                }
            }

            SetupStep.MAJOR -> SetupLayout(
                subtitle = "What major are you studying for as a Student of Universitas Multimedia Nusantara?",
                progress = progress
            ) {
                DropdownField(data.major, "Select Major", MAJORS) { m ->
                    viewModel.update { copy(major = m) }
                }
                Spacer(Modifier.height(16.dp))
                ConfirmButton(enabled = data.major.isNotBlank()) { viewModel.next(onFinished) }
            }

            SetupStep.BATCH -> {
                val thisYear = LocalDate.now().year
                val batches = (thisYear downTo thisYear - 7).map { it.toString() }
                SetupLayout(
                    subtitle = "What batch are you in as a Student of Universitas Multimedia Nusantara?",
                    progress = progress
                ) {
                    DropdownField(data.batch, "Select Batch", batches) { b ->
                        viewModel.update { copy(batch = b) }
                    }
                    Spacer(Modifier.height(16.dp))
                    ConfirmButton(enabled = data.batch.isNotBlank()) { viewModel.next(onFinished) }
                }
            }

            SetupStep.NIM -> SetupLayout(
                subtitle = "What is your NIM as a Student of Universitas Multimedia Nusantara?",
                progress = progress
            ) {
                SetupTextField(data.nim, "Type NIM", KeyboardType.Number) { v ->
                    if (v.all(Char::isDigit) && v.length <= NIM_LENGTH) {
                        viewModel.update { copy(nim = v) }
                    }
                }
                Spacer(Modifier.height(16.dp))
                ConfirmButton(enabled = data.nim.length == NIM_LENGTH) { viewModel.next(onFinished) }
            }

            SetupStep.BIRTH_DATE -> SetupLayout(
                subtitle = "When is your Birth Date?",
                progress = progress
            ) {
                DateField(data.birthDate, "Select your Birth Date") { iso ->
                    viewModel.update { copy(birthDate = iso) }
                }
                Spacer(Modifier.height(16.dp))
                ConfirmButton(enabled = data.birthDate.isNotBlank()) { viewModel.next(onFinished) }
            }

            SetupStep.CONDITIONS -> SetupLayout(
                subtitle = "Setting up your Account! Please select the Body Conditions you currently have.",
                progress = progress
            ) {
                TagPicker(
                    placeholder = "Search Conditions",
                    options = CONDITION_OPTIONS,
                    selected = data.healthConditions,
                    onAdd = { c -> viewModel.update { copy(healthConditions = healthConditions + c) } },
                    onRemove = { c -> viewModel.update { copy(healthConditions = healthConditions - c) } }
                )
                Spacer(Modifier.height(16.dp))
                ConfirmButton { viewModel.next(onFinished) }   // optional step
            }

            SetupStep.ALLERGIES -> SetupLayout(
                subtitle = "We're almost there! Please select the Allergies you have right now.",
                progress = progress
            ) {
                TagPicker(
                    placeholder = "Search Conditions",
                    options = ALLERGY_OPTIONS,
                    selected = data.allergies,
                    onAdd = { a -> viewModel.update { copy(allergies = allergies + a) } },
                    onRemove = { a -> viewModel.update { copy(allergies = allergies - a) } }
                )
                Spacer(Modifier.height(16.dp))
                ConfirmButton { viewModel.next(onFinished) }   // optional step
            }

            SetupStep.EMERGENCY -> SetupLayout(
                subtitle = "One last thing! Please enter your emergency contact for emergency purposes.",
                progress = progress
            ) {
                SetupTextField(data.emergencyContact, "Emergency Contact", KeyboardType.Phone) { v ->
                    if (v.all { it.isDigit() || it == '+' } && v.length <= 15) {
                        viewModel.update { copy(emergencyContact = v) }
                    }
                }
                Spacer(Modifier.height(16.dp))
                ConfirmButton(enabled = data.emergencyContact.count { it.isDigit() } >= 8) {
                    viewModel.next(onFinished)
                }
            }
        }
        if (viewModel.stepIndex > 0) {
            IconButton(
                onClick = { viewModel.back() },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
        }
    }
}

@Composable
private fun SetupLayout(
    subtitle: String,
    progress: Float,
    content: @Composable ColumnScope.() -> Unit
) {
    val animated by animateFloatAsState(progress, label = "setupProgress")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.weight(1f))
        Text("Account Set-up", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.weight(1.2f))

        content()

        Spacer(Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(160.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(Green80)
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animated)
                    .background(Green40)
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun RoleButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Green40, contentColor = White),
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) {
        Text(label)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
}

@Composable
private fun ConfirmButton(enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Green40, contentColor = White),
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) {
        Text("Confirm")
    }
}

@Composable
private fun SetupTextField(
    value: String,
    placeholder: String,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun DropdownField(
    value: String,
    placeholder: String,
    options: List<String>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            placeholder = { Text(placeholder) },
            trailingIcon = { Icon(Icons.Default.Menu, contentDescription = null) },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        )
        // Transparent layer so a tap anywhere on the field opens the menu
        Box(Modifier.matchParentSize().clickable { expanded = true })

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(isoDate: String, placeholder: String, onDateSelected: (String) -> Unit) {
    var showPicker by remember { mutableStateOf(false) }
    val display = remember(isoDate) {
        if (isoDate.isBlank()) "" else
            LocalDate.parse(isoDate).format(DateTimeFormatter.ofPattern("d MMM yyyy"))
    }

    Box {
        OutlinedTextField(
            value = display,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            placeholder = { Text(placeholder) },
            trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable { showPicker = true })
    }

    if (showPicker) {
        val state = rememberDatePickerState(
            yearRange = 1940..LocalDate.now().year,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) =
                    utcTimeMillis <= System.currentTimeMillis()   // no future dates
            }
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { ms ->
                        onDateSelected(
                            Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate().toString()
                        )
                    }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagPicker(
    placeholder: String,
    options: List<String>,
    selected: List<String>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val q = query.trim()

    val matches = if (q.isEmpty()) emptyList() else options.filter { opt ->
        opt.contains(q, ignoreCase = true) && selected.none { it.equals(opt, ignoreCase = true) }
    }.take(4)
    val canAddCustom = q.isNotEmpty() &&
            options.none { it.equals(q, ignoreCase = true) } &&
            selected.none { it.equals(q, ignoreCase = true) }

    OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = { Text(placeholder) },
        singleLine = true,
        trailingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    )

    if (matches.isNotEmpty() || canAddCustom) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
        ) {
            Column {
                matches.forEach { option ->
                    SuggestionRow(option) { onAdd(option); query = "" }
                }
                if (canAddCustom) {
                    SuggestionRow("Add \"$q\"") {
                        onAdd(q.replaceFirstChar { it.uppercase() })
                        query = ""
                    }
                }
            }
        }
    }

    if (selected.isNotEmpty()) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            selected.forEach { tag -> TagChip(tag) { onRemove(tag) } }
        }
    }
}

@Composable
private fun SuggestionRow(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

@Composable
private fun TagChip(text: String, onRemove: () -> Unit) {
    Surface(shape = RoundedCornerShape(8.dp), color = Green80) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text, style = MaterialTheme.typography.labelMedium, color = Black)
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove $text",
                tint = Black,
                modifier = Modifier.size(14.dp).clickable(onClick = onRemove)
            )
        }
    }
}