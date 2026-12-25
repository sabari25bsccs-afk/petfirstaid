package com.petfirstaid.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FirstAidGuideDao {
    @Query("SELECT * FROM first_aid_guides ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<FirstAidGuideEntity>>

    @Query("SELECT * FROM first_aid_guides WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<FirstAidGuideEntity?>

    @Query("SELECT COUNT(*) FROM first_aid_guides")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(guides: List<FirstAidGuideEntity>)
}

@Dao
interface PetProfileDao {
    @Query("SELECT * FROM pet_profiles ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<PetProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pet: PetProfileEntity): Long

    @Update
    suspend fun update(pet: PetProfileEntity)

    @Delete
    suspend fun delete(pet: PetProfileEntity)
}

@Dao
interface EmergencyContactDao {
    @Query("SELECT * FROM emergency_contacts ORDER BY isPrimary DESC, clinicName ASC")
    fun observeAll(): Flow<List<EmergencyContactEntity>>

    @Query("SELECT * FROM emergency_contacts WHERE isPrimary = 1 LIMIT 1")
    fun observePrimary(): Flow<EmergencyContactEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contact: EmergencyContactEntity): Long

    @Update
    suspend fun update(contact: EmergencyContactEntity)

    @Delete
    suspend fun delete(contact: EmergencyContactEntity)

    @Query("UPDATE emergency_contacts SET isPrimary = 0")
    suspend fun clearPrimaryFlags()

    @Query("UPDATE emergency_contacts SET isPrimary = 1 WHERE id = :contactId")
    suspend fun setPrimaryFlag(contactId: Long)

    @Transaction
    suspend fun markAsPrimary(contactId: Long) {
        clearPrimaryFlags()
        setPrimaryFlag(contactId)
    }
}

@Dao
interface ChecklistDao {
    @Query("SELECT * FROM checklist_items ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<ChecklistItemEntity>>

    @Query("SELECT COUNT(*) FROM checklist_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ChecklistItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ChecklistItemEntity): Long

    @Query("UPDATE checklist_items SET isCompleted = :completed WHERE id = :itemId")
    suspend fun setCompleted(itemId: Long, completed: Boolean)

    @Query("UPDATE checklist_items SET isCompleted = 0")
    suspend fun resetAll()

    @Delete
    suspend fun delete(item: ChecklistItemEntity)
}

@Dao
interface UserSettingsDao {
    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    fun observe(): Flow<UserSettingsEntity?>

    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    suspend fun getOnce(): UserSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: UserSettingsEntity)
}
