# Calendar Widget

Calendar Widget shows the current month, Chinese lunar dates, and local sunrise and sunset on an Android home screen. It supports Android 8.0 (API 26) and later. The app calculates both calendars and sun times offline.

![Android 15 launcher showing December 2026 with December 5 highlighted and New York sun times](docs/widget-emulator.png)

The image shows the installed widget on the Android 15 emulator with a simulated New York location. The [design reference](docs/design/preview.png) uses illustrative sun times.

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
3. Choose Sunday, Monday, or Saturday as the first day of the week. Sunday is the initial choice.
4. To show sunrise and sunset, tap **Use device location** and choose a permission level.
5. Tap **Save**. To resize the widget, touch and hold it and drag the launcher handles.

The add screen saves the week start for that widget. Launchers that support widget reconfiguration can reopen this screen. Opening Calendar Widget from the app drawer and tapping **Save** applies the choice to all widgets and sets the default for new ones.

Tap the calendar grid to open the current date in Google Calendar. If Google Calendar cannot handle the request, the widget tries other installed calendar apps. The receiving app controls its calendar view.

## Location and refresh

Approximate location is sufficient. Precise permission also permits GPS fixes. The app requests a fresh location while its settings screen is open. It saves the most recent coordinates in private app storage. Clearing the app data removes them.

Without permission, the widget uses saved coordinates. Without a saved location, both times show `--:--`. Tap **Set location** beside the sun icons to reopen settings. The times follow the phone’s time zone and 12-hour or 24-hour clock.

For updates while traveling, open **Open app permissions** and select **Location → Allow all the time** if Android offers it. The widget then receives location fixes from other location clients. Travel updates depend on Android delivering a fix. Without background access, open the app to refresh the saved coordinates.

The widget schedules an inexact alarm for the next local midnight. Android can delay delivery during sleep. Date, time, time zone, locale, boot, and location events also refresh the widget. The app needs neither internet access nor calendar access.

## Calendar and layout

The JVM tests use the same pure Kotlin lunar table as the widget. The table encodes month lengths and leap months for lunar years 1900 through 2100. Its source is ICU 78.3’s Chinese calendar evaluated at noon in UTC+08. Outside the table, Android ICU supplies the conversion. On day one the widget shows the month name, including the leap-month prefix 闰. The test fixtures include 2026-02-17 (正月) and 2026-12-05 (十月廿七). [Hong Kong Observatory conversion table](https://www.hko.gov.hk/en/gts/time/calendar/pdf/files/2026e.pdf)

The offline solar calculation uses NOAA’s fractional-year equations and a 90.833° zenith. On December 5, 2026, the U.S. Naval Observatory gives 07:05 and 16:29 EST for New York. The tests allow three minutes for this approximation. Terrain and weather can affect observed times. If the sun does not rise or set that day, its time shows `--:--`. [NOAA equations](https://gml.noaa.gov/grad/solcalc/solareqns.PDF) · [U.S. Naval Observatory reference](https://aa.usno.navy.mil/api/rstt/oneday?date=2026-12-05&coords=40.7128%2C-74.0060&tz=-5)

Android renders native text and vector icons in five or six rows. On Android 12 and later, the launcher selects a layout from its reported sizes. Earlier versions use portrait and landscape bounds. Rows shorter than 30 dp hide the lunar labels to keep the day numbers readable.

The [build evidence](docs/build_evidence.txt) records the JVM, lint, APK, and emulator results. Physical Samsung Fold screens, Google Calendar itself, and Android 8–11 launchers still need device testing.
