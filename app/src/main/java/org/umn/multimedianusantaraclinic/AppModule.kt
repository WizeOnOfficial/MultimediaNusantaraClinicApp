package org.umn.multimedianusantaraclinic

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.work.WorkManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.serializer.KotlinXSerializer
import io.github.jan.supabase.storage.Storage
import jakarta.inject.Singleton
import kotlinx.serialization.json.Json
import org.umn.multimedianusantaraclinic.data.components.AppDatabase
import org.umn.multimedianusantaraclinic.data.local.auth.ActivityDetailsDao
import org.umn.multimedianusantaraclinic.data.local.auth.AnnouncementDao
import org.umn.multimedianusantaraclinic.data.local.auth.AuthDao

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "mnc_database"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .addCallback(object : androidx.room.RoomDatabase.Callback() {
                private fun seed(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        INSERT OR IGNORE INTO auth (id, role, name, email, phone, birth_date, syncStatus)
                        VALUES ('admin_user_id_123', 'Admin', 'System Administrator', 'admin@umn.ac.id', '+6281100000000', 0, 'SYNCED');
                        """.trimIndent()
                    )
                }

                override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                    super.onCreate(db)
                    seed(db)
                }

                override fun onOpen(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                    super.onOpen(db)
                    seed(db)
                }
            })
            .build()
    }

    @Provides
    fun provideAuthDao(db: AppDatabase): AuthDao = db.authDao()

    @Provides
    @Singleton
    fun provideSupabaseClient(): SupabaseClient {
        return createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY
        ) {
            defaultSerializer = KotlinXSerializer(
                Json { ignoreUnknownKeys = true }
            )

            install(Postgrest)
            install(Auth) {
                autoLoadFromStorage = true
                alwaysAutoRefresh = true
            }
            install(Storage)
            install(Realtime)
        }
    }

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> {
        return PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("app_preferences") }
        )
    }

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager {
        return WorkManager.getInstance(context)
    }

    @Provides
    fun provideActivityDetailsDao(database: AppDatabase): ActivityDetailsDao {
        return database.activityDetailsDao()
    }

    @Provides
    fun provideAnnouncementDao(database: AppDatabase): AnnouncementDao {
        return database.announcementDao()
    }
}