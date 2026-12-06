package com.worldclock.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

/**
 * Alarms are persisted as a small JSON array in SharedPreferences.
 * That is enough for a few dozen alarms, needs no annotation processor
 * and keeps the app fully offline.
 */
class AlarmRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("world_clock_alarms", Context.MODE_PRIVATE)

    private val _alarms = MutableStateFlow(read())
    val alarms: StateFlow<List<Alarm>> = _alarms.asStateFlow()

    fun get(id: Long): Alarm? = read().firstOrNull { it.id == id }

    fun newId(): Long {
        val next = prefs.getLong(KEY_NEXT_ID, 1L)
        prefs.edit().putLong(KEY_NEXT_ID, next + 1).apply()
        return next
    }

    fun upsert(alarm: Alarm) {
        write(read().filterNot { it.id == alarm.id } + alarm)
    }

    fun delete(id: Long) {
        write(read().filterNot { it.id == id })
    }

    fun setEnabled(id: Long, enabled: Boolean) {
        write(read().map { if (it.id == id) it.copy(enabled = enabled) else it })
    }

    private fun read(): List<Alarm> {
        val raw = prefs.getString(KEY_ALARMS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<Alarm>()
            for (i in 0 until arr.length()) {
                val item = runCatching { Alarm.fromJson(arr.getJSONObject(i)) }.getOrNull()
                if (item != null) list.add(item)
            }
            list.sortedBy { it.timeInMinutes }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun write(list: List<Alarm>) {
        val sorted = list.sortedBy { it.timeInMinutes }
        val arr = JSONArray()
        sorted.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(KEY_ALARMS, arr.toString()).apply()
        _alarms.value = sorted
    }

    companion object {
        private const val KEY_ALARMS = "alarms"
        private const val KEY_NEXT_ID = "next_id"

        /** Reserved id for the bedtime / wake-up alarm managed by the Sleep screen. */
        const val SLEEP_ALARM_ID = 999_999L
    }
}
