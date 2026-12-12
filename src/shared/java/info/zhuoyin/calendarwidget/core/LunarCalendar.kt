package info.zhuoyin.calendarwidget.core

import java.time.LocalDate

data class LunarDate(val month: Int, val day: Int, val leap: Boolean = false) {
    private val monthName get() = (if (leap) "闰" else "") + months[month - 1] + "月"
    val label get() = if (day == 1) monthName else days[day - 1]
    val fullLabel get() = if (day == 1) monthName else monthName + label

    companion object {
        private val months = "正 二 三 四 五 六 七 八 九 十 冬 腊".split(" ")
        private val days = (
            "初一 初二 初三 初四 初五 初六 初七 初八 初九 初十 十一 十二 十三 十四 十五 " +
                "十六 十七 十八 十九 二十 廿一 廿二 廿三 廿四 廿五 廿六 廿七 廿八 廿九 三十"
            ).split(" ")
    }
}

fun interface LunarCalendar {
    fun convert(date: LocalDate): LunarDate
}

// Chinese lunar years 1900..2100, derived from ICU 78.3 at noon in UTC+08.
// Low nibble: leap month (0 = none). Bits 4 onward: sequential month lengths (1 = 30 days).
object LunarTable : LunarCalendar {
    private val epoch = LocalDate.of(1900, 1, 31)
    private val years = intArrayOf(
        0x16d28, 0x07520, 0x0ea50, 0x164a5, 0x064b0, 0x0a9b0, 0x15564, 0x056a0,
        0x0b590, 0x17522, 0x07520, 0x1b256, 0x0b250, 0x0a4b0, 0x14ab5, 0x02ad0,
        0x056b0, 0x0b693, 0x0da90, 0x1d927, 0x0e920, 0x0d250, 0x1a4d6, 0x0a560,
        0x02b60, 0x15b54, 0x06d40, 0x0ea90, 0x1e922, 0x0e920, 0x0d266, 0x052b0,
        0x0a570, 0x12b65, 0x0b5a0, 0x06d40, 0x0ec93, 0x07490, 0x16937, 0x0a930,
        0x052b0, 0x0a5b6, 0x0aad0, 0x056a0, 0x1b554, 0x0ba40, 0x0b490, 0x1a932,
        0x0a950, 0x152d7, 0x05360, 0x0aad0, 0x15aa5, 0x0db20, 0x0da40, 0x1d493,
        0x0d4a0, 0x0a958, 0x0a970, 0x05560, 0x0ab56, 0x0ad50, 0x06d20, 0x0ea54,
        0x0ea50, 0x064a0, 0x0c973, 0x0a9b0, 0x155a7, 0x056a0, 0x0b690, 0x17525,
        0x0b520, 0x0b250, 0x164b4, 0x0a4b0, 0x14ab8, 0x02ad0, 0x056d0, 0x0b696,
        0x0da90, 0x0d920, 0x1d254, 0x0d250, 0x1a4da, 0x0a560, 0x02b60, 0x05b57,
        0x06d50, 0x0ea90, 0x1e925, 0x0e920, 0x0d260, 0x0a563, 0x0a570, 0x14d68,
        0x035a0, 0x06d50, 0x0ec95, 0x07490, 0x06930, 0x152b4, 0x052b0, 0x0a5b0,
        0x155a2, 0x056a0, 0x1b557, 0x0ba40, 0x0b490, 0x1a935, 0x0a950, 0x052d0,
        0x0a6d4, 0x0ab50, 0x15aa9, 0x05d20, 0x0da50, 0x1d4a6, 0x0e4a0, 0x0c950,
        0x152e4, 0x05560, 0x0ab50, 0x15b22, 0x06d20, 0x0ea56, 0x0f250, 0x064a0,
        0x0c975, 0x04ab0, 0x055b0, 0x0ad63, 0x0b690, 0x1752b, 0x0b520, 0x0b250,
        0x1a4b6, 0x0a4b0, 0x04ab0, 0x055b5, 0x05ad0, 0x0b6a0, 0x1b522, 0x0d920,
        0x1d257, 0x0d250, 0x0a550, 0x14ad5, 0x04b60, 0x05b50, 0x0daa3, 0x0ec90,
        0x1e928, 0x0e920, 0x0d260, 0x0a566, 0x0a570, 0x04d60, 0x06d54, 0x07550,
        0x07490, 0x0e933, 0x06930, 0x152b7, 0x052b0, 0x0a5b0, 0x155a5, 0x056a0,
        0x0b650, 0x174a4, 0x0b490, 0x1a958, 0x0a950, 0x052d0, 0x0aad6, 0x0ab50,
        0x05aa0, 0x0ba54, 0x0da50, 0x0d4a0, 0x1c953, 0x0c960, 0x194e7, 0x05560,
        0x0ab50, 0x15b25, 0x06d20, 0x0ea50, 0x0e4a4, 0x068b0, 0x0c978, 0x04ab0,
        0x055b0, 0x0ad66, 0x0b6a0, 0x07520, 0x17254, 0x0b450, 0x0a8b0, 0x149b2,
        0x04ab0,
    )
    private val yearStarts = IntArray(years.size + 1).apply {
        for ((index, year) in years.withIndex()) {
            val months = if ((year and 15) == 0) 12 else 13
            this[index + 1] = this[index] + 29 * months + (year ushr 4).countOneBits()
        }
    }
    val supportedDates = epoch..epoch.plusDays(yearStarts.last().toLong() - 1)

    override fun convert(date: LocalDate): LunarDate {
        require(date in supportedDates) { "Date outside lunar table: $date" }
        val offset = (date.toEpochDay() - epoch.toEpochDay()).toInt()
        val index = yearStarts.binarySearch(offset).let { if (it < 0) -it - 2 else it }
        val year = years[index]
        val leap = year and 15
        var remaining = offset - yearStarts[index]
        var slot = 0
        while (true) {
            val days = 29 + ((year ushr (4 + slot)) and 1)
            if (remaining < days) {
                val month = if (leap != 0 && slot >= leap) slot else slot + 1
                return LunarDate(month, remaining + 1, leap != 0 && slot == leap)
            }
            remaining -= days
            slot++
        }
    }
}
