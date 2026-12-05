# Calendar Widget v5 – Settings layout + widget language typography (visual)

This spec is a delta on `../v2/DESIGN_2X2.md` (size classes, chrome, cell math), `../v3/DESIGN_2X4.md` (split), and `../v4/DESIGN_LUNAR.md` (lunar colors; mockups use the v4 "after" colors). **Size selection, reserved heights, header heights, and the lunar-visible cell math do not change.** New in v5:

1. Settings rows: title on the left, control on the right, on the same row.
2. Widget language setting (English | 中文), separate from the system language.
3. Month labels as full names (DECEMBER / 十二月), weekday labels as MON… / 一…, with type sizes in dp.
4. Hide sunrise and sunset: the header has no empty sun column.
5. Hide lunar dates: larger Gregorian numbers.
6. 2x4 "no permission" state: the chip sits to the right of the text.

Mockups: `preview_settings.html`. The ENGINE block in that file is the reference implementation of every formula here. The tables below come from running it under node. Add `?targets` to outline 48 dp touch targets, and `?only=<group>` to render one group. Widget PNGs are at k = 2.625 px/dp (cover, assumed). Settings PNGs are at k = 2.

| File | Content |
|---|---|
| `preview_settings-settings.png` | Settings 360 dp, English (location saved, calendar off) · 中文 (no location, calendar on, lunar hidden, Monday first) |
| `preview_settings-stress.png` | font scale 1.3, English and 中文, longest copy (background hint) · language dropdown open |
| `preview_settings-2x2.png` | 2x2 EN DECEMBER + sun · sun hidden · lunar hidden · ZH 十二月 日一二… · ZH Monday first, sun hidden · ZH sun + lunar hidden |
| `preview_settings-6row.png` | Dec 2028 (6 rows) at 110 and 96 dp, with lunar shown and hidden · SEPTEMBER on the cover 104×112 · SEPTEMBER with no location |
| `preview_settings-4x2.png` | 250×110 split with events · no permission EN (2 lines) · ZH (1 line) · cover split with sun + lunar hidden · Micro split (short chip) |
| `preview_settings-big.png` | 3x3 SEPTEMBER · 4x4 DECEMBER · 4x4 with sun + lunar hidden |
| `preview_settings-zoom.png` | 2x2 at ×6 for inspection |
| `preview_settings-all.png` | full page |

Font note: the same as v2–v4 (Microsoft YaHei stands in for Noto Sans CJK, and bold Roboto is synthesized). The fit math uses **Roboto Medium advance widths** (read with fontTools), with bold estimated as **medium × 1.04**, which is conservative. On the device, measure with `Paint.measureText` (§3.4).

---

## 1. Settings screen

### 1.1 Units
Settings is a normal Activity, so **text uses sp** (it must follow the system font scale; this is an accessibility requirement) and **everything else uses dp**. At font scale 1.0, 1 sp = 1 dp, so every number below is also its dp size. The widget keeps dp for all text (v2 §3).

### 1.2 Page
| Element | Spec |
|---|---|
| Background | `#0B0B0D` (unchanged) |
| Content | horizontal padding 16 dp. **Max width 600 dp**, centered (Fold inner screen ≈ 670+ dp wide: the rows must not stretch so far that the title and control drift apart) |
| Page title | "Calendar Widget" / "日历小组件", **28 sp / line 36**, bold, `#FFFFFF`, top margin 16 dp under the status bar inset, start inset 4 dp |
| Scope line | 14 sp / 20, `#A8A8AD`, 4 dp below the title. New strings: `settings_scope_this` "These settings apply to this widget." / "以下设置仅适用于此小组件。", `settings_scope_all` "These settings apply to all your widgets and new widgets." / "以下设置适用于所有现有和新添加的小组件。" (these replace `this_widget` / `all_widgets`, which used to sit under the week-start title) |
| Cards | `#161618`, radius 16 dp, 12 dp apart, first card 20 dp below the scope line. Rows inside one card are separated by a 1 dp `#2C2C2E` hairline, inset 16 dp at the start and 0 at the end |
| Save | full width, **48 dp** tall, radius 24, `#F2455C`, 16 sp medium white, 24 dp above it and 24 dp + nav-bar inset below it. Behavior is unchanged (it persists and finishes) |

