# Round 2 on-device verification

Verification started 2026-12-05. Authoritative report; findings appended during work. Scope: commit 98f8a39958fdd6caee13e526fab1f7c1783c1fac, Samsung Z Fold 8, outer and inner displays. No source changes, Arch writes, GitHub pushes, or delegation. Calendar content will not be recorded in text.

## Source synchronization
Pending read-only archive transfer. All directories named build, .gradle, or .work will be excluded at every depth.

- Arch read-only check: clean main at exact required full commit.
- Fresh Mac copy: exact required commit; `find` confirmed zero build/.gradle/.work directories before build, including nested paths. Used tar basename exclusions at all depths.
- Automatic approval review rejected the initial delete-and-sync command without a detailed reason. Previous Mac copy preserved at `/Users/zyin/dev/calendar_widget_verify_r2/previous_mac_copy`; fresh source transferred successfully.
- Device: SM_F971U1, adb connected. Initial locale zh-Hans-CN; initial state CLOSED (0). Device date 2026-12-05 CST.

## Installed build and outer display findings (in progress)
- APK installed successfully using adb install -r; only info.zhuoyin.calendarwidget. READ_CALENDAR initially denied, verified before any grant.
- Size notation throughout: columns × rows (width × height), confirmed using One UI semAppWidgetColumnSpan/RowSpan, not inferred from screenshot aspect ratio.
- Outer 4×4: PASS, month-only. DEC, sunrise 07:05 / sunset 17:32, Su–Sa, weekend red, dim adjacent-month dates, today's 5 highlight, lunar dates all visible. Screenshot: `/Users/zyin/dev/calendar_widget_verify_r2/outer-4x4.png`.
- Outer 4×2: SPLITS, month left / today pane right. One UI options 595.43×234.29 dp with hsResizeRatio 0.6666667. No-permission state PASS before granting access: primary prompt, access-off explanation, Allow access button. Screenshot: `/Users/zyin/dev/calendar_widget_verify_r2/outer-4x2-no-permission.png`; options: `/Users/zyin/dev/calendar_widget_verify_r2/outer-4x2-options.txt`.
- Outer 2×2: PASS, complete five-week December calendar, no truncation. Lunar labels remain distinguishable in native screenshot, but very small and low contrast (particularly adjacent-month labels); physical-distance readability cannot be measured remotely. Screenshot: `/Users/zyin/dev/calendar_widget_verify_r2/outer-2x2.png`; options: `/Users/zyin/dev/calendar_widget_verify_r2/outer-2x2-options.txt`.
- Outer 2×4: month-only (does NOT split), all calendar content fits. Screenshot: `/Users/zyin/dev/calendar_widget_verify_r2/outer-2x4.png`; options: `/Users/zyin/dev/calendar_widget_verify_r2/outer-2x4-options.txt`.

## Build verification — PASS
- JDK 17; Android SDK platform 35 / build tools 35.0.0; only local SDK configuration written, no app source edits.
- `./gradlew testDebugUnitTest assembleDebug lintDebug`: exit 0, BUILD SUCCESSFUL, 51 tasks executed, 3m15s.
- XML test results: **26 tests, 0 failures, 0 errors, 0 skipped**.
- lintDebug: **No issues found**.
- Build log: `/Users/zyin/dev/calendar_widget_verify_r2/build.log`.
- Install log: `/Users/zyin/dev/calendar_widget_verify_r2/install.log`.

