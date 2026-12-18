package org.umn.multimedianusantaraclinic.ui.screen.services

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.umn.multimedianusantaraclinic.data.local.auth.MedicToolCatalog
import org.umn.multimedianusantaraclinic.ui.theme.Cyan40
import org.umn.multimedianusantaraclinic.ui.theme.Cyan80
import org.umn.multimedianusantaraclinic.ui.theme.Gray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicToolCatalogAdminScreen(
    uiState: MedicToolCatalogUIState,
    onBackClick: () -> Unit = {},
    onSaveTool: (MedicToolCatalog) -> Unit = {},
    onDeleteTool: (Int) -> Unit = {}
) {
    var editingTool by remember { mutableStateOf<MedicToolItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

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
                        text = "Medic Tool Catalog (Admin)",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                IconButton(
                    onClick = uiState.onRefresh,
                    enabled = !uiState.isRefreshing
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh Catalog",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }

            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Medic Tool")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Manage medical tools catalog, quantities, and availability.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Gray
                )
            }

            if (uiState.isRefreshing && uiState.tools.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else if (uiState.tools.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = uiState.errorMessage ?: "No medical tools available in catalog.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Gray
                            )
                            TextButton(onClick = uiState.onRefresh) {
                                Text("Retry", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            } else {
                items(
                    items = uiState.tools,
                    key = { it.id }
                ) { tool ->
                    val isAvailable = tool.availableCount > 0

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (isAvailable) 1f else 0.6f)
                            .clickable { editingTool = tool },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(Cyan80, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = tool.icon,
                                        contentDescription = null,
                                        tint = Cyan40
                                    )
                                }
                                Column {
                                    Text(
                                        text = tool.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = tool.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Gray
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isAvailable) {
                                            "Available: ${tool.availableCount} units"
                                        } else {
                                            "Out of stock"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Tap to Edit / Manage",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Gray,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AdminMedicToolEditorDialog(
                tool = null,
                onDismiss = { showAddDialog = false },
                onSave = { newTool ->
                    onSaveTool(newTool)
                    showAddDialog = false
                },
                onDelete = null
            )
        }

        if (editingTool != null) {
            AdminMedicToolEditorDialog(
                tool = editingTool,
                onDismiss = { editingTool = null },
                onSave = { updatedTool ->
                    onSaveTool(updatedTool)
                    editingTool = null
                },
                onDelete = { toolId ->
                    onDeleteTool(toolId)
                    editingTool = null
                }
            )
        }
    }
}

@Composable
fun AdminMedicToolEditorDialog(
    tool: MedicToolItem?,
    onDismiss: () -> Unit,
    onSave: (MedicToolCatalog) -> Unit,
    onDelete: ((Int) -> Unit)?
) {
    var name by remember { mutableStateOf(tool?.name ?: "") }
    var description by remember { mutableStateOf(tool?.description ?: "") }
    var quantityStr by remember { mutableStateOf(tool?.availableCount?.toString() ?: "10") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (tool == null) "Add New Medic Tool" else "Edit Medic Tool")
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tool Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = quantityStr,
                    onValueChange = { quantityStr = it },
                    label = { Text("Available Quantity") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val id = tool?.id ?: System.currentTimeMillis().toInt()
                    val qtyVal = quantityStr.toIntOrNull() ?: 0
                    onSave(
                        MedicToolCatalog(
                            toolId = id,
                            toolName = name.ifBlank { "New Tool" },
                            description = description,
                            availableQuantity = qtyVal,
                            iconName = tool?.iconName ?: "HomeRepairService"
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
                if (tool != null && onDelete != null) {
                    TextButton(
                        onClick = { onDelete(tool.id) },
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

