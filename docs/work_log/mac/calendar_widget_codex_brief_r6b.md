# Round 6 CONTINUATION — finish the layout checks

The previous run stopped after build/install and the pre-state capture because of a keyguard flag. The orchestrator just verified: keyguard showing=false, launcher focused, CLOSED(0). Do NOT re-sync/rebuild/reinstall (HEAD 22be1e25a1a3def54f7b88f5649e4d0fdc6d939e is installed; 46 tests, lint OK). Read the earlier sections of /Users/zyin/dev/calendar_widget_verify_r6/REPORT.md and the original brief /Users/zyin/dev/calendar_widget_codex_brief_r6.md — follow ALL its Step 5 and Step 6 rules and update REPORT.md (replace the "BLOCKED / NOT TESTED" status with real results; keep Sync/Build/Install sections).

## Same rules
No source edits, no Arch writes, no GitHub push, no event titles (counts only), only package info.zhuoyin.calendarwidget, don't touch eBay/Amazon folder, don't change system date. NEVER enter or bypass a PIN.
Awake: ORIG 2 / 30000 in orig-awake.txt. Now: `svc power stayon true`, `settings put system screen_off_timeout 1800000`, KEYCODE_WAKEUP. At end restore `svc power stayon false`, stay_on=2, timeout=30000 and read back.

## Keyguard handling (changed)
A transient `KeyguardServiceDelegate showing=true` can appear for a few seconds right after a fold-state change (`cmd device_state state 3` / `reset`). Do NOT stop on a single reading: after any fold change, send KEYCODE_WAKEUP, wait ~4s, re-check `dumpsys window | grep -E "mCurrentFocus|isKeyguardShowing"` and take a screenshot. STOP and report only if a real lock screen / PIN bouncer is visibly present or isKeyguardShowing stays true after ~15s of retries (wake + re-check). Never type anything into a PIN screen.
To minimize fold transitions: do all OUTER work first (fold CLOSED), then switch to inner once, do all inner work, then reset once and verify.

## Pre-state note
Pre-test widget 44 was actually Monday-first (defaultWeek=MONDAY, no per-widget override), but the user's explicit restore target is Sunday-first, Chinese, sunrise shown, lunar shown. Widget 44 has already been set to Sunday via Settings. Final target = Sunday/zh/sun shown/lunar shown (document the discrepancy; do not "restore" Monday).

## Remaining work (outer AND inner; REQUIRED screenshots: outer-2x2-zh.png, inner-2x2-zh.png, outer-4x2-zh.png, inner-4x2-zh.png plus zoomed crops *-crop.png)
1. Color consistency lunar vs Gregorian (weekdays white; weekends both red; adjacent months both dim gray; today's cell both white) at 2x2, 4x2, 4x4.
2. Tighter spacing + ALL text clearly larger than round 5 (/Users/zyin/dev/calendar_widget_verify_r5/: outer-restored.png (2x2 zh outer), outer-4x2.png, inner-4x2.png, inner-4x4.png, outer-temp-4x4.png, inner-settings.png). Provide measured evidence (pixel text/digit heights from crops). Look hard for truncation/overlap/overflow, esp. 2x2 and 6-row months. December 2026 Sunday-first is 5 rows: check whether Monday-first or Saturday-first first-day (on a TEMPORARY widget only, or restore after) yields a 6-row grid for Dec 2026; if no 6-row grid is reachable without changing the system date, record it as a coverage gap.
3. 4x2 split: right-side text size matches left date numbers incl. empty state; no truncation (0 events today: empty state only).
4. Hide lunar (on a temp widget or widget 44, then restore): larger digits, no clipping.
5. Regression: 2x2/4x4 not split, 4x2 split; language switch from one of two widgets refreshes BOTH (zh->en->zh) without display switch; tap -> Google Calendar today (intent URI + date; view reuse not a bug).

## Restore (Step 6)
Only original widget 44 (2x2) remains; remove temp widgets; prefs Chinese/Sunday/sun shown/lunar shown (verify XML); fold CLOSED(0) with post-reset readback; locale zh-Hans-CN; location accuracy on FINE (dumpsys readback); stay-on originals read back.
REPORT.md: per-item PASS/FAIL per screen with measurements, bugs with screenshot paths + repro, coverage gaps, restore confirmation, key screenshot absolute paths. Short -o summary.
