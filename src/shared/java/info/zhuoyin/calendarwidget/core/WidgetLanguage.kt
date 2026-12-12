package info.zhuoyin.calendarwidget.core

import java.time.DayOfWeek
import java.time.Month
import java.util.Locale

enum class WidgetLanguage(val locale: Locale) {
    EN(Locale.ENGLISH), ZH(Locale.SIMPLIFIED_CHINESE);

    fun month(month: Month): String = when (this) {
        EN -> month.name
        ZH -> chineseMonths[month.ordinal] + "月"
    }

    fun weekday(day: DayOfWeek): String = when (this) {
        EN -> day.name.take(3)
        ZH -> "一二三四五六日"[day.ordinal].toString()
    }

    companion object {
        private val chineseMonths = "一 二 三 四 五 六 七 八 九 十 十一 十二".split(' ')
    }
}
