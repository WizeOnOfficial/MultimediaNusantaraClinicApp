package org.umn.multimedianusantaraclinic.data.local.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.umn.multimedianusantaraclinic.data.components.ActivityStatus
import org.umn.multimedianusantaraclinic.data.components.ActivityType
import org.umn.multimedianusantaraclinic.data.components.ClassSection
import org.umn.multimedianusantaraclinic.data.components.ExtraAssistance
import org.umn.multimedianusantaraclinic.data.components.SyncStatus
import org.umn.multimedianusantaraclinic.data.components.toActivityStatus
import org.umn.multimedianusantaraclinic.data.components.toDbEnumValue
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

// Add these two lightweight projection DTOs alongside ActivityDetailsDto:
@Serializable
data class UserIdLookupDto(
    @SerialName("user_id") val userId: Int
)

@Serializable
data class RemoteActivityIdDto(
    @SerialName("activity_id") val activityId: Int
)

// Fix @SerialName("activity_status") on ActivityDetailsDto:
@Serializable
data class ActivityDetailsDto(
    @SerialName("activity_id") val activityId: Int? = null,
    @SerialName("client_activity_id") val clientActivityId: String,
    @SerialName("user_id") val userId: Int,
    @SerialName("activity_type") val activityType: String,
    @SerialName("activity_status") val activityStatus: String = "Pending",
    val notes: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class AssignedStaffDto(
    @SerialName("user_id") val userId: Int,
    @SerialName("name") val name: String,
    @SerialName("role") val role: String,
    @SerialName("avatar_url") val avatarUrl: String? = null
)

@Serializable
data class RemoteActivityPullDto(
    @SerialName("activity_id") val activityId: Int,
    @SerialName("client_activity_id") val clientActivityId: String,
    @SerialName("activity_type") val activityType: String,
    @SerialName("activity_date") val activityDate: String,
    @SerialName("activity_status") val activityStatus: String,
    @SerialName("notes") val notes: String? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("responsible_user") val responsibleUser: AssignedStaffDto? = null,
    @SerialName("wheelchair_request_details") val wheelchair: WheelchairRequestDto? = null,
    @SerialName("misconduct_report_details") val misconduct: MisconductReportDto? = null,
    @SerialName("leave_of_absence_details") val leaveOfAbsence: LeaveOfAbsenceDto? = null,
    @SerialName("medical_service_details") val medicalService: MedicalServiceDto? = null,
    @SerialName("medical_checkup_details") val medicalCheckup: MedicalCheckupDto? = null,
    @SerialName("medic_tool_details") val medicTool: MedicToolDetailsDto? = null,
    @SerialName("medicine_order_details") val medicineOrder: RemoteMedicineOrderPullDto? = null,
    @SerialName("activity_attachments") val attachments: List<ActivityAttachmentDto> = emptyList()
)

@Serializable
data class RemoteMedicineOrderPullDto(
    @SerialName("activity_id") val activityId: Int,
    @SerialName("total_price") val totalPrice: Double,
    @SerialName("pickup_note") val pickupNote: String? = null,
    @SerialName("medicine_order_items") val items: List<MedicineOrderItemDto> = emptyList()
)

@Serializable
data class WheelchairRequestDto(
    @SerialName("activity_id") val activityId: Int,
    @SerialName("service_date") val serviceDate: String, // "YYYY-MM-DD"
    @SerialName("service_time") val serviceTime: String, // "HH:mm"
    @SerialName("pickup_location") val pickupLocation: String,
    @SerialName("estimated_duration") val estimatedDuration: String,
    @SerialName("destination_location") val destinationLocation: String? = null,
    @SerialName("extra_assistance") val extraAssistance: String = ExtraAssistance.NO.name
)

@Serializable
data class MisconductReportDto(
    @SerialName("activity_id") val activityId: Int,
    @SerialName("misconduct_type") val misconductType: String,
    val location: String,
    @SerialName("incident_time") val incidentTime: String, // "HH:mm"
    val description: String
)

@Serializable
data class LeaveOfAbsenceDto(
    @SerialName("activity_id") val activityId: Int,
    @SerialName("absence_date") val absenceDate: String, // "YYYY-MM-DD"
    @SerialName("subject_name") val subjectName: String,
    @SerialName("class_section") val classSection: String, // "A".."G"
    val description: String
)

@Serializable
data class MedicalServiceDto(
    @SerialName("activity_id") val activityId: Int,
    @SerialName("event_date") val eventDate: String, // "YYYY-MM-DD"
    @SerialName("event_time") val eventTime: String, // "HH:mm"
    @SerialName("event_location") val eventLocation: String,
    @SerialName("event_details") val eventDetails: String
)

@Serializable
data class MedicalCheckupDto(
    @SerialName("activity_id") val activityId: Int,
    val symptoms: String,
    val diagnosis: String? = null,
    @SerialName("doctor_notes") val doctorNotes: String? = null
)

@Serializable
data class MedicToolCatalogDto(
    @SerialName("tool_id") val toolId: Int,
    @SerialName("tool_name") val toolName: String,
    @SerialName("description") val description: String,
    @SerialName("available_quantity") val availableQuantity: Int,
    @SerialName("icon_name") val iconName: String
)

@Serializable
data class MedicToolDetailsDto(
    @SerialName("activity_id") val activityId: Int,
    @SerialName("tool_id") val toolId: Int,
    @SerialName("borrow_date") val borrowDate: String,
    @SerialName("pickup_time") val pickupTime: String,
    @SerialName("duration_of_use") val durationOfUse: Int,
    @SerialName("amount_needed") val amountNeeded: Int,
    @SerialName("responsible_organisation") val responsibleOrganisation: String
)

@Serializable
data class MedicineCatalogDto(
    @SerialName("medicine_id") val medicineId: Int,
    @SerialName("medicine_name") val medicineName: String,
    @SerialName("category") val category: String,
    @SerialName("composition") val composition: String,
    @SerialName("indication") val indication: String,
    @SerialName("price") val price: Double,
    @SerialName("available_quantity") val availableQuantity: Int,
    @SerialName("image_url") val imageUrl: String? = null
)

@Serializable
data class MedicineOrderDetailDto(
    @SerialName("activity_id") val activityId: Int,
    @SerialName("total_price") val totalPrice: Double,
    @SerialName("pickup_note") val pickupNote: String? = null
)

@Serializable
data class MedicineOrderItemDto(
    @SerialName("client_item_id") val clientItemId: String,
    @SerialName("activity_id") val activityId: Int,
    @SerialName("medicine_id") val medicineId: Int? = null,
    @SerialName("medicine_name") val medicineName: String,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("unit_price") val unitPrice: Double,
    @SerialName("order_quantity") val orderQuantity: Int
)

@Serializable
data class ActivityAttachmentDto(
    @SerialName("attachment_id") val attachmentId: Int? = null,
    @SerialName("client_attachment_id") val clientAttachmentId: String,
    @SerialName("activity_id") val activityId: Int,
    @SerialName("file_name") val fileName: String,
    @SerialName("mime_type") val mimeType: String? = null,
    @SerialName("storage_path") val storagePath: String
)

// --- Date Conversion Helpers ---

private fun Long.toIsoDateString(): String =
    Instant.ofEpochMilli(this)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .toString()

private fun String.isoDateToEpochMillis(): Long =
    runCatching {
        LocalDate.parse(this).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }.getOrDefault(0L)

fun String.toActivityType(): ActivityType = when (this) {
    "Wheelchair" -> ActivityType.WHEELCHAIR_REQUEST
    "Misconduct" -> ActivityType.MISCONDUCT_REPORT
    "Checkup" -> ActivityType.MEDICAL_CHECKUP
    "Absence" -> ActivityType.LEAVE_OF_ABSENCE
    "Service" -> ActivityType.MEDICAL_SERVICE_REQUEST
    "Tools" -> ActivityType.MEDICAL_TOOLS
    "Medicine" -> ActivityType.MEDICINE_REQUEST
    else -> runCatching { ActivityType.valueOf(this) }.getOrDefault(ActivityType.MEDICAL_CHECKUP)
}

// --- Local -> Remote Mappers ---

fun RemoteActivityPullDto.toParentEntity(userId: String) = ActivityHistory(
    id = clientActivityId,
    userId = userId,
    activityType = activityType.toActivityType(),
    status = activityStatus.toActivityStatus(),
    notes = notes,
    responsibleUserId = responsibleUser?.userId,
    responsibleUserName = responsibleUser?.name,
    responsibleUserRole = responsibleUser?.role,
    responsibleUserAvatarUrl = responsibleUser?.avatarUrl,
    createdAt = Instant.parse(createdAt).toEpochMilli(),
    updatedAt = Instant.parse(updatedAt).toEpochMilli(),
    syncStatus = SyncStatus.SYNCED
)

fun ActivityHistory.toDto(dbUserId: Int) = ActivityDetailsDto(
    clientActivityId = id,
    userId = dbUserId,
    activityType = activityType.toDbEnumValue(),
    activityStatus = status.toDbEnumValue(),
    notes = notes
)

fun WheelchairRequestDetails.toDto(remoteActivityId: Int) = WheelchairRequestDto(
    activityId = remoteActivityId,
    serviceDate = serviceDate.toIsoDateString(),
    serviceTime = serviceTime,
    pickupLocation = pickupLocation,
    estimatedDuration = estimatedDuration,
    destinationLocation = destinationLocation,
    extraAssistance = extraAssistance.name
)

fun MisconductReportDetails.toDto(remoteActivityId: Int) = MisconductReportDto(
    activityId = remoteActivityId,
    misconductType = misconductType,
    location = location,
    incidentTime = incidentTime,
    description = description
)

fun LeaveOfAbsenceDetails.toDto(remoteActivityId: Int) = LeaveOfAbsenceDto(
    activityId = remoteActivityId,
    absenceDate = absenceDate.toIsoDateString(),
    subjectName = subjectName,
    classSection = classSection.name,
    description = description
)

fun MedicalServiceDetails.toDto(remoteActivityId: Int) = MedicalServiceDto(
    activityId = remoteActivityId,
    eventDate = eventDate.toIsoDateString(),
    eventTime = eventTime,
    eventLocation = eventLocation,
    eventDetails = eventDetails
)

fun MedicalCheckupDetails.toDto(remoteActivityId: Int) = MedicalCheckupDto(
    activityId = remoteActivityId,
    symptoms = symptoms,
    diagnosis = diagnosis,
    doctorNotes = doctorNotes
)

fun MedicToolCatalogDto.toEntity() = MedicToolCatalog(
    toolId = toolId,
    toolName = toolName,
    description = description,
    availableQuantity = availableQuantity,
    iconName = iconName
)

fun MedicToolDetails.toDto(remoteActivityId: Int) = MedicToolDetailsDto(
    activityId = remoteActivityId,
    toolId = toolId,
    borrowDate = borrowDate.toIsoDateString(),
    pickupTime = pickupTime,
    durationOfUse = durationOfUse,
    amountNeeded = amountNeeded,
    responsibleOrganisation = responsibleOrganisation
)

fun MedicToolDetailsDto.toEntity(localActivityId: String) = MedicToolDetails(
    activityId = localActivityId,
    toolId = toolId,
    borrowDate = borrowDate.isoDateToEpochMillis(),
    pickupTime = pickupTime,
    durationOfUse = durationOfUse,
    amountNeeded = amountNeeded,
    responsibleOrganisation = responsibleOrganisation,
    syncStatus = SyncStatus.SYNCED
)

fun ActivityAttachment.toDto(remoteActivityId: Int, uploadedStoragePath: String) = ActivityAttachmentDto(
    clientAttachmentId = id,
    activityId = remoteActivityId,
    fileName = fileName,
    mimeType = mimeType,
    storagePath = uploadedStoragePath
)

// --- Remote -> Local Mappers ---

fun ActivityDetailsDto.toEntity(authUid: String) = ActivityHistory(
    id = clientActivityId,
    userId = authUid,
    activityType = activityType.toActivityType(),
    status = activityStatus.toActivityStatus(),
    notes = notes,
    syncStatus = SyncStatus.SYNCED
)

fun WheelchairRequestDto.toEntity(localActivityId: String) = WheelchairRequestDetails(
    activityId = localActivityId,
    serviceDate = serviceDate.isoDateToEpochMillis(),
    serviceTime = serviceTime,
    pickupLocation = pickupLocation,
    estimatedDuration = estimatedDuration,
    destinationLocation = destinationLocation,
    extraAssistance = runCatching { ExtraAssistance.valueOf(extraAssistance) }
        .getOrDefault(ExtraAssistance.NO),
    syncStatus = SyncStatus.SYNCED
)

fun MisconductReportDto.toEntity(localActivityId: String) = MisconductReportDetails(
    activityId = localActivityId,
    misconductType = misconductType,
    location = location,
    incidentTime = incidentTime,
    description = description,
    syncStatus = SyncStatus.SYNCED
)

fun LeaveOfAbsenceDto.toEntity(localActivityId: String) = LeaveOfAbsenceDetails(
    activityId = localActivityId,
    absenceDate = absenceDate.isoDateToEpochMillis(),
    subjectName = subjectName,
    classSection = runCatching { ClassSection.valueOf(classSection) }
        .getOrDefault(ClassSection.A),
    description = description,
    syncStatus = SyncStatus.SYNCED
)

fun MedicalServiceDto.toEntity(localActivityId: String) = MedicalServiceDetails(
    activityId = localActivityId,
    eventDate = eventDate.isoDateToEpochMillis(),
    eventTime = eventTime,
    eventLocation = eventLocation,
    eventDetails = eventDetails,
    syncStatus = SyncStatus.SYNCED
)

fun MedicalCheckupDto.toEntity(localActivityId: String) = MedicalCheckupDetails(
    activityId = localActivityId,
    symptoms = symptoms,
    diagnosis = diagnosis,
    doctorNotes = doctorNotes,
    syncStatus = SyncStatus.SYNCED
)

fun ActivityAttachmentDto.toEntity(localActivityId: String) = ActivityAttachment(
    id = clientAttachmentId,
    activityId = localActivityId,
    fileName = fileName,
    mimeType = mimeType,
    localUri = null,
    remoteStoragePath = storagePath,
    syncStatus = SyncStatus.SYNCED
)

fun MedicineCatalogDto.toEntity() = MedicineCatalog(
    medicineId = medicineId,
    medicineName = medicineName,
    category = category,
    composition = composition,
    indication = indication,
    price = price,
    availableQuantity = availableQuantity,
    imageUrl = imageUrl
)

fun MedicineOrderDetail.toDto(remoteActivityId: Int) = MedicineOrderDetailDto(
    activityId = remoteActivityId,
    totalPrice = totalPrice,
    pickupNote = pickupNote
)

fun MedicineOrderItem.toDto(remoteActivityId: Int) = MedicineOrderItemDto(
    clientItemId = id,
    activityId = remoteActivityId,
    medicineId = medicineId,
    medicineName = medicineName,
    imageUrl = imageUrl,
    unitPrice = price,
    orderQuantity = orderQuantity
)