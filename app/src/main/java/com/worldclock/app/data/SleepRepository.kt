package com.worldclock.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SleepSchedule(
    val enabled: Boolean = false,
    val bedHour: Int = 22,
    val bedMinute: Int = 30,
    val wakeHour: Int = 6,
    val wakeMinute: Int = 30
) {
    /** Minutes from bedtime to wake-up time, wrapping over midnight. */
    fun sleepMinutes(): Int {
        val bed = bedHour * 60 + bedMinute
        val wake = wakeHour * 60 + wakeMinute
        return if (wake > bed) wake - bed else (24 * 60) - bed + wake
    }
}

class SleepRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("world_clock_sleep", Context.MODE_PRIVATE)

    private val _schedule = MutableStateFlow(read())
    val schedule: StateFlow<SleepSchedule> = _schedule.asStateFlow()

    private fun read() = SleepSchedule(
        enabled = prefs.getBoolean("enabled", false),
        bedHour = prefs.getInt("bed_h", 22),
        bedMinute = prefs.getInt("bed_m", 30),
        wakeHour = prefs.getInt("wake_h", 6),
        wakeMinute = prefs.getInt("wake_m", 30)
    )

    fun save(schedule: SleepSchedule) {
        prefs.edit()
            .putBoolean("enabled", schedule.enabled)
            .putInt("bed_h", schedule.bedHour)
            .putInt("bed_m", schedule.bedMinute)
            .putInt("wake_h", schedule.wakeHour)
            .putInt("wake_m", schedule.wakeMinute)
            .apply()
        _schedule.value = schedule
    }
}
