# Calendar Widget v6 – Single-row sunrise | sunset (header typography)

This spec is a delta on `../v5/DESIGN_SETTINGS.md` §3–4 (full month names, month size rule, hide sun) and `../v2/DESIGN_2X2.md` §3 and §5.3 (header chrome and tree). **These do not change:** size classes, header heights, padding and insets, reserved heights, cell math, `moGap`, the v5 month caps and `moMin`, and the v5 "Set location" hint rule.

Mockups: `preview_sun_row.html`. Its ENGINE block (`sunLayout()`) is the reference implementation, and the tables below come from running it under node. Each caption shows the mode, the sizes, the fit sum, and the widths the browser actually rendered. A DOM check also asserts that the month is not clipped, that the month does not overlap the sun group, and that no time is clipped. All 27 mockups pass. Widget PNGs use k = 2.625 px/dp (cover) and 2.25 (inner screen), both assumed.

| File | Content |
|---|---|
| `preview_sun_row-4x4.png` | Large 344×352 DECEMBER row · Large 十二月 row · Medium 250 十二月 12h row · Medium 250 DECEMBER 24h and 12h (stacked fallback) |
| `preview_sun_row-4x2.png` | inner 4x2 320×150 EN 12h row (left pane) · 250×110 十二月 24h row · 250×110 DECEMBER 12h stacked |
| `preview_sun_row-2x2.png` | inner 2x2 150×140 SEPTEMBER and 十二月 row · 110 and cover 104×112 十二月 24h row · 110 DECEMBER, cover SEPTEMBER, 110 十二月 12h stacked |
| `preview_sun_row-hidden.png` | sun hidden: 2x2 and 4x4, DECEMBER and 十二月 |
| `preview_sun_row-stress.png` | `11:59 AM \| 12:00 PM`, `上午11:59 \| 下午12:00`, no location |
| `preview_sun_row-zoom.png` | 2x2 row vs stacked at ×6 |
| `preview_sun_row-all.png` | full page |

Font note: the same as v5. Fit math uses Roboto Medium advance widths, with bold estimated as medium × 1.04 and CJK as 1 em. The rendered widths in the captions match the math to within 0.05 dp. On a device, measure with `Paint.measureText` (v5 §3.4).

---

## 1. Anatomy

```
header (height per class; paddingHorizontal = inset)
├─ month_label   width 0 / weight 1, bold, maxLines 1, ellipsize none, center_vertical|start
└─ sun_box       wrap_content, marginStart = moGap, center_vertical        GONE when the sun is hidden
    ├─ location_hint                                    (v5 §3.5, unchanged)
    ├─ sun_row   horizontal, center_vertical             ← v6, mode = ROW
    │   [ic_sunrise][it][sunrise_time] [pair] [ic_sunset][it][sunset_time]
    └─ sun_stack v2/v5 two-line column, unchanged        ← mode = STACKED (fallback)
```
- Exactly one of `sun_row` or `sun_stack` is VISIBLE. The group stays right-aligned because `month_label` takes the weight.
- In the row, sunrise is on the left and sunset is on the right. Each icon is centered vertically on its time's line box. The row is centered vertically in the header. The v5 column stays top-aligned, as it is today.
- `pair` is a plain gap with no divider. The two different icons (arrow up, arrow down) already separate the times.

## 2. Sizes per class (dp)

`t` = time text size (Roboto Medium). Icon size = `floor_0.5(1.3·t)`, a square box. `it` = icon→time gap. `pair` = gap between the end of the sunrise time and the sunset icon.

| Class | header h | **t min** (= v5 stacked) | **t max** | icon at min→max | it std / tight | pair std / tight | **moRow** (month floor in row mode) |
|---|---|---|---|---|---|---|---|
| Micro | 13 | 6.5 | 8 | 8 → 10 | 1 / 0.5 | 3 / 2 | 8.5 |
| Tiny (2x2) | 16 | 7 | 9.5 | 9 → 12 | 1.5 / 1 | 4 / 2.5 | 9.5 |
| Small | 22 | 9 | 12 | 11.5 → 15.5 | 2 / 1.5 | 6 / 4 | 12 |
| Medium (4x4) | 44 | 13 | 17 | 16.5 → 22 | 4 / 2.5 | 12 / 8 | 17 |
| Large | 56 | 15 | 20 | 19.5 → 26 | 5 / 3 | 14 / 10 | 20 |

- **t min = the v5 stacked size.** In row mode, the times are never smaller than they are today, and the icons are never smaller either (row icon at t min ≥ v5 icon: 8/9, 8/9, 10/11.5, 16/16.5, 19/19.5). Above t min, both grow.
- **Vertical fit:** the line box at t max (1.17·t) and the icon at t max both fit inside the header at every class. For example, Tiny 11.1 and 12 fit in 16, and Micro 9.4 and 10 fit in 13.
- **moRow** = `max(v5 moMin, ceil_0.5(1.3 · t min))`. In row mode the month stays at least 1.3× the time type, so the title still reads as the title. It is also never below the v5 minimum.

## 3. Rule (mode, then sizes)

