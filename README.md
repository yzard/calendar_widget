# Calendar Widget

Calendar Widget shows the current month, Chinese lunar dates, and local sunrise and sunset on an Android home screen. It supports Android 8.0 (API 26) and later. The app calculates lunar dates and sun times offline. A wide, short widget also shows today’s events from the device calendar.

The widget starts at 4×4 home-screen cells. It can shrink to 2×2 or grow in either direction. Each size shows the full month name, weekday headings, red weekends, and today’s highlight. You can hide sun times and lunar dates independently.

Sunrise and sunset share a right-aligned row when both times fit beside the longest month name in the widget language. The header uses larger times and icons where space allows. At narrow widths it tightens the gaps, then stacks the times if needed. Hiding sun times gives the month the full header. [4×4 row](docs/screenshots/sunrow-cover-4x4.png) · [4×2 row](docs/screenshots/sunrow-inner-4x2.png) · [2×2 stacked](docs/screenshots/sunrow-cover-2x2-stacked.png) · [2×2 row](docs/screenshots/sunrow-inner-2x2-row.png)

| Android 15 profile | 2×2 month | 2×4 split at the design size | 2×4 split in Launcher3 landscape | 4×4 month |
|---|---|---|---|---|
| Cover, 420 dpi | [Cover 2×2](docs/screenshots/lunar-after-cover-2x2-en.png) | [236×112 dp](docs/screenshots/cover-2x4.png) | [Cover 2×4](docs/screenshots/cover-2x4-launcher.png) | [Cover 4×4](docs/screenshots/cover-4x4.png) |
| Inner, 360 dpi | [Inner 2×2](docs/screenshots/lunar-after-inner-2x2-en.png) | [330×140 dp](docs/screenshots/inner-2x4.png) | [Inner 2×4](docs/screenshots/inner-2x4-launcher.png) | [Inner 4×4](docs/screenshots/inner-4x4.png) |

The captures show December 5, 2026 on two emulators with a simulated New York location. Launcher3 supplied the home-screen placements. A separate Android widget host supplied the exact design sizes. The split and 4×4 images in this table show the earlier design.

## Build and install

Use JDK 17 and the Android SDK command-line tools. The wrapper downloads Gradle 8.11.1. The project uses Android Gradle Plugin 8.9.2, Kotlin 2.1.20, and Android SDK 35.

On this Arch installation, select the project toolchain in your shell.

```sh
export JAVA_HOME="$HOME/Android/jdk-17"
export ANDROID_HOME="$HOME/Android/Sdk"
export ANDROID_USER_HOME="$PWD/.work/android"
export GRADLE_USER_HOME="$PWD/.work/gradle"
```

