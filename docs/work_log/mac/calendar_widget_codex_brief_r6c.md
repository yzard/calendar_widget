# Round 6 CONTINUATION (r6c) — leftovers only after user unlocked

The user has unlocked the Z Fold 8. Finish ONLY the leftover checks from round 6. Do NOT redo completed layout screenshots or measurements already in /Users/zyin/dev/calendar_widget_verify_r6/ (outer/inner 2x2, 4x2, 4x4 color/size/split shots, outer language shots, outer hide-lunar, inner 4x4 hide-lunar, 6-row first-day experiments). Do NOT re-sync, rebuild, or reinstall. Installed HEAD is 22be1e25a1a3def54f7b88f5649e4d0fdc6d939e (46 tests, lint OK).

Append a new dated section to /Users/zyin/dev/calendar_widget_verify_r6/REPORT.md (keep all earlier sections). Also write a short last-message summary via the -o file.

Current verified state just before this brief (2026-12-06 ~09:37 CST on the phone; America/New_York is 2026-12-05 evening):
- adb device RFGL80ME0WA SM_F971U1 present
- isKeyguardShowing=false, launcher focused, fold CLOSED(0)
- locale zh-Hans-CN
- stay_on_while_plugged_in=2, screen_off_timeout=30000 (originals already recorded in orig-awake.txt)
- Widgets: 44 = 2x2 on the original home page; 48 = temporary 4x4 on the last launcher page
- widget.xml: widgetLanguage=zh, week.44=SUNDAY, hideSun.44=false, hideLunar.44=false, week.48=MONDAY, hideLunar.48=false, defaultWeek=MONDAY (do not restore widget 44 to Monday; final target is Sunday)
- Permissions: READ_CALENDAR, FINE, COARSE granted; ACCESS_FINE_LOCATION has SELECTED_LOCATION_ACCURACY; leave this on FINE
- Phone date is 2026-12-06 (do not change it)
- Display: outer cover displayId=0 1248x1972; inner 2448x1848 (displayId typically 1 when closed / becomes active after state 3)

## Hard rules
- No source edits, no Arch writes, no GitHub push, no uninstall of the app, no system date/time change.
- Only touch package info.zhuoyin.calendarwidget. Do not move or open the eBay/Amazon home-screen folder.
- Event counts only; NEVER record or save calendar event titles. Calendar screenshots must be cropped to header/navigation chrome only (date, month, year, tabs). If a dump includes event titles, redact them in saved files.
- NEVER enter, type, dismiss, or bypass a PIN or lock screen.

## Awake
Re-read orig-awake.txt (ORIG_STAY_ON=2, ORIG_TIMEOUT=30000). Apply `svc power stayon true`, `settings put system screen_off_timeout 1800000`, KEYCODE_WAKEUP as needed, short sessions. At the end restore `svc power stayon false`, stay_on=2, timeout=30000 and read them back into the report.

## Keyguard
After any fold-state change (`cmd device_state state 3` or `reset`), send KEYCODE_WAKEUP, wait ~4s, re-check `dumpsys window | grep -E "mCurrentFocus|isKeyguardShowing"` and take a screenshot. Do not stop on a single transient showing=true. STOP and report only if a real lock screen / PIN bouncer is visibly present, or isKeyguardShowing stays true after ~15s of wake+recheck retries. Never type into a PIN screen. Minimize fold transitions: do ALL inner work first (one switch to state 3), then reset once for outer calendar tap + restore.

## Work order (strict)

### A. Inner screen — language refresh (MUST be done while widget 48 still exists)
1. `cmd device_state state 3`, wake, wait, confirm launcher visible and keyguard false.
2. From ONE widget's Settings (44 or 48), switch language zh → en, then immediately screenshot BOTH widgets (44 and 48 may be on different launcher pages — page between them; do not change fold state). Both must switch immediately to English (e.g. DECEMBER).
3. Switch language back en → zh from one widget; screenshot BOTH again. Both must show 十二月 (or equivalent Chinese).
4. Save: inner-lang-en-44.png, inner-lang-en-48.png, inner-lang-zh-44.png, inner-lang-zh-48.png (plus crops if useful). Leave language at zh.

