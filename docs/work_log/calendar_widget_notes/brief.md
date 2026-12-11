# Reference screenshot description (the CLIs cannot see the image)
Dark, almost-black (#000/#0B0B0D) Android home-screen widget, large rounded rectangle, compact iOS-like layout.
- Top-left: big bold white month abbreviation "DEC".
- Top-right: two stacked rows, each = yellow-orange (#FFB020-ish) sun-on-horizon icon (sunrise has an up arrow, sunset a down arrow) + white time: "7:05 AM" and "5:31 PM".
- Below: weekday header row in white, two-letter English: Su Mo Tu We Th Fr Sa (Sunday first in the screenshot).
- Then a 6-row month grid. Each cell: large bold Gregorian number with a small Chinese lunar date beneath (e.g. 廿三, 初一, 初二, 十一).
- Weekday numbers white; Sat/Sun numbers red; lunar text dimmer gray (lunar text under weekend days is dim reddish).
- Leading days of last month (29, 30) and trailing days of next month (1, 2) are greyed out, with their lunar text also dimmed.
- Today (the 5th, a Saturday) has a red/pink rounded-rectangle background with white text.
- A light-blue band over the 1st-4th in the photo is screen glare: DO NOT reproduce it.

# Functional requirements
1. Month grid 5-6 rows incl. adjacent-month days dimmed (lunar too). Today = red/pink rounded rect.
2. Big bold English month abbreviation top-left.
3. Top-right local sunrise/sunset with yellow-orange icons. Location from GPS/location services; compute sunrise/sunset offline from lat/lon for the day (NOAA algorithm). Request location permission; if denied, degrade gracefully: use last known / cached location, else show "--:--" placeholders with a tap hint (tap opens settings/permission). Time format follows system 12h/24h (12h style like "7:05 AM" in screenshot).
4. Sat/Sun Gregorian numbers red, weekdays white.
5. Each cell: Gregorian number on top, small Chinese lunar day below in darker gray (初一..三十; on day 1 of a lunar month show the month name like 腊月/正月 instead). Use android.icu.util.ChineseCalendar (API 24+) for correct conversion (keep logic in a testable form; unit tests must run on JVM, so abstract the lunar provider or use a pure-Kotlin table/algorithm validated against known dates for unit tests - decide and document).
6. Weekday header two-letter Su Mo Tu We Th Fr Sa, rotated to match the chosen first day of week.
7. Settings screen (a configuration activity shown when adding the widget + a launcher activity) to choose first day of week: Sunday (DEFAULT, like screenshot), Monday, Saturday.
8. Tapping the widget opens Google Calendar at the current month: content://com.android.calendar/time/<millis> with VIEW intent and package com.google.android.calendar if installed, else fallback to any handler, else fallback to CalendarContract/ generic.
9. Refresh at midnight (AlarmManager inexact / WorkManager ok, no exact-alarm permission needed), on DATE_CHANGED/TIME_SET/TIMEZONE_CHANGED, on locale/boot, and when location updates.

# Tech
Kotlin, standard Gradle project WITH wrapper (gradlew) and Kotlin DSL + version catalog or plain, AppWidgetProvider with RemoteViews (preferred for fidelity: grid of 42 cells built from RemoteViews layouts / or a bitmap-rendered approach if you justify it), resizable (both directions), minSdk 26, targetSdk 35 or latest installed platform. Must look reasonable on Samsung Galaxy Z Fold cover screen and inner screen (use responsive sizes via SizeF layout map / onAppWidgetOptionsChanged, scale text by widget size).
Package: info.zhuoyin.calendarwidget (or similar). README covering build, permissions, how to add the widget, Mac build + install via adb (`./gradlew assembleDebug`, `adb install -r app/build/outputs/apk/debug/app-debug.apk`).
Local git repo + commit. No GitHub push.
