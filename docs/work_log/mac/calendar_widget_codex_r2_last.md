Full report: [REPORT.md](/Users/zyin/dev/calendar_widget_verify_r2/REPORT.md).

One confirmed bug on both displays: tapping the month calendar reopens Google Calendar’s previous Day view instead of Month. Repro steps and screenshots included.

26 tests and lint passed. Both displays split at 4×2, not 2×4. Today’s count matches: 0 events. Overflow remains untested.

Folded state, Chinese language, and Sunday restored; READ_CALENDAR left granted. No source changes or pushes.