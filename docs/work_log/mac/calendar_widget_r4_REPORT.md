# Round 4 verification

Status: final cleanup continuation removed temporary widget 46 and passed inner 4×4. Outer Calendar tap, permission accuracy metadata, and final home verification remain blocked by secure keyguard. R4-01 remains open. No app source changes, Arch writes, GitHub pushes, or event-title collection permitted.

## Initial device and screen-awake state
Device RFGL80ME0WA / SM_F971U1 connected via adb.
ORIG_STAY_ON: 2

ORIG_TIMEOUT: 30000 ms.

Executed `svc power stayon true` and `KEYCODE_WAKEUP` immediately after device detection. Both original settings must be restored at completion.

## Sync — PASS
Arch and Mac HEAD: `3bae80b50e4007907fb8407147b60ef5e9e303f5`. Arch working tree clean. Read-only nested SSH tar transfer excluded build/.gradle/.work at every depth; pre-build find output empty. Previous Mac copy preserved as `previous_mac_copy_r3`.

## Pre-test restore targets
Captured before any testing (permissions/preferences also captured before install): CLOSED(0); system locale zh-Hans-CN; fine/coarse location and READ_CALENDAR granted with flags preserved in pre-permissions.txt. Original widget ID 44, 2×2. Sunday first day, Chinese language, sunrise/sunset shown, lunar shown. Evidence: pre-fold.txt, pre-locale.txt, pre-permissions.txt, pre-settings.xml, pre-widgets.txt. Original stay_on=2 and timeout=30000 ms.

## Build — PASS
Gradle testDebugUnitTest assembleDebug lintDebug exited 0; BUILD SUCCESSFUL in 32s. Test totals: {'tests': 42, 'failures': 0, 'errors': 0, 'skipped': 0}; expected 42. Lint issues: {'Error': 0, 'Warning': 0, 'Fatal': 0, 'Information': 0}. SDK XML-version warning in build.log; no lint findings.

## Install — PASS
`adb install -r` returned Success. No uninstall. Original app data and widget ID 44 retained. See install.log.

## Continuation results — 2026-12-05

No re-sync, rebuild, reinstall, source edits, Arch writes, or GitHub pushes. Installed commit remains `3bae80b50e4007907fb8407147b60ef5e9e303f5`. Prior report preserved in REPORT-before-r4c.md. Sync/Build/Install PASS above are unchanged.

Started with launcher focused, enabled `svc power stayon true`, set timeout 1800000, and sent KEYCODE_WAKEUP. Re-woke at display transitions and during testing. Inner display used state override 3. No system locale change.

| Check | Result | Evidence and limits |
|---|---|---|
| R3-01 direct permission prompt | PASS outer + inner | Prior outer evidence retained. Inner fine/coarse revoked, user-set/user-fixed cleared, Location tapped: direct Android approximate-location prompt, accepted while-in-use and fine grant restored. r4c-inner-permission.json/.png. |
| R3-02 EN/ZH card, no clipping | PASS both displays | Prior outer EN/ZH and inner EN plus r4c-inner-card-zh.png, r4c-inner-card-en.png, r4c-outer-card-en.png. Button and switch on title row; no Save control. |
| R3-02 OFF/ON meaning | PASS both displays | r4c-inner-sun-off/on.png and r4c-outer-sun-off/on.png: OFF removes sun times, ON displays them. hideSun is inverse of checked state. New widget 46 opened with sunrise ON, Sunday, lunar shown (r4c-new-widget-settings.json). This verifies new-widget inherited defaults, not a fresh install. |
| R3-03 first day, sun, lunar auto-save | PASS exercised changes | Inner widget 44 changed Sunday→Monday and lunar shown→hidden; home immediately reflected each, with no save action or manual refresh. Reopened Settings retained choices. Outer sun OFF→ON, lunar hidden→shown, and Monday→Sunday saved; r4c-original-shared-language.json confirms Sunday/sun shown/lunar shown after reopening. r4c-inner-monday.png, r4c-inner-lunar-hidden.png, r4c-inner-persisted.json; r4c-inner-week.xml, r4c-inner-lunar.xml. |
| R3-03 two-widget option scope | PASS per-widget isolation; FAIL immediate shared-language refresh | Widget 46 Monday/hidden sun/hidden lunar coexisted with widget 44 Sunday/shown sun/shown lunar. Persisted across display switch and Settings reentry: r4c-independent-options.xml, r4c-temp-persisted-inner.json. Language stored globally and both Settings pages use it, but other widget does not redraw immediately; reproduction below. |
| R3-04 4×2 | PASS outer + inner, EN + ZH | Widget 46 resized via launcher to 4 columns × 2 rows; outer 595×234dp, inner 467×219dp. Month left, agenda right, no right-hand date/weekday/lunar header. Empty state centered. r4c-resized-attempt.txt, r4c-inner-4x2.txt; r4c-outer-4x2-en.png, r4c-inner-4x2-en.png, r4c-inner-4x2-zh.png. Outer ZH r4c-outer-4x2-zh.png has empty-text redaction from helper's older allowlist; layout is visible. |
| Regression 2×2 unsplit | PASS both displays | Original widget 44 remains 2×2 with month-only layout. r4c-inner-sun-on.png, r4c-outer-sun-on.png and subsequent home captures. |
| Regression 4×4 unsplit | PASS outer; BLOCKED inner | r4c-outer-4x4-zh.png and r4c-outer-4x4.txt confirm actual 4×4 unsplit. Inner resize attempt interrupted by keyguard; options remained 4×2. r4c-inner-4x4-en.png is NOT valid 4×4 evidence. |
| Tap → Google Calendar today | BLOCKED | Secure lock returned before a valid tap/open could be verified. No pass inferred from source; view reuse is not considered a bug. |