Card grouping (top to bottom):
1. **Language** · **First day of the week**
2. **Sunrise and sunset** · **Hide sunrise and sunset** (the hide switch is the row directly below the Location row, in the same card)
3. **Today's events**
4. **Hide lunar dates**

### 1.3 Row anatomy
```
┌──────────────────────────────────────────────────────────────┐  padding 10 dp top, 16 dp sides,
│ Title (16sp/24, medium, #FFF)         ┌──────────────┐       │  bottom 10 dp (14 dp with subtitle)
│                                       │   control    │ 36 dp │  min height 56 dp
│                                       └──────────────┘       │
│ Subtitle (14sp/20, #A8A8AD), spans the FULL row width        │
│ Second paragraph (6 dp above), e.g. status or hint           │
└──────────────────────────────────────────────────────────────┘
 ◄──── title column: weight 1 ────►◄16dp►◄ control: wrap ──►
```
- **Two-column grid.** Column 1 (title) is `0dp, weight 1`. Column 2 (control) is `wrap_content` and **never wraps or moves to another line**. Gap 16 dp.
- **The control is centered vertically on the title**, not on the whole row. In ConstraintLayout: `control.top → title.top`, `control.bottom → title.bottom`. The title band is `max(title height, 36 dp)`. With a one-line title (24), the title is centered in the 36 dp control band.
- **If the row is too narrow, the title wraps** (max 3 lines) inside column 1. The control keeps its size. This is the only wrap allowed. Example from the stress PNG: at font scale 1.3, "First day of the / week" sits next to [Saturday ▾].
- **Subtitle / status / hints** go under a barrier below (title, control), 2 dp gap, and use the **full row width** (`start → parent`, `end → parent`). They never sit beside the control, so long explanations cannot push the control down, and they do not get squeezed into a narrow column.
- **Touch target:** every control is 48 dp tall (36 dp drawn plus 6 dp of insets above and below). Padding 10 dp + 36 dp + 10 dp gives the 56 dp minimum row height.
- **Control width cap:** `maxWidth = 50%` of the row content width. Labels are `maxLines=1`. A label only ellipsizes beyond that cap, which none of the current strings reach (see §1.6).

### 1.4 Controls
| Control | Spec |
|---|---|
| **Dropdown** (Language, First day) | 36 dp, radius 10, fill `#1F1F22`, 1 dp stroke `#3A3A3D`, padding 12 dp start / 6 dp end, label 14 sp/20 medium white, 20 dp chevron `#A8A8AD` 2 dp after the label. Opens a `ListPopupWindow` anchored to the control's **end**, dropping below it: `#232326`, radius 12, 8 dp vertical padding, min width 160 dp, items 48 dp tall, 16 sp, 16 dp side padding, a ✓ in `#F2455C` on the selected item |
| **Tonal button** | 36 dp, radius 18, padding 16 dp, `#2C2C2E`, 14 sp/20 medium white |
| **Accent button** (an action is needed) | the same shape with `#F2455C` fill |
| **Switch** | Material 3: track 52×32 dp. Off: track `#2C2C2E`, 2 dp outline `#636366`, thumb 16 dp `#8E8E93`. On: track `#F2455C`, thumb 24 dp white |

`#F2455C` is the widget's today pill color, reused as the app accent.

