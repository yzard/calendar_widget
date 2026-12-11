# Calendar Widget — Round 3 verification

- Expected commit: `88e115afa687f08e5495ed2cb5955bdfd683c85e`.
- Arch HEAD verified at that commit; working tree clean. Arch accessed read-only through NAS.
- Scope: no app source changes, no Arch modifications, no GitHub pushes. Calendar event titles must not be recorded; event verification uses counts only.
- Sync/build PASS retained. On-device continuation completed on 2026-12-05; results below supersede the earlier disconnected-device polling result.

## Sync

PASS: Mac HEAD is `88e115afa687f08e5495ed2cb5955bdfd683c85e`.
Previous Mac copy preserved at `/Users/zyin/dev/calendar_widget_verify_r3/previous_mac_copy_r2`.
Transfer excluded directories named `build`, `.gradle`, and `.work` at every depth. Post-transfer `find` returned no matching directories (before building).

## Build

Final build results below.

PASS: Gradle `testDebugUnitTest assembleDebug lintDebug` exited 0; BUILD SUCCESSFUL in 18s.

Unit-test XML totals: {'tests': 33, 'failures': 0, 'errors': 0, 'skipped': 0}; expected 33 tests confirmed.

Lint task PASS; issue counts: {'Error': 0, 'Warning': 0, 'Fatal': 0, 'Information': 0}.

Build log: `/Users/zyin/dev/calendar_widget_verify_r3/build.log`.

## Install result — PASS

`adb install -r /Users/zyin/dev/calendar_widget/app/build/outputs/apk/debug/app-debug.apk` returned `Success`. No signature mismatch and no uninstall were needed. Only `info.zhuoyin.calendarwidget` was installed/updated. Log: `/Users/zyin/dev/calendar_widget_verify_r3/install.log`.

At the start of this continuation, ADB confirmed serial `RFGL80ME0WA`, model `SM_F971U1`, product `h8quew`, system locale `zh-Hans-CN`, and CLOSED(0). Device today was **2026-12-05, Saturday**, Asia/Shanghai. Outer display: `4630947123231501204`, 1248×1972 pixels. Inner display: `4630947004648141459`, 2448×1848 pixels, activated through `cmd device_state state 3`. No physical unfolding or satellite GPS criterion was applied.

Original settings were read before testing: Chinese widget language (system-derived default; no explicit language key), first day Monday, sunrise/sunset visible, lunar dates visible, READ_CALENDAR granted. Evidence: `/Users/zyin/dev/calendar_widget_verify_r3/original-settings.xml`. The requested final Sunday setting intentionally supersedes the original Monday setting.

## Per-item results

PASS below means the observed behavior passed on the named display. Historical visual comparisons and the untriggered overflow state are explicitly excluded under coverage gaps.

| Item | Outer | Inner | Observation |
|---|---|---|---|
| 1. Settings layout, widget language, dropdowns, permission controls | **FAIL** | **FAIL** | Titles left and controls right; tested row titles/buttons do not wrap. First day uses a same-row dropdown. English/中文 changes Settings and widget copy independently of the unchanged Chinese system locale, after Save. Calendar Allow access is on the right of Today's events; widget permission button is one line. **Location opens general App info instead of the requested location-permission page: R3-01.** Hide-sunrise switch is in a separate row within the same card, below explanatory text. |
| 2. Hide sunrise/sunset | **PASS** | **PASS** | Times/icons disappear; upper-right of the month header is empty; month remains on the header line, with weekdays immediately below and no vacant extra row. |
| 3. Hide lunar | **PASS** | **PASS** | Gregorian dates only; date digits visibly larger; no clipping. |
| 4. Month/weekdays and first day | **PASS** | **PASS** | English DECEMBER and SUN MON TUE WED THU FRI SAT; Chinese 十二月 and 日 一 二 三 四 五 六. Monday, Saturday and Sunday first columns observed; final Sunday. |
| 5. Sunrise/sunset header | **PASS** | **PASS** | All 16 size/display/language combinations observed. Times right-aligned; 4×4 roomy and one line. English 2×4 uses two lines; other tested combinations use one line. No month/time truncation. Historical font/icon comparison remains unproven. |
| 6. 2×2 lunar | **PASS** | **PASS** | Lunar labels readable on the dark background; complete rows, no observed clipping. No historical baseline was used to assert unchanged size or a contrast-only delta. |
| 7. Layout, launch/date, permission and count regression | **PASS** | **PASS** | 2×2 complete; 4×2 splits calendar/agenda; 4×4 stays unsplit. Widget taps open `com.google.android.calendar`; December 5 is the target date. Google Calendar Today and widget both show **0 events**. Permission revoke/re-grant tested; English and Chinese empty-state buttons remain one line. |

Google Calendar date/count verification used the app's Today control and Schedule view to expose its zero-event row; its initial day/month view choice is not part of the verdict. The known **R2-01 last-used Day/Month view decision remains pending and is not a new bug**. Calendar UI XML was filtered in memory; no raw event-bearing XML was saved. Calendar screenshots retained only date/empty-state crops or heavily pixelated overviews. No calendar event titles were recorded.

## One-line / two-line table

These are **launcher-confirmed spans**, not guesses from pixel dimensions. The original widget ID 44 remained 2×2; temporary ID 45 supplied 2×4, 4×2 and 4×4. The `*-spans.txt` files record this package's `semAppWidgetColumnSpan`, `semAppWidgetRowSpan` and size options. Example outer sizes: 2×2 272×234 dp, 2×4 272×498 dp, 4×2 595×234 dp, 4×4 595×498 dp. Inner dimensions adapt to that display (e.g. 2×4 257×472 dp and 4×4 572×472 dp).

