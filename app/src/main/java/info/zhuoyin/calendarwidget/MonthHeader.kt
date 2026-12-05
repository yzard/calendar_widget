package info.zhuoyin.calendarwidget

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ScaleXSpan
import android.util.TypedValue.COMPLEX_UNIT_DIP
import android.view.View
import android.widget.RemoteViews
import info.zhuoyin.calendarwidget.core.MonthGrid
import info.zhuoyin.calendarwidget.core.WidgetLanguage
import kotlin.math.floor

private enum class HeaderType(
    val en: Float, val zh: Float, val minimum: Float, val gap: Float, val hintMinimum: Float,
    val inset: Float, val iconAndGap: Float, val sun: Float, val hint: Float, val weekday: Float,
) {
    MICRO(10f, 9f, 7f, 2f, 8f, 1f, 8f, 6.5f, 5.5f, 6f),
    TINY(12f, 11f, 7.5f, 3f, 9f, 2f, 9.5f, 7f, 6f, 6.5f),
    SMALL(16f, 14.5f, 10f, 4f, 12f, 3f, 12f, 9f, 7.5f, 8.5f),
    MEDIUM(30f, 27f, 16f, 8f, 20f, 4f, 20f, 13f, 11f, 13f),
    LARGE(38f, 34f, 20f, 8f, 24f, 4f, 24f, 15f, 11f, 15f),
}

internal fun textWidth(text: String, size: Float, face: Typeface): Float =
    Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        typeface = face
        textSize = 100f
    }.measureText(text) * size / 100f

internal val mediumFace: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)

internal fun bindMonthHeader(
    view: RemoteViews, context: Context, size: LayoutSize, width: Float, grid: MonthGrid,
    language: WidgetLanguage, hideSun: Boolean, missingLocation: Boolean, sunrise: String, sunset: String,
) {
    val type = HeaderType.valueOf(size.name)
    val gridWidth = width - 2 * size.sidePadding
    val cap = if (language == WidgetLanguage.EN) type.en else type.zh
    val titleEm = textWidth(grid.title, 1f, Typeface.DEFAULT_BOLD).coerceAtLeast(1f)
    val hint = context.getString(if (size.compact) R.string.set_location_short else R.string.set_location)
    val hintWidth = hint.lines().maxOf { textWidth(it, type.hint, Typeface.DEFAULT) } + if (size.compact) 2.5f else 4f
    val sunWidth = type.iconAndGap + maxOf(textWidth(sunrise, type.sun, mediumFace), textWidth(sunset, type.sun, mediumFace))
    val available = gridWidth - 2 * type.inset - if (hideSun) 0f else sunWidth + type.gap
    val showHint = !hideSun && missingLocation && available - hintWidth >= type.hintMinimum * titleEm
    val titleWidth = (available - if (showHint) hintWidth else 0f).coerceAtLeast(1f)
    val titleSize = (floor(titleWidth / titleEm * 2) / 2).coerceIn(type.minimum, cap)
    val title = SpannableString(grid.title)
    if (titleSize * titleEm > titleWidth) {
        title.setSpan(ScaleXSpan(titleWidth / (titleSize * titleEm)), 0, title.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
    view.setTextViewText(R.id.month_label, title)
    view.setTextViewTextSize(R.id.month_label, COMPLEX_UNIT_DIP, titleSize)
    view.setViewVisibility(R.id.sun_box, if (hideSun) View.GONE else View.VISIBLE)
    view.setViewVisibility(R.id.location_hint, if (showHint) View.VISIBLE else View.GONE)
    view.setTextViewText(R.id.location_hint, hint)
    view.setContentDescription(R.id.sunrise_icon, context.getString(R.string.sunrise))
    view.setContentDescription(R.id.sunset_icon, context.getString(R.string.sunset))
    view.setTextViewText(R.id.sunrise_time, sunrise)
    view.setTextViewText(R.id.sunset_time, sunset)

    val column = gridWidth / 7
    val weekdaySize = when {
        language == WidgetLanguage.ZH -> column - 1
        size.compact -> floor((column - 1) / 2.201f * 10) / 10
        else -> floor((column - 2) / 2.276f * 10) / 10
    }.coerceIn(1f, type.weekday)
    val ids = intArrayOf(R.id.wd0, R.id.wd1, R.id.wd2, R.id.wd3, R.id.wd4, R.id.wd5, R.id.wd6)
    grid.headers.forEachIndexed { index, day ->
        view.setTextViewText(ids[index], day)
        view.setTextViewTextSize(ids[index], COMPLEX_UNIT_DIP, weekdaySize)
    }
}
