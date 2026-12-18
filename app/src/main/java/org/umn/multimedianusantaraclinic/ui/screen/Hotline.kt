package org.umn.multimedianusantaraclinic.ui.screen

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.umn.multimedianusantaraclinic.ui.component.authenticateWithBiometrics
import org.umn.multimedianusantaraclinic.ui.component.triggerEmergencyCall
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme
import org.umn.multimedianusantaraclinic.ui.theme.Red80
import org.umn.multimedianusantaraclinic.ui.theme.White

// 1. Stateful Route — connects ViewModel to Android Context / BiometricPrompt / Dialer Intent
@Composable
fun HotlineRoute(
    viewModel: HotlineViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Trigger BiometricPrompt when requested by ViewModel
    LaunchedEffect(uiState.shouldStartBiometricAuth) {
        if (uiState.shouldStartBiometricAuth) {
            viewModel.onBiometricPromptStarted()
            authenticateWithBiometrics(
                context = context,
                onSuccess = viewModel::onBiometricSuccess,
                onFailure = viewModel::onBiometricFailure
            )
        }
    }

    // Launch Phone Dialer once biometric verification succeeds
    LaunchedEffect(uiState.shouldLaunchDialer) {
        if (uiState.shouldLaunchDialer) {
            viewModel.onDialerLaunched()
            triggerEmergencyCall(context = context, phoneNumber = uiState.phoneNumber)
        }
    }

    HotlineScreen(
        uiState = uiState,
        onShortClick = viewModel::onShortClick,
        onLongClick = viewModel::onLongClick
    )
}

// 2. Stateless Screen — pure UI, zero Context or ViewModel references
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HotlineScreen(
    uiState: HotlineUIState,
    onShortClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Press and Hold to call Emergency Hotline",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(Red80)
                .combinedClickable(
                    onClick = onShortClick,
                    onLongClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Phone,
                contentDescription = "Emergency Call",
                tint = White,
                modifier = Modifier.size(64.dp)
            )
        }

        uiState.errorMessage?.let { message ->
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HotlineScreenPreview() {
    MultimediaNusantaraClinicTheme {

    }
}