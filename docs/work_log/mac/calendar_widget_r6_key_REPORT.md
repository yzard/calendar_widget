# Round 6 verification

Status: continuation captured all required layouts; remaining checks and temporary-widget removal interrupted by persistent keyguard. No source edits, remote writes, pushes, uninstall, calendar-title recording, or system-time changes authorized or performed.

## Awake and connection
- Device connected: RFGL80ME0WA, SM_F971U1.
- Re-read orig-awake.txt: ORIG_STAY_ON=2, ORIG_TIMEOUT=30000.
- Applied stayon true and timeout 1800000; wake issued. Initial keyguard showing=false.

## Sync
PASS. Arch read-only checkout was clean. Remote and synced local HEAD: `22be1e25a1a3def54f7b88f5649e4d0fdc6d939e`; parent `9157d94abd0d6fb10edb04947dddcc444e681a8c`.
Previous Mac directory moved to `previous_mac_copy_r5`. Tar excluded directories named build, .gradle, .work at every depth; pre-build find output is empty (excluded-dirs-before-build.txt).

## Build
PASS: BUILD SUCCESSFUL. testDebugUnitTest, assembleDebug, lintDebug completed. Totals: {'tests': 46, 'failures': 0, 'errors': 0, 'skipped': 0}. See build.log, test-results/, lint-results-debug.txt.

## Install and pre-test state
PASS: adb install -r returned Success (install.log). Pre-state files: pre-fold.txt, pre-locale.txt, pre-date.txt, pre-package.txt, pre-settings.xml, pre-widgets.txt.
Device date 2026-12-06, CLOSED(0), locale zh-Hans-CN. READ_CALENDAR, FINE and COARSE granted; SELECTED_LOCATION_ACCURACY on FINE.
Original widget 44 is 2x2 in the upper-left of the original home page. Before option changes, both displays captured: `/Users/zyin/dev/calendar_widget_verify_r6/outer-original.png`, `/Users/zyin/dev/calendar_widget_verify_r6/inner-original.png`.
**Pre-state discrepancy:** Chinese, sunrise and lunar shown as expected, but defaultWeek=MONDAY and no week.44 override, so widget 44 actually starts Monday. Settings UI and original screenshots confirm. Explicit final target Sunday takes priority over matching this pre-state difference. Changed widget 44 to Sunday through its Settings UI.

## Continuation outcome
**Layout evidence substantially completed; full verification/restoration incomplete because keyguard remained true for 16 seconds.** The earlier single-reading stop is superseded by this continuation. No sync, rebuild, or reinstall was repeated.

Awake originals were re-read (2 / 30000); stayon true, timeout 1800000 and wake applied. Outer work completed before one switch to state 3. Four seconds after that switch, both isKeyguardShowing readings were false and the launcher was visible (`inner-post-fold.png`). During later inner Settings work, keyguard became true. Four wake-only retries at 4, 8, 12 and 16 seconds all remained true (`keyguard-retries.txt`). Screenshot `inner-keyguard-check.png` shows the black charging/lock surface, not a launcher. No PIN was entered, dismissed or bypassed. UI testing stopped under the user's revised rule. Only non-UI restoration/readback followed.

**Required user action: Enter the PIN on the phone yourself, then leave the launcher visible. Never send the PIN to the agent.**

## Results by screen
PASS means observed evidence supports the criterion. GAP means incomplete coverage, not an app defect. FAIL below identifies an unmet literal acceptance criterion, not a proven functional regression.

| Check | Outer | Inner |
|---|---|---|
| 2x2 Gregorian/lunar colors | PASS | PASS |
| 4x2 Gregorian/lunar colors | PASS | PASS |
| 4x4 Gregorian/lunar colors | PASS | PASS |
| No visible truncation, overlap or card overflow, all three sizes | PASS, five rows | PASS, five rows |
| All five text categories larger than R5 | PASS measured at 2x2, 4x2, 4x4 | PASS raster increases at 4x2/4x4, with orientation caveat; GAP matched 2x2 reference |
| Tighter grid | PASS reduced unused space; FAIL if interpreted as reduced row pitch | PASS denser glyph occupancy; row pitch comparison confounded by orientation |
| 4x2 split / 2x2 and 4x4 unsplit | PASS, spans read back | PASS, spans read back |
| 4x2 empty state matches nominal date font size, no truncation | PASS | PASS |
| Hide lunar: larger digits, no clipping | PASS 2x2 and 4x4 | PASS 4x4; GAP 2x2 before lock |
| Language zh→en→zh refreshes both widgets without display switch | PASS | GAP, lock prevented repetition |
| Tap opens Google Calendar | PASS | GAP |
| Tap's current intent URI and today's date verified | GAP: retained task intent is stale; current URI/date not independently established | GAP |
| Six-row layout | GAP: not reachable in December 2026 using supported week starts | GAP: Sunday/Saturday/Monday all five rows |

