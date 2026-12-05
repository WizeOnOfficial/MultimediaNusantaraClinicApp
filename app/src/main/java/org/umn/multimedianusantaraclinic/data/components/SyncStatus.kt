package org.umn.multimedianusantaraclinic.data.components

import androidx.room.TypeConverter
import org.umn.multimedianusantaraclinic.data.local.auth.ExtraAssistance

enum class SyncStatus {
    SYNCED,
    PENDING_UPLOAD,
    PENDING_DELETE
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