## Inner display findings
- adb OPENED state 3 used; inner native screenshot 2448×1848. Initial switch briefly produced black captures / lock screen; retry with wake and dismiss-keyguard succeeded. These transitional captures are not widget defects.
- Inner 2×2: PASS, month complete without truncation, lunar text distinguishable but tiny/low contrast. One UI 257.14×217.14 dp, ratio 0.6666667. Screenshot `/Users/zyin/dev/calendar_widget_verify_r2/inner-2x2.png`; options `/Users/zyin/dev/calendar_widget_verify_r2/inner-2x2-options.txt`.
- Inner 2×4: does NOT split; complete month-only calendar. One UI 257.14×472.00 dp. Screenshot `/Users/zyin/dev/calendar_widget_verify_r2/inner-2x4.png`; options `/Users/zyin/dev/calendar_widget_verify_r2/inner-2x4-options.txt`.
- Inner 4×2: SPLITS correctly; One UI 572.57×217.14 dp. No-permission state PASS, captured before grant: `/Users/zyin/dev/calendar_widget_verify_r2/inner-4x2-no-permission.png`; options `/Users/zyin/dev/calendar_widget_verify_r2/inner-4x2-options.txt`.
- Inner 4×4: PASS, month-only with DEC, Su–Sa, red weekends, dim adjacent months, today highlight, lunar labels, sunrise 07:05 / sunset 17:32. Screenshot `/Users/zyin/dev/calendar_widget_verify_r2/inner-4x4.png`; options `/Users/zyin/dev/calendar_widget_verify_r2/inner-4x4-options.txt`.
- Solar sanity: 07:05–17:32 is a plausible winter daylight interval; sunset also matches existing phone weather widget (17:32) seen without opening or altering it. No independent astronomical accuracy claim.

## Calendar permission, today's events, and empty states
- Permission flow PASS: tapping Allow access on inner split widget opened this app's permission request; granting it refreshed the widget. READ_CALENDAR verified granted=true.
- **Today 2026-12-05: widget shows 0 events on both displays; Google Calendar's Today schedule shows 0 events. Count and empty set MATCH.** Google Calendar was inspected without writing raw UI dumps or event content to files/logs; only count/match evidence retained.
- No-events state PASS and visibly distinct from no-permission state. Screenshots: `/Users/zyin/dev/calendar_widget_verify_r2/outer-events.png`, `/Users/zyin/dev/calendar_widget_verify_r2/inner-4x2-events.png`. Count verification: `/Users/zyin/dev/calendar_widget_verify_r2/google-count-verification.txt`. Empty Google day-view screenshot (no event content): `/Users/zyin/dev/calendar_widget_verify_r2/google-today-count.png`.
- Populated event rows and +N more: NOT EXERCISED on device because today has 0 events; no calendar data was added or changed. This is a coverage limitation, not a confirmed bug.
- No-calendars empty state: NOT EXERCISED on device because synced calendars exist; no accounts/calendars/settings were removed or disabled. No-permission and no-events branches confirmed live; no-calendars cannot be honestly marked live PASS.
- Inner month tap PASS: launched com.google.android.calendar/.allinone.AllInOneCalendarActivity, month_view checked=true and month header December 2026 confirmed via filtered UI inspection.

## Confirmed bug R2-01 — Month tap preserves Google Calendar's last view instead of opening Month
Severity: medium (requested navigation regression fails).

Reproduction on INNER display:
1. Keep this app's 4×2 widget on One UI home screen.
2. Tap its left month calendar to open Google Calendar.
3. In Google Calendar, select Day using the top view switcher.
4. Press Android Back to return to the widget.
5. Tap the widget's left month calendar again.
Expected: Google Calendar opens Month view.
Actual: Google Calendar opens Day view; hourly_view checked=true, month_view checked=false. It opens the correct app/date, but not the required view.
Evidence screenshot: `/Users/zyin/dev/calendar_widget_verify_r2/bug-inner-month-tap-opens-day.png` (today is empty, no event content). Filtered verification: `/Users/zyin/dev/calendar_widget_verify_r2/inner-month-tap.txt`.

The earlier inner PASS was conditional on Google Calendar already using Month. This controlled Day→Back→widget test supersedes that broad PASS: **month-view guarantee FAIL**. Source was only read: OpenCalendarActivity sends ACTION_VIEW with a calendar/time URI, with no explicit month-view selection. No fix applied.

## Setting regression observations (in progress)
- First day PASS: outer Monday refresh visible in `/Users/zyin/dev/calendar_widget_verify_r2/outer-monday.png`; inner Monday in `/Users/zyin/dev/calendar_widget_verify_r2/inner-english.png`; inner Saturday in `/Users/zyin/dev/calendar_widget_verify_r2/inner-saturday.png`. Dates, highlighted today, and weekend positions follow the chosen first day.
- Inner language refresh PASS: switching system zh-Hans-CN→en-US automatically changed solar AM/PM text and agenda weekday to SAT; lunar Chinese labels and fixed English month/week headings remained intact. Screenshot `/Users/zyin/dev/calendar_widget_verify_r2/inner-english.png`.

