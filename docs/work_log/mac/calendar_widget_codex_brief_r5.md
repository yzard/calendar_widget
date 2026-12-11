# Round 5: calendar_widget sync + build + on-device verification (Z Fold 8)

Do ALL work yourself. No confirmation questions. NEVER change app source. NEVER modify Arch. NEVER push to GitHub. NEVER record calendar event titles (counts only). Only touch package info.zhuoyin.calendarwidget (plus temporary system language/permission UI as described). Do NOT move/check the eBay/Amazon home-screen folder.
Authoritative report: `/Users/zyin/dev/calendar_widget_verify_r5/REPORT.md` (write incrementally). Evidence in same dir. CLI `-o` = short summary only.

## Screen awake / avoid PIN lock (mandatory)
Originals already recorded in /Users/zyin/dev/calendar_widget_verify_r5/orig-awake.txt (ORIG_STAY_ON=2, ORIG_TIMEOUT=30000). Re-read and log them at start.
Then: `adb shell svc power stayon true`, `adb shell settings put system screen_off_timeout 1800000` (long timeout), `adb shell input keyevent KEYCODE_WAKEUP` as needed. Keep sessions SHORT and efficient so the phone does not hit the PIN lock (device lock-timeout is outside your control).
If the PIN lock / keyguard / Bouncer appears: STOP, write exactly what the user must do (enter PIN, leave launcher visible) in REPORT.md, restore awake settings. NEVER enter or bypass a PIN.
At the END restore: `svc power stayon false`, then stay_on_while_plugged_in=2 and screen_off_timeout=30000; verify readback.

## Step 1 — sync (read-only)
Arch via `ssh nas 'ssh zyin@192.168.1.20 "..."'`. Path `~/dev/calendar_widget`, local main full hash `9157d94abd0d6fb10edb04947dddcc444e681a8c` (short 9157d94, parent 3bae80b). Move existing Mac `~/dev/calendar_widget` to evidence as `previous_mac_copy_r4` (no destructive rm). Exclude dirs named `build`, `.gradle`, `.work` at ANY depth. Confirm full HEAD; `find` shows none before build.

## Step 2 — build
```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17 ANDROID_HOME=$HOME/Library/Android/sdk
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
cd ~/dev/calendar_widget && printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
./gradlew testDebugUnitTest assembleDebug lintDebug 2>&1 | tee ~/dev/calendar_widget_verify_r5/build.log
```
Expect **43** unit tests. Record tests/lint/build.

## Step 3 — install
`adb install -r ~/dev/calendar_widget/app/build/outputs/apk/debug/app-debug.apk`. Same Mac signature; NEVER uninstall. Log install.log.

## Step 4 — pre-test state (save text files; restore target)
Fold state; system locale; permissions for this package (location fine+coarse incl. **SELECTED_LOCATION_ACCURACY on ACCESS_FINE_LOCATION**, READ_CALENDAR); widget ID 44 (2×2) spans/position and its SharedPreferences (expected: Chinese, Sunday first, sunrise shown, lunar shown) — copy prefs XML via `run-as info.zhuoyin.calendarwidget` to pre-settings.xml.

## Displays
Outer `4630947123231501204`, inner `4630947004648141459`. `adb exec-out screencap -p -d <id> > file.png`.
Inner: `adb shell cmd device_state state 3` (+ wake). Restore with `adb shell cmd device_state state reset` → CLOSED(0).
Confirm spans via `dumpsys appwidget` (semAppWidgetColumnSpan/RowSpan). Placing/resizing/removing THIS package's widgets via the launcher is fine.
Calendar screenshots: crop/mask so no event titles are saved.

## Step 5 — verify (outer AND inner)
1. **R4-01 shared language refresh.** Place two widgets (original 44 + a temporary widget; both visible on the same home page if possible, otherwise page between). Change Language from ONE widget's Settings; BOTH widgets must switch immediately WITHOUT a display switch (no fold/unfold, no restart, no manual refresh). Test zh→en and en→zh, once on the OUTER screen and once on the INNER screen. Capture before/after screenshots showing both widgets (month label 十二月 vs DECEMBER, weekdays) right after the change (wait ≤3s only). PASS/FAIL per screen & direction.
2. **Per-widget options remain independent.** Change first-day, sunrise toggle, hide-lunar on widget A only; widget B must be unaffected (and vice versa for at least one). Screenshots + prefs evidence. (Language shared; these three per-widget.)
3. **Quick regression**: 2×2 and 4×4 NOT split; 4×2 split with NO date header on the right (centered empty state OK); Settings auto-saves, no Save button; tap opens Google Calendar on today's date 2026-12-05 (last-used view reuse NOT a bug). Counts only.
GPS and physical unfold are not pass criteria.

## Step 6 — restore
Only original 2×2 widget 44 remains (remove temporary widgets); widget prefs: Chinese, Sunday first, sunrise shown, lunar shown (verify against pre-settings.xml); fold CLOSED(0); system locale zh-Hans-CN; stay_on=2 and timeout=30000; location permission stays precise (SELECTED_LOCATION_ACCURACY on FINE). Don't touch eBay/Amazon folder.

## REPORT.md must include
Full HEAD; build/tests(43)/lint; install; pre-test state; per-item PASS/FAIL per screen; bugs with absolute screenshot paths + exact repro; coverage gaps; restore confirmation; key screenshot absolute paths with clear names (e.g. outer-r401-zh2en-before/after.png, inner-r401-en2zh-after.png, outer-per-widget-options.png ...).
