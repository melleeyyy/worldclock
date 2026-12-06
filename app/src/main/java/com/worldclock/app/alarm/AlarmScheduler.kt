package com.worldclock.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.worldclock.app.MainActivity
import com.worldclock.app.data.Alarm
import java.util.Calendar

object AlarmScheduler {

    const val ACTION_FIRE = "com.worldclock.app.action.ALARM_FIRE"
    const val EXTRA_ALARM_ID = "alarm_id"

    /** (Re)schedules an alarm for its next occurrence, or cancels it when disabled. */
    fun schedule(context: Context, alarm: Alarm) {
        cancel(context, alarm.id)
        if (!alarm.enabled) return
        scheduleAt(context, alarm.id, nextTrigger(alarm))
    }

    /** Schedules a one-off firing (used by snooze). Ignores the enabled flag. */
    fun scheduleAt(context: Context, id: Long, triggerAtMillis: Long) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val operation = firePendingIntent(context, id)
        val showIntent = PendingIntent.getActivity(
            context,
            requestCode(id) + 1000,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !manager.canScheduleExactAlarms()) {
            // Exact alarms not allowed on this device: fall back to an inexact wake-up.
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, operation)
        } else {
            manager.setAlarmClock(info, operation)
        }
    }

    fun cancel(context: Context, id: Long) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        manager.cancel(firePendingIntent(context, id))
    }

    fun nextTrigger(alarm: Alarm): Long {
        val now = System.currentTimeMillis()
        if (alarm.repeatDays.isEmpty()) {
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, alarm.hour)
            cal.set(Calendar.MINUTE, alarm.minute)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            if (cal.timeInMillis <= now) cal.add(Calendar.DAY_OF_YEAR, 1)
            return cal.timeInMillis
        }

        var best = Long.MAX_VALUE
        for (offset in 0..7) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offset)
            cal.set(Calendar.HOUR_OF_DAY, alarm.hour)
            cal.set(Calendar.MINUTE, alarm.minute)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            val candidate = cal.timeInMillis
            if (candidate > now && alarm.repeatDays.contains(cal.get(Calendar.DAY_OF_WEEK)) && candidate < best) {
                best = candidate
            }
        }
        return if (best == Long.MAX_VALUE) now + 24L * 60L * 60L * 1000L else best
    }

    private fun requestCode(id: Long): Int = (id % 100_000L).toInt()

    private fun firePendingIntent(context: Context, id: Long): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_FIRE
            putExtra(EXTRA_ALARM_ID, id)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode(id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