| Display | Span | English (12h) | 中文 | Month/time truncation |
|---|---|---|---|---|
| Outer | 2×2 | ONE LINE | ONE LINE | None |
| Outer | 2×4 | TWO LINES | ONE LINE | None |
| Outer | 4×2 | ONE LINE | ONE LINE | None |
| Outer | 4×4 | ONE LINE | ONE LINE | None |
| Inner | 2×2 | ONE LINE | ONE LINE | None |
| Inner | 2×4 | TWO LINES | ONE LINE | None |
| Inner | 4×2 | ONE LINE | ONE LINE | None |
| Inner | 4×4 | ONE LINE | ONE LINE | None |

The English 2×2 header fits at the tested device font scale and launcher width; two-line fallback was not needed there. Taller English 2×4 uses a larger header and stacks the two times without truncation.

## New bug — R3-01: Location button targets general App info

**Reproduced on outer and inner.**

1. Open `info.zhuoyin.calendarwidget/.SettingsActivity`.
2. Select English (Chinese also provides the location button).
3. Tap **Location** at the right of **Sunrise and sunset**.
4. Observe Samsung Settings **App info / 应用程序信息** for **日历小组件**, including Notifications, Permissions and Screen time, rather than this app's location-permission page.

Expected: directly open this app's system location-permission page. Actual destination: `com.android.settings/.applications.InstalledAppDetails`; reaching location permission requires further navigation. No permission for another app was changed.

Absolute screenshots:

- `/Users/zyin/dev/calendar_widget_verify_r3/bug-outer-location-target.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/bug-inner-location-target.png`

No other new product bug was established. No source fix was attempted.

## Coverage gaps and limits

- Today's event count is zero. Ordinary empty-state language and permission-state language were observed, but **+N more** and nonzero event overflow could not be exercised without adding/changing calendar data. No synthetic events were created.
- No installed R2 visual baseline was substituted. “Larger than before” sun icons/fonts and “contrast raised only, no lunar size change” are historical deltas, not established by current-build screenshots. Current readability, size adaptation and clipping were checked.
- These results cover the observed December 2026 calendar, existing cached location, 12-hour English times, current Samsung launcher/font settings and the tested spans. They do not claim all possible dates, font scales or launcher implementations.
- Inner testing used the authorized device-state override. Satellite GPS and real physical unfold are explicitly outside pass criteria.

## Key screenshots (absolute paths)

- `/Users/zyin/dev/calendar_widget_verify_r3/outer-settings-en.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-settings-en.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-settings-no-permission-en.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-settings-no-permission-en.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-hide-sunrise-verified.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-hide-sunrise-verified.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-hide-lunar-verified.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-hide-lunar-verified.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-2x2-en.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-2x2-en-sat.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-2x2-zh.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-2x2-zh.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-2x4-en.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-2x4-en.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-2x4-zh.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-2x4-zh.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-4x2-en-no-permission.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-4x2-en-no-permission.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-4x2-zh-no-permission.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-4x2-zh-no-permission.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-4x4-en.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-4x4-en.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-4x4-zh.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-4x4-zh.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-events-zero-en.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-events-zero-zh.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-events-zero-zh.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-calendar-today-zero.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-calendar-today-zero.png`

Only the named verified captures above support the verdict. Intermediate setup/transition screenshots (including `outer-hide-sunrise-hide-lunar.png`, `lock-state.png`, resize attempts and privacy overviews) are diagnostic, not substitute evidence for the final checks.

## Settings restored

**Verified at 2026-12-05 20:03:18 +0800:**

- Fold override reset; committed state **CLOSED(0)**.
- System locale **zh-Hans-CN**, unchanged.
- First day **Sunday**, both default and original widget ID 44.
- Widget language **Chinese**, matching the initial visible language (now explicitly `zh`).
- Hide sunrise/sunset **false** and hide lunar **false**, both defaults and ID 44, matching their initial visible state.
- **READ_CALENDAR granted and left granted** to this app. No other package's permissions were changed.
- Temporary widget ID 45 removed; only original ID 44 remains, **2×2**, at its original home-page position.
- One UI incidentally displaced five home icons when the original widget was briefly moved during setup. Those positions were restored and visually compared with the initial home layout; no other app was opened or changed for that correction. Reference crops: `/Users/zyin/dev/calendar_widget_verify_r3/launcher-original-reference.png` and `/Users/zyin/dev/calendar_widget_verify_r3/launcher-restored-reference.png`.
- No app source edits, no Arch modifications, no GitHub pushes. Final Mac HEAD remains `88e115afa687f08e5495ed2cb5955bdfd683c85e`; `git status --short` is empty. Existing Sync/Build PASS sections were retained; build/tests were not rerun.

Final evidence:

- `/Users/zyin/dev/calendar_widget_verify_r3/final-verification.log`
- `/Users/zyin/dev/calendar_widget_verify_r3/restored-settings.xml`
- `/Users/zyin/dev/calendar_widget_verify_r3/restored-widget-spans.txt`
- `/Users/zyin/dev/calendar_widget_verify_r3/outer-restored.png`
- `/Users/zyin/dev/calendar_widget_verify_r3/inner-restored.png`

Install PASS. Items 2–7 pass for the observed behavior and stated coverage; item 1 fails on both displays because of R3-01. Settings and launcher placement restored as above.

## Screen stay-awake note (added by orchestrator)
The instruction to keep the screen awake (`svc power stayon true`) arrived after on-device testing and restoration had already finished, so it was not applied during this run. Values recorded afterwards (2026-12-05 ~20:05 +0800): `settings global stay_on_while_plugged_in` = `2`, `settings system screen_off_timeout` = `30000`. Both remain unchanged. For future rounds: record both values, run `svc power stayon true` for the test, then restore both values.
