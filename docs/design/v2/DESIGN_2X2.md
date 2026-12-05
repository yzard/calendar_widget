# Calendar Widget v2 – Compact (2x2) Visual Spec

This spec extends `../DESIGN.md` (colors, drawables, and the month and lunar rules do not change). It sets the sizes that make the widget work from **2x2 (about 110×110 dp)** up to 5x5+, with **lunar text visible at every launcher size**.

Mockups: `preview_2x2.html`. A JS function `spec()` in that file builds every mockup from the numbers in this document. Screenshots are below. Each one is rendered at device pixels (k = px per dp: 2.625 for the cover, about 420 dpi; 2.25 for the inner screen). We do not know the real cell sizes on the Fold 8. The "cover" and "inner" sizes are assumptions; check them on a real device.

| File | Content |
|---|---|
| `preview_2x2-2x2.png` | 2x2 Dec 2026 · 2x2 Jan 2027 (6-row stress test) · 2x2 with no location |
| `preview_2x2-2x2-zoom.png` | 2x2 at ×6, for inspection only |
| `preview_2x2-fold.png` | narrow cover 2x2 (104×112) · wider inner 2x2 (150×140) · 100×98 micro floor with 6 rows |
| `preview_2x2-mid.png` | 3x2 · 2x3 · 3x3 |
| `preview_2x2-big.png` | 4x4 nominal 250×250 · 4x4 at 344×352 (v1 preview size) |
| `preview_2x2-5x5.png` | 5x5 on the inner screen (390×400, assumed) |
| `preview_2x2-all.png` | full page |

Font note: this machine has no Noto Sans CJK, so Microsoft YaHei stands in for it in the PNGs. Bold Roboto is synthesized. On a device, the glyph widths are similar and the vertical metrics are set by §5.2.

---

## 1. Provider info (`res/xml/month_widget.xml`)

| Attribute | Value | Why |
|---|---|---|
| `targetCellWidth` / `targetCellHeight` | **4 / 4** | Default placement on Android 12+ stays 4x4. A month grid reads best there, and 4 cells fit the cover screen's width. |
| `minWidth` / `minHeight` | **250dp / 250dp** | The same 4x4 default on pre-12 launchers (70·4−30). |
| `minResizeWidth` / `minResizeHeight` | **110dp / 110dp** | Makes **2x2 the resize floor** (70·2−30). Do not go lower: on launchers with large cells, a value under 2 cells can allow 1x1. |
| `maxResizeWidth` / `maxResizeHeight` | **omit** | Above about 5x5 the text sizes are capped (§4), so the extra space only adds air. There is nothing to protect. |
| `resizeMode` | `horizontal\|vertical` | Unchanged. |
| `initialLayout` | `@layout/widget_medium` | Unchanged (the 4x4 default). |

Launchers report a 2x2 that is often **smaller than 110 dp** (widget padding, One UI cell rounding). For that reason the layouts below are checked down to **96 dp** (§6).

## 2. Size classes

All values are dp. Pick the class from the **reported** width w and height h, checking from top to bottom:

| Class | Rule | Nominal cells |
|---|---|---|
| **Tiny** | `w < 170 \|\| h < 170` | 2x2, 2x3, 3x2, 2x4, 4x2 |
| ↳ **Micro** (Tiny variant) | Tiny, and `(h − 34) / rows < 11.54` | under-sized 2x2 (h < 103 with 6 rows, < 92 with 5 rows) |
| **Small** | `w < 240 \|\| h < 250` | 3x3, 3x4, 4x3 |
| **Medium** | `w < 310 \|\| h < 320` | 4x4 |
| **Large** | otherwise | 5x5+ and Fold inner 4x4 |

The class is set by dp, not by the cell count. A "2x2" on the inner screen can measure 150–170 dp. It still gets Tiny chrome, but the text is larger because the text comes from the row and column size (§4). The thresholds are each formula size (110/180/250/320) minus 10. This tolerance covers launchers that report a little less than the formula.

## 3. Chrome per class (dp everywhere; no sp)

`reserved = padTop + header + weekdayRow + gap + padBottom`

