package org.umn.multimedianusantaraclinic.notification

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.flow.first
import org.umn.multimedianusantaraclinic.MainActivity
import org.umn.multimedianusantaraclinic.R
import org.umn.multimedianusantaraclinic.data.repository.UserPreferencesRepository

object ClinicNotificationHelper {
    const val CHANNEL_EMERGENCY = "clinic_emergency_alerts"
    const val CHANNEL_ACTIVITY = "clinic_activity_updates"
    const val CHANNEL_ANNOUNCEMENTS = "clinic_announcements"
    const val CHANNEL_ID = "umn_clinic_reminders"

    fun createChannels(context: Context) {
        val manager = NotificationManagerCompat.from(context)

        val emergencyChannel = NotificationChannelCompat.Builder(
            CHANNEL_EMERGENCY,
            NotificationManagerCompat.IMPORTANCE_HIGH
        )
            .setName("Campus Emergency Alerts")
            .setDescription("Critical on-site safety alerts such as earthquakes or evacuations")
            .setVibrationEnabled(true)
            .setVibrationPattern(longArrayOf(0, 500, 250, 500, 250, 800))
            .build()

        val activityChannel = NotificationChannelCompat.Builder(
            CHANNEL_ACTIVITY,
            NotificationManagerCompat.IMPORTANCE_HIGH
        )
            .setName("Clinic Activity & Requests")
            .setDescription("Updates on wheelchair requests, checkups, and sync status")
            .setVibrationEnabled(true)
            .build()

        val announcementChannel = NotificationChannelCompat.Builder(
            CHANNEL_ANNOUNCEMENTS,
            NotificationManagerCompat.IMPORTANCE_DEFAULT
        )
            .setName("Clinic Announcements")
            .setDescription("General notices from Multimedia Nusantara Clinic staff")
            .setVibrationEnabled(true)
            .build()

        val reminderChannel = NotificationChannelCompat.Builder(
            CHANNEL_ID,
            NotificationManagerCompat.IMPORTANCE_HIGH
        )
            .setName("Clinic & Prescription Reminders")
            .setDescription("Notifications for clinic services, appointments, and medicine reminders")
            .setVibrationEnabled(true)
            .build()

        manager.createNotificationChannel(emergencyChannel)
        manager.createNotificationChannel(activityChannel)
        manager.createNotificationChannel(announcementChannel)
        manager.createNotificationChannel(reminderChannel)

        // Enable DND bypass on the native NotificationChannel (API 26+)
        val nativeManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nativeManager.getNotificationChannel(CHANNEL_EMERGENCY)?.apply {
            setBypassDnd(true)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            nativeManager.createNotificationChannel(this)
        }
    }

    suspend fun showActivityStatusNotification(
        context: Context,
        userPreferencesRepository: UserPreferencesRepository,
        clientActivityId: String,
        remoteActivityId: Int? = null,
        activityLabel: String,
        newStatusLabel: String,
        staffName: String? = null
    ) {
        if (!userPreferencesRepository.generalNotificationsEnabled.first()) return

        val transitionKey = "$clientActivityId:${newStatusLabel.lowercase()}"
        if (!userPreferencesRepository.tryClaimNotificationTransition(transitionKey)) return

        val staffSuffix = staffName?.takeIf { it.isNotBlank() }?.let { " by $it" }.orEmpty()
        val body = when (newStatusLabel.lowercase()) {
            "approved" -> "Your $activityLabel has been approved$staffSuffix."
            "rejected" -> "Your $activityLabel was rejected$staffSuffix. Tap to view details."
            "ongoing" -> "Your $activityLabel is now ongoing$staffSuffix."
            "completed" -> "Your $activityLabel has been completed$staffSuffix."
            "cancelled" -> "Your $activityLabel has been cancelled."
            else -> "Your $activityLabel status is now $newStatusLabel."
        }

        val notificationId = 20_000 + (remoteActivityId ?: (clientActivityId.hashCode() and 0x7FFFFFFF))

        showNotification(
            context = context,
            notificationId = notificationId,
            channelId = CHANNEL_ACTIVITY,
            title = "$activityLabel • $newStatusLabel",
            body = body,
            activityId = remoteActivityId,
            clientActivityId = clientActivityId,
            isEmergency = false
        )
    }

    fun showNotification(
        context: Context,
        notificationId: Int,
        channelId: String,
        title: String,
        body: String,
        activityId: Int? = null,
        clientActivityId: String? = null,
        isEmergency: Boolean = false
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (activityId != null) putExtra("activity_id", activityId)
            if (clientActivityId != null) putExtra("client_activity_id", clientActivityId)
            if (isEmergency) putExtra("emergency_alert", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (isEmergency) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_HIGH)
            .setCategory(if (isEmergency) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(pendingIntent)
            .setAutoCancel(!isEmergency) // Keep emergency banner visible until user taps it

        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }

    // Backwards-compatible wrapper for existing instant reminder calls
    fun showInstantNotification(
        context: Context,
        notificationId: Int,
        title: String,
        message: String
    ) {
        showNotification(
            context = context,
            notificationId = notificationId,
            channelId = CHANNEL_ID,
            title = title,
            body = message
        )
    }

    fun scheduleNotification(
        context: Context,
        notificationId: Int,
        title: String,
        message: String,
        delayMillis: Long = 5000L
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(NotificationReceiver.EXTRA_ID, notificationId)
            putExtra(NotificationReceiver.EXTRA_TITLE, title)
            putExtra(NotificationReceiver.EXTRA_MESSAGE, message)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = System.currentTimeMillis() + delayMillis
        alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
    }

    fun cancelScheduledNotification(context: Context, notificationId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        NotificationManagerCompat.from(context).cancel(notificationId)
    }
}