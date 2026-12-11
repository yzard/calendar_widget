# Follow-up addition: 2x4 split layout (month calendar + today's events)

This is IN ADDITION to the 2x2 compact work. 2x2 stays month-only and compact (lunar text visible). 2x4 is a wider size of the SAME resizable widget, not a separate app or a second AppWidgetProvider unless absolutely necessary (prefer one provider with size-based RemoteViews).

## Layout
At 2x4 (about 2 cells tall × 4 cells wide; formula 70*N-30 so roughly 250dp wide × 110dp tall, but use the actual reported SizeF):
- LEFT HALF: the same month calendar as the reference / 2x2 compact calendar (month abbrev, sunrise/sunset, weekday header, full month grid, red weekends, today highlight, lunar text under each date). It should look like the 2x2 calendar, just placed in the left pane. Do not drop lunar text.
- RIGHT HALF: a list of today's events pulled from the device calendar provider (CalendarContract), which is how Google Calendar events appear on Android once the user has synced them.

Visual (dark iOS-like card, same background/corner radius as the month widget):
- Subtle vertical divider between panes (low-contrast hairline, not a heavy bar).
- Right pane header: something short like "TODAY" or the weekday + date, compact typography consistent with the left header.
- Each event row: optional calendar color pip/dot, start time (or "All day"), event title. Timed events use the system 12h/24h format. All-day events listed first or clearly marked, then timed events in start-time order.
- Compact, readable, no mid-item clipping. If more events than fit, show as many as reasonably fit and an overflow hint ("+3 more") rather than cutting a row in half.
- Empty states:
  - Permission denied / not yet granted: short hint to open Settings and grant calendar access (tapping the right pane should open the in-app Settings / permission flow).
  - Permission granted but no events today, or no calendars synced / Google Calendar not installed: a clear empty state ("No events today" or "No calendars" as appropriate).
- Taps: left pane (the month grid) still opens Google Calendar at the current month (existing behavior). Right pane: tapping an event may open that event in the calendar app if straightforward (VIEW with event URI); otherwise tapping the agenda pane opens today's calendar. Do not break the existing month-tap behavior.

## Data
- READ_CALENDAR permission (normal permission, runtime on API 23+). Explain it in Settings and README. Request it from the Settings activity (and when adding the widget if practical). Degrade gracefully if denied.
- Query CalendarContract.Instances / Events for events that overlap "today" in the device local timezone (00:00 inclusive to next midnight exclusive). Include all-day events that fall on today (all-day is timezone-sensitive — follow Android's all-day convention, typically UTC midnight date).
- Do NOT use a Google account OAuth/API path. CalendarContract is enough for synced Google Calendar events.
- Keep query/filter logic in a pure-Kotlin / testable layer (list of event models in, today's list out) so JVM unit tests can cover: all-day vs timed, events that start yesterday and end today, events that start today and end tomorrow, events on other days excluded, timezone/day-boundary, sorting (all-day first, then start time), overflow count.
- Refresh: when the date changes (existing midnight / DATE_CHANGED / TIMEZONE_CHANGED path), after calendar permission is granted (settings save / permission result should update the widget), and at a sensible interval or via a calendar-change ContentObserver / Broadcast if practical for an App Widget (a registered observer that triggers AppWidget update is ideal; also keep a periodic refresh so it does not go stale). Do not hold a long-lived observer in a way that leaks; a manifest-registered observer or a short-lived one started from the provider / a WorkManager/Job is fine.

## Size selection
- 2x2 (and other ~square / narrow sizes such as 2x3, 3x3, 4x4 if you judge the month-only layout is better): month-only, as in the 2x2 work.
- 2x4 (wide and short: roughly width >= ~2× height, and height in the 2-cell band, e.g. w >= 240 and h < 170, or similar — document the exact rule): split month | agenda.
- Larger wide sizes (e.g. 4x4 is square so probably month-only; 2x5 or 4x2 landscape, or a wide 4x3): you may keep month-only or expand the 2x4 split (larger agenda list, slightly roomier calendar). 2x4 MUST be the split. Document the rule in README and DESIGN.
- Include a 2x4 size in the API 31+ RemoteViews size map (e.g. 250×110 or 250×180 and 110×250 if needed). Stay mindful of RemoteViews parcel size (previous design warned to stay around <=8 keys in the fallback map). Prefer using the launcher-reported OPTION_APPWIDGET_SIZES when present, and keep the fallback key set small but including a 2x4 key.

## Settings / README
- Settings already has first-day-of-week. Add a clear explanation and a button/flow to grant READ_CALENDAR (and location, already present). README: permissions, how events appear (must have a calendar account synced, usually Google Calendar), how to resize to 2x2 vs 2x4, empty states.

## Tests, build, screenshots, commit
- Unit tests: today's-event filtering (cases above) and 2x4 layout selection (e.g. 250×110 → split/agenda, 110×110 → month-only, 250×250 → month-only or documented alternative).
- ./gradlew testDebugUnitTest assembleDebug lintDebug.
- Emulator screenshots of 2x2 AND 2x4 (and ideally 4x4) on the existing calendar_cover and calendar_inner AVDs if they still exist; seed a few calendar events for today so the agenda pane is not empty in at least one shot; also one empty-state / permission-denied shot if practical. Save under docs/screenshots/ with clear names (cover-2x4.png, inner-2x4.png, plus empty/denied if taken).
- Commit to local main, do not push.
