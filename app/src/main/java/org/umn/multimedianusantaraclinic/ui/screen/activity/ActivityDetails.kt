package org.umn.multimedianusantaraclinic.ui.screen

import android.annotation.SuppressLint
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.umn.multimedianusantaraclinic.ui.component.activity.ActivityCard
import org.umn.multimedianusantaraclinic.ui.component.activity.ActivityDetailHeader
import org.umn.multimedianusantaraclinic.ui.component.activity.ActivityProfileCard
import org.umn.multimedianusantaraclinic.ui.component.activity.BannerCard
import org.umn.multimedianusantaraclinic.ui.component.activity.DetailItem
import org.umn.multimedianusantaraclinic.ui.component.activity.ProductDetailList
import org.umn.multimedianusantaraclinic.ui.component.activity.ProductItem
import org.umn.multimedianusantaraclinic.ui.component.activity.ProgressTracker
import org.umn.multimedianusantaraclinic.ui.component.activity.TextDetailList
import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityDetailsEvent
import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityDetailsUIState
import org.umn.multimedianusantaraclinic.ui.screen.activity.ActivityDetailsVM
import org.umn.multimedianusantaraclinic.ui.theme.Green80
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme
import org.umn.multimedianusantaraclinic.ui.theme.Red
import org.umn.multimedianusantaraclinic.ui.theme.White
sealed interface ActivityDetailContent {
    data class TextDetails(
        val items: List<DetailItem>
    ) : ActivityDetailContent

    data class ProductDetails(
        val products: List<ProductItem>,
        val totalPrice: String
    ) : ActivityDetailContent
}

@Composable
fun ActivityDetailsRoute(
    onBackClick: () -> Unit,
    onReportIssueClick: () -> Unit = {},
    viewModel: ActivityDetailsVM = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.showCancelConfirmDialog) {
        AlertDialog(
            onDismissRequest = { uiState.onEvent(ActivityDetailsEvent.DismissCancelDialog) },
            title = {
                Text(
                    text = "Cancel Request?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Are you sure you want to cancel this request? Any reserved tools or medicines will be returned to clinic stock.")
            },
            confirmButton = {
                TextButton(
                    onClick = { uiState.onEvent(ActivityDetailsEvent.ConfirmCancelRequest) }
                ) {
                    Text(
                        text = "Yes, Cancel",
                        color = Red,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { uiState.onEvent(ActivityDetailsEvent.DismissCancelDialog) }
                ) {
                    Text("Keep Request")
                }
            }
        )
    }

    ActivityDetailsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onReportIssueClick = onReportIssueClick
    )
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityDetailsScreen(
    uiState: ActivityDetailsUIState,
    onBackClick: () -> Unit = {},
    onReportIssueClick: () -> Unit = {}
) {
    val data = uiState.detailData

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Activity Details",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .wrapContentSize()
                            .padding(start = 8.dp, end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back Button"
                        )
                    }
                },
                modifier = Modifier.padding(0.dp)
            )
        },
        bottomBar = {
            if (data != null) {
                Surface(
                    modifier = Modifier.wrapContentHeight(),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReportIssueClick,
                            enabled = !uiState.isCancelling,
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Report an issue", style = MaterialTheme.typography.bodyLarge)
                        }

                        if (uiState.canCancel) {
                            Button(
                                onClick = {
                                    uiState.onEvent(ActivityDetailsEvent.CancelRequestClicked)
                                },
                                enabled = !uiState.isCancelling,
                                colors = ButtonDefaults.buttonColors(Red),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                if (uiState.isCancelling) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = White
                                    )
                                } else {
                                    Text(
                                        text = "Cancel Request",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (data == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    // Intentionally separate (innerPadding -> Top & Bottom bar pushes)
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .padding(innerPadding)
            ) {
                if (uiState.errorMessage != null) {
                    item {
                        Text(
                            text = uiState.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                item {
                    ActivityDetailHeader(
                        title = data.title,
                        date = data.date,
                        status = data.status,
                        requestId = data.requestId,
                    )
                }

                item {
                    BannerCard(
                        imagePainter = painterResource(data.bannerResId),
                        contentDescription = data.bannerDescription,
                        modifier = Modifier,
                        backgroundColor = data.bannerBgColor
                    )
                }

                item {
                    ActivityProfileCard(
                        title = data.profileTitle,
                        name = data.profileName,
                        userId = data.profileId,
                        imagePainter = painterResource(data.profileResId),
                        modifier = Modifier,
                    )
                }

                item {
                    ActivityCard(title = "Request Details", modifier = Modifier) {
                        when (val content = data.detailContent) {
                            is ActivityDetailContent.TextDetails -> {
                                TextDetailList(items = content.items)
                            }
                            is ActivityDetailContent.ProductDetails -> {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    ProductDetailList(
                                        products = content.products,
                                        totalPrice = content.totalPrice
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    ActivityCard(title = "Activity Progress", modifier = Modifier) {
                        ProgressTracker(steps = data.progressSteps)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ActivityPreviewA() {
    MultimediaNusantaraClinicTheme {
        ActivityDetailsScreen(
            uiState = ActivityDetailsUIState(
                canCancel = true
            )
        )
    }
}