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
import org.umn.multimedianusantaraclinic.data.local.auth.Allergy
import org.umn.multimedianusantaraclinic.data.local.auth.Auth
import org.umn.multimedianusantaraclinic.data.local.auth.AuthDao
import org.umn.multimedianusantaraclinic.data.local.auth.HealthCondition
import org.umn.multimedianusantaraclinic.data.local.auth.StudentInfo
import org.umn.multimedianusantaraclinic.data.local.auth.UserProfile

@Database(
    entities = [
        Auth::class, StudentInfo::class, Allergy::class, HealthCondition::class
    ],
    version = 1,
    exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun authDao(): AuthDao

//    companion object {
//        @Volatile
//        private var INSTANCE: AppDatabase? = null
//
//        fun getDatabase(context: Context): AppDatabase {
//            return INSTANCE ?: synchronized(this) {
//                val instance = Room.databaseBuilder(
//                    context.applicationContext,
//                    AppDatabase::class.java,
//                    "MncClinic.db"
//                )
//                    .fallbackToDestructiveMigration(dropAllTables = true)
//                    .addCallback(DatabaseCallback())
//                    .build()
//                INSTANCE = instance
//                instance
//            }
//        }
//    }

//    private class DatabaseCallback : Callback() {
//        override fun onCreate(db: SupportSQLiteDatabase) {
//            super.onCreate(db)
//            INSTANCE?.let { database ->
//                CoroutineScope(Dispatchers.IO).launch {
//                    database.authDao().upsertAuth(
//                        Auth(
//                            role = "ADMIN",
//                            name = "Admin Clinic",
//                            email = "admin@gmail.com",
//                            password = PasswordHasher.hash("123456"),
//                            phone = "08123456789",
//                            birth_date = 0L
//                        )
//                    )
//                }
//            }
//        }
//    }
}