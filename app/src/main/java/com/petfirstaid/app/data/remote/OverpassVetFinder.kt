package com.petfirstaid.app.data.remote

import com.petfirstaid.app.data.model.NearbyVetClinic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Searches for real nearby veterinary clinics using the free OpenStreetMap
 * Overpass API — no API key required. Falls back cleanly with a typed Result
 * so the UI can always offer saved offline emergency contacts.
 */
class OverpassVetFinder(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .build()
) {
    private val overpassUrl = "https://overpass-api.de/api/interpreter"

    suspend fun findNearbyVets(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int = 10_000
    ): Result<List<NearbyVetClinic>> = withContext(Dispatchers.IO) {
        runCatching {
            val initial = executeQuery(latitude, longitude, radiusMeters)
            if (initial.isNotEmpty() || radiusMeters >= 25_000) {
                initial
            } else {
                // Expand search radius automatically in rural/low-density areas
                executeQuery(latitude, longitude, 25_000)
            }
        }
    }

    private fun executeQuery(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int
    ): List<NearbyVetClinic> {
        val query = """
            [out:json][timeout:15];
            (
              node["amenity"="veterinary"](around:$radiusMeters,$latitude,$longitude);
              way["amenity"="veterinary"](around:$radiusMeters,$latitude,$longitude);
              relation["amenity"="veterinary"](around:$radiusMeters,$latitude,$longitude);
            );
            out center tags 40;
        """.trimIndent()

        val request = Request.Builder()
            .url(overpassUrl)
            .header("User-Agent", "PetFirstAid-Android/1.0")
            .post(query.toRequestBody("text/plain; charset=utf-8".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Veterinary search failed (HTTP ${response.code}).")
            }
            val body = response.body?.string().orEmpty()
            return parseOverpassResponse(body, latitude, longitude)
        }
    }

    companion object {
        fun parseOverpassResponse(
            json: String,
            userLat: Double,
            userLng: Double
        ): List<NearbyVetClinic> {
            val root = JSONObject(json)
            val elements = root.optJSONArray("elements") ?: return emptyList()
            val results = mutableListOf<NearbyVetClinic>()

            for (i in 0 until elements.length()) {
                val element = elements.optJSONObject(i) ?: continue
                val tags = element.optJSONObject("tags") ?: continue
                val center = element.optJSONObject("center")
                val lat = when {
                    element.has("lat") -> element.optDouble("lat")
                    center != null -> center.optDouble("lat")
                    else -> continue
                }
                val lon = when {
                    element.has("lon") -> element.optDouble("lon")
                    center != null -> center.optDouble("lon")
                    else -> continue
                }
                if (lat.isNaN() || lon.isNaN()) continue

                val name = tags.optString("name").ifBlank { "Veterinary Clinic" }
                val address = buildAddress(tags)
                val phone = tags.optString("phone")
                    .ifBlank { tags.optString("contact:phone") }
                    .ifBlank { null }
                val hours = tags.optString("opening_hours").ifBlank { null }
                val distanceKm = haversineKm(userLat, userLng, lat, lon)

                results.add(
                    NearbyVetClinic(
                        id = "${element.optString("type")}_${element.optLong("id")}",
                        name = name,
                        address = address,
                        phoneNumber = phone,
                        latitude = lat,
                        longitude = lon,
                        distanceKm = distanceKm,
                        openingHours = hours
                    )
                )
            }

            return results.sortedBy { it.distanceKm }
        }

        private fun buildAddress(tags: JSONObject): String {
            val street = listOf(
                tags.optString("addr:housenumber"),
                tags.optString("addr:street")
            ).filter { it.isNotBlank() }.joinToString(" ")
            val city = tags.optString("addr:city")
            val state = tags.optString("addr:state")
            val postcode = tags.optString("addr:postcode")
            val full = listOf(street, city, state, postcode)
                .filter { it.isNotBlank() }
                .joinToString(", ")
            return full.ifBlank {
                tags.optString("addr:full").ifBlank { "Address not listed on map" }
            }
        }

        fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val earthRadiusKm = 6371.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
            val c = 2 * atan2(sqrt(a), sqrt(1 - a))
            return earthRadiusKm * c
        }
    }
}
