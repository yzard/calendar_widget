# Round 4 CONTINUATION — finish blocked on-device checks

Previous Codex run completed sync/build/install and PARTIAL verification, then stopped because of PIN keyguard. The phone is NOW unlocked again (launcher focused). Do NOT re-sync or rebuild. APK already installed at commit 3bae80b50e4007907fb8407147b60ef5e9e303f5. Append/update /Users/zyin/dev/calendar_widget_verify_r4/REPORT.md (keep Sync/Build/Install PASS; replace PARTIAL/BLOCKED sections with completed results). Evidence stays in the same directory.

## Screen awake (mandatory)
ORIG_STAY_ON and ORIG_TIMEOUT were recorded as 2 and 30000 (see ORIG_*.txt / r4b-orig-awake.txt).
At start:  and KEYCODE_WAKEUP. Re-wake frequently. If a PIN lock appears again, STOP and report exactly what the user must do (enter PIN) — do not guess credentials.
At end: restore stay_on_while_plugged_in=2 and screen_off_timeout=30000 (svc power stayon false then settings put as needed), fold CLOSED(0), and restore any settings you change back to the pre-test targets in pre-settings.xml / pre-permissions.txt / pre-widgets.txt.

Rules unchanged: no source edits, no Arch writes, no GitHub pushes, only package info.zhuoyin.calendarwidget, event counts only never titles.

## Finish these previously BLOCKED items (outer + inner; EN + ZH where relevant)
1. R3-01 inner: revoke location (clear user-set/user-fixed), tap Location → expect direct permission dialog; restore grant. (Outer already PASS.)
2. R3-02: finish Chinese card on inner; exercise toggle OFF then ON and confirm sun times hide/show; confirm default/ON meaning. No clipping EN+ZH both screens.
3. R3-03: change first day, sunrise toggle, hide lunar — each auto-saves and widget refreshes immediately; leave/re-enter Settings persists. Two-widget test if feasible: language shared across widgets; first-day/sunrise/lunar per-widget. Remove any temporary widget after.
4. R3-04: resize to 4×2 — month left, events right; right top has NO date/weekday/lunar; empty state centered. Capture EN and ZH if feasible.
5. Regression: 2×2 and 4×4 unsplit; tap opens Google Calendar on today's date (view reuse NOT a bug).

Restore everything to pre-test state afterwards (Sunday, Chinese, sunrise shown, lunar shown, widget 44 as 2×2 original position, permissions, fold, locale, screen awake). Document in REPORT.md. Short -o summary only.
