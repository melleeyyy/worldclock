package com.worldclock.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.worldclock.app.AppContainer

/** Restores every alarm, reminder and running timer after a reboot or app update. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val container = AppContainer.get(context)

        container.alarmRepository.alarms.value
            .filter { it.enabled }
            .forEach { AlarmScheduler.schedule(context, it) }

        val schedule = container.sleepRepository.schedule.value
        if (schedule.enabled) ReminderScheduler.scheduleBedtime(context, schedule)

        val endAt = container.timerRepository.endAt.value
        if (endAt > System.currentTimeMillis()) {
            TimerScheduler.schedule(context, endAt)
        }
    }
}
