package info.zhuoyin.calendarwidget.core

import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs
import org.junit.Assert.*
import org.junit.Test

class SolarTimesTest {
    @Test fun newYorkMatchesUsNavalObservatoryWithinThreeMinutes() {
        val day = LocalDate.of(2026, 12, 5)
        val zone = ZoneId.of("America/New_York")
        val times = SolarTimes.calculate(day, zone, Coordinates(40.7128, -74.0060))
        for ((instant, expected) in listOf(times.sunrise to day.atTime(7, 5), times.sunset to day.atTime(16, 29))) {
            val error = Duration.between(expected.atZone(zone).toInstant(), requireNotNull(instant)).seconds
            assertTrue("Error in seconds: $error", abs(error) <= 180)
        }
    }

    @Test fun datelineEventsStayOnRequestedCivilDay() {
        val zone = ZoneId.of("Pacific/Kiritimati")
        val day = LocalDate.of(2026, 1, 1)
        val times = SolarTimes.calculate(day, zone, Coordinates(1.87, -157.43))
        assertEquals(day, times.sunrise!!.atZone(zone).toLocalDate())
        assertEquals(day, times.sunset!!.atZone(zone).toLocalDate())
        assertTrue(times.sunrise < times.sunset)
    }

    @Test fun polarDayAndNightHaveNoCrossings() {
        for (month in listOf(6, 12)) {
            assertEquals(SolarTimes(null, null), SolarTimes.calculate(LocalDate.of(2026, month, 21),
                ZoneId.of("Arctic/Longyearbyen"), Coordinates(78.22, 15.65)))
        }
    }
}
