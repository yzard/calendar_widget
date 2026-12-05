package info.zhuoyin.calendarwidget.core

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class MonthGridTest {
    private fun grid(date: String, start: WeekStart) = MonthGrid.create(LocalDate.parse(date), start, LunarTable)

    @Test fun headersRotateInEnglish() {
        assertEquals("Su Mo Tu We Th Fr Sa", WeekStart.SUNDAY.headers.joinToString(" "))
        assertEquals("Mo Tu We Th Fr Sa Su", WeekStart.MONDAY.headers.joinToString(" "))
        assertEquals("Sa Su Mo Tu We Th Fr", WeekStart.SATURDAY.headers.joinToString(" "))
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
        assertEquals("DEC", month.title)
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
