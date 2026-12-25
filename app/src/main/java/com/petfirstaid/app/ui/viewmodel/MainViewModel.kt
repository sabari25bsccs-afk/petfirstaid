package com.petfirstaid.app.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.petfirstaid.app.PetFirstAidApp
import com.petfirstaid.app.data.local.ChecklistItemEntity
import com.petfirstaid.app.data.local.EmergencyContactEntity
import com.petfirstaid.app.data.local.FirstAidGuideEntity
import com.petfirstaid.app.data.local.PetProfileEntity
import com.petfirstaid.app.data.local.UserSettingsEntity
import com.petfirstaid.app.data.model.NearbyVetClinic
import com.petfirstaid.app.util.DeviceActions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class VetFinderUiState(
    val isSearching: Boolean = false,
    val userLat: Double? = null,
    val userLng: Double? = null,
    val clinics: List<NearbyVetClinic> = emptyList(),
    val errorMessage: String? = null,
    val hasSearchedOnce: Boolean = false,
    val locationPermissionDenied: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PetFirstAidApp
    private val repository = app.repository

    val isOnline: StateFlow<Boolean> = app.networkMonitor.isOnlineFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), app.networkMonitor.isCurrentlyOnline())

    val guides: StateFlow<List<FirstAidGuideEntity>> = repository.guides
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val pets: StateFlow<List<PetProfileEntity>> = repository.pets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val contacts: StateFlow<List<EmergencyContactEntity>> = repository.contacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val primaryContact: StateFlow<EmergencyContactEntity?> = repository.primaryContact
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val checklistItems: StateFlow<List<ChecklistItemEntity>> = repository.checklistItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val userSettings: StateFlow<UserSettingsEntity> = repository.userSettings
        .map { it ?: UserSettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettingsEntity())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredGuides: StateFlow<List<FirstAidGuideEntity>> =
        combine(guides, _searchQuery) { list, query ->
            val trimmed = query.trim().lowercase()
            if (trimmed.isBlank()) {
                list
            } else {
                list.filter { guide ->
                    guide.title.lowercase().contains(trimmed) ||
                        guide.shortSummary.lowercase().contains(trimmed) ||
                        guide.warningSigns.any { it.lowercase().contains(trimmed) } ||
                        guide.steps.any { it.lowercase().contains(trimmed) } ||
                        guide.safeActions.any { it.lowercase().contains(trimmed) } ||
                        guide.actionsToAvoid.any { it.lowercase().contains(trimmed) } ||
                        guide.whenToCallVet.any { it.lowercase().contains(trimmed) }
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _vetFinderState = MutableStateFlow(VetFinderUiState())
    val vetFinderState: StateFlow<VetFinderUiState> = _vetFinderState.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun consumeFeedback() {
        _feedbackMessage.value = null
    }

    fun observeGuide(guideId: String) = repository.observeGuide(guideId)

    // --- Pet Profiles ---
    fun savePet(pet: PetProfileEntity) {
        viewModelScope.launch {
            repository.savePet(pet)
            _feedbackMessage.value = if (pet.id == 0L) {
                "${pet.name} profile saved offline."
            } else {
                "${pet.name} profile updated."
            }
        }
    }

    fun deletePet(pet: PetProfileEntity) {
        viewModelScope.launch {
            repository.deletePet(pet)
            _feedbackMessage.value = "${pet.name} removed."
        }
    }

    // --- Owner Emergency Info ---
    fun saveOwnerInfo(name: String, phone: String, address: String, emergencyNote: String) {
        viewModelScope.launch {
            repository.saveOwnerInfo(name, phone, address, emergencyNote)
            _feedbackMessage.value = "Owner emergency info saved offline."
        }
    }

    // --- Emergency Vet Contacts ---
    fun saveContact(contact: EmergencyContactEntity) {
        viewModelScope.launch {
            repository.saveContact(contact)
            _feedbackMessage.value = "${contact.clinicName} saved for offline access."
        }
    }

    fun saveClinicAsContact(clinic: NearbyVetClinic, makePrimary: Boolean) {
        viewModelScope.launch {
            repository.saveContact(
                EmergencyContactEntity(
                    clinicName = clinic.name,
                    phoneNumber = clinic.phoneNumber.orEmpty(),
                    address = clinic.address,
                    notes = clinic.openingHours?.let { "Hours: $it" } ?: "Saved from Nearby Vet search",
                    isPrimary = makePrimary,
                    is24Hours = clinic.openingHours?.contains("24/7", ignoreCase = true) == true,
                    latitude = clinic.latitude,
                    longitude = clinic.longitude
                )
            )
            _feedbackMessage.value = "${clinic.name} saved to offline contacts."
        }
    }

    fun setPrimaryContact(contactId: Long) {
        viewModelScope.launch {
            repository.markPrimaryContact(contactId)
            _feedbackMessage.value = "Primary emergency vet updated."
        }
    }

    fun deleteContact(contact: EmergencyContactEntity) {
        viewModelScope.launch {
            repository.deleteContact(contact)
            _feedbackMessage.value = "${contact.clinicName} deleted."
        }
    }

    // --- Emergency Checklist ---
    fun toggleChecklistItem(item: ChecklistItemEntity) {
        viewModelScope.launch {
            repository.toggleChecklistItem(item.id, !item.isCompleted)
        }
    }

    fun addChecklistItem(category: String, title: String, description: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addCustomChecklistItem(category, title, description)
            _feedbackMessage.value = "Checklist item added."
        }
    }

    fun deleteChecklistItem(item: ChecklistItemEntity) {
        viewModelScope.launch {
            repository.deleteChecklistItem(item)
            _feedbackMessage.value = "Checklist item removed."
        }
    }

    fun resetChecklist() {
        viewModelScope.launch {
            repository.resetChecklist()
            _feedbackMessage.value = "Checklist progress reset."
        }
    }

    // --- Nearby Vet Finder ---
    fun onLocationPermissionDenied() {
        _vetFinderState.value = _vetFinderState.value.copy(
            locationPermissionDenied = true,
            isSearching = false,
            errorMessage = "Location permission was denied. Enable it to find nearby clinics automatically, or use your saved offline emergency vet contacts below."
        )
    }

    fun locateAndSearchVets(context: Context) {
        viewModelScope.launch {
            _vetFinderState.value = _vetFinderState.value.copy(
                isSearching = true,
                errorMessage = null,
                locationPermissionDenied = false
            )

            val location = DeviceActions.getCurrentLocation(context)
            if (location == null) {
                val cachedLat = userSettings.value.lastKnownLat
                val cachedLng = userSettings.value.lastKnownLng
                if (cachedLat != null && cachedLng != null && isOnline.value) {
                    runVetSearch(cachedLat, cachedLng, usingCachedLocation = true)
                } else {
                    _vetFinderState.value = _vetFinderState.value.copy(
                        isSearching = false,
                        hasSearchedOnce = true,
                        errorMessage = "Could not get your current GPS location. Make sure Location Services are turned on, or call a saved offline contact below."
                    )
                }
                return@launch
            }

            repository.saveLastLocation(location.latitude, location.longitude)

            if (!isOnline.value) {
                _vetFinderState.value = _vetFinderState.value.copy(
                    isSearching = false,
                    userLat = location.latitude,
                    userLng = location.longitude,
                    hasSearchedOnce = true,
                    errorMessage = "You are offline. Live clinic search needs internet, so your saved emergency vet contacts are shown below."
                )
                return@launch
            }

            runVetSearch(location.latitude, location.longitude, usingCachedLocation = false)
        }
    }

    private suspend fun runVetSearch(lat: Double, lng: Double, usingCachedLocation: Boolean) {
        val result = repository.searchNearbyVets(lat, lng)
        result.onSuccess { clinics ->
            _vetFinderState.value = VetFinderUiState(
                isSearching = false,
                userLat = lat,
                userLng = lng,
                clinics = clinics,
                hasSearchedOnce = true,
                errorMessage = when {
                    clinics.isEmpty() -> "No veterinary clinics found within 25 km on OpenStreetMap. Try Google Maps or use your saved emergency contacts."
                    usingCachedLocation -> "Using your last saved location because live GPS timed out."
                    else -> null
                }
            )
        }.onFailure { error ->
            _vetFinderState.value = VetFinderUiState(
                isSearching = false,
                userLat = lat,
                userLng = lng,
                clinics = emptyList(),
                hasSearchedOnce = true,
                errorMessage = error.message ?: "Unable to load nearby clinics right now. Saved offline contacts remain available."
            )
        }
    }
}