- R2-01 also reproduced on OUTER: tap left month → Google Calendar menu → Day → Back → tap left month again; Day view reopens. Screenshot `/Users/zyin/dev/calendar_widget_verify_r2/bug-outer-month-tap-opens-day.png`. Restored Google Calendar to Month afterward.
- Correction: `/Users/zyin/dev/calendar_widget_verify_r2/outer-month-tap.txt` was an intermediate heuristic based on virtual-view counts, not valid proof of Month. Do not use its provisional month-grid label as a PASS. Controlled reproduction above establishes FAIL on outer as well as inner.
- Outer language refresh PASS: `/Users/zyin/dev/calendar_widget_verify_r2/outer-english.png` shows SAT and English AM/PM automatically after system language change; Sunday first-day restoration also visible.

## Final results — completed 2026-12-05, approximately 16:49 CST

**One confirmed bug: R2-01, reproduced on both displays.** Tapping the widget's month calendar opens Google Calendar but preserves Day view when Day was last selected, instead of reliably opening Month. Exact reproduction and both screenshots are above. No other confirmed bugs in the exercised checks. No app source was changed.

### Final pass/fail matrix

| Check | Outer | Inner |
|---|---|---|
| Resize to 2×2; complete layout/no truncation | PASS | PASS |
| Lunar text at 2×2 | Distinguishable in native image, very small/low contrast | Distinguishable in native image, very small/low contrast |
| 2×4 (2 columns, 4 rows) | Month-only; no split | Month-only; no split |
| 4×2 (4 columns, 2 rows) | PASS: splits month/events | PASS: splits month/events |
| 4×4 calendar regression | PASS | PASS |
| DEC, Su–Sa, red weekends, dim adjacent months, today highlight, lunar | PASS | PASS |
| Solar times sanity | PASS: 07:05 / 17:32 | PASS: 07:05 / 17:32 |
| No-permission state before grant | PASS | PASS |
| Granted permission / no-events state | PASS | PASS |
| Today event count/set vs Google Calendar | PASS: 0 vs 0, empty sets match | PASS: 0 vs 0, empty sets match |
| Populated synced-event rows | NOT EXERCISED: 0 today | NOT EXERCISED: 0 today |
| +N more overflow | NOT EXERCISED: 0 today | NOT EXERCISED: 0 today |
| No-calendars state | NOT EXERCISED: calendars exist | NOT EXERCISED: calendars exist |
| Tap opens Google Calendar | PASS | PASS |
| Tap reliably opens Month view | **FAIL — R2-01** | **FAIL — R2-01** |
| First-day refresh | PASS: Monday; restored Sunday | PASS: Monday/Saturday; restored Sunday |
| System language refresh | PASS: Chinese → English → Chinese | PASS: English refresh, initial Chinese rendering verified |

Build: **PASS — 26 tests, zero failures/errors/skips; assembleDebug successful; lintDebug “No issues found.”** Exact source commit: `98f8a39958fdd6caee13e526fab1f7c1783c1fac`. Final `git status --short` empty; source/build-configuration diff check exit 0. Only ignored local SDK configuration and generated build outputs were written in the fresh Mac copy.

### Exact tested grid sizes

One UI host-reported appWidgetSizes below are before its hsResizeRatio of 0.6666667; they must not be confused with raw screenshot pixels. All sizes were reached by real One UI resize gestures, with launcher column/row span verification.

| Display | Grid columns×rows | Host size dp | Split? |
|---|---|---|---|
| Outer | 2×2 | 272.00×234.29 | No |
| Outer | 2×4 | 272.00×498.29 | No |
| Outer | 4×2 | 595.43×234.29 | **Yes** |
| Outer | 4×4 | 595.43×498.29 | No |
| Inner | 2×2 | 257.14×217.14 | No |
| Inner | 2×4 | 257.14×472.00 | No |
| Inner | 4×2 | 572.57×217.14 | **Yes** |
| Inner | 4×4 | 572.57×472.00 | No |

