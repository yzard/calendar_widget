# Calendar Widget

Trace a widget change from the date or event in `src/shared/` to the rendered Android layout or tap intent in `src/android/`. Use the design revision for the affected widget size. Earlier mockups and [launch observations](docs/calendar_month_view.md) describe specific versions.

For date logic, hold the clock, locale and time zone constant and compare the same month before and after the change. Cover the relevant boundary, such as a month starting on the configured first weekday. For taps, verify the destination separately from the receiving calendar’s display mode.

Tests live in `tests/shared/` and `tests/android/`. The [Docker build](docker/Dockerfile) runs Release unit tests and lint before GitHub Actions signs the APK. Report launcher observations separately, including the widget size. If device access is unavailable, finish the applicable local checks and identify the remaining device check.
