package com.petfirstaid.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "first_aid_guides")
data class FirstAidGuideEntity(
    @PrimaryKey val id: String,
    val title: String,
    val shortSummary: String,
    val urgencyLevel: String,
    val drawableName: String,
    val sortOrder: Int,
    val warningSigns: List<String>,
    val steps: List<String>,
    val safeActions: List<String>,
    val actionsToAvoid: List<String>,
    val whenToCallVet: List<String>,
    val reviewedNote: String
)

@Entity(tableName = "pet_profiles")
data class PetProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val species: String, // "Dog" or "Cat"
    val age: String,
    val breed: String,
    val allergies: String,
    val medicalConditions: String,
    val emergencyNotes: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val clinicName: String,
    val phoneNumber: String,
    val address: String,
    val notes: String = "",
    val isPrimary: Boolean = false,
    val is24Hours: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null
)

@Entity(tableName = "checklist_items")
data class ChecklistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0,
    val isCustom: Boolean = false
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val ownerName: String = "",
    val ownerPhone: String = "",
    val homeAddress: String = "",
    val lastKnownLat: Double? = null,
    val lastKnownLng: Double? = null,
    val emergencyNote: String = ""
)