### 1.5 Rows
| # | Title EN / 中文 | Control (right) | Secondary text (under the row) |
|---|---|---|---|
| 1 | Language / 语言 | dropdown: **English \| 中文**. Each option is always shown in its own language, so a user who picked the wrong language can still find their own | "For all widgets and this screen. Your phone's language stays the same." / "用于所有小组件和本页面，不会更改手机的系统语言。" |
| 2 | First day of the week / 每周的第一天 | dropdown: Sunday · Monday · Saturday / 星期日 · 星期一 · 星期六 (existing strings) | – |
| 3 | Sunrise and sunset / 日出与日落 | button **Location / 位置权限**: accent when location is not granted, tonal otherwise | the existing status (`location_missing` / `location_searching` / `location_cached`). If background location is missing on API 29+, add `background_location` as a second paragraph |
| 4 | Hide sunrise and sunset / 隐藏日出日落 | switch | – |
| 5 | Today's events / 今日日程 | not granted: accent **Allow access / 允许访问**. Granted: tonal **Calendar / 日历权限** | `agenda_explain`, then on its own paragraph `agenda_off` / `agenda_on` |
| 6 | Hide lunar dates / 隐藏农历日期 | switch | "Show only Gregorian dates, with larger numbers." / "只显示公历日期，数字更大。" |

Removed: the `week_choices` radios, `use_location`, `app_permissions` ("Open app permissions"; row 3 and row 5 now cover it), and the separate `calendar_status` / `location_status` placement. The views still exist; they are just placed as row secondary text.

**Intent targets**
- **Location** → `Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))`. This is the app's own system page; the user then taps Permissions → Location. There is **no public intent** for the per-permission page: `android.intent.action.MANAGE_APP_PERMISSION` needs the signature permission `GRANT_RUNTIME_PERMISSIONS`. The details page is also the only place where "Allow all the time" can be chosen on API 30+, so it serves the background hint too. Keep the `LocationListener` in `onResume` so the status refreshes when the user comes back. *Optional, not in the mockups:* if location has never been requested, the first tap could show the in-app runtime dialog instead (today's `use_location` behavior). Product should decide.
- **Allow access** (calendar off) → the existing `requestCalendar()`: the runtime dialog, or app details after a permanent denial. **Calendar** (calendar on) → the same app-details intent as Location.

**Scope.** Language is **app-global**: all widgets plus the Settings screen. Week start, hide sun, and hide lunar follow the existing per-widget / all-widgets scope (`week.<id>` and `defaultWeek`, with new keys `hideSun.<id>` / `hideLunar.<id>` and their defaults). Changing the dropdown re-renders the Settings copy **immediately**. The value is persisted on Save; backing out restores the previous language.

### 1.6 Width check (Fold cover, 360–400 dp)
Content width at 360 dp: 360 − 2·16 (page) − 2·16 (row) = **296 dp**. Widths are Roboto Medium at 1 sp = 1 dp:

| Row | Title @16 | Control | Sum incl. 16 gap | at font scale 1.3 |
|---|---|---|---|---|
| First day of the week | 148.5 | [Saturday ▾] 55.7 + 40 = 95.7 | 260 ✓ | 193 + 16 + 112.4 > 296 → title wraps to 2 lines, control stays |
| Hide sunrise and sunset | 172.4 | switch 52 | 240 ✓ | 224 + 16 + 52 = 292 ✓ one line |
| Today's events | 107.6 | [Allow access] 82.5 + 32 = 114.5 | 238 ✓ | 140 + 16 + 139 = 295 ✓ |
| Sunrise and sunset | 136.8 | [Location] 54.4 + 32 = 86.4 | 239 ✓ | 2 lines |
| 每周的第一天 / 隐藏日出日落 | 96 (6 CJK em) | 星期六 ▾ ≈ 82 / switch 52 | ✓ | ✓ one line |

The mockup checks every row after layout (caption "✓ every control centered on its title, no overflow"). It passes at 360 dp for font scales 1.0 and 1.3, in both languages. At larger scales (Android 14 nonlinear scaling up to 2.0), titles wrap up to 3 lines and the 50% control cap protects the title column.

---

