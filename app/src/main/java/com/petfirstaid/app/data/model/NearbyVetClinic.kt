package com.petfirstaid.app.data.model

data class NearbyVetClinic(
    val id: String,
    val name: String,
    val address: String,
    val phoneNumber: String?,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double,
    val openingHours: String? = null
)