### R4-01 — Reproduced bug: global language does not immediately refresh other widgets

1. Original widget 44 renders Chinese. Add temporary widget 46 through the app's launcher picker.
2. Open Settings for widget 46 and select English; leave Settings.
3. Widget 46 immediately renders DECEMBER / English weekdays (r4c-outer-4x2-en.png).
4. Navigate to original widget 44: it still renders 十二月 / Chinese weekdays (r4c-shared-language-original.png; observed month text 十二月).
5. Open widget 44 Settings: language is English and the entire Settings page is English (r4c-original-shared-language.json).

Expected: a shared language change refreshes all widgets immediately. Actual: global preference changes but only the edited widget redraws. Display transition later refreshes widget 44 into English. This confirms the earlier static hypothesis as a runtime FAIL; no fix was made.

### Empty-state evidence and privacy

Outer agenda pane bounds [525,433][1132,818], primary text bounds [525,614][1132,637], text “No events today”; centers coincide at y=625.5. See r4c-outer-agenda-structure.json. Inner Chinese pane [482,706][891,1065], primary [482,874][891,897], “今天没有日程”; centers coincide at y=885.5. Agenda header/date/lunar nodes absent. Observed empty state corresponds to zero displayed events. No event-title queries, storage, or calendar modifications were performed.

The screenshot helper initially masked the Chinese empty-state string; its allowlist was updated only in the evidence directory to retain the known static string. App source untouched. Some diagnostic screenshots have attempted-check filenames; only the evidence explicitly cited as PASS above is accepted.

## Renewed secure-keyguard interruption

At approximately 21:03 during the inner 4×4 resize attempt, launcher callbacks became null and System UI showed the lock screen. ADB trust reported user 0 `deviceLocked=1`, `trustState=UNTRUSTED`; focus NotificationShade. Awake settings still read stay_on=15 and timeout=1800000. The cause was not established and is not attributed to the app. UI testing stopped; no credential guessed or bypass attempted.

**Required user action: enter the phone's PIN to unlock it and leave the launcher visible.** Remaining work: inner 4×4, Google Calendar today tap on both displays, remove temporary widget 46, restore precise-location selection metadata, and visually verify final launcher state.

## Restoration — completed values and outstanding cleanup