| | **Micro** | **Tiny (2x2)** | **Small (3x3)** | **Medium (4x4)** | **Large (5x5+)** |
|---|---|---|---|---|---|
| Padding L / T / R / B | 4/4/4/3 | **5/5/5/4** | 8/8/8/6 | 12/14/12/10 | 16/18/16/14 |
| Header height | 13 | **16** | 22 | 44 | 56 |
| Header inner inset (L/R) | 1 | 2 | 3 | 4 | 4 |
| Month label (bold) | 10 | **12** | 16 | 30 | 38 |
| Sun icon | 7 | **8** | 10 | 16 | 19 |
| Sun time text (medium) | 6.5 | **7** | 9 | 13 | 15 |
| Icon→text / row→row gap | 1 / 0 | **1.5 / 0** | 2 / 0 | 4 / 2 | 5 / 3 |
| Sun row height | 6.5 | **8** (header / 2) | 11 | wrap | wrap |
| Weekday row / text (medium) | 7 / 6 | **8 / 6.5** | 11 / 8.5 | 22 / 13 | 26 / 15 |
| Gap weekday→grid | 0 | **1** | 1 | 2 | 4 |
| **reserved** | **27** | **34** | **48** | **92** | **118** |
| Cell margin H / V | 0.5 / 0 | **0.5 / 0** | 1.5 / 0.5 | 2 / 1 | 2 / 1 |
| Number→lunar overlap (lunar `marginTop`) | −0.75 | **−0.75** | 0 | 0 | 1 (v1) |
| Today pill | hug, r 3 | **hug, r 4** | fill, r 7 | fill, r 10 | fill, r 12 |
| Location hint | 5.5, 2 lines | **6, 2 lines** | 7.5, 1 line | 11, 1 line | 11, 1 line |

Use **dp for all text, the header included**. The widget has fixed bounds. Under sp, a system font scale of 1.3 turns the 30-unit Medium month label into a line about 46 dp tall, and the 44 dp header clips it. Tiny has no slack at all. (This changes v1, which used sp for the header. The grid already used dp.)

**Header width check at 2x2:** the content width is 110 − 10 − 4 = **96 dp**. "DEC" at 12 bold ≈ 23 dp. The sun column with "4:29 PM" at 7 medium is 8 + 1.5 + about 26 = 35.5 dp. Total about 59 dp, leaving about 37 dp free. In 24h mode the times are narrower. The month label keeps `layout_weight=1`, so if anything tight has to lose space, it is the label and never the times.

## 4. Cell typography (all classes, `COMPLEX_UNIT_DIP`)

```
rows   = 5 or 6 (row 6 GONE when the month has 5 weeks, unchanged)
rowH   = (h − reserved) / rows            inner = rowH − 2·marginV
colW   = (w − padL − padR) / 7 − 2·marginH
number = clamp(min(inner·a, colW/1.2), 6, numMax)
lunar  = clamp(min(inner·b, colW/2.1), 4.5, lunMax)
lunar(3-char label, e.g. 闰十月) = min(lunar, colW/3.1)
fits   ⇔ 1.17·number + 1.17·lunar − overlap ≤ inner
```

| Class | a | b | numMax | lunMax |
|---|---|---|---|---|
| Micro / Tiny | 0.52 | 0.36 | 11 | 6.5 |
| Small | 0.48 | 0.30 | 15 | 9 |
| Medium | 0.48 | 0.30 | 20 | 10 |
| Large | 0.48 | 0.30 | 25 | 12 |

1.17 is the line box of Roboto with `includeFontPadding=false`. It holds for the CJK line only when `fallbackLineSpacing=false` is set (§5.2). `colW/1.2` keeps "30" inside the column, and `colW/2.1` does the same for two CJK characters.

**Computed values** (the same output as the console table in `preview_2x2.html`):

