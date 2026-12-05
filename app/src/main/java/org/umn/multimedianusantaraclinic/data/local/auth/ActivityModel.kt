package org.umn.multimedianusantaraclinic.data.local.auth

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import org.umn.multimedianusantaraclinic.data.components.SyncStatus
import java.util.UUID

enum class ExtraAssistance {
    YES,
    NO
}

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
    indices = [Index(value = ["userId"])]
)

data class ActivityHistory(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val activityType: String, // e.g., "MEDICAL_CHECKUP", "WHEELCHAIR_REQUEST"
    val status: String,       // e.g., "ONGOING", "COMPLETED", "CANCELLED"
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

// 2. Child Detail Table 1: Medical Checkup (1-to-1 with ActivityHistory)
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
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

// 3. Child Detail Table 2: Wheelchair Request (1-to-1 with ActivityHistory)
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
    val pickupLocation: String,
    val destinationLocation: String? = null,
    val extraAssistance: ExtraAssistance = ExtraAssistance.NO,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

// 4. Child Attachment Table (1-to-Many for checkup-attachments bucket)
@Entity(
    tableName = "checkup_attachments",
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
data class CheckupAttachment(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val activityId: String,
    val fileName: String,
    val localUri: String? = null,          // Local CameraX/Gallery Uri while PENDING_UPLOAD
    val remoteStoragePath: String? = null, // "<auth_uid>/<activity_id>/<filename>"
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

// 5. Combined Relational Model for UI & ViewModel consumption
data class ActivityWithDetails(
    @Embedded val activity: ActivityHistory,

    @Relation(
        parentColumn = "id",
        entityColumn = "activityId"
    )
    val medicalCheckup: MedicalCheckupDetails?,

    @Relation(
        parentColumn = "id",
        entityColumn = "activityId"
    )
    val wheelchairRequest: WheelchairRequestDetails?,

    @Relation(
        parentColumn = "id",
        entityColumn = "activityId"
    )
    val attachments: List<CheckupAttachment>
)