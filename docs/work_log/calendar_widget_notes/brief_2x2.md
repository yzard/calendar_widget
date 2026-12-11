# Follow-up: make the calendar widget usable at 2x2 home-screen cells

Work ONLY in ~/dev/calendar_widget (and notes under ~/calendar_widget_notes if needed). Do not touch other repos.

## Current problem
The widget is not usable at 2x2 today:
- app/src/main/res/xml/month_widget.xml has minWidth=250dp minHeight=260dp, minResizeWidth=180dp minResizeHeight=160dp, targetCellWidth/Height=4. That is a ~4x4 default and a resize floor well above 2 cells.
- WidgetViews.kt LayoutSize: SMALL reservedHeight=68, MEDIUM 92, LARGE 118. Thresholds: LARGE if w>=330 && h>=340, MEDIUM if w>=250 && h>=260, else SMALL.
- API 31+ RemoteViews size map fallback is only SizeF(250,180), (250,260), (330,340) — no 2x2 size (~110dp).
- THE KEY BUG the user called out: WidgetViews.kt hides lunar labels when rowHeight < 30:
  view.setViewVisibility(R.id.cell_lunar, if (rowHeight < 30) View.GONE else View.VISIBLE)
  At compact sizes (including the previous "small" layout) lunar text is dropped. The user wants lunar text KEPT at 2x2.

Read existing DESIGN.md at docs/design/DESIGN.md, layouts (widget_small/medium/large.xml, widget_cell.xml, widget_grid.xml), WidgetViews.kt, month_widget.xml, and the previous brief at ~/calendar_widget_notes/brief.md.

## Requirements
1. The widget is resizable, and 2x2 is the minimum (or an allowed) size, so it can be resized between 2x2 and larger sizes.
   - Follow Android widget sizing guidance: minWidth/minHeight and minResizeWidth/minResizeHeight for 2 cells (about 110dp, or Android 12+ targetCellWidth/targetCellHeight — default may stay 4x4 if that's nicer on first add, but 2x2 MUST be allowed; document the choice). resizeMode already horizontal|vertical. Set maxResize as appropriate if useful.
   - Use responsive RemoteViews (sizes-based on API 31+, with a fallback on older versions) so 2x2 gets a compact layout. The size map MUST include a 2-cell size (~110x110 dp, plus any other common sizes: 2x3, 3x3, 4x4, 5x5, etc.) so launchers pick a compact layout at 2x2.
2. At 2x2 everything must stay readable and close to the reference: the month top-left, sunrise and sunset top-right, the weekday header, the full month grid, red weekends, the today highlight, and the small lunar text under each date.
   - Lay it out compactly. Don't clip or drop key info. Do NOT hide lunar labels at 2x2.
   - If lunar text truly can't fit legibly at 2x2 on some density, say so explicitly with evidence (screenshots, measured cell heights vs text sizes) instead of silently hiding it. Prefer shrinking paddings, header, icon sizes, and using dp (not sp) for grid text so the system font scale cannot overflow cells. Tight typography is expected at 2x2; "can't fit" should be a last-resort conclusion with evidence, not a default.
3. It must hold up on both the Samsung Z Fold 8 cover screen (narrow) and inner screen, which have different cell pixel sizes and densities. Verify on emulator profiles that approximate both (e.g. a narrow tall phone AND a foldable/tablet-ish profile), with screenshots at 2x2 AND at a larger size (e.g. 4x4). Save screenshots under docs/screenshots/ with clear names.
4. Run the unit tests, assembleDebug and lint, update the README (sizes: how to add, how to resize to 2x2, what each size class shows), and commit to local main. Do not push.

## Device context for verification
Samsung Galaxy Z Fold 8 (unverified physically; use emulator approximations):
- Cover (narrow phone-like): typically ~6.5" cover, around 1080x2520 or similar, ~410-420 dpi class, home-screen 2-cell width is relatively tight in dp.
- Inner (foldable/tablet-ish): much wider, around 1968x2184 or similar, slightly lower dpi; 2x2 cells are larger in pixels than on the cover, but still compact.
- Android 2-cell rule of thumb: 70 × N − 30 dp, so 2 cells ≈ 110dp. Use that for minWidth/minHeight/minResize*. Some OEM launchers (One UI) may allocate slightly different pixel sizes; that's why we need both a narrow-phone and a tablet/foldable AVD.

Suggested AVDs if creating new ones (reuse existing if present; do not leave emulators running):
- Narrow/cover approx: a pixel-ish or compact phone, e.g. 1080x2520, 420dpi, or a stock "pixel_7" / custom hardware.ini. Name it clearly.
- Inner/fold approx: a tablet or foldable skin if available, e.g. 7-8" 1800x2200-ish at ~360-400dpi, or use `avdmanager` with a tablet device definition. If a foldable system image / hardware profile isn't already installed, do NOT download huge extra system images unless a matching API 35 image already exists; a tablet AVD on the existing android-35 x86_64 image is enough.

## Visual (unchanged from the original, just tighter at 2x2)
Dark almost-black rounded card, iOS-like. DEC (or current month abbrev) big bold top-left. Yellow-orange sunrise (up) / sunset (down) icons + times top-right (12h/24h per system). Weekday header Su Mo Tu We Th Fr Sa (rotated with first-day setting). 5–6 row month grid, Gregorian above, Chinese lunar below (初一… or month name 腊月/正月 on day 1). Weekdays white, Sat/Sun red, lunar dim gray / dim reddish on weekends. Adjacent-month days and their lunar text greyed (not red even on weekends). Today = red/pink rounded-rect pill with white text.

At 2x2: shrink paddings, header height, icon size (maybe 9–11dp), month text, weekday labels, cell numbers and lunar text so the FULL 5 or 6 week rows plus lunar labels fit without clipping. Hide the 6th row only when the month actually has 5 weeks (existing behavior). Keep "Set location" hint compact if location is missing (don't let it shove the times off-screen).

## Implementation notes for Codex
- Kotlin / RemoteViews only, same project, no new modules unless needed.
- Prefer a dedicated 2x2 layout (e.g. widget_tiny.xml or a tightened widget_small) rather than only shrinking fonts on the 4x4 layout. Update LayoutSize thresholds and reservedHeight so rowHeight at ~110dp still leaves room for lunar text (do not use the current "hide if rowHeight < 30" rule at 2x2; if a threshold remains, it must be justified and must not trigger at 2x2 on the tested densities).
- Include ~110x110 (and maybe 110x180, 180x110) in the API 31+ size map, plus the existing medium/large sizes. Pre-31 fallback should also render a compact layout when min width/height are ~2 cells.
- Update or add unit tests if you introduce size-selection / reserved-height / visibility logic that can be tested on the JVM (e.g. which layout is chosen at 110x110 vs 250x260, and that lunar visibility is true at 2x2). Existing lunar / sunrise / grid tests must still pass.
- If Android SDK / JDK 17 already exist: JAVA_HOME=~/Android/jdk-17, ANDROID_HOME=~/Android/Sdk. Project may use GRADLE_USER_HOME and ANDROID_USER_HOME under .work/ (see README). Do not reinstall the SDK if it's already there. Stop gradle daemons and emulators when done.
- README: document 2x2 as a supported size, default placement size, how to resize, and any density caveats.
- Commit on local main, do not push. Save build evidence (tests, lint, APK path+sha256, screenshot paths) to docs/build_evidence.txt (append or rewrite a section for this change).
- Do not leave claude, codex, agy, gradle, qemu, emulator, or adb processes running.
