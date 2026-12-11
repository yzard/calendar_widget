# Settings layout + widget typography (visual)

Work ONLY under ~/dev/calendar_widget/docs/design/v5/. Do not edit Kotlin, Gradle, production res, or size-selection rules. The user reviewed the current widget layout and likes it; do not redesign the calendar grid itself except typography for the new month/weekday labels and the hide-sun / hide-lunar cases.

Existing settings is a vertical stack (radio group for week start, buttons below labels). Change it to: EACH row has the title on the LEFT and the control on the RIGHT, on the SAME row. Never wrap the button or dropdown onto the next line. Dark theme consistent with the app (#0B0B0D).

Rows / controls (top to bottom, suggest spacing, text sizes, dropdown/button styles, how a long Chinese title + control still fits on a Fold cover ~narrow width ~360-400dp and on inner):

1. Language — right-side dropdown: English | 中文. This is the widget's OWN language, independent of the system language. Settings copy AND all localizable widget copy follow it. Month and weekday labels also follow it (formats below).

2. First day of the week — keep Sunday / Monday / Saturday (and Chinese labels 星期日 / 星期一 / 星期六 or similar when Language is 中文), but ONE row with a right-side dropdown, not radios that drop to the next line.

3. Sunrise and sunset — the right side of this row is a button that opens this app's system Location Permission screen (the app's location permission page in system settings, ACTION_APPLICATION_DETAILS_SETTINGS or the more specific location permission screen if a public API exists; document the intended target). Button label e.g. "Location" / "位置权限".

4. Right next to that Sunrise and sunset / Location Permission group, add an option to hide sunrise and sunset on the widget. Prefer a same-row or immediately following single row: "Hide sunrise and sunset" with a switch on the right. When hidden, the top-left month must still display normally and the header must not leave a blank gap on the right (month can use the full header width, or stay left-aligned with no empty sun column).

5. Today's events — calendar-permission button on the RIGHT of the SAME row, not below. Label e.g. "Calendar" / "日历权限" or "Allow access" / "允许访问". Status can be a subtle subtitle if needed, but the button must stay on the title row.

6. Hide lunar dates — a row with a switch on the right. When hidden, the widget shows only Gregorian day numbers and those numbers become larger (give concrete size guidance per class, especially Tiny/Micro 2x2 and 4x2 left pane).

If Settings already has explanatory text (scope, location status, background location hint, calendar rationale), place it as secondary text under the relevant row without pushing the control to the next line.

Empty state in the 2x4 agenda pane: if the no-permission state currently stacks "Allow access" under the text, move the chip/button to the RIGHT of that line when it fits; if the pane is too narrow, keep it tappable and unclipped (specify a fallback, e.g. shrink text or keep a compact chip on the same row).

## Widget month and weekday labels (Language setting; stop using DEC and Su Mo)

- English month: full name in all caps, e.g. DECEMBER, not DEC.
- Chinese month: 十二月 (and 一月…十一月; 十二月 for December).
- English weekdays: MON, TUE, WED, THU, FRI, SAT, SUN (three letters, all caps). First column still follows First day of week.
- Chinese weekdays: 一、二、三、四、五、六、日 (specify whether to include the enumeration comma "、" in the header or just 一 二 三 四 五 六 日 as seven column labels; recommend the compact seven-column form without commas so they fit).
- At narrow 2x2, still show the FULL month name (DECEMBER / 十二月). If space is tight, tighten type size or letter-spacing. Do not truncate to DEC. Do not wrap the month onto a second line in a way that squeezes out the weekday header. When sunrise/sunset is visible, the month shares the header with the sun times; when hidden, the month has the full width. Give concrete font sizes (dp, not sp) for Tiny/Micro 2x2, and for DECEMBER vs 十二月 (Chinese is shorter). Handle the longest English name, SEPTEMBER.

Also specify typography when lunar is hidden (larger Gregorian numbers, still no clipping in 6-row 2x2).

Produce:
1) docs/design/v5/DESIGN_SETTINGS.md — layout spec, row anatomy, hide-sun header behavior, hide-lunar number sizes, month/weekday typography tables.
2) docs/design/v5/preview_settings.html — Settings screen (English and 中文), plus widget mockups: EN 2x2 with DECEMBER and sun times; EN 2x2 with sunrise hidden; EN 2x2 with lunar hidden (larger numbers); ZH 2x2 with 十二月 and 日一二…; a 4x2 split if useful; 6-row DECEMBER stress.
3) PNG screenshots via headless Chrome if available.

Be concise but precise. No Kotlin.
