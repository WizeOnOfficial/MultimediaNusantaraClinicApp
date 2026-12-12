package org.umn.multimedianusantaraclinic.data.local.auth

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import org.umn.multimedianusantaraclinic.data.components.ActivityStatus
import org.umn.multimedianusantaraclinic.data.components.ActivityType
import org.umn.multimedianusantaraclinic.data.components.ClassSection
import org.umn.multimedianusantaraclinic.data.components.ExtraAssistance
import org.umn.multimedianusantaraclinic.data.components.SyncStatus
import java.util.UUID

@Entity(
    tableName = "activity_list",
    foreignKeys = [
        ForeignKey(
            entity = Auth::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class ActivityHistory(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val activityType: ActivityType,
    val status: ActivityStatus = ActivityStatus.PENDING,
    val notes: String? = null,
    val responsibleUserId: Int? = null,
    val responsibleUserName: String? = null,
    val responsibleUserRole: String? = null,
    val responsibleUserAvatarUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
)

// 2. Child Table 1: Wheelchair Request (1-to-1)
@Entity(
    tableName = "wheelchair_request_details",
    foreignKeys = [
        ForeignKey(
            entity = ActivityHistory::class,
            parentColumns = ["id"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class WheelchairRequestDetails(
    @PrimaryKey val activityId: String,
    val serviceDate: Long,                 // Epoch millis
    val serviceTime: String,               // "HH:mm"
    val pickupLocation: String,            // CampusLocation.name or label
    val estimatedDuration: String,         // ServiceDuration.name or label
    val destinationLocation: String? = null,
    val extraAssistance: ExtraAssistance = ExtraAssistance.NO,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
)

// 3. Child Table 2: Report Misconduct (1-to-1)
@Entity(
    tableName = "misconduct_report_details",
    foreignKeys = [
        ForeignKey(
            entity = ActivityHistory::class,
            parentColumns = ["id"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MisconductReportDetails(
    @PrimaryKey val activityId: String,
    val misconductType: String,            // MisconductType.name or label
    val location: String,                  // CampusLocation.name or label
    val incidentTime: String,              // "HH:mm"
    val description: String,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
)

// 4. Child Table 3: Leave of Absence (1-to-1)
@Entity(
    tableName = "leave_of_absence_details",
    foreignKeys = [
        ForeignKey(
            entity = ActivityHistory::class,
            parentColumns = ["id"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class LeaveOfAbsenceDetails(
    @PrimaryKey val activityId: String,
    val absenceDate: Long,                 // Epoch millis
    val subjectName: String,
    val classSection: ClassSection,        // Enum A - G
    val description: String,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
)

// 5. Child Table 4: Request Medical Service (1-to-1)
@Entity(
    tableName = "medical_service_details",
    foreignKeys = [
        ForeignKey(
            entity = ActivityHistory::class,
            parentColumns = ["id"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MedicalServiceDetails(
    @PrimaryKey val activityId: String,
    val eventDate: Long,                   // Epoch millis
    val eventTime: String,                 // "HH:mm"
    val eventLocation: String,             // CampusLocation.name or label
    val eventDetails: String,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
)

// 6. Child Table 5: Medical Checkup (1-to-1)
@Entity(
    tableName = "medical_checkup_details",
    foreignKeys = [
        ForeignKey(
            entity = ActivityHistory::class,
            parentColumns = ["id"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MedicalCheckupDetails(
    @PrimaryKey val activityId: String,
    val symptoms: String,
    val diagnosis: String? = null,
    val doctorNotes: String? = null,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
)

// 7. Shared Child Attachment Table (1-to-Many for Leave of Absence & Medical Checkup)
@Entity(
    tableName = "activity_attachments",
    foreignKeys = [
        ForeignKey(
            entity = ActivityHistory::class,
            parentColumns = ["id"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["activityId"])]
)
data class ActivityAttachment(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val activityId: String,
    val fileName: String,
    val mimeType: String? = null,          // e.g., "image/jpeg", "application/pdf"
    val localUri: String? = null,          // Local CameraX/DocumentPicker Uri while PENDING_UPLOAD
    val remoteStoragePath: String? = null, // "<auth_uid>/<activity_id>/<filename>"
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
)

@Entity(tableName = "medic_tool_catalog")
data class MedicToolCatalog(
    @PrimaryKey
    val toolId: Int,
    val toolName: String,
    val description: String,
    val availableQuantity: Int,
    val iconName: String
)

@Entity(
    tableName = "medic_tool_details",
    foreignKeys = [
        ForeignKey(
            entity = ActivityHistory::class,
            parentColumns = ["id"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MedicToolCatalog::class,
            parentColumns = ["toolId"],
            childColumns = ["toolId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("toolId")]
)
data class MedicToolDetails(
    @PrimaryKey
    val activityId: String,
    val toolId: Int,
    val borrowDate: Long,
    val pickupTime: String,
    val durationOfUse: Int,
    val amountNeeded: Int,
    val responsibleOrganisation: String,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
)

@Entity(tableName = "medicine_catalog")
data class MedicineCatalog(
    @PrimaryKey
    val medicineId: Int,
    val medicineName: String,
    val category: String,
    val composition: String,
    val indication: String,
    val price: Double,
    val availableQuantity: Int,
    val imageUrl: String? = null
)

@Entity(
    tableName = "medicine_order_details",
    foreignKeys = [
        ForeignKey(
            entity = ActivityHistory::class,
            parentColumns = ["id"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MedicineOrderDetail(
    @PrimaryKey
    val activityId: String,
    val totalPrice: Double,
    val pickupNote: String? = null,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
)

@Entity(
    tableName = "medicine_order_items",
    foreignKeys = [
        ForeignKey(
            entity = MedicineOrderDetail::class,
            parentColumns = ["activityId"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MedicineCatalog::class,
            parentColumns = ["medicineId"],
            childColumns = ["medicineId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("activityId"), Index("medicineId")]
)
data class MedicineOrderItem(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val activityId: String,
    val medicineId: Int?,
    val imageUrl: String? = null,
    val medicineName: String,
    val price: Double,
    val orderQuantity: Int,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD
)

// 8. Combined Relational Model (Annotate DAO queries returning this with @Transaction)
data class ActivityWithDetails(
    @Embedded val activity: ActivityHistory,
    @Relation(parentColumn = "id", entityColumn = "activityId")
    val wheelchairRequest: WheelchairRequestDetails? = null,
    @Relation(parentColumn = "id", entityColumn = "activityId")
    val misconductReport: MisconductReportDetails? = null,
    @Relation(parentColumn = "id", entityColumn = "activityId")
    val leaveOfAbsence: LeaveOfAbsenceDetails? = null,
    @Relation(parentColumn = "id", entityColumn = "activityId")
    val medicalService: MedicalServiceDetails? = null,
    @Relation(parentColumn = "id", entityColumn = "activityId")
    val medicalCheckup: MedicalCheckupDetails? = null,
    @Relation(parentColumn = "id", entityColumn = "activityId")
    val medicToolDetail: MedicToolDetails? = null,
    @Relation(parentColumn = "id", entityColumn = "activityId")
    val medicineOrderDetail: MedicineOrderDetail? = null,
    @Relation(parentColumn = "id", entityColumn = "activityId")
    val medicineOrderItems: List<MedicineOrderItem> = emptyList(),
    @Relation(parentColumn = "id", entityColumn = "activityId")
    val attachments: List<ActivityAttachment> = emptyList()
)