# Round 5 verification

Started 2026-12-05. No app source edits, Arch changes, GitHub pushes, or other-package changes authorized. Calendar event titles must not be recorded.

## Awake settings
Re-read orig-awake.txt at start: ORIG_STAY_ON=2; ORIG_TIMEOUT=30000.

## Sync
Arch read-only HEAD: `9157d94abd0d6fb10edb04947dddcc444e681a8c`; clean status. Previous Mac copy moved to `previous_mac_copy_r4`. Synced with tar excluding build, .gradle, .work at any depth. Local HEAD confirmed; pre-build find output empty (excluded-dirs-before-build.txt).

## Build
BUILD SUCCESSFUL; testDebugUnitTest / assembleDebug / lintDebug passed. XML totals: {'tests': 43, 'failures': 0, 'errors': 0, 'skipped': 0}. See build.log.
## Install and pre-test state
`adb install -r` succeeded (install.log); no uninstall.
Pre-state saved in pre-settings.xml, pre-package.txt, pre-fold.txt, pre-locale.txt, pre-widget-excerpts.txt. Widget 44 is 2×2, upper-left on main home page (outer-pre-launcher.png): Chinese, Sunday first, sunrise shown, lunar shown. CLOSED(0); zh-Hans-CN. READ_CALENDAR, FINE and COARSE granted; FINE includes SELECTED_LOCATION_ACCURACY.
## Verification observations
A=44 (2×2 main page), B=47 (temporary 4×4 last page). Original page had no free 2×2 area; used paging, without moving other items.
Outer R4-01 zh→en: PASS on repeat with 1.1 s launcher wait; initial 0.6 s capture caught old Chinese A, while B was English. Later A updated without display switch. Outer en→zh: PASS. Language changed through A Settings (explicit appWidgetId=44); no restart/manual refresh/fold. Final captures used 0.3 s after selection, HOME, 1.1 s before A capture, page-dot tap, 0.4 s before B capture.
Evidence: `/Users/zyin/dev/calendar_widget_verify_r5/outer-r401-zh2en-before-A.png`, `outer-r401-zh2en-before-B.png`, `outer-r401-zh2en-retest-after-A.png`, `outer-r401-zh2en-retest-after-B.png`, and `outer-r401-en2zh-before-A.png`, `outer-r401-en2zh-before-B.png`, `outer-r401-en2zh-after-A.png`, `outer-r401-en2zh-after-B.png` (all in same evidence directory).
Outer 2×2 and 4×4 non-split: PASS; spans confirmed in outer-widgets.txt; outer-pre-launcher.png and outer-temp-4x4.png.
Outer per-widget independence: PASS. A Monday / sun hidden / lunar hidden; B stayed Sunday / sun shown / lunar shown. Then B Saturday while A stayed Monday with both hidden. Evidence outer-per-widget-options-A.png, outer-per-widget-options-B.png, outer-per-widget-options.xml, outer-vice-versa-A.png, outer-vice-versa-B.png, outer-vice-versa.xml. All paths under `/Users/zyin/dev/calendar_widget_verify_r5/`.
Outer 4×2 split/no right date header: PASS; zero events (centered empty state). Evidence `/Users/zyin/dev/calendar_widget_verify_r5/outer-4x2.png`, outer-4x2-spans.txt.
Outer Settings auto-save / no Save button: PASS (temp-added.png plus persisted option XML and widget render).
Outer Google Calendar today navigation: PASS; intent content://com.android.calendar/time/1796443200000 = 2026-12-05 12:00 Asia/Shanghai, package com.google.android.calendar. Evidence outer-calendar-intent.txt, outer-calendar-date.json; screenshot restricted to outer-calendar-header.png. No event titles saved.
Inner R4-01 zh→en: PASS. Inner en→zh: PASS. A and B both show the shared month/weekday language without display switch, restart, or refresh. Before/after evidence: `/Users/zyin/dev/calendar_widget_verify_r5/inner-r401-zh2en-before-A.png`, `inner-r401-zh2en-before-B.png`, `inner-r401-zh2en-after-A.png`, `inner-r401-zh2en-after-B.png`; corresponding `inner-r401-en2zh-before-A/B.png` and `inner-r401-en2zh-after-A/B.png`. Waits after selection were 0.3 s, then HOME + 1.1 s; page + 0.4 s. Screenshot transfer itself takes additional time on inner display.
Inner layouts: 2×2 non-split PASS (inner-initial.png/txt); 4×2 split/no right date header PASS, zero events (inner-4x2.png, inner-initial.txt); 4×4 non-split PASS (inner-4x4.png/txt).

## Final results and evidence limits

| Check | Outer | Inner |
|---|---|---|
| R4-01 zh→en shared refresh | PASS | PASS |
| R4-01 en→zh shared refresh | PASS | PASS |
| First-day / sunrise / lunar independence | PASS | PASS |
| Reverse-direction independence | PASS (B Saturday; A unchanged) | PASS (B sun hidden; A unchanged) |
| 2×2 not split | PASS | PASS |
| 4×4 not split | PASS | PASS |
| 4×2 split, no right-side date header | PASS | PASS |
| Settings auto-save, no Save button | PASS | PASS |
| Today tap targets Google Calendar, 2026-12-05 | PASS | PASS |

