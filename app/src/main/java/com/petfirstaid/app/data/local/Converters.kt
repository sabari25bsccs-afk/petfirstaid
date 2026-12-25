package com.petfirstaid.app.data.local

import androidx.room.TypeConverter
import org.json.JSONArray

/**
 * Room TypeConverters using Android's built-in org.json so there are zero
 * external serialization dependencies required at runtime.
 */
class Converters {

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        val array = JSONArray()
        value.forEach { array.put(it) }
        return array.toString()
    }

    @TypeConverter
    fun toStringList(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { index -> array.optString(index, "") }
                .filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }
}
