# World Clock — Android app

A complete, offline, dark-theme world clock app: world clock for every country,
alarms with your own ringtone, stopwatch, countdown timer, and a bedtime /
wake-up sleep schedule.

- Language: English UI
- Min Android: 10 (API 29) · Target: Android 14 (API 34)
- Stack: Kotlin 2.0.21, Jetpack Compose (Material 3), Navigation Compose
- Storage: SharedPreferences + JSON (no database, no network, no account)
- Build system: Gradle 8.7, AGP 8.5.2, JDK 17

## Features

**World Clock**
- 190 cities across every region, searchable by city or country
- Live time, date, UTC offset and Today / Tomorrow / Yesterday for each city
- Day / night dot per city, local time card with your own time zone
- Add and remove cities, list is remembered between launches

**Alarm**
- Unlimited alarms, one-shot or repeat on any set of weekdays
- Choose any system alarm ringtone (own ringtone picker), vibrate on/off
- Snooze 5 / 10 / 15 / 20 / 30 minutes per alarm
- Exact `AlarmClock` scheduling, full-screen ringing UI over the lock screen
- Notification with Stop and Snooze actions, survives reboot and app update

**Stopwatch**
- Start / pause / lap / reset, 1/100 second precision, lap list
- Keeps running while you switch tabs

**Timer**
- Hour / minute / second steppers plus 1m – 60m presets
- Circular countdown, runs in the background, rings on the alarm volume
- Survives app close and device reboot (absolute end time is stored)

**Sleep (bedtime and wake up)**
- Bedtime reminder notification and a daily wake-up alarm
- Shows planned sleep length
- Managed from the Sleep tab, so it never clutters the alarm list

**Settings**
- 12 / 24 hour format, default snooze, exact-alarm permission status, about

## Project structure

```
app/src/main/java/com/worldclock/app/
  AppContainer.kt              manual dependency container
  MainActivity.kt              Compose host, notification permission
  data/Alarm.kt                alarm model + JSON
  data/AlarmRepository.kt      alarm storage and StateFlow
  data/Cities.kt               offline city / time-zone database
  data/CityRepository.kt       saved cities
  data/SettingsRepository.kt   24h format, default snooze
  data/SleepRepository.kt      bedtime schedule
  data/TimerRepository.kt      timer end time
  alarm/AlarmScheduler.kt      exact AlarmClock scheduling
  alarm/AlarmReceiver.kt       fires an alarm
  alarm/AlarmService.kt        foreground service: ringtone + vibration + notification
  alarm/AlarmRingActivity.kt   full-screen ringing UI
  alarm/TimerScheduler.kt      timer alarm
  alarm/TimerReceiver.kt       timer finished
  alarm/ReminderScheduler.kt   daily bedtime reminder
  alarm/BedtimeReceiver.kt     bedtime notification
  alarm/BootReceiver.kt        restores everything after reboot
  util/TimeUtils.kt            time / duration formatting
  ui/AppRoot.kt                bottom navigation + NavHost
  ui/theme/Theme.kt            Material 3 dark colour scheme
  ui/components/Common.kt      header, time picker, ringtone picker
  ui/screens/...               one file per screen
```

## Build it (quick version)

1. Install Android Studio Ladybug (2024.2) or newer — it includes JDK 17.
2. Unzip this folder, then in Android Studio: **Open** and pick the folder that
   contains `settings.gradle.kts` (not the `app` folder).
3. Let Gradle sync finish (first sync downloads Gradle 8.7 + libraries).
4. Connect an Android 10+ phone with USB debugging on, press **Run**.
5. Debug APK: **Build > Build Bundle(s)/APK(s) > Build APK(s)** →
   `app/build/outputs/apk/debug/app-debug.apk`.
6. Play Store: **Build > Generate Signed Bundle / APK > Android App Bundle**.
   Keep the keystore and its password safe — every update must use the same one.

Note: the Gradle wrapper jar is not included (it is a binary). Android Studio
downloads the Gradle 8.7 distribution itself from `gradle/wrapper/gradle-wrapper.properties`,
so sync works. If you prefer the command line, run `gradle wrapper` once with a
local Gradle install, then use `./gradlew assembleDebug`.

See `BUILD-MALAYALAM.md` for the same steps written in Malayalam.

## Phone-specific setup (important for alarms)

On Xiaomi / Redmi / POCO / Realme / Oppo / Vivo / OnePlus, open the app info
page and enable **Autostart**, allow **background activity**, and set battery
usage to **No restrictions**. Otherwise the system may stop alarms after a while.
Also allow notifications — without it the ringing screen may not appear on some
phones.

## Permissions used

| Permission | Why |
|---|---|
| POST_NOTIFICATIONS | alarm and bedtime notifications |
| USE_EXACT_ALARM / SCHEDULE_EXACT_ALARM | ring at the exact minute |
| RECEIVE_BOOT_COMPLETED | restore alarms after a restart |
| FOREGROUND_SERVICE + MEDIA_PLAYBACK | ring while the app is closed |
| USE_FULL_SCREEN_INTENT | ringing screen over the lock screen |
| VIBRATE, WAKE_LOCK | vibration and waking the screen |

No internet permission is requested: the app never talks to a server.

## Play Store checklist

- Privacy policy URL is still required even for an offline app — state that no
  data leaves the device.
- Data safety form: "No data collected, no data shared".
- Content rating questionnaire: utility app, no user content.
- `USE_EXACT_ALARM` is allowed only for alarm-clock style apps. This app meets
  that rule, but keep the feature list clear in the store listing.
- Upload the AAB to the internal testing track first, then staged rollout.

## Ideas for version 1.1

- Home screen widget (Glance) with a world clock row
- Sunrise and sunset per city
- Multiple named timers
- Sleep sounds / white noise player
- Reorder saved cities by drag
