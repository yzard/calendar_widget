# Calendar Widget – Visual Spec

iOS-like dark month widget. Reference mockup: `preview.html` / `preview.png` (Dec 2026, Sunday first, today = Sat Dec 5, medium size class). Drawables are in `drawables/` — copy them to `src/android/app/res/drawable/`.

## 1. Colors

| Token | Hex | Use |
|---|---|---|
| `cw_bg` | `#0B0B0D` | Widget background |
| `cw_text` | `#FFFFFF` | Month label, sun times, weekday header, weekday numbers |
| `cw_weekend` | `#FF453A` | Sat/Sun Gregorian numbers (iOS dark systemRed) |
| `cw_today_bg` | `#F2455C` | Today pill (red-pink, a little pinker than `cw_weekend` so it stays distinct on weekends) |
| `cw_today_text` | `#FFFFFF` | Today number |
| `cw_today_lunar` | `#D9FFFFFF` | Today lunar (white at 85%) |
| `cw_lunar` | `#8E8E93` | Lunar text under weekdays |
| `cw_lunar_weekend` | `#B8524C` | Lunar text under Sat/Sun (dim red) |
| `cw_dim` | `#4A4A4E` | Adjacent-month numbers, **including weekends** (no red) |
| `cw_dim_lunar` | `#343437` | Adjacent-month lunar text |
| `cw_sun` | `#FFB020` | Sunrise and sunset icons (baked into the vectors) |
| `cw_placeholder` | `#8E8E93` | `--:--` when there is no location |

The weekday header is white for all 7 columns, as in the screenshot. Do not add the glare band from the photo.

## 2. Shape

- Widget corner radius: **24dp** (`bg_widget.xml`). On API 31+, use `@android:dimen/system_app_widget_background_radius` (put it in `values-v31/dimens.xml` as `cw_radius`), and set `android:id="@android:id/background"` and `android:clipToOutline="true"` on the root.
- Today pill: **10dp** radius on small/medium, **12dp** on large (`bg_today.xml`; add `bg_today_large.xml` with 12dp). The pill fills the cell box minus the cell margin (`2dp` horizontal, `1dp` vertical).
- No borders, no shadows, no dividers.

## 3. Size classes

Width × height in dp are the `SizeF` breakpoints (≈ launcher cell sizes; Fold cover ≈ small, Fold inner ≈ large).

| | **Small** (~4×3) ≥ 250×180 | **Medium** (~4×4) ≥ 250×260 | **Large** (Fold inner, 5×5+) ≥ 330×340 |
|---|---|---|---|
| Widget padding (L/T/R/B) | 10/10/10/8 | 12/14/12/10 | 16/18/16/14 |
| Header height | 30 | 44 | 56 |
| Month label | 22sp, bold | 30sp, bold | 38sp, bold |
| Sun row text | 11sp, medium | 13sp, medium | 15sp, medium |
| Sun icon | 13dp | 16dp | 19dp |
| Sun row gap (icon→text / row→row) | 3 / 0 | 4 / 2 | 5 / 3 |
| Weekday header row | 18dp, 11sp semibold | 22dp, 13sp semibold | 26dp, 15sp semibold |
| Gap header→grid | 2 | 2 | 4 |
| Day number | 15sp, bold | 20sp, bold | 25sp, bold |
| Lunar text | 8sp (**hidden if row < 30dp**) | 10sp | 12sp |
| Number→lunar spacing | 0 | 0 | 1dp |
| Today pill radius | 10 | 10 | 12 |

**Rows:** the grid has 6 row containers, each `layout_weight=1`. If the month needs only 5 rows (as Dec 2026 does), set row 6 to `GONE` so the 5 rows grow and fill the space (this is what the screenshot shows). Never show an empty row.

**Line heights:** use `includeFontPadding="false"` on every TextView. Number line height ≈ 1.1 × size and lunar ≈ 1.3 × size. Center the number and lunar text vertically together in the cell (`gravity="center"` on a vertical LinearLayout).

**Fonts:** `sans-serif` (Roboto / Samsung One) for Latin. Bold = `android:textStyle="bold"`, medium = `android:fontFamily="sans-serif-medium"`. CJK lunar text uses the system fallback (Noto Sans CJK), regular weight.

**Scaling between breakpoints:** pick the largest class whose min W and min H both fit. When the actual height is between classes, scale the text by the row height:
`rowH = (H − padT − padB − header − weekdayRow − gap) / rows`
`number = clamp(rowH × 0.40, 13, 28) sp`, `lunar = clamp(rowH × 0.20, 8, 13) sp`. If `rowH < 30dp`, set the lunar TextViews to `GONE`.
Use `setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_DIP, v)` for the grid so the user's font scale cannot overflow the fixed cells. The header may use SP.

## 4. Layout

```
┌──────────────────────────────────────────┐  bg_widget, padding per class
│ DEC                        [↑☀] 7:05 AM  │  header: month left (gravity top|start),
│                            [↓☀] 5:31 PM  │  sun column right (2 rows, gravity end)
│  Su  Mo  Tu  We  Th  Fr  Sa              │  weekday row, 7 equal weights, centered
│  29  30   1   2   3   4  [5]             │  grid: 6 rows × 7 cols, weight 1 each
│ 廿一 廿二 廿三 廿四 廿五 廿六 廿七            │  (number over lunar, centered)
│  …                                       │
└──────────────────────────────────────────┘
```

