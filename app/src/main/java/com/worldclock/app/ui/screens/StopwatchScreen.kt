package com.worldclock.app.ui.screens

import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.worldclock.app.ui.components.ScreenHeader
import com.worldclock.app.util.formatStopwatch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class StopwatchViewModel : ViewModel() {

    private var accumulatedMs = 0L
    private var startedAt = 0L
    private var ticker: Job? = null

    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running.asStateFlow()

    private val _elapsed = MutableStateFlow(0L)
    val elapsed: StateFlow<Long> = _elapsed.asStateFlow()

    private val _laps = MutableStateFlow<List<Long>>(emptyList())
    val laps: StateFlow<List<Long>> = _laps.asStateFlow()

    private fun currentElapsed(): Long =
        if (_running.value) accumulatedMs + (SystemClock.elapsedRealtime() - startedAt) else accumulatedMs

    fun toggle() {
        if (_running.value) pause() else start()
    }

    private fun start() {
        startedAt = SystemClock.elapsedRealtime()
        _running.value = true
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (isActive) {
                _elapsed.value = currentElapsed()
                delay(40L)
            }
        }
    }

    private fun pause() {
        accumulatedMs = currentElapsed()
        _running.value = false
        ticker?.cancel()
        ticker = null
        _elapsed.value = accumulatedMs
    }

    fun reset() {
        ticker?.cancel()
        ticker = null
        accumulatedMs = 0L
        startedAt = 0L
        _running.value = false
        _elapsed.value = 0L
        _laps.value = emptyList()
    }

    fun lap() {
        if (_elapsed.value == 0L) return
        _laps.value = listOf(currentElapsed()) + _laps.value
    }

    override fun onCleared() {
        ticker?.cancel()
        super.onCleared()
    }
}

@Composable
fun StopwatchScreen(vm: StopwatchViewModel = viewModel()) {
    val running by vm.running.collectAsState()
    val elapsed by vm.elapsed.collectAsState()
    val laps by vm.laps.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        ScreenHeader(title = "Stopwatch", subtitle = "Precision to 1/100 second")

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatStopwatch(elapsed),
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Light
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { vm.toggle() },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(
                    imageVector = if (running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (running) "Pause" else "Start")
            }

            FilledTonalButton(
                onClick = { if (running || elapsed > 0L) vm.lap() },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Filled.Stop, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Lap")
            }

            OutlinedButton(
                onClick = { vm.reset() },
                modifier = Modifier.height(56.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Reset")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (laps.isNotEmpty()) {
            Text(text = "Laps", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            itemsIndexed(laps) { index, lapMs ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lap ${laps.size - index}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(text = formatStopwatch(lapMs), style = MaterialTheme.typography.bodyLarge)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}
