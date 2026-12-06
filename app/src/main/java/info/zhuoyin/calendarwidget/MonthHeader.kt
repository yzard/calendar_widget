package info.zhuoyin.calendarwidget

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ScaleXSpan
import android.util.TypedValue.COMPLEX_UNIT_DIP
import android.view.View
import android.widget.RemoteViews
import info.zhuoyin.calendarwidget.core.MonthGrid
import info.zhuoyin.calendarwidget.core.WidgetLanguage
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

private data class SunGaps(val iconToTime: Float, val betweenPairs: Float)

private enum class HeaderType(
    val en: Float, val zh: Float, val minimum: Float, val gap: Float, val hintMinimum: Float,
    val inset: Float, val stackIcon: Float, val sun: Float, val hint: Float, val weekday: Float,
    val sunMax: Float, val standard: SunGaps, val tight: SunGaps,
) {
    MICRO(11f, 10.5f, 7f, 2f, 8f, 1f, 6.5f, 6.5f, 5.5f, 6f, 9f, SunGaps(1f, 3f), SunGaps(.5f, 2f)),
    TINY(14f, 13.5f, 7.5f, 3f, 9f, 2f, 8f, 7.5f, 6f, 6.8f, 11f, SunGaps(1.5f, 4f), SunGaps(1f, 2.5f)),
    SMALL(18f, 17f, 10f, 4f, 12f, 3f, 11f, 9.4f, 7.5f, 10.5f, 14f, SunGaps(2f, 6f), SunGaps(1.5f, 4f)),
    MEDIUM(32f, 29f, 16f, 8f, 20f, 4f, 17f, 14f, 11f, 14.5f, 19f, SunGaps(4f, 12f), SunGaps(2.5f, 8f)),
    LARGE(40f, 36f, 20f, 8f, 24f, 4f, 19f, 16f, 11f, 17f, 22f, SunGaps(5f, 14f), SunGaps(3f, 10f)),
}

internal fun textWidth(text: String, size: Float, face: Typeface): Float =
    Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        typeface = face
        textSize = 100f
    }.measureText(text) * size / 100f

internal val mediumFace: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)

internal data class SunTime(val text: String, val color: Int)

private data class SunRow(val time: Float, val gaps: SunGaps) {
    val icon get() = floor(1.3f * time * 2) / 2
}

private class HeaderFit(private val density: Float) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    fun px(dp: Float) = (dp * density).roundToInt()

    // A wrap_content TextView reserves a whole number of pixels for each string.
    fun width(text: String, dp: Float, face: Typeface): Int {
        paint.typeface = face
        paint.textSize = dp * density
        return ceil(paint.measureText(text)).toInt()
    }

    fun xmlTextWidth(text: String, dp: Float, face: Typeface) = width(text, px(dp) / density, face)

    fun monthSize(text: String, budget: Int, cap: Float, minimum: Float): Float {
        var size = cap
        while (size > minimum && width(text, size, Typeface.DEFAULT_BOLD) > budget) size -= .5f
        return size
    }

    fun rowWidth(row: SunRow, rise: String, set: String): Int {
        // RemoteViews margins are pixel offsets. XML margins on older hosts are rounded sizes.
        fun margin(dp: Float) = if (Build.VERSION.SDK_INT >= 31) (dp * density).toInt() else px(dp)
        return 2 * px(row.icon) + 2 * margin(row.gaps.iconToTime) + margin(row.gaps.betweenPairs) +
            width(rise, row.time, mediumFace) + width(set, row.time, mediumFace)
    }

    fun selectRow(type: HeaderType, budget: Int, longest: String, cap: Float, rise: String, set: String): SunRow? {
        val minimum = maxOf(type.minimum, ceil(1.3f * type.sun * 2) / 2, floor(.8f * cap * 2) / 2)
        fun fit(gaps: SunGaps): SunRow? {
            var row = SunRow(type.sun, gaps)
            val available = budget - rowWidth(row, rise, set)
            if (width(longest, minimum, Typeface.DEFAULT_BOLD) > available) return null
            val month = monthSize(longest, available, cap, minimum)
            val sunBudget = budget - width(longest, month, Typeface.DEFAULT_BOLD)
            while (Build.VERSION.SDK_INT >= 31 && row.time < type.sunMax) {
                val larger = row.copy(time = minOf(row.time + .5f, type.sunMax))
                if (rowWidth(larger, rise, set) > sunBudget) break
                row = larger
            }
            return row
        }
        val standard = fit(type.standard)
        if (standard != null || Build.VERSION.SDK_INT < 31) return standard
        return fit(type.tight)
    }
}

