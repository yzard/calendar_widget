# Round 3 CONTINUATION: install + on-device verification only

Do ALL work yourself. No confirmation questions. NEVER change app source. NEVER modify Arch. NEVER push to GitHub. NEVER record calendar event titles (counts only).
Append/update the authoritative report at `/Users/zyin/dev/calendar_widget_verify_r3/REPORT.md` (replace the previous "DEVICE NOT CONNECTED" / NOT RUN sections with real results; keep the Sync/Build PASS sections). Evidence dir: same folder. Write a short last-message summary for the CLI `-o` file.

## Already done (do NOT redo)
- Source at `~/dev/calendar_widget`, HEAD `88e115afa687f08e5495ed2cb5955bdfd683c85e`
- Build PASS: 33 unit tests, lint 0 issues
- APK: `/Users/zyin/dev/calendar_widget/app/build/outputs/apk/debug/app-debug.apk`

## Device (confirmed)
`adb devices -l` shows RFGL80ME0WA / SM_F971U1 / product h8quew. Locale zh-Hans-CN, fold CLOSED (0). Re-confirm at start.

## Install
```bash
export PATH=/opt/homebrew/bin:$PATH
adb install -r /Users/zyin/dev/calendar_widget/app/build/outputs/apk/debug/app-debug.apk
```
If signature mismatch / INSTALL_FAILED_UPDATE_INCOMPATIBLE: `adb uninstall info.zhuoyin.calendarwidget` then install. Only this package. Log to `install.log` in the evidence dir. Record original app settings / widget language if readable; READ_CALENDAR may be granted to this app only (leave granted; note it).

## Displays
Outer id `4630947123231501204`, inner `4630947004648141459`.
`adb exec-out screencap -p -d <id> > file.png`
Inner: `adb shell cmd device_state state 3` (+ wake / dismiss-keyguard as needed). Restore with `adb shell cmd device_state state reset` → CLOSED(0).
Sizes: One UI resize; confirm spans with dumpsys appwidget / ColumnSpan/RowSpan / options. Resizing/placing this app's widgets is fine. Don't touch other apps.

## Verify items 1–7 on BOTH outer and inner

1. **Settings layout** (open SettingsActivity): each row title left, control right, no wrapping. Language dropdown (English/中文) is the WIDGET's own language (independent of system language); switching it changes Settings text AND widget copy (empty state, +N more, permission prompt). First day of week is a dropdown on the same row. Sunrise/sunset row: right-side button opens this app's system location-permission page; adjacent toggle hides sunrise/sunset. Today's events "Allow access" on the same row, right side; widget's no-permission empty-state button also on one line.

2. **Hide sunrise/sunset**: top-right empty; month takes the whole line; no blank gap.

3. **Hide lunar**: Gregorian only; digits larger.

4. **Text**: English month DECEMBER (full, uppercase), weekdays SUN MON TUE WED THU FRI SAT; Chinese 「十二月」, weekdays 日 一 二 三 四 五 六. First column follows First day of week (test Sun/Mon/Sat, then restore Sunday).

5. **Sunrise/sunset header**: roomy sizes (e.g. 4x4) same line, right-aligned, icon/font larger than before. At 2x2 with English 12h + DECEMBER it may shrink then fall back to two lines; month and times must NOT be truncated. Produce a table for sizes 2x2, 2x4, 4x2, 4x4 × outer/inner × English/中文 (where feasible): ONE LINE vs TWO LINES (+ truncation notes).

6. **2x2 lunar**: contrast raised only (no size change). Assess readability and clipping.

7. **Regression**: 2x2 complete; 4x2 splits; 4x4 does not split; tap opens Google Calendar at the correct date (confirm right app + today's date only). R2-01 (reuse of last-used Day/Month view) is a KNOWN pending decision — do NOT report it as a bug. Also: no-permission empty state (temporarily `adb shell pm revoke info.zhuoyin.calendarwidget android.permission.READ_CALENDAR`, capture, then re-grant); today's event COUNT vs Google Calendar Today (counts only, never titles).

Satellite GPS and real physical unfold are NOT pass criteria.

## Restore
Fold CLOSED(0); system locale zh-Hans-CN; first day Sunday; widget language restored to initial; lunar/sunrise toggles restored; leave READ_CALENDAR granted; only this package changed.

## REPORT.md must end with
Install result; per-item PASS/FAIL (outer+inner); one-line/two-line table; new bugs with absolute screenshot paths + exact repro; coverage gaps; key screenshot absolute paths; settings restored. Filename screenshots clearly (e.g. outer-2x2-en.png, settings-layout.png, hide-sunrise.png, hide-lunar.png, bug-*.png).
