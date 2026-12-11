# Round 4: calendar_widget sync + build + on-device verification (Z Fold 8)

Do ALL work yourself. No confirmation questions. NEVER change app source. NEVER modify Arch. NEVER push to GitHub. NEVER record calendar event titles (counts only).
Authoritative report: `/Users/zyin/dev/calendar_widget_verify_r4/REPORT.md` (write incrementally; keep full detail here; CLI `-o` is a short summary only). Evidence: same directory.

## STANDING RULE — keep screen awake the whole test
At the VERY START (after adb sees the device), record and log:
```bash
adb shell settings get global stay_on_while_plugged_in   # save as ORIG_STAY_ON
adb shell settings get system screen_off_timeout         # save as ORIG_TIMEOUT
adb shell svc power stayon true
adb shell input keyevent KEYCODE_WAKEUP
```
Use KEYCODE_WAKEUP whenever the screen dims. At the END restore BOTH originals (and fold/locale/etc.). Note this in REPORT.md.

## Step 1 — sync (read-only)
Arch via `ssh nas 'ssh zyin@192.168.1.20 "..."'`. Path `~/dev/calendar_widget`, local main at full hash `3bae80b50e4007907fb8407147b60ef5e9e303f5` (short 3bae80b; parent 88e115a).
Replace Mac `~/dev/calendar_widget` (move previous copy into evidence as `previous_mac_copy_r3`, don't destructive-rm). Exclude dirs named `build`, `.gradle`, `.work` at ANY depth. Confirm HEAD equals the full hash; `find` shows no excluded dirs before build.

## Step 2 — build
```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17 ANDROID_HOME=$HOME/Library/Android/sdk
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
cd ~/dev/calendar_widget
printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
./gradlew testDebugUnitTest assembleDebug lintDebug 2>&1 | tee ~/dev/calendar_widget_verify_r4/build.log
```
Expect **42** unit tests. Record counts + lint + build in REPORT.md.

## Step 3 — install (do NOT uninstall)
```bash
adb install -r ~/dev/calendar_widget/app/build/outputs/apk/debug/app-debug.apk
```
Same Mac debug signature as last round — install -r only. Never uninstall. Log to install.log.

## Step 4 — record pre-test state
Before changing anything, capture and save (text files under evidence):
- Fold state (`cmd device_state print-state`)
- System locale
- stay_on / screen_off_timeout (already recorded)
- Permissions for this package: location + READ_CALENDAR
- Placed home-screen widget(s) for this package: widget id(s), column×row spans, position if available, first day (currently Sunday), language, sunrise/sunset toggle, lunar toggle (read SharedPreferences / dumpsys appwidget / settings XML)
These values are the restore target for step 6.

## Displays
Outer `4630947123231501204`, inner `4630947004648141459`.
`adb exec-out screencap -p -d <id> > file.png`
Inner: `adb shell cmd device_state state 3` (+ wake/dismiss-keyguard). Restore with `cmd device_state state reset` → CLOSED(0).
Confirm spans with dumpsys appwidget / semAppWidgetColumnSpan/RowSpan. Resizing/placing THIS package's widgets is fine; remove temps later.

## Step 5 — verify (outer AND inner; English AND Chinese where relevant)

1. **R3-01 Location button**
   - Revoke location first so the system can still prompt (`adb shell pm revoke ... ACCESS_FINE_LOCATION` and/or COARSE; also clear "don't ask again" if needed via app-ops if possible).
   - Tap Location: with location not granted and system still able to prompt → should show the **location permission dialog directly**.
   - When already granted OR permanently denied → opening **App info is NOT a bug**.
   - If you find a public, working One UI way to open the per-app location permission page directly, note it in REPORT.md.
   - Restore the location grant afterwards to the pre-test state.

2. **R3-02 Sunrise/sunset card**
   - Single row: Location button AND toggle together on the right.
   - Toggle meaning **inverted**: ON = show sunrise/sunset; **default ON**.
   - Confirm no clipping on both screens, both languages.

3. **R3-03 Auto-save (no bottom Save)**
   - Bottom Save button removed.
   - Language, first day of week, sunrise toggle, hide lunar each **auto-save on change** and the widget refreshes immediately.
   - Leave and re-enter Settings: values persist.
   - Language is **shared** across all widgets; the other three are **per-widget** (verify with two widgets if feasible: change first-day/sunrise/lunar on widget A, confirm widget B unchanged; change language, confirm both update).

4. **R3-04 4×2 split**
   - Month left, events right.
   - Right side top **no longer** shows date/weekday/lunar; empty state centered.

5. **Regression**
   - 2×2 and 4×4 do **not** split.
   - Tap opens Google Calendar on **today's date** (last-used view reuse is NOT a bug).
   - GPS and physical unfold are NOT pass criteria.

## Step 6 — restore
Restore EVERYTHING to the pre-test state from step 4: widget(s) including first-day value, language, sunrise toggle, lunar toggle, sizes/positions; fold CLOSED(0); system locale; permissions (location + READ_CALENDAR); screen-awake settings (ORIG_STAY_ON and ORIG_TIMEOUT — use `adb shell svc power stayon false` and/or `settings put` as appropriate to match originals); remove temporary widgets; verify home icons back in place. Document evidence.

## REPORT.md must include
Full HEAD hash; build/test(42)/lint; install; pre-test state; per-item PASS/FAIL per screen; any new bugs with absolute screenshot paths + exact repro; coverage gaps; restore confirmation (incl. stay-awake restore); key screenshot absolute paths. Name screenshots clearly (e.g. outer-r301-prompt.png, outer-r302-card-en.png, outer-4x2-split.png, bug-*.png).
