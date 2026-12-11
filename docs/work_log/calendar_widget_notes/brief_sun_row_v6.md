# Header typography: single-row sunrise / sunset

Work ONLY under ~/dev/calendar_widget/docs/design/v6/. Do not edit Kotlin, Gradle, production res, docs/design/v5, or size-selection rules. A coding agent is finishing v5 in the same repo; stay out of its way.

Current widget header (v2/v5): top-right sunrise and sunset are TWO stacked lines (icon+time over icon+time), and the type is too small. The month is now a full name (DECEMBER / 十二月) sharing that header row.

Change: put sunrise and sunset on a SINGLE row:
- Sunrise icon + time on the LEFT of that group
- Sunset icon + time on the RIGHT of that group
- The whole group stays right-aligned in the header, as now
- Use the vertical space freed by unstacking, and the extra horizontal room, to make the ICONS and the TIME TYPE larger

Constraints:
- Month (full name) and the sun group must not overlap or get clipped.
- If a narrow size (especially 2x2) cannot fit side-by-side times with the full month name, first shrink the sunrise/sunset type or tighten spacing. If it still does not fit, fall back to the stacked two-line layout. Never truncate the month name or the times (including AM/PM or 上午/下午).
- When hide-sunrise-and-sunset is on, do not show this group at all; the month has the row to itself with no leftover gap.
- 12/24-hour format and AM / 上午 (or equivalent) must remain correct for the Language setting and the system time format. Give example strings: English 12h "7:04 AM", English 24h "07:04", Chinese 12h "上午7:04" or "上午 7:04" (pick one and be consistent), Chinese 24h "07:04".

Give concrete sizes (dp, not sp) per class (Micro/Tiny 2x2, Small, Medium 4x4, Large), icon sizes, gaps between icon-time and between sunrise-group and sunset-group, and a clear fit test: measured month width + gap + sun-group width <= header content width. Specify the fallback threshold (e.g. if side-by-side would force month below the v5 minimum size, stack instead). Handle the longest English month SEPTEMBER, 12h times like "12:00 PM" / "上午11:59", and 2x2 at 110dp and ~104dp cover, plus 4x2 left pane (month shares header with sun in the left pane only).

Produce:
1) docs/design/v6/DESIGN_SUN_ROW.md
2) docs/design/v6/preview_sun_row.html — mockups: 4x4 and 4x2 single-row sun; 2x2 side-by-side if it fits, and the stacked fallback if it kicks in (show both if both occur at different widths); hidden-sun state with full DECEMBER / 十二月; EN and ZH; 12h and a 24h example.
3) PNGs via headless Chrome if available.

Be concise but precise. No Kotlin.
