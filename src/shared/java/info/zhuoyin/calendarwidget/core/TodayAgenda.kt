package info.zhuoyin.calendarwidget.core

import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

internal data class CalendarEvent(
    val id: Long,
    val title: String,
    val begin: Long,
    val end: Long,
    val allDay: Boolean,
    val color: Int?,
)

internal enum class AgendaTime { ALL_DAY, ENDS_TODAY, STARTS_TODAY }
internal data class AgendaItem(val event: CalendarEvent, val time: AgendaTime)

internal class AgendaDay(date: LocalDate, zone: ZoneId) {
    private val tomorrow = date.plusDays(1)
    private val localStart = date.atStartOfDay(zone).toInstant().toEpochMilli()
    private val localEnd = tomorrow.atStartOfDay(zone).toInstant().toEpochMilli()
    // Android encodes all-day dates as midnight UTC regardless of the phone's zone.
    private val utcStart = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    private val utcEnd = tomorrow.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val queryStart = minOf(localStart, utcStart)
    val queryEnd = maxOf(localEnd, utcEnd)

    fun items(events: List<CalendarEvent>): List<AgendaItem> = events.mapNotNull { event ->
        val start = if (event.allDay) utcStart else localStart
        val end = if (event.allDay) utcEnd else localEnd
        val pointInDay = !event.allDay && event.begin == event.end && event.begin in start until end
        if (!pointInDay && (event.end <= start || event.begin >= end || event.end <= event.begin)) {
            return@mapNotNull null
        }
        val time = when {
            event.allDay || (event.begin <= start && event.end >= end) -> AgendaTime.ALL_DAY
            event.begin < start -> AgendaTime.ENDS_TODAY
            else -> AgendaTime.STARTS_TODAY
        }
        AgendaItem(event, time)
    }.sortedWith(compareBy<AgendaItem>(
        { it.time != AgendaTime.ALL_DAY },
        { if (it.time == AgendaTime.ALL_DAY) 0L else maxOf(it.event.begin, localStart) },
        { if (it.time == AgendaTime.ALL_DAY) 0L else it.event.end },
    ).thenBy(String.CASE_INSENSITIVE_ORDER) { it.event.title }.thenBy { it.event.id })
}

internal data class AgendaPage(val shown: Int, val more: Int) {
    companion object {
        const val MAX_ROWS = 8

        fun fit(count: Int, heights: List<Int>, listHeight: Int, moreHeight: Int): AgendaPage {
            if (count <= MAX_ROWS && heights.sum() <= listHeight) return AgendaPage(count, 0)
            var remaining = listHeight - moreHeight
            val shown = heights.take(MAX_ROWS - 1).takeWhile { height ->
                remaining -= height
                remaining >= 0
            }.size
            return AgendaPage(shown, count - shown)
        }
    }
}
