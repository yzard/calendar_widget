# Round 4 FINAL CLEANUP + remaining checks

Phone should be unlocked now. Do NOT re-sync/rebuild/reinstall. Commit remains 3bae80b. Update REPORT.md in /Users/zyin/dev/calendar_widget_verify_r4/.

## Awake
`svc power stayon true` + KEYCODE_WAKEUP now. ORIG stay_on=2, timeout=30000 — restore both at end. If PIN appears again, STOP and say user must enter PIN.

## Must finish
1. Remove temporary widget ID **46** from the home screen (launcher long-press → Remove). Leave only original widget ID **44** at 2×2 original position. Confirm no stray icons displaced; fix if needed.
2. Regression: tap widget 44 → Google Calendar opens on today's date (view reuse NOT a bug). Outer at least; inner if feasible via device_state 3.
3. Inner 4×4 unsplit if feasible (temp widget or resize carefully, then restore to only ID 44 2×2).
4. Note R4-01 bug already found (shared language doesn't refresh other widgets) — keep it; no code fix.
5. Restore prefs to pre-settings.xml targets (Sunday, zh, sun shown, lunar shown), permissions, fold CLOSED(0), stay_on=2, timeout=30000. Verify visually home looks restored.

Rules unchanged. Short -o summary.
