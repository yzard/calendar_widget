# Calendar Widget

Calendar Widget shows the current month, Chinese lunar dates, and local sunrise and sunset on an Android home screen. It supports Android 8.0 (API 26) and later. The app calculates lunar dates and sun times offline. A wide, short widget also shows today’s events from the device calendar.

The widget starts at 4×4 home-screen cells. It can shrink to 2×2 or grow in either direction. Each size shows the full month name, weekday headings, red weekends, and today’s highlight. You can hide sun times and lunar dates independently.

Sunrise and sunset share a right-aligned row when both times fit beside the longest month name in the widget language. The header uses larger times and icons where space allows. At narrow widths it tightens the gaps, then stacks the times if needed. Hiding sun times gives the month the full header. [4×4 row](docs/screenshots/sunrow-cover-4x4.png) · [4×2 row](docs/screenshots/sunrow-inner-4x2.png) · [2×2 stacked](docs/screenshots/sunrow-cover-2x2-stacked.png) · [2×2 row](docs/screenshots/sunrow-inner-2x2-row.png)

| Android 15 profile | 2×2 month | 2×4 split at the design size | 2×4 split in Launcher3 landscape | 4×4 month |
|---|---|---|---|---|
| Cover, 420 dpi | [Cover 2×2](docs/screenshots/lunar-after-cover-2x2-en.png) | [236×112 dp](docs/screenshots/cover-2x4.png) | [Cover 2×4](docs/screenshots/cover-2x4-launcher.png) | [Cover 4×4](docs/screenshots/cover-4x4.png) |
| Inner, 360 dpi | [Inner 2×2](docs/screenshots/lunar-after-inner-2x2-en.png) | [330×140 dp](docs/screenshots/inner-2x4.png) | [Inner 2×4](docs/screenshots/inner-2x4-launcher.png) | [Inner 4×4](docs/screenshots/inner-4x4.png) |

The captures show December 5, 2026 on two emulators with a simulated New York location. Launcher3 supplied the home-screen placements. A separate Android widget host supplied the exact design sizes. This table shows earlier designs.

## Project layout

| Path | Contents |
|---|---|
| `src/android/` | Gradle project, wrapper files, and the `:app` module |
| `src/android/app/` | Android manifest, Kotlin code in `java/`, and resources in `res/` |
| `src/shared/java/` | Kotlin calendar, language, solar time, and agenda logic |
| `tests/android/app/java/` | Android unit tests, including Robolectric tests |
| `tests/shared/java/` | Unit tests for the shared logic |
| `docker/` | Android build definition and file selection rules |
| `docs/` | Design notes, screenshots, and [historical records](docs/work_log/README.md) |
| `work/` | Local scripts, keys, and caches that Git ignores |
| `build/android/` | Temporary Gradle output inside the build container |
| `dist/android/` | APKs, lint reports, and unit test results |

## Build and install

Run the commands from the repository root with Docker BuildKit and a Linux AMD64 builder.
Docker supplies JDK 17, Android SDK 35, and Build Tools 35.0.0.
The wrapper uses Gradle 8.11.1 with Android Gradle Plugin 8.9.2 and Kotlin 2.1.20.
For Android Studio, open `src/android/`. Keep the local SDK path in `src/android/local.properties`.
Docker excludes that file.

Keep the existing `work/android/debug.keystore` for updates to an installed debug build.
A new key cannot sign an update for an app that uses another key.
For a new installation without a key, create one once.

```sh
mkdir -p work/android
if [ ! -e work/android/debug.keystore ]; then
  docker run --rm --user "$(id -u):$(id -g)" \
    -v "$PWD/work/android:/keys" --entrypoint keytool \
    eclipse-temurin:17-jdk-jammy@sha256:8fa8154a51eb54bcc7d2579576ed1003beeb81e1efd6b9b2e2bee92d3e42ece3 \
    -genkeypair -keystore /keys/debug.keystore -alias androiddebugkey \
    -storepass android -keypass android -keyalg RSA -keysize 2048 \
    -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
fi
```

Build both APKs and run the unit tests and lint for both variants.
The local shortcut `./work/build_android.sh` runs this build on the development machine.
A fresh clone uses the Docker command directly.

```sh
key=work/android/debug.keystore
docker build --builder default --platform linux/amd64 -f docker/Dockerfile \
    --secret "id=debug_key,src=$key" \
    --build-arg "SIGNING_FINGERPRINT=$(shasum -a 256 "$key" | cut -d' ' -f1)" \
    --output type=local,dest=dist/android .
```

Docker mounts the key only for the build step. The fingerprint tells Docker when the key changes.
Docker exports `app-debug.apk` and `app-release-unsigned.apk` to `dist/android/`.
Sign the release APK before installation.
See `dist/android/reports/` for HTML reports and `dist/android/test-results/` for test results in XML.

For a USB debug installation, enable USB debugging and accept the prompt on the phone.
With Android platform tools on your path, run the following command.

```sh
adb install -r dist/android/app-debug.apk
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

The split shows today’s date in the month grid. Event titles follow the size of the day numbers. Times and the overflow count use smaller type. Long titles wrap, and the list shows only complete rows. The empty message uses the full height of the pane. [Events](docs/screenshots/r5-split-en-events.png) · [No events](docs/screenshots/r5-split-en-empty.png) · [Calendar access off](docs/screenshots/split-r3-denied-after.png) · [No calendars](docs/screenshots/split-r3-no-calendars-after.png)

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
| Micro | Tiny with less than 12.5 dp per week after reserving 32 dp | Shorter header and smaller margins leave more room for lunar dates |
| Small | Remaining sizes below 240 dp wide or 250 dp tall | One-line location hint and more room between dates |
| Medium | Remaining sizes below 310 dp wide or 320 dp tall | Larger header and date text, including the nominal 250×250 dp default |
| Large | At least 310×320 dp | Largest text and wider margins for 5×5 and larger placements |

Lunar dates use the same color as their day numbers. Weekdays are white, weekends are red, and adjacent dates are dim. Both labels are white on today’s pink highlight. [2×2 before](docs/screenshots/r5-2x2-zh-before.png) · [2×2 after](docs/screenshots/r5-2x2-zh-after.png) · [4×4](docs/screenshots/r5-4x4-en.png)

At 110×110 dp, five weeks allow 8.49 dp day numbers and 5.94 dp lunar text. Six weeks use 7.05 dp and 4.93 dp. At 96×96 dp, a six-week month keeps the full month name and all 42 lunar labels. Hiding lunar dates gives the day numbers more space. [Six-week September](docs/screenshots/r5-2x2-en-six-row-96dp.png) · [Hidden lunar dates](docs/screenshots/r5-2x2-en-hidden-lunar.png) · [Size and spacing tables](docs/design/v8/DESIGN_TIGHT.md)

The build evidence records JVM tests, lint, APK hashes, and emulator runs. The R2-01 note records the month tap on both Z Fold 8 screens. The latest visual tests used Android 15 emulators. Physical Fold and Android 8–11 launcher testing remain open. [Build evidence](docs/build_evidence.txt) · [R2-01 device report](docs/calendar_month_view.md)
