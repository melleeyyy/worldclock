package com.worldclock.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.worldclock.app.AppContainer
import com.worldclock.app.alarm.TimerScheduler
import com.worldclock.app.ui.components.ScreenHeader
import com.worldclock.app.util.formatCountdown
import kotlinx.coroutines.delay

@Composable
fun TimerScreen(container: AppContainer) {
    val context = LocalContext.current
    val endAt by container.timerRepository.endAt.collectAsState()
    val totalMs by container.timerRepository.totalMs.collectAsState()

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(200L)
        }
    }

    var hours by remember { mutableIntStateOf(0) }
    var minutes by remember { mutableIntStateOf(5) }
    var seconds by remember { mutableIntStateOf(0) }

    val running = endAt > nowMs
    val remaining = if (running) endAt - nowMs else 0L
    val fraction = if (totalMs > 0L && running) {
        (remaining.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        ScreenHeader(
            title = "Timer",
            subtitle = if (running) "Counting down" else "Set a duration"
        )

        if (running) {
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.size(240.dp),
                    strokeWidth = 10.dp,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatCountdown(remaining),
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Light
                    )
                    Text(
                        text = "of ${formatCountdown(totalMs)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            OutlinedButton(
                onClick = {
                    TimerScheduler.cancel(context)
                    container.timerRepository.clear()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Filled.Close, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cancel timer")
            }
            Spacer(modifier = Modifier.height(24.dp))
        } else {
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(1, 3, 5, 10, 15, 30, 60)) { preset ->
                    AssistChip(
                        onClick = {
                            hours = preset / 60
                            minutes = preset % 60
                            seconds = 0
                        },
                        label = { Text("${preset}m") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NumberStepper(
                    label = "Hours",
                    value = hours,
                    range = 0..23,
                    onChange = { hours = it },
                    modifier = Modifier.weight(1f)
                )
                NumberStepper(
                    label = "Minutes",
                    value = minutes,
                    range = 0..59,
                    onChange = { minutes = it },
                    modifier = Modifier.weight(1f)
                )
                NumberStepper(
                    label = "Seconds",
                    value = seconds,
                    range = 0..59,
                    onChange = { seconds = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            val totalDuration = ((hours * 3600) + (minutes * 60) + seconds) * 1000L

            Text(
                text = formatCountdown(totalDuration),
                fontSize = 40.sp,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (totalDuration > 0L) {
                        container.timerRepository.start(totalDuration)
                        TimerScheduler.schedule(
                            context,
                            System.currentTimeMillis() + totalDuration
                        )
                    }
                },
                enabled = totalDuration > 0L,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Filled.HourglassBottom, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start timer", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "The timer keeps running when you close the app, and it rings on the alarm volume.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NumberStepper(
    label: String,
    value: Int,
    range: IntRange,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = String.format(java.util.Locale.US, "%02d", value),
                fontSize = 32.sp,
                fontWeight = FontWeight.Light
            )
            Row {
                TextButton(onClick = {
                    val next = value - 1
                    onChange(if (next < range.first) range.last else next)
                }) { Text("−") }
                TextButton(onClick = {
                    val next = value + 1
                    onChange(if (next > range.last) range.first else next)
                }) { Text("+") }
            }
        }
    }
}
