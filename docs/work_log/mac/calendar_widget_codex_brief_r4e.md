# Round 4 leftovers only — do not re-sync, rebuild, or reinstall

Phone is unlocked (launcher focused). Device RFGL80ME0WA / SM_F971U1. Fold already CLOSED(0), locale zh-Hans-CN.
Do ALL work yourself. NEVER change app source. NEVER modify Arch. NEVER push to GitHub. NEVER record event titles. NEVER try to enter or bypass a PIN. If the PIN lock / keyguard / Bouncer returns, STOP immediately and write in REPORT.md exactly: user must enter PIN again and leave the launcher visible.
IGNORE the eBay/Amazon home-screen folder: do not check, move, or mention it as outstanding cleanup.

Append a new section to `/Users/zyin/dev/calendar_widget_verify_r4/REPORT.md`. Screenshots go in the same directory with clear names (e.g. r4e-outer-calendar-today.png, r4e-location-precise.png, r4e-outer-widget-restored.png). Short CLI `-o` summary only.

## 0. Screen awake (mandatory)
Record now (should already be 2 and 30000):
```bash
adb shell settings get global stay_on_while_plugged_in   # ORIG_STAY_ON
adb shell settings get system screen_off_timeout         # ORIG_TIMEOUT
adb shell svc power stayon true
adb shell input keyevent KEYCODE_WAKEUP
```
Keep using KEYCODE_WAKEUP if the screen dims. At the END restore BOTH originals (expected 2 / 30000): `svc power stayon false` then `settings put` as needed. Verify readback. Note in REPORT.md.

Stay on the **outer screen**, fold CLOSED(0): `adb shell cmd device_state state reset` if needed. Display id `4630947123231501204`.
`adb exec-out screencap -p -d 4630947123231501204 > file.png`

## 1. Outer tap → Google Calendar today
On the outer home screen, find the **original widget ID 44**, 2×2 month calendar. Tap the month grid/header.
Confirm Google Calendar (`com.google.android.calendar`) opens targeting **2026-12-05**. Last-used Day/Month view reuse is NOT a bug — only confirm the right app and that date.
Save screenshot of the opened Calendar date (header/today). Also capture intent/activity evidence if available without saving event titles. Then return to the launcher (Back/Home). Do not change Calendar data.

## 2. Restore location accuracy to precise (fine)
Pre-test state had SELECTED_LOCATION_ACCURACY on **fine**. Current dumpsys shows it on **coarse** (both fine and coarse are granted=true).
Use the **system permission UI for this app only** (`info.zhuoyin.calendarwidget`) to set location accuracy back to **precise / fine**. Do not change other apps, other permissions, or READ_CALENDAR.
Open this app's location permission page (via Settings → Apps → this app → Permissions → Location, or a working public intent if you have one). Choose precise / 精确位置.
After: dumpsys should show SELECTED_LOCATION_ACCURACY on ACCESS_FINE_LOCATION (not coarse). Save dumpsys snippet and a screenshot of the permission UI after the change.

## 3. Confirm restore
- Original 2×2 widget (ID 44 only; no temporary widgets) looks correct on the outer screen (Chinese, Sunday first day, sunrise/sunset shown, lunar shown, no split). Screenshot.
- Fold CLOSED(0); locale zh-Hans-CN.
- stay_on=2, timeout=30000 restored.
- Do not touch eBay/Amazon folder.

## REPORT.md append
Include: tap PASS/FAIL with evidence paths; accuracy PASS/FAIL with before/after dumpsys; restore confirmation; any blockers; screenshot absolute paths.
