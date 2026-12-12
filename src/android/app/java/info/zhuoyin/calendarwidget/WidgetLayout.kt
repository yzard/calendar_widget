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
    val hiddenNumberCap: Float,
) {
    MICRO(R.layout.widget_micro, R.layout.widget_cell_micro, R.drawable.bg_today_tiny, 27, 4, .5f, 0f, 12f, 15f),
    TINY(R.layout.widget_tiny, R.layout.widget_cell_tiny, R.drawable.bg_today_tiny, 32, 4, .25f, 0f, 14f, 15f),
    SMALL(R.layout.widget_small, R.layout.widget_cell_small, R.drawable.bg_today_small, 47, 7, 1f, 0f, 24f, 28f),
    MEDIUM(R.layout.widget_medium, R.layout.widget_cell, R.drawable.bg_today, 74, 10, 1.5f, .5f, 28f, 34f),
    LARGE(R.layout.widget_large, R.layout.widget_cell_large, R.drawable.bg_today_large, 98, 14, 2f, .5f, 34f, 40f);

    val compact get() = this == TINY || this == MICRO

    companion object {
        fun forBounds(width: Float, height: Float, rows: Int): LayoutSize = when {
            width < 170 || height < 170 ->
                if ((height - TINY.reservedHeight) / rows < 12.5f) MICRO else TINY
            width < 240 || height < 250 -> SMALL
            width < 310 || height < 320 -> MEDIUM
            else -> LARGE
        }
    }
}

internal class CellMetrics(val size: LayoutSize, width: Float, height: Float, rows: Int, hideLunar: Boolean,
    useXmlOverlap: Boolean) {
    val innerHeight = (height - size.reservedHeight) / rows - 2 * size.marginV
    val innerWidth = (width - 2 * size.sidePadding) / 7 - 2 * size.marginH
    private val textWidth = innerWidth - if (size.compact) 1f else 0f
    private val ratio = if (size.compact) .70f else .60f
    private val overlapRatio = if (size.compact) .18f else .12f
    private val heightBudget = innerHeight - .25f
    // Older RemoteViews hosts keep the lunar top margin from the cell XML.
    private val fixedOverlap = when {
        !useXmlOverlap -> 0f
        size.compact -> 1.25f
        size == LayoutSize.SMALL -> 2f
        else -> 2.5f
    }
    private val numberLine = if (useXmlOverlap) 1.17f else 1.17f - overlapRatio

    val number = if (hideLunar) {
        val fraction = if (size.compact) .80f else .68f
        minOf(heightBudget * fraction, textWidth / 1.10f, size.hiddenNumberCap)
    } else {
        // Reserve the lunar minimum even when six short weeks constrain the number.
        val stackBudget = heightBudget + fixedOverlap
        minOf(stackBudget / (numberLine + 1.17f * ratio),
            (stackBudget - 1.17f * 4.5f) / numberLine, textWidth / 1.10f, size.maxNumber)
    }.coerceAtLeast(6f)
    val overlap = when {
        hideLunar -> 0f
        useXmlOverlap -> fixedOverlap
        else -> number * overlapRatio
    }
    private val lunar = minOf(ratio * number, textWidth / 1.96f).coerceAtLeast(4.5f)

    fun lunarSize(label: String) = if (label.length > 2) minOf(lunar, textWidth / 2.94f) else lunar
}

internal enum class SplitLayout(
    val monthSize: LayoutSize,
    val layout: Int, val row: Int, val gutter: Int, val minimumAgenda: Int,
    val header: Int, val gap: Float, val padBottom: Int,
    val dateText: Float, val lunarText: Float,
    val timeInset: Float,
) {
    MICRO(LayoutSize.MICRO, R.layout.widget_split_micro, R.layout.widget_event_micro, gutter = 9, minimumAgenda = 100,
        header = 13, gap = 1.5f, padBottom = 3,
        dateText = 10f, lunarText = 6f, timeInset = 5f),
    TINY(LayoutSize.TINY, R.layout.widget_split_tiny, R.layout.widget_event_tiny, gutter = 9, minimumAgenda = 100,
        header = 16, gap = 2f, padBottom = 3,
        dateText = 12f, lunarText = 7f, timeInset = 6f),
    SMALL(LayoutSize.SMALL, R.layout.widget_split_small, R.layout.widget_event_small, gutter = 14, minimumAgenda = 140,
        header = 22, gap = 3f, padBottom = 5,
        dateText = 16f, lunarText = 9f, timeInset = 8f);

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
