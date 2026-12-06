package org.umn.multimedianusantaraclinic.ui.screen.medicine

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineDetailScreen(
    medicineId: String,
    navController: NavHostController = rememberNavController(),
    viewModel: MedicineViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onCartClick: () -> Unit = {}
) {
    val medicine = viewModel.getMedicine(medicineId) ?: viewModel.medicines.first()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(
                        color = Color(0xFF338111),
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
                                tint = Color.White
                            )
                        }
                        Text(
                            text = "Item Detail",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    IconButton(onClick = onCartClick) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Cart",
                            tint = Color.White
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = medicine.price,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = "Including taxes",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }

                    if (medicine.stockStatus == StockStatus.UNAVAILABLE) {
                        Button(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                disabledContainerColor = Color.LightGray,
                                disabledContentColor = Color.Gray
                            ),
                            modifier = Modifier
                                .width(160.dp)
                                .height(48.dp)
                        ) {
                            Text(
                                text = "UNAVAILABLE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    } else if (medicine.isAddedToCart && medicine.quantity > 0) {
                        OutlinedButton(
                            onClick = {
                                viewModel.removeFromCart(medicine)
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PrimaryGreen),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = PrimaryGreen,
                                containerColor = Color(0xFFF1F8E9)
                            ),
                            modifier = Modifier
                                .width(160.dp)
                                .height(48.dp)
                        ) {
                            Text(
                                text = "ADDED TO CART",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                viewModel.addToCart(medicine)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            modifier = Modifier
                                .width(160.dp)
                                .height(48.dp)
                        ) {
                            Text(
                                text = "ADD TO CART",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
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
                .background(Color.White)
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
//            // Stock badge
//            val badgeBg = when (medicine.stockStatus) {
//                StockStatus.AVAILABLE -> Color(0xFFE8F5E9)
//                StockStatus.LIMITED -> Color(0xFFFFF3E0)
//                StockStatus.UNAVAILABLE -> Color(0xFFFFEBEE)
//            }
//            val badgeText = when (medicine.stockStatus) {
//                StockStatus.AVAILABLE -> "Stock available"
//                StockStatus.LIMITED -> "Stock limited"
//                StockStatus.UNAVAILABLE -> "Stock Unavailable"
//            }
//            val badgeTextColor = when (medicine.stockStatus) {
//                StockStatus.AVAILABLE -> Color(0xFF2E7D32)
//                StockStatus.LIMITED -> Color(0xFFE65100)
//                StockStatus.UNAVAILABLE -> Color(0xFFD32F2F)
//            }
//
//            Box(
//                modifier = Modifier
//                    .clip(RoundedCornerShape(6.dp))
//                    .background(badgeBg)
//                    .padding(horizontal = 10.dp, vertical = 4.dp)
//            ) {
//                Text(
//                    text = badgeText,
//                    color = badgeTextColor,
//                    fontSize = 12.sp,
//                    fontWeight = FontWeight.Bold
//                )
//            }

            // Image (paracetamol.png)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = medicine.imageRes),
                    contentDescription = medicine.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(180.dp)
                )
            }

            // Stock badge
            val badgeBg = when (medicine.stockStatus) {
                StockStatus.AVAILABLE -> Color(0xFFE8F5E9)
                StockStatus.LIMITED -> Color(0xFFFFF3E0)
                StockStatus.UNAVAILABLE -> Color(0xFFFFEBEE)
            }
            val badgeText = when (medicine.stockStatus) {
                StockStatus.AVAILABLE -> "Stock available"
                StockStatus.LIMITED -> "Stock limited"
                StockStatus.UNAVAILABLE -> "Stock Unavailable"
            }
            val badgeTextColor = when (medicine.stockStatus) {
                StockStatus.AVAILABLE -> Color(0xFF2E7D32)
                StockStatus.LIMITED -> Color(0xFFE65100)
                StockStatus.UNAVAILABLE -> Color(0xFFD32F2F)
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
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Title
            Text(
                text = medicine.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            HorizontalDivider(color = Color(0xFFE0E0E0), thickness = 1.dp)

            // Composition
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Composition",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = medicine.composition,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray,
                    lineHeight = 20.sp
                )
            }

            HorizontalDivider(color = Color(0xFFE0E0E0), thickness = 1.dp)

            // Indication
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Indication",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = medicine.indication,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray,
                    lineHeight = 20.sp
                )
            }

            HorizontalDivider(color = Color(0xFFE0E0E0), thickness = 1.dp)

            // Category
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = medicine.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MedicineDetailPreview() {
    MultimediaNusantaraClinicTheme {
        MedicineDetailScreen(medicineId = "med_1")
    }
}
