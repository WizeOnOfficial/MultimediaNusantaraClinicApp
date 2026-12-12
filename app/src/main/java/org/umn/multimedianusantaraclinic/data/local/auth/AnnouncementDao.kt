package org.umn.multimedianusantaraclinic.data.local.auth

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AnnouncementDao {

    @Query("SELECT * FROM announcements ORDER BY announcementId DESC")
    fun observeAllAnnouncements(): Flow<List<Announcement>>

    @Query("SELECT COUNT(*) FROM announcements WHERE isRead = 0")
    fun observeUnreadCount(): Flow<Int>

    @Query("SELECT COALESCE(MAX(announcementId), 0) FROM announcements")
    suspend fun getLatestAnnouncementId(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAnnouncements(items: List<Announcement>)

    @Query("UPDATE announcements SET isRead = 1 WHERE announcementId = :announcementId")
    suspend fun markAsRead(announcementId: Int)

    @Query("UPDATE announcements SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("DELETE FROM announcements")
    suspend fun clearAnnouncements()
}