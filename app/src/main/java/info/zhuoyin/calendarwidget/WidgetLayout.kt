package info.zhuoyin.calendarwidget

internal enum class LayoutSize(
    val layout: Int,
    val cellLayout: Int,
    val pill: Int,
    val reservedHeight: Int,
    val sidePadding: Int,
    val marginH: Float,
    val marginV: Float,
    val maxNumber: Float,
    val maxLunar: Float,
) {
    MICRO(R.layout.widget_micro, R.layout.widget_cell_tiny, R.drawable.bg_today_tiny, 27, 4, .5f, 0f, 11f, 6.5f),
    TINY(R.layout.widget_tiny, R.layout.widget_cell_tiny, R.drawable.bg_today_tiny, 34, 5, .5f, 0f, 11f, 6.5f),
    SMALL(R.layout.widget_small, R.layout.widget_cell_small, R.drawable.bg_today_small, 48, 8, 1.5f, .5f, 15f, 9f),
    MEDIUM(R.layout.widget_medium, R.layout.widget_cell, R.drawable.bg_today, 92, 12, 2f, 1f, 20f, 10f),
    LARGE(R.layout.widget_large, R.layout.widget_cell, R.drawable.bg_today_large, 118, 16, 2f, 1f, 25f, 12f);

    val compact get() = this == TINY || this == MICRO

    companion object {
        fun forBounds(width: Float, height: Float, rows: Int): LayoutSize = when {
            width < 170 || height < 170 ->
                if ((height - TINY.reservedHeight) / rows < 11.54f) MICRO else TINY
            width < 240 || height < 250 -> SMALL
            width < 310 || height < 320 -> MEDIUM
            else -> LARGE
        }
    }
}

internal class CellMetrics(val size: LayoutSize, width: Float, height: Float, rows: Int, hideLunar: Boolean) {
    val innerHeight = (height - size.reservedHeight) / rows - 2 * size.marginV
    val innerWidth = (width - 2 * size.sidePadding) / 7 - 2 * size.marginH
    val number = if (!hideLunar) {
        minOf(innerHeight * (if (size.compact) .52f else .48f), innerWidth / 1.2f)
            .coerceIn(6f, size.maxNumber)
    } else if (size.compact) {
        minOf(.75f * innerHeight, (innerWidth - 2f) / 1.18f, 13f).coerceAtLeast(6f)
    } else {
        val cap = when (size) {
            LayoutSize.SMALL -> 18f
            LayoutSize.MEDIUM -> 24f
            else -> 30f
        }
        minOf(.60f * innerHeight, innerWidth / 1.2f, cap).coerceAtLeast(6f)
    }
    private val lunar = minOf(innerHeight * (if (size.compact) .36f else .30f), innerWidth / 2.1f)
        .coerceIn(4.5f, size.maxLunar)

    fun lunarSize(label: String) = if (label.length > 2) minOf(lunar, innerWidth.coerceAtLeast(1f) / 3.1f) else lunar
}

internal enum class SplitLayout(
    val monthSize: LayoutSize,
    val layout: Int, val row: Int, val gutter: Int, val minimumAgenda: Int,
    val header: Int, val gap: Float, val padBottom: Int, val rowHeight: Int, val moreHeight: Int,
    val dateText: Float, val lunarText: Float, val primaryText: Float, val secondaryText: Float,
    val chipHeight: Int, val chipText: Float, val timeInset: Float, val moreText: Float,
) {
    MICRO(LayoutSize.MICRO, R.layout.widget_split_micro, R.layout.widget_event_micro, gutter = 9, minimumAgenda = 100,
        header = 13, gap = 1.5f, padBottom = 3, rowHeight = 12, moreHeight = 9,
        dateText = 10f, lunarText = 6f, primaryText = 8.5f, secondaryText = 6.5f,
        chipHeight = 12, chipText = 7f, timeInset = 5f, moreText = 7f),
    TINY(LayoutSize.TINY, R.layout.widget_split_tiny, R.layout.widget_event_tiny, gutter = 9, minimumAgenda = 100,
        header = 16, gap = 2f, padBottom = 4, rowHeight = 13, moreHeight = 10,
        dateText = 12f, lunarText = 7f, primaryText = 9f, secondaryText = 7f,
        chipHeight = 14, chipText = 8f, timeInset = 6f, moreText = 7.5f),
    SMALL(LayoutSize.SMALL, R.layout.widget_split_small, R.layout.widget_event_small, gutter = 14, minimumAgenda = 140,
        header = 22, gap = 3f, padBottom = 6, rowHeight = 20, moreHeight = 13,
        dateText = 16f, lunarText = 9f, primaryText = 11.5f, secondaryText = 9f,
        chipHeight = 20, chipText = 10f, timeInset = 8f, moreText = 9.5f);

    companion object {
        fun forBounds(width: Float, height: Float, rows: Int): SplitLayout? {
            val split = when (LayoutSize.forBounds(height, height, rows)) {
                LayoutSize.MICRO -> MICRO
                LayoutSize.TINY -> TINY
                LayoutSize.SMALL, LayoutSize.MEDIUM, LayoutSize.LARGE -> SMALL
            }
            return split.takeIf { width - height - it.gutter >= it.minimumAgenda }
        }
    }
}
