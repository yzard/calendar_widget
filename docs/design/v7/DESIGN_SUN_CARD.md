# R3-02 Settings: sunrise and sunset card

Status: proposal. This is visual only, with one small binding note (§4). No production files were changed.
Mockup: `preview_sun_card.html` (1 CSS px = 1 dp). PNGs: `preview_sun_card-*.png` (2×).

## 1. Layout

```
┌ card #161618, r16, padding 16 dp horizontal / 4 dp vertical ────────┐
│ Sunrise and sunset        [ Location ] 8 [ ●══ ]                    │  band, min 56 dp, center_vertical
│ Allow approximate location to show local sun times.                 │  location_status (SettingsNote)
│ (background_hint, when visible)                                     │
└─────────────────────────────────────────────────────────────────────┘
```

- **Title** on the left (`SettingsLabel`): weight 1, `marginEnd` **8 dp** (was 16 dp), `maxLines` 2.
- **Control group** on the right: a horizontal `LinearLayout` with `wrap_content`. It never shrinks or wraps.
  - Location button (`SettingsButton`, 48 dp high, 36 dp pill). Horizontal padding is **12 dp** (was 16 dp). Keep the accent fill for "not granted" and the tonal fill for "granted".
  - 8 dp gap.
  - Switch (`SettingsSwitch`, 52 × 48 dp touch target). It has no visible text.
- **Description** stays below at full card width: `location_status`, then `background_hint`.
- **Remove** the second row ("Hide sunrise and sunset" + switch) and the `SettingsRule` above it. The card now has one row.

## 2. Toggle semantics (decision)

The switch has no visible label, so it reads as the main switch for the title: **on means the sunrise and sunset times are shown** (default on).
- Content description: `@string/sun_times` ("Sunrise and sunset" / "日出与日落"). TalkBack reads: "Sunrise and sunset, switch, on".
- The stored option is still `hideSun`. Only the binding is inverted (§4).

Rejected variant A: a visible "Hide"/"隐藏" label next to the switch, where on means hidden. The label adds 37 dp, so the controls need 184 dp. Result: the English title wraps at 360 dp and wraps to 3 lines at 1.3×. See `preview_sun_card-A-en-360-hide-label.png`. A bare switch whose "on" state means "hide" is also a known source of errors. Do not use variant A.

## 3. Fit (measured in headless Chrome: Roboto Medium; for ZH, YaHei is used as a substitute for Noto CJK)

Content width = screen − 2×16 page − 2×16 card. Location button width ≈ 79–80 dp at 1×, 95–97 dp at 1.3×.

| Frame | Content | Title needs / available | Title lines | Controls | Clip |
|---|---|---|---|---|---|
| EN 360 dp 1× | 296 | 137 / 150 | 1 | 139 | no |
| ZH 360 dp 1× | 296 | 80 / 148 | 1 | 140 | no |
| EN 400 dp 1× | 336 | 137 / 190 | 1 | 139 | no |
| ZH 400 dp 1× | 336 | 80 / 188 | 1 | 140 | no |
| EN 360 dp 1.3× | 296 | 178 / 133 | **2** | 155 | no |
| ZH 360 dp 1.3× | 296 | 104 / 131 | 1 | 157 | no |

- At font scale 1×, EN and ZH fit on one row with no wrapping down to about **347 dp** (EN has 13 dp of slack at 360 dp).
- At 1.3×, only the EN title moves to a second line, at widths below about 405 dp. The controls stay on the row and do not clip. This is the accepted degradation: the alternative is ellipsizing the title, which is worse.
- Device fonts can differ from the measurement fonts by a few dp. The 13 dp slack covers this.

## 4. Implementation notes (for the developer, not done here)

- `layout/settings.xml`: in the sun card, wrap `location_button` and `hide_sun` in a `wrap_content` horizontal group with an 8 dp gap. Delete the second `SettingsRow`.
- Set the switch `contentDescription` to `@string/sun_times`. Move `labelFor` on the title to the switch, or keep it on the button. Do not use both.
- `SettingsActivity`:
  - Set `isChecked = !options.hideSun`.
  - Set the listener to `options.copy(hideSun = !checked)`.
  - The `maxWidth = parent/2` cap loop includes `location_button`. Remove `location_button` from it, or apply the cap to the group instead. If you do not, the cap is measured against the button's new parent.
- `setPadding(dp(16), 0, dp(16), 0)` for `location_button` in `updateStatus` becomes `dp(12)`. Leave `allow_calendar` unchanged.
- The `hide_sun` string becomes unused in Settings. Keep it if it is used somewhere else.

## 5. Visual language (unchanged)

The page background is #0B0B0D. Cards are #161618 with a 16 dp radius. Controls are 48 dp high. The accent is #F2455C and the tonal color is #2C2C2E. The switch track is 52 × 32 dp: #F2455C when on; #2C2C2E with a #636366 2 dp stroke when off. Notes use #A8A8AD at 14 sp.