private fun RemoteViews.bindSunTimes(context: Context, row: SunRow?, sunrise: SunTime, sunset: SunTime) {
    fun bindTime(icon: Int, label: Int, description: Int, time: SunTime) {
        setContentDescription(icon, context.getString(description))
        setTextViewText(label, time.text)
        setTextColor(label, time.color)
        if (row != null) setTextViewTextSize(label, COMPLEX_UNIT_DIP, row.time)
        if (row != null && Build.VERSION.SDK_INT >= 31) {
            setViewLayoutWidth(icon, row.icon, COMPLEX_UNIT_DIP)
            setViewLayoutHeight(icon, row.icon, COMPLEX_UNIT_DIP)
            setViewLayoutMargin(label, RemoteViews.MARGIN_START, row.gaps.iconToTime, COMPLEX_UNIT_DIP)
        }
    }
    if (row == null) {
        bindTime(R.id.stack_sunrise_icon, R.id.stack_sunrise_time, R.string.sunrise, sunrise)
        bindTime(R.id.stack_sunset_icon, R.id.stack_sunset_time, R.string.sunset, sunset)
    } else {
        bindTime(R.id.sunrise_icon, R.id.sunrise_time, R.string.sunrise, sunrise)
        bindTime(R.id.sunset_icon, R.id.sunset_time, R.string.sunset, sunset)
        if (Build.VERSION.SDK_INT >= 31) {
            setViewLayoutMargin(R.id.sunset_icon, RemoteViews.MARGIN_START, row.gaps.betweenPairs, COMPLEX_UNIT_DIP)
        }
    }
}

internal fun bindMonthHeader(
    view: RemoteViews, context: Context, size: LayoutSize, width: Float, grid: MonthGrid,
    language: WidgetLanguage, hideSun: Boolean, missingLocation: Boolean, sunrise: SunTime, sunset: SunTime,
) {
    val type = HeaderType.valueOf(size.name)
    val gridWidth = width - 2 * size.sidePadding
    val cap = if (language == WidgetLanguage.EN) type.en else type.zh
    val fit = HeaderFit(context.resources.displayMetrics.density)
    val inner = minOf(fit.px(gridWidth), fit.px(width) - 2 * fit.px(size.sidePadding.toFloat())) - 2 * fit.px(type.inset)
    val budget = inner - if (hideSun) 0 else fit.px(type.gap)
    val longest = if (language == WidgetLanguage.EN) "SEPTEMBER" else "十二月"
    val row = if (hideSun) null else fit.selectRow(type, budget, longest, cap, sunrise.text, sunset.text)
    val sunWidth = when {
        hideSun -> 0
        row != null -> fit.rowWidth(row, sunrise.text, sunset.text)
        else -> fit.px(type.stackIcon) + fit.px(type.standard.iconToTime) +
            maxOf(fit.xmlTextWidth(sunrise.text, type.sun, mediumFace), fit.xmlTextWidth(sunset.text, type.sun, mediumFace))
    }
    val available = budget - sunWidth
    val hint = context.getString(if (size.compact) R.string.set_location_short else R.string.set_location)
    val hintWidth = hint.lines().maxOf { fit.xmlTextWidth(it, type.hint, Typeface.DEFAULT) } +
        fit.px(if (size.compact) 2.5f else 4f)
    val showHint = !hideSun && missingLocation && available - hintWidth >= fit.width(grid.title, type.hintMinimum, Typeface.DEFAULT_BOLD)
    val titleWidth = (available - if (showHint) hintWidth else 0).coerceAtLeast(1)
    val titleSize = fit.monthSize(grid.title, titleWidth, cap, type.minimum)
    val title = SpannableString(grid.title)
    val measured = fit.width(grid.title, titleSize, Typeface.DEFAULT_BOLD)
    if (measured > titleWidth) {
        title.setSpan(ScaleXSpan(titleWidth.toFloat() / measured), 0, title.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
    view.setTextViewText(R.id.month_label, title)
    view.setTextViewTextSize(R.id.month_label, COMPLEX_UNIT_DIP, titleSize)
    view.setViewVisibility(R.id.sun_box, if (hideSun) View.GONE else View.VISIBLE)
    view.setViewVisibility(R.id.sun_row, if (row != null) View.VISIBLE else View.GONE)
    view.setViewVisibility(R.id.sun_stack, if (!hideSun && row == null) View.VISIBLE else View.GONE)
    view.setViewVisibility(R.id.location_hint, if (showHint) View.VISIBLE else View.GONE)
    view.setTextViewText(R.id.location_hint, hint)
    if (!hideSun) view.bindSunTimes(context, row, sunrise, sunset)

    val column = gridWidth / 7
    val weekdaySize = when {
        language == WidgetLanguage.ZH -> column - 1
        size.compact -> floor((column - 1) / 2.186f * 10) / 10
        else -> floor((column - 2) / 2.186f * 10) / 10
    }.coerceIn(1f, type.weekday)
    val ids = intArrayOf(R.id.wd0, R.id.wd1, R.id.wd2, R.id.wd3, R.id.wd4, R.id.wd5, R.id.wd6)
    grid.headers.forEachIndexed { index, day ->
        view.setTextViewText(ids[index], day)
        view.setTextViewTextSize(ids[index], COMPLEX_UNIT_DIP, weekdaySize)
    }
}
