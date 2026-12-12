package org.umn.multimedianusantaraclinic.notification

import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.local.auth.Announcement
import org.umn.multimedianusantaraclinic.data.local.auth.AnnouncementDao
import org.umn.multimedianusantaraclinic.data.repository.UserPreferencesRepository
import org.umn.multimedianusantaraclinic.ui.screen.SettingsVM
import javax.inject.Inject

@AndroidEntryPoint
class ClinicFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var announcementDao: AnnouncementDao

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val id = data["announcement_id"]?.toIntOrNull() ?: System.currentTimeMillis().toInt()
        val isEmergency = (data["alert_type"] ?: "EMERGENCY").equals("EMERGENCY", ignoreCase = true)
        val title = data["title"] ?: message.notification?.title ?: "Clinic Announcement"
        val body = data["body"] ?: message.notification?.body ?: return
        val createdAt = data["created_at"].orEmpty()

        // 1. Emergency alerts bypass DataStore checks and fire immediately
        if (isEmergency) {
            ClinicNotificationHelper.showNotification(
                context = applicationContext,
                notificationId = 10_000 + id,
                channelId = ClinicNotificationHelper.CHANNEL_EMERGENCY,
                title = "🚨 EMERGENCY: $title",
                body = body,
                isEmergency = true
            )
        }

        // 2. Cache in Room and show general notifications only if enabled in Settings
        serviceScope.launch {
            announcementDao.insertAnnouncements(
                listOf(
                    Announcement(
                        announcementId = id,
                        title = title,
                        body = body,
                        createdAt = createdAt,
                        alertType = if (isEmergency) "EMERGENCY" else "GENERAL"
                    )
                )
            )

            if (!isEmergency && userPreferencesRepository.generalNotificationsEnabled.first()) {
                ClinicNotificationHelper.showNotification(
                    context = applicationContext,
                    notificationId = 10_000 + id,
                    channelId = ClinicNotificationHelper.CHANNEL_ANNOUNCEMENTS,
                    title = title,
                    body = body,
                    isEmergency = false
                )
            }
        }
    }

    override fun onNewToken(token: String) {
        val messaging = FirebaseMessaging.getInstance()
        messaging.subscribeToTopic("all_users")

        serviceScope.launch {
            if (userPreferencesRepository.generalNotificationsEnabled.first()) {
                messaging.subscribeToTopic(SettingsVM.TOPIC_GENERAL_ANNOUNCEMENTS)
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}