### B. Inner 2x2 hide lunar (widget 44 only)
1. In widget 44 Settings, hide lunar. Screenshot the inner 2x2: inner-2x2-no-lunar.png and a tight crop.
2. Confirm Gregorian digits are clearly larger than in the existing `/Users/zyin/dev/calendar_widget_verify_r6/inner-2x2-zh.png`, and there is no clipping/truncation/overflow. Record pixel digit heights.
3. Turn lunar back ON for widget 44. Confirm hideLunar.44=false in XML.

### C. Calendar tap — both screens, TODAY 2026-12-06
Goal: confirm tapping the widget opens Google Calendar on **today's date (device date 2026-12-06)**. View reuse is NOT a bug, but a stale retained-task Intent is NOT sufficient proof.

Previous outer tap left a retained task Intent `content://com.android.calendar/time/1796443200000` = 2026-12-05 12:00 Asia/Shanghai. That is stale. Launch logs sometimes redact the fresh URI.

Do this:
1. Before the first tap, fully exit Google Calendar so a new start is observable. You MAY `am force-stop com.google.android.calendar` only (never force-stop our package). Clear logcat.
2. On the INNER screen, tap widget 44 (or its month grid), then immediately capture:
   - A FRESH start Intent/URI from logcat and/or ActivityTaskManager (timestamped around the tap). Convert `content://com.android.calendar/time/<millis>` to a calendar date in Asia/Shanghai.
   - The VISIBLE date in the Calendar UI via uiautomator/accessibility nodes and a header-only crop (`inner-calendar-header.png`). The visible date must be 2026-12-06 (or clearly "today"/6 December 2026).
3. Exit Calendar (Home), `cmd device_state reset` back to CLOSED(0), wake, wait, confirm keyguard false and launcher on the outer cover.
4. Force-stop Calendar again and clear logcat if needed so the outer tap also gets a fresh start. Tap widget 44 on the OUTER screen. Capture the same fresh URI + visible date evidence: `outer-calendar-header.png`, intent/date txt/json.
5. PASS only if (a) a fresh URI dated 2026-12-06 is observed, and/or (b) the visible Calendar UI date is 2026-12-06 on that screen. If the fresh URI cannot be read (redacted logs) but the visible date is today, say PASS-with-caveat and quote the visible date + screenshot. If the visible date is not today, FAIL with screenshot and repro. Do not call view reuse a bug.

### D. Delete temporary widget 48 only
Remove widget 48 from the launcher (long-press → Remove). Do NOT remove widget 44. Confirm with `dumpsys appwidget` that the only info.zhuoyin.calendarwidget widget is id=44 (2x2). Leave 44's options as zh / Sunday / sunrise shown / lunar shown.

### E. Restore and verify home
Target:
- Only widget 44 remains, 2x2, on its original home page
- widget.xml: widgetLanguage=zh, week.44=SUNDAY, hideSun.44=false, hideLunar.44=false
- fold CLOSED(0) with post-reset readback
- locale zh-Hans-CN
- permissions unchanged: READ_CALENDAR + FINE + COARSE granted, SELECTED_LOCATION_ACCURACY still on FINE
- stay-on originals 2 / 30000 read back
- Home screen screenshot: `outer-restored-home.png` showing widget 44 and that 48 is gone (do not disturb other icons/folders)

Write final-settings.xml, final-widgets.txt, final-fold.txt, final-locale.txt, final-stay-on.txt, final-timeout.txt, final-package.txt (or update the previous final-* files and note the new timestamp).

## REPORT.md
Append a section "Round 6 continuation after unlock (r6c)" covering: awake handling, per-item PASS/FAIL (inner language both widgets, inner 2x2 hide-lunar, calendar tap inner, calendar tap outer, widget 48 removed, restore confirmation). Bugs with absolute screenshot paths + repro steps. Any remaining coverage gaps. Absolute paths of new screenshots.

Do the work yourself on the device with adb / UI automation; do not ask the user to click. If adb loses the device or a real PIN lock returns after the retry rule, stop, restore stay-on if you can without unlocking, and report.
