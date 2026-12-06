package com.worldclock.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.worldclock.app.AppContainer
import com.worldclock.app.alarm.AlarmScheduler
import com.worldclock.app.alarm.ReminderScheduler
import com.worldclock.app.data.Alarm
import com.worldclock.app.data.AlarmRepository
import com.worldclock.app.data.SleepSchedule
import com.worldclock.app.ui.components.ScreenHeader
import com.worldclock.app.ui.components.TimePickerDialog
import com.worldclock.app.util.formatSleepLength
import com.worldclock.app.util.formatTimeWithAmPm

@Composable
fun SleepScreen(container: AppContainer) {
    val context = LocalContext.current
    val stored by container.sleepRepository.schedule.collectAsState()
    val use24h by container.settingsRepository.use24h.collectAsState()
    val defaultSnooze by container.settingsRepository.defaultSnooze.collectAsState()

    var enabled by remember { mutableStateOf(stored.enabled) }
    var bedHour by remember { mutableIntStateOf(stored.bedHour) }
    var bedMinute by remember { mutableIntStateOf(stored.bedMinute) }
    var wakeHour by remember { mutableIntStateOf(stored.wakeHour) }
    var wakeMinute by remember { mutableIntStateOf(stored.wakeMinute) }

    var showBedPicker by remember { mutableStateOf(false) }
    var showWakePicker by remember { mutableStateOf(false) }
    var savedMessage by remember { mutableStateOf(false) }

    val draft = SleepSchedule(enabled, bedHour, bedMinute, wakeHour, wakeMinute)

    fun save() {
        container.sleepRepository.save(draft)

        val existing = container.alarmRepository.get(AlarmRepository.SLEEP_ALARM_ID)
        val wakeAlarm = Alarm(
            id = AlarmRepository.SLEEP_ALARM_ID,
            hour = wakeHour,
            minute = wakeMinute,
            label = "Wake up",
            enabled = enabled,
            repeatDays = (1..7).toSet(),
            ringtoneUri = existing?.ringtoneUri,
            vibrate = true,
            snoozeMinutes = existing?.snoozeMinutes ?: defaultSnooze,
            isSleepWake = true
        )
        container.alarmRepository.upsert(wakeAlarm)
        AlarmScheduler.schedule(context, wakeAlarm)
        ReminderScheduler.scheduleBedtime(context, draft)
        savedMessage = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        ScreenHeader(title = "Sleep", subtitle = "Bedtime reminder and wake-up alarm")

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Sleep schedule", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Reminds you at bedtime and rings a wake-up alarm",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = enabled, onCheckedChange = { enabled = it })
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TimeRow(
            icon = { Icon(Icons.Filled.Bedtime, contentDescription = null) },
            title = "Bedtime",
            value = formatTimeWithAmPm(bedHour, bedMinute, use24h),
            onClick = { showBedPicker = true }
        )

        Spacer(modifier = Modifier.height(12.dp))

        TimeRow(
            icon = { Icon(Icons.Filled.WbSunny, contentDescription = null) },
            title = "Wake up",
            value = formatTimeWithAmPm(wakeHour, wakeMinute, use24h),
            onClick = { showWakePicker = true }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Planned sleep",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = formatSleepLength(draft.sleepMinutes()),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Light,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { save() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Save schedule", style = MaterialTheme.typography.titleMedium)
        }

        if (savedMessage) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (enabled) {
                    "Saved. Bedtime reminder and wake-up alarm are scheduled."
                } else {
                    "Saved. Reminders are turned off."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "The wake-up alarm uses the same ringtone as your other alarms and appears in the Alarms tab only through this screen. You can change its sound from any alarm.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showBedPicker) {
        TimePickerDialog(
            title = "Bedtime",
            initialHour = bedHour,
            initialMinute = bedMinute,
            is24Hour = use24h,
            onConfirm = { h, m ->
                bedHour = h
                bedMinute = m
                showBedPicker = false
                savedMessage = false
            },
            onDismiss = { showBedPicker = false }
        )
    }

    if (showWakePicker) {
        TimePickerDialog(
            title = "Wake up",
            initialHour = wakeHour,
            initialMinute = wakeMinute,
            is24Hour = use24h,
            onConfirm = { h, m ->
                wakeHour = h
                wakeMinute = m
                showWakePicker = false
                savedMessage = false
            },
            onDismiss = { showWakePicker = false }
        )
    }
}

@Composable
private fun TimeRow(
    icon: @Composable () -> Unit,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(20.dp),
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            icon()
            Text(text = title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(text = value, style = MaterialTheme.typography.titleLarge)
        }
    }
}
