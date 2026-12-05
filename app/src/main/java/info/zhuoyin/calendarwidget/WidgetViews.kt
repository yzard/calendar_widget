package info.zhuoyin.calendarwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.icu.util.ChineseCalendar
import android.os.Build
import android.os.Bundle
import android.text.format.DateFormat
import android.util.SizeF
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import info.zhuoyin.calendarwidget.core.*
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Date

private val lunar = LunarCalendar { date ->
    if (date in LunarTable.supportedDates) {
        LunarTable.convert(date)
    } else {
        val calendar = ChineseCalendar(android.icu.util.TimeZone.getTimeZone("GMT+08:00"))
        calendar.timeInMillis = date.atTime(12, 0).toInstant(ZoneOffset.ofHours(8)).toEpochMilli()
        LunarDate(calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH),
            calendar.get(Calendar.IS_LEAP_MONTH) == 1)
    }
}

internal class WidgetViews(
    private val context: Context,
    id: Int,
    private val today: LocalDate,
    zone: ZoneId,
    private val language: WidgetLanguage,
    private val options: WidgetOptions,
    private val location: Coordinates?,
    private val agenda: Lazy<DeviceAgenda>,
) {
    private val grid = MonthGrid.create(today, options.week, language, lunar)
    private val times = location?.let { SolarTimes.calculate(today, zone, it) }
    // When the phone uses its locale default, switching widget language must preserve its hour cycle.
    private val clock = SimpleDateFormat(DateFormat.getBestDateTimePattern(language.locale,
        if (DateFormat.is24HourFormat(context.applicationContext)) "Hm" else "hm"), language.locale).apply {
        timeZone = java.util.TimeZone.getTimeZone(zone)
    }
    private val calendarTap = PendingIntent.getActivity(context, 0,
        Intent(context, OpenCalendarActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
    private val settingsTap = PendingIntent.getActivity(context, id,
        Intent(context, SettingsActivity::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    fun forOptions(options: Bundle): RemoteViews {
        if (Build.VERSION.SDK_INT >= 31) {
            @Suppress("DEPRECATION")
            val reported = options.getParcelableArrayList<SizeF>(AppWidgetManager.OPTION_APPWIDGET_SIZES)
                .orEmpty().filter { it.width > 0 && it.height > 0 }.distinct()
            if (reported.isEmpty()) {
                return RemoteViews(fallbackSizes.associateWith { bounds ->
                    render(bounds.width, bounds.height, forceMicro = bounds == fallbackSizes.first())
                })
            }
            // Android accepts up to 16 reported sizes in one RemoteViews.
            val sizes = if (reported.size <= 16) reported else {
                val ordered = reported.sortedBy { it.width * it.height }
                (0..15).map { ordered[it * ordered.lastIndex / 15] }
            }
            return RemoteViews(sizes.associateWith { render(it.width, it.height) })
        }
        fun dimension(key: String) = options.getInt(key).takeIf { it > 0 }?.toFloat() ?: 250f
        val portrait = render(dimension(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH),
            dimension(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT))
        val landscape = render(dimension(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH),
            dimension(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT))
        return RemoteViews(landscape, portrait)
    }

    private fun render(width: Float, height: Float, forceMicro: Boolean = false): RemoteViews {
        val split = SplitLayout.forBounds(width, height, grid.weeks.size)
        val size = split?.monthSize ?: if (forceMicro) LayoutSize.MICRO else LayoutSize.forBounds(width, height, grid.weeks.size)
        val view = RemoteViews(context.packageName, split?.layout ?: size.layout)
        var monthWidth = width
        if (split != null) {
            val padding = 2 * size.sidePadding
            val available = width - padding - split.gutter
            val paneWidth = if (Build.VERSION.SDK_INT >= 31) {
                (height - padding).also {
                    view.setViewLayoutWidth(R.id.month_pane, it, TypedValue.COMPLEX_UNIT_DIP)
                }
            } else available * .44f
            monthWidth = paneWidth + padding
            // The split card supplies the same padding and background as the included month.
            view.setInt(R.id.month_pane, "setBackgroundResource", 0)
            view.setViewPadding(R.id.month_pane, 0, 0, 0, 0)
            AgendaViews(context, clock).bind(view, split, today, lunar.convert(today).fullLabel,
                available - paneWidth, height, size.sidePadding, agenda.value, language, options.hideLunar)
        }
        val metrics = CellMetrics(size, monthWidth, height, grid.weeks.size, options.hideLunar)
        view.setOnClickPendingIntent(android.R.id.background, calendarTap)
        view.setOnClickPendingIntent(R.id.sun_box, if (location == null) settingsTap else calendarTap)
        fun sunText(instant: Instant?) = instant?.let { clock.format(Date.from(it.plusSeconds(30))) }
            ?: context.getString(R.string.unavailable)
        bindMonthHeader(view, context, size, monthWidth, grid, language, options.hideSun, location == null,
            sunText(times?.sunrise), sunText(times?.sunset))
        for ((id, instant) in listOf(R.id.sunrise_time to times?.sunrise, R.id.sunset_time to times?.sunset)) {
            view.setTextColor(id, context.getColor(if (instant == null) R.color.cw_lunar else R.color.cw_text))
        }
        for ((index, row) in rows.withIndex()) {
            view.removeAllViews(row)
            val week = grid.weeks.getOrNull(index)
            view.setViewVisibility(row, if (week == null) View.GONE else View.VISIBLE)
            week?.forEach { view.addView(row, cell(it, metrics)) }
        }
        return view
    }

    private fun cell(day: DayCell, metrics: CellMetrics): RemoteViews {
        val size = metrics.size
        val view = RemoteViews(context.packageName, size.cellLayout)
        val label = day.lunar.label
        val lunarSize = metrics.lunarSize(label)
        val (numberColor, lunarColor) = when (day.role) {
            ColorRole.TODAY -> R.color.cw_text to R.color.cw_today_lunar
            ColorRole.ADJACENT -> R.color.cw_dim to R.color.cw_dim_lunar
            ColorRole.WEEKEND -> R.color.cw_weekend to R.color.cw_lunar_weekend
            ColorRole.WEEKDAY -> R.color.cw_text to R.color.cw_lunar
        }
        if (day.role == ColorRole.TODAY) {
            val target = if (size.compact) R.id.cell_pill else R.id.cell_root
            view.setInt(target, "setBackgroundResource", size.pill)
            if (size.compact) {
                // Leave the entire text stack available when a six-row month fills the cell.
                val density = context.resources.displayMetrics.density
                val textWidth = if (options.hideLunar) metrics.number * 1.18f else maxOf(metrics.number * 1.2f, lunarSize * label.length)
                val side = ((metrics.innerWidth - textWidth) / 2).coerceIn(0f, 1f)
                val textHeight = if (options.hideLunar) 1.17f * metrics.number else 1.17f * (metrics.number + lunarSize) - .75f
                val vertical = ((metrics.innerHeight - textHeight) / 2).coerceIn(0f, .5f)
                val px = (side * density).toInt()
                val py = (vertical * density).toInt()
                view.setViewPadding(target, px, py, px, py)
            }
        }
        view.setTextViewText(R.id.cell_num, day.date.dayOfMonth.toString())
        view.setViewVisibility(R.id.cell_lunar, if (options.hideLunar) View.GONE else View.VISIBLE)
        view.setTextViewText(R.id.cell_lunar, label)
        view.setTextColor(R.id.cell_num, context.getColor(numberColor))
        view.setTextColor(R.id.cell_lunar, context.getColor(lunarColor))
        view.setTextViewTextSize(R.id.cell_num, TypedValue.COMPLEX_UNIT_DIP, metrics.number)
        view.setTextViewTextSize(R.id.cell_lunar, TypedValue.COMPLEX_UNIT_DIP, lunarSize)
        if (size == LayoutSize.LARGE) {
            view.setViewPadding(R.id.cell_lunar, 0, context.resources.displayMetrics.density.toInt(), 0, 0)
        }
        return view
    }

    companion object {
        private val fallbackSizes = listOf(SizeF(96f, 96f), SizeF(110f, 110f), SizeF(180f, 110f),
            SizeF(110f, 180f), SizeF(230f, 100f), SizeF(180f, 180f), SizeF(250f, 250f), SizeF(320f, 320f))
        private val rows = intArrayOf(R.id.row0, R.id.row1, R.id.row2, R.id.row3, R.id.row4, R.id.row5)
    }
}
