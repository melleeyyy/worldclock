package com.worldclock.app

import android.content.Context
import com.worldclock.app.data.AlarmRepository
import com.worldclock.app.data.CityRepository
import com.worldclock.app.data.SettingsRepository
import com.worldclock.app.data.SleepRepository
import com.worldclock.app.data.TimerRepository

/**
 * Very small manual dependency container. One instance per process.
 * No Hilt / KSP needed, which keeps the build fast and simple.
 */
class AppContainer(context: Context) {

    private val app: Context = context.applicationContext

    val alarmRepository: AlarmRepository by lazy { AlarmRepository(app) }
    val cityRepository: CityRepository by lazy { CityRepository(app) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(app) }
    val sleepRepository: SleepRepository by lazy { SleepRepository(app) }
    val timerRepository: TimerRepository by lazy { TimerRepository(app) }

    companion object {
        @Volatile
        private var instance: AppContainer? = null

        fun get(context: Context): AppContainer =
            instance ?: synchronized(this) {
                instance ?: AppContainer(context.applicationContext).also { instance = it }
            }
    }
}
