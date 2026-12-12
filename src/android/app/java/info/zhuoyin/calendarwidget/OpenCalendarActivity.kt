package info.zhuoyin.calendarwidget

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Intent
import android.os.Bundle
import android.provider.CalendarContract
import android.provider.Settings
import android.widget.Toast
import java.time.LocalDate
import java.time.ZoneId

class OpenCalendarActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Resolve the current date at tap time, even if the launcher delayed a refresh.
        val zone = ZoneId.systemDefault()
        val millis = if (intent.action == TODAY) LocalDate.now(zone).atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
            else System.currentTimeMillis()
        val today = ContentUris.withAppendedId(CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build(), millis)
        val intents = buildList {
            if (intent.action == ADD_CALENDAR) {
                packageManager.getLaunchIntentForPackage(GOOGLE_CALENDAR)?.let { add(it) }
                add(Intent(Settings.ACTION_ADD_ACCOUNT))
            }
            intent.data?.let { instance ->
                val uri = instance.buildUpon().clearQuery().build()
                val event = Intent(Intent.ACTION_VIEW, uri)
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, intent.getLongExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, 0))
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, intent.getLongExtra(CalendarContract.EXTRA_EVENT_END_TIME, 0))
                add(Intent(event).setPackage(GOOGLE_CALENDAR))
                add(event)
            }
            add(Intent(Intent.ACTION_VIEW, today).setPackage(GOOGLE_CALENDAR))
            add(Intent(Intent.ACTION_VIEW, today))
            add(Intent(Intent.ACTION_VIEW, CalendarContract.CONTENT_URI))
            add(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR))
        }
        val opened = intents.any {
            try {
                startActivity(it)
                true
            } catch (_: ActivityNotFoundException) {
                false
            } catch (_: SecurityException) {
                false
            }
        }
        if (!opened) Toast.makeText(this, localized(widgetLanguage()).getString(R.string.no_calendar), Toast.LENGTH_LONG).show()
        finish()
    }

    companion object {
        const val TODAY = "info.zhuoyin.calendarwidget.TODAY"
        const val ADD_CALENDAR = "info.zhuoyin.calendarwidget.ADD_CALENDAR"
        private const val GOOGLE_CALENDAR = "com.google.android.calendar"
    }
}
