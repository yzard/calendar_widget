# Calendar Widget v4 – 2x2 Lunar Readability (visual only)

This spec is a delta on `../v2/DESIGN_2X2.md`. Layout, size classes, chrome, the today pill, and the English headers **do not change**.

**Decision: change contrast only at 2x2. Do not change the lunar size at 110 dp or 96 dp.** The fit math in §2 shows that the most the lunar text could grow there is 0.25–0.32 dp, which is under 1 device px. The 96 dp 6-row case has no room at all. All of the visible gain comes from the four color changes in §1. A lunar size cap change for roomy Tiny boxes is optional (§3).

Mockups: `preview_lunar.html`. The PNGs are rendered with headless Chrome at device px (k = 2.625 cover, 2.25 inner, both assumed):

| File | Content |
|---|---|
| `preview_lunar-2x2.png` | 110×110, Dec 2026 (5 rows), before / after |
| `preview_lunar-6row.png` | 110×110, Jan 2027 (6-row stress), before / after |
| `preview_lunar-96.png` | 96×96 Dec (5 rows, Tiny) and 96×96 Jan (6 rows, Micro), before / after |
| `preview_lunar-zoom.png` | 110×110 Dec at ×6, for inspection |
| `preview_lunar-inner.png` | inner 2x2 150×140: before / colors only / colors + optional lunMax 7.0 |
| `preview_lunar-all.png` | full page |

## 1. Colors (`res/values/resources.xml`)

Background `#0B0B0D`. Contrast uses the WCAG 2.x formula.

| Resource | Role | Before | **After** | Contrast before → after |
|---|---|---|---|---|
| `cw_lunar` | in-month weekday lunar | `#8E8E93` | **`#A8A8AD`** | 6.03 → **8.31** : 1 |
| `cw_lunar_weekend` | in-month Sat/Sun lunar | `#B8524C` | **`#D2675F`** | 4.07 → **5.47** : 1 (hue 3° → 4°, still red) |
| `cw_dim_lunar` | adjacent-month lunar | `#343437` | **`#46464A`** | 1.58 → **2.09** : 1 |
| `cw_today_lunar` | lunar inside today pill | `#D9FFFFFF` (85%) | **`#F2FFFFFF`** (95%) | 3.00 → **3.41** : 1 vs pill `#F2455C` |

The following colors do not change: `cw_text #FFFFFF` (19.7:1), `cw_weekend #FF453A` (5.77:1), `cw_dim #4A4A4E` (2.23:1), and the pill `#F2455C`.

**Hierarchy check (after):**
- Adjacent lunar `#46464A` (2.09) stays **below** the adjacent number `cw_dim` (2.23), so a dimmed day never has a lunar label brighter than its number.
- Adjacent lunar is **3.97×** dimmer than in-month lunar (it was 3.81×), so the in-month/adjacent split is kept and slightly widened. It is also 2.62× dimmer than weekend lunar.
- Weekday lunar (8.31) stays far below the white number (19.7).
- Weekend lunar (5.47) is just under the weekend number (5.77) in contrast. Its saturation is 0.56 vs 1.0 and its glyphs are smaller and thinner, so it still reads as secondary (see the zoom PNG). If it looks too strong on the device, the fallback is `#CC625B` (5.12:1).
- Adjacent weekend days keep the grey dim colors. This does not change, because the `ADJACENT` role wins over `WEEKEND`.

**Scope note.** `cw_lunar` is also used outside the grid: the header `--:--` placeholder, the "Set location" hint (all classes), and the agenda's lunar, primary, and secondary text (`widget_agenda.xml`, `AgendaViews.kt`). All of these are also secondary text on `#0B0B0D`, so the brighter grey is consistent there. If any change outside the grid is unwanted, add a new `cw_cell_lunar #A8A8AD` and use it only for `ColorRole.WEEKDAY` in `WidgetViews.cell()`. The other three colors are used only by grid cells.

The colors apply to every size class. Larger classes have more room, but the same colors keep the hierarchy there too.

## 2. Size: fit math at 110 dp and 96 dp (no change recommended)

The formulas are unchanged from v2 §4 (`CellMetrics`): `inner = (h − reserved)/rows`, `colW = (w − 2·pad)/7 − 1`, `number = clamp(min(.52·inner, colW/1.2), 6, 11)`, `lunar = clamp(min(.36·inner, colW/2.1), 4.5, 6.5)`, and `fits ⇔ 1.17·(number + lunar) − 0.75 ≤ inner`. "Max lunar" is the largest lunar size that still fits at that number size, `(inner + 0.75)/1.17 − number`.

