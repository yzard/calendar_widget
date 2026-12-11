# R5: bigger text, tighter grid, same color for lunar and Gregorian

Work ONLY under ~/dev/calendar_widget/docs/design/v8/ for the design pass (Claude). Do not edit production Kotlin yet.

## Visual goal
Look closer to the ORIGINAL reference from the start of the project:
  docs/design/preview.png
  docs/design/DESIGN.md
  docs/design/preview.html
The original feels denser: large bold day numbers, lunar tucked tightly under them, compact header, little wasted air in the cells.

The CURRENT 2x2 on the real Galaxy Z Fold 8 outer/cover screen (Chinese) is:
  docs/design/v8/current-outer-2x2.png
  (full home-screen photo; the calendar widget is the top-left dark card, 十二月, 上午7:05 / 下午5:32, today is the 5th with a pink pill, lunar is a lighter grey than the numbers, and the grid looks loose/sparse).

Goal: bigger text + tighter grid than the current Fold 8 2x2, without overflowing the rounded card. New color rule below overrides the original grey lunar palette (the original used grey lunar; the user now wants SAME color as the Gregorian number).

## Required typography / color / spacing changes
1. Lunar and Gregorian dates on the SAME day use the SAME color. Drop the separate grey lunar palette for grid cells (cw_lunar, cw_dim_lunar, cw_lunar_weekend, cw_today_lunar as cell colors).
   - Weekdays: both use primary white (cw_text).
   - Weekends: both use red (cw_weekend) — Gregorian number AND lunar text.
   - Adjacent-month days: dim both with the same dim color (cw_dim).
   - Today highlighted cell: both use the same color (white / cw_text on the pink pill is fine).
   Secondary greys may remain for non-grid UI (agenda "All day", location "--:--", settings notes). Do not use a distinct lunar color in the month grid.

2. Tighten spacing in the month grid, vertical AND horizontal: letter spacing, line spacing between number and lunar (the current tiny cell has layout_marginTop="-0.75dp" on lunar), cell padding, and row and column gaps (LayoutSize.marginH / marginV, sidePadding, reserved header heights if shrinking chrome helps the grid).

3. Enlarge ALL text: month label (十二月 / DECEMBER), sunrise/sunset times, weekday header (日一二… / SUN MON…), day numbers, and lunar text. Nothing may be truncated; no key info may be pushed outside the rounded card. Must hold up at:
   - 2x2 (especially Fold cover / ~110dp and the real outer-screen 2x2 which is taller than square)
   - 4x2 split (left pane is the compact month)
   - 4x4
   When lunar is hidden, day numbers can grow even larger (existing hide-lunar path).
   Re-check a 6-row month at the smallest size (e.g. Jan or a 6-week span at 96–110 dp). Use autosize or a size-class fallback (already have Micro/Tiny and HeaderFit shrinking) so text never clips. Longest English month SEPTEMBER must still fit on one line; do not revert to DEC.

Keep reserved header / weekday row as small as needed so the grid can grow, but do not clip the header either. Single-row sun times still apply when they fit; stacked fallback remains if the full month name plus times cannot sit on one row.

## Behavior unchanged
十二月 / DECEMBER, weekday names, language and first day of week, hide sunrise/sunset and hide lunar, no date header in the split's right agenda pane, settings auto-save, tap to open Google Calendar, size-selection/split rules (4x2 splits, 2x2/4x4 month-only).

## Deliverable
docs/design/v8/DESIGN_TIGHT.md — concrete before/after values in dp (padding, margins, letter-spacing, number/lunar size ratios and caps per class, header/weekday sizes, reservedHeight). Fit math for 5-row and 6-row at 110, 96, cover ~2x2, 4x2 left pane, and 4x4. Hide-lunar number sizes.
docs/design/v8/preview_tight.html + PNGs via headless Chrome: 2x2 zh (before-like current vs after), 2x2 en, 4x2 split zh/en, 4x4 zh/en, 2x2 lunar-hidden, 6-row 2x2 stress, DECEMBER + 12h sun row/stack as needed.

Be precise. No Kotlin in the design pass.
