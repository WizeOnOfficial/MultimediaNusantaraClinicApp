package org.umn.multimedianusantaraclinic

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import org.umn.multimedianusantaraclinic.data.repository.ActivityRepository
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository

@HiltWorker
class AppSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val authRepository: AuthRepository,
    private val activityRepository: ActivityRepository,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            authRepository.syncPendingChanges()
            activityRepository.syncPendingActivities()
            Result.success()
        } catch (e: Exception) {
            android.util.Log.e("ActivitySyncWorker", "Activity sync failed (attempt $runAttemptCount)", e)
            Result.retry()
        }
    }
}