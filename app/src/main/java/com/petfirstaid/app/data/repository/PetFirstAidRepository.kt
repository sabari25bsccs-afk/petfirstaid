package com.petfirstaid.app.data.repository

import com.petfirstaid.app.data.local.ChecklistItemEntity
import com.petfirstaid.app.data.local.EmergencyContactEntity
import com.petfirstaid.app.data.local.FirstAidGuideEntity
import com.petfirstaid.app.data.local.PetFirstAidDatabase
import com.petfirstaid.app.data.local.PetProfileEntity
import com.petfirstaid.app.data.local.UserSettingsEntity
import com.petfirstaid.app.data.model.NearbyVetClinic
import com.petfirstaid.app.data.remote.OverpassVetFinder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PetFirstAidRepository(
    private val database: PetFirstAidDatabase,
    private val vetFinder: OverpassVetFinder = OverpassVetFinder()
) {
    val guides: Flow<List<FirstAidGuideEntity>> = database.firstAidGuideDao().observeAll()
    val pets: Flow<List<PetProfileEntity>> = database.petProfileDao().observeAll()
    val contacts: Flow<List<EmergencyContactEntity>> = database.emergencyContactDao().observeAll()
    val primaryContact: Flow<EmergencyContactEntity?> = database.emergencyContactDao().observePrimary()
    val checklistItems: Flow<List<ChecklistItemEntity>> = database.checklistDao().observeAll()
    val userSettings: Flow<UserSettingsEntity?> = database.userSettingsDao().observe()

    fun observeGuide(guideId: String): Flow<FirstAidGuideEntity?> =
        database.firstAidGuideDao().observeById(guideId)

    /**
     * Guarantees offline first-aid guides and checklist defaults exist using a
     * mutex-guarded single seeding path so checklist rows are never duplicated.
     */
    suspend fun ensureSeeded() = PetFirstAidDatabase.ensureSeeded(database)

    suspend fun savePet(pet: PetProfileEntity): Long = withContext(Dispatchers.IO) {
        val stamped = pet.copy(updatedAt = System.currentTimeMillis())
        if (stamped.id == 0L) {
            database.petProfileDao().insert(stamped)
        } else {
            database.petProfileDao().update(stamped)
            stamped.id
        }
    }

    suspend fun deletePet(pet: PetProfileEntity) = withContext(Dispatchers.IO) {
        database.petProfileDao().delete(pet)
    }

    suspend fun saveContact(contact: EmergencyContactEntity): Long = withContext(Dispatchers.IO) {
        val id = if (contact.id == 0L) {
            database.emergencyContactDao().insert(contact)
        } else {
            database.emergencyContactDao().update(contact)
            contact.id
        }
        if (contact.isPrimary) {
            database.emergencyContactDao().markAsPrimary(id)
        }
        id
    }

    suspend fun markPrimaryContact(contactId: Long) = withContext(Dispatchers.IO) {
        database.emergencyContactDao().markAsPrimary(contactId)
    }

    suspend fun deleteContact(contact: EmergencyContactEntity) = withContext(Dispatchers.IO) {
        database.emergencyContactDao().delete(contact)
    }

    suspend fun toggleChecklistItem(itemId: Long, completed: Boolean) = withContext(Dispatchers.IO) {
        database.checklistDao().setCompleted(itemId, completed)
    }

    suspend fun addCustomChecklistItem(category: String, title: String, description: String) =
        withContext(Dispatchers.IO) {
            database.checklistDao().insert(
                ChecklistItemEntity(
                    category = category,
                    title = title.trim(),
                    description = description.trim(),
                    isCompleted = false,
                    sortOrder = 999,
                    isCustom = true
                )
            )
        }

    suspend fun deleteChecklistItem(item: ChecklistItemEntity) = withContext(Dispatchers.IO) {
        database.checklistDao().delete(item)
    }

    suspend fun resetChecklist() = withContext(Dispatchers.IO) {
        database.checklistDao().resetAll()
    }

    suspend fun saveOwnerInfo(name: String, phone: String, address: String, emergencyNote: String) =
        withContext(Dispatchers.IO) {
            val existing = database.userSettingsDao().getOnce() ?: UserSettingsEntity()
            database.userSettingsDao().upsert(
                existing.copy(
                    ownerName = name.trim(),
                    ownerPhone = phone.trim(),
                    homeAddress = address.trim(),
                    emergencyNote = emergencyNote.trim()
                )
            )
        }

    suspend fun saveLastLocation(lat: Double, lng: Double) = withContext(Dispatchers.IO) {
        val existing = database.userSettingsDao().getOnce() ?: UserSettingsEntity()
        database.userSettingsDao().upsert(
            existing.copy(lastKnownLat = lat, lastKnownLng = lng)
        )
    }

    suspend fun searchNearbyVets(lat: Double, lng: Double): Result<List<NearbyVetClinic>> =
        vetFinder.findNearbyVets(lat, lng)
}
