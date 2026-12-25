package com.petfirstaid.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.petfirstaid.app.data.seed.FirstAidSeedData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Database(
    entities = [
        FirstAidGuideEntity::class,
        PetProfileEntity::class,
        EmergencyContactEntity::class,
        ChecklistItemEntity::class,
        UserSettingsEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class PetFirstAidDatabase : RoomDatabase() {
    abstract fun firstAidGuideDao(): FirstAidGuideDao
    abstract fun petProfileDao(): PetProfileDao
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun checklistDao(): ChecklistDao
    abstract fun userSettingsDao(): UserSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: PetFirstAidDatabase? = null
        private val seedMutex = Mutex()

        fun getInstance(context: Context): PetFirstAidDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PetFirstAidDatabase::class.java,
                    "pet_first_aid.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun ensureSeeded(database: PetFirstAidDatabase) = withContext(Dispatchers.IO) {
            seedMutex.withLock {
                if (database.firstAidGuideDao().count() == 0) {
                    database.firstAidGuideDao().upsertAll(FirstAidSeedData.guides)
                }
                if (database.checklistDao().count() == 0) {
                    database.checklistDao().insertAll(FirstAidSeedData.checklistItems)
                }
                if (database.userSettingsDao().getOnce() == null) {
                    database.userSettingsDao().upsert(UserSettingsEntity())
                }
            }
        }
    }
}
