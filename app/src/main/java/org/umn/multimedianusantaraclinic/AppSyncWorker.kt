package org.umn.multimedianusantaraclinic

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository

//@HiltWorker
//class AppSyncWorker @AssistedInject constructor(
//    @Assisted appContext: Context,
//    @Assisted workerParams: WorkerParameters,
//    private val authRepository: AuthRepository
//) : CoroutineWorker(appContext, workerParams) {
//
//    override suspend fun doWork(): Result {
//        return try {
//            authRepository.syncPendingChanges()
//            Result.success()
//        } catch (e: Exception) {
//            Result.retry()
//        }
//    }
//}