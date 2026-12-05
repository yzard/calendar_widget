package info.zhuoyin.calendarwidget

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Intent
import android.os.Bundle
import android.provider.CalendarContract
import android.widget.Toast

class OpenCalendarActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Resolve the current date at tap time, even if the launcher delayed a refresh.
        val uri = ContentUris.withAppendedId(CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build(),
            System.currentTimeMillis())
        val intents = listOf(
            Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.calendar"),
            Intent(Intent.ACTION_VIEW, uri),
            Intent(Intent.ACTION_VIEW, CalendarContract.CONTENT_URI),
            Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)
        )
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
        if (!opened) Toast.makeText(this, R.string.no_calendar, Toast.LENGTH_LONG).show()
        finish()
    }
}
