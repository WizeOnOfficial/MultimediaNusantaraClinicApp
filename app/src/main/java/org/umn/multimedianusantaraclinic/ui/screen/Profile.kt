package org.umn.multimedianusantaraclinic.ui.screen

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.R
import org.umn.multimedianusantaraclinic.data.SessionManager
import org.umn.multimedianusantaraclinic.data.UserDatabaseHelper
import org.umn.multimedianusantaraclinic.ui.theme.Green40
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme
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

    val isPreview = LocalInspectionMode.current

    val dbHelper = remember(context, isPreview) {
        if (!isPreview) {
            try {
                UserDatabaseHelper(context)
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }
    val loggedEmail = if (!isPreview) {
        try {
            SessionManager.getLoggedInEmail(context)
        } catch (_: Exception) {
            ""
        }
    } else {
        ""
    }
    val profile = remember(loggedEmail, dbHelper) {
        if (dbHelper != null && loggedEmail.isNotBlank()) {
            try {
                dbHelper.getUserProfile(loggedEmail)
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }

    val currentFullName = profile?.fullName?.takeIf { it.isNotBlank() } ?: userName
    val roleStr = profile?.role ?: userRole
    val majorStr = profile?.major ?: ""
    val currentRole = if (roleStr.equals("Staff", ignoreCase = true)) "Staff" else if (majorStr.isNotBlank()) "$majorStr Student" else roleStr
    val currentEmail = profile?.email?.takeIf { it.isNotBlank() } ?: email

    val prefs = remember(context, isPreview) {
        if (!isPreview) {
            try {
                context.getSharedPreferences("umn_clinic_profile", Context.MODE_PRIVATE)
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    var localProfileUri by remember {
        mutableStateOf(
            prefs?.getString("profile_image_uri", null)?.let { Uri.parse(it) } ?: profileImageUri
        )
    }

    var currentAllergies by remember { mutableStateOf(profile?.allergies?.takeIf { !it.isNullOrBlank() } ?: prefs?.getString("allergies", allergies) ?: allergies) }
    var currentConditions by remember { mutableStateOf(profile?.conditions?.takeIf { !it.isNullOrBlank() } ?: prefs?.getString("physical_conditions", physicalConditions) ?: physicalConditions) }
    var currentEmergencyContact by remember { mutableStateOf(profile?.emergencyContact?.takeIf { !it.isNullOrBlank() } ?: prefs?.getString("emergency_contact", emergencyContact) ?: emergencyContact) }

    var showPhotoDialog by remember { mutableStateOf(false) }
    var showEditMedicalDialog by remember { mutableStateOf(false) }
    var showCamera by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedUri = saveImageToInternalStorage(context, uri)
            if (savedUri != null) {
                localProfileUri = savedUri
                prefs?.edit()?.putString("profile_image_uri", savedUri.toString())?.apply()
                onProfileImageChange(savedUri)
                showPhotoDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Profile picture updated")
                }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showPhotoDialog = false
            showCamera = true
        } else {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Camera permission is required")
            }
        }
    }

    if (showCamera) {
        CameraXCaptureScreen(
            onImageCaptured = { savedUri ->
                localProfileUri = savedUri
                prefs?.edit()?.putString("profile_image_uri", savedUri.toString())?.apply()
                onProfileImageChange(savedUri)
                showCamera = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Profile picture updated via CameraX")
                }
            },
            onClose = { showCamera = false }
        )
        return
    }

    val profilePainter = if (localProfileUri != null) {
        rememberAsyncImagePainter(model = localProfileUri)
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
                                text = currentFullName,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = currentRole,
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
                                    value = currentEmail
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
                            text = currentFullName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                confirmButton = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Green40),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Pick from Gallery")
                        }
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                    showPhotoDialog = false
                                    showCamera = true
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Green40),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Take Photo (CameraX)")
                        }
                    }
                }
            )
        }

        // Dialog Edit Data Medis (Allergies, Conditions, Emergency Contact)
        if (showEditMedicalDialog) {
            var tempAllergies by remember { mutableStateOf(currentAllergies) }
            var tempConditions by remember { mutableStateOf(currentConditions) }
            var tempEmergency by remember { mutableStateOf(currentEmergencyContact) }

            AlertDialog(
                onDismissRequest = { showEditMedicalDialog = false },
                title = {
                    Text(
                        text = "Edit Medical Information",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = tempAllergies,
                            onValueChange = { tempAllergies = it },
                            label = { Text("Allergies") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = tempConditions,
                            onValueChange = { tempConditions = it },
                            label = { Text("Physical Conditions") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = tempEmergency,
                            onValueChange = { tempEmergency = it },
                            label = { Text("Emergency Contact") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            currentAllergies = tempAllergies
                            currentConditions = tempConditions
                            currentEmergencyContact = tempEmergency
                            prefs?.edit()
                                ?.putString("allergies", tempAllergies)
                                ?.putString("physical_conditions", tempConditions)
                                ?.putString("emergency_contact", tempEmergency)
                                ?.apply()
                            showEditMedicalDialog = false
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Medical information updated successfully")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Green40)
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditMedicalDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }
    }
}

@Composable
fun CameraXCaptureScreen(
    onImageCaptured: (Uri) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProvider = cameraProviderFuture.get()
                val preview = androidx.camera.core.Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                imageCapture = ImageCapture.Builder().build()
                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageCapture
                    )
                } catch (exc: Exception) {
                    exc.printStackTrace()
                }
                previewView
            }
        )

        // Capture Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
        ) {
            Button(
                onClick = {
                    val capture = imageCapture ?: return@Button
                    val photoFile = File(context.filesDir, "profile_picture_${System.currentTimeMillis()}.jpg")
                    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                    capture.takePicture(
                        outputOptions,
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                val savedUri = Uri.fromFile(photoFile)
                                onImageCaptured(savedUri)
                            }
                            override fun onError(exception: ImageCaptureException) {
                                exception.printStackTrace()
                            }
                        }
                    )
                },
                shape = CircleShape,
                modifier = Modifier.size(72.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF338111))
                )
            }
        }

        // Close Button
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close Camera",
                tint = Color.White
            )
        }
    }
}

@Composable
fun ProfileInfoRow(
    @DrawableRes iconRes: Int,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = Green40,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    MultimediaNusantaraClinicTheme {
        ProfileScreen()
    }
}

private fun saveImageToInternalStorage(context: Context, uri: Uri): Uri? {
    try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val file = File(context.filesDir, "profile_picture_${System.currentTimeMillis()}.jpg")
        val outputStream = FileOutputStream(file)
        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()
        return Uri.fromFile(file)
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
}