The source provider declares 110dp minimum resize and default target 4×4. This run resized the existing package widget; a newly added widget's default placement was not separately tested. No emulator sizing assumptions used.

### Primary screenshot index (absolute Mac paths)

- Outer 2×2: `/Users/zyin/dev/calendar_widget_verify_r2/outer-2x2.png`
- Inner 2×2: `/Users/zyin/dev/calendar_widget_verify_r2/inner-2x2.png`
- Outer 2×4: `/Users/zyin/dev/calendar_widget_verify_r2/outer-2x4.png`
- Inner 2×4: `/Users/zyin/dev/calendar_widget_verify_r2/inner-2x4.png`
- Outer split/no permission: `/Users/zyin/dev/calendar_widget_verify_r2/outer-4x2-no-permission.png`
- Inner split/no permission: `/Users/zyin/dev/calendar_widget_verify_r2/inner-4x2-no-permission.png`
- Outer granted/no events: `/Users/zyin/dev/calendar_widget_verify_r2/outer-events.png`
- Inner granted/no events: `/Users/zyin/dev/calendar_widget_verify_r2/inner-4x2-events.png`
- Outer 4×4 regression: `/Users/zyin/dev/calendar_widget_verify_r2/outer-4x4.png`
- Inner 4×4 regression: `/Users/zyin/dev/calendar_widget_verify_r2/inner-4x4.png`
- Outer first-day regression: `/Users/zyin/dev/calendar_widget_verify_r2/outer-monday.png`
- Inner first-day regression: `/Users/zyin/dev/calendar_widget_verify_r2/inner-saturday.png`
- Outer English refresh: `/Users/zyin/dev/calendar_widget_verify_r2/outer-english.png`
- Inner English refresh: `/Users/zyin/dev/calendar_widget_verify_r2/inner-english.png`
- Restored Chinese/Sunday widget: `/Users/zyin/dev/calendar_widget_verify_r2/outer-restored.png`
- Bug R2-01 outer: `/Users/zyin/dev/calendar_widget_verify_r2/bug-outer-month-tap-opens-day.png`
- Bug R2-01 inner: `/Users/zyin/dev/calendar_widget_verify_r2/bug-inner-month-tap-opens-day.png`

### Restoration and scope

- Fold override reset using `adb shell cmd device_state state reset`; final committed state **CLOSED (0)**.
- System language restored to **zh-Hans-CN**, verified by getprop; English remains the previously existing secondary language.
- App first day restored: **defaultWeek=SUNDAY, week.44=SUNDAY**, verified by reading only those preference fields.
- **READ_CALENDAR intentionally left granted** to info.zhuoyin.calendarwidget, verified granted=true. No other app permission changed.
- Google Calendar view restored to Month after navigation reproduction. No calendar records, accounts, visibility settings, or event content modified.
- Only this package's existing widget was resized; it remains 4×2. No other app/widget was installed, removed, resized, or reconfigured.
- Arch repository was only read. No GitHub operations/pushes. No agents delegated. All findings and this report written by the primary verifier.

### Remaining coverage and exact human follow-up

No human intervention is needed to restore the phone or reproduce R2-01. To finish coverage that today's real data cannot exercise:
1. On a day with existing synced Google Calendar events, compare the 4×2 widget on each display with Google Calendar's Today schedule. Record only the event count and whether the set matches, never titles/content.
2. For overflow, use a day with more existing events than fit in the 4×2 pane; verify visible-row count plus N equals today's Google Calendar event count, and capture the widget's +N more indicator. Do not change the phone clock for this test.
3. Verify “no calendars” on a separate test profile/device without synced/visible calendars; do not remove the user's real calendars to manufacture this state.
4. For physical readability, view the 2×2 widget at normal holding distance on each display and confirm the small lunar labels are comfortable to read. This remote image review establishes that glyphs render, not individual visual acuity.

These are explicitly untested conditions, not additional bugs or implied passes. REPORT.md is the authoritative deliverable; the CLI last-message file is only a brief summary.