## 2. Widget language
- Pref `widgetLanguage` ∈ {`en`, `zh`}. **Default:** `zh` if the system locale's language is `zh`, otherwise `en`. After the first choice, it is independent of the system language.
- All widget strings (`agenda_*`, `set_location*`, `sunrise`/`sunset`, `no_calendar`) come from `createConfigurationContext(config.setLocale(chosen))`, not from the provider's default context. The month and weekday labels (§3) come from fixed tables, **not** from `Locale.getDefault()` / `TextStyle.SHORT` (today `MonthGrid` uses `Locale.ENGLISH` + `take(2)`).
- Sun times: `DateFormat.getTimeFormat(localizedContext)`, which still follows the system 12/24h setting. EN `7:04 AM`; ZH `上午7:04` / `下午4:29`; 24h `07:04` / `16:29`.
- Agenda header: EN `SAT 5`; ZH **`周六 5日`** (`周六` in `cw_today_bg`). Agenda all-day: `全天`. More: `还有 %d 项` (existing).
- Lunar labels are Chinese in both languages (unchanged).

## 3. Month and weekday labels

### 3.1 Text
| | English | 中文 |
|---|---|---|
| Month | full name, all caps: JANUARY … **SEPTEMBER** (longest, 5.90 em bold) … DECEMBER (5.34 em). **Never** `DEC`, never truncated, never a second line | 一月 … 十月, 十一月, **十二月** (max 3 CJK em). No year, no 年 |
| Weekdays | `SUN MON TUE WED THU FRI SAT`, three letters, caps; MON is the widest (2.276 em medium) | **`日 一 二 三 四 五 六`**: seven single-character column labels, **no 、**. The enumeration comma would need a slot per column and has no meaning in a column header |
| Order | follows First day of the week (Sunday: SUN…SAT / 日一…六; Monday: MON…SUN / 一…日; Saturday: SAT…FRI / 六日一…五) | |

### 3.2 Month label size rule (all classes)
```
hdrInner = w − padL − padR − 2·inset                 (split month pane: identical to the h×h widget)
sunW     = icon + sunGap + max(measure(sunrise), measure(sunset)) at sunText   (0 if hidden)
hintW    = width of "Set\nlocation" + 2.5   (only when there is no location; §3.5)
avail    = hdrInner − (sun visible ? sunW + moGap + hintW : 0)
size     = min(cap[lang], floor_0.5( avail / measure(title @1dp, bold) ))
if size < moMin: size = moMin, letterSpacing = (avail/size − em)/chars  (fallback; never reached at ≥ 96 dp)
```
The label is one TextView, `maxLines=1`, `ellipsize=none`, `includeFontPadding=false`, `fallbackLineSpacing=false`, `gravity=center_vertical|start`, width `0dp`/weight 1. **The header height does not change**, so the reserved height and the cell math stay as in v2.

| Class | cap EN | cap ZH | moMin | moGap | hintMin | why ZH is smaller |
|---|---|---|---|---|---|---|
| Micro | 10 | **9** | 7 | 2 | 8 | CJK ink ≈ 0.86 em vs a Latin cap height of 0.71 em. At 0.9× the cap, 十二月 still looks larger than DECEMBER |
| Tiny | 12 | **11** | 7.5 | 3 | 9 | |
| Small | 16 | 14.5 | 10 | 4 | 12 | |
| Medium | 30 | 27 | 16 | 8 | 20 | |
| Large | 38 | 34 | 20 | 8 | 24 | |

**Resulting sizes (dp; label width / available width):**

