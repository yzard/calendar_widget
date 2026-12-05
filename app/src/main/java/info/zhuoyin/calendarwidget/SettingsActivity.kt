package info.zhuoyin.calendarwidget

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
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ListPopupWindow
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import info.zhuoyin.calendarwidget.core.WeekStart
import info.zhuoyin.calendarwidget.core.WidgetLanguage
import kotlin.math.roundToInt

class SettingsActivity : Activity(), LocationListener {
    private val id by lazy {
        intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
    }
    private val single get() = id != AppWidgetManager.INVALID_APPWIDGET_ID

    private lateinit var language: WidgetLanguage
    private lateinit var options: WidgetOptions
    private lateinit var ui: ContextThemeWrapper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        language = savedInstanceState?.getString("language")?.let(WidgetLanguage::valueOf) ?: widgetLanguage()
        options = WidgetOptions.read(this, id)
        if (savedInstanceState != null) {
            options = WidgetOptions(WeekStart.valueOf(savedInstanceState.getString("week")!!),
                savedInstanceState.getBoolean("hideSun"), savedInstanceState.getBoolean("hideLunar"))
        }
        renderSettings()
        if (savedInstanceState == null && intent.getBooleanExtra(REQUEST_CALENDAR, false)) requestCalendar()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("language", language.name)
        outState.putString("week", options.week.name)
        outState.putBoolean("hideSun", options.hideSun)
        outState.putBoolean("hideLunar", options.hideLunar)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).roundToInt()

    private fun renderSettings() {
        val scrollY = findViewById<ScrollView?>(R.id.settings_scroll)?.scrollY ?: 0
        ui = ContextThemeWrapper(localized(language), R.style.SettingsTheme)
        val scroll = LayoutInflater.from(ui).inflate(R.layout.settings, findViewById(android.R.id.content), false) as ScrollView
        setContentView(scroll)
        title = ui.getString(R.string.settings_title)
        val content = findViewById<LinearLayout>(R.id.settings_content)
        scroll.addOnLayoutChangeListener { _, left, _, right, _, _, _, _, _ ->
            val width = minOf(right - left - scroll.paddingLeft - scroll.paddingRight, dp(600))
            if (width > 0 && content.layoutParams.width != width) {
                content.post { content.layoutParams = content.layoutParams.apply { this.width = width } }
            }
        }
        scroll.post { scroll.scrollTo(0, scrollY) }
        findViewById<TextView>(R.id.scope).setText(if (single) R.string.settings_scope_this else R.string.settings_scope_all)
        dropdown(R.id.language_choice, listOf(R.string.language_en, R.string.language_zh), language.ordinal) {
            language = WidgetLanguage.entries[it]
            renderSettings()
        }
        dropdown(R.id.week_choice, listOf(R.string.sunday, R.string.monday, R.string.saturday), options.week.ordinal) {
            options = options.copy(week = WeekStart.entries[it])
        }
        findViewById<Switch>(R.id.hide_sun).apply {
            isChecked = options.hideSun
            setOnCheckedChangeListener { _, checked -> options = options.copy(hideSun = checked) }
        }
        findViewById<Switch>(R.id.hide_lunar).apply {
            isChecked = options.hideLunar
            setOnCheckedChangeListener { _, checked -> options = options.copy(hideLunar = checked) }
        }
        findViewById<Button>(R.id.location_button).setOnClickListener { openPermissions() }
        findViewById<Button>(R.id.allow_calendar).setOnClickListener {
            if (DeviceAgenda.allowed(this)) openPermissions() else requestCalendar()
        }
        for (id in listOf(R.id.language_choice, R.id.week_choice, R.id.location_button, R.id.allow_calendar)) {
            val control = findViewById<Button>(id)
            (control.parent as View).addOnLayoutChangeListener { _, left, _, right, _, _, _, _, _ ->
                val cap = (right - left) / 2
                if (control.maxWidth != cap) control.maxWidth = cap
            }
        }
        findViewById<Button>(R.id.save).setOnClickListener { save() }
        updateStatus()
    }

    private fun dropdown(id: Int, labels: List<Int>, initial: Int, select: (Int) -> Unit) {
        val button = findViewById<Button>(id)
        var selected = initial
        button.setText(labels[selected])
        button.setOnClickListener {
            val popup = ListPopupWindow(this)
            popup.anchorView = button
            popup.isModal = true
            popup.setDropDownGravity(Gravity.END)
            popup.setBackgroundDrawable(ui.getDrawable(R.drawable.settings_popup))
            popup.width = maxOf(dp(160), button.width)
            popup.setAdapter(object : ArrayAdapter<String>(ui, android.R.layout.simple_list_item_1, labels.map(ui::getString)) {
                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val item = super.getView(position, convertView, parent) as TextView
                    item.minHeight = dp(48)
                    item.setPadding(dp(16), 0, dp(16), 0)
                    item.textSize = 16f
                    item.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0,
                        if (position == selected) R.drawable.settings_check else 0, 0)
                    return item
                }
            })
            popup.setOnItemClickListener { _, _, position, _ ->
                selected = position
                button.setText(labels[position])
                popup.dismiss()
                select(position)
            }
            popup.show()
        }
    }

    private fun save() {
        val existing = MonthWidget.ids(this)
        val ids = if (single) intArrayOf(id) else existing
        val prefs = MonthWidget.preferences(this).edit()
        prefs.putString("widgetLanguage", language.locale.language)
        if (!single) {
            prefs.putString("defaultWeek", options.week.name)
                .putBoolean("defaultHideSun", options.hideSun).putBoolean("defaultHideLunar", options.hideLunar)
        }
        ids.forEach {
            prefs.putString("week.$it", options.week.name)
                .putBoolean("hideSun.$it", options.hideSun).putBoolean("hideLunar.$it", options.hideLunar)
        }
        prefs.apply()
        MonthWidget.update(this, (existing + ids).distinct().toIntArray())
        if (ids.isNotEmpty()) MonthWidget.schedule(this)
        WidgetLocation.subscribe(this)
        setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
        finish()
    }

    private fun openPermissions() {
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))
    }

    private fun requestCalendar() {
        if (DeviceAgenda.allowed(this)) return
        val prefs = MonthWidget.preferences(this)
        if (prefs.getBoolean("calendarDenied", false) && !shouldShowRequestPermissionRationale(READ_CALENDAR)) {
            openPermissions()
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
        if (requestCode == CALENDAR_PERMISSION && grantResults.isNotEmpty()) {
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
        findViewById<Button>(R.id.allow_calendar).apply {
            setText(if (calendarAllowed) R.string.calendar_button else R.string.agenda_allow)
            setBackgroundResource(if (calendarAllowed) R.drawable.settings_tonal else R.drawable.settings_accent)
            setPadding(dp(16), 0, dp(16), 0)
        }
        val granted = WidgetLocation.allowed(this)
        findViewById<Button>(R.id.location_button).apply {
            setText(R.string.location_button)
            setBackgroundResource(if (granted) R.drawable.settings_tonal else R.drawable.settings_accent)
            setPadding(dp(16), 0, dp(16), 0)
        }
        val cached = WidgetLocation.latest(this) != null
        findViewById<TextView>(R.id.location_status).setText(when {
            cached -> R.string.location_cached
            granted -> R.string.location_searching
            else -> R.string.location_missing
        })
        findViewById<View>(R.id.background_hint).visibility =
            if (granted && Build.VERSION.SDK_INT >= 29 && !WidgetLocation.backgroundAllowed(this)) View.VISIBLE else View.GONE
    }

    companion object {
        const val REQUEST_CALENDAR = "info.zhuoyin.calendarwidget.REQUEST_CALENDAR"
        private const val CALENDAR_PERMISSION = 2
    }
}
