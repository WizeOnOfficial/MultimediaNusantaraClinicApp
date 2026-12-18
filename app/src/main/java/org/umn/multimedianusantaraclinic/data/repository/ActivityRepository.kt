package org.umn.multimedianusantaraclinic.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import org.umn.multimedianusantaraclinic.AppSyncScheduler
import org.umn.multimedianusantaraclinic.data.components.ActivityStatus
import org.umn.multimedianusantaraclinic.data.components.ActivityType
import org.umn.multimedianusantaraclinic.data.components.CampusLocation
import org.umn.multimedianusantaraclinic.data.components.ClassSection
import org.umn.multimedianusantaraclinic.data.components.ExtraAssistance
import org.umn.multimedianusantaraclinic.data.components.MisconductType
import org.umn.multimedianusantaraclinic.data.components.ServiceDuration
import org.umn.multimedianusantaraclinic.data.components.SyncStatus
import org.umn.multimedianusantaraclinic.data.components.toActivityStatus
import org.umn.multimedianusantaraclinic.data.components.toDbEnumValue
import org.umn.multimedianusantaraclinic.data.local.auth.Auth
import org.umn.multimedianusantaraclinic.data.local.auth.ActivityAttachment
import org.umn.multimedianusantaraclinic.data.local.auth.ActivityDetailsDao
import org.umn.multimedianusantaraclinic.data.local.auth.ActivityDetailsDto
import org.umn.multimedianusantaraclinic.data.local.auth.ActivityHistory
import org.umn.multimedianusantaraclinic.data.local.auth.ActivityWithDetails
import org.umn.multimedianusantaraclinic.data.local.auth.AuthDao
import org.umn.multimedianusantaraclinic.data.local.auth.LeaveOfAbsenceDetails
import org.umn.multimedianusantaraclinic.data.local.auth.MedicToolCatalog
import org.umn.multimedianusantaraclinic.data.local.auth.MedicToolCatalogDto
import org.umn.multimedianusantaraclinic.data.local.auth.MedicToolDetails
import org.umn.multimedianusantaraclinic.data.local.auth.MedicalCheckupDetails
import org.umn.multimedianusantaraclinic.data.local.auth.MedicalServiceDetails
import org.umn.multimedianusantaraclinic.data.local.auth.MedicineCatalog
import org.umn.multimedianusantaraclinic.data.local.auth.MedicineCatalogDto
import org.umn.multimedianusantaraclinic.data.local.auth.MedicineOrderDetail
import org.umn.multimedianusantaraclinic.data.local.auth.MedicineOrderItem
import org.umn.multimedianusantaraclinic.data.local.auth.MisconductReportDetails
import org.umn.multimedianusantaraclinic.data.local.auth.RemoteActivityIdDto
import org.umn.multimedianusantaraclinic.data.local.auth.RemoteActivityPullDto
import org.umn.multimedianusantaraclinic.data.local.auth.UserDto
import org.umn.multimedianusantaraclinic.data.local.auth.UserIdLookupDto
import org.umn.multimedianusantaraclinic.data.local.auth.WheelchairRequestDetails
import org.umn.multimedianusantaraclinic.data.local.auth.toActivityType
import org.umn.multimedianusantaraclinic.data.local.auth.toDto
import org.umn.multimedianusantaraclinic.data.local.auth.toEntity
import org.umn.multimedianusantaraclinic.data.local.auth.toParentEntity
import org.umn.multimedianusantaraclinic.notification.ClinicNotificationHelper
import java.time.Instant
import java.time.ZoneId
import java.util.Locale.filter
import kotlin.time.Duration.Companion.minutes
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException

// FOR MEDICINE
data class MedicineCartLine(
    val medicineId: Int?,
    val imageUrl: String?,
    val medicineName: String,
    val price: Double,
    val orderQuantity: Int
) {
    val subtotal: Double get() = price * orderQuantity
}

