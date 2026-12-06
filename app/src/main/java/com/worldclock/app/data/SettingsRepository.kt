package com.worldclock.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("world_clock_settings", Context.MODE_PRIVATE)

    private val _use24h = MutableStateFlow(prefs.getBoolean(KEY_24H, false))
    val use24h: StateFlow<Boolean> = _use24h.asStateFlow()

    private val _defaultSnooze = MutableStateFlow(prefs.getInt(KEY_SNOOZE, 5))
    val defaultSnooze: StateFlow<Int> = _defaultSnooze.asStateFlow()

    fun setUse24h(value: Boolean) {
        prefs.edit().putBoolean(KEY_24H, value).apply()
        _use24h.value = value
    }

    fun setDefaultSnooze(minutes: Int) {
        prefs.edit().putInt(KEY_SNOOZE, minutes).apply()
        _defaultSnooze.value = minutes
    }

    companion object {
        private const val KEY_24H = "use_24h"
        private const val KEY_SNOOZE = "default_snooze"
    }
}
