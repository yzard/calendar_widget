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
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Date

private enum class LayoutSize(val layout: Int, val reservedHeight: Int) {
    SMALL(R.layout.widget_small, 68),
    MEDIUM(R.layout.widget_medium, 92),
    LARGE(R.layout.widget_large, 118);

    companion object {
        fun forBounds(w: Float, h: Float) = when {
            w >= 330 && h >= 340 -> LARGE
            w >= 250 && h >= 260 -> MEDIUM
            else -> SMALL
        }
    }
}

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
    today: LocalDate,
    zone: ZoneId,
    first: WeekStart,
    private val location: Coordinates?,
) {
    private val grid = MonthGrid.create(today, first, lunar)
    private val times = location?.let { SolarTimes.calculate(today, zone, it) }
    private val clock = DateFormat.getTimeFormat(context).apply { timeZone = java.util.TimeZone.getTimeZone(zone) }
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
            val sizes = if (reported.size in 1..6) reported else listOf(
                SizeF(250f, 180f), SizeF(250f, 260f), SizeF(330f, 340f))
            return RemoteViews(sizes.associateWith { render(it.width, it.height) })
        }
        fun dimension(key: String, fallback: Int) =
            options.getInt(key).takeIf { it > 0 }?.toFloat() ?: fallback.toFloat()
        val portrait = render(dimension(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250),
            dimension(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 260))
        val landscape = render(dimension(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 250),
            dimension(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 180))
        return RemoteViews(landscape, portrait)
    }

    private fun render(width: Float, height: Float): RemoteViews {
        val size = LayoutSize.forBounds(width, height)
        val rowHeight = (height - size.reservedHeight) / grid.weeks.size
        val view = RemoteViews(context.packageName, size.layout)
        view.setOnClickPendingIntent(android.R.id.background, calendarTap)
        view.setOnClickPendingIntent(R.id.sun_box, if (location == null) settingsTap else calendarTap)
        view.setViewVisibility(R.id.location_hint, if (location == null) View.VISIBLE else View.GONE)
        view.setTextViewText(R.id.month_label, grid.title)
        for ((id, instant) in listOf(R.id.sunrise_time to times?.sunrise, R.id.sunset_time to times?.sunset)) {
            val text = instant?.let { clock.format(Date.from(it.plusSeconds(30))) } ?: context.getString(R.string.unavailable)
            view.setTextViewText(id, text)
            view.setTextColor(id, context.getColor(if (instant == null) R.color.cw_lunar else R.color.cw_text))
        }
        grid.headers.forEachIndexed { index, day -> view.setTextViewText(headers[index], day) }
        for ((index, row) in rows.withIndex()) {
            view.removeAllViews(row)
            val week = grid.weeks.getOrNull(index)
            view.setViewVisibility(row, if (week == null) View.GONE else View.VISIBLE)
            week?.forEach { view.addView(row, cell(it, size, rowHeight)) }
        }
        return view
    }

    private fun cell(day: DayCell, size: LayoutSize, rowHeight: Float): RemoteViews {
        val view = RemoteViews(context.packageName, R.layout.widget_cell)
        val (numberColor, lunarColor) = when (day.role) {
            ColorRole.TODAY -> R.color.cw_text to R.color.cw_today_lunar
            ColorRole.ADJACENT -> R.color.cw_dim to R.color.cw_dim_lunar
            ColorRole.WEEKEND -> R.color.cw_weekend to R.color.cw_lunar_weekend
            ColorRole.WEEKDAY -> R.color.cw_text to R.color.cw_lunar
        }
        if (day.role == ColorRole.TODAY) {
            val pill = if (size == LayoutSize.LARGE) R.drawable.bg_today_large else R.drawable.bg_today
            view.setInt(R.id.cell_root, "setBackgroundResource", pill)
        }
        view.setTextViewText(R.id.cell_num, day.date.dayOfMonth.toString())
        view.setTextViewText(R.id.cell_lunar, day.lunar.label)
        view.setTextColor(R.id.cell_num, context.getColor(numberColor))
        view.setTextColor(R.id.cell_lunar, context.getColor(lunarColor))
        view.setTextViewTextSize(R.id.cell_num, TypedValue.COMPLEX_UNIT_DIP, (rowHeight * .4f).coerceIn(13f, 28f))
        view.setTextViewTextSize(R.id.cell_lunar, TypedValue.COMPLEX_UNIT_DIP, (rowHeight * .2f).coerceIn(8f, 13f))
        view.setViewVisibility(R.id.cell_lunar, if (rowHeight < 30) View.GONE else View.VISIBLE)
        if (size == LayoutSize.LARGE) {
            view.setViewPadding(R.id.cell_lunar, 0, context.resources.displayMetrics.density.toInt().coerceAtLeast(1), 0, 0)
        }
        return view
    }

    companion object {
        private val rows = intArrayOf(R.id.row0, R.id.row1, R.id.row2, R.id.row3, R.id.row4, R.id.row5)
        private val headers = intArrayOf(R.id.wd0, R.id.wd1, R.id.wd2, R.id.wd3, R.id.wd4, R.id.wd5, R.id.wd6)
    }
}
