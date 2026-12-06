package com.worldclock.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class SavedCity(val name: String, val country: String, val zoneId: String)

class CityRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("world_clock_cities", Context.MODE_PRIVATE)

    private val _saved = MutableStateFlow(read())
    val saved: StateFlow<List<SavedCity>> = _saved.asStateFlow()

    private fun read(): List<SavedCity> {
        val raw = prefs.getString(KEY_CITIES, null) ?: return DEFAULT.toList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<SavedCity>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    SavedCity(
                        name = o.getString("name"),
                        country = o.optString("country", ""),
                        zoneId = o.getString("zoneId")
                    )
                )
            }
            if (list.isEmpty()) DEFAULT.toList() else list
        } catch (e: Exception) {
            DEFAULT.toList()
        }
    }

    fun add(city: SavedCity) {
        val current = _saved.value
        if (current.any { it.name == city.name && it.zoneId == city.zoneId }) return
        write(current + city)
    }

    fun remove(city: SavedCity) {
        write(_saved.value.filterNot { it.name == city.name && it.zoneId == city.zoneId })
    }

    private fun write(list: List<SavedCity>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(
                JSONObject()
                    .put("name", it.name)
                    .put("country", it.country)
                    .put("zoneId", it.zoneId)
            )
        }
        prefs.edit().putString(KEY_CITIES, arr.toString()).apply()
        _saved.value = list
    }

    companion object {
        private const val KEY_CITIES = "saved_cities"
        private val DEFAULT = listOf(SavedCity("New Delhi", "India", "Asia/Kolkata"))
    }
}