- Original SharedPreferences restored byte-for-byte from pre-settings.xml after stopping only info.zhuoyin.calendarwidget; `cmp` succeeded against r4c-restored-settings.xml. Sunday, Chinese, sunrise shown, lunar shown, and original cached location restored.
- Fine/coarse location and READ_CALENDAR granted; user-set flags restored. r4c-restored-permissions.txt. Prior accuracy-metadata mismatch remains: SELECTED_LOCATION_ACCURACY is on coarse instead of fine. System UI correction requires unlock.
- Fold override reset: CLOSED(0), r4c-restored-fold.txt. System locale remains zh-Hans-CN, r4c-restored-locale.txt.
- Ran `svc power stayon false`, then restored exact originals: stay_on_while_plugged_in=2 and screen_off_timeout=30000. Verified in r4c-restored-stay-on.txt and r4c-restored-timeout.txt.
- Original widget 44 was never dragged, resized, or removed; still 2×2. Final locked launcher retains inner cached size options (222×219dp) until it resumes; outer pre-test target is 272×234dp. Final position/size visual verification is outstanding.
- **Temporary widget 46 remains**, 4×2, on the existing final home page below the Messages icon. It must be removed after PIN unlock. No other widget or icon intentionally moved. The page already existed; no temporary page was added.
- App-UID MIDNIGHT refresh broadcast completed result=0 (r4c-restore-refresh.txt), but locked home rendering cannot be verified.
- r4c-restored-widgets.txt and r4c-final-focus.txt document final state. No source edits, rebuilds, sync, installs, Arch writes, pushes, or subagents in this continuation.

Overall: **Sync/Build/Install PASS. Most remaining runtime checks completed; shared-language refresh FAIL. Inner 4×4 and Calendar-tap checks remain BLOCKED by renewed keyguard. Restoration values restored, with temporary widget and permission metadata cleanup still outstanding.**


## Final cleanup continuation — 2026-12-05, approximately 21:07–21:11

This section supersedes the outstanding-cleanup status above. No re-sync, rebuild, reinstall, code fix, or commit change; commit remains `3bae80b`. Enabled `svc power stayon true` and KEYCODE_WAKEUP at entry; user 0 was unlocked.

- **Temporary widget 46 removed via launcher long-press → 移除.** `r4d-after-remove.txt` confirms only app widget 44 remains, 2×2. Original 44 was not moved or resized.
- **Inner 4×4 unsplit PASS.** Resized 46 with the launcher bottom-right handle before removal. `r4d-resize-result.txt` confirms 4 columns × 4 rows, 467×490dp; `r4d-resize-result.png` visibly shows a single month grid, no agenda split. Earlier `r4d-inner-4x4` files were an unsuccessful attempt and are not pass evidence.
- **Inner Calendar launch PASS with date-evidence limit.** Tapped original widget 44 month header; Google Calendar AllInOneCalendarActivity became foreground. Launch URI `content://com.android.calendar/time/1796443200000` targets December 5, 2026 (device date December 5), and date-picker header reads 2026年12月. Evidence: `r4d-inner-calendar-intent.txt`, `r4d-inner-calendar-header.json`. Calendar reused its existing month view; this is not a bug. Exact selected-day appearance was not visually captured; no event titles stored or calendar edits made.
- **Outer Calendar tap still BLOCKED.** Switching back to CLOSED(0) immediately returned to secure lock screen (`r4d-outer-return.png`). UI work stopped. User must enter PIN again.
- **Home/icon cleanup incomplete.** Widget 46 is gone and Messages remained in place on the final page (`r4d-inner-removed.png`). However the eBay/Amazon folder visible at bottom-row column 3 in `pre-home-outer.png` appeared on another outer page in `r4d-start.png`, and its original inner slot is empty in `r4d-inner-temp.png`. This displacement still needs correction after unlock; no final restored-home PASS is claimed.
- **Preferences restored byte-for-byte** from pre-settings.xml after stopping only the widget app; cmp passed against `r4d-final-settings.xml`. Sunday, zh, sun shown, lunar shown. App-UID refresh broadcast with explicit user 0 completed (r4d-refresh.txt).
- **Permissions grants preserved**, but SELECTED_LOCATION_ACCURACY remains on coarse rather than original fine (`r4d-final-permissions.txt`). UI correction still outstanding.
- **Fold CLOSED(0), no override; stay_on=2, timeout=30000 verified.** Evidence: r4d-final-fold.txt, r4d-final-stay-on.txt, r4d-final-timeout.txt. R4-01 shared-language refresh bug retained, no code fix.

Remaining after PIN entry: outer widget-44 Calendar-today check; correct precise-location metadata; move eBay/Amazon folder back to its original slot; visually verify original home with only widget 44 at 2×2. Do not rebuild/reinstall.