```
hdrInner = w − padL − padR − 2·inset                (split: the left pane is the h×h widget, unchanged)
tw       = measure(sunrise) + measure(sunset) @1dp, medium      (the real formatted strings, §5)
G(t,g)   = 2·icon(t) + 2·it[g] + pair[g] + t·tw                  (row group width)
eL       = measure(LONGEST[lang] @1dp, bold)      LONGEST = SEPTEMBER (en) / 十二月 (zh, 3 em)
cap      = v5 month cap for the class and language

for g in [standard, tight]:                          // step 1: smallest type; step 2: tighter spacing
    moL = min(cap, floor_0.5((hdrInner − moGap − G(tMin,g)) / eL))
    if moL ≥ moRow:                                  // ROW
        t = tMin; while t+0.5 ≤ tMax and moL·eL + moGap + G(t+0.5,g) ≤ hdrInner: t += 0.5
        month size = min(cap, floor_0.5((hdrInner − moGap − G(t,g)) / measure(title)))
        return ROW(t, icon(t), g)
return STACKED                                       // step 3: the v5 column and v5 sizes, unchanged
```

**Fit test (every frame, ROW or STACKED):**
`measure(month @ size, bold) + moGap + sunGroupWidth (+ hintW) ≤ hdrInner`.
Here `sunGroupWidth` is `G(t,g)` in ROW mode and `icon + sunGap + max(time widths)·t` in STACKED mode.

**Fallback threshold:** stack when, even with the times at **t min** and the **tight** gaps, the row would push the language's **longest month** below **moRow**.

Notes:
- **The mode is decided with the longest month, not the current one.** A widget therefore does not switch between ROW and STACKED from month to month. The month's size still varies by title, as in v5. The time size `t` also uses the longest month, so it stays the same all year.
- **The month comes first.** The times grow above t min only into width that the longest month cannot use, because it has already reached its cap. A row never takes width the month could use, except down to moRow.
- The order matches the brief: first shrink the type (start at the smallest type, t min), then tighten the spacing, then stack. The tight gaps are tried only after the standard gaps fail.
- **Never truncate.** `maxLines=1` and `ellipsize=none` apply to the month and to both times. The rule above guarantees that the measured widths fit. The v5 tracking guard (`size < moMin`) still applies only to the STACKED path, as in v5.
- No location: the times are `--:--`, and the same rule runs with those widths. After that, the v5 §3.5 hint rule applies unchanged inside the chosen mode. In ROW mode the hint is centered vertically.

## 4. Results (dp)

Square boxes have 5 rows. Times are `7:04 AM | 4:29 PM`, `上午7:04 | 下午4:29`, and `07:04 | 16:29`. The table shows `row t/icon` (T = tight gaps) or `stack`, then the month size.

| Box | class | hdrInner | SEPTEMBER 12h | DECEMBER 12h | DECEMBER 24h | 十二月 12h | 十二月 24h |
|---|---|---|---|---|---|---|---|
| 96×96 (6 rows) | Micro | 86 | stack · 8.5 | stack · 9.5 | stack · 10 | stack · 9 | **row 6.5/8 · 9** |
| cover 104×112 | Tiny | 90 | stack · 8.5 | stack · 9.5 | stack · 11 | stack · 11 | **row 7/9 T · 9.5** |
| **110×110** (and 4x2 left pane) | Tiny | 96 | stack · 9.5 | stack · 10.5 | stack · 12 | stack · 11 | **row 7/9 · 10.5** |
| inner 150×140 | Tiny | 136 | **row 7/9 T · 9.5** | **row 7/9 T · 10.5** | **row 7/9 · 12** | **row 8.5/11 · 11** | **row 9.5/12 · 11** |
| 3x3 180 | Small | 158 | stack · 16 | stack · 16 | **row 9/11.5 · 14** | **row 9.5/12 · 14.5** | **row 12/15.5 · 14.5** |
| **4x4 250** | Medium | 218 | stack · 23.5 | stack · 26 | stack · 29 | **row 13/16.5 · 17.5** | **row 14/18 · 27** |
| 4x4 290×300 | Medium | 258 | **row 13/16.5 T · 18** | **row 13/16.5 T · 19.5** | **row 13/16.5 · 24.5** | **row 14/18 · 27** | **row 17/22 · 27** |
| **4x4 344×352** | Large | 304 | **row 15/19.5 · 20** | **row 15/19.5 · 22.5** | **row 15/19.5 · 29** | **row 16/20.5 · 34** | **row 20/26 · 34** |
| 5x5 390×400 | Large | 350 | **row 15/19.5 · 28** | **row 15/19.5 · 31** | **row 15/19.5 · 37.5** | **row 20/26 · 34** | **row 20/26 · 34** |

Widths at which ROW starts (square widgets). Each class starts with STACKED at its lower edge, because the larger class chrome takes the gained width:

