package com.worldclock.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.worldclock.app.AppContainer

class TimerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        AppContainer.get(context).timerRepository.clear()
        AlarmService.start(
            context = context,
            alarmId = -1L,
            label = "Timer finished",
            ringtoneUri = null,
            snoozeMinutes = 0
        )
    }
}
