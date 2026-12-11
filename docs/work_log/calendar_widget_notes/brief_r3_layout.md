# R3-02 Settings sun-card layout (visual only)

Work ONLY under ~/dev/calendar_widget/docs/design/v7/. Do not edit Kotlin, Gradle, or production res.

Current: "Sunrise and sunset" title left + Location button right, then description text, then a second row "Hide sunrise and sunset" + switch.

Desired: the Hide sunrise and sunset toggle sits right next to the Location permission control (same row, or the toggle directly adjacent to the button). Description stays below. Title remains on the left; controls on the right. Do not wrap the controls to the next line.

Must fit English and 中文 on the Z Fold 8 cover/outer width (~360–400 dp, 16 dp page padding, card padding 16 dp) without clipping, including at font scale 1.3 if reasonable. Longest strings: "Sunrise and sunset" / "日出与日落", "Location" / "位置权限", and if a hide label remains on the row, a short label such as "Hide" / "隐藏" may be used next to the switch (keep a content description). The switch must remain a 48 dp touch target.

Produce DESIGN_SUN_CARD.md plus a small HTML/PNG mockup of the Settings sun card in EN and ZH (and a tight-width 360 dp stress). Keep the existing dark Settings visual language (#0B0B0D, #161618 cards, 16 dp radius, 48 dp controls).
