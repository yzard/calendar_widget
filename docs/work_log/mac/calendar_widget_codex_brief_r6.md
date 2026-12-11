# Round 6: calendar_widget sync + build + on-device layout verification (Z Fold 8)

Do ALL work yourself. No confirmation questions. NEVER change app source. NEVER modify Arch. NEVER push to GitHub. NEVER record calendar event titles (counts only). Only touch package info.zhuoyin.calendarwidget. Do NOT move/check the eBay/Amazon home-screen folder. Do NOT change the system date/time.
Authoritative report: `/Users/zyin/dev/calendar_widget_verify_r6/REPORT.md` (write incrementally). Evidence in same dir. CLI `-o` = short summary only.

## Screen awake / avoid PIN lock (mandatory)
Originals recorded in /Users/zyin/dev/calendar_widget_verify_r6/orig-awake.txt (expect ORIG_STAY_ON=2, ORIG_TIMEOUT=30000); re-read and log. Then `adb shell svc power stayon true`, `adb shell settings put system screen_off_timeout 1800000`, KEYCODE_WAKEUP as needed. Keep sessions SHORT. If adb sees no device: stop and report. If a PIN lock/keyguard/Bouncer appears: STOP, write exactly what the user must do (enter PIN themselves, leave launcher visible) — NEVER enter or bypass a PIN.
At the END restore `svc power stayon false`, stay_on_while_plugged_in=2, screen_off_timeout=30000; verify readback.

## Step 1 — sync (read-only)
Arch via `ssh nas 'ssh zyin@192.168.1.20 "..."'`. Path `~/dev/calendar_widget`, local main full hash `22be1e25a1a3def54f7b88f5649e4d0fdc6d939e` (parent 9157d94). Move existing Mac `~/dev/calendar_widget` to evidence as `previous_mac_copy_r5` (no destructive rm). Exclude dirs named `build`, `.gradle`, `.work` at ANY depth. Confirm full HEAD; `find` shows none before build.

## Step 2 — build
```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17 ANDROID_HOME=$HOME/Library/Android/sdk
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
cd ~/dev/calendar_widget && printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
./gradlew testDebugUnitTest assembleDebug lintDebug 2>&1 | tee ~/dev/calendar_widget_verify_r6/build.log
```
Expect **46** unit tests. Record tests/lint/build.

## Step 3 — install
`adb install -r ~/dev/calendar_widget/app/build/outputs/apk/debug/app-debug.apk`; never uninstall. Log install.log.

## Step 4 — pre-test state (save files; restore target)
Fold; system locale; device date (read only: `adb shell date`); permissions for this package (location fine+coarse with **SELECTED_LOCATION_ACCURACY on ACCESS_FINE_LOCATION**, READ_CALENDAR); widget 44 spans/position and its SharedPreferences XML via `run-as` -> pre-settings.xml (expect Chinese, Sunday first, sunrise shown, lunar shown). Also take outer + inner home screenshots of the original widget 44 BEFORE changes.

## Displays
Outer `4630947123231501204`, inner `4630947004648141459`. `adb exec-out screencap -p -d <id> > file.png`.
Inner: `adb shell cmd device_state state 3` (+ wake). Restore with `adb shell cmd device_state state reset` -> CLOSED(0).
Confirm spans via `dumpsys appwidget` (semAppWidgetColumnSpan/RowSpan). Placing/resizing/removing THIS package's widgets via the launcher is fine. Zoomed crops (PIL) of the widget are encouraged for close inspection; crop/mask so no calendar event titles are saved.
Round 5 reference screenshots (previous build, same device): /Users/zyin/dev/calendar_widget_verify_r5/ (e.g. outer-restored.png for 2x2 zh outer, inner-4x2.png, outer-4x2.png, inner-4x4.png, outer-temp-4x4.png). Use them for "larger than last round" comparison (measure text/cell heights in pixels or by crops).

## Step 5 — verify (outer AND inner)
1. **Color consistency**: for each day the lunar text and Gregorian number share a color: weekdays white; weekends both red; previous/next-month days both dim gray; today's highlighted cell both white. Check 2x2, 4x2, 4x4 crops.
2. **Tighter grid + larger text**: tighter month-grid spacing; ALL text (month label, sunrise/sunset, weekday header, dates, lunar) clearly LARGER than round 5. Compare with r5 shots (state relative size evidence). Look hard for truncation, overlap, or overflow outside the card, especially at 2x2 and in 6-row months. December 2026 with Sunday-first is 5 rows; if the current month is not 6 rows, say so and check 6-row layout any way you can WITHOUT changing the system date (e.g. first-day setting Saturday/Monday may produce a 6-row grid for Dec 2026? verify; if impossible, record as coverage gap). Test first-day variants only on a temporary widget or restore after.
3. **4x2 split**: right-side event text size matches the left date numbers, including the empty state; no truncation. Today has 0 events -> empty state only (counts only; do not add events).
4. **Hide lunar**: larger digits, no clipping (2x2 and larger).
5. **Quick regression**: 2x2/4x4 not split; 4x2 split; language switch from one of two widgets refreshes BOTH widgets without display switch (zh->en->zh); tap opens Google Calendar on today's date (intent URI + date; view reuse is not a bug).
REQUIRED screenshots: Chinese 2x2 and Chinese 4x2 split on BOTH outer and inner: name them outer-2x2-zh.png, inner-2x2-zh.png, outer-4x2-zh.png, inner-4x2-zh.png (and add zoomed crops *-crop.png).
GPS and physical unfold are not pass criteria.

## Step 6 — restore
Only original 2x2 widget 44 remains (remove temporary widgets); widget prefs Chinese, Sunday first, sunrise shown, lunar shown (compare to pre-settings.xml); fold CLOSED(0); locale zh-Hans-CN; permissions incl. location accuracy on FINE; stay_on=2, timeout=30000.

## REPORT.md must include
Full HEAD; build/tests(46)/lint; install; pre-test state; per-item PASS/FAIL per screen with measured evidence for "larger"; bugs with absolute screenshot paths + exact repro; coverage gaps (6-row month etc.); restore confirmation; key screenshot absolute paths.
