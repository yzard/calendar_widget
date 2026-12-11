# 2x2 lunar readability (visual only)

The real Z Fold 8 shows 2x2 lunar text that is identifiable but small and low-contrast.
Current colors: cw_lunar #8E8E93, cw_lunar_weekend #B8524C, cw_dim (Gregorian adjacent) #4A4A4E, cw_dim_lunar #343437, cw_today_lunar #D9FFFFFF.
Current 2x2 typography is in docs/design/v2/DESIGN_2X2.md and CellMetrics in WidgetLayout.kt (TINY/MICRO: lunar ~0.36 of innerHeight, coerce 4.5–6.5dp).
Existing screenshots: docs/screenshots/cover-2x2.png, inner-2x2.png, cover-110dp.png, inner-110dp.png, cover-96dp.png, inner-96dp.png.

Work ONLY under ~/dev/calendar_widget/docs/design/v4/. Do not edit Kotlin, Gradle, production res, or size-selection rules.

Produce DESIGN_LUNAR.md with concrete, conservative recommendations:
- Slightly brighter lunar greys (hex) for weekday lunar, weekend lunar (still reddish, just more legible), and dim adjacent-month lunar (must stay clearly dimmer than in-month lunar, but readable).
- Optional slight size bump at Tiny/Micro (dp), with proof it still fits a 6-row month at 110dp and ~96dp without clipping or colliding with the number above. If a size bump would clip, prefer contrast-only and say so with numbers.
- Keep the overall 2x2 compact layout, today pill, and English month/weekday headers unchanged.
- HTML mockup + PNGs of 2x2 before vs after (and 110dp / 6-row stress) if headless Chrome is available.
