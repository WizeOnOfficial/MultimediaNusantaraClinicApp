package org.umn.multimedianusantaraclinic

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import org.umn.multimedianusantaraclinic.data.components.NetworkMonitor
import org.umn.multimedianusantaraclinic.ui.component.OnlineDialog
import org.umn.multimedianusantaraclinic.ui.screen.graph.RootNavigationGraph
import org.umn.multimedianusantaraclinic.ui.theme.MultimediaNusantaraClinicTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject lateinit var networkMonitor: NetworkMonitor
    private val mainVM: MainVM by viewModels()

    private var pendingActivityId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        pendingActivityId = intent?.getStringExtra("client_activity_id")
        splashScreen.setKeepOnScreenCondition {
            mainVM.startState.value is AppStartState.Loading
        }
        enableEdgeToEdge()
        setContent {
            val isDarkTheme by mainVM.isDarkTheme.collectAsStateWithLifecycle()
            val isOnline by networkMonitor.isOnline
                .collectAsStateWithLifecycle(initialValue = true)

            MultimediaNusantaraClinicTheme(darkTheme = isDarkTheme) {
                val startState by mainVM.startState.collectAsStateWithLifecycle()
                val isSessionInvalidated by mainVM.isSessionInvalidated.collectAsStateWithLifecycle()

                // 2. Render RootNavigationGraph once startState is Ready
                when (val state = startState) {
                    AppStartState.Loading -> Unit // Splash screen covers this frame
                    is AppStartState.Ready -> {
                        OnlineDialog(isOnline = isOnline) {
                            val navController = rememberNavController()
                            RootNavigationGraph(
                                navController = navController,
                                pendingActivityId = pendingActivityId,
                                onConsumePendingActivityId = { pendingActivityId = null },
                                startDestination = (startState as AppStartState.Ready).startDestination,
                                accountSetupEmail = (startState as? AppStartState.Ready)?.accountSetupEmail,
                                isSessionInvalidated = isSessionInvalidated,
                                onCompleteIntroduction = {
                                    mainVM.completeIntroduction()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingActivityId = intent.getStringExtra("client_activity_id")
    }
}