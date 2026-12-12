package info.zhuoyin.calendarwidget

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.READ_CALENDAR
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager.PERMISSION_GRANTED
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
    private enum class SettingsPermission(val manifestName: String, val deniedKey: String) {
        CALENDAR(READ_CALENDAR, "calendarDenied"),
        LOCATION(ACCESS_COARSE_LOCATION, "locationDenied"),
    }

    private val id by lazy {
        intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
    }
    private val single get() = id != AppWidgetManager.INVALID_APPWIDGET_ID

    private lateinit var language: WidgetLanguage
    private lateinit var options: WidgetOptions
    private lateinit var ui: ContextThemeWrapper

    private var widgetRendered = false
    private lateinit var grantedPermissions: Set<SettingsPermission>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (single) {
            setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
        }
        widgetRendered = savedInstanceState?.getBoolean("widgetRendered") == true
        grantedPermissions = savedInstanceState?.getStringArray("grantedPermissions")
            ?.map(SettingsPermission::valueOf)?.toSet() ?: currentPermissions()
        bindSavedSettings()
        if (savedInstanceState == null && intent.getBooleanExtra(REQUEST_CALENDAR, false) && !DeviceAgenda.allowed(this)) {
            managePermission(SettingsPermission.CALENDAR)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("widgetRendered", widgetRendered)
        outState.putStringArray("grantedPermissions", grantedPermissions.map { it.name }.toTypedArray())
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).roundToInt()

    private fun bindSavedSettings() {
        val savedLanguage = widgetLanguage()
        val savedOptions = WidgetOptions.read(this, id)
        if (::language.isInitialized && language == savedLanguage && options == savedOptions) return
        language = savedLanguage
        options = savedOptions
        renderSettings()
    }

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
            applySetting(SettingKind.LANGUAGE) { putString("widgetLanguage", language.locale.language) }
            renderSettings()
        }
        dropdown(R.id.week_choice, listOf(R.string.sunday, R.string.monday, R.string.saturday), options.week.ordinal) {
            options = options.copy(week = WeekStart.entries[it])
            applyOption("defaultWeek", "week") { key -> putString(key, options.week.name) }
        }
        findViewById<Switch>(R.id.hide_sun).apply {
            isChecked = !options.hideSun
            setOnCheckedChangeListener { _, checked ->
                options = options.copy(hideSun = !checked)
                applyOption("defaultHideSun", "hideSun") { key -> putBoolean(key, !checked) }
                WidgetLocation.subscribe(this@SettingsActivity)
            }
        }
        findViewById<Switch>(R.id.hide_lunar).apply {
            isChecked = options.hideLunar
            setOnCheckedChangeListener { _, checked ->
                options = options.copy(hideLunar = checked)
                applyOption("defaultHideLunar", "hideLunar") { key -> putBoolean(key, checked) }
            }
        }
        findViewById<Button>(R.id.location_button).setOnClickListener { managePermission(SettingsPermission.LOCATION) }
        findViewById<Button>(R.id.allow_calendar).setOnClickListener {
            managePermission(SettingsPermission.CALENDAR)
        }
        for (id in listOf(R.id.language_choice, R.id.week_choice, R.id.allow_calendar)) {
            val control = findViewById<Button>(id)
            (control.parent as View).addOnLayoutChangeListener { _, left, _, right, _, _, _, _, _ ->
                val cap = (right - left) / 2
                if (control.maxWidth != cap) control.maxWidth = cap
            }
        }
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
                popup.dismiss()
                if (position == selected) return@setOnItemClickListener
                selected = position
                button.setText(labels[position])
                select(position)
            }
            popup.show()
        }
    }

    private fun applyOption(defaultKey: String, widgetKey: String, write: SharedPreferences.Editor.(String) -> Unit) {
        applySetting(SettingKind.WIDGET_OPTION) { ids ->
            if (single) {
                write("$widgetKey.$id")
            } else {
                write(defaultKey)
                // All placed widgets now inherit this option. Keep overrides for other options.
                ids.forEach { remove("$widgetKey.$it") }
            }
        }
    }

    private fun applySetting(kind: SettingKind, write: SharedPreferences.Editor.(IntArray) -> Unit) {
        val ids = if (kind.refreshesAllWidgets(single)) MonthWidget.ids(this) else intArrayOf(id)
        val editor = MonthWidget.preferences(this).edit()
        editor.write(ids)
        editor.apply()
        if (ids.isNotEmpty()) {
            MonthWidget.update(this, ids)
            MonthWidget.schedule(this)
            if (id in ids) widgetRendered = true
        }
    }

    override fun finish() {
        if (single && intent.action == AppWidgetManager.ACTION_APPWIDGET_CONFIGURE && !widgetRendered) {
            // A new widget also needs its first view when the user keeps the defaults.
            MonthWidget.update(this, intArrayOf(id))
            MonthWidget.schedule(this)
            widgetRendered = true
        }
        super.finish()
    }

    private fun openPermissions() {
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))
    }

    private fun managePermission(permission: SettingsPermission) {
        val name = permission.manifestName
        val denied = MonthWidget.preferences(this).getBoolean(permission.deniedKey, false)
        if (checkSelfPermission(name) == PERMISSION_GRANTED || (denied && !shouldShowRequestPermissionRationale(name))) {
            openPermissions()
        } else {
            requestPermissions(arrayOf(name), SETTINGS_PERMISSION)
        }
    }

    private fun currentPermissions() = SettingsPermission.entries.filter {
        checkSelfPermission(it.manifestName) == PERMISSION_GRANTED
    }.toSet()

    private fun refreshAccessAndLocation() {
        val current = currentPermissions()
        val locationChanged = WidgetLocation.refreshLastKnown(this)
        if (current != grantedPermissions || locationChanged) {
            grantedPermissions = current
            MonthWidget.update(this)
        }
    }

    override fun onResume() {
        super.onResume()
        bindSavedSettings()
        // A user can grant access in App info after denying the runtime request.
        val prefs = MonthWidget.preferences(this)
        for (permission in SettingsPermission.entries) {
            if (prefs.getBoolean(permission.deniedKey, false) && checkSelfPermission(permission.manifestName) == PERMISSION_GRANTED) {
                prefs.edit().remove(permission.deniedKey).apply()
            }
        }
        WidgetLocation.listen(this, this)
        WidgetLocation.subscribe(this)
        refreshAccessAndLocation()
        updateStatus()
    }

    override fun onPause() {
        getSystemService(LocationManager::class.java).removeUpdates(this)
        super.onPause()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == SETTINGS_PERMISSION && grantResults.size == 1) {
            val permission = SettingsPermission.entries.find { it.manifestName == permissions.singleOrNull() }
            if (permission != null) {
                MonthWidget.preferences(this).edit()
                    .putBoolean(permission.deniedKey, grantResults[0] != PERMISSION_GRANTED).apply()
            }
        }
        refreshAccessAndLocation()
        updateStatus()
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
            setPadding(dp(12), 0, dp(12), 0)
        }
        val cached = WidgetLocation.hasCached(this)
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
        private const val SETTINGS_PERMISSION = 2
    }
}
