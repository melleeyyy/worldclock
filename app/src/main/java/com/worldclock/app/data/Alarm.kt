package com.worldclock.app.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * A single alarm. repeatDays uses java.util.Calendar day constants (1 = Sunday ... 7 = Saturday).
 * An empty repeatDays set means a one-shot alarm.
 */
data class Alarm(
    val id: Long,
    val hour: Int,
    val minute: Int,
    val label: String,
    val enabled: Boolean,
    val repeatDays: Set<Int>,
    val ringtoneUri: String?,
    val vibrate: Boolean,
    val snoozeMinutes: Int,
    val isSleepWake: Boolean = false
) {

    val timeInMinutes: Int get() = hour * 60 + minute

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("hour", hour)
        put("minute", minute)
        put("label", label)
        put("enabled", enabled)
        put("repeatDays", JSONArray(repeatDays.sorted()))
        put("ringtoneUri", ringtoneUri ?: JSONObject.NULL)
        put("vibrate", vibrate)
        put("snoozeMinutes", snoozeMinutes)
        put("isSleepWake", isSleepWake)
    }

    companion object {
        fun fromJson(json: JSONObject): Alarm {
            val days = mutableSetOf<Int>()
            val arr = json.optJSONArray("repeatDays")
            if (arr != null) {
                for (i in 0 until arr.length()) days.add(arr.getInt(i))
            }
            val uri = if (json.isNull("ringtoneUri")) null else json.optString("ringtoneUri").ifEmpty { null }
            return Alarm(
                id = json.getLong("id"),
                hour = json.getInt("hour"),
                minute = json.getInt("minute"),
                label = json.optString("label", "Alarm"),
                enabled = json.optBoolean("enabled", true),
                repeatDays = days,
                ringtoneUri = uri,
                vibrate = json.optBoolean("vibrate", true),
                snoozeMinutes = json.optInt("snoozeMinutes", 5),
                isSleepWake = json.optBoolean("isSleepWake", false)
            )
        }
    }
}