| Box | class | SEPTEMBER, sun | DECEMBER, sun | 十二月, sun | SEPTEMBER, **sun hidden** | DECEMBER, sun hidden | 十二月, sun hidden |
|---|---|---|---|---|---|---|---|
| 96×96, 6 rows | Micro | **8.5** (50.2/51.6) | **9.5** (50.7/51.6) | **9** (27/50.2) | 10 (cap) | 10 | 9 |
| cover 104×112 | Tiny | **8.5** (50.2/51.2) | **9.5** (50.7/51.2) | 11 (33/49.7) | 12 (70.8/90) | 12 | 11 |
| **110×110** (5 or 6 rows) | Tiny | **9.5** (56.1/57.2) | **10.5** (56.1/57.2) | **11** (33/55.7) | **12** (70.8/96) | **12** (64.1/96) | **11** |
| inner 150×140 | Tiny | 12 | 12 | 11 | 12 | 12 | 11 |
| 3x3 180×180 | Small | 16 | 16 | 14.5 | 16 | 16 | 14.5 |
| 4x4 250×250 | Medium | **23.5** (138.7/141.1) | **26** | 27 | 30 | 30 | 27 |
| 4x4 344×352 | Large | 36.5 | 38 | 34 | 38 | 38 | 34 |
| 5x5 390×400 | Large | 38 | 38 | 34 | 38 | 38 | 34 |
| 4x2 split 250×110, left pane | Tiny | = 110×110 | = 110×110 | = 110×110 | | | |

Short names keep the cap (MAY = 12 dp at 2x2 with sun). The size can change from month to month (at 2x2 with sun: SEPTEMBER 9.5 → OCTOBER 12 → NOVEMBER 10 → DECEMBER 10.5), and this is intended: we take the largest legible size for each title rather than one size set by the worst month. 24h times free about 8 dp, so labels grow in 24h mode. Sun times are measured, not assumed. A 2-digit hour (`10:12 AM`, polar latitudes) costs about 4 dp, and the rule absorbs that.

At **96 dp Micro**, SEPTEMBER fits at 8.5 dp with **no letter-spacing change**. The tracking fallback exists only as a guard; no size ≥ 96 dp reaches it.

### 3.3 Weekday label size
| | English | 中文 |
|---|---|---|
| Micro / Tiny | `size = min(classWd, floor_0.1((colFull − 1) / 2.201))`, **letterSpacing −0.025 em** (2.201 = MON 2.276 em − 3 × 0.025) | `min(classWd, colFull − 1)` (one em per glyph) |
| Small+ | `min(classWd, floor_0.1((colFull − 2) / 2.276))`, letterSpacing 0 | classWd |

`colFull = (w − padL − padR)/7`. The row heights are v2's (Micro 7, Tiny 8, Small 11, …); all text is `fallbackLineSpacing=false`.

| Box | colFull | EN MON…SUN | 中文 日一… |
|---|---|---|---|
| 96×96 Micro | 12.57 | **5.2 dp** (MON 11.4 wide) | **6 dp** |
| cover 104×112 | 13.43 | **5.6** | 6.5 |
| **110×110** | 14.29 | **6.0** (13.2 wide) | **6.5** |
| inner 150×140 | 20.0 | 6.5 (cap) | 6.5 |
| 3x3 / 4x4 / 5x5 | | 8.5 / 13 / 15 (caps; no tracking) | same |

Honest note: 5.2–6 dp caps are about 14–16 device px at 2.625. That is legible up close, and it is the cost of three-letter labels at 2x2. (`Su Mo` at 6.5 dp was 1.2 em wide; `MON` is 2.2 em.)

### 3.4 Implementation note
Compute the label sizes in the provider with `Paint(ANTI_ALIAS).apply { typeface = Typeface.DEFAULT_BOLD; textSize = 1f·density }.measureText(title) / density` (weekdays and times with medium). Then call `setTextViewTextSize(COMPLEX_UNIT_DIP, size)` and, for the tracking, `setFloat(id, "setLetterSpacing", ls)` (a RemotableViewMethod since API 21). Do not use `autoSizeTextType`: it ignores the cap, and `setTextViewTextSize` would disable it anyway.

### 3.5 "Set location" hint (no location) – v5 amendment to v2 §7
The month label takes priority. Show the hint only if the month still gets **≥ hintMin** with the hint in place; otherwise mark the hint GONE (`--:--` in grey and the tap target that opens Settings stay). At 110 dp: DECEMBER 9 dp with the hint shown; SEPTEMBER 12 dp with the hint dropped. At the 104 dp cover: hint dropped. At 96 dp Micro: DECEMBER 8 dp with the hint, SEPTEMBER 10 dp without it.

