# Calendar Widget v8 (R5): bigger text, tighter grid, lunar in the date's color

This spec changes `../v2/DESIGN_2X2.md` §3–4, `../v4/DESIGN_LUNAR.md` (lunar colors), and the `HeaderType` values from v5/v6. These stay the same: the size-class thresholds, the split rules, the header fit algorithm (with one added floor, §4.2), full month names, weekday names, language, first day of week, both hide options, tap targets, and the agenda pane.

Mockups are in `preview_tight.html`. Its ENGINE block implements every formula below. Open `?tables` to print the tables in §5.1–5.2, or `?only=<group>` to show one group. A DOM check confirms that no number, lunar label, weekday, month label, or sun time leaves its cell, its header, or the rounded card. **All 35 "after" mockups pass (46 mockups in total).** The only failure on the page is the *current* 96 dp Micro build: its 7 dp stacked sun icon sits in a 6.5 dp row.

| PNG | Content |
|---|---|
| `preview_tight-outer.png` | 2x2 zh: Fold 8 outer (272×234), current vs after · 110×110, current vs after · cover 104×112 · inner 150×140 |
| `preview_tight-en.png` | 2x2 en (DECEMBER, 12 h): outer current vs after · 110 · 104×112 · inner |
| `preview_tight-split.png` | 4x2 split: outer 560×234 zh current vs after · en after · 250×110 current vs after · cover 236×112 en |
| `preview_tight-4x4.png` | 4x4: 250 zh current vs after · 250 en · cover 303×292 · outer ≈560×490 en current vs after · zh after |
| `preview_tight-hidden.png` | Lunar hidden: outer and 110, current vs after · 96 six rows · 250 |
| `preview_tight-stress.png` | Six rows (Jan 2027): 110 current vs after · 104×112 en · 100×98 and 96 Micro · outer six rows · Jun 2028 with the three-character 闰五月 |
| `preview_tight-header.png` | DECEMBER and SEPTEMBER with 12 h times, row vs stack · 十二月 in 24 h on a row · sun hidden |

PNGs render at k = 2.625 px/dp, except the inner screen at 2.25. Roboto Regular and Medium are real. Bold is synthesized. Microsoft YaHei stands in for Noto Sans CJK.

---

## 1. What the Fold 8 photo shows

I measured `current-outer-2x2.png` (1248×1972 screenshot). The card spans x 104–579 and y 188–597, which is **476×410 px**. Three features fit the **Small** class and agree on **k ≈ 1.75 screenshot-px/dp**:

- Row pitch is 65 px. Small gives (234 − 48)/5 = 37.2 dp, which is 65.1 px.
- Column pitch is 64 px. (272 − 16)/7 = 36.6 dp, which is 64 px.
- The today pill is 58×63 px. The Small pill fills the cell minus 1.5/0.5 dp margins: 33.6×36.2 dp, which is 58.8×63.4 px.

So **the real outer 2x2 is about 272×234 dp and renders the Small class**, not Tiny. Its text is held down by the Small **caps** (number 15, lunar 9), not by space. The stack is 1.17·(15+9) = 28.1 dp in a 36.2 dp cell. That leaves 8 dp of air per row, and the number takes only 41% of the column. This is the "loose" look. The original reference (`preview.png`) has the number at about 46% of the column and almost no air between a lunar line and the next number.

Because the brief calls the outer 2x2 "taller than square", the tables also cover a tall Small case (180×215). Every size below is shown with 5 and 6 rows.

## 2. Color rule (overrides DESIGN.md §1 and v4)

In every month-grid cell, the lunar text uses **the same color as the day number**:

