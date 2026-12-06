package com.worldclock.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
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
import com.worldclock.app.ui.components.ScreenHeader
import com.worldclock.app.util.formatTimeWithAmPm
import com.worldclock.app.util.repeatSummary

@Composable
fun AlarmListScreen(container: AppContainer, onEditAlarm: (Long) -> Unit) {
    val context = LocalContext.current
    val alarms by container.alarmRepository.alarms.collectAsState()
    val use24h by container.settingsRepository.use24h.collectAsState()

    val visible = alarms.filter { !it.isSleepWake }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onEditAlarm(-1L) },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add alarm")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScreenHeader(
                    title = "Alarms",
                    subtitle = "${visible.count { it.enabled }} active"
                )
            }

            if (visible.isEmpty()) {
                item {
                    EmptyAlarmState()
                }
            }

            items(visible, key = { it.id }) { alarm ->
                AlarmRow(
                    alarm = alarm,
                    use24h = use24h,
                    onToggle = { enabled ->
                        val updated = alarm.copy(enabled = enabled)
                        container.alarmRepository.upsert(updated)
                        AlarmScheduler.schedule(context, updated)
                    },
                    onClick = { onEditAlarm(alarm.id) }
                )
            }
        }
    }
}

@Composable
private fun EmptyAlarmState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.Alarm,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "No alarms yet", style = MaterialTheme.typography.titleMedium)
        Text(
            text = "Tap + to create your first alarm.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AlarmRow(
    alarm: Alarm,
    use24h: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(20.dp),
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatTimeWithAmPm(alarm.hour, alarm.minute, use24h),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Light,
                    color = if (alarm.enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Text(
                    text = "${alarm.label}  ·  ${repeatSummary(alarm.repeatDays)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = alarm.enabled, onCheckedChange = onToggle)
        }
    }
}
