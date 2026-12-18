package org.umn.multimedianusantaraclinic.ui.screen.medicine

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import org.umn.multimedianusantaraclinic.ui.theme.Gray
import org.umn.multimedianusantaraclinic.ui.theme.Green40
import org.umn.multimedianusantaraclinic.ui.theme.Green80
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme
import org.umn.multimedianusantaraclinic.ui.theme.Orange
import org.umn.multimedianusantaraclinic.ui.theme.Red40
import org.umn.multimedianusantaraclinic.ui.theme.Yellow

@Composable
fun MedicineDetailRoute(
    medicineId: Int,
    onBackClick: () -> Unit,
    onCartClick: () -> Unit,
    viewModel: MedicineViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MedicineDetailScreen(
        medicineId = medicineId,
        uiState = uiState,
        onBackClick = onBackClick,
        onCartClick = onCartClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineDetailScreen(
    medicineId: Int,
    uiState: MedicineUIState,
    onBackClick: () -> Unit = {},
    onCartClick: () -> Unit = {}
) {
    val medicine = uiState.getMedicine(medicineId)
    val scrollState = rememberScrollState()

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
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Text(
                            text = "Item Detail",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    Box {
                        IconButton(onClick = onCartClick) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Cart",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        if (uiState.cartItemCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-4).dp, y = 4.dp)
                                    .size(18.dp)
                                    .background(MaterialTheme.colorScheme.error, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = uiState.cartItemCount.toString(),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    lineHeight = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        platformStyle = PlatformTextStyle(
                                            includeFontPadding = false
                                        )
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (medicine != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = medicine.price,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Including taxes",
                                style = MaterialTheme.typography.bodySmall,
                                color = Gray
                            )
                        }

                        val isOutOfStock = medicine.stockStatus == StockStatus.UNAVAILABLE ||
                                medicine.availableQuantity <= 0

                        when {
                            isOutOfStock -> {
                                Button(
                                    onClick = {},
                                    enabled = false,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        disabledContainerColor = Gray,
                                        disabledContentColor = Gray
                                    ),
                                    modifier = Modifier
                                        .width(160.dp)
                                        .height(48.dp)
                                ) {
                                    Text(
                                        text = "UNAVAILABLE",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }

                            medicine.isAddedToCart && medicine.quantity > 0 -> {
                                OutlinedButton(
                                    onClick = {
                                        uiState.onEvent(MedicineEvent.RemoveFromCart(medicine))
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.primary,
                                        containerColor = Green80
                                    ),
                                    modifier = Modifier
                                        .width(160.dp)
                                        .height(48.dp)
                                ) {
                                    Text(
                                        text = "ADDED TO CART",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }

                            else -> {
                                Button(
                                    onClick = {
                                        uiState.onEvent(MedicineEvent.AddToCart(medicine))
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .width(160.dp)
                                        .height(48.dp)
                                ) {
                                    Text(
                                        text = "ADD TO CART",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (medicine == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isLoadingCatalog) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                } else {
                    Text(
                        text = "Medicine details not found.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Gray
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Remote Coil AsyncImage with local fallback
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = medicine.imageUrl ?: medicine.imageRes,
                        contentDescription = medicine.name,
                        placeholder = painterResource(id = medicine.imageRes),
                        error = painterResource(id = medicine.imageRes),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(180.dp)
                    )
                }

                // Stock badge
                val badgeBg = when (medicine.stockStatus) {
                    StockStatus.AVAILABLE -> Green80
                    StockStatus.LIMITED -> Yellow
                    StockStatus.UNAVAILABLE -> Red40
                }
                val badgeText = when (medicine.stockStatus) {
                    StockStatus.AVAILABLE -> "Stock available (${medicine.availableQuantity} units)"
                    StockStatus.LIMITED -> "Stock limited (${medicine.availableQuantity} left)"
                    StockStatus.UNAVAILABLE -> "Stock Unavailable"
                }
                val badgeTextColor = when (medicine.stockStatus) {
                    StockStatus.AVAILABLE -> Green40
                    StockStatus.LIMITED -> Orange
                    StockStatus.UNAVAILABLE -> MaterialTheme.colorScheme.error
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = badgeTextColor,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Title
                Text(
                    text = medicine.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                HorizontalDivider(color = Gray, thickness = 1.dp)

                // Composition
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Composition",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = medicine.composition,
                        style = MaterialTheme.typography.bodySmall,
                        color = Gray,
                        lineHeight = 20.sp
                    )
                }

                HorizontalDivider(color = Gray, thickness = 1.dp)

                // Indication
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Indication",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = medicine.indication,
                        style = MaterialTheme.typography.bodySmall,
                        color = Gray,
                        lineHeight = 20.sp
                    )
                }

                HorizontalDivider(color = Gray, thickness = 1.dp)

                // Category
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = medicine.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = Gray
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MedicineDetailPreview() {
    MultimediaNusantaraClinicTheme {

    }
}
