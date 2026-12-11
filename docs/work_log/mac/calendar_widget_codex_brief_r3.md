# Round 3: calendar_widget build + on-device verification (Samsung Z Fold 8)

Do ALL work yourself, no confirmation questions. NEVER change app source code (report bugs only). NEVER modify the Arch repo. NEVER push to GitHub. NEVER record calendar event titles/content anywhere in text (counts only).
Write your full report yourself, incrementally, to `/Users/zyin/dev/calendar_widget_verify_r3/REPORT.md` (authoritative). Evidence dir: `/Users/zyin/dev/calendar_widget_verify_r3/`.

## Step 1: sync (read-only)
Arch `zyin@192.168.1.20` via NAS: `ssh nas 'ssh zyin@192.168.1.20 "..."'`. Path `~/dev/calendar_widget`, local `main` at commit `88e115afa687f08e5495ed2cb5955bdfd683c85e` (short 88e115a). Replace Mac copy `~/dev/calendar_widget` (move the old one into the evidence dir as `previous_mac_copy_r2`, don't rm -rf). Exclude directories named `build`, `.gradle`, `.work` at ANY depth (tar `--exclude=build --exclude=.gradle --exclude=.work`), confirm with `find`. Confirm `git rev-parse HEAD` equals the full hash above.

## Step 2: build
```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17 ANDROID_HOME=$HOME/Library/Android/sdk
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
cd ~/dev/calendar_widget && printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
./gradlew testDebugUnitTest assembleDebug lintDebug 2>&1 | tee ~/dev/calendar_widget_verify_r3/build.log
```
Expect **33** unit tests passing (count from build/test-results XML). Record test count, lint result, build result in REPORT.md.

## Device availability
At the start, `adb devices -l` showed NO device (phone not attached to the Mac). After the build, poll `adb devices -l` every 20s for up to 10 minutes. If no device appears, write REPORT.md with the build results and a clear line "DEVICE NOT CONNECTED – on-device verification not run", and stop. If the device (SM_F971U1, serial RFGL80ME0WA) appears, continue with steps 3–5 below.

## Step 3: install
`adb install -r app/build/outputs/apk/debug/app-debug.apk`. Mac debug signing differs: if it fails (signature mismatch/old version), `adb uninstall info.zhuoyin.calendarwidget` first, then install. Only this package may be installed/uninstalled. Do not touch other apps. READ_CALENDAR may be granted to this app only (leave granted; note it). Record the original state first: system locale (expect zh-Hans-CN), fold state, the app's existing settings if any.

## Step 4: verify, on BOTH outer screen and inner screen
Outer display id `4630947123231501204`, inner `4630947004648141459`: `adb exec-out screencap -p -d <id> > file.png`. Inner screen = `adb shell cmd device_state state 3` (wake + dismiss keyguard: `adb shell input keyevent KEYCODE_WAKEUP; adb shell wm dismiss-keyguard`), restore with `adb shell cmd device_state state reset` (must end CLOSED/0). Widget sizes: use One UI's resize handles; confirm column×row with `dumpsys appwidget` / semAppWidgetColumnSpan/RowSpan or widget options. Resizing/placing this app's widget is fine.

Items:
1. **Settings layout** (open the app's Settings activity): every row has title on the left and control on the right, no wrapping. Language dropdown (English/中文) is the WIDGET's own language independent of system language; switching it changes Settings text AND widget copy (empty state, "+N more", permission prompt). First day of week is a dropdown on the same row. Sunrise/sunset row: the right-side button opens this app's system location-permission page; an adjacent toggle hides sunrise/sunset. Today's events row: "Allow access" button on the same row at the right; the widget's no-permission empty-state button is on one line.
2. **Hide sunrise/sunset**: top-right shows nothing; month label takes the whole line; no blank gap.
3. **Hide lunar**: Gregorian only; digits larger.
4. **Text**: English month "DECEMBER" (full, uppercase), weekdays SUN MON TUE WED THU FRI SAT; Chinese month "十二月", weekdays 日 一 二 三 四 五 六. First column still follows First day of week (test Sunday, Monday, Saturday, then restore Sunday).
5. **Sunrise/sunset header**: on roomy sizes (e.g. 4x4) on the same line right-aligned, icon/font larger than before. At 2x2 with English 12-hour + DECEMBER it may shrink then fall back to two lines; month and times must not be truncated. Produce a table, per size (2x2, 2x4, 4x2, 4x4) × screen (outer, inner) × language (English, 中文 where feasible): ONE LINE vs TWO LINES (and note any truncation).
6. **2x2 lunar**: contrast raised only, no size change. Assess readability and clipping.
7. **Regression**: 2x2 complete; 4x2 splits; 4x4 does not split; tapping the widget opens Google Calendar at the correct date (only confirm the right app and today's date; reuse of the last-used view (Day/Month) is a KNOWN pending decision: do NOT report it as a bug). Also check no-permission empty state (revoke READ_CALENDAR temporarily via `adb shell pm revoke info.zhuoyin.calendarwidget android.permission.READ_CALENDAR` then re-grant) and today's event COUNT vs Google Calendar (count only).
Satellite GPS and real physical unfold are NOT pass criteria.

## Step 5: restore
Fold state CLOSED(0); system locale zh-Hans-CN; first day Sunday; widget language back to what it was initially (note it); lunar/sunrise toggles back to original; leave READ_CALENDAR granted; only this package changed.

## REPORT.md contents
Commit (full hash), build/test (count)/lint results, per-item PASS/FAIL (outer and inner), the one-line/two-line table, new bugs with screenshot absolute paths + exact repro steps, coverage gaps, key screenshot absolute paths, settings restored. Write the last CLI message as a brief summary pointing to REPORT.md.
