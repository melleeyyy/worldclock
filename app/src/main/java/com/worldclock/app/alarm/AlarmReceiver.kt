package com.worldclock.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.worldclock.app.AppContainer

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        if (id <= 0L) return

        val repository = AppContainer.get(context).alarmRepository
        val alarm = repository.get(id)

        AlarmService.start(
            context = context,
            alarmId = id,
            label = alarm?.label?.takeIf { it.isNotBlank() } ?: "Alarm",
            ringtoneUri = alarm?.ringtoneUri,
            snoozeMinutes = alarm?.snoozeMinutes ?: 5
        )

        if (alarm != null) {
            if (alarm.repeatDays.isEmpty()) {
                repository.setEnabled(id, false)
                AlarmScheduler.cancel(context, id)
            } else {
                AlarmScheduler.schedule(context, alarm)
            }
        }
    }
}
