package info.zhuoyin.calendarwidget

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.Manifest.permission.READ_CALENDAR
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import info.zhuoyin.calendarwidget.core.WeekStart

class SettingsActivity : Activity(), LocationListener {
    private val id by lazy {
        intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
    }
    private val single get() = id != AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        setContentView(R.layout.settings)
        findViewById<TextView>(R.id.scope).setText(if (single) R.string.this_widget else R.string.all_widgets)
        val choices = findViewById<RadioGroup>(R.id.week_choices)
        choices.check(when (MonthWidget.weekStart(this, id)) {
            WeekStart.SUNDAY -> R.id.sunday
            WeekStart.MONDAY -> R.id.monday
            WeekStart.SATURDAY -> R.id.saturday
        })
        findViewById<Button>(R.id.use_location).setOnClickListener {
            requestPermissions(arrayOf(ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION), 1)
        }
        findViewById<Button>(R.id.allow_calendar).setOnClickListener { requestCalendar() }
        findViewById<Button>(R.id.app_permissions).setOnClickListener {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        }
        findViewById<Button>(R.id.save).setOnClickListener {
            val first = when (choices.checkedRadioButtonId) {
                R.id.saturday -> WeekStart.SATURDAY
                R.id.monday -> WeekStart.MONDAY
                else -> WeekStart.SUNDAY
            }
            val ids = if (single) intArrayOf(id) else MonthWidget.ids(this)
            val prefs = MonthWidget.preferences(this).edit()
            if (!single) prefs.putString("defaultWeek", first.name)
            ids.forEach { prefs.putString("week.$it", first.name) }
            prefs.apply()
            MonthWidget.update(this, ids)
            if (ids.isNotEmpty()) MonthWidget.schedule(this)
            WidgetLocation.subscribe(this)
            setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
            finish()
        }
        if (savedInstanceState == null && intent.getBooleanExtra(REQUEST_CALENDAR, false)) requestCalendar()
    }

    private fun requestCalendar() {
        if (DeviceAgenda.allowed(this)) return
        val prefs = MonthWidget.preferences(this)
        if (prefs.getBoolean("calendarDenied", false) && !shouldShowRequestPermissionRationale(READ_CALENDAR)) {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        } else {
            requestPermissions(arrayOf(READ_CALENDAR), CALENDAR_PERMISSION)
        }
    }

    override fun onResume() {
        super.onResume()
        WidgetLocation.listen(this, this)
        WidgetLocation.subscribe(this)
        updateStatus()
        MonthWidget.update(this)
    }

    override fun onPause() {
        getSystemService(LocationManager::class.java).removeUpdates(this)
        super.onPause()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1) {
            WidgetLocation.listen(this, this)
        } else if (requestCode == CALENDAR_PERMISSION && grantResults.isNotEmpty()) {
            MonthWidget.preferences(this).edit().putBoolean("calendarDenied", !DeviceAgenda.allowed(this)).apply()
        }
        updateStatus()
        MonthWidget.update(this)
    }

    override fun onLocationChanged(location: Location) {
        if (WidgetLocation.store(this, location)) MonthWidget.update(this)
        updateStatus()
    }

    // Required by LocationListener on API 26–29.
    @Deprecated("Legacy callback")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    override fun onProviderEnabled(provider: String) { WidgetLocation.listen(this, this) }
    override fun onProviderDisabled(provider: String) { updateStatus() }

    private fun updateStatus() {
        val calendarAllowed = DeviceAgenda.allowed(this)
        findViewById<TextView>(R.id.calendar_status).setText(if (calendarAllowed) R.string.agenda_on else R.string.agenda_off)
        findViewById<View>(R.id.allow_calendar).visibility = if (calendarAllowed) View.GONE else View.VISIBLE
        val granted = WidgetLocation.allowed(this)
        val cached = WidgetLocation.latest(this) != null
        findViewById<TextView>(R.id.location_status).setText(when {
            cached -> R.string.location_cached
            granted -> R.string.location_searching
            else -> R.string.location_missing
        })
        findViewById<View>(R.id.use_location).visibility = if (granted) View.GONE else View.VISIBLE
        findViewById<View>(R.id.background_hint).visibility =
            if (granted && Build.VERSION.SDK_INT >= 29 && !WidgetLocation.backgroundAllowed(this)) View.VISIBLE else View.GONE
    }

    companion object {
        const val REQUEST_CALENDAR = "info.zhuoyin.calendarwidget.REQUEST_CALENDAR"
        private const val CALENDAR_PERMISSION = 2
    }
}
