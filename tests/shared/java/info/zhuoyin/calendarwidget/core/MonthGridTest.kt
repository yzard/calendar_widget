package info.zhuoyin.calendarwidget.core

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class MonthGridTest {
    private fun grid(date: String, start: WeekStart) = MonthGrid.create(LocalDate.parse(date), start, WidgetLanguage.EN, LunarTable)

    @Test fun languageFormatsEveryMonthAndRotatesEachWeekStart() {
        val english = "JANUARY FEBRUARY MARCH APRIL MAY JUNE JULY AUGUST SEPTEMBER OCTOBER NOVEMBER DECEMBER".split(' ')
        val chinese = "一月 二月 三月 四月 五月 六月 七月 八月 九月 十月 十一月 十二月".split(' ')
        for ((language, months) in listOf(WidgetLanguage.EN to english, WidgetLanguage.ZH to chinese)) {
            for (month in 1..12) {
                val date = LocalDate.of(2026, month, 1)
                for (start in WeekStart.entries) {
                    val weekdays = if (language == WidgetLanguage.EN) "MON TUE WED THU FRI SAT SUN".split(' ')
                        else "一二三四五六日".map { it.toString() }
                    val grid = MonthGrid.create(date, start, language, LunarTable)
                    assertEquals(months[month - 1], grid.title)
                    assertEquals(List(7) { weekdays[(start.day.ordinal + it) % 7] }, grid.headers)
                }
            }
        }
    }

    @Test fun eachStartProducesFiveAndSixRowMonths() {
        for ((start, sixRowDate) in mapOf(WeekStart.SUNDAY to "2026-05-01",
            WeekStart.MONDAY to "2026-03-01", WeekStart.SATURDAY to "2026-01-01")) {
            for ((date, expectedRows) in listOf("2026-12-05" to 5, sixRowDate to 6)) {
                val month = grid(date, start)
                assertEquals(expectedRows, month.weeks.size)
                assertTrue(month.weeks.all { it.size == 7 && it.first().date.dayOfWeek == start.day })
                val cells = month.weeks.flatten()
                assertTrue(cells.zipWithNext().all { (a, b) -> a.date.plusDays(1) == b.date })
                val today = LocalDate.parse(date)
                assertEquals(today.lengthOfMonth(), cells.count { it.role != ColorRole.ADJACENT })
                for (cell in cells) {
                    val role = when {
                        cell.date.month != today.month -> ColorRole.ADJACENT
                        cell.date == today -> ColorRole.TODAY
                        cell.date.dayOfWeek.value >= 6 -> ColorRole.WEEKEND
                        else -> ColorRole.WEEKDAY
                    }
                    assertEquals(role, cell.role)
                }
            }
        }
    }

    @Test fun referenceGridSpansNewYear() {
        val month = grid("2026-12-05", WeekStart.SUNDAY)
        assertEquals("DECEMBER", month.title)
        val cells = month.weeks.flatten()
        assertEquals(LocalDate.of(2026, 11, 29), cells.first().date)
        assertEquals(LocalDate.of(2027, 1, 2), cells.last().date)
        assertEquals(listOf(29, 30, 1, 2), cells.filter { it.role == ColorRole.ADJACENT }.map { it.date.dayOfMonth })
        assertEquals("廿七", cells.single { it.role == ColorRole.TODAY }.lunar.label)
    }

    @Test fun fourWeekFebruaryPadsToFive() {
        val month = grid("2026-02-17", WeekStart.SUNDAY)
        assertEquals(5, month.weeks.size)
        assertTrue(month.weeks.last().all { it.role == ColorRole.ADJACENT })
    }
}
