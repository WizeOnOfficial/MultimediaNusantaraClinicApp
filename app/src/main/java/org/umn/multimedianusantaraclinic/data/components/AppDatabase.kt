package org.umn.multimedianusantaraclinic.data.components

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.local.auth.ActivityAttachment
import org.umn.multimedianusantaraclinic.data.local.auth.ActivityDetailsDao
import org.umn.multimedianusantaraclinic.data.local.auth.ActivityHistory
import org.umn.multimedianusantaraclinic.data.local.auth.Allergy
import org.umn.multimedianusantaraclinic.data.local.auth.AllergyCatalog
import org.umn.multimedianusantaraclinic.data.local.auth.Announcement
import org.umn.multimedianusantaraclinic.data.local.auth.AnnouncementDao
import org.umn.multimedianusantaraclinic.data.local.auth.Auth
import org.umn.multimedianusantaraclinic.data.local.auth.AuthDao
import org.umn.multimedianusantaraclinic.data.local.auth.HealthCondition
import org.umn.multimedianusantaraclinic.data.local.auth.HealthConditionCatalog
import org.umn.multimedianusantaraclinic.data.local.auth.LeaveOfAbsenceDetails
import org.umn.multimedianusantaraclinic.data.local.auth.MajorCatalog
import org.umn.multimedianusantaraclinic.data.local.auth.MedicToolCatalog
import org.umn.multimedianusantaraclinic.data.local.auth.MedicToolDetails
import org.umn.multimedianusantaraclinic.data.local.auth.MedicalCheckupDetails
import org.umn.multimedianusantaraclinic.data.local.auth.MedicalServiceDetails
import org.umn.multimedianusantaraclinic.data.local.auth.MedicineCatalog
import org.umn.multimedianusantaraclinic.data.local.auth.MedicineOrderDetail
import org.umn.multimedianusantaraclinic.data.local.auth.MedicineOrderItem
import org.umn.multimedianusantaraclinic.data.local.auth.MisconductReportDetails
import org.umn.multimedianusantaraclinic.data.local.auth.StudentInfo
import org.umn.multimedianusantaraclinic.data.local.auth.UserProfile
import org.umn.multimedianusantaraclinic.data.local.auth.WheelchairRequestDetails

@Database(
    entities = [
        Announcement::class,
        Auth::class,
        StudentInfo::class,
        Allergy::class,
        HealthCondition::class,
        ActivityHistory::class,
        MedicalCheckupDetails::class,
        WheelchairRequestDetails::class,
        MisconductReportDetails::class,
        LeaveOfAbsenceDetails::class,
        MedicalServiceDetails::class,
        MedicToolCatalog::class,
        MedicToolDetails::class,
        MedicineCatalog::class,
        MedicineOrderDetail::class,
        MedicineOrderItem::class,
        ActivityAttachment::class,
        AllergyCatalog::class,
        HealthConditionCatalog::class,
        MajorCatalog::class
    ],
    version = 6,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun authDao(): AuthDao
    abstract fun activityDetailsDao(): ActivityDetailsDao
    abstract fun announcementDao(): AnnouncementDao
}