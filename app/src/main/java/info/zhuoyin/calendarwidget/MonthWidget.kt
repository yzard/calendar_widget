package info.zhuoyin.calendarwidget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import info.zhuoyin.calendarwidget.core.AgendaDay
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.Executors

class MonthWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        update(context, appWidgetIds, goAsync())
        schedule(context)
        WidgetLocation.subscribe(context)
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        update(context, intArrayOf(id), goAsync())
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val editor = preferences(context).edit()
        appWidgetIds.forEach { editor.remove("week.$it").remove("hideSun.$it").remove("hideLunar.$it") }
        editor.apply()
        WidgetLocation.subscribe(context)
    }

    override fun onDisabled(context: Context) {
        context.getSystemService(AlarmManager::class.java).cancel(alarmIntent(context))
        WidgetLocation.unsubscribe(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            LOCATION -> {
                @Suppress("DEPRECATION")
                val fix = intent.getParcelableExtra<Location>(LocationManager.KEY_LOCATION_CHANGED)
                if (fix != null && WidgetLocation.store(context, fix)) update(context, pending = goAsync())
            }
            MIDNIGHT, Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_LOCALE_CHANGED, Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                val ids = ids(context)
                if (ids.isNotEmpty()) onUpdate(context, AppWidgetManager.getInstance(context), ids)
            }
            else -> super.onReceive(context, intent)
        }
    }

    companion object {
        private const val MIDNIGHT = "info.zhuoyin.calendarwidget.MIDNIGHT"
        const val LOCATION = "info.zhuoyin.calendarwidget.LOCATION"

        fun preferences(context: Context) = context.getSharedPreferences("widget", Context.MODE_PRIVATE)
        fun ids(context: Context): IntArray = AppWidgetManager.getInstance(context)
            .getAppWidgetIds(ComponentName(context, MonthWidget::class.java))

        private val updates = Executors.newSingleThreadExecutor()

        fun update(context: Context, ids: IntArray = ids(context), pending: PendingResult? = null) {
            val app = context.applicationContext
            updates.execute {
                try {
                    render(app, ids)
                } finally {
                    pending?.finish()
                }
            }
        }

        private fun render(context: Context, ids: IntArray) {
            val manager = AppWidgetManager.getInstance(context)
            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            val location = lazy { WidgetLocation.latest(context) }
            val language = context.widgetLanguage()
            val strings = context.localized(language)
            val agenda = lazy { DeviceAgenda.read(context, AgendaDay(today, zone)) }
            for (id in ids) {
                val options = WidgetOptions.read(context, id)
                val views = WidgetViews(strings, id, today, zone, language, options,
                    if (options.hideSun) null else location.value, agenda)
                manager.updateAppWidget(id, views.forOptions(manager.getAppWidgetOptions(id)))
            }
        }

        private fun alarmIntent(context: Context) = PendingIntent.getBroadcast(context, 0,
            Intent(context, MonthWidget::class.java).setAction(MIDNIGHT), PendingIntent.FLAG_IMMUTABLE)

        fun schedule(context: Context) {
            val zone = ZoneId.systemDefault()
            val next = LocalDate.now(zone).plusDays(1).atStartOfDay(zone).toInstant()
            context.getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, next.toEpochMilli(), alarmIntent(context))
        }
    }
}
