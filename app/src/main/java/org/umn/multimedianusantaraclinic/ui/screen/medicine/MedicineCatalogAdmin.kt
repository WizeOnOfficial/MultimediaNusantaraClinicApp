package org.umn.multimedianusantaraclinic.ui.screen.medicine

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image as ImageIcon
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.umn.multimedianusantaraclinic.R
import org.umn.multimedianusantaraclinic.data.local.auth.MedicineCatalog
import org.umn.multimedianusantaraclinic.ui.theme.Gray
import org.umn.multimedianusantaraclinic.ui.theme.Green80
import org.umn.multimedianusantaraclinic.ui.theme.Yellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineCatalogAdminScreen(
    uiState: MedicineUIState,
    onItemClick: (Int) -> Unit = {}
) {
    val filteredMedicines = uiState.filteredMedicines

    var editingMedicine by remember { mutableStateOf<MedicineItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Medicine Catalog (Admin)",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.search_24dp_1f1f1f_fill0_wght400_grad0_opsz24__1_),
                            contentDescription = "Search",
                            tint = Gray,
                            modifier = Modifier.size(22.dp)
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (uiState.searchQuery.isEmpty()) {
                                Text(
                                    text = "Search medicine...",
                                    color = Gray,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            OutlinedTextField(
                                value = uiState.searchQuery,
                                onValueChange = {
                                    uiState.onEvent(MedicineEvent.SearchQueryChanged(it))
                                },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    uiState.onEvent(MedicineEvent.SearchQueryChanged(""))
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear Search",
                                    tint = Gray
                                )
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Medicine Item")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp, start = 16.dp, end = 16.dp)
            ) {
                if (uiState.isLoadingCatalog && filteredMedicines.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                } else if (filteredMedicines.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = uiState.catalogError ?: "No medicines found.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Gray,
                                textAlign = TextAlign.Center
                            )
                            if (uiState.medicines.isEmpty()) {
                                TextButton(
                                    onClick = { uiState.onEvent(MedicineEvent.RefreshCatalog) }
                                ) {
                                    Text("Retry", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    items(
                        items = filteredMedicines.chunked(2),
                        key = { row -> row.joinToString("_") { it.id.toString() } }
                    ) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { item ->
                                Box(modifier = Modifier.weight(1f)) {
                                    MedicineCardAdmin(
                                        item = item,
                                        onClick = { editingMedicine = item }
                                    )
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            if (showAddDialog) {
                AdminMedicineEditorDialog(
                    medicine = null,
                    onDismiss = { showAddDialog = false },
                    onSave = { newItem ->
                        uiState.onEvent(MedicineEvent.SaveMedicineItem(newItem))
                        showAddDialog = false
                    },
                    onDelete = null
                )
            }

            if (editingMedicine != null) {
                AdminMedicineEditorDialog(
                    medicine = editingMedicine,
                    onDismiss = { editingMedicine = null },
                    onSave = { updatedItem ->
                        uiState.onEvent(MedicineEvent.SaveMedicineItem(updatedItem))
                        editingMedicine = null
                    },
                    onDelete = { medId ->
                        uiState.onEvent(MedicineEvent.DeleteMedicineItem(medId))
                        editingMedicine = null
                    }
                )
            }
        }
    }
}

@Composable
fun MedicineCardAdmin(
    item: MedicineItem,
    onClick: () -> Unit
) {
    val isOutOfStock = item.stockStatus == StockStatus.UNAVAILABLE || item.availableQuantity <= 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isOutOfStock) 0.7f else 1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1:1 Square Aspect Ratio Image Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.0f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Green80),
                contentAlignment = Alignment.Center
            ) {
                if (!item.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = item.imageRes),
                        contentDescription = item.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    )
                }

                // Stock Badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = when (item.stockStatus) {
                        StockStatus.AVAILABLE -> MaterialTheme.colorScheme.primary
                        StockStatus.LIMITED -> Yellow
                        StockStatus.UNAVAILABLE -> MaterialTheme.colorScheme.error
                    }
                ) {
                    Text(
                        text = when (item.stockStatus) {
                            StockStatus.AVAILABLE -> "Available (${item.availableQuantity})"
                            StockStatus.LIMITED -> "Limited (${item.availableQuantity})"
                            StockStatus.UNAVAILABLE -> "Habis"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(36.dp)
            )

            Text(
                text = item.price,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Tap to Edit / Manage",
                style = MaterialTheme.typography.labelSmall,
                color = Gray,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
        }
    }
}

@Composable
fun AdminMedicineEditorDialog(
    medicine: MedicineItem?,
    onDismiss: () -> Unit,
    onSave: (MedicineCatalog) -> Unit,
    onDelete: ((Int) -> Unit)?
) {
    var name by remember { mutableStateOf(medicine?.name ?: "") }
    var category by remember { mutableStateOf(medicine?.category ?: "General") }
    var priceStr by remember { mutableStateOf(medicine?.rawPrice?.toString() ?: "10000") }
    var quantityStr by remember { mutableStateOf(medicine?.availableQuantity?.toString() ?: "50") }
    var composition by remember { mutableStateOf(medicine?.composition ?: "") }
    var indication by remember { mutableStateOf(medicine?.indication ?: "") }
    var imageUrl by remember { mutableStateOf(medicine?.imageUrl ?: "") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUrl = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (medicine == null) "Add New Medicine" else "Edit Medicine Item")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.8f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Image Picker Section
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable {
                                photoPickerLauncher.launch(
                                    androidx.activity.result.PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (imageUrl.isNotBlank()) {
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = "Medicine Image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ImageIcon,
                                    contentDescription = "Pick Image",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "Tap to Select Medicine Image",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Gray
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Medicine Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Price (Rp)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = quantityStr,
                    onValueChange = { quantityStr = it },
                    label = { Text("Available Quantity") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = composition,
                    onValueChange = { composition = it },
                    label = { Text("Composition") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )
                OutlinedTextField(
                    value = indication,
                    onValueChange = { indication = it },
                    label = { Text("Indication") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val id = medicine?.id ?: System.currentTimeMillis().toInt()
                    val priceVal = priceStr.toDoubleOrNull() ?: 10000.0
                    val qtyVal = quantityStr.toIntOrNull() ?: 0
                    onSave(
                        MedicineCatalog(
                            medicineId = id,
                            medicineName = name.ifBlank { "New Medicine" },
                            category = category.ifBlank { "General" },
                            composition = composition,
                            indication = indication,
                            price = priceVal,
                            availableQuantity = qtyVal,
                            imageUrl = imageUrl.ifBlank { null }
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (medicine != null && onDelete != null) {
                    TextButton(
                        onClick = { onDelete(medicine.id) },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun MedicineCatalogAdminPreview() {
    org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme {
        MedicineCatalogAdminScreen(
            uiState = MedicineUIState(
                isAdmin = true,
                medicines = listOf(
                    MedicineItem(
                        id = 1,
                        name = "MYLANTA SUSPENSI 150ML",
                        price = "Rp54.406",
                        rawPrice = 54406,
                        availableQuantity = 15,
                        category = "Digestive",
                        stockStatus = StockStatus.AVAILABLE
                    ),
                    MedicineItem(
                        id = 2,
                        name = "PARACETAMOL 500MG",
                        price = "Rp8.500",
                        rawPrice = 8500,
                        availableQuantity = 0,
                        category = "Analgesic",
                        stockStatus = StockStatus.UNAVAILABLE
                    )
                )
            )
        )
    }
}