Color inspection in all six Chinese layout crops: current-month weekday dates and lunar labels white; weekend pairs red; adjacent-month pairs dim gray; highlighted December 6 pair white. Weekday headers are white. No date/lunar text crosses card boundaries. The 2x2 last row is close to the lower edge but fully visible. No populated agenda was recorded or added; both split captures show the known zero-event empty state “今天没有日程”. Populated-event wrapping remains outside coverage.

Widget 44 remained 2x2. Temporary widget 48 was added through the launcher on the last page, then resized 4x4→4x2 on outer and 4x2→4x4 on inner. `outer-4x4.txt`, `outer-4x2.txt`, `inner-4x2.txt`, `inner-4x4.txt` confirm spans. No home-screen folder was opened or moved intentionally; eBay/Amazon folder was not touched. An overly early post-Home tap briefly opened Gmail; no mail was changed, and that incidental screenshot was overwritten with the intended widget capture. Subsequent navigation used explicit waits.

## Pixel measurements
Measurements use original-resolution pixels, not the 2× zoomed crops. Threshold: neutral pixels with min(R,G,B)>80 and max−min<30, at least 2–3 pixels on an occupied scanline. Values are raster glyph extents, not declared font sizes; allow roughly ±1–2 px for glyph and antialiasing differences. Chinese weekday measurements use comparable full-height glyphs, excluding the single horizontal stroke “一”. Lunar R5 gray versus R6 white introduces an antialiasing threshold confound. R5 is December 5, R6 December 6; week starts also vary.

| Layout | Month | Sunrise/sunset text | Weekday header | Gregorian digits | Lunar |
|---|---:|---:|---:|---:|---:|
| Outer 2x2 R5→R6 | 23→27 | 19→21 | 12→15–16 | 19–20→26–28 | 13–14→18–20 |
| Outer 4x2 R5→R6 | 23→27 | 19→21 | 12→15–16 | 19–20→26–28 | 13–14→18–20 |
| Outer 4x4 R5→R6 | 54→57 | 31→34 | 22→24–25 | 33→45 | 19→30–32 |
| Inner 4x2 R5→R6 | 23→27 | 19→20 | 12→15–16 | 19–20→24–26 | 13–14→17–18 |
| Inner 4x4 R5→R6 | 54→57 | 31→34 | 22→24–25 | 33→45 | 19→30–32 |
| Inner 2x2 R6 only | 27 | 21 | 15–16 | 24–26 | 17–18 |

R5 inner references are 1848×2448 portrait; this continuation's inner captures are 2448×1848 landscape. No system orientation setting was changed. Thus inner pixel increases are real in these screenshots but not a controlled same-geometry comparison. R5 `inner-initial.png` has sun/lunar hidden and cannot prove all-category growth at inner 2x2. `inner-settings.png` is a settings screen, not a matched widget baseline.

Outer 2x2/4x2 row pitch is about 65 px in both rounds. The blank date-to-lunar gap shrinks from about 9 to 7 px; larger glyphs reduce unused space. Outer 4x4 row pitch increases from about 133 to 140 px while date-to-lunar gap shrinks from 13 to 12 px. Therefore a literal “smaller row pitch everywhere” criterion fails, despite denser text within cells. Repro: compare R5 `outer-temp-4x4.png` to R6 `outer-4x4-zh.png` at the same 4x4 span and sun/lunar shown.

Hide-lunar digits: outer 2x2 approximately 26–28→31–33 px; outer and inner 4x4 45→50–52 px. All inspected digits fit. The captured inner 4x4 no-lunar view was visually inspected; the smaller inner no-lunar case was not reached.

4x2 empty-state Chinese glyphs measure 32 px outer / 29 px inner versus digit glyphs 26–28 / 24–26 px. Different scripts have different ink heights. TextView vertical bounds are 44 px for both on outer and about 39–40 px on inner. Read-only source corroboration: AgendaViews uses `metrics.number` for primary/empty-state text, and WidgetViews uses the same value for date numbers. This supports matching nominal size, rather than claiming identical Chinese/Latin ink extents. Empty message is fully visible with ample width.

Raw UI bounds and raster results: `measurements.json`, `measurement-summary.txt`, `baseline-sun-measurements.json`; measurement script `measure.py`. Some cell-number bounds extend into the lunar view: automated full-bound heights such as 35–59 px include lunar pixels and are NOT digit-height measurements. The table uses isolated digit scanline runs instead. Earlier report's 17→20 sunrise values used a stricter threshold; the table consistently uses the >80 threshold.

