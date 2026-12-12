package org.umn.multimedianusantaraclinic.data.components

import androidx.room.TypeConverter

enum class SyncStatus {
    SYNCED,
    PENDING_UPLOAD,
    PENDING_DELETE
}