| Role | Number | Lunar (before) | **Lunar (after)** |
|---|---|---|---|
| Weekday | `cw_text` #FFFFFF | `cw_lunar` #A8A8AD | **`cw_text`** |
| Weekend (Sat/Sun) | `cw_weekend` #FF453A | `cw_lunar_weekend` #D2675F | **`cw_weekend`** |
| Adjacent month | `cw_dim` #4A4A4E | `cw_dim_lunar` #46464A | **`cw_dim`** |
| Today (on #F2455C pill) | `cw_text` | `cw_today_lunar` #F2FFFFFF | **`cw_text`** |

In `WidgetViews.cell()`, replace the `(numberColor, lunarColor)` pair with one color, `color = when (role) { TODAY, WEEKDAY -> cw_text; WEEKEND -> cw_weekend; ADJACENT -> cw_dim }`, and apply it to both TextViews. Remove `cw_lunar_weekend`, `cw_dim_lunar`, and `cw_today_lunar` from the grid. Keep `cw_lunar` (#A8A8AD) for non-grid grey text only: `--:--`, the "Set location" hint, agenda times, and "All day". The weekday header stays white in all 7 columns.

Adjacent lunar text at #4A4A4E is now as dim as the adjacent numbers (about 2:1 on #0B0B0D). That follows the brief: adjacent days are context, not content.

## 3. Grid chrome per class (dp; before → **after**)

`reserved = padT + header + weekdayRow + gap + padB`

| | Micro | Tiny (2x2 ≈110, 4x2 pane) | Small (outer 2x2) | Medium (4x4 ≈250) | Large (≥310×320) |
|---|---|---|---|---|---|
| Padding L/T/R/B (`sidePadding` = L) | 4/4/4/3 → **4/4/4/3** | 5/5/5/4 → **4/4/4/3** | 8/8/8/6 → **7/7/7/5** | 12/14/12/10 → **10/10/10/8** | 16/18/16/14 → **14/14/14/12** |
| Header height | 13 → **13** | 16 → **17** | 22 → **22** | 44 → **38** | 56 → **48** |
| Header inset (L/R) | 1 | 2 | 3 | 4 | 4 (all unchanged) |
| Weekday row height | 7 → **7** | 8 → **8** | 11 → **13** | 22 → **18** | 26 → **22** |
| Gap weekday→grid | 0 → **0** | 1 → **0** | 1 → **0** | 2 → **0** | 4 → **2** |
| **reservedHeight** | 27 → **27** | 34 → **32** | 48 → **47** | 92 → **74** | 118 → **98** |
| Cell margin H / V (`marginH`/`marginV`) | .5/0 → **.5/0** | .5/0 → **.25/0** | 1.5/.5 → **1/0** | 2/1 → **1.5/.5** | 2/1 → **2/.5** |
| Lunar `marginTop` (overlap) | −0.75 → **−0.18·N** | −0.75 → **−0.18·N** | 0 → **−0.12·N** | 0 → **−0.12·N** | +1 px pad → **−0.12·N** (remove the 1 px `setViewPadding`) |
| Number `letterSpacing` | 0 → **−0.03** | 0 → **−0.03** | 0 → **−0.03** | 0 → **−0.03** | 0 → **−0.03** |
| Lunar `letterSpacing` | 0 → **−0.02** | same | same | same | same |
| Today pill | hug r4 | hug r4 | fill r7 | fill r10 | fill r12 (all unchanged) |
| Compact card radius | 13 | 13 | system | system | system (unchanged) |

The split layouts (`widget_split_micro/tiny/small.xml`) use the same padding as their class: tiny 5/5/4 → **4/4/3**, small 8/8/6 → **7/7/5**. Micro does not change. The gutters do not change (9 / 9 / 14).

**Why the overlap is safe.** Digits have no descenders, so the bottom 0.244 em of the number's line box is empty. A CJK glyph's ink starts about 0.08 em below the top of a Roboto-metric line box (with `fallbackLineSpacing=false`, as in v2 §5.2). The visible gap between a number and its lunar text is (0.244 − o)·N + 0.08·L: **compact 0.064N + 0.08L ≈ 1.0 dp (2.6 px at 110)**, and **non-compact 0.124N + 0.08L ≈ 3.6 dp on the outer 2x2**. Nothing touches. In the reference image, the lunar text sits just as tight.

**Setting the overlap.** On API 31+, call `setViewLayoutMargin(R.id.cell_lunar, MARGIN_TOP, -o * N, COMPLEX_UNIT_DIP)` for each cell. Before API 31, use static XML values: `widget_cell_tiny.xml` `layout_marginTop="-1.25dp"` (0.18 × 7), `widget_cell_small.xml` `-2dp`, `widget_cell.xml` `-2.5dp`. Pre-31 builds then fall back to these values and the fit still holds, because the overlap only adds space.

## 4. Header text (dp, `HeaderType`; before → **after**)

| | Micro | Tiny | Small | Medium | Large |
|---|---|---|---|---|---|
| Month cap `en` | 10 → **11** | 12 → **14** | 16 → **18** | 30 → **32** | 38 → **40** |
| Month cap `zh` | 9 → **10.5** | 11 → **13.5** | 14.5 → **17** | 27 → **29** | 34 → **36** |
| Month `minimum` | 7 | 7.5 | 10 | 16 | 20 (unchanged) |
| Month line box 1.17·cap ≤ header | 12.9 ≤ 13 | 16.4 ≤ 17 | 21.1 ≤ 22 | 37.4 ≤ 38 | 46.8 ≤ 48 |
| Sun text `sun` (stack, and row start) | 6.5 → **6.5** | 7 → **7.5** | 9 → **9.4** | 13 → **14** | 15 → **16** |
| Sun row max `sunMax` | 8 → **9** | 9.5 → **11** | 12 → **14** | 17 → **19** | 20 → **22** |
| Stacked icon `stackIcon` | 7 → **6.5** | 8 → **8** | 10 → **11** | 16 → **17** | 19 → **19** |
| Stacked row height (XML) | 6.5 | 8 → **8.5** | 11 | wrap, +2 | wrap, +3 |
| Weekday cap `weekday` | 6 → **6** | 6.5 → **6.8** | 8.5 → **10.5** | 13 → **14.5** | 15 → **17** |
| Gaps (`gap`, `standard`, `tight`), `hint` | unchanged | unchanged | unchanged | unchanged | unchanged |

### 4.1 Weekday size
Set `letterSpacing` to **−0.03** for all weekday labels: change `WidgetText.Weekday` to −0.03, and `.Compact` from −0.025 to −0.03. The widest English label (Roboto Medium) measures 2.276 em, or 2.186 em with −0.03 tracking. In `bindMonthHeader`, change the English weekday divisors from `2.201` (compact) and `2.276` to **`2.186`**, so the formulas become `(column − 1) / 2.186` and `(column − 2) / 2.186`. Chinese stays `column − 1`, capped by the class value.

### 4.2 Row vs stack: one added floor
In `HeaderFit.selectRow`, change the row's month minimum to
`minimum = max(type.minimum, ceil(1.3·sun·2)/2, floor(0.8·cap·2)/2)`.
On a row, the month may shrink to no less than 80% of its cap. Below that, the stack is used, and the full month name gets the space. Without this floor, the larger sun text would make the month **smaller** than it is today: 4x4 303×292 DECEMBER went from 21.5 to 20.5, and 110 十二月 24 h went from 10.5 to 10. With the floor, no month label shrinks, and the 4x4 header goes back to the reference's large month above stacked times (DECEMBER 32). The SEPTEMBER fit loop and the `ScaleXSpan` fallback stay as they are. SEPTEMBER always stays on one line, at 7.5 dp at 96, 9 dp at 104, 10 dp at 110, and 18 dp on the outer 2x2.

All text in the header line boxes fits its row. Exceptions, where only empty ascent or descent space overhangs (no ink): Micro stacked sun (6.5 text in a 6.5 row; unchanged from today), and Tiny stacked sun (7.5 text, 8.78 box in an 8.5 row: 0.14 dp at the top and bottom, against more than 1.5 dp of empty space). Center both stacked TextViews (`gravity="center_vertical"`).

## 5. Cell typography (`CellMetrics`, `COMPLEX_UNIT_DIP`)

```
innerH = (h − reserved) / rows − 2·marginV          // as today
colW   = (w − 2·sidePadding) / 7 − 2·marginH        // as today
inner  = innerH − 0.25                              // px-rounding slack for two line boxes
pp     = compact ? 1 : 0                            // hug pill keeps ≥ 0.5 dp each side

lunar shown:
  N = min( inner / (1.17 − o + 1.17·r),  (colW − pp) / 1.10,  numCap )
  L = min( r·N,  (colW − pp) / 1.96 )
  if L < 4.5:  L = 4.5;  N = min(N, (inner − 1.17·4.5) / (1.17 − o))
  N = max(N, 6)
  L3 (3-char, e.g. 闰五月) = min(L, (colW − pp) / 2.94)
  lunar marginTop = −o·N
  fits ⇔ (1.17 − o)·N + 1.17·L ≤ inner      // true by construction
lunar hidden:
  N = max( min( (compact ? .80 : .68)·inner, (colW − pp)/1.10, hideCap ), 6 )
```

`1.10` covers "30" in bold at −0.03 tracking (measured 1.137 em − 0.06 = 1.08 em). `1.96` covers two CJK characters at −0.02 tracking. When the lunar text is hidden, set the lunar `marginTop` to 0 (the view is GONE anyway).

| Class | r = L/N | o | inner coefficient for N | numCap (`maxNumber`) | lunar cap (`maxLunar` = r·numCap) | hideCap |
|---|---|---|---|---|---|---|
| Micro | **0.70** | **0.18** | 1/1.809 = **0.553** | 11 → **12** | 6.5 → **8.4** | 13 → **15** |
| Tiny | **0.70** | **0.18** | 1/1.809 = **0.553** | 11 → **14** | 6.5 → **9.8** | 13 → **15** |
| Small | **0.60** | **0.12** | 1/1.752 = **0.571** | 15 → **24** | 9 → **14.4** | 18 → **28** |
| Medium | 0.60 | 0.12 | 0.571 | 20 → **28** | 10 → **16.8** | 24 → **34** |
| Large | 0.60 | 0.12 | 0.571 | 25 → **34** | 12 → **20.4** | 30 → **40** |

(Before: N = 0.52/0.48·innerH, L = 0.36/0.30·innerH, width /1.2 and /2.1, overlap −0.75 for compact only.)

Compact today pill (`WidgetViews.cell`): `textWidth = hide ? 1.10·N : max(1.10·N, 0.98·L·len)`. Change `textHeight` to `hide ? 1.17·N : (1.17 − 0.18)·N + 1.17·L`. The clamps stay at side ≤ 1 and vertical ≤ 0.5.

**Micro threshold.** Use Micro when `(h − TINY.reservedHeight) / rows < 12.5` (was 11.54 with reserved 34). With reserved 32, a 6-row month goes to Micro below h = 107 and a 5-row month below h = 94.5. In both cases Micro gives the larger number.

### 5.1 Fit table: lunar shown (before → after, dp; slack = inner − stack)

| case | rows | class b→a | rowH b→a | colW b→a | number b→a | lunar b→a | stack ≤ innerH (after) | slack | hide-lunar number b→a |
|---|---|---|---|---|---|---|---|---|---|
| 110×110 | 5 | tiny→tiny | 15.20→15.60 | 13.29→14.07 | 7.90→**8.49** (+7%) | 5.47→**5.94** (+9%) | 15.35 ≤ 15.60 | 0.25 | 9.56→**11.88** |
| 110×110 | 6 | tiny→tiny | 12.67→13.00 | 13.29→14.07 | 6.59→**7.05** (+7%) | 4.56→**4.93** (+8%) | 12.75 ≤ 13.00 | 0.25 | 9.50→**10.20** |
| 96×96 | 5 | tiny→tiny | 12.40→12.80 | 11.29→12.07 | 6.45→**6.94** (+8%) | 4.50→**4.86** (+8%) | 12.55 ≤ 12.80 | 0.25 | 7.87→**10.04** |
| 96×96 | 6 | micro→micro | 11.50→11.50 | 11.57→11.57 | 6.00→**6.05** (+1%) | 4.50→**4.50** (+0%) | 11.25 ≤ 11.50 | 0.25 | 8.11→**9.00** |
| 100×98 | 5 | tiny→tiny | 12.80→13.20 | 11.86→12.64 | 6.66→**7.16** (+8%) | 4.61→**5.01** (+9%) | 12.95 ≤ 13.20 | 0.25 | 8.35→**10.36** |
| 100×98 | 6 | micro→micro | 11.83→11.83 | 12.14→12.14 | 6.15→**6.38** (+4%) | 4.50→**4.50** (+0%) | 11.58 ≤ 11.83 | 0.25 | 8.60→**9.27** |
| cover 104×112 | 5 | tiny→tiny | 15.60→16.00 | 12.43→13.21 | 8.11→**8.71** (+7%) | 5.62→**6.09** (+9%) | 15.75 ≤ 16.00 | 0.25 | 8.84→**11.10** |
| cover 104×112 | 6 | tiny→tiny | 13.00→13.33 | 12.43→13.21 | 6.76→**7.23** (+7%) | 4.68→**5.06** (+8%) | 13.08 ≤ 13.33 | 0.25 | 8.84→**10.47** |
| inner 2x2 150×140 | 5 | tiny→tiny | 21.20→21.60 | 19.00→19.79 | 11.00→**11.80** (+7%) | 6.50→**8.26** (+27%) | 21.35 ≤ 21.60 | 0.25 | 13.00→**15.00** |
| inner 2x2 150×140 | 6 | tiny→tiny | 17.67→18.00 | 19.00→19.79 | 9.19→**9.81** (+7%) | 6.36→**6.87** (+8%) | 17.75 ≤ 18.00 | 0.25 | 13.00→**14.20** |
| **outer 2x2 272×234** | 5 | small→small | 37.20→37.40 | 33.57→34.86 | 15.00→**21.20** (+41%) | 9.00→**12.72** (+41%) | 37.15 ≤ 37.40 | 0.25 | 18.00→**25.26** |
| **outer 2x2 272×234** | 6 | small→small | 31.00→31.17 | 33.57→34.86 | 14.40→**17.65** (+23%) | 9.00→**10.59** (+18%) | 30.92 ≤ 31.17 | 0.25 | 18.00→**21.02** |
| tall 2x2 180×215 | 5 | small→small | 33.40→33.60 | 20.43→21.71 | 15.00→**19.04** (+27%) | 9.00→**11.08** (+23%) | 32.95 ≤ 33.60 | 0.65 | 17.02→**19.74** |
| tall 2x2 180×215 | 6 | small→small | 27.83→28.00 | 20.43→21.71 | 12.88→**15.84** (+23%) | 8.05→**9.50** (+18%) | 27.75 ≤ 28.00 | 0.25 | 16.10→**18.87** |
| 4x2 pane 250×110 | 5 | tiny→tiny | 15.20→15.60 | 13.29→14.07 | 7.90→**8.49** (+7%) | 5.47→**5.94** (+9%) | 15.35 ≤ 15.60 | 0.25 | 9.56→**11.88** |
| 4x2 pane 250×110 | 6 | tiny→tiny | 12.67→13.00 | 13.29→14.07 | 6.59→**7.05** (+7%) | 4.56→**4.93** (+8%) | 12.75 ≤ 13.00 | 0.25 | 9.50→**10.20** |
| 4x2 pane cover 236×112 | 5 | tiny→tiny | 15.60→16.00 | 13.57→14.36 | 8.11→**8.71** (+7%) | 5.62→**6.09** (+9%) | 15.75 ≤ 16.00 | 0.25 | 9.81→**12.14** |
| 4x2 pane cover 236×112 | 6 | tiny→tiny | 13.00→13.33 | 13.57→14.36 | 6.76→**7.23** (+7%) | 4.68→**5.06** (+8%) | 13.08 ≤ 13.33 | 0.25 | 9.75→**10.47** |
| **4x2 pane outer 560×234** | 5 | small→small | 37.20→37.40 | 28.14→29.43 | 15.00→**21.20** (+41%) | 9.00→**12.72** (+41%) | 37.15 ≤ 37.40 | 0.25 | 18.00→**25.26** |
| **4x2 pane outer 560×234** | 6 | small→small | 31.00→31.17 | 28.14→29.43 | 14.40→**17.65** (+23%) | 9.00→**10.59** (+18%) | 30.92 ≤ 31.17 | 0.25 | 18.00→**21.02** |
| 4x4 250×250 | 5 | medium→medium | 31.60→35.20 | 28.29→29.86 | 14.21→**19.38** (+36%) | 8.88→**11.63** (+31%) | 33.95 ≤ 34.20 | 0.25 | 17.76→**23.09** |
| 4x4 250×250 | 6 | medium→medium | 26.33→29.33 | 28.29→29.86 | 11.68→**16.03** (+37%) | 7.30→**9.62** (+32%) | 28.08 ≤ 28.33 | 0.25 | 14.60→**19.10** |
| 4x4 cover 303×292 | 5 | medium→medium | 40.00→43.60 | 35.86→37.43 | 18.24→**24.17** (+33%) | 10.00→**14.50** (+45%) | 42.35 ≤ 42.60 | 0.25 | 22.80→**28.80** |
| 4x4 cover 303×292 | 6 | medium→medium | 33.33→36.33 | 35.86→37.43 | 15.04→**20.02** (+33%) | 9.40→**12.01** (+28%) | 35.08 ≤ 35.33 | 0.25 | 18.80→**23.86** |
| 4x4 outer ≈560×490 | 5 | large→large | 74.40→78.40 | 71.43→72.00 | 25.00→**34.00** (+36%) | 12.00→**20.40** (+70%) | 59.57 ≤ 77.40 | 17.83 | 30.00→**40.00** |
| 4x4 outer ≈560×490 | 6 | large→large | 62.00→65.33 | 71.43→72.00 | 25.00→**34.00** (+36%) | 12.00→**20.40** (+70%) | 59.57 ≤ 64.33 | 4.77 | 30.00→**40.00** |
| 4x4 344×352 | 5 | large→large | 46.80→50.80 | 40.57→41.14 | 21.50→**28.28** (+32%) | 12.00→**16.97** (+41%) | 49.55 ≤ 49.80 | 0.25 | 26.88→**33.69** |
| 4x4 344×352 | 6 | large→large | 39.00→42.33 | 40.57→41.14 | 17.76→**23.45** (+32%) | 11.10→**14.07** (+27%) | 41.08 ≤ 41.33 | 0.25 | 22.20→**27.94** |

The 4x2 left pane is square (pane width = h − 2·side), so its cell math matches an h×h month. The outer 4x2 and 4x4 sizes are scaled from the measured 2x2 (2×272 = 544, plus gaps), so they are about 560×234 and 560×490. On the outer 4x4, the caps decide the size. 34/78 = 0.44 of the row matches the reference's 0.41, so the remaining air is intended.

### 5.2 Header table (5 rows, 12 h unless "h24")

| case | title / clock | class | month b→a | sun b→a | weekday b→a |
|---|---|---|---|---|---|
| 110 | 十二月 zh12 | tiny | 11→**13.5** | stack 7→**stack 7.5** | 6.5→**6.8** |
| 110 | 十二月 h24 | tiny | 10.5→**11** | row 7→**row 7.5** | 6.5→**6.8** |
| 110 | DECEMBER en12 | tiny | 11→**11** | stack 7→**stack 7.5** | 6.0→**6.2** |
| 110 | SEPTEMBER en12 | tiny | 10→**10** | stack 7→**stack 7.5** | 6.0→**6.2** |
| cover 104×112 | 十二月 zh12 | tiny | 11→**13.5** | stack 7→**stack 7.5** | 6.5→**6.8** |
| cover 104×112 | 十二月 h24 | tiny | 9.5→**13.5** | row 7→**stack 7.5** | 6.5→**6.8** |
| cover 104×112 | DECEMBER en12 | tiny | 9.5→**9.5** | stack 7→**stack 7.5** | 5.6→**5.8** |
| cover 104×112 | SEPTEMBER en12 | tiny | 9→**9** | stack 7→**stack 7.5** | 5.6→**5.8** |
| 96 | DECEMBER en12 | tiny | 8→**8** | stack 7→**stack 7.5** | 5.1→**5.2** |
| 96 | SEPTEMBER en12 | tiny | 7.5→**7.5** | stack 7→**stack 7.5** | 5.1→**5.2** |
| inner 150×140 | 十二月 zh12 | tiny | 11→**13.5** | row 8.5→**row 8** | 6.5→**6.8** |
| inner 150×140 | 十二月 h24 | tiny | 11→**13.5** | row 9.5→**row 11** | 6.5→**6.8** |
| inner 150×140 | DECEMBER en12 | tiny | 10.5→**14** | row 7→**stack 7.5** | 6.5→**6.8** |
| **outer 272×234** | 十二月 zh12 | small | 14.5→**17** | row 12→**row 14.4** | 8.5→**10.5** |
| **outer 272×234** | DECEMBER en12 | small | 16→**18** | row 12→**row 13.4** | 8.5→**10.5** |
| **outer 272×234** | SEPTEMBER en12 | small | 16→**18** | row 12→**row 13.4** | 8.5→**10.5** |
| 4x4 250 | 十二月 zh12 | medium | 17.5→**29** | row 13→**stack 14** | 13→**14.5** |
| 4x4 250 | DECEMBER en12 | medium | 27→**27** | stack 13→**stack 14** | 13→**14.1** |
| 4x4 303×292 | DECEMBER en12 | medium | 21.5→**32** | row 13→**stack 14** | 13→**14.5** |
| 4x4 303×292 | 十二月 h24 | medium | 27→**29** | row 17→**row 19** | 13→**14.5** |
| 4x4 outer 560×490 | DECEMBER en12 | large | 38→**40** | row 20→**row 22** | 15→**17** |

(The full set of 32 rows is printed by `preview_tight.html?tables`. The sun row size is the result of the 0.5-step growth loop, measured with the browser's Roboto Medium. On a device, `HeaderFit` measures again with the real fonts.)

## 6. Honest limits

- **The large gain is on the real outer 2x2 and above: +41% numbers and lunar at 272×234, and +31–45% on every 4x4.** The bottleneck there was the caps, and the caps can go up.
- **At the nominal 110 dp floor, the gain is +7–9%** (number 7.9 → 8.5, lunar 5.5 → 5.9). Five rows of number plus lunar must fit in 110 − 32 = 78 dp. The gain comes only from 2 dp less chrome and the number/lunar overlap, while the header text also grows. In a 6-row month at 96 dp (Micro), lunar text stays at the 4.5 dp floor and the number gains 1%. That size is already as full as it can get. Showing the lunar text in white still makes it much easier to read than before, even at the same size.
- **English weekday labels at 2x2 grow by only 0.1–0.2 dp.** Three-letter names fill the 14 dp column. Weekday names must not change, so this is accepted.
- **The inner 2x2 zh 12 h sun row goes from 8.5 to 8 dp** because the month label gets 2.5 dp larger. This is the only header text that shrinks.
- I could not verify these sizes on a physical device. The k = 1.75 photo measurement and the Fold 8 outer 4x2/4x4 sizes are inferences (§1). Before tuning further, log `OPTION_APPWIDGET_SIZES` on the device.

## 7. Implementer checklist (no behavior change outside typography and color)

1. `LayoutSize`: set the new `reservedHeight`, `sidePadding`, `marginH`, `marginV`, `maxNumber`, and `maxLunar` (§3, §5). Add `ratio` (0.70/0.60) and `overlap` (0.18/0.12). Change the Micro threshold to 12.5.
2. `CellMetrics`: apply the formula in §5 and the hide-lunar caps (15/15/28/34/40). Expose `overlap = o·N`.
3. `WidgetViews.cell`: use one color (§2), set the lunar `marginTop = −overlap` on API 31+, update the compact pill `textWidth`/`textHeight`, and remove the Large 1 px lunar padding.
4. `HeaderType`: set the new caps, `sun`, `sunMax`, `stackIcon`, and `weekday` (§4). In `selectRow`, add the 0.8·cap floor. In `bindMonthHeader`, use the weekday divisor 2.186.
5. XML: in `widget_micro/tiny/small/medium/large.xml`, set the padding, header height, weekday row height, its `marginBottom` (the gap), stacked row heights (Tiny 8.5), the default `textSize` values (the cap values), and the icon sizes. In `widget_split_*.xml`, set the padding. In the `widget_cell*.xml` files, set the margins, the lunar `marginTop` fallback, and `letterSpacing` (number −0.03, lunar −0.02). In `resources.xml`, set the weekday styles' `letterSpacing` to −0.03.
6. Tests: update the expected `reservedHeight` and sizes in `WidgetLayoutTest`, and assert that `(1.17 − o)·N + 1.17·L ≤ innerHeight` for every case in §5.1. On a device, recheck the outer 2x2, the 6-row 2x2, and 96 dp.
