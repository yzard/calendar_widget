# Calendar Widget v3 – 2x4 Split (month | today) Visual Spec

This spec extends `../DESIGN.md` and `../v2/DESIGN_2X2.md`. The v2 month rules (classes, chrome, cell typography, lunar fit, today pill) **do not change**. v3 adds one thing: on wide, short sizes, the **same provider** shows the month in a left pane and today's events in a right pane.

Mockups: `preview_2x4.html`. Its `splitSpec()` holds the numbers from this document, and it reuses the v2 `spec()` without changes. Add `?taps` to the URL to outline the tap targets. Dec 5 2026 (Sat), Sunday first, New York 7:04 AM / 4:29 PM. Screenshots are rendered at device pixels (k = 2.625 for the cover, 2.25 for the inner screen). The Fold cell sizes are **assumed**, as in v2.

| File | Content |
|---|---|
| `preview_2x4-2x4.png` | 2x4 (250×110) with 8 events: 2 all-day, 6 timed → 5 rows + "+3 more" |
| `preview_2x4-states.png` | no events today · permission not granted · no calendars |
| `preview_2x4-compare.png` | 2x2 month-only · 3x2 month-only · 2x4 split with 5 events (all fit, no overflow) |
| `preview_2x4-fold.png` | cover 2x4 (236×112) · inner 2x4 (330×140, 8 events, all fit) |
| `preview_2x4-roomy.png` | 6x3 (390×180) roomy split · 5x3 (320×180) stays month-only |
| `preview_2x4-zoom.png` | 2x4 at ×5, for inspection only |
| `preview_2x4-all.png` | full page |

Font note: the same as v2. Microsoft YaHei stands in for Noto Sans CJK, and bold Roboto is synthesized.

---

## 1. Principle

**The left pane is the h×h month widget.** Take a split widget that is w×h. Its left pane draws exactly what v2 draws for a month-only widget of **h×h**: the same class (Micro/Tiny/Small), padding, header, weekday row, grid, cell sizes, pill, and lunar text. At 2x4 (250×110), the left pane is pixel for pixel the 2x2 (110×110) calendar, minus its right padding. The only new code is the gutter and the agenda pane. Nothing in the month spec forks.

## 2. Geometry

```
┌───────────────────────────────────────────────────────────────┐  bg_widget, radius = cw_radius
│ padL                                                     padR │  padding = month class of h×h (Tiny 5/5/5/4)
│ ┌── month pane ──────┐ g0 │ g2 ┌── agenda pane ─────────────┐ │
│ │ DEC       ↑ 7:04 AM│    ┆    │ SAT 5             十月廿七  │ │  header row: same height as the month header
│ │           ↓ 4:29 PM│    ┆    │ ▌All day  Mom's birthday   │ │
│ │ Su Mo Tu We Th Fr Sa    ┆    │ ▌8:30 AM  Run · Hudson Ri… │ │  rows, fixed height
│ │ …grid…             │    ┆    │ …                          │ │
│ │                    │    ┆    │   +3 more                  │ │
│ └────────────────────┘    ┆    └────────────────────────────┘ │
└───────────────────────────────────────────────────────────────┘
   calW = h − padL − padR    G = g0 + 0.5 + g2    agW = w − h − G
```

| | **Micro** split | **Tiny** split (2x4) | **Small** split ("roomy") |
|---|---|---|---|
| Month class of h×h | Micro | Tiny | Small |
| Card padding L/T/R/B | 4/4/4/3 | **5/5/5/4** | 8/8/8/6 |
| Month pane width `calW` | h − 8 | **h − 10** | h − 16 |
| Divider `g0` / width / `g2` | 4 / 0.5 / 4.5 | **4 / 0.5 / 4.5** | 6 / 0.5 / 7.5 |
| Gutter G | 9 | **9** | 14 |
| Divider vertical inset (top/bottom) | 2 | **2** | 3 |
| Agenda width `agW` | w − h − 9 | **w − h − 9** | w − h − 14 |

