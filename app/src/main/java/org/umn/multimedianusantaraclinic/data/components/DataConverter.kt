package org.umn.multimedianusantaraclinic.data.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.TypeConverter
import org.umn.multimedianusantaraclinic.data.local.auth.ActivityHistory
import org.umn.multimedianusantaraclinic.data.local.auth.RemoteActivityPullDto
import org.umn.multimedianusantaraclinic.data.local.auth.toActivityType
import kotlin.time.Instant

// FOR ACTIVITY
enum class ActivityType(val label: String) {
    MEDICAL_CHECKUP("Medical Checkup"),
    WHEELCHAIR_REQUEST("Wheelchair Assistance"),
    MISCONDUCT_REPORT("Report Misconduct"),
    LEAVE_OF_ABSENCE("Leave of Absence"),
    MEDICAL_SERVICE_REQUEST("Medical Service"),
    MEDICAL_TOOLS("Medical Tools"),
    MEDICINE_REQUEST("Medicine Request")
}

enum class ActivityStatus {
    PENDING,
    ONGOING,
    COMPLETED,
    APPROVED,
    REJECTED,
    CANCELLED
}

enum class ExtraAssistance {
    YES,
    NO
}

enum class ClassSection {
    A, B, C, D, E, F, G
}

enum class CampusLocation(val label: String) {
    LOBBY_A("Building A Lobby"),
    LOBBY_B("Building B Lobby"),
    LOBBY_C("Building C Lobby"),
    NEW_MEDIA_TOWER("New Media Tower"),
    LECTURE_HALL("Lecture Hall"),
    CANTEEN("Campus Canteen"),
    LIBRARY("Library"),
    SPORTS_HALL("Sports Hall / Field"),
    PARKING_AREA("Parking Area"),
    CLINIC("MNC Clinic")
}

enum class ServiceDuration(val label: String) {
    FIFTEEN_MINS("15 Minutes"),
    THIRTY_MINS("30 Minutes"),
    FORTY_FIVE_MINS("45 Minutes"),
    ONE_HOUR("1 Hour"),
    MORE_THAN_ONE_HOUR("> 1 Hour")
}

enum class MisconductType(val label: String) {
    BULLYING_HARASSMENT("Bullying / Harassment"),
    PHYSICAL_ALTERCATION("Physical Altercation"),
    PROPERTY_DAMAGE("Property Damage / Vandalism"),
    SMOKING_SUBSTANCE("Smoking / Prohibited Substance"),
    SAFETY_VIOLATION("Safety / Security Violation"),
    OTHER("Other")
}

fun ActivityType.toDbEnumValue(): String = when (this) {
    ActivityType.WHEELCHAIR_REQUEST -> "Wheelchair"
    ActivityType.MISCONDUCT_REPORT -> "Misconduct"
    ActivityType.MEDICAL_CHECKUP -> "Checkup"
    ActivityType.LEAVE_OF_ABSENCE -> "Absence"
    ActivityType.MEDICAL_SERVICE_REQUEST -> "Service"
    ActivityType.MEDICAL_TOOLS -> "Tools"
    ActivityType.MEDICINE_REQUEST -> "Medicine"
}

fun ActivityStatus.toDbEnumValue(): String = when (this) {
    ActivityStatus.PENDING -> "Pending"
    ActivityStatus.APPROVED -> "Approved"
    ActivityStatus.REJECTED -> "Rejected"
    ActivityStatus.ONGOING -> "Ongoing"
    ActivityStatus.COMPLETED -> "Completed"
    ActivityStatus.CANCELLED -> "Cancelled"
}

fun String.toActivityStatus(): ActivityStatus = when (this) {
    "Pending" -> ActivityStatus.PENDING
    "Approved" -> ActivityStatus.APPROVED
    "Rejected" -> ActivityStatus.REJECTED
    "Ongoing" -> ActivityStatus.ONGOING
    "Completed" -> ActivityStatus.COMPLETED
    "Cancelled" -> ActivityStatus.CANCELLED
    else -> ActivityStatus.PENDING
}

fun String.toMedicToolIcon(): ImageVector = when (this) {
    "Thermostat" -> Icons.Default.Thermostat
    "MonitorHeart" -> Icons.Default.MonitorHeart
    "LocalHospital" -> Icons.Default.LocalHospital
    "Air" -> Icons.Default.Air
    "Healing" -> Icons.Default.Healing
    else -> Icons.Default.MedicalServices
}

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString(separator = "|||")

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split("|||")

    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String = status.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus = SyncStatus.valueOf(value)

    @TypeConverter
    fun fromAssistanceNeeded(value: ExtraAssistance): String = value.name

    @TypeConverter
    fun toAssistanceNeeded(value: String): ExtraAssistance = ExtraAssistance.valueOf(value)
}

class ActivityTypeConverters {
    @TypeConverter
    fun fromActivityType(value: ActivityType): String = value.name

    @TypeConverter
    fun toActivityType(value: String): ActivityType =
        runCatching { ActivityType.valueOf(value) }.getOrDefault(ActivityType.MEDICAL_CHECKUP)

    @TypeConverter
    fun fromActivityStatus(value: ActivityStatus): String = value.name

    @TypeConverter
    fun toActivityStatus(value: String): ActivityStatus =
        runCatching { ActivityStatus.valueOf(value) }.getOrDefault(ActivityStatus.PENDING)

    @TypeConverter
    fun fromExtraAssistance(value: ExtraAssistance): String = value.name

    @TypeConverter
    fun toExtraAssistance(value: String): ExtraAssistance =
        runCatching { ExtraAssistance.valueOf(value) }.getOrDefault(ExtraAssistance.NO)

    @TypeConverter
    fun fromClassSection(value: ClassSection): String = value.name

    @TypeConverter
    fun toClassSection(value: String): ClassSection =
        runCatching { ClassSection.valueOf(value) }.getOrDefault(ClassSection.A)
}