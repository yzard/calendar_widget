package info.zhuoyin.calendarwidget

import android.content.Context
import android.content.res.Configuration
import info.zhuoyin.calendarwidget.core.WeekStart
import info.zhuoyin.calendarwidget.core.WidgetLanguage

internal enum class SettingKind {
    LANGUAGE, WIDGET_OPTION;

    fun refreshesAllWidgets(singleWidget: Boolean) = this == LANGUAGE || !singleWidget
}

internal fun Context.widgetLanguage(): WidgetLanguage {
    val code = MonthWidget.preferences(this).getString("widgetLanguage", resources.configuration.locales[0].language)
    return if (code == "zh") WidgetLanguage.ZH else WidgetLanguage.EN
}

internal fun Context.localized(language: WidgetLanguage): Context =
    createConfigurationContext(Configuration(resources.configuration).apply { setLocale(language.locale) })

internal data class WidgetOptions(val week: WeekStart, val hideSun: Boolean, val hideLunar: Boolean) {
    companion object {
        fun read(context: Context, id: Int): WidgetOptions {
            val prefs = MonthWidget.preferences(context)
            val first = prefs.getString("week.$id", prefs.getString("defaultWeek", WeekStart.SUNDAY.name))
            return WidgetOptions(
                WeekStart.entries.find { it.name == first } ?: WeekStart.SUNDAY,
                prefs.getBoolean("hideSun.$id", prefs.getBoolean("defaultHideSun", false)),
                prefs.getBoolean("hideLunar.$id", prefs.getBoolean("defaultHideLunar", false)),
            )
        }
    }
}