| w×h | rows | class | inner | number | lunar now | stack | slack dp (px @2.625) | max lunar (headroom) |
|---|---|---|---|---|---|---|---|---|
| 110×110 | 5 | Tiny | 15.200 | 7.904 | 5.472 | 14.900 | +0.300 (0.79) | 5.728 (+0.26) |
| 110×110 | 6 | Tiny | 12.667 | 6.587 | 4.560 | 12.292 | +0.375 (0.98) | 4.881 (+0.32) |
| 96×96 (or 110×96) | 5 | Tiny | 12.400 | 6.448 | 4.500 (floor) | 12.059 | +0.341 (0.89) | 4.791 (+0.29) |
| 96×96 (or 110×96) | 6 | **Micro** | 11.500 | 6.000 (floor) | 4.500 (floor) | 11.535 | **−0.035 (−0.09)** | 4.470 (**none**) |
| 104×112 cover | 5 | Tiny | 15.600 | 8.112 | 5.616 | 15.312 | +0.288 (0.76) | 5.862 (+0.25) |
| 100×98 | 6 | Micro | 11.833 | 6.153 | 4.500 (floor) | 11.714 | +0.119 (0.31) | 4.602 (+0.10) |

Why no size bump:
1. **96 dp, 6 rows is already at the edge.** Both the number and the lunar text are at their floors (6 / 4.5 dp), and the stack is already 0.035 dp (0.09 px) over the row. This is pre-existing, and since it is under a pixel it does not clip visibly. Any increase here, including raising the 4.5 floor, would clip. Do not touch the Micro values.
2. **The Tiny lunar ratio `b` cannot rise in a way you could see.** At `b = 0.38`, 110×110 5-row gets lunar 5.776 and stack 15.256 > 15.2: **it clips by 0.056 dp**, and the cover at 104×112 clips by 0.066 dp. At `b = 0.37`, everything fits, but the gain is +0.15 dp (0.4 px), which you cannot see, and the slack drops to 0.11–0.12 dp.
3. **The remaining slack is a rounding budget.** Each TextView height is rounded to whole px from the font metrics, and the −0.75 dp overlap becomes about −2 px. That can add up to about 1 px (0.38 dp) per cell. The 0.30–0.38 dp of slack at 110 dp is what absorbs that rounding. Using it to gain 0.3 dp of glyph size is not worth the risk of clipping.

So at 2x2 the lunar sizes stay at **5.47 dp (5 rows) and 4.56 dp (6 rows) at 110 dp, and 4.5 dp at 96 dp**. The change is contrast only.

## 3. Optional: Tiny `lunMax` 6.5 → 7.0 (roomy Tiny only)

This change affects only Tiny boxes where `.36·inner` and `colW/2.1` both exceed 6.5, that is inner ≥ 18.1 dp and colW ≥ 13.7 dp. Examples are the assumed inner-screen 2x2 (150×140), and possibly 5-row Tiny split months if they are that roomy (not checked here). It **never changes the 110 dp, 104 dp, or 96 dp cases** (their lunar is 4.5–5.6). Micro stays at 6.5.

| w×h | rows | lunar before → after | stack | slack |
|---|---|---|---|---|
| 150×140 | 5 | 6.50 → **7.00** | 20.31 ≤ 21.20 | +0.89 dp (2.0 px @2.25) ✓ |
| 150×140 | 6 | 6.36 → 6.36 (cap not reached) | 17.44 ≤ 17.67 | +0.23 ✓ unchanged |

Fit is guaranteed by construction: lunar = 7 needs inner ≥ 19.44, and the stack at the worst case (number 11, lunar 7) is 20.31, which is ≤ inner whenever the number is capped (inner ≥ 21.15). When the number is not capped, the stack is 0.6084·inner + 7.44 ≤ inner for inner ≥ 19.0. Width is still limited by `colW/2.1` and by `colW/3.1` for 3-character labels. **Ship this only if the device complaint is about the inner screen.** The cover-screen 2x2 does not benefit.

## 4. Implementation checklist (for the implementer; no Kotlin in this doc)
- `resources.xml`: replace the four color values in §1. No layout, dimension, or size-class changes are needed.
- Optional §3: Tiny `maxLunar` 6.5 → 7.0 in `LayoutSize.TINY`. Leave MICRO as it is.
- On the Z Fold 8, check: cover 2x2 Dec 2026 and Jan 2027 (6 rows), an under-sized 2x2 if the launcher allows it, today pill legibility, and that adjacent lunar is visibly dimmer than in-month lunar but can be read up close. Check at minimum brightness and with "Extra dim" off.
