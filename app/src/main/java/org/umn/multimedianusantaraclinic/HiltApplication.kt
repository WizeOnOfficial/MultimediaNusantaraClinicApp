package org.umn.multimedianusantaraclinic

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.HiltAndroidApp
import jakarta.inject.Inject
import org.umn.multimedianusantaraclinic.data.repository.ActivityRealtimeSyncManager
import org.umn.multimedianusantaraclinic.notification.ClinicNotificationHelper
import org.umn.multimedianusantaraclinic.ui.screen.SettingsVM

@HiltAndroidApp
class HiltApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var activityRealtimeSyncManager: ActivityRealtimeSyncManager

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        ClinicNotificationHelper.createChannels(this)
        FirebaseMessaging.getInstance().apply {
            subscribeToTopic("all_users")
            subscribeToTopic(SettingsVM.TOPIC_GENERAL_ANNOUNCEMENTS)
        }
        activityRealtimeSyncManager.start()
    }
}