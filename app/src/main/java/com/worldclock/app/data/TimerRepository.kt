package com.worldclock.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Stores the absolute end time (wall clock) so a running timer survives
 * process death and device reboots.
 */
class TimerRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("world_clock_timer", Context.MODE_PRIVATE)

    private val _endAt = MutableStateFlow(prefs.getLong(KEY_END_AT, 0L))
    val endAt: StateFlow<Long> = _endAt.asStateFlow()

    private val _totalMs = MutableStateFlow(prefs.getLong(KEY_TOTAL, 0L))
    val totalMs: StateFlow<Long> = _totalMs.asStateFlow()

    fun start(durationMs: Long) {
        val end = System.currentTimeMillis() + durationMs
        prefs.edit().putLong(KEY_END_AT, end).putLong(KEY_TOTAL, durationMs).apply()
        _endAt.value = end
        _totalMs.value = durationMs
    }

    fun clear() {
        prefs.edit().putLong(KEY_END_AT, 0L).putLong(KEY_TOTAL, 0L).apply()
        _endAt.value = 0L
        _totalMs.value = 0L
    }

    companion object {
        private const val KEY_END_AT = "end_at"
        private const val KEY_TOTAL = "total_ms"
    }
}
