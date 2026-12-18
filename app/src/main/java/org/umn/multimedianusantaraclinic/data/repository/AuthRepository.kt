package org.umn.multimedianusantaraclinic.data.repository

import android.content.Context
import android.net.Uri
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.umn.multimedianusantaraclinic.AppSyncScheduler
import org.umn.multimedianusantaraclinic.AuthSessionState
import org.umn.multimedianusantaraclinic.data.components.SyncStatus
import org.umn.multimedianusantaraclinic.data.local.auth.Allergy
import org.umn.multimedianusantaraclinic.data.local.auth.AllergyCatalog
import org.umn.multimedianusantaraclinic.data.local.auth.AllergyLookupDto
import org.umn.multimedianusantaraclinic.data.local.auth.Auth
import org.umn.multimedianusantaraclinic.data.local.auth.AuthDao
import org.umn.multimedianusantaraclinic.data.local.auth.ConditionLookupDto
import org.umn.multimedianusantaraclinic.data.local.auth.HealthCondition
import org.umn.multimedianusantaraclinic.data.local.auth.HealthConditionCatalog
import org.umn.multimedianusantaraclinic.data.local.auth.MajorCatalog
import org.umn.multimedianusantaraclinic.data.local.auth.StudentInfo
import org.umn.multimedianusantaraclinic.data.local.auth.StudentInfoDto
import org.umn.multimedianusantaraclinic.data.local.auth.UserAllergyDto
import org.umn.multimedianusantaraclinic.data.local.auth.UserConditionDto
import org.umn.multimedianusantaraclinic.data.local.auth.UserDto
import org.umn.multimedianusantaraclinic.data.local.auth.UserProfile
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class AuthRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authDao: AuthDao,
    private val supabase: SupabaseClient,
    private val appScheduler: AppSyncScheduler
) {
    // Reactive streams: UI updates automatically whenever Room changes
    val currentAuth: Flow<Auth?> = authDao.observeCurrentAuth()
    val sessionState: Flow<AuthSessionState> = combine(
        supabase.auth.sessionStatus,
        authDao.observeCurrentAuth()
    ) { status, localAuth ->
        when (status) {
            SessionStatus.Initializing -> AuthSessionState.Initializing

            is SessionStatus.NotAuthenticated -> {
                if (localAuth != null) {
                    val isAdmin = localAuth.email.lowercase() == "admin@umn.ac.id" || localAuth.role.equals("Admin", ignoreCase = true)
                    if (isAdmin) {
                        return@combine AuthSessionState.Authenticated(localAuth)
                    } else {
                        authDao.clearAuth()
                    }
                }
                AuthSessionState.Unauthenticated
            }

            is SessionStatus.Authenticated -> {
                val sessionUser = status.session.user
                val resolvedAuth = when {
                    localAuth != null && localAuth.id == sessionUser?.id -> localAuth
                    sessionUser != null -> {
                        if (localAuth != null) authDao.clearAuth()
                        try {
                            fetchAndCacheProfile(sessionUser.id, sessionUser.email.orEmpty())
                            authDao.observeCurrentAuth().first()
                        } catch (e: Exception) {
                            android.util.Log.e("AuthRepository", "fetchAndCacheProfile failed", e)
                            null
                        }
                    }

                    else -> null
                }

                when {
                    resolvedAuth == null || resolvedAuth.name.isBlank() ->
                        AuthSessionState.NeedsAccountSetup(sessionUser?.email.orEmpty())

                    else ->
                        AuthSessionState.Authenticated(resolvedAuth)
                }
            }

            is SessionStatus.RefreshFailure -> {
                // Offline while refreshing token: allow Dashboard access if Room has a completed profile
                when {
                    localAuth == null -> AuthSessionState.Unauthenticated
                    localAuth.name.isBlank() -> AuthSessionState.NeedsAccountSetup(localAuth.email)
                    else -> AuthSessionState.Authenticated(localAuth)
                }
            }
        }
    }.distinctUntilChanged()

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        authDao.observeUserProfile(userId)

    // Pending Registration for SignUp Screen -> Setup Screen
    private data class PendingRegistration(
        val email: String,
        val password: String
    )

    @Volatile
    private var pendingRegistration: PendingRegistration? = null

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
        FirebaseMessaging.getInstance().subscribeToTopic("all_users")
    }

    /**
     * Creates a Supabase Auth account.
     * @return true if an active session was created immediately;
     *         false if email confirmation is required before signing in.
     */
    suspend fun signUp(
        email: String,
        password: String
    ): Boolean {
        pendingRegistration = PendingRegistration(
            email = email.lowercase().trim(),
            password = password
        )
        return true
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeCurrentUserProfile(): Flow<UserProfile?> =
        authDao.observeCurrentAuth().flatMapLatest { auth ->
            if (auth == null) flowOf(null)
            else authDao.observeUserProfile(auth.id)
        }

    suspend fun refreshCurrentProfile() {
        val auth = authDao.observeCurrentAuth().first() ?: return
        fetchAndCacheProfile(auth.id, auth.email)
    }

    suspend fun updateAvatarLocallyAndScheduleSync(localFileUri: String) {
        val currentAuth = authDao.observeCurrentAuth().first()
            ?: throw IllegalStateException("No active user session.")

        authDao.updateAuth(
            currentAuth.copy(
                pendingAvatarUri = localFileUri,
                syncStatus = SyncStatus.PENDING_UPLOAD
            )
        )
        appScheduler.enqueueProfileSync()
    }

    suspend fun updateMedicalAndContactLocallyAndScheduleSync(
        phone: String,
        allergyNames: List<String>,
        conditionNames: List<String>
    ) {
        val currentAuth = authDao.observeCurrentAuth().first()
            ?: throw IllegalStateException("No active user session.")

        authDao.replaceUserMedicalAndPhone(
            updatedAuth = currentAuth.copy(
                phone = phone,
                syncStatus = SyncStatus.PENDING_UPLOAD
            ),
            allergy = Allergy(
                userId = currentAuth.id,
                allergy = allergyNames,
                syncStatus = SyncStatus.PENDING_UPLOAD
            ),
            healthCondition = HealthCondition(
                userId = currentAuth.id,
                healthCondition = conditionNames,
                syncStatus = SyncStatus.PENDING_UPLOAD
            )
        )
        appScheduler.enqueueProfileSync()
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
        appScheduler.enqueueProfileSync()
    }

    suspend fun updateHealthConditionsOffline(userId: String, conditions: List<String>) {
        val entity = HealthCondition(
            userId = userId,
            healthCondition = conditions,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )
        authDao.upsertHealthCondition(entity)
        appScheduler.enqueueProfileSync()
    }

    /**
     * Called by AppSyncWorker once NetworkType.CONNECTED is satisfied.
     */
    suspend fun syncPendingChanges() {
        val authUid = supabase.auth.currentUserOrNull()?.id ?: return

        for (unsyncedAuth in authDao.getUnsyncedAuth()) {
            val isoBirthDate = Instant.ofEpochMilli(unsyncedAuth.birth_date)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .toString()

            var resolvedAvatarUrl = unsyncedAuth.avatarUrl
            val pendingUri = unsyncedAuth.pendingAvatarUri
            if (!pendingUri.isNullOrBlank()) {
                runCatching {
                    val bytes = context.contentResolver.openInputStream(Uri.parse(pendingUri))
                        ?.use { it.readBytes() }
                    if (bytes != null) {
                        val path = "avatar_${unsyncedAuth.id}_${System.currentTimeMillis()}.jpg"
                        val bucket = supabase.storage.from("profile-pictures")
                        bucket.upload(path, bytes)
                        resolvedAvatarUrl = bucket.publicUrl(path)
                    }
                }
            }

            supabase.postgrest.from("users").upsert(
                UserDto(
                    authId = unsyncedAuth.id,
                    role = unsyncedAuth.role,
                    name = unsyncedAuth.name,
                    email = unsyncedAuth.email,
                    phone = unsyncedAuth.phone,
                    birthDate = isoBirthDate,
                    avatarUrl = resolvedAvatarUrl
                )
            ) { onConflict = "auth_id" }

            authDao.upsertAuth(
                unsyncedAuth.copy(
                    avatarUrl = resolvedAvatarUrl,
                    pendingAvatarUri = if (resolvedAvatarUrl != null) null else unsyncedAuth.pendingAvatarUri,
                    syncStatus = SyncStatus.SYNCED
                )
            )
        }

        val remoteUser = supabase.postgrest.from("users")
            .select { filter { eq("auth_id", authUid) } }
            .decodeSingleOrNull<UserDto>() ?: return
        val dbUserId = remoteUser.userId ?: return

        for (unsyncedStudent in authDao.getUnsyncedStudentInfo()) {
            supabase.postgrest.from("student_info").upsert(
                StudentInfoDto(
                    userId = dbUserId,
                    nim = unsyncedStudent.nim,
                    batchYear = unsyncedStudent.batchYear,
                    major = unsyncedStudent.major
                )
            ) { onConflict = "user_id" }

            authDao.upsertStudentInfo(unsyncedStudent.copy(syncStatus = SyncStatus.SYNCED))
        }

        // 1. Sync unsynced Allergies (Master lookup + user_allergy junction)
        val unsyncedAllergies = authDao.getUnsyncedAllergies()
        for (item in unsyncedAllergies) {
            val cleanedNames = item.allergy.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            if (cleanedNames.isNotEmpty()) {
                supabase.postgrest.from("allergy").upsert(
                    cleanedNames.map { AllergyLookupDto(allergyName = it) }
                ) { onConflict = "allergy_name" }
            }

            val allMasterAllergies = supabase.postgrest.from("allergy")
                .select()
                .decodeList<AllergyLookupDto>()
            val matchedIds = allMasterAllergies
                .filter { it.allergyName in cleanedNames }
                .mapNotNull { it.allergyId }

            supabase.postgrest.from("user_allergy").delete {
                filter { eq("user_id", dbUserId) }
            }
            if (matchedIds.isNotEmpty()) {
                supabase.postgrest.from("user_allergy").insert(
                    matchedIds.map { UserAllergyDto(userId = dbUserId, allergyId = it) }
                )
            }
            authDao.upsertAllergy(item.copy(syncStatus = SyncStatus.SYNCED))
        }

        // 2. Sync unsynced Health Conditions (Master lookup + user_health_condition junction)
        val unsyncedConditions = authDao.getUnsyncedHealthConditions()
        for (item in unsyncedConditions) {
            val cleanedNames =
                item.healthCondition.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            if (cleanedNames.isNotEmpty()) {
                supabase.postgrest.from("health_condition").upsert(
                    cleanedNames.map { ConditionLookupDto(conditionName = it) }
                ) { onConflict = "health_condition_name" }
            }

            val allMasterConditions = supabase.postgrest.from("health_condition")
                .select()
                .decodeList<ConditionLookupDto>()
            val matchedIds = allMasterConditions
                .filter { it.conditionName in cleanedNames }
                .mapNotNull { it.conditionId }

            supabase.postgrest.from("user_health_condition").delete {
                filter { eq("user_id", dbUserId) }
            }
            if (matchedIds.isNotEmpty()) {
                supabase.postgrest.from("user_health_condition").insert(
                    matchedIds.map { UserConditionDto(userId = dbUserId, conditionId = it) }
                )
            }
            authDao.upsertHealthCondition(item.copy(syncStatus = SyncStatus.SYNCED))
        }
    }

    suspend fun signOut() {
        pendingRegistration = null
        runCatching {
            supabase.auth.signOut()
        }
        authDao.clearAuth()
    }

    suspend fun syncFcmToken(explicitToken: String? = null) {
        val authUid = supabase.auth.currentUserOrNull()?.id
            ?: authDao.observeCurrentAuth().first()?.id
            ?: return

        val token = explicitToken
            ?: runCatching {
                com.google.firebase.messaging.FirebaseMessaging.getInstance().token.await()
            }.getOrNull()
            ?: return

        runCatching {
            supabase.postgrest.from("users")
                .update({ set("fcm_token", token) }) {
                    filter { eq("auth_id", authUid) }
                }
        }
    }

    private suspend fun fetchAndCacheProfile(authUid: String, fallbackEmail: String) {
        val remoteUser = supabase.postgrest.from("users")
            .select { filter { eq("auth_id", authUid) } }
            .decodeSingleOrNull<UserDto>()

        val dbUserId = remoteUser?.userId

        val remoteStudent = dbUserId?.let { id ->
            supabase.postgrest.from("student_info")
                .select { filter { eq("user_id", id) } }
                .decodeSingleOrNull<StudentInfoDto>()
        }

        val allergyEntity = dbUserId?.let { id ->
            val allergyNames = supabase.postgrest.from("user_allergy")
                .select(Columns.raw("allergy(allergy_name)")) { filter { eq("user_id", id) } }
                .decodeList<Map<String, AllergyLookupDto?>>()
                .mapNotNull { it["allergy"]?.allergyName }

            if (allergyNames.isNotEmpty()) {
                Allergy(userId = authUid, allergy = allergyNames, syncStatus = SyncStatus.SYNCED)
            } else null
        }

        val conditionEntity = dbUserId?.let { id ->
            val conditionNames = supabase.postgrest.from("user_health_condition")
                .select(Columns.raw("health_condition(health_condition_name)")) {
                    filter {
                        eq(
                            "user_id",
                            id
                        )
                    }
                }
                .decodeList<Map<String, ConditionLookupDto?>>()
                .mapNotNull { it["health_condition"]?.conditionName }

            if (conditionNames.isNotEmpty()) {
                HealthCondition(
                    userId = authUid,
                    healthCondition = conditionNames,
                    syncStatus = SyncStatus.SYNCED
                )
            } else null
        }

        val authEntity = remoteUser?.toEntity() ?: Auth(
            id = authUid,
            role = "Student",
            name = "",
            email = fallbackEmail,
            phone = "",
            birth_date = 0L,
            avatarUrl = null,
            syncStatus = SyncStatus.SYNCED
        )

        authDao.upsertFullProfile(
            auth = authEntity,
            studentInfo = remoteStudent?.toEntity(authUid),
            allergy = allergyEntity,
            healthCondition = conditionEntity
        )

        syncFcmToken()
    }

    // ACCOUNT SETUP

    suspend fun refreshReferenceCatalogs() {
        // 1. Seed default UMN majors locally so offline first-run never has an empty dropdown
        val defaultMajors = listOf(
            MajorCatalog("Informatics (S1)"),
            MajorCatalog("Information Systems (S1)"),
            MajorCatalog("Computer Engineering (S1)"),
            MajorCatalog("Electrical Engineering (S1)"),
            MajorCatalog("Engineering Physics (S1)"),
            MajorCatalog("Artificial Intelligence (S1)"),
            MajorCatalog("Management (S1)"),
            MajorCatalog("Accounting (S1)"),
            MajorCatalog("Strategic Communication (S1)"),
            MajorCatalog("Journalism (S1)"),
            MajorCatalog("Distance Learning Communication Science (S1)"),
            MajorCatalog("Visual Communication Design (S1)"),
            MajorCatalog("Architecture (S1)"),
            MajorCatalog("Film & Animation (S1)"),
            MajorCatalog("Professional Architecture Program"),
            MajorCatalog("Master of Technology Management (S2)"),
            MajorCatalog("Master of Communication Science (S2)"),
            MajorCatalog("Doctor of Technology Management (S3)"),
            MajorCatalog("Hospitality (D3)")
        )

        authDao.upsertMajors(defaultMajors)

        // 2. Pull master allergy & health_condition rows from Supabase and cache in Room
        runCatching {
            val remoteAllergies = supabase.postgrest.from("allergy")
                .select()
                .decodeList<AllergyLookupDto>()
                .map { AllergyCatalog(name = it.allergyName, remoteId = it.allergyId) }
            if (remoteAllergies.isNotEmpty()) {
                authDao.upsertAllergies(remoteAllergies)
            }
        }

        runCatching {
            val remoteConditions = supabase.postgrest.from("health_condition")
                .select()
                .decodeList<ConditionLookupDto>()
                .map { HealthConditionCatalog(name = it.conditionName, remoteId = it.conditionId) }
            if (remoteConditions.isNotEmpty()) {
                authDao.upsertHealthConditions(remoteConditions)
            }
        }
    }

    suspend fun completeAccountSetup(
        fallbackEmail: String,
        role: String,
        name: String,
        phone: String,
        birthDateMillis: Long,
        major: String,
        batchYear: Int?,
        nim: String,
        selectedConditions: List<String>,
        selectedAllergies: List<String>
    ) {
        val pending = pendingRegistration
        val authUid: String
        val resolvedEmail: String

        if (pending != null) {
            resolvedEmail = pending.email.ifBlank { fallbackEmail.lowercase().trim() }
            supabase.auth.signUpWith(Email) {
                this.email = resolvedEmail
                this.password = pending.password
            }
            authUid = supabase.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("Account created, please verify your email before signing in.")

            // Clear immediately after auth.users creation so retries don't re-trigger signUpWith
            pendingRegistration = null
        } else {
            val currentUser = supabase.auth.currentUserOrNull()
            val existingAuth = authDao.observeCurrentAuth().first()
            authUid = currentUser?.id
                ?: existingAuth?.id
                        ?: throw IllegalStateException("No authenticated session found. Please sign in again.")
            resolvedEmail = currentUser?.email?.takeIf { it.isNotBlank() }
                ?: existingAuth?.email?.takeIf { it.isNotBlank() }
                        ?: fallbackEmail.lowercase().trim()
        }

        val isStudent = role.equals("Student", ignoreCase = true)

        val authEntity = Auth(
            id = authUid,
            role = role,
            name = name.trim(),
            email = resolvedEmail,
            phone = phone.trim(),
            birth_date = birthDateMillis,
            avatarUrl = null,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        val studentEntity = if (isStudent && batchYear != null) {
            StudentInfo(
                userId = authUid,
                nim = nim.trim(),
                batchYear = batchYear,
                major = major.trim(),
                syncStatus = SyncStatus.PENDING_UPLOAD
            )
        } else null

        val allergyEntity = if (selectedAllergies.isNotEmpty()) {
            Allergy(
                userId = authUid,
                allergy = selectedAllergies,
                syncStatus = SyncStatus.PENDING_UPLOAD
            )
        } else null

        val conditionEntity = if (selectedConditions.isNotEmpty()) {
            HealthCondition(
                userId = authUid,
                healthCondition = selectedConditions,
                syncStatus = SyncStatus.PENDING_UPLOAD
            )
        } else null

        // 1. Offline-first atomic save to Room (immediately unlocks Graph.Home via observeCurrentAuth)
        authDao.upsertFullProfile(
            auth = authEntity,
            studentInfo = studentEntity,
            allergy = allergyEntity,
            healthCondition = conditionEntity
        )

        FirebaseMessaging.getInstance().subscribeToTopic("all_users")

        // 2. Push full profile to Supabase; on network failure, queue WorkManager
        try {
            syncPendingChanges()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "syncPendingChanges failed during setup", e)
            appScheduler.enqueueProfileSync()
        }
    }

    fun observeAllUserProfiles(): Flow<List<UserProfile>> =
        authDao.observeAllUserProfiles()

    suspend fun refreshAllUsers() {
        try {
            val remoteUsers = supabase.postgrest.from("users")
                .select()
                .decodeList<UserDto>()

            val remoteStudents = supabase.postgrest.from("student_info")
                .select()
                .decodeList<StudentInfoDto>()

            for (userDto in remoteUsers) {
                val authId = userDto.authId
                val authEntity = userDto.toEntity()
                val studentDto = remoteStudents.find { it.userId == userDto.userId }
                val studentEntity = studentDto?.toEntity(authId)

                authDao.upsertAuth(authEntity)
                studentEntity?.let { authDao.upsertStudentInfo(it) }
            }
        } catch (_: Exception) {}
    }

    suspend fun getAllUsersFromSupabase(): List<UserProfile> {
        return try {
            val remoteUsers = supabase.postgrest.from("users")
                .select()
                .decodeList<UserDto>()

            val remoteStudents = supabase.postgrest.from("student_info")
                .select()
                .decodeList<StudentInfoDto>()

            val profiles = remoteUsers.map { userDto ->
                val authId = userDto.authId
                val authEntity = userDto.toEntity()
                val studentDto = remoteStudents.find { it.userId == userDto.userId }
                val studentEntity = studentDto?.toEntity(authId)

                authDao.upsertAuth(authEntity)
                studentEntity?.let { authDao.upsertStudentInfo(it) }

                UserProfile(
                    auth = authEntity,
                    studentInfo = studentEntity,
                    allergy = null,
                    healthCondition = null
                )
            }
            profiles
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getUserProfileById(userId: String): UserProfile? =
        authDao.getUserProfileById(userId)

    suspend fun updateAccountInfo(userId: String, newEmail: String) {
        val trimmedEmail = newEmail.lowercase().trim()
        supabase.postgrest.from("users").update({
            set("email", trimmedEmail)
        }) {
            filter {
                eq("auth_id", userId)
            }
        }
        val profile = authDao.getUserProfileById(userId) ?: return
        val auth = profile.auth
        authDao.updateAuth(auth.copy(email = trimmedEmail, syncStatus = SyncStatus.SYNCED))
    }

    suspend fun updateAccountPassword(userId: String, newPassword: String) {
        val currentAuthId = supabase.auth.currentUserOrNull()?.id
        if (currentAuthId == userId) {
            supabase.auth.updateUser {
                password = newPassword
            }
        } else {
            throw IllegalStateException("Password can only be changed directly for the currently signed-in account.")
        }
    }

    suspend fun deleteAccount(userId: String) {
        supabase.postgrest.from("users").delete {
            filter {
                eq("auth_id", userId)
            }
        }
        authDao.deleteAuthById(userId)
    }
}

private fun UserDto.toEntity(): Auth {
    val epochMillis = runCatching {
        LocalDate.parse(birthDate).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }.getOrDefault(0L)

    return Auth(
        id = authId,
        role = role,
        name = name,
        email = email,
        phone = phone,
        birth_date = epochMillis,
        avatarUrl = avatarUrl,
        syncStatus = SyncStatus.SYNCED
    )
}

private fun StudentInfoDto.toEntity(authUid: String) = StudentInfo(
    userId = authUid,
    nim = nim,
    batchYear = batchYear,
    major = major,
    syncStatus = SyncStatus.SYNCED
)