The divider is asymmetric on purpose. The Sa column already has a cell margin (0.5 in Tiny, 1.5 in Small), so the visible gap from the Sa pill edge to the divider (4.5 / 7.5) equals the gap from the divider to the agenda pips.

Worked values (the console table / captions in `preview_2x4.html`):

| Size | w×h | Month pane | Month class | number / lunar dp | agW | List H | Rows fit (no more / with more) |
|---|---|---|---|---|---|---|---|
| 2x4 nominal | 250×110 | 100×101 | tiny | 7.90 / 5.47 | **131** | 83 | 6 / 5 |
| cover 2x4 (assumed) | 236×112 | 102×103 | tiny | 8.11 / 5.62 | 115 | 85 | 6 / 5 |
| inner 2x4 (assumed) | 330×140 | 130×131 | tiny | 11.0 / 6.5 | 181 | 113 | 8 / 7 |
| 6x3 roomy | 390×180 | 164×166 | small | 12.19 / 7.62 | 196 | 141 | 7 / 6 |

## 3. Size selection

Evaluate this for each reported `SizeF` (w, h), before the v2 classifier:

```
if h ≥ 250                               → MONTH_ONLY            (4x4 and taller)
C   = v2 class of (h, h, rows)            // Micro | Tiny | Small (h < 250 never gives Medium)
G   = 9 if C ∈ {Micro, Tiny} else 14
agW = w − h − G
split ⇔ agW ≥ 100  (C = Micro/Tiny)      ⇔ w ≥ h + 109
        agW ≥ 140  (C = Small)           ⇔ w ≥ h + 154
else                                      → MONTH_ONLY (v2 classifier on w×h)
```

| Cells | Example w×h | Result | Why |
|---|---|---|---|
| 2x2 | 110×110 | month (Tiny) | agW < 0 |
| 3x2 | 180×110 | month (Tiny) | agW 61 |
| inner 3x2 (assumed) | 240×140 | month (Tiny) | agW 91 < 100 |
| **4x2 ("2x4")** | **250×110** | **split, Tiny** | agW 131 |
| cover 4x2 (assumed) | 236×112 | split, Tiny | agW 115 |
| under-sized 4x2 | 230×100 | split, Tiny (Micro if 6 rows) | agW 121 |
| 5x2 / 6x2 | 320×110 / 390×110 | split, Tiny (wider agenda) | |
| 2x3, 2x4 portrait | 110×180, 110×250 | month (Tiny) | narrow |
| 3x3, 4x3 | 180×180, 250×180 | month (Small) | agW < 0 / 56 |
| 5x3 | 320×180 | month (Small) | agW 126 < 140 |
| 6x3 | 390×180 | **roomy split, Small** | agW 196 |
| 4x4, 5x5, wide 5x4 | h ≥ 250 | month | rule 1 |

The roomy split needs 140 instead of 100. At 5x3 the month pane is 166 dp wide and the agenda would be only 126 dp. The Small text (11.5 dp titles) would then truncate after about 12 characters, and a large month looks better there. Portrait 2x4 (110×250) stays month-only. A stacked month-over-agenda layout is out of scope for v3.

Suggested unit tests: `(250,110)`, `(236,112)`, `(230,100)`, `(330,140)`, `(390,180)` → split. `(110,110)`, `(180,110)`, `(240,140)`, `(250,180)`, `(320,180)`, `(250,250)`, `(110,250)` → month-only.

## 4. Agenda pane (all dp, `COMPLEX_UNIT_DIP`; no sp, for the same reasons as v2 §3)