## 4. Hide sunrise and sunset (header)
- `sun_box` (and `location_hint`) are **GONE**. `month_label` keeps width 0 / weight 1, so it takes the **whole header width**, left-aligned. There is no empty right column.
- The header **height is unchanged** (Micro 13, Tiny 16, Small 22, Medium 44, Large 56). The reserved height, class selection, and cell sizes therefore do not change, and the label sits vertically centered.
- The month size uses `avail = hdrInner` (§3.2), so DECEMBER/SEPTEMBER go back to the cap at 2x2 (12 dp).
- Tap: the header has no separate target; the root opens the calendar. Location work can stop for these widgets: skip `WidgetLocation.subscribe` if **every** widget hides the sun.
- Split (4x2): the same applies to the month pane header. The agenda header is unaffected.

## 5. Hide lunar dates (larger Gregorian numbers)
`cell_lunar` is GONE. The number grows by these formulas (`inner` and `colW` as in v2 §4):

```
compact (Micro/Tiny, hugging pill):  number = clamp(min(0.75·inner, (colW − 2)/1.18, 13), 6, ·)
                                     fits ⇔ 1.17·number + 1 ≤ inner      (+1 = pill 0.5 dp top/bottom)
Small / Medium / Large (filled pill): number = min(0.60·inner, colW/1.2, nlMax)   nlMax = 18 / 24 / 30
                                     fits ⇔ 1.17·number ≤ inner
```
`(colW − 2)/1.18` keeps the widest number ("28", bold ≈ 1.18 em) plus the today pill's 1 dp side padding inside the cell. The today pill keeps its v2 shape (hug, radius 3/4 dp for compact; fill for the rest).

| Box | rows | class | inner | colW | number with lunar → **hidden** | stack ≤ inner |
|---|---|---|---|---|---|---|
| 96×96 | 6 | Micro | 11.50 | 11.57 | 6.00 → **8.11** (+35%) | 10.49 ≤ 11.50 ✓ |
| 96×96 | 5 | Tiny | 12.40 | 11.29 | 6.45 → **7.87** | 10.21 ≤ 12.40 ✓ |
| cover 104×112 | 5 | Tiny | 15.60 | 12.43 | 8.11 → **8.84** (+9%, limited by width) | 11.34 ≤ 15.60 ✓ |
| **110×110** | 5 | Tiny | 15.20 | 13.29 | 7.90 → **9.56** (+21%) | 12.19 ≤ 15.20 ✓ |
| **110×110** | **6** | Tiny | 12.67 | 13.29 | 6.59 → **9.50** (+44%) | 12.11 ≤ 12.67 ✓ |
| **4x2 left pane** 250×110 | 5 | Tiny | 15.20 | 13.29 | 7.90 → **9.56** | ✓ (same as 2x2) |
| inner 150×140 | 5 | Tiny | 21.20 | 19.00 | 11.0 → **13.0** (cap) | 16.21 ✓ |
| 3x3 180×180 | 5 | Small | 25.40 | 20.43 | 12.19 → **15.24** | 17.83 ✓ |
| 4x4 250×250 | 5 | Medium | 29.60 | 28.29 | 14.21 → **17.76** | 20.78 ✓ |
| 4x4 344×352 | 5 | Large | 44.80 | 40.57 | 21.5 → **26.9** | 31.45 ✓ |
| 5x5 390×400 | 5 | Large | 54.40 | 47.14 | 25 → **30** (cap) | 35.1 ✓ |

At 2x2, the 5-row and 6-row months end up nearly the same (9.56 / 9.50 dp) because the cell **width** is the limit. The 6-row case still keeps 0.56 dp of slack (about 1.5 px of rounding budget; v4 §2 explains why that matters). Lunar hiding does not touch class selection: Micro is still chosen by the v2 rule, as required.

