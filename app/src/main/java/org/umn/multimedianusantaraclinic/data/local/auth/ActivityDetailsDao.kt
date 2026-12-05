package org.umn.multimedianusantaraclinic.data.local.auth

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import org.umn.multimedianusantaraclinic.data.components.SyncStatus

@Dao
interface ActivityDetailsDao {
    // 1. Reactive Queries for Compose UI
    @Transaction
    @Query("SELECT * FROM activity_list WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeUserActivities(userId: String): Flow<List<ActivityWithDetails>>

    @Transaction
    @Query("SELECT * FROM activity_list WHERE id = :activityId LIMIT 1")
    fun observeActivityDetails(activityId: String): Flow<ActivityWithDetails?>

    // 2. Single-Table Upserts
    @Upsert
    suspend fun upsertActivity(activity: ActivityHistory)

    @Upsert
    suspend fun upsertMedicalCheckupDetails(details: MedicalCheckupDetails)

    @Upsert
    suspend fun upsertWheelchairRequestDetails(details: WheelchairRequestDetails)

    @Upsert
    suspend fun upsertAttachment(attachment: CheckupAttachment)

    // 3. Atomic Parent + Child Creation (prevents orphan records offline)
    @Transaction
    suspend fun insertMedicalCheckupActivity(
        activity: ActivityHistory,
        details: MedicalCheckupDetails,
        attachments: List<CheckupAttachment> = emptyList()
    ) {
        upsertActivity(activity)
        upsertMedicalCheckupDetails(details)
        attachments.forEach { upsertAttachment(it) }
    }

    @Transaction
    suspend fun insertWheelchairRequestActivity(
        activity: ActivityHistory,
        details: WheelchairRequestDetails
    ) {
        upsertActivity(activity)
        upsertWheelchairRequestDetails(details)
    }

    // 4. Student Action: Cancel an ongoing activity offline
    @Query(
        """
        UPDATE activity_list 
        SET status = 'CANCELLED', updatedAt = :updatedAt, syncStatus = :syncStatus 
        WHERE id = :activityId
        """
    )
    suspend fun cancelActivity(
        activityId: String,
        updatedAt: Long = System.currentTimeMillis(),
        syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
    )

    // 5. Sync Queries for ActivityRepository & AppSyncWorker
    // (Sync parent activity_history rows BEFORE child detail & attachment rows!)
    @Query("SELECT * FROM activity_list WHERE syncStatus != 'SYNCED'")
    suspend fun getUnsyncedActivities(): List<ActivityHistory>

    @Query("SELECT * FROM medical_checkup_details WHERE syncStatus != 'SYNCED'")
    suspend fun getUnsyncedMedicalCheckups(): List<MedicalCheckupDetails>

    @Query("SELECT * FROM wheelchair_request_details WHERE syncStatus != 'SYNCED'")
    suspend fun getUnsyncedWheelchairRequests(): List<WheelchairRequestDetails>

    @Query("SELECT * FROM checkup_attachments WHERE syncStatus != 'SYNCED'")
    suspend fun getUnsyncedAttachments(): List<CheckupAttachment>

    @Query("DELETE FROM activity_list")
    suspend fun clearAllActivities()
}