| | **Micro** | **Tiny (2x4)** | **Small (roomy)** |
|---|---|---|---|
| Header height | 13 | **16** | 22 |
| Header date "SAT 5" (bold) | 10 | **12** | 16 |
| Header lunar "十月廿七" (regular, `cw_lunar`) | 6 | **7** | 9 |
| Gap header→list | 1.5 | **2** | 3 |
| **Row height** (fixed) | 12 | **13** | 20 |
| Pip w × h, radius | 2×8, r1 | **2.5×9, r1.25** | 3×13, r1.5 |
| Pip→time gap | 3 | **3.5** | 5 |
| Time text (medium) | 7 | **7.5** | 9.5 |
| Time column width (fixed) | 33 | **36** | 45 |
| Time→title gap | 2.5 | **3** | 4 |
| Title (regular) | 8.5 | **9** | 11.5 |
| "+N more" row height / text (medium) | 9 / 7 | **10 / 7.5** | 13 / 9.5 |
| Empty primary / secondary | 8.5 / 6.5 | **9 / 7** | 11.5 / 9 |
| Chip height / text | 12 / 7 | **14 / 8** | 20 / 10 |

### 4.1 Header
- The header has the same height as the month header and is top-aligned with it. "DEC" and "SAT 5" share a top line and a size.
- Left: **`SAT`** in `cw_today_bg` (#F2455C, the pill color, which ties it to the today cell), one space, then **`5`** in `cw_text`. Bold, `maxLines=1`. Use the locale weekday abbreviation (`EEE`), uppercased. This can be one TextView with a `ForegroundColorSpan`, which is legal in `setTextViewText`.
- Right: today's full lunar date (lunar month name + day, for example `十月廿七`; on lunar day 1 show only the month name, for example `冬月`), `cw_lunar`, top-aligned like the sunrise row. Mark it `GONE` if agW < 110 (narrow cover sizes are tight; at 115 it still fits: SAT 5 ≈ 26 + 十月廿七 ≈ 28).
- The header is shown in **every** state (events, empty, denied, no calendars).

### 4.2 Event row (`widget_event_row_{micro,tiny,small}.xml`)
```
[pip]─gap─[time, fixed width, start]─gap─[title, weight 1, ellipsize end]
```
- Each row has a **fixed** height and `gravity=center_vertical`. Rows stack from the top; they are not stretched or centered. Text has `includeFontPadding=false` and `maxLines=1`. A title line box is 1.17·9 = 10.5 in a 13 row, so nothing is clipped.
- **Pip**: a rounded vertical bar (`ImageView` + `bg_event_pip` shape), tinted with `setInt(id, "setColorFilter", color)` from `Instances.DISPLAY_COLOR` with alpha forced to FF. If there is no color, use `cw_lunar`.
- **Time**: `DateFormat.getTimeFormat(ctx)`, which follows the system 12h/24h setting, in `cw_text`. The fixed width is sized for `–10:00 AM` (§4.3). In 24h the column has some slack; on API 31+ you may reduce it with `setViewLayoutWidth` (24h: 22 / 24 / 30), but that is optional.
- **All-day**: the time column reads `All day` in **`cw_lunar`** (grey). This marks all-day events, and they sort first.
- **Title**: `cw_text`, regular, `ellipsize=end`. An empty title shows `(No title)` in `cw_lunar`.
- No past/ongoing dimming in v3, because that would need a refresh at every event boundary.

Content widths at 2x4 (agW 131): 2.5 + 3.5 + 36 + 3 = 45, so the title gets **86 dp** (about 18–19 characters at 9 dp).

### 4.3 Ordering and special times
1. All-day events, and timed events that cover all of today (start ≤ 00:00 and end ≥ next 00:00), shown as `All day`. Sort by title.
2. Timed events that started before today and end today: time = `–` + end time (for example `–9:30 AM`). Sort as if they started at 00:00.
3. Timed events that start today, by start time, then end time, then title.

Exclude declined instances (`SELF_ATTENDEE_STATUS = DECLINED`) and calendars with `VISIBLE = 0`. Matching what Google Calendar shows is what users expect.

### 4.4 Overflow ("no half rows")
```
listH   = contentH − header − gap
fitAll  = min(8, ⌊listH / rowH⌋)
fitMore = min(7, ⌊(listH − moreH) / rowH⌋)
n ≤ fitAll → show n rows, no "more" row
n > fitAll → show fitMore rows + "+{n − fitMore} more"
```
- 2x4: listH 83 → 6 events fit; with 8 events show **5 + "+3 more"**.
- "+N more": `cw_lunar`, medium, left-aligned with the **time column** (start inset = pip + gap). Use a plurals string: `+%d more`.
- The cap of 8 rows bounds the RemoteViews parcel (§7).

### 4.5 Empty states (centered horizontally and vertically in the list area, nudged up by header/2 so they sit at the card's optical center)

| State | Condition | Primary (white, medium) | Secondary (`cw_lunar`) | Extra | Tap |
|---|---|---|---|---|---|
| **No permission** | `READ_CALENDAR` not granted | `See today's events` | `Calendar access is off` | chip **`Allow access`**: `cw_chip` #2C2C2E, white medium text, radius = h/2, padding H = h/2 | whole pane → in-app Settings with `EXTRA_REQUEST_CALENDAR=true`. Settings requests the permission, or opens app details if it was permanently denied. |
| **No calendars** | granted, 0 rows in `Calendars` with `VISIBLE=1` | `No calendars` | `Sync a Google account` ⏎ `to see events here` (max 2 lines) | – | Google Calendar launch intent if installed, else `Settings.ACTION_ADD_ACCOUNT` |
| **No events** | granted, calendars exist, 0 events today | `No events today` in **`cw_lunar`** (calm, not a call to action) | – | – | open the calendar at today |

The chip is the only "button" look in the widget. It is used only where the user must act.

## 5. Interaction

| Target | Compact (Micro/Tiny) | Roomy (Small) |
|---|---|---|
| Month pane (`@android:id/background`, or a `month_pane` wrapper) | **Unchanged**: open the calendar at the current month | same |
| `sun_box` without a location | Settings (unchanged) | same |
| Agenda pane (`agenda_pane`) | **one target** → `ACTION_VIEW content://com.android.calendar/time/<today 12:00 local ms>` | same, as a fallback for the header, empty space, and "+N more" |
| Event row | no own target (the row is 13 dp, and a fingertip covers about 4 rows) | **own target** → `ACTION_VIEW Events.CONTENT_URI/<eventId>` + `EXTRA_EVENT_BEGIN_TIME/END_TIME` of the instance. Use a distinct request code or data URI per row so the PendingIntents do not collapse. |
| Permission / no-calendar states | whole agenda pane, as in §4.5 | same |

Set the agenda pane's click **after** the root click, so that it overrides the root click only inside the pane. The month tap behavior does not change.

## 6. Colors

All v1 tokens stay. New tokens:

| Token | Hex | Use |
|---|---|---|
| `cw_divider` | `#2C2C2E` | Pane hairline (iOS dark `systemGray5`; it reads as a faint line on #0B0B0D, not as a bar) |
| `cw_chip` | `#2C2C2E` | "Allow access" chip background |
| (reuse) `cw_today_bg` | `#F2455C` | Weekday in the agenda header |
| (reuse) `cw_lunar` | `#8E8E93` | `All day`, header lunar, `+N more`, empty secondary, "No events today" |
| event colors | `DISPLAY_COLOR` | Pip only; titles are always white |

The background, radius (`cw_radius` / `system_app_widget_background_radius`), and `clipToOutline` are the same as the month widget.

## 7. Layout files and RemoteViews

### 7.1 Tree (`widget_split_{micro,tiny,small}.xml`)
```
@android:id/background  horizontal, padding per month class, bg_widget, clipToOutline (v31)
├─ month_pane   vertical, width 0dp, weight @integer/cw_month_weight (see below); v2 header / weekday_row / grid
├─ divider      View, width 0.5dp, match_parent, marginStart g0, marginEnd g2, marginVertical inset, bg cw_divider
└─ agenda_pane  vertical, width 0dp, weight 56
    ├─ agenda_header  height = header; [agenda_date (weight 1)] [agenda_lunar]
    ├─ agenda_list    vertical, marginTop = gap; addView(row)×shown, addView(more)
    └─ agenda_empty   vertical, gravity center, GONE unless empty state
         ├─ empty_primary   ├─ empty_secondary   └─ empty_chip
```
**Month pane width.** The width must be h − padL − padR, but RemoteViews cannot set widths before API 31.
- API 31+: `setViewLayoutWidth(R.id.month_pane, calW, COMPLEX_UNIT_DIP)` (exact). A weight would still share out the leftover space even with a non-zero width, so `cw_month_weight` is **0 in `values-v31/integers.xml`** and **44 in `values/`**. The agenda's weight 56 then takes all the rest.
- API 26–30: RemoteViews cannot set weights either, so the XML weights **44 / 56** are used as they are. At 250×110 this gives a month pane of 101.6 dp instead of 100 (≈ identical); at 330×140 it gives 137 instead of 130. **Compute `colW` from the pane width that is actually used** (calW on 31+, 0.44·(w − padL − padR − G) before 31) so the cell text always fits.

The month pane contents are the v2 month tree (header / weekday_row / grid) with **no padding of its own**. Copy them from `widget_tiny.xml` etc., or `<include>` a shared `month_body_{class}.xml`. Cells use `widget_cell_tiny` / `widget_cell_small` exactly as in v2.

### 7.2 Size map (API 31+)
- **Reported sizes present** (`OPTION_APPWIDGET_SIZES`): one `render(w, h)` per reported size, and §3 picks split or month for each. The Fold cover and inner each get their own layout.
- **Fallback keys** (the launcher picks the largest-area key that fits, else the smallest). There are **8 keys**; v2 had 7, and v3 adds 1:

| Key | Renders |
|---|---|
| 96×96 | month Micro |
| 110×110 | month Tiny (2x2) |
| 180×110 | month Tiny (3x2) |
| 110×180 | month Tiny (2x3) |
| **230×100** | **split Tiny (2x4)**: Micro month if 6 rows; agW 121 → 5 rows, or 4 + more |
| 180×180 | month Small |
| 250×250 | month Medium |
| 320×320 | month Large |

The 2x4 key is **230×100, not 250×110**. This makes it fit under-reported and cover 2x4s (such as 236×112), which would otherwise fall back to 180×110 and lose the split. For 250×110 it still beats 180×110 on area (23 000 vs 19 800). For 4x3 (250×180), 180×180 wins, so the month-only result is correct. Roomy splits are only reachable with reported sizes; in the fallback they show the Small month, which is acceptable. Parcel: 8 × 43 month views + ≤ 9 agenda views in one key.
- **API 26–30**: portrait (MIN_W, MAX_H) / landscape (MAX_W, MIN_H) → §3, unchanged.

## 8. Strings
`agenda_all_day` "All day" · `agenda_more` plurals "+%d more" · `agenda_no_title` "(No title)" · `agenda_empty` "No events today" · `agenda_no_calendars` "No calendars" · `agenda_no_calendars_hint` "Sync a Google account\nto see events here" · `agenda_perm_title` "See today's events" · `agenda_perm_hint` "Calendar access is off" · `agenda_perm_action` "Allow access".

## 9. Check on device
- The 2x4 left pane next to a real 2x2: the cell text should be identical (7.9 / 5.47 dp at 110 dp).
- `fallbackLineSpacing=false` on agenda TextViews too. A CJK event title must not grow the 13 dp row.
- Use real reported sizes for cover and inner 4x2 to confirm §3 (inner 3x2 must stay month-only).
- Test the DISPLAY_COLOR pips with the Graphite (#616161) and Grape (#8E24AA) colors against #0B0B0D; both are visible in the mockup.
