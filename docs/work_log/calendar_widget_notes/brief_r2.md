# Follow-up after real Samsung Z Fold 8 testing of commit 98f8a39

Work ONLY in ~/dev/calendar_widget. Do not touch ~/dev/momento. Commit to local main, do not push.
Do not change the size-selection / split rules (2x2, 2x4, 4x4 month-only; 4x2 splits — confirmed on real One UI).

Environment:
  export JAVA_HOME=$HOME/Android/jdk-17
  export ANDROID_HOME=$HOME/Android/Sdk
  export ANDROID_USER_HOME=$PWD/.work/android
  export GRADLE_USER_HOME=$PWD/.work/gradle

## R2-01 (must address): tapping the month calendar does not force Google Calendar Month view

Repro on real Z Fold 8, cover and inner, 4x2 widget:
  Tap left month pane → Calendar opens → user switches top bar to Day → Back to home → tap left month pane again.
  Expected: current month's Month view.
  Actual: Day view (correct app and date).

Current code: OpenCalendarActivity sends ACTION_VIEW + content://com.android.calendar/time/<millis> (optionally package-restricted to com.google.android.calendar). It does not specify a view mode.

Original user request: tapping the widget should open the current month in Google Calendar.

Research whether Google Calendar has a reliable PUBLIC, STABLE way to open Month view (documented or widely used public intent extras, deep links, VIEW modes, package-specific extras). Use only public, stable APIs. Do NOT use accessibility services, simulated taps, or changing the other app's settings.

If a reliable public method exists, implement it:
  - Month pane / month-only widget opens Month view for the current month
  - Tapping an agenda item can still open that event
  - Add tests if possible
  - Document the intent in the README

If there is no stable public method, do NOT hack it. Write a short evidence note (docs/calendar_month_view.md): paths/links consulted, what was tried (including any extras that are undocumented or known-unreliable), why it is unreliable, and options the user can choose from (e.g. live with last-used view; open Calendar's month by a documented method if one is found later; etc.). Still complete the two improvements below and commit those.

## Improvement 1: localize empty states

When the system language is Chinese, agenda empty states are still English (See today's events / Calendar access is off / Allow access).

Localize agenda empty states, +N more, and similar user-facing agenda/settings copy (permission rationale, "All day", "(No title)", "No events today", "No calendars", "Sync a Google account...", "Calendar unavailable", settings week-start labels, location rationale, Save, etc.) with Android string resources:
  - default values/ in English
  - values-zh or values-zh-rCN (and values-zh-rTW if you want traditional; at least Simplified Chinese for values-zh)

Keep the month abbreviation (DEC) and weekday headers (Su Mo Tu We Th Fr Sa) in English, matching the reference screenshot. Do not localize those.

## Improvement 2: 2x2 lunar readability

On the real device the 2x2 lunar text is identifiable but small and low-contrast.
Follow the visual spec in docs/design/v4/ (written by the designer) if present: slightly increase lunar text brightness and/or size without clipping, overflowing, or breaking the compact 2x2 layout (including dimmed adjacent-month dates).

Current colors:
  cw_lunar #8E8E93, cw_lunar_weekend #B8524C, cw_dim #4A4A4E, cw_dim_lunar #343437, cw_today_lunar #D9FFFFFF

Capture BEFORE screenshots first (copy or recapture current 2x2), then AFTER, at 2x2 on calendar_cover and calendar_inner AVDs, plus exact 110dp if the measurement host approach still exists. Save under docs/screenshots/ with clear names (e.g. cover-2x2-lunar-after.png, cover-110dp-after.png, or a before/ subfolder). Do not delete useful existing shots without keeping a before copy.

Do not change size-selection rules.

## Build / commit
- ./gradlew testDebugUnitTest assembleDebug lintDebug must pass. Existing tests must still pass.
- Update README if intents or strings changed.
- Commit to local main (one or more clear commits). Working tree clean.
- Stop emulators, qemu, adb, Gradle daemons. No leftover processes.
- Append/update docs/build_evidence.txt with test counts, lint, APK sha256, screenshot paths, and the R2-01 conclusion.
