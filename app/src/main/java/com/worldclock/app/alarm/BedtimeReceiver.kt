package com.worldclock.app.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.worldclock.app.AppContainer
import com.worldclock.app.MainActivity
import com.worldclock.app.R
import com.worldclock.app.util.formatSleepLength

class BedtimeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val container = AppContainer.get(context)
        val schedule = container.sleepRepository.schedule.value

        if (schedule.enabled) {
            showNotification(context, schedule.sleepMinutes())
            // Chain the next evening's reminder.
            ReminderScheduler.scheduleBedtime(context, schedule)
        }
    }

    private fun showNotification(context: Context, sleepMinutes: Int) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Bedtime reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Reminds you to wind down for the night" }
            manager.createNotificationChannel(channel)
        }

        val contentIntent = PendingIntent.getActivity(
            context,
            200,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle("Time to wind down")
            .setContentText("You planned ${formatSleepLength(sleepMinutes)} of sleep. Good night.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        manager.notify(NOTIF_ID, notification)
    }

    companion object {
        private const val CHANNEL_ID = "bedtime_reminders"
        private const val NOTIF_ID = 7100
    }
}
