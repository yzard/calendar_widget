# Round 2: calendar_widget on-device verification (Samsung Z Fold 8)

Do ALL work yourself. Do not ask for confirmation. Report bugs only — NEVER change app source code. NEVER modify the Arch repo. NEVER push to GitHub.

## Critical reporting rule
Write your FULL detailed report yourself to:
  `/Users/zyin/dev/calendar_widget_verify_r2/REPORT.md`
as you go (append findings), and finish with a complete final section there.
Also keep a short last-message summary for the CLI `-o` file (that file may only get the last turn — so REPORT.md is the authoritative deliverable).

## Source sync (READ-ONLY)
- Arch: user `zyin`, host via nested SSH: `ssh nas 'ssh zyin@192.168.1.20 ...'`
- Path: `~/dev/calendar_widget`, branch `main`, commit `98f8a39` (full: `98f8a39958fdd6caee13e526fab1f7c1783c1fac`)
- Destination on Mac: `~/dev/calendar_widget` (replace previous copy)
- Exclude: `.work/`, `build/`, `.gradle/` — INCLUDING nested `app/build` (last round tar missed nested app/build; fix the exclude this time)
- Suggested:
  ```bash
  rm -rf ~/dev/calendar_widget
  ssh nas 'ssh zyin@192.168.1.20 "cd ~/dev && tar \
    --exclude=calendar_widget/.work \
    --exclude=calendar_widget/build \
    --exclude=calendar_widget/.gradle \
    --exclude=calendar_widget/app/build \
    --exclude=calendar_widget/**/build \
    --exclude=calendar_widget/**/.gradle \
    -cf - calendar_widget"' | tar -C ~/dev -xf -
  cd ~/dev/calendar_widget && git rev-parse HEAD   # must start with 98f8a39
  # Confirm no build/ dirs present
  find . -type d \( -name build -o -name .gradle -o -name .work \) | head
  ```

## Build
JDK 17 + Android SDK platform 35 / build-tools 35.0.0 should already be installed from round 1.
```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17
export ANDROID_HOME=$HOME/Library/Android/sdk
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
./gradlew testDebugUnitTest assembleDebug lintDebug
```
Expect **26** unit tests. Log to `~/dev/calendar_widget_verify_r2/build.log`.
Then:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
Only install/uninstall package `info.zhuoyin.calendarwidget`. Resizing/placing its widgets on the home screen is fine. Do not touch other apps/system settings except temporary language change for regression (then restore).

## Evidence dir
`~/dev/calendar_widget_verify_r2/`
Outer display ID (from last round): `4630947123231501204`
Inner display ID: `4630947004648141459`
Use: `adb exec-out screencap -p -d <id> > file.png`
Inner screen: `adb shell cmd device_state state 3` then capture; restore with `adb shell cmd device_state state reset` when done.

## New features this round
1. Widget can resize down to **2x2** (minResize 110dp); default placement 4x4.
2. When wide-and-short enough (e.g. 2x4 / 4x2) it **splits**: month calendar left, today's events right. Events from system CalendarContract; needs **READ_CALENDAR**.
   - OK to grant READ_CALENDAR to this package only; leave it granted after testing; note that in REPORT.md.
3. When events don't fit: `+N more`. Separate empty states: no permission / no calendars / no events today.

## Verify (outer AND inner)
1. **2x2**: layout complete, no truncation; can lunar small text still be read? Screenshots required.
2. **Split layout**: under One UI's real grid, do 2x4 and 4x2 actually split? Report exactly which sizes split on the real device, for outer and for inner. (On emulator, outer portrait 4x2 was nearly square and only showed month.)
3. **Today's events**:
   - FIRST capture no-permission empty state (before grant, or temporarily revoke, then re-grant).
   - After granting READ_CALENDAR, does it show Google Calendar events already synced on the phone?
   - In REPORT.md and any message: report ONLY how many events were shown and whether the count/set matches Google Calendar for today. **Do NOT include event titles or content anywhere.**
4. **Round-1 regression** (quick): 4x4 layout (DEC, sunrise/sunset, Su–Sa, weekend red, dim adj months, today highlight, lunar), sunrise/sunset sane, tap opens Google Calendar month view, first-day setting still works, language refresh still works. Restore language after.

## Privacy
NEVER write calendar event titles, descriptions, attendees, or other event content into REPORT.md, screenshots annotations, logs you create, or the -o summary. Event *count* and pass/fail matching is fine. Screenshots of the widget that incidentally show titles on-device are OK as image files, but do not transcribe titles into text.

## After testing
- Restore folded state (`device_state state reset`)
- Restore system language if changed
- Leave READ_CALENDAR granted
- Only this package's widgets may be added/resized on the home screen

## If human needed
Try adb first. If impossible, write exactly what the user must do in REPORT.md.

## REPORT.md must include
- Build / unit test count (expect 26) / lint results
- Pass/fail per check, outer and inner where relevant
- Exact which sizes split on real device (outer + inner)
- Event count match (no titles); empty-state result
- Regression results
- Absolute Mac screenshot paths (2x2 outer+inner, split examples, events, empty state, regressions as useful)
- Bugs with screenshot paths + exact repro steps (or "no confirmed bugs")
- Settings restored; note READ_CALENDAR left granted