On a Mac with JDK 17 and the SDK in their usual locations, use these paths.

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
export ANDROID_HOME="$HOME/Library/Android/sdk"
```

From the project directory, install the SDK packages and build the APK. Accept the SDK licenses when prompted. The local properties file belongs to your machine.

```sh
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"
sdkmanager --licenses
sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0"
printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
./gradlew testDebugUnitTest assembleDebug lintDebug
```

The Arch build keeps its debug signing key under the project’s ignored `.work/android` directory. Android requires the same signing key for an in-place update.

For a Mac USB install, enable USB debugging on the phone. Connect it to the Mac and accept the debugging prompt. Run these commands from the project directory.

```sh
adb devices
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
./gradlew --stop
```

## Add and configure a widget

1. Touch and hold an empty area on the home screen.
2. Open **Widgets** and add **Calendar Widget**.
3. Use the First day of the week dropdown to select Sunday, Monday, or Saturday. Sunday is the default.
4. For local sun times, tap Location. If Android shows the permission dialog, allow approximate location.
5. Use Back to return to the home screen and finish placing the 4×4 widget.
6. Touch and hold the widget until the resize handles appear.
7. Drag the top or bottom handle inward until the widget spans two rows.
8. For a 2×2 month, shrink the width to two columns. For a 2×4 placement, keep four columns.
9. Tap outside the widget to finish.

Select English or 中文 to change the settings screen and all placed widgets immediately. Until you choose a different language, the app follows the system language. It uses 中文 for Chinese and English for other languages.

English shows full month names such as DECEMBER and three-letter headings such as MON. Chinese shows 十二月 and weekday headings such as 一. The first column follows the selected week start. The agenda and app permission explanations use the selected language. Lunar dates use Chinese characters in both languages.

The Sunrise and sunset switch next to Location starts on. Turn it off to give the month name the full header width. Hide lunar dates removes the lunar labels and enlarges the Gregorian numbers. During widget setup or reconfiguration, these switches and the week start update only that widget. Each change saves immediately. From the app drawer, changing any of these three options updates all placed widgets and sets the default for new widgets.

| Feature | Emulator screenshots |
|---|---|
| Settings | [English](docs/screenshots/settings-r3-en-autosave.png) · [中文](docs/screenshots/settings-r3-zh-autosave.png) |
| Language change from one widget | [Both widgets in Chinese](docs/screenshots/r4-language-before.png) · [Both widgets in English](docs/screenshots/r4-language-after.png) |
| Language at 2×2 | [DECEMBER](docs/screenshots/lunar-after-cover-2x2-en.png) · [十二月, Monday first](docs/screenshots/widget-cover-2x2-zh.png) |
| Hide options at 110 dp | [Sun times hidden](docs/screenshots/widget-cover-110dp-zh-hidden-sun.png) · [Lunar dates hidden in a six-row month](docs/screenshots/widget-inner-110dp-en-hidden-lunar-six-rows.png) |
| Calendar permission | [English](docs/screenshots/agenda-cover-236x112-denied-en.png) · [中文](docs/screenshots/agenda-cover-236x112-denied-zh.png) · [Short button at minimum width](docs/screenshots/agenda-cover-205x96-denied-en.png) |

Tap the calendar grid to open the current date in Google Calendar. If Google Calendar cannot handle the request, the widget tries other installed calendar apps. Google Calendar has no stable public API to force Month view and can reopen its last view. [R2-01 device report](docs/calendar_month_view.md)

## Today’s events

The split shows today’s date in the month grid. The right pane uses its full height for events and centers the message when the list is empty. [Events](docs/screenshots/split-r3-events-after.png) · [No events](docs/screenshots/split-r3-empty-after.png) · [Calendar access off](docs/screenshots/split-r3-denied-after.png) · [No calendars](docs/screenshots/split-r3-no-calendars-after.png)

Open Calendar Widget settings and tap **Allow access** to grant the Android calendar permission (`READ_CALENDAR`). The month and sun times work without calendar access.

Enable calendar sync for your Google account and make its calendar visible on the device. Other visible device calendars work too. The widget reads occurrences from Android’s CalendarContract, including recurring events. It uses no Google sign-in or network permission.

The agenda includes events that overlap today in the phone’s time zone. It skips hidden calendars and declined invitations. All-day events use the calendar date stored in UTC. Events that span the entire local day also appear as **All day**. These entries come first, in title order.

Timed events follow in start-time order. An event that began yesterday shows a dash and its end time, such as **–7:10 AM**. An event that continues into tomorrow shows its start time. Times follow the system clock format. When the list is full, **+N more** counts the remaining events.

Tap the compact agenda to open today in your calendar app. On a roomier split, tap an event to open its details.

| Agenda message | What to do |
|---|---|
| See today’s events / Allow access | Tap the agenda to request permission. If Android blocked further prompts, enable Calendar in app permissions. |
| No calendars | Add or sync a calendar account and make a calendar visible. |
| No events today | Tap to open today. The visible calendars have no matching events. |

## Location and refresh

If location access is off, tap Location to request approximate location. Android shows the permission dialog on the first request and when it allows another request. If Android blocks further requests or location access is already on, Location opens App info. Choose Permissions, then Location to change access.

Approximate location is sufficient. Precise permission also permits GPS fixes. The app requests a fresh location while its settings screen is open. It saves the most recent coordinates in private app storage. Clearing the app data removes them.

Without permission, the widget uses saved coordinates. Without a saved location, both times show `--:--`. Tap the sun times to reopen settings. The location hint appears when the month name leaves enough room. The times follow the phone’s time zone and 12-hour or 24-hour clock.

For updates while traveling, grant location access and tap Location again. Open Permissions, then Location. If Android offers Allow all the time, select it. The widget then receives location fixes from other location clients. Travel updates depend on Android delivering a fix. Without background access, open the app to refresh the saved coordinates.

The widget schedules an inexact alarm for the next local midnight. Android can delay delivery during sleep. Date, time, time zone, locale, boot, and location events also refresh the widget. Granting calendar permission refreshes the agenda immediately. Android also requests a refresh every 30 minutes and can delay it during sleep.

## Calendar and layout

The JVM tests use the same pure Kotlin lunar table as the widget. The table encodes month lengths and leap months for lunar years 1900 through 2100. Its source is ICU 78.3’s Chinese calendar evaluated at noon in UTC+08. Outside the table, Android ICU supplies the conversion. On day one the widget shows the month name, including the leap-month prefix 闰. The test fixtures include 2026-02-17 (正月) and 2026-12-05 (十月廿七). [Hong Kong Observatory conversion table](https://www.hko.gov.hk/en/gts/time/calendar/pdf/files/2026e.pdf)

The offline solar calculation uses NOAA’s fractional-year equations and a 90.833° zenith. On December 5, 2026, the U.S. Naval Observatory gives 07:05 and 16:29 EST for New York. The tests allow three minutes for this approximation. Terrain and weather can affect observed times. If the sun does not rise or set that day, its time shows `--:--`. [NOAA equations](https://gml.noaa.gov/grad/solcalc/solareqns.PDF) · [U.S. Naval Observatory reference](https://aa.usno.navy.mil/api/rstt/oneday?date=2026-12-05&coords=40.7128%2C-74.0060&tz=-5)

The launcher determines how much space each cell occupies. The widget uses that space in density-independent pixels (dp) to choose a layout. Android 12 and later support a set of layouts for the sizes a launcher reports. Earlier versions use the portrait and landscape bounds.

The widget reserves a square as tall as the widget for the month. Below 170 dp tall, the agenda appears when the width exceeds the height by at least 109 dp. At 170 dp tall and above, it needs 154 dp of extra width. These taller splits use the Small layout, with more space for week rows and events as the height grows.

In Launcher3 portrait, four columns and two rows give 515.56×265.78 dp on the inner profile, enough for both panes. The same placement gives 303.24×291.81 dp on the cover profile and shows only the month. [Inner portrait 2×4 screenshot](docs/screenshots/inner-2x4-launcher-portrait.png)

On Android 12 and later, the app uses the launcher’s reported sizes. If the launcher supplies none, eight fallback sizes include a 230×100 dp split. Android 8–11 divides the available pane space 44:56. [Split layout design](docs/design/v3/DESIGN_2X4.md)

| Layout | When it applies | What changes |
|---|---|---|
| Tiny | Either dimension below 170 dp | Compact header, two-line location hint, and a highlight that fits today’s text |
| Micro | Tiny with less than 11.54 dp per week after reserving 34 dp | Shorter header and smaller margins leave more room for lunar dates |
| Small | Remaining sizes below 240 dp wide or 250 dp tall | One-line location hint and more room between dates |
| Medium | Remaining sizes below 310 dp wide or 320 dp tall | Larger header and date text, including the nominal 250×250 dp default |
| Large | At least 310×320 dp | Largest text and wider margins for 5×5 and larger placements |

At exactly 110×110 dp, a six-row month uses 4.56 dp lunar text. It measures about 12 pixels on the cover profile and 10 pixels on the inner profile. At that size, dense characters and dim adjacent-month dates are hard to read at a glance. Each lunar label stays on screen. Resizing outward makes it easier to read. Widget text uses dp so a larger system font setting cannot push a date off its row. [110 dp cover screenshot](docs/screenshots/cover-110dp.png) · [96 dp inner screenshot](docs/screenshots/inner-96dp.png)

The lunar palette increases contrast for weekdays, weekends, adjacent dates, and today. At 110 dp the five-row lunar size stays at 5.47 dp and the six-row size stays at 4.56 dp. [Cover before](docs/screenshots/lunar-before-cover-110dp.png) · [Cover after](docs/screenshots/lunar-after-cover-110dp-en.png) · [Inner before](docs/screenshots/lunar-before-inner-110dp.png) · [Inner after](docs/screenshots/lunar-after-inner-110dp-en.png)

The build evidence records JVM tests, lint, APK hashes, and emulator runs. The R2-01 note records the month tap on both Z Fold 8 screens. The latest visual tests used Android 15 emulators. Physical Fold and Android 8–11 launcher testing remain open. [Build evidence](docs/build_evidence.txt) · [R2-01 device report](docs/calendar_month_view.md)
