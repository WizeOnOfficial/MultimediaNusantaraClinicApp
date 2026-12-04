package org.umn.multimedianusantaraclinic.data.repository

import androidx.work.WorkManager
import io.github.jan.supabase.SupabaseClient
import kotlinx.coroutines.flow.Flow
import org.umn.multimedianusantaraclinic.data.components.SyncStatus
import org.umn.multimedianusantaraclinic.data.local.auth.Allergy
import org.umn.multimedianusantaraclinic.data.local.auth.Auth
import org.umn.multimedianusantaraclinic.data.local.auth.AuthDao
import org.umn.multimedianusantaraclinic.data.local.auth.StudentInfo
import org.umn.multimedianusantaraclinic.data.local.auth.UserProfile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authDao: AuthDao,
    private val supabase: SupabaseClient,
    private val workManager: WorkManager
) {

    // Reactive streams: UI updates automatically whenever Room changes
    val currentAuth: Flow<Auth?> = authDao.observeCurrentAuth()

    fun observeUserProfile(userId: Int): Flow<UserProfile?> =
        authDao.observeUserProfile(userId)

//    suspend fun signIn(email: String, rawPassword: String): Result<Auth> {
//        val auth = authDao.getAuthByEmail(email.lowercase().trim())
//            ?: return Result.failure(Exception("Account not found"))
//
//        return if (PasswordHasher.verify(rawPassword, auth.password)) {
//            Result.success(auth)
//        } else {
//            Result.failure(Exception("Invalid password"))
//        }
//    }
//
//    suspend fun register(auth: Auth, studentInfo: StudentInfo?): Result<Unit> {
//        val normalizedEmail = auth.email.lowercase().trim()
//        if (authDao.isEmailExists(normalizedEmail)) {
//            return Result.failure(Exception("Email already registered"))
//        }
//
//        val secureAuth = auth.copy(
//            email = normalizedEmail,
//            password = PasswordHasher.hash(auth.password)
//        )
//        authDao.upsertFullProfile(
//            auth = secureAuth,
//            studentInfo = studentInfo,
//            allergy = null,
//            healthCondition = null
//        )
//        return Result.success(Unit)
//    }

//     Offline-first write: saves locally immediately & marks for background sync
    suspend fun updateAllergiesOffline(userId: Int, allergies: List<String>) {
        val entity = Allergy(
            userId = userId,
            allergy = allergies,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )
        authDao.upsertAllergy(entity)
        // TODO: Enqueue WorkManager OneTimeWorkRequest here to sync when online
    }

    suspend fun logout() {
        authDao.clearAuth()
    }
}