- Indent the month label and the sun column by 4dp inside the widget padding so they line up with the pill edges, not the cell edges.
- Align the month label's top with the sunrise row's top. Align the sun column's right edge with the "Sa" column's pill edge.
- Lunar text: 初一…三十. On lunar day 1, show the month name instead (正月 二月 … 十月 冬月 腊月; a leap month is shown as 闰X月). Dec 9 2026 → **冬月**. Show two CJK characters; a leap month needs three, so the lunar view must allow up to three characters and use `ellipsize="none"`.
- Without a location: both time TextViews show `--:--` in `cw_placeholder`. The icons stay. A click on the sun column opens the permission/settings activity.

## 5. RemoteViews implementation

### Files
```
res/layout/widget_month.xml      root (one copy per size class: _small/_medium/_large, or a single layout with sizes set in code)
res/layout/widget_cell.xml       one day cell (inflated 42× as nested RemoteViews)
res/drawable/bg_widget.xml, bg_today.xml, ic_sunrise.xml, ic_sunset.xml
```

### widget_month.xml (structure)
```xml
<LinearLayout android:id="@android:id/background" vertical, match_parent,
              background=@drawable/bg_widget, padding per class, clipToOutline(v31)>
  <RelativeLayout android:id="@+id/header" height=@dimen/cw_header_h>
    <TextView android:id="@+id/month_label" alignParentStart, alignParentTop,
              textStyle=bold, textColor=#FFF, includeFontPadding=false, marginStart=4dp/>
    <LinearLayout android:id="@+id/sun_box" vertical, alignParentEnd, alignParentTop, marginEnd=4dp>
      <LinearLayout horizontal gravity=center_vertical>
        <ImageView android:id="@+id/ic_sunrise" src=@drawable/ic_sunrise size=@dimen/cw_sun_icon/>
        <TextView  android:id="@+id/sunrise_time" marginStart=4dp fontFamily=sans-serif-medium/>
      </LinearLayout>
      <LinearLayout horizontal gravity=center_vertical marginTop=2dp>
        <ImageView android:id="@+id/ic_sunset" src=@drawable/ic_sunset/>
        <TextView  android:id="@+id/sunset_time" marginStart=4dp/>
      </LinearLayout>
    </LinearLayout>
  </RelativeLayout>
  <LinearLayout android:id="@+id/weekday_row" horizontal height=@dimen/cw_weekday_h>
    <TextView android:id="@+id/wd0" width=0 weight=1 gravity=center .../>  … wd6
  </LinearLayout>
  <LinearLayout android:id="@+id/grid" vertical height=0 weight=1 marginTop=2dp>
    <LinearLayout android:id="@+id/row0" horizontal height=0 weight=1/>  … row5
  </LinearLayout>
</LinearLayout>
```

### widget_cell.xml
```xml
<LinearLayout android:id="@+id/cell_root" android:layout_width="0dp" android:layout_height="match_parent"
    android:layout_weight="1" android:layout_marginHorizontal="2dp" android:layout_marginVertical="1dp"
    android:orientation="vertical" android:gravity="center">
  <TextView android:id="@+id/cell_num"   textStyle=bold includeFontPadding=false maxLines=1/>
  <TextView android:id="@+id/cell_lunar" includeFontPadding=false maxLines=1/>
</LinearLayout>
```

### Fill loop (per update)
1. For each `rowR`: call `removeAllViews(rowR)`. Then, for each of the 7 cells, build `RemoteViews(pkg, R.layout.widget_cell)`, then call `setTextViewText`, `setTextColor`, and `setTextViewTextSize` on `cell_num` and `cell_lunar`. Call `addView(rowR, cell)`.
2. Today: `cell.setInt(R.id.cell_root, "setBackgroundResource", R.drawable.bg_today)`. Other cells get no background. Use the `setInt` reflection path because it is allowed on all API levels.
3. Row 5: `setViewVisibility(R.id.row5, if (rows == 6) VISIBLE else GONE)`.
4. Weekday header: set `wd0..wd6` from the first-day-of-week rotation (Su/Mo/Sa first). Weekend red applies by **actual weekday** (Sat/Sun), not by column index.
5. `setOnClickPendingIntent(android.R.id.background, openCalendar)` covers the whole widget. Override it on `sun_box` only when there is no location.

**Why nested `addView` and not 42 static ids:** one 8-line cell layout instead of about 250 lines of XML, and identical styling everywhere. The cost is small: 42 small RemoteViews per update, once a day or on resize. If one of the specific launchers has a problem with `addView`, the fallback is a generated static XML with `c0..c41`, `n0..n41`, `l0..l41` ids. Do not use a bitmap.

### Responsive
- **API 31+:** `RemoteViews(mapOf(SizeF(250f,180f) to small, SizeF(250f,260f) to medium, SizeF(330f,340f) to large))`. The launcher picks a layout. The Fold cover and inner screens get different layouts automatically.
- **API 26–30:** in `onAppWidgetOptionsChanged`, read `OPTION_APPWIDGET_MIN_WIDTH` and `OPTION_APPWIDGET_MAX_HEIGHT` (portrait), choose the class, and rebuild.
- Provider info: `resizeMode="horizontal|vertical"`, `targetCellWidth=4 targetCellHeight=4`, `minResizeWidth=180dp minResizeHeight=160dp`, `widgetCategory=home_screen`, and `previewLayout` (31+) or `previewImage` = a PNG made from `preview.png`.

### Keep it light
- Use only `LinearLayout`, `RelativeLayout`, `TextView`, and `ImageView`. No `ListView`/`GridView` collection adapters, and no RemoteViewsService.
- Use vector icons. There are no bitmaps over the binder.
- Do one full `updateAppWidget` per event (midnight, date/time/zone change, location change, resize). Do not use `partiallyUpdateAppWidget` with nested `addView`.
- Precompute all 42 `(day, lunar, colorRole, isToday)` tuples in a pure model class. The RemoteViews builder only maps roles to colors.