## Round 4 leftovers completed — 2026-12-05 21:19 (R4e)

- **Outer tap PASS.** Tapped original widget 44 month header on the outer launcher. Google Calendar `com.google.android.calendar/.allinone.AllInOneCalendarActivity` became foreground with VIEW URI `content://com.android.calendar/time/1796443200000`, which resolves to **2026-12-05 12:00:00 +08:00**. Existing view reuse is accepted. Intent/activity evidence: `/Users/zyin/dev/calendar_widget_verify_r4/r4e-outer-calendar-intent.txt`. Header screenshot shows 十二月 and today icon 5: `/Users/zyin/dev/calendar_widget_verify_r4/r4e-outer-calendar-today.png`. Screenshot was cropped in memory to the header before saving; no event titles recorded. Returned Home without Calendar data changes.
- **Location accuracy PASS.** Opened Settings → this app → Permissions → Location. The precise switch initially displayed ON despite coarse selection metadata. Toggled only 使用精确位置 OFF then ON through the system UI; while-in-use scope retained. SELECTED_LOCATION_ACCURACY now belongs to fine, not coarse; both grants remain true. READ_CALENDAR unchanged. UI evidence: `/Users/zyin/dev/calendar_widget_verify_r4/r4e-location-after.json`; screenshot: `/Users/zyin/dev/calendar_widget_verify_r4/r4e-location-precise.png`.

Before (`/Users/zyin/dev/calendar_widget_verify_r4/r4e-permissions-before.txt`):

```text
        android.permission.READ_CALENDAR: granted=true, flags=[ USER_SET|USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED]
        android.permission.ACCESS_FINE_LOCATION: granted=true, flags=[ USER_SET|USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED]
        android.permission.ACCESS_COARSE_LOCATION: granted=true, flags=[ USER_SET|USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED|SELECTED_LOCATION_ACCURACY]
```

After (`/Users/zyin/dev/calendar_widget_verify_r4/r4e-permissions-after.txt`):

```text
        android.permission.READ_CALENDAR: granted=true, flags=[ USER_SET|USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED]
        android.permission.ACCESS_FINE_LOCATION: granted=true, flags=[ USER_SET|USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED|SELECTED_LOCATION_ACCURACY]
        android.permission.ACCESS_COARSE_LOCATION: granted=true, flags=[ USER_SET|USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED]

```

- **Widget restoration PASS.** Original widget 44 is the only widget for this app; 2 columns × 2 rows, 272×234dp. Chinese month and weekdays, Sunday first, sunrise 7:05 / sunset 5:32, lunar dates visible, unsplit month layout. No temporary widgets. Evidence: `/Users/zyin/dev/calendar_widget_verify_r4/r4e-widget-restored.txt`; screenshot: `/Users/zyin/dev/calendar_widget_verify_r4/r4e-outer-widget-restored.png`. Initial screenshot: `/Users/zyin/dev/calendar_widget_verify_r4/r4e-start.png`.
- **Fold/locale PASS.** Stayed on outer display 4630947123231501204 throughout; CLOSED(0), locale zh-Hans-CN. Evidence: `/Users/zyin/dev/calendar_widget_verify_r4/r4e-fold.txt`, `/Users/zyin/dev/calendar_widget_verify_r4/r4e-locale.txt`.
- **Awake restoration PASS to requested final values, with entry discrepancy.** Mandatory entry reads returned ORIG_STAY_ON=15 (not expected 2), ORIG_TIMEOUT=30000. Enabled `svc power stayon true` and sent KEYCODE_WAKEUP before UI work. At end ran `svc power stayon false`, explicitly set stay_on=2 and timeout=30000 per requested restoration target and prior pre-test baseline. Verified readback 2 / 30000 in `/Users/zyin/dev/calendar_widget_verify_r4/r4e-final-stay-on.txt` and `/Users/zyin/dev/calendar_widget_verify_r4/r4e-final-timeout.txt`. This restores the requested pre-test baseline, not the observed entry stay-on value 15.
- **Blockers: none.** No PIN/keyguard/Bouncer encountered during this continuation. No source or Arch changes, sync, rebuild, reinstall, GitHub push, or calendar data edits.
