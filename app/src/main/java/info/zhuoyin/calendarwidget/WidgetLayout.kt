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

internal class CellMetrics(val size: LayoutSize, width: Float, height: Float, rows: Int) {
    val innerHeight = (height - size.reservedHeight) / rows - 2 * size.marginV
    val innerWidth = (width - 2 * size.sidePadding) / 7 - 2 * size.marginH
    val number = minOf(innerHeight * (if (size.compact) .52f else .48f), innerWidth / 1.2f)
        .coerceIn(6f, size.maxNumber)
    private val lunar = minOf(innerHeight * (if (size.compact) .36f else .30f), innerWidth / 2.1f)
        .coerceIn(4.5f, size.maxLunar)

    fun lunarSize(label: String) = if (label.length > 2) minOf(lunar, innerWidth.coerceAtLeast(1f) / 3.1f) else lunar
}
