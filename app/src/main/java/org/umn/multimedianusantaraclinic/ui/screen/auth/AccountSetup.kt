package org.umn.multimedianusantaraclinic.ui.screen.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.umn.multimedianusantaraclinic.data.UserDatabaseHelper
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSetupScreen(
    email: String = "admin@gmail.com",
    onSetupComplete: () -> Unit = {}
) {
    val context = LocalContext.current
    val dbHelper = remember(context) { UserDatabaseHelper(context) }

    var step by remember { mutableIntStateOf(1) }
    var role by remember { mutableStateOf("") } // "Student" or "Staff"
    var fullName by remember { mutableStateOf("") }
    var major by remember { mutableStateOf("") }
    var batch by remember { mutableStateOf("") }
    var nim by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var bodyConditionsSearch by remember { mutableStateOf("") }
    val selectedConditions = remember { mutableStateListOf<String>() }
    var allergiesSearch by remember { mutableStateOf("") }
    val selectedAllergies = remember { mutableStateListOf<String>() }
    var emergencyContact by remember { mutableStateOf("") }

    val primaryGreen = Color(0xFF338111)

    // Dynamic steps flow:
    // Student: 1:Role -> 2:FullName -> 3:Major -> 4:Batch -> 5:NIM -> 6:BirthDate -> 7:Conditions -> 8:Allergies -> 9:EmergencyContact (Total 9)
    // Staff:   1:Role -> 2:FullName -> 3:BirthDate -> 4:Conditions -> 5:Allergies -> 6:EmergencyContact (Total 6)
    val totalSteps = if (role == "Staff") 6 else 9

    fun getLogicalStep(): Int {
        return if (role == "Staff") {
            when (step) {
                1 -> 1 // Role
                2 -> 2 // Full Name
                3 -> 6 // Birth Date
                4 -> 7 // Conditions
                5 -> 8 // Allergies
                6 -> 9 // Emergency Contact
                else -> 1
            }
        } else {
            step // 1 to 9 for Student
        }
    }

    val logicalStep = getLogicalStep()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                    color = Color.Black,
                    fontSize = 32.sp
                )

                val subtitleText = when (logicalStep) {
                    1 -> "Are you a Student or Staff of the Multimedia Nusantara Group?"
                    2 -> "What is your Full Name?"
                    3 -> "What major are you studying for as a Student of Universitas Multimedia Nusantara?"
                    4 -> "What batch are you in as a Student of Universitas Multimedia Nusantara?"
                    5 -> "What is your NIM as a Student of Universitas Multimedia Nusantara?"
                    6 -> "When is your Birth Date?"
                    7 -> "Setting up your Account! Please select the Body Conditions you currently have."
                    8 -> "We're almost there! Please select the Allergies you have right now."
                    9 -> "One last thing! Please enter your emergency contact for emergency purposes."
                    else -> ""
                }

                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.DarkGray,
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
                when (logicalStep) {
                    1 -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Button(
                                onClick = {
                                    role = "Student"
                                    step++
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("As Student >", fontWeight = FontWeight.Bold, color = Color.White)
                            }

                            Button(
                                onClick = {
                                    role = "Staff"
                                    step++
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("As Staff >", fontWeight = FontWeight.Bold, color = Color.White)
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
                                value = fullName,
                                onValueChange = { fullName = it },
                                placeholder = { Text("Enter your Full Name") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Button(
                                onClick = { if (fullName.isNotBlank()) step++ },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                    3 -> {
                        // Major: Search & Select Input
                        val majors = listOf(
                            "Informatics", "Information Systems", "Visual Communication Design",
                            "Accounting", "Management", "Electrical Engineering", "Civil Engineering",
                            "Architecture", "Journalism", "Public Relations", "Film & Television"
                        )
                        var expanded by remember { mutableStateOf(false) }
                        val filteredMajors = majors.filter { it.contains(major, ignoreCase = true) }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            ExposedDropdownMenuBox(
                                expanded = expanded,
                                onExpandedChange = { expanded = !expanded }
                            ) {
                                OutlinedTextField(
                                    value = major,
                                    onValueChange = { major = it; expanded = true },
                                    placeholder = { Text("Search & Select Major") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(),
                                    singleLine = true
                                )

                                ExposedDropdownMenu(
                                    expanded = expanded && filteredMajors.isNotEmpty(),
                                    onDismissRequest = { expanded = false }
                                ) {
                                    filteredMajors.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option) },
                                            onClick = {
                                                major = option
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = { if (major.isNotBlank()) step++ },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = Color.White)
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
                                    value = batch,
                                    onValueChange = {},
                                    readOnly = true,
                                    placeholder = { Text("Select Batch Year") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(),
                                    singleLine = true
                                )

                                ExposedDropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    batches.forEach { year ->
                                        DropdownMenuItem(
                                            text = { Text(year) },
                                            onClick = {
                                                batch = year
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = { if (batch.isNotBlank()) step++ },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = Color.White)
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
                                value = nim,
                                onValueChange = { input ->
                                    if (input.all { it.isDigit() } && input.length <= 11) {
                                        nim = input
                                        nimError = input.length != 11
                                    }
                                },
                                placeholder = { Text("Type NIM (11 digits)") },
                                isError = nimError,
                                supportingText = {
                                    if (nimError) Text("NIM must be exactly 11 numeric characters", color = Color.Red)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Button(
                                onClick = {
                                    if (nim.length == 11) {
                                        step++
                                    } else {
                                        nimError = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                    6 -> {
                        // Birth Date: Calendar Select Input
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            OutlinedTextField(
                                value = birthDate,
                                onValueChange = { birthDate = it },
                                placeholder = { Text("DD/MM/YYYY") },
                                trailingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Button(
                                onClick = { if (birthDate.isNotBlank()) step++ },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                    7 -> {
                        // Conditions: Search & Select Input
                        val availableConditions = listOf("Diabetes", "Cholesterol", "Hypertension", "Asthma", "Heart Disease", "Epilepsy")
                        val filteredConditions = availableConditions.filter { it.contains(bodyConditionsSearch, ignoreCase = true) }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            OutlinedTextField(
                                value = bodyConditionsSearch,
                                onValueChange = { bodyConditionsSearch = it },
                                placeholder = { Text("Search Conditions") },
                                trailingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            if (selectedConditions.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    selectedConditions.forEach { cond ->
                                        AssistChip(
                                            onClick = { selectedConditions.remove(cond) },
                                            label = { Text(cond) }
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                filteredConditions.forEach { cond ->
                                    val isSelected = selectedConditions.contains(cond)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            if (isSelected) selectedConditions.remove(cond)
                                            else selectedConditions.add(cond)
                                        },
                                        label = { Text(cond) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { step++ },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                    8 -> {
                        // Allergies: Search & Select Input
                        val availableAllergies = listOf("Peanuts", "Fish", "Dairy", "Eggs", "Shellfish", "Soy", "Gluten", "Dust")
                        val filteredAllergies = availableAllergies.filter { it.contains(allergiesSearch, ignoreCase = true) }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            OutlinedTextField(
                                value = allergiesSearch,
                                onValueChange = { allergiesSearch = it },
                                placeholder = { Text("Search Allergies") },
                                trailingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            if (selectedAllergies.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    selectedAllergies.forEach { allergy ->
                                        AssistChip(
                                            onClick = { selectedAllergies.remove(allergy) },
                                            label = { Text(allergy) }
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                filteredAllergies.forEach { allergy ->
                                    val isSelected = selectedAllergies.contains(allergy)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            if (isSelected) selectedAllergies.remove(allergy)
                                            else selectedAllergies.add(allergy)
                                        },
                                        label = { Text(allergy) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { step++ },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                    9 -> {
                        // Emergency Contact: Only accepts space, numbers, -, and + input
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            OutlinedTextField(
                                value = emergencyContact,
                                onValueChange = { input ->
                                    if (input.all { c -> c.isDigit() || c == ' ' || c == '-' || c == '+' }) {
                                        emergencyContact = input
                                    }
                                },
                                placeholder = { Text("Emergency Contact (e.g. +62 812...)") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Button(
                                onClick = {
                                    if (emergencyContact.isNotBlank()) {
                                        dbHelper.updateProfile(
                                            email = email,
                                            role = role,
                                            fullName = fullName,
                                            major = major,
                                            batch = batch,
                                            nim = nim,
                                            birthDate = birthDate,
                                            conditions = selectedConditions.joinToString(", "),
                                            allergies = selectedAllergies.joinToString(", "),
                                            emergencyContact = emergencyContact
                                        )
                                        onSetupComplete()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Text("Confirm", fontWeight = FontWeight.Bold, color = Color.White)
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
                        .background(Color(0xFFE0E0E0))
//                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    repeat(totalSteps) { index ->
                        val active = index < step
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (active) primaryGreen else Color.Transparent)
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
        AccountSetupScreen()
    }
}