| Language and format | Tiny | Small | Medium | Large |
|---|---|---|---|---|
| EN 12h (`7:04 AM`) | ≥ 149 | ≥ 195 | ≥ 284 | ≥ 334 |
| EN 24h | ≥ 132 | ≥ 173 | ≥ 253 | always |
| 中文 12h (`上午7:04`) | ≥ 124 | always | always | always |
| 中文 24h | ≥ 104 (Micro 96 too) | always | always | always |
| EN, widest 12h (`11:59 AM \| 12:00 PM`) | ≥ 156 | ≥ 205 | ≥ 299 | ≥ 351 |

**Honest summary.** "Two times side by side" costs about 2× the width of the stacked column. On the nominal **2x2 (110 and 104 dp)** and the nominal **4x4 (250 dp)**, English 12h does not fit next to SEPTEMBER unless the times or the month go below today's sizes. The rule therefore keeps the stacked layout there. The row engages on the cover and nominal 2x2 for 中文 24h, on 4x2 left panes in the same cases, on the inner-screen 2x2 and 4x2 (150 dp) in all languages, and on every 4x4 ≥ 290 dp. To get a row in English at 250 dp, the times would need to be about 8.5 dp, against 13 today. That trade goes against the goal of this change, so the rule does not make it.

### 4.1 4x2 split
The month pane is the h×h widget (v3), so `hdrInner` and the result come from the h×h row of the table: 250×110 → the 110 row, and the inner-screen 320×150 → the 150 row (EN 12h ROW, t 7, tight). Only the month pane's header changes. The agenda header (`SAT 5` / `周六 5日` and the lunar date) is unaffected.

### 4.2 Stress
- `11:59 AM | 12:00 PM` on Large 344, SEPTEMBER: **stacked**, month 35. On 390: row at t 15, month 25.
- `上午11:59 | 下午12:00` on Large 344: row at t 15, month 32. On inner 150: row at t 8, month 11.
- Two-digit hours appear only at high latitudes. Because the times are measured, not assumed (as in v5), the mode can flip on the few days a year when a sunrise crosses 9:59→10:00. This is accepted. Measuring a fixed `10:00` template instead would keep the mode stable everywhere, but it would delay the row for everyone (see the last row of the start-width table).

## 5. Time strings

Use `DateFormat.getTimeFormat(localizedContext)` (v5 §2). It follows the Language setting for the AM/PM marker and its position, and the system 12/24-hour setting for the hour style. Do not build the strings by hand.

| | 12h | 24h |
|---|---|---|
| English | `7:04 AM` · `4:29 PM` · `12:00 PM` | `07:04` · `16:29` |
| 中文 | **`上午7:04`** · `下午4:29` · `上午11:59` (no space, which is what zh-CN `ah:mm` produces) | `07:04` · `16:29` |

The width check always uses the full string, including AM/PM or 上午/下午. Do not use a smaller AM/PM span: it would change the system format's look, and the fit rule does not need it.

## 6. Hide sunrise and sunset

Unchanged from v5 §4, and it covers both modes. `sun_box` is GONE (the hint, the row, and the stack go with it). Because `moGap` is `sun_box`'s `marginStart`, it disappears with it. The month uses `avail = hdrInner`, which gives the class cap: 2x2 DECEMBER 12 and 十二月 11; 4x4 250 DECEMBER 30 and 十二月 27. Nothing is reserved on the right. See `preview_sun_row-hidden.png`.

## 7. Implementation notes (no code)
- Per render, compute the mode, `t`, the icon size, and the gaps in the provider. Then set `sun_row` or `sun_stack` to VISIBLE and the other to GONE, apply `setTextViewTextSize(COMPLEX_UNIT_DIP, t)` to both times, and set the `pair` gap as `marginStart` on `ic_sunset`.
- Icon size and margins: on API 31+, use `setViewLayoutWidth/Height` and `setViewLayoutMargin` (COMPLEX_UNIT_DIP). On API 26–30 these are not remotable. Bake `icon(t min)` and the **standard** gaps into the XML, run the rule with `t` fixed at t min and with the standard gaps only (no tight step), and set only the text size. The row then starts at slightly larger widths on those versions.
- Keep `sunrise_icon`, `sunrise_time`, `sunset_icon`, and `sunset_time` as the existing ids inside `sun_row`, and give the stack its own ids (or two `<include>`s). The content descriptions stay "Sunrise" and "Sunset" (or 日出 and 日落).
- Unit tests (from the tables): (110, en, 12h) → STACKED; (110, zh, 24h) → ROW, t 7; (150, en, 12h, SEPTEMBER) → ROW tight, t 7, month 9.5; (250, zh, 12h) → ROW, t 13, month 17.5; (250, en, 12h) → STACKED; (344, en, 12h) → ROW, t 15, SEPTEMBER 20. Any sun-hidden case → month = cap.

## 8. Check on device
- On the cover 2x2 and the 4x2 left pane, in 中文 24h: `十二月` and `07:04 | 16:29` must not touch (3 dp air at 110, tight gaps at 104).
- Inner 2x2, SEPTEMBER, EN 12h: measured `SEPTEMBER` at 9.5 + 3 + group 75 must be ≤ 136.
- Switch 12h ↔ 24h and English ↔ 中文 while the widget is on the home screen. The mode must change on the next update, and nothing may clip during the change.
- Hide sun: the month must start at the left inset, and there must be no right-hand gap.
