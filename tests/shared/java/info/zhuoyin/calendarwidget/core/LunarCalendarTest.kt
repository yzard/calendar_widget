package info.zhuoyin.calendarwidget.core

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class LunarCalendarTest {
    private fun lunar(date: String) = LunarTable.convert(LocalDate.parse(date))

    @Test fun newYearChangesFromLastDayToFirstMonth() {
        assertEquals(LunarDate(12, 29), lunar("2026-02-16"))
        assertEquals(LunarDate(1, 1), lunar("2026-02-17"))
        assertEquals("正月", lunar("2026-02-17").label)
        assertEquals("初二", lunar("2026-02-18").label)
    }

    @Test fun decemberFixtureMatchesObservatory() {
        assertEquals(LunarDate(10, 27), lunar("2026-12-05"))
        assertEquals("廿七", lunar("2026-12-05").label)
        assertEquals("三十", lunar("2026-12-08").label)
        assertEquals("冬月", lunar("2026-12-09").label)
        assertEquals("腊月", lunar("2027-01-08").label)
    }

    @Test fun leapSixthMonthRepeatsTheMonthNumber() {
        assertEquals("六月", lunar("2025-06-25").label)
        assertEquals(LunarDate(6, 1, true), lunar("2025-07-25"))
        assertEquals("闰六月", lunar("2025-07-25").label)
        assertEquals(LunarDate(7, 1), lunar("2025-08-23"))
    }

    @Test fun tableCoversCompleteYearsIncludingLastDay() {
        assertEquals(LunarDate(1, 1), lunar("1900-01-31"))
        assertEquals(LunarDate(12, 29), lunar("2101-01-28"))
        assertThrows(IllegalArgumentException::class.java) { lunar("2101-01-29") }
    }
}
