package org.umn.multimedianusantaraclinic

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppSyncScheduler @Inject constructor(
    private val workManager: WorkManager
) {
    companion object {
        const val PROFILE_SYNC_WORK = "profile_sync_work"
        const val ACTIVITY_SYNC_WORK = "activity_sync_work"
    }

    private val networkConstraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    fun enqueueProfileSync() {
        val request = OneTimeWorkRequestBuilder<AppSyncWorker>()
            .setConstraints(networkConstraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, WorkRequest.MIN_BACKOFF_MILLIS, TimeUnit.SECONDS)
            .build()

        workManager.enqueueUniqueWork(
            "profile_sync_work",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun enqueueActivitySync() {
        val request = OneTimeWorkRequestBuilder<AppSyncWorker>()
            .setConstraints(networkConstraints)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .build()

        workManager.enqueueUniqueWork(
            ACTIVITY_SYNC_WORK,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            request
        )
    }

    fun cancelAllSyncs() {
        workManager.cancelUniqueWork(PROFILE_SYNC_WORK)
        workManager.cancelUniqueWork(ACTIVITY_SYNC_WORK)
    }
}