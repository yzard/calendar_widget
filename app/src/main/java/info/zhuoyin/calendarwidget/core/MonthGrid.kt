package info.zhuoyin.calendarwidget.core

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

enum class WeekStart(val day: DayOfWeek) {
    SUNDAY(DayOfWeek.SUNDAY), MONDAY(DayOfWeek.MONDAY), SATURDAY(DayOfWeek.SATURDAY);

    val headers: List<String>
        get() = (0L..6L).map { day.plus(it).getDisplayName(TextStyle.SHORT, Locale.ENGLISH).take(2) }
}

enum class ColorRole { TODAY, ADJACENT, WEEKEND, WEEKDAY }

data class DayCell(val date: LocalDate, val lunar: LunarDate, val role: ColorRole)

data class MonthGrid(val title: String, val headers: List<String>, val weeks: List<List<DayCell>>) {
    companion object {
        fun create(today: LocalDate, first: WeekStart, lunar: LunarCalendar): MonthGrid {
            val month = YearMonth.from(today)
            val start = month.atDay(1)
            val leading = Math.floorMod(start.dayOfWeek.value - first.day.value, 7)
            val rows = maxOf(5, (leading + month.lengthOfMonth() + 6) / 7)
            val firstDate = start.minusDays(leading.toLong())
            val cells = List(rows * 7) { index ->
                val date = firstDate.plusDays(index.toLong())
                val role = when {
                    date == today -> ColorRole.TODAY
                    date.month != today.month -> ColorRole.ADJACENT
                    date.dayOfWeek.value >= 6 -> ColorRole.WEEKEND
                    else -> ColorRole.WEEKDAY
                }
                DayCell(date, lunar.convert(date), role)
            }
            val title = month.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).uppercase(Locale.ENGLISH)
            return MonthGrid(title, first.headers, cells.chunked(7))
        }
    }
}
