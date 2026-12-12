package org.umn.multimedianusantaraclinic.data.local.auth

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "announcements")
data class Announcement(
    @PrimaryKey val announcementId: Int,
    val title: String,
    val body: String,
    val createdAt: String,
    val isRead: Boolean = false,
    val alertType: String = "GENERAL"
)