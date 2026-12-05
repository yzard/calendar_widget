package info.zhuoyin.calendarwidget

import android.Manifest.permission.READ_CALENDAR
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract.Attendees
import android.provider.CalendarContract.Calendars
import android.provider.CalendarContract.Instances
import info.zhuoyin.calendarwidget.core.AgendaDay
import info.zhuoyin.calendarwidget.core.AgendaItem
import info.zhuoyin.calendarwidget.core.CalendarEvent

internal sealed interface DeviceAgenda {
    data object PermissionNeeded : DeviceAgenda
    data object NoCalendars : DeviceAgenda
    data object Unavailable : DeviceAgenda
    data class Events(val items: List<AgendaItem>) : DeviceAgenda

    companion object {
        fun allowed(context: Context) =
            context.checkSelfPermission(READ_CALENDAR) == PackageManager.PERMISSION_GRANTED

        fun read(context: Context, day: AgendaDay): DeviceAgenda {
            if (!allowed(context)) return PermissionNeeded
            val resolver = context.contentResolver
            try {
                val hasCalendar = resolver.query(Calendars.CONTENT_URI, arrayOf(Calendars._ID),
                    "${Calendars.VISIBLE}=1", null, null)?.use { it.moveToFirst() } ?: return Unavailable
                if (!hasCalendar) return NoCalendars
                val uri = Instances.CONTENT_URI.buildUpon().apply {
                    ContentUris.appendId(this, day.queryStart)
                    ContentUris.appendId(this, day.queryEnd)
                }.build()
                val columns = arrayOf(Instances.EVENT_ID, Instances.TITLE, Instances.BEGIN, Instances.END,
                    Instances.ALL_DAY, Instances.DISPLAY_COLOR)
                val selection = "${Instances.VISIBLE}=1 AND " +
                    "(${Instances.SELF_ATTENDEE_STATUS} IS NULL OR ${Instances.SELF_ATTENDEE_STATUS}!=?)"
                val args = arrayOf(Attendees.ATTENDEE_STATUS_DECLINED.toString())
                val events = resolver.query(uri, columns, selection, args, null)?.use { cursor ->
                    buildList<CalendarEvent> {
                        while (cursor.moveToNext()) {
                            add(CalendarEvent(cursor.getLong(0), cursor.getString(1).orEmpty(), cursor.getLong(2),
                                cursor.getLong(3), cursor.getInt(4) != 0,
                                if (cursor.isNull(5)) null else cursor.getInt(5)))
                        }
                    }
                } ?: return Unavailable
                return Events(day.items(events))
            } catch (_: SecurityException) {
                return PermissionNeeded
            } catch (_: android.database.SQLException) {
                return Unavailable
            }
        }
    }
}
