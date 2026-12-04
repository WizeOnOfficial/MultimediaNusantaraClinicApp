package org.umn.multimedianusantaraclinic.data.local.auth

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import org.umn.multimedianusantaraclinic.data.components.SyncStatus

@Entity(tableName = "auth")
data class Auth(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val role: String,
    val name: String,
    val email: String,
    val password: String,
    val phone: String,
    val birth_date: Long,
)

@Entity(
    tableName = "student_info",
    foreignKeys = [
        ForeignKey(
            entity = Auth::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"], unique = true)]
)
data class StudentInfo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val nim: String,
    val batchYear: Int,
    val major: String,
)

@Entity(
    tableName = "allergy",
    foreignKeys = [
        ForeignKey(
            entity = Auth::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"], unique = true)]
)
data class Allergy(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val allergy: List<String>,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

@Entity(
    tableName = "health_condition",
    foreignKeys = [
        ForeignKey(
            entity = Auth::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"], unique = true)]
)
data class HealthCondition(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val healthCondition: List<String>,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

data class UserProfile(
    @Embedded val auth: Auth,

    @Relation(
        parentColumn = "id",
        entityColumn = "userId"
    )
    val studentInfo: StudentInfo?,

    @Relation(
        parentColumn = "id",
        entityColumn = "userId"
    )
    val allergy: Allergy?,

    @Relation(
        parentColumn = "id",
        entityColumn = "userId"
    )
    val healthCondition: HealthCondition?
)