## Regressions and coverage details
- Outer two-widget language PASS: setting language from widget 48 changed both widget 44 (month bounds y=200) and widget 48 (y=431) to DECEMBER and then 十二月, without any display-state change. Evidence: `outer-lang-en-44/48.png` and `outer-lang-zh-44/48.png`, corresponding crops and JSON. Widgets were on separate launcher pages; navigation alone, not a fold switch, exposed each result.
- Outer Calendar tap launched Google Calendar, confirmed by ActivityTaskManager launch records and Calendar navigation nodes. The retained task Intent is `content://com.android.calendar/time/1796443200000`, which converts to **2026-12-05 12:00 Asia/Shanghai**, while read-only device date was **2026-12-06**. This is the old task/base intent from R5; launch logs redact the fresh URI. Do not label view reuse an app bug. Current URI plus selected date remain unverified. Calendar captures were restricted to navigation metadata, never event titles. See `outer-calendar-intent.txt`, `outer-calendar-date.json`; `outer-calendar-visible-date.txt` is empty and is not evidence of a date match.
- December 2026: Sunday grid starts Nov 29; Monday Nov 30; Saturday Nov 28. Each requires five rows. Saturday and Monday were exercised on temporary widget 48 on inner (`inner-4x4-saturday.png`, `inner-4x4-monday.png`); widget 44 retained Sunday. No system date change. Six-row coverage is impossible through these supported variants this month.
- No confirmed clipping/color/split app defect in tested views. The row-pitch acceptance mismatch above is the only measured FAIL. Remaining GAPs must not be converted to PASS.

## Step 6 restoration readback
**Partial restoration; temporary widget removal still required.**
- PASS: original widget 44 remains 2x2; XML verifies `widgetLanguage=zh`, `week.44=SUNDAY`, `hideSun.44=false`, `hideLunar.44=false`. `final-settings.xml` is authoritative. Pre-state defaultWeek=MONDAY with no override was intentionally changed to explicit Sunday, per user instruction; do not restore Monday for widget 44.
- FAIL/incomplete: temporary widget 48 remains 4x4 on the last launcher page. It currently has `week.48=MONDAY`, lunar shown and sun shown; the final attempt to return it to Sunday was interrupted by keyguard. Remove widget 48 after user unlocks. Do not remove widget 44.
- PASS: reset issued once after inner work; post-reset `final-fold.txt` reads committed CLOSED(0). Wake was sent after reset; after more than four seconds, window readback and screenshot were saved as `final-keyguard.txt` and `outer-post-reset.png`.
- PASS: `final-locale.txt` reads zh-Hans-CN.
- PASS: `final-package.txt` shows READ_CALENDAR, FINE and COARSE granted, with SELECTED_LOCATION_ACCURACY on ACCESS_FINE_LOCATION.
- PASS: executed `svc power stayon false`, restored global stay_on_while_plugged_in=2 and screen_off_timeout=30000; readbacks `final-stay-on.txt` and `final-timeout.txt` are 2 and 30000.
- Source repository remains clean. No source edits, Arch writes, GitHub pushes, reinstall/uninstall, calendar changes, event-title recording, or system date/time changes.

## Key screenshots (absolute paths)
Required captures, all Sunday-first Chinese with sun/lunar shown:
- `/Users/zyin/dev/calendar_widget_verify_r6/outer-2x2-zh.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/outer-2x2-zh-crop.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/inner-2x2-zh.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/inner-2x2-zh-crop.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/outer-4x2-zh.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/outer-4x2-zh-crop.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/inner-4x2-zh.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/inner-4x2-zh-crop.png`
Additional evidence:
- `/Users/zyin/dev/calendar_widget_verify_r6/outer-4x4-zh.png` and `outer-4x4-zh-crop.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/inner-4x4-zh.png` and `inner-4x4-zh-crop.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/outer-2x2-no-lunar.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/outer-4x4-no-lunar.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/inner-4x4-no-lunar.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/inner-4x4-saturday.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/inner-4x4-monday.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/inner-keyguard-check.png`
- `/Users/zyin/dev/calendar_widget_verify_r6/inner-keyguard-final.png`

Continuation needed after manual unlock: remove temporary widget 48; inner 2x2 hide-lunar test and restore; inner two-widget language refresh (before removing 48); current Calendar URI/date verification on both screens. Keep installed HEAD unchanged. Completed layout captures and measurements need not be repeated.
