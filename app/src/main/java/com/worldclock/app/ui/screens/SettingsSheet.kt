package com.worldclock.app.ui.screens

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.worldclock.app.AppContainer

@Composable
fun SettingsSheet(container: AppContainer, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val use24h by container.settingsRepository.use24h.collectAsState()
    val snooze by container.settingsRepository.defaultSnooze.collectAsState()

    val exactAlarmAllowed = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            manager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(text = "Settings", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("24-hour time", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Show 14:05 instead of 2:05 PM",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = use24h, onCheckedChange = { container.settingsRepository.setUse24h(it) })
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text("Default snooze", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 15, 20, 30).forEach { minutes ->
                    FilterChip(
                        selected = snooze == minutes,
                        onClick = { container.settingsRepository.setDefaultSnooze(minutes) },
                        label = { Text("${minutes}m") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(16.dp))

            Text("Exact alarms", style = MaterialTheme.typography.titleSmall)
            Text(
                text = if (exactAlarmAllowed) {
                    "Allowed. Alarms will ring at the exact minute."
                } else {
                    "Not allowed by the system. Alarms may ring a few minutes late."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!exactAlarmAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.parse("package:" + context.packageName)
                                )
                            )
                        }
                    }
                ) { Text("Open alarm permission") }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(16.dp))

            Text("About", style = MaterialTheme.typography.titleSmall)
            Text(
                text = "World Clock 1.0.0 — offline world clock, alarms, stopwatch, timer and sleep schedule. No account, no ads, no tracking.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
