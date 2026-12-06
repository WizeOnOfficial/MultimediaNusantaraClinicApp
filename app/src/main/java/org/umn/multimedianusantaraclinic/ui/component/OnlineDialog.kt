package org.umn.multimedianusantaraclinic.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.umn.multimedianusantaraclinic.ui.theme.White

// Inside MainActivity.kt (or ui/common/ConnectivityOverlay.kt)
@Composable
fun OnlineDialog(
    isOnline: Boolean,
    content: @Composable () -> Unit
) {
    // Track whether the user ever went offline during this session
    // so "Back online" does NOT flash on cold app startup
    var wasOffline by remember { mutableStateOf(false) }
    var showBackOnline by remember { mutableStateOf(false) }

    LaunchedEffect(isOnline) {
        if (!isOnline) {
            wasOffline = true
            showBackOnline = false
        } else if (wasOffline) {
            showBackOnline = true
            delay(2500L)
            showBackOnline = false
            wasOffline = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        content()

        // Floating Global Status Pill / Dialog at the top
        AnimatedVisibility(
            visible = !isOnline || showBackOnline,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp, start = 16.dp, end = 16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (!isOnline) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primary,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (!isOnline) Icons.Rounded.WifiOff else Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = if (!isOnline) MaterialTheme.colorScheme.onErrorContainer else White
                    )
                    Text(
                        text = if (!isOnline) {
                            "No internet connection — working offline"
                        } else {
                            "Back online — syncing data"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!isOnline) MaterialTheme.colorScheme.onErrorContainer else White
                    )
                }
            }
        }
    }
}