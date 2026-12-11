# Task: Build and verify calendar_widget on Samsung Z Fold 8

You are working on Zhuo Yin's MacBook Pro. Do ALL of this work yourself. Do not ask for confirmation. Report bugs only — do NOT change app source code.

## Goal
Copy the Android calendar widget project from the Arch Linux box, build a debug APK on this Mac, install it on the connected Samsung Z Fold 8, and verify the UI/behavior listed below. Save screenshots and write a final report.

## Source (READ-ONLY)
- Host: Arch Linux, hostname `archlinux`, user `zyin`, LAN `192.168.1.20`
- Path: `~/dev/calendar_widget`
- Branch: `main`
- Commit: `3f39f44` (confirm after copy)
- Stack: Kotlin + RemoteViews AppWidgetProvider
- Package: `info.zhuoyin.calendarwidget`
- minSdk 26, targetSdk 35, Gradle 8.11.1, AGP 8.9.2

### Copy to Mac
- Destination: `~/dev/calendar_widget`
- Exclude: `.work/` (~980 MB Gradle/SDK cache), `build/`, `.gradle/`
- Method: `rsync`/`scp`. If Mac cannot reach Arch directly, jump via NAS (`ssh nas` / ProxyJump). `git clone`/`bundle` also OK.
- NEVER modify the Arch repo.
- NEVER push to GitHub.
- After copy, confirm `git rev-parse HEAD` is `3f39f44`.

## Build environment on Mac
Needs:
- JDK 17
- Android SDK platform 35
- build-tools 35.0.0

Install via Homebrew / `sdkmanager` if missing. Set `ANDROID_HOME` (and write `local.properties`).

Then run from `~/dev/calendar_widget`:
```bash
printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
./gradlew testDebugUnitTest assembleDebug lintDebug
```

Install on the phone:
```bash
# If a differently signed build is already installed, uninstall first:
adb uninstall info.zhuoyin.calendarwidget   # only if needed
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

README has permission and add-widget instructions — follow them.

### Phone safety rules
- Connected device should show as Samsung Z Fold 8 / SM_F971U1 (check `adb devices -l`).
- ONLY install/uninstall package `info.zhuoyin.calendarwidget`.
- Do NOT touch other apps or system settings, EXCEPT temporarily changing system language for verification item 5, then restoring the original language.

## Verification on real Fold 8
Create output dir: `~/dev/calendar_widget_verify/`

Take screenshots with:
```bash
adb exec-out screencap -p > ~/dev/calendar_widget_verify/<name>.png
```

Need at least:
- Outer screen screenshot(s)
- Inner screen screenshot(s)

### Items to verify
1. **Layout on outer AND inner screen sizes**
   - DEC-style month label
   - Sunrise/sunset strip with icons
   - Su–Sa header
   - Weekends red
   - Prev/next month days dimmed
   - Today highlighted with red-pink rounded rect
   - Lunar small text under each date

2. **Sunrise/sunset with real GPS** (user is in China)
   - Times should be sane for the phone's real location
   - Cross-check against a reference for that location (e.g. web sunrise/sunset for the city)

3. **Tap widget → real Google Calendar month view**
   - Not a fallback; should open actual Google Calendar for the current month

4. **Settings: first-column day**
   - Switching to Monday / Sunday / Saturday as first column works

5. **System language change refresh**
   - Change system language, confirm widget refreshes
   - Restore original language after
   - Doze refresh if convenient:
     ```bash
     adb shell dumpsys deviceidle force-idle
     # observe / refresh
     adb shell dumpsys deviceidle unforce
     ```

If an item truly needs a human (unfold phone for inner screen, unlock, permission dialog), try `adb` / `adb input` / computer-use first. If impossible, report exactly what the user must do.

## Output
Write a final report to: `~/dev/calendar_widget_codex_result.md`

Include:
- Build / unit test / lint results (pass/fail + key numbers/errors)
- Pass/fail for each of the 5 verification items, with evidence
- Absolute paths of outer and inner screenshots on the Mac
- Bugs found (report only — do not fix code)
- Anything that still needs the user

Also keep a running log of commands and notable findings in that result file.

## Connectivity note (verified)
- `adb devices` shows Fold 8: RFGL80ME0WA / SM_F971U1 / product h8quew (connected via USB).
- Mac cannot reach `192.168.1.20` directly (timed out).
- NAS is reachable: `ssh nas` works (hostname `nas`).
- Nested hop works: `ssh nas 'ssh zyin@192.168.1.20 "cd ~/dev/calendar_widget && git rev-parse HEAD"'` → `3f39f44b595b0a2d843af487af6a3648b4fb821f`
- Suggested copy method:
  ```bash
  ssh nas 'ssh zyin@192.168.1.20 "cd ~/dev && tar --exclude=calendar_widget/.work --exclude=calendar_widget/build --exclude=calendar_widget/.gradle -cf - calendar_widget"' \
    | tar -C ~/dev -xf -
  ```
  Or equivalent rsync-over-ProxyCommand. Confirm HEAD is `3f39f44` after extract.
- ANDROID_HOME and JAVA_HOME are currently unset on this Mac; JDK not installed yet — install JDK 17 + Android SDK as needed.
