package com.worldclock.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.worldclock.app.AppContainer
import com.worldclock.app.data.Cities
import com.worldclock.app.data.SavedCity
import com.worldclock.app.ui.components.ScreenHeader
import com.worldclock.app.util.*
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId

@Composable
fun WorldClockScreen(container: AppContainer, onOpenSettings: () -> Unit) {
    val cities by container.cityRepository.saved.collectAsState()
    val use24h by container.settingsRepository.use24h.collectAsState()

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showAddSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val deviceZone = remember { ZoneId.systemDefault() }
    val localNow = remember(nowMs, deviceZone) { Instant.ofEpochMilli(nowMs).atZone(deviceZone) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add city")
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
                    title = "World Clock",
                    subtitle = "Local time in ${cities.size} saved cities",
                    trailing = {
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Filled.Settings, contentDescription = "Settings")
                        }
                    }
                )
            }

            item {
                LocalTimeCard(
                    timeText = formatClock(localNow, use24h),
                    amPm = amPmLabel(localNow, use24h),
                    dateText = formatDate(localNow),
                    offsetText = offsetLabel(localNow)
                )
            }

            items(cities, key = { it.name + it.zoneId }) { city ->
                CityCard(
                    city = city,
                    nowMs = nowMs,
                    referenceZone = deviceZone,
                    use24h = use24h,
                    onRemove = { container.cityRepository.remove(city) }
                )
            }

            if (cities.isEmpty()) {
                item {
                    Text(
                        text = "No cities yet. Tap + to add one.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        AddCitySheet(container = container, onDismiss = { showAddSheet = false })
    }
}

@Composable
private fun LocalTimeCard(
    timeText: String,
    amPm: String,
    dateText: String,
    offsetText: String
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Your time",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = timeText,
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Light,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                if (amPm.isNotEmpty()) {
                    Text(
                        text = amPm,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(start = 6.dp, bottom = 10.dp)
                    )
                }
            }
            Text(
                text = "$dateText  ·  $offsetText",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun CityCard(
    city: SavedCity,
    nowMs: Long,
    referenceZone: ZoneId,
    use24h: Boolean,
    onRemove: () -> Unit
) {
    val zoneTime = instantInZone(nowMs, city.zoneId)
    val reference = remember(nowMs, referenceZone) { Instant.ofEpochMilli(nowMs).atZone(referenceZone) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 18.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                color = if (zoneTime != null && isDaytime(zoneTime)) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.secondary
                                },
                                shape = CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = city.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = city.country,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (zoneTime != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${formatDate(zoneTime)}  ·  ${dayLabel(zoneTime, reference)}  ·  ${offsetLabel(zoneTime)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (zoneTime != null) formatClock(zoneTime, use24h) else "--:--",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Light
                )
                Text(
                    text = if (zoneTime != null && !use24h) amPmLabel(zoneTime, use24h) else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Remove ${city.name}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AddCitySheet(container: AppContainer, onDismiss: () -> Unit) {
    val saved by container.cityRepository.saved.collectAsState()
    var query by remember { mutableStateOf("") }

    val results = remember(query, saved) {
        val q = query.trim().lowercase()
        Cities.all.filter { city ->
            val alreadySaved = saved.any { it.name == city.name && it.zoneId == city.zoneId }
            !alreadySaved && (
                q.isEmpty() ||
                    city.name.lowercase().contains(q) ||
                    city.country.lowercase().contains(q)
                )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(text = "Add a city", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search city or country") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.heightIn(max = 460.dp)) {
                items(results, key = { it.name + it.zoneId }) { city ->
                    ListItem(
                        headlineContent = { Text(city.name) },
                        supportingContent = { Text(city.country) },
                        trailingContent = {
                            val time = instantInZone(System.currentTimeMillis(), city.zoneId)
                            Text(
                                text = if (time != null) offsetLabel(time) else "",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        modifier = Modifier.clickable {
                            container.cityRepository.add(
                                SavedCity(city.name, city.country, city.zoneId)
                            )
                            onDismiss()
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