| Mockup | w×h | rows | class | rowH | colW | number dp (px @2.625) | lunar dp (px @2.625) | stack ≤ inner |
|---|---|---|---|---|---|---|---|---|
| 2x2 | 110×110 | 5 | tiny | 15.20 | 13.29 | **7.90** (20.7) | **5.47** (14.4) | 14.90 ≤ 15.20 ✓ |
| 2x2 | 110×110 | 6 | tiny | 12.67 | 13.29 | **6.59** (17.3) | **4.56** (12.0) | 12.29 ≤ 12.67 ✓ |
| cover 2x2 | 104×112 | 5 | tiny | 15.60 | 12.43 | 8.11 | 5.62 | 15.31 ≤ 15.60 ✓ |
| inner 2x2 | 150×140 | 5 | tiny | 21.20 | 19.00 | 11.0 (24.8 @2.25) | 6.5 (14.6 @2.25) | 19.72 ≤ 21.20 ✓ |
| micro | 100×98 | 6 | micro | 11.83 | 12.14 | 6.15 | 4.50 (11.8) | 11.71 ≤ 11.83 ✓ |
| 3x2 | 180×110 | 5 | tiny | 15.20 | 23.29 | 7.90 | 5.47 | ✓ |
| 2x3 | 110×180 | 5 | tiny | 29.20 | 13.29 | 11.0 | 6.33 | ✓ |
| 3x3 | 180×180 | 5 | small | 26.40 | 20.43 | 12.19 | 7.62 | 23.18 ≤ 25.4 ✓ |
| 4x4 | 250×250 | 5 | medium | 31.60 | 28.29 | 14.21 | 8.88 | ✓ |
| 4x4 (v1 size) | 344×352 | 5 | large | 46.80 | 40.57 | 21.5 | 12 | ✓ |
| 5x5 inner | 390×400 | 5 | large | 56.40 | 47.14 | 25 | 12 | ✓ |

**Honest legibility note.** Nothing clips at 2x2, but the text is very small. At 110 dp with 5 rows, the lunar text is 5.5 dp. That is about **0.87 mm** em, or about 14 px on the cover. The day numbers are 7.9 dp (about 1.25 mm). In a 6-row month the lunar text drops to 4.6 dp (about 0.72 mm, 12 px), and that is the practical limit. Simple glyphs such as 初一, 廿三 and 十五 stay distinct at 12–14 px (see the zoom PNG), but they read up close, not at a glance. For comparison, Material's smallest text style (labelSmall) is 11 sp. Even so, shrinking text beats hiding it. The 2x2 still shows every date and every lunar label, as the brief asks. On the wider inner screen, a 2x2 gets clearly larger text (lunar 6.5 dp).

## 5. Layout structure

### 5.1 Files (new/changed resources, for the implementer)
- `widget_tiny.xml`: the same tree as `widget_small.xml`, with the Tiny chrome values from §3. Its grid inflates `widget_cell_tiny.xml`.
- `widget_micro.xml`: the same tree with Micro values. Header height cannot be set from code before API 31, so Micro needs its own layout file.
- `widget_small.xml`: retune it to the Small column (reserved 48, was 68).
- `widget_cell_tiny.xml`, used by Tiny and Micro:
```xml
<LinearLayout android:id="@+id/cell_root" android:layout_width="0dp" android:layout_height="match_parent"
    android:layout_weight="1" android:layout_marginHorizontal="0.5dp" android:gravity="center">
  <LinearLayout android:id="@+id/cell_pill" android:layout_width="wrap_content" android:layout_height="wrap_content"
      android:paddingHorizontal="1dp" android:paddingVertical="0.5dp"
      android:orientation="vertical" android:gravity="center_horizontal">
    <TextView android:id="@+id/cell_num" style="@style/WidgetText" android:textStyle="bold"
        android:fallbackLineSpacing="false" />
    <TextView android:id="@+id/cell_lunar" style="@style/WidgetText" android:layout_marginTop="-0.75dp"
        android:fallbackLineSpacing="false" />
  </LinearLayout>
</LinearLayout>
```
  For today, set the pill background on `cell_pill` with `bg_today_tiny` (radius 4dp; Micro may reuse it). The pill hugs its text, so wide 3x2/4x2 cells and tall 2x3 cells do not stretch it into a bar or column. At 2x2, two CJK characters at 5.47 dp plus 2 dp of padding come to 12.9 dp, inside colW 13.3.
- `bg_today_small.xml`, radius 7dp. Medium and Large keep `bg_today` (10) and `bg_today_large` (12). They keep the v1 behavior where the pill fills the cell.

### 5.2 `fallbackLineSpacing="false"` (required)
With targetSdk ≥ 28, a TextView whose primary font is Roboto grows its line box to the CJK fallback's metrics (Noto CJK, about 1.45 em). That would make the lunar line about 24% taller and break the 2x2 fit (6-row 2x2: 12.29 → about 13.5 dp of content in a 12.67 dp row). `fallbackLineSpacing` can be set in the XML; it is ignored before API 28. Noto CJK ink fits inside Roboto's ascent and descent, so no glyph gets cut. **Check this on the device** with a 6-row month at 2x2.

