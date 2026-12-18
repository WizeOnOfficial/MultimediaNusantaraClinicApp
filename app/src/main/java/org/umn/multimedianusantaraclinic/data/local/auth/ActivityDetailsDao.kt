package org.umn.multimedianusantaraclinic.data.local.auth

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import org.umn.multimedianusantaraclinic.data.components.ActivityStatus
import org.umn.multimedianusantaraclinic.data.components.ActivityType
import org.umn.multimedianusantaraclinic.data.components.SyncStatus

@Dao
interface ActivityDetailsDao {

    // FOR ACTIVITY DETAILS AND LIST

    @Query("SELECT id FROM activity_list WHERE userId = :userId AND syncStatus != :syncedStatus")
    suspend fun getUnsyncedActivityIds(
        userId: String,
        syncedStatus: SyncStatus = SyncStatus.SYNCED
    ): List<String>

    @Query("UPDATE medic_tool_catalog SET availableQuantity = availableQuantity + :amount WHERE toolId = :toolId")
    suspend fun incrementToolStockLocally(toolId: Int, amount: Int)

    @Query("UPDATE medicine_catalog SET availableQuantity = availableQuantity + :amount WHERE medicineId = :medicineId")
    suspend fun incrementMedicineStockLocally(medicineId: Int, amount: Int)

    // =========================================================================
    // 1. REACTIVE STREAMS (For ViewModels & Compose UI)
    // =========================================================================

