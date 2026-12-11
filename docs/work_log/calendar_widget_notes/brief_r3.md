# Round 3 Settings fixes (88e115a follow-up)

Work ONLY in ~/dev/calendar_widget. Do not touch ~/dev/momento. Do not change signing config. Commit local main, do not push.

## R3-01 Location button must request location permission more directly

In SettingsActivity, findViewById(R.id.location_button) currently calls openPermissions(), which starts Settings.ACTION_APPLICATION_DETAILS_SETTINGS (generic App info / InstalledAppDetails). The user still has to tap Permissions. This reproduces on Z Fold 8 inner and outer screens, EN and ZH.

Expected: go as directly as possible to this app's (info.zhuoyin.calendarwidget) location permission.

Android has no generally public, stable intent that opens one specific app's per-permission page. Use only public APIs. No accessibility, no simulated taps, no changing another app's settings.

Preferred approach:
- If ACCESS_COARSE_LOCATION is not granted AND can still be asked (first ask, or shouldShowRequestPermissionRationale is true): request it through the runtime permission dialog directly from the Location button. The app already uses ACCESS_COARSE_LOCATION (see WidgetLocation / manifest). Mirror the existing requestCalendar() pattern (including a denied-flag so a later tap after permanent denial opens app details).
- If it is permanently denied, OR already granted and the user wants to change it: fall back to the best public option (ACTION_APPLICATION_DETAILS_SETTINGS is acceptable) and document this.
- Optionally research whether a documented, public intent exists that lands on the location permission page on Samsung / Android 14+ (e.g. a documented PermissionController intent). If and only if it is public and documented, you may try it with a safe fallback to app details. Do not use hidden/private extras that can break.

State clearly in docs/build_evidence.txt (and README if useful) which behavior happens in each case:
  1) not granted, can still ask → runtime dialog
  2) permanently denied → app details (and any better public intent if used)
  3) already granted (user wants to change/revoke) → app details
Same behavior in English and Chinese.

## R3-02 Hide sunrise and sunset toggle next to Location

Current layout (settings.xml, sun card):
  Row 1: title "Sunrise and sunset" left, Location button right; then description (location_status / background_hint) below
  Hairline
  Row 2: title "Hide sunrise and sunset" left, Switch right

The user wants the hide toggle right next to the Location permission control. Example: same row, or the toggle directly adjacent to the button, with the description below. Keep title-left / controls-right. Must fit both EN and ZH on the Fold outer/cover width (~360–400 dp content, 16 dp page padding, 16 dp card padding) without clipping.

Follow the visual spec in docs/design/v7/ if present.

Do not change size-selection rules, signing, or unrelated widget typography.

## Build / evidence
Env:
  export JAVA_HOME=$HOME/Android/jdk-17
  export ANDROID_HOME=$HOME/Android/Sdk
  export ANDROID_USER_HOME=$PWD/.work/android
  export GRADLE_USER_HOME=$PWD/.work/gradle
./gradlew testDebugUnitTest assembleDebug lintDebug must pass.
Emulator screenshots of the settings page in EN and ZH (sun card showing title, hide toggle next to Location, description below), and of the permission flow if practical (runtime dialog when not granted; app-details fallback when already granted or denied). Save under docs/screenshots/ with clear names. Update docs/build_evidence.txt and README if the Location button behavior changed. Commit on local main, do not push. Stop emulators/gradle. No leftover processes.
