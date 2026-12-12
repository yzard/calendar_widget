package info.zhuoyin.calendarwidget.core

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class TodayAgendaTest {
    private val date = LocalDate.parse("2026-03-08")
    private fun time(text: String) = Instant.parse("2026-03-${text}:00Z").toEpochMilli()
    private fun event(title: String, begin: String, end: String, allDay: Boolean = false) =
        CalendarEvent(1L, title, time(begin), time(end), allDay, null)

    @Test fun localDayUsesBothMidnightsAcrossSpringClockChange() {
        val day = AgendaDay(date, ZoneId.of("America/New_York"))
        val events = listOf(
            event("yesterday", "07T16:30", "08T05:00"),
            event("finishes", "07T16:30", "08T09:00"),
            event("tomorrow", "09T04:00", "09T06:00"),
            event("continues", "09T03:59", "09T06:30"),
            event("a full day", "08T05:00", "09T04:00"),
            event("meeting", "08T15:00", "08T16:00"),
            event("reminder", "08T05:00", "08T05:00"),
            event("at next midnight", "09T04:00", "09T04:00"),
        )
        assertEquals(listOf("a full day" to AgendaTime.ALL_DAY, "reminder" to AgendaTime.STARTS_TODAY,
            "finishes" to AgendaTime.ENDS_TODAY, "meeting" to AgendaTime.STARTS_TODAY,
            "continues" to AgendaTime.STARTS_TODAY), day.items(events).map { it.event.title to it.time })
    }

    @Test fun allDayInstancesUseUtcDatesOnBothSidesOfGreenwich() {
        val events = listOf(event("previous", "07T00:00", "08T00:00", true),
            event("today", "08T00:00", "09T00:00", true),
            event("trip", "07T00:00", "10T00:00", true),
            event("next", "09T00:00", "10T00:00", true))
        for (zone in listOf("America/Los_Angeles", "Asia/Tokyo")) {
            val day = AgendaDay(date, ZoneId.of(zone))
            val queried = events.filter { it.begin < day.queryEnd && it.end > day.queryStart }
            assertEquals(listOf("today", "trip"), day.items(queried).map { it.event.title })
        }
    }

    @Test fun sortUsesTitleForAllDayAndStartEndTitleForTimed() {
        val day = AgendaDay(date, ZoneId.of("UTC"))
        val events = listOf(event("Holiday", "08T00:00", "09T00:00", true),
            event("Zoo", "08T12:00", "08T13:00"), event("Early", "08T11:30", "08T14:00"),
            event("Long", "08T12:00", "08T14:00"), event("Art", "08T12:00", "08T13:00"),
            event("Birthday", "07T19:00", "09T03:00"))
        assertEquals(listOf("Birthday", "Holiday", "Early", "Art", "Zoo", "Long"),
            day.items(events).map { it.event.title })
    }

    @Test fun overflowReservesAWholeFooterAndCapsRows() {
        val heights = listOf(16, 31, 16, 16, 16, 16, 16, 16)
        assertEquals(AgendaPage(3, 0), AgendaPage.fit(3, heights.take(3), 63, 12))
        assertEquals(AgendaPage(2, 1), AgendaPage.fit(3, heights.take(3), 62, 12))
        assertEquals(AgendaPage(0, 3), AgendaPage.fit(3, heights.take(3), 20, 12))
        assertEquals(AgendaPage(8, 0), AgendaPage.fit(8, heights, 300, 12))
        assertEquals(AgendaPage(7, 8), AgendaPage.fit(15, heights, 300, 12))
    }
}
