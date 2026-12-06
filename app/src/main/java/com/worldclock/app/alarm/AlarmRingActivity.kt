package com.worldclock.app.alarm

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import com.worldclock.app.ui.screens.AlarmRingingScreen
import com.worldclock.app.ui.theme.WorldClockTheme

/** Full-screen ringing UI, shown over the lock screen. */
class AlarmRingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)

        val id = intent.getLongExtra(EXTRA_ID, -1L)
        val label = intent.getStringExtra(EXTRA_LABEL) ?: "Alarm"
        val snooze = intent.getIntExtra(EXTRA_SNOOZE, 5)

        // Back must not silently dismiss a ringing alarm.
        onBackPressedDispatcher.addCallback(this) { }

        setContent {
            WorldClockTheme {
                AlarmRingingScreen(
                    label = label,
                    canSnooze = id > 0L,
                    snoozeMinutes = snooze,
                    onStop = { sendAction(AlarmService.ACTION_STOP) },
                    onSnooze = { sendAction(AlarmService.ACTION_SNOOZE) }
                )
            }
        }
    }

    private fun sendAction(action: String) {
        startService(Intent(this, AlarmService::class.java).setAction(action))
        finishAndRemoveTask()
    }

    companion object {
        private const val EXTRA_ID = "ring_id"
        private const val EXTRA_LABEL = "ring_label"
        private const val EXTRA_SNOOZE = "ring_snooze"

        fun intent(context: Context, id: Long, label: String, snoozeMinutes: Int): Intent =
            Intent(context, AlarmRingActivity::class.java).apply {
                putExtra(EXTRA_ID, id)
                putExtra(EXTRA_LABEL, label)
                putExtra(EXTRA_SNOOZE, snoozeMinutes)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
    }
}
