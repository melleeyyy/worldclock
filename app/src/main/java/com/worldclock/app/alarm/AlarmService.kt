package com.worldclock.app.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import com.worldclock.app.R

/**
 * Foreground service that actually rings: plays the chosen ringtone on the
 * ALARM audio stream, vibrates, and shows a full-screen notification that
 * opens AlarmRingActivity over the lock screen.
 */
class AlarmService : Service() {

    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var alarmId: Long = -1L
    private var snoozeMinutes: Int = 5
    private var label: String = "Alarm"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                alarmId = intent.getLongExtra(EXTRA_ID, -1L)
                snoozeMinutes = intent.getIntExtra(EXTRA_SNOOZE, 5)
                label = intent.getStringExtra(EXTRA_LABEL) ?: "Alarm"
                val uri = intent.getStringExtra(EXTRA_URI)
                startForeground(
                    NOTIF_ID,
                    buildNotification(),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
                startSound(uri)
                startVibration()
            }

            ACTION_STOP -> stopEverything()

            ACTION_SNOOZE -> {
                if (alarmId > 0L) {
                    AlarmScheduler.scheduleAt(
                        this,
                        alarmId,
                        System.currentTimeMillis() + snoozeMinutes * 60_000L
                    )
                }
                stopEverything()
            }

            else -> stopEverything()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        releaseResources()
        super.onDestroy()
    }

    private fun startSound(uriString: String?) {
        val uri: Uri = uriString?.takeIf { it.isNotBlank() }?.let { Uri.parse(it) }
            ?: Settings.System.DEFAULT_ALARM_ALERT_URI
        try {
            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(applicationContext, uri)
                isLooping = true
                prepare()
                start()
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Could not play ringtone, trying default alarm sound", t)
            try {
                player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(applicationContext, Settings.System.DEFAULT_ALARM_ALERT_URI)
                    isLooping = true
                    prepare()
                    start()
                }
            } catch (t2: Throwable) {
                Log.e(TAG, "No ringtone available", t2)
            }
        }
    }

    private fun startVibration() {
        val v: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        vibrator = v
        runCatching {
            v?.vibrate(VibrationEffect.createWaveform(longArrayOf(0L, 800L, 600L), 0))
        }
    }

    private fun buildNotification(): Notification {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alarm ringing",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Shown while an alarm is ringing"
                setSound(null, null)
                enableVibration(false)
                setBypassDnd(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(channel)
        }

        val fullScreenIntent = PendingIntent.getActivity(
            this,
            100,
            AlarmRingActivity.intent(this, alarmId, label, snoozeMinutes),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this,
            101,
            Intent(this, AlarmService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = PendingIntent.getService(
            this,
            102,
            Intent(this, AlarmService::class.java).setAction(ACTION_SNOOZE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(label)
            .setContentText("Tap to open")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(fullScreenIntent)
            .setFullScreenIntent(fullScreenIntent, true)
            .addAction(0, "Stop", stopIntent)

        if (alarmId > 0L) {
            builder.addAction(0, "Snooze", snoozeIntent)
        }
        return builder.build()
    }

    private fun stopEverything() {
        releaseResources()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun releaseResources() {
        player?.let { media ->
            runCatching {
                if (media.isPlaying) media.stop()
            }
            runCatching { media.release() }
        }
        player = null
        vibrator?.cancel()
        vibrator = null
    }

    companion object {
        private const val TAG = "AlarmService"
        private const val CHANNEL_ID = "alarm_ringing"
        private const val NOTIF_ID = 7001

        const val ACTION_START = "com.worldclock.app.action.START_RING"
        const val ACTION_STOP = "com.worldclock.app.action.STOP_RING"
        const val ACTION_SNOOZE = "com.worldclock.app.action.SNOOZE_RING"

        const val EXTRA_ID = "extra_id"
        const val EXTRA_LABEL = "extra_label"
        const val EXTRA_URI = "extra_uri"
        const val EXTRA_SNOOZE = "extra_snooze"

        fun start(
            context: Context,
            alarmId: Long,
            label: String,
            ringtoneUri: String?,
            snoozeMinutes: Int
        ) {
            val intent = Intent(context, AlarmService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_ID, alarmId)
                putExtra(EXTRA_LABEL, label)
                putExtra(EXTRA_URI, ringtoneUri)
                putExtra(EXTRA_SNOOZE, snoozeMinutes)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
