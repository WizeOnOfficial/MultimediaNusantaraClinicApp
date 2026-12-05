package org.umn.multimedianusantaraclinic.data.repository

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.umn.multimedianusantaraclinic.AppSyncWorker
import org.umn.multimedianusantaraclinic.data.components.SyncStatus
import org.umn.multimedianusantaraclinic.data.local.auth.Allergy
import org.umn.multimedianusantaraclinic.data.local.auth.Auth
import org.umn.multimedianusantaraclinic.data.local.auth.AuthDao
import org.umn.multimedianusantaraclinic.data.local.auth.HealthCondition
import org.umn.multimedianusantaraclinic.data.local.auth.StudentInfo
import org.umn.multimedianusantaraclinic.data.local.auth.UserProfile
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class UserDto(
    val id: String,
    val role: String = "Student",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    @SerialName("birth_date") val birthDate: Long = 0L,
    @SerialName("avatar_url") val avatarUrl: String? = null
)

@Serializable
data class StudentInfoDto(
    @SerialName("user_id") val userId: String,
    val nim: String,
    @SerialName("batch_year") val batchYear: Int,
    val major: String
)

@Singleton
class AuthRepository @Inject constructor(
    private val authDao: AuthDao,
    private val supabase: SupabaseClient,
    private val workManager: WorkManager
) {
    // Reactive streams: UI updates automatically whenever Room changes
    val currentAuth: Flow<Auth?> = authDao.observeCurrentAuth()

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        authDao.observeUserProfile(userId)

    /**
     * Authenticates with Supabase Auth, then fetches and caches the user's
     * profile into Room so the app continues working offline.
     */
    suspend fun signIn(email: String, password: String) {
        val normalizedEmail = email.lowercase().trim()
        supabase.auth.signInWith(Email) {
            this.email = normalizedEmail
            this.password = password
        }

        val userId = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Signed in, but no user ID was returned.")

        fetchAndCacheProfile(userId, normalizedEmail)
    }

    /**
     * Creates a Supabase Auth account.
     * @return true if an active session was created immediately;
     *         false if email confirmation is required before signing in.
     */
    suspend fun signUp(
        email: String,
        password: String,
        name: String = "",
        phone: String = "",
        birthDate: Long = 0L,
        studentInfo: StudentInfo? = null
    ): Boolean {
        val normalizedEmail = email.lowercase().trim()
        supabase.auth.signUpWith(Email) {
            this.email = normalizedEmail
            this.password = password
        }

        val session = supabase.auth.currentSessionOrNull() ?: return false
        val userId = session.user?.id ?: return false

        val newUser = UserDto(
            id = userId,
            role = "Student",
            name = name,
            email = normalizedEmail,
            phone = phone,
            birthDate = birthDate
        )
        supabase.postgrest.from("users").upsert(newUser)

        if (studentInfo != null) {
            supabase.postgrest.from("student_info").upsert(
                StudentInfoDto(
                    userId = userId,
                    nim = studentInfo.nim,
                    batchYear = studentInfo.batchYear,
                    major = studentInfo.major
                )
            )
        }

        authDao.upsertFullProfile(
            auth = newUser.toEntity(),
            studentInfo = studentInfo?.copy(userId = userId, syncStatus = SyncStatus.SYNCED),
            allergy = null,
            healthCondition = null
        )
        return true
    }

    /**
     * Offline-first write: saves locally immediately & enqueues WorkManager
     * to upload when a network connection is available.
     */
    suspend fun updateAllergiesOffline(userId: String, allergies: List<String>) {
        val entity = Allergy(
            userId = userId,
            allergy = allergies,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )
        authDao.upsertAllergy(entity)
        enqueueProfileSync()
    }

    suspend fun updateHealthConditionsOffline(userId: String, conditions: List<String>) {
        val entity = HealthCondition(
            userId = userId,
            healthCondition = conditions,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )
        authDao.upsertHealthCondition(entity)
        enqueueProfileSync()
    }

    /**
     * Called by AppSyncWorker once NetworkType.CONNECTED is satisfied.
     */
    suspend fun syncPendingChanges() {
        val unsyncedAllergies = authDao.getUnsyncedAllergies()
        for (item in unsyncedAllergies) {
            // Sync to your Supabase allergy table/junction rows, then mark local row SYNCED
            // supabase.postgrest.from("user_allergies").upsert(...)
            authDao.upsertAllergy(item.copy(syncStatus = SyncStatus.SYNCED))
        }

        val unsyncedConditions = authDao.getUnsyncedHealthConditions()
        for (item in unsyncedConditions) {
            // Sync to your Supabase health condition table/junction rows, then mark local row SYNCED
            // supabase.postgrest.from("user_health_conditions").upsert(...)
            authDao.upsertHealthCondition(item.copy(syncStatus = SyncStatus.SYNCED))
        }
    }

    suspend fun signOut() {
        runCatching { supabase.auth.signOut() }
        authDao.clearAuth()
    }

    private suspend fun fetchAndCacheProfile(userId: String, fallbackEmail: String) {
        val remoteUser = supabase.postgrest.from("users")
            .select { filter { eq("id", userId) } }
            .decodeSingleOrNull<UserDto>()

        val remoteStudent = supabase.postgrest.from("student_info")
            .select { filter { eq("user_id", userId) } }
            .decodeSingleOrNull<StudentInfoDto>()

        val authEntity = remoteUser?.toEntity() ?: Auth(
            id = userId,
            role = "Student",
            name = "",
            email = fallbackEmail,
            phone = "",
            birth_date = 0L,
            avatarUrl = "",
            syncStatus = SyncStatus.SYNCED
        )

        authDao.upsertFullProfile(
            auth = authEntity,
            studentInfo = remoteStudent?.toEntity(),
            allergy = null,
            healthCondition = null
        )
    }

    private fun enqueueProfileSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<AppSyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
            .build()

        workManager.enqueueUniqueWork(
            "profile_sync_work",
            ExistingWorkPolicy.KEEP,
            request
        )
    }
}

private fun UserDto.toEntity() = Auth(
    id = id,
    role = role,
    name = name,
    email = email,
    phone = phone,
    birth_date = birthDate,
    avatarUrl = avatarUrl,
    syncStatus = SyncStatus.SYNCED
)

private fun StudentInfoDto.toEntity() = StudentInfo(
    userId = userId,
    nim = nim,
    batchYear = batchYear,
    major = major,
    syncStatus = SyncStatus.SYNCED
)