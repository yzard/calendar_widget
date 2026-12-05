package info.zhuoyin.calendarwidget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.os.Bundle
import android.util.SizeF
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import info.zhuoyin.calendarwidget.core.AgendaItem
import info.zhuoyin.calendarwidget.core.AgendaTime
import info.zhuoyin.calendarwidget.core.CalendarEvent
import info.zhuoyin.calendarwidget.core.LunarTable
import info.zhuoyin.calendarwidget.core.MonthGrid
import info.zhuoyin.calendarwidget.core.WeekStart
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WidgetViewsTest {
    private val january = LocalDate.of(2027, 1, 16)

    private fun reported(size: SizeF) = Bundle().apply {
        putParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES, arrayListOf(size))
    }

    private fun assertVisibleLabels(date: LocalDate, options: Bundle, rows: Int, expectedLayout: Int) {
        val context: Context = RuntimeEnvironment.getApplication()
        val remote = WidgetViews(context, 1, date, ZoneId.of("UTC"), WeekStart.SUNDAY, null,
            lazy { DeviceAgenda.PermissionNeeded }).forOptions(options)
        val widget = remote.apply(context, FrameLayout(context))
        val monthLabel = widget.findViewById<TextView>(R.id.month_label)
        val reference = android.view.LayoutInflater.from(context).inflate(expectedLayout, FrameLayout(context), false)
        assertEquals(reference.findViewById<TextView>(R.id.month_label).textSize, monthLabel.textSize, 0f)
        val grid = MonthGrid.create(date, WeekStart.SUNDAY, LunarTable)
        assertEquals(rows, grid.weeks.size)
        val ids = listOf(R.id.row0, R.id.row1, R.id.row2, R.id.row3, R.id.row4, R.id.row5)
        for ((index, week) in grid.weeks.withIndex()) {
            val row = widget.findViewById<LinearLayout>(ids[index])
            assertEquals(View.VISIBLE, row.visibility)
            assertEquals(7, row.childCount)
            for ((column, day) in week.withIndex()) {
                val label = row.getChildAt(column).findViewById<TextView>(R.id.cell_lunar)
                val ancestors = generateSequence<View>(label) { it.parent as? View }
                assertTrue(ancestors.all { it.visibility == View.VISIBLE })
                assertEquals(day.lunar.label, label.text.toString())
                assertTrue(label.textSize > 0f)
            }
        }
    }

    @Test fun compactSixRowMonthKeepsAll42LunarLabels() {
        for (size in listOf(SizeF(110f, 110f), SizeF(96f, 96f), SizeF(100f, 98f),
                SizeF(180f, 110f), SizeF(110f, 180f))) {
            val layout = if (size.height < 100) R.layout.widget_micro else R.layout.widget_tiny
            assertVisibleLabels(january, reported(size), 6, layout)
        }
    }

    @Test fun narrowFiveRowMonthKeepsAll35LunarLabels() {
        assertVisibleLabels(LocalDate.of(2026, 12, 5), reported(SizeF(104f, 112f)), 5, R.layout.widget_tiny)
    }

    @Test @Config(qualifiers = "zh-rCN")
    fun chineseAgendaKeepsEnglishMonthAndWeekdayHeaders() {
        val context: Context = RuntimeEnvironment.getApplication()
        fun render(agenda: DeviceAgenda): View {
            val views = WidgetViews(context, 1, LocalDate.of(2026, 12, 5), ZoneId.of("UTC"),
                WeekStart.SUNDAY, null, lazy { agenda })
            return views.forOptions(reported(SizeF(250f, 110f))).apply(context, FrameLayout(context))
        }
        fun View.label(id: Int) = findViewById<TextView>(id).text.toString()

        val denied = render(DeviceAgenda.PermissionNeeded)
        assertEquals("查看今日日程", denied.label(R.id.agenda_primary))
        assertEquals("未开启日历权限", denied.label(R.id.agenda_secondary))
        assertEquals("允许访问", denied.label(R.id.agenda_chip))
        assertEquals("DEC", denied.label(R.id.month_label))
        val headerIds = listOf(R.id.wd0, R.id.wd1, R.id.wd2, R.id.wd3, R.id.wd4, R.id.wd5, R.id.wd6)
        assertEquals(listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"), headerIds.map { denied.label(it) })

        val items = List(8) {
            AgendaItem(CalendarEvent(it.toLong(), "", 0, 1, true, null), AgendaTime.ALL_DAY)
        }
        val events = render(DeviceAgenda.Events(items))
        assertEquals("全天", events.label(R.id.event_time))
        assertEquals("（无标题）", events.label(R.id.event_title))
        assertEquals("还有 3 项", events.label(R.id.agenda_more))
    }

    @Test fun splitKeepsTheCompactCalendarAndOnlyAddsCompleteRows() {
        val context: Context = RuntimeEnvironment.getApplication()
        val date = LocalDate.of(2026, 12, 5)
        val items = List(8) {
            AgendaItem(CalendarEvent(it.toLong(), "Event $it", 0, 1, true, null), AgendaTime.ALL_DAY)
        }
        val views = WidgetViews(context, 1, date, ZoneId.of("UTC"), WeekStart.SUNDAY, null,
            lazy { DeviceAgenda.Events(items) })
        val bounds = reported(SizeF(250f, 110f))
        assertVisibleLabels(date, bounds, 5, R.layout.widget_tiny)
        val split = views.forOptions(bounds).apply(context, FrameLayout(context))
        val square = views.forOptions(reported(SizeF(110f, 110f))).apply(context, FrameLayout(context))
        for (id in listOf(R.id.month_label, R.id.cell_num, R.id.cell_lunar)) {
            assertEquals(square.findViewById<TextView>(id).textSize, split.findViewById<TextView>(id).textSize, 0f)
        }
        assertEquals("十月廿七", split.findViewById<TextView>(R.id.agenda_lunar).text.toString())
        assertEquals(5, split.findViewById<LinearLayout>(R.id.agenda_rows).childCount)
        assertEquals("+3 more", split.findViewById<TextView>(R.id.agenda_more).text.toString())
    }

    @Test fun innerPortraitSplitUsesSmallMonthPaddingAndFitsEightEvents() {
        val context: Context = RuntimeEnvironment.getApplication()
        val bounds = reported(SizeF(515.56f, 265.78f))
        assertVisibleLabels(january, bounds, 6, R.layout.widget_small)
        val items = List(8) {
            AgendaItem(CalendarEvent(it.toLong(), "Event $it", 0, 1, true, null), AgendaTime.ALL_DAY)
        }
        val widget = WidgetViews(context, 1, january, ZoneId.of("UTC"), WeekStart.SUNDAY, null,
            lazy { DeviceAgenda.Events(items) }).forOptions(bounds).apply(context, FrameLayout(context))
        val density = context.resources.displayMetrics.density
        val month = widget.findViewById<LinearLayout>(R.id.month_pane)
        assertEquals(265.78f - 2 * 8f, month.layoutParams.width / density, 1f / density)
        assertEquals(8, widget.findViewById<LinearLayout>(R.id.agenda_rows).childCount)
        assertEquals(View.GONE, widget.findViewById<TextView>(R.id.agenda_more).visibility)
    }

    @Test @Config(sdk = [30])
    fun legacyWideBoundsUseTheWeightedMonthPane() {
        val options = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 110)
        }
        RuntimeEnvironment.setQualifiers("+port")
        val context: Context = RuntimeEnvironment.getApplication()
        val widget = WidgetViews(context, 1, january, ZoneId.of("UTC"), WeekStart.SUNDAY, null,
            lazy { DeviceAgenda.PermissionNeeded }).forOptions(options).apply(context, FrameLayout(context))
        val pane = widget.findViewById<LinearLayout>(R.id.month_pane)
        assertEquals(44f, (pane.layoutParams as LinearLayout.LayoutParams).weight, 0f)
        assertEquals(View.VISIBLE, widget.findViewById<TextView>(R.id.agenda_chip).visibility)
    }

    @Test fun missingSizesSupplyAMicroFallback() {
        assertVisibleLabels(january, Bundle(), 6, R.layout.widget_micro)
    }

    @Test @Config(sdk = [30])
    fun legacyBoundsSelectTheCompactLayoutInBothOrientations() {
        val options = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 96)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 110)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 180)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 96)
        }
        RuntimeEnvironment.setQualifiers("+port")
        assertVisibleLabels(january, options, 6, R.layout.widget_tiny)
        RuntimeEnvironment.setQualifiers("+land")
        assertVisibleLabels(january, options, 6, R.layout.widget_micro)
    }
}