## 6. 2x4 agenda: "no permission" state (amends v3 §4.5)
```
agenda_empty  vertical, gravity center_vertical, start-aligned (aligned with "SAT 5"), padding-bottom header/2
├─ empty_row  horizontal, center_vertical
│   ├─ empty_primary   width 0 / weight 1, medium, maxLines 2, start
│   └─ empty_chip      wrap, marginStart eGap, height chipH, radius chipH/2, padding chipH/2  → right edge of the pane
└─ empty_secondary     match_parent, cw_lunar, maxLines 1, 2 dp below the row
```
Fit steps, using the v3 sizes (primary 9 / chip 8 / chip 14 dp tall at Tiny; Micro 8.5 / 7 / 12). `eGap` = Micro 3.5, Tiny 4, Small 6 dp:
1. **One line**: `primary + eGap + chip ≤ agW`.
2. **Two lines** in the text column at the same size (break at the space: "See today's / events"; "查看今日 / 日程").
3. **Short chip**: `Allow` / `允许`, then retry 1–2. The chip never shrinks below its v3 height, and its text never shrinks: the target stays tappable and unclipped. The whole pane is still the tap target (v3 §5).

| Size | agW | EN | 中文 |
|---|---|---|---|
| 2x4 250×110 | 131 | step 2: chip 61.2, text column 65.8 → "See today's / events" | step 1: 查看今日日程 [允许访问], 81 dp left for text |
| cover 236×112 | 115 | step 2 (text column 49.8 ≥ "See today's" 46.4) | step 1 |
| under-sized 230×100 | 121 | step 2 | step 1 |
| Micro split 205×96 (narrowest, 100) | 100 | **step 3**: [Allow], text column 67.1, 2 lines | step 1 ([允许访问] fits) |
| inner 330×140 / roomy 390×180 | 181 / 196 | step 1 | step 1 |

The secondary line "Calendar access is off" (69 dp at 7 dp) spans the pane under the row, and it fits at every split size (agW ≥ 100). This needs RemoteViews `setTextViewText` for the chip label and `setInt(empty_primary, "setMaxLines", …)` only. The steps are computed in the provider with `Paint.measureText` (§3.4).

## 7. New / changed strings
| key | EN | 中文 |
|---|---|---|
| `language` | Language | 语言 |
| `language_hint` | For all widgets and this screen. Your phone's language stays the same. | 用于所有小组件和本页面，不会更改手机的系统语言。 |
| `language_en` / `language_zh` | English / 中文 (`translatable="false"`) | same |
| `settings_scope_this` / `_all` | see §1.2 | see §1.2 |
| `location_button` | Location | 位置权限 |
| `hide_sun` | Hide sunrise and sunset | 隐藏日出日落 |
| `calendar_button` | Calendar | 日历权限 |
| `hide_lunar` / `hide_lunar_hint` | Hide lunar dates / Show only Gregorian dates, with larger numbers. | 隐藏农历日期 / 只显示公历日期，数字更大。 |
| `agenda_allow_short` | Allow | 允许 |
| month / weekday tables | §3.1 (code tables, not resources: they must not follow the system locale) | |

## 8. Check on device (Z Fold cover and inner)
- Settings at 360–400 dp with font scale 1.0, 1.3, and max. No control may leave its title row. 中文 copy must be immediate after the dropdown change.
- 2x2 SEPTEMBER and DECEMBER (set the device date; Sep 2029 and Dec 2028 are 6-row) with real sun times in 12h and 24h: the label must not clip, and SEP must keep about 1 dp of air before the sun icon.
- Measured `MON` width at 6 dp with −0.025 em must be ≤ 13.3 dp (cover: 5.6 dp).
- Hide lunar on a 6-row 2x2: the today pill must not touch its neighbor (pill ≈ 13.3 dp in a 13.29 dp cell, with the 0.5 dp cell margins either side).
- No-permission 2x4 on the cover: the chip must stay fully visible at the pane's right edge.
