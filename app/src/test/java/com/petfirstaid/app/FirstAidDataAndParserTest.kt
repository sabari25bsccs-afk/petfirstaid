package com.petfirstaid.app

import com.petfirstaid.app.data.local.Converters
import com.petfirstaid.app.data.remote.OverpassVetFinder
import com.petfirstaid.app.data.seed.FirstAidSeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FirstAidDataAndParserTest {

    @Test
    fun seedData_containsAllFiveRequiredCategoriesWithFullContent() {
        val ids = FirstAidSeedData.guides.map { it.id }.toSet()
        assertEquals(
            setOf("choking", "snake_bites", "heatstroke", "poisoning", "wounds"),
            ids
        )
        FirstAidSeedData.guides.forEach { guide ->
            assertTrue("${guide.id} warningSigns missing", guide.warningSigns.isNotEmpty())
            assertTrue("${guide.id} steps missing", guide.steps.isNotEmpty())
            assertTrue("${guide.id} safeActions missing", guide.safeActions.isNotEmpty())
            assertTrue("${guide.id} actionsToAvoid missing", guide.actionsToAvoid.isNotEmpty())
            assertTrue("${guide.id} whenToCallVet missing", guide.whenToCallVet.isNotEmpty())
            assertTrue("${guide.id} drawableName missing", guide.drawableName.startsWith("illus_"))
        }
    }

    @Test
    fun checklistSeedData_coversAllFourRequiredCategories() {
        val present = FirstAidSeedData.checklistItems.map { it.category }.toSet()
        assertEquals(FirstAidSeedData.checklistCategories.toSet(), present)
        assertTrue(FirstAidSeedData.checklistItems.size >= 16)
    }

    @Test
    fun converters_roundTripStringListsCorrectly() {
        val converters = Converters()
        val sample = listOf("Check airway", "Avoid tourniquet", "Call vet immediately")
        val encoded = converters.fromStringList(sample)
        val decoded = converters.toStringList(encoded)
        assertEquals(sample, decoded)
    }

    @Test
    fun overpassParser_parsesAndSortsNearbyVetClinicsByDistance() {
        val sampleJson = """
            {
              "elements": [
                {
                  "type": "node",
                  "id": 101,
                  "lat": 12.9900,
                  "lon": 77.6100,
                  "tags": {
                    "amenity": "veterinary",
                    "name": "Far Paws Hospital",
                    "addr:street": "MG Road",
                    "addr:city": "Bengaluru",
                    "phone": "+91 80 1111 2222"
                  }
                },
                {
                  "type": "way",
                  "id": 202,
                  "center": { "lat": 12.9720, "lon": 77.5950 },
                  "tags": {
                    "amenity": "veterinary",
                    "name": "City Care Vet Clinic",
                    "contact:phone": "+91 80 3333 4444",
                    "opening_hours": "24/7"
                  }
                }
              ]
            }
        """.trimIndent()

        val clinics = OverpassVetFinder.parseOverpassResponse(
            json = sampleJson,
            userLat = 12.9716,
            userLng = 77.5946
        )

        assertEquals(2, clinics.size)
        assertEquals("City Care Vet Clinic", clinics.first().name)
        assertEquals("+91 80 3333 4444", clinics.first().phoneNumber)
        assertEquals("24/7", clinics.first().openingHours)
        assertTrue(clinics.first().distanceKm < clinics.last().distanceKm)
    }

    @Test
    fun haversineKm_returnsZeroForIdenticalCoordinates() {
        val dist = OverpassVetFinder.haversineKm(13.0827, 80.2707, 13.0827, 80.2707)
        assertEquals(0.0, dist, 0.0001)
    }
}
