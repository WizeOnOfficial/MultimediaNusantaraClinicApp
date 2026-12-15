package org.umn.multimedianusantaraclinic.data.local.auth

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AuthDao {
    @Transaction
    @Query("SELECT * FROM auth WHERE id = :userId")
    fun observeUserProfile(userId: String): Flow<UserProfile?>

    @Transaction
    @Query("SELECT * FROM auth ORDER BY name ASC")
    fun observeAllUserProfiles(): Flow<List<UserProfile>>

    @Transaction
    @Query("SELECT * FROM auth WHERE id = :userId LIMIT 1")
    suspend fun getUserProfileById(userId: String): UserProfile?

    @Query("DELETE FROM auth WHERE id = :userId")
    suspend fun deleteAuthById(userId: String)

    @Query("SELECT * FROM auth LIMIT 1")
    fun observeCurrentAuth(): Flow<Auth?>

    @Query("SELECT * FROM auth WHERE email = :email LIMIT 1")
    suspend fun getAuthByEmail(email: String): Auth?

    @Upsert
    suspend fun upsertAuth(auth: Auth)

    @Update
    suspend fun updateAuth(auth: Auth)

    @Upsert
    suspend fun upsertStudentInfo(studentInfo: StudentInfo)

    @Upsert
    suspend fun upsertAllergy(allergy: Allergy)

    @Upsert
    suspend fun upsertHealthCondition(healthCondition: HealthCondition)

    @Transaction
    suspend fun upsertFullProfile(
        auth: Auth,
        studentInfo: StudentInfo?,
        allergy: Allergy?,
        healthCondition: HealthCondition?
    ) {
        upsertAuth(auth)
        studentInfo?.let { upsertStudentInfo(it) }
        allergy?.let { upsertAllergy(it) }
        healthCondition?.let { upsertHealthCondition(it) }
    }

    @Transaction
    suspend fun replaceUserMedicalAndPhone(
        updatedAuth: Auth,
        allergy: Allergy,
        healthCondition: HealthCondition
    ) {
        updateAuth(updatedAuth)
        upsertAllergy(allergy)
        upsertHealthCondition(healthCondition)
    }

    @Query("SELECT * FROM allergy WHERE syncStatus != 'SYNCED'")
    suspend fun getUnsyncedAllergies(): List<Allergy>

    @Query("SELECT * FROM health_condition WHERE syncStatus != 'SYNCED'")
    suspend fun getUnsyncedHealthConditions(): List<HealthCondition>

    @Query("SELECT * FROM auth WHERE syncStatus != 'SYNCED'")
    suspend fun getUnsyncedAuth(): List<Auth>

    @Query("SELECT * FROM student_info WHERE syncStatus != 'SYNCED'")
    suspend fun getUnsyncedStudentInfo(): List<StudentInfo>

    @Query("DELETE FROM auth")
    suspend fun clearAuth()

    // ACCOUNT SETUP
    @Query("SELECT * FROM allergy_catalog ORDER BY name ASC")
    fun observeAllergies(): Flow<List<AllergyCatalog>>

    @Query("SELECT * FROM health_condition_catalog ORDER BY name ASC")
    fun observeHealthConditions(): Flow<List<HealthConditionCatalog>>

    @Query("SELECT * FROM major_catalog ORDER BY name ASC")
    fun observeMajors(): Flow<List<MajorCatalog>>

    @Upsert
    suspend fun upsertAllergies(items: List<AllergyCatalog>)

    @Upsert
    suspend fun upsertHealthConditions(items: List<HealthConditionCatalog>)

    @Upsert
    suspend fun upsertMajors(items: List<MajorCatalog>)
}