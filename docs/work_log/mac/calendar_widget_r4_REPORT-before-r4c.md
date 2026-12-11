# Round 4 verification

Status: partial / blocked by secure PIN keyguard; see final verdict and restoration exceptions below. No app source changes, Arch writes, GitHub pushes, or event-title collection permitted.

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

## On-device observations (incremental)
- Outer R3-01 PASS: revoked fine/coarse location and cleared user-set/user-fixed flags, opened widget 44 Settings and tapped Location. Direct Android approximate-location permission dialog appeared (outer-r301-prompt.png and .json). Granted while-in-use and restored fine permission. System dialog uses unchanged Chinese system locale although app settings use English.
- Outer Chinese R3-02: location button and ON switch share the title row at the right; no clipping. ON matches hideSun.44=false. No bottom Save in initial full-page settings.

## Final verification status — PARTIAL / BLOCKED

This round is **not a complete on-device pass**. Sync/build/install succeeded, but a secure PIN keyguard blocked the remaining UI work. No confirmation question was asked and no credential was guessed or security lock bypass attempted.

During inner-display work, the initial English settings capture succeeded, but subsequent UI automation found only the System UI PIN bouncer, and inner screencaps were black. `KEYCODE_WAKEUP`, `wm dismiss-keyguard`, Back, Home, and resetting the fold override did not unlock it. Android reported `mWakefulness=Awake`, `mStayOn=true`, and external power connected. The exact cause of the lock was not established; it must not be attributed to the app. Stay-awake was enabled from the start through testing/restoration, but it did not prevent this secure-keyguard interruption. Evidence: `blocked-keyguard.txt`, `awake-during-block.txt`, `final-focus.txt`. The screen was explicitly woken at display transitions and again when the problem was detected.

### Per-item verdicts

PASS applies only to the observed subcheck. BLOCKED means unexecuted or insufficient evidence, not a product failure.

| Requirement | Outer | Inner | Evidence / limits |
|---|---|---|---|
| R3-01: direct permission dialog when denied and promptable | **PASS** | **BLOCKED** | Outer: revoked fine/coarse, cleared user-set/user-fixed, tapped Location, saw Android approximate-location prompt directly. Accepted while-in-use. Inner revoke/reset succeeded but UI tap was blocked by keyguard. |
| R3-02: button and toggle together on right; no clipping | **PASS EN + ZH** | **PASS EN; BLOCKED ZH** | Examined outer English/Chinese and inner English screenshots; same-row button/toggle and unclipped title. Inner Chinese capture was black and excluded. |
| R3-02: ON means show; default ON | **PARTIAL** | **PARTIAL** | Existing hideSun=false showed switch ON. Source confirms `isChecked = !options.hideSun`, change writes inverse, and absent preference defaults false (visible/ON). Fresh-widget default and OFF/ON render changes were not exercised. This is not a full on-device PASS. |
| R3-03: bottom Save removed | **PASS EN + ZH** | **PASS EN; BLOCKED ZH** | Full settings pages and outer bottom capture show no Save. Source settings layout contains no Save control. |
| R3-03: language auto-save and persistence | **PARTIAL** | **PARTIAL** | Outer selected English from Chinese without Save; settings immediately changed. Reopening after permission revocation retained English; pre-restore XML contains widgetLanguage=en. Initial inner English page also retained it. Widget refresh itself was not inspected. |
| R3-03: first day/sunrise/lunar auto-save and immediate refresh | **BLOCKED** | **BLOCKED** | No toggles or week-start edits were performed before lock; no pass inferred from code/tests. |
| R3-03: shared language and independent per-widget options | **BLOCKED** | **BLOCKED** | No second widget created before lock. |
| R3-04: 4×2 month-left/events-right, removed right date header, centered empty state | **BLOCKED** | **BLOCKED** | No resize or agenda screenshot in this round. |
| Regression: 2×2 and 4×4 unsplit | **BLOCKED** | **BLOCKED** | Original ID 44 remains launcher-confirmed 2×2, but pre-install home image is not accepted as new-build regression evidence. 4×4 untested. |
| Regression: tapping opens Google Calendar on today's date | **BLOCKED** | **BLOCKED** | Google Calendar was not opened in this round. View reuse would not be a bug. |

No new product bug was established by completed runtime checks. No R3 historical result was substituted for R4 evidence.

### Exact completed R3-01 reproduction

1. Open widget 44 Settings (`am start -n info.zhuoyin.calendarwidget/.SettingsActivity --ei appWidgetId 44`).
2. Choose English in Language.
3. Revoke `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` for user 0; clear `user-set user-fixed` flags for both.
4. Reopen widget 44 Settings and tap `location_button`.
5. Observe `com.android.permissioncontroller:id/permission_message` asking for approximate location, with while-in-use / one-time / deny options. No App info intermediate page.
6. Accept while-in-use. Fine location grant was restored via `pm grant`.

Screenshot: `/Users/zyin/dev/calendar_widget_verify_r4/outer-r301-prompt.png`.
Structured settings-only UI evidence: `/Users/zyin/dev/calendar_widget_verify_r4/outer-r301-prompt.json`.

### Public per-app location page investigation

Read-only resolution of `android.intent.action.MANAGE_APP_PERMISSION` with package and permission extras resolves to `com.google.android.permissioncontroller/com.android.permissioncontroller.permission.ui.ManagePermissionsActivity` on this device (location-page-resolve.txt). Resolution alone does **not** establish that a normal third-party app can launch it, nor that it directly displays the desired location page. No public, working One UI direct route was verified. General App info when already granted or permanently denied is not recorded as a bug.

### Coverage gaps

