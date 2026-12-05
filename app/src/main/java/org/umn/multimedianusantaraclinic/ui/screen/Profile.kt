package org.umn.multimedianusantaraclinic.ui.screen

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.R
import org.umn.multimedianusantaraclinic.ui.theme.Green40
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme
import org.umn.multimedianusantaraclinic.ui.theme.White
import java.io.File
import java.io.FileOutputStream

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun ProfileScreen(
    userName: String = "Andy Edlynson Kadiran",
    userRole: String = "Student",
    email: String = "andy.edlynson@student.umn.ac.id",
    allergies: String = "None",
    physicalConditions: String = "Diabetic, Blind, Immobile",
    emergencyContact: String = "+62 811-1687-828",
    profileImageUri: Uri? = null,
    onProfileImageChange: (Uri?) -> Unit = {},
    onNavigateToSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val prefs = remember { context.getSharedPreferences("umn_clinic_profile", Context.MODE_PRIVATE) }
    var currentAllergies by remember { mutableStateOf(prefs.getString("allergies", allergies) ?: allergies) }
    var currentConditions by remember { mutableStateOf(prefs.getString("physical_conditions", physicalConditions) ?: physicalConditions) }
    var currentEmergencyContact by remember { mutableStateOf(prefs.getString("emergency_contact", emergencyContact) ?: emergencyContact) }

    var showPhotoDialog by remember { mutableStateOf(false) }
    var showEditMedicalDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedUri = saveImageToInternalStorage(context, uri)
            if (savedUri != null) {
                onProfileImageChange(savedUri)
                showPhotoDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Profile picture updated")
                }
            }
        }
    }

    val profilePainter = if (profileImageUri != null) {
        rememberAsyncImagePainter(model = profileImageUri)
    } else {
        rememberVectorPainter(Icons.Default.AccountCircle)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.White
    ) { _ ->
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(50.dp)
            ) {
                // Green Header Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(
                                color = Color(0xFF338111),
                                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                            )
                            .padding(horizontal = 24.dp, vertical = 14.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Text(
                            text = "Account Profile",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Avatar & Name / Role
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF3C3C3C))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showPhotoDialog = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = profilePainter,
                                contentDescription = "Profile Picture",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = userName,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = userRole,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.Gray
                            )
                        }
                    }
                }

                // Account Information header & Edit button
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Account Information",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )

                            TextButton(
                                onClick = { showEditMedicalDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.edit_24dp_1f1f1f_fill0_wght400_grad0_opsz24),
                                    contentDescription = "Edit",
                                    tint = Green40,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Edit",
                                    color = Green40,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        // Card with details
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                ProfileInfoRow(
                                    iconRes = R.drawable.mail_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                    label = "Email Address",
                                    value = email
                                )
                                HorizontalDivider(color = Color(0xFFF0F0F0))
                                ProfileInfoRow(
                                    iconRes = R.drawable.warning_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                    label = "Allergies",
                                    value = currentAllergies
                                )
                                HorizontalDivider(color = Color(0xFFF0F0F0))
                                ProfileInfoRow(
                                    iconRes = R.drawable.conditions_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                    label = "Physical Conditions",
                                    value = currentConditions
                                )
                                HorizontalDivider(color = Color(0xFFF0F0F0))
                                ProfileInfoRow(
                                    iconRes = R.drawable.contact_emergency_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                    label = "Emergency Contact",
                                    value = currentEmergencyContact
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        // Dialog Pratinjau & Ganti Foto Profil
        if (showPhotoDialog) {
            AlertDialog(
                onDismissRequest = { showPhotoDialog = false },
                title = {
                    Text(
                        text = "Profile Picture",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = profilePainter,
                            contentDescription = "Full Profile Picture",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(180.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = userName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Green40,
                            contentColor = White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Change Photo")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPhotoDialog = false }) {
                        Text("Close")
                    }
                }
            )
        }

        // Dialog Edit Medical Information
        if (showEditMedicalDialog) {
            var tempAllergies by remember { mutableStateOf(currentAllergies) }
            var tempConditions by remember { mutableStateOf(currentConditions) }
            var tempEmergency by remember { mutableStateOf(currentEmergencyContact) }

            AlertDialog(
                onDismissRequest = { showEditMedicalDialog = false },
                title = {
                    Text(
                        text = "Edit Account Information",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = tempAllergies,
                            onValueChange = { tempAllergies = it },
                            label = { Text("Allergies") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = tempConditions,
                            onValueChange = { tempConditions = it },
                            label = { Text("Physical Conditions") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = tempEmergency,
                            onValueChange = { tempEmergency = it },
                            label = { Text("Emergency Contact") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            currentAllergies = tempAllergies.ifBlank { "None" }
                            currentConditions = tempConditions.ifBlank { "-" }
                            currentEmergencyContact = tempEmergency.ifBlank { "-" }

                            prefs.edit()
                                .putString("allergies", currentAllergies)
                                .putString("physical_conditions", currentConditions)
                                .putString("emergency_contact", currentEmergencyContact)
                                .apply()

                            showEditMedicalDialog = false
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Information saved")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Green40,
                            contentColor = White
                        )
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditMedicalDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

private fun saveImageToInternalStorage(context: Context, uri: Uri): Uri? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val file = File(context.filesDir, "profile_picture_${System.currentTimeMillis()}.jpg")

        context.filesDir.listFiles()?.forEach { existingFile ->
            if (existingFile.name.startsWith("profile_picture_")) {
                existingFile.delete()
            }
        }

        FileOutputStream(file).use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        inputStream.close()
        Uri.fromFile(file)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Composable
private fun ProfileInfoRow(
    @DrawableRes iconRes: Int,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = Green40,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun PreviewProfileScreen() {
    MultimediaNusantaraClinicTheme {
        ProfileScreen()
    }
}