    @Transaction
    @Query("SELECT * FROM activity_list WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeAllActivities(userId: String): Flow<List<ActivityWithDetails>>

    @Transaction
    @Query("SELECT * FROM activity_list ORDER BY createdAt DESC")
    fun observeAllActivitiesUnfiltered(): Flow<List<ActivityWithDetails>>

    @Transaction
    @Query(
        """
        SELECT * FROM activity_list 
        WHERE userId = :userId AND status = :status 
        ORDER BY createdAt DESC
        """
    )
    fun observeActivitiesByStatus(
        userId: String,
        status: ActivityStatus
    ): Flow<List<ActivityWithDetails>>

    @Transaction
    @Query(
        """
    SELECT * FROM activity_list 
    WHERE userId = :userId AND activityType = :activityType 
    ORDER BY createdAt DESC
    """
    )
    fun observeActivitiesByType(
        userId: String,
        activityType: ActivityType
    ): Flow<List<ActivityWithDetails>>

    @Transaction
    @Query("SELECT * FROM activity_list WHERE id = :activityId")
    fun observeActivityById(activityId: String): Flow<ActivityWithDetails?>

    @Query("SELECT * FROM medic_tool_catalog ORDER BY toolName ASC")
    fun observeMedicToolCatalog(): Flow<List<MedicToolCatalog>>

    // --- Medicine Catalog ---
    @Query("SELECT * FROM medicine_catalog ORDER BY medicineName ASC")
    fun observeMedicineCatalog(): Flow<List<MedicineCatalog>>

    @Query("SELECT * FROM medicine_catalog WHERE medicineId = :medicineId")
    fun observeMedicineById(medicineId: Int): Flow<MedicineCatalog?>


    // =========================================================================
    // 2. ONE-SHOT QUERIES (For Repositories & AppSyncWorker)
    // =========================================================================

    @Transaction
    @Query("SELECT * FROM activity_list WHERE id = :activityId")
    suspend fun getActivityWithDetails(activityId: String): ActivityWithDetails?

    @Transaction
    @Query("SELECT * FROM activity_list WHERE syncStatus != 'SYNCED' ORDER BY createdAt ASC")
    suspend fun getUnsyncedActivities(): List<ActivityWithDetails>

    @Query("SELECT * FROM activity_attachments WHERE syncStatus != 'SYNCED'")
    suspend fun getUnsyncedAttachments(): List<ActivityAttachment>


    // =========================================================================
    // 3. INDIVIDUAL UPSERTS
    // =========================================================================

    @Upsert
    suspend fun upsertActivity(activity: ActivityHistory)

    @Upsert
    suspend fun upsertActivities(activities: List<ActivityHistory>)

    @Upsert
    suspend fun upsertWheelchairDetails(details: WheelchairRequestDetails)

    @Upsert
    suspend fun upsertMisconductDetails(details: MisconductReportDetails)

    @Upsert
    suspend fun upsertLeaveOfAbsenceDetails(details: LeaveOfAbsenceDetails)

    @Upsert
    suspend fun upsertMedicalServiceDetails(details: MedicalServiceDetails)

    @Upsert
    suspend fun upsertMedicalCheckupDetails(details: MedicalCheckupDetails)

    @Upsert
    suspend fun upsertMedicToolCatalog(tools: List<MedicToolCatalog>)

    @Upsert
    suspend fun upsertMedicTool(tool: MedicToolCatalog)

    @Query("DELETE FROM medic_tool_catalog WHERE toolId = :toolId")
    suspend fun deleteMedicTool(toolId: Int)

    @Upsert
    suspend fun upsertMedicToolDetails(details: MedicToolDetails)

    @Upsert
    suspend fun upsertAttachment(attachment: ActivityAttachment)

    @Upsert
    suspend fun upsertAttachments(attachments: List<ActivityAttachment>)


    // =========================================================================
    // 4. ATOMIC TRANSACTIONS (Parent First -> Child & Attachments Second)
    // =========================================================================

    /**
     * Saves a newly submitted form (parent + specific child table + attachments)
     * in a single SQLite transaction so ForeignKeys succeed and UI Flows emit
     * the complete object at once.
     */
    @Transaction
    suspend fun upsertFullActivity(
        activity: ActivityHistory,
        wheelchairRequest: WheelchairRequestDetails? = null,
        misconductReport: MisconductReportDetails? = null,
        leaveOfAbsence: LeaveOfAbsenceDetails? = null,
        medicalService: MedicalServiceDetails? = null,
        medicalCheckup: MedicalCheckupDetails? = null,
        medicToolDetail: MedicToolDetails? = null,
        medicineOrderDetail: MedicineOrderDetail? = null,
        medicineOrderItems: List<MedicineOrderItem> = emptyList(),
        attachments: List<ActivityAttachment> = emptyList()
    ) {
        upsertActivity(activity)
        wheelchairRequest?.let { upsertWheelchairDetails(it) }
        misconductReport?.let { upsertMisconductDetails(it) }
        leaveOfAbsence?.let { upsertLeaveOfAbsenceDetails(it) }
        medicalService?.let { upsertMedicalServiceDetails(it) }
        medicalCheckup?.let { upsertMedicalCheckupDetails(it) }
        medicToolDetail?.let { upsertMedicToolDetails(it) }
        medicineOrderDetail?.let { upsertMedicineOrderDetail(it) }
        if (medicineOrderItems.isNotEmpty()) {
            upsertMedicineOrderItems(medicineOrderItems)
        }
        if (attachments.isNotEmpty()) {
            upsertAttachments(attachments)
        }
    }

    /**
     * Bulk caches activities pulled from Supabase in parent-first order.
     */
    @Transaction
    suspend fun upsertRemoteActivities(items: List<ActivityWithDetails>) {
        if (items.isEmpty()) return
        upsertActivities(items.map { it.activity })
        items.forEach { item ->
            item.wheelchairRequest?.let { upsertWheelchairDetails(it) }
            item.misconductReport?.let { upsertMisconductDetails(it) }
            item.leaveOfAbsence?.let { upsertLeaveOfAbsenceDetails(it) }
            item.medicalService?.let { upsertMedicalServiceDetails(it) }
            item.medicalCheckup?.let { upsertMedicalCheckupDetails(it) }
            if (item.attachments.isNotEmpty()) {
                upsertAttachments(item.attachments)
            }
        }
    }

    // --- Medicine Order Upserts & Sync ---
    @Upsert
    suspend fun upsertMedicineOrderDetail(detail: MedicineOrderDetail)

    @Upsert
    suspend fun upsertMedicineOrderItems(items: List<MedicineOrderItem>)

    @Upsert
    suspend fun upsertMedicineCatalog(items: List<MedicineCatalog>)

    @Upsert
    suspend fun upsertMedicine(item: MedicineCatalog)

    @Query("DELETE FROM medicine_catalog WHERE medicineId = :medicineId")
    suspend fun deleteMedicine(medicineId: Int)

    @Query(
        """
    UPDATE medicine_catalog 
    SET availableQuantity = MAX(0, availableQuantity - :amount) 
    WHERE medicineId = :medicineId
    """
    )
    suspend fun decrementMedicineStockLocally(medicineId: Int, amount: Int)


    // =========================================================================
    // 5. STATUS & SYNC STATE UPDATES
    // =========================================================================

    /**
     * Offline-first status update (e.g., Student cancelling an Ongoing request).
     * Marks syncStatus = PENDING_UPLOAD so AppSyncWorker pushes the change when online.
     */
    @Query(
        """
        UPDATE activity_list 
        SET status = :status, updatedAt = :updatedAt, syncStatus = :syncStatus 
        WHERE id = :activityId
        """
    )
    suspend fun updateActivityStatus(
        activityId: String,
        status: ActivityStatus,
        updatedAt: Long = System.currentTimeMillis(),
        syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
    )

    @Query("UPDATE activity_list SET syncStatus = :syncStatus WHERE id = :activityId")
    suspend fun updateParentSyncStatus(
        activityId: String,
        syncStatus: SyncStatus = SyncStatus.SYNCED
    )

    @Query("UPDATE wheelchair_request_details SET syncStatus = :syncStatus WHERE activityId = :activityId")
    suspend fun updateWheelchairSyncStatus(
        activityId: String,
        syncStatus: SyncStatus = SyncStatus.SYNCED
    )

    @Query("UPDATE misconduct_report_details SET syncStatus = :syncStatus WHERE activityId = :activityId")
    suspend fun updateMisconductSyncStatus(
        activityId: String,
        syncStatus: SyncStatus = SyncStatus.SYNCED
    )

    @Query("UPDATE leave_of_absence_details SET syncStatus = :syncStatus WHERE activityId = :activityId")
    suspend fun updateLeaveOfAbsenceSyncStatus(
        activityId: String,
        syncStatus: SyncStatus = SyncStatus.SYNCED
    )

    @Query("UPDATE medical_service_details SET syncStatus = :syncStatus WHERE activityId = :activityId")
    suspend fun updateMedicalServiceSyncStatus(
        activityId: String,
        syncStatus: SyncStatus = SyncStatus.SYNCED
    )

    @Query("UPDATE medical_checkup_details SET syncStatus = :syncStatus WHERE activityId = :activityId")
    suspend fun updateMedicalCheckupSyncStatus(
        activityId: String,
        syncStatus: SyncStatus = SyncStatus.SYNCED
    )

    @Query("UPDATE medic_tool_details SET syncStatus = :syncStatus WHERE activityId = :activityId")
    suspend fun updateMedicToolSyncStatus(
        activityId: String,
        syncStatus: SyncStatus = SyncStatus.SYNCED
    )

    @Query("UPDATE medicine_order_details SET syncStatus = :syncStatus WHERE activityId = :activityId")
    suspend fun updateMedicineOrderDetailSyncStatus(
        activityId: String,
        syncStatus: SyncStatus = SyncStatus.SYNCED
    )

    @Query("UPDATE medicine_order_items SET syncStatus = :syncStatus WHERE activityId = :activityId")
    suspend fun updateMedicineOrderItemsSyncStatus(
        activityId: String,
        syncStatus: SyncStatus = SyncStatus.SYNCED
    )

    @Query(
        """
        UPDATE activity_attachments 
        SET remoteStoragePath = :remoteStoragePath, syncStatus = :syncStatus 
        WHERE id = :attachmentId
        """
    )
    suspend fun markAttachmentSynced(
        attachmentId: String,
        remoteStoragePath: String,
        syncStatus: SyncStatus = SyncStatus.SYNCED
    )

    @Query(
        """
    UPDATE medic_tool_catalog 
    SET availableQuantity = MAX(0, availableQuantity - :amount) 
    WHERE toolId = :toolId
    """
    )
    suspend fun decrementToolStockLocally(toolId: Int, amount: Int)

    /**
     * Marks the parent activity and any matching child detail row as SYNCED
     * once AppSyncWorker finishes upserting to Supabase.
     */
    @Transaction
    suspend fun markActivityAndDetailsSynced(activityId: String) {
        updateParentSyncStatus(activityId, SyncStatus.SYNCED)
        updateWheelchairSyncStatus(activityId, SyncStatus.SYNCED)
        updateMisconductSyncStatus(activityId, SyncStatus.SYNCED)
        updateLeaveOfAbsenceSyncStatus(activityId, SyncStatus.SYNCED)
        updateMedicalServiceSyncStatus(activityId, SyncStatus.SYNCED)
        updateMedicalCheckupSyncStatus(activityId, SyncStatus.SYNCED)
        updateMedicToolSyncStatus(activityId, SyncStatus.SYNCED)
        updateMedicineOrderDetailSyncStatus(activityId, SyncStatus.SYNCED)
        updateMedicineOrderItemsSyncStatus(activityId, SyncStatus.SYNCED)
    }


    // =========================================================================
    // 6. DELETION
    // =========================================================================

    @Query("DELETE FROM activity_list WHERE id = :activityId")
    suspend fun deleteActivityById(activityId: String)

    @Query("DELETE FROM activity_list")
    suspend fun clearAllActivities()

    @Query("DELETE FROM medic_tool_catalog")
    suspend fun clearMedicToolCatalog()

    @Query("SELECT * FROM medic_tool_catalog WHERE toolId = :toolId")
    fun observeMedicToolById(toolId: Int): Flow<MedicToolCatalog?>

    @Query("SELECT * FROM medic_tool_catalog WHERE toolId = :toolId")
    suspend fun getMedicToolById(toolId: Int): MedicToolCatalog?
}