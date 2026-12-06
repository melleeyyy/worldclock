package com.worldclock.app.util

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val TIME_24 = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
private val TIME_12 = DateTimeFormatter.ofPattern("h:mm", Locale.getDefault())
private val TIME_12_AMPM = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
private val DATE_FMT = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault())

fun zoneOrNull(zoneId: String): ZoneId? = runCatching { ZoneId.of(zoneId) }.getOrNull()

fun instantInZone(epochMillis: Long, zoneId: String): ZonedDateTime? =
    zoneOrNull(zoneId)?.let { Instant.ofEpochMilli(epochMillis).atZone(it) }

/** "14:05" for 24h, "2:05" for 12h (AM/PM shown separately). */
fun formatClock(time: ZonedDateTime, use24h: Boolean): String =
    time.format(if (use24h) TIME_24 else TIME_12)

fun amPmLabel(time: ZonedDateTime, use24h: Boolean): String =
    if (use24h) "" else time.format(TIME_12_AMPM).takeLast(2)

fun formatDate(time: ZonedDateTime): String = time.format(DATE_FMT)

fun formatTimeWithAmPm(hour: Int, minute: Int, use24h: Boolean): String {
    val text = String.format(Locale.US, "%02d:%02d", hour, minute)
    if (use24h) return text
    val ampm = if (hour < 12) "AM" else "PM"
    val h12 = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return String.format(Locale.US, "%d:%02d %s", h12, minute, ampm)
}

/** "+05:30" style offset for a zone, relative to UTC. */
fun offsetLabel(time: ZonedDateTime): String {
    val seconds = time.offset.totalSeconds
    val sign = if (seconds < 0) "-" else "+"
    val abs = kotlin.math.abs(seconds)
    val hours = abs / 3600
    val minutes = (abs % 3600) / 60
    return if (minutes == 0) {
        "UTC$sign$hours"
    } else {
        "UTC$sign$hours:" + String.format(Locale.US, "%02d", minutes)
    }
}

/** Today / Tomorrow / Yesterday / +2 days, comparing against the device zone. */
fun dayLabel(target: ZonedDateTime, reference: ZonedDateTime): String {
    val diff = target.toLocalDate().toEpochDay() - reference.toLocalDate().toEpochDay()
    return when {
        diff == 0L -> "Today"
        diff == 1L -> "Tomorrow"
        diff == -1L -> "Yesterday"
        diff > 1L -> "+$diff days"
        else -> "$diff days"
    }
}

fun isDaytime(time: ZonedDateTime): Boolean = time.hour in 6..17

/** mm:ss.cs for the stopwatch. */
fun formatStopwatch(millis: Long): String {
    val safe = if (millis < 0) 0 else millis
    val totalSeconds = safe / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    val centis = (safe % 1000) / 10
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d.%02d", hours, minutes, seconds, centis)
    } else {
        String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, centis)
    }
}

/** H:MM:SS for the timer countdown. */
fun formatCountdown(millis: Long): String {
    val safe = if (millis < 0) 0 else millis
    val totalSeconds = (safe + 999) / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

fun formatSleepLength(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return if (m == 0) "${h}h" else "${h}h ${m}m"
}

fun repeatSummary(days: Set<Int>): String {
    if (days.isEmpty()) return "Once"
    if (days.size == 7) return "Every day"
    if (days == setOf(2, 3, 4, 5, 6)) return "Weekdays"
    if (days == setOf(1, 7)) return "Weekends"
    val order = listOf(1 to "Sun", 2 to "Mon", 3 to "Tue", 4 to "Wed", 5 to "Thu", 6 to "Fri", 7 to "Sat")
    return order.filter { days.contains(it.first) }.joinToString(" ") { it.second }
}