@Singleton
class ActivityRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val activityDetailsDao: ActivityDetailsDao,
    private val authDao: AuthDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val supabase: SupabaseClient,
    private val appScheduler: AppSyncScheduler
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeUserActivities(): Flow<List<ActivityWithDetails>> =
        authDao.observeCurrentAuth().flatMapLatest { auth ->
            when {
                auth == null -> flowOf(emptyList())
                auth.role.equals("Admin", ignoreCase = true) ->
                    activityDetailsDao.observeAllActivitiesUnfiltered()
                else -> activityDetailsDao.observeAllActivities(auth.id)
            }
        }

    fun observeActivityDetail(activityId: String): Flow<ActivityWithDetails?> =
        activityDetailsDao.observeActivityById(activityId)

    fun observeMedicToolCatalog(): Flow<List<MedicToolCatalog>> =
        activityDetailsDao.observeMedicToolCatalog()

    fun observeMedicToolById(toolId: Int): Flow<MedicToolCatalog?> =
        activityDetailsDao.observeMedicToolById(toolId)

    fun observeMedicineCatalog(): Flow<List<MedicineCatalog>> =
        activityDetailsDao.observeMedicineCatalog()

    fun observeMedicineById(medicineId: Int): Flow<MedicineCatalog?> =
        activityDetailsDao.observeMedicineById(medicineId)


    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeCurrentUserActivitiesByType(type: ActivityType): Flow<List<ActivityWithDetails>> =
        authDao.observeCurrentAuth().flatMapLatest { auth ->
            if (auth == null) {
                flowOf(emptyList())
            } else {
                activityDetailsDao.observeActivitiesByType(auth.id, type)
            }
        }

    suspend fun refreshMedicToolCatalog() {
        val remoteTools = supabase.postgrest.from("medic_tool_catalog")
            .select()
            .decodeList<MedicToolCatalogDto>()

        activityDetailsDao.upsertMedicToolCatalog(remoteTools.map { it.toEntity() })
    }

    suspend fun refreshMedicineCatalog() {
        val remoteItems = supabase.postgrest.from("medicine_catalog")
            .select()
            .decodeList<MedicineCatalogDto>()

        activityDetailsDao.upsertMedicineCatalog(remoteItems.map { it.toEntity() })
    }

    suspend fun saveMedicTool(tool: MedicToolCatalog) {
        activityDetailsDao.upsertMedicTool(tool)
        try {
            supabase.postgrest.from("medic_tool_catalog").upsert(
                MedicToolCatalogDto(
                    toolId = tool.toolId,
                    toolName = tool.toolName,
                    description = tool.description,
                    availableQuantity = tool.availableQuantity,
                    iconName = tool.iconName
                )
            )
        } catch (_: Exception) {}
    }

    suspend fun deleteMedicTool(toolId: Int) {
        activityDetailsDao.deleteMedicTool(toolId)
        try {
            supabase.postgrest.from("medic_tool_catalog").delete {
                filter { eq("tool_id", toolId) }
            }
        } catch (_: Exception) {}
    }

    private suspend fun uploadMedicineImageIfNeeded(imageUrl: String?): String? {
        if (imageUrl.isNullOrBlank()) return imageUrl
        if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) return imageUrl
        return runCatching {
            val uri = Uri.parse(imageUrl)
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@runCatching imageUrl
            val path = "medicine_${System.currentTimeMillis()}.jpg"
            val bucket = supabase.storage.from("medicine-images")
            bucket.upload(path, bytes)
            bucket.publicUrl(path)
        }.getOrDefault(imageUrl)
    }

    suspend fun getAttachmentDownloadUrl(remotePath: String?, localUri: String?): String? {
        if (!remotePath.isNullOrBlank()) {
            val signed = runCatching {
                supabase.storage.from("leave-of-absence-attachments").createSignedUrl(remotePath, 60.minutes)
            }.getOrNull()
            if (!signed.isNullOrBlank()) return signed
        }
        return localUri?.takeIf { it.isNotBlank() }
    }

    suspend fun saveMedicine(item: MedicineCatalog) {
        val uploadedUrl = uploadMedicineImageIfNeeded(item.imageUrl)
        val updatedItem = item.copy(imageUrl = uploadedUrl)
        activityDetailsDao.upsertMedicine(updatedItem)
        try {
            supabase.postgrest.from("medicine_catalog").upsert(
                MedicineCatalogDto(
                    medicineId = updatedItem.medicineId,
                    medicineName = updatedItem.medicineName,
                    category = updatedItem.category,
                    composition = updatedItem.composition,
                    indication = updatedItem.indication,
                    price = updatedItem.price,
                    availableQuantity = updatedItem.availableQuantity,
                    imageUrl = updatedItem.imageUrl
                )
            )
        } catch (_: Exception) {}
    }

    suspend fun deleteMedicine(medicineId: Int) {
        activityDetailsDao.deleteMedicine(medicineId)
        try {
            supabase.postgrest.from("medicine_catalog").delete {
                filter { eq("medicine_id", medicineId) }
            }
        } catch (_: Exception) {}
    }

    suspend fun syncPendingActivities() {
        val authUid = supabase.auth.currentUserOrNull()?.id
            ?: authDao.observeCurrentAuth().first()?.id
            ?: return

        val unsyncedActivities = activityDetailsDao.getUnsyncedActivities()

        if (unsyncedActivities.isNotEmpty()) {
            val remoteUserId = supabase.postgrest.from("users")
                .select(columns = Columns.list("user_id")) {
                    filter { eq("auth_id", authUid) }
                    limit(1)
                }
                .decodeSingleOrNull<UserIdLookupDto>()
                ?.userId
                ?: throw IllegalStateException("Remote user record not found for auth_id $authUid")

            for (item in unsyncedActivities) {
                val parent = item.activity

                // 1. Upsert parent row (pushes new submissions AND local CANCELLED status updates)
                val remoteParent = supabase.postgrest.from("activity_details")
                    .upsert(parent.toDto(remoteUserId)) {
                        onConflict = "client_activity_id"
                        select()
                    }
                    .decodeSingle<RemoteActivityIdDto>()

                val remoteActivityId = remoteParent.activityId

                // 2. Upsert matching child subtype
                item.wheelchairRequest?.let {
                    supabase.postgrest.from("wheelchair_request_details")
                        .upsert(it.toDto(remoteActivityId)) { onConflict = "activity_id" }
                }
                item.misconductReport?.let {
                    supabase.postgrest.from("misconduct_report_details")
                        .upsert(it.toDto(remoteActivityId)) { onConflict = "activity_id" }
                }
                item.leaveOfAbsence?.let {
                    supabase.postgrest.from("leave_of_absence_details")
                        .upsert(it.toDto(remoteActivityId)) { onConflict = "activity_id" }
                }
                item.medicalService?.let {
                    supabase.postgrest.from("medical_service_details")
                        .upsert(it.toDto(remoteActivityId)) { onConflict = "activity_id" }
                }
                item.medicalCheckup?.let {
                    supabase.postgrest.from("medical_checkup_details")
                        .upsert(it.toDto(remoteActivityId)) { onConflict = "activity_id" }
                }
                item.medicToolDetail?.let {
                    supabase.postgrest.from("medic_tool_details")
                        .upsert(it.toDto(remoteActivityId)) { onConflict = "activity_id" }
                }
                item.medicineOrderDetail?.let { header ->
                    try {
                        supabase.postgrest.from("medicine_order_details")
                            .upsert(header.toDto(remoteActivityId)) { onConflict = "activity_id" }

                        val unsyncedItems = item.medicineOrderItems.filter { it.syncStatus != SyncStatus.SYNCED }
                        if (unsyncedItems.isNotEmpty()) {
                            supabase.postgrest.from("medicine_order_items")
                                .upsert(unsyncedItems.map { it.toDto(remoteActivityId) }) {
                                    onConflict = "client_item_id"
                                    ignoreDuplicates = true
                                }
                        }
                    } catch (e: Exception) {
                        if (e.message?.contains("Insufficient stock", ignoreCase = true) == true) {
                            supabase.postgrest.from("activity_details")
                                .update({ set("activity_status", "Cancelled") }) {
                                    filter { eq("activity_id", remoteActivityId) }
                                }
                            activityDetailsDao.updateActivityStatus(
                                activityId = parent.id,
                                status = ActivityStatus.CANCELLED,
                                syncStatus = SyncStatus.SYNCED
                            )
                            activityDetailsDao.markActivityAndDetailsSynced(parent.id)
                            continue
                        } else {
                            throw e
                        }
                    }
                }

                // 3. Upload pending attachments & mark local rows SYNCED
                syncPendingAttachmentsForActivity(item, remoteActivityId, authUid)
                activityDetailsDao.markActivityAndDetailsSynced(parent.id)
            }
        }

        // 4. Always pull remote updates (staff assignments, status approvals, doctor notes)
        runCatching {
            refreshUserActivities()
        }
    }

    private suspend fun pushAndScheduleSync() {
        try {
            syncPendingActivities()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("ActivityRepository", "Immediate sync failed; queuing WorkManager", e)
            appScheduler.enqueueActivitySync()
        }
    }

    private suspend fun syncPendingAttachmentsForActivity(
        item: ActivityWithDetails,
        remoteActivityId: Int,
        authUid: String
    ) {
        val unsyncedAttachments = item.attachments.filter { it.syncStatus != SyncStatus.SYNCED }
        if (unsyncedAttachments.isEmpty()) return

        val bucket = supabase.storage.from("leave-of-absence-attachments")

        for (attachment in unsyncedAttachments) {
            val localUriString = attachment.localUri ?: continue
            val uri = Uri.parse(localUriString)
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: continue

            val sanitizedFileName = attachment.fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val storagePath: String = attachment.remoteStoragePath
                ?.takeIf { it.isNotBlank() }
                ?: "$authUid/${item.activity.id}/$sanitizedFileName"

            bucket.upload(
                path = storagePath,
                data = bytes
            ) {
                upsert = true
            }

            supabase.postgrest.from("activity_attachments")
                .upsert(
                    attachment.toDto(
                        remoteActivityId = remoteActivityId,
                        uploadedStoragePath = storagePath
                    )
                ) {
                    onConflict = "client_attachment_id"
                }

            activityDetailsDao.markAttachmentSynced(
                attachmentId = attachment.id,
                remoteStoragePath = storagePath
            )
        }
    }

    suspend fun refreshUserActivities() {
        val authUid = supabase.auth.currentUserOrNull()?.id
            ?: authDao.observeCurrentAuth().first()?.id
            ?: return

        val selectQuery = Columns.raw(
            """
        activity_id,
        client_activity_id,
        activity_type,
        activity_date,
        activity_status,
        notes,
        created_at,
        updated_at,
        responsible_user:users!activity_details_responsible_user_id_fkey(user_id, name, role, avatar_url),
        wheelchair_request_details(*),
        misconduct_report_details(*),
        leave_of_absence_details(*),
        medical_service_details(*),
        medical_checkup_details(*),
        medic_tool_details(*),
        medicine_order_details(*, medicine_order_items(*)),
        activity_attachments(*)
        """.trimIndent()
        )

        val remoteRows = supabase.postgrest.from("activity_details")
            .select(columns = selectQuery) {
                order("created_at", Order.DESCENDING)
            }
            .decodeList<RemoteActivityPullDto>()

        val unsyncedIds = activityDetailsDao.getUnsyncedActivityIds(authUid).toSet()

        remoteRows.forEach { dto ->
            // Skip rows with pending local mutations (e.g., offline cancellation)
            if (dto.clientActivityId in unsyncedIds) return@forEach

            val localId = dto.clientActivityId
            val previousStatus = activityDetailsDao.getActivityWithDetails(localId)?.activity?.status
            val newStatus = dto.activityStatus.toActivityStatus()
            val mappedType = dto.activityType.toActivityType()

            activityDetailsDao.upsertFullActivity(
                activity = dto.toParentEntity(authUid),
                wheelchairRequest = dto.wheelchair?.toEntity(localId),
                misconductReport = dto.misconduct?.toEntity(localId),
                leaveOfAbsence = dto.leaveOfAbsence?.toEntity(localId),
                medicalService = dto.medicalService?.toEntity(localId),
                medicalCheckup = dto.medicalCheckup?.toEntity(localId),
                medicToolDetail = dto.medicTool?.toEntity(localId),
                medicineOrderDetail = dto.medicineOrder?.let {
                    MedicineOrderDetail(
                        activityId = localId,
                        totalPrice = it.totalPrice,
                        pickupNote = it.pickupNote,
                        syncStatus = SyncStatus.SYNCED
                    )
                },
                medicineOrderItems = dto.medicineOrder?.items?.map { itemDto ->
                    MedicineOrderItem(
                        id = itemDto.clientItemId,
                        activityId = localId,
                        medicineId = itemDto.medicineId,
                        imageUrl = itemDto.imageUrl,
                        medicineName = itemDto.medicineName,
                        price = itemDto.unitPrice,
                        orderQuantity = itemDto.orderQuantity,
                        syncStatus = SyncStatus.SYNCED
                    )
                }.orEmpty(),
                attachments = dto.attachments.map { it.toEntity(localId) }
            )

            if (previousStatus != null && previousStatus != newStatus) {
                ClinicNotificationHelper.showActivityStatusNotification(
                    context = context,
                    userPreferencesRepository = userPreferencesRepository,
                    clientActivityId = localId,
                    remoteActivityId = dto.activityId,
                    activityLabel = mappedType.label,
                    newStatusLabel = newStatus.toDbEnumValue(),
                    staffName = dto.responsibleUser?.name
                )
            }
        }
    }

    suspend fun cancelActivity(activityId: String) {
        val existing = activityDetailsDao.getActivityWithDetails(activityId)
            ?: throw IllegalStateException("Activity not found.")

        if (existing.activity.status !in setOf(ActivityStatus.PENDING, ActivityStatus.ONGOING, ActivityStatus.APPROVED)) {
            return
        }

        // 1. Optimistically restore local catalog stock if applicable
        existing.medicToolDetail?.let { tool ->
            activityDetailsDao.incrementToolStockLocally(
                toolId = tool.toolId,
                amount = tool.amountNeeded
            )
        }
        existing.medicineOrderItems.forEach { item ->
            item.medicineId?.let { medId ->
                activityDetailsDao.incrementMedicineStockLocally(
                    medicineId = medId,
                    amount = item.orderQuantity
                )
            }
        }

        // 2. Mark CANCELLED & PENDING_UPLOAD in Room
        activityDetailsDao.updateActivityStatus(
            activityId = activityId,
            status = ActivityStatus.CANCELLED,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        // 3. Push status update directly to Supabase
        try {
            supabase.postgrest.from("activity_details").update({
                set("activity_status", "Cancelled")
            }) {
                filter {
                    eq("client_activity_id", activityId)
                }
            }
            activityDetailsDao.updateActivityStatus(
                activityId = activityId,
                status = ActivityStatus.CANCELLED,
                syncStatus = SyncStatus.SYNCED
            )
        } catch (e: Exception) {
            android.util.Log.e("ActivityRepository", "Failed to cancel activity $activityId in Supabase", e)
            pushAndScheduleSync()
            throw e
        }
    }
    suspend fun submitLeaveOfAbsence(
        absenceDateMillis: Long,
        subjectName: String,
        classSection: ClassSection,
        description: String,
        attachmentUri: Uri? = null,
        attachmentName: String? = null,
        attachmentMimeType: String? = null
    ) {
        val authUid = supabase.auth.currentUserOrNull()?.id
            ?: authDao.observeCurrentAuth().first()?.id
            ?: throw IllegalStateException("No authenticated user session found.")

        val activityId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val parentActivity = ActivityHistory(
            id = activityId,
            userId = authUid,
            activityType = ActivityType.LEAVE_OF_ABSENCE,
            status = ActivityStatus.PENDING,
            notes = "$subjectName (Class ${classSection.name})",
            createdAt = now,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        val absenceDetails = LeaveOfAbsenceDetails(
            activityId = activityId,
            absenceDate = absenceDateMillis,
            subjectName = subjectName,
            classSection = classSection,
            description = description,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        val attachments = if (attachmentUri != null && !attachmentName.isNullOrBlank()) {
            val sanitizedName = attachmentName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            listOf(
                ActivityAttachment(
                    activityId = activityId,
                    fileName = sanitizedName,
                    mimeType = attachmentMimeType,
                    localUri = attachmentUri.toString(),
                    remoteStoragePath = "$authUid/$activityId/$sanitizedName",
                    syncStatus = SyncStatus.PENDING_UPLOAD
                )
            )
        } else {
            emptyList()
        }

        // 1. Atomic offline-first write to Room
        activityDetailsDao.upsertFullActivity(
            activity = parentActivity,
            leaveOfAbsence = absenceDetails,
            attachments = attachments
        )

        // 2. Enqueue WorkManager to push activity rows + attachment when online
        pushAndScheduleSync()
    }

    suspend fun submitMedicalCheckup(
        titleOrSymptoms: String,
        appointmentDateMillis: Long,
        appointmentTime: String
    ) {
        val authUid = supabase.auth.currentUserOrNull()?.id
            ?: authDao.observeCurrentAuth().first()?.id
            ?: throw IllegalStateException("No authenticated user session found.")

        val formattedDate = Instant.ofEpochMilli(appointmentDateMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .toString()

        val activityId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val parentActivity = ActivityHistory(
            id = activityId,
            userId = authUid,
            activityType = ActivityType.MEDICAL_CHECKUP,
            status = ActivityStatus.PENDING,
            notes = "$formattedDate at $appointmentTime",
            createdAt = now,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        val checkupDetails = MedicalCheckupDetails(
            activityId = activityId,
            symptoms = titleOrSymptoms.trim(),
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        // 1. Atomic offline-first write to Room
        activityDetailsDao.upsertFullActivity(
            activity = parentActivity,
            medicalCheckup = checkupDetails
        )

        // 2. Schedule WorkManager to sync to Supabase when online
        pushAndScheduleSync()
    }

    suspend fun submitMedicalService(
        eventDateMillis: Long,
        eventTime: String,
        eventLocation: CampusLocation,
        eventDetails: String
    ) {
        val authUid = supabase.auth.currentUserOrNull()?.id
            ?: authDao.observeCurrentAuth().first()?.id
            ?: throw IllegalStateException("No authenticated user session found.")

        val formattedDate = Instant.ofEpochMilli(eventDateMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .toString()

        val activityId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val parentActivity = ActivityHistory(
            id = activityId,
            userId = authUid,
            activityType = ActivityType.MEDICAL_SERVICE_REQUEST,
            status = ActivityStatus.PENDING,
            notes = "${eventLocation.label} on $formattedDate at $eventTime",
            createdAt = now,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        val serviceDetails = MedicalServiceDetails(
            activityId = activityId,
            eventDate = eventDateMillis,
            eventTime = eventTime,
            eventLocation = eventLocation.label,
            eventDetails = eventDetails.trim(),
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        // 1. Atomic offline-first write to Room
        activityDetailsDao.upsertFullActivity(
            activity = parentActivity,
            medicalService = serviceDetails
        )

        // 2. Schedule WorkManager to sync to Supabase when online
        pushAndScheduleSync()
    }

    suspend fun submitMisconductReport(
        misconductType: MisconductType,
        location: CampusLocation,
        incidentTime: String,
        description: String
    ) {
        val authUid = supabase.auth.currentUserOrNull()?.id
            ?: authDao.observeCurrentAuth().first()?.id
            ?: throw IllegalStateException("No authenticated user session found.")

        val activityId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val parentActivity = ActivityHistory(
            id = activityId,
            userId = authUid,
            activityType = ActivityType.MISCONDUCT_REPORT,
            status = ActivityStatus.PENDING,
            notes = "${misconductType.label} at ${location.label} ($incidentTime)",
            createdAt = now,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        val misconductDetails = MisconductReportDetails(
            activityId = activityId,
            misconductType = misconductType.label,
            location = location.label,
            incidentTime = incidentTime,
            description = description.trim(),
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        // 1. Atomic offline-first write to Room
        activityDetailsDao.upsertFullActivity(
            activity = parentActivity,
            misconductReport = misconductDetails
        )

        // 2. Schedule WorkManager to sync to Supabase when online
        pushAndScheduleSync()
    }

    suspend fun submitWheelchairRequest(
        serviceDateMillis: Long,
        serviceTime: String,
        pickupLocation: CampusLocation,
        destinationLocation: CampusLocation,
        purposeLabel: String,
        estimatedDuration: ServiceDuration,
        extraAssistance: ExtraAssistance
    ) {
        val authUid = supabase.auth.currentUserOrNull()?.id
            ?: authDao.observeCurrentAuth().first()?.id
            ?: throw IllegalStateException("No authenticated user session found.")

        val activityId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val parentActivity = ActivityHistory(
            id = activityId,
            userId = authUid,
            activityType = ActivityType.WHEELCHAIR_REQUEST,
            status = ActivityStatus.PENDING,
            notes = "$purposeLabel (${pickupLocation.label} → ${destinationLocation.label})",
            createdAt = now,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        val wheelchairDetails = WheelchairRequestDetails(
            activityId = activityId,
            serviceDate = serviceDateMillis,
            serviceTime = serviceTime,
            pickupLocation = pickupLocation.label,
            estimatedDuration = estimatedDuration.label,
            destinationLocation = destinationLocation.label,
            extraAssistance = extraAssistance,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        // 1. Atomic offline-first write to Room
        activityDetailsDao.upsertFullActivity(
            activity = parentActivity,
            wheelchairRequest = wheelchairDetails
        )

        // 2. Schedule WorkManager to sync to Supabase when online
        pushAndScheduleSync()
    }

    suspend fun submitMedicToolRequest(
        toolId: Int,
        toolName: String,
        borrowDateMillis: Long,
        pickupTime: String,
        durationOfUse: Int,
        amountNeeded: Int,
        responsibleOrganisation: String
    ) {
        val authUid = supabase.auth.currentUserOrNull()?.id
            ?: authDao.observeCurrentAuth().first()?.id
            ?: throw IllegalStateException("No authenticated user session found.")

        val activityId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val parentActivity = ActivityHistory(
            id = activityId,
            userId = authUid,
            activityType = ActivityType.MEDICAL_TOOLS,
            status = ActivityStatus.PENDING,
            notes = "$amountNeeded× $toolName ($responsibleOrganisation)",
            createdAt = now,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        val toolDetails = MedicToolDetails(
            activityId = activityId,
            toolId = toolId,
            borrowDate = borrowDateMillis,
            pickupTime = pickupTime,
            durationOfUse = durationOfUse,
            amountNeeded = amountNeeded,
            responsibleOrganisation = responsibleOrganisation.trim(),
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        // 1. Save parent + child rows and optimistically decrement local catalog stock
        activityDetailsDao.upsertFullActivity(
            activity = parentActivity,
            medicToolDetail = toolDetails
        )
        activityDetailsDao.decrementToolStockLocally(toolId = toolId, amount = amountNeeded)

        // 2. Enqueue WorkManager to push request & trigger remote stock update
        pushAndScheduleSync()
    }

    suspend fun submitMedicineOrder(
        cartLines: List<MedicineCartLine>,
        pickupNote: String? = null
    ) {
        val validLines = cartLines.filter { it.orderQuantity > 0 }
        require(validLines.isNotEmpty()) { "Cart cannot be empty." }

        val authUid = supabase.auth.currentUserOrNull()?.id
            ?: authDao.observeCurrentAuth().first()?.id
            ?: throw IllegalStateException("No authenticated user session found.")

        val activityId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val totalPrice = validLines.sumOf { it.subtotal }
        val summaryNotes = validLines.joinToString(", ") { "${it.orderQuantity}× ${it.medicineName}" }

        val parentActivity = ActivityHistory(
            id = activityId,
            userId = authUid,
            activityType = ActivityType.MEDICINE_REQUEST,
            status = ActivityStatus.PENDING,
            notes = summaryNotes,
            createdAt = now,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        val orderHeader = MedicineOrderDetail(
            activityId = activityId,
            totalPrice = totalPrice,
            pickupNote = pickupNote?.trim()?.ifBlank { null },
            syncStatus = SyncStatus.PENDING_UPLOAD
        )

        val orderItems = validLines.map { line ->
            MedicineOrderItem(
                activityId = activityId,
                medicineId = line.medicineId,
                imageUrl = line.imageUrl,
                medicineName = line.medicineName,
                price = line.price,
                orderQuantity = line.orderQuantity,
                syncStatus = SyncStatus.PENDING_UPLOAD
            )
        }

        // 1. Atomic offline-first write + optimistic local stock decrement
        activityDetailsDao.upsertFullActivity(
            activity = parentActivity,
            medicineOrderDetail = orderHeader,
            medicineOrderItems = orderItems
        )
        validLines.forEach { line ->
            line.medicineId?.let { id ->
                activityDetailsDao.decrementMedicineStockLocally(
                    medicineId = id,
                    amount = line.orderQuantity
                )
            }
        }

        // 2. Schedule WorkManager to sync order & decrement remote stock
        pushAndScheduleSync()
    }

    suspend fun adminUpdateActivityStatus(
        activityId: String,
        newStatus: ActivityStatus,
        reasonNote: String? = null,
        restoreMedicToolStock: Boolean = false
    ) {
        val existing = activityDetailsDao.getActivityWithDetails(activityId)
            ?: throw IllegalStateException("Activity not found.")

        if (restoreMedicToolStock) {
            existing.medicToolDetail?.let { tool ->
                activityDetailsDao.incrementToolStockLocally(
                    toolId = tool.toolId,
                    amount = tool.amountNeeded
                )
            }
        }

        if (newStatus == ActivityStatus.REJECTED &&
            existing.activity.status != ActivityStatus.REJECTED &&
            existing.activity.activityType == ActivityType.MEDICINE_REQUEST
        ) {
            android.util.Log.d("ActivityRepository", "Restoring stock for ${existing.medicineOrderItems.size} items")
            existing.medicineOrderItems.forEach { item ->
                val medId = item.medicineId
                if (medId == null) {
                    android.util.Log.w("ActivityRepository", "medicineId is null for item ${item.medicineName}")
                } else {
                    activityDetailsDao.incrementMedicineStockLocally(
                        medicineId = medId,
                        amount = item.orderQuantity
                    )
                    try {
                        val remoteMed = supabase.postgrest.from("medicine_catalog").select {
                            filter { eq("medicine_id", medId) }
                        }.decodeSingleOrNull<MedicineCatalogDto>()
                        if (remoteMed != null) {
                            supabase.postgrest.from("medicine_catalog").update({
                                set("available_quantity", remoteMed.availableQuantity + item.orderQuantity)
                            }) {
                                filter { eq("medicine_id", medId) }
                            }
                            android.util.Log.d("ActivityRepository", "Restored remote stock for medId=$medId by ${item.orderQuantity}")
                        } else {
                            android.util.Log.w("ActivityRepository", "Remote medicine not found for medId=$medId")
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("ActivityRepository", "Failed to restore remote stock for medId=$medId", e)
                    }
                }
            }
        }

        val updatedNotes = reasonNote?.takeIf { it.isNotBlank() } ?: existing.activity.notes
        val now = System.currentTimeMillis()
        activityDetailsDao.upsertActivity(
            existing.activity.copy(
                status = newStatus,
                notes = updatedNotes,
                updatedAt = now,
                syncStatus = SyncStatus.PENDING_UPLOAD
            )
        )

        val supabaseStatus = newStatus.name.lowercase().replaceFirstChar { it.uppercase() }
        supabase.postgrest.from("activity_details").update({
            set("activity_status", supabaseStatus)
            if (!reasonNote.isNullOrBlank()) {
                set("notes", reasonNote)
            }
        }) {
            filter {
                eq("client_activity_id", activityId)
            }
        }

        activityDetailsDao.upsertActivity(
            existing.activity.copy(
                status = newStatus,
                notes = updatedNotes,
                updatedAt = now,
                syncStatus = SyncStatus.SYNCED
            )
        )
    }

    suspend fun adminAssignStaff(
        activityId: String,
        staffName: String,
        staffAvatarUri: String? = null
    ) {
        val existing = activityDetailsDao.getActivityWithDetails(activityId)
            ?: throw IllegalStateException("Activity not found.")

        val now = System.currentTimeMillis()
        runCatching {
            supabase.postgrest.from("activity_details").update({
                set("responsible_user_name", staffName)
            }) {
                filter {
                    eq("client_activity_id", activityId)
                }
            }
        }
        activityDetailsDao.upsertActivity(
            existing.activity.copy(
                responsibleUserName = staffName,
                updatedAt = now,
                syncStatus = SyncStatus.SYNCED
            )
        )
    }

    suspend fun getStaffMembers(): List<Auth> {
        return authDao.observeAllUserProfiles().first()
            .map { it.auth }
            .filter {
                it.role.equals("Staff", ignoreCase = true) ||
                    it.role.equals("Admin", ignoreCase = true)
            }
    }
}