### 5.3 Tree (all classes)
```
@android:id/background  vertical, padding per class, bg_widget, clipToOutline (v31)
├─ header  (height per class, paddingHorizontal = inset)
│   ├─ month_label         width 0, weight 1, bold, maxLines 1
│   └─ sun_box             wrap_content, horizontal, gravity top
│       ├─ location_hint   GONE when there is a location (see §7)
│       └─ vertical: [ic_sunrise + sunrise_time] / [ic_sunset + sunset_time]
├─ weekday_row  (height per class, marginBottom = gap)  wd0..wd6, weight 1, centered
└─ grid  (weight 1)  row0..row5, weight 1; row5 GONE for 5-week months
```

## 6. Lunar visibility: delete `rowHeight < 30`

The current rule, `setViewVisibility(cell_lunar, if (rowHeight < 30) GONE else VISIBLE)` with SMALL reserved 68, hides the lunar text on **every** 2x2. At 110 dp that rule gives rowH = (110 − 68)/5 = 8.4 dp, so the old SMALL chrome cannot even hold the numbers. It also hides the lunar text on 3x3 (180 dp: rowH 22.4) and on 4x3. **Remove it.**

If any guard stays, it must come from the fit formula, not a fixed row height:

```
lunarVisible = 1.17·6 + 1.17·4.5 − 0.75 ≤ rowH_micro        // 11.54 dp
```

This guard can trigger only when the Micro chrome (reserved 27) is also too small. That happens when **h < 96.2 dp for a 6-row month, h < 84.7 dp for a 5-row month, or w < 81 dp** (lunar floor 4.5 × 2.1 + margins). All of those are below a 2x2 even with typical launcher padding, so lunar text is never hidden at 2x2 or above. Unit tests should assert `lunarVisible` is true for (110,110,6), (104,112,5), (100,98,6), (180,110,6), and (110,180,6).

## 7. "Set location" hint (no location)
- Times show `--:--` in `cw_placeholder`. The icons stay. Tapping `sun_box` opens settings (unchanged).
- **Tiny/Micro:** the hint is a **two-line**, right-aligned "Set / location" at 6 dp (Micro 5.5), `cw_lunar`, 2.5 dp to the left of the icons (new string `set_location_short` = `Set\nlocation`, `maxLines=2`). Width at 2x2: DEC 23 + hint about 24 + sun column with `--:--` about 28 comes to about 77 dp out of 96. Its height (2 × 7 dp) fits inside the 16 dp header.
- **Small:** one line, 7.5 dp (about 45 dp wide; Small has at least 148 dp of content width).
- **Medium/Large:** 11 dp, as in v1.
- The hint is only shown together with `--:--`, which is narrower than "7:04 AM". The hint and real times never compete for the same width.

## 8. RemoteViews size mapping
- **API 31+, reported sizes present:** keep the current approach, one `render(w,h)` per reported `SizeF`. The class and text sizes come from §2–§4 for that exact size.
- **API 31+ fallback** (no sizes reported): the launcher picks the **largest key ≤ the actual size**, and the smallest key when nothing fits. Render each key at the key's own size, so text is never too big for the real size:
  `SizeF(96,96)` → Micro, `(110,110)` → Tiny, `(180,110)` → Tiny, `(110,180)` → Tiny, `(180,180)` → Small, `(250,250)` → Medium, `(320,320)` → Large.
  The 96×96 key is there so an under-sized 2x2 does not fall back to the 110 layout and clip. That makes 7 entries × 43 nested RemoteViews. Watch the parcel size and stay at or under about 8 keys. Drop any key that duplicates a reported size.
- **API 26–30:** portrait = (MIN_WIDTH, MAX_HEIGHT), landscape = (MAX_WIDTH, MIN_HEIGHT), unchanged. Run both through the same classifier. Use 250 as the fallback for missing values (the 4x4 default).

## 9. Today pill scaling
| Class | Shape | Radius | Size |
|---|---|---|---|
| Micro/Tiny | hugs the text (`cell_pill`) | 3 / 4 | content + 1 dp H / 0.5 dp V padding; never wider than the cell |
| Small | fills the cell | 7 | cell − 1.5/0.5 margins |
| Medium | fills the cell | 10 | cell − 2/1 |
| Large | fills the cell | 12 | cell − 2/1 |

The text inside the pill is white, and the lunar text is white at 85% (unchanged).
