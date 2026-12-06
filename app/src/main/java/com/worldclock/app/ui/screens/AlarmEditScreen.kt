package com.worldclock.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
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
import com.worldclock.app.data.Alarm
import com.worldclock.app.ui.components.RingtonePickerDialog
import com.worldclock.app.ui.components.TimePickerDialog
import com.worldclock.app.ui.components.ringtoneTitle
import com.worldclock.app.util.formatTimeWithAmPm

private val DAY_LABELS = listOf(
    1 to "Sun",
    2 to "Mon",
    3 to "Tue",
    4 to "Wed",
    5 to "Thu",
    6 to "Fri",
    7 to "Sat"
)

@Composable
fun AlarmEditScreen(container: AppContainer, alarmId: Long, onDone: () -> Unit) {
    val context = LocalContext.current
    val use24h by container.settingsRepository.use24h.collectAsState()
    val defaultSnooze by container.settingsRepository.defaultSnooze.collectAsState()

    val existing = remember(alarmId) {
        if (alarmId > 0L) container.alarmRepository.get(alarmId) else null
    }

    var hour by remember { mutableIntStateOf(existing?.hour ?: 7) }
    var minute by remember { mutableIntStateOf(existing?.minute ?: 0) }
    var label by remember { mutableStateOf(existing?.label ?: "Alarm") }
    var repeatDays by remember { mutableStateOf(existing?.repeatDays ?: emptySet<Int>()) }
    var ringtoneUri by remember { mutableStateOf(existing?.ringtoneUri) }
    var vibrate by remember { mutableStateOf(existing?.vibrate ?: true) }
    var snoozeMinutes by remember { mutableIntStateOf(existing?.snoozeMinutes ?: defaultSnooze) }

    var showTimePicker by remember { mutableStateOf(false) }
    var showTonePicker by remember { mutableStateOf(false) }

    fun save() {
        val id = if (alarmId > 0L) alarmId else container.alarmRepository.newId()
        val alarm = Alarm(
            id = id,
            hour = hour,
            minute = minute,
            label = label.trim().ifEmpty { "Alarm" },
            enabled = true,
            repeatDays = repeatDays,
            ringtoneUri = ringtoneUri,
            vibrate = vibrate,
            snoozeMinutes = snoozeMinutes
        )
        container.alarmRepository.upsert(alarm)
        AlarmScheduler.schedule(context, alarm)
        onDone()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDone) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = if (existing == null) "New alarm" else "Edit alarm",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            if (existing != null) {
                IconButton(
                    onClick = {
                        AlarmScheduler.cancel(context, existing.id)
                        container.alarmRepository.delete(existing.id)
                        onDone()
                    }
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete alarm")
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            // Big tappable time
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(24.dp),
                onClick = { showTimePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = formatTimeWithAmPm(hour, minute, use24h),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Light,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Tap to change the time",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Label") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))
            Text(text = "Repeat", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DAY_LABELS.forEach { (day, name) ->
                    val selected = repeatDays.contains(day)
                    FilterChip(
                        selected = selected,
                        onClick = {
                            repeatDays = if (selected) repeatDays - day else repeatDays + day
                        },
                        label = { Text(name) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(text = "Alarm sound", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                onClick = { showTonePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ringtoneTitle(context, ringtoneUri),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Change",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Vibrate", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Vibrate while the alarm rings",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = vibrate, onCheckedChange = { vibrate = it })
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Snooze", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 15, 20, 30).forEach { minutes ->
                    FilterChip(
                        selected = snoozeMinutes == minutes,
                        onClick = { snoozeMinutes = minutes },
                        label = { Text("${minutes}m") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = { save() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(text = "Save alarm", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showTimePicker) {
        TimePickerDialog(
            title = "Alarm time",
            initialHour = hour,
            initialMinute = minute,
            is24Hour = use24h,
            onConfirm = { h, m ->
                hour = h
                minute = m
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }

    if (showTonePicker) {
        RingtonePickerDialog(
            currentUri = ringtoneUri,
            onPick = { ringtoneUri = it },
            onDismiss = { showTonePicker = false }
        )
    }
}