- Secure PIN lock prevented the remaining inner Chinese/prompt, multi-widget scope, toggle/week auto-save, 4×2/4×4, Google Calendar today, and final home visual checks.
- No calendar events were queried or titles collected; no calendar data changed. No R4 event-count assertion is made. Screenshot helper masks unfamiliar agenda text in memory before writing and rejects Google Calendar captures. It also conservatively masked the non-sensitive explanatory paragraph in settings screenshots; gray bars there are evidence-tool redaction, not app defects.
- Inner English settings were captured at the observed portrait orientation, 1848×2448; outer captures are 1248×1972. Other orientations/font scales untested.
- Satellite GPS and physical unfold were not pass criteria. Inner display used state override 3.
- Fresh-install/default behavior was not tested: install was replacement only, as required.
- Static inspection suggests language saving from a widget-specific settings instance refreshes only that widget (`applySetting` chooses `intArrayOf(id)`), despite language being stored globally. This is a **follow-up hypothesis, not a reproduced bug**. It requires the requested two-widget runtime check before a FAIL verdict.

## Restoration — requested values restored, with explicit limits

- **Fold:** override reset; final `cmd device_state print-state` = **0 / CLOSED** (`restored-fold.txt`).
- **System locale:** **zh-Hans-CN**, unchanged (`restored-locale.txt`).
- **Widget:** only original ID **44**, launcher options **2 columns × 2 rows**, outer min/max 272×234 dp. No temporary widget was created; no widget/icon drag, resize, deletion, or launcher rearrangement was performed. Final spans match pre-test (`pre-widgets.txt`, `restored-widgets.txt`).
- **Preferences:** restored original SharedPreferences XML through the debuggable app's `run-as` after stopping its process. Verified Sunday (`defaultWeek` and `week.44`), Chinese (`widgetLanguage=zh`), sunrise shown (`defaultHideSun=false`, `hideSun.44=false`), lunar shown (`defaultHideLunar=false`, `hideLunar.44=false`). Original cached-location values were also restored. No app source was edited. Evidence: `pre-settings.xml`, `restored-settings.xml`; script comparison of requested preference values passed.
- **Widget refresh:** protected system `APPWIDGET_UPDATE` broadcast from shell was rejected. Retried using the app UID with explicit `--user 0` and its existing MIDNIGHT action; broadcast completed result=0 (`restore-refresh-final.log`). This is a refresh request, not a visual assertion behind the lock screen.
- **Permissions:** READ_CALENDAR remained granted throughout. Fine and coarse location are both granted again; user-set flags restored. Evidence: `pre-permissions.txt`, `restored-permissions.txt`.
- **Permission metadata exception:** initial `SELECTED_LOCATION_ACCURACY` flag was attached to fine location; after accepting the app's coarse-only prompt it is attached to coarse location. Both grants are true, but this metadata is **not exactly restored**. `pm set/clear-permission-flags` rejects `selected-location-accuracy` as unsupported. Correcting/visually verifying that choice in system Settings is blocked by the PIN lock. No unsupported service mutation was attempted.
- **Screen-awake settings:** ran `svc power stayon false`, then wrote the exact recorded originals. Readback: **stay_on_while_plugged_in=2**, **screen_off_timeout=30000**. Evidence: ORIG_STAY_ON.txt, ORIG_TIMEOUT.txt, restored-screen-awake.txt. Original stay_on=2 means USB stay-awake is the user's pre-existing setting, retained correctly.
- **Home positions/icons:** original widget outer bounds `[59,162][625,624]`, rendered background `[104,188][580,598]`; pre-home-outer.png and pre-home-icons.json preserve the initial layout. Nothing was moved, but a final visual confirmation is **blocked** by keyguard. The phone remains securely locked; initial unlocked interactive state could not be restored without authentication.
- **Repository:** full HEAD remains `3bae80b50e4007907fb8407147b60ef5e9e303f5`; final git status is clean (`final-git-status.txt`). Only requested ignored local.properties/build outputs were produced in the app checkout. Previous copy preserved. Arch was only read. No GitHub push. No subagents used.

## Key absolute evidence paths

- `/Users/zyin/dev/calendar_widget_verify_r4/build.log`
- `/Users/zyin/dev/calendar_widget_verify_r4/install.log`
- `/Users/zyin/dev/calendar_widget_verify_r4/lint-results-debug.xml`
- `/Users/zyin/dev/calendar_widget_verify_r4/test-results/`
- `/Users/zyin/dev/calendar_widget_verify_r4/pre-home-outer.png`
- `/Users/zyin/dev/calendar_widget_verify_r4/outer-r301-prompt.png`
- `/Users/zyin/dev/calendar_widget_verify_r4/outer-r302-card-en.png`
- `/Users/zyin/dev/calendar_widget_verify_r4/outer-r302-card-zh.png`
- `/Users/zyin/dev/calendar_widget_verify_r4/outer-r303-bottom-en.png`
- `/Users/zyin/dev/calendar_widget_verify_r4/inner-r302-card-en.png`
- `/Users/zyin/dev/calendar_widget_verify_r4/diagnostic-inner-locked-not-prompt.png` — black/locked, NOT a prompt PASS
- `/Users/zyin/dev/calendar_widget_verify_r4/diagnostic-inner-locked-not-zh-card.png` — black/locked, NOT Chinese layout evidence
- `/Users/zyin/dev/calendar_widget_verify_r4/restored-settings.xml`
- `/Users/zyin/dev/calendar_widget_verify_r4/restored-permissions.txt`
- `/Users/zyin/dev/calendar_widget_verify_r4/restored-widgets.txt`
- `/Users/zyin/dev/calendar_widget_verify_r4/restored-screen-awake.txt`

Overall: **sync/build/tests(42)/lint/install PASS; on-device verification PARTIAL/BLOCKED; restoration has the permission-accuracy metadata and visual/locked-state limitations above.**