Inner independence changed A from Monday/sun hidden/lunar hidden to Sunday/sun shown/lunar shown while B remained Saturday/sun shown/lunar shown. Then B sun was hidden while A stayed restored. XML: inner-per-widget-options.xml, inner-vice-versa.xml. Final visual evidence: `/Users/zyin/dev/calendar_widget_verify_r5/inner-vice-versa-A.png`, `/Users/zyin/dev/calendar_widget_verify_r5/inner-vice-versa-B.png`, `/Users/zyin/dev/calendar_widget_verify_r5/inner-remove-menu.png` (B visibly has no sunrise). Early inner-per-widget-options-A.png and initial contact-sheet capture caught the old frame; use the final images and XML for the result. Inner Settings full page: `/Users/zyin/dev/calendar_widget_verify_r5/inner-settings.png` (no Save button). Inner today intent: inner-calendar-intent.txt, same timestamp 1796443200000 (2026-12-05 noon Asia/Shanghai); cropped header inner-calendar-header.png.

No confirmed app bug found. Observed transient repaint delay: immediately selecting English in A Settings, HOME, then capturing after 0.6 s can show A still Chinese while B is English. Exact early evidence: `/Users/zyin/dev/calendar_widget_verify_r5/outer-r401-zh2en-after-A.png` and `/Users/zyin/dev/calendar_widget_verify_r5/outer-r401-zh2en-after-B.png`. Repeat with 1.1 s launcher wait passes; no fold/restart/manual refresh needed. This is not established as a failure of the allowed ≤3 s wait.

Coverage gaps: widgets were on separate pages, not simultaneously visible. Explicit sleeps after each language selection totaled 1.8 s; screenshot transfer/paging adds execution time, especially on inner display. Both final widgets updated without a display switch, but a rigorously timestamped ≤3 s end-to-end proof for both screenshots was not collected. Calendar content was empty (zero events) in split panes; populated event rendering was not exercised. Calendar date verification uses the actual launch intent; event-bearing calendar regions were never saved. GPS and physical unfold were not pass criteria. No system-language or permission change was needed.

## Restore confirmation
- Temporary widget 47 removed through its launcher menu. final-widgets.txt contains only this package's original widget 44, column span 2 / row span 2.
- Widget 44 remains upper-left on original home page, matching pre-test placement: `/Users/zyin/dev/calendar_widget_verify_r5/outer-restored.png`.
- final-settings.xml compared with pre-settings.xml: Chinese, Sunday first, sunrise shown, lunar shown and defaults all match (restore-prefs-comparison.txt). Cached GPS fix metadata changed naturally during Settings use; not overwritten.
- Fold override reset: CLOSED(0), final-fold.txt. Locale zh-Hans-CN, final-locale.txt.
- READ_CALENDAR, COARSE, FINE remain granted; FINE retains SELECTED_LOCATION_ACCURACY (final-package.txt).
- Executed svc power stayon false, then restored global stay_on_while_plugged_in=2 and system screen_off_timeout=30000. Readbacks confirmed in final-stay-on.txt and final-timeout.txt.
- No source modifications (final git status clean), no Arch writes, no GitHub push, no uninstall, no other widgets/folders moved or opened. The eBay/Amazon folder was not checked or moved.

## Mandatory keyguard stop / user handoff
The saved post-fold policy check reports `showing=true` in final-keyguard.txt. The later outer-restored.png shows the launcher, so the report does not claim a visible PIN prompt or infer that keyguard is safely dismissed. Upon inspecting this flag, all further device interaction stopped. Awake settings had already been restored and read back.

**User action: Enter the PIN on the phone yourself if prompted, then leave the launcher visible. Never send the PIN to the agent.**

Build record: full HEAD `9157d94abd0d6fb10edb04947dddcc444e681a8c`; parent `3bae80b50e4007907fb8407147b60ef5e9e303f5`. 43 tests, 0 failures/errors/skips; lint: “No issues found.” Test XML copied to test-results/; lint-results-debug.txt and build.log retained. Install Success in install.log.

## Absolute screenshot index

- `/Users/zyin/dev/calendar_widget_verify_r5/inner-4x2.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-4x4.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-calendar-header.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-per-widget-options-A.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-per-widget-options-B.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-r401-en2zh-after-A.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-r401-en2zh-after-B.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-r401-en2zh-before-A.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-r401-en2zh-before-B.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-r401-zh2en-after-A.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-r401-zh2en-after-B.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-r401-zh2en-before-A.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-r401-zh2en-before-B.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-settings.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-vice-versa-A.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/inner-vice-versa-B.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-4x2.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-calendar-header.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-per-widget-options-A.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-per-widget-options-B.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-r401-en2zh-after-A.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-r401-en2zh-after-B.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-r401-en2zh-before-A.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-r401-en2zh-before-B.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-r401-zh2en-after-A.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-r401-zh2en-after-B.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-r401-zh2en-before-A.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-r401-zh2en-before-B.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-r401-zh2en-later-A.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-r401-zh2en-retest-after-A.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-r401-zh2en-retest-after-B.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-restored.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-temp-4x4.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-vice-versa-A.png`
- `/Users/zyin/dev/calendar_widget_verify_r5/outer-vice-